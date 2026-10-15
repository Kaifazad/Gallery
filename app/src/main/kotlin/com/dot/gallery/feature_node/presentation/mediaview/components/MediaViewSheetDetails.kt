package com.dot.gallery.feature_node.presentation.mediaview.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.Constants.Animation.enterAnimation
import com.dot.gallery.core.Constants.Animation.exitAnimation
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.LocalMediaHandler
import com.dot.gallery.core.navigate
import com.dot.gallery.core.presentation.components.DragHandle
import com.dot.gallery.core.presentation.components.NavigationBarSpacer
import com.dot.gallery.feature_node.domain.model.AlbumState
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaMetadataState
import com.dot.gallery.feature_node.domain.model.Vault
import com.dot.gallery.feature_node.domain.model.VaultState
import com.dot.gallery.feature_node.domain.model.rememberLocationData
import com.dot.gallery.feature_node.domain.model.rememberMediaDateCaption
import com.dot.gallery.feature_node.domain.util.canMakeActions
import com.dot.gallery.feature_node.domain.util.fileExtension
import com.dot.gallery.feature_node.domain.util.getUri
import com.dot.gallery.feature_node.domain.util.isCloud
import com.dot.gallery.feature_node.domain.util.isEncrypted
import com.dot.gallery.feature_node.domain.util.isRaw
import com.dot.gallery.feature_node.domain.util.isTrashed
import com.dot.gallery.feature_node.domain.util.isVideo
import com.dot.gallery.feature_node.domain.util.readUriOnly
import com.dot.gallery.feature_node.presentation.exif.MetadataEditSheet
import com.dot.gallery.feature_node.presentation.mediaview.components.media.MotionPhotoShotsSection
import com.dot.gallery.feature_node.presentation.mediaview.components.media.MotionPhotoState
import com.dot.gallery.feature_node.presentation.mediaview.rememberedDerivedState
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.feature_node.presentation.util.launchWriteRequest
import com.dot.gallery.feature_node.presentation.util.printDebug
import com.dot.gallery.feature_node.presentation.util.rememberActivityResult
import com.dot.gallery.feature_node.presentation.util.rememberAppBottomSheetState
import com.dot.gallery.feature_node.presentation.util.rememberMediaInfo
import com.dot.gallery.feature_node.presentation.util.writeRequest
import kotlinx.coroutines.launch

