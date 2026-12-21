# RFC 0006: Environment Configuration

## Decision
`:core` defines `AppEnvironment` and `AppConfig`, including validation. Android `production`, `uat`, and `bvt` flavors pass generated values from `MagNexApplication`; iOS passes values from Info.plist keys supplied by the matching xcconfig.

## Failure behavior
Unknown environment IDs and non-HTTP(S) URLs fail explicitly. There is no fallback to production when a value is missing or invalid. `Config.xcconfig` is an explicit production default; select a variant xcconfig for other environments.

## Limitations
All base URLs are examples. Replace them with approved deployment configuration before release; never put credentials in build settings or source.
