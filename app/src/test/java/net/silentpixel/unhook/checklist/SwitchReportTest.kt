package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.AppSupport
import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.CodeEvidence
import net.silentpixel.unhook.scan.CodeStatus
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.GoogleCertificates
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.Setup
import net.silentpixel.unhook.scan.SetupSource
import net.silentpixel.unhook.scan.SetupSupport
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Signer
import net.silentpixel.unhook.scan.Support
import net.silentpixel.unhook.scan.UseEvidence
import net.silentpixel.unhook.scan.WithoutGoogle
import org.junit.Assert.assertEquals
import org.junit.Test

class SwitchReportTest {

    private val setups =
        Setups(
            listOf(SetupSource("s", "test", "https://example.com", "2026-10-12")),
            listOf(
                SetupSupport(GoogleUse.PUSH, Setup.MICROG, Support.WORKS, source = "s"),
                SetupSupport(GoogleUse.MAPS, Setup.MICROG, Support.PARTLY, "glitches", "s"),
                SetupSupport(GoogleUse.INTEGRITY, Setup.MICROG, Support.PARTLY, "may refuse", "s"),
            ),
        )

    private fun app(
        packageName: String,
        vararg uses: GoogleUse,
        enabled: Boolean = true,
        roles: Set<DefaultRole> = emptySet(),
    ) =
        InstalledApp(
            packageName = packageName,
            label = packageName.substringAfterLast('.'),
            isSystem = false,
            isEnabled = enabled,
            hasCode = true,
            isAndroidModule = false,
            signers = listOf(Signer("ab".repeat(32), "")),
            playServicesVersion = "12451000",
            code =
                CodeEvidence(
                    CodeStatus.READ,
                    emptyList(),
                    "com.google.android.gms.common.GoogleApiAvailability",
                    uses.map { UseEvidence(it, EvidenceKind.CLASS, "com.example.$it") },
                ),
            defaultRoles = roles,
        )

    private fun report(vararg apps: InstalledApp) =
        switchReport(
            Classifier(GoogleCertificates(emptyList()), true).classify(apps.toList()),
            setups,
        )

