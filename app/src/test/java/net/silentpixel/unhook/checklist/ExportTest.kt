package net.silentpixel.unhook.checklist

import java.io.File
import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.CodeEvidence
import net.silentpixel.unhook.scan.CodeStatus
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.GoogleCertificates
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.OsDevices
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Signer
import net.silentpixel.unhook.scan.ThisPhone
import net.silentpixel.unhook.scan.Tracker
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.UseEvidence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportTest {

    private val digest = "f0".repeat(32)
    private val classifier =
        Classifier(GoogleCertificates(listOf(GoogleCertificate(digest, "", emptyList()))), true)
    private val scorer =
        FootprintScorer(
            Replacements(
                listOf(
                    swap("com.android.chrome", "Firefox", Effort.FIVE_MINUTES),
                    advice("com.google.android.apps.wellbeing", Verdict.DISABLE),
                )
            )
        )
    private val analytics = Tracker(49, "Google Firebase Analytics", "a.", "", "test")

    private fun app(
        packageName: String,
        label: String,
        google: Boolean = false,
        enabled: Boolean = true,
        roles: Set<DefaultRole> = emptySet(),
        playServicesVersion: String? = null,
        code: CodeEvidence? = null,
    ) =
        InstalledApp(
            packageName = packageName,
            label = label,
            isSystem = google,
            isEnabled = enabled,
            hasCode = true,
            isAndroidModule = false,
            signers = listOf(Signer(if (google) digest else "ab".repeat(32), "")),
            playServicesVersion = playServicesVersion,
            code = code,
            defaultRoles = roles,
            requestsInternet = true,
        )

    private val chrome =
        app("com.android.chrome", "Chrome", google = true, roles = setOf(DefaultRole.BROWSER))
    private val wellbeing = app("com.google.android.apps.wellbeing", "Wellbeing", google = true)
    private val maps = app("com.google.android.apps.maps", "Maps", google = true, enabled = false)
    private val game =
        app(
                "com.example.game",
                "Game",
                playServicesVersion = "12451000",
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        listOf(TrackerMatch(analytics, "com.google.firebase.analytics.Foo")),
                        "com.google.android.gms.common.Bar",
                        uses =
                            listOf(
                                UseEvidence(
                                    GoogleUse.PUSH,
                                    EvidenceKind.CLASS,
                                    "com.google.firebase.messaging.Baz",
                                )
                            ),
                        unknownParts = listOf("com.google.android.gms.fitness.Qux"),
                    ),
            )
            .copy(
                manifestUses =
                    listOf(
                        UseEvidence(
                            GoogleUse.PUSH,
                            EvidenceKind.PERMISSION,
                            "com.google.android.c2dm.permission.RECEIVE",
                        )
                    )
            )

    private fun export(
        apps: List<InstalledApp> = listOf(chrome, wellbeing, maps, game),
        history: History? = History(previous = null, first = null, done = emptyList()),
        accountsReviewedAt: Long? = null,
        trackersChecked: Boolean = true,
    ): String {
        val result = classifier.classify(apps).copy(trackersChecked = trackersChecked)
        return exportText(
            result,
            scorer.score(result),
            history,
            accountsReviewedAt,
            exportedAt = 900,
            date = { "day $it" },
            device = Device("0.1.0", 2, "OPPO", "CPH1951", "11", 30),
        )
    }

    @Test
    fun `the switch report is exported under its own heading, must-haves first and once`() {
        val bank =
            app(
                "com.example.bank",
                "Bank",
                playServicesVersion = "12451000",
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        emptyList(),
                        "com.google.android.gms.common.Bar",
                        uses =
                            listOf(
                                UseEvidence(
                                    GoogleUse.LICENCE_CHECK,
                                    EvidenceKind.CLASS,
                                    "com.google.android.vending.licensing.LicenseChecker",
                                )
                            ),
                    ),
            )
        val browser =
            app(
                "com.example.browser",
                "Browser",
                playServicesVersion = "12451000",
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        emptyList(),
                        "com.google.android.gms.common.Bar",
                        uses =
                            listOf(
                                UseEvidence(
                                    GoogleUse.INTEGRITY,
                                    EvidenceKind.CLASS,
                                    "com.google.android.play.core.integrity.IntegrityManager",
                                )
                            ),
                    ),
            )
        val setups = Setups.parse(File("src/main/assets/${Setups.ASSET}").readText())
        val devices = OsDevices.parse(File("src/main/assets/${OsDevices.ASSET}").readText())
        val result = classifier.classify(listOf(chrome, game, bank, browser))
        val text =
            exportText(
                result,
                scorer.score(result),
                History(previous = null, first = null, done = emptyList()),
                accountsReviewedAt = null,
                exportedAt = 900,
                date = { "day $it" },
                device = Device("0.1.0", 2, "motorola", "motorola edge 60 fusion", "16", 36),
                switchOs =
                    SwitchExport(
                        switchReport(result, setups),
                        setups,
                        mustHave = setOf("com.example.bank", "com.example.game"),
                        phone =
                            ThisPhone.of("motorola", "motorola edge 60 fusion", "scout", devices),
                    ),
            )
        val section = text.substringAfter("\nREADY TO SWITCH OS?\n").substringBefore("\nNOTES\n")
        val microg =
            section.substringAfter("\nmicroG (").substringBefore("\nSandboxed Google Play (")

        assertTrue(text, "\nREADY TO SWITCH OS?\n" in text)
        assertTrue(section, "This phone: Motorola edge 60 fusion (codename scout).\n" in section)
        assertTrue(
            section,
            "GrapheneOS runs only on Pixel phones; this phone is made by Motorola." in section,
        )
        assertTrue(section, "look for scout on https://wiki.lineageos.org/devices/" in section)
        assertTrue(microg, "  1 of your 2 must-have apps may stop you switching.\n" in microg)
        assertTrue(
            microg,
            "  3 apps use Google Play services. May not work: 1. Parts may not work: 1. " +
                "Likely works: 0. Unhook cannot tell: 1.\n" in microg,
        )
        assertTrue(
            microg,
            "    Bank (com.example.bank): may not work. Parts to check: Play Store licence " +
                "check.\n" in microg,
        )
        // Listed under the must-haves only, not again under "May stop you switching".
        assertEquals(microg, 1, Regex("""\(com\.example\.bank\)""").findAll(microg).count())
        assertTrue(microg, "  May stop you switching (0):\n    None.\n" in microg)
        // Play Integrity alone has its own section, and is not listed again among the parts.
        assertTrue(microg, "  Checks the phone with Google (1): banking apps" in microg)
        assertTrue(
            microg,
            "    Browser (com.example.browser): parts may not work. Parts to check: Play " +
                "Integrity.\n" in microg,
        )
        assertEquals(microg, 1, Regex("""\(com\.example\.browser\)""").findAll(microg).count())
        assertTrue(microg, "microG issue 2495" in microg)
        // Chrome is Google's, and no source names it for microG.
        assertTrue(
            microg,
            "  Google's own apps (1), as the sources say; the checklist's swaps stay the " +
                "advice:\n    No source says how any of them do here.\n" in microg,
        )
        assertTrue(microg, "CalyxOS user guide: Google Camera, CalyxOS Limitations" in microg)
        assertFalse(export(), "READY TO SWITCH OS?" in export())
    }

    @Test
    fun `the points in the export add up to the score it states`() {
        val text = export()

        val listed =
            Regex("""^ {2}(\d+) points?: """, RegexOption.MULTILINE).findAll(text).sumOf {
                it.groupValues[1].toInt()
            }
        // Chrome as the default browser 10, Wellbeing 3, the game's one tracker 2.
        assertEquals(15, listed)
        assertTrue(text, "Google footprint: 15 points\n" in text)
    }

    @Test
    fun `a certificate read from a mirror says so beside the digest`() {
        val mirrored = "cd".repeat(32)
        val certificates =
            GoogleCertificates(
                listOf(GoogleCertificate(mirrored, seenIn = emptyList(), mirror = "APKMirror"))
            )
        val recorder =
            app("com.google.android.apps.recorder", "Recorder", google = true)
                .copy(signers = listOf(Signer(mirrored, "")))
        val result = Classifier(certificates, true).classify(listOf(recorder))
        val text =
            exportText(
                result,
                scorer.score(result),
                History(previous = null, first = null, done = emptyList()),
                null,
                exportedAt = 900,
                date = { "day $it" },
                device = Device("0.1.0", 2, "Google", "Pixel 9", "16", 36),
            )

        assertTrue(
            text,
            "  Evidence: signed with a Google certificate (SHA-256 $mirrored), as APKMirror lists " +
                "it; not yet read on a phone\n" in text,
        )
    }

    @Test
    fun `a Google app is listed with its package, reason, advice and the whole certificate`() {
        val text = export()

        assertTrue(text, "Chrome (com.android.chrome)\n  10 points: your default browser\n" in text)
        assertTrue(text, "  Advice: swap for Firefox, about 5 minutes\n" in text)
        assertTrue(text, "  Evidence: signed with a Google certificate (SHA-256 $digest)\n" in text)
        assertTrue(text, "  Evidence: Android reports it as your default browser\n" in text)
        assertTrue(
            text,
            "  Advice: disable or uninstall it if this phone allows it, nothing to move\n" in text,
        )
    }

    @Test
    fun `another company's app is listed with the classes that were found`() {
        val text = export()

        assertTrue(text, "OTHER APPS TO RECONSIDER (1)\n\nGame (com.example.game)\n" in text)
        assertTrue(
            text,
            "  2 points: 1 Google tracker in its code (Google Firebase Analytics)\n" in text,
        )
        assertTrue(
            text,
            "  Evidence: contains Google Firebase Analytics " +
                "(class com.google.firebase.analytics.Foo)\n" in text,
        )
        assertTrue(
            text,
            "  Evidence: its manifest declares Google Play services version 12451000\n" in text,
        )
        assertTrue(
            text,
            "  Evidence: its code contains Google Play services " +
                "(class com.google.android.gms.common.Bar)\n" in text,
        )
    }

    @Test
    fun `an app that uses Play services says what may happen without Google, and on what evidence`() {
        val text = export()

        assertTrue(text, "  Without Google: parts may not work\n" in text)
        assertTrue(
            text,
            "  Evidence: can get push messages through Google; notifications may come late or " +
                "not at all (permission com.google.android.c2dm.permission.RECEIVE, " +
                "class com.google.firebase.messaging.Baz)\n" in text,
        )
        // Push decides the verdict, so the part that is not on the list is not evidence for it.
        assertFalse(text, "does not know" in text)
        assertTrue(text, "has not run any of them" in text.substringAfter("NOTES\n"))
    }

    @Test
    fun `an app that cannot be told lists the parts of Play services that are not on the list`() {
        val unknown =
            app(
                "com.example.fit",
                "Fit",
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        emptyList(),
                        "com.google.android.gms.common.Bar",
                        unknownParts = listOf("com.google.android.gms.fitness.Qux"),
                    ),
            )

        val text = export(apps = listOf(unknown))

        assertTrue(
            text,
            "  Without Google: uses Google Play services for something Unhook does not recognise\n" in
                text,
        )
        assertTrue(
            text,
            "  Evidence: contains a part of Google Play services that Unhook does not know " +
                "(class com.google.android.gms.fitness.Qux)\n" in text,
        )
    }

    @Test
    fun `renamed Play services code is said as renamed, not as an unknown part`() {
        val renamed =
            app(
                "com.example.system",
                "System",
                code =
                    CodeEvidence(
                        CodeStatus.READ,
                        emptyList(),
                        "com.google.android.gms.a.a",
                        unknownParts = listOf("com.google.android.gms.a.a"),
                    ),
            )

        val text = export(apps = listOf(renamed))

        assertTrue(
            text,
            "  Evidence: contains Google Play services code under changed names, so what it " +
                "does cannot be read (class com.google.android.gms.a.a)\n" in text,
        )
        assertFalse(text, "does not know" in text)
    }

    @Test
    fun `an export without a Play services app says nothing about doing without Google`() {
        val text = export(apps = listOf(chrome))

        assertFalse(text, "Without Google" in text)
    }

    @Test
    fun `a disabled Google app is listed apart, without points`() {
        val text = export()

        val disabled = text.substringAfter("GOOGLE APPS THAT ARE DISABLED (1)\n")
        assertTrue(text, disabled.contains("Maps (com.google.android.apps.maps)\n"))
        assertFalse(text, text.substringBefore("GOOGLE APPS THAT ARE DISABLED").contains("Maps"))
        assertFalse(disabled, disabled.substringBefore("NOTES").contains(" points"))
    }

    @Test
    fun `the score over time says fewer, more or first scan in words`() {
        val history =
            History(
                previous = null,
                first = null,
                done = emptyList(),
                changes =
                    listOf(
                        ScoreChange(300, 15, difference = 1),
                        ScoreChange(200, 14, difference = -6),
                        ScoreChange(100, 20, difference = null),
                    ),
            )

        val text = export(history = history)

        assertTrue(
            text,
            "PROGRESS\nday 300: 15 points (1 more)\nday 200: 14 points (6 fewer)\n" +
                "day 100: 20 points (first scan)\n" in text,
        )
    }

    @Test
    fun `when progress could not be saved the export says so`() {
        assertTrue(
            "PROGRESS\nProgress could not be saved on this phone.\n" in export(history = null)
        )
    }

    @Test
    fun `items a scan no longer found are listed as done, with the date`() {
        val done = StoredItem("com.google.android.gm", "Gmail", 6, firstSeenAt = 100, doneAt = 200)
        val text = export(history = History(null, null, listOf(done)))

        assertTrue(
            text,
            "DONE (1)\nGmail (com.google.android.gm): not found, or disabled, since the scan of " +
                "day 200. It was 6 points.\n" in text,
        )
    }

    @Test
    fun `the account step says whether it was ticked, and that a scan did not check it`() {
        assertTrue("YOUR GOOGLE ACCOUNT\nNot reviewed yet.\nTicked by hand" in export())
        assertTrue(
            "YOUR GOOGLE ACCOUNT\nReviewed on day 500.\nTicked by hand" in
                export(accountsReviewedAt = 500)
        )
    }

    @Test
    fun `tracker results carry the Exodus notice, and a build without tracker data says so`() {
        assertTrue("Exodus Privacy tracker list" in export())
        assertTrue("under the Open Database License" in export())

        val unchecked = export(trackersChecked = false)
        assertFalse("Exodus" in unchecked)
        assertTrue("Trackers were not checked" in unchecked)
    }

    @Test
    fun `apps the phone left out of its list are named, and counted with the rest`() {
        val hidden = app("org.example.manager", "Phone Manager").copy(leftOutOfAppList = true)

        val text = export(apps = listOf(chrome, hidden))

        assertTrue(text, "2 apps checked." in text)
        assertTrue(
            text,
            "found anyway and checked like the rest: Phone Manager (org.example.manager).\n" in
                text,
        )
        assertFalse("hides from other apps" in export(apps = listOf(chrome)))
    }

    @Test
    fun `a phone with nothing found still gives a complete text`() {
        val text = export(apps = emptyList())

        assertTrue(text, "Exported day 900. 0 apps checked.\n" in text)
        assertTrue(text, "Unhook 0.1.0 (2) on OPPO CPH1951, Android 11 (API 30).\n" in text)
        assertTrue(text, "Google footprint: 0 points\n" in text)
        assertTrue(text, "CHECKLIST: GOOGLE APPS (0)\nNone found.\n" in text)
        assertTrue(text, "OTHER APPS TO RECONSIDER (0)\nNone found.\n" in text)
        assertTrue(text.endsWith("\n"))
    }

    @Test
    fun `the device line names the maker once when the model already starts with it`() {
        assertEquals(
            "Unhook 0.1.0 (2) on motorola edge 60 fusion, Android 16 (API 36).",
            deviceLine(Device("0.1.0", 2, "motorola", "motorola edge 60 fusion", "16", 36)),
        )
        assertEquals(
            "Unhook 0.1.0 (2) on samsung SM-S911B, Android 15 (API 35).",
            deviceLine(Device("0.1.0", 2, "samsung", "SM-S911B", "15", 35)),
        )
    }

    @Test
    fun `every app checked is listed last with its signer, so a missed Google app can be found`() {
        val text = export()
        val list = text.substringAfter("ALL APPS CHECKED (4)\n")

        assertTrue(text, text.indexOf("NOTES\n") < text.indexOf("ALL APPS CHECKED (4)\n"))
        assertTrue(
            list,
            "Chrome (com.android.chrome)\n  preinstalled, recognised as Google's\n" +
                "  Signed by: SHA-256 $digest\n" in list,
        )
        assertTrue(
            list,
            "Maps (com.google.android.apps.maps)\n  preinstalled, disabled, recognised as " +
                "Google's\n" in list,
        )
        val other = "ab".repeat(32)
        assertTrue(
            list,
            "Game (com.example.game)\n  installed\n  Signed by: SHA-256 $other\n" in list,
        )
        // By package name, so two exports of the same phone line up.
        assertTrue(list, list.indexOf("com.android.chrome") < list.indexOf("com.example.game"))
    }
}
