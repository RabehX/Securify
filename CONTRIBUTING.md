# Contributing to Securify

Bug reports, translations, and code are all welcome. By taking part, you agree to the [code of conduct](CODE_OF_CONDUCT.md).

- [Report a bug or suggest an idea](#report-a-bug-or-suggest-an-idea)
- [Translate the app](#translate-the-app)
- [Set up the project](#set-up-the-project)
- [Build and test](#build-and-test)
- [Open a pull request](#open-a-pull-request)

## Report a bug or suggest an idea

[Open an issue](https://github.com/RabehX/Securify/issues/new/choose) and fill in the form. For a wrong scan result, tap **Share Report** in the app and paste the report into the form.

Report vulnerabilities [privately](SECURITY.md), not in an issue.

## Translate the app

English text is in `app/src/main/res/values/strings.xml`.

**To fix a translation,** edit the file for that language:

- Arabic: `app/src/main/res/values-ar/strings.xml`
- Brazilian Portuguese: `app/src/main/res/values-pt-rBR/strings.xml`

**To add a language:**

1. Copy the English file to `app/src/main/res/values-<language>/strings.xml`.
2. Translate the text. Leave the names and placeholders such as `%1$s` as they are.
3. Open a pull request. The language also has to be added to the in-app list, and you can ask for help with that there.

## Set up the project

> [!IMPORTANT]
> The scan engine, Rei, isn't public yet. Without access to its package, the project doesn't build. You can still help with translations, docs, and bug reports.

You need:

- **JDK 25**, for example Eclipse Temurin
- **Android SDK** with the `compileSdk` version set in [`build-logic`](build-logic)
- **Access to Rei**, in one of these ways:
  - `gpr.user` and `gpr.key` in `local.properties`
  - `GITHUB_ACTOR` and `GITHUB_TOKEN` in your environment
  - A copy in your local Maven repository (`~/.m2`)

Never commit `local.properties` or any key.

## Build and test

```bash
git clone https://github.com/RabehX/Securify.git
cd Securify
./gradlew :app:assembleFossDebug
```

Run these checks before you open a pull request. CI runs them too:

```bash
# Unit tests
./gradlew testFossDebugUnitTest :core:data:testDebugUnitTest :core:datastore:testDebugUnitTest :core:network:testDebugUnitTest

# Screenshot tests
./gradlew :app:validateFossDebugScreenshotTest :core:designsystem:validateDebugScreenshotTest

# Lint
./gradlew :app:lintFossRelease
```

The source for the Google Play edition (`app/src/play/`) isn't in this repository, so build and test the `foss` edition.

## Open a pull request

1. Create a branch from `master`, such as `feature/...` or `fix/...`.
2. Follow the [coding rules](AGENTS.md). For larger changes, read the [architecture](docs/ARCHITECTURE.md) first.
3. Add new text to every language file.
4. If users will notice the change, add a line under `Unreleased` in the [changelog](CHANGELOG.md).
5. Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/), such as `fix: ...` or `feat: ...`.
6. For visual changes, include before and after screenshots.

Your contribution is licensed under [GPL-3.0](LICENSE), like the rest of the project.
