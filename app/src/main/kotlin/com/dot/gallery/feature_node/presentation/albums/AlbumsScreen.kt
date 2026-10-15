/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.albums

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.feature_node.presentation.common.components.GridPinchZoomLayout
import com.dot.gallery.feature_node.presentation.common.components.rememberGridPinchZoomState
import com.dot.gallery.R
import com.dot.gallery.core.Constants.Animation.enterAnimation
import com.dot.gallery.core.Constants.Animation.exitAnimation
import com.dot.gallery.core.Constants.albumCellsList
import com.dot.gallery.core.LocalMediaDistributor
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Album.rememberAlbumGridSize
import com.dot.gallery.core.Settings.Album.rememberLastSort
import com.dot.gallery.core.Settings.Album.rememberLastViewType
import com.dot.gallery.core.presentation.components.EmptyAlbum
import com.dot.gallery.core.presentation.components.Error
import com.dot.gallery.core.presentation.components.FilterButton
import com.dot.gallery.core.presentation.components.FilterKind
import com.dot.gallery.core.presentation.components.FilterOption
import com.dot.gallery.core.presentation.components.LoadingAlbum
import com.dot.gallery.feature_node.domain.model.Album
import com.dot.gallery.feature_node.domain.model.AlbumGroupWithAlbums
import com.dot.gallery.feature_node.domain.model.AlbumSectionWithAlbums
import com.dot.gallery.feature_node.presentation.albums.components.AlbumSectionHeader
import com.dot.gallery.feature_node.domain.model.CollectionWithCount
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.domain.util.MediaOrder
import com.dot.gallery.feature_node.presentation.albums.components.AlbumComponent
import com.dot.gallery.feature_node.presentation.albums.components.AlbumGroupComponent
import com.dot.gallery.feature_node.presentation.albums.components.AlbumGroupRowComponent
import com.dot.gallery.feature_node.presentation.albums.components.AlbumRowComponent
import com.dot.gallery.feature_node.presentation.albums.components.CarouselPinnedAlbums
import com.dot.gallery.feature_node.presentation.collection.components.CollectionComponent
import com.dot.gallery.feature_node.presentation.collection.components.CollectionRowComponent
import com.dot.gallery.core.Constants.ALBUM_ID_VIDEOS
import com.dot.gallery.feature_node.domain.util.isVideo
import com.dot.gallery.feature_node.presentation.albums.components.VideoCardComponent
import com.dot.gallery.feature_node.presentation.collection.components.CreateCollectionComponent
import com.dot.gallery.feature_node.presentation.collection.components.CreateCollectionRowComponent
import com.dot.gallery.feature_node.presentation.photos.components.PhotosNavActions
import com.dot.gallery.feature_node.presentation.util.LocalHazeState
import com.dot.gallery.feature_node.presentation.util.mediaSharedElement
import com.dot.gallery.feature_node.presentation.util.rememberActivityResult
import com.dot.gallery.feature_node.presentation.util.rememberBottomBarInset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import com.dot.gallery.core.util.SdkCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Delete
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.ui.core.Icons as GalleryIcons
import com.dot.gallery.ui.core.icons.Encrypted
import com.dot.gallery.ui.core.icons.HeartMinimal
import com.dot.gallery.ui.core.icons.TrashMinimal
import com.dot.gallery.ui.theme.isDarkTheme
import dev.chrisbanes.haze.LocalHazeStyle
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AlbumsScreen(
    onNavigate: (String) -> Unit = {},
    filterOptions: SnapshotStateList<FilterOption>,
    isScrolling: MutableState<Boolean>,
    onAlbumClick: (Album) -> Unit,
    onAlbumLongClick: (Album) -> Unit,
    onMoveAlbumToTrash: (ActivityResultLauncher<IntentSenderRequest>, Album) -> Unit,
    onIgnoreAlbum: (Album) -> Unit,
    onLockAlbum: (Album) -> Unit,
    onGroupClick: (AlbumGroupWithAlbums) -> Unit = {},
    onRenameGroup: (AlbumGroupWithAlbums) -> Unit = {},
    onDeleteGroup: (AlbumGroupWithAlbums) -> Unit = {},
    onEditGroup: (AlbumGroupWithAlbums) -> Unit = {},
    onAddToGroup: ((Album) -> Unit)? = null,
    onToggleMergeSubfolders: ((Album) -> Unit)? = null,
    onCollectionClick: (CollectionWithCount) -> Unit = {},
    onCollectionRename: (CollectionWithCount) -> Unit = {},
    onCollectionDelete: (CollectionWithCount) -> Unit = {},
    onCollectionTogglePin: (CollectionWithCount) -> Unit = {},
    onCollectionEditAlbums: (CollectionWithCount) -> Unit = {},
    onCreateCollection: () -> Unit = {},
    onMoveToSection: ((Album) -> Unit)? = null,
    onToggleSectionExpanded: (AlbumSectionWithAlbums, Boolean) -> Unit = { _, _ -> },
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
) {
    val distributor = LocalMediaDistributor.current
    val mergedSubfolderAlbums by distributor.mergedSubfolderAlbumsFlow.collectAsStateWithLifecycle()
    val mergedSubfolderIds = remember(mergedSubfolderAlbums) {
        mergedSubfolderAlbums.mapTo(HashSet()) { it.id }
    }
    val mediaState = distributor.photosMediaFlow.collectAsStateWithLifecycle(
        context = Dispatchers.IO,
        initialValue = MediaState()
    )
    val albumsState = distributor.albumsFlow.collectAsStateWithLifecycle()
    val videoCount = remember(mediaState.value.media) {
        mediaState.value.media.count { it.isVideo }
    }
    val latestVideo = remember(mediaState.value.media) {
        mediaState.value.media.firstOrNull { it.isVideo }
    }

    var lastCellIndex by rememberAlbumGridSize()

    val pinchState = rememberGridPinchZoomState(
        cellsList = albumCellsList,
        initialCellsIndex = lastCellIndex
    )
    val listState = rememberLazyListState()
    var viewType by rememberLastViewType()

    LaunchedEffect(pinchState.isZooming) {
        lastCellIndex = albumCellsList.indexOf(pinchState.currentCells)
    }
    val lastSort by rememberLastSort()
    LaunchedEffect(lastSort) {
        val selectedFilter = filterOptions.first { it.filterKind == lastSort.kind }
        selectedFilter.onClick(
            when (selectedFilter.filterKind) {
                FilterKind.DATE -> MediaOrder.Date(lastSort.orderType)
                FilterKind.DATE_MODIFIED -> MediaOrder.DateModified(lastSort.orderType)
                FilterKind.NAME -> MediaOrder.Label(lastSort.orderType)
            }
        )
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        state = rememberTopAppBarState()
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                modifier = Modifier.hazeEffect(
                    state = LocalHazeState.current,
                    style = LocalHazeStyle.current
                ),
                title = {
                    Text(
                        text = stringResource(R.string.nav_albums),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                actions = {
                    PhotosNavActions()
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPaddingValues ->
        when (viewType) {
            Settings.Album.ViewType.GRID -> {
                with(sharedTransitionScope) {
                    GridPinchZoomLayout(
                        state = pinchState,
                        modifier = Modifier,
                        indicatorTopPadding = innerPaddingValues.calculateTopPadding() + 16.dp,
                    ) {
                        LaunchedEffect(gridState.isScrollInProgress) {
                            isScrolling.value = gridState.isScrollInProgress
                        }
                        val bottomBarInset = rememberBottomBarInset(innerPaddingValues)
                        LazyVerticalGrid(
                            state = gridState,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .fillMaxSize(),
                            columns = gridCells,
                            contentPadding = PaddingValues(
                                top = innerPaddingValues.calculateTopPadding(),
                                bottom = bottomBarInset + 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "libraryQuickSection"
                            ) {
                                LibraryQuickSection(onNavigate = onNavigate)
                            }
                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "pinnedAlbums"
                            ) {
                                AnimatedVisibility(
                                    visible = albumsState.value.albumsPinned.isNotEmpty(),
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    Column {
                                        Text(
                                            modifier = Modifier
                                                .pinchItem(key = "pinnedAlbums")
                                                .padding(horizontal = 8.dp)
                                                .padding(vertical = 24.dp),
                                            text = stringResource(R.string.pinned_albums_title),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        CarouselPinnedAlbums(
                                            albumList = albumsState.value.albumsPinned,
                                            onAlbumClick = onAlbumClick,
                                            onAlbumLongClick = onAlbumLongClick
                                        )
                                    }
                                }
                            }
                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "filterButton"
                            ) {
                                AnimatedVisibility(
                                    visible = albumsState.value.albumsUnpinned.isNotEmpty() || albumsState.value.albumSections.isNotEmpty(),
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    FilterButton(
                                        modifier = Modifier.pinchItem(key = "filterButton"),
                                        filterOptions = filterOptions.toTypedArray(),
                                        viewType = viewType,
                                        onViewTypeChange = { viewType = it }
                                    )
                                }
                            }
                            items(
                                items = albumsState.value.albumGroups,
                                key = { group -> "group_${group.group.id}" }
                            ) { group ->
                                AlbumGroupComponent(
                                    modifier = Modifier
                                        .pinchItem(key = "group_${group.group.id}")
                                        .animateItem(placementSpec = null, fadeInSpec = null),
                                    groupWithAlbums = group,
                                    onGroupClick = onGroupClick,
                                    onRenameGroup = onRenameGroup,
                                    onDeleteGroup = onDeleteGroup,
                                    onEditGroup = onEditGroup
                                )
                            }
                            // Album Sections (when enabled)
                            albumsState.value.albumSections.forEach { sectionWithAlbums ->
                                item(
                                    span = { GridItemSpan(maxLineSpan) },
                                    key = "section_header_${sectionWithAlbums.section.id}"
                                ) {
                                    AlbumSectionHeader(
                                        modifier = Modifier.animateItem(placementSpec = null, fadeInSpec = null),
                                        sectionWithAlbums = sectionWithAlbums,
                                        onToggleExpanded = { expanded ->
                                            onToggleSectionExpanded(sectionWithAlbums, expanded)
                                        }
                                    )
                                }
                                if (sectionWithAlbums.section.isExpanded) {
                                    items(
                                        items = sectionWithAlbums.albums,
                                        key = { item -> "section_${sectionWithAlbums.section.id}_${item}" }
                                    ) { item ->
                                        val trashResult = rememberActivityResult()
                                        with(sharedTransitionScope) {
                                            AlbumComponent(
                                                modifier = Modifier
                                                    .pinchItem(key = "section_${sectionWithAlbums.section.id}_${item}")
                                                    .animateItem(placementSpec = null, fadeInSpec = null),
                                                thumbnailModifier = Modifier
                                                    .mediaSharedElement(
                                                        album = item,
                                                        animatedVisibilityScope = animatedContentScope
                                                    ),
                                                album = item,
                                                onItemClick = onAlbumClick,
                                                onTogglePinClick = onAlbumLongClick,
                                                onMoveAlbumToTrash = {
                                                    onMoveAlbumToTrash(trashResult, it)
                                                },
                                                onToggleIgnoreClick = onIgnoreAlbum,
                                                onToggleLockClick = onLockAlbum,
                                                onAddToGroup = onAddToGroup,
                                                onMoveToSection = onMoveToSection,
                                                onToggleMergeSubfolders = onToggleMergeSubfolders,
                                                isMergedSubfolder = item.id in mergedSubfolderIds
                                            )
                                        }
                                    }
                                }
                            }
                            // Unpinned albums (flat list, when sections are disabled)
                            items(
                                items = albumsState.value.albumsUnpinned,
                                key = { item -> item.toString() }
                            ) { item ->
                                val trashResult = rememberActivityResult()
                                with(sharedTransitionScope) {
                                    AlbumComponent(
                                        modifier = Modifier
                                            .pinchItem(key = item.toString())
                                            .animateItem(placementSpec = null, fadeInSpec = null),
                                        thumbnailModifier = Modifier
                                            .mediaSharedElement(
                                                album = item,
                                                animatedVisibilityScope = animatedContentScope
                                            ),
                                        album = item,
                                        onItemClick = onAlbumClick,
                                        onTogglePinClick = onAlbumLongClick,
                                        onMoveAlbumToTrash = {
                                            onMoveAlbumToTrash(trashResult, it)
                                        },
                                        onToggleIgnoreClick = onIgnoreAlbum,
                                        onToggleLockClick = onLockAlbum,
                                        onAddToGroup = onAddToGroup,
                                        onMoveToSection = onMoveToSection,
                                        onToggleMergeSubfolders = onToggleMergeSubfolders,
                                        isMergedSubfolder = item.id in mergedSubfolderIds
                                    )
                                }
                            }
                            items(
                                items = albumsState.value.collections,
                                key = { "collection_${it.collection.id}" }
                            ) { collectionWithCount ->
                                CollectionComponent(
                                    modifier = Modifier
                                        .pinchItem(key = "collection_${collectionWithCount.collection.id}")
                                        .animateItem(),
                                    collectionWithCount = collectionWithCount,
                                    onItemClick = onCollectionClick,
                                    onRename = onCollectionRename,
                                    onDelete = onCollectionDelete,
                                    onTogglePin = onCollectionTogglePin,
                                    onEditAlbums = onCollectionEditAlbums
                                )
                            }
                            item(
                                key = "createCollection"
                            ) {
                                AnimatedVisibility(
                                    visible = albumsState.value.albums.isNotEmpty(),
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    CreateCollectionComponent(
                                        modifier = Modifier
                                            .pinchItem(key = "createCollection")
                                            .animateItem(),
                                        onClick = onCreateCollection
                                    )
                                }
                            }

                            if (videoCount > 0) {
                                item(
                                    span = { GridItemSpan(maxLineSpan) },
                                    key = "videosAlbumCard"
                                ) {
                                    VideoCardComponent(
                                        modifier = Modifier
                                            .pinchItem(key = "videosAlbumCard")
                                            .animateItem()
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                        videoCount = videoCount,
                                        thumbnailMedia = latestVideo,
                                        onClick = {
                                            onNavigate(Screen.AlbumViewScreen.route + "?albumId=$ALBUM_ID_VIDEOS&albumName=Videos")
                                        }
                                    )
                                }
                            }

                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "albumDetails"
                            ) {
                                AnimatedVisibility(
                                    visible = mediaState.value.media.isNotEmpty() && albumsState.value.albums.isNotEmpty(),
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    Text(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pinchItem(key = "albumDetails")
                                            .padding(horizontal = 8.dp)
                                            .padding(vertical = 24.dp),
                                        text = stringResource(
                                            R.string.images_videos,
                                            mediaState.value.media.size
                                        ),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "emptyAlbums"
                            ) {
                                AnimatedVisibility(
                                    visible = albumsState.value.albums.isEmpty() && albumsState.value.error.isEmpty() && !albumsState.value.isLoading,
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    EmptyAlbum()
                                }
                            }

                            item(
                                span = { GridItemSpan(maxLineSpan) },
                                key = "loadingAlbums"
                            ) {
                                AnimatedVisibility(
                                    visible = albumsState.value.isLoading,
                                    enter = enterAnimation,
                                    exit = exitAnimation
                                ) {
                                    LoadingAlbum()
                                }
                            }
                        }
                    }
                }
            }

            Settings.Album.ViewType.LIST -> {
                with(sharedTransitionScope) {
                    LaunchedEffect(listState.isScrollInProgress) {
                        isScrolling.value = listState.isScrollInProgress
                    }
                    val bottomBarInset = rememberBottomBarInset(innerPaddingValues)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = innerPaddingValues.calculateTopPadding(),
                            bottom = bottomBarInset + 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "libraryQuickSection") {
                            LibraryQuickSection(onNavigate = onNavigate)
                        }
                        item("pinnedAlbums") {
                            AnimatedVisibility(
                                visible = albumsState.value.albumsPinned.isNotEmpty(),
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                Column {
                                    Text(
                                        modifier = Modifier
                                            .padding(horizontal = 8.dp)
                                            .padding(vertical = 24.dp),
                                        text = stringResource(R.string.pinned_albums_title),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    CarouselPinnedAlbums(
                                        albumList = albumsState.value.albumsPinned,
                                        onAlbumClick = onAlbumClick,
                                        onAlbumLongClick = onAlbumLongClick
                                    )
                                }
                            }
                        }

                        item("filterButton") {
                            AnimatedVisibility(
                                visible = albumsState.value.albumsUnpinned.isNotEmpty() || albumsState.value.albumSections.isNotEmpty(),
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                FilterButton(
                                    modifier = Modifier,
                                    filterOptions = filterOptions.toTypedArray(),
                                    viewType = viewType,
                                    onViewTypeChange = { viewType = it }
                                )
                            }
                        }

                        items(
                            items = albumsState.value.albumGroups,
                            key = { group -> "group_${group.group.id}" }
                        ) { group ->
                            AlbumGroupRowComponent(
                                modifier = Modifier.animateItem(placementSpec = null, fadeInSpec = null),
                                groupWithAlbums = group,
                                onGroupClick = onGroupClick,
                                onRenameGroup = onRenameGroup,
                                onDeleteGroup = onDeleteGroup,
                                onEditGroup = onEditGroup
                            )
                        }

                        // Album Sections (when enabled) - LIST view
                        albumsState.value.albumSections.forEach { sectionWithAlbums ->
                            item(key = "section_header_${sectionWithAlbums.section.id}") {
                                AlbumSectionHeader(
                                    modifier = Modifier.animateItem(placementSpec = null, fadeInSpec = null),
                                    sectionWithAlbums = sectionWithAlbums,
                                    onToggleExpanded = { expanded ->
                                        onToggleSectionExpanded(sectionWithAlbums, expanded)
                                    }
                                )
                            }
                            if (sectionWithAlbums.section.isExpanded) {
                                items(
                                    items = sectionWithAlbums.albums,
                                    key = { item -> "section_${sectionWithAlbums.section.id}_${item}" }
                                ) { item ->
                                    val trashResult = rememberActivityResult()
                                    with(sharedTransitionScope) {
                                        AlbumRowComponent(
                                            modifier = Modifier.animateItem(placementSpec = null, fadeInSpec = null),
                                            thumbnailModifier = Modifier
                                                .mediaSharedElement(
                                                    album = item,
                                                    animatedVisibilityScope = animatedContentScope
                                                ),
                                            album = item,
                                            onItemClick = onAlbumClick,
                                            onTogglePinClick = onAlbumLongClick,
                                            onMoveAlbumToTrash = {
                                                onMoveAlbumToTrash(trashResult, it)
                                            },
                                            onToggleIgnoreClick = onIgnoreAlbum,
                                            onToggleLockClick = onLockAlbum,
                                            onAddToGroup = onAddToGroup,
                                            onMoveToSection = onMoveToSection,
                                            onToggleMergeSubfolders = onToggleMergeSubfolders,
                                            isMergedSubfolder = item.id in mergedSubfolderIds
                                        )
                                    }
                                }
                            }
                        }

                        // Unpinned albums (flat list, when sections are disabled) - LIST view
                        items(
                            items = albumsState.value.albumsUnpinned,
                            key = { it.toString() }
                        ) { item ->
                            val trashResult = rememberActivityResult()
                            with(sharedTransitionScope) {
                                AlbumRowComponent(
                                    modifier = Modifier
                                        .animateItem(placementSpec = null, fadeInSpec = null),
                                    thumbnailModifier = Modifier
                                        .mediaSharedElement(
                                            album = item,
                                            animatedVisibilityScope = animatedContentScope
                                        ),
                                    album = item,
                                    onItemClick = onAlbumClick,
                                    onTogglePinClick = onAlbumLongClick,
                                    onMoveAlbumToTrash = {
                                        onMoveAlbumToTrash(trashResult, it)
                                    },
                                    onToggleIgnoreClick = onIgnoreAlbum,
                                    onToggleLockClick = onLockAlbum,
                                    onAddToGroup = onAddToGroup,
                                    onMoveToSection = onMoveToSection,
                                    onToggleMergeSubfolders = onToggleMergeSubfolders,
                                    isMergedSubfolder = item.id in mergedSubfolderIds
                                )
                            }
                        }

                        items(
                            items = albumsState.value.collections,
                            key = { "collection_list_${it.collection.id}" }
                        ) { collectionWithCount ->
                            CollectionRowComponent(
                                modifier = Modifier.animateItem(),
                                collectionWithCount = collectionWithCount,
                                onItemClick = onCollectionClick,
                                onRename = onCollectionRename,
                                onDelete = onCollectionDelete,
                                onTogglePin = onCollectionTogglePin,
                                onEditAlbums = onCollectionEditAlbums
                            )
                        }
                        item("createCollection_list") {
                            AnimatedVisibility(
                                visible = albumsState.value.albums.isNotEmpty(),
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                CreateCollectionRowComponent(
                                    modifier = Modifier.animateItem(),
                                    onClick = onCreateCollection
                                )
                            }
                        }

                        if (videoCount > 0) {
                            item(key = "videosAlbumCard") {
                                VideoCardComponent(
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    videoCount = videoCount,
                                    thumbnailMedia = latestVideo,
                                    onClick = {
                                        onNavigate(Screen.AlbumViewScreen.route + "?albumId=$ALBUM_ID_VIDEOS&albumName=Videos")
                                    }
                                )
                            }
                        }

                        item(key = "albumDetails") {
                            AnimatedVisibility(
                                visible = mediaState.value.media.isNotEmpty() && albumsState.value.albums.isNotEmpty(),
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .padding(vertical = 24.dp),
                                    text = stringResource(
                                        R.string.images_videos,
                                        mediaState.value.media.size
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        item(key = "emptyAlbums") {
                            AnimatedVisibility(
                                visible = albumsState.value.albums.isEmpty() && albumsState.value.error.isEmpty() && !albumsState.value.isLoading,
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                EmptyAlbum()
                            }
                        }

                        item(key = "loadingAlbums") {
                            AnimatedVisibility(
                                visible = albumsState.value.isLoading,
                                enter = enterAnimation,
                                exit = exitAnimation
                            ) {
                                LoadingAlbum()
                            }
                        }
                    }
                }
            }
        }
    }
    /** Error State Handling Block **/
    AnimatedVisibility(
        visible = albumsState.value.error.isNotEmpty(),
        enter = enterAnimation,
        exit = exitAnimation
    ) {
        Error(errorMessage = albumsState.value.error)
    }
    /** ************ **/
}

@Composable
private fun LibraryQuickSection(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CollectionActionCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.vault),
            subtitle = stringResource(R.string.encrypted),
            icon = GalleryIcons.Encrypted,
            badgeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            iconColor = MaterialTheme.colorScheme.primary,
            onClick = { onNavigate(Screen.VaultScreen()) }
        )
        if (SdkCompat.supportsTrash) {
            CollectionActionCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.trash),
                subtitle = stringResource(R.string.bin),
                icon = androidx.compose.material.icons.Icons.Rounded.Delete,
                badgeColor = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                iconColor = MaterialTheme.colorScheme.error,
                onClick = { onNavigate(Screen.TrashedScreen.route) }
            )
        }
    }
}

@Composable
private fun CollectionActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    val isDark = isDarkTheme()
    val cardBackground = if (isDark) Color(0xFF161619) else Color(0xFFF2F2F7)

    Row(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cardBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
