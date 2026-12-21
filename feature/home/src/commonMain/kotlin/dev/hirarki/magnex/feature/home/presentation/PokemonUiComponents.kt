package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.hirarki.magnex.styling.LocalMagnexExtendedColors
import dev.hirarki.magnex.styling.MagnexButtonState
import dev.hirarki.magnex.styling.MagnexIcon
import dev.hirarki.magnex.styling.MagnexPrimaryButton
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing

private const val POKEDEX_NUMBER_WIDTH = 3
private const val STATE_FADE_IN_DURATION_MS = 140
private const val STATE_FADE_OUT_DURATION_MS = 100
private const val STATE_RESIZE_DURATION_MS = 160

internal fun formatPokedexNumber(id: Int): String = id.toString().padStart(POKEDEX_NUMBER_WIDTH, '0')

internal data class ResearchPanelData(
    val title: String,
    val message: String,
    val isLoading: Boolean = false,
    val actionText: String? = null,
)

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
internal fun SavedDataIndicator(
    text: String = "Showing saved Pokémon",
    visible: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMagnexExtendedColors.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(STATE_FADE_IN_DURATION_MS)),
        exit = fadeOut(animationSpec = tween(STATE_FADE_OUT_DURATION_MS)),
    ) {
        Surface(
            color = colors.offlineContainer,
            contentColor = colors.onOfflineContainer,
            shape = MaterialTheme.shapes.extraSmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = MagnexSpacing.medium, vertical = MagnexSpacing.small),
            )
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
internal fun ResearchStatePanel(
    panel: ResearchPanelData,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier =
            modifier.fillMaxWidth()
                .animateContentSize(animationSpec = tween(STATE_RESIZE_DURATION_MS))
                .padding(horizontal = MagnexSpacing.screen, vertical = MagnexSpacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.medium),
    ) {
        AnimatedVisibility(
            visible = panel.isLoading,
            enter = fadeIn(animationSpec = tween(STATE_FADE_IN_DURATION_MS)),
            exit = fadeOut(animationSpec = tween(STATE_FADE_OUT_DURATION_MS)),
        ) {
            CircularProgressIndicator()
        }
        Text(panel.title, style = MaterialTheme.typography.titleLarge)
        Text(
            panel.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (panel.actionText != null && onAction != null) {
            MagnexPrimaryButton(
                state = MagnexButtonState(text = panel.actionText),
                onClick = onAction,
            )
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
internal fun ResearchTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Row(
        modifier =
            Modifier.widthIn(max = MagnexSizes.contentMaxWidth)
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = MagnexSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(MagnexSizes.touchTarget)) {
            MagnexIcon(
                MagnexIcon.Back,
                contentDescription = "Back",
                modifier = Modifier.size(MagnexSizes.icon),
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = MagnexSpacing.small),
        )
    }
}
