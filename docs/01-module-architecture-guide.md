# MagNex KMP module architecture

This guide documents the Gradle modules currently included in this repository. It is specific to this Kotlin Multiplatform project and does not prescribe Android-only base classes or APIs for common code.

## Module graph

```text
androidApp ─┐
            ├──> composeApp ───> feature:home
iosApp ─────┘        │          styling
                     │          shared ───> core
                     ├──> shared
                     ├──> styling
                     └──> core
```

| Module | Responsibility |
| --- | --- |
| `:core` | Platform-neutral `AppEnvironment` and validated `AppConfig`. |
| `:shared` | Reusable Ktor client setup and platform engines, SQLDelight schema/database/driver factory, platform information, and shared DI. It does not depend on feature or Compose UI modules. |
| `:feature:home` | Sample greeting feature: repository contract/implementation, immutable state, KMP ViewModel, Compose screen, Koin module, and tests. |
| `:styling` | Shared Compose Material theme honoring system light/dark mode. There are no bundled custom fonts or speculative component catalog. |
| `:composeApp` | Application composition and Koin module list. Its static Apple framework keeps the existing `Shared` identity for Xcode. |
| `:androidApp` | Android application, process startup, and `production`, `uat`, and `bvt` product flavors. |
| `iosApp` | SwiftUI application and Xcode project embedding `:composeApp`'s `Shared` framework. |

`shared -> core`; `feature:home -> shared, styling`; `composeApp -> feature:home, shared, styling, core`. Platform application entry points depend on `composeApp`. Do not add a dependency from infrastructure to a feature.

## Platform and application startup

Portable types and behavior live in `commonMain`. Ktor OkHttp and SQLDelight Android driver implementations are in `shared/src/androidMain`; Darwin and native SQLDelight implementations are in `shared/src/iosMain`. `AppConfig` rejects unknown environment identifiers and malformed base URL schemes.

Android flavor `BuildConfig` values are read in `MagNexApplication`, which starts Koin and supplies the Android SQLDelight driver before an Activity or composable is created. The iOS `mainViewController(environmentId, apiBaseUrl)` entry point receives values read from generated Info.plist keys, initializes Koin once, then creates the Compose controller. The Xcode build phase calls `:composeApp:embedAndSignAppleFrameworkForXcode`; the exported framework remains named `Shared`. The Xcode app target links the system `sqlite3` library required by SQLDelight's native driver.

The app composition root owns the list returned by `createAppModules`. `sharedModule()` and `homeModule` own registrations for their respective modules. Do not initialize Koin from a composable or hide duplicate initialization with mutable global state. Tests can construct a local Koin application from `createAppModules` and supply fake platform bindings.

## Adding a feature module

1. Add a useful KMP library under `feature/<name>` and include it as `:feature:<name>` in `settings.gradle.kts`. Keep the existing Android, `iosArm64`, and `iosSimulatorArm64` targets; use the version catalog for plugins and dependencies.
2. Give the feature direct dependencies only on the contracts/infrastructure and styling it imports. Keep its APIs, models, state, use cases, data sources, repository implementations, and Koin bindings within the feature unless another module genuinely consumes them.
3. Add a focused Koin module in the feature. Add `implementation(project(":feature:<name>"))` to `composeApp` and register the module in `createAppModules`.
4. Keep composables focused on rendering and forwarding actions. Use immutable `StateFlow` state, preserve coroutine cancellation, and test behavior with deterministic fakes rather than live services.
5. Add platform source sets only for actual platform-specific behavior. Do not place Android `Context`, AndroidX-only APIs, Android resources, or platform drivers in common source sets.

Not every feature needs data/domain/presentation layers. Avoid empty modules and generic base class hierarchies. `:core` is only for platform-neutral primitives with real consumers; feature-only behavior stays in its feature.

## Shared infrastructure and styling

`NetworkClient` is configured in `:shared` with Kotlinx JSON, explicit timeouts, an `Accept` header, non-2xx response failures, and environment-controlled info-level logging. The logging setup does not log headers or bodies. The engine is selected by platform source set. Common tests use Ktor `MockEngine` for serialization and HTTP error behavior; API base URLs in the repository are placeholders, and there is no live API or feature network repository yet.

SQLDelight schema and generated database live in `:shared`. The composition graph exposes the database through the platform-provided `SqlDriver`, but no current feature persists data. Add additive SQLDelight migrations and persistence tests when a real repository starts consuming it; never add a destructive fallback.

`MagnexTheme` in `:styling` selects Material light/dark colors from the system setting. Add app-wide tokens and truly reusable components there. Keep screen copy and feature-specific presentation in the feature. No custom font files are currently wired into the theme.

## Environment selection

Android has `production`, `uat`, and `bvt` flavor values. iOS xcconfig files set `ENVIRONMENT` and `API_BASE_URL`, which are included in Info.plist for the SwiftUI entry point. `Config.xcconfig` is an explicit production default; use the corresponding production/UAT/BVT config for each Xcode scheme. Missing or unsupported configuration fails explicitly. Do not put credentials in Gradle, xcconfig, or source.

## Build, test, and quality commands

```shell
./gradlew :core:allTests :shared:allTests :feature:home:allTests :composeApp:allTests
./gradlew :androidApp:assembleProductionDebug :androidApp:assembleUatDebug :androidApp:assembleBvtDebug
./gradlew :androidApp:assembleProductionRelease
./gradlew :composeApp:compileKotlinIosSimulatorArm64 :composeApp:compileKotlinIosArm64
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 :composeApp:linkDebugFrameworkIosArm64
./gradlew :androidApp:ktlintCheck :core:ktlintCheck :shared:ktlintCheck :feature:home:ktlintCheck :styling:ktlintCheck :composeApp:ktlintCheck
./gradlew :androidApp:detekt :core:detekt :shared:detekt :feature:home:detekt :styling:detekt :composeApp:detekt
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build
```

The module `allTests` tasks include available Android host and iOS simulator tests. iOS device framework builds, Xcode signing, and device-only tests depend on host/toolchain availability. CI runs all Android debug flavors, production release compilation, KMP test tasks, simulator/device Apple framework linking, ktlint, Detekt, and an unsigned simulator Xcode build.
