package dev.hirarki.magnex.feature.home.data

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

actual class PlatformPasswordHasher actual constructor() : PasswordHasher {
    private val random = SecureRandom()

    actual override fun generateSalt(): ByteArray = ByteArray(SALT_LENGTH).also(random::nextBytes)

    actual override fun hash(
        password: String,
        salt: ByteArray,
    ): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    actual override fun verify(
        password: String,
        salt: ByteArray,
        expectedHash: ByteArray,
    ): Boolean {
        val actual = hash(password, salt)
        if (actual.size != expectedHash.size) return false
        return actual.indices.all { (actual[it].toInt() xor expectedHash[it].toInt()) == 0 }
    }

    private companion object {
        const val ITERATIONS = 120_000
        const val KEY_LENGTH = 256
        const val SALT_LENGTH = 16
    }
}
