package dev.hirarki.magnex.feature.home.data

interface PasswordHasher {
    fun generateSalt(): ByteArray

    fun hash(
        password: String,
        salt: ByteArray,
    ): ByteArray

    fun verify(
        password: String,
        salt: ByteArray,
        expectedHash: ByteArray,
    ): Boolean
}

expect class PlatformPasswordHasher() : PasswordHasher {
    override fun generateSalt(): ByteArray

    override fun hash(
        password: String,
        salt: ByteArray,
    ): ByteArray

    override fun verify(
        password: String,
        salt: ByteArray,
        expectedHash: ByteArray,
    ): Boolean
}

private const val HEX_DIGITS = "0123456789abcdef"

fun ByteArray.toHexString(): String =
    buildString(size * 2) {
        for (byte in this@toHexString) {
            val value = byte.toInt() and 0xff
            append(HEX_DIGITS[value shr 4])
            append(HEX_DIGITS[value and 0x0f])
        }
    }

fun String.decodeHexBytes(): ByteArray {
    require(length % 2 == 0)
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
