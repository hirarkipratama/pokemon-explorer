package dev.hirarki.magnex.core.network

import dev.hirarki.magnex.core.config.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NetworkClientTest {
    @Test
    fun parsesJsonUsingConfiguredBaseUrl() =
        runTest {
            val client = mockClient(HttpStatusCode.OK, """{"greeting":"Hello"}""")
            try {
                val response = client.get("/greeting").body<GreetingPayload>()

                assertEquals("Hello", response.greeting)
            } finally {
                client.close()
            }
        }

    @Test
    fun rejectsNonSuccessfulResponses() =
        runTest {
            val client = mockClient(HttpStatusCode.InternalServerError, """{"error":"unavailable"}""")
            try {
                assertFailsWith<ServerResponseException> {
                    client.get("/greeting")
                }
            } finally {
                client.close()
            }
        }

    private fun mockClient(
        status: HttpStatusCode,
        responseBody: String,
    ): HttpClient =
        HttpClient(MockEngine) {
            configureClient(AppConfig.from("uat", "https://api.example.com/"))
            engine {
                addHandler {
                    respond(
                        content = responseBody,
                        status = status,
                        headers =
                            headersOf(
                                HttpHeaders.ContentType,
                                ContentType.Application.Json.toString(),
                            ),
                    )
                }
            }
        }

    @Serializable
    private data class GreetingPayload(val greeting: String)
}
