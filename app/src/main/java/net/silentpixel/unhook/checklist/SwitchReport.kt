package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.AppSupport
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.GoogleUses
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.Reach
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.Setup
import net.silentpixel.unhook.scan.SetupSupport
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Support
import net.silentpixel.unhook.scan.UseEvidence
import net.silentpixel.unhook.scan.WithoutGoogle

/**
 * The setups the "Ready to switch OS?" report predicts for: no Play services at all, where the
 * verdict itself answers, and the two replacements in [Setups].
 */
enum class ReportSetup(val setup: Setup?) {
    NONE(null),
    MICROG(Setup.MICROG),
    SANDBOXED_PLAY(Setup.SANDBOXED_PLAY),
}

/** One use of Google that may not go well in a setup, with the evidence the card shows for it. */
data class SetupPart(
    val use: GoogleUse,
    /** What the source says; [Support.DOES_NOT_WORK] for every use without Play services. */
    val level: Support,
    /** The source's row, for its note; null without Play services and for an unsourced use. */
    val row: SetupSupport?,
    val evidence: List<UseEvidence>,
)

/** One app's prediction in one setup, and the parts behind it, most serious first. */
data class SetupApp(
    val finding: PlayServicesFinding,
    val verdict: WithoutGoogle,
    val parts: List<SetupPart>,
) {
    val packageName: String
        get() = finding.app.packageName

    /**
     * "Cannot tell" with no unsourced part behind it: then the app's own code is why, renamed or
     * not fully read, as for the verdict's "cannot tell".
     */
    val codeUnclear: Boolean
        get() = verdict == WithoutGoogle.CANNOT_TELL && parts.none { it.level == Support.UNKNOWN }

    /** Not running at all is what can stop someone switching. */
    val mayBlock: Boolean
        get() = verdict == WithoutGoogle.MAY_NOT_WORK

    /**
     * Play Integrity may fail here, and nothing worse was found. The library alone cannot tell a
     * bank that refuses to start from a browser that guards one feature with it (a third of the
     * apps on the second test phone carry it), so these get their own open section rather than "May
     * stop you switching".
     */
    val checksPhoneHere: Boolean
        get() = !mayBlock && parts.any { it.use == GoogleUse.INTEGRITY }

    /** What a must-have app is counted by: either may stand between the user and a switch. */
    val atRisk: Boolean
        get() = mayBlock || checksPhoneHere
}

/** One of Google's own apps on this phone, and what a source says it does in a setup. */
data class GoogleAppSetup(val finding: GoogleAppFinding, val row: AppSupport)

data class SetupReport(
    val setup: ReportSetup,
    val apps: List<SetupApp>,
    /** Google's own enabled apps that a source names for this setup, by name. */
    val googleApps: List<GoogleAppSetup> = emptyList(),
    /** Google's own enabled apps no source names for this setup. */
    val googleAppsUnsourced: Int = 0,
) {
    /** Every one of Google's enabled apps, sourced or not; none without Play services. */
    val googleAppCount: Int
        get() = googleApps.size + googleAppsUnsourced

    /** The apps the user cannot do without, which the report leads with, in the list's order. */
    fun mustHave(marked: Set<String>): List<SetupApp> = apps.filter { it.packageName in marked }

    /** The apps that may stop a switch, but for the must-haves, which are listed above them. */
    fun blocking(marked: Set<String> = emptySet()): List<SetupApp> = apps.filter {
        it.mayBlock && it.packageName !in marked
    }

    /** The apps that check the phone with Google here, but for the must-haves. */
    fun checking(marked: Set<String> = emptySet()): List<SetupApp> = apps.filter {
        it.checksPhoneHere && it.packageName !in marked
    }

    fun count(verdict: WithoutGoogle): Int = apps.count { it.verdict == verdict }

    /**
     * Everything but [blocking], [checking] and the must-haves, by verdict, for the closed
     * sections.
     */
    fun rest(verdict: WithoutGoogle, marked: Set<String> = emptySet()): List<SetupApp> =
        apps.filter {
            !it.atRisk && it.verdict == verdict && it.packageName !in marked
        }
}

/**
 * The report for every setup, over the apps that use Play services, and for the two replacements
 * also over Google's own apps where a source names them (their swaps stay on the checklist, and
 * without Play services there is nothing to look up). Within a list, the phone's default apps come
 * first, as the ones a switch cannot do without, then by name.
 */
fun switchReport(result: ScanResult, setups: Setups): List<SetupReport> =
    ReportSetup.entries.map { reportSetup ->
        val apps =
            result.playServicesApps
                .filter { it.app.isEnabled }
                .map { finding -> setupApp(finding, reportSetup, setups) }
                .sortedWith(
                    compareBy<SetupApp> { it.verdict }
                        .thenBy { it.finding.app.defaultRoles.isEmpty() }
                        .thenBy { it.finding.app.label.lowercase() }
                )
        val setup = reportSetup.setup ?: return@map SetupReport(reportSetup, apps)
        val google = result.googleApps.filter { it.app.isEnabled }
        val sourced = google.mapNotNull { finding ->
            setups.app(finding.app.packageName, setup)?.let { GoogleAppSetup(finding, it) }
        }
        // Counted as unlooked-up: apps a person opens. Not Play services or the Services
        // Framework, which the setup replaces, nor background parts without a drawer icon.
        val unsourced = google.count { finding ->
            val app = finding.app
            app.packageName !in sourced.map { it.finding.app.packageName } &&
                app.packageName !in UNCOUNTED &&
                app.hasLauncherIcon != false
        }
        SetupReport(reportSetup, apps, sourced, unsourced)
    }

/** What a setup puts in Google's place, so never one of "Google's own apps" to look up. */
private val UNCOUNTED = setOf("com.google.android.gms", "com.google.android.gsf")

private fun setupApp(
    finding: PlayServicesFinding,
    reportSetup: ReportSetup,
    setups: Setups,
): SetupApp {
    val setup = reportSetup.setup
    val parts =
        GoogleUses.byUse(finding.uses).mapNotNull { (use, evidence) ->
            if (use.reach == Reach.NOTHING) return@mapNotNull null
            if (setup == null) {
                SetupPart(use, Support.DOES_NOT_WORK, null, evidence)
            } else {
                when (val level = setups.support(use, setup)) {
                    Support.WORKS -> null
                    else -> SetupPart(use, level, setups.row(use, setup), evidence)
                }
            }
        }
    val verdict =
        if (setup == null) finding.withoutGoogle
        else setups.predict(finding.uses, finding.app.code, setup)
    return SetupApp(finding, verdict, parts)
}
