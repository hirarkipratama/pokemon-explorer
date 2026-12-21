# Task: Establish KMP Core, Shared, Feature, and Styling Modules

## Role

Act as a Senior Kotlin Multiplatform Engineer and Compose Multiplatform Architect. Implement the module architecture described in `docs/01-module-architecture-guide.md`, adapting its principles to this repository's actual Kotlin Multiplatform project.

The guide describes an Android architecture from a different project. Treat it as a source of architectural intent, not as code to copy. In particular, do not introduce Android-only base classes, Retrofit, Android `BuildConfig`, or Android-only dependencies into `commonMain`.

This is an implementation task, not a proposal-only task. Audit first, make a migration plan, then migrate incrementally while preserving working behavior and both platform targets.

---

## 1. Current Project Context

At the time this task was written, the repository contains:

- `:androidApp` — Android application with `production`, `uat`, and `bvt` flavors.
- `:shared` — Kotlin Multiplatform module targeting Android, `iosArm64`, and `iosSimulatorArm64`; it currently contains the Compose app entry point, a sample home flow, Koin setup, Ktor client factories, SQLDelight schema, and platform database drivers.
- `iosApp/` — SwiftUI/Xcode application embedding the framework currently produced by `:shared`.
- A version catalog in `gradle/libs.versions.toml`.
- Compose Multiplatform, Koin, Ktor, SQLDelight, kotlinx serialization/coroutines, ktlint, and Detekt dependencies/plugins.
- RFCs under `docs/rfcs/` and CI at `.github/workflows/ci.yml`.

These are orientation notes, not an assumption that the project remains unchanged. Reinspect the working tree, Gradle tasks, module dependencies, source sets, platform targets, and Xcode integration before editing. Preserve existing user changes.

---

## 2. Goals and Architectural Principles

Establish clear and enforceable responsibilities for:

1. `:core` — stable, reusable primitives and abstractions with no feature ownership.
2. `:shared` — cross-feature data/services and platform-backed shared infrastructure.
3. `:feature:<name>` — independently understandable vertical slices, beginning with the existing home sample.
4. `:styling` — shared Compose Multiplatform design tokens, theme, and reusable presentation primitives.

Keep the dependency direction explicit:

```text
platform entry points / app composition
    -> feature modules
        -> shared contracts and core primitives
        -> styling for UI features
shared implementations -> core contracts
```

Apply dependency inversion where it adds value. Keep feature-specific APIs, models, repositories, use cases, presentation state, and DI bindings inside that feature. Put a capability in `:shared` only when it is genuinely consumed across features or is application-wide infrastructure.

Do not create empty modules or layers merely to match a diagram. Prefer a small number of useful Gradle modules over package-only changes presented as module separation.

### KMP boundaries

- Keep portable business logic and contracts in `commonMain`.
- Keep Android APIs in Android source sets and Apple APIs in iOS source sets.
- Keep shared Compose UI in KMP modules using Compose Multiplatform.
- Use `expect/actual` only for real platform implementation seams, such as a database driver or HTTP engine.
- Do not add AndroidX `AndroidViewModel`, `AndroidView`, `Context`, Android resources, or Android-only persistence/networking artifacts to common source sets.
- Do not remove or weaken the Android, `iosArm64`, or `iosSimulatorArm64` targets to simplify the migration.

---

## 3. Audit and Migration Planning

Before editing:

- Inspect all Gradle scripts, the version catalog, source sets, platform entry points, Xcode project configuration, tests, docs, and CI.
- Trace the current dependency graph and how Android and iOS reach the Compose app.
- Identify every current source file and dependency that belongs in `:core`, `:shared`, `:feature:home`, `:styling`, or an application composition root.
- Check for uncommitted or user-owned changes; never discard them.
- Identify incompatibilities or naming conflicts between the guide and the actual KMP project.

Write a concise migration plan in the session plan artifact before beginning implementation. Keep it current at major milestones.

Preserve working behavior and move existing implementations rather than replacing them with placeholders. If a guide recommendation conflicts with KMP constraints or the current Xcode integration, make the smallest sound adaptation and explain it in the final report.

---

## 4. Module Design and Responsibilities

### `:core`

