package net.silentpixel.unhook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import net.silentpixel.unhook.scan.AndroidPackageSource
import net.silentpixel.unhook.scan.GoogleCertificates
import net.silentpixel.unhook.scan.ScanViewModel
import net.silentpixel.unhook.ui.ScanScreen
import net.silentpixel.unhook.ui.theme.UnhookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = viewModelFactory {
            initializer {
                ScanViewModel(
                    source = AndroidPackageSource(applicationContext.packageManager),
                    loadCertificates = {
                        GoogleCertificates.parse(
                            assets.open(GoogleCertificates.ASSET).bufferedReader().use {
                                it.readText()
                            }
                        )
                    },
                )
            }
        }
        setContent {
            UnhookTheme {
                val scanViewModel: ScanViewModel = viewModel(factory = factory)
                val state by scanViewModel.state.collectAsStateWithLifecycle()
                ScanScreen(state, onScan = scanViewModel::scan)
            }
        }
    }
}
