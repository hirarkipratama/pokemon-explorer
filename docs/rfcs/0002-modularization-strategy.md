# RFC 0002: Modularization Strategy

## Decision
Establish `:core`, `:shared`, `:feature:home`, `:styling`, and `:composeApp` as Gradle modules now. `:composeApp` is separate because application composition depends on features while shared infrastructure must not.

## Dependency direction
Platform entry points depend on `:composeApp`. Features depend only on shared contracts/infrastructure and styling. `:shared` depends on `:core`, never on a feature. Add a feature by including its KMP module and registering its owned Koin module in `:composeApp`.

## Validation
Run each module's `allTests`, Android flavor builds, Apple target compilation, ktlint, and Detekt. Do not introduce placeholder modules or feature-to-feature dependencies.
