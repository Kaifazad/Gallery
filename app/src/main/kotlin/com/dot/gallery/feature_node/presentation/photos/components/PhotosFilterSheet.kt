/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.photos.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.feature_node.domain.model.Album
import com.dot.gallery.feature_node.domain.model.MediaTypeFilter
import com.dot.gallery.feature_node.domain.model.PhotosFilter
import com.dot.gallery.feature_node.presentation.util.AppBottomSheetState
import com.dot.gallery.ui.theme.isDarkTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PhotosFilterSheet(
    sheetState: AppBottomSheetState,
    currentFilter: PhotosFilter,
    availableYears: List<Int>,
    availableAlbums: List<Album>,
    onApply: (PhotosFilter) -> Unit,
) {
    val scope = rememberCoroutineScope()

    if (sheetState.isVisible) {
        var filter by remember(currentFilter) { mutableStateOf(currentFilter) }

        ModalBottomSheet(
            sheetState = sheetState.sheetState,
            onDismissRequest = {
                scope.launch { sheetState.hide() }
            },
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Scrollable filter content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                ) {
                    // Title
                    Text(
                        text = stringResource(R.string.filter_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Type section
                    FilterSectionHeader(stringResource(R.string.filter_type))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        FilterChip(
                            label = stringResource(R.string.filter_all),
                            selected = filter.mediaType == MediaTypeFilter.ALL,
                            onClick = { filter = filter.copy(mediaType = MediaTypeFilter.ALL) }
                        )
                        FilterChip(
                            label = stringResource(R.string.photos),
                            selected = filter.mediaType == MediaTypeFilter.PHOTOS,
                            onClick = { filter = filter.copy(mediaType = MediaTypeFilter.PHOTOS) }
                        )
                        FilterChip(
                            label = stringResource(R.string.videos),
                            selected = filter.mediaType == MediaTypeFilter.VIDEOS,
                            onClick = { filter = filter.copy(mediaType = MediaTypeFilter.VIDEOS) }
                        )
                    }

                    // Status section
                    FilterSectionHeader(stringResource(R.string.filter_status))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        FilterChip(
                            label = stringResource(R.string.favorites),
                            selected = filter.favoritesOnly,
                            onClick = { filter = filter.copy(favoritesOnly = !filter.favoritesOnly) }
                        )
                    }

                    // Time section
                    if (availableYears.isNotEmpty()) {
                        FilterSectionHeader(stringResource(R.string.filter_time))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            availableYears.forEach { year ->
                                FilterChip(
                                    label = year.toString(),
                                    selected = year in filter.selectedYears,
                                    onClick = {
                                        val newYears = filter.selectedYears.toMutableSet()
                                        if (year in newYears) newYears.remove(year) else newYears.add(year)
                                        filter = filter.copy(selectedYears = newYears)
                                    }
                                )
                            }
                        }
                    }

                    // Source (Albums) section
                    if (availableAlbums.isNotEmpty()) {
                        FilterSectionHeader(stringResource(R.string.filter_source))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            availableAlbums.forEach { album ->
                                FilterChip(
                                    label = album.label,
                                    selected = album.id in filter.selectedAlbumIds,
                                    onClick = {
                                        val newIds = filter.selectedAlbumIds.toMutableSet()
                                        if (album.id in newIds) newIds.remove(album.id) else newIds.add(album.id)
                                        filter = filter.copy(selectedAlbumIds = newIds)
                                    }
                                )
                            }
                        }
                    }
                }

                // Pinned bottom buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isDark = isDarkTheme()
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color(0xFF222222) else Color(0xFFF2F2F2),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = { filter = PhotosFilter() }
                    ) {
                        Text(
                            text = stringResource(R.string.filter_reset),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        onClick = {
                            onApply(filter)
                            scope.launch { sheetState.hide() }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.filter_apply),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isDark = isDarkTheme()
    val unselectedBg = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF2F2F2)
    val selectedBg = MaterialTheme.colorScheme.primary
    val selectedContent = MaterialTheme.colorScheme.onPrimary
    val unselectedContent = MaterialTheme.colorScheme.onSurfaceVariant

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) selectedBg else unselectedBg,
        label = "chipBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedContent else unselectedContent,
        label = "chipContent"
    )

    val shape = RoundedCornerShape(12.dp)
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = contentColor,
        modifier = Modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}
