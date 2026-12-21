package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.styling.MagnexIcon
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

private const val PAGINATION_PREFETCH_COUNT = 3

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
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { index ->
                val shouldPrefetch =
                    state.pokemon.isNotEmpty() &&
                        state.hasNextPage &&
                        index >= state.pokemon.size - PAGINATION_PREFETCH_COUNT
                if (shouldPrefetch) viewModel.loadMore()
            }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeader(state.isShowingCachedData, onOpenSearch)
        HomeContent(state, listState, viewModel, Modifier.weight(1f))
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun HomeHeader(
    isShowingCachedData: Boolean,
    onOpenSearch: () -> Unit,
) {
    Column(
        modifier =
            Modifier.widthIn(max = MagnexSizes.contentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = MagnexSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.large),
    ) {
        Column(
            modifier = Modifier.padding(top = MagnexSpacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(MagnexSpacing.small),
        ) {
            Text(
                "MagNex  /  Field research",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text("Discover Pokémon", style = MaterialTheme.typography.displaySmall)
        }
        OutlinedButton(
            onClick = onOpenSearch,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = MagnexSpacing.large, vertical = MagnexSpacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MagnexSpacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MagnexIcon(MagnexIcon.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(
                    "Search Pokémon",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        SavedDataIndicator(visible = isShowingCachedData)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun HomeContent(
    state: HomeUiState,
    listState: LazyListState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading && state.pokemon.isEmpty() ->
            ResearchStatePanel(
                ResearchPanelData(
                    title = "Loading the field guide",
                    message = "Pokémon entries will appear here.",
                    isLoading = true,
                ),
                modifier,
            )
        state.error != null && state.pokemon.isEmpty() ->
            ResearchStatePanel(
                ResearchPanelData(
                    title = "Could not load Pokémon",
                    message = state.error ?: "Try again in a moment.",
                    actionText = "Retry",
                ),
                modifier,
                viewModel::loadInitial,
            )
        state.pokemon.isEmpty() ->
            ResearchStatePanel(
                ResearchPanelData(
                    title = "No Pokémon yet",
                    message = "The field guide is empty.",
                ),
                modifier,
            )
        else -> PokemonList(state, listState, viewModel, modifier)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun PokemonList(
    state: HomeUiState,
    listState: LazyListState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.widthIn(max = MagnexSizes.contentMaxWidth).fillMaxWidth().then(modifier),
        contentPadding =
            PaddingValues(
                start = MagnexSpacing.screen,
                top = MagnexSpacing.large,
                end = MagnexSpacing.screen,
                bottom = MagnexSpacing.extraLarge,
            ),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        itemsIndexed(state.pokemon, key = { _, pokemon -> pokemon.id }) { index, pokemon ->
            PokemonListItem(pokemon) { viewModel.openDetail(pokemon) }
            if (index < state.pokemon.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 76.dp),
                )
            }
        }
        if (state.isLoadingMore) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(MagnexSpacing.section),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        "Loading more",
                        modifier = Modifier.padding(start = MagnexSpacing.medium),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        if (state.error != null && state.pokemon.isNotEmpty()) {
            item {
                ResearchStatePanel(
                    ResearchPanelData(
                        title = "More entries could not load",
                        message = state.error ?: "Try again in a moment.",
                        actionText = "Retry",
                    ),
                    onAction = viewModel::loadMore,
                )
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
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 68.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(onClick = onClick)
                .padding(horizontal = MagnexSpacing.medium, vertical = MagnexSpacing.large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "#${formatPokedexNumber(pokemon.id)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            text = pokemon.name.replaceFirstChar { it.titlecase() },
            modifier = Modifier.weight(1f).padding(start = MagnexSpacing.section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
