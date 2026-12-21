# RFC 0004: Database Architecture

## Decision
Keep SQLDelight schema/runtime in `:shared`; use `AndroidSqliteDriver` and `NativeSqliteDriver` behind the existing platform factory. The app composition Koin graph exposes `MagNexDatabase` through a platform-provided `SqlDriver`.

## Current state
`AppPreference.sq` demonstrates a small schema. No feature currently consumes the database, so this is infrastructure foundation rather than a completed persistence-backed use case.

## Evolution and tests
Additive schema changes require SQLDelight migration files and migration tests. Never use destructive fallback behavior. Add temporary/in-memory database integration tests when a real repository starts consuming persistence.
