package net.silentpixel.unhook.scan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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

    private fun viewModel(source: PackageSource) =
        ScanViewModel(source, ::loadCertificates, trackersBundled = true, dispatcher = dispatcher)

    @Test
    fun `starts idle and ends with the classified result`() =
        runTest(dispatcher) {
            val vm = viewModel { _, onProgress ->
                onProgress(1, 1)
                listOf(gmail)
            }
            assertEquals(ScanState.Idle, vm.state.value)

            vm.scan()
            advanceUntilIdle()

            val done = vm.state.value as ScanState.Done
            assertEquals(1, done.result.appCount)
            assertEquals("com.google.android.gm", done.result.googleApps.single().app.packageName)
        }

    @Test
    fun `reports progress while it runs`() =
        runTest(dispatcher) {
            val seen = mutableListOf<ScanState>()
            lateinit var vm: ScanViewModel
            vm = viewModel { _, onProgress ->
                onProgress(1, 2)
                seen += vm.state.value
                onProgress(2, 2)
                seen += vm.state.value
                listOf(gmail, gmail.copy(packageName = "org.example.notes", signers = emptyList()))
            }

            vm.scan()
            advanceUntilIdle()

            assertEquals(listOf(ScanState.Running(1, 2), ScanState.Running(2, 2)), seen)
        }

    @Test
    fun `a failing scan ends in Failed with the reason, and can be retried`() =
        runTest(dispatcher) {
            var fail = true
            val vm = viewModel { _, _ ->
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
    fun `a second tap while running does not start a second scan`() =
        runTest(dispatcher) {
            var loads = 0
            val vm = viewModel { _, _ ->
                loads++
                listOf(gmail)
            }

            vm.scan()
            vm.scan()
            advanceUntilIdle()

            assertEquals(1, loads)
        }
}
