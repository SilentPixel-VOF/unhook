package net.silentpixel.unhook.scan

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The support table in the assets folder, and the rule that predicts an app per setup. */
class SetupsTest {

    private val setups = Setups.parse(File("src/main/assets/${Setups.ASSET}").readText())

    // The table.

    @Test
    fun `every use that can fail has a row for every setup, so a new use cannot ship without one`() {
        val missing =
            GoogleUse.entries
                .filter { it.reach != Reach.NOTHING }
                .flatMap { use -> Setup.entries.map { use to it } }
                .filter { (use, setup) -> setups.row(use, setup) == null }
        assertTrue("No row: $missing", missing.isEmpty())
    }

    @Test
    fun `no use and setup is listed twice`() {
        val keys = setups.support.map { it.use to it.setup }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun `every row names a source, and a sourced claim names a real one`() {
        val ids = setups.sources.associateBy { it.id }
        for (row in setups.support) {
            val source = ids[row.source]
            assertTrue("Unknown source: $row", source != null)
            if (row.level == Support.UNKNOWN) {
                assertEquals("An unknown row cites nothing: $row", "none", row.source)
            } else {
                assertTrue("A claim needs a page: $row", source!!.url.startsWith("https://"))
            }
        }
        for (source in setups.sources) {
            assertTrue(source.toString(), source.read.matches(Regex("""\d{4}-\d{2}-\d{2}""")))
        }
    }

    @Test
    fun `a use that works only in part or not at all says what`() {
        val silent =
            setups.support.filter {
                (it.level == Support.PARTLY || it.level == Support.DOES_NOT_WORK) &&
                    it.note.isNullOrBlank()
            }
        assertTrue("No note: $silent", silent.isEmpty())
    }

    @Test
    fun `every row on one of Google's apps is a sourced claim, once per app and setup`() {
        val ids = setups.sources.associateBy { it.id }
        for (row in setups.apps) {
            val url = ids[row.source]?.url.orEmpty()
            assertTrue("A claim needs a page: $row", url.startsWith("https://"))
            // An app no source names is left out, so the report can count it as unsourced.
            assertTrue("Leave an unsourced app out: $row", row.level != Support.UNKNOWN)
            if (row.level != Support.WORKS) {
                assertTrue("No note: $row", !row.note.isNullOrBlank())
            }
            // Shown as a sentence of its own: a capital (or microG's own name), no full stop.
            row.note?.let {
                assertTrue("Not a sentence: $row", it[0].isUpperCase() || it.startsWith("microG"))
                assertTrue("The screen adds no stop, the export adds one: $row", !it.endsWith("."))
            }
        }
        val keys = setups.apps.map { it.app to it.setup }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun `a setup's sources include the ones its app rows rest on`() {
        val ids = setups.sourcesFor(Setup.MICROG).map { it.id }
        assertTrue(ids.toString(), "calyxos-getting-started" in ids && "microg-status" in ids)
        assertTrue(ids.toString(), "grapheneos-usage-apps" !in ids && "none" !in ids)
    }

    // The rule.

    private fun use(use: GoogleUse) = UseEvidence(use, EvidenceKind.CLASS, "com.example.Use")

    private val readCode =
        CodeEvidence(
            CodeStatus.READ,
            emptyList(),
            "com.google.android.gms.common.GoogleApiAvailability",
        )

    private fun table(vararg rows: Triple<GoogleUse, Setup, Support>) =
        Setups(
            listOf(SetupSource("s", "test", "https://example.com", "2026-10-12")),
            rows.map { (use, setup, level) -> SetupSupport(use, setup, level, "note", "s") },
        )

    @Test
    fun `an app whose uses all work there shows no sign`() {
        val table = table(Triple(GoogleUse.PUSH, Setup.MICROG, Support.WORKS))

        assertEquals(
            WithoutGoogle.NO_SIGN,
            table.predict(listOf(use(GoogleUse.PUSH), use(GoogleUse.ADS)), readCode, Setup.MICROG),
        )
    }

    @Test
    fun `a part that works only in part there is a part that may not work`() {
        val table = table(Triple(GoogleUse.MAPS, Setup.MICROG, Support.PARTLY))

        assertEquals(
            WithoutGoogle.PARTS_MAY_NOT_WORK,
            table.predict(listOf(use(GoogleUse.MAPS)), readCode, Setup.MICROG),
        )
    }

    @Test
    fun `a whole-app use that may fail there decides, even beside unknowns`() {
        val table =
            table(
                Triple(GoogleUse.LICENCE_CHECK, Setup.MICROG, Support.DOES_NOT_WORK),
                Triple(GoogleUse.PAY, Setup.MICROG, Support.UNKNOWN),
            )

        assertEquals(
            WithoutGoogle.MAY_NOT_WORK,
            table.predict(
                listOf(use(GoogleUse.LICENCE_CHECK), use(GoogleUse.PAY)),
                readCode,
                Setup.MICROG,
            ),
        )
    }

    @Test
    fun `an unsourced use is never guessed`() {
        val table = table(Triple(GoogleUse.MAPS, Setup.MICROG, Support.PARTLY))

        // No row at all for PAY: unknown, so cannot tell.
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            table.predict(listOf(use(GoogleUse.PAY)), readCode, Setup.MICROG),
        )
        // A known part failing beside an unknown part still says parts may not work.
        assertEquals(
            WithoutGoogle.PARTS_MAY_NOT_WORK,
            table.predict(listOf(use(GoogleUse.MAPS), use(GoogleUse.PAY)), readCode, Setup.MICROG),
        )
        // An unknown whole-app use beside a failing part cannot be narrowed to "parts".
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            table.predict(
                listOf(use(GoogleUse.MAPS), use(GoogleUse.LICENCE_CHECK)),
                readCode,
                Setup.MICROG,
            ),
        )
    }

    @Test
    fun `code that could not be read cannot be predicted`() {
        val table = table()

        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            table.predict(
                emptyList(),
                readCode.copy(status = CodeStatus.UNREADABLE),
                Setup.SANDBOXED_PLAY,
            ),
        )
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            table.predict(
                emptyList(),
                readCode.copy(unknownParts = listOf("com.google.android.gms.wearable.Foo")),
                Setup.SANDBOXED_PLAY,
            ),
        )
    }

    @Test
    fun `the bundled table answers for push under both setups`() {
        for (setup in Setup.entries) {
            assertEquals(
                setup.name,
                WithoutGoogle.NO_SIGN,
                setups.predict(listOf(use(GoogleUse.PUSH)), readCode, setup),
            )
        }
    }
}
