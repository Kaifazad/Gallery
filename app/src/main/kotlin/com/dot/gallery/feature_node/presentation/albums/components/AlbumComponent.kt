/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.albums.components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.SdCard
import androidx.compose.ui.graphics.Color
import com.dot.gallery.core.presentation.components.ModalSheet
import com.dot.gallery.core.presentation.components.util.advancedShadow
import com.dot.gallery.ui.theme.isDarkTheme
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.LocalMediaHandler
import com.dot.gallery.core.presentation.components.LocalMediaImageRenderer
import com.dot.gallery.feature_node.domain.model.Album
import com.dot.gallery.feature_node.presentation.common.components.OptionItem
import com.dot.gallery.feature_node.presentation.common.components.OptionLayoutStyle
import com.dot.gallery.feature_node.presentation.common.components.OptionSheet
import com.dot.gallery.feature_node.presentation.picker.PickerActivityContract
import com.dot.gallery.feature_node.presentation.util.AppBottomSheetState
import com.dot.gallery.feature_node.presentation.util.formatSize
import com.dot.gallery.feature_node.presentation.util.printError
import com.dot.gallery.feature_node.presentation.util.rememberAppBottomSheetState
import com.dot.gallery.feature_node.presentation.util.rememberFeedbackManager
import com.dot.gallery.ui.theme.Shapes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AlbumComponent(
    modifier: Modifier = Modifier,
    thumbnailModifier: Modifier = Modifier,
    album: Album,
    isEnabled: Boolean = true,
    onItemClick: (Album) -> Unit,
    onMoveAlbumToTrash: ((Album) -> Unit)? = null,
    onTogglePinClick: ((Album) -> Unit)? = null,
    onToggleIgnoreClick: ((Album) -> Unit)? = null,
    onToggleLockClick: ((Album) -> Unit)? = null,
    onDeleteAlbumThumbnailClick: ((Album) -> Unit)? = null,
    onAddToGroup: ((Album) -> Unit)? = null,
    onRemoveFromGroup: ((Album) -> Unit)? = null,
    onMoveToSection: ((Album) -> Unit)? = null,
    onToggleMergeSubfolders: ((Album) -> Unit)? = null,
    isMergedSubfolder: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val appBottomSheetState = rememberAppBottomSheetState()
    Column(
        modifier = modifier
            .alpha(if (isEnabled) 1f else 0.4f)
            .padding(horizontal = 8.dp),
    ) {
        AlbumOptionSheet(
            album = album,
            appBottomSheetState = appBottomSheetState,
            onMoveAlbumToTrash = onMoveAlbumToTrash,
            onTogglePinClick = onTogglePinClick,
            onToggleIgnoreClick = onToggleIgnoreClick,
            onToggleLockClick = onToggleLockClick,
            onDeleteAlbumThumbnailClick = onDeleteAlbumThumbnailClick,
            onAddToGroup = onAddToGroup,
            onRemoveFromGroup = onRemoveFromGroup,
            onMoveToSection = onMoveToSection,
            onToggleMergeSubfolders = onToggleMergeSubfolders,
            isMergedSubfolder = isMergedSubfolder
        )
        Box(
            modifier = Modifier
                .aspectRatio(1f)
        ) {
            AlbumImage(
                modifier = thumbnailModifier,
                album = album,
                isEnabled = isEnabled,
                onItemClick = onItemClick,
                onItemLongClick = if (onTogglePinClick != null) {
                    {
                        scope.launch {
                            appBottomSheetState.show()
                        }
                    }
                } else null
            )
            if (album.isOnSdcard) {
                Icon(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(24.dp)
                        .align(Alignment.BottomEnd),
                    imageVector = Icons.Rounded.SdCard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            if (album.relativePath.startsWith("cloud/")) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .size(18.dp)
                        .advancedShadow(
                            cornersRadius = 9.dp,
                            shadowBlurRadius = 6.dp,
                            alpha = 0.3f
                        ),
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        }
        Text(
            modifier = Modifier
                .padding(top = 12.dp)
                .padding(horizontal = 16.dp),
            text = album.label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
        if (album.count > 0) {
            Text(
                modifier = Modifier
                    .padding(top = 2.dp, bottom = 16.dp)
                    .padding(horizontal = 16.dp),
                text = pluralStringResource(
                    id = R.plurals.item_count,
                    count = album.count.toInt(),
                    album.count
                ) + if (album.size > 0) " (${formatSize(album.size)})" else "",
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium,
            )
        }

    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumRowComponent(
    modifier: Modifier = Modifier,
    thumbnailModifier: Modifier = Modifier,
    album: Album,
    isEnabled: Boolean = true,
    onItemClick: (Album) -> Unit,
    onMoveAlbumToTrash: ((Album) -> Unit)? = null,
    onTogglePinClick: ((Album) -> Unit)? = null,
    onToggleIgnoreClick: ((Album) -> Unit)? = null,
    onToggleLockClick: ((Album) -> Unit)? = null,
    onAddToGroup: ((Album) -> Unit)? = null,
    onMoveToSection: ((Album) -> Unit)? = null,
    onToggleMergeSubfolders: ((Album) -> Unit)? = null,
    isMergedSubfolder: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val appBottomSheetState = rememberAppBottomSheetState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isEnabled) 1f else 0.4f)
            .height(72.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                enabled = isEnabled,
                onClick = { onItemClick(album) },
                onLongClick = if (onTogglePinClick != null) {
                    {
                        scope.launch {
                            appBottomSheetState.show()
                        }
                    }
                } else null
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumOptionSheet(
            album = album,
            appBottomSheetState = appBottomSheetState,
            onMoveAlbumToTrash = onMoveAlbumToTrash,
            onTogglePinClick = onTogglePinClick,
            onToggleLockClick = onToggleLockClick,
            onAddToGroup = onAddToGroup,
            onMoveToSection = onMoveToSection
        )
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            AlbumImage(
                modifier = thumbnailModifier,
                album = album,
                isEnabled = isEnabled,
                shape = RoundedCornerShape(12.dp),
                onItemClick = onItemClick,
                onItemLongClick = if (onTogglePinClick != null) {
                    {
                        scope.launch {
                            appBottomSheetState.show()
                        }
                    }
                } else null
            )
            if (album.isOnSdcard) {
                Icon(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(18.dp)
                        .align(Alignment.BottomEnd),
                    imageVector = Icons.Rounded.SdCard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            if (album.relativePath.startsWith("cloud/")) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .size(16.dp)
                        .advancedShadow(
                            cornersRadius = 8.dp,
                            shadowBlurRadius = 4.dp,
                            alpha = 0.3f
                        ),
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = album.label,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = pluralStringResource(
                    id = R.plurals.item_count,
                    count = album.count.toInt(),
                    album.count
                ) + if (album.size > 0) " (${formatSize(album.size)})" else "",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AlbumOptionSheet(
    album: Album,
    appBottomSheetState: AppBottomSheetState,
    onMoveAlbumToTrash: ((Album) -> Unit)? = null,
    onTogglePinClick: ((Album) -> Unit)? = null,
    onToggleIgnoreClick: ((Album) -> Unit)? = null,
    onToggleLockClick: ((Album) -> Unit)? = null,
    onDeleteAlbumThumbnailClick: ((Album) -> Unit)? = null,
    onAddToGroup: ((Album) -> Unit)? = null,
    onRemoveFromGroup: ((Album) -> Unit)? = null,
    onMoveToSection: ((Album) -> Unit)? = null,
    onToggleMergeSubfolders: ((Album) -> Unit)? = null,
    isMergedSubfolder: Boolean = false
) {
    val isCloudAlbum = remember(album) { album.relativePath.startsWith("cloud/") }
    val scope = rememberCoroutineScope()
    var isSelectingThumbnail by rememberSaveable { mutableStateOf(false) }
    val handler = LocalMediaHandler.current
    val hasThumbnail by handler.hasAlbumThumbnail(album.id)
        .collectAsStateWithLifecycle(initialValue = false)

    val pickerLauncher = rememberLauncherForActivityResult(
        PickerActivityContract(
            allowMultiple = false,
            mediaType = "image/*"
        )
    ) { uriList ->
        scope.launch {
            if (uriList.isNotEmpty()) {
                val newThumbnailUri = uriList.map { it.toUri() }.firstOrNull()
                if (newThumbnailUri != null) {
                    handler.updateAlbumThumbnail(album.id, newThumbnailUri)
                    delay(100)
                    appBottomSheetState.hide()
                } else {
                    printError("No thumbnail selected for album: ${album.label}")
                }
            }
        }
    }

    val isDark = isDarkTheme()
    val sheetBg = if (isDark) Color(0xFF161619) else Color(0xFFFFFFFF)
    val itemBg = if (isDark) Color(0xFF1E1E22) else Color(0xFFF7F8FA)
    val dividerColor = if (isDark) Color(0xFF26262B) else Color(0xFFE9ECEF)
    val textPrimary = if (isDark) Color(0xFFEEEEF0) else Color(0xFF111114)
    val textSecondary = if (isDark) Color(0xFF909096) else Color(0xFF6B7280)

    ModalSheet(
        sheetState = appBottomSheetState,
        containerColor = sheetBg,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(
                        color = if (isDark) Color(0xFF333338) else Color(0xFFD1D5DB),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                if (isSelectingThumbnail) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isSelectingThumbnail = false }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change Album Cover",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = textPrimary
                    )
                }

                AlbumCoverOptionItem(
                    icon = Icons.Rounded.FileOpen,
                    title = "Choose from Photos",
                    subtitle = "Select an image to use as album cover",
                    textColor = textPrimary,
                    containerColor = itemBg,
                    onClick = {
                        pickerLauncher.launch(Unit)
                    }
                )

                if (hasThumbnail) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AlbumCoverOptionItem(
                        icon = Icons.Rounded.Restore,
                        title = "Restore Default Cover",
                        subtitle = "Reset to first image in album",
                        textColor = textPrimary,
                        containerColor = itemBg,
                        onClick = {
                            scope.launch {
                                handler.deleteAlbumThumbnail(album.id)
                                appBottomSheetState.hide()
                            }
                        }
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (album.isLocked) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(itemBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        val renderer = LocalMediaImageRenderer.current
                        renderer.RenderImage(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop,
                            model = album.uri,
                            contentDescription = album.label,
                            signature = album
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = album.label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pluralStringResource(
                                id = R.plurals.item_count,
                                count = album.count.toInt(),
                                album.count
                            ) + if (album.size > 0) " • ${formatSize(album.size)}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary,
                            maxLines = 1
                        )
                    }
                }

                HorizontalDivider(
                    color = dividerColor,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(itemBg),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (!isCloudAlbum && onTogglePinClick != null) {
                        AlbumActionRow(
                            icon = Icons.Rounded.PushPin,
                            title = if (album.isPinned) "Unpin Album" else "Pin Album",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onTogglePinClick.invoke(album)
                                }
                            }
                        )
                    }

                    if (!isCloudAlbum) {
                        AlbumActionRow(
                            icon = Icons.Rounded.Wallpaper,
                            title = "Change Cover",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                isSelectingThumbnail = true
                            }
                        )
                    }

                    if (!isCloudAlbum && onToggleLockClick != null) {
                        AlbumActionRow(
                            icon = if (album.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            title = if (album.isLocked) "Unlock Album" else "Lock Album",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onToggleLockClick.invoke(album)
                                }
                            }
                        )
                    }

                    if (!isCloudAlbum && onAddToGroup != null) {
                        AlbumActionRow(
                            icon = Icons.Rounded.CreateNewFolder,
                            title = "Add to Group",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onAddToGroup.invoke(album)
                                }
                            }
                        )
                    }

                    if (!isCloudAlbum && onMoveToSection != null) {
                        AlbumActionRow(
                            icon = Icons.Rounded.Folder,
                            title = "Move to Section",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onMoveToSection.invoke(album)
                                }
                            }
                        )
                    }

                    if (!isCloudAlbum && onRemoveFromGroup != null) {
                        AlbumActionRow(
                            icon = Icons.Rounded.RemoveCircleOutline,
                            title = "Remove from Group",
                            textColor = textPrimary,
                            dividerColor = dividerColor,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onRemoveFromGroup.invoke(album)
                                }
                            }
                        )
                    }

                    if (onMoveAlbumToTrash != null) {
                        AlbumActionRow(
                            icon = Icons.Rounded.Delete,
                            title = "Delete Album",
                            textColor = MaterialTheme.colorScheme.error,
                            iconTint = MaterialTheme.colorScheme.error,
                            dividerColor = null,
                            onClick = {
                                scope.launch {
                                    appBottomSheetState.hide()
                                    onMoveAlbumToTrash.invoke(album)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
)
}

@Composable
private fun AlbumActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    textColor: Color,
    iconTint: Color = textColor,
    dividerColor: Color? = null,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = textColor
            )
        }
        if (dividerColor != null) {
            HorizontalDivider(
                color = dividerColor,
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 54.dp)
            )
        }
    }
}

