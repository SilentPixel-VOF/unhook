package net.silentpixel.unhook.scan

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.silentpixel.unhook.checklist.AccountReviewStore
import net.silentpixel.unhook.checklist.FakeProgressStore
import net.silentpixel.unhook.checklist.History
import net.silentpixel.unhook.checklist.PackageMarks
import net.silentpixel.unhook.checklist.ProgressTracker
import net.silentpixel.unhook.checklist.ScanSummary
import net.silentpixel.unhook.checklist.ScoreChange
import net.silentpixel.unhook.checklist.loadReplacements
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ScanViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private val gmail =
        InstalledApp(
            packageName = "com.google.android.gm",
            label = "Gmail",
            isSystem = true,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers =
                listOf(
                    Signer("f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83", "")
                ),
            playServicesVersion = null,
        )

    private val store = FakeProgressStore()

    private val reviews = FakeAccountReviewStore()

    private class FakeAccountReviewStore : AccountReviewStore {
        var saved: Long? = null
        var failing = false

        override suspend fun reviewedAt(): Long? {
            if (failing) throw IOException("disk full")
            return saved
        }

        override suspend fun set(reviewedAt: Long?) {
            if (failing) throw IOException("disk full")
            saved = reviewedAt
        }
    }

    private val marks = FakeMarks()
    private val mustHaves = FakeMarks()

    private class FakeMarks : PackageMarks {
        val saved = mutableSetOf<String>()
        var failing = false

        override suspend fun all(): Set<String> {
            if (failing) throw IOException("disk full")
            return saved.toSet()
        }

        override suspend fun set(packageName: String, marked: Boolean) {
            if (failing) throw IOException("disk full")
            if (marked) saved += packageName else saved -= packageName
        }
    }

    private val lastScan = FakeLastScanStore()

    private class FakeLastScanStore : LastScanStore {
        // Kept as text, as the file keeps it, so a test reads back what was encoded.
        var saved: String? = null
        var failing = false

        override suspend fun load(): SavedScan? {
            if (failing) throw IOException("disk full")
            return saved?.let(SavedScan::decode)
        }

        override suspend fun save(scan: SavedScan) {
            if (failing) throw IOException("disk full")
            saved = scan.encode()
        }
    }

    private val finished = mutableListOf<ScanState.Done>()

    private fun viewModel(source: PackageSource) =
        ScanViewModel(
            source,
            ::loadCertificates,
            trackersBundled = true,
            loadReplacements = ::loadReplacements,
            progress = ProgressTracker(store) { 100 },
            accountReviews = reviews,
            cannotDisableStore = marks,
            mustHaveStore = mustHaves,
            lastScan = lastScan,
            now = { 250 },
            onDone = { finished += it },
            dispatcher = dispatcher,
        )

    @Test
    fun `starts idle and ends with the classified result`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, onProgress ->
                onProgress(1, 1, gmail)
                listOf(gmail)
            }
            assertEquals(ScanState.Restoring, vm.state.value)
            advanceUntilIdle()
            // No scan saved yet.
            assertEquals(ScanState.Idle, vm.state.value)

            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            assertEquals(1, done.result.appCount)
            assertEquals("com.google.android.gm", done.result.googleApps.single().app.packageName)
            // What the debug build writes to its file is the result the screen shows.
            assertEquals(listOf(done), finished)
        }

    @Test
    fun `the result carries the score, and the scan is remembered`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> listOf(gmail) }

            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            // Gmail is in the bundled replacement set.
            assertEquals(6, done.footprint.score)
            assertEquals(
                History(
                    previous = null,
                    first = null,
                    done = emptyList(),
                    changes = listOf(ScoreChange(takenAt = 100, score = 6, difference = null)),
                ),
                done.history,
            )
            assertEquals(listOf(ScanSummary(takenAt = 100, score = 6, appCount = 1)), store.scans)
        }

    @Test
    fun `a second scan without the app marks it done and shows the scan before`() =
        runTest(dispatcher) {
            var installed = listOf(gmail)
            val vm = viewModel { _, _, _ -> installed }
            vm.scan()
            advanceUntilIdle()

            installed = emptyList()
            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            assertEquals(0, done.footprint.score)
            assertEquals(6, done.history?.previous?.score)
            assertEquals(
                listOf("com.google.android.gm"),
                done.history?.done?.map { it.packageName },
            )
        }

    @Test
    fun `when progress cannot be saved the findings are still shown, without a history`() =
        runTest(dispatcher) {
            store.failing = true
            val vm = viewModel { _, _, _ -> listOf(gmail) }

            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            assertEquals(6, done.footprint.score)
            assertEquals(null, done.history)
        }

    @Test
    fun `reports progress while it runs`() =
        runTest(dispatcher) {
            val seen = mutableListOf<ScanState>()
            lateinit var vm: ScanViewModel
            val notes = gmail.copy(packageName = "org.example.notes", signers = emptyList())
            vm = viewModel { _, _, onProgress ->
                onProgress(1, 3, gmail)
                seen += vm.state.value
                onProgress(2, 3, notes)
                seen += vm.state.value
                // An app that could not be read counts as checked, not as Google's.
                onProgress(3, 3, null)
                seen += vm.state.value
                listOf(gmail, notes)
            }

            vm.scan()
            advanceUntilIdle()

            assertEquals(
                listOf(
                    ScanState.Running(1, 3, toDo = 1),
                    ScanState.Running(2, 3, toDo = 1),
                    ScanState.Running(3, 3, toDo = 1),
                ),
                seen,
            )
        }

    @Test
    fun `the count while scanning ends on the number of Google apps to deal with`() =
        runTest(dispatcher) {
            val chrome = gmail.copy(packageName = "com.android.chrome", label = "Chrome")
            // No icon in the app drawer: a background part, not one to deal with.
            val part =
                gmail.copy(packageName = "com.google.android.feedback", hasLauncherIcon = false)
            val installed = listOf(gmail, chrome, part)
            marks.saved += "com.android.chrome"
            lateinit var vm: ScanViewModel
            var last: ScanState? = null
            vm = viewModel { _, _, onProgress ->
                installed.forEachIndexed { i, app -> onProgress(i + 1, installed.size, app) }
                last = vm.state.value
                installed
            }
            advanceUntilIdle()

            vm.scan()
            advanceUntilIdle()

            // Gmail only: Chrome is marked as one this phone will not let the user disable.
            assertEquals(ScanState.Running(3, 3, toDo = 1), last)
        }

    @Test
    fun `an app finishing late on another thread still counts, without setting the bar back`() =
        runTest(dispatcher) {
            lateinit var vm: ScanViewModel
            var seen: ScanState? = null
            vm = viewModel { _, _, onProgress ->
                onProgress(
                    2,
                    2,
                    gmail.copy(packageName = "org.example.notes", signers = emptyList()),
                )
                onProgress(1, 2, gmail)
                seen = vm.state.value
                listOf(gmail)
            }

            vm.scan()
            advanceUntilIdle()

            assertEquals(ScanState.Running(2, 2, toDo = 1), seen)
        }

    @Test
    fun `a failing scan ends in Failed with the reason, and can be retried`() =
        runTest(dispatcher) {
            var fail = true
            val vm = viewModel { _, _, _ ->
                if (fail) throw SecurityException("refused by PackageManager")
                listOf(gmail)
            }

            vm.scan()
            advanceUntilIdle()
            assertEquals(ScanState.Failed("refused by PackageManager"), vm.state.value)

            fail = false
            vm.scan()
            advanceUntilIdle()
            assertTrue(vm.state.value is ScanState.Done)
        }

    @Test
    fun `the account step starts as the phone remembers it`() =
        runTest(dispatcher) {
            reviews.saved = 90
            val vm = viewModel { _, _, _ -> emptyList() }
            advanceUntilIdle()

            assertEquals(90L, vm.accountsReviewedAt.value)
        }

    @Test
    fun `ticking the account step saves the moment, and unticking clears it`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> emptyList() }
            advanceUntilIdle()
            assertEquals(null, vm.accountsReviewedAt.value)

            vm.setAccountsReviewed(true)
            advanceUntilIdle()
            assertEquals(250L, vm.accountsReviewedAt.value)
            assertEquals(250L, reviews.saved)

            vm.setAccountsReviewed(false)
            advanceUntilIdle()
            assertEquals(null, vm.accountsReviewedAt.value)
            assertEquals(null, reviews.saved)
        }

    @Test
    fun `a tick that could not be saved is not shown as ticked`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> emptyList() }
            advanceUntilIdle()
            reviews.failing = true

            vm.setAccountsReviewed(true)
            advanceUntilIdle()

            assertEquals(null, vm.accountsReviewedAt.value)
        }

    @Test
    fun `an account review that cannot be read is shown as open`() =
        runTest(dispatcher) {
            reviews.saved = 90
            reviews.failing = true
            val vm = viewModel { _, _, _ -> emptyList() }
            advanceUntilIdle()

            assertEquals(null, vm.accountsReviewedAt.value)
        }

    @Test
    fun `the account step adds nothing to the score`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            vm.scan()
            advanceUntilIdle()
            val before = (vm.state.value as ScanState.Done).footprint.score

            vm.setAccountsReviewed(true)
            vm.scan()
            advanceUntilIdle()

            assertEquals(before, (vm.state.value as ScanState.Done).footprint.score)
        }

    @Test
    fun `a second tap while running does not start a second scan`() =
        runTest(dispatcher) {
            var loads = 0
            val vm = viewModel { _, _, _ ->
                loads++
                listOf(gmail)
            }

            vm.scan()
            vm.scan()
            advanceUntilIdle()

            assertEquals(1, loads)
        }

    @Test
    fun `marking an app saves it, and clearing the mark removes it`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()

            vm.setCannotDisable("com.google.android.gm", true)
            advanceUntilIdle()
            assertEquals(setOf("com.google.android.gm"), vm.cannotDisable.value)
            assertEquals(setOf("com.google.android.gm"), marks.saved)

            vm.setCannotDisable("com.google.android.gm", false)
            advanceUntilIdle()
            assertEquals(emptySet<String>(), vm.cannotDisable.value)
            assertEquals(emptySet<String>(), marks.saved)
        }

    @Test
    fun `marks saved earlier are read back when the screen opens`() =
        runTest(dispatcher) {
            marks.saved += "com.google.android.gm"
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()

            assertEquals(setOf("com.google.android.gm"), vm.cannotDisable.value)
        }

    @Test
    fun `a mark that could not be saved is not shown`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()
            marks.failing = true

            vm.setCannotDisable("com.google.android.gm", true)
            advanceUntilIdle()

            assertEquals(emptySet<String>(), vm.cannotDisable.value)
        }

    @Test
    fun `marks that cannot be read leave every app on the list`() =
        runTest(dispatcher) {
            marks.failing = true
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()

            assertEquals(emptySet<String>(), vm.cannotDisable.value)
        }

    @Test
    fun `a must-have mark is kept apart from the cannot-disable mark, and read back`() =
        runTest(dispatcher) {
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()

            vm.setMustHave("com.example.bank", true)
            advanceUntilIdle()
            assertEquals(setOf("com.example.bank"), vm.mustHave.value)
            assertEquals(setOf("com.example.bank"), mustHaves.saved)
            assertEquals(emptySet<String>(), vm.cannotDisable.value)
            assertEquals(emptySet<String>(), marks.saved)

            val reopened = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()
            assertEquals(setOf("com.example.bank"), reopened.mustHave.value)

            reopened.setMustHave("com.example.bank", false)
            advanceUntilIdle()
            assertEquals(emptySet<String>(), reopened.mustHave.value)
            assertEquals(emptySet<String>(), mustHaves.saved)
        }

    @Test
    fun `a finished scan is saved, and the screen opens on it again`() =
        runTest(dispatcher) {
            val first = viewModel { _, _, _ -> listOf(gmail) }
            first.scan()
            advanceUntilIdle()
            val scanned = first.state.value as ScanState.Done
            assertEquals(250L, scanned.takenAt)
            assertEquals(false, scanned.restored)

            // Android stopped the app; the scan is not run again.
            val reopened = viewModel { _, _, _ -> error("not scanned again") }
            advanceUntilIdle()

            val restored = reopened.state.value as ScanState.Done
            assertEquals(true, restored.restored)
            assertEquals(250L, restored.takenAt)
            assertEquals(scanned.result, restored.result)
            assertEquals(scanned.footprint, restored.footprint)
            assertEquals(scanned.history, restored.history)
            // Opening again records no scan of its own.
            assertEquals(1, store.scans.size)
            assertEquals(listOf(scanned), finished)
        }

    @Test
    fun `a rescan is given what the last scan read, as it was saved`() =
        runTest(dispatcher) {
            val stamp = CodeStamp(3, 1_700_000_000_000, listOf("/data/app/gm/base.apk"), "1@1")
            val code = CodeEvidence(CodeStatus.READ, emptyList(), null)
            val given = mutableListOf<CodeEvidence?>()
            val vm = viewModel { _, earlier, _ ->
                given += earlier.evidenceFor(gmail.packageName, stamp)
                listOf(gmail.copy(code = code, codeStamp = stamp))
            }

            vm.scan()
            advanceUntilIdle()
            vm.scan()
            advanceUntilIdle()

            // Nothing saved before the first scan; the second gets the first's result back from
            // the saved text.
            assertEquals(listOf(null, code), given)
        }

    @Test
    fun `a saved scan that cannot be read costs a rescan nothing but time`() =
        runTest(dispatcher) {
            lastScan.saved = "{ not a scan"
            val vm = viewModel { _, earlier, _ ->
                assertEquals(CodeReuse.NONE, earlier)
                listOf(gmail)
            }
            advanceUntilIdle()
            vm.scan()
            advanceUntilIdle()

            assertEquals(6, (vm.state.value as ScanState.Done).footprint.score)
        }

    @Test
    fun `a saved scan that cannot be read opens on the start screen`() =
        runTest(dispatcher) {
            lastScan.saved = "{ not a scan"
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            advanceUntilIdle()

            assertEquals(ScanState.Idle, vm.state.value)
        }

    @Test
    fun `a scan that cannot be saved is still shown`() =
        runTest(dispatcher) {
            lastScan.failing = true
            val vm = viewModel { _, _, _ -> listOf(gmail) }
            vm.scan()
            advanceUntilIdle()

            assertEquals(6, (vm.state.value as ScanState.Done).footprint.score)
        }

    @Test
    fun `a scan started while the last one is read back is not replaced by it`() =
        runTest(dispatcher) {
            viewModel { _, _, _ -> listOf(gmail) }.apply { scan() }
            advanceUntilIdle()

            val vm = viewModel { _, _, _ -> emptyList() }
            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            assertEquals(false, done.restored)
            assertEquals(0, done.footprint.score)
        }
}
