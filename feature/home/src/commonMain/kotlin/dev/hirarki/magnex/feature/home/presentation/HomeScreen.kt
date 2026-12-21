package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hirarki.magnex.feature.home.domain.Pokemon
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is HomeEvent.NavigateToDetail) onOpenDetail(event.name)
        }
    }
    LaunchedEffect(listState, state.pokemon.size, state.hasNextPage) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .distinctUntilChanged()
            .collect { index ->
                if (state.hasNextPage && index >= state.pokemon.size - 3) viewModel.loadMore()
            }
    }

    Column(Modifier.fillMaxSize()) {
        Text("Pokémon", modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 8.dp), fontWeight = FontWeight.Bold)
        Button(onClick = onOpenSearch, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { Text("Search") }
        when {
            state.isLoading && state.pokemon.isEmpty() -> LoadingState()
            state.error != null && state.pokemon.isEmpty() -> ErrorState(state.error!!) { viewModel.loadInitial() }
            state.pokemon.isEmpty() -> EmptyState("No Pokémon found")
            else ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(state.pokemon, key = { _, pokemon -> pokemon.id }) { _, pokemon ->
                        PokemonListItem(pokemon) { viewModel.openDetail(pokemon) }
                    }
                    if (state.isLoadingMore) item { LinearProgressIndicator(Modifier.fillMaxWidth().padding(12.dp)) }
                    if (state.error != null) item { ErrorState(state.error!!) { viewModel.loadMore() } }
                }
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun PokemonListItem(
    pokemon: Pokemon,
    onClick: () -> Unit,
) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Text(pokemon.name.replaceFirstChar { it.titlecase() }, modifier = Modifier.padding(18.dp), fontWeight = FontWeight.Medium)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun EmptyState(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message) }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) { Text("Retry") }
    }
}
