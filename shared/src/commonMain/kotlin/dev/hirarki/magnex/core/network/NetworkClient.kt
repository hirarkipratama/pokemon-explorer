package dev.hirarki.magnex.core.network

import dev.hirarki.magnex.core.config.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal expect fun platformHttpClient(config: AppConfig): HttpClient

private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val CONNECT_TIMEOUT_MILLIS = 15_000L
private const val SOCKET_TIMEOUT_MILLIS = 30_000L

object NetworkClient {
    fun create(config: AppConfig): HttpClient = platformHttpClient(config)
}

internal fun HttpClientConfig<*>.configureClient(config: AppConfig) {
    expectSuccess = true
    install(ContentNegotiation) {
        json(sharedJson)
    }
    install(Logging) {
        level = if (config.enableDebugLogging) LogLevel.INFO else LogLevel.NONE
    }
    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
    }
    defaultRequest {
        url(config.apiBaseUrl)
        headers.append(HttpHeaders.Accept, "application/json")
    }
}

internal val sharedJson =
    Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
