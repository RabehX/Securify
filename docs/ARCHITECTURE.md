# Securify Architecture

Securify uses a layered, unidirectional architecture sized for a two-screen Android app.

## Module Graph

Dependencies flow downward. Gradle enforces core module boundaries; package structure and Navigation 3 entry points keep features separate.

```mermaid
flowchart TD
    App[":app<br/>Navigation 3 host · features · flavors · platform bindings"]
    Data[":core:data<br/>Repositories · native scan adapter · Play Integrity"]
    Design[":core:designsystem<br/>Material 3 Expressive · Haze · haptics"]
    Common[":core:common<br/>Coroutine dispatchers &amp; app scope"]
    Datastore[":core:datastore<br/>ProtoBuf DataStore"]
    Network[":core:network<br/>Retrofit 3 · OkHttp 5 · DTOs"]
    Model[":core:model<br/>Pure Kotlin JVM models"]
    Profile[":baselineprofile<br/>Baseline Profile &amp; Startup Macrobenchmark"]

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
    Network --> Model
    Design --> Model
```

### Module Rules

| Module | Responsibility | Forbidden Dependencies |
| --- | --- | --- |
| `:core:model` | Pure Kotlin JVM types (`UserData`, `ScanReport`, `Threat`, `ThreatSeverity`, `IntegrityVerdict`, `HardwareAttestation`) | Android SDK, Compose, Hilt, any other module |
| `:core:common` | Injected `@IoDispatcher`, `@DefaultDispatcher`, `@ApplicationScope` | UI, DataStore, Network |
| `:core:datastore` | ProtoBuf-serialized `UserPreferences` via DataStore Core | UI, Network, `:core:data` |
| `:core:network` | Retrofit 3 and OkHttp 5 HTTPS-only verification client and DTOs | UI, DataStore, `:core:data` |
| `:core:data` | Repository interfaces and `internal` implementations, native scan adapter, Play Integrity token flow | Compose, AppCompat/UI frameworks, Ads, Firebase |
| `:core:designsystem` | Theme, typography, Material 3 Expressive components, Haze backdrops | DataStore, Network, Data repositories |
| `:app` | Entrypoint, Navigation 3 `SecurifyNavDisplay`, `feature/home`, `feature/settings`, `play` flavor bindings, AppCompat locale binding | Direct Retrofit, DataStore, or native engine imports |

---

## Design Decisions

### 1. No `:core:domain` Module
Per Android's [Guide to App Architecture](https://developer.android.com/topic/architecture), a UseCase layer is optional and useful when multiple ViewModels share complex business logic. Securify does not have duplicated multi-repository logic, so ViewModels call `:core:data` repository interfaces directly.

### 2. Feature Packages Inside `:app`
Securify has two screens (`feature/home` and `feature/settings`). Each feature holds its own stateless `<Name>Screen`, route entrypoint, `<Name>ViewModel`, `<Name>UiState`, local components, and Navigation 3 `EntryProviderScope` extension (`homeEntry`, `settingsEntry`), without importing the other feature. Keeping both in `:app` avoids extra Gradle module overhead while leaving a clean boundary if the project grows.

### 3. Flavor Isolation (`foss` and `play`)
`src/main` and `:core:data` declare optional Hilt bindings:
- `@BindsOptionalOf abstract fun optionalAds(): Ads` (injected as `Optional<Ads>`)
- `@BindsOptionalOf abstract fun optionalIntegrityTokenProvider(): IntegrityTokenProvider` (injected as `Optional<IntegrityTokenProvider>`)
- `@Multibinds abstract fun appInitializers(): Set<AppInitializer>`

`src/play/` provides `PlayAds`, `PlayIntegrityTokenProvider`, and `FirebaseInitializer` in `PlayModule.kt`. There is no `src/foss/` directory. `foss` release builds exclude all GMS, Play Integrity, AdMob, UMP, and Firebase classes, omit `DEPENDENCY_INFO_BLOCK`, and use `SecurityScanRepository` for offline `TEE` / `StrongBox` hardware verification. CI and release workflows verify DEX isolation, 16 KB ELF/ZIP alignment, and Sigstore SLSA provenance.

### 4. Platform Bindings Outside `:core:data`
`LanguageRepository` is defined in `:core:data`, while `AppCompatLanguageRepository` lives in `:app` (`platform/AppCompatLanguageRepository.kt`, bound in `di/PlatformModule.kt`) because `AppCompatDelegate.setApplicationLocales` depends on AndroidX AppCompat. This keeps `:core:data` free of UI framework dependencies.

### 5. Native Detection Adapter Isolation & Fail-Closed Behavior
Only the `SecurityScanRepository` implementation in `:core:data` accesses the native detection engine:
- Full scans execute in a single pass (`scanAll()`) covering all five security domains and Hardware Key Attestation together.
- Single-row refreshes query either one `SecurityDomain` or standalone Hardware Key Attestation.
- Any indeterminate verdict fails closed into an error state instead of reporting a clean result.
- Confirmed active threats map to `ScanReport.threats`; non-blocking policy and environment notices map to `ScanReport.advisories`. `:app` maps all 60 threat codes to localized titles and descriptions in `ThreatStrings.kt`.

### 6. State Management, Adaptive Layout & Accessibility
- **Startup theme (`MainActivityViewModel`)**: Uses `SharingStarted.Eagerly` so ProtoBuf DataStore loads before `setContent`, keeping splash hold short via `MainActivityUiState.shouldKeepSplashScreen()`.
- **Settings state (`SettingsViewModel`)**: Combines repository flows with `SharingStarted.WhileSubscribed(5_000)`.
- **Home state (`HomeViewModel`)**: Uses Kotlin 2.4 explicit backing fields (`val uiState: StateFlow<HomeUiState> field = MutableStateFlow(...)`) collected with `collectAsStateWithLifecycle()`.
- **RTL Navigation**: `SecurifyNavDisplay` mirrors horizontal transitions based on `LocalLayoutDirection` so forward, back, and predictive back gestures match both LTR and Arabic RTL.
- **Large screens**: `AppScaffold` constrains single-pane width to `640.dp` (`BottomSheetDefaults.SheetMaxWidth`) on tablets, foldables, and landscape viewports, while `HomeScreen` adapts FAB placement using `currentWindowAdaptiveInfoV2()`.
- **Accessibility**: Screen and section titles carry heading semantics, `OverviewCard` uses `LiveRegionMode.Polite` with merged descendants for TalkBack updates, and Play Integrity rows expose explicit `stateDescription` values (`Passed` / `Not met`).

---

## Testing & Verification

1. **JVM Unit Tests (`MainDispatcherRule`, `Fake*Repository`)**: Cover repositories, mappers, ViewModels, Markdown formatting, and localization coverage for all 60 threat codes (`ThreatStringsTest`).
2. **Compose UI Tests (`app/src/androidTest`)**: Cover scan flows, domain detail sheets, Play Integrity breakdowns, error retries, and flavor-specific settings.
3. **Compose Screenshot Tests (`@PreviewTest`)**: Validate light/dark/AMOLED themes, detail sheets, Arabic RTL, and tablet layouts in CI.
4. **Static & Binary Checks**: Android Lint (`lintFossRelease`), R8 Full Mode (`optimization { enable = true }`), 16 KB alignment checks, and automated checks that `fossRelease` contains no GMS, Play, UMP, or Firebase bytecode.
5. **Startup Performance**: Baseline Profile generation and cold-start Macrobenchmark in `:baselineprofile`.
