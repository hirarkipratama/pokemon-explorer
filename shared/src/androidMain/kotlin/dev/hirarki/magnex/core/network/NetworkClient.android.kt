package dev.hirarki.magnex.core.network

import dev.hirarki.magnex.core.config.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

internal actual fun platformHttpClient(config: AppConfig): HttpClient =
    HttpClient(OkHttp) {
        configureClient(config)
    }
