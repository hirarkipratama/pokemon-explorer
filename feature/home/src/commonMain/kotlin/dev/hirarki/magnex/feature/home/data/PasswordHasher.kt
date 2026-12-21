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

fun ByteArray.toHexString(): String = joinToString("") { byte -> "${byte.toInt() and 0xff}".padStart(2, '0') }

fun String.decodeHexBytes(): ByteArray {
    require(length % 2 == 0)
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
