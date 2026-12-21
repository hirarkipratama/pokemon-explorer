package dev.hirarki.magnex.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hirarki.magnex.feature.home.domain.GetPokemonByNameUseCase
import dev.hirarki.magnex.feature.home.domain.GetPokemonPageUseCase
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.feature.home.domain.PokemonError
import dev.hirarki.magnex.feature.home.domain.SearchPokemonUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeEvent {
    data class NavigateToDetail(val name: String) : HomeEvent
}

data class HomeUiState(
    val pokemon: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasNextPage: Boolean = true,
    val error: String? = null,
    val isShowingCachedData: Boolean = false,
)

class HomeViewModel(private val getPage: GetPokemonPageUseCase) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState(isLoading = true))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private var nextOffset = 0
    private var loading = false

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 2)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init {
        loadInitial()
    }

    fun loadInitial() {
        if (loading) return
        _state.value = _state.value.copy(isLoading = true, error = null)
        loading = true
        viewModelScope.launch {
            try {
                val page = getPage(0)
                _state.value =
                    _state.value.copy(
                        pokemon = page.items,
                        hasNextPage = page.hasNextPage,
                        isLoading = false,
                        isShowingCachedData = page.isFromCache,
                    )
                nextOffset = page.items.size
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = error.message ?: "Unable to load Pokémon")
            } finally {
                loading = false
            }
        }
    }

    fun loadMore() {
        if (loading || !_state.value.hasNextPage) return
        loading = true
        _state.value = _state.value.copy(isLoadingMore = true, error = null)
        viewModelScope.launch {
            try {
                val page = getPage(nextOffset)
                val existingIds = _state.value.pokemon.map { it.id }.toSet()
                val additions = page.items.filter { it.id !in existingIds }
                _state.value =
                    _state.value.copy(
                        pokemon = _state.value.pokemon + additions,
                        isLoadingMore = false,
                        hasNextPage = page.hasNextPage,
                        isShowingCachedData = _state.value.isShowingCachedData || page.isFromCache,
                    )
                if (page.items.isNotEmpty()) nextOffset += page.items.size
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.value = _state.value.copy(isLoadingMore = false, error = error.message ?: "Unable to load more Pokémon")
            } finally {
                loading = false
            }
        }
    }

    fun openDetail(pokemon: Pokemon) {
        _events.tryEmit(HomeEvent.NavigateToDetail(pokemon.name))
    }
}

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val result: Pokemon? = null,
    val error: String? = null,
    val isNotFound: Boolean = false,
    val isInvalidQuery: Boolean = false,
)

sealed interface SearchEvent {
    data class NavigateToDetail(val name: String) : SearchEvent
}

class SearchViewModel(private val search: SearchPokemonUseCase) : ViewModel() {
    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private val _events = MutableSharedFlow<SearchEvent>(extraBufferCapacity = 2)
    val events: SharedFlow<SearchEvent> = _events.asSharedFlow()

    fun onQueryChange(query: String) {
        _state.value =
            _state.value.copy(
                query = query,
                error = null,
                result = null,
                isNotFound = false,
                isInvalidQuery = false,
            )
    }

    fun submit() {
        val query = _state.value.query
        _state.value =
            _state.value.copy(
                isLoading = true,
                error = null,
                result = null,
                isNotFound = false,
                isInvalidQuery = false,
            )
        viewModelScope.launch {
            try {
                val pokemon = search(query)
                _state.value = _state.value.copy(isLoading = false, result = pokemon)
            } catch (error: PokemonError.InvalidName) {
                _state.value = _state.value.copy(isLoading = false, error = error.message, isInvalidQuery = true)
            } catch (_: PokemonError.NotFound) {
                _state.value = _state.value.copy(isLoading = false, isNotFound = true)
            } catch (error: CancellationException) {
                throw error
            } catch (error: PokemonError) {
                _state.value = _state.value.copy(isLoading = false, error = error.message)
            } catch (_: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = "Unable to search Pokémon")
            }
        }
    }

    fun selectResult() {
        _state.value.result?.let { _events.tryEmit(SearchEvent.NavigateToDetail(it.name)) }
    }
}

data class DetailUiState(
    val pokemon: Pokemon? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class DetailViewModel(private val getByName: GetPokemonByNameUseCase) : ViewModel() {
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    fun load(name: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val pokemon = getByName(name)
                _state.value = _state.value.copy(pokemon = pokemon, isLoading = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: PokemonError) {
                _state.value = _state.value.copy(isLoading = false, pokemon = null, error = error.message)
            } catch (_: Exception) {
                _state.value = _state.value.copy(isLoading = false, pokemon = null, error = "Unable to load Pokémon")
            }
        }
    }
}
