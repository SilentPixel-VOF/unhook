package net.silentpixel.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import java.text.NumberFormat
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.Alternative
import net.silentpixel.unhook.checklist.Card
import net.silentpixel.unhook.checklist.ChecklistItem
import net.silentpixel.unhook.checklist.Coverage
import net.silentpixel.unhook.checklist.Effort
import net.silentpixel.unhook.checklist.Link
import net.silentpixel.unhook.checklist.LinkKind
import net.silentpixel.unhook.checklist.Loss
import net.silentpixel.unhook.checklist.Platform
import net.silentpixel.unhook.checklist.Reason
import net.silentpixel.unhook.checklist.Replacement
import net.silentpixel.unhook.checklist.Verdict
import net.silentpixel.unhook.checklist.WayOut
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.ui.theme.UnhookTheme

/**
 * The card of one checklist item: what Unhook advises and why, how the Google app leaves the phone,
 * and the evidence it is Google's. The buttons hand over to other apps: a link to the phone's
 * browser, the app's page to Settings. Unhook itself disables nothing and cannot use the internet
 * (CLAUDE.md, "Hard constraints").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CardScreen(
    card: Card,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    /** The user marked this app as one the phone will not let them disable. */
    cannotDisable: Boolean = false,
    onCannotDisable: (Boolean) -> Unit = {},
    /** What Back returns to, for the button's label: the checklist or the switch report. */
    backLabel: Int = R.string.card_back,
    /**
     * Whether the user cannot do without this app; null where the switch report does not list it.
     */
    mustHave: Boolean? = null,
    onMustHave: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val showTitle by remember { derivedStateOf { scroll.value > HEADER_SCROLLED } }
    val scrolled by remember { derivedStateOf { scroll.value > 0 } }
    var settingsFailed by rememberSaveable { mutableStateOf(false) }
    val app = card.item.app
    // A feature of a core service opened from its card, by name: a page over the card, so Back
    // returns to the card where it was, its scroll kept.
    var openLoss by rememberSaveable { mutableStateOf<String?>(null) }
    val loss = card.item.replacement?.loses?.firstOrNull { it.name == openLoss }
    if (loss != null) {
        BackHandler { openLoss = null }
        LossScreen(loss, app.label, onBack = { openLoss = null }, modifier = modifier)
        return
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            UnhookIcons.Back,
                            contentDescription = stringResource(backLabel),
                        )
                    }
                },
                // The name is in full under the bar; the bar takes it up once that has scrolled
                // away, cut short if it must, so the page always says whose card it is.
                title = {
                    if (showTitle) {
                        Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            if (scrolled) MaterialTheme.colorScheme.surfaceContainer
                            else MaterialTheme.colorScheme.surface
                    ),
            )
        },
        // The one thing every card hands over to, at the bottom where it is always in reach, not
        // under every section and the evidence.
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (settingsFailed) {
                        Text(
                            stringResource(R.string.card_settings_failed, app.label),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Button(
                        onClick = { settingsFailed = !openAppSettings(context, app.packageName) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    ) {
                        Text(stringResource(R.string.card_open_settings, app.label))
                    }
                }
            }
        },
    ) { innerPadding ->
        // Selectable, so a package name, a class, a digest or an address can be copied to check
        // it elsewhere; Compose text is not selectable unless it sits in a SelectionContainer.
        SelectionContainer {
            CardBody(
                card,
                Modifier.padding(innerPadding).verticalScroll(scroll),
                cannotDisable,
                onCannotDisable,
                mustHave,
                onMustHave,
                onOpenLoss = { openLoss = it },
            )
        }
    }
}

/** How far the page scrolls, in pixels, before the bar shows the app's name: past the header. */
private const val HEADER_SCROLLED = 160

