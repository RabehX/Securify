package io.github.rabehx.securify.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rabehx.securify.core.data.model.HardwareAttestationError
import io.github.rabehx.securify.core.data.model.HardwareAttestationResult
import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.repository.IntegrityRepository
import io.github.rabehx.securify.core.data.repository.SecurityScanRepository
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val integrityRepository: IntegrityRepository,
    private val securityScanRepository: SecurityScanRepository,
) : ViewModel() {

    private var completedFeedbackJob: Job? = null
    private var pendingCompletionFeedback = false

    val uiState: StateFlow<HomeUiState>
        field = MutableStateFlow(HomeUiState(isPlayIntegritySupported = integrityRepository.isSupported))

    init {
        if (integrityRepository.isSupported) {
            viewModelScope.launch { integrityRepository.warmUp() }
        }
    }

    fun scanDevice() {
        scanAllDomains()
        if (integrityRepository.isSupported) {
            checkPlayIntegrity()
        }
    }

    fun scanAllDomains() {
        val pending = SecurityDomain.entries.filterNot { it in uiState.value.runningDomains }
        if (pending.isEmpty()) return
        if (pending.size < SecurityDomain.entries.size) {
            pending.forEach(::scanDomain)
            checkHardwareAttestation()
            return
        }
        completedFeedbackJob?.cancel()
        pendingCompletionFeedback = true
        uiState.update {
            it.copy(
                runningDomains = it.runningDomains + pending,
                hardwareAttestation = HardwareAttestationUiState.Loading,
                isScanCompleted = false,
            )
        }
        viewModelScope.launch {
            var allSucceeded = false
            try {
                val scanResult = securityScanRepository.scanAll()
                val newReports = mutableMapOf<SecurityDomain, ScanReport>()
                val newFailures = mutableSetOf<SecurityDomain>()
                for ((domain, result) in scanResult.domainReports) {
                    result.fold(
                        onSuccess = { newReports[domain] = it },
                        onFailure = { newFailures += domain },
                    )
                }
                val hardware = scanResult.hardwareAttestation
                val hardwareFailed = hardware is HardwareAttestationResult.Failure &&
                    hardware.error !is HardwareAttestationError.Unsupported
                if (newFailures.isNotEmpty() || hardwareFailed) clearCompletedFeedback()
                uiState.update { state ->
                    state.copy(
                        domainReports = state.domainReports - newFailures + newReports,
                        failedDomains = state.failedDomains - newReports.keys + newFailures,
                        hardwareAttestation = hardware.toUiState(),
                        isScanCompleted = if (newFailures.isNotEmpty() || hardwareFailed) false else state.isScanCompleted,
                    )
                }
                allSucceeded = newFailures.isEmpty() && !hardwareFailed
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                clearCompletedFeedback()
                uiState.update {
                    it.copy(
                        domainReports = it.domainReports - pending.toSet(),
                        failedDomains = it.failedDomains + pending,
                        hardwareAttestation = HardwareAttestationUiState.Idle,
                        isScanCompleted = false,
                    )
                }
            } finally {
                uiState.update { it.copy(runningDomains = it.runningDomains - pending.toSet()) }
                if (allSucceeded) maybeShowCompletedFeedback()
            }
        }
    }

    fun scanDomain(domain: SecurityDomain) {
        if (domain in uiState.value.runningDomains) return
        completedFeedbackJob?.cancel()
        uiState.update { it.copy(runningDomains = it.runningDomains + domain, isScanCompleted = false) }
        viewModelScope.launch {
            var succeeded = false
            try {
                val report = securityScanRepository.scan(domain)
                uiState.update {
                    it.copy(
                        domainReports = it.domainReports + (domain to report),
                        failedDomains = it.failedDomains - domain,
                    )
                }
                succeeded = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                clearCompletedFeedback()
                uiState.update {
                    it.copy(
                        domainReports = it.domainReports - domain,
                        failedDomains = it.failedDomains + domain,
                        isScanCompleted = false,
                    )
                }
            } finally {
                uiState.update { it.copy(runningDomains = it.runningDomains - domain) }
                if (succeeded) maybeShowCompletedFeedback()
            }
        }
    }

    fun checkHardwareAttestation() {
        if (uiState.value.isHardwareAttestationRunning) return
        completedFeedbackJob?.cancel()
        pendingCompletionFeedback = true
        uiState.update {
            it.copy(hardwareAttestation = HardwareAttestationUiState.Loading, isScanCompleted = false)
        }
        viewModelScope.launch {
            val result = securityScanRepository.checkHardwareAttestation()
            val fatalError = result is HardwareAttestationResult.Failure &&
                result.error !is HardwareAttestationError.Unsupported
            if (fatalError) clearCompletedFeedback()
            uiState.update {
                it.copy(
                    hardwareAttestation = result.toUiState(),
                    isScanCompleted = if (fatalError) false else it.isScanCompleted,
                )
            }
            if (!fatalError) maybeShowCompletedFeedback()
        }
    }

    fun checkPlayIntegrity() {
        if (uiState.value.isIntegrityRunning) return
        completedFeedbackJob?.cancel()
        pendingCompletionFeedback = true
        uiState.update { it.copy(integrity = IntegrityUiState.Loading, isScanCompleted = false) }
        viewModelScope.launch {
            when (val result = integrityRepository.checkIntegrity()) {
                is IntegrityCheckResult.Success -> {
                    uiState.update { it.copy(integrity = IntegrityUiState.Verified(result.verdict)) }
                    maybeShowCompletedFeedback()
                }

                is IntegrityCheckResult.Failure -> {
                    clearCompletedFeedback()
                    uiState.update {
                        it.copy(integrity = IntegrityUiState.Failed(result.error), isScanCompleted = false)
                    }
                }
            }
        }
    }

    private fun HardwareAttestationResult.toUiState(): HardwareAttestationUiState = when (this) {
        is HardwareAttestationResult.Success -> HardwareAttestationUiState.Verified(attestation)
        is HardwareAttestationResult.Failure -> HardwareAttestationUiState.Failed(error)
    }

    private fun maybeShowCompletedFeedback() {
        val state = uiState.value
        if (pendingCompletionFeedback && !state.isScanning && !state.hasScanError) {
            showCompletedFeedback()
        }
    }

    private fun clearCompletedFeedback() {
        pendingCompletionFeedback = false
        completedFeedbackJob?.cancel()
    }

    private fun showCompletedFeedback() {
        clearCompletedFeedback()
        uiState.update { it.copy(isScanCompleted = true) }
        completedFeedbackJob = viewModelScope.launch {
            delay(COMPLETED_FEEDBACK_DURATION)
            uiState.update { it.copy(isScanCompleted = false) }
        }
    }

    private companion object {
        val COMPLETED_FEEDBACK_DURATION = 1.5.seconds
    }
}
