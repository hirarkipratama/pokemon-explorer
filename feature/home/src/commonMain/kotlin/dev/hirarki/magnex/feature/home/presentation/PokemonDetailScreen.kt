@file:Suppress("ktlint:standard:function-naming")

package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.hirarki.magnex.feature.home.domain.Pokemon
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun DetailScreen(
    name: String,
    onBack: () -> Unit,
    viewModel: DetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(name) { viewModel.load(name) }

    DetailPage(
        state = state,
        name = name,
        onBack = onBack,
        onRetry = { viewModel.load(name) },
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun DetailPage(
    state: DetailUiState,
    name: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ResearchTopBar(title = "Pokémon record", onBack = onBack)
        when {
            state.isLoading || (state.pokemon == null && state.error == null) ->
                ResearchStatePanel(
                    panel =
                        ResearchPanelData(
                            title = "Loading Pokémon record",
                            message = "Preparing ${name.replaceFirstChar { it.titlecase() }}.",
                            isLoading = true,
                        ),
                    modifier = Modifier.weight(1f),
                )
            state.error != null ->
                ResearchStatePanel(
                    panel =
                        ResearchPanelData(
                            title = "Record unavailable",
                            message = state.error ?: "Try again in a moment.",
                            actionText = "Retry",
                        ),
                    modifier = Modifier.weight(1f),
                    onAction = onRetry,
                )
            state.pokemon != null -> DetailContent(state.pokemon)
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun DetailContent(pokemon: Pokemon) {
    Column(
        modifier =
            Modifier.widthIn(max = MagnexSizes.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MagnexSpacing.screen, vertical = MagnexSpacing.large),
        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.large),
    ) {
        Text(
            "Pokédex #${formatPokedexNumber(pokemon.id)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(pokemon.name.replaceFirstChar { it.titlecase() }, style = MaterialTheme.typography.displaySmall)
        SavedDataIndicator("Showing saved record", visible = pokemon.isFromCache)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        AbilitiesSection(pokemon)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AbilitiesSection(pokemon: Pokemon) {
    Column(verticalArrangement = Arrangement.spacedBy(MagnexSpacing.medium)) {
        Text("Abilities", style = MaterialTheme.typography.titleLarge)
        if (pokemon.abilities.isEmpty()) {
            Text(
                "No abilities are available for this record.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            pokemon.abilities.forEachIndexed { index, ability ->
                AbilityItem(
                    number = index.inc(),
                    name = ability.name.replace('-', ' ').replaceFirstChar { it.titlecase() },
                    showDivider = index < pokemon.abilities.lastIndex,
                )
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AbilityItem(
    number: Int,
    name: String,
    showDivider: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MagnexSpacing.small)) {
        Text(
            "Ability $number",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(name, style = MaterialTheme.typography.titleMedium)
        if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
