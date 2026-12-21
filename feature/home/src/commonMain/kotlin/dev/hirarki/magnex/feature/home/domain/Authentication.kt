package dev.hirarki.magnex.feature.home.domain

import kotlinx.coroutines.flow.Flow

sealed class AuthenticationError(message: String) : Exception(message) {
    data object InvalidName : AuthenticationError("Name is required")

    data object InvalidEmail : AuthenticationError("Enter a valid email address")

    data object InvalidPassword : AuthenticationError("Password must be at least 8 characters")

    data object DuplicateEmail : AuthenticationError("An account with this email already exists")

    data object InvalidCredentials : AuthenticationError("Email or password is incorrect")

    data object StorageFailure : AuthenticationError("Unable to access local account data")
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: Long,
)

sealed interface AuthenticationState {
    data object Unauthenticated : AuthenticationState

    data object Loading : AuthenticationState

    data class Authenticated(val user: User) : AuthenticationState
}

interface AuthenticationRepository {
    suspend fun register(
        name: String,
        email: String,
        password: String,
    ): User

    suspend fun login(
        email: String,
        password: String,
    ): User

    suspend fun logout()

    suspend fun getCurrentUser(): User?

    fun observeAuthenticationState(): Flow<AuthenticationState>
}

class RegisterUseCase(private val repository: AuthenticationRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
    ): User {
        validateName(name)
        validateEmail(email)
        validatePassword(password)
        return repository.register(name.trim(), email.trim().lowercase(), password)
    }

    private fun validateName(name: String) {
        if (name.trim().isEmpty()) throw AuthenticationError.InvalidName
    }

    private fun validateEmail(email: String) {
        val normalized = email.trim()
        if (!normalized.matches(EMAIL_REGEX)) throw AuthenticationError.InvalidEmail
    }

    private fun validatePassword(password: String) {
        if (password.length < 8) throw AuthenticationError.InvalidPassword
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

class LoginUseCase(private val repository: AuthenticationRepository) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ): User {
        if (!email.trim().matches(EMAIL_REGEX)) throw AuthenticationError.InvalidEmail
        if (password.isEmpty()) throw AuthenticationError.InvalidPassword
        return repository.login(email.trim().lowercase(), password)
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

class LogoutUseCase(private val repository: AuthenticationRepository) {
    suspend operator fun invoke() = repository.logout()
}

class GetCurrentUserUseCase(private val repository: AuthenticationRepository) {
    suspend operator fun invoke(): User? = repository.getCurrentUser()
}

class ObserveAuthenticationStateUseCase(private val repository: AuthenticationRepository) {
    operator fun invoke(): Flow<AuthenticationState> = repository.observeAuthenticationState()
}
