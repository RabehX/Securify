# Securify coding rules

Rules and commands for contributors. For setup, see [CONTRIBUTING.md](CONTRIBUTING.md). For the reasons behind the design, see [ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Project

Securify is an Android app that checks for root, tampering, hardware key attestation, and Play Integrity. It uses Kotlin, Jetpack Compose, Material 3 Expressive, Navigation 3, and Hilt. Versions are in `gradle/libs.versions.toml`.

There are two flavors:

- `foss` (default): GitHub and Obtainium. No ads, telemetry, or Google SDKs.
- `play`: Google Play. Adds Play Integrity, AdMob, UMP consent, and opt-in Firebase. Its source (`app/src/play/`) isn't in the public repository.

## Modules

```text
app/                # Entry point, navigation, features (home, settings), flavors
baselineprofile/    # Baseline Profile generator and startup benchmark
build-logic/        # Convention plugins and flavor list
core/
├── common/         # Coroutine dispatchers and application scope
├── data/           # Repositories, scan adapter, Play Integrity
├── datastore/      # Saved preferences
├── designsystem/   # Theme, typography, shared components
├── model/          # Plain Kotlin models
└── network/        # Play Integrity verification client
```

## Boundaries

- `:app` reaches data only through `:core:data`. Never use DataStore, Retrofit, or the scan engine directly from `:app`.
- `:core:model` is plain JVM Kotlin, with no Android or module dependencies.
- `:core:datastore` and `:core:network` never depend on UI.
- `:core:designsystem` never depends on `:core:datastore` or `:core:network`.
- Retrofit and OkHttp stay in `:core:network`.
- Google SDKs stay in the `play` flavor of `:app`. A `foss` release APK must contain no `com.google.android.gms`, `com.google.android.play`, `com.google.android.ump`, or `com.google.firebase` classes.
- Features don't import each other.

## Code

**Structure**

- Each feature lives in `app/.../feature/<name>/` with a route, a stateless `<Name>Screen`, a `<Name>ViewModel`, a `<Name>UiState`, and a Navigation 3 entry in `navigation/`.
- Repositories are an interface plus an `internal` implementation, bound in `core/data/di/DataModule.kt`.
- Data errors are sealed types (`IntegrityCheckResult`, `HardwareAttestationResult`). The UI maps them to strings.

**Compose**

- No XML layouts, except native ad views in `app/src/play/`.
- Reuse components from `io.github.rabehx.securify.core.designsystem.component`.
- Handle edge-to-edge insets.

**State and coroutines**

- Expose immutable `StateFlow` from ViewModels, using `stateIn(..., WhileSubscribed(5_000), ...)` or explicit backing fields. Collect it with `collectAsStateWithLifecycle()`.
- Never pass `Activity`, `Context`, or `Resources` into a ViewModel.
- Inject dispatchers (`@IoDispatcher`, `@DefaultDispatcher`). Never use `GlobalScope`.

**Flavors**

- `main` declares optional contracts in `di/FlavorModule.kt`, and `app/src/play/` binds them. There is no `app/src/foss/`.
- Flavors are defined once, in `build-logic/src/main/kotlin/SecurifyFlavor.kt`.

**Text**

- Never hardcode text that users see.
- Every string in `values/strings.xml` also needs an entry in `values-ar/strings.xml` and `values-pt-rBR/strings.xml`.

**Tests**

- Prefer fakes. Use MockK only in `:app` unit tests.

**Style**

- Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html): 4 spaces for Kotlin, 2 for XML, YAML, and TOML.

## Secrets

Never commit `*.keystore`, `keystore.properties`, `admob.properties`, `.env*`, `service-account.json`, `local.properties`, or `google-services.json`.

## Commands

```bash
# Build
./gradlew :app:assembleFossDebug --no-daemon

# Unit tests
./gradlew testFossDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest --no-daemon

# Screenshot tests
./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest --no-daemon

# Lint
./gradlew :app:lintFossRelease --no-daemon

# R8 analysis
./gradlew :app:analyzeFossReleaseR8Config --no-daemon

# Baseline Profile (needs a connected device with Android 13+ or root)
./gradlew :app:generateBaselineProfile --no-daemon
./gradlew :baselineprofile:connectedFossBenchmarkReleaseAndroidTest --no-daemon
```

With the private `play` source, also run:

```bash
./gradlew :app:assemblePlayDebug testPlayDebugUnitTest :app:analyzePlayReleaseR8Config --no-daemon
```

## Before you finish

- Run the unit tests, screenshot tests, and lint, and fix what fails.
- Add or update tests for the code you change.
- If users will notice the change, add a line under `Unreleased` in `CHANGELOG.md`. Describe what changed for them, not the commit.

## Commits

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/): `<type>(<optional scope>): <imperative description>`, where the type is `feat`, `fix`, `docs`, `refactor`, `test`, `build`, `ci`, or `chore`.
