/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.navigate
import com.dot.gallery.core.presentation.components.NavigationBackButton
import com.dot.gallery.feature_node.presentation.util.Screen

data class CategoryItem(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val onClick: () -> Unit
)

private fun getCategoryColors(isDark: Boolean): List<Pair<Color, Color>> {
    return if (isDark) {
        listOf(
            Color(0xFF7D5260) to Color(0xFFFFD8E4), // Appearance
            Color(0xFF004A77) to Color(0xFFC2E7FF), // General
            Color(0xFF3F474D) to Color(0xFFDEE3EB), // Photos & Albums
            Color(0xFF2A4A6B) to Color(0xFFA4D4FF), // Media Viewer
            Color(0xFF386A20) to Color(0xFFB7F397), // Navigation
            Color(0xFF633B48) to Color(0xFFFFD8EC), // Security
            Color(0xFF2A4A6B) to Color(0xFFA4D4FF), // Widget
            Color(0xFF4B3900) to Color(0xFFFFE082), // Updates
            Color(0xFF6B3A2A) to Color(0xFFFFCBA4), // Report a Bug
            Color(0xFF2A4A6B) to Color(0xFFA4D4FF), // Privacy Policy
            Color(0xFF3F474D) to Color(0xFFDEE3EB)  // About
        )
    } else {
        listOf(
            Color(0xFFFFD8E4) to Color(0xFF631835), // Appearance
            Color(0xFFD7E3FF) to Color(0xFF005AC1), // General
            Color(0xFFEFF1F7) to Color(0xFF44474F), // Photos & Albums
            Color(0xFFA4D4FF) to Color(0xFF2A4A6B), // Media Viewer
            Color(0xFFB7F397) to Color(0xFF042100), // Navigation
            Color(0xFFFFD8EC) to Color(0xFF631B4B), // Security
            Color(0xFFA4D4FF) to Color(0xFF2A4A6B), // Widget
            Color(0xFFFFE082) to Color(0xFF4B3900), // Updates
            Color(0xFFFFCBA4) to Color(0xFF6B3A2A), // Report a Bug
            Color(0xFFA4D4FF) to Color(0xFF2A4A6B), // Privacy Policy
            Color(0xFFEFF1F7) to Color(0xFF44474F)  // About
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val eventHandler = LocalEventHandler.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val categoryColors = remember(isDark) { getCategoryColors(isDark) }

    val categories = remember {
        listOf(
            CategoryItem(
                titleRes = R.string.settings_appearance,
                subtitleRes = R.string.settings_appearance_summary,
                icon = Icons.Rounded.Brush,
                onClick = { eventHandler.navigate(Screen.ColorPaletteScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.settings_general,
                subtitleRes = R.string.settings_general_summary,
                icon = Icons.Rounded.Devices,
                onClick = { eventHandler.navigate(Screen.SettingsGeneralScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.settings_photos_albums,
                subtitleRes = R.string.settings_photos_albums_summary,
                icon = Icons.Rounded.Storage,
                onClick = { eventHandler.navigate(Screen.SettingsPhotosAlbumsScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.settings_media_viewer,
                subtitleRes = R.string.settings_media_viewer_summary,
                icon = Icons.Rounded.Image,
                onClick = { eventHandler.navigate(Screen.SettingsMediaViewerScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.settings_navigation,
                subtitleRes = R.string.settings_navigation_summary,
                icon = Icons.Rounded.Navigation,
                onClick = { eventHandler.navigate(Screen.SettingsNavigationScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.settings_security,
                subtitleRes = R.string.settings_security_summary,
                icon = Icons.Rounded.Lock,
                onClick = { eventHandler.navigate(Screen.SettingsSecurityScreen()) }
            ),


            CategoryItem(
                titleRes = R.string.widget,
                subtitleRes = R.string.widget_summary,
                icon = Icons.Rounded.FolderOpen,
                onClick = { eventHandler.navigate(Screen.WidgetScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.updates,
                subtitleRes = R.string.updates_summary,
                icon = Icons.Rounded.SystemUpdate,
                onClick = { eventHandler.navigate(Screen.UpdatesScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.report_bug,
                subtitleRes = R.string.report_bug_summary,
                icon = Icons.Rounded.BugReport,
                onClick = { eventHandler.navigate(Screen.BugReportScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.privacy_policy,
                subtitleRes = R.string.privacy_policy_summary,
                icon = Icons.Rounded.Security,
                onClick = { eventHandler.navigate(Screen.PrivacyPolicyScreen()) }
            ),
            CategoryItem(
                titleRes = R.string.about,
                subtitleRes = R.string.about_summary,
                icon = Icons.Rounded.Info,
                onClick = { eventHandler.navigate(Screen.AboutScreen()) }
            )
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold) },
                navigationIcon = { NavigationBackButton() },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = 16.dp + paddingValues.calculateTopPadding(),
                bottom = 16.dp + paddingValues.calculateBottomPadding()
            )
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Transparent)
                ) {
                    for (index in categories.indices) {
                        val category = categories[index]
                        val title = stringResource(category.titleRes)
                        val subtitle = stringResource(category.subtitleRes)
                        val colors = categoryColors[index]

                        val shape = when {
                            categories.size == 1 -> RoundedCornerShape(24.dp)
                            index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                            index == categories.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                            else -> RoundedCornerShape(4.dp)
                        }

                        Surface(
                            onClick = category.onClick,
                            shape = shape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxSize()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(colors.first)
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = colors.second,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = subtitle,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                        maxLines = 2
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        if (index < categories.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