@Composable
fun <T : Media> MediaViewSheetDetails(
    albumsState: State<AlbumState>,
    vaultState: State<VaultState>,
    metadataState: State<MediaMetadataState>,
    currentMedia: T?,
    restoreMedia: ((Vault, T, () -> Unit) -> Unit)?,
    currentVault: Vault?,
    motionPhotoState: MotionPhotoState? = null,
) {
    val metadata by rememberedDerivedState(metadataState.value, currentMedia) {
        currentMedia?.id?.let { metadataState.value.metadataMap[it] }
    }
    LaunchedEffect(metadata) {
        printDebug("Available metadata for ${currentMedia?.id}:\n${metadata.toString()}")
    }
    val handler = LocalMediaHandler.current
    val surfaceColorVariant = MaterialTheme.colorScheme.surfaceContainer
    val surfaceContainerHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val sheetCardBackgroundModifier = Modifier.background(
        color = surfaceColorVariant,
        shape = RoundedCornerShape(20.dp)
    )
    val iconBackgroundModifier = Modifier.background(
        color = surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp)
    )
    val buttonBackgroundModifier = Modifier.background(
        color = surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp)
    )
    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp
                )
            )
            .background(MaterialTheme.colorScheme.surface)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DragHandle()
        }

        AnimatedVisibility(
            modifier = Modifier.fillMaxWidth(),
            visible = currentMedia != null && !currentMedia.isTrashed,
            enter = enterAnimation,
            exit = exitAnimation
        ) {
            if (currentMedia != null) {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()

                /**
                 * -1 - none
                 * 0 - delete all
                 * 1 - delete location
                 */
                var exifDeleteMode by rememberSaveable {
                    mutableIntStateOf(-1)
                }
                val doExifEdit: () -> Unit = {
                    scope.launch {
                        handler.let {
                            when (exifDeleteMode) {
                                0 -> {
                                    if (it.deleteMediaMetadata(currentMedia)) {
                                        printDebug("Exif Attributes Updated")
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Exif Update failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                1 -> {
                                    if (it.deleteMediaGPSMetadata(currentMedia)) {
                                        printDebug("Exif Attributes Updated")
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Exif Update failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                else -> {
                                    printDebug("No Exif Attributes Updated")
                                }
                            }
                            exifDeleteMode = -1
                        }
                    }
                }
                val exifAttributesEditResult = rememberActivityResult(
                    onResultOk = doExifEdit
                )

                val dateCaption = rememberMediaDateCaption(metadata, currentMedia)
                val metadataSheetState = rememberAppBottomSheetState()
                val allMetadataEventHandler = LocalEventHandler.current
                val mediaInfoList = rememberMediaInfo(
                    media = currentMedia,
                    exifMetadata = metadata,
                    onLabelClick = {
                        if (!currentMedia.readUriOnly) {
                            scope.launch {
                                metadataSheetState.show()
                            }
                        }
                    }
                )

                val locationData = rememberLocationData(metadata)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item(key = "date_location") {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .then(sheetCardBackgroundModifier)
                                .padding(16.dp)
                        ) {
                            DateHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        enabled = !currentMedia.readUriOnly,
                                        indication = null,
                                        interactionSource = remember {
                                            MutableInteractionSource()
                                        }
                                    ) {
                                        scope.launch {
                                            metadataSheetState.show()
                                        }
                                    },
                                mediaDateCaption = dateCaption
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(state = rememberScrollState())
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (currentMedia.isRaw) {
                                    MediaInfoChip(
                                        text = currentMedia.fileExtension.toUpperCase(Locale.current),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (currentMedia.isEncrypted) {
                                    MediaInfoChip(
                                        text = stringResource(R.string.encrypted),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (currentMedia.isCloud) {
                                    MediaInfoChip(
                                        text = stringResource(R.string.cloud_media),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            LocationItem(
                                iconBackgroundModifier = iconBackgroundModifier,
                                locationData = locationData,
                                mediaUri = currentMedia.getUri()
                            )
                            AnimatedVisibility(
                                visible = currentMedia.canMakeActions && locationData != null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(21.dp))
                                            .background(
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = RoundedCornerShape(21.dp)
                                            )
                                            .clickable {
                                                scope.launch {
                                                    exifDeleteMode = 1
                                                    exifAttributesEditResult.launchWriteRequest(
                                                        currentMedia.writeRequest(
                                                            context.contentResolver
                                                        ),
                                                        doExifEdit
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GpsOff,
                                            contentDescription = stringResource(R.string.delete_location),
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.delete_location),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (motionPhotoState != null) {
                        item(key = "motion_photo") {
                            MotionPhotoShotsSection(
                                state = motionPhotoState,
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .then(sheetCardBackgroundModifier)
                                    .padding(16.dp)
                            )
                        }
                    }
                    item(key = "media_info") {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .then(sheetCardBackgroundModifier)
                                .padding(vertical = 16.dp)
                        ) {
                            mediaInfoList.forEach {
                                MediaInfoRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    label = it.label,
                                    content = it.content,
                                    icon = it.icon,
                                    iconBackgroundModifier = iconBackgroundModifier,
                                    trailingContent = {
                                        if (it.trailingIcon != null && currentMedia.canMakeActions) {
                                            MediaInfoChip(
                                                text = stringResource(R.string.edit),
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                onClick = {
                                                    scope.launch {
                                                        metadataSheetState.show()
                                                    }
                                                }
                                            )
                                        }
                                    },
                                    onClick = it.onClick
                                )
                            }
                            // Only offer "view all metadata" when there is metadata to show.
                            // metadata is null when nothing could be parsed for this item, so
                            // hiding the row avoids opening an empty metadata screen.
                            if (!currentMedia.isEncrypted && metadata != null) {
                                MediaInfoRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    label = stringResource(R.string.view_all_metadata),
                                    content = stringResource(R.string.metadata),
                                    icon = Icons.Rounded.Info,
                                    iconBackgroundModifier = iconBackgroundModifier,
                                    onClick = {
                                        allMetadataEventHandler.navigate(
                                            Screen.MetadataViewScreen.uriAndType(
                                                mediaUri = currentMedia.getUri().toString(),
                                                isVideo = currentMedia.isVideo
                                            )
                                        )
                                    }
                                )
                            }

                        }
                    }
                    item(key = "actions") {
                        MediaViewSheetActions(
                            media = currentMedia,
                            albumsState = albumsState,
                            vaults = vaultState,
                            restoreMedia = restoreMedia,
                            currentVault = currentVault
                        )
                    }
                    item(key = "spacer") {
                        NavigationBarSpacer()
                    }
                }

                if (metadataSheetState.isVisible) {
                    MetadataEditSheet(
                        state = metadataSheetState,
                        media = currentMedia,
                        metadata = metadata
                    )
                }

            }
        }
    }
}


