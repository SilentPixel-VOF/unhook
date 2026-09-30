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
}
