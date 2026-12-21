# RFC 0005: Dependency Injection

## Decision
Use responsibility-specific Koin modules: `sharedModule()` in `:shared`, `homeModule` in `:feature:home`, and the composition list in `:composeApp`.

## Startup
Android initializes Koin once in `MagNexApplication`; iOS initializes it once in the exported view-controller factory. Both pass `AppConfig` and bind a platform-created SQLDelight `SqlDriver`. Composables never initialize the container.

## Testing
`createAppModules` is resolved in a local common-test Koin application using a fake greeting repository, without relying on process-global Koin state. Production startup does not silently ignore duplicate initialization.
