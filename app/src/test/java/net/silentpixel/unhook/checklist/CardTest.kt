package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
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

    private fun google(packageName: String, system: Boolean, enabled: Boolean = true) =
        GoogleAppFinding(
            InstalledApp(
                packageName = packageName,
                label = packageName.substringAfterLast('.'),
                isSystem = system,
                isEnabled = enabled,
                hasCode = true,
                isAndroidModule = false,
                signers = emptyList(),
                playServicesVersion = null,
            ),
            certificate,
        )

    private fun card(packageName: String, vararg googleApps: GoogleAppFinding): Card? {
        val result =
            ScanResult(
                appCount = googleApps.size,
                googleApps = googleApps.toList(),
                playServicesApps = emptyList(),
                trackerApps = emptyList(),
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
    fun `there is no card for an app the scan did not list as open`() {
        val chrome = google("com.android.chrome", system = true)

        assertNull(card("org.example.absent", chrome))
        // Disabled: it is not an open item, so a card saved from an earlier scan does not reopen.
        assertNull(
            card("com.android.chrome", google("com.android.chrome", system = true, enabled = false))
        )
    }
}
