package net.silentpixel.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.Card
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.Effort
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.Replacement
import net.silentpixel.unhook.checklist.WayOut
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.ui.theme.UnhookTheme

/**
 * The card of one checklist item: what to switch to, how the Google app leaves the phone
 * afterwards, and the evidence it is Google's. The button opens the app's page in Settings, where
 * the user disables or uninstalls it; Unhook never does (CLAUDE.md, "Hard constraints").
 */
@Composable
internal fun CardScreen(card: Card, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val app = card.item.app
    var settingsFailed by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.card_back)) }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                app.label,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                app.packageName,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
            )
            Text(
                stringResource(
                    R.string.points_because,
                    pluralStringResource(R.plurals.points, card.item.points, card.item.points),
                    reasonText(card.item),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        card.item.replacement?.let {
            SectionHeading(stringResource(R.string.card_section_swap))
            Text(
                stringResource(
                    R.string.card_swap,
                    swapNames(it),
                    stringResource(effortText(it.effort)),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        when (card.wayOut) {
            null -> {
                SectionHeading(stringResource(R.string.card_section_no_advice))
                Text(
                    stringResource(R.string.card_no_advice),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                SectionHeading(stringResource(R.string.card_section_after))
                Text(
                    stringResource(
                        if (card.wayOut == WayOut.DISABLE) R.string.card_disable
                        else R.string.card_uninstall,
                        app.label,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    stringResource(R.string.card_rescan),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Button(onClick = { settingsFailed = !openAppSettings(context, app.packageName) }) {
            Text(stringResource(R.string.card_open_settings, app.label))
        }
        if (settingsFailed) {
            Text(
                stringResource(R.string.card_settings_failed, app.label),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        SectionHeading(stringResource(R.string.card_section_evidence))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (app.isSystem) Evidence(stringResource(R.string.fact_preinstalled))
            Evidence(
                stringResource(
                    R.string.evidence_google_certificate,
                    shortDigest(card.certificate.sha256),
                )
            )
            for (role in app.defaultRoles.sorted()) {
                Evidence(
                    stringResource(R.string.evidence_default_role, stringResource(roleText(role)))
                )
            }
        }
    }
}

/**
 * Opens Android's own page for the app. It needs no permission, and it is the user who acts there.
 * False when no Settings app answers, which the card then says.
 */
private fun openAppSettings(context: Context, packageName: String): Boolean =
    try {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null),
            )
        )
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

private fun previewCard(replacement: Replacement?, wayOut: WayOut?): Card {
    val app =
        InstalledApp(
            packageName = "com.android.chrome",
            label = "Chrome",
            isSystem = true,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = emptyList(),
            playServicesVersion = null,
        )
    return Card(
        ChecklistItem(app, 6, Reason.LISTED_GOOGLE_APP, replacement = replacement),
        GoogleCertificate("f0fd6c5b410f25cb".padEnd(64, '0'), "", emptyList()),
        wayOut,
    )
}

@Preview(showBackground = true)
@Composable
private fun CardPreview() {
    val swap =
        Replacement("com.android.chrome", listOf("Firefox", "Brave"), Effort.FIVE_MINUTES, "")
    UnhookTheme { CardScreen(previewCard(swap, WayOut.DISABLE), onBack = {}) }
}

@Preview(showBackground = true)
@Composable
private fun CardWithoutAdvicePreview() {
    UnhookTheme { CardScreen(previewCard(null, null), onBack = {}) }
}
