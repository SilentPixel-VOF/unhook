package net.silentpixel.unhook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.GoogleUses
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.WithoutGoogle

/**
 * What the section says before its rows: that every verdict is read from what an app contains, not
 * from running it, and how many apps got each. A verdict nobody got is left out.
 */
@Composable
internal fun PlayServicesIntro(findings: List<PlayServicesFinding>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            stringResource(R.string.play_services_intro),
            style = MaterialTheme.typography.bodyMedium,
        )
        val counts = findings.groupingBy { it.withoutGoogle }.eachCount()
        for (verdict in WithoutGoogle.entries) {
            val count = counts[verdict] ?: continue
            Text(
                stringResource(
                    R.string.without_google_count,
                    stringResource(withoutGoogleText(verdict)),
                    count,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * One app that uses Play services: the verdict in words, then what it rests on. Each use is said
 * once, with the permission, manifest entry or class that shows it.
 */
@Composable
internal fun PlayServicesRow(finding: PlayServicesFinding) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AppHeader(finding.app)
        Text(
            stringResource(withoutGoogleText(finding.withoutGoogle)),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
        finding.declaredVersion?.let {
            Evidence(stringResource(R.string.evidence_play_services_meta, it))
        }
        finding.className?.let {
            Evidence(stringResource(R.string.evidence_play_services_code, it))
        }
        for ((use, marks) in GoogleUses.byUse(finding.uses)) {
            val named = marks.map { stringResource(markText(it.kind), it.name) }
            Evidence(
                stringResource(
                    R.string.evidence_use,
                    stringResource(useText(use)),
                    named.joinToString(", "),
                )
            )
        }
        for (className in finding.unknownParts) {
            val text =
                if (GoogleUses.isRenamed(className)) R.string.evidence_renamed_code
                else R.string.evidence_unknown_part
            Evidence(stringResource(text, className))
        }
    }
}

internal fun withoutGoogleText(verdict: WithoutGoogle): Int =
    when (verdict) {
        WithoutGoogle.MAY_NOT_WORK -> R.string.without_google_may_not_work
        WithoutGoogle.PARTS_MAY_NOT_WORK -> R.string.without_google_parts
        WithoutGoogle.NO_SIGN -> R.string.without_google_no_sign
        WithoutGoogle.CANNOT_TELL -> R.string.without_google_cannot_tell
    }

private fun useText(use: GoogleUse): Int =
    when (use) {
        GoogleUse.LICENCE_CHECK -> R.string.use_licence_check
        GoogleUse.INTEGRITY -> R.string.use_integrity
        GoogleUse.PUSH -> R.string.use_push
        GoogleUse.MAPS -> R.string.use_maps
        GoogleUse.SIGN_IN -> R.string.use_sign_in
        GoogleUse.FIDO -> R.string.use_fido
        GoogleUse.LOCATION -> R.string.use_location
        GoogleUse.PURCHASES -> R.string.use_purchases
        GoogleUse.PAY -> R.string.use_pay
        GoogleUse.CAST -> R.string.use_cast
        GoogleUse.GAMES -> R.string.use_games
        GoogleUse.PHOTOS_BACKUP -> R.string.use_photos_backup
        GoogleUse.BARCODES -> R.string.use_barcodes
        GoogleUse.VISION -> R.string.use_vision
        GoogleUse.ML_KIT -> R.string.use_ml_kit
        GoogleUse.NETWORK -> R.string.use_network
        GoogleUse.ADS -> R.string.use_ads
        GoogleUse.MEASUREMENT -> R.string.use_measurement
        GoogleUse.APP_SET_ID -> R.string.use_app_set_id
        GoogleUse.BARCODES_BUNDLED -> R.string.use_barcodes_bundled
        GoogleUse.NETWORK_OWN -> R.string.use_network_own
        GoogleUse.ML_KIT_BUNDLED -> R.string.use_ml_kit_bundled
    }

private fun markText(kind: EvidenceKind): Int =
    when (kind) {
        EvidenceKind.PERMISSION -> R.string.mark_permission
        EvidenceKind.META_DATA -> R.string.mark_meta_data
        EvidenceKind.CLASS -> R.string.mark_class
    }
