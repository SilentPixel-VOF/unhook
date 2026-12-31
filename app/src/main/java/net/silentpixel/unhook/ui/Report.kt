package net.silentpixel.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.GoogleAppSetup
import net.silentpixel.unhook.checklist.ReportSetup
import net.silentpixel.unhook.checklist.SetupApp
import net.silentpixel.unhook.checklist.SetupPart
import net.silentpixel.unhook.checklist.SetupReport
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.PhoneFit
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Support
import net.silentpixel.unhook.scan.ThisPhone
import net.silentpixel.unhook.scan.WithoutGoogle

/** The closed sections of the report, one bit each, shared by the three setups. */
internal enum class ReportFold(val verdict: WithoutGoogle?) {
    /** What each part of Google does in the setup, said once rather than on every row. */
    PARTS_EXPLAINED(null),
    PARTS(WithoutGoogle.PARTS_MAY_NOT_WORK),
    CANNOT_TELL(WithoutGoogle.CANNOT_TELL),
    NO_SIGN(WithoutGoogle.NO_SIGN),
    /** Google's own apps where a source names them in the setup. */
    GOOGLE_APPS(null);

    val bit: Int
        get() = 1 shl ordinal
}

/**
 * "Ready to switch OS?": for one setup at a time, what may happen to the apps that use Play
 * services. The apps that may stop a switch come first and open; the rest are closed sections by
 * verdict. Every row opens the app's card, where its evidence is in full.
 */
