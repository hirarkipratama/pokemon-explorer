# MagNex

**A Kotlin Multiplatform Pokémon explorer for Android and iOS**

MagNex is a modular Compose Multiplatform application with local account authentication, Pokémon discovery, search, detail views, and offline-friendly SQLDelight caching.

## Highlights

- Native Android and iOS entry points sharing one Compose UI codebase
- Local registration, login, session restoration, and logout
- Paginated Pokémon browsing with infinite scrolling
- Pokémon name search and detail/abilities views
- SQLDelight caching with cache fallback
- Clean module boundaries and environment-specific builds
- Kotlin, Compose, Ktor, Koin, and SQLDelight on both platforms

## Features

### Accounts

- Register a local account
- Sign in and restore an existing session
- View profile information
- Log out and clear the active session

Authentication is intentionally local-only. Passwords are never stored as plaintext; platform-specific salted password hashing is used for stored credentials.

### Pokémon explorer

- Browse a 10-item Pokémon page at a time
- Load additional pages as the list scrolls
- Search Pokémon by name
- Open a Pokémon detail page
- View abilities
- Recover from loading, error, not-found, and retry states
- Use locally cached Pokémon data when remote data is unavailable

## Screens

The app is organized around three main areas:

| Screen | Purpose |
| --- | --- |
| Authentication | Registration and sign-in |
| Home | Paginated Pokémon discovery |
| Search | Pokémon name lookup |
| Detail | Pokémon information and abilities |
| Profile | Local account details and logout |

## Tech stack

