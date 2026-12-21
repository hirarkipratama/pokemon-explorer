package dev.hirarki.magnex.feature.home.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import dev.hirarki.magnex.database.MagNexDatabase
import dev.hirarki.magnex.feature.home.data.PasswordHasher
import dev.hirarki.magnex.feature.home.data.decodeHexBytes
import dev.hirarki.magnex.feature.home.data.toHexString
import dev.hirarki.magnex.feature.home.domain.AuthenticationError
import dev.hirarki.magnex.feature.home.domain.AuthenticationRepository
import dev.hirarki.magnex.feature.home.domain.AuthenticationState
import dev.hirarki.magnex.feature.home.domain.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthenticationRepositoryImpl(
    private val database: MagNexDatabase,
    private val passwordHasher: PasswordHasher,
) : AuthenticationRepository {
    override suspend fun register(
        name: String,
        email: String,
        password: String,
    ): User {
        val normalizedEmail = email.trim().lowercase()
        if (database.authQueries.selectUserByEmail(normalizedEmail).executeAsOneOrNull() != null) {
            throw AuthenticationError.DuplicateEmail
        }

        val salt = passwordHasher.generateSalt()
        val hash = passwordHasher.hash(password, salt)
        val id = generateId()
        val createdAt = 0L

        return try {
            val user = User(id, name.trim(), normalizedEmail, createdAt)
            database.transaction {
                database.authQueries.insertUser(
                    id = id,
                    name = name.trim(),
                    email = normalizedEmail,
                    passwordHash = hash.toHexString(),
                    passwordSalt = salt.toHexString(),
                    createdAt = createdAt,
                )
                database.authQueries.clearSession()
                database.authQueries.insertSession(
                    id = generateId(),
                    userId = user.id,
                    createdAt = 0L,
                )
            }
            user
        } catch (error: AuthenticationError) {
            throw error
        } catch (error: Exception) {
            throw AuthenticationError.StorageFailure
        }
    }

    override suspend fun login(
        email: String,
        password: String,
    ): User {
        val normalizedEmail = email.trim().lowercase()
        val record =
            try {
                database.authQueries.selectUserByEmail(normalizedEmail).executeAsOneOrNull()
            } catch (error: Exception) {
                throw AuthenticationError.StorageFailure
            } ?: throw AuthenticationError.InvalidCredentials

        val verified =
            passwordHasher.verify(
                password,
                record.passwordSalt.decodeHexBytes(),
                record.passwordHash.decodeHexBytes(),
            )
        if (!verified) throw AuthenticationError.InvalidCredentials

        val user = User(record.id, record.name, record.email, record.createdAt)
        createSession(user)
        return user
    }

    override suspend fun logout() {
        try {
            database.authQueries.clearSession()
        } catch (error: Exception) {
            throw AuthenticationError.StorageFailure
        }
    }

    override suspend fun getCurrentUser(): User? =
        try {
            database.authQueries.selectCurrentUser().executeAsOneOrNull()?.let { record ->
                User(record.id, record.name, record.email, record.createdAt)
            }
        } catch (error: Exception) {
            throw AuthenticationError.StorageFailure
        }

    override fun observeAuthenticationState(): Flow<AuthenticationState> =
        database.authQueries.observeCurrentUser()
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { record ->
                if (record == null) {
                    AuthenticationState.Unauthenticated
                } else {
                    AuthenticationState.Authenticated(User(record.id, record.name, record.email, record.createdAt))
                }
            }

    private fun createSession(user: User) {
        try {
            database.transaction {
                database.authQueries.clearSession()
                database.authQueries.insertSession(
                    id = generateId(),
                    userId = user.id,
                    createdAt = 0L,
                )
            }
        } catch (error: Exception) {
            throw AuthenticationError.StorageFailure
        }
    }

    private fun generateId(): String = passwordHasher.generateSalt().toHexString()
}
