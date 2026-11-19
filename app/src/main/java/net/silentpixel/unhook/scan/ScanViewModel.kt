package net.silentpixel.unhook.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.silentpixel.unhook.checklist.AccountReviewStore
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.checklist.FootprintScorer
import net.silentpixel.unhook.checklist.History
import net.silentpixel.unhook.checklist.PackageMarks
import net.silentpixel.unhook.checklist.ProgressTracker
import net.silentpixel.unhook.checklist.Replacements
import net.silentpixel.unhook.checklist.groups

sealed interface ScanState {
    /** Reading the last scan back when the screen opens: a moment, with nothing to tap. */
    data object Restoring : ScanState

    data object Idle : ScanState

    data class Running(
        val done: Int,
        val total: Int,
        /**
         * The Google apps to deal with among those checked so far: the checklist's own count,
         * worked out the way the results do, so it ends on the number the results show. Something
         * to see while the slow part runs; no score until the scan is done, since trackers still
         * count.
         */
        val toDo: Int = 0,
    ) : ScanState

    data class Done(
        val result: ScanResult,
        val footprint: Footprint,
        /**
         * What earlier scans add; null when progress could not be read or saved, which the screen
         * says rather than showing a first scan that is not one.
         */
        val history: History?,
        /** When the scan finished, in milliseconds since 1970. */
        val takenAt: Long = 0,
        /**
         * Read back from the last scan rather than run just now: the phone may have changed since,
         * which the screen says.
         */
        val restored: Boolean = false,
    ) : ScanState

    data class Failed(val reason: String) : ScanState
}

/**
 * Runs the scan off the main thread while the screen is open. A coroutine, not WorkManager: the
 * scan reads PackageManager with the user watching (PROGRESS.md, 2026-09-30). What it read is saved
 * when it finishes and read back when the screen opens again, so closing the app, or Android
 * stopping it in the background, does not cost the user the scan (PROGRESS.md, 2026-10-01).
 */