Create a KMP library only for foundational code that has more than one real consumer or meaningfully establishes a shared contract. Potential contents:

- Typed, platform-neutral error/result and resource primitives, if needed by multiple modules.
- Common coroutine/dispatcher abstractions only when callers need to inject them.
- Small reusable interfaces and utilities with no feature-specific behavior.
- Pure shared tests for these primitives.

Rules:

- Do not copy Android `BaseActivity`, `BaseFragment`, ViewBinding, or `AndroidViewModel` patterns into KMP.
- Do not introduce a mandatory `BaseViewModel`, `BaseUseCase`, or `BaseRepository` inheritance hierarchy. Prefer composition and focused interfaces.
- Avoid generic wrappers that merely rename Kotlin `Result`, Flow, or exceptions without adding a consistent project-wide contract.
- Preserve coroutine cancellation: rethrow `CancellationException` before translating other failures.
- Keep feature-specific UI state and domain rules out of core.

### `:shared`

Own capabilities and data intentionally used across features or required by the app:

- Ktor client configuration and platform engine bindings.
- Shared serialization and network error handling that does not expose platform types.
- SQLDelight database, schema, and shared persistence abstractions.
- Shared preferences/settings only if implemented with a KMP-compatible, platform-correct solution.
- Cross-feature models, mappings, session/user contracts, and use cases only when they are genuinely shared.
- Shared Koin infrastructure modules.
- Environment/application configuration contracts where multiple app entry points need them.

Rules:

- Do not put home-feature-only types, screen state, Compose screens, or feature repositories here.
- Do not introduce credentials, real production endpoints, or secrets. Preserve placeholders/configuration injection.
- Never log authorization headers, tokens, credentials, request bodies containing sensitive data, or sensitive response payloads.
- Do not swallow HTTP, serialization, connectivity, or cancellation failures. Provide explicit, testable error mapping.
- Do not default silently to production configuration when a platform/build environment is missing or invalid.
- Ensure database schema evolution uses additive migrations; do not use destructive fallback behavior.
- Keep Android `Context` and native driver construction in platform source sets and expose only a testable shared abstraction.

### `:feature:<name>`

Start by migrating the existing sample into `:feature:home` (or retain a different name only if the audit establishes a stronger reason). Use a vertical-slice structure where warranted:

```text
feature/home/
  src/commonMain/kotlin/.../
    data/              # feature-owned remote/local models and mapping, if needed
    domain/            # feature contracts, business rules, focused use cases
    presentation/      # immutable UI state, ViewModel/presentation logic, Compose UI
    di/                # feature-owned Koin registrations
  src/commonTest/kotlin/.../
```

Add platform source sets only for actual platform-specific feature behavior.

Rules:

- Not every feature needs every layer. Do not add empty packages, abstractions, or fake remote data sources.
- Presentation depends on feature domain contracts/use cases, not directly on Ktor, SQLDelight, or platform implementations.
- Keep user actions explicit, UI state immutable, and observable state based on `StateFlow`.
- Model loading/success/empty/error behavior deliberately. Keep one-time events separate from persistent screen state when needed.
- Keep Compose functions focused on rendering and forwarding callbacks; do not put business rules or service construction in composables.
- Make ViewModels independent of Android-only lifecycle APIs. Use KMP-compatible lifecycle/presentation dependencies only when required by the existing Compose Multiplatform setup.
- Test use cases, mapping, repositories, and presentation behavior with deterministic fakes; never rely on live production APIs.
- Do not add sample authentication/profile/settings modules without real behavior or a clear starter-kit benefit.

### `:styling`

Create a reusable Compose Multiplatform design-system module for:

- App-wide light and dark Material color schemes.
- Typography, shapes, spacing, and other justified design tokens.
- Shared theme entry point honoring system theme and, if supported, dynamic color as an explicit platform-aware choice.
- Small reusable controls/states only when they are truly app-wide (for example buttons, loading, error, and empty-state components).
- Fonts/resources that are actually wired into the typography and packaged for supported targets.

Rules:

- Keep feature-specific content, imagery, and copy within the feature.
- Preserve accessibility semantics, sensible touch targets, and readable contrast.
- Avoid a large component catalog or speculative token system.
- Do not claim font support if font files are not included, licensed for project use, and loaded in the actual theme.

