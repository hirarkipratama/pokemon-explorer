# RFC 0007: Testing Strategy

## Decision
Use `kotlin.test` and `kotlinx-coroutines-test` for common code, with Android host and iOS simulator test targets. Each maintained KMP module has its own `allTests` task.

## Current coverage
Core tests validate environment parsing; home tests cover its repository behavior; the composition test resolves the Koin graph with a fake repository; shared network tests use Ktor `MockEngine` for JSON and non-2xx behavior. The starter database has no consuming feature, so persistence integration tests are deferred until a real repository uses it.

## CI
Build all Android debug flavors, test all module targets, compile both Apple architectures, and run ktlint/Detekt. Device-only and Xcode signing tests remain host-dependent.
