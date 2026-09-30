package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.TrackerMatch

/**
 * The points a finding adds to the footprint score (PROGRESS.md, 2026-09-30). An app takes the
 * highest row that applies to it, never a sum of rows. The score is the plain sum over apps, so
 * anyone can add up the list on screen and get the number at the top.
 */
object Weights {
    /** A Google app that is the default keyboard or browser: everything typed or visited. */
    const val DEFAULT_KEYBOARD_OR_BROWSER = 10
    const val DEFAULT_LAUNCHER_SMS_OR_PHONE = 8
    /** Play services, the Services Framework, the Play Store and the Google app. */
    const val CORE_SERVICE = 8
    /** A Google app in the replacement set: the ones that hold mail, photos, places and so on. */
    const val LISTED_GOOGLE_APP = 6
    const val OTHER_GOOGLE_APP = 3
    /** Per tracker that is not only crash reporting, up to [TRACKERS_MAX] for one app. */
    const val PER_TRACKER = 2
    const val TRACKERS_MAX = 4
    const val CRASH_REPORTING_ONLY = 1
    const val PLAY_SERVICES_ONLY = 1

    /**
     * Exodus' id for Crashlytics, which reports crashes rather than following what a person does:
     * an app carrying nothing else weighs less. FootprintTest holds this id to the bundled file.
     */
    val CRASH_REPORTING_TRACKERS = setOf(27)

    val CORE_PACKAGES = Classifier.GOOGLE_CORE_PACKAGES + "com.google.android.googlequicksearchbox"

    fun of(role: DefaultRole): Int =
        when (role) {
            DefaultRole.KEYBOARD,
            DefaultRole.BROWSER -> DEFAULT_KEYBOARD_OR_BROWSER
            DefaultRole.LAUNCHER,
            DefaultRole.SMS,
            DefaultRole.PHONE -> DEFAULT_LAUNCHER_SMS_OR_PHONE
        }
}

/** Why an item weighs what it does: the row of [Weights] that set its points. */
enum class Reason {
    DEFAULT_ROLE,
    CORE_SERVICE,
    LISTED_GOOGLE_APP,
    OTHER_GOOGLE_APP,
    TRACKERS,
    CRASH_REPORTING_ONLY,
    PLAY_SERVICES_ONLY,
}

/** One app on the checklist, with its points and what they come from. */
data class ChecklistItem(
    val app: InstalledApp,
    val points: Int,
    val reason: Reason,
    /** The role that set the weight, when [reason] is [Reason.DEFAULT_ROLE]. */
    val role: DefaultRole? = null,
    /** The suggested swap, for a Google app in the replacement set. */
    val replacement: Replacement? = null,
    /**
     * The trackers counted, when [reason] is [Reason.TRACKERS] or [Reason.CRASH_REPORTING_ONLY].
     */
    val trackers: List<TrackerMatch> = emptyList(),
)

data class Footprint(
    /** The sum of every item's points. Lower is better; 0 means nothing enabled was found. */
    val score: Int,
    /** Google's own apps: the ones with a suggested swap first, most points for least effort. */
    val swaps: List<ChecklistItem>,
    /** Other companies' apps with Google's trackers or Play services, most points first. */
    val otherApps: List<ChecklistItem>,
)

/**
 * Turns a scan result into the score and the checklist. Pure: the weights and the replacement set
 * arrive as data, so every rule has a test (FootprintTest).
 */
class FootprintScorer(private val replacements: Replacements) {

    fun score(result: ScanResult): Footprint {
        // A disabled app runs nothing, and disabling is the way out for an app that cannot be
        // uninstalled: it adds no points and is not an open item.
        val swaps =
            result.googleApps
                .filter { it.app.isEnabled }
                .map(::googleApp)
                .sortedWith(
                    // With a suggested swap first, the most points for the least effort on top;
                    // without one there is no effort to divide by, so by points alone.
                    compareBy<ChecklistItem> { it.replacement == null }
                        .thenByDescending {
                            it.points.toDouble() / (it.replacement?.effort?.divisor ?: 1)
                        }
                        .thenByDescending { it.points }
                        .thenBy { it.app.label.lowercase() }
                )

        val trackersByPackage = result.trackerApps.associateBy { it.app.packageName }
        val otherApps =
            (result.trackerApps.map { it.app } + result.playServicesApps.map { it.app })
                .distinctBy { it.packageName }
                .filter { it.isEnabled }
                .map { otherApp(it, trackersByPackage[it.packageName]?.trackers.orEmpty()) }
                .sortedWith(
                    compareByDescending<ChecklistItem> { it.points }
                        .thenBy { it.app.label.lowercase() }
                )

        return Footprint(
            score = (swaps + otherApps).sumOf { it.points },
            swaps = swaps,
            otherApps = otherApps,
        )
    }

    private fun googleApp(finding: GoogleAppFinding): ChecklistItem {
        val app = finding.app
        val replacement = replacements.find(app.packageName)
        // Highest first; on a tie the role wins, because it names something the user can change.
        val role = app.defaultRoles.maxByOrNull { Weights.of(it) }
        val candidates = buildList {
            if (role != null) add(Weights.of(role) to Reason.DEFAULT_ROLE)
            if (app.packageName in Weights.CORE_PACKAGES) {
                add(Weights.CORE_SERVICE to Reason.CORE_SERVICE)
            }
            if (replacement != null) add(Weights.LISTED_GOOGLE_APP to Reason.LISTED_GOOGLE_APP)
            add(Weights.OTHER_GOOGLE_APP to Reason.OTHER_GOOGLE_APP)
        }
        val (points, reason) = candidates.maxBy { it.first }
        return ChecklistItem(
            app = app,
            points = points,
            reason = reason,
            role = role.takeIf { reason == Reason.DEFAULT_ROLE },
            replacement = replacement,
        )
    }

    private fun otherApp(app: InstalledApp, trackers: List<TrackerMatch>): ChecklistItem {
        val following = trackers.filter { it.tracker.id !in Weights.CRASH_REPORTING_TRACKERS }
        return when {
            following.isNotEmpty() ->
                ChecklistItem(
                    app = app,
                    points =
                        (following.size * Weights.PER_TRACKER).coerceAtMost(Weights.TRACKERS_MAX),
                    reason = Reason.TRACKERS,
                    trackers = following,
                )
            trackers.isNotEmpty() ->
                ChecklistItem(
                    app = app,
                    points = Weights.CRASH_REPORTING_ONLY,
                    reason = Reason.CRASH_REPORTING_ONLY,
                    trackers = trackers,
                )
            else ->
                ChecklistItem(
                    app = app,
                    points = Weights.PLAY_SERVICES_ONLY,
                    reason = Reason.PLAY_SERVICES_ONLY,
                )
        }
    }
}
