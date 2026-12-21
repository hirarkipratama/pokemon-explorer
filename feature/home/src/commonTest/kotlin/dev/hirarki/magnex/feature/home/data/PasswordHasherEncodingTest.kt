package dev.hirarki.magnex.feature.home.data

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PasswordHasherEncodingTest {
    @Test
    fun encodesBytesAsLowercaseHexAndDecodesThem() {
        val bytes = byteArrayOf(0x00, 0x0f, 0x10, 0x7f, 0x80.toByte(), 0xff.toByte())

        assertEquals("000f107f80ff", bytes.toHexString())
        assertContentEquals(bytes, bytes.toHexString().decodeHexBytes())
    }

    @Test
    fun rejectsOddLengthHex() {
        assertFailsWith<IllegalArgumentException> {
            "abc".decodeHexBytes()
        }
    }
}