internal fun LazyListScope.switchReport(
    reports: List<SetupReport>,
    setups: Setups,
    selected: ReportSetup,
    onSelect: (ReportSetup) -> Unit,
    unfolded: Int,
    toggle: (ReportFold) -> Unit,
    onOpenCard: (String) -> Unit,
    /** The apps the user cannot do without: they lead, and are not listed again below. */
    mustHave: Set<String> = emptySet(),
    /** This phone on each system's list; null leaves the section out. */
    phone: ThisPhone? = null,
) {
    val report = reports.first { it.setup == selected }
    val mustHaveApps = report.mustHave(mustHave)
    val blocking = report.blocking(mustHave)
    item(key = "report:intro") {
        Column(
            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(R.string.report_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.report_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    // The choice first, and what it means straight under it: the rest of the tab follows from it.
    item(key = "report:setups") { Column { SetupChooser(selected, onSelect) } }
    item(key = "report:summary") { Summary(report, mustHaveApps) }
    if (phone != null) item(key = "report:phone") { Column { PhoneSection(phone, setups) } }

    item(key = "report:must-have") {
        SectionHeader(
            stringResource(R.string.report_must_have),
            count = mustHaveApps.size.takeIf { it > 0 },
            intro =
                stringResource(
                    if (mustHaveApps.isEmpty()) R.string.report_must_have_none
                    else R.string.report_must_have_intro
                ),
        )
    }
    group(mustHaveApps, key = { "must-have:" + it.packageName }) { app, position ->
        ReportRow(app, position, onOpen = { onOpenCard(app.packageName) })
    }

    val explained = report.apps.flatMap { it.parts }.distinctBy { it.use }.sortedBy { it.use }
    if (explained.isNotEmpty()) {
        val fold = ReportFold.PARTS_EXPLAINED
        val open = unfolded and fold.bit != 0
        item(key = "report:fold:" + fold.name) {
            FoldHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.report_parts_explained),
                    explained.size,
                ),
                open,
                onToggle = { toggle(fold) },
            )
        }
        if (open) {
            item(key = "report:parts") {
                Panel {
                    SelectionContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (part in explained) {
                                Text(
                                    partText(part, selected),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    item(key = "report:blocking") {
        SectionHeader(
            stringResource(R.string.report_blocking),
            count = blocking.size,
            intro =
                stringResource(
                    if (blocking.isEmpty()) R.string.report_blocking_none
                    else R.string.report_blocking_intro
                ),
        )
    }
    group(blocking, key = { "blocking:" + it.finding.app.packageName }) { app, position ->
        ReportRow(app, position, onOpen = { onOpenCard(app.finding.app.packageName) })
    }

    // Open like the section above: a bank among these is as serious, but Unhook cannot tell which.
    val checking = report.checking(mustHave)
    if (checking.isNotEmpty()) {
        item(key = "report:checking") {
            SectionHeader(
                stringResource(R.string.report_checks_phone),
                count = checking.size,
                intro = stringResource(R.string.report_checks_phone_intro),
            )
        }
        group(checking, key = { "checking:" + it.finding.app.packageName }) { app, position ->
            ReportRow(app, position, onOpen = { onOpenCard(app.finding.app.packageName) })
        }
    }

    val hasMore =
        report.googleAppCount > 0 ||
            ReportFold.entries.any { fold ->
                fold.verdict?.let { report.rest(it, mustHave).isNotEmpty() } == true
            }
    if (hasMore) {
        item(key = "report:more") { SectionHeader(stringResource(R.string.report_more)) }
    }
    for (fold in ReportFold.entries) {
        val verdict = fold.verdict ?: continue
        val apps = report.rest(verdict, mustHave)
        if (apps.isEmpty()) continue
        val open = unfolded and fold.bit != 0
        item(key = "report:fold:" + fold.name) {
            FoldHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(foldTitle(verdict)),
                    apps.size,
                ),
                open,
                onToggle = { toggle(fold) },
            )
        }
        if (open) {
            group(apps, key = { fold.name + ":" + it.finding.app.packageName }) { app, position ->
                ReportRow(app, position, onOpen = { onOpenCard(app.finding.app.packageName) })
            }
        }
    }

    if (report.googleAppCount > 0) {
        val fold = ReportFold.GOOGLE_APPS
        val open = unfolded and fold.bit != 0
        item(key = "report:fold:" + fold.name) {
            FoldHeading(
                stringResource(
                    R.string.section_with_count,
                    stringResource(R.string.report_google_apps),
                    report.googleAppCount,
                ),
                open,
                onToggle = { toggle(fold) },
            )
        }
        if (open) {
            item(key = "report:google-apps:intro") {
                Text(
                    stringResource(R.string.report_google_apps_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
                )
            }
            group(report.googleApps, key = { "google:" + it.finding.app.packageName }) {
                app,
                position ->
                GoogleAppRow(app, position, onOpen = { onOpenCard(app.finding.app.packageName) })
            }
            if (report.googleAppsUnsourced > 0) {
                item(key = "report:google-apps:unsourced") {
                    Text(
                        pluralStringResource(
                            if (report.googleApps.isEmpty()) R.plurals.report_google_apps_none
                            else R.plurals.report_google_apps_unsourced,
                            report.googleAppsUnsourced,
                            report.googleAppsUnsourced,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                    )
                }
            }
        }
    }

    item(key = "report:sources") { Sources(selected, setups) }
}

/** One of Google's own apps and what a source says it does here, with any step it needs. */
@Composable
private fun GoogleAppRow(app: GoogleAppSetup, position: GroupPosition, onOpen: () -> Unit) {
    GroupRow(position, onClick = onOpen) {
        IconHeader(app.finding.app.packageName) {
            AppName(app.finding.app.label)
            Text(
                stringResource(supportText(app.row.level)),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        app.row.note?.let { Supporting(it) }
    }
}

private fun supportText(level: Support): Int =
    when (level) {
        Support.WORKS -> R.string.support_works
        Support.PARTLY -> R.string.support_partly
        Support.DOES_NOT_WORK -> R.string.support_does_not_work
        Support.UNKNOWN -> R.string.support_unknown
    }

/**
 * The three setups as radio rows, one always chosen. Each row names the systems that use it, since
 * the user thinks in systems (GrapheneOS, CalyxOS) and the report is by setup.
 */
@Composable
private fun SetupChooser(selected: ReportSetup, onSelect: (ReportSetup) -> Unit) {
    SectionHeader(
        stringResource(R.string.report_setups_title),
        intro = stringResource(R.string.report_setups_intro),
    )
    Panel {
        Column(Modifier.selectableGroup()) {
            for (setup in ReportSetup.entries) {
                val isSelected = setup == selected
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest
                                else Color.Transparent
                            )
                            .selectable(
                                selected = isSelected,
                                onClick = { onSelect(setup) },
                                role = Role.RadioButton,
                            )
                            .padding(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RadioButton(selected = isSelected, onClick = null)
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(
                            stringResource(setupName(setup)),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            stringResource(setupSystems(setup)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * The setup's name, the systems that use it, what it means for the user's must-have apps, and how
 * many apps fall where.
 */
@Composable
private fun Summary(report: SetupReport, mustHave: List<SetupApp>) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(setupName(report.setup)),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            if (mustHave.isNotEmpty()) {
                Text(
                    mustHaveLead(mustHave.count { it.atRisk }, mustHave.size),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                pluralStringResource(
                    R.plurals.report_apps_counted,
                    report.apps.size,
                    report.apps.size,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            // Each count on a tile of its own, the number large and the verdict in words beside
            // it; two to a row, so they fit at large text.
            val format = NumberFormat.getIntegerInstance()
            for (pair in WithoutGoogle.entries.chunked(2)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (verdict in pair) {
                        Column(
                            modifier =
                                Modifier.weight(1f)
                                    .background(
                                        colors.surfaceContainerLowest,
                                        RoundedCornerShape(16.dp),
                                    )
                                    .padding(12.dp)
                                    .semantics(mergeDescendants = true) {}
                        ) {
                            Text(
                                format.format(report.count(verdict)),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Text(
                                stringResource(setupVerdictText(verdict)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(app: SetupApp, position: GroupPosition, onOpen: () -> Unit) {
    GroupRow(position, onClick = onOpen) {
        IconHeader(app.finding.app.packageName) {
            AppName(app.finding.app.label)
            Text(
                stringResource(setupVerdictText(app.verdict)),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Column(
            modifier = Modifier.padding(start = 54.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (role in app.finding.app.defaultRoles.sorted()) {
                Text(
                    stringResource(R.string.evidence_default_role, stringResource(roleText(role))),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (app.codeUnclear) {
                Text(
                    stringResource(R.string.report_row_code_unclear),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // The parts by name only; what each does here is said once, above the lists.
            if (app.parts.isNotEmpty()) {
                val names = app.parts.map { stringResource(useName(it.use)) }
                Text(
                    stringResource(R.string.report_row_parts, names.joinToString(", ")),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun partText(part: SetupPart, setup: ReportSetup): String {
    val name = stringResource(useName(part.use))
    val note = part.row?.note
    return when {
        setup == ReportSetup.NONE -> stringResource(R.string.report_part_does_not_work, name)
        part.level == Support.UNKNOWN -> stringResource(R.string.report_part_unknown, name)
        note != null -> stringResource(R.string.report_part_note, name, note)
        else -> stringResource(R.string.report_part_does_not_work, name)
    }
}

/**
 * Whether this phone can run each system, from its model as Android reports it. Above the setups,
 * since it is the first thing to know, and the same whichever setup is chosen.
 */
@Composable
private fun PhoneSection(phone: ThisPhone, setups: Setups) {
    val context = LocalContext.current
    var linkFailed by rememberSaveable { mutableStateOf(false) }
    SectionHeader(stringResource(R.string.report_phone_title))
    Panel {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.report_phone_this, phone.name, phone.device),
                    style = MaterialTheme.typography.bodyMedium,
                )
                for (fit in phone.fits) {
                    Text(fitText(fit, phone), style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    stringResource(R.string.report_phone_lineage, phone.device),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    onClick = { linkFailed = !openLink(context, phone.lineageos) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.report_phone_lineage_open))
                }
                if (linkFailed) {
                    Text(
                        stringResource(R.string.report_phone_link_failed, phone.lineageos),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    stringResource(
                        if (phone.fits.any { it is PhoneFit.Listed }) {
                            R.string.report_phone_listed_caveat
                        } else {
                            R.string.report_phone_next
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                for (fit in phone.fits) {
                    Text(
                        stringResource(
                            R.string.report_phone_source,
                            fit.list.name,
                            fit.list.url,
                            readDate(fit.list.read),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun fitText(fit: PhoneFit, phone: ThisPhone): String =
    when (fit) {
        is PhoneFit.Listed -> {
            val until = fit.device.until
            if (until == null) {
                stringResource(R.string.report_phone_listed, fit.list.name, fit.device.name)
            } else {
                stringResource(
                    R.string.report_phone_listed_until,
                    fit.list.name,
                    fit.device.name,
                    until,
                )
            }
        }
        is PhoneFit.NotListed ->
            stringResource(R.string.report_phone_not_listed, fit.list.name, fit.brand.name)
        is PhoneFit.OtherBrand ->
            stringResource(
                R.string.report_phone_other_brand,
                fit.list.name,
                orList(fit.list.brands.map { it.name }.distinct()),
                phone.maker,
            )
    }

/** "Pixel", "Pixel or Fairphone", "Pixel, Fairphone or Motorola". */
@Composable
private fun orList(names: List<String>): String =
    if (names.size < 2) {
        names.joinToString()
    } else {
        stringResource(
            R.string.report_list_or,
            names.dropLast(1).joinToString(", "),
            names.last(),
        )
    }

/** The setup summed up by the user's must-haves: "2 of your 5 must-have apps may stop you ...". */
@Composable
private fun mustHaveLead(blocking: Int, total: Int): String =
    when {
        total == 1 && blocking == 1 -> stringResource(R.string.report_must_have_lead_one_blocks)
        total == 1 -> stringResource(R.string.report_must_have_lead_one_clear)
        blocking == 0 -> pluralStringResource(R.plurals.report_must_have_lead_none, total, total)
        else -> pluralStringResource(R.plurals.report_must_have_lead, total, blocking, total)
    }

/** What the predictions for this setup rest on, with each page and the day it was read. */
@Composable
private fun Sources(setup: ReportSetup, setups: Setups) {
    Column {
        val used = setup.setup?.let { setups.sourcesFor(it) }
        SectionHeader(
            stringResource(R.string.report_sources_title),
            intro =
                stringResource(
                    if (used == null) R.string.report_sources_none
                    else R.string.report_sources_intro
                ),
        )
        if (used != null) {
            Panel {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (source in used) {
                            Column {
                                Text(source.title, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    stringResource(
                                        R.string.report_source_read,
                                        source.url,
                                        readDate(source.read),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The day a source was read, as the phone writes dates. */
private fun readDate(isoDate: String): String =
    try {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(LocalDate.parse(isoDate))
    } catch (e: Exception) {
        isoDate
    }

/** The closed sections hold the apps not already listed in the two open sections above them. */
private fun foldTitle(verdict: WithoutGoogle): Int =
    when (verdict) {
        WithoutGoogle.PARTS_MAY_NOT_WORK -> R.string.report_fold_parts
        WithoutGoogle.CANNOT_TELL -> R.string.report_fold_cannot_tell
        WithoutGoogle.NO_SIGN -> R.string.report_fold_likely_works
        WithoutGoogle.MAY_NOT_WORK -> R.string.setup_verdict_may_not_work
    }

internal fun setupName(setup: ReportSetup): Int =
    when (setup) {
        ReportSetup.NONE -> R.string.setup_none_name
        ReportSetup.MICROG -> R.string.setup_microg_name
        ReportSetup.SANDBOXED_PLAY -> R.string.setup_sandboxed_name
    }

private fun setupSystems(setup: ReportSetup): Int =
    when (setup) {
        ReportSetup.NONE -> R.string.setup_none_systems
        ReportSetup.MICROG -> R.string.setup_microg_systems
        ReportSetup.SANDBOXED_PLAY -> R.string.setup_sandboxed_systems
    }

internal fun setupVerdictText(verdict: WithoutGoogle): Int =
    when (verdict) {
        WithoutGoogle.MAY_NOT_WORK -> R.string.setup_verdict_may_not_work
        WithoutGoogle.PARTS_MAY_NOT_WORK -> R.string.setup_verdict_parts
        WithoutGoogle.NO_SIGN -> R.string.setup_verdict_likely_works
        WithoutGoogle.CANNOT_TELL -> R.string.setup_verdict_cannot_tell
    }

/** A short name for each use, for a line in the report; the card has the full sentence. */
internal fun useName(use: GoogleUse): Int =
    when (use) {
        GoogleUse.LICENCE_CHECK -> R.string.use_name_licence_check
        GoogleUse.INTEGRITY -> R.string.use_name_integrity
        GoogleUse.PUSH -> R.string.use_name_push
        GoogleUse.MAPS -> R.string.use_name_maps
        GoogleUse.SIGN_IN -> R.string.use_name_sign_in
        GoogleUse.FIDO -> R.string.use_name_fido
        GoogleUse.LOCATION -> R.string.use_name_location
        GoogleUse.PURCHASES -> R.string.use_name_purchases
        GoogleUse.PAY -> R.string.use_name_pay
        GoogleUse.CAST -> R.string.use_name_cast
        GoogleUse.GAMES -> R.string.use_name_games
        GoogleUse.PHOTOS_BACKUP -> R.string.use_name_photos_backup
        GoogleUse.AI_CORE -> R.string.use_name_ai_core
        GoogleUse.SPEECH_SERVICES -> R.string.use_name_speech
        GoogleUse.FIREBASE_MODEL -> R.string.use_name_firebase_model
        GoogleUse.BARCODES -> R.string.use_name_barcodes
        GoogleUse.VISION -> R.string.use_name_vision
        GoogleUse.ML_KIT -> R.string.use_name_ml_kit
        GoogleUse.NETWORK -> R.string.use_name_network
        GoogleUse.ADS -> R.string.use_name_ads
        GoogleUse.MEASUREMENT -> R.string.use_name_measurement
        GoogleUse.APP_SET_ID -> R.string.use_name_app_set_id
        GoogleUse.BARCODES_BUNDLED,
        GoogleUse.ML_KIT_BUNDLED,
        GoogleUse.ML_KIT_DOWNLOADS -> R.string.use_name_ml_kit
        GoogleUse.NETWORK_OWN -> R.string.use_name_network
    }
