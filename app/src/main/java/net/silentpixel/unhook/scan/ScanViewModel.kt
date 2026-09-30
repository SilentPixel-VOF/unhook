package net.silentpixel.unhook.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ScanState {
    data object Idle : ScanState

    data class Running(val done: Int, val total: Int) : ScanState

    data class Done(val result: ScanResult) : ScanState

    data class Failed(val reason: String) : ScanState
}

/**
 * Runs the scan off the main thread while the screen is open. A coroutine, not WorkManager: the
 * scan reads PackageManager for a few seconds with the user watching, and nothing needs to survive
 * the app closing (PROGRESS.md, 2026-09-30).
 */
class ScanViewModel(
    private val source: PackageSource,
    private val loadCertificates: () -> GoogleCertificates,
    /** Whether this build carries tracker data (`assets/google-trackers.json`). */
    private val trackersBundled: Boolean,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow<ScanState>(ScanState.Idle)
    val state: StateFlow<ScanState> = _state.asStateFlow()

    fun scan() {
        if (_state.value is ScanState.Running) return
        _state.value = ScanState.Running(0, 0)
        viewModelScope.launch {
            _state.value =
                try {
                    val result =
                        withContext(dispatcher) {
                            val classifier = Classifier(loadCertificates(), trackersBundled)
                            val apps =
                                source.load(readCode = classifier::shouldReadCode) { done, total ->
                                    _state.value = ScanState.Running(done, total)
                                }
                            classifier.classify(apps)
                        }
                    ScanState.Done(result)
                } catch (e: Exception) {
                    ScanState.Failed(e.message ?: e.javaClass.simpleName)
                }
        }
    }
}
