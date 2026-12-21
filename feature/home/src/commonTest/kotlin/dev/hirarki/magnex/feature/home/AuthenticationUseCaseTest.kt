package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.feature.home.domain.AuthenticationError
import dev.hirarki.magnex.feature.home.domain.AuthenticationRepository
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
import dev.hirarki.magnex.feature.home.domain.GetCurrentUserUseCase
import dev.hirarki.magnex.feature.home.domain.LoginUseCase
import dev.hirarki.magnex.feature.home.domain.LogoutUseCase
import dev.hirarki.magnex.feature.home.domain.RegisterUseCase
import dev.hirarki.magnex.feature.home.domain.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthenticationUseCaseTest {
    private class FakeRepository : AuthenticationRepository {
        val accounts = mutableMapOf<String, Pair<User, String>>()
        val state = MutableStateFlow<AuthenticationState>(AuthenticationState.Unauthenticated)

        override suspend fun register(
            name: String,
            email: String,
            password: String,
        ): User {
            if (accounts.containsKey(email)) throw AuthenticationError.DuplicateEmail
            val user = User("1", name, email, 0)
            accounts[email] = user to password
            state.value = AuthenticationState.Authenticated(user)
            return user
        }

        override suspend fun login(
            email: String,
            password: String,
        ): User {
            val account = accounts[email] ?: throw AuthenticationError.InvalidCredentials
            if (account.second != password) throw AuthenticationError.InvalidCredentials
            state.value = AuthenticationState.Authenticated(account.first)
            return account.first
        }

        override suspend fun logout() {
            state.value = AuthenticationState.Unauthenticated
        }

        override suspend fun getCurrentUser(): User? = (state.value as? AuthenticationState.Authenticated)?.user

        override fun observeAuthenticationState(): Flow<AuthenticationState> = state
    }

    @Test fun successfulRegistrationAndRestoration() =
        runTest {
            val repository = FakeRepository()
            val user = RegisterUseCase(repository)("Ada", "Ada@Example.com", "password123")
            assertEquals("ada@example.com", user.email)
            assertEquals(user, GetCurrentUserUseCase(repository)())
        }

    @Test fun duplicateEmail() =
        runTest {
            val repository = FakeRepository()
            val register = RegisterUseCase(repository)
            register("Ada", "ada@example.com", "password123")
            assertFailsWith<AuthenticationError.DuplicateEmail> {
                register("Grace", "ADA@example.com", "password456")
            }
        }

    @Test fun invalidEmail() =
        runTest {
            assertFailsWith<AuthenticationError.InvalidEmail> {
                RegisterUseCase(FakeRepository())("Ada", "invalid", "password123")
            }
        }

    @Test fun invalidPassword() =
        runTest {
            assertFailsWith<AuthenticationError.InvalidPassword> {
                RegisterUseCase(FakeRepository())("Ada", "ada@example.com", "short")
            }
        }

    @Test fun successfulLoginAndIncorrectPassword() =
        runTest {
            val repository = FakeRepository()
            val register = RegisterUseCase(repository)
            register("Ada", "ada@example.com", "password123")
            assertEquals("Ada", LoginUseCase(repository)("ada@example.com", "password123").name)
            assertFailsWith<AuthenticationError.InvalidCredentials> {
                LoginUseCase(repository)("ada@example.com", "wrong-password")
            }
        }

    @Test fun logoutAndObservation() =
        runTest {
            val repository = FakeRepository()
            val register = RegisterUseCase(repository)
            register("Ada", "ada@example.com", "password123")
            assertTrue(repository.state.value is AuthenticationState.Authenticated)
            LogoutUseCase(repository)()
            assertEquals(AuthenticationState.Unauthenticated, repository.state.value)
            assertNull(GetCurrentUserUseCase(repository)())
        }
}
