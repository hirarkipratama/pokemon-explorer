@file:Suppress("ktlint:standard:function-naming")

package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
import dev.hirarki.magnex.styling.MagnexSpacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun AuthenticationScreen(viewModel: AuthenticationViewModel = koinViewModel()) {
    val uiState by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is AuthenticationEvent.Message) snackbarHostState.showSnackbar(event.text)
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (val authentication = uiState.authentication) {
            AuthenticationState.Loading ->
                Box(
                    Modifier.fillMaxSize().safeDrawingPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MagnexSpacing.medium),
                    ) {
                        CircularProgressIndicator()
                        Text("Checking your account", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            AuthenticationState.Unauthenticated -> AuthForm(uiState, viewModel)
            is AuthenticationState.Authenticated ->
                ProfileScreen(
                    authentication.user.name,
                    authentication.user.email,
                    uiState.isSubmitting,
                    viewModel::logout,
                )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
        )
    }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun AuthForm(
    uiState: AuthenticationUiState,
    viewModel: AuthenticationViewModel,
) {
    var isRegistering by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var confirmationError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }
    val form = AuthFormValues(isRegistering, name, email, password, confirmation)
    val submit = { submitAuthentication(form, viewModel) { confirmationError = it } }
    val model =
        AuthFormModel(
            uiState = uiState,
            isRegistering = isRegistering,
            name = name,
            email = email,
            password = password,
            confirmation = confirmation,
            confirmationError = confirmationError,
            passwordVisible = passwordVisible,
            confirmationVisible = confirmationVisible,
        )
    val actions =
        AuthFormActions(
            onNameChange = { name = it },
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onConfirmationChange = {
                confirmation = it
                confirmationError = null
            },
            onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
            onConfirmationVisibilityChange = { confirmationVisible = !confirmationVisible },
            onSubmit = submit,
            onModeToggle = {
                isRegistering = !isRegistering
                confirmationError = null
                viewModel.clearErrors()
            },
        )

    AuthFormLayout(model, actions)
}
