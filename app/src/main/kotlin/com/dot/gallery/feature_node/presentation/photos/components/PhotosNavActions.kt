/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.photos.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.Settings.Misc.rememberShowSearchBarFavoriteButton
import com.dot.gallery.core.navigate
import com.dot.gallery.core.util.SdkCompat
import com.dot.gallery.feature_node.presentation.util.Screen
import kotlinx.coroutines.launch

@Composable
fun PhotosNavActions(
    showFilterButton: Boolean = false,
    isFilterActive: Boolean = false,
    onFilterClick: () -> Unit = {},
) {
    val eventHandler = LocalEventHandler.current
    val scope = rememberCoroutineScope()
    val iconColor = MaterialTheme.colorScheme.onSurface

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showFilterButton) {
            val filterScale = remember { Animatable(1f) }
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    modifier = Modifier
                        .size(40.dp)
                        .scale(filterScale.value),
                    onClick = {
                        scope.launch {
                            filterScale.animateTo(0.85f, tween(50))
                            filterScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                        onFilterClick()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = stringResource(R.string.filter),
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (isFilterActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 4.dp, end = 4.dp)
                            .size(7.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
        }

        val showFavoriteButton by rememberShowSearchBarFavoriteButton()
        if (showFavoriteButton && SdkCompat.supportsFavorites) {
            val favScale = remember { Animatable(1f) }
            IconButton(
                modifier = Modifier
                    .size(40.dp)
                    .scale(favScale.value),
                onClick = {
                    scope.launch {
                        favScale.animateTo(0.85f, tween(50))
                        favScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                    eventHandler.navigate(Screen.FavoriteScreen())
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.favorites),
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        val settingsScale = remember { Animatable(1f) }
        IconButton(
            modifier = Modifier
                .size(40.dp)
                .scale(settingsScale.value),
            onClick = {
                scope.launch {
                    settingsScale.animateTo(0.85f, tween(50))
                    settingsScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                eventHandler.navigate(Screen.SettingsScreen())
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.settings_title),
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
