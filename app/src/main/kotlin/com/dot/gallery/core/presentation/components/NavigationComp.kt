/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.core.presentation.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dot.gallery.ui.theme.isDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.dot.gallery.R
import com.dot.gallery.core.Constants
import com.dot.gallery.core.LocalMediaDistributor
import com.dot.gallery.feature_node.presentation.util.AppBottomSheetState
import com.dot.gallery.feature_node.presentation.util.rememberAppBottomSheetState
import com.dot.gallery.feature_node.domain.model.Album
import com.dot.gallery.feature_node.domain.model.AlbumSectionWithAlbums
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.dot.gallery.core.Constants.Animation.navigateInAnimation
import com.dot.gallery.core.Constants.Animation.navigateUpAnimation
import com.dot.gallery.core.Constants.Target.TARGET_FAVORITES
import com.dot.gallery.core.Constants.Target.TARGET_TRASH
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.LocalMediaSelector
import com.dot.gallery.core.Settings.Misc.rememberAllowBlur
import com.dot.gallery.core.Settings.Misc.rememberForcedLastScreen
import com.dot.gallery.core.Settings.Misc.rememberLastScreen
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Misc.rememberPhotosGroupByMonth
import com.dot.gallery.core.Settings.Misc.rememberPhotosGroupByYear
import com.dot.gallery.core.navigate
import com.dot.gallery.core.presentation.components.util.OnLifecycleEvent
import com.dot.gallery.core.presentation.components.util.permissionGranted
import com.dot.gallery.core.presentation.vm.NavigationViewModel
import com.dot.gallery.core.toggleNavigationBar
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.presentation.albums.AlbumGroupViewScreen
import com.dot.gallery.feature_node.presentation.albums.EditGroupScreen
import com.dot.gallery.feature_node.presentation.albums.AlbumsScreen

import com.dot.gallery.feature_node.presentation.albums.AlbumsViewModel
import com.dot.gallery.feature_node.presentation.albumphotos.AlbumPhotosScreen

import com.dot.gallery.feature_node.presentation.collection.CollectionViewModel
import com.dot.gallery.feature_node.presentation.collection.CollectionAlbumSelectorScreen
import com.dot.gallery.feature_node.presentation.collection.CollectionViewScreen
import com.dot.gallery.feature_node.presentation.exif.MetadataViewScreen
import com.dot.gallery.feature_node.presentation.exif.MetadataViewViewModel
import com.dot.gallery.feature_node.presentation.favorites.FavoriteScreen
import com.dot.gallery.feature_node.presentation.ignored.IgnoredScreen
import com.dot.gallery.feature_node.presentation.mediaview.MediaViewScreenRoute
import com.dot.gallery.feature_node.presentation.mediaview.rememberedDerivedState
import com.dot.gallery.feature_node.presentation.settings.SettingsScreen
import com.dot.gallery.feature_node.presentation.settings.AboutScreen
import com.dot.gallery.feature_node.presentation.settings.PrivacyPolicyScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.ColorPaletteScreen

import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsGeneralScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsMediaViewerScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsNavigationScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsSelectionActionsScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsPhotosAlbumsScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.EditBackupsViewerScreen
import com.dot.gallery.feature_node.presentation.settings.subsettings.SettingsSecurityScreen

import com.dot.gallery.feature_node.presentation.setup.SetupScreen

