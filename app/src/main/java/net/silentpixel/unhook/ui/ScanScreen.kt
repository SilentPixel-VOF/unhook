package net.silentpixel.unhook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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

/**
 * A finished scan in three tabs: what to do (the score and the checklist), what it rests on (the
 * evidence, section by section), and how it went (the score over time, and the export). One list of
 * everything was about 105 screens long on a phone with 540 apps.
 */
private enum class ResultsTab(val label: Int) {
    CHECKLIST(R.string.tab_checklist),
    EVIDENCE(R.string.tab_evidence),
    PROGRESS(R.string.tab_progress),
}

/** The sections that open and close, each one bit of saved state. All start closed. */
internal enum class Fold {
    OTHER_APPS,
    GOOGLE_APPS,
    PLAY_SERVICES,
    TRACKERS,
    REPLACEMENTS;

    val bit: Int
        get() = 1 shl ordinal
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    state: ScanState,
    accountsReviewedAt: Long?,
    onScan: () -> Unit,
    onAccountsReviewed: (Boolean) -> Unit,
) {
    // The second screen, without a navigation library (PROGRESS.md, 2026-09-30): the package whose
    // card is open is saved state, and Back closes it. The tab, the open sections and each tab's
    // list position are held here, above both screens, so closing a card returns to the row it
    // was opened from.
    var openCard by rememberSaveable { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(ResultsTab.CHECKLIST) }
    var unfolded by rememberSaveable { mutableIntStateOf(0) }
    val checklistList = rememberLazyListState()
    val evidenceList = rememberLazyListState()
    val progressList = rememberLazyListState()

    val card =
        if (state is ScanState.Done) {
            openCard?.let { remember(it, state) { cardFor(it, state.result, state.footprint) } }
        } else {
            null
        }
    if (card != null) {
        BackHandler { openCard = null }
        CardScreen(card, onBack = { openCard = null }, Modifier.fillMaxSize())
        return
    }

    // A new scan is read from its score, which is on the first tab.
    val scan = {
        tab = ResultsTab.CHECKLIST
        onScan()
    }
    val toggle = { fold: Fold -> unfolded = unfolded xor fold.bit }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(R.string.app_name),
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    actions = {
                        if (state is ScanState.Done) {
                            TextButton(onClick = scan) { Text(stringResource(R.string.scan_again)) }
                        }
                    },
                )
                if (state is ScanState.Done) {
                    PrimaryTabRow(selectedTabIndex = tab.ordinal) {
                        for (entry in ResultsTab.entries) {
                            Tab(
                                selected = tab == entry,
                                onClick = { tab = entry },
                                text = { Text(stringResource(entry.label), maxLines = 1) },
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding).fillMaxSize()
        when (state) {
            is ScanState.Done ->
                when (tab) {
                    ResultsTab.CHECKLIST ->
                        TabList(checklistList, modifier) {
                            checklist(
                                state,
                                accountsReviewedAt,
                                onOpenCard = { openCard = it },
                                onAccountsReviewed,
                                otherAppsOpen = unfolded and Fold.OTHER_APPS.bit != 0,
                                onToggleOtherApps = { toggle(Fold.OTHER_APPS) },
                            )
                        }
                    ResultsTab.EVIDENCE ->
                        TabList(evidenceList, modifier) { evidence(state.result, unfolded, toggle) }
                    ResultsTab.PROGRESS ->
                        TabList(progressList, modifier) {
                            progress(state.history)
                            item { SectionHeading(stringResource(R.string.section_export)) }
                            item { ExportSection(state, accountsReviewedAt) }
                        }
                }
            else -> Start(state, scan, modifier)
        }
    }
}

@Composable
private fun TabList(
    listState: LazyListState,
    modifier: Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/**
 * Before a scan, while it runs, and when it stopped. The words scroll; the button stays at the
 * bottom of the screen, where a thumb reaches it, however large the phone's text is.
 */
@Composable
private fun Start(state: ScanState, onScan: () -> Unit, modifier: Modifier) {
    Column(modifier = modifier) {
        Column(
            modifier =
                Modifier.weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Mark()
            when (state) {
                ScanState.Idle -> {
                    Text(
                        stringResource(R.string.scan_headline),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        stringResource(R.string.scan_intro),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Promise(stringResource(R.string.scan_promise_offline))
                        Promise(stringResource(R.string.scan_promise_changes_nothing))
                        Promise(stringResource(R.string.scan_promise_evidence))
                    }
                }
                is ScanState.Running -> Progress(state)
                is ScanState.Failed ->
                    Text(
                        stringResource(R.string.scan_failed, state.reason),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                is ScanState.Done -> Unit
            }
        }
        val action =
            when (state) {
                ScanState.Idle -> R.string.scan_start
                is ScanState.Failed -> R.string.scan_retry
                else -> null
            }
        if (action != null) {
            Button(
                onClick = onScan,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .heightIn(min = 56.dp),
            ) {
                Text(stringResource(action), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** The app's mark on its tile, as on the launcher. Decorative: the app bar names the app. */
@Composable
private fun Mark() {
    Box(
        Modifier.size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        Icon(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** One thing the app promises, after a tick that only repeats it. */
@Composable
private fun Promise(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            UnhookIcons.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp).size(20.dp),
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun Progress(state: ScanState.Running) {
    Text(
        stringResource(R.string.scan_running_headline),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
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
    Text(
        stringResource(R.string.scan_duration),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Every finding with what shows it, a section at a time. */
private fun LazyListScope.evidence(result: ScanResult, unfolded: Int, toggle: (Fold) -> Unit) {
    item {
        Text(
            stringResource(R.string.evidence_intro),
            style = MaterialTheme.typography.bodyMedium,
        )
    }

    section(
        fold = Fold.GOOGLE_APPS,
        title = R.string.section_google_apps,
        findings = result.googleApps,
        packageName = { it.app.packageName },
        unfolded = unfolded,
        toggle = toggle,
    ) {
        GoogleAppRow(it)
    }

    section(
        fold = Fold.PLAY_SERVICES,
        title = R.string.section_play_services,
        findings = result.playServicesApps,
        packageName = { it.app.packageName },
        unfolded = unfolded,
        toggle = toggle,
        intro = { PlayServicesIntro(result.playServicesApps) },
    ) {
        PlayServicesRow(it)
    }

    if (result.trackersChecked) {
        section(
            fold = Fold.TRACKERS,
            title = R.string.section_trackers,
            findings = result.trackerApps,
            packageName = { it.app.packageName },
            unfolded = unfolded,
            toggle = toggle,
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
            fold = Fold.REPLACEMENTS,
            title = R.string.section_replacements,
            findings = result.googleReplacements,
            packageName = { it.packageName },
            unfolded = unfolded,
            toggle = toggle,
        ) {
            ReplacementRow(it)
        }
    }

    item { HorizontalDivider(Modifier.padding(top = 8.dp)) }
    if (result.leftOutOfAppList.isNotEmpty()) {
        item {
            Note(
                pluralStringResource(
                    R.plurals.left_out_note,
                    result.leftOutOfAppList.size,
                    result.leftOutOfAppList.size,
                    result.leftOutOfAppList.joinToString { it.label },
                )
            )
        }
    }
    if (result.codeNotInApk > 0) {
        item {
            Note(
                pluralStringResource(
                    R.plurals.code_not_in_apk_note,
                    result.codeNotInApk,
                    result.codeNotInApk,
                )
            )
        }
    }
    if (result.codeUnreadable > 0) {
        item {
            Note(
                pluralStringResource(
                    R.plurals.code_unreadable_note,
                    result.codeUnreadable,
                    result.codeUnreadable,
                )
            )
        }
    }
    if (result.androidModules.isNotEmpty()) {
        item {
            Note(
                pluralStringResource(
                    R.plurals.android_modules_note,
                    result.androidModules.size,
                    result.androidModules.size,
                )
            )
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * A section that opens and closes: its heading with the count, then, when open, an intro and one
 * card per finding. A section with nothing in it says so and has nothing to open.
 */
private fun <T> LazyListScope.section(
    fold: Fold,
    title: Int,
    findings: List<T>,
    packageName: (T) -> String,
    unfolded: Int,
    toggle: (Fold) -> Unit,
    /** Shown above the rows, when the section is open. */
    intro: (@Composable () -> Unit)? = null,
    row: @Composable (T) -> Unit,
) {
    val open = unfolded and fold.bit != 0
    val heading =
        @Composable {
            stringResource(R.string.section_with_count, stringResource(title), findings.size)
        }
    if (findings.isEmpty()) {
        item { SectionHeading(heading()) }
        item {
            Text(stringResource(R.string.none_found), style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    item(key = "fold:" + fold.name) {
        FoldHeading(heading(), open, onToggle = { toggle(fold) })
    }
    if (open) {
        if (intro != null) item { intro() }
        items(findings, key = { fold.name + ":" + packageName(it) }) {
            FindingCard { row(it) }
        }
    }
}

/**
 * The heading of a section that opens and closes. The whole line is the button, at least 48 dp
 * high, and it says in words what a tap does ("Show", "Hide"); the arrow only repeats it.
 */
@Composable
internal fun FoldHeading(text: String, open: Boolean, onToggle: () -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(top = 8.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button, onClick = onToggle)
                .heightIn(min = 48.dp)
                .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Text(
            stringResource(if (open) R.string.fold_hide else R.string.fold_show),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp),
        )
        Icon(
            UnhookIcons.Expand,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.rotate(if (open) 180f else 0f),
        )
    }
}

/** One finding, in a card of its own so where one app ends and the next begins is clear. */
@Composable
internal fun FindingCard(content: @Composable () -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            content()
        }
    }
}

/**
 * The first lines of a row, beside the app's icon: its name and what identifies it. What follows
 * (the evidence) goes under both, at the full width of the card.
 */
@Composable
internal fun IconHeader(packageName: String, lines: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AppIcon(packageName)
        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            lines()
        }
    }
}

@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}

@Composable
internal fun AppHeader(app: InstalledApp) {
    IconHeader(app.packageName) {
        Text(
            app.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            app.packageName,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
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

@Composable
private fun TrackerRow(finding: TrackerFinding) {
    AppHeader(finding.app)
    for (match in finding.trackers) {
        Evidence(stringResource(R.string.evidence_tracker, match.tracker.name, match.className))
    }
}

@Composable
private fun ReplacementRow(app: InstalledApp) {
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
