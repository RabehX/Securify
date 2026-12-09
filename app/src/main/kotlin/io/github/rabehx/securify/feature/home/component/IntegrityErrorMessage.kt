package io.github.rabehx.securify.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.data.model.IntegrityError
import io.github.rabehx.securify.core.data.model.PlayIntegrityFailure

/** A message that tells the user why the Play Integrity check failed. */
@Composable
internal fun IntegrityError.message(): String = when (this) {
    IntegrityError.NotAvailable -> stringResource(R.string.integrity_error_not_available)
    IntegrityError.ServerNotConfigured -> stringResource(R.string.integrity_error_api_url_unconfigured)
    IntegrityError.InsecureServerUrl -> stringResource(R.string.integrity_error_insecure_url)
    IntegrityError.CloudProjectNotConfigured -> stringResource(R.string.integrity_error_cloud_project_unconfigured)
    IntegrityError.EmptyResponse -> stringResource(R.string.integrity_error_empty_response)
    IntegrityError.VerificationMismatch -> stringResource(R.string.integrity_error_verification_mismatch)
    is IntegrityError.Http -> stringResource(R.string.integrity_error_http_failed, code, details)
    is IntegrityError.Server -> message
    is IntegrityError.Unexpected -> stringResource(R.string.integrity_error_generic, message)
    is IntegrityError.PlayIntegrity -> {
        val (name, help) = failure.texts()
        if (help == null) {
            stringResource(R.string.integrity_error_prefix_short, stringResource(name), code)
        } else {
            stringResource(R.string.integrity_error_prefix, stringResource(name), code, stringResource(help))
        }
    }
}

/** String resources for the short name of each failure, and a hint on how to fix it when there is one. */
private fun PlayIntegrityFailure.texts(): Pair<Int, Int?> = when (this) {
    PlayIntegrityFailure.ApiNotAvailable -> R.string.integrity_code_api_not_available to R.string.integrity_help_api_not_available
    PlayIntegrityFailure.PlayStoreNotFound -> R.string.integrity_code_play_store_not_found to R.string.integrity_help_play_store_not_found
    PlayIntegrityFailure.NetworkError -> R.string.integrity_code_network_error to R.string.integrity_help_network_error
    PlayIntegrityFailure.AppNotInstalled -> R.string.integrity_code_app_not_installed to R.string.integrity_help_app_not_installed
    PlayIntegrityFailure.PlayServicesNotFound -> R.string.integrity_code_play_services_not_found to R.string.integrity_help_play_services_not_found
    PlayIntegrityFailure.AppUidMismatch -> R.string.integrity_code_uid_mismatch to R.string.integrity_help_uid_mismatch
    PlayIntegrityFailure.TooManyRequests -> R.string.integrity_code_too_many_requests to R.string.integrity_help_too_many_requests
    PlayIntegrityFailure.CannotBindToService -> R.string.integrity_code_cannot_bind to R.string.integrity_help_cannot_bind
    PlayIntegrityFailure.GoogleServerUnavailable -> R.string.integrity_code_server_unavailable to R.string.integrity_help_server_unavailable
    PlayIntegrityFailure.PlayStoreVersionOutdated -> R.string.integrity_code_play_store_outdated to R.string.integrity_help_play_store_outdated
    PlayIntegrityFailure.PlayServicesVersionOutdated -> R.string.integrity_code_play_services_outdated to R.string.integrity_help_play_services_outdated
    PlayIntegrityFailure.CloudProjectNumberIsInvalid -> R.string.integrity_code_cloud_project_invalid to R.string.integrity_help_cloud_project_invalid
    PlayIntegrityFailure.RequestHashTooLong -> R.string.integrity_code_request_hash_too_long to R.string.integrity_help_request_hash_too_long
    PlayIntegrityFailure.ClientTransientError -> R.string.integrity_code_client_transient to R.string.integrity_help_client_transient
    PlayIntegrityFailure.IntegrityTokenProviderInvalid -> R.string.integrity_code_token_provider_invalid to R.string.integrity_help_token_provider_invalid
    PlayIntegrityFailure.InternalError -> R.string.integrity_code_internal_error to R.string.integrity_help_internal_error
    PlayIntegrityFailure.Unknown -> R.string.integrity_code_unknown to null
}
