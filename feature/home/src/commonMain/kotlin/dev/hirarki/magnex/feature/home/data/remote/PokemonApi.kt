package dev.hirarki.magnex.feature.home.data.remote

import dev.hirarki.magnex.feature.home.domain.PokemonError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

private const val POKEAPI_BASE_URL = "https://pokeapi.co/api/v2"

@Serializable
data class PokemonListDto(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<PokemonResultDto>,
)

@Serializable
data class PokemonResultDto(
    val name: String,
    val url: String,
)

@Serializable
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val abilities: List<PokemonAbilitySlotDto>,
)

@Serializable
data class PokemonAbilitySlotDto(
    val ability: PokemonAbilityDto,
)

@Serializable
data class PokemonAbilityDto(val name: String)

class PokemonApi(private val client: HttpClient) {
    suspend fun getPage(limit: Int, offset: Int): PokemonListDto =
        try {
            client.get("$POKEAPI_BASE_URL/pokemon") {
                parameter("limit", limit)
                parameter("offset", offset)
            }.body()
        } catch (error: Throwable) {
            throw mapError(error)
        }

    suspend fun getDetail(name: String): PokemonDetailDto =
        try {
            client.get("$POKEAPI_BASE_URL/pokemon/${normalizePathName(name)}").body()
        } catch (error: Throwable) {
            throw mapError(error)
        }

    private fun normalizePathName(name: String): String =
        name.trim().lowercase().replace(' ', '-')

    private fun mapError(error: Throwable): PokemonError =
        when (error) {
            is ResponseException ->
                if (error.response.status == HttpStatusCode.NotFound) PokemonError.NotFound
                else PokemonError.Network
            is HttpRequestTimeoutException -> PokemonError.Offline
            else -> PokemonError.Network
        }
}