@Composable
private fun AlbumCoverOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    textColor: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.7f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumImage(
    modifier: Modifier = Modifier,
    album: Album,
    isEnabled: Boolean,
    shape: Shape? = null,
    onItemClick: (Album) -> Unit,
    onItemLongClick: ((Album) -> Unit)?
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed.value) 32.dp else 16.dp,
        label = "cornerRadius"
    )
    val actualShape = shape ?: RoundedCornerShape(cornerRadius)
    val feedbackManager = rememberFeedbackManager()
    if (album.isLocked) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = actualShape
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = actualShape
                )
                .clip(actualShape)
                .combinedClickable(
                    enabled = isEnabled,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = { onItemClick(album) },
                    onLongClick = {
                        onItemLongClick?.let {
                            feedbackManager.vibrate()
                            it(album)
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = stringResource(R.string.locked),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
    } else if (album.id == -200L && album.count == 0L) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = actualShape
                )
                .alpha(0.8f)
                .clip(actualShape)
                .combinedClickable(
                    enabled = isEnabled,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = { onItemClick(album) },
                    onLongClick = {
                        onItemLongClick?.let {
                            feedbackManager.vibrate()
                            it(album)
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AddCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
    } else {
        val renderer = LocalMediaImageRenderer.current
        renderer.RenderImage(
            modifier = modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = actualShape
                )
                .clip(actualShape)
                .combinedClickable(
                    enabled = isEnabled,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = { onItemClick(album) },
                    onLongClick = {
                        onItemLongClick?.let {
                            feedbackManager.vibrate()
                            it(album)
                        }
                    }
                ),
            model = album.uri,
            contentDescription = album.label,
            contentScale = ContentScale.Crop,
            signature = album
        )
    }
}