import com.dot.gallery.feature_node.presentation.photos.PhotosScreen
import com.dot.gallery.feature_node.presentation.trashed.TrashedGridScreen
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.feature_node.presentation.privatefolder.PrivateFolderScreen
import com.dot.gallery.feature_node.presentation.privatefolder.PrivateFolderSecuritySetupScreen
import com.dot.gallery.feature_node.presentation.privatefolder.PrivateFolderViewModel
import com.dot.gallery.feature_node.presentation.vault.VaultScreen
import com.dot.gallery.feature_node.presentation.vault.utils.rememberBiometricState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalPermissionsApi::class)
@Stable
@NonRestartableComposable
@Composable
fun NavigationComp(
    navController: NavHostController,
    paddingValues: PaddingValues,
    bottomBarState: MutableState<Boolean>,
    systemBarFollowThemeState: MutableState<Boolean>,
    toggleRotate: () -> Unit,
    isScrolling: MutableState<Boolean>
) {
    val navViewModel = hiltViewModel<NavigationViewModel>()
    val searchBarActive = rememberSaveable {
        mutableStateOf(false)
    }
    val bottomNavEntries = rememberNavigationItems()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val groupPhotosByMonth by rememberPhotosGroupByMonth()
    val groupPhotosByYear by rememberPhotosGroupByYear()
    val context = LocalContext.current
    var permissionState by rememberSaveable { mutableStateOf(context.permissionGranted(Constants.PERMISSIONS)) }
    rememberMultiplePermissionsState(Constants.PERMISSIONS) {
        permissionState = it.all { item -> item.value }
    }
    var lastStartScreen by rememberLastScreen()
    var isReady by rememberSaveable(permissionState) { mutableStateOf(false) }
    var startDest by rememberSaveable(permissionState) { mutableStateOf(Screen.PhotosScreen()) }

    LaunchedEffect(permissionState) {
        if (!isReady) {
            startDest = if (permissionState) {
                Settings.Misc.getStartDestination(context)
            } else {
                Screen.SetupScreen()
            }
            isReady = true
        }
    }

    if (!isReady) {
        return
    }
    val currentDest = remember(navController.currentDestination) {
        navController.currentDestination?.route ?: lastStartScreen
    }
    OnLifecycleEvent { _, event ->
        // No longer saving last screen
    }

    var lastShouldDisplay by rememberSaveable {
        mutableStateOf(bottomNavEntries.find { item -> item.route == currentDest } != null)
    }
    val shouldSkipAuth = rememberSaveable {
        mutableStateOf(false)
    }
    val allowBlur by rememberAllowBlur()

    LaunchedEffect(navBackStackEntry) {
        navBackStackEntry?.destination?.route?.let {
            val shouldDisplayBottomBar =
                bottomNavEntries.find { item -> item.route == it } != null && !searchBarActive.value
            if (lastShouldDisplay != shouldDisplayBottomBar) {
                bottomBarState.value = shouldDisplayBottomBar
                lastShouldDisplay = shouldDisplayBottomBar
            }
            if (it != Screen.VaultScreen()) {
                shouldSkipAuth.value = false
            }
            systemBarFollowThemeState.value =
                !((it.contains(Screen.MediaViewScreen.route) && allowBlur) || it.contains(Screen.VaultScreen()))
        }
    }
    val selector = LocalMediaSelector.current
    val eventHandler = LocalEventHandler.current

    // Preloaded viewModels
    val distributor = LocalMediaDistributor.current
    val albumsState = navViewModel.albumsState.collectAsStateWithLifecycle()
    val localPhotosState = navViewModel.photosMediaState.collectAsStateWithLifecycle()
    val metadataState = navViewModel.metadataState.collectAsStateWithLifecycle()
    val vaultState = navViewModel.vaultState.collectAsStateWithLifecycle()

    val photosState = localPhotosState

    LaunchedEffect(permissionState) {
        navViewModel.updatePermissionGranted(permissionState)
    }

    LaunchedEffect(groupPhotosByMonth) {
        navViewModel.updateGroupByMonth(groupPhotosByMonth)
    }

    LaunchedEffect(groupPhotosByYear) {
        navViewModel.updateGroupByYear(groupPhotosByYear)
    }
    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = startDest,
            enterTransition = { navigateInAnimation },
            exitTransition = { navigateUpAnimation },
            popEnterTransition = { navigateInAnimation },
            popExitTransition = { navigateUpAnimation }
        ) {
            composable(
                route = Screen.SetupScreen(),
            ) {
                LaunchedEffect(Unit) {
                    eventHandler.toggleNavigationBar(false)
                }
                SetupScreen {
                    permissionState = true
                    eventHandler.navigate(startDest)
                }
            }
            composable(
                route = Screen.PhotosScreen(),
                enterTransition = {
                    if (initialState.destination.route == Screen.AlbumsScreen()) {
                        slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 6 } + fadeIn(tween(200))
                    } else {
                        navigateInAnimation
                    }
                },
                exitTransition = {
                    if (targetState.destination.route == Screen.AlbumsScreen()) {
                        slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 6 } + fadeOut(tween(180))
                    } else {
                        navigateUpAnimation
                    }
                },
                popEnterTransition = {
                    if (initialState.destination.route == Screen.AlbumsScreen()) {
                        slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 6 } + fadeIn(tween(200))
                    } else {
                        navigateInAnimation
                    }
                },
                popExitTransition = {
                    if (targetState.destination.route == Screen.AlbumsScreen()) {
                        slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 6 } + fadeOut(tween(180))
                    } else {
                        navigateUpAnimation
                    }
                }
            ) {
                PhotosScreen(
                    paddingValues = paddingValues,
                    isScrolling = isScrolling,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this,
                    mediaState = photosState,
                    metadataState = metadataState
                )
            }
            composable(
                route = Screen.TrashedScreen()
            ) {
                val trashedMediaState = navViewModel.trashedMediaState.collectAsStateWithLifecycle()
                TrashedGridScreen(
                    paddingValues = paddingValues,
                    mediaState = trashedMediaState,
                    metadataState = metadataState,
                    clearSelection = selector::clearSelection,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.FavoriteScreen()
            ) {
                val favoritesMediaState =
                    navViewModel.favoriteMediaState.collectAsStateWithLifecycle()
                FavoriteScreen(
                    paddingValues = paddingValues,
                    mediaState = favoritesMediaState,
                    metadataState = metadataState,
                    clearSelection = selector::clearSelection,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }

            composable(
                route = Screen.AlbumsScreen(),
                enterTransition = {
                    if (initialState.destination.route == Screen.PhotosScreen()) {
                        slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 6 } + fadeIn(tween(200))
                    } else {
                        navigateInAnimation
                    }
                },
                exitTransition = {
                    if (targetState.destination.route == Screen.PhotosScreen()) {
                        slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 6 } + fadeOut(tween(180))
                    } else {
                        navigateUpAnimation
                    }
                },
                popEnterTransition = {
                    if (initialState.destination.route == Screen.PhotosScreen()) {
                        slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 6 } + fadeIn(tween(200))
                    } else {
                        navigateInAnimation
                    }
                },
                popExitTransition = {
                    if (targetState.destination.route == Screen.PhotosScreen()) {
                        slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 6 } + fadeOut(tween(180))
                    } else {
                        navigateUpAnimation
                    }
                }
            ) {
                val albumsViewModel = hiltViewModel<AlbumsViewModel>()
                val albumSectionsEnabled by Settings.Album.rememberAlbumSectionsEnabled()
                LaunchedEffect(albumSectionsEnabled) {
                    if (albumSectionsEnabled) {
                        albumsViewModel.ensureDefaultSections()
                    }
                }
                val scope = rememberCoroutineScope()
                var pendingAlbum by remember { mutableStateOf<Album?>(null) }
                var biometricAction by remember { mutableStateOf<String?>(null) }
                var pendingLockAlbum by remember { mutableStateOf<Album?>(null) }
                var pendingTrashResult by remember { mutableStateOf<ActivityResultLauncher<IntentSenderRequest>?>(null) }
                val securitySheetState = rememberAppBottomSheetState()
                val lockDisclaimerSheetState = rememberAppBottomSheetState()
                val biometricState = rememberBiometricState(
                    title = stringResource(R.string.biometric_authentication),
                    subtitle = stringResource(R.string.unlock_album_biometric_subtitle),
                    onSuccess = {
                        when (biometricAction) {
                            "open" -> pendingAlbum?.let { album ->
                                albumsViewModel.onAlbumClick(eventHandler::navigate)(album)
                            }
                            "unlock" -> pendingAlbum?.let { album ->
                                albumsViewModel.toggleAlbumLock(album)
                            }
                            "delete" -> pendingAlbum?.let { album ->
                                pendingTrashResult?.let { result ->
                                    albumsViewModel.moveAlbumToTrash(result, album)
                                }
                            }
                        }
                        pendingAlbum = null
                        biometricAction = null
                        pendingTrashResult = null
                    },
                    onFailed = {
                        pendingAlbum = null
                        biometricAction = null
                        pendingTrashResult = null
                    }
                )
                val onAlbumClickWithLock: (Album) -> Unit = remember(biometricState) {
                    { album ->
                        if (album.isLocked) {
                            if (!biometricState.isSupported) {
                                scope.launch { securitySheetState.show() }
                            } else {
                                pendingAlbum = album
                                biometricAction = "open"
                                biometricState.authenticate()
                            }
                        } else {
                            albumsViewModel.onAlbumClick(eventHandler::navigate)(album)
                        }
                    }
                }
                val onMoveAlbumToTrashWithLock: (ActivityResultLauncher<IntentSenderRequest>, Album) -> Unit = remember(biometricState) {
                    { result, album ->
                        if (album.isLocked) {
                            if (!biometricState.isSupported) {
                                scope.launch { securitySheetState.show() }
                            } else {
                                pendingAlbum = album
                                pendingTrashResult = result
                                biometricAction = "delete"
                                biometricState.authenticate()
                            }
                        } else {
                            albumsViewModel.moveAlbumToTrash(result, album)
                        }
                    }
                }
                val onLockAlbumWithCheck: (Album) -> Unit = remember(biometricState) {
                    { album ->
                        if (!biometricState.isSupported) {
                            scope.launch { securitySheetState.show() }
                        } else if (album.isLocked) {
                            pendingAlbum = album
                            biometricAction = "unlock"
                            biometricState.authenticate()
                        } else {
                            pendingLockAlbum = album
                            scope.launch { lockDisclaimerSheetState.show() }
                        }
                    }
                }
                SecurityInfoSheet(sheetState = securitySheetState)
                LockDisclaimerSheet(
                    sheetState = lockDisclaimerSheetState,
                    onConfirm = {
                        pendingLockAlbum?.let { albumsViewModel.toggleAlbumLock(it) }
                        pendingLockAlbum = null
                    }
                )
                // Album group sheet state
                val groupSheetState = rememberAppBottomSheetState()
                var groupDialogMode by remember { mutableStateOf("create") }
                var groupDialogGroupId by remember { mutableStateOf<Long?>(null) }
                var groupDialogInitialName by remember { mutableStateOf("") }
                var pendingGroupAlbum by remember { mutableStateOf<Album?>(null) }
                val deleteGroupSheetState = rememberAppBottomSheetState()
                var pendingDeleteGroupId by remember { mutableStateOf<Long?>(null) }

                val distributor = LocalMediaDistributor.current
                val albumsStateForGroups by distributor.albumsFlow.collectAsStateWithLifecycle()

                AlbumGroupSheet(
                    sheetState = groupSheetState,
                    mode = groupDialogMode,
                    initialName = groupDialogInitialName,
                    existingGroups = albumsStateForGroups.albumGroups,
                    onCreateGroup = { name ->
                        val albumId = pendingGroupAlbum?.id
                        if (albumId != null) {
                            albumsViewModel.createGroup(name, listOf(albumId))
                        } else {
                            albumsViewModel.createGroup(name, emptyList())
                        }
                        pendingGroupAlbum = null
                    },
                    onRenameGroup = { newName ->
                        groupDialogGroupId?.let { albumsViewModel.renameGroup(it, newName) }
                    },
                    onAddToExistingGroup = { groupId ->
                        pendingGroupAlbum?.let { album ->
                            albumsViewModel.addAlbumToGroup(groupId, album.id)
                        }
                        pendingGroupAlbum = null
                    }
                )

                DeleteGroupSheet(
                    sheetState = deleteGroupSheetState,
                    onConfirmDelete = {
                        pendingDeleteGroupId?.let { albumsViewModel.deleteGroup(it) }
                        pendingDeleteGroupId = null
                    }
                )

                // Collection sheet state
                val collectionSheetState = rememberAppBottomSheetState()
                var collectionDialogMode by remember { mutableStateOf("create") }
                var collectionDialogId by remember { mutableStateOf<Long?>(null) }
                var collectionDialogInitialName by remember { mutableStateOf("") }
                val deleteCollectionSheetState = rememberAppBottomSheetState()
                var pendingDeleteCollectionId by remember { mutableStateOf<Long?>(null) }

                CollectionSheet(
                    sheetState = collectionSheetState,
                    mode = collectionDialogMode,
                    initialName = collectionDialogInitialName,
                    onCreateCollection = { name ->
                        eventHandler.navigate(
                            Screen.CollectionAlbumSelectorScreen.collectionName(name)
                        )
                    },
                    onRenameCollection = { newName ->
                        collectionDialogId?.let { albumsViewModel.renameCollection(it, newName) }
                    }
                )

                DeleteCollectionSheet(
                    sheetState = deleteCollectionSheetState,
                    onConfirmDelete = {
                        pendingDeleteCollectionId?.let { albumsViewModel.deleteCollection(it) }
                        pendingDeleteCollectionId = null
                    }
                )

                // Move to section sheet state
                val moveToSectionSheetState = rememberAppBottomSheetState()
                var pendingMoveAlbum by remember { mutableStateOf<Album?>(null) }
                var pendingMoveCurrentSectionId by remember { mutableStateOf<Long?>(null) }

                MoveToSectionSheet(
                    sheetState = moveToSectionSheetState,
                    sections = albumsStateForGroups.albumSections,
                    currentSectionId = pendingMoveCurrentSectionId,
                    onMoveToSection = { sectionId ->
                        pendingMoveAlbum?.let { album ->
                            albumsViewModel.moveAlbumToSection(album.id, sectionId)
                        }
                        pendingMoveAlbum = null
                        pendingMoveCurrentSectionId = null
                    },
                    onResetOverride = {
                        pendingMoveAlbum?.let { album ->
                            albumsViewModel.resetAlbumSectionOverride(album.id)
                        }
                        pendingMoveAlbum = null
                        pendingMoveCurrentSectionId = null
                    }
                )

                AlbumsScreen(
                    onNavigate = eventHandler::navigate,
                    isScrolling = isScrolling,
                    onAlbumClick = onAlbumClickWithLock,
                    onAlbumLongClick = albumsViewModel.onAlbumLongClick,
                    filterOptions = albumsViewModel.rememberFilters(),
                    onMoveAlbumToTrash = onMoveAlbumToTrashWithLock,
                    onIgnoreAlbum = albumsViewModel::addAlbumToIgnored,
                    onLockAlbum = onLockAlbumWithCheck,
                    onGroupClick = albumsViewModel.onGroupClick(eventHandler::navigate),
                    onRenameGroup = { group ->
                        groupDialogMode = "rename"
                        groupDialogGroupId = group.group.id
                        groupDialogInitialName = group.group.label
                        scope.launch { groupSheetState.show() }
                    },
                    onDeleteGroup = { group ->
                        pendingDeleteGroupId = group.group.id
                        scope.launch { deleteGroupSheetState.show() }
                    },
                    onEditGroup = { group ->
                        eventHandler.navigate(Screen.EditGroupScreen.groupId(group.group.id))
                    },
                    onAddToGroup = { album ->
                        pendingGroupAlbum = album
                        groupDialogMode = "addToGroup"
                        groupDialogInitialName = ""
                        scope.launch { groupSheetState.show() }
                    },
                    onToggleMergeSubfolders = albumsViewModel::toggleMergeSubfolders,
                    onCollectionClick = { cwc ->
                        eventHandler.navigate(
                            Screen.CollectionViewScreen.collectionId(cwc.collection.id)
                        )
                    },
                    onCollectionRename = { cwc ->
                        collectionDialogMode = "rename"
                        collectionDialogId = cwc.collection.id
                        collectionDialogInitialName = cwc.collection.label
                        scope.launch { collectionSheetState.show() }
                    },
                    onCollectionDelete = { cwc ->
                        pendingDeleteCollectionId = cwc.collection.id
                        scope.launch { deleteCollectionSheetState.show() }
                    },
                    onCollectionTogglePin = { cwc ->
                        albumsViewModel.toggleCollectionPin(
                            cwc.collection.id,
                            !cwc.collection.isPinned
                        )
                    },
                    onCollectionEditAlbums = { cwc ->
                        eventHandler.navigate(
                            Screen.CollectionAlbumSelectorScreen.collectionId(cwc.collection.id)
                        )
                    },
                    onCreateCollection = {
                        collectionDialogMode = "create"
                        collectionDialogId = null
                        collectionDialogInitialName = ""
                        scope.launch { collectionSheetState.show() }
                    },
                    onMoveToSection = if (albumSectionsEnabled) { album ->
                        pendingMoveAlbum = album
                        pendingMoveCurrentSectionId = albumsStateForGroups.albumSections
                            .firstOrNull { swa -> swa.albums.any { it.id == album.id } }
                            ?.section?.id
                        scope.launch { moveToSectionSheetState.show() }
                    } else null,
                    onToggleSectionExpanded = { sectionWithAlbums, expanded ->
                        albumsViewModel.toggleSectionExpanded(
                            sectionWithAlbums.section.id,
                            expanded
                        )
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.AlbumViewScreen.albumAndName(),
                arguments = listOf(
                    navArgument(name = "albumId") {
                        type = NavType.LongType
                        defaultValue = -1
                    },
                    navArgument(name = "albumName") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val appName = stringResource(id = R.string.app_name)
                val argumentAlbumName = remember(backStackEntry) {
                    backStackEntry.arguments?.getString("albumName") ?: appName
                }
                val argumentAlbumId = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("albumId") ?: -1
                }
                val albumMediaState = distributor.albumPhotosMediaFlow(argumentAlbumId)
                    .collectAsStateWithLifecycle()
                AlbumPhotosScreen(
                    albumId = argumentAlbumId,
                    albumName = argumentAlbumName,
                    paddingValues = paddingValues,
                    albumMediaState = albumMediaState,
                    metadataState = metadataState,
                    isScrolling = isScrolling,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.AlbumGroupViewScreen.groupId(),
                arguments = listOf(
                    navArgument(name = "groupId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val groupId = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("groupId") ?: -1L
                }
                val albumsViewModel = hiltViewModel<AlbumsViewModel>()
                val groupViewScope = rememberCoroutineScope()
                val groupViewRenameSheetState = rememberAppBottomSheetState()
                var groupViewRenameGroupId by remember { mutableStateOf<Long?>(null) }
                var groupViewRenameInitialName by remember { mutableStateOf("") }

                AlbumGroupSheet(
                    sheetState = groupViewRenameSheetState,
                    mode = "rename",
                    initialName = groupViewRenameInitialName,
                    onRenameGroup = { newName ->
                        groupViewRenameGroupId?.let { albumsViewModel.renameGroup(it, newName) }
                    }
                )

                AlbumGroupViewScreen(
                    groupId = groupId,
                    onAlbumClick = { album ->
                        albumsViewModel.onAlbumClick(eventHandler::navigate)(album)
                    },
                    onAlbumLongClick = albumsViewModel.onAlbumLongClick,
                    onMoveAlbumToTrash = albumsViewModel::moveAlbumToTrash,
                    onIgnoreAlbum = albumsViewModel::addAlbumToIgnored,
                    onRemoveFromGroup = { album ->
                        albumsViewModel.removeAlbumFromGroup(groupId, album.id)
                    },
                    onRenameGroup = { group ->
                        groupViewRenameGroupId = group.group.id
                        groupViewRenameInitialName = group.group.label
                        groupViewScope.launch { groupViewRenameSheetState.show() }
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.EditGroupScreen.groupId(),
                arguments = listOf(
                    navArgument(name = "groupId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val groupId = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("groupId") ?: -1L
                }
                val albumsViewModel = hiltViewModel<AlbumsViewModel>()
                EditGroupScreen(
                    groupId = groupId,
                    onAddAlbum = { gId, albumId ->
                        albumsViewModel.addAlbumToGroup(gId, albumId)
                    },
                    onRemoveAlbum = { gId, albumId ->
                        albumsViewModel.removeAlbumFromGroup(gId, albumId)
                    }
                )
            }
            composable(
                route = Screen.CollectionAlbumSelectorScreen.collectionName(),
                arguments = listOf(
                    navArgument(name = "collectionName") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val collectionName = remember(backStackEntry) {
                    backStackEntry.arguments?.getString("collectionName") ?: ""
                }
                val albumsViewModel = hiltViewModel<AlbumsViewModel>()
                CollectionAlbumSelectorScreen(
                    collectionName = collectionName,
                    onCreateWithAlbums = { name, albumIds ->
                        albumsViewModel.createCollectionWithAlbums(name, albumIds)
                        navController.popBackStack()
                    },
                    onSkip = { name ->
                        albumsViewModel.createCollection(name)
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = Screen.CollectionAlbumSelectorScreen.collectionId(),
                arguments = listOf(
                    navArgument(name = "collectionId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val collectionId = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("collectionId") ?: -1L
                }
                val albumsViewModel = hiltViewModel<AlbumsViewModel>()
                CollectionAlbumSelectorScreen(
                    collectionId = collectionId,
                    onAddAlbumsToCollection = { id, albumIds ->
                        albumsViewModel.addAlbumsToCollection(id, albumIds)
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = Screen.MediaViewScreen.idAndAlbum(),
                arguments = listOf(
                    navArgument(name = "mediaId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                    navArgument(name = "albumId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val mediaId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("mediaId") ?: -1L
                }
                val albumId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("albumId") ?: -1L
                }
                val isPrivateFolder = albumId == PrivateFolderViewModel.PRIVATE_FOLDER_ALBUM_ID
                val privateFolderViewModel = if (isPrivateFolder) {
                    hiltViewModel<PrivateFolderViewModel>(
                        navController.getBackStackEntry(Screen.PrivateFolderScreen())
                    )
                } else null
                val privateFolderState = privateFolderViewModel?.mediaState?.collectAsStateWithLifecycle()
                val albumMediaState = distributor.albumPhotosMediaFlow(albumId)
                    .collectAsStateWithLifecycle()
                val mediaState by rememberedDerivedState(albumId, privateFolderState?.value, albumMediaState.value) {
                    if (isPrivateFolder) {
                        privateFolderState ?: albumMediaState
                    } else if (albumId != -1L) {
                        albumMediaState
                    } else photosState
                }

                MediaViewScreenRoute(
                    toggleRotate = toggleRotate,
                    paddingValues = paddingValues,
                    mediaId = mediaId,
                    mediaState = mediaState,
                    metadataState = metadataState,
                    albumsState = albumsState,
                    vaultState = vaultState,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.MediaViewScreen.idAndTarget(),
                arguments = listOf(
                    navArgument(name = "mediaId") {
                        type = NavType.LongType
                        defaultValue = -1
                    },
                    navArgument(name = "target") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val mediaId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("mediaId") ?: -1
                }
                val target: String? = remember(backStackEntry) {
                    backStackEntry.arguments?.getString("target")
                }
                val mediaState = remember(target) {
                    when (target) {
                        TARGET_FAVORITES -> navViewModel.favoriteMediaState
                        TARGET_TRASH -> navViewModel.trashedMediaState
                        else -> navViewModel.photosMediaState
                    }
                }.collectAsStateWithLifecycle()

                MediaViewScreenRoute(
                    toggleRotate = toggleRotate,
                    paddingValues = paddingValues,
                    mediaId = mediaId,
                    target = target,
                    mediaState = mediaState,
                    metadataState = metadataState,
                    albumsState = albumsState,
                    vaultState = vaultState,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }
            composable(
                route = Screen.SettingsScreen()
            ) {
                SettingsScreen()
            }
            composable(
                route = Screen.AboutScreen()
            ) {
                AboutScreen(onBackClick = { navController.navigateUp() })
            }
            composable(
                route = Screen.PrivacyPolicyScreen()
            ) {
                PrivacyPolicyScreen(onBackClick = { navController.navigateUp() })
            }
            composable(
                route = Screen.IgnoredScreen()
            ) {
                IgnoredScreen(
                    albumsState = albumsState
                )
            }

            composable(
                route = Screen.VaultScreen()
            ) {
                VaultScreen(
                    paddingValues = paddingValues,
                    toggleRotate = toggleRotate,
                    shouldSkipAuth = shouldSkipAuth
                )
            }

            composable(
                route = Screen.PrivateFolderScreen()
            ) {
                PrivateFolderScreen(
                    paddingValues = paddingValues,
                    isScrolling = isScrolling,
                    metadataState = metadataState,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }

            composable(
                route = Screen.PrivateFolderSecurityScreen()
            ) {
                PrivateFolderSecuritySetupScreen(
                    onBack = { navController.navigateUp() },
                    onNone = { navController.navigateUp() },
                    onDeviceSecurity = { navController.navigateUp() },
                    onCustomComplete = { navController.navigateUp() }
                )
            }





            composable(
                route = Screen.CollectionViewScreen.collectionId(),
                arguments = listOf(
                    navArgument(name = "collectionId") {
                        type = NavType.LongType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val collectionId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("collectionId") ?: -1
                }
                val collectionViewModel = hiltViewModel<CollectionViewModel>()
                val collections by collectionViewModel.collectionsWithCount.collectAsStateWithLifecycle()
                val collectionName = remember(collections, collectionId) {
                    collections.find { it.collection.id == collectionId }?.collection?.label ?: ""
                }

                CollectionViewScreen(
                    collectionId = collectionId,
                    collectionName = collectionName,
                    paddingValues = paddingValues,
                    isScrolling = isScrolling,
                    metadataState = metadataState,
                    onEditAlbums = {
                        eventHandler.navigate(
                            Screen.CollectionAlbumSelectorScreen.collectionId(collectionId)
                        )
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }

            composable(
                route = Screen.MediaViewScreen.idAndCollection(),
                arguments = listOf(
                    navArgument(name = "mediaId") {
                        type = NavType.LongType
                        defaultValue = -1
                    },
                    navArgument(name = "collectionId") {
                        type = NavType.LongType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val mediaId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("mediaId") ?: -1
                }
                val collectionId: Long = remember(backStackEntry) {
                    backStackEntry.arguments?.getLong("collectionId") ?: -1
                }

                val distributor = LocalMediaDistributor.current
                val collectionMediaFlow = remember(collectionId) {
                    distributor.collectionMediaFlow(collectionId)
                }
                val mediaState = collectionMediaFlow.collectAsStateWithLifecycle()

                MediaViewScreenRoute(
                    toggleRotate = toggleRotate,
                    paddingValues = paddingValues,
                    mediaId = mediaId,
                    target = "collection_$collectionId",
                    mediaState = mediaState,
                    metadataState = metadataState,
                    albumsState = albumsState,
                    vaultState = vaultState,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this
                )
            }

            composable(Screen.ColorPaletteScreen()) {
                ColorPaletteScreen()
            }
            composable(Screen.SettingsGeneralScreen()) {
                SettingsGeneralScreen()
            }

            composable(Screen.SettingsAppearanceScreen()) {
                ColorPaletteScreen()
            }
            composable(Screen.SettingsPhotosAlbumsScreen()) {
                SettingsPhotosAlbumsScreen()
            }
            composable(Screen.SettingsMediaViewerScreen()) {
                SettingsMediaViewerScreen()
            }
            composable(Screen.SettingsNavigationScreen()) {
                SettingsNavigationScreen()
            }
            composable(Screen.SettingsSecurityScreen()) {
                SettingsSecurityScreen()
            }

            composable(Screen.SettingsSelectionActionsScreen()) {
                SettingsSelectionActionsScreen()
            }


            composable(
                route = Screen.MetadataViewScreen.uriAndType(),
                arguments = listOf(
                    navArgument(name = "mediaUri") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument(name = "isVideo") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val mediaUri = remember(backStackEntry) {
                    backStackEntry.arguments?.getString("mediaUri") ?: ""
                }
                val isVideo = remember(backStackEntry) {
                    backStackEntry.arguments?.getBoolean("isVideo") ?: false
                }
                val metadataViewViewModel = hiltViewModel<MetadataViewViewModel>()
                val metadataViewState by metadataViewViewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(mediaUri) {
                    metadataViewViewModel.loadMetadata(mediaUri, isVideo)
                }
                MetadataViewScreen(
                    state = metadataViewState
                )
            }


        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SecurityInfoSheet(
    sheetState: AppBottomSheetState
) {
    val scope = rememberCoroutineScope()
    if (sheetState.isVisible) {
        ModalBottomSheet(
            sheetState = sheetState.sheetState,
            onDismissRequest = {
                scope.launch { sheetState.hide() }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp,
            dragHandle = { DragHandle() },
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.locked),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth()
                )
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    text = stringResource(R.string.locked_album_security_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                SetupButton(
                    onClick = {
                        scope.launch { sheetState.hide() }
                    },
                    applyHorizontalPadding = false,
                    applyBottomPadding = false,
                    applyInsets = false,
                    text = stringResource(android.R.string.ok)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LockDisclaimerSheet(
    sheetState: AppBottomSheetState,
    onConfirm: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isDark = isDarkTheme()
    val sheetBg = if (isDark) Color(0xFF161619) else Color(0xFFFFFFFF)
    val cardBg = if (isDark) Color(0xFF1E1E22) else Color(0xFFF7F8FA)
    val textPrimary = if (isDark) Color(0xFFEEEEF0) else Color(0xFF111114)
    val textSecondary = if (isDark) Color(0xFF909096) else Color(0xFF6B7280)

    if (sheetState.isVisible) {
        ModalBottomSheet(
            sheetState = sheetState.sheetState,
            onDismissRequest = {
                scope.launch { sheetState.hide() }
            },
            containerColor = sheetBg,
            tonalElevation = 0.dp,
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
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            color = cardBg,
                            shape = RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Lock Album in Gallery",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "• Protects this album inside Gallery with your fingerprint or device PIN.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textPrimary
                    )
                    Text(
                        text = "• Photos remain in device storage and can still be accessed by other apps (like Instagram or File Manager).",
                        style = MaterialTheme.typography.bodySmall,
                        color = textSecondary
                    )
                    Text(
                        text = "• To completely hide and encrypt photos from all other apps, use the Vault feature instead.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        onClick = { scope.launch { sheetState.hide() } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cardBg,
                            contentColor = textPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        onClick = {
                            onConfirm()
                            scope.launch { sheetState.hide() }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Lock Album",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
