package io.github.rabehx.securify.feature.home.component

import androidx.annotation.StringRes
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.model.FindingCategory
import io.github.rabehx.securify.core.model.ThreatSeverity

internal data class ThreatCopy(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
)

@get:StringRes
internal val ThreatSeverity.labelRes: Int
    get() = when (this) {
        ThreatSeverity.Low -> R.string.severity_low
        ThreatSeverity.Medium -> R.string.severity_medium
        ThreatSeverity.High -> R.string.severity_high
        ThreatSeverity.Critical -> R.string.severity_critical
    }

@get:StringRes
internal val FindingCategory.labelRes: Int
    get() = when (this) {
        FindingCategory.Tamper -> R.string.finding_category_advisory
        FindingCategory.Policy -> R.string.finding_category_policy
        FindingCategory.Environment -> R.string.finding_category_environment
    }

internal fun threatCopyFor(code: String): ThreatCopy? = when (code) {
    "SU_BINARY_FOUND" -> ThreatCopy(R.string.threat_su_binary_found_title, R.string.threat_su_binary_found_desc)
    "MAGISK_BINARY_FOUND" -> ThreatCopy(R.string.threat_magisk_binary_found_title, R.string.threat_magisk_binary_found_desc)
    "KERNEL_SU_DETECTED" -> ThreatCopy(R.string.threat_kernel_su_detected_title, R.string.threat_kernel_su_detected_desc)
    "SUSFS_DETECTED" -> ThreatCopy(R.string.threat_susfs_detected_title, R.string.threat_susfs_detected_desc)
    "APATCH_DETECTED" -> ThreatCopy(R.string.threat_apatch_detected_title, R.string.threat_apatch_detected_desc)
    "SUSPICIOUS_SELINUX_CONTEXT" -> ThreatCopy(R.string.threat_suspicious_selinux_context_title, R.string.threat_suspicious_selinux_context_desc)
    "SUSPICIOUS_APP_INSTALLED" -> ThreatCopy(R.string.threat_suspicious_app_installed_title, R.string.threat_suspicious_app_installed_desc)
    "KERNEL_PATCH_LATENCY_DETECTED" -> ThreatCopy(R.string.threat_kernel_patch_latency_detected_title, R.string.threat_kernel_patch_latency_detected_desc)
    "DEVPTS_ROOT_PTY_FOUND" -> ThreatCopy(R.string.threat_devpts_root_pty_found_title, R.string.threat_devpts_root_pty_found_desc)
    "DEVPTS_KSU_FILE_DOMAIN" -> ThreatCopy(R.string.threat_devpts_ksu_file_domain_title, R.string.threat_devpts_ksu_file_domain_desc)
    "OVERLAYFS_MOUNT_DETECTED" -> ThreatCopy(R.string.threat_overlayfs_mount_detected_title, R.string.threat_overlayfs_mount_detected_desc)
    "ROOT_ARTIFACT_FOUND" -> ThreatCopy(R.string.threat_root_artifact_found_title, R.string.threat_root_artifact_found_desc)
    "ZYGOTE_EXEC_LINEAGE_ANOMALY" -> ThreatCopy(R.string.threat_zygote_exec_lineage_anomaly_title, R.string.threat_zygote_exec_lineage_anomaly_desc)
    "VFS_MOUNT_INCONSISTENCY" -> ThreatCopy(R.string.threat_vfs_mount_inconsistency_title, R.string.threat_vfs_mount_inconsistency_desc)

    "INLINE_HOOK_DETECTED" -> ThreatCopy(R.string.threat_inline_hook_detected_title, R.string.threat_inline_hook_detected_desc)
    "EXECUTABLE_ANON_MEMORY" -> ThreatCopy(R.string.threat_executable_anon_memory_title, R.string.threat_executable_anon_memory_desc)
    "NATIVE_BRIDGE_LOADED" -> ThreatCopy(R.string.threat_native_bridge_loaded_title, R.string.threat_native_bridge_loaded_desc)
    "GOT_PLT_HOOK_DETECTED" -> ThreatCopy(R.string.threat_got_plt_hook_detected_title, R.string.threat_got_plt_hook_detected_desc)
    "SOLIST_EMPTY_PATH_DRIFT" -> ThreatCopy(R.string.threat_solist_empty_path_drift_title, R.string.threat_solist_empty_path_drift_desc)
    "SOLIST_VISIBILITY_DRIFT" -> ThreatCopy(R.string.threat_solist_visibility_drift_title, R.string.threat_solist_visibility_drift_desc)
    "UNTRUSTED_EXEC_PATH_MAPPED" -> ThreatCopy(R.string.threat_untrusted_exec_path_mapped_title, R.string.threat_untrusted_exec_path_mapped_desc)
    "JNI_VTABLE_HOOKED" -> ThreatCopy(R.string.threat_jni_vtable_hooked_title, R.string.threat_jni_vtable_hooked_desc)
    "LIBRARY_TEXT_TAMPERED" -> ThreatCopy(R.string.threat_library_text_tampered_title, R.string.threat_library_text_tampered_desc)
    "SYSTEM_CODE_COW_DETECTED" -> ThreatCopy(R.string.threat_system_code_cow_detected_title, R.string.threat_system_code_cow_detected_desc)
    "SYSCALL_HOOK_DIVERGENCE" -> ThreatCopy(R.string.threat_syscall_hook_divergence_title, R.string.threat_syscall_hook_divergence_desc)

    "ZYGISK_FD_ANOMALY" -> ThreatCopy(R.string.threat_zygisk_fd_anomaly_title, R.string.threat_zygisk_fd_anomaly_desc)
    "LSPOSED_ARTIFACT_FOUND" -> ThreatCopy(R.string.threat_lsposed_artifact_found_title, R.string.threat_lsposed_artifact_found_desc)
    "FRIDA_ARTIFACT_FOUND" -> ThreatCopy(R.string.threat_frida_artifact_found_title, R.string.threat_frida_artifact_found_desc)
    "PLAY_INTEGRITY_FIX_ARTIFACT" -> ThreatCopy(R.string.threat_play_integrity_fix_artifact_title, R.string.threat_play_integrity_fix_artifact_desc)
    "HOOK_FRAMEWORK_LOADED" -> ThreatCopy(R.string.threat_hook_framework_loaded_title, R.string.threat_hook_framework_loaded_desc)
    "ZYGISK_PROVIDER_TRACE" -> ThreatCopy(R.string.threat_zygisk_provider_trace_title, R.string.threat_zygisk_provider_trace_desc)
    "STEALTH_FRIDA_MEMORY_SIGNATURE" -> ThreatCopy(R.string.threat_stealth_frida_memory_signature_title, R.string.threat_stealth_frida_memory_signature_desc)
    "FOREIGN_CLASSLOADER_INJECTED" -> ThreatCopy(R.string.threat_foreign_classloader_injected_title, R.string.threat_foreign_classloader_injected_desc)
    "KERNEL_TRACING_FD_DETECTED" -> ThreatCopy(R.string.threat_kernel_tracing_fd_detected_title, R.string.threat_kernel_tracing_fd_detected_desc)
    "ART_METHOD_HOOKED" -> ThreatCopy(R.string.threat_art_method_hooked_title, R.string.threat_art_method_hooked_desc)
    "ZYGOTE_INJECTED" -> ThreatCopy(R.string.threat_zygote_injected_title, R.string.threat_zygote_injected_desc)

    "EMULATOR_FINGERPRINT_MATCH" -> ThreatCopy(R.string.threat_emulator_fingerprint_match_title, R.string.threat_emulator_fingerprint_match_desc)
    "HYPERVISOR_TRAP_DETECTED" -> ThreatCopy(R.string.threat_hypervisor_trap_detected_title, R.string.threat_hypervisor_trap_detected_desc)
    "VIRTUAL_GPU_RENDERER_DETECTED" -> ThreatCopy(R.string.threat_virtual_gpu_renderer_detected_title, R.string.threat_virtual_gpu_renderer_detected_desc)
    "EMULATOR_ARTIFACT_FOUND" -> ThreatCopy(R.string.threat_emulator_artifact_found_title, R.string.threat_emulator_artifact_found_desc)
    "VIRTUAL_CONTAINER_DETECTED" -> ThreatCopy(R.string.threat_virtual_container_detected_title, R.string.threat_virtual_container_detected_desc)

    "SECCOMP_DISABLED" -> ThreatCopy(R.string.threat_seccomp_disabled_title, R.string.threat_seccomp_disabled_desc)
    "STORAGE_UNENCRYPTED" -> ThreatCopy(R.string.threat_storage_unencrypted_title, R.string.threat_storage_unencrypted_desc)
    "ART_INLINE_DISABLED" -> ThreatCopy(R.string.threat_art_inline_disabled_title, R.string.threat_art_inline_disabled_desc)
    "INCONSISTENT_BUILD_FINGERPRINT" -> ThreatCopy(R.string.threat_inconsistent_build_fingerprint_title, R.string.threat_inconsistent_build_fingerprint_desc)
    "DEBUGGER_ATTACHED" -> ThreatCopy(R.string.threat_debugger_attached_title, R.string.threat_debugger_attached_desc)
    "DEBUG_ENVIRONMENT_ACTIVE" -> ThreatCopy(R.string.threat_debug_environment_active_title, R.string.threat_debug_environment_active_desc)
    "PROPERTY_AREA_HOLE_DETECTED" -> ThreatCopy(R.string.threat_property_area_hole_detected_title, R.string.threat_property_area_hole_detected_desc)
    "WIDEVINE_DRM_DEGRADED" -> ThreatCopy(R.string.threat_widevine_drm_degraded_title, R.string.threat_widevine_drm_degraded_desc)
    "TRICKY_STORE_ARTIFACT_DETECTED" -> ThreatCopy(R.string.threat_tricky_store_artifact_detected_title, R.string.threat_tricky_store_artifact_detected_desc)
    "KERNEL_POINTERS_EXPOSED" -> ThreatCopy(R.string.threat_kernel_pointers_exposed_title, R.string.threat_kernel_pointers_exposed_desc)
    "INSECURE_BOOT_STATE" -> ThreatCopy(R.string.threat_insecure_boot_state_title, R.string.threat_insecure_boot_state_desc)
    "PROCESS_ENVIRONMENT_TAMPERED" -> ThreatCopy(R.string.threat_process_environment_tampered_title, R.string.threat_process_environment_tampered_desc)
    "PROPERTY_SPOOF_DETECTED" -> ThreatCopy(R.string.threat_property_spoof_detected_title, R.string.threat_property_spoof_detected_desc)
    "HARDWARE_ATTESTATION_FAILED" -> ThreatCopy(R.string.threat_hardware_attestation_failed_title, R.string.threat_hardware_attestation_failed_desc)
    "PROCESS_PRIVILEGE_ANOMALY" -> ThreatCopy(R.string.threat_process_privilege_anomaly_title, R.string.threat_process_privilege_anomaly_desc)
    "APK_SIGNATURE_TAMPERED" -> ThreatCopy(R.string.threat_apk_signature_tampered_title, R.string.threat_apk_signature_tampered_desc)
    "PACKAGE_MANAGER_HOOKED" -> ThreatCopy(R.string.threat_package_manager_hooked_title, R.string.threat_package_manager_hooked_desc)

    else -> null
}
