package io.github.rabehx.securify.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.rabehx.rei.Rei
import io.github.rabehx.rei.model.SecurityReport
import io.github.rabehx.securify.core.common.di.DefaultDispatcher
import io.github.rabehx.securify.core.model.ScanReport
import io.github.rabehx.securify.core.model.SecurityDomain
import io.github.rabehx.securify.core.model.Threat
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface SecurityScanRepository {
    /** Scans one [domain] of the device. Can take a while, so it runs off the main thread. */
    suspend fun scan(domain: SecurityDomain): ScanReport
}

/** Runs on-device security checks backed by `io.github.rabehx:rei`. */
internal class ReiSecurityScanRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : SecurityScanRepository {

    override suspend fun scan(domain: SecurityDomain): ScanReport = withContext(defaultDispatcher) {
        when (domain) {
            SecurityDomain.Root -> Rei.root.scanReport(context)
            SecurityDomain.Injection -> Rei.injection.scanReport()
            SecurityDomain.Framework -> Rei.framework.scanReport()
            SecurityDomain.Emulator -> Rei.emulator.scanReport()
            SecurityDomain.Integrity -> Rei.integrity.scanReport()
        }.asExternalModel()
    }
}

internal fun SecurityReport.asExternalModel(): ScanReport {
    if (isIndeterminate && findings.isEmpty()) {
        error(errorMessage ?: "Security scan failed: $status")
    }
    return ScanReport(
        threats = findings.map { Threat(code = it.code.name, evidence = it.evidence?.takeIf(String::isNotBlank)) },
    )
}
