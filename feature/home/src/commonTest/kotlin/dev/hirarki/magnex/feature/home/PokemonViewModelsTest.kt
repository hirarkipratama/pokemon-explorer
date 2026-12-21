package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.feature.home.domain.GetPokemonPageUseCase
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.feature.home.domain.PokemonError
import dev.hirarki.magnex.feature.home.domain.PokemonPage
import dev.hirarki.magnex.feature.home.domain.PokemonRepository
import dev.hirarki.magnex.feature.home.domain.SearchPokemonUseCase
import dev.hirarki.magnex.feature.home.presentation.HomeViewModel
import dev.hirarki.magnex.feature.home.presentation.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PokemonViewModelsTest {
    @Test
    fun homeStateIdentifiesCachedPageData() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val viewModel = HomeViewModel(GetPokemonPageUseCase(CachedPageRepository))
                advanceUntilIdle()

                assertTrue(viewModel.state.value.isShowingCachedData)
                assertEquals(1, viewModel.state.value.pokemon.size)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun searchDistinguishesInvalidAndMissingNamesAndClearsStateOnEdit() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val viewModel = SearchViewModel(SearchPokemonUseCase(SearchRepository))

                viewModel.onQueryChange("!!!")
                viewModel.submit()
                advanceUntilIdle()
                assertTrue(viewModel.state.value.isInvalidQuery)
                assertFalse(viewModel.state.value.isNotFound)

                viewModel.onQueryChange("missingno")
                assertFalse(viewModel.state.value.isInvalidQuery)
                assertNull(viewModel.state.value.error)
                viewModel.submit()
                advanceUntilIdle()
                assertTrue(viewModel.state.value.isNotFound)

                viewModel.onQueryChange("pikachu")
                assertFalse(viewModel.state.value.isNotFound)
                assertNull(viewModel.state.value.result)
                viewModel.submit()
                advanceUntilIdle()
                assertEquals("pikachu", viewModel.state.value.result?.name)
            } finally {
                Dispatchers.resetMain()
            }
        }

    private object CachedPageRepository : PokemonRepository by EmptyRepository {
        override suspend fun getPage(
            offset: Int,
            limit: Int,
        ) = PokemonPage(listOf(Pokemon(1, "bulbasaur", isFromCache = true)), offset, false, isFromCache = true)
    }

    private object SearchRepository : PokemonRepository by EmptyRepository {
        override suspend fun search(name: String): Pokemon =
            when (name) {
                "missingno" -> throw PokemonError.NotFound
                else -> Pokemon(25, name)
            }
    }

    private object EmptyRepository : PokemonRepository {
        override suspend fun getPage(
            offset: Int,
            limit: Int,
        ) = PokemonPage(emptyList(), offset, false)

        override suspend fun getByName(name: String): Pokemon = Pokemon(1, name)

        override suspend fun search(name: String): Pokemon = Pokemon(1, name)

        override fun observeCachedPokemon(): Flow<List<Pokemon>> = flowOf(emptyList())

        override fun observeCachedPokemonDetail(name: String): Flow<Pokemon?> = flowOf(null)
    }
}
