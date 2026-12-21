package dev.hirarki.magnex.feature.home.data

import CommonCrypto.magnexPbkdf2
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Security.SecRandomCopyBytes
import platform.Security.kSecRandomDefault

@OptIn(ExperimentalForeignApi::class)
actual class PlatformPasswordHasher actual constructor() : PasswordHasher {
    actual override fun generateSalt(): ByteArray {
        val salt = UByteArray(SALT_LENGTH)
        salt.usePinned { pinned ->
            if (SecRandomCopyBytes(kSecRandomDefault, salt.size.toULong(), pinned.addressOf(0)) != 0) {
                error("Unable to generate secure salt")
            }
        }
        return salt.toByteArray()
    }

    actual override fun hash(
        password: String,
        salt: ByteArray,
    ): ByteArray {
        val passwordBytes = password.encodeToByteArray()
        val saltBytes = salt.toUByteArray()
        val derived = UByteArray(DERIVED_KEY_LENGTH)
        passwordBytes.usePinned { passwordPinned ->
            saltBytes.usePinned { saltPinned ->
                derived.usePinned { derivedPinned ->
                    val status =
                        magnexPbkdf2(
                            passwordPinned.addressOf(0),
                            passwordBytes.size.toULong(),
                            saltPinned.addressOf(0),
                            saltBytes.size.toULong(),
                            derivedPinned.addressOf(0),
                            derived.size.toULong(),
                        )
                    if (status != 0) error("Unable to derive password hash")
                }
            }
        }
        return derived.toByteArray()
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
        const val SALT_LENGTH = 16
        const val DERIVED_KEY_LENGTH = 32
    }
}
