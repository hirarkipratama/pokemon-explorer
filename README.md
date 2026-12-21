# MagNex Pokémon Explorer

MagNex is a Kotlin Multiplatform Pokémon Explorer for Android and iOS. It uses Compose Multiplatform for the shared application UI.

## Features

- Registration and login with locally persisted accounts
- Session restoration and logout
- Authenticated Home and Profile tabs
- Pokémon pagination with an initial 10-item page and infinite scrolling
- Pokémon name search
- Pokémon detail with abilities
- SQLDelight-backed list, detail, and ability caching
- Loading, error, not-found, and retry states

## Architecture

The project preserves the existing modular dependency boundaries:

```text
androidApp -> composeApp -> feature:home, shared, styling, core
             iosApp -> composeApp -> feature:home, shared, styling, core
feature:home -> shared, styling
shared -> core
```

- `:core` owns platform-neutral environment configuration.
- `:shared` owns shared infrastructure, including Ktor clients, SQLDelight drivers/schema, platform information, and the shared DI module.
- `:feature:home` contains local authentication, Pokémon discovery/detail/search, repositories, use cases, ViewModels, and Compose screens.
- `:styling` owns the shared Material theme.
- `:composeApp` owns shared application composition and the iOS `Shared` framework.
- `:androidApp` owns Android startup and Android environment variants.
- `iosApp` owns the SwiftUI/Xcode host and embeds `Shared`.

Clean Architecture boundaries are maintained inside `:feature:home`: `domain` contains contracts and use cases, `data/remote` owns PokeAPI DTOs and HTTP calls, `data/local` and SQLDelight own persistence, `data/repository` coordinates cache/network behavior, and `presentation` owns Compose UI and ViewModels.

## Technology stack

- Kotlin Multiplatform
- Compose Multiplatform
- Ktor
- Kotlin Flow and StateFlow
- Koin
- SQLDelight
- Kotlinx Serialization
- AndroidX Lifecycle ViewModels
- Kotlin coroutines

## Setup

### Prerequisites

- JDK compatible with the Gradle/Android project
- Android Studio and Android SDK
- Xcode 26 or later for iOS simulator builds

### Android

Open the repository in Android Studio or run from the terminal:

```shell
./gradlew :androidApp:assembleProductionDebug
./gradlew :androidApp:assembleUatDebug
./gradlew :androidApp:assembleBvtDebug
./gradlew :androidApp:assembleProductionRelease
```

The Android flavors are `production`, `uat`, and `bvt`. Their environment and PokeAPI base URL are configured in `androidApp/build.gradle.kts`.

### iOS

Shared targets compile with Gradle:

```shell
./gradlew :composeApp:compileKotlinIosSimulatorArm64
./gradlew :composeApp:compileKotlinIosArm64
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

Open `iosApp/iosApp.xcodeproj`, select the `iosApp` scheme, and choose `Config.production.xcconfig`, `Config.uat.xcconfig`, or `Config.bvt.xcconfig` through the project environment configuration. The iOS app reads `ENVIRONMENT` and `API_BASE_URL` from Info.plist. To build for an iOS simulator:

```shell
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -configuration Debug build CODE_SIGNING_ALLOWED=NO
```

## Testing and quality

```shell
./gradlew :core:allTests :shared:allTests :feature:home:allTests :composeApp:allTests
./gradlew :androidApp:ktlintCheck :core:ktlintCheck :shared:ktlintCheck :feature:home:ktlintCheck :styling:ktlintCheck :composeApp:ktlintCheck
./gradlew :androidApp:detekt :core:detekt :shared:detekt :feature:home:detekt :styling:detekt :composeApp:detekt
```

The common test suites and module test tasks provide unit and integration coverage for configuration, authentication, pagination, PokeAPI DTO/mapping, repositories, networking, and Koin module resolution.

## UI design

- [UI/UX audit](docs/ui-ux/ui-ux-audit.md)
- [Design direction](docs/ui-ux/design-direction.md)
- [Design system](docs/ui-ux/design-system.md)

## Limitations

- Authentication is local-only and does not synchronize with a remote account service.
- Passwords are represented by platform-specific salted password hashes; plaintext passwords are never persisted.
- Offline data is cache-based and not a complete synchronization system. Cache freshness and replacement policies are limited.
- iOS shared compilation and framework linking are verified. Interactive iOS UI and real-device/authentication flows require manual validation.
- Android launcher, authentication, navigation, pagination, search, detail, offline, and logout flows require emulator/device manual verification because those interactions are not automated in this repository.
- Some existing Detekt findings remain, primarily in the feature module. See `docs/implementation/qa-report.md`.
- SQLDelight integration test coverage uses host-safe tests; real SQLDelight driver behavior should receive additional device integration testing.

See [`docs/delivery/final-assessment-checklist.md`](docs/delivery/final-assessment-checklist.md) for the final checklist and [`docs/implementation/qa-report.md`](docs/implementation/qa-report.md) for the Phase 4 QA report.
