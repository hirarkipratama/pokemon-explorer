package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.feature.home.domain.GetPokemonPageUseCase
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.feature.home.domain.PokemonError
import dev.hirarki.magnex.feature.home.domain.PokemonPage
import dev.hirarki.magnex.feature.home.domain.PokemonRepository
import dev.hirarki.magnex.feature.home.domain.SearchPokemonUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PokemonUseCaseTest {
    @Test
    fun normalizedSearchAndInvalidInput() =
        runTest {
            val repository = FakePokemonRepository()
            val useCase = SearchPokemonUseCase(repository)

            assertEquals("pikachu", useCase("  PIKACHU ").name)
            assertFailsWith<PokemonError.InvalidName> { useCase("!!!") }
        }

    @Test
    fun paginationRequestsTenItemOffsets() =
        runTest {
            val repository = PagingPokemonRepository()
            val useCase = GetPokemonPageUseCase(repository)

            val first = useCase(0)
            val second = useCase(10)

            assertEquals(listOf(0 to 10, 10 to 10), repository.requests)
            assertEquals(10, first.items.size)
            assertEquals(10, second.items.size)
            assertEquals(11, second.items.first().id)
        }

    private class PagingPokemonRepository : PokemonRepository {
        val requests = mutableListOf<Pair<Int, Int>>()

        override suspend fun getPage(
            offset: Int,
            limit: Int,
        ): PokemonPage {
            requests += offset to limit
            val startId = offset + 1
            val items = (startId until startId + limit).map { Pokemon(it, "pokemon-$it") }
            return PokemonPage(items, offset, offset == 0)
        }

        override suspend fun getByName(name: String): Pokemon = Pokemon(25, name)

        override suspend fun search(name: String): Pokemon = Pokemon(25, name)

        override fun observeCachedPokemon(): Flow<List<Pokemon>> = flowOf(emptyList())

        override fun observeCachedPokemonDetail(name: String): Flow<Pokemon?> = flowOf(null)
    }

    private class FakePokemonRepository : PokemonRepository {
        override suspend fun getPage(
            offset: Int,
            limit: Int,
        ): PokemonPage = PokemonPage(emptyList(), offset, false)

        override suspend fun getByName(name: String): Pokemon = Pokemon(25, name)

        override suspend fun search(name: String): Pokemon = Pokemon(25, name)

        override fun observeCachedPokemon(): Flow<List<Pokemon>> = flowOf(emptyList())

        override fun observeCachedPokemonDetail(name: String): Flow<Pokemon?> = flowOf(null)
    }
}
