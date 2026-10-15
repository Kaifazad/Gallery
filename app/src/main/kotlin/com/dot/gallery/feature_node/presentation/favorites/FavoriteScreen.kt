/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.favorites

import android.app.Activity
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import com.dot.gallery.core.Constants.Target.TARGET_FAVORITES
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Misc.rememberFavoritesGroupByDate
import com.dot.gallery.core.Settings.Misc.rememberFavoritesGroupMethod
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.feature_node.domain.model.Media.UriMedia
import com.dot.gallery.feature_node.domain.model.MediaMetadataState
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.presentation.common.MediaScreen
import com.dot.gallery.feature_node.presentation.favorites.components.EmptyFavorites
import com.dot.gallery.feature_node.presentation.settings.components.SettingsItem

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun FavoriteScreen(
    paddingValues: PaddingValues,
    albumName: String = stringResource(id = R.string.favorites),
    mediaState: State<MediaState<UriMedia>>,
    metadataState: State<MediaMetadataState>,
    clearSelection: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
) {
    val groupByDate by rememberFavoritesGroupByDate()
    val favoritesGroupMethod by rememberFavoritesGroupMethod()

    MediaScreen(
        paddingValues = paddingValues,
        target = TARGET_FAVORITES,
        albumName = albumName,
        mediaState = mediaState,
        metadataState = metadataState,
        allowHeaders = groupByDate,
        enableStickyHeaders = false,
        groupMethod = if (groupByDate) favoritesGroupMethod else Settings.Misc.GROUP_NORMAL,
        navActionsContent = { _, _ -> },
        emptyContent = { EmptyFavorites() },
        aboveGridContent = null,
        sharedTransitionScope = sharedTransitionScope,
        animatedContentScope = animatedContentScope,
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            clearSelection()
        }
    }
}
