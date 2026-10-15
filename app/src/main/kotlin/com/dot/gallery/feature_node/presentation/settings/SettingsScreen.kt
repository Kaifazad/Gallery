/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.navigate
import com.dot.gallery.core.presentation.components.NavigationBackButton
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.ui.theme.isDarkTheme

data class SettingsNavEntry(
    val titleRes: Int,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val eventHandler = LocalEventHandler.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    // Group 1: Core Settings
    val mainSettings = remember {
        listOf(
            SettingsNavEntry(
                titleRes = R.string.settings_appearance,
                onClick = { eventHandler.navigate(Screen.ColorPaletteScreen()) }
            ),
            SettingsNavEntry(
                titleRes = R.string.settings_general,
                onClick = { eventHandler.navigate(Screen.SettingsGeneralScreen()) }
            ),
            SettingsNavEntry(
                titleRes = R.string.settings_photos_albums,
                onClick = { eventHandler.navigate(Screen.SettingsPhotosAlbumsScreen()) }
            ),
            SettingsNavEntry(
                titleRes = R.string.settings_media_viewer,
                onClick = { eventHandler.navigate(Screen.SettingsMediaViewerScreen()) }
            ),
            SettingsNavEntry(
                titleRes = R.string.settings_navigation,
                onClick = { eventHandler.navigate(Screen.SettingsNavigationScreen()) }
            )
        )
    }

    // Group 2: About only (Widget, Bug Report, Privacy removed as requested)
    val aboutSetting = remember {
        listOf(
            SettingsNavEntry(
                titleRes = R.string.about,
                onClick = { eventHandler.navigate(Screen.AboutScreen()) }
            )
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = { NavigationBackButton() },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp + paddingValues.calculateTopPadding(),
                bottom = 32.dp + paddingValues.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "main_settings_group") {
                SettingsSectionCard(items = mainSettings)
            }

            item(key = "about_settings_group") {
                SettingsSectionCard(items = aboutSetting)
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    items: List<SettingsNavEntry>,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkTheme()
    val cardBg = if (isDark) Color(0xFF161619) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF2C2C32) else Color(0xFFE5E5EB)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    color = if (isDark) Color(0xFF26262B) else Color(0xFFF0F0F4),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            SettingsNavRow(item = item)
        }
    }
}

@Composable
private fun SettingsNavRow(
    item: SettingsNavEntry,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = item.onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(item.titleRes),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp)
        )
    }
}
