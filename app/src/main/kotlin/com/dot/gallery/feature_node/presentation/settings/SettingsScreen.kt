/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.core.navigate
import com.dot.gallery.feature_node.presentation.settings.components.BaseSettingsScreen
import com.dot.gallery.feature_node.presentation.settings.components.CustomCircleIcon
import com.dot.gallery.feature_node.presentation.settings.components.SettingsAppHeader
import com.dot.gallery.feature_node.presentation.settings.components.SettingsAppHeaderCompact
import com.dot.gallery.feature_node.presentation.settings.components.SettingsItem
import com.dot.gallery.feature_node.presentation.settings.components.rememberPreference
import com.dot.gallery.feature_node.presentation.util.Screen
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.dot.gallery.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    @Composable
    fun rememberDashboardSettings(): SnapshotStateList<SettingsEntity> {
        val eventHandler = LocalEventHandler.current
        val appearancePref = rememberPreference(
            icon = Icons.Outlined.Palette,
            title = stringResource(R.string.settings_appearance),
            summary = "",
            onClick = {
                eventHandler.navigate(Screen.ColorPaletteScreen())
            },
            screenPosition = Position.Top
        )



        val generalPref = rememberPreference(
            icon = Icons.Outlined.Dashboard,
            title = stringResource(R.string.settings_general),
            summary = "",
            onClick = {
                eventHandler.navigate(Screen.SettingsGeneralScreen())
            },
            screenPosition = Position.Middle
        )
        val securityPref = rememberPreference(
            icon = Icons.Outlined.Security,
            title = stringResource(R.string.settings_security),
            summary = "",
            onClick = {
                eventHandler.navigate(Screen.SettingsSecurityScreen())
            },
            screenPosition = Position.Bottom
        )
        return remember(
            appearancePref, generalPref, securityPref
        ) {
            mutableStateListOf<SettingsEntity>(
                appearancePref, generalPref, securityPref
            )
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainerColor = MaterialTheme.colorScheme.tertiaryContainer
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
    val inversePrimaryColor = MaterialTheme.colorScheme.inversePrimary
    val backgroundColors = remember(
        primaryColor, secondaryColor, tertiaryColor,
        errorColor, primaryContainerColor, secondaryContainerColor, tertiaryContainerColor, surfaceVariantColor,
        inversePrimaryColor
    ) {
        listOf(
            primaryColor, secondaryColor, inversePrimaryColor, tertiaryColor,
            errorColor, primaryContainerColor, secondaryContainerColor, tertiaryContainerColor, surfaceVariantColor
        )
    }
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val onSecondaryColor = MaterialTheme.colorScheme.onSecondary
    val onTertiaryColor = MaterialTheme.colorScheme.onTertiary
    val onErrorColor = MaterialTheme.colorScheme.onError
    val onPrimaryContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
    val onSecondaryContainerColor = MaterialTheme.colorScheme.onSecondaryContainer
    val onTertiaryContainerColor = MaterialTheme.colorScheme.onTertiaryContainer
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onBackgroundColors = remember(
        onPrimaryColor, onSecondaryColor, onTertiaryColor,
        onErrorColor, onPrimaryContainerColor, onSecondaryContainerColor, onTertiaryContainerColor, onSurfaceVariantColor,
        onSurfaceColor
    ) {
        listOf(
            onPrimaryColor, onSecondaryColor, onSurfaceColor, onTertiaryColor,
            onErrorColor, onPrimaryContainerColor, onSecondaryContainerColor, onTertiaryContainerColor, onSurfaceVariantColor
        )
    }
    BaseSettingsScreen(
        title = stringResource(R.string.settings_title),
        topContent = null,
        bottomContent = { AboutApp() },
        settingsList = rememberDashboardSettings(),
        settingsBuilder = { setting, index ->
            SettingsItem(
                item = setting,
                customIcon = { icon, iconUri, iconRes ->
                    val colorContainer = MaterialTheme.colorScheme.secondaryContainer
                    val colorContent = MaterialTheme.colorScheme.onSecondaryContainer
                    CustomCircleIcon(
                        iconVector = icon,
                        iconUri = iconUri,
                        iconRes = iconRes,
                        containerColor = colorContainer,
                        contentColor = colorContent
                    )
                }
            )
        }
    )
}

@Composable
private fun AboutApp() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.mipmap.logo_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = stringResource(id = R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(text = "Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Developed by Kaif Azad", style = MaterialTheme.typography.bodyMedium)
                
                Text(
                    text = "Open Source Project", 
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp)
                )
                
                val uriHandler = LocalUriHandler.current
                Button(
                    onClick = { uriHandler.openUri("https://github.com/Kaifazad/Gallery") },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("View on GitHub")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
