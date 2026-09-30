package net.silentpixel.unhook.checklist

import java.io.File
import java.time.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import net.silentpixel.unhook.scan.loadCertificates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bundled replacement set: every entry is a published claim, so its shape is held here. */
class ReplacementsTest {

    private val entries = loadReplacements().replacements

    @Test
    fun `the file says whose data it is`() {
        val meta =
            Json.parseToJsonElement(File("src/main/assets/${Replacements.ASSET}").readText())
                .jsonObject
        val about = meta["_about"]?.jsonPrimitive?.content.orEmpty()

        assertTrue(about, about.contains("no third-party licence"))
    }

    @Test
    fun `no app is listed twice`() {
        val names = entries.map { it.packageName }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `every entry names at least one swap and at most three`() {
        val bad =
            entries
                .filter { it.swaps.size !in 1..3 || it.swaps.any(String::isBlank) }
                .map { it.packageName }
        assertTrue("Swaps missing or too many: $bad", bad.isEmpty())
    }

    @Test
    fun `every entry carries the day it was reviewed, and none from the future`() {
        val today = LocalDate.now()
        val bad =
            entries
                .filter { runCatching { LocalDate.parse(it.reviewed) > today }.getOrDefault(true) }
                .map { it.packageName }
        assertTrue("No valid review date: $bad", bad.isEmpty())
    }

    @Test
    fun `no swap suggests an app from Google`() {
        val bad = entries.filter { e -> e.swaps.any { it.contains("Google", ignoreCase = true) } }
        assertTrue("$bad", bad.isEmpty())
    }

    @Test
    fun `the core services are not in the set, so they keep their own weight`() {
        val core = entries.map { it.packageName }.filter { it in Weights.CORE_PACKAGES }
        assertTrue("$core", core.isEmpty())
    }

    @Test
    fun `most entries are apps whose Google certificate the scan knows`() {
        // A typo in a package name would make an entry that never matches. The certificate list
        // names the apps it was read from, which catches that for the apps on the test phone; the
        // few not installed there are named here, so a new one is added on purpose.
        val seen = loadCertificates().certificates.flatMap { it.seenIn }.toSet()
        val unseen = entries.map { it.packageName }.filterNot { it in seen }.toSet()

        assertEquals(
            setOf(
                "com.google.android.apps.messaging",
                "com.google.android.dialer",
                "com.google.android.contacts",
            ),
            unseen,
        )
    }
}
