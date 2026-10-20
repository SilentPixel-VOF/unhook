package net.silentpixel.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistFilter
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.ChecklistSearch
import net.silentpixel.unhook.checklist.Effort
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.checklist.History
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.Replacement
import net.silentpixel.unhook.checklist.ScoreChange
import net.silentpixel.unhook.checklist.StoredItem
import net.silentpixel.unhook.checklist.Verdict
import net.silentpixel.unhook.checklist.groups
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.ScanState

/**
 * The first tab: the score, the search, then the checklist. Every item says its points and what
 * they come from in words, so the number at the top can be added up from the list. While a search
 * or filter is on, only the apps that match are shown.
 */
internal fun LazyListScope.checklist(
    state: ScanState.Done,
    accountsReviewedAt: Long?,
    onOpenCard: (String) -> Unit,
    onAccountsReviewed: (Boolean) -> Unit,
    unfolded: Int,
    toggle: (Fold) -> Unit,
    search: ChecklistSearch,
    onSearch: (ChecklistSearch) -> Unit,
    cannotDisable: Set<String>,
    filtersOpen: Boolean,
    onFiltersOpen: (Boolean) -> Unit,
) {
    val result = state.result
    val footprint = state.footprint
    val groups = footprint.groups(cannotDisable)
    // The score first: it is what a scan is read for. It steps aside while a search is on, so the
    // results come straight under the field.
    if (!search.active) {
        item(key = "score") {
            Score(
                footprint,
                state.history,
                result.appCount,
                toDo = groups.toDo.size,
                cannotChange = groups.cannotChangePoints,
                restoredFrom = state.takenAt.takeIf { state.restored },
            )
        }
    }
    // One key, so the field keeps its focus and the keyboard stays up while the list below changes.
    item(key = "search") { SearchControls(search, onSearch, filtersOpen, onFiltersOpen) }
    if (search.active) {
        searchResults(state, search, onSearch, onOpenCard, cannotDisable)
        return
    }

    item(key = "head:todo") {
        SectionHeader(
            stringResource(R.string.section_checklist),
            count = groups.toDo.size,
            intro =
                stringResource(
                    when {
                        groups.toDo.isNotEmpty() -> R.string.checklist_intro
                        footprint.swaps.isEmpty() -> R.string.none_found
                        else -> R.string.checklist_rest_below
                    }
                ),
        )
    }
    group(groups.toDo, key = { "c:" + it.app.packageName }) { item, position ->
        SwapRow(item, position, onOpen = { onOpenCard(item.app.packageName) })
    }

    // After the apps, whose cards say how to move data out of the account first, and shown even
    // when no Google app was found: an account can be on the phone without one.
    item(key = "head:account") { SectionHeader(stringResource(R.string.section_account)) }
    item(key = "account") { AccountStep(accountsReviewedAt, onAccountsReviewed) }

    // The rest of the list under one heading, every part closed: the parts nobody opens, the apps
    // this phone will not let the user disable, other companies' apps, and what is done.
    val hasMore =
        groups.background.isNotEmpty() ||
            groups.cannotChange.isNotEmpty() ||
            footprint.otherApps.isNotEmpty() ||
            footprint.disabled.isNotEmpty() ||
            result.googleReplacements.isNotEmpty()
    if (hasMore) {
        item(key = "head:more") { SectionHeader(stringResource(R.string.section_more)) }
    }
    appsFold(
        Fold.BACKGROUND,
        R.string.section_background,
        R.string.background_intro,
        groups.background,
        unfolded,
        toggle,
        onOpenCard,
    )
    appsFold(
        Fold.CANNOT_CHANGE,
        R.string.section_cannot_change,
        R.string.cannot_change_intro,
        groups.cannotChange,
        unfolded,
        toggle,
        onOpenCard,
        marked = true,
    )

    if (footprint.otherApps.isNotEmpty()) {
        // Closed at first: on a phone with 540 apps this group alone was over 100 rows.
        val open = unfolded and Fold.OTHER_APPS.bit != 0
        item(key = "fold:" + Fold.OTHER_APPS.name) {
            FoldHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.section_other_apps),
                    footprint.otherApps.size,
                ),
                open,
                onToggle = { toggle(Fold.OTHER_APPS) },
            )
        }
        if (open) {
            item(key = "intro:" + Fold.OTHER_APPS.name) {
                FoldIntro(stringResource(R.string.other_apps_intro))
            }
            // The rows name the trackers found, so the tracker list's notice goes with them.
            if (footprint.otherApps.any { it.trackers.isNotEmpty() }) {
                item(key = "attribution") { FoldIntro { TrackerAttribution() } }
            }
            group(footprint.otherApps, key = { "o:" + it.app.packageName }) { item, position ->
                SwapRow(
                    item,
                    position,
                    onOpen = { onOpenCard(item.app.packageName) },
                    otherApp = true,
                )
            }
        }
    }

    // Google apps that are disabled count for nothing and are on no list above; shown so it is
    // clear they were seen, and each opens its card, whose alternatives still apply.
    val disabled = footprint.disabled
    if (disabled.isNotEmpty()) {
        val open = unfolded and Fold.DISABLED.bit != 0
        item(key = "fold:" + Fold.DISABLED.name) {
            FoldHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.section_disabled),
                    disabled.size,
                ),
                open,
                onToggle = { toggle(Fold.DISABLED) },
            )
        }
        if (open) {
            item(key = "intro:" + Fold.DISABLED.name) {
                FoldIntro(stringResource(R.string.disabled_intro))
            }
            group(disabled, key = { Fold.DISABLED.name + ":" + it.app.packageName }) {
                item,
                position ->
                DisabledRow(item, position, onOpen = { onOpenCard(item.app.packageName) })
            }
        }
    }
    fold(
        Fold.REPLACEMENTS,
        R.string.section_replacements,
        result.googleReplacements,
        { it.packageName },
        unfolded,
        toggle,
        intro = R.string.replacements_intro,
    ) { app, position ->
        ReplacementRow(app, position)
    }

    // What is done, open: the user's own progress is worth seeing without a tap.
    val done = state.history?.done.orEmpty()
    if (done.isNotEmpty()) {
        item(key = "head:done") {
            SectionHeader(stringResource(R.string.section_done), count = done.size)
        }
        group(done, key = { "d:" + it.packageName }) { item, position -> DoneRow(item, position) }
    }

    aboutThisScan(result)
}