| Area | Technology |
| --- | --- |
| Shared language | [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) |
| UI | [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) |
| Networking | [Ktor](https://ktor.io/) with OkHttp on Android and Darwin on iOS |
| Async state | Kotlin Coroutines and Flow/StateFlow |
| Dependency injection | [Koin](https://insert-koin.io/) |
| Local persistence | [SQLDelight](https://sqldelight.github.io/sqldelight/) |
| Serialization | [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) |
| Android UI lifecycle | AndroidX Lifecycle and ViewModel Compose |
| Build system | Gradle Kotlin DSL |
| Android SDK | Android Gradle Plugin 9.2.1, compile/target SDK 37 |
| Quality | ktlint and Detekt |

## Architecture

MagNex uses a modular Kotlin Multiplatform layout with feature-level Clean Architecture boundaries.

```text
androidApp ───┐
              ├──► composeApp ──┬──► feature:home
iosApp ───────┘                 ├──► shared ──► core
                                └──► styling
```

| Module | Responsibility |
| --- | --- |
| `androidApp` | Android application entry point and environment flavors |
| `iosApp` | SwiftUI/Xcode host that embeds the shared framework |
| `composeApp` | Shared Compose application root and dependency composition |
| `feature:home` | Authentication, Pokémon use cases, repositories, ViewModels, and screens |
| `shared` | Networking, SQLDelight database/schema, platform implementations, and shared DI |
| `styling` | Shared Material theme and reusable UI primitives |
| `core` | Platform-neutral configuration and environment contracts |

Inside `feature:home`, behavior is divided across presentation, domain, remote data, local data, and repository packages:

```text
presentation
    │
    ▼
domain ─────► repository contracts
    ▲
    │
data/repository ─┬─ data/remote (PokeAPI)
                 └─ data/local (SQLDelight)
```

For the complete module and dependency design, see [Module architecture](docs/01-module-architecture-guide.md).

## Project structure

```text
MagNex/
├── androidApp/       # Android application host
├── composeApp/       # Shared Compose application and Shared framework
├── core/             # Environment/configuration primitives
├── feature/home/     # Pokémon and authentication feature
├── iosApp/           # SwiftUI and Xcode project
├── shared/           # Network, database, platform, and DI infrastructure
├── styling/          # Shared Material theme
├── docs/             # Architecture, RFCs, QA, and design documentation
└── gradle/           # Gradle wrapper and version catalog
```

## Getting started

### Prerequisites

- JDK 17 or newer
- Android Studio or IntelliJ IDEA
- Android SDK with API 37
- macOS and Xcode 26+ for iOS development

### Clone

```shell
git clone https://github.com/hirarkipratama/MagNex.git
cd MagNex
```

### Android

Open the repository in Android Studio and select an Android product flavor:

- `production`
- `uat`
- `bvt`

You can also build and install from the terminal.

```shell
# Debug builds
./gradlew :androidApp:assembleProductionDebug
./gradlew :androidApp:assembleUatDebug
./gradlew :androidApp:assembleBvtDebug

# Release build
./gradlew :androidApp:assembleProductionRelease
```

Android artifacts are generated under `androidApp/build/outputs/apk/`.

### iOS

Build the shared Kotlin framework:

```shell
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

Then open the Xcode project:

```shell
open iosApp/iosApp.xcodeproj
```

Select the `iosApp` scheme and run it on an iOS Simulator.

For a command-line simulator build:

```shell
xcodebuild \
  -project iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -sdk iphonesimulator \
  -configuration Debug \
  -destination 'generic/platform=iOS Simulator' \
  CODE_SIGNING_ALLOWED=NO build
```

## Environment configuration

Android uses Gradle product flavors. The three flavors currently configure:

| Flavor | Application ID | PokeAPI base URL |
| --- | --- | --- |
| `production` | `dev.hirarki.magnex` | `https://pokeapi.co/api/v2/` |
| `uat` | `dev.hirarki.magnex.uat` | `https://pokeapi.co/api/v2/` |
| `bvt` | `dev.hirarki.magnex.bvt` | `https://pokeapi.co/api/v2/` |

iOS reads `ENVIRONMENT` and `API_BASE_URL` through Xcode configuration and `Info.plist`. The available configuration files are in `iosApp/Configuration/`.

Do not place credentials or secrets in Gradle files, xcconfig files, or source code.

## Running tests

Run the common test suites:

```shell
./gradlew \
  :core:allTests \
  :shared:allTests \
  :feature:home:allTests \
  :composeApp:allTests \
  --continue
```

The test suites cover configuration, authentication, Pokémon pagination, API DTO mapping, repositories, networking, and Koin module resolution.

Run a single module's tests while iterating:

```shell
./gradlew :feature:home:allTests
```

## Code quality

```shell
# ktlint
./gradlew \
  :androidApp:ktlintCheck \
  :core:ktlintCheck \
  :shared:ktlintCheck \
  :feature:home:ktlintCheck \
  :styling:ktlintCheck \
  :composeApp:ktlintCheck

# Detekt
./gradlew \
  :androidApp:detekt \
  :core:detekt \
  :shared:detekt \
  :feature:home:detekt \
  :styling:detekt \
  :composeApp:detekt
```

## Build verification

A practical release and platform verification set is:

```shell
./gradlew \
  :androidApp:assembleProductionDebug \
  :androidApp:assembleUatDebug \
  :androidApp:assembleBvtDebug \
  :androidApp:assembleProductionRelease

./gradlew \
  :composeApp:compileKotlinIosSimulatorArm64 \
  :composeApp:compileKotlinIosArm64 \
  :composeApp:linkDebugFrameworkIosSimulatorArm64 \
  :composeApp:linkDebugFrameworkIosArm64
```

## Documentation

- [Module architecture](docs/01-module-architecture-guide.md)
- [Architecture decisions](docs/implementation/architecture-decisions.md)
- [Implementation plan](docs/implementation/implementation-plan.md)
- [QA report](docs/implementation/qa-report.md)
- [Final assessment checklist](docs/delivery/final-assessment-checklist.md)
- [Final technical report](docs/delivery/final-report.md)
- [UI/UX design direction](docs/ui-ux/design-direction.md)
- [UI/UX design system](docs/ui-ux/design-system.md)
- [UI/UX audit](docs/ui-ux/ui-ux-audit.md)

## Known limitations

- Authentication is local-only and is not synchronized with a remote account service.
- Offline behavior is cache-based, not a complete synchronization system.
- Interactive Android and iOS acceptance flows require manual emulator/simulator validation.
- Real SQLDelight driver behavior and device-only network scenarios need additional integration testing.
- Some existing Detekt findings remain in the project. See [QA report](docs/implementation/qa-report.md).

## Contributing

1. Create a focused branch from the latest default branch.
2. Keep changes within the relevant Gradle module.
3. Add or update tests for behavior changes.
4. Run the relevant test, ktlint, and Detekt tasks.
5. Submit a pull request with the Android/iOS platforms and validation performed.