    @Test
    fun `without Play services the report repeats the verdict`() {
        val none =
            report(app("com.example.chat", GoogleUse.PUSH)).first { it.setup == ReportSetup.NONE }

        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, none.apps.single().verdict)
        assertEquals(listOf(GoogleUse.PUSH), none.apps.single().parts.map { it.use })
    }

    @Test
    fun `under microG only the parts that may fail are listed, with their note`() {
        val microg =
            report(app("com.example.taxi", GoogleUse.PUSH, GoogleUse.MAPS, GoogleUse.ADS)).first {
                it.setup == ReportSetup.MICROG
            }
        val taxi = microg.apps.single()

        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, taxi.verdict)
        assertEquals(listOf(GoogleUse.MAPS), taxi.parts.map { it.use })
        assertEquals("glitches", taxi.parts.single().row?.note)
    }

    @Test
    fun `an app that checks the phone with Google has its own section, default apps first`() {
        val microg =
            report(
                    app("com.example.zbank", GoogleUse.INTEGRITY),
                    app("com.example.abank", GoogleUse.INTEGRITY),
                    app("com.example.sms", GoogleUse.INTEGRITY, roles = setOf(DefaultRole.SMS)),
                    app("com.example.chat", GoogleUse.PUSH),
                )
                .first { it.setup == ReportSetup.MICROG }

        // Play Integrity alone cannot tell a bank from a browser: not "May stop you switching".
        assertEquals(0, microg.blocking().size)
        assertEquals(
            listOf("com.example.sms", "com.example.abank", "com.example.zbank"),
            microg.checking().map { it.packageName },
        )
        assertEquals(
            listOf("com.example.chat"),
            microg.rest(WithoutGoogle.NO_SIGN).map {
                it.finding.app.packageName
            },
        )
        assertEquals(0, microg.rest(WithoutGoogle.PARTS_MAY_NOT_WORK).size)
    }

    @Test
    fun `a licence check may stop the switch, and is listed there only`() {
        val none =
            report(
                    app("com.example.paid", GoogleUse.LICENCE_CHECK, GoogleUse.INTEGRITY),
                    app("com.example.browser", GoogleUse.INTEGRITY),
                )
                .first { it.setup == ReportSetup.NONE }

        assertEquals(listOf("com.example.paid"), none.blocking().map { it.packageName })
        assertEquals(listOf("com.example.browser"), none.checking().map { it.packageName })
        assertEquals(0, none.rest(WithoutGoogle.MAY_NOT_WORK).size)
    }

    @Test
    fun `where Play Integrity works, the app is not in the section`() {
        val microg =
            switchReport(
                    Classifier(GoogleCertificates(emptyList()), true)
                        .classify(listOf(app("com.example.browser", GoogleUse.INTEGRITY))),
                    setups.copy(
                        support =
                            listOf(
                                SetupSupport(
                                    GoogleUse.INTEGRITY,
                                    Setup.MICROG,
                                    Support.WORKS,
                                    source = "s",
                                )
                            )
                    ),
                )
                .first { it.setup == ReportSetup.MICROG }

        assertEquals(0, microg.checking().size)
        assertEquals(1, microg.rest(WithoutGoogle.NO_SIGN).size)
    }

    @Test
    fun `must-have apps lead, and are not listed again below`() {
        val microg =
            report(
                    app("com.example.zbank", GoogleUse.INTEGRITY),
                    app("com.example.abank", GoogleUse.INTEGRITY),
                    app("com.example.chat", GoogleUse.PUSH),
                    app("com.example.taxi", GoogleUse.MAPS),
                )
                .first { it.setup == ReportSetup.MICROG }
        // A mark on an app the report does not list (uninstalled since) is ignored.
        val marked = setOf("com.example.zbank", "com.example.chat", "com.example.gone")

        assertEquals(
            listOf("com.example.zbank", "com.example.chat"),
            microg.mustHave(marked).map { it.packageName },
        )
        assertEquals(listOf("com.example.abank"), microg.checking(marked).map { it.packageName })
        // A must-have that checks the phone counts towards "may stop you switching" at the top.
        assertEquals(1, microg.mustHave(marked).count { it.atRisk })
        assertEquals(0, microg.rest(WithoutGoogle.NO_SIGN, marked).size)
        assertEquals(
            listOf("com.example.taxi"),
            microg.rest(WithoutGoogle.PARTS_MAY_NOT_WORK, marked).map { it.packageName },
        )
        // The counts at the top stay over every app.
        assertEquals(1, microg.count(WithoutGoogle.NO_SIGN))
    }

    @Test
    fun `an unsourced use makes the app cannot tell, and a disabled app is left out`() {
        val microg =
            report(
                    app("com.example.shop", GoogleUse.PAY),
                    app("com.example.off", GoogleUse.PUSH, enabled = false),
                )
                .first { it.setup == ReportSetup.MICROG }

        assertEquals(listOf(WithoutGoogle.CANNOT_TELL), microg.apps.map { it.verdict })
        assertEquals(Support.UNKNOWN, microg.apps.single().parts.single().level)
        assertEquals(false, microg.apps.single().codeUnclear)
    }

    @Test
    fun `an app whose known parts all work but whose code is renamed cannot tell, and says why`() {
        val renamed =
            app("com.example.chat", GoogleUse.PUSH).let {
                it.copy(code = it.code!!.copy(unknownParts = listOf("com.google.android.gms.a.b")))
            }
        val microg = report(renamed).first { it.setup == ReportSetup.MICROG }

        assertEquals(WithoutGoogle.CANNOT_TELL, microg.apps.single().verdict)
        assertEquals(true, microg.apps.single().codeUnclear)
    }

    @Test
    fun `Google's own apps show what a source says, count the rest, and skip disabled ones`() {
        val digest = "f0".repeat(32)
        fun google(packageName: String, enabled: Boolean = true) =
            app(packageName, enabled = enabled).copy(signers = listOf(Signer(digest, "")))
        val table =
            setups.copy(
                apps =
                    listOf(
                        AppSupport(
                            "com.google.auto",
                            Setup.MICROG,
                            Support.DOES_NOT_WORK,
                            "no",
                            "s",
                        ),
                        AppSupport(
                            "com.google.maps",
                            Setup.SANDBOXED_PLAY,
                            Support.WORKS,
                            source = "s",
                        ),
                    )
            )
        val reports =
            switchReport(
                Classifier(
                        GoogleCertificates(listOf(GoogleCertificate(digest, "", emptyList()))),
                        true,
                    )
                    .classify(
                        listOf(
                            google("com.google.auto"),
                            google("com.google.maps"),
                            google("com.google.keep"),
                            google("com.google.off", enabled = false),
                            // What the setup replaces, and a part without a drawer icon.
                            google("com.google.android.gms"),
                            google("com.google.part").copy(hasLauncherIcon = false),
                        )
                    ),
                table,
            )
        val microg = reports.first { it.setup == ReportSetup.MICROG }
        val sandboxed = reports.first { it.setup == ReportSetup.SANDBOXED_PLAY }
        val none = reports.first { it.setup == ReportSetup.NONE }

        assertEquals(
            listOf("com.google.auto"),
            microg.googleApps.map { it.finding.app.packageName },
        )
        assertEquals(Support.DOES_NOT_WORK, microg.googleApps.single().row.level)
        assertEquals(2, microg.googleAppsUnsourced)
        assertEquals(
            listOf("com.google.maps"),
            sandboxed.googleApps.map { it.finding.app.packageName },
        )
        assertEquals(3, sandboxed.googleAppCount)
        // Without Play services there is nothing to look up.
        assertEquals(0, none.googleAppCount)
    }
}
