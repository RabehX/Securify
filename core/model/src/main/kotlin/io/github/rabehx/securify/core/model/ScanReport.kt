package io.github.rabehx.securify.core.model

/**
 * Findings from scanning a [SecurityDomain].
 *
 * - [threats] holds confirmed tampering findings.
 * - [advisories] holds non-blocking policy or environment notices (such as USB debugging,
 *   custom AVB keys, official virtual platforms, or uncorroborated heuristics).
 */
data class ScanReport(
    val threats: List<Threat>,
    val advisories: List<Threat> = emptyList(),
)

/** Severity assigned to a detected [Threat]. */
enum class ThreatSeverity {
    Low,
    Medium,
    High,
    Critical,
}

/** Category separating active tampering from policy and runtime environment notices. */
enum class FindingCategory {
    Tamper,
    Policy,
    Environment,
}

/** One finding reported by a scan: a stable [code] such as `SU_BINARY_FOUND`, its [severity], [category], and optional [evidence]. */
data class Threat(
    val code: String,
    val evidence: String? = null,
    val severity: ThreatSeverity = ThreatSeverity.High,
    val category: FindingCategory = FindingCategory.Tamper,
)
