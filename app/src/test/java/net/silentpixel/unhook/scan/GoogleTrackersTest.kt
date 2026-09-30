package net.silentpixel.unhook.scan

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The bundled tracker file, as the app reads it. Unit tests run in the module folder. */
private val trackerFile = File("src/main/assets/${GoogleTrackers.ASSET}")

// The tracker file is not in the repository yet: Exodus' endpoint and its archived copy could not
// be reached on 2026-09-30 (PROGRESS.md, board). Remove this line when the file is added; these
// tests are what hold it to its licence, its source and the fixtures.
@Ignore("Waits for the Exodus tracker list (PROGRESS.md, board)")
class GoogleTrackersTest {

    @get:Rule val tmp = TemporaryFolder()

    private val trackers = GoogleTrackers.parse(trackerFile.readText()).trackers
    private val meta = Json.parseToJsonElement(trackerFile.readText()).jsonObject

    private fun field(name: String) = meta[name]?.jsonPrimitive?.content.orEmpty()

    @Test
    fun `the file carries the ODbL notice and the attribution`() {
        assertTrue(field("_licence").contains("Open Database License"))
        assertTrue(field("_attribution").contains("Exodus Privacy"))
    }

    @Test
    fun `the data comes from Exodus' own endpoint, and never from an interim copy`() {
        val source = field("_source")
        assertTrue(source, source.contains("reports.exodus-privacy.eu.org/api/trackers"))
        assertFalse("An interim copy must not be committed: $source", source.contains("INTERIM"))
    }

    @Test
    fun `every tracker has a code signature, an id of its own and a reason it is Google's`() {
        assertTrue(trackers.isNotEmpty())
        assertTrue(trackers.all { it.codeSignature.isNotBlank() && it.ownerEvidence.isNotBlank() })
        assertEquals(trackers.size, trackers.map { it.id }.toSet().size)
    }

    // The real signatures against the real fixture classes, both ways.

    private fun inspect(fixture: String): CodeEvidence {
        val apk = tmp.newFile("$fixture.apk")
        ZipOutputStream(apk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("classes.dex"))
            zip.write(fixtureDex(fixture))
            zip.closeEntry()
        }
        return CodeInspector(SignatureMatcher(trackers)).inspect(listOf(apk.path))
    }

    @Test
    fun `the real signatures find Firebase Analytics and AdMob in the tracker fixture`() {
        val names = inspect("trackers").trackers.map { it.tracker.name }.toSet()

        assertTrue(names.toString(), names.any { it.contains("Firebase Analytics") })
        assertTrue(names.toString(), names.any { it.contains("AdMob") })
    }

    @Test
    fun `the real signatures find nothing in the clean fixture`() {
        assertTrue(inspect("clean").trackers.isEmpty())
    }
}
