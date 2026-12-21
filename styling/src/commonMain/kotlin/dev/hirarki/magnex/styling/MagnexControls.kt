package dev.hirarki.magnex.styling

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class MagnexButtonState(
    val text: String,
    val enabled: Boolean = true,
    val isLoading: Boolean = false,
)

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun MagnexPrimaryButton(
    state: MagnexButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = state.enabled && !state.isLoading,
        modifier = modifier.defaultMinSize(minHeight = MagnexSizes.touchTarget),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
                Text(state.text)
            } else {
                Text(state.text)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun MagnexSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = MagnexSizes.touchTarget),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 4.dp))
    }
}
