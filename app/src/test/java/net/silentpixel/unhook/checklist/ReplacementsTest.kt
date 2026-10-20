package net.silentpixel.unhook.checklist

import java.io.File
import java.net.URI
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

    private fun bad(rule: (Replacement) -> Boolean) = entries.filter(rule).map { it.packageName }

    private fun assertNone(message: String, rule: (Replacement) -> Boolean) {
        val found = bad(rule)
        assertTrue("$message: $found", found.isEmpty())
    }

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
    fun `a swap names one to five alternatives, an effort and why`() {
        assertNone("Swap without alternatives, effort or a why") {
            it.verdict == Verdict.SWAP &&
                (it.alternatives.size !in 1..5 || it.effort == null || it.why.isNullOrBlank())
        }
    }

    @Test
    fun `only a swap has alternatives, an effort or steps`() {
        assertNone("Not a swap, yet it has alternatives, an effort or steps") {
            it.verdict != Verdict.SWAP &&
                (it.alternatives.isNotEmpty() ||
                    it.effort != null ||
                    it.effortNote != null ||
                    it.phoneOnly ||
                    it.steps.isNotEmpty())
        }
        assertNone("Blank effort note") { it.effortNote?.isBlank() == true }
    }

    @Test
    fun `only a swap whose why names the Google account holds data`() {
        // The flag sets 6 points instead of 3, so it has to rest on what the card already says.
        assertNone("Holds data, but is not a swap or its why does not say so") {
            it.holdsData &&
                (it.verdict != Verdict.SWAP || it.why?.contains("Google account") != true)
        }
    }

    @Test
    fun `an app to disable says what is lost, and one to leave or do last says why`() {
        assertNone("Disable without what is lost") {
            it.verdict == Verdict.DISABLE && it.whenDisabled.isNullOrBlank()
        }
        assertNone("Leave or last without a why") {
            it.verdict in setOf(Verdict.LEAVE, Verdict.LAST) && it.why.isNullOrBlank()
        }
    }

    @Test
    fun `only a core service lists what goes with it, and Play services does`() {
        assertNone("Lists what is lost, but is not a core service") {
            it.verdict != Verdict.LAST && it.loses.isNotEmpty()
        }
        assertNone("A blank loss") { e ->
            e.loses.any {
                it.name.isBlank() || it.what.isBlank() || it.instead?.isBlank() == true
            }
        }
        assertTrue(
            "Play services lists nothing",
            entries.single { it.packageName == "com.google.android.gms" }.loses.size >= 5,
        )
    }

    @Test
    fun `a feature's alternatives follow a swap's rules, and only a replaced feature has them`() {
        val losses = entries.flatMap { it.loses }
        assertTrue("No feature names an app", losses.any { it.alternatives.isNotEmpty() })
        val wrong = losses.filter { loss ->
            (loss.alternatives.isNotEmpty() && loss.instead == null) ||
                loss.alternatives.any {
                    it.name.isBlank() ||
                        it.note.isBlank() ||
                        it.links.isEmpty() ||
                        it.platforms == null ||
                        it.covers == null ||
                        (it.covers == Coverage.FULL) != (it.missing == null)
                }
        }
        assertTrue("$wrong", wrong.isEmpty())
    }

    @Test
    fun `an app to leave in place is not told what disabling it costs`() {
        // The card of such an app has no "disable it" section to put that under.
        assertNone("Leave with a whenDisabled") {
            it.verdict == Verdict.LEAVE && it.whenDisabled != null
        }
    }

    @Test
    fun `every alternative has a name, a note and a link`() {
        assertNone("Alternative without a name, a note or a link") { e ->
            e.alternatives.any { it.name.isBlank() || it.note.isBlank() || it.links.isEmpty() }
        }
    }

    @Test
    fun `every alternative says where else it runs, and what it lacks only in words`() {
        // Empty platforms means Android only, a claim; a missing field would show nothing at all.
        assertNone("Alternative without platforms, or with a blank or repeated one") { e ->
            e.alternatives.any {
                it.platforms == null ||
                    it.platforms.size != it.platforms.toSet().size ||
                    it.missing?.isBlank() == true
            }
        }
    }

    @Test
    fun `every alternative says how much it replaces, and anything short of all of it what it lacks`() {
        assertNone("Alternative without a coverage") { e ->
            e.alternatives.any { it.covers == null }
        }
        assertNone("Covers part or most, but does not say what it lacks") { e ->
            e.alternatives.any { it.covers != Coverage.FULL && it.missing == null }
        }
        assertNone("Covers all of it, yet names something it lacks") { e ->
            e.alternatives.any { it.covers == Coverage.FULL && it.missing != null }
        }
    }

    @Test
    fun `alternatives are listed by how much they replace, in the file's order within a rating`() {
        fun alternative(name: String, covers: Coverage) =
            Alternative(name, "x", emptyList(), covers = covers, missing = "x")
        val swap =
            Replacement(
                packageName = "x",
                verdict = Verdict.SWAP,
                alternatives =
                    listOf(
                        alternative("part one", Coverage.PART),
                        alternative("full", Coverage.FULL),
                        alternative("most", Coverage.MOST),
                        alternative("part two", Coverage.PART),
                    ),
                reviewed = "2026-10-20",
            )

        assertEquals(listOf("full", "most", "part one", "part two"), swap.swaps)
    }

    @Test
    fun `every link is https on a reviewed host, and an F-Droid link is an app's page`() {
        val links = entries.flatMap { e ->
            (e.alternatives + e.loses.flatMap { it.alternatives }).flatMap { it.links }
        }
        val wrong = links.filterNot { link ->
            val uri = URI(link.url)
            uri.scheme == "https" &&
                uri.host in REVIEWED_HOSTS &&
                uri.userInfo == null &&
                uri.query == null &&
                when (link.kind) {
                    LinkKind.FDROID ->
                        uri.host == "f-droid.org" &&
                            Regex("/packages/[A-Za-z0-9_.]+/").matches(uri.path)
                    LinkKind.SITE -> uri.host != "github.com"
                    LinkKind.GITHUB -> uri.host == "github.com"
                }
        }

        assertTrue("$wrong", wrong.isEmpty())
        assertTrue("No links were read", links.size > 20)
    }

    @Test
    fun `no step or text is blank`() {
        assertNone("Blank text") { e ->
            e.steps.any(String::isBlank) ||
                e.why?.isBlank() == true ||
                e.whenDisabled?.isBlank() == true
        }
    }

    @Test
    fun `a swap has its steps, except the apps nobody has walked through on a phone yet`() {
        // Steps wait in a draft until someone has done them on a phone with the app installed and
        // the text is accepted. An entry without steps is named here, so it is left out on purpose.
        assertEquals(
            emptySet<String>(),
            bad { it.verdict == Verdict.SWAP && it.steps.isEmpty() }.toSet(),
        )
    }

    @Test
    fun `every entry carries the day it was reviewed, and none from the future`() {
        val today = LocalDate.now()
        assertNone("No valid review date") {
            runCatching { LocalDate.parse(it.reviewed) > today }.getOrDefault(true)
        }
    }

    @Test
    fun `no swap suggests an app from Google`() {
        assertNone("Suggests a Google app") { e ->
            e.swaps.any { it.contains("Google", ignoreCase = true) }
        }
    }

    @Test
    fun `every entry is an app whose Google certificate the scan knows`() {
        // A typo in a package name would make an entry that never matches. The certificate list
        // names the apps it was read from, which catches that for the apps on the test phones; an
        // entry for an app installed on neither is named here, so it is added on purpose.
        val seen = loadCertificates().certificates.flatMap { it.seenIn }.toSet()
        val unseen = entries.map { it.packageName }.filterNot { it in seen }.toSet()

        assertEquals(emptySet<String>(), unseen)
    }

    private companion object {
        /**
         * Where a card may send someone: F-Droid and each suggested project's own site. A new host
         * is added here on purpose, after looking at it.
         */
        val REVIEWED_HOSTS =
            setOf(
                "f-droid.org",
                "www.mozilla.org",
                "brave.com",
                "github.com",
                "florisboard.org",
                "newpipe.net",
                "libretube.dev",
                "www.fossify.org",
                "organicmaps.app",
                "osmand.net",
                "getaegis.app",
                "proton.me",
                "tuta.com",
                "www.thunderbird.net",
                "standardnotes.com",
                "joplinapp.org",
                "ente.io",
                "immich.app",
                "nextcloud.com",
                "auroraoss.com",
                "www.collaboraonline.com",
                "rustdesk.com",
                "keyboard.futo.tech",
                "duckduckgo.com",
                "ironfoxoss.org",
                "morphe.software",
                "notesnook.com",
                "obtainium.imranr.dev",
                "tasks.org",
                "jitsi.org",
                "signal.org",
                "www.home-assistant.io",
                "ntfy.sh",
                "bitwarden.com",
                "www.keepassdx.com",
                "localsend.org",
            )
    }
}
