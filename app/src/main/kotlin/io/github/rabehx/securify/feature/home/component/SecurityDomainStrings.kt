package io.github.rabehx.securify.feature.home.component

import androidx.annotation.StringRes
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.model.SecurityDomain

@get:StringRes
internal val SecurityDomain.titleRes: Int
    get() = when (this) {
        SecurityDomain.Root -> R.string.domain_root
        SecurityDomain.Injection -> R.string.domain_injection
        SecurityDomain.Framework -> R.string.domain_framework
        SecurityDomain.Emulator -> R.string.domain_emulator
        SecurityDomain.Integrity -> R.string.domain_integrity
    }

@get:StringRes
internal val SecurityDomain.descriptionRes: Int
    get() = when (this) {
        SecurityDomain.Root -> R.string.domain_root_desc
        SecurityDomain.Injection -> R.string.domain_injection_desc
        SecurityDomain.Framework -> R.string.domain_framework_desc
        SecurityDomain.Emulator -> R.string.domain_emulator_desc
        SecurityDomain.Integrity -> R.string.domain_integrity_desc
    }
