package net.silentpixel.unhook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistFilter
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.ChecklistSearch
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.ReportSetup
import net.silentpixel.unhook.checklist.SwitchExport
import net.silentpixel.unhook.checklist.cardFor
import net.silentpixel.unhook.checklist.switchReport
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.ScanState
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Signer
import net.silentpixel.unhook.scan.ThisPhone
import net.silentpixel.unhook.ui.theme.UnhookTheme

/**
 * A finished scan in three places, chosen from a bar at the bottom where a thumb reaches it: what
 * to do (the score and the checklist, each app's evidence on its card), what a switch of system
 * would do, and how it went (the score over time, and the export). One list of everything was about
 * 105 screens long on a phone with 540 apps (PROGRESS.md, 2026-10-01).
 */
private enum class ResultsTab(val label: Int, val icon: ImageVector) {
    CHECKLIST(R.string.tab_checklist, UnhookIcons.Checklist),
    /** "Ready to switch OS?" (phase 2): what may happen to the apps on another setup. */
    SWITCH(R.string.tab_switch, UnhookIcons.Phone),
    PROGRESS(R.string.tab_progress, UnhookIcons.History),
}

/** The sections that open and close, each one bit of saved state. All start closed. */
internal enum class Fold {
    OTHER_APPS,
    DISABLED,
    REPLACEMENTS,
    BACKGROUND,
    CANNOT_CHANGE;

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
    cannotDisable: Set<String> = emptySet(),
    onCannotDisable: (String, Boolean) -> Unit = { _, _ -> },
    /** The support table behind the switch report; without it the tab is left out. */
    setups: Setups? = null,
    /** The apps the user cannot do without, which the switch report leads with. */
    mustHave: Set<String> = emptySet(),
    onMustHave: (String, Boolean) -> Unit = { _, _ -> },
    /** This phone on each system's list, for the switch report. */
    phone: ThisPhone? = null,
) {
    // The second screen, without a navigation library (PROGRESS.md, 2026-09-30): the package whose
    // card is open is saved state, and Back closes it. The tab, the open sections and each tab's
    // list position are held here, above both screens, so closing a card returns to the row it
    // was opened from.
    var openCard by rememberSaveable { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(ResultsTab.CHECKLIST) }
    var unfolded by rememberSaveable { mutableIntStateOf(0) }
    // The search and the filter, kept while a card is open so Back returns to the same results.
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ChecklistFilter.ALL) }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val checklistList = rememberLazyListState()
    val progressList = rememberLazyListState()
    val switchList = rememberLazyListState()
    var reportSetup by rememberSaveable { mutableStateOf(ReportSetup.MICROG) }
    var reportUnfolded by rememberSaveable { mutableIntStateOf(0) }

    val card =
        if (state is ScanState.Done) {
            openCard?.let { remember(it, state) { cardFor(it, state.result, state.footprint) } }
        } else {
            null
        }
    if (card != null) {
        BackHandler { openCard = null }
        val packageName = card.item.app.packageName
        CardScreen(
            card,
            onBack = { openCard = null },
            Modifier.fillMaxSize(),
            cannotDisable = packageName in cannotDisable,
            onCannotDisable = { onCannotDisable(packageName, it) },
            backLabel =
                if (tab == ResultsTab.SWITCH) R.string.card_back_report else R.string.card_back,
            // Only an app the report lists can lead it: one that uses Play services and is on.
            mustHave =
                (packageName in mustHave).takeIf {
                    setups != null && card.playServices != null && card.item.app.isEnabled
                },
            onMustHave = { onMustHave(packageName, it) },
        )
        return
    }

    // A new scan is read from its score, which is on the first tab.
    val scan = {
        tab = ResultsTab.CHECKLIST
        onScan()
    }
    // A tap on "Scan again" replaces the results on screen, so it asks first.
    var confirmScan by rememberSaveable { mutableStateOf(false) }
    if (confirmScan && state is ScanState.Done) {
        AlertDialog(
            onDismissRequest = { confirmScan = false },
            title = { Text(stringResource(R.string.scan_again_title)) },
            text = { Text(stringResource(R.string.scan_again_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmScan = false
                        scan()
                    }
                ) {
                    Text(stringResource(R.string.scan_again))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmScan = false }) {
                    Text(stringResource(R.string.scan_again_cancel))
                }
            },
        )
    }
    val toggle = { fold: Fold -> unfolded = unfolded xor fold.bit }
    // The bar slides away while the list scrolls down and comes back on the way up: on a small
    // phone at large text it otherwise held a fifth of the screen.
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    // Each place opens with its name showing, whatever the last one scrolled the bar to.
    LaunchedEffect(tab) { scrollBehavior.state.heightOffset = 0f }
    val tabs = ResultsTab.entries.filter { it != ResultsTab.SWITCH || setups != null }
    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (state is ScanState.Done) {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(tab.label),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    actions = {
                        TextButton(onClick = { confirmScan = true }) {
                            Icon(
                                UnhookIcons.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                stringResource(R.string.scan_again),
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            }
        },
        bottomBar = {
            if (state is ScanState.Done) BottomBar(tabs, tab, onSelect = { tab = it })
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
                                unfolded,
                                toggle,
                                ChecklistSearch(query, filter),
                                cannotDisable = cannotDisable,
                                onSearch = {
                                    query = it.query
                                    filter = it.filter
                                },
                                filtersOpen = filtersOpen,
                                onFiltersOpen = { filtersOpen = it },
                            )
                        }
                    ResultsTab.PROGRESS ->
                        TabList(progressList, modifier) {
                            progress(state.history)
                            item(key = "export") {
                                val switchOs = setups?.let {
                                    val reports =
                                        remember(state, it) { switchReport(state.result, it) }
                                    SwitchExport(reports, it, mustHave, phone)
                                }
                                Column { ExportSection(state, accountsReviewedAt, switchOs) }
                            }
                        }
                    ResultsTab.SWITCH -> {
                        val table = setups ?: return@Scaffold
                        val reports = remember(state, table) { switchReport(state.result, table) }
                        TabList(switchList, modifier) {
                            switchReport(
                                reports,
                                table,
                                reportSetup,
                                onSelect = { reportSetup = it },
                                reportUnfolded,
                                toggle = { reportUnfolded = reportUnfolded xor it.bit },
                                mustHave = mustHave,
                                phone = phone,
                                onOpenCard = { openCard = it },
                            )
                        }
                    }
                }
            else -> Start(state, scan, modifier)
        }
    }
}

