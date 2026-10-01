package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.WithoutGoogle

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
    /**
     * A Google app with a suggested swap that keeps your data in your Google account: mail, photos,
     * places and so on ([Replacement.holdsData]). A swap that holds nothing, such as a calculator,
     * weighs [OTHER_GOOGLE_APP].
     */
    const val LISTED_GOOGLE_APP = 6
    const val OTHER_GOOGLE_APP = 3
    /**
     * A Google app the replacement set says to leave in place, such as Android System WebView: it
     * is still Google's, so it counts, but less than an app there is something to do about.
     */
    const val LEFT_IN_PLACE = 1
    /** Per tracker that is not only crash reporting, up to [TRACKERS_MAX] for one app. */
    const val PER_TRACKER = 2
    const val TRACKERS_MAX = 4
    const val CRASH_REPORTING_ONLY = 1
    const val PLAY_SERVICES_ONLY = 1
    /** An app that relies on the Play Store (a licence check, purchases) without Play services. */
    const val PLAY_STORE_ONLY = 1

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
    LEFT_IN_PLACE,
    TRACKERS,
    CRASH_REPORTING_ONLY,
    PLAY_SERVICES_ONLY,
    PLAY_STORE_ONLY,
}

/** One app on the checklist, with its points and what they come from. */
data class ChecklistItem(
    val app: InstalledApp,
    val points: Int,
    val reason: Reason,
    /** The role that set the weight, when [reason] is [Reason.DEFAULT_ROLE]. */
    val role: DefaultRole? = null,
    /** What Unhook advises, for a Google app in the replacement set. */
    val replacement: Replacement? = null,
    /**
     * The trackers counted, when [reason] is [Reason.TRACKERS] or [Reason.CRASH_REPORTING_ONLY].
     */
    val trackers: List<TrackerMatch> = emptyList(),
    /**
     * For another company's app that uses Play services or the Play Store: what may happen to it
     * without Google. It moves no points.
     */
    val withoutGoogle: WithoutGoogle? = null,
)

data class Footprint(
    /** The sum of every item's points. Lower is better; 0 means nothing enabled was found. */
    val score: Int,
    /** Google's own apps: the ones to act on first, most points for the least effort on top. */
    val swaps: List<ChecklistItem>,
    /**
     * Other companies' apps with Google's trackers, Play services or a use of the Play Store, most
     * points first.
     */
    val otherApps: List<ChecklistItem>,
    /**
     * Google apps that are disabled, with Unhook's advice for each. They add no points and are not
     * open items, but their cards still show the alternatives: the data may still be in the
     * account, and a disabled app is one tap from coming back.
     */
    val disabled: List<ChecklistItem> = emptyList(),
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
                    // What can be acted on first, the most points for the least effort on top;
                    // where there is no effort to divide by, by points alone.
                    compareBy<ChecklistItem> { rank(it.replacement?.verdict) }
                        .thenByDescending {
                            it.points.toDouble() / (it.replacement?.effort?.divisor ?: 1)
                        }
                        .thenByDescending { it.points }
                        .thenBy { it.app.label.lowercase() }
                )

        val trackersByPackage = result.trackerApps.associateBy { it.app.packageName }
        val withoutGoogle =
            result.playServicesApps.associate { it.app.packageName to it.withoutGoogle }
        val playStoreOnly =
            result.playServicesApps
                .filterNot { it.containsPlayServices }
                .map { it.app.packageName }
                .toSet()
        val otherApps =
            (result.trackerApps.map { it.app } + result.playServicesApps.map { it.app })
                .distinctBy { it.packageName }
                .filter { it.isEnabled }
                .map {
                    otherApp(
                            it,
                            trackersByPackage[it.packageName]?.trackers.orEmpty(),
                            playStoreOnly = it.packageName in playStoreOnly,
                        )
                        .copy(withoutGoogle = withoutGoogle[it.packageName])
                }
                .sortedWith(
                    compareByDescending<ChecklistItem> { it.points }
                        .thenBy { it.app.label.lowercase() }
                )

        val disabled =
            result.googleApps
                .filterNot { it.app.isEnabled }
                .map { googleApp(it).copy(points = 0) }
                .sortedBy { it.app.label.lowercase() }

        return Footprint(
            score = (swaps + otherApps).sumOf { it.points },
            swaps = swaps,
            otherApps = otherApps,
            disabled = disabled,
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
            if (replacement?.verdict == Verdict.SWAP && replacement.holdsData) {
                add(Weights.LISTED_GOOGLE_APP to Reason.LISTED_GOOGLE_APP)
            }
            // The lowest row: an app to leave in place weighs less than any other Google app.
            if (replacement?.verdict == Verdict.LEAVE) {
                add(Weights.LEFT_IN_PLACE to Reason.LEFT_IN_PLACE)
            } else {
                add(Weights.OTHER_GOOGLE_APP to Reason.OTHER_GOOGLE_APP)
            }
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

    // Swaps and apps to disable are what the user can do now. Apps nobody reviewed follow, then
    // Play services ("do this last"), and the ones to leave in place close the list.
    private fun rank(verdict: Verdict?): Int =
        when (verdict) {
            Verdict.SWAP,
            Verdict.DISABLE -> 0
            null -> 1
            Verdict.LAST -> 2
            Verdict.LEAVE -> 3
        }

    private fun otherApp(
        app: InstalledApp,
        trackers: List<TrackerMatch>,
        playStoreOnly: Boolean,
    ): ChecklistItem {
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
            playStoreOnly ->
                ChecklistItem(
                    app = app,
                    points = Weights.PLAY_STORE_ONLY,
                    reason = Reason.PLAY_STORE_ONLY,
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