class ScanViewModel(
    private val source: PackageSource,
    private val loadCertificates: () -> GoogleCertificates,
    /** Whether this build carries tracker data (`assets/google-trackers.json`). */
    private val trackersBundled: Boolean,
    private val loadReplacements: () -> Replacements,
    private val progress: ProgressTracker,
    private val accountReviews: AccountReviewStore,
    private val cannotDisableStore: PackageMarks,
    private val mustHaveStore: PackageMarks,
    private val lastScan: LastScanStore,
    private val now: () -> Long = System::currentTimeMillis,
    /** Called off the main thread with each finished scan; the debug build writes it to a file. */
    private val onDone: (ScanState.Done) -> Unit = {},
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow<ScanState>(ScanState.Restoring)
    val state: StateFlow<ScanState> = _state.asStateFlow()

    private val _accountsReviewedAt = MutableStateFlow<Long?>(null)

    /** When the user ticked the account step; null while it is open. Not part of a scan. */
    val accountsReviewedAt: StateFlow<Long?> = _accountsReviewedAt.asStateFlow()

    private val _cannotDisable = MutableStateFlow<Set<String>>(emptySet())

    /**
     * The apps the user marked because this phone will not let them disable it. Not part of a scan:
     * the checklist groups the scan's apps by it.
     */
    val cannotDisable: StateFlow<Set<String>> = _cannotDisable.asStateFlow()

    private val _mustHave = MutableStateFlow<Set<String>>(emptySet())

    /**
     * The apps the user cannot do without, which the switch report leads with. Not part of a scan:
     * a mark outlives the next scan, and an app no longer in the report is simply not shown.
     */
    val mustHave: StateFlow<Set<String>> = _mustHave.asStateFlow()

    init {
        viewModelScope.launch {
            // Unreadable, or from a build that kept other fields, is shown as no scan yet: the
            // start screen offers a new one.
            val restored =
                try {
                    withContext(dispatcher) { restore() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            _state.compareAndSet(ScanState.Restoring, restored ?: ScanState.Idle)
        }
        // Unreadable is shown as no marks: every app then stays on the checklist, and the report
        // lists every app in its own section, which is safe.
        loadMarks(cannotDisableStore, _cannotDisable)
        loadMarks(mustHaveStore, _mustHave)
        viewModelScope.launch {
            // Unreadable is shown as open: the step then asks again rather than claiming a review.
            _accountsReviewedAt.value =
                try {
                    withContext(dispatcher) { accountReviews.reviewedAt() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
        }
    }

    /** Ticks the account step, or unticks it. The screen changes only once it is saved. */
    fun setAccountsReviewed(reviewed: Boolean) {
        val at = if (reviewed) now() else null
        viewModelScope.launch {
            try {
                withContext(dispatcher) { accountReviews.set(at) }
                _accountsReviewedAt.value = at
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Not saved, so not shown as ticked: the button is still there to try again.
            }
        }
    }

    /** Marks an app as one this phone will not let the user disable, or clears the mark. */
    fun setCannotDisable(packageName: String, cannotDisable: Boolean) =
        setMark(cannotDisableStore, _cannotDisable, packageName, cannotDisable)

    /** Marks an app as one the user cannot do without, or clears the mark. */
    fun setMustHave(packageName: String, mustHave: Boolean) =
        setMark(mustHaveStore, _mustHave, packageName, mustHave)

    private fun loadMarks(store: PackageMarks, into: MutableStateFlow<Set<String>>) {
        viewModelScope.launch {
            into.value =
                try {
                    withContext(dispatcher) { store.all() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    emptySet()
                }
        }
    }

    private fun setMark(
        store: PackageMarks,
        into: MutableStateFlow<Set<String>>,
        packageName: String,
        marked: Boolean,
    ) {
        viewModelScope.launch {
            try {
                withContext(dispatcher) { store.set(packageName, marked) }
                into.value = if (marked) into.value + packageName else into.value - packageName
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Not saved, so not shown: the box stays as it was, to try again.
            }
        }
    }

    private suspend fun restore(): ScanState.Done? {
        val saved = lastScan.load() ?: return null
        val result = Classifier(loadCertificates(), trackersBundled).classify(saved.apps)
        val footprint = FootprintScorer(loadReplacements()).score(result)
        val history =
            try {
                progress.read()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        return ScanState.Done(result, footprint, history, saved.takenAt, restored = true)
    }

    fun scan() {
        if (_state.value is ScanState.Running) return
        _state.value = ScanState.Running(0, 0)
        viewModelScope.launch {
            _state.value =
                try {
                    withContext(dispatcher) {
                        val classifier = Classifier(loadCertificates(), trackersBundled)
                        // What the last scan read of apps that have not changed since is taken
                        // over. Unreadable is no loss: every app is then read.
                        val earlier =
                            try {
                                CodeReuse(lastScan.load()?.apps.orEmpty())
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                CodeReuse.NONE
                            }
                        val scorer = FootprintScorer(loadReplacements())
                        // Apps finish on several threads at once, so the count is worked out under
                        // a lock, and a late call never sets the bar back. It changes only when a
                        // Google app comes in, so it is worked out then (and once at the end).
                        val finished = mutableListOf<InstalledApp>()
                        var calls = 0
                        var toDo = 0
                        val lock = Any()
                        val apps =
                            source.load(classifier::shouldReadCode, earlier) { done, total, app ->
                                synchronized(lock) {
                                    calls++
                                    if (app != null) finished += app
                                    val google = app != null && classifier.isGoogleApp(app)
                                    if (google || calls == total) {
                                        toDo =
                                            scorer
                                                .score(classifier.classify(finished))
                                                .groups(_cannotDisable.value)
                                                .toDo
                                                .size
                                    }
                                    val shown = _state.value
                                    val bar =
                                        if (shown is ScanState.Running) maxOf(shown.done, done)
                                        else done
                                    _state.value = ScanState.Running(bar, total, toDo)
                                }
                            }
                        val takenAt = now()
                        val result = classifier.classify(apps)
                        val footprint = scorer.score(result)
                        // The findings stand whether or not they could be saved: a full disk
                        // must not cost the user the scan.
                        val history =
                            try {
                                progress.record(result.appCount, footprint)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                null
                            }
                        // Like the history, a scan that could not be kept is still shown.
                        try {
                            lastScan.save(SavedScan(takenAt, apps))
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            // Nothing to show: the next time the app opens, it offers a new scan.
                        }
                        ScanState.Done(result, footprint, history, takenAt).also(onDone)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    ScanState.Failed(e.message ?: e.javaClass.simpleName)
                }
        }
    }
}
