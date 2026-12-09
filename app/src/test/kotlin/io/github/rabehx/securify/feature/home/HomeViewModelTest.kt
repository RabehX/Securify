@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.rabehx.securify.feature.home

import io.github.rabehx.securify.core.data.model.IntegrityCheckResult
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.model.DeviceIntegrityLevel
import io.github.rabehx.securify.core.model.IntegrityVerdict
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.testing.FakeIntegrityRepository
import io.github.rabehx.securify.testing.FakeSecurityScanRepository
import io.github.rabehx.securify.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val integrityRepository = FakeIntegrityRepository()
    private val scanRepository = FakeSecurityScanRepository()

    private fun viewModel() = HomeViewModel(integrityRepository, scanRepository)

    @Test
    fun `warms up Play Integrity on start`() = runTest(testDispatcher) {
        viewModel()
        advanceUntilIdle()

        assertEquals(1, integrityRepository.warmUpCalls)
    }

    @Test
    fun `a successful check shows the verdict and the completed state`() = runTest(testDispatcher) {
        val verdict = IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Device))
        integrityRepository.nextResult = CompletableDeferred(IntegrityCheckResult.Success(verdict))
        val viewModel = viewModel()

        viewModel.checkPlayIntegrity()
        testDispatcher.scheduler.runCurrent()

        assertEquals(IntegrityUiState.Verified(verdict), viewModel.uiState.value.integrity)
        assertTrue(viewModel.uiState.value.isScanCompleted)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isScanCompleted)
    }

    @Test
    fun `a failed check keeps the typed error`() = runTest(testDispatcher) {
        integrityRepository.nextResult =
            CompletableDeferred(IntegrityCheckResult.Failure(IntegrityError.ServerNotConfigured))
        val viewModel = viewModel()

        viewModel.checkPlayIntegrity()
        advanceUntilIdle()

        assertEquals(IntegrityUiState.Failed(IntegrityError.ServerNotConfigured), viewModel.uiState.value.integrity)
        assertFalse(viewModel.uiState.value.isIntegrityRunning)
    }

    @Test
    fun `a check that is already running is not started again`() = runTest(testDispatcher) {
        integrityRepository.nextResult = CompletableDeferred()
        val viewModel = viewModel()

        viewModel.checkPlayIntegrity()
        viewModel.checkPlayIntegrity()
        advanceUntilIdle()

        assertEquals(1, integrityRepository.checkCalls)
        assertTrue(viewModel.uiState.value.isIntegrityRunning)
    }

    @Test
    fun `scanning all domains stores a report for each`() = runTest(testDispatcher) {
        val viewModel = viewModel()

        viewModel.scanAllDomains()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(SecurityDomain.entries.toSet(), state.domainReports.keys)
        assertTrue(state.runningDomains.isEmpty())
        assertTrue(state.failedDomains.isEmpty())
        assertFalse(state.hasThreats)
    }

    @Test
    fun `a failing domain is marked failed and does not stop the others`() = runTest(testDispatcher) {
        scanRepository.failingDomains += SecurityDomain.Injection
        val viewModel = viewModel()

        viewModel.scanAllDomains()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(setOf(SecurityDomain.Injection), state.failedDomains)
        assertEquals(SecurityDomain.entries.toSet() - SecurityDomain.Injection, state.domainReports.keys)
        assertTrue(state.runningDomains.isEmpty())
    }

    @Test
    fun `a domain that is already being scanned is not scanned again`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        scanRepository.gate = gate
        val viewModel = viewModel()

        viewModel.scanDomain(SecurityDomain.Root)
        viewModel.scanDomain(SecurityDomain.Root)
        advanceUntilIdle()
        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf(SecurityDomain.Root), scanRepository.scanCalls)
    }

    @Test
    fun `a failing rescan removes the previous stale report for that domain`() = runTest(testDispatcher) {
        val viewModel = viewModel()
        viewModel.scanDomain(SecurityDomain.Root)
        advanceUntilIdle()
        assertTrue(SecurityDomain.Root in viewModel.uiState.value.domainReports)

        scanRepository.failingDomains += SecurityDomain.Root
        viewModel.scanDomain(SecurityDomain.Root)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(SecurityDomain.Root in state.failedDomains)
        assertFalse(SecurityDomain.Root in state.domainReports)
    }

    @Test
    fun `a rapid retry cancels the prior completed feedback timer`() = runTest(testDispatcher) {
        val verdict = IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Device))
        integrityRepository.nextResult = CompletableDeferred(IntegrityCheckResult.Success(verdict))
        val viewModel = viewModel()

        viewModel.checkPlayIntegrity()
        runCurrent()
        assertTrue(viewModel.uiState.value.isScanCompleted)

        advanceTimeBy(1000L)
        integrityRepository.nextResult = CompletableDeferred()
        viewModel.checkPlayIntegrity()
        runCurrent()
        assertFalse(viewModel.uiState.value.isScanCompleted)

        val secondVerdict = IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Strong))
        integrityRepository.nextResult.complete(IntegrityCheckResult.Success(secondVerdict))
        runCurrent()
        assertTrue(viewModel.uiState.value.isScanCompleted)

        advanceTimeBy(600L)
        runCurrent()
        assertTrue(viewModel.uiState.value.isScanCompleted)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isScanCompleted)
    }

    @Test
    fun `scanDevice waits for running domain scans before showing completed state`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        scanRepository.gate = gate
        val verdict = IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Device))
        integrityRepository.nextResult = CompletableDeferred(IntegrityCheckResult.Success(verdict))
        val viewModel = viewModel()

        viewModel.scanDevice()
        runCurrent()

        assertEquals(IntegrityUiState.Verified(verdict), viewModel.uiState.value.integrity)
        assertTrue(viewModel.uiState.value.isScanning)
        assertFalse(viewModel.uiState.value.isScanCompleted)

        gate.complete(Unit)
        runCurrent()

        assertFalse(viewModel.uiState.value.isScanning)
        assertTrue(viewModel.uiState.value.isScanCompleted)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isScanCompleted)
    }

    @Test
    fun `a domain failure clears completed state`() = runTest(testDispatcher) {
        val verdict = IntegrityVerdict(deviceLevels = setOf(DeviceIntegrityLevel.Device))
        integrityRepository.nextResult = CompletableDeferred(IntegrityCheckResult.Success(verdict))
        val viewModel = viewModel()

        viewModel.checkPlayIntegrity()
        runCurrent()
        assertTrue(viewModel.uiState.value.isScanCompleted)

        scanRepository.failingDomains += SecurityDomain.Root
        viewModel.scanDomain(SecurityDomain.Root)
        runCurrent()

        assertTrue(SecurityDomain.Root in viewModel.uiState.value.failedDomains)
        assertFalse(viewModel.uiState.value.isScanCompleted)
    }

    @Test
    fun `foss scanDevice consumes embedded hardware attestation in a single pass without calling Play Integrity`() =
        runTest(testDispatcher) {
            integrityRepository.isSupported = false
            val viewModel = viewModel()

            viewModel.scanDevice()
            runCurrent()

            assertEquals(0, integrityRepository.warmUpCalls)
            assertEquals(0, integrityRepository.checkCalls)
            assertEquals(0, scanRepository.hardwareCheckCalls)
            assertEquals(SecurityDomain.entries.toSet(), viewModel.uiState.value.domainReports.keys)
            assertTrue(viewModel.uiState.value.hardwareAttestation is HardwareAttestationUiState.Verified)
            assertEquals(DeviceOverviewStatus.FullyProtected, viewModel.uiState.value.overviewStatus)
            assertTrue(viewModel.uiState.value.isScanCompleted)

            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isScanCompleted)
        }

    @Test
    fun `standalone checkHardwareAttestation queries hardware attestation directly`() = runTest(testDispatcher) {
        val viewModel = viewModel()

        viewModel.checkHardwareAttestation()
        runCurrent()

        assertEquals(1, scanRepository.hardwareCheckCalls)
        assertTrue(viewModel.uiState.value.hardwareAttestation is HardwareAttestationUiState.Verified)
        assertTrue(viewModel.uiState.value.isScanCompleted)
    }
}
