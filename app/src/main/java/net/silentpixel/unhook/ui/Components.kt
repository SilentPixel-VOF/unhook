package net.silentpixel.unhook.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.scan.InstalledApp

/**
 * The building blocks every screen is made of, so the three tabs and the card read as one app. A
 * list of apps is one group of rows on a filled surface, rounded at its ends and split by a thin
 * gap, rather than a stack of outlined cards: twice the rows on a screen, and where one group ends
 * is still plain (2026-10-19, the redesign).
 */

/** Where a row sits in its group, which sets its corners and the gap above it. */
internal class GroupPosition(val index: Int, val count: Int) {
    val shape: Shape
        get() =
            RoundedCornerShape(
                topStart = if (index == 0) OUTER else INNER,
                topEnd = if (index == 0) OUTER else INNER,
                bottomStart = if (index == count - 1) OUTER else INNER,
                bottomEnd = if (index == count - 1) OUTER else INNER,
            )

    private companion object {
        val OUTER = 20.dp
        val INNER = 4.dp
    }
}

/** A list of rows as one group, each told its place in it. */
internal fun <T> LazyListScope.group(
    rows: List<T>,
    key: (T) -> Any,
    row: @Composable (T, GroupPosition) -> Unit,
) {
    itemsIndexed(rows, key = { _, it -> key(it) }) { index, it ->
        row(it, GroupPosition(index, rows.size))
    }
}

/**
 * One row of a group. With [onClick] the whole row is the button and ends in an arrow that only
 * shows it leads somewhere (the row is already announced as a button); without, its text can be
 * selected and copied, since a long press is then free for it.
 */
@Composable
internal fun GroupRow(
    position: GroupPosition,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val modifier = Modifier.fillMaxWidth().padding(top = if (position.index > 0) 2.dp else 0.dp)
    val body: @Composable () -> Unit = {
        Row(
            modifier =
                Modifier.heightIn(min = 56.dp)
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = content,
            )
            if (onClick != null) {
                Icon(
                    UnhookIcons.Open,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    val color = MaterialTheme.colorScheme.surfaceContainer
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = position.shape, color = color) {
            body()
        }
    } else {
        Surface(modifier = modifier, shape = position.shape, color = color) {
            SelectionContainer { body() }
        }
    }
}

/** A filled block of its own, for what is not a list of apps: a note, a step, the export. */
@Composable
internal fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/**
 * A section's heading, with the count beside it in words a screen reader says as one heading, and
 * the line that says what the section is for under it.
 */
@Composable
internal fun SectionHeader(title: String, count: Int? = null, intro: String? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 10.dp, start = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            if (count == null) title else stringResource(R.string.section_with_count, title, count),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        intro?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A heading inside a card's page: smaller than a section's, so the page has one top level. */
@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 16.dp).semantics { heading() },
    )
}

/**
 * The heading of a section that opens and closes: a filled row, the whole of it the button, at
 * least 56 dp high, saying in words what a tap does ("Show", "Hide"); the arrow only repeats it.
 */
@Composable
internal fun FoldHeading(text: String, open: Boolean, onToggle: () -> Unit) {
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "fold")
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(top = 12.dp, bottom = if (open) 8.dp else 0.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(role = Role.Button, onClick = onToggle)
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
                .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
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
            modifier = Modifier.rotate(turn),
        )
    }
}

/**
 * A row's first lines beside the app's icon: its name and what identifies it. What follows (the
 * evidence, the advice) goes under both, at the row's full width.
 */
@Composable
internal fun IconHeader(
    packageName: String,
    modifier: Modifier = Modifier,
    lines: @Composable ColumnScope.() -> Unit,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        AppIcon(packageName)
        Column(
            modifier = Modifier.weight(1f).padding(start = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = lines,
        )
    }
}

/** An app's name and package name beside its icon, then whether it came with the phone. */
@Composable
internal fun AppHeader(app: InstalledApp) {
    IconHeader(app.packageName) {
        AppName(app.label)
        PackageName(app.packageName)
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
internal fun AppName(label: String, modifier: Modifier = Modifier) {
    Text(
        label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}

@Composable
internal fun PackageName(packageName: String) {
    Text(
        packageName,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A line under a row's name, in the quieter colour. */
@Composable
internal fun Supporting(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * An item's points as a tag that is easy to find down the list. The ones worth most (8 and up: a
 * default app or a core service) are filled, so the big steps stand out; the number says it too.
 */
@Composable
internal fun PointsTag(text: String, strong: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .background(if (strong) colors.primary else colors.primaryContainer, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (strong) colors.onPrimary else colors.onPrimaryContainer,
            maxLines = 1,
        )
    }
}

/** A count over its label, as one sentence for a screen reader. */
@Composable
internal fun RowScope.Stat(number: String, label: String) {
    Column(
        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(number, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
