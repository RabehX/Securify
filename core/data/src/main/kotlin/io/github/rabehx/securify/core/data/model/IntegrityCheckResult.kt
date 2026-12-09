package io.github.rabehx.securify.core.data.model

import io.github.rabehx.securify.core.model.IntegrityVerdict

sealed interface IntegrityCheckResult {
    data class Success(val verdict: IntegrityVerdict) : IntegrityCheckResult
    data class Failure(val error: IntegrityError) : IntegrityCheckResult
}

sealed interface IntegrityError {
    data object NotAvailable : IntegrityError
    data object ServerNotConfigured : IntegrityError
    data object InsecureServerUrl : IntegrityError
    data object CloudProjectNotConfigured : IntegrityError
    data class PlayIntegrity(val failure: PlayIntegrityFailure, val code: Int) : IntegrityError
    data class Http(val code: Int, val details: String) : IntegrityError
    data object EmptyResponse : IntegrityError
    data object VerificationMismatch : IntegrityError
    data class Server(val message: String) : IntegrityError
    data class Unexpected(val message: String) : IntegrityError
}

enum class PlayIntegrityFailure {
    ApiNotAvailable,
    PlayStoreNotFound,
    NetworkError,
    AppNotInstalled,
    PlayServicesNotFound,
    AppUidMismatch,
    TooManyRequests,
    CannotBindToService,
    GoogleServerUnavailable,
    PlayStoreVersionOutdated,
    PlayServicesVersionOutdated,
    CloudProjectNumberIsInvalid,
    RequestHashTooLong,
    ClientTransientError,
    IntegrityTokenProviderInvalid,
    InternalError,
    Unknown,
}