### Application composition and platform entry points

Inspect whether the current `:shared` framework should remain the Compose application/composition module or whether a small `:composeApp` module is necessary to keep infrastructure independent from feature UI. Choose the simplest structure that:

- Lets Android and iOS compose the same intended application UI.
- Keeps feature modules out of infrastructure modules' dependency direction.
- Preserves the iOS framework identity and Xcode integration, updating references deliberately if the framework/module changes.
- Allows Android and iOS to pass the correct environment and platform dependencies at startup.

The composition root owns the list of shared and feature Koin modules. Initialize Koin exactly once from a platform/application entry point, not from a composable body or a function that can run during recomposition. Ensure initialization is safe and explicit on both Android and iOS.

---

## 5. Gradle Module and Dependency Requirements

- Include each module in `settings.gradle.kts` and wire project dependencies explicitly.
- Use KMP library plugins for shared core/shared/feature/styling code when supported by the configured AGP/Kotlin versions.
- Preserve all configured targets and framework settings.
- Use the version catalog for dependency/plugin declarations and avoid unnecessary version upgrades.
- Declare only the dependencies a module directly uses. Use `api` only when downstream compile-time exposure is intentional; otherwise use `implementation`.
- Keep Ktor Android and Darwin engines in their corresponding platform source sets.
- Keep SQLDelight drivers platform-specific and runtime/schema APIs in shared source sets.
- Keep Compose, lifecycle, Koin, and serialization dependencies in compatible source sets and verify target availability.
- Avoid dependency cycles, particularly feature-to-feature and infrastructure-to-feature dependencies.
- Add convention plugins only if they remove meaningful duplication across the new modules; do not build a bespoke build system for a handful of modules.
- Keep namespaces, Android SDK levels, Java/JVM targets, Compose compiler configuration, and product-flavor behavior aligned.
- Preserve Android `production`, `uat`, and `bvt` variants and ensure every Android library they depend on supports those variants or uses a justified matching strategy.
- Do not commit generated files, local paths, private credentials, or machine-specific configuration.

Before introducing a dependency, verify version compatibility with the current Kotlin, Compose Multiplatform, AGP, and every enabled KMP target.

---

## 6. Dependency Injection, Networking, and Persistence

### Dependency injection

- Use Koin, consistent with the existing project.
- Keep modules grouped by responsibility: core/shared/platform/feature.
- Register dependencies explicitly with correct singleton/factory/ViewModel scopes.
- Inject platform-created dependencies through platform modules or factories; do not resolve Android context in common code.
- Avoid global mutable initialization state that hides duplicate starts or makes tests order-dependent.
- Ensure test graphs can use fake repositories, fake clients, and in-memory/test databases.

### Networking

- Keep a shared, configurable Ktor client factory/contract.
- Configure content negotiation with Kotlinx Serialization, timeouts, safe default headers, and environment-aware logging.
- Configure the Android OkHttp and iOS Darwin engines only in their platform source sets.
- Use an explicit base URL/configuration passed from the platform entry point.
- Define consistent error handling for non-2xx responses, connectivity problems, serialization failures, and unexpected errors.
- Do not put authentication/token handling in place unless secure token storage and refresh semantics are implemented deliberately.
- Do not expose Ktor platform engine types or Android/iOS networking types to feature domain code.

### Persistence

- Preserve SQLDelight if it builds for all current targets; keep schema and queries shared.
- Provide Android and iOS drivers in their platform source sets behind a shared factory/interface.
- Wire database access only where a repository actually consumes it; a generated database that no module can resolve is not a completed persistence layer.
- Add schema migration files for schema evolution and never install a destructive migration strategy as a default.
- For preferences, choose a KMP-compatible solution only if the repository has a real preference use case. Keep secrets out of ordinary preferences.

---

## 7. Migration Steps

Execute in small, buildable increments:

