package net.silentpixel.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.Device
import net.silentpixel.unhook.checklist.SwitchExport
import net.silentpixel.unhook.checklist.exportText
import net.silentpixel.unhook.scan.ScanState

/** What the export last did, said in words under its buttons. */
private enum class ExportOutcome {
    SHARE_FAILED,
    SAVED,
    SAVE_FAILED,
}

/**
 * The scan as text, out of the app by one of two doors, neither of which needs a permission:
 * Android's share sheet, or a file the user places with the system's file picker. Unhook sends it
 * nowhere itself and cannot use the internet (CLAUDE.md, "Hard constraints"); the note says that
 * the text lists the apps on the phone and that another app may send it on.
 */
@Composable
internal fun ExportSection(
    state: ScanState.Done,
    accountsReviewedAt: Long?,
    /** The switch report, written under its own heading; null leaves it out. */
    switchOs: SwitchExport? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var outcome by rememberSaveable { mutableStateOf<ExportOutcome?>(null) }

    // Built when a button is tapped, so it carries that moment and the account step as it is then.
    fun text() =
        exportText(
            state.result,
            state.footprint,
            state.history,
            accountsReviewedAt,
            exportedAt = System.currentTimeMillis(),
            date = ::dateAndTime,
            device = device(context),
            switchOs = switchOs,
        )

    val save =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) {
            uri ->
            // Null when the user backed out of the file picker: nothing happened, nothing to say.
            if (uri != null) {
                scope.launch {
                    outcome =
                        if (write(context, uri, text())) ExportOutcome.SAVED
                        else ExportOutcome.SAVE_FAILED
                }
            }
        }

    val shareTitle = stringResource(R.string.export_share_title)
    SectionHeader(
        stringResource(R.string.section_export),
        intro = stringResource(R.string.export_note),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                outcome =
                    if (share(context, shareTitle, text())) null else ExportOutcome.SHARE_FAILED
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.export_share))
        }
        OutlinedButton(
            onClick = {
                outcome = null
                save.launch("unhook-scan-${LocalDate.now()}.txt")
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.export_save))
        }
        outcome?.let {
            Text(
                stringResource(
                    when (it) {
                        ExportOutcome.SHARE_FAILED -> R.string.export_share_failed
                        ExportOutcome.SAVED -> R.string.export_saved
                        ExportOutcome.SAVE_FAILED -> R.string.export_save_failed
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * Hands the text to Android's share sheet, where the user picks the app. False when nothing on the
 * phone takes text, or when Android refuses the hand-over (a text too large to pass between apps
 * fails with a RuntimeException), which the section then says.
 */
private fun share(context: Context, title: String, text: String): Boolean =
    try {
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, title)
                .putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(send, title))
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: RuntimeException) {
        false
    }

/** Writes the text to the file the user just created in the file picker. */
private suspend fun write(context: Context, uri: Uri, text: String): Boolean =
    withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openOutputStream(uri, "wt")
            if (stream == null) {
                false
            } else {
                stream.use { it.write(text.toByteArray()) }
                true
            }
        } catch (e: java.io.IOException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }

/** This build and this phone, for the export's first lines. */
private fun device(context: Context): Device {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return Device(
        appVersion = info.versionName.orEmpty(),
        appVersionCode = PackageInfoCompat.getLongVersionCode(info),
        manufacturer = Build.MANUFACTURER,
        model = Build.MODEL,
        androidVersion = Build.VERSION.RELEASE,
        sdk = Build.VERSION.SDK_INT,
    )
}