@Composable
private fun CardBody(
    card: Card,
    modifier: Modifier,
    cannotDisable: Boolean,
    onCannotDisable: (Boolean) -> Unit,
    mustHave: Boolean?,
    onMustHave: (Boolean) -> Unit,
    onOpenLoss: (String) -> Unit,
) {
    val context = LocalContext.current
    val app = card.item.app
    val replacement = card.item.replacement
    // A disabled Google app: the advice still stands (its data may still be in the account), but
    // there is no way out left to take.
    val disabled = !app.isEnabled
    // The address of the link that nothing on the phone could open, so the note sits under it.
    var failedLink by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header(card, disabled)

        when (replacement?.verdict) {
            // Another company's app: no reviewed advice, so the card says what was found and
            // leaves the choice to the user.
            null if card.certificate == null -> {
                SectionHeading(stringResource(R.string.card_section_other))
                Body(stringResource(R.string.card_other))
            }
            null -> {
                SectionHeading(stringResource(R.string.card_section_no_advice))
                Body(stringResource(R.string.card_no_advice))
            }
            Verdict.SWAP -> {
                replacement.why?.let {
                    SectionHeading(stringResource(R.string.card_section_why))
                    Body(it)
                }
                SectionHeading(stringResource(R.string.card_section_alternatives))
                for (alternative in replacement.ranked) {
                    AlternativeBlock(alternative, replacement.phoneOnly, failedLink) { url ->
                        failedLink = if (openLink(context, url)) null else url
                    }
                }

                SectionHeading(stringResource(R.string.card_section_steps))
                replacement.effort?.let {
                    Body(stringResource(R.string.card_effort, stringResource(effortText(it))))
                }
                replacement.effortNote?.let { Body(it) }
                if (replacement.steps.isEmpty()) {
                    Body(stringResource(R.string.card_steps_missing))
                }
                replacement.steps.forEachIndexed { index, step -> Step(index + 1, step) }

                SectionHeading(stringResource(R.string.card_section_after))
                WayOutText(card.wayOut, app.label, cannotDisable, onCannotDisable)
                replacement.whenDisabled?.let { Body(it) }
                Rescan(disabled)
            }
            Verdict.DISABLE -> {
                // What is lost is the whole advice for an app with nothing to swap, so it comes
                // first.
                replacement.whenDisabled?.let {
                    SectionHeading(stringResource(R.string.card_section_lose))
                    Body(it)
                }
                if (!disabled) SectionHeading(stringResource(R.string.card_section_disable))
                WayOutText(card.wayOut, app.label, cannotDisable, onCannotDisable)
                Rescan(disabled)
            }
            Verdict.LAST -> {
                SectionHeading(stringResource(R.string.card_section_last))
                replacement.why?.let { Body(it) }
                if (replacement.loses.isNotEmpty()) LossList(replacement.loses, onOpenLoss)
                WayOutText(card.wayOut, app.label, cannotDisable, onCannotDisable)
                Rescan(disabled)
            }
            Verdict.LEAVE -> {
                SectionHeading(stringResource(R.string.card_section_leave))
                replacement.why?.let { Body(it) }
                Body(
                    stringResource(
                        if (disabled) R.string.card_disabled_already else R.string.card_leave_points
                    )
                )
            }
        }

        // Everything the scan has on this app, here rather than on a tab of its own: the place a
        // user asks why it is on the list is the app. Each part on its own fill, set apart from
        // the advice above as the part for checking.
        val certificate = card.certificate
        if (certificate != null) {
            EvidencePanel(stringResource(R.string.card_section_evidence)) {
                GoogleAppEvidence(app, certificate)
            }
        }
        card.playServices?.let {
            EvidencePanel(stringResource(R.string.card_section_play_services)) {
                PlayServicesEvidence(it)
                // Here, beside what the app uses, since that is what the report predicts from.
                if (mustHave != null) {
                    Text(
                        stringResource(R.string.card_must_have_intro),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    MarkBox(R.string.card_must_have, mustHave, onMustHave)
                }
            }
        }
        if (card.trackers.isNotEmpty()) {
            EvidencePanel(stringResource(R.string.card_section_trackers)) {
                TrackerEvidence(card.trackers)
            }
        }
        if (certificate == null && (app.isSystem || app.requestsInternet != null)) {
            EvidencePanel(stringResource(R.string.card_section_facts)) { AppFacts(app) }
        }
    }
}

/**
 * The top of the card: the app's icon and whole name, its package name, then its points and why,
 * and the advice in one line on a tile of its own, so the card's answer is read before its detail.
 */
