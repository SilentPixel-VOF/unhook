package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Test

class LastScanTest {

    // Every field set, so a field the file cannot carry fails here rather than on a phone.
    private val app =
        InstalledApp(
            packageName = "org.example.notes",
            label = "Notes",
            isSystem = false,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = listOf(Signer("ab12", "CN=Example")),
            playServicesVersion = "12451000",
            code =
                CodeEvidence(
                    status = CodeStatus.READ,
                    trackers =
                        listOf(
                            TrackerMatch(
                                Tracker(49, "Google Firebase Analytics", "x", "", ""),
                                "com.google.firebase.analytics.FirebaseAnalytics",
                            )
                        ),
                    playServicesClass = "com.google.android.gms.common.GoogleApiAvailability",
                    uses =
                        listOf(
                            UseEvidence(
                                GoogleUse.entries.first(),
                                EvidenceKind.CLASS,
                                "com.google.android.gms.ads.AdView",
                            )
                        ),
                    unknownParts = listOf("com.google.android.gms.zz.Part"),
                ),
            defaultRoles = setOf(DefaultRole.KEYBOARD),
            requestsInternet = true,
            manifestUses =
                listOf(UseEvidence(GoogleUse.entries.last(), EvidenceKind.PERMISSION, "p")),
            leftOutOfAppList = true,
            declaredPushService = "org.example.notes.permission.C2D_MESSAGE",
            hasLauncherIcon = false,
        )

    @Test
    fun `a saved scan reads back as it was`() {
        val saved = SavedScan(takenAt = 1_759_000_000_000, apps = listOf(app))

        assertEquals(saved, SavedScan.decode(saved.encode()))
    }

    @Test
    fun `a field a later build no longer knows is skipped`() {
        val text = SavedScan(1, listOf(app)).encode().replaceFirst("{", "{\"retired\":1,")

        assertEquals(SavedScan(1, listOf(app)), SavedScan.decode(text))
    }
}
