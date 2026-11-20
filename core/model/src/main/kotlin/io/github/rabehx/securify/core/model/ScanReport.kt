package io.github.rabehx.securify.core.model

/** What a scan of one [SecurityDomain] found. */
data class ScanReport(val threats: List<Threat>)

/** One sign of tampering: a stable [code] such as `SU_BINARY_FOUND`, and what was seen, if anything. */
data class Threat(val code: String, val evidence: String? = null)
