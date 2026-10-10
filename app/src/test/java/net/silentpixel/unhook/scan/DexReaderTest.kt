package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reads a fixture from app/src/test/resources/dex/, built by scripts/build-dex-fixtures.mjs. */
fun fixtureDex(name: String): ByteArray =
    checkNotNull(DexReader::class.java.getResourceAsStream("/dex/$name.dex")) { "no fixture $name" }
        .use { it.readBytes() }

class DexReaderTest {

    @Test
    fun `lists every class a real DEX file defines, inner classes included`() {
        assertEquals(
            setOf(
                "com.example.trackers.Main",
                "com.example.trackers.Main\$Inner",
                "com.google.android.gms.ads.AdView",
                "com.google.firebase.analytics.FirebaseAnalytics",
            ),
            DexReader.classNames(fixtureDex("trackers")).toSet(),
        )
    }

    @Test
    fun `a class name inside a string is not a class`() {
        val classes = DexReader.classNames(fixtureDex("clean"))

        assertEquals(listOf("org.example.clean.Main"), classes)
        assertFalse(classes.any { it.startsWith("com.google") })
    }

    @Test
    fun `classes the app only refers to are not listed`() {
        // Every fixture refers to java.lang.Object as its superclass without defining it.
        assertTrue(DexReader.classNames(fixtureDex("playservices")).none { it.startsWith("java.") })
    }

    @Test
    fun `something that is not a DEX file is refused, not guessed at`() {
        assertThrows(DexReader.UnreadableDexException::class.java) {
            DexReader.classNames("PK\u0003\u0004 not a dex".toByteArray() + ByteArray(200))
        }
        assertThrows(DexReader.UnreadableDexException::class.java) {
            DexReader.classNames(ByteArray(10))
        }
    }

    @Test
    fun `an unknown DEX version is refused rather than misread`() {
        val dex = fixtureDex("clean").copyOf()
        "041".toByteArray().copyInto(dex, destinationOffset = 4)

        assertThrows(DexReader.UnreadableDexException::class.java) { DexReader.classNames(dex) }
    }

    @Test
    fun `a truncated file is refused, not read past its end`() {
        val dex = fixtureDex("trackers")

        assertThrows(DexReader.UnreadableDexException::class.java) {
            DexReader.classNames(dex.copyOf(dex.size / 2))
        }
    }

    /** The fixture with one 32-bit header field replaced, as a damaged or crafted file has it. */
    private fun withHeaderField(offset: Int, value: Int): ByteArray =
        fixtureDex("trackers").copyOf().also { dex ->
            java.nio.ByteBuffer.wrap(dex)
                .order(java.nio.ByteOrder.LITTLE_ENDIAN)
                .putInt(offset, value)
        }

    @Test
    fun `a header whose counts or offsets lie is refused, not trusted`() {
        // class_defs_size, class_defs_off, type_ids_size, type_ids_off, string_ids_size and
        // string_ids_off, each set to what no real file holds. A negative count once threw an
        // exception nobody caught, and a huge one asked for gigabytes, either of which stopped the
        // whole scan over one app.
        for ((offset, value) in
            listOf(
                0x60 to -1,
                0x60 to Int.MAX_VALUE,
                0x60 to 0x10000000,
                0x64 to -32,
                0x64 to Int.MAX_VALUE,
                0x40 to -1,
                0x44 to Int.MAX_VALUE,
                0x38 to -1,
                0x3C to -4,
            )) {
            assertThrows(
                "field 0x${offset.toString(16)} = $value",
                DexReader.UnreadableDexException::class.java,
            ) {
                DexReader.classNames(withHeaderField(offset, value))
            }
        }
    }
}
