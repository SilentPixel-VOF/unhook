package net.silentpixel.unhook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistFilter
import net.silentpixel.unhook.checklist.ChecklistSearch

/**
 * The search field and the filters under the score. The field finds an app by its name or package
 * name; a filter keeps one kind of app. The filters sit behind a button that names the one chosen
 * ("Filter: Swap"), so six chips no longer stand between the score and the list; once open they
 * wrap rather than scroll sideways, since a chip pushed off the screen is a filter nobody knows is
 * there. Each chip says in words what it keeps, and a selected chip carries a tick as well as its
 * colour. Tapping the selected chip again shows everything.
 */
@Composable
internal fun SearchControls(
    search: ChecklistSearch,
    onChange: (ChecklistSearch) -> Unit,
    filtersOpen: Boolean,
    onFiltersOpen: (Boolean) -> Unit,
) {
    val focus = LocalFocusManager.current
    Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = search.query,
            onValueChange = { onChange(search.copy(query = it)) },
            label = { Text(stringResource(R.string.search_label)) },
            leadingIcon = { Icon(UnhookIcons.Search, contentDescription = null) },
            trailingIcon = {
                if (search.query.isNotEmpty()) {
                    IconButton(onClick = { onChange(search.copy(query = "")) }) {
                        Icon(
                            UnhookIcons.Clear,
                            contentDescription = stringResource(R.string.search_clear),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
        )
        val chosen = search.filter != ChecklistFilter.ALL
        val label =
            if (chosen) {
                stringResource(R.string.filter_button_on, stringResource(filterText(search.filter)))
            } else {
                stringResource(R.string.filter_button)
            }
        val open = filtersOpen
        val toggleFilters = { onFiltersOpen(!filtersOpen) }
        val content: @Composable () -> Unit = {
            Icon(UnhookIcons.Filter, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(label, modifier = Modifier.padding(start = 8.dp))
            Icon(
                UnhookIcons.Expand,
                contentDescription = null,
                modifier = Modifier.size(18.dp).rotate(if (open) 180f else 0f),
            )
        }
        if (chosen) {
            FilledTonalButton(onClick = toggleFilters, modifier = Modifier.heightIn(min = 48.dp)) {
                content()
            }
        } else {
            TextButton(onClick = toggleFilters, modifier = Modifier.heightIn(min = 48.dp)) {
                content()
            }
        }
        if (open) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (filter in ChecklistFilter.entries) {
                    val selected = search.filter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onChange(
                                search.copy(
                                    filter =
                                        if (selected && filter != ChecklistFilter.ALL) {
                                            ChecklistFilter.ALL
                                        } else {
                                            filter
                                        }
                                )
                            )
                        },
                        label = { Text(stringResource(filterText(filter))) },
                        border =
                            FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                            ),
                        leadingIcon =
                            if (selected) {
                                {
                                    Icon(
                                        UnhookIcons.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                    )
                                }
                            } else {
                                null
                            },
                    )
                }
            }
        }
    }
}

private fun filterText(filter: ChecklistFilter): Int =
    when (filter) {
        ChecklistFilter.ALL -> R.string.filter_all
        ChecklistFilter.SWAP -> R.string.filter_swap
        ChecklistFilter.DISABLE -> R.string.filter_disable
        ChecklistFilter.TRACKERS -> R.string.filter_trackers
        ChecklistFilter.PLAY_SERVICES -> R.string.filter_play_services
        ChecklistFilter.INTERNET -> R.string.filter_internet
    }
