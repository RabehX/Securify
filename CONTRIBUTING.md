# Contributing to Securify

Contributions, bug reports, and translations are welcome. Securify is licensed under **GPLv3** ([LICENSE](LICENSE)).

Read [AGENTS.md](AGENTS.md) before making architectural changes so module boundaries and flavor rules stay intact.

## Setup

- **JDK**: 25 (Eclipse Temurin recommended)
- **Android SDK**: `compileSdk = 37.2`, `targetSdk = 37`, `minSdk = 26`
- **GitHub Packages**: Provide `gpr.user` and `gpr.key` in `local.properties` (or `GITHUB_ACTOR` and `GITHUB_TOKEN` in your environment), or use a local Maven artifact in `~/.m2` to resolve hosted native dependencies.

## Build & Verify

```bash
git clone https://github.com/RabehX/Securify.git
cd Securify

# Build debug APK (foss)
./gradlew :app:assembleFossDebug --no-daemon

# Run unit tests
./gradlew testFossDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest --no-daemon

# Run Compose screenshot validation and Lint
./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest --no-daemon
./gradlew :app:lintFossRelease --no-daemon
```

The Google Play source set (`app/src/play/`) and its private config files (`google-services.json`, `admob.properties`) are excluded from the public repository. Contributors build and test against the default `foss` flavor.

## Conventions

- Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html) (`4`-space indentation for Kotlin, `2`-space for XML, YAML, and TOML).
- Put all user-facing strings in `app/src/main/res/values/strings.xml` and add matching entries in `app/src/main/res/values-ar/strings.xml` and `app/src/main/res/values-pt-rBR/strings.xml`.
- Use [Conventional Commits v1.0.0](https://www.conventionalcommits.org/): `feat`, `fix`, `docs`, `refactor`, `test`, `build`, `ci`, `chore`.

## Pull Requests

1. Branch from `master` (for example, `feature/...` or `fix/...`).
2. Keep module boundaries intact (see [AGENTS.md](AGENTS.md)).
3. Run unit tests, screenshot validation, and `:app:lintFossRelease` before opening a PR.
4. Include before/after screenshots for UI changes.
