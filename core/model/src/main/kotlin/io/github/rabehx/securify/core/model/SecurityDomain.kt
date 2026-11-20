package io.github.rabehx.securify.core.model

/** An area of the device that is scanned independently for tampering. */
enum class SecurityDomain {
    Root,
    Injection,
    Framework,
    Emulator,
    Integrity,
}
