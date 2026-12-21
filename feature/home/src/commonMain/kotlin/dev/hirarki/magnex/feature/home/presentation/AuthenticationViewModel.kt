package dev.hirarki.magnex.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hirarki.magnex.feature.home.domain.AuthenticationError
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
import dev.hirarki.magnex.feature.home.domain.LoginUseCase
import dev.hirarki.magnex.feature.home.domain.LogoutUseCase
import dev.hirarki.magnex.feature.home.domain.ObserveAuthenticationStateUseCase
import dev.hirarki.magnex.feature.home.domain.RegisterUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthenticationEvent {
    data class Message(val text: String) : AuthenticationEvent
}

data class AuthenticationUiState(
    val authentication: AuthenticationState = AuthenticationState.Loading,
    val isSubmitting: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
)

class AuthenticationViewModel(
    private val register: RegisterUseCase,
    private val login: LoginUseCase,
    private val logout: LogoutUseCase,
    observeAuthentication: ObserveAuthenticationStateUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthenticationUiState())
    val state: StateFlow<AuthenticationUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<AuthenticationEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AuthenticationEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            observeAuthentication().collect { authentication ->
                _state.value = _state.value.copy(authentication = authentication, isSubmitting = false)
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
    ) {
        submit {
            val user = register.invoke(name, email, password)
            _events.tryEmit(AuthenticationEvent.Message("Welcome, ${user.name}"))
        }
    }

    fun login(
        email: String,
        password: String,
    ) {
        submit {
            val user = login.invoke(email, password)
            _events.tryEmit(AuthenticationEvent.Message("Welcome back, ${user.name}"))
        }
    }

    fun logout() {
        submit {
            logout.invoke()
        }
    }

    fun clearErrors() {
        _state.value = _state.value.copy(nameError = null, emailError = null, passwordError = null, generalError = null)
    }

    private fun submit(action: suspend () -> Unit) {
        if (_state.value.isSubmitting) return
        val currentState = _state.value
        val submittingState =
            currentState.copy(
                isSubmitting = true,
                nameError = null,
                emailError = null,
                passwordError = null,
                generalError = null,
            )
        _state.value = submittingState
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: AuthenticationError.InvalidName) {
                _state.value = _state.value.copy(isSubmitting = false, nameError = error.message)
            } catch (error: AuthenticationError.InvalidEmail) {
                _state.value = _state.value.copy(isSubmitting = false, emailError = error.message)
            } catch (error: AuthenticationError.InvalidPassword) {
                _state.value = _state.value.copy(isSubmitting = false, passwordError = error.message)
            } catch (error: AuthenticationError) {
                _state.value = _state.value.copy(isSubmitting = false, generalError = error.message)
            } catch (error: Exception) {
                _state.value = _state.value.copy(isSubmitting = false, generalError = "Unable to complete authentication")
            }
        }
    }
}
