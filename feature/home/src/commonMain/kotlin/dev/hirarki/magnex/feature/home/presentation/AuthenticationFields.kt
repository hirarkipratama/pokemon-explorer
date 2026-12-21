@file:Suppress("ktlint:standard:function-naming")

package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import dev.hirarki.magnex.styling.MagnexButtonState
import dev.hirarki.magnex.styling.MagnexIcon
import dev.hirarki.magnex.styling.MagnexPrimaryButton
import dev.hirarki.magnex.styling.MagnexSizes
import dev.hirarki.magnex.styling.MagnexSpacing

internal data class AuthPasswordFieldState(
    val value: String,
    val label: String,
    val error: String?,
    val visible: Boolean,
    val imeAction: ImeAction,
)

internal data class AuthFormValues(
    val isRegistering: Boolean,
    val name: String,
    val email: String,
    val password: String,
    val confirmation: String,
)

internal data class AuthFormModel(
    val uiState: AuthenticationUiState,
    val isRegistering: Boolean,
    val name: String,
    val email: String,
    val password: String,
    val confirmation: String,
    val confirmationError: String?,
    val passwordVisible: Boolean,
    val confirmationVisible: Boolean,
)

internal data class AuthFormActions(
    val onNameChange: (String) -> Unit,
    val onEmailChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val onConfirmationChange: (String) -> Unit,
    val onPasswordVisibilityChange: () -> Unit,
    val onConfirmationVisibilityChange: () -> Unit,
    val onSubmit: () -> Unit,
    val onModeToggle: () -> Unit,
)

internal fun submitAuthentication(
    form: AuthFormValues,
    viewModel: AuthenticationViewModel,
    onConfirmationError: (String?) -> Unit,
) {
    if (form.isRegistering && form.confirmation != form.password) {
        onConfirmationError("Passwords do not match")
        return
    }
    onConfirmationError(null)
    if (form.isRegistering) {
        viewModel.register(form.name, form.email, form.password)
    } else {
        viewModel.login(form.email, form.password)
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
internal fun AuthFormLayout(
    model: AuthFormModel,
    actions: AuthFormActions,
) {
    Column(
        modifier =
            Modifier.fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MagnexSpacing.screen, vertical = MagnexSpacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = MagnexSizes.formMaxWidth).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MagnexSpacing.large),
        ) {
            AuthBrand()
            AuthHeading(model.isRegistering)
            AuthFormFields(model, actions)
            AuthGeneralError(model.uiState.generalError)
            MagnexPrimaryButton(
                state =
                    MagnexButtonState(
                        text =
                            when {
                                model.uiState.isSubmitting && model.isRegistering -> "Creating account"
                                model.uiState.isSubmitting -> "Signing in"
                                model.isRegistering -> "Create account"
                                else -> "Sign in"
                            },
                        isLoading = model.uiState.isSubmitting,
                    ),
                onClick = actions.onSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
            AuthModeSwitch(model.isRegistering, actions.onModeToggle)
        }
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthFormFields(
    model: AuthFormModel,
    actions: AuthFormActions,
) {
    if (model.isRegistering) AuthNameField(model.name, model.uiState.nameError, actions.onNameChange)
    AuthEmailField(model.email, model.uiState.emailError, actions.onEmailChange)
    PasswordField(
        AuthPasswordFieldState(
            value = model.password,
            label = "Password",
            error = model.uiState.passwordError,
            visible = model.passwordVisible,
            imeAction = if (model.isRegistering) ImeAction.Next else ImeAction.Done,
        ),
        onValueChange = actions.onPasswordChange,
        onVisibilityChange = actions.onPasswordVisibilityChange,
        onDone = if (model.isRegistering) ({}) else actions.onSubmit,
    )
    if (model.isRegistering) {
        PasswordField(
            AuthPasswordFieldState(
                value = model.confirmation,
                label = "Confirm password",
                error = model.confirmationError,
                visible = model.confirmationVisible,
                imeAction = ImeAction.Done,
            ),
            onValueChange = actions.onConfirmationChange,
            onVisibilityChange = actions.onConfirmationVisibilityChange,
            onDone = actions.onSubmit,
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthBrand() {
    Column(verticalArrangement = Arrangement.spacedBy(MagnexSpacing.small)) {
        Text("MagNex", style = MaterialTheme.typography.titleLarge)
        Text(
            "Pokémon field research",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthHeading(isRegistering: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(MagnexSpacing.small)) {
        Text(
            if (isRegistering) "Create your account" else "Welcome back",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            if (isRegistering) "Set up your MagNex account." else "Sign in to continue to your field guide.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthNameField(
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Name") },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthEmailField(
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Email") },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun PasswordField(
    state: AuthPasswordFieldState,
    onValueChange: (String) -> Unit,
    onVisibilityChange: () -> Unit,
    onDone: () -> Unit,
) {
    OutlinedTextField(
        value = state.value,
        onValueChange = onValueChange,
        label = { Text(state.label) },
        isError = state.error != null,
        supportingText = state.error?.let { { Text(it) } },
        visualTransformation = if (state.visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onVisibilityChange) {
                MagnexIcon(
                    icon = if (state.visible) MagnexIcon.VisibilityOff else MagnexIcon.Visibility,
                    contentDescription = if (state.visible) "Hide ${state.label}" else "Show ${state.label}",
                    modifier = Modifier.size(MagnexSizes.icon),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = state.imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthGeneralError(error: String?) {
    error?.let {
        Text(
            it,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthModeSwitch(
    isRegistering: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (isRegistering) "Already have an account?" else "New to MagNex?",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(
            onClick = onToggle,
            modifier = Modifier.heightIn(min = MagnexSizes.touchTarget),
        ) {
            Text(if (isRegistering) "Sign in" else "Create account")
        }
    }
}
