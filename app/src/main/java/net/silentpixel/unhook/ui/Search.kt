package net.silentpixel.unhook.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import net.silentpixel.unhook.R
import net.silentpixel.unhook.checklist.ChecklistFilter
import net.silentpixel.unhook.checklist.ChecklistSearch

/**
 * The search field and the filters above the checklist. The field finds an app by its name or
 * package name; a filter keeps one kind of app. Each chip says in words what it keeps, and a
 * selected chip carries a tick as well as its colour, so the choice is never shown by colour alone.
 * Tapping the selected chip again shows everything.
 */
@Composable
internal fun SearchControls(search: ChecklistSearch, onChange: (ChecklistSearch) -> Unit) {
    val focus = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
        )
        // Wraps onto a second line rather than scrolling sideways: a chip pushed off the screen
        // is a filter nobody knows is there.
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

private fun filterText(filter: ChecklistFilter): Int =
    when (filter) {
        ChecklistFilter.ALL -> R.string.filter_all
        ChecklistFilter.SWAP -> R.string.filter_swap
        ChecklistFilter.DISABLE -> R.string.filter_disable
        ChecklistFilter.TRACKERS -> R.string.filter_trackers
        ChecklistFilter.PLAY_SERVICES -> R.string.filter_play_services
        ChecklistFilter.INTERNET -> R.string.filter_internet
    }
