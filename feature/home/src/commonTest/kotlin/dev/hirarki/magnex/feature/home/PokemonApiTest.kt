package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.feature.home.data.remote.PokemonApi
import dev.hirarki.magnex.feature.home.domain.PokemonError
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PokemonApiTest {
    private val config = AppConfig.from("production", "https://pokeapi.co/api/v2/")

    @Test
    fun successfulListing() =
        runTest {
            val responseBody =
                """
                {
                    "count": 1,
                    "next": null,
                    "previous": null,
                    "results": [
                        {
                            "name": "bulbasaur",
                            "url": "https://pokeapi.co/api/v2/pokemon/1/"
                        }
                    ]
                }
                """.trimIndent()
            val client =
                HttpClient(
                    MockEngine {
                        respond(
                            content = responseBody,
                            status = HttpStatusCode.OK,
                            headers =
                                headersOf(
                                    HttpHeaders.ContentType,
                                    ContentType.Application.Json.toString(),
                                ),
                        )
                    },
                ) {
                    expectSuccess = true
                    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                }

            val page = PokemonApi(client, config).getPage(10, 0)

            assertEquals(1, page.count)
            assertEquals("bulbasaur", page.results.single().name)
        }

    @Test
    fun detailAndNotFoundMapping() =
        runTest {
            val detailClient =
                HttpClient(
                    MockEngine {
                        respond(
                            content = """{"id":25,"name":"pikachu","abilities":[{"ability":{"name":"static"}}]}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                        )
                    },
                ) {
                    expectSuccess = true
                    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                }
            val detail = PokemonApi(detailClient, config).getDetail("pikachu")
            assertEquals("pikachu", detail.name)
            assertEquals("static", detail.abilities.single().ability.name)

            val missingClient =
                HttpClient(
                    MockEngine {
                        respond("{}", HttpStatusCode.NotFound)
                    },
                ) {
                    expectSuccess = true
                    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                }
            assertFailsWith<PokemonError.NotFound> {
                PokemonApi(missingClient, config).getDetail("missing")
            }
        }

    @Test
    fun httpErrorMapping() =
        runTest {
            suspend fun assertMapped(
                status: HttpStatusCode,
                expected: PokemonError,
            ) {
                val client =
                    HttpClient(MockEngine { respond("{}", status) }) {
                        expectSuccess = true
                        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                    }
                assertFailsWith(expected::class) {
                    PokemonApi(client, config).getDetail("pikachu")
                }
            }

            assertMapped(HttpStatusCode.BadRequest, PokemonError.BadRequest)
            assertMapped(HttpStatusCode.Unauthorized, PokemonError.Unauthorized)
            assertMapped(HttpStatusCode.TooManyRequests, PokemonError.RateLimited)
            assertMapped(HttpStatusCode.InternalServerError, PokemonError.Server)
        }
}
