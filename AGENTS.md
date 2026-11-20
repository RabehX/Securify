# Securify — Engineering Guidelines

Architecture, conventions, and verification commands for contributors and coding agents.

## 1. Overview

Securify is an open-source Android root, tampering, and Play Integrity checker:

- **On-Device Security Checks:** Five `SecurityDomain` categories backed by `io.github.rabehx:rei`:
  - `Root`: KernelSU, Magisk, APatch, SUSFS, `su` binaries, abnormal mounts
  - `Injection`: inline/GOT/PLT hooks, Zygote memory tampering
  - `Framework`: Zygisk, LSPosed, EdXposed, Frida artifacts
  - `Emulator`: QEMU, hypervisor traps, virtual GPUs, AVD artifacts
  - `Integrity`: seccomp, active debuggers, SELinux, Widevine
- **Play Integrity API:** Standard token requests verified over HTTPS against a configured backend.
- **UI:** Jetpack Compose, Material 3 Expressive, Haze 2.1 backdrops, AMOLED dark mode, English + Arabic (RTL).
- **Flavors:**
  - `foss` (default): zero ads, zero telemetry, zero Play Ads / UMP / Firebase SDKs.
  - `play`: Google Play edition with AdMob, UMP consent, and opt-in Firebase Crashlytics & Analytics.

## 2. Stack

| Area | Technology |
| :--- | :--- |
| Language | Kotlin 2.4+ (K2) |
| UI | Jetpack Compose 1.13, Material 3 Expressive 1.5, Haze 2.1 |
| Navigation | AndroidX Navigation 3 (`androidx.navigation3`) |
| DI | Dagger Hilt 2.60+ |
| Storage | DataStore Core + ProtoBuf (`kotlinx.serialization.protobuf`) |
| Network | Retrofit 3 + OkHttp 5 (`:core:network`) |
| Detection | `io.github.rabehx:rei` |
| Build | AGP 9.5+, Gradle 9.9+, `libs.versions.toml`, composite `build-logic` |
| Shrinking | R8 Full Mode (`optimization {}`) |
| SDK | `minSdk = 26`, `compileSdk = 37.2`, `targetSdk = 37` |

## 3. Modules & Boundaries

```text
Securify/
├── build-logic/        # Convention plugins
├── app/                # Entry point, Navigation 3 host, features (home, settings), flavors
├── baselineprofile/    # Baseline Profile generator & startup Macrobenchmark
└── core/
    ├── model/          # Pure Kotlin JVM models (no Android deps)
    ├── data/           # Repositories, on-device scan wrapper, Play Integrity
    ├── datastore/      # ProtoBuf DataStore source
    ├── network/        # Retrofit API, OkHttp client, network DTOs
    ├── designsystem/   # Theme, typography, Material 3 Expressive components
    └── common/         # Coroutine dispatchers and application scope
```

Dependencies flow downward only: `:app` → `:core:data` → `:core:datastore` / `:core:network` → `:core:model`.

### Boundary Rules
- `:core:model` is plain JVM Kotlin with no Android or module dependencies.
- `:core:data` is the only data dependency for UI/ViewModels; never access DataStore, Retrofit, or Play Integrity directly from `:app`.
- `:core:datastore` and `:core:network` never depend on UI (`:core:designsystem`, Compose).
- `:core:designsystem` never depends on `:core:datastore` or `:core:network`.
- Ad & telemetry SDKs (`play-services-ads`, `user-messaging-platform`, Firebase) stay strictly in `:app` (`play` flavor only).
- Retrofit and OkHttp stay strictly in `:core:network`.
- MockK stays in `:app` unit tests; prefer fakes elsewhere.

### Layer Conventions
- Repositories expose an interface + `internal` implementation (`DefaultIntegrityRepository`, `ReiSecurityScanRepository`), bound in `core/data/di/DataModule.kt`.
- Data errors are typed sealed hierarchies (`IntegrityCheckResult`); the UI maps them to string resources.
- Features live in `app/.../feature/<name>/` with route + stateless `<Name>Screen`, `<Name>ViewModel`, `<Name>UiState`, and Navigation 3 entry in `navigation/`. Features never import each other.

## 4. Coding Standards

- **Compose only:** No XML layouts except native ad views isolated in `app/src/play/`. Reuse primitives from `io.github.rabehx.securify.core.designsystem.component.*` and respect edge-to-edge insets (`Scaffold`, `WindowInsets.safeDrawing`, `Modifier.imePadding()`).
- **State & Concurrency:** Expose immutable `StateFlow<T>` from ViewModels (`stateIn(..., WhileSubscribed(5_000), ...)` or Kotlin 2.4 explicit backing fields). Never pass `Activity`, `Context`, or `Resources` into a ViewModel. Collect with `collectAsStateWithLifecycle()`. Inject dispatchers (`@IoDispatcher`, `@DefaultDispatcher`); never use `GlobalScope`.
- **Flavor Isolation:** `main` declares contracts (`Ads` via `@BindsOptionalOf`, `AppInitializer` via `@Multibinds` in `di/FlavorModule.kt`). `app/src/play/` implements and binds them in `di/PlayModule.kt`. There is no `app/src/foss/`. A `foss` release APK must contain zero `com.google.android.gms.ads`, `com.google.android.ump`, or `com.google.firebase` classes. Flavors are defined once in `build-logic/src/main/kotlin/SecurifyFlavor.kt`.
- **Strings:** Zero hardcoded user-facing text. Every string in `app/src/main/res/values/strings.xml` must have an Arabic counterpart in `app/src/main/res/values-ar/strings.xml`.
- **Secrets:** Never commit `*.keystore`, `keystore.properties`, `admob.properties`, `.env*`, `service-account.json`, `local.properties`, or `google-services.json`.

## 5. Verification Commands

```bash
# Assemble debug APKs
./gradlew :app:assembleFossDebug --no-daemon
./gradlew :app:assemblePlayDebug --no-daemon

# Unit tests across all modules and both flavors
./gradlew testFossDebugUnitTest testPlayDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest --no-daemon

# Compose screenshot tests
./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest --no-daemon

# R8 analysis
./gradlew :app:analyzeFossReleaseR8Config :app:analyzePlayReleaseR8Config --no-daemon

# Android Lint
./gradlew :app:lintFossRelease --no-daemon

# Baseline Profile (connected device: Android 13+ or rooted)
./gradlew :app:generateBaselineProfile --no-daemon
./gradlew :baselineprofile:connectedFossBenchmarkReleaseAndroidTest --no-daemon
```

## 6. Commits

Use Conventional Commits v1.0.0 (`<type>(<optional scope>): <imperative description>`): `feat`, `fix`, `docs`, `refactor`, `test`, `build`, `ci`, `chore`.
