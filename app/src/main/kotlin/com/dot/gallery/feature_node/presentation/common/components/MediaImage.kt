/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.common.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.BurstMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.core.LocalMediaDistributor
import com.dot.gallery.core.LocalMediaSelector
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Misc.rememberFavoriteIconPosition
import com.dot.gallery.core.presentation.components.CheckBox
import com.dot.gallery.core.presentation.components.LocalMediaImageRenderer
import com.dot.gallery.core.presentation.components.util.advancedShadow
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaMetadataState
import com.dot.gallery.feature_node.domain.model.getIcon
import com.dot.gallery.feature_node.domain.util.getUri
import com.dot.gallery.feature_node.domain.util.isEncrypted
import com.dot.gallery.feature_node.domain.util.isFavorite
import com.dot.gallery.feature_node.domain.util.isVideo
import com.dot.gallery.feature_node.presentation.mediaview.components.video.VideoDurationHeader
import com.dot.gallery.feature_node.presentation.mediaview.rememberedDerivedState
import com.github.panpf.sketch.request.ImageRequest
import com.github.panpf.sketch.resize.Precision
import com.github.panpf.sketch.sketch

/**
 * Per-grid hoist of the global flows every [MediaImage] cell would otherwise collect
 * individually (selection state, the favorite-icon preference, cloud sync states).
 *
 * Heavy grids (photos, mosaic) collect these once at grid scope and provide them via
 * [LocalMediaCellState] so each cell becomes a pure reader â€” no per-cell
 * `collectAsStateWithLifecycle` coroutine/observer churn while cells recycle during a fast fling.
 */
@Immutable
data class MediaCellState(
    val selectionActive: Boolean,
    val selectedMedia: Set<Long>,
    val favoriteIconPosition: String,
)

/** Null by default: callers that don't provide it (search, picker) fall back to per-cell collection. */
val LocalMediaCellState = compositionLocalOf<MediaCellState?> { null }

@Composable
fun <T : Media> MediaImage(
    modifier: Modifier = Modifier,
    media: T,
    metadataState: State<MediaMetadataState>,
    stackCount: Int = 1,
    isCloudGroup: Boolean = false,
    aspectRatio: Float = 1f,
    canClick: () -> Boolean,
    onMediaClick: (T) -> Unit,
    onItemSelect: (T) -> Unit,
) {
    val selector = LocalMediaSelector.current
    val cellState = LocalMediaCellState.current
    val selectionState: Boolean
    val selectedMedia: Set<Long>
    if (cellState != null) {
        selectionState = cellState.selectionActive
        selectedMedia = cellState.selectedMedia
    } else {
        selectionState = selector.isSelectionActive.collectAsStateWithLifecycle().value
        selectedMedia = selector.selectedMedia.collectAsStateWithLifecycle().value
    }
    val isSelected by rememberedDerivedState(selectionState, selectedMedia, media) {
        selectionState && media.id in selectedMedia
    }
    val metadata by rememberedDerivedState(metadataState.value) {
        metadataState.value.metadataMap[media.id]
    }

    val selectedSize: Dp
    val scale: Float
    val selectedShapeSize: Dp
    val strokeSize: Dp
    val strokeColor: Color
    if (selectionState) {
        selectedSize = animateDpAsState(
            targetValue = if (isSelected) 8.dp else 0.dp,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "selectedSize"
        ).value
        scale = animateFloatAsState(
            targetValue = if (isSelected) 0.88f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "scale"
        ).value
        selectedShapeSize = animateDpAsState(
            targetValue = if (isSelected) 24.dp else 0.dp,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "selectedShapeSize"
        ).value
        strokeSize = animateDpAsState(
            targetValue = if (isSelected) 3.dp else 0.dp,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "strokeSize"
        ).value
        val primaryContainerColor = MaterialTheme.colorScheme.primary
        strokeColor = animateColorAsState(
            targetValue = if (isSelected) primaryContainerColor else Color.Transparent,
            label = "strokeColor"
        ).value
    } else {
        selectedSize = 0.dp
        scale = 1f
        selectedShapeSize = 0.dp
        strokeSize = 0.dp
        strokeColor = Color.Transparent
    }
    val roundedShape = remember(selectedShapeSize) {
        RoundedCornerShape(selectedShapeSize)
    }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .clip(roundedShape)
            .combinedClickable(
                enabled = canClick(),
                onClick = {
                    if (selectionState) {
                        onItemSelect(media)
                    } else {
                        context.sketch.enqueue(
                            ImageRequest(context, media.getUri().toString()) {
                                resize(width = 600, height = 600, precision = Precision.LESS_PIXELS)
                                setExtra("realMimeType", media.mimeType)
                                if (media.isEncrypted) {
                                    setExtra(key = "mediaKeyPreviewEnc", value = media.idLessKey)
                                }
                            }
                        )
                        onMediaClick(media)
                    }
                },
                onLongClick = if (selectionState) {
                    null // No long click action when selection is active
                } else {
                    { onItemSelect(media) }
                }
            )
            .aspectRatio(aspectRatio)
            .then(modifier)
    ) {

        val renderer = LocalMediaImageRenderer.current
        renderer.RenderImage(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .aspectRatio(aspectRatio)
                .padding(selectedSize)
                .clip(roundedShape)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = roundedShape
                )
                .border(
                    width = strokeSize,
                    shape = roundedShape,
                    color = strokeColor
                ),
            model = media.getUri(),
            contentDescription = media.label,
            contentScale = ContentScale.Crop,
            signature = media
        )

        if (media.isVideo) {
            VideoDurationHeader(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(selectedSize / 1.5f)
                    .scale(scale),
                media = media
            )
        }

        AnimatedVisibility(
            visible = stackCount > 1
        ) {
            val badgeShape = RoundedCornerShape(6.dp)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(selectedSize / 1.5f)
                    .scale(scale)
                    .padding(6.dp)
                    .clip(badgeShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stackCount.toString(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    modifier = Modifier.size(12.dp),
                    imageVector = Icons.Rounded.BurstMode,
                    tint = Color.White,
                    contentDescription = null
                )
            }
        }

        val favIconPosition = cellState?.favoriteIconPosition ?: rememberFavoriteIconPosition().value
        if (media.isFavorite && favIconPosition != Settings.Misc.FAV_ICON_DISABLED) {
            val favAlignment = when (favIconPosition) {
                Settings.Misc.FAV_ICON_BOTTOM_START -> Alignment.BottomStart
                Settings.Misc.FAV_ICON_TOP_END -> Alignment.TopEnd
                Settings.Misc.FAV_ICON_TOP_START -> Alignment.TopStart
                else -> Alignment.BottomEnd
            }
            Icon(
                modifier = Modifier
                    .align(favAlignment)
                    .padding(selectedSize / 1.5f)
                    .scale(scale)
                    .padding(8.dp)
                    .size(16.dp),
                imageVector = Icons.Rounded.Favorite,
                tint = Color.Red,
                contentDescription = null
            )
        }

        if (metadata != null && metadata!!.isRelevant) {
            Icon(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(selectedSize / 1.5f)
                    .scale(scale)
                    .padding(8.dp)
                    .size(16.dp)
                    .advancedShadow(
                        cornersRadius = 8.dp,
                        shadowBlurRadius = 6.dp,
                        alpha = 0.3f
                    ),
                imageVector = metadata!!.getIcon()!!,
                tint = Color.White,
                contentDescription = null
            )
        }


        if (selectionState) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                CheckBox(
                    isChecked = isSelected
                )
            }
        }
    }
}


