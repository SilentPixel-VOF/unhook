package net.silentpixel.unhook

import net.silentpixel.unhook.checklist.FootprintScorer
import net.silentpixel.unhook.checklist.loadReplacements
import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.CodeEvidence
import net.silentpixel.unhook.scan.CodeStatus
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.Signer
import net.silentpixel.unhook.scan.UseEvidence
import net.silentpixel.unhook.scan.loadCertificates
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanReportTest {

    private fun app(packageName: String, signer: String) =
        InstalledApp(
            packageName = packageName,
            label = packageName.substringAfterLast('.'),
            isSystem = false,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = listOf(Signer(signer, "")),
            playServicesVersion = null,
        )

    private val gmail =
        app(
            "com.google.android.gm",
            "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        )

    // An app that relies on the Play Store alone, and was left out of the phone's list.
    private val addon =
        app("org.example.addon", "00".repeat(32))
            .copy(
                leftOutOfAppList = true,
                manifestUses =
                    listOf(
                        UseEvidence(
                            GoogleUse.LICENCE_CHECK,
                            EvidenceKind.PERMISSION,
                            "com.android.vending.CHECK_LICENSE",
                        )
                    ),
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        emptyList(),
                        null,
                        unknownParts = listOf("com.google.android.gms.a.b"),
                    ),
            )

    private fun report(): String {
        val result =
            Classifier(loadCertificates(), trackersChecked = true).classify(listOf(gmail, addon))
        return scanReport(result, FootprintScorer(loadReplacements()).score(result))
    }

    @Test
    fun `the report states the counts the screen shows, and the score`() {
        val text = report()

        assertTrue(text, text.startsWith("apps 2\n"))
        assertTrue(text, "\nleft out of the app list 1\n  addon (org.example.addon)\n" in text)
        assertTrue(text, "\nGOOGLE APPS 1\n  gm (com.google.android.gm) f0fd6c5b" in text)
        assertTrue(text, "\nPLAY SERVICES 1 {MAY_NOT_WORK=1}\n" in text)
        assertTrue(text, "\nOTHER APPS 1\n  1 PLAY_STORE_ONLY MAY_NOT_WORK addon" in text)
    }

    @Test
    fun `each Play services finding carries its evidence, one mark to a line`() {
        val text = report()

        assertTrue(
            text,
            "  MAY_NOT_WORK addon (org.example.addon)\n" +
                "    LICENCE_CHECK PERMISSION com.android.vending.CHECK_LICENSE\n" in text,
        )
    }
}
