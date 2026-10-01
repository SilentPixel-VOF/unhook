package net.silentpixel.unhook.checklist

/** A checklist item as it is remembered between scans. */
data class StoredItem(
    val packageName: String,
    /** The app's name when it was last found: a done item's app may no longer be installed. */
    val label: String,
    /** Its points when it was last found. */
    val points: Int,
    /** When a scan first found it, in milliseconds since 1970. */
    val firstSeenAt: Long,
    /** When a scan first no longer found it; null while it is still open. */
    val doneAt: Long?,
)

/** One finished scan, as it is remembered. */
data class ScanSummary(val takenAt: Long, val score: Int, val appCount: Int)

/** What earlier scans add to the one just finished. */
data class History(
    /** The scan before this one; null on the first scan. */
    val previous: ScanSummary?,
    /** The very first scan; null on the first scan, and equal to [previous] on the second. */
    val first: ScanSummary?,
    /** Items an earlier scan found and a later one no longer did, newest first. */
    val done: List<StoredItem>,
    /** The score over time, this scan included: see [scoreChanges]. */
    val changes: List<ScoreChange> = emptyList(),
)

/** One line of the score's history: the first scan, or a scan at which the score changed. */
data class ScoreChange(
    val takenAt: Long,
    val score: Int,
    /** Against the scan before it: negative is fewer points. Null for the first scan. */
    val difference: Int?,
)

/**
 * The score over time, newest first: the first scan and every scan whose score differs from the one
 * before it. Repeat scans with the same score are left out, so scanning ten times in a row does not
 * read as ten steps. [scans] is in the order they ran.
 */
fun scoreChanges(scans: List<ScanSummary>): List<ScoreChange> =
    scans
        .mapIndexedNotNull { index, scan ->
            val before = scans.getOrNull(index - 1)
            when {
                before == null -> ScoreChange(scan.takenAt, scan.score, difference = null)
                before.score != scan.score ->
                    ScoreChange(scan.takenAt, scan.score, scan.score - before.score)
                else -> null
            }
        }
        .reversed()

/** Where progress is kept between scans. An interface so the rules can be tested. */
interface ProgressStore {
    suspend fun items(): List<StoredItem>

    /** Every scan so far, in the order they ran. */
    suspend fun scans(): List<ScanSummary>

    /** Saves the scan and replaces the items, together or not at all. */
    suspend fun record(scan: ScanSummary, items: List<StoredItem>)
}

/**
 * Ticks checklist items off by comparing scans: the user swaps or disables an app, and the next
 * scan no longer finds it. Nothing is ticked by hand, so "done" always means a scan saw it.
 */
class ProgressTracker(
    private val store: ProgressStore,
    private val now: () -> Long = System::currentTimeMillis,
) {

    /** Records the scan just finished and returns what earlier scans say about it. */
    suspend fun record(appCount: Int, footprint: Footprint): History {
        val takenAt = now()
        val earlier = store.scans()
        val scan = ScanSummary(takenAt, footprint.score, appCount)
        val items = update(store.items(), footprint, takenAt)
        store.record(scan, items)
        return History(
            previous = earlier.lastOrNull(),
            first = earlier.firstOrNull(),
            done = items.filter { it.doneAt != null }.sortedByDescending { it.doneAt },
            changes = scoreChanges(earlier + scan),
        )
    }

    /**
     * What earlier scans say about the last one recorded, without recording another: for a scan
     * shown again when the app reopens. Read as [record] answered it then, apart from items done
     * since.
     */
    suspend fun read(): History {
        val scans = store.scans()
        val earlier = scans.dropLast(1)
        return History(
            previous = earlier.lastOrNull(),
            first = earlier.firstOrNull(),
            done = store.items().filter { it.doneAt != null }.sortedByDescending { it.doneAt },
            changes = scoreChanges(scans),
        )
    }

    companion object {
        /**
         * The remembered items after a scan at [now] found [footprint]. An item found again keeps
         * the day it was first seen and is open, even if it was done before (the app came back); a
         * remembered item the scan did not find is done as of this scan; a done item stays done
         * with its date.
         */
        fun update(stored: List<StoredItem>, footprint: Footprint, now: Long): List<StoredItem> {
            val before = stored.associateBy { it.packageName }
            val found =
                (footprint.swaps + footprint.otherApps).map { item ->
                    StoredItem(
                        packageName = item.app.packageName,
                        label = item.app.label,
                        points = item.points,
                        firstSeenAt = before[item.app.packageName]?.firstSeenAt ?: now,
                        doneAt = null,
                    )
                }
            val foundNames = found.map { it.packageName }.toSet()
            val gone =
                stored
                    .filter { it.packageName !in foundNames }
                    .map { if (it.doneAt == null) it.copy(doneAt = now) else it }
            return found + gone
        }
    }
}
