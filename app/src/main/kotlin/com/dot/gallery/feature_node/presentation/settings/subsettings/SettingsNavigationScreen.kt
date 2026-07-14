/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings.subsettings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dot.gallery.R
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings.Misc.rememberAutoHideNavBar
import com.dot.gallery.core.Settings.Misc.rememberAutoHideSearchBar
import com.dot.gallery.core.Settings.Misc.rememberForcedLastScreen
import com.dot.gallery.core.Settings.Misc.rememberLastScreen
import com.dot.gallery.core.Settings.Misc.rememberOldNavbar
import com.dot.gallery.core.Settings.Misc.rememberSelectionSheetConfig
import com.dot.gallery.core.Settings.Misc.rememberShowSelectionTitles
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.feature_node.presentation.settings.components.BaseSettingsScreen
import com.dot.gallery.feature_node.presentation.settings.components.ChooserPreferenceDetailScreen
import com.dot.gallery.feature_node.presentation.settings.components.PreferenceOption
import com.dot.gallery.feature_node.presentation.settings.components.SwitchPreferenceDetailScreen
import com.dot.gallery.feature_node.presentation.settings.components.rememberPreference
import com.dot.gallery.feature_node.presentation.settings.components.rememberSwitchPreference
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.navigate
import com.dot.gallery.ui.core.Icons as AppIcons

private const val DETAIL_LAUNCH_SCREEN = "launch_screen"
private const val DETAIL_HIDE_SEARCH = "hide_search"
private const val DETAIL_HIDE_NAV = "hide_nav"
private const val DETAIL_SELECTION_TITLES = "selection_titles"

@Composable
fun SettingsNavigationScreen() {
    var detailKey by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    var lastScreen by rememberLastScreen()
    var forcedLastScreen by rememberForcedLastScreen()
    var autoHideSearch by rememberAutoHideSearchBar()
    var autoHideNavBar by rememberAutoHideNavBar()
    var showSelectionTitles by rememberShowSelectionTitles()
    val config by rememberSelectionSheetConfig()

    val context = LocalContext.current

    when (detailKey) {
        DETAIL_LAUNCH_SCREEN -> {
            BackHandler { detailKey = null }
            val launchOptions = remember(lastScreen, forcedLastScreen) {
                listOf(
                    PreferenceOption("auto", context.getString(R.string.use_last_opened_screen), !forcedLastScreen),
                    PreferenceOption(Screen.TimelineScreen(), context.getString(R.string.launch_on_timeline), forcedLastScreen && lastScreen == Screen.TimelineScreen()),
                    PreferenceOption(Screen.AlbumsScreen(), context.getString(R.string.launch_on_albums), forcedLastScreen && lastScreen == Screen.AlbumsScreen())
                )
            }
            ChooserPreferenceDetailScreen(
                title = stringResource(R.string.set_default_launch_screen),
                description = stringResource(R.string.launch_screen_description),
                preview = { LaunchScreenPreview(lastScreen, forcedLastScreen) },
                options = launchOptions,
                onOptionSelected = { selected ->
                    if (selected == "auto") {
                        forcedLastScreen = false
                        lastScreen = Screen.TimelineScreen()
                    } else {
                        forcedLastScreen = true
                        lastScreen = selected
                    }
                },
            )
        }
        DETAIL_HIDE_SEARCH -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.auto_hide_searchbar),
                isChecked = autoHideSearch,
                onCheckedChange = { autoHideSearch = it },
                description = stringResource(R.string.auto_hide_searchbar_description),
            )
        }
        DETAIL_HIDE_NAV -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.auto_hide_navigationbar),
                isChecked = autoHideNavBar,
                onCheckedChange = { autoHideNavBar = it },
                description = stringResource(R.string.auto_hide_navigationbar_description),
            )
        }
        DETAIL_SELECTION_TITLES -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.show_selection_titles),
                isChecked = showSelectionTitles,
                onCheckedChange = { showSelectionTitles = it },
                description = stringResource(R.string.show_selection_titles_description),
                preview = { checked ->
                    SelectionSheetPreview(
                        config = config.sanitized(),
                        showTitlesOverride = checked
                    )
                },
                useColumnLayout = true,
            )
        }
        else -> {
            NavigationListScreen(
                lastScreen = lastScreen,
                forcedLastScreen = forcedLastScreen,
                autoHideSearch = autoHideSearch,
                onAutoHideSearchChange = { autoHideSearch = it },
                autoHideNavBar = autoHideNavBar,
                onAutoHideNavChange = { autoHideNavBar = it },
                showSelectionTitles = showSelectionTitles,
                onSelectionTitlesChange = { showSelectionTitles = it },
                onDetailClick = { detailKey = it },
                listState = listState,
            )
        }
    }
}

