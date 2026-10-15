/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.core.presentation.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Deselect
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.LocalMediaDistributor
import com.dot.gallery.core.LocalMediaHandler
import com.dot.gallery.core.LocalMediaSelector
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Misc.rememberAllowBlur
import com.dot.gallery.core.Settings.Misc.rememberSelectionSheetConfig
import com.dot.gallery.core.Settings.Misc.rememberShowFavoriteButton
import com.dot.gallery.core.Settings.Misc.rememberShowSelectionTitles
import com.dot.gallery.core.Settings.Misc.rememberTrashEnabled
import com.dot.gallery.core.util.SdkCompat
import com.dot.gallery.feature_node.domain.model.ActionCondition
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaMetadataState
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.domain.model.SelectionAction
import com.dot.gallery.feature_node.domain.model.Vault
import com.dot.gallery.feature_node.domain.util.getUri
import com.dot.gallery.feature_node.domain.util.isCloud
import com.dot.gallery.feature_node.presentation.collection.CollectionViewModel
import com.dot.gallery.feature_node.presentation.collection.components.AddToCollectionSheet
import com.dot.gallery.feature_node.presentation.exif.CopyMediaSheet
import com.dot.gallery.feature_node.presentation.exif.MoveMediaSheet
import com.dot.gallery.feature_node.presentation.mediaview.components.MediaInfoRow
import com.dot.gallery.feature_node.presentation.mediaview.rememberedDerivedState
import com.dot.gallery.feature_node.presentation.trashed.components.TrashDialog
import com.dot.gallery.feature_node.presentation.trashed.components.TrashDialogAction
import com.dot.gallery.feature_node.presentation.util.LocalHazeState
import com.dot.gallery.feature_node.presentation.util.launchEditIntent
import com.dot.gallery.feature_node.presentation.util.rememberActivityResult
import com.dot.gallery.feature_node.presentation.util.rememberAppBottomSheetState
import com.dot.gallery.feature_node.presentation.util.rememberMediaInfo
import com.dot.gallery.feature_node.presentation.util.shareMediaWithVaultSupport
import com.dot.gallery.feature_node.presentation.vault.VaultViewModel
import com.dot.gallery.feature_node.presentation.vault.components.AddToVaultSheet
import com.dot.gallery.feature_node.presentation.vault.components.ConfirmationSheet
import com.dot.gallery.feature_node.presentation.vault.components.SelectVaultSheet
import com.dot.gallery.ui.theme.Shapes
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalHazeMaterialsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun <T : Media> BoxScope.SelectionSheet(
    modifier: Modifier = Modifier,
    allMedia: MediaState<T>,
    selectedMedia: SnapshotStateList<T>,
    collectionId: Long? = null,
    isInVault: Boolean = false,
    currentVault: Vault? = null,
) {
    val albumsState = LocalMediaDistributor.current.albumsFlow.collectAsStateWithLifecycle()
    val selector = LocalMediaSelector.current
    val isSelectionActive by selector.isSelectionActive.collectAsStateWithLifecycle()

    val handler = LocalMediaHandler.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var shouldMoveToTrash by rememberSaveable { mutableStateOf(true) }
    val trashSheetState = rememberAppBottomSheetState()
    val moveSheetState = rememberAppBottomSheetState()
    val copySheetState = rememberAppBottomSheetState()
    var showCollectionSheet by rememberSaveable { mutableStateOf(false) }
    val collectionViewModel = hiltViewModel<CollectionViewModel>()
    val vaultViewModel = hiltViewModel<VaultViewModel>()
    val vaultSheetState = rememberAppBottomSheetState()
    val vaultDeleteConfirmState = rememberAppBottomSheetState()
    val vaultRestoreConfirmState = rememberAppBottomSheetState()
    // Tracks what the vault sheet is for: "hide", "copy", or "move"
    var vaultSheetAction by rememberSaveable { mutableStateOf("hide") }
    var vaultEncryptBehavior by Settings.Vault.rememberVaultEncryptBehavior()
    val addToVaultSheetState = rememberAppBottomSheetState()
    var hideTargetVault by remember { mutableStateOf<Vault?>(null) }
    val vaults = vaultViewModel.vaultState.collectAsStateWithLifecycle()
    var showInfoSheet by rememberSaveable { mutableStateOf(false) }
    val metadataState = LocalMediaDistributor.current.metadataFlow.collectAsStateWithLifecycle(
        initialValue = MediaMetadataState()
    )
    // The fullest, unfiltered media source. The display list passed in
    // (allMedia/selectedMedia) can transiently lose items (e.g. cloud media
    // re-emitting), which would orphan an active selection and silently no-op
    // the hide. Resolving from the raw selector ids against this broader source
    // keeps local selections intact regardless of what the screen currently shows.
    val photosMediaState = LocalMediaDistributor.current.photosMediaFlow.collectAsStateWithLifecycle(
        initialValue = MediaState<Media.UriMedia>()
    )
    // Resolve the currently selected ids to hideable (non-cloud) URIs, using the
    // fullest available media so a changed display list can't drop the target.
    // Cloud items are skipped because their remote URIs can't be vault-encrypted.
    val resolveSelectedHideUris: () -> List<Uri> = resolve@{
        val ids = selector.selectedMedia.value
        if (ids.isEmpty()) return@resolve emptyList()
        val byId = HashMap<Long, Media>(ids.size)
        selectedMedia.forEach { if (it.id in ids) byId.putIfAbsent(it.id, it) }
        allMedia.media.forEach { if (it.id in ids) byId.putIfAbsent(it.id, it) }
        photosMediaState.value.media.forEach { if (it.id in ids) byId.putIfAbsent(it.id, it) }
        ids.mapNotNull { byId[it] }
            .filterNot { it.isCloud }
            .map { it.getUri() }
    }
    val result = rememberActivityResult(
        onResultOk = {
            selector.clearSelection()
            if (trashSheetState.isVisible) {
                scope.launch {
                    trashSheetState.hide()
                    shouldMoveToTrash = true
                }
            }
        }
    )
    val windowSizeClass = calculateWindowSizeClass(LocalActivity.current as Activity)
    val tabletMode = remember(windowSizeClass) {
        windowSizeClass.widthSizeClass > WindowWidthSizeClass.Compact
    }
    val sizeModifier = remember(tabletMode) {
        if (!tabletMode) Modifier.fillMaxWidth()
        else Modifier.wrapContentWidth()
    }
    val config by rememberSelectionSheetConfig()
    val sanitizedConfig = remember(config, isInVault) {
        val base = config.sanitized()
        if (isInVault && SelectionAction.ADD_TO_VAULT !in base.bottomActions) {
            base.copy(bottomActions = base.bottomActions + SelectionAction.ADD_TO_VAULT)
        } else base
    }
    val showFavoriteButton by rememberShowFavoriteButton()
    val trashEnabled = rememberTrashEnabled()

    AnimatedVisibility(
        modifier = modifier.align(Alignment.BottomCenter),
        visible = isSelectionActive,
        enter = slideInVertically { it },
        exit = slideOutVertically { it }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = 16.dp,
            border = BorderStroke(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 16.dp, bottom = 10.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top row — Clean Redesigned Cancel & Select All Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Cancel Button showing selected count
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable {
                                scope.launch { selector.clearSelection() }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.selection_dialog_close_cd),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${selectedMedia.size} selected",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Right: Actions (Info if 1, and Select All Pill)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedMedia.size == 1) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { showInfoSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = stringResource(R.string.media_details),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Select All / Deselect Pill
                        val isAllSelected = selectedMedia.size == allMedia.media.size && allMedia.media.isNotEmpty()
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .background(
                                    if (isAllSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable {
                                    scope.launch {
                                        if (isAllSelected) selector.clearSelection()
                                        else selector.addToSelection(allMedia.media.map { it.id })
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isAllSelected) Icons.Rounded.Deselect else Icons.Rounded.SelectAll,
                                contentDescription = null,
                                tint = if (isAllSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isAllSelected) stringResource(R.string.clear_selection) else stringResource(R.string.select_all),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isAllSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Middle actions if any (e.g. Collection)
                sanitizedConfig.middleActions.forEach { action ->
                    val isVisible = isActionVisible(action, collectionId, showFavoriteButton, isInVault)
                    if (isVisible) {
                        when (action) {
                            SelectionAction.COLLECTION -> {
                                val inCollection = collectionId != null
                                MiddleActionButton(
                                    icon = action.icon,
                                    text = stringResource(
                                        if (inCollection) R.string.remove_from_collection
                                        else R.string.add_to_collection
                                    ),
                                    surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    onClick = {
                                        if (inCollection) {
                                            scope.launch {
                                                selectedMedia.forEach { media ->
                                                    collectionViewModel.removeMediaFromCollection(collectionId, media.id)
                                                }
                                                selector.clearSelection()
                                            }
                                        } else {
                                            showCollectionSheet = true
                                        }
                                    }
                                )
                            }
                            else -> {}
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Bottom actions row: Share, Favorite, Move, Trash
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    sanitizedConfig.bottomActions.forEach { action ->
                        val isVisible = isActionVisible(action, collectionId, showFavoriteButton, isInVault)
                        if (isVisible && action != SelectionAction.COPY) {
                            when (action) {
                                SelectionAction.SHARE -> {
                                    SelectionBarColumn(
                                        imageVector = action.icon,
                                        title = stringResource(action.labelRes)
                                    ) {
                                        scope.launch {
                                            context.shareMediaWithVaultSupport(selectedMedia, currentVault = currentVault)
                                        }
                                    }
                                }
                                SelectionAction.FAVORITE -> {
                                    SelectionBarColumn(
                                        imageVector = action.icon,
                                        title = stringResource(action.labelRes)
                                    ) {
                                        scope.launch {
                                            handler.toggleFavorite(result = result, selectedMedia)
                                        }
                                    }
                                }
                                SelectionAction.MOVE -> {
                                    SelectionBarColumn(
                                        imageVector = action.icon,
                                        title = stringResource(action.labelRes)
                                    ) {
                                        if (isInVault) {
                                            vaultSheetAction = "move"
                                            scope.launch { vaultSheetState.show() }
                                        } else {
                                            scope.launch { moveSheetState.show() }
                                        }
                                    }
                                }
                                SelectionAction.TRASH -> {
                                    if (isInVault) {
                                        SelectionBarColumn(
                                            imageVector = action.icon,
                                            title = stringResource(R.string.trash_delete)
                                        ) {
                                            scope.launch { vaultDeleteConfirmState.show() }
                                        }
                                    } else {
                                        val trashEnabledRes = remember(trashEnabled) {
                                            if (trashEnabled.value) R.string.trash else R.string.trash_delete
                                        }
                                        SelectionBarColumn(
                                            imageVector = action.icon,
                                            title = stringResource(id = trashEnabledRes),
                                            onItemLongClick = {
                                                scope.launch {
                                                    shouldMoveToTrash = false
                                                    trashSheetState.show()
                                                }
                                            },
                                            onItemClick = {
                                                scope.launch {
                                                    shouldMoveToTrash = true
                                                    trashSheetState.show()
                                                }
                                            }
                                        )
                                    }
                                }
                                SelectionAction.ADD_TO_VAULT -> {
                                    SelectionBarColumn(
                                        imageVector = if (isInVault) Icons.Rounded.Restore else action.icon,
                                        title = stringResource(
                                            if (isInVault) R.string.restore else action.labelRes
                                        )
                                    ) {
                                        if (isInVault) {
                                            scope.launch { vaultRestoreConfirmState.show() }
                                        } else {
                                            vaultSheetAction = "hide"
                                            scope.launch { vaultSheetState.show() }
                                        }
                                    }
                                }
                                SelectionAction.EDIT -> {
                                    SelectionBarColumn(
                                        imageVector = action.icon,
                                        title = stringResource(action.labelRes)
                                    ) {
                                        selectedMedia.firstOrNull()?.let { media ->
                                            scope.launch { context.launchEditIntent(media) }
                                        }
                                    }
                                }
                                SelectionAction.ROTATE -> {
                                    SelectionBarColumn(
                                        imageVector = action.icon,
                                        title = stringResource(action.labelRes)
                                    ) {
                                        selectedMedia.forEach { media ->
                                            handler.rotateImage(media, 90)
                                        }
                                        selector.clearSelection()
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }
        }
    }

    SelectVaultSheet(
        state = vaultSheetState,
        vaultState = vaults.value,
        excludeVault = if (isInVault) vaultViewModel.currentVault.value else null,
        onVaultSelected = { targetVault ->
            scope.launch {
                when (vaultSheetAction) {
                    "copy", "move" -> {
                        val isCopy = vaultSheetAction == "copy"
                        val sourceVault = vaultViewModel.currentVault.value ?: return@launch
                        val mediaToTransfer = selectedMedia.filterIsInstance<Media.UriMedia>()
                        for (media in mediaToTransfer) {
                            vaultViewModel.transferMedia(sourceVault, targetVault, media, copy = isCopy)
                        }
                        // Switch to target vault so the user sees the result
                        vaultViewModel.currentVault.value = targetVault
                    }
                    else -> {
                        // Regular hide: encrypt into selected vault
                        if (vaultEncryptBehavior == Settings.Vault.ENCRYPT_DELETE ||
                            vaultEncryptBehavior == Settings.Vault.ENCRYPT_KEEP
                        ) {
                            val urisToHide = resolveSelectedHideUris()
                            if (urisToHide.isEmpty()) {
                                Toast.makeText(context, context.getString(R.string.vault_hide_no_local_items), Toast.LENGTH_SHORT).show()
                                return@launch
                            }
                            Toast.makeText(context, context.getString(R.string.vault_hide_in_progress), Toast.LENGTH_SHORT).show()
                            if (vaultEncryptBehavior == Settings.Vault.ENCRYPT_DELETE) {
                                vaultViewModel.encryptAndRequestDeletion(targetVault, urisToHide)
                            } else {
                                vaultViewModel.addMediaKeepOriginals(targetVault, urisToHide)
                            }
                        } else {
                            hideTargetVault = targetVault
                            addToVaultSheetState.show()
                            return@launch // Don't clear selection yet
                        }
                    }
                }
                selector.clearSelection()
            }
        }
    )

    AddToVaultSheet(
        state = addToVaultSheetState,
        onEncryptAndDelete = {
            val vault = hideTargetVault ?: return@AddToVaultSheet
            val urisToHide = resolveSelectedHideUris()
            if (urisToHide.isEmpty()) {
                Toast.makeText(context, context.getString(R.string.vault_hide_no_local_items), Toast.LENGTH_SHORT).show()
                return@AddToVaultSheet
            }
            Toast.makeText(context, context.getString(R.string.vault_hide_in_progress), Toast.LENGTH_SHORT).show()
            scope.launch {
                vaultViewModel.encryptAndRequestDeletion(vault, urisToHide)
                selector.clearSelection()
            }
        },
        onEncryptAndKeep = {
            val vault = hideTargetVault ?: return@AddToVaultSheet
            val urisToHide = resolveSelectedHideUris()
            if (urisToHide.isEmpty()) {
                Toast.makeText(context, context.getString(R.string.vault_hide_no_local_items), Toast.LENGTH_SHORT).show()
                return@AddToVaultSheet
            }
            Toast.makeText(context, context.getString(R.string.vault_hide_in_progress), Toast.LENGTH_SHORT).show()
            scope.launch {
                vaultViewModel.addMediaKeepOriginals(vault, urisToHide)
                selector.clearSelection()
            }
        },
        onBehaviorChanged = { vaultEncryptBehavior = it }
    )

    val hideResult = rememberActivityResult(onResultOk = {})
    // Show user feedback (Toast) for hide operations
    LaunchedEffect(Unit) {
        vaultViewModel.userMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
    // Collect deletion batches for permission request
    LaunchedEffect(Unit) {
        vaultViewModel.pendingDeletions.collect { leftovers ->
            if (leftovers.isNotEmpty()) {
                if (SdkCompat.supportsMediaStoreRequests) {
                    val intentSender = MediaStore.createDeleteRequest(
                        context.contentResolver,
                        leftovers
                    ).intentSender
                    val senderRequest = IntentSenderRequest.Builder(intentSender)
                        .setFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION, 0)
                        .build()
                    hideResult.launch(senderRequest)
                } else {
                    withContext(Dispatchers.IO) {
                        leftovers.forEach { uri ->
                            runCatching {
                                context.contentResolver.delete(uri, null, null)
                            }
                        }
                    }
                }
            }
        }
    }

    if (albumsState.value.albums.isNotEmpty()) {
        MoveMediaSheet(
            sheetState = moveSheetState,
            mediaList = selectedMedia,
            albumState = albumsState,
            onFinish = selector::clearSelection
        )

        CopyMediaSheet(
            sheetState = copySheetState,
            mediaList = selectedMedia,
            albumsState = albumsState,
            onFinish = selector::clearSelection
        )
    }

    TrashDialog(
        appBottomSheetState = trashSheetState,
        data = selectedMedia,
        action = remember(shouldMoveToTrash) {
            if (shouldMoveToTrash) TrashDialogAction.TRASH else TrashDialogAction.DELETE
        },
    ) {
        selector.clearSelection()
        if (shouldMoveToTrash && SdkCompat.supportsTrash) {
            handler.trashMedia(result, it, true)
        } else {
            handler.deleteMedia(result, it)
        }
    }

    ConfirmationSheet(
        state = vaultDeleteConfirmState,
        title = stringResource(R.string.vault_confirm_delete_items_title),
        summary = stringResource(R.string.vault_confirm_delete_items_summary),
        onConfirm = {
            scope.launch {
                val vault = currentVault ?: vaultViewModel.currentVault.value ?: return@launch
                selectedMedia.filterIsInstance<Media.UriMedia>().forEach { media ->
                    vaultViewModel.deleteMedia(vault, media) {}
                }
                selector.clearSelection()
            }
        }
    )

    ConfirmationSheet(
        state = vaultRestoreConfirmState,
        title = stringResource(R.string.vault_confirm_restore_title),
        summary = stringResource(R.string.vault_confirm_restore_summary),
        onConfirm = {
            scope.launch {
                val vault = currentVault ?: vaultViewModel.currentVault.value ?: return@launch
                selectedMedia.filterIsInstance<Media.UriMedia>().forEach { media ->
                    vaultViewModel.restoreMedia(vault, media) {}
                }
                selector.clearSelection()
            }
        }
    )

    AddToCollectionSheet(
        visible = showCollectionSheet,
        collections = albumsState.value.collections,
        onDismiss = { showCollectionSheet = false },
        onCollectionSelected = { collectionId ->
            collectionViewModel.addMediaListToCollection(
                collectionId,
                selectedMedia.map { it.id }
            )
            selector.clearSelection()
        },
        onCreateAndAdd = { name ->
            collectionViewModel.createCollectionAndAddMedia(
                name,
                selectedMedia.map { it.id }
            )
            selector.clearSelection()
        }
    )

    // Info bottom sheet â€” shows media details for a single selected item
    if (showInfoSheet && selectedMedia.size == 1) {
        val media = selectedMedia.first()
        val metadata = remember(metadataState.value, media) {
            metadataState.value.metadataMap[media.id]
        }
        val mediaInfoList = rememberMediaInfo(
            media = media,
            exifMetadata = metadata,
            onLabelClick = {}
        )
        ModalBottomSheet(
            onDismissRequest = { showInfoSheet = false },
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.media_details),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                mediaInfoList.forEach { info ->
                    MediaInfoRow(
                        label = info.label,
                        content = info.content,
                        icon = info.icon,
                        onClick = info.onClick,
                        onLongClick = info.onLongClick
                    )
                }
            }
        }
    }
}

private fun isActionVisible(
    action: SelectionAction,
    collectionId: Long?,
    showFavoriteButton: Boolean,
    isInVault: Boolean = false,
): Boolean {
    if (isInVault) {
        // In vault: only allow close, select_all, share, trash (delete), restore (ADD_TO_VAULT)
        return action in setOf(
            SelectionAction.CLOSE,
            SelectionAction.SELECT_ALL,
            SelectionAction.SHARE,
            SelectionAction.TRASH,
            SelectionAction.ADD_TO_VAULT,
        )
    }
    return when (action.requiresCondition) {
        ActionCondition.NONE -> true
        ActionCondition.SUPPORTS_FAVORITES -> showFavoriteButton
        ActionCondition.IN_COLLECTION -> collectionId != null
    }
}

@Composable
fun <T: Media> SelectAllAddon(
    allMedia: MediaState<T>,
) {
    val scope = rememberCoroutineScope()
    val selector = LocalMediaSelector.current
    val selectedMedia by selector.selectedMedia.collectAsStateWithLifecycle()
    val selectedAll by rememberedDerivedState(selectedMedia, allMedia) {
        selectedMedia.size == allMedia.media.size && allMedia.media.isNotEmpty()
    }
    val selectAllText = if (selectedAll) {
        stringResource(R.string.clear_selection)
    } else {
        stringResource(R.string.select_all)
    }
    val selectAllContentDesc = if (selectedAll) {
        stringResource(R.string.clear_selection)
    } else {
        stringResource(R.string.select_all)
    }

    val selectAllIcon = if (selectedAll) {
        Icons.Rounded.Deselect
    } else {
        Icons.Rounded.SelectAll
    }

    val selectAllContainerColor by animateColorAsState(
        targetValue = if (selectedAll) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
    )
    val selectAllContentColor by animateColorAsState(
        targetValue = if (selectedAll) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface
    )

    SelectionAddon(
        onClick = {
            scope.launch {
                if (selectedAll) selector.clearSelection()
                else selector.addToSelection(allMedia.media.map { it.id })
            }
        },
        text = selectAllText,
        imageVector = selectAllIcon,
        contentDescription = selectAllContentDesc,
        contentColor = selectAllContentColor,
        containerColor = selectAllContainerColor
    )
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun SelectionAddon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    imageVector: ImageVector,
    contentDescription: String,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
    text: String? = null,
) {
    val allowBlur by rememberAllowBlur()
    val backgroundModifier = remember(allowBlur) {
        if (!allowBlur) {
            Modifier.background(
                color = containerColor,
                shape = Shapes.extraLarge
            )
        } else {
            Modifier
        }
    }
    val shape = Shapes.extraLarge
    Row(
        modifier = modifier
            .shadow(elevation = 4.dp, shape = shape).clip(shape).then(backgroundModifier)
            .hazeEffect(
                state = LocalHazeState.current,
                style = HazeMaterials.thin(
                    containerColor = containerColor
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            modifier = Modifier.size(24.dp),
            imageVector = imageVector,
            colorFilter = ColorFilter.tint(contentColor),
            contentDescription = contentDescription
        )
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun MiddleActionButton(
    icon: ImageVector,
    text: String,
    surfaceColor: Color,
    onClick: () -> Unit,
) {
    val allowBlur by rememberAllowBlur()
    val shape = Shapes.extraLarge
    val backgroundModifier = remember(allowBlur) {
        if (!allowBlur) {
            Modifier.background(
                color = surfaceColor,
                shape = shape
            )
        } else {
            Modifier
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = shape).clip(shape).then(backgroundModifier)
            .hazeEffect(
                state = LocalHazeState.current,
                style = HazeMaterials.regular(
                    containerColor = surfaceColor
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(24.dp),
            imageVector = icon,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
            contentDescription = text
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun RowScope.SelectionBarColumn(
    imageVector: ImageVector,
    title: String,
    onItemLongClick: (() -> Unit)? = null,
    onItemClick: () -> Unit,
) {
    val showTitles by rememberShowSelectionTitles()
    val tintColor = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onItemClick,
                onLongClick = onItemLongClick
            )
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = imageVector,
            tint = tintColor,
            contentDescription = title,
            modifier = Modifier.size(24.dp)
        )
        if (showTitles) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.labelSmall,
                color = tintColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}


