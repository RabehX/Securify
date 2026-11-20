# Contributing to Securify

Contributions, bug reports, and translations are welcome. Securify is licensed under **GPLv3** ([LICENSE](LICENSE)).

For module layout, architectural boundaries, and flavor-isolation rules, read [AGENTS.md](AGENTS.md) first.

## Setup

- **JDK:** 25 (e.g., Eclipse Temurin 25)
- **Android SDK:** `compileSdk = 37.2`, `targetSdk = 37`, `minSdk = 26`

## Build & Verify

```bash
git clone https://github.com/RabehX/Securify.git
cd Securify

# Build debug APK (foss)
./gradlew :app:assembleFossDebug --no-daemon

# Run all unit tests
./gradlew testFossDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest --no-daemon

# Run Compose screenshot validation & Lint
./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest --no-daemon
./gradlew :app:lintFossRelease --no-daemon
```

> Note: The private Google Play source set (`app/src/play/`) and its config (`google-services.json`, `admob.properties`) are gitignored from the public repository — contributors build and verify against the default `foss` flavor. Resolving `io.github.rabehx:rei` requires either a local Maven artifact or `gpr.user`/`gpr.key` (`GITHUB_ACTOR`/`GITHUB_TOKEN`).

## Conventions

- Follow official [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html) (`4`-space Kotlin indent, `2`-space XML/YAML/TOML).
- Put all user-facing strings in `app/src/main/res/values/strings.xml` and mirror them in `app/src/main/res/values-ar/strings.xml`.
- Follow [Conventional Commits v1.0.0](https://www.conventionalcommits.org/): `feat`, `fix`, `docs`, `refactor`, `test`, `build`, `ci`, `chore`.

## Pull Requests

1. Branch from `master` (`feature/...` or `fix/...`).
2. Keep modular boundaries intact (see [AGENTS.md](AGENTS.md)).
3. Run unit tests, screenshot validation, and `:app:lintFossRelease` before opening a PR.
4. Attach before/after screenshots for UI changes.