@Composable
private fun LaunchScreenPreview(lastScreen: String, forcedLastScreen: Boolean) {
    data class LaunchOption(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val options = listOf(
        LaunchOption(Screen.TimelineScreen.route, stringResource(R.string.nav_timeline), Icons.Outlined.Photo),
        LaunchOption(Screen.AlbumsScreen.route, stringResource(R.string.nav_albums), Icons.Outlined.Folder)
    )
    val selectedRoute = if (forcedLastScreen) lastScreen else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Auto option
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val isAutoSelected = !forcedLastScreen
            val borderColor = if (isAutoSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(2.dp, borderColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "A",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isAutoSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Text(
                text = "Auto",
                style = MaterialTheme.typography.labelSmall,
                color = if (isAutoSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
        // Screen options
        options.forEach { option ->
            val isSelected = selectedRoute == option.route
            val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .border(2.dp, borderColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun NavigationListScreen(
    lastScreen: String,
    forcedLastScreen: Boolean,
    autoHideSearch: Boolean,
    onAutoHideSearchChange: (Boolean) -> Unit,
    autoHideNavBar: Boolean,
    onAutoHideNavChange: (Boolean) -> Unit,
    showSelectionTitles: Boolean,
    onSelectionTitlesChange: (Boolean) -> Unit,
    onDetailClick: (String) -> Unit,
    listState: LazyListState,
) {
    @Composable
    fun settings(): SnapshotStateList<SettingsEntity> {
        val context = LocalContext.current

        val launchHeader = remember(context) {
            SettingsEntity.Header(title = context.getString(R.string.set_default_launch_screen))
        }

        val launchSummary = remember(lastScreen, forcedLastScreen) {
            if (forcedLastScreen) {
                when (lastScreen) {
                    Screen.AlbumsScreen() -> context.getString(R.string.launch_on_albums)
                    else -> context.getString(R.string.launch_on_timeline)
                }
            } else {
                context.getString(R.string.launch_auto)
            }
        }
        val forcedLastScreenPref = rememberPreference(
            forcedLastScreen, lastScreen,
            title = stringResource(R.string.set_default_screen),
            summary = launchSummary,
            onClick = { onDetailClick(DETAIL_LAUNCH_SCREEN) },
            screenPosition = Position.Alone
        )

        val barsHeader = remember(context) {
            SettingsEntity.Header(title = context.getString(R.string.navigation))
        }
        val autoHideSearchPref = rememberSwitchPreference(
            autoHideSearch,
            title = stringResource(R.string.auto_hide_searchbar),
            summary = stringResource(R.string.auto_hide_searchbar_summary),
            isChecked = autoHideSearch,
            onCheck = onAutoHideSearchChange,
            screenPosition = Position.Top
        )

        val autoHideNavBarPref = rememberSwitchPreference(
            autoHideNavBar,
            title = stringResource(R.string.auto_hide_navigationbar),
            summary = stringResource(R.string.auto_hide_navigationbar_summary),
            isChecked = autoHideNavBar,
            onCheck = onAutoHideNavChange,
            screenPosition = Position.Bottom
        )

        val interfaceHeader = remember(context) {
            SettingsEntity.Header(title = context.getString(R.string.interface_settings))
        }

        val showSelectionTitlesPref = rememberSwitchPreference(
            showSelectionTitles,
            title = stringResource(R.string.show_selection_titles),
            summary = stringResource(R.string.show_selection_titles_summary),
            isChecked = showSelectionTitles,
            onCheck = onSelectionTitlesChange,
            screenPosition = Position.Top
        )

        val eventHandler = LocalEventHandler.current
        val selectionActionsPref = rememberPreference(
            title = stringResource(R.string.selection_actions),
            summary = stringResource(R.string.selection_actions_summary),
            onClick = {
                eventHandler.navigate(Screen.SettingsSelectionActionsScreen())
            },
            screenPosition = Position.Bottom
        )

        return remember(
            forcedLastScreenPref, autoHideSearchPref,
            autoHideNavBarPref, showSelectionTitlesPref, selectionActionsPref
        ) {
            mutableStateListOf(
                launchHeader,
                forcedLastScreenPref,
                barsHeader,
                autoHideSearchPref,
                autoHideNavBarPref,
                interfaceHeader,
                showSelectionTitlesPref,
                selectionActionsPref
            )
        }
    }

    BaseSettingsScreen(
        title = stringResource(R.string.settings_navigation),
        settingsList = settings(),
        listState = listState,
    )
}




