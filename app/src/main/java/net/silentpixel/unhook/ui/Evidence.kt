package net.silentpixel.unhook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.GoogleUses
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.WithoutGoogle

/**
 * One finding: what it means, in a sentence, then what shows it (a permission, a manifest entry, a
 * class, a certificate) on lines of its own in a small fixed-width face. Each is shown whole, a
 * certificate's SHA-256 included, written as `apksigner` writes it, so a copied value can be
 * compared with it as it is. The identifiers are for the people who check them; kept apart, they no
 * longer break up the sentence, and a long class name wraps on its own line instead of in the
 * middle of the words.
 */
@Composable
internal fun Finding(sentence: String, proofs: List<String> = emptyList()) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(sentence, style = MaterialTheme.typography.bodyMedium)
        for (proof in proofs) {
            Text(
                proof,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

/** What shows that an app is Google's, and the plain facts about it. */
@Composable
internal fun GoogleAppEvidence(app: InstalledApp, certificate: GoogleCertificate) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Finding(
            certificate.mirror?.let {
                stringResource(R.string.evidence_google_certificate_mirror, it)
            } ?: stringResource(R.string.evidence_google_certificate),
            listOf(stringResource(R.string.proof_sha256, certificate.sha256)),
        )
        for (role in app.defaultRoles.sorted()) {
            Finding(stringResource(R.string.evidence_default_role, stringResource(roleText(role))))
        }
        AppFacts(app)
    }
}

/** Facts every app has: whether it came with the phone, and whether it asks for the internet. */
@Composable
internal fun AppFacts(app: InstalledApp) {
    if (app.isSystem) Finding(stringResource(R.string.fact_preinstalled))
    when (app.requestsInternet) {
        true -> Finding(stringResource(R.string.evidence_internet_requested))
        false -> Finding(stringResource(R.string.evidence_internet_not_requested))
        null -> Unit
    }
}

/**
 * What an app uses Google Play services for: the verdict as its heading, how it was reached, then
 * each use once with the marks that show it.
 */
@Composable
internal fun PlayServicesEvidence(finding: PlayServicesFinding) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(withoutGoogleText(finding.withoutGoogle)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            stringResource(R.string.play_services_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        finding.declaredVersion?.let {
            Finding(
                stringResource(R.string.evidence_play_services_meta),
                listOf(stringResource(R.string.proof_version, it)),
            )
        }
        finding.className?.let {
            Finding(
                stringResource(R.string.evidence_play_services_code),
                listOf(stringResource(R.string.mark_class, it)),
            )
        }
        for ((use, marks) in GoogleUses.byUse(finding.uses)) {
            Finding(
                stringResource(useText(use)),
                marks.map { stringResource(markText(it.kind), it.name) },
            )
        }
        for (className in finding.unknownParts) {
            val text =
                if (GoogleUses.isRenamed(className)) R.string.evidence_renamed_code
                else R.string.evidence_unknown_part
            Finding(stringResource(text), listOf(stringResource(R.string.mark_class, className)))
        }
    }
}

/**
 * The Google trackers in an app's code, each with the class that matched, and the notice the
 * tracker list's licence asks for wherever results made with it are shown.
 */
@Composable
internal fun TrackerEvidence(trackers: List<TrackerMatch>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (match in trackers) {
            Finding(
                stringResource(R.string.evidence_tracker, match.tracker.name),
                listOf(stringResource(R.string.mark_class, match.className)),
            )
        }
        TrackerAttribution()
    }
}

/** The Exodus data is under the Open Database License, which asks for this notice. */
@Composable
internal fun TrackerAttribution() {
    Text(
        stringResource(R.string.trackers_attribution),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Why an app under a Google core app's name, or delivering push messages, is a replacement. */
@Composable
internal fun ReplacementEvidence(app: InstalledApp) {
    val signer = app.signers.firstOrNull()
    val pushService = app.declaredPushService
    if (pushService != null && app.packageName !in Classifier.GOOGLE_CORE_PACKAGES) {
        Finding(
            stringResource(R.string.evidence_replacement_own_name),
            listOf(stringResource(R.string.mark_permission, pushService)),
        )
    } else {
        Finding(
            stringResource(R.string.evidence_replacement),
            listOf(
                signer?.subject.orEmpty(),
                stringResource(R.string.proof_sha256, signer?.sha256.orEmpty()),
            ),
        )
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
        GoogleUse.AI_CORE -> R.string.use_ai_core
        GoogleUse.SPEECH_SERVICES -> R.string.use_speech_services
        GoogleUse.FIREBASE_MODEL -> R.string.use_firebase_model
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
        GoogleUse.ML_KIT_DOWNLOADS -> R.string.use_ml_kit_downloads
    }

private fun markText(kind: EvidenceKind): Int =
    when (kind) {
        EvidenceKind.PERMISSION -> R.string.mark_permission
        EvidenceKind.META_DATA -> R.string.mark_meta_data
        EvidenceKind.CLASS -> R.string.mark_class
    }
