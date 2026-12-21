# RFC 0001: Project Architecture

## Decision
Use real KMP Gradle modules with one-way dependencies: `:shared -> :core`; `:feature:home -> :shared, :styling`; and `:composeApp -> :feature:home, :shared, :styling, :core`. Android and SwiftUI entry points compose `:composeApp`.

## Responsibilities
`:core` owns platform-neutral configuration; `:shared` owns shared infrastructure; `:feature:home` owns its sample feature; `:styling` owns shared Compose theming; `:composeApp` owns app composition and exports the `Shared` Apple framework.

## Platform boundaries
Android, `iosArm64`, and `iosSimulatorArm64` remain enabled. Android app flavors remain in `:androidApp`. Platform engine/database-driver implementations stay in the corresponding source sets.

## Validation and limitations
Module tests, all Android debug flavors, iOS simulator/device compilation, and formatting/static analysis are run by Gradle/CI. Example API URLs and the starter database schema are not production services or a persistence-backed feature.
