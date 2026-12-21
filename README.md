# MagNex

MagNex is a Kotlin Multiplatform application for Android and iOS, using Compose Multiplatform for shared UI.

## Modules

```text
androidApp ─┐
            ├─> composeApp ─> feature:home, styling, shared, core
iosApp ─────┘                       feature:home ─> shared, styling
                                               shared ─> core
```

- `:core` — platform-neutral app environment/configuration contract.
- `:shared` — Ktor client configuration and engines, SQLDelight schema/drivers, platform information, and shared DI.
- `:feature:home` — the sample greeting feature, its state, Compose UI, and Koin bindings.
- `:styling` — the system-aware light/dark Compose Material theme.
- `:composeApp` — shared app composition and the static Apple framework named `Shared`.
- `:androidApp` — Android startup and `production`, `uat`, and `bvt` flavors.
- `iosApp` — SwiftUI/Xcode startup; it embeds the `Shared` framework.

Kotlin shared code is in `commonMain`; OkHttp/Android SQLDelight and Darwin/native SQLDelight implementations stay in platform source sets. Koin is initialized once from `MagNexApplication` on Android and the exported iOS view-controller factory on iOS, before Compose content is created.

## Environments

Android flavor `BuildConfig` values are validated and passed into `AppConfig`. iOS reads `ENVIRONMENT` and `API_BASE_URL` from its generated Info.plist; select the matching `Config.production.xcconfig`, `Config.uat.xcconfig`, or `Config.bvt.xcconfig` in Xcode. `Config.xcconfig` is an explicit production default. Unknown environments or invalid URLs fail at startup rather than silently selecting production. Example URLs are placeholders; do not commit credentials.

## Build and test

```shell
./gradlew :core:allTests :shared:allTests :feature:home:allTests :composeApp:allTests
./gradlew :androidApp:assembleProductionDebug :androidApp:assembleUatDebug :androidApp:assembleBvtDebug
./gradlew :androidApp:assembleProductionRelease
./gradlew :composeApp:compileKotlinIosSimulatorArm64 :composeApp:compileKotlinIosArm64
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 :composeApp:linkDebugFrameworkIosArm64
./gradlew :androidApp:ktlintCheck :core:ktlintCheck :shared:ktlintCheck :feature:home:ktlintCheck :styling:ktlintCheck :composeApp:ktlintCheck
./gradlew :androidApp:detekt :core:detekt :shared:detekt :feature:home:detekt :styling:detekt :composeApp:detekt
```

For Xcode simulator integration, build `iosApp/iosApp.xcodeproj` with the `iosApp` scheme and signing disabled for simulator builds. See [`docs/01-module-architecture-guide.md`](docs/01-module-architecture-guide.md) for module ownership, feature onboarding, and available checks. Example service URLs and the starter SQLDelight schema are not a production backend or a feature persistence implementation.
