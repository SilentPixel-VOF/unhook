package net.silentpixel.unhook

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import net.silentpixel.unhook.checklist.ProgressTracker
import net.silentpixel.unhook.checklist.Replacements
import net.silentpixel.unhook.data.FileLastScanStore
import net.silentpixel.unhook.data.PreferencesAccountReviewStore
import net.silentpixel.unhook.data.PreferencesPackageMarks
import net.silentpixel.unhook.data.RoomProgressStore
import net.silentpixel.unhook.data.UnhookDatabase
import net.silentpixel.unhook.scan.AndroidDefaultApps
import net.silentpixel.unhook.scan.AndroidPackageSource
import net.silentpixel.unhook.scan.CodeInspector
import net.silentpixel.unhook.scan.GoogleCertificates
import net.silentpixel.unhook.scan.GoogleTrackers
import net.silentpixel.unhook.scan.OsDevices
import net.silentpixel.unhook.scan.ScanViewModel
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.SignatureMatcher
import net.silentpixel.unhook.scan.ThisPhone
import net.silentpixel.unhook.ui.ScanScreen
import net.silentpixel.unhook.ui.theme.UnhookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The tracker data can be missing from a build (it waits on Exodus' list); the scan then
        // still reads code for Play services, and says trackers were not checked.
        val trackersBundled = assets.list("").orEmpty().contains(GoogleTrackers.ASSET)
        val factory = viewModelFactory {
            initializer {
                ScanViewModel(
                    source =
                        AndroidPackageSource(
                            applicationContext.packageManager,
                            packageName,
                            AndroidDefaultApps(applicationContext),
                        ) {
                            val trackers =
                                if (trackersBundled) {
                                    GoogleTrackers.parse(asset(GoogleTrackers.ASSET)).trackers
                                } else {
                                    emptyList()
                                }
                            CodeInspector(SignatureMatcher(trackers))
                        },
                    loadCertificates = {
                        GoogleCertificates.parse(asset(GoogleCertificates.ASSET))
                    },
                    trackersBundled = trackersBundled,
                    loadReplacements = { Replacements.parse(asset(Replacements.ASSET)) },
                    progress =
                        ProgressTracker(
                            RoomProgressStore(UnhookDatabase.get(applicationContext).progress())
                        ),
                    accountReviews = PreferencesAccountReviewStore(applicationContext),
                    cannotDisableStore =
                        PreferencesPackageMarks(
                            applicationContext,
                            PreferencesPackageMarks.CANNOT_DISABLE,
                        ),
                    mustHaveStore =
                        PreferencesPackageMarks(
                            applicationContext,
                            PreferencesPackageMarks.MUST_HAVE,
                        ),
                    lastScan = FileLastScanStore(applicationContext),
                    onDone = { ScanDump.write(applicationContext, it) },
                )
            }
        }
        val setups = Setups.parse(asset(Setups.ASSET))
        // The phone's maker, model and codename need no permission.
        val phone =
            ThisPhone.of(
                Build.MANUFACTURER,
                Build.MODEL,
                Build.DEVICE,
                OsDevices.parse(asset(OsDevices.ASSET)),
            )
        setContent {
            UnhookTheme {
                val scanViewModel: ScanViewModel = viewModel(factory = factory)
                val state by scanViewModel.state.collectAsStateWithLifecycle()
                val accountsReviewedAt by
                    scanViewModel.accountsReviewedAt.collectAsStateWithLifecycle()
                val cannotDisable by scanViewModel.cannotDisable.collectAsStateWithLifecycle()
                val mustHave by scanViewModel.mustHave.collectAsStateWithLifecycle()
                ScanScreen(
                    state,
                    accountsReviewedAt,
                    onScan = scanViewModel::scan,
                    onAccountsReviewed = scanViewModel::setAccountsReviewed,
                    cannotDisable = cannotDisable,
                    onCannotDisable = scanViewModel::setCannotDisable,
                    mustHave = mustHave,
                    onMustHave = scanViewModel::setMustHave,
                    setups = setups,
                    phone = phone,
                )
            }
        }
    }

    private fun asset(name: String): String =
        assets.open(name).bufferedReader().use { it.readText() }
}
