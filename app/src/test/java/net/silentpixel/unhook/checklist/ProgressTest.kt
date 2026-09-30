package net.silentpixel.unhook.checklist

import kotlinx.coroutines.test.runTest
import net.silentpixel.unhook.scan.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Keeps progress in memory, the way the database does on the phone. */
class FakeProgressStore : ProgressStore {
    val scans = mutableListOf<ScanSummary>()
    var stored = emptyList<StoredItem>()
    var failing = false

    override suspend fun items() = stored

    override suspend fun firstScan() = scans.firstOrNull()

    override suspend fun lastScan() = scans.lastOrNull()

    override suspend fun record(scan: ScanSummary, items: List<StoredItem>) {
        check(!failing) { "disk full" }
        scans += scan
        stored = items
    }
}

class ProgressTest {

    private fun item(packageName: String, points: Int, label: String = packageName) =
        ChecklistItem(
            app =
                InstalledApp(
                    packageName = packageName,
                    label = label,
                    isSystem = false,
                    isEnabled = true,
                    hasCode = true,
                    isAndroidModule = false,
                    signers = emptyList(),
                    playServicesVersion = null,
                ),
            points = points,
            reason = Reason.OTHER_GOOGLE_APP,
        )

    private fun footprint(
        swaps: List<ChecklistItem>,
        otherApps: List<ChecklistItem> = emptyList(),
    ) = Footprint((swaps + otherApps).sumOf { it.points }, swaps, otherApps)

    private val chrome = item("com.android.chrome", 10, "Chrome")
    private val gmail = item("com.google.android.gm", 6, "Gmail")
    private val game = item("com.example.game", 2, "Game")

    // The rule on its own.

    @Test
    fun `a first scan remembers every item as open, first seen now`() {
        val items =
            ProgressTracker.update(emptyList(), footprint(listOf(chrome), listOf(game)), 100)

        assertEquals(
            listOf(
                StoredItem("com.android.chrome", "Chrome", 10, firstSeenAt = 100, doneAt = null),
                StoredItem("com.example.game", "Game", 2, firstSeenAt = 100, doneAt = null),
            ),
            items,
        )
    }

    @Test
    fun `an item the next scan no longer finds is done as of that scan`() {
        val first = ProgressTracker.update(emptyList(), footprint(listOf(chrome, gmail)), 100)
        val second = ProgressTracker.update(first, footprint(listOf(gmail)), 200)

        val done = second.single { it.packageName == "com.android.chrome" }
        assertEquals(200L, done.doneAt)
        assertEquals("Chrome", done.label)
        assertEquals(10, done.points)
        assertEquals(null, second.single { it.packageName == "com.google.android.gm" }.doneAt)
    }

    @Test
    fun `an item found again keeps the day it was first seen and takes its new points`() {
        val first = ProgressTracker.update(emptyList(), footprint(listOf(chrome)), 100)
        val second = ProgressTracker.update(first, footprint(listOf(chrome.copy(points = 6))), 200)

        assertEquals(
            listOf(StoredItem("com.android.chrome", "Chrome", 6, firstSeenAt = 100, doneAt = null)),
            second,
        )
    }

    @Test
    fun `a done item keeps its date through later scans`() {
        val first = ProgressTracker.update(emptyList(), footprint(listOf(chrome)), 100)
        val second = ProgressTracker.update(first, footprint(emptyList()), 200)
        val third = ProgressTracker.update(second, footprint(emptyList()), 300)

        assertEquals(200L, third.single().doneAt)
    }

    @Test
    fun `a done item that comes back is open again`() {
        val first = ProgressTracker.update(emptyList(), footprint(listOf(chrome)), 100)
        val second = ProgressTracker.update(first, footprint(emptyList()), 200)
        val third = ProgressTracker.update(second, footprint(listOf(chrome)), 300)

        assertEquals(null, third.single().doneAt)
        assertEquals(100L, third.single().firstSeenAt)
    }

    // The tracker over a store.

    @Test
    fun `the first scan has no history and is recorded`() = runTest {
        val store = FakeProgressStore()
        val history = ProgressTracker(store) { 100 }.record(304, footprint(listOf(chrome)))

        assertEquals(History(previous = null, first = null, done = emptyList()), history)
        assertEquals(listOf(ScanSummary(takenAt = 100, score = 10, appCount = 304)), store.scans)
    }

    @Test
    fun `a later scan is given the scan before it and the first one`() = runTest {
        val store = FakeProgressStore()
        var clock = 100L
        val tracker = ProgressTracker(store) { clock }
        tracker.record(304, footprint(listOf(chrome, gmail)))
        clock = 200
        tracker.record(303, footprint(listOf(gmail)))
        clock = 300

        val history = tracker.record(303, footprint(listOf(gmail)))

        assertEquals(ScanSummary(200, 6, 303), history.previous)
        assertEquals(ScanSummary(100, 16, 304), history.first)
    }

    @Test
    fun `done items come back newest first`() = runTest {
        val store = FakeProgressStore()
        var clock = 100L
        val tracker = ProgressTracker(store) { clock }
        tracker.record(3, footprint(listOf(chrome, gmail), listOf(game)))
        clock = 200
        tracker.record(2, footprint(listOf(gmail), listOf(game)))
        clock = 300

        val history = tracker.record(1, footprint(listOf(gmail)))

        assertEquals(
            listOf("com.example.game", "com.android.chrome"),
            history.done.map { it.packageName },
        )
        assertTrue(store.stored.size == 3)
    }
}