1. **Audit:** Record actual modules, source sets, dependencies, app composition, framework exports, and baseline build/test results.
2. **Design:** Define the module graph and file ownership. Decide if a distinct `:composeApp` composition module is required.
3. **Create foundations:** Add `:core` and `:styling` only with useful initial code and tests.
4. **Separate shared infrastructure:** Move current config, networking, DI, and database implementations to their owners. Wire them end-to-end.
5. **Extract feature:** Move the current home sample and its state/presentation into `:feature:home`; keep its contracts feature-owned unless they are demonstrably shared.
6. **Compose applications:** Update Android and iOS entry points, flavor/config passing, Koin module registration, framework linkage, and Xcode references as needed.
7. **Tests and quality:** Add meaningful module tests and ensure ktlint/Detekt run against maintained source without treating generated Compose/SQLDelight code as hand-written violations.
8. **Documentation:** Update the main README, `docs/01-module-architecture-guide.md` if its statements are no longer accurate, affected RFCs, and CI commands to describe the actual graph.
9. **Validation:** Run all relevant Android variants, shared/module tests, iOS simulator/device compilation where the host permits, and quality checks.

After each structural move, compile the narrowest affected target before proceeding. Do not delete the original implementation until its replacement is wired and validated.

---

## 8. Testing and Validation

Use the tasks that actually exist in this repository; inspect `./gradlew tasks` rather than guessing task names.

At minimum validate:

- Android `production`, `uat`, and `bvt` debug builds.
- Android release compilation for the production flavor when feasible.
- Common unit tests and the aggregate shared test task.
- Android host tests.
- `iosSimulatorArm64` compilation and tests where available.
- `iosArm64` framework compilation where supported by the host/toolchain.
- Xcode project/framework integration if the environment has Xcode; otherwise state this limitation.
- Koin module resolution with fake dependencies.
- Ktor error/configuration behavior without live endpoints.
- SQLDelight schema generation and basic database operations/migration compatibility.
- KtLint and Detekt on maintained source.

Do not report a task as tested if it was only configured or compiled transitively. Identify unsupported host-dependent tests clearly.

---

## 9. Documentation

Update documentation to match the modules and behavior actually implemented. Cover:

- Responsibility and dependency direction for `:core`, `:shared`, `:feature:*`, and `:styling`.
- Current source-set/platform boundaries and app composition.
- How to add and register a feature module, including project dependencies and Koin registration.
- How to add styling tokens/components without moving feature-specific UI into styling.
- Environment selection and configuration ownership on Android and iOS.
- Build, test, formatting, and static analysis commands that exist.
- Known limitations, deferred infrastructure, and host-dependent validation.

Correct references copied from the architecture guide if they point to the other `regalia` repository or describe obsolete Android-only implementations.

---

## 10. Mandatory Constraints

1. Preserve Android, `iosArm64`, and `iosSimulatorArm64` targets and existing app functionality.
2. Do not copy Android-only architecture into common KMP source sets.
3. Do not move feature-only logic into `:shared` or `:core`.
4. Do not make core/shared depend on feature modules.
5. Do not create speculative or empty feature modules.
6. Do not add placeholder implementations and label them complete.
7. Do not hardcode secrets or silently choose production when configuration is invalid.
8. Do not swallow cancellation, networking, database, or initialization failures.
9. Do not introduce dependency cycles or unnecessary `expect/actual` declarations.
10. Do not indiscriminately upgrade dependencies or weaken builds to get a green result.
11. Preserve user changes and avoid unrelated rewrites.
12. Explain any requirement that cannot be implemented because of KMP/host limitations.

---

## 11. Deliverables and Definition of Done

Deliver:

- A compiling, useful `:core`, `:shared`, `:feature:home`, and `:styling` module structure, plus a composition module only if needed.
- Updated Android/iOS application wiring and Koin initialization.
- Shared feature-owned presentation/domain behavior, cross-platform styling, and working networking/database foundations in their correct owners.
- Meaningful tests and configured quality checks.
- Updated README, architecture guide, relevant RFCs, and CI.
- A final migration report stating:
  - Before/after module graph and responsibilities.
  - Files/modules added, moved, modified, or removed.
  - Dependencies added/removed/upgraded and reasons.
  - Architecture decisions and deviations from the guide.
  - Exact build, test, and quality validation results.
  - Known limitations and remaining work, clearly distinguishing implemented from planned.

The task is complete only when module boundaries are real Gradle boundaries, the app still runs through Android and iOS entry points, the dependency direction is respected, and documentation describes the implementation rather than an aspirational target.
