package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.styling.MagnexButtonState
import dev.hirarki.magnex.styling.MagnexIcon
import dev.hirarki.magnex.styling.MagnexPrimaryButton
import dev.hirarki.magnex.styling.MagnexSecondaryButton
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing
import org.koin.compose.viewmodel.koinViewModel

private data class SearchActions(
    val onQueryChange: (String) -> Unit,
    val onSubmit: () -> Unit,
    val onSelectResult: () -> Unit,
)

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun SearchScreen(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is SearchEvent.NavigateToDetail) onOpenDetail(event.name)
        }
    }

    SearchPage(
        state = state,
        onBack = onBack,
        actions =
            SearchActions(
                onQueryChange = viewModel::onQueryChange,
                onSubmit = viewModel::submit,
                onSelectResult = viewModel::selectResult,
            ),
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun SearchPage(
    state: SearchUiState,
    onBack: () -> Unit,
    actions: SearchActions,
) {
    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ResearchTopBar(title = "Search", onBack = onBack)
        Column(
            modifier =
                Modifier.widthIn(max = MagnexSizes.searchMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = MagnexSpacing.screen, vertical = MagnexSpacing.large),
            verticalArrangement = Arrangement.spacedBy(MagnexSpacing.large),
        ) {
            Text("Find a Pokémon", style = MaterialTheme.typography.headlineSmall)
            SearchField(state, actions)
            MagnexPrimaryButton(
                state =
                    MagnexButtonState(
                        text = if (state.isLoading) "Searching" else "Search",
                        isLoading = state.isLoading,
                    ),
                onClick = actions.onSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
            SearchFeedback(state, actions)
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun SearchField(
    state: SearchUiState,
    actions: SearchActions,
) {
    OutlinedTextField(
        value = state.query,
        onValueChange = actions.onQueryChange,
        label = { Text("Pokémon name") },
        leadingIcon = {
            MagnexIcon(MagnexIcon.Search, contentDescription = null, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            if (state.query.isNotEmpty()) {
                IconButton(
                    onClick = { actions.onQueryChange("") },
                    modifier = Modifier.size(MagnexSizes.touchTarget),
                ) {
                    MagnexIcon(
                        MagnexIcon.Clear,
                        contentDescription = "Clear search",
                        modifier = Modifier.size(MagnexSizes.icon),
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { actions.onSubmit() }),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun SearchFeedback(
    state: SearchUiState,
    actions: SearchActions,
) {
    when {
        state.isLoading ->
            ResearchStatePanel(
                ResearchPanelData(
                    title = "Searching the field guide",
                    message = "Looking for ${state.query.trim()}.",
                    isLoading = true,
                ),
            )
        state.isNotFound ->
            ResearchStatePanel(
                ResearchPanelData(
                    title = "No Pokémon found",
                    message = "Try another name or check the spelling.",
                ),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        state.error != null -> SearchError(state, actions.onSubmit)
        state.result != null -> SearchResult(state.result, actions.onSelectResult)
        state.query.isBlank() ->
            Text(
                "Search by Pokémon name.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun SearchError(
    state: SearchUiState,
    onRetry: () -> Unit,
) {
    ResearchStatePanel(
        panel =
            ResearchPanelData(
                title = if (state.isInvalidQuery) "Check the Pokémon name" else "Search unavailable",
                message = state.error ?: "Try again in a moment.",
                actionText = if (state.isInvalidQuery) null else "Try again",
            ),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        onAction = if (state.isInvalidQuery) null else onRetry,
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun SearchResult(
    pokemon: Pokemon,
    onOpenDetail: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = MagnexSpacing.small),
        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.medium),
    ) {
        Text("Pokédex entry", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(pokemon.name.replaceFirstChar { it.titlecase() }, style = MaterialTheme.typography.headlineSmall)
        Text(
            "#${formatPokedexNumber(pokemon.id)}",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SavedDataIndicator("Showing saved entry", visible = pokemon.isFromCache)
        MagnexSecondaryButton(
            text = "View Pokémon",
            onClick = onOpenDetail,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
