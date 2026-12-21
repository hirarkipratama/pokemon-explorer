package dev.hirarki.magnex.feature.home.domain

import kotlinx.coroutines.flow.Flow

const val POKEMON_PAGE_SIZE = 10

data class PokemonAbility(val name: String)

data class Pokemon(
    val id: Int,
    val name: String,
    val apiUrl: String? = null,
    val abilities: List<PokemonAbility> = emptyList(),
    val cachedAt: Long = 0L,
    val isFromCache: Boolean = false,
)

data class PokemonPage(
    val items: List<Pokemon>,
    val offset: Int,
    val hasNextPage: Boolean,
    val isFromCache: Boolean = false,
)

sealed class PokemonError(message: String) : Exception(message) {
    data object InvalidName : PokemonError("Enter a valid Pokémon name")

    data object NotFound : PokemonError("Pokémon not found")

    data object BadRequest : PokemonError("The Pokémon request is invalid")

    data object Unauthorized : PokemonError("The Pokémon API request was unauthorized")

    data object RateLimited : PokemonError("Too many requests. Please try again later")

    data object Server : PokemonError("The Pokémon API is currently unavailable")

    data object Timeout : PokemonError("The Pokémon API timed out")

    data object InvalidResponse : PokemonError("The Pokémon API returned invalid data")

    data object Offline : PokemonError("You are offline. Showing cached data where available")

    data object Network : PokemonError("Unable to reach the Pokémon API")

    data object Storage : PokemonError("Unable to access cached Pokémon data")
}

sealed interface PokemonResult<out T> {
    data class Success<T>(val value: T) : PokemonResult<T>

    data class Failure(val error: PokemonError) : PokemonResult<Nothing>
}

interface PokemonRepository {
    suspend fun getPage(
        offset: Int,
        limit: Int = POKEMON_PAGE_SIZE,
    ): PokemonPage

    suspend fun getByName(name: String): Pokemon

    suspend fun search(name: String): Pokemon

    fun observeCachedPokemon(): Flow<List<Pokemon>>

    fun observeCachedPokemonDetail(name: String): Flow<Pokemon?>
}

class GetPokemonPageUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(offset: Int): PokemonPage = repository.getPage(offset)
}

class GetPokemonByNameUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(name: String): Pokemon = repository.getByName(name)
}

class SearchPokemonUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(name: String): Pokemon {
        val normalized = name.trim().lowercase()
        if (normalized.isBlank() || !normalized.matches(Regex("^[a-z0-9 -]+$"))) {
            throw PokemonError.InvalidName
        }
        return repository.search(normalized)
    }
}

class ObserveCachedPokemonUseCase(private val repository: PokemonRepository) {
    operator fun invoke(): Flow<List<Pokemon>> = repository.observeCachedPokemon()
}

class ObserveCachedPokemonDetailUseCase(private val repository: PokemonRepository) {
    operator fun invoke(name: String): Flow<Pokemon?> = repository.observeCachedPokemonDetail(name)
}
