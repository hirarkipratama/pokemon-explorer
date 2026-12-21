package dev.hirarki.magnex.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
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

    Column(
        modifier = Modifier.safeContentPadding().fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (val authentication = uiState.authentication) {
            AuthenticationState.Loading -> CircularProgressIndicator()
            AuthenticationState.Unauthenticated -> AuthForm(uiState, viewModel)
            is AuthenticationState.Authenticated ->
                Profile(
                    authentication.user.name,
                    authentication.user.email,
                    uiState.isSubmitting,
                    viewModel::logout,
                )
        }
        SnackbarHost(snackbarHostState)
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
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    Text(if (isRegistering) "Create account" else "Sign in")
    if (isRegistering) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
    }
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") },
        isError = uiState.emailError != null,
        supportingText = uiState.emailError?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation(),
        isError = uiState.passwordError != null,
        supportingText = uiState.passwordError?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
    if (isRegistering) {
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmPasswordError = null
            },
            label = { Text("Confirm password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = confirmPasswordError != null,
            supportingText = confirmPasswordError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
    uiState.generalError?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }

    if (uiState.isSubmitting) {
        CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
    } else {
        Button(
            onClick = {
                if (isRegistering) {
                    if (confirmPassword != password) {
                        confirmPasswordError = "Passwords do not match"
                    } else {
                        confirmPasswordError = null
                        viewModel.register(name, email, password)
                    }
                } else {
                    viewModel.login(email, password)
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) { Text(if (isRegistering) "Register" else "Login") }
    }
    TextButton(onClick = {
        isRegistering = !isRegistering
        viewModel.clearErrors()
    }) { Text(if (isRegistering) "Already have an account? Login" else "New here? Create account") }
}

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
private fun Profile(
    name: String,
    email: String,
    isSubmitting: Boolean,
    onLogout: () -> Unit,
) {
    Text("Profile")
    Text(name, modifier = Modifier.padding(top = 16.dp))
    Text(email, modifier = Modifier.padding(top = 8.dp))
    if (isSubmitting) {
        CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
    } else {
        Button(onClick = onLogout, modifier = Modifier.padding(top = 16.dp)) { Text("Logout") }
    }
}
