package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.Tracker
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.WithoutGoogle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {

    private fun app(packageName: String, label: String) =
        InstalledApp(
            packageName = packageName,
            label = label,
            isSystem = false,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = emptyList(),
            playServicesVersion = null,
        )

    private fun advice(packageName: String, verdict: Verdict) =
        Replacement(
            packageName = packageName,
            verdict = verdict,
            effort = null,
            why = null,
            alternatives = emptyList(),
            steps = emptyList(),
            whenDisabled = null,
            reviewed = "",
        )

    private val chrome =
        ChecklistItem(
            app("com.android.chrome", "Chrome").copy(requestsInternet = true),
            6,
            Reason.LISTED_GOOGLE_APP,
            replacement = advice("com.android.chrome", Verdict.SWAP),
        )
    private val wellbeing =
        ChecklistItem(
            app("com.google.android.apps.wellbeing", "Digital Wellbeing"),
            3,
            Reason.LISTED_GOOGLE_APP,
            replacement = advice("com.google.android.apps.wellbeing", Verdict.DISABLE),
        )
    private val services =
        ChecklistItem(
            app("com.google.android.gms", "Google Play services"),
            8,
            Reason.CORE_SERVICE,
            replacement = advice("com.google.android.gms", Verdict.LAST),
        )
    private val cafe =
        ChecklistItem(
            app("org.example.finder", "Crème Finder").copy(requestsInternet = true),
            2,
            Reason.TRACKERS,
            trackers = listOf(TrackerMatch(Tracker(312, "Google AdMob", "b.", "", "test"), "b.Ad")),
        )
    private val weather =
        ChecklistItem(
            app("org.example.weather", "Weather").copy(requestsInternet = false),
            1,
            Reason.PLAY_SERVICES_ONLY,
            withoutGoogle = WithoutGoogle.PARTS_MAY_NOT_WORK,
        )
    private val footprint =
        Footprint(
            score = 20,
            swaps = listOf(services, chrome, wellbeing),
            otherApps = listOf(cafe, weather),
        )

    @Test
    fun `nothing typed and no filter is not a search, and keeps everything`() {
        val search = ChecklistSearch()

        assertFalse(search.active)
        assertEquals(5, search.apply(footprint).size)
        assertFalse(ChecklistSearch(query = "   ").active)
    }

    @Test
    fun `a name is found ignoring case, accents and spaces around it`() {
        assertEquals(listOf(cafe), ChecklistSearch(query = " creme ").apply(footprint).otherApps)
        assertEquals(listOf(chrome), ChecklistSearch(query = "CHROME").apply(footprint).swaps)
    }

    @Test
    fun `a package name is found when what is typed has a dot in it`() {
        val result = ChecklistSearch(query = "google.android").apply(footprint)

        assertEquals(listOf(services, wellbeing), result.swaps)
        assertEquals(emptyList<ChecklistItem>(), result.otherApps)
    }

    @Test
    fun `a word without a dot is looked for in names only`() {
        // Every Google app's package name holds "google"; only the one named so is found.
        val result = ChecklistSearch(query = "goo").apply(footprint)

        assertEquals(listOf(services), result.swaps)
    }

    @Test
    fun `each filter keeps only its apps, in the checklist's order`() {
        fun kept(filter: ChecklistFilter) =
            ChecklistSearch(filter = filter).apply(footprint).let { it.swaps + it.otherApps }

        assertEquals(listOf(chrome), kept(ChecklistFilter.SWAP))
        // An app to do last is disabled too, so the Disable filter keeps it.
        assertEquals(listOf(services, wellbeing), kept(ChecklistFilter.DISABLE))
        assertEquals(listOf(cafe), kept(ChecklistFilter.TRACKERS))
        assertEquals(listOf(weather), kept(ChecklistFilter.PLAY_SERVICES))
        // Weather asks for none; Play services shares its user id, so its manifest cannot say.
        assertEquals(listOf(chrome, cafe), kept(ChecklistFilter.INTERNET))
    }

    @Test
    fun `a filter and a name together keep what matches both`() {
        val search = ChecklistSearch(query = "google", filter = ChecklistFilter.SWAP)

        assertTrue(search.active)
        assertEquals(0, search.apply(footprint).size)
    }
}
