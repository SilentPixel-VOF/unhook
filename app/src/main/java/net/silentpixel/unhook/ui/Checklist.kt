package net.silentpixel.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.Effort
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.checklist.History
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.Replacement
import net.silentpixel.unhook.checklist.ScoreChange
import net.silentpixel.unhook.checklist.StoredItem
import net.silentpixel.unhook.checklist.Verdict
import net.silentpixel.unhook.scan.DefaultRole

/**
 * The score and the checklist, above the evidence sections. Every item says its points and what
 * they come from in words, so the number at the top can be added up from the list.
 */
internal fun LazyListScope.footprint(
    footprint: Footprint,
    history: History?,
    accountsReviewedAt: Long?,
    onOpenCard: (String) -> Unit,
    onAccountsReviewed: (Boolean) -> Unit,
    export: @Composable () -> Unit,
) {
    item { Score(footprint, history) }

    item { SectionHeading(stringResource(R.string.section_export)) }
    item { export() }

    item {
        SectionHeading(
            stringResource(
                R.string.section_with_count,
                stringResource(R.string.section_checklist),
                footprint.swaps.size,
            )
        )
    }
    if (footprint.swaps.isEmpty()) {
        item {
            Text(stringResource(R.string.none_found), style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        item {
            Text(
                stringResource(R.string.checklist_intro),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        items(footprint.swaps, key = { "c:" + it.app.packageName }) { item ->
            SwapRow(item, onOpen = { onOpenCard(item.app.packageName) })
        }
    }

    // After the apps, whose cards say how to move data out of the account first, and shown even
    // when no Google app was found: an account can be on the phone without one.
    item { SectionHeading(stringResource(R.string.section_account)) }
    item { AccountStep(accountsReviewedAt, onAccountsReviewed) }

    if (footprint.otherApps.isNotEmpty()) {
        item {
            SectionHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.section_other_apps),
                    footprint.otherApps.size,
                )
            )
        }
        item {
            Text(
                stringResource(R.string.other_apps_intro),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        items(footprint.otherApps, key = { "o:" + it.app.packageName }) { ItemRow(it) }
    }

    val done = history?.done.orEmpty()
    if (done.isNotEmpty()) {
        item {
            SectionHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.section_done),
                    done.size,
                )
            )
        }
        items(done, key = { "d:" + it.packageName }) { DoneRow(it) }
    }
}

@Composable
private fun Score(footprint: Footprint, history: History?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            pluralStringResource(R.plurals.footprint_score, footprint.score, footprint.score),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.footprint_explained),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (history == null) {
            Text(
                stringResource(R.string.history_unavailable),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            history.previous?.let {
                Text(
                    pluralStringResource(
                        R.plurals.history_previous,
                        it.score,
                        dateAndTime(it.takenAt),
                        it.score,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (history.changes.size > 1) {
                ScoreOverTime(history.changes)
            } else {
                // The score never changed, so there is no list: the first scan is said on its
                // own, unless it is the previous one, which the line above already gave.
                history.first
                    ?.takeIf { it != history.previous }
                    ?.let {
                        Text(
                            pluralStringResource(
                                R.plurals.history_first,
                                it.score,
                                dateAndTime(it.takenAt),
                                it.score,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
            }
        }
    }
}

/**
 * The score over time, newest first: each scan at which it changed, then the first scan. Whether it
 * went down or up is said in words. Only the newest changes are listed; the export has all.
 */
@Composable
private fun ScoreOverTime(changes: List<ScoreChange>) {
    val first = changes.last()
    val later = changes.dropLast(1)
    val omitted = later.size - CHANGES_SHOWN
    Text(
        stringResource(R.string.progress_heading),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
    for (change in later.take(CHANGES_SHOWN)) {
        val difference = change.difference ?: 0
        val size = kotlin.math.abs(difference)
        Text(
            pluralStringResource(
                if (difference < 0) R.plurals.progress_fewer else R.plurals.progress_more,
                size,
                dateAndTime(change.takenAt),
                pluralStringResource(R.plurals.points, change.score, change.score),
                size,
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (omitted > 0) {
        Text(
            pluralStringResource(R.plurals.progress_omitted, omitted, omitted),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    Text(
        stringResource(
            R.string.progress_first,
            dateAndTime(first.takenAt),
            pluralStringResource(R.plurals.points, first.score, first.score),
        ),
        style = MaterialTheme.typography.bodyMedium,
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.account_todo), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.account_unseen), style = MaterialTheme.typography.bodyMedium)
        Button(onClick = { settingsFailed = !openAccountSettings(context) }) {
            Text(stringResource(R.string.account_open_settings))
        }
        if (settingsFailed) {
            Text(
                stringResource(R.string.account_settings_failed),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (reviewedAt == null) {
            Text(
                stringResource(R.string.account_not_reviewed),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = { onReviewed(true) }) {
                Text(stringResource(R.string.account_mark_reviewed))
            }
        } else {
            Text(
                stringResource(R.string.account_reviewed, dateAndTime(reviewedAt)),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = { onReviewed(false) }) {
                Text(stringResource(R.string.account_unmark))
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

@Composable
private fun SwapRow(item: ChecklistItem, onOpen: () -> Unit) {
    // The whole row is the button; its last line says in words what a tap opens. The padding keeps
    // that line with its own row rather than reading as a heading for the next one.
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ItemHeader(item)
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
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            stringResource(
                when (replacement?.verdict) {
                    null -> R.string.row_open_details
                    Verdict.SWAP -> R.string.row_open_swap
                    Verdict.DISABLE -> R.string.row_open_lose
                    Verdict.LEAVE,
                    Verdict.LAST -> R.string.row_open_why
                }
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun ItemRow(item: ChecklistItem) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ItemHeader(item)
        // In words, and with its evidence in the Play services section further down.
        item.withoutGoogle?.let {
            Text(stringResource(withoutGoogleText(it)), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ItemHeader(item: ChecklistItem) {
    Text(
        item.app.label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Text(
        stringResource(
            R.string.points_because,
            pluralStringResource(R.plurals.points, item.points, item.points),
            reasonText(item),
        ),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun DoneRow(item: StoredItem) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            item.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            item.packageName,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            pluralStringResource(
                R.plurals.done_item,
                item.points,
                dateAndTime(item.doneAt ?: item.firstSeenAt),
                item.points,
            ),
            style = MaterialTheme.typography.bodyMedium,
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
        else -> stringResource(R.string.swap_three, names[0], names[1], names[2])
    }
}

/** A moment in the device's own date and time format (Dutch users exist). */
internal fun dateAndTime(millis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
