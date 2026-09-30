package net.silentpixel.unhook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.cardFor
import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.ScanState
import net.silentpixel.unhook.scan.Signer
import net.silentpixel.unhook.scan.TrackerFinding
import net.silentpixel.unhook.ui.theme.UnhookTheme

@Composable
fun ScanScreen(
    state: ScanState,
    accountsReviewedAt: Long?,
    onScan: () -> Unit,
    onAccountsReviewed: (Boolean) -> Unit,
) {
    // The second screen, without a navigation library (PROGRESS.md, 2026-09-30): the package whose
    // card is open is saved state, and Back closes it. The list's position is held here, above both
    // screens, so closing a card returns to the row it was opened from.
    var openCard by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (state) {
            is ScanState.Done -> {
                val card = openCard?.let {
                    remember(it, state) { cardFor(it, state.result, state.footprint) }
                }
                if (card != null) {
                    BackHandler { openCard = null }
                    CardScreen(
                        card,
                        onBack = { openCard = null },
                        Modifier.padding(innerPadding).fillMaxSize(),
                    )
                } else {
                    Results(
                        state,
                        accountsReviewedAt,
                        onScan,
                        onAccountsReviewed,
                        onOpenCard = { openCard = it },
                        listState,
                        Modifier.padding(innerPadding).fillMaxSize(),
                    )
                }
            }
            else ->
                Column(
                    modifier = Modifier.padding(innerPadding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Title()
                    when (state) {
                        ScanState.Idle -> {
                            Text(
                                stringResource(R.string.scan_intro),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Button(onClick = onScan) { Text(stringResource(R.string.scan_start)) }
                        }
                        is ScanState.Running -> Progress(state)
                        is ScanState.Failed -> {
                            Text(
                                stringResource(R.string.scan_failed, state.reason),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Button(onClick = onScan) { Text(stringResource(R.string.scan_retry)) }
                        }
                        is ScanState.Done -> Unit
                    }
                }
        }
    }
}

@Composable
private fun Title() {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun Progress(state: ScanState.Running) {
    if (state.total == 0) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Text(stringResource(R.string.scan_listing), style = MaterialTheme.typography.bodyLarge)
    } else {
        LinearProgressIndicator(
            progress = { state.done.toFloat() / state.total },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            pluralStringResource(R.plurals.scan_progress, state.total, state.done, state.total),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun Results(
    state: ScanState.Done,
    accountsReviewedAt: Long?,
    onScan: () -> Unit,
    onAccountsReviewed: (Boolean) -> Unit,
    onOpenCard: (String) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val result = state.result
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Title() }
        item {
            Text(
                pluralStringResource(R.plurals.scan_checked, result.appCount, result.appCount),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        item { OutlinedButton(onClick = onScan) { Text(stringResource(R.string.scan_again)) } }

        footprint(
            state.footprint,
            state.history,
            accountsReviewedAt,
            onOpenCard,
            onAccountsReviewed,
            export = { ExportSection(state, accountsReviewedAt) },
        )

        section(
            title = R.string.section_google_apps,
            count = result.googleApps.size,
            findings = result.googleApps,
            key = { "g:" + it.app.packageName },
        ) {
            GoogleAppRow(it)
        }

        section(
            title = R.string.section_play_services,
            count = result.playServicesApps.size,
            findings = result.playServicesApps,
            key = { "p:" + it.app.packageName },
            intro = { PlayServicesIntro(result.playServicesApps) },
        ) {
            PlayServicesRow(it)
        }

        if (result.trackersChecked) {
            section(
                title = R.string.section_trackers,
                count = result.trackerApps.size,
                findings = result.trackerApps,
                key = { "t:" + it.app.packageName },
            ) {
                TrackerRow(it)
            }
            // The Exodus data is under the Open Database License, which asks for this notice
            // wherever results made with it are shown.
            item {
                Text(
                    stringResource(R.string.trackers_attribution),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else {
            item { SectionHeading(stringResource(R.string.section_trackers)) }
            item {
                Text(
                    stringResource(R.string.trackers_no_data),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (result.googleReplacements.isNotEmpty()) {
            section(
                title = R.string.section_replacements,
                count = result.googleReplacements.size,
                findings = result.googleReplacements,
                key = { "r:" + it.packageName },
            ) {
                ReplacementRow(it)
            }
        }

        item { HorizontalDivider() }
        if (result.leftOutOfAppList.isNotEmpty()) {
            item {
                Text(
                    pluralStringResource(
                        R.plurals.left_out_note,
                        result.leftOutOfAppList.size,
                        result.leftOutOfAppList.size,
                        result.leftOutOfAppList.joinToString { it.label },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (result.codeNotInApk > 0) {
            item {
                Text(
                    pluralStringResource(
                        R.plurals.code_not_in_apk_note,
                        result.codeNotInApk,
                        result.codeNotInApk,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (result.codeUnreadable > 0) {
            item {
                Text(
                    pluralStringResource(
                        R.plurals.code_unreadable_note,
                        result.codeUnreadable,
                        result.codeUnreadable,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (result.androidModules.isNotEmpty()) {
            item {
                Text(
                    pluralStringResource(
                        R.plurals.android_modules_note,
                        result.androidModules.size,
                        result.androidModules.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private fun <T> LazyListScope.section(
    title: Int,
    count: Int,
    findings: List<T>,
    key: (T) -> String,
    /** Shown above the rows, when there are any. */
    intro: (@Composable () -> Unit)? = null,
    row: @Composable (T) -> Unit,
) {
    item {
        SectionHeading(stringResource(R.string.section_with_count, stringResource(title), count))
    }
    if (findings.isEmpty()) {
        item {
            Text(stringResource(R.string.none_found), style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        if (intro != null) item { intro() }
        items(findings, key = key) { row(it) }
    }
}

@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 16.dp).semantics { heading() },
    )
}

@Composable
internal fun AppHeader(app: InstalledApp) {
    Text(app.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Text(
        app.packageName,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
    )
    val facts = buildList {
        if (app.isSystem) add(stringResource(R.string.fact_preinstalled))
        if (!app.isEnabled) add(stringResource(R.string.fact_disabled))
    }
    if (facts.isNotEmpty()) {
        Text(facts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun Evidence(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun GoogleAppRow(finding: GoogleAppFinding) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AppHeader(finding.app)
        Evidence(
            stringResource(
                R.string.evidence_google_certificate,
                shortDigest(finding.certificate.sha256),
            )
        )
        for (role in finding.app.defaultRoles.sorted()) {
            Evidence(stringResource(R.string.evidence_default_role, stringResource(roleText(role))))
        }
    }
}

@Composable
private fun TrackerRow(finding: TrackerFinding) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AppHeader(finding.app)
        for (match in finding.trackers) {
            Evidence(stringResource(R.string.evidence_tracker, match.tracker.name, match.className))
        }
    }
}

@Composable
private fun ReplacementRow(app: InstalledApp) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AppHeader(app)
        val signer = app.signers.firstOrNull()
        val pushService = app.declaredPushService
        Evidence(
            if (pushService != null && app.packageName !in Classifier.GOOGLE_CORE_PACKAGES) {
                stringResource(R.string.evidence_replacement_own_name, pushService)
            } else {
                stringResource(
                    R.string.evidence_replacement,
                    signer?.subject.orEmpty(),
                    shortDigest(signer?.sha256.orEmpty()),
                )
            }
        )
    }
}

/** The first 16 hex digits, grouped by four: enough to compare with `apksigner` output. */
internal fun shortDigest(sha256: String): String =
    sha256.take(16).chunked(4).joinToString(" ") + "…"

@Preview(showBackground = true)
@Composable
private fun IdlePreview() {
    UnhookTheme {
        ScanScreen(ScanState.Idle, accountsReviewedAt = null, onScan = {}, onAccountsReviewed = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsPreview() {
    val gmail =
        InstalledApp(
            packageName = "com.google.android.gm",
            label = "Gmail",
            isSystem = true,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = listOf(Signer("f0fd6c5b410f25cb".padEnd(64, '0'), "CN=Android")),
            playServicesVersion = null,
        )
    val finding =
        GoogleAppFinding(gmail, GoogleCertificate(gmail.signers[0].sha256, "", emptyList()))
    val result =
        ScanResult(
            appCount = 304,
            googleApps = listOf(finding),
            playServicesApps = emptyList(),
            trackerApps = emptyList(),
            androidModules = listOf(gmail),
            googleReplacements = emptyList(),
            codeNotInApk = 3,
            codeUnreadable = 0,
            trackersChecked = false,
        )
    val footprint =
        Footprint(
            score = 3,
            swaps = listOf(ChecklistItem(gmail, 3, Reason.OTHER_GOOGLE_APP)),
            otherApps = emptyList(),
        )
    UnhookTheme {
        ScanScreen(
            ScanState.Done(result, footprint, history = null),
            accountsReviewedAt = null,
            onScan = {},
            onAccountsReviewed = {},
        )
    }
}
