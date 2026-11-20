package io.github.rabehx.securify.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.repository.IntegrityRepository
import io.github.rabehx.securify.core.data.repository.SecurityScanRepository
import io.github.rabehx.securify.core.model.SecurityDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val integrityRepository: IntegrityRepository,
    private val securityScanRepository: SecurityScanRepository,
) : ViewModel() {

    private var completedFeedbackJob: Job? = null
    private var pendingCompletionFeedback = false

    val uiState: StateFlow<HomeUiState>
        field = MutableStateFlow(HomeUiState())

    init {
        viewModelScope.launch { integrityRepository.warmUp() }
    }

    fun scanDevice() {
        scanAllDomains()
        checkPlayIntegrity()
    }

    fun scanAllDomains() = SecurityDomain.entries.forEach(::scanDomain)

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
                if (succeeded && pendingCompletionFeedback && !uiState.value.isScanning && uiState.value.failedDomains.isEmpty()) {
                    showCompletedFeedback()
                }
            }
        }
    }

    fun checkPlayIntegrity() {
        if (uiState.value.isIntegrityRunning) return
        clearCompletedFeedback()
        uiState.update { it.copy(integrity = IntegrityUiState.Loading, isScanCompleted = false) }
        viewModelScope.launch {
            when (val result = integrityRepository.checkIntegrity()) {
                is IntegrityCheckResult.Success -> {
                    pendingCompletionFeedback = true
                    uiState.update { it.copy(integrity = IntegrityUiState.Verified(result.verdict)) }
                    if (uiState.value.runningDomains.isEmpty() && uiState.value.failedDomains.isEmpty()) {
                        showCompletedFeedback()
                    }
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

    private fun clearCompletedFeedback() {
        pendingCompletionFeedback = false
        completedFeedbackJob?.cancel()
    }

    private fun showCompletedFeedback() {
        clearCompletedFeedback()
        uiState.update { it.copy(isScanCompleted = true) }
        completedFeedbackJob = viewModelScope.launch {
            delay(COMPLETED_FEEDBACK_MS)
            uiState.update { it.copy(isScanCompleted = false) }
        }
    }

    private companion object {
        const val COMPLETED_FEEDBACK_MS = 1500L
    }
}
