# Securify architecture

Securify is a small app with two screens, so its architecture stays small too: data flows one way, and dependencies only point downward.

- [Modules](#modules)
- [How a scan works](#how-a-scan-works)
- [Design decisions](#design-decisions)
- [UI](#ui)
- [Tests and checks](#tests-and-checks)

For coding rules and commands, see [AGENTS.md](../AGENTS.md).

## Modules

Gradle enforces the boundaries between core modules. Inside `:app`, packages and Navigation 3 entries keep features separate.

```mermaid
flowchart TD
    App[":app<br/>Navigation 3 host · features · flavors · platform bindings"]
    Data[":core:data<br/>Repositories · native scan adapter · Play Integrity"]
    Design[":core:designsystem<br/>Material 3 Expressive · Haze · haptics"]
    Common[":core:common<br/>Dispatchers &amp; app scope"]
    Datastore[":core:datastore<br/>ProtoBuf DataStore"]
    Network[":core:network<br/>Retrofit 3 · OkHttp 5 · DTOs"]
    Model[":core:model<br/>Pure Kotlin JVM models"]
    Profile[":baselineprofile<br/>Baseline Profile &amp; startup benchmark"]

    App --> Data
    App --> Design
    App --> Common
    Profile -.-> App
    Data --> Datastore
    Data --> Network
    Data --> Common
    Data --> Model
    Datastore --> Common
    Datastore --> Model
```

| Module | What it holds | Must not depend on |
| --- | --- | --- |
| `:app` | Entry point, navigation, `feature/home`, `feature/settings`, flavor and platform bindings | Retrofit, DataStore, or the scan engine directly |
| `:core:data` | Repositories, scan adapter, Play Integrity token flow | Compose, AppCompat, ads, Firebase |
| `:core:datastore` | `UserPreferences`, stored as ProtoBuf in DataStore | UI, network, `:core:data` |
| `:core:network` | HTTPS-only verification client and its DTOs | UI, DataStore, `:core:data` |
| `:core:designsystem` | Theme, typography, shared components, backdrops | DataStore, network, repositories |
| `:core:common` | `@IoDispatcher`, `@DefaultDispatcher`, `@ApplicationScope` | UI, DataStore, network |
| `:core:model` | Plain Kotlin types, such as `ScanReport`, `Threat`, and `HardwareAttestation` | Android, Compose, Hilt, any other module |

## How a scan works

The detection engine is a separate library, Rei. Only `ReiSecurityScanRepository` in `:core:data` calls it.

1. **Full scan:** `scanAll()` checks every `SecurityDomain` and hardware key attestation in a single pass.
2. **Single refresh:** one row refreshes either one `SecurityDomain` or hardware key attestation.
3. **Results:** active threats go to `ScanReport.threats`. Policy and environment notices go to `ScanReport.advisories`.
4. **Text:** `ThreatStrings.kt` in `:app` maps every threat code to a translated title and description.

If the engine can't reach a verdict, the scan fails with an error. It never reports a clean result it isn't sure about.

## Design decisions

### No domain module

Android's [guide to app architecture](https://developer.android.com/topic/architecture) makes the domain layer optional. It helps when several ViewModels share complex logic, and Securify has none of that. ViewModels call the `:core:data` interfaces directly.

### Features stay in `:app`

There are only two features, `home` and `settings`. Each one has its own screen, ViewModel, UI state, and Navigation 3 entry, and neither imports the other. This avoids extra Gradle modules and still leaves a clean boundary if the app grows.

### Flavors use optional bindings

`main` and `:core:data` declare what a flavor may provide:

- `optionalAds()` for `Ads`
- `optionalIntegrityTokenProvider()` for `IntegrityTokenProvider`
- `appInitializers()` for startup work

The `play` flavor binds `PlayAds`, `PlayIntegrityTokenProvider`, and `FirebaseInitializer` in `PlayModule.kt`. That source set isn't in the public repository.

The `foss` flavor binds nothing, so there is no `src/foss/`. Its release builds contain no Google Play services, Play Integrity, AdMob, UMP, or Firebase classes.

### Platform code stays out of `:core:data`

`LanguageRepository` is defined in `:core:data`, but `AppCompatLanguageRepository` lives in `:app`, because changing the app language needs AppCompat. This keeps UI frameworks out of the data layer.

## UI

- **Startup:** `MainActivityViewModel` loads preferences eagerly, so the theme is ready before the first frame and the splash screen stays short.
- **State:** `HomeViewModel` uses explicit backing fields. `SettingsViewModel` combines repository flows with `WhileSubscribed(5_000)`. Screens collect with `collectAsStateWithLifecycle()`.
- **Large screens:** content is limited to a readable width. On expanded windows, `HomeScreen` shows two panes.
- **Right-to-left:** `SecurifyNavDisplay` mirrors its transitions, including predictive back, for Arabic.
- **Accessibility:** titles are marked as headings, `OverviewCard` announces updates to TalkBack, and Play Integrity rows describe their state.

## Tests and checks

| Type | What it covers |
| --- | --- |
| Unit tests | Repositories, mappers, ViewModels, Markdown reports, and text for every threat code |
| Compose UI tests | Scans, detail sheets, Play Integrity results, retries, and settings |
| Screenshot tests | Light, dark, and AMOLED themes, detail sheets, Arabic, and tablets |
| Build checks | Lint, R8 full mode, 16 KB alignment, and no Google classes in `foss` |
| Startup | Baseline Profile and cold-start benchmark in `:baselineprofile` |

CI runs the unit tests, screenshot tests, and build checks. Releases also get [SLSA build provenance](https://docs.github.com/en/actions/concepts/security/artifact-attestations).
