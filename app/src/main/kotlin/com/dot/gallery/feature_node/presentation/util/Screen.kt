/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.util

sealed class Screen(val route: String) {
    data object PhotosScreen : Screen("photos_screen")
    data object AlbumsScreen : Screen("albums_screen")

    data object AlbumViewScreen : Screen("album_view_screen") {

        fun albumAndName() = "$route?albumId={albumId}&albumName={albumName}"

    }
    data object MediaViewScreen : Screen("media_screen") {

        fun idAndTarget() = "$route?mediaId={mediaId}&target={target}"

        fun idAndAlbum() = "$route?mediaId={mediaId}&albumId={albumId}"

        fun idAndAlbum(id: Long, albumId: Long) = "$route?mediaId=$id&albumId=$albumId"



        fun idAndCategory() = "$route?mediaId={mediaId}&category={category}"

        fun idAndCategory(id: Long, category: String) = "$route?mediaId=$id&category=$category"
        
        // New ID-based category navigation
        fun idAndCategoryId() = "$route?mediaId={mediaId}&categoryId={categoryId}"

        fun idAndCategoryId(id: Long, categoryId: Long) = "$route?mediaId=$id&categoryId=$categoryId"

        fun idAndCollection() = "$route?mediaId={mediaId}&collectionId={collectionId}"

        fun idAndCollection(id: Long, collectionId: Long) = "$route?mediaId=$id&collectionId=$collectionId"

        fun idAndPerson() = "$route?mediaId={mediaId}&personId={personId}"

        fun idAndPerson(id: Long, personId: String) = "$route?mediaId=$id&personId=$personId"

    }

    data object TrashedScreen : Screen("trashed_screen")
    data object FavoriteScreen : Screen("favorite_screen")

    data object SettingsScreen : Screen("settings_screen")
    data object ColorPaletteScreen : Screen("color_palette_screen")
    data object SettingsGeneralScreen : Screen("settings_general_screen")

    data object EditBackupsViewerScreen : Screen("edit_backups_viewer_screen")
    data object SettingsAppearanceScreen : Screen("settings_appearance_screen")
    data object SettingsPhotosAlbumsScreen : Screen("settings_photos_albums_screen")
    data object SettingsMediaViewerScreen : Screen("settings_media_viewer_screen")
    data object SettingsNavigationScreen : Screen("settings_navigation_screen")
    data object SettingsSecurityScreen : Screen("settings_security_screen")
    data object SettingsBackupScreen : Screen("settings_backup_screen")
    data object SettingsBackupExportScreen : Screen("settings_backup_export_screen")
    data object SettingsBackupImportScreen : Screen("settings_backup_import_screen")
    data object SettingsSelectionActionsScreen : Screen("settings_selection_actions_screen")

    data object IgnoredScreen : Screen("ignored_screen")

    data object SetupScreen: Screen("setup_screen")
    data object AboutScreen : Screen("about_screen")
    data object PrivacyPolicyScreen : Screen("privacy_policy_screen")

    data object VaultScreen : Screen("vault_screen")
    data object PrivateFolderScreen : Screen("private_folder_screen")
    data object PrivateFolderSecurityScreen : Screen("private_folder_security_screen")




    data object AlbumGroupViewScreen : Screen("album_group_view_screen") {

        fun groupId() = "$route?groupId={groupId}"

        fun groupId(id: Long) = "$route?groupId=$id"

    }

    data object EditGroupScreen : Screen("edit_group_screen") {

        fun groupId() = "$route?groupId={groupId}"

        fun groupId(id: Long) = "$route?groupId=$id"

    }

    data object CollectionViewScreen : Screen("collection_view_screen") {

        fun collectionId() = "$route?collectionId={collectionId}"

        fun collectionId(id: Long) = "$route?collectionId=$id"

    }

    data object CollectionAlbumSelectorScreen : Screen("collection_album_selector_screen") {

        fun collectionName() = "$route?collectionName={collectionName}"

        fun collectionName(name: String) = "$route?collectionName=$name"

        fun collectionId() = "$route?collectionId={collectionId}"

        fun collectionId(id: Long) = "$route?collectionId=$id"

    }

    data object MetadataViewScreen : Screen("metadata_view_screen") {

        fun uriAndType() = "$route?mediaUri={mediaUri}&isVideo={isVideo}"

        fun uriAndType(mediaUri: String, isVideo: Boolean) =
            "$route?mediaUri=${android.net.Uri.encode(mediaUri)}&isVideo=$isVideo"
    }






    operator fun invoke() = route
}