/**
 * What matches the search and the filter, each kind under its own heading and every section open:
 * someone looking for one app should not have to open a section to find it. Disabled apps,
 * replacements and apps already done are matched by name, and only without a filter.
 */
private fun LazyListScope.searchResults(
    state: ScanState.Done,
    search: ChecklistSearch,
    onSearch: (ChecklistSearch) -> Unit,
    onOpenCard: (String) -> Unit,
    cannotDisable: Set<String>,
) {
    val found = search.apply(state.footprint)
    val byNameOnly = search.filter == ChecklistFilter.ALL
    val disabled =
        if (byNameOnly) {
            state.footprint.disabled.filter { search.matchesName(it.app.label, it.app.packageName) }
        } else {
            emptyList()
        }
    val replacements =
        if (byNameOnly) {
            state.result.googleReplacements.filter { search.matchesName(it.label, it.packageName) }
        } else {
            emptyList()
        }
    val done =
        if (byNameOnly) {
            state.history?.done.orEmpty().filter { search.matchesName(it.label, it.packageName) }
        } else {
            emptyList()
        }
    val total = found.size + disabled.size + replacements.size + done.size

    // Spoken when it changes, so a screen reader hears what the typing did.
    item(key = "search:count") {
        Text(
            if (total == 0) stringResource(R.string.search_none)
            else pluralStringResource(R.plurals.search_results, total, total),
            style =
                if (total == 0) MaterialTheme.typography.bodyMedium
                else MaterialTheme.typography.titleMedium,
            modifier =
                Modifier.padding(top = 16.dp, start = 4.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
        )
    }
    if (total == 0) {
        item(key = "search:reset") {
            OutlinedButton(
                onClick = { onSearch(ChecklistSearch()) },
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Text(stringResource(R.string.search_reset))
            }
        }
        return
    }

    fun heading(title: Int, count: Int) =
        item(key = "search:head:$title") { SectionHeader(stringResource(title), count = count) }
    if (found.swaps.isNotEmpty()) {
        heading(R.string.section_checklist, found.swaps.size)
        group(found.swaps, key = { "c:" + it.app.packageName }) { item, position ->
            SwapRow(
                item,
                position,
                onOpen = { onOpenCard(item.app.packageName) },
                marked = item.app.packageName in cannotDisable,
            )
        }
    }
    if (found.otherApps.isNotEmpty()) {
        heading(R.string.section_other_apps, found.otherApps.size)
        if (found.otherApps.any { it.trackers.isNotEmpty() }) {
            item(key = "search:attribution") { FoldIntro { TrackerAttribution() } }
        }
        group(found.otherApps, key = { "o:" + it.app.packageName }) { item, position ->
            SwapRow(item, position, onOpen = { onOpenCard(item.app.packageName) }, otherApp = true)
        }
    }
    if (done.isNotEmpty()) {
        heading(R.string.section_done, done.size)
        group(done, key = { "d:" + it.packageName }) { item, position -> DoneRow(item, position) }
    }
    if (disabled.isNotEmpty()) {
        heading(R.string.section_disabled, disabled.size)
        group(disabled, key = { "x:" + it.app.packageName }) { item, position ->
            DisabledRow(item, position, onOpen = { onOpenCard(item.app.packageName) })
        }
    }
    if (replacements.isNotEmpty()) {
        heading(R.string.section_replacements, replacements.size)
        group(replacements, key = { "r:" + it.packageName }) { app, position ->
            ReplacementRow(app, position)
        }
    }
}

/** The line under an open section's heading that says what is in it. */
@Composable
private fun FoldIntro(text: String) {
    FoldIntro {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FoldIntro(content: @Composable () -> Unit) {
    Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp)) { content() }
}

/**
 * A closed section of checklist items, each a row that opens its card. Left out when empty.
 * [marked] rows say that the user marked them.
 */
private fun LazyListScope.appsFold(
    fold: Fold,
    title: Int,
    intro: Int,
    items: List<ChecklistItem>,
    unfolded: Int,
    toggle: (Fold) -> Unit,
    onOpenCard: (String) -> Unit,
    marked: Boolean = false,
) {
    if (items.isEmpty()) return
    val open = unfolded and fold.bit != 0
    item(key = "fold:" + fold.name) {
        FoldHeading(
            stringResource(R.string.section_with_count, stringResource(title), items.size),
            open,
            onToggle = { toggle(fold) },
        )
    }
    if (open) {
        item(key = "intro:" + fold.name) { FoldIntro(stringResource(intro)) }
        group(items, key = { fold.name + ":" + it.app.packageName }) { item, position ->
            SwapRow(item, position, onOpen = { onOpenCard(item.app.packageName) }, marked = marked)
        }
    }
}

/**
 * A closed section of rows that open nothing: its heading with the count, then, when open, an intro
 * and one row per app. A section with nothing in it is left out.
 */
private fun <T> LazyListScope.fold(
    fold: Fold,
    title: Int,
    apps: List<T>,
    packageName: (T) -> String,
    unfolded: Int,
    toggle: (Fold) -> Unit,
    intro: Int,
    row: @Composable (T, GroupPosition) -> Unit,
) {
    if (apps.isEmpty()) return
    val open = unfolded and fold.bit != 0
    item(key = "fold:" + fold.name) {
        FoldHeading(
            stringResource(R.string.section_with_count, stringResource(title), apps.size),
            open,
            onToggle = { toggle(fold) },
        )
    }
    if (open) {
        item(key = "intro:" + fold.name) { FoldIntro(stringResource(intro)) }
        group(apps, key = { fold.name + ":" + packageName(it) }, row = row)
    }
}

/** What the scan could not see, or chose not to list, said once at the end. */
private fun LazyListScope.aboutThisScan(result: ScanResult) {
    val notes = buildList {
        if (!result.trackersChecked) add(Note.NoTrackerData)
        if (result.leftOutOfAppList.isNotEmpty()) add(Note.LeftOut)
        if (result.codeNotInApk > 0) add(Note.CodeNotInApk)
        if (result.codeUnreadable > 0) add(Note.CodeUnreadable)
        if (result.androidModules.isNotEmpty()) add(Note.AndroidModules)
    }
    if (notes.isEmpty()) return
    item(key = "head:about") { SectionHeader(stringResource(R.string.section_about_scan)) }
    item(key = "about") {
        Panel {
            for (note in notes) {
                Text(
                    when (note) {
                        Note.NoTrackerData -> stringResource(R.string.trackers_no_data)
                        Note.LeftOut ->
                            pluralStringResource(
                                R.plurals.left_out_note,
                                result.leftOutOfAppList.size,
                                result.leftOutOfAppList.size,
                                result.leftOutOfAppList.joinToString { it.label },
                            )
                        Note.CodeNotInApk ->
                            pluralStringResource(
                                R.plurals.code_not_in_apk_note,
                                result.codeNotInApk,
                                result.codeNotInApk,
                            )
                        Note.CodeUnreadable ->
                            pluralStringResource(
                                R.plurals.code_unreadable_note,
                                result.codeUnreadable,
                                result.codeUnreadable,
                            )
                        Note.AndroidModules ->
                            pluralStringResource(
                                R.plurals.android_modules_note,
                                result.androidModules.size,
                                result.androidModules.size,
                            )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private enum class Note {
    NoTrackerData,
    LeftOut,
    CodeNotInApk,
    CodeUnreadable,
    AndroidModules,
}

/**
 * The score as the first thing on the screen, on the brand's own tile colour: the number large,
 * what it means, how it compares with the scan before, then three counts that say what it is made
 * of. A screen reader hears the number as one sentence.
 */
@Composable
private fun Score(
    footprint: Footprint,
    history: History?,
    appCount: Int,
    toDo: Int,
    cannotChange: Int,
    /** When the scan shown was taken, if it was read back rather than run just now. */
    restoredFrom: Long? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val spoken =
                pluralStringResource(R.plurals.footprint_score, footprint.score, footprint.score)
            Column(
                modifier =
                    Modifier.clearAndSetSemantics {
                        heading()
                        contentDescription = spoken
                    }
            ) {
                Text(
                    stringResource(R.string.footprint_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        NumberFormat.getIntegerInstance().format(footprint.score),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Text(
                        pluralStringResource(R.plurals.footprint_unit, footprint.score),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 8.dp).alignByBaseline(),
                    )
                }
            }
            Text(
                stringResource(R.string.footprint_explained),
                style = MaterialTheme.typography.bodyMedium,
            )
            val comparison =
                when {
                    history == null -> stringResource(R.string.history_unavailable)
                    history.previous != null -> {
                        val difference = footprint.score - history.previous.score
                        val size = kotlin.math.abs(difference)
                        val at = dateAndTime(history.previous.takenAt)
                        when {
                            difference < 0 ->
                                pluralStringResource(R.plurals.history_fewer, size, size, at)
                            difference > 0 ->
                                pluralStringResource(R.plurals.history_more, size, size, at)
                            else -> stringResource(R.string.history_same, at)
                        }
                    }
                    else -> null
                }
            // On its own light fill, so the change since the last scan is the second thing read.
            comparison?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier =
                        Modifier.background(
                                colors.surfaceContainerLowest,
                                RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            if (cannotChange > 0) {
                Text(
                    pluralStringResource(
                        R.plurals.footprint_cannot_change,
                        cannotChange,
                        cannotChange,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            HorizontalDivider(
                color = colors.onPrimaryContainer.copy(alpha = 0.2f),
                modifier = Modifier.padding(vertical = 4.dp),
            )
            val format = NumberFormat.getIntegerInstance()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(format.format(toDo), pluralStringResource(R.plurals.stat_to_do, toDo))
                Stat(
                    format.format(footprint.otherApps.size),
                    pluralStringResource(R.plurals.stat_other_apps, footprint.otherApps.size),
                )
                Stat(
                    format.format(appCount),
                    pluralStringResource(R.plurals.stat_checked, appCount),
                )
            }
            restoredFrom?.let {
                Text(
                    stringResource(R.string.scan_restored, dateAndTime(it)),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** The third tab's first part: the score over time, or why there is none. */
internal fun LazyListScope.progress(history: History?) {
    item(key = "head:progress") { SectionHeader(stringResource(R.string.progress_heading)) }
    item(key = "progress") {
        Panel {
            when {
                history == null -> ProgressLine(stringResource(R.string.history_unavailable))
                history.changes.size > 1 -> ScoreOverTime(history.changes)
                history.first == null -> ProgressLine(stringResource(R.string.progress_only_scan))
                else -> {
                    // The score never changed, so there is no list: the first scan on its own.
                    history.first.let {
                        ProgressLine(
                            pluralStringResource(
                                R.plurals.history_first,
                                it.score,
                                dateAndTime(it.takenAt),
                                it.score,
                            ),
                            strong = true,
                        )
                    }
                    ProgressLine(stringResource(R.string.progress_unchanged))
                }
            }
        }
    }
}

@Composable
private fun ProgressLine(text: String, strong: Boolean = false) {
    Text(
        text,
        style =
            if (strong) MaterialTheme.typography.titleSmall
            else MaterialTheme.typography.bodyMedium,
        fontWeight = if (strong) FontWeight.SemiBold else null,
    )
}

/**
 * The score over time, newest first: each scan at which it changed, then the first scan, a line
 * between each. Whether it went down or up is said in words. Only the newest changes are listed;
 * the export has all.
 */
@Composable
private fun ScoreOverTime(changes: List<ScoreChange>) {
    val first = changes.last()
    val later = changes.dropLast(1)
    val omitted = later.size - CHANGES_SHOWN
    for ((index, change) in later.take(CHANGES_SHOWN).withIndex()) {
        val difference = change.difference ?: 0
        val size = kotlin.math.abs(difference)
        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ProgressLine(
            pluralStringResource(
                if (difference < 0) R.plurals.progress_fewer else R.plurals.progress_more,
                size,
                dateAndTime(change.takenAt),
                pluralStringResource(R.plurals.points, change.score, change.score),
                size,
            ),
            strong = index == 0,
        )
    }
    if (omitted > 0) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ProgressLine(pluralStringResource(R.plurals.progress_omitted, omitted, omitted))
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    ProgressLine(
        stringResource(
            R.string.progress_first,
            dateAndTime(first.takenAt),
            pluralStringResource(R.plurals.points, first.score, first.score),
        )
    )
}

/** How many changes of the score the screen lists before it points to the export. */
private const val CHANGES_SHOWN = 10

/**
 * The one step a scan cannot see: Android shows an app the accounts on the phone only with a
 * permission Unhook does not ask for. So it carries no points, the user ticks it by hand, and the
 * text says so. The button hands over to Android's accounts screen, which needs no permission.
 */
@Composable
private fun AccountStep(reviewedAt: Long?, onReviewed: (Boolean) -> Unit) {
    val context = LocalContext.current
    var settingsFailed by rememberSaveable { mutableStateOf(false) }
    Panel {
        Text(stringResource(R.string.account_todo), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(R.string.account_unseen),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FilledTonalButton(
            onClick = { settingsFailed = !openAccountSettings(context) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.account_open_settings))
        }
        if (settingsFailed) {
            Text(
                stringResource(R.string.account_settings_failed),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        // A checkbox with its words: the whole line toggles it, and the line under it says the
        // state in words, with the day it was ticked.
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = reviewedAt != null,
                        role = Role.Checkbox,
                        onValueChange = onReviewed,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = reviewedAt != null, onCheckedChange = null)
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    stringResource(R.string.account_mark_reviewed),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    if (reviewedAt == null) stringResource(R.string.account_not_reviewed)
                    else stringResource(R.string.account_reviewed, dateAndTime(reviewedAt)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Opens Android's list of accounts. False when no Settings app answers, which the step says. */
private fun openAccountSettings(context: Context): Boolean =
    try {
        context.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

/**
 * One checklist item: its icon, name and points, what the points are for, then the advice. The
 * advice is in the brand colour, as the line to act on; under the name, not the icon, so the words
 * line up down the list.
 */
@Composable
private fun SwapRow(
    item: ChecklistItem,
    position: GroupPosition,
    onOpen: () -> Unit,
    otherApp: Boolean = false,
    /** The user marked it as one this phone will not let them disable. */
    marked: Boolean = false,
) {
    GroupRow(position, onClick = onOpen) {
        ItemHeader(item)
        val lines = Modifier.padding(start = TEXT_INSET)
        Column(modifier = lines, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when {
                // Another company's app: what may happen to it without Google, when it uses Play
                // services; an app with trackers alone has nothing to add under its reason.
                otherApp ->
                    item.withoutGoogle?.let {
                        Text(
                            stringResource(withoutGoogleText(it)),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                else -> AdviceLine(item, emphasised = true)
            }
            if (marked) Supporting(stringResource(R.string.row_marked))
        }
    }
}

/** Where a row's lines start: past the 40 dp icon and the 14 dp gap beside it. */
private val TEXT_INSET = 54.dp

/**
 * A disabled Google app: no points and nothing to do, so no tag, but its alternatives and a tap to
 * its card, where they are in full.
 */
@Composable
private fun DisabledRow(item: ChecklistItem, position: GroupPosition, onOpen: () -> Unit) {
    GroupRow(position, onClick = onOpen) {
        AppHeader(item.app)
        // Only the swap: "Disable it" or "Do this last" no longer applies to it.
        if (item.replacement?.verdict == Verdict.SWAP) {
            Column(Modifier.padding(start = TEXT_INSET)) { AdviceLine(item, emphasised = true) }
        }
    }
}

/** An app that stands in for one of Google's, with what shows it. */
@Composable
private fun ReplacementRow(app: InstalledApp, position: GroupPosition) {
    GroupRow(position) {
        AppHeader(app)
        ReplacementEvidence(app)
    }
}

/**
 * What to do with a Google app, in one line: the swap and its effort, or disable, or leave. On a
 * row it is [emphasised], as the line to act on.
 */
@Composable
internal fun AdviceLine(
    item: ChecklistItem,
    emphasised: Boolean = false,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    val replacement = item.replacement
    val effort = replacement?.effort
    Text(
        when (replacement?.verdict) {
            null -> stringResource(R.string.swap_none)
            Verdict.SWAP ->
                if (effort == null) {
                    swapNames(replacement)
                } else {
                    stringResource(
                        R.string.swap_suggested,
                        swapNames(replacement),
                        stringResource(effortText(effort)),
                    )
                }
            Verdict.DISABLE -> stringResource(R.string.row_disable)
            Verdict.LEAVE -> stringResource(R.string.row_leave)
            Verdict.LAST -> stringResource(R.string.row_last)
        },
        style = style,
        color = if (emphasised) MaterialTheme.colorScheme.primary else Color.Unspecified,
    )
}

/**
 * An item's name with its points beside it, as a tag that is easy to find down the list, and under
 * the name what the points are for. Read aloud as one line: name, points, reason.
 */
@Composable
private fun ItemHeader(item: ChecklistItem) {
    val points = pluralStringResource(R.plurals.points, item.points, item.points)
    val locale = LocalConfiguration.current.locales[0]
    val reason = reasonText(item).replaceFirstChar { it.titlecase(locale) }
    IconHeader(
        item.app.packageName,
        modifier =
            Modifier.clearAndSetSemantics {
                contentDescription = "${item.app.label}, $points. $reason"
            },
    ) {
        Row(verticalAlignment = Alignment.Top) {
            AppName(item.app.label, Modifier.weight(1f))
            PointsTag(points, strong = item.points >= STRONG_POINTS, Modifier.padding(start = 8.dp))
        }
        Supporting(reason)
    }
}

/** The points from which an item's tag is filled: a default app or a core service. */
private const val STRONG_POINTS = 8

@Composable
private fun DoneRow(item: StoredItem, position: GroupPosition) {
    GroupRow(position) {
        IconHeader(item.packageName) {
            AppName(item.label)
            PackageName(item.packageName)
        }
        Text(
            pluralStringResource(
                R.plurals.done_item,
                item.points,
                dateAndTime(item.doneAt ?: item.firstSeenAt),
                item.points,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = TEXT_INSET),
        )
    }
}

@Composable
internal fun reasonText(item: ChecklistItem): String =
    when (item.reason) {
        Reason.DEFAULT_ROLE -> stringResource(roleText(item.role ?: DefaultRole.KEYBOARD))
        Reason.CORE_SERVICE -> stringResource(R.string.reason_core)
        Reason.LISTED_GOOGLE_APP -> stringResource(R.string.reason_listed)
        Reason.OTHER_GOOGLE_APP -> stringResource(R.string.reason_other_google)
        Reason.LEFT_IN_PLACE -> stringResource(R.string.reason_left_in_place)
        Reason.TRACKERS ->
            pluralStringResource(
                R.plurals.reason_trackers,
                item.trackers.size,
                item.trackers.size,
                item.trackers.joinToString { it.tracker.name },
            )
        Reason.CRASH_REPORTING_ONLY ->
            stringResource(
                R.string.reason_crash_only,
                item.trackers.joinToString { it.tracker.name },
            )
        Reason.PLAY_SERVICES_ONLY -> stringResource(R.string.reason_play_services)
        Reason.PLAY_STORE_ONLY -> stringResource(R.string.reason_play_store)
    }

internal fun roleText(role: DefaultRole): Int =
    when (role) {
        DefaultRole.KEYBOARD -> R.string.role_keyboard
        DefaultRole.BROWSER -> R.string.role_browser
        DefaultRole.LAUNCHER -> R.string.role_launcher
        DefaultRole.SMS -> R.string.role_sms
        DefaultRole.PHONE -> R.string.role_phone
    }

internal fun effortText(effort: Effort): Int =
    when (effort) {
        Effort.FIVE_MINUTES -> R.string.effort_five_minutes
        Effort.FIFTEEN_MINUTES -> R.string.effort_fifteen_minutes
        Effort.ONE_HOUR -> R.string.effort_one_hour
        Effort.HALF_A_DAY -> R.string.effort_half_a_day
    }

// The data test holds every entry to one, two or three names.
@Composable
internal fun swapNames(replacement: Replacement): String {
    val names = replacement.swaps
    return when (names.size) {
        1 -> names[0]
        2 -> stringResource(R.string.swap_two, names[0], names[1])
        3 -> stringResource(R.string.swap_three, names[0], names[1], names[2])
        // The row stays one line; the card lists them all.
        else ->
            pluralStringResource(
                R.plurals.swap_more,
                names.size - 2,
                names[0],
                names[1],
                names.size - 2,
            )
    }
}

/** A moment in the device's own date and time format (Dutch users exist). */
internal fun dateAndTime(millis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
