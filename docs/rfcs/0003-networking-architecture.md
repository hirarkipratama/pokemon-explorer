# RFC 0003: Networking Architecture

## Decision
Use Ktor in `:shared`, with OkHttp on Android and Darwin on Apple targets. `AppConfig` supplies a validated base URL and environment-aware logging policy.

## Current behavior
The common client configures Kotlinx JSON content negotiation, safe `Accept` headers, request/connect/socket timeouts, and `expectSuccess` for non-2xx responses. Debug logging is limited to request/response info and does not log headers or bodies. Engine types remain platform-specific.

## Testing and limitations
Common tests use Ktor `MockEngine` to verify JSON parsing and non-2xx failures without a live endpoint. No live service or feature API is currently present; example URLs are placeholders. Do not suppress transport, serialization, or cancellation failures.
