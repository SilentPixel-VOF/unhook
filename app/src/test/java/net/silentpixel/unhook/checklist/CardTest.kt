package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.Tracker
import net.silentpixel.unhook.scan.TrackerFinding
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.WithoutGoogle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CardTest {

    private val replacements =
        Replacements(
            listOf(
                swap("com.android.chrome", "Firefox", Effort.FIVE_MINUTES, holdsData = true),
                advice("com.google.android.apps.wellbeing", Verdict.DISABLE),
                advice("com.google.android.gms", Verdict.LAST),
                advice("com.google.android.webview", Verdict.LEAVE),
            )
        )
    private val certificate = GoogleCertificate("f0".repeat(32), "", emptyList())

    private val adMob = Tracker(312, "Google AdMob", "b.", "", "test")

    private fun app(packageName: String, system: Boolean = false, enabled: Boolean = true) =
        InstalledApp(
            packageName = packageName,
            label = packageName.substringAfterLast('.'),
            isSystem = system,
            isEnabled = enabled,
            hasCode = true,
            isAndroidModule = false,
            signers = emptyList(),
            playServicesVersion = null,
        )

    private fun google(packageName: String, system: Boolean, enabled: Boolean = true) =
        GoogleAppFinding(app(packageName, system, enabled), certificate)

    private fun card(
        packageName: String,
        vararg googleApps: GoogleAppFinding,
        playServicesApps: List<PlayServicesFinding> = emptyList(),
        trackerApps: List<TrackerFinding> = emptyList(),
    ): Card? {
        val result =
            ScanResult(
                appCount = googleApps.size + playServicesApps.size + trackerApps.size,
                googleApps = googleApps.toList(),
                playServicesApps = playServicesApps,
                trackerApps = trackerApps,
                androidModules = emptyList(),
                googleReplacements = emptyList(),
                codeNotInApk = 0,
                codeUnreadable = 0,
                trackersChecked = true,
            )
        return cardFor(packageName, result, FootprintScorer(replacements).score(result))
    }

    @Test
    fun `an app that came with the phone is disabled, because it cannot be uninstalled`() {
        val card = card("com.android.chrome", google("com.android.chrome", system = true))

        assertEquals(WayOut.DISABLE, card?.wayOut)
    }

    @Test
    fun `an app the user installed is uninstalled`() {
        val card = card("com.android.chrome", google("com.android.chrome", system = false))

        assertEquals(WayOut.UNINSTALL, card?.wayOut)
    }

    @Test
    fun `an app without a reviewed entry gets no advice, preinstalled or not`() {
        val tasks = "com.google.android.apps.tasks"

        assertNull(card(tasks, google(tasks, system = true))?.wayOut)
        assertNull(card(tasks, google(tasks, system = false))?.wayOut)
    }

    @Test
    fun `an app to leave in place has a card that tells nobody to disable it`() {
        val webView = "com.google.android.webview"
        val card = card(webView, google(webView, system = true))

        assertEquals(Verdict.LEAVE, card?.item?.replacement?.verdict)
        assertNull(card?.wayOut)
    }

    @Test
    fun `an app to disable, or to do last, is disabled when it came with the phone`() {
        for (name in listOf("com.google.android.apps.wellbeing", "com.google.android.gms")) {
            assertEquals(name, WayOut.DISABLE, card(name, google(name, system = true))?.wayOut)
        }
    }

    @Test
    fun `the card carries the item's points and the certificate that is its evidence`() {
        val card = card("com.android.chrome", google("com.android.chrome", system = true))

        assertEquals(Weights.LISTED_GOOGLE_APP, card?.item?.points)
        assertEquals(certificate, card?.certificate)
    }

    @Test
    fun `there is no card for an app the scan did not find`() {
        assertNull(card("org.example.absent", google("com.android.chrome", system = true)))
    }

    @Test
    fun `a disabled Google app has a card with its alternatives and no way out`() {
        val chrome = "com.android.chrome"
        val card = card(chrome, google(chrome, system = true, enabled = false))

        assertEquals(Verdict.SWAP, card?.item?.replacement?.verdict)
        assertEquals(0, card?.item?.points)
        assertEquals(certificate, card?.certificate)
        // It is disabled already, so nothing tells the user to disable or uninstall it.
        assertNull(card?.wayOut)
    }

    @Test
    fun `a disabled app with only trackers has no card, as it is on no list`() {
        val name = "org.example.weather"
        val match = TrackerMatch(adMob, "com.google.android.gms.ads.AdView")

        assertNull(
            card(
                name,
                trackerApps = listOf(TrackerFinding(app(name, enabled = false), listOf(match))),
            )
        )
    }

    @Test
    fun `another company's app on the checklist has a card with its Play services and trackers`() {
        val name = "org.example.weather"
        val playServices =
            PlayServicesFinding(
                app(name),
                declaredVersion = "12451000",
                className = null,
                withoutGoogle = WithoutGoogle.PARTS_MAY_NOT_WORK,
            )
        val match = TrackerMatch(adMob, "com.google.android.gms.ads.AdView")
        val card =
            card(
                name,
                playServicesApps = listOf(playServices),
                trackerApps = listOf(TrackerFinding(app(name), listOf(match))),
            )

        assertEquals(name, card?.item?.app?.packageName)
        assertEquals(playServices, card?.playServices)
        assertEquals(listOf(match), card?.trackers)
        // Not Google's: no certificate, and nothing tells anyone to disable or uninstall it.
        assertNull(card?.certificate)
        assertNull(card?.wayOut)
    }

    @Test
    fun `a Google app's card carries no Play services or trackers`() {
        val card = card("com.android.chrome", google("com.android.chrome", system = true))

        assertNull(card?.playServices)
        assertEquals(emptyList<TrackerMatch>(), card?.trackers)
    }
}
