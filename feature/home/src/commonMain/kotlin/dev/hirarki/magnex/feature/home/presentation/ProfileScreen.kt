package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import dev.hirarki.magnex.styling.MagnexButtonState
import dev.hirarki.magnex.styling.MagnexPrimaryButton
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun ProfileScreen(
    name: String,
    email: String,
    isSubmitting: Boolean,
    onLogout: () -> Unit,
) {
    Column(
        modifier =
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MagnexSpacing.screen, vertical = MagnexSpacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileContent(name, email, isSubmitting, onLogout)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun ProfileContent(
    name: String,
    email: String,
    isSubmitting: Boolean,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = MagnexSizes.profileMaxWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.large),
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Your MagNex account",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        AccountDetail(label = "Name", value = name, valueStyle = MaterialTheme.typography.titleLarge)
        AccountDetail(label = "Email", value = email, valueStyle = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Account details", style = MaterialTheme.typography.titleMedium)
        AccountTypeRow()
        MagnexPrimaryButton(
            state =
                MagnexButtonState(
                    text = if (isSubmitting) "Signing out" else "Log out",
                    isLoading = isSubmitting,
                ),
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().padding(top = MagnexSpacing.large),
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AccountDetail(
    label: String,
    value: String,
    valueStyle: TextStyle,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MagnexSpacing.small)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text(value, style = valueStyle)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AccountTypeRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Account type",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Local", style = MaterialTheme.typography.bodyMedium)
    }
}
