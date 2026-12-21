package dev.hirarki.magnex.feature.home.data.remote

import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.feature.home.domain.PokemonError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException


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

class PokemonApi(
    private val client: HttpClient,
    private val config: AppConfig,
) {
    suspend fun getPage(
        limit: Int,
        offset: Int,
    ): PokemonListDto =
        try {
            client.get("${config.apiBaseUrl.trimEnd('/')}/pokemon") {
                parameter("limit", limit)
                parameter("offset", offset)
            }.body()
        } catch (error: Throwable) {
            throw mapError(error)
        }

    suspend fun getDetail(name: String): PokemonDetailDto =
        try {
            client.get("${config.apiBaseUrl.trimEnd('/')}/pokemon/${normalizePathName(name)}").body()
        } catch (error: Throwable) {
            throw mapError(error)
        }

    private fun normalizePathName(name: String): String = name.trim().lowercase().replace(' ', '-')

    private fun mapError(error: Throwable): PokemonError =
        when (error) {
            is CancellationException -> throw error
            is ResponseException ->
                when (error.response.status) {
                    HttpStatusCode.BadRequest -> PokemonError.BadRequest
                    HttpStatusCode.Unauthorized -> PokemonError.Unauthorized
                    HttpStatusCode.NotFound -> PokemonError.NotFound
                    HttpStatusCode.TooManyRequests -> PokemonError.RateLimited
                    else -> if (error.response.status.value >= 500) PokemonError.Server else PokemonError.Network
                }
            is HttpRequestTimeoutException -> PokemonError.Timeout
            is SerializationException -> PokemonError.InvalidResponse
            else -> PokemonError.Network
        }
}