@Composable
private fun Header(card: Card, disabled: Boolean) {
    val app = card.item.app
    Row(verticalAlignment = Alignment.CenterVertically) {
        AppIcon(app.packageName, size = 56.dp)
        Column(
            modifier = Modifier.weight(1f).padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                app.label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            PackageName(app.packageName)
        }
    }
    Text(
        if (disabled) {
            stringResource(R.string.card_disabled_points)
        } else {
            stringResource(
                R.string.points_because,
                pluralStringResource(R.plurals.points, card.item.points, card.item.points),
                reasonText(card.item),
            )
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (card.item.replacement != null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Box(Modifier.padding(16.dp)) {
                AdviceLine(card.item, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** A part of the evidence: its heading and findings on a filled panel. */
@Composable
private fun EvidencePanel(title: String, content: @Composable () -> Unit) {
    Panel(Modifier.padding(top = 8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun Body(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge)
}

/** What a scan afterwards does; for an app that is disabled already, what enabling it does. */
@Composable
private fun Rescan(disabled: Boolean) {
    Body(stringResource(if (disabled) R.string.card_disabled_already else R.string.card_rescan))
}

@Composable
private fun WayOutText(
    wayOut: WayOut?,
    label: String,
    cannotDisable: Boolean,
    onCannotDisable: (Boolean) -> Unit,
) {
    when (wayOut) {
        WayOut.DISABLE -> {
            Body(stringResource(R.string.card_disable))
            // Right after the instruction: on some phones (the Oppo, 2026-10-01) Settings greys out
            // Disable for every app like this, and the scan cannot tell beforehand. So the user
            // says so here, and the checklist moves the app out of the way. What that does is said
            // only once the box is ticked, to keep the instruction short.
            MarkBox(R.string.card_cannot_disable, cannotDisable, onCannotDisable)
            if (cannotDisable) Body(stringResource(R.string.card_cannot_disable_marked))
        }
        WayOut.UNINSTALL -> Body(stringResource(R.string.card_uninstall, label))
        null -> Unit
    }
}

/** A checkbox with its words: the whole line toggles it, at least 48 dp high. */
@Composable
private fun MarkBox(label: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

private fun coverageText(coverage: Coverage): Int =
    when (coverage) {
        Coverage.FULL -> R.string.card_covers_full
        Coverage.MOST -> R.string.card_covers_most
        Coverage.PART -> R.string.card_covers_part
    }

@Composable
private fun AlternativeBlock(
    alternative: Alternative,
    phoneOnly: Boolean,
    failedLink: String?,
    onOpen: (String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        AlternativeContent(alternative, phoneOnly, failedLink, onOpen)
    }
}

@Composable
private fun AlternativeContent(
    alternative: Alternative,
    phoneOnly: Boolean,
    failedLink: String?,
    onOpen: (String) -> Unit,
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            alternative.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        // Right under the name, so the alternatives can be compared before their detail is read.
        alternative.covers?.let {
            Text(
                stringResource(coverageText(it)),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Body(alternative.note)
        alternative.missing?.let { Body(stringResource(R.string.card_alternative_missing, it)) }
        // "Only on Android" tells nothing for a job that belongs to the phone; "Also on" still
        // does.
        alternative.platforms
            ?.takeUnless { phoneOnly && it.isEmpty() }
            ?.let { Body(platformsText(it)) }
        for (link in alternative.links) {
            OutlinedButton(onClick = { onOpen(link.url) }) {
                Text(
                    stringResource(
                        when (link.kind) {
                            LinkKind.FDROID -> R.string.card_link_fdroid
                            LinkKind.SITE -> R.string.card_link_site
                            LinkKind.GITHUB -> R.string.card_link_github
                        },
                        alternative.name,
                    )
                )
            }
            // The address in full, so it is clear where the button leads before it is tapped, and
            // so it can be typed elsewhere.
            Text(
                link.url,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (failedLink == link.url) {
                Text(
                    stringResource(R.string.card_link_failed),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** Where an alternative runs: "Only on Android", or "Also on:" and the others in a fixed order. */
@Composable
private fun platformsText(platforms: List<Platform>): String =
    if (platforms.isEmpty()) {
        stringResource(R.string.card_platforms_android_only)
    } else {
        val names =
            platforms.sorted().map {
                stringResource(
                    when (it) {
                        Platform.WINDOWS -> R.string.platform_windows
                        Platform.MAC -> R.string.platform_mac
                        Platform.LINUX -> R.string.platform_linux
                        Platform.IPHONE -> R.string.platform_iphone
                        Platform.WEB -> R.string.platform_web
                    }
                )
            }
        stringResource(R.string.card_platforms_also, names.joinToString(", "))
    }

/**
 * One step of moving over, its number in a circle beside it. A screen reader hears the number and
 * the step as one sentence, as before the circle.
 */
/**
 * What goes with a core service, as two groups of rows: the features something replaces, each
 * ending in what does, then the ones nothing replaces. Ten features in one run of sentences read as
 * a wall (2026-10-20), so the split, the count above it and a short name per row let a user find
 * what they rely on at a glance; whether a feature is replaced is said by its group's heading in
 * words, not by the tint.
 */
@Composable
private fun LossList(loses: List<Loss>, onOpen: (String) -> Unit) {
    val (replaced, gone) = loses.partition { it.instead != null }
    SectionHeading(stringResource(R.string.card_section_lose))
    Body(pluralStringResource(R.plurals.card_loss_summary, loses.size, loses.size, replaced.size))
    for ((heading, group) in
        listOf(R.string.card_loss_replaced to replaced, R.string.card_loss_gone to gone)) {
        if (group.isEmpty()) continue
        LossGroupHeading(stringResource(heading, group.size))
        Column {
            group.forEachIndexed { index, loss ->
                LossRow(loss, GroupPosition(index, group.size), onOpen)
            }
        }
    }
}

@Composable
private fun LossGroupHeading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp).semantics { heading() },
    )
}

/**
 * The page a feature of a core service opens: its name and what it does, then the apps that take
 * its place in the blocks a swap's alternatives use, links and all. A feature is no app on the
 * phone, so it has no points, evidence or Settings button; Back returns to the card it came from.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LossScreen(loss: Loss, fromLabel: String, onBack: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val scrolled by remember { derivedStateOf { scroll.value > 0 } }
    var failedLink by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            UnhookIcons.Back,
                            contentDescription = stringResource(R.string.card_back_to, fromLabel),
                        )
                    }
                },
                title = { Text(fromLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            if (scrolled) MaterialTheme.colorScheme.surfaceContainer
                            else MaterialTheme.colorScheme.surface
                    ),
            )
        },
    ) { innerPadding ->
        SelectionContainer {
            Column(
                modifier =
                    Modifier.padding(innerPadding)
                        .verticalScroll(scroll)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    loss.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                )
                Text(
                    stringResource(R.string.card_loss_page_intro, fromLabel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Body(loss.what)
                SectionHeading(stringResource(R.string.card_section_alternatives))
                for (alternative in loss.ranked) {
                    AlternativeBlock(alternative, phoneOnly = false, failedLink) { url ->
                        failedLink = if (openLink(context, url)) null else url
                    }
                }
            }
        }
    }
}

/**
 * A feature's name and what it does; when something replaces it, that on a tile of its own. With an
 * app to install in its place, the row opens the page that names it, with its links.
 */
@Composable
private fun LossRow(loss: Loss, position: GroupPosition, onOpen: (String) -> Unit) {
    GroupRow(
        position,
        onClick = if (loss.alternatives.isEmpty()) null else ({ onOpen(loss.name) }),
    ) {
        Text(
            loss.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            loss.what,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        loss.instead?.let {
            val label = stringResource(R.string.card_loss_instead)
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                // The label inline rather than on a line of its own: seven of these in a row
                // made the list twice as long for one word (seen on the Oppo, 2026-10-20).
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(label)
                            append(' ')
                        }
                        append(it)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    val spoken = stringResource(R.string.card_step, number, text)
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier.size(28.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                NumberFormat.getIntegerInstance().format(number),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/**
 * Hands a link to whatever app on the phone opens web addresses. That needs no permission: the
 * other app goes online, Unhook does not. False when nothing answers, which the card then says.
 */
internal fun openLink(context: Context, url: String): Boolean =
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        true
    } catch (e: ActivityNotFoundException) {
        false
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
            requestsInternet = true,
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
        Replacement(
            packageName = "com.android.chrome",
            verdict = Verdict.SWAP,
            effort = Effort.FIVE_MINUTES,
            why = "A browser from someone else keeps your browsing out of your Google account.",
            alternatives =
                listOf(
                    Alternative(
                        "Firefox",
                        "From Mozilla.",
                        listOf(Link(LinkKind.SITE, "https://www.mozilla.org/")),
                        platforms = listOf(Platform.WINDOWS, Platform.MAC, Platform.IPHONE),
                        missing = "Nothing you would notice.",
                    )
                ),
            steps = listOf("Install it.", "Make it your default browser."),
            whenDisabled = "Links open in your new browser.",
            reviewed = "",
        )
    UnhookTheme { CardScreen(previewCard(swap, WayOut.DISABLE), onBack = {}) }
}

@Preview(showBackground = true)
@Composable
private fun CardWithoutAdvicePreview() {
    UnhookTheme { CardScreen(previewCard(null, null), onBack = {}) }
}
