## Description

<!-- Summarize the problem solved or feature added. -->

Closes #<!-- issue number if applicable -->

## Type of Change

- [ ] Bug fix
- [ ] Feature
- [ ] Refactoring
- [ ] UI / Design System
- [ ] Documentation / Localization
- [ ] Build / CI / Dependencies

## Verification Checklist

- [ ] Code follows [AGENTS.md](AGENTS.md) and [CONTRIBUTING.md](CONTRIBUTING.md).
- [ ] Unit tests pass (`./gradlew testFossDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest --no-daemon`).
- [ ] Lint passes (`./gradlew :app:lintFossRelease --no-daemon`).
- [ ] Screenshot tests pass (`./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest --no-daemon`).
- [ ] Any new user-facing strings exist in `app/src/main/res/values/strings.xml`, `app/src/main/res/values-ar/strings.xml`, and `app/src/main/res/values-pt-rBR/strings.xml`.
- [ ] Commits follow Conventional Commits v1.0.0.

## Visual Changes (UI only)

| Before | After |
| :---: | :---: |
| *(Screenshot)* | *(Screenshot)* |