/**
 * The three places as a bar at the bottom. Built here rather than with Material's navigation bar,
 * whose fixed height cut the names at 200% text: each place is as tall as its name needs, and a
 * long name wraps instead of losing letters. The chosen place is shown three ways, never by colour
 * alone: a filled pill behind its icon, its name in bold, and "selected" for a screen reader.
 */
@Composable
private fun BottomBar(
    tabs: List<ResultsTab>,
    selected: ResultsTab,
    onSelect: (ResultsTab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceContainer) {
        Column {
            HorizontalDivider(color = colors.outlineVariant)
            Row(
                Modifier.fillMaxWidth()
                    .navigationBarsPadding()
                    .selectableGroup()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                for (entry in tabs) {
                    val isSelected = entry == selected
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .heightIn(min = 64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .selectable(
                                    selected = isSelected,
                                    role = Role.Tab,
                                    onClick = { onSelect(entry) },
                                )
                                .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            Modifier.clip(CircleShape)
                                .background(
                                    if (isSelected) colors.secondaryContainer else Color.Transparent
                                )
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                entry.icon,
                                contentDescription = null,
                                tint =
                                    if (isSelected) colors.onSecondaryContainer
                                    else colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            stringResource(entry.label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabList(
    listState: LazyListState,
    modifier: Modifier,
    content: LazyListScope.() -> Unit,
) {
    // No spacing of its own: a group's rows sit 2 dp apart, and each heading brings its own room.
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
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
                    .padding(horizontal = 24.dp)
                    .padding(top = 48.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Mark()
            when (state) {
                ScanState.Idle -> {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        stringResource(R.string.scan_headline),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        stringResource(R.string.scan_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Panel {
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
                        modifier = Modifier.semantics { heading() },
                    )
                // Reading the last scan back takes a moment: the mark alone, rather than a start
                // screen that turns into results.
                ScanState.Restoring,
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
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .heightIn(min = 56.dp),
            ) {
                Text(stringResource(action), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** The app's mark on its tile, as on the launcher. Decorative: the words name the app. */
@Composable
private fun Mark() {
    Box(
        Modifier.size(80.dp)
            .clip(RoundedCornerShape(24.dp))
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
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun Progress(state: ScanState.Running) {
    Text(
        stringResource(R.string.scan_running_headline),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
    )
    Panel {
        if (state.total == 0) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().heightIn(min = 6.dp))
            Text(stringResource(R.string.scan_listing), style = MaterialTheme.typography.bodyLarge)
        } else {
            LinearProgressIndicator(
                progress = { state.done.toFloat() / state.total },
                modifier = Modifier.fillMaxWidth().heightIn(min = 6.dp),
            )
            Text(
                pluralStringResource(R.plurals.scan_progress, state.total, state.done, state.total),
                style = MaterialTheme.typography.bodyLarge,
            )
            // Google's apps are known from their certificates, which are quick; the score waits
            // for the code of the others, which is slow, since trackers count toward it.
            Text(
                pluralStringResource(
                    R.plurals.scan_to_do_so_far,
                    state.toDo,
                    state.toDo,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(
            stringResource(R.string.scan_duration),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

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
