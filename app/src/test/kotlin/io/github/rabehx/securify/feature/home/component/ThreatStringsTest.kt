package io.github.rabehx.securify.feature.home.component

import io.github.rabehx.securify.core.model.FindingCategory
import io.github.rabehx.securify.core.model.ThreatSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ThreatStringsTest {

    private val allActiveCodes = listOf(
        "SU_BINARY_FOUND",
        "MAGISK_BINARY_FOUND",
        "KERNEL_SU_DETECTED",
        "SUSFS_DETECTED",
        "APATCH_DETECTED",
        "SUSPICIOUS_SELINUX_CONTEXT",
        "SUSPICIOUS_APP_INSTALLED",
        "KERNEL_PATCH_LATENCY_DETECTED",
        "DEVPTS_ROOT_PTY_FOUND",
        "DEVPTS_KSU_FILE_DOMAIN",
        "OVERLAYFS_MOUNT_DETECTED",
        "ROOT_ARTIFACT_FOUND",
        "ZYGOTE_EXEC_LINEAGE_ANOMALY",
        "VFS_MOUNT_INCONSISTENCY",
        "INLINE_HOOK_DETECTED",
        "EXECUTABLE_ANON_MEMORY",
        "NATIVE_BRIDGE_LOADED",
        "GOT_PLT_HOOK_DETECTED",
        "SOLIST_EMPTY_PATH_DRIFT",
        "SOLIST_VISIBILITY_DRIFT",
        "UNTRUSTED_EXEC_PATH_MAPPED",
        "JNI_VTABLE_HOOKED",
        "LIBRARY_TEXT_TAMPERED",
        "SYSTEM_CODE_COW_DETECTED",
        "SYSCALL_HOOK_DIVERGENCE",
        "ZYGISK_FD_ANOMALY",
        "LSPOSED_ARTIFACT_FOUND",
        "FRIDA_ARTIFACT_FOUND",
        "PLAY_INTEGRITY_FIX_ARTIFACT",
        "HOOK_FRAMEWORK_LOADED",
        "ZYGISK_PROVIDER_TRACE",
        "STEALTH_FRIDA_MEMORY_SIGNATURE",
        "FOREIGN_CLASSLOADER_INJECTED",
        "KERNEL_TRACING_FD_DETECTED",
        "ART_METHOD_HOOKED",
        "ZYGOTE_INJECTED",
        "EMULATOR_FINGERPRINT_MATCH",
        "HYPERVISOR_TRAP_DETECTED",
        "VIRTUAL_GPU_RENDERER_DETECTED",
        "EMULATOR_ARTIFACT_FOUND",
        "VIRTUAL_CONTAINER_DETECTED",
        "SECCOMP_DISABLED",
        "STORAGE_UNENCRYPTED",
        "ART_INLINE_DISABLED",
        "INCONSISTENT_BUILD_FINGERPRINT",
        "DEBUGGER_ATTACHED",
        "DEBUG_ENVIRONMENT_ACTIVE",
        "PROPERTY_AREA_HOLE_DETECTED",
        "WIDEVINE_DRM_DEGRADED",
        "TRICKY_STORE_ARTIFACT_DETECTED",
        "KERNEL_POINTERS_EXPOSED",
        "INSECURE_BOOT_STATE",
        "PROCESS_ENVIRONMENT_TAMPERED",
        "PROPERTY_SPOOF_DETECTED",
        "HARDWARE_ATTESTATION_FAILED",
        "PROCESS_PRIVILEGE_ANOMALY",
        "APK_SIGNATURE_TAMPERED",
        "PACKAGE_MANAGER_HOOKED",
    )

    @Test
    fun `every active Rei threat code has localized title and explanation`() {
        assertEquals(58, allActiveCodes.size)
        for (code in allActiveCodes) {
            assertNotNull("Missing ThreatCopy for $code", threatCopyFor(code))
        }
        assertNull(threatCopyFor("FUTURE_UNRECOGNIZED_CODE"))
    }

    @Test
    fun `every threat severity and finding category resolves to a label resource`() {
        for (severity in ThreatSeverity.entries) {
            assertNotNull(severity.labelRes)
        }
        for (category in FindingCategory.entries) {
            assertNotNull(category.labelRes)
        }
    }
}
