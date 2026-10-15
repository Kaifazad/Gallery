/*
 * SPDX-FileCopyrightText: 2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.albumphotos.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.Settings.Album.LastSort
import com.dot.gallery.core.presentation.components.FilterKind
import com.dot.gallery.feature_node.domain.util.OrderType
import com.dot.gallery.ui.core.Icons as GalleryIcons
import com.dot.gallery.ui.core.icons.SortMinimal
import com.dot.gallery.ui.theme.isDarkTheme

import androidx.compose.material.icons.rounded.FilterList

@Composable
fun AlbumSortDropdown(
    modifier: Modifier = Modifier,
    currentSort: LastSort,
    onSortChange: (LastSort) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            modifier = Modifier.size(40.dp),
            onClick = { expanded = true }
        ) {
            Icon(
                imageVector = Icons.Rounded.FilterList,
                contentDescription = stringResource(R.string.sort),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            // Date taken option
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sort_by_date_taken)) },
                onClick = {
                    onSortChange(currentSort.copy(kind = FilterKind.DATE))
                    expanded = false
                },
                trailingIcon = {
                    if (currentSort.kind == FilterKind.DATE) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                    }
                }
            )

            // Date modified option
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sort_by_date_modified)) },
                onClick = {
                    onSortChange(currentSort.copy(kind = FilterKind.DATE_MODIFIED))
                    expanded = false
                },
                trailingIcon = {
                    if (currentSort.kind == FilterKind.DATE_MODIFIED) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                    }
                }
            )

            // File name option
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sort_by_file_name)) },
                onClick = {
                    onSortChange(currentSort.copy(kind = FilterKind.NAME))
                    expanded = false
                },
                trailingIcon = {
                    if (currentSort.kind == FilterKind.NAME) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                    }
                }
            )

            HorizontalDivider()

            // Ascending/Descending toggle
            DropdownMenuItem(
                text = {
                    Text(
                        if (currentSort.orderType == OrderType.Descending)
                            stringResource(R.string.sort_descending)
                        else
                            stringResource(R.string.sort_ascending)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (currentSort.orderType == OrderType.Descending)
                            Icons.Rounded.KeyboardArrowDown
                        else
                            Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null
                    )
                },
                onClick = {
                    val newOrder = if (currentSort.orderType == OrderType.Ascending)
                        OrderType.Descending
                    else
                        OrderType.Ascending
                    onSortChange(currentSort.copy(orderType = newOrder))
                    expanded = false
                }
            )
        }
    }
}


