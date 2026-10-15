/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.ui.theme

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import com.dot.gallery.core.util.VibratorHelper
import com.dot.gallery.core.Settings
import com.dot.gallery.core.Settings.Misc.rememberAllowVibrations
import com.dot.gallery.core.Settings.Misc.rememberForceTheme
import com.dot.gallery.core.Settings.Misc.rememberIsAmoledMode
import com.dot.gallery.core.Settings.Misc.rememberIsDarkMode
import com.dot.gallery.core.Settings.Misc.rememberThemeMode
import com.dot.gallery.core.Settings.Misc.rememberUseSystemFont

private val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    errorContainer = md_theme_light_errorContainer,
    onError = md_theme_light_onError,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    surfaceContainerLowest = md_theme_light_surfaceContainerLowest,
    surfaceContainerLow = md_theme_light_surfaceContainerLow,
    surfaceContainer = md_theme_light_surfaceContainer,
    surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_light_surfaceContainerHighest,
    outline = md_theme_light_outline,
    inverseOnSurface = md_theme_light_inverseOnSurface,
    inverseSurface = md_theme_light_inverseSurface,
    inversePrimary = md_theme_light_inversePrimary,
    surfaceTint = md_theme_light_surfaceTint,
    outlineVariant = md_theme_light_outlineVariant,
    scrim = md_theme_light_scrim,
)

private val DarkColors = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    errorContainer = md_theme_dark_errorContainer,
    onError = md_theme_dark_onError,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color.Black,
    onBackground = Color(0xFFEDEDED),
    surface = Color.Black,
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = Color(0xFFA0A0A8),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E10),
    surfaceContainer = Color(0xFF161619),
    surfaceContainerHigh = Color(0xFF1E1E22),
    surfaceContainerHighest = Color(0xFF28282E),
    outline = Color(0xFF3A3A42),
    outlineVariant = Color(0xFF2C2C32),
    inverseOnSurface = Color.Black,
    inverseSurface = Color.White,
    inversePrimary = md_theme_dark_inversePrimary,
    surfaceTint = md_theme_dark_surfaceTint,
    scrim = md_theme_dark_scrim,
)

@Composable
fun isDarkTheme(): Boolean {
    val themeMode by rememberThemeMode()
    return when (themeMode) {
        Settings.Misc.THEME_MODE_LIGHT -> false
        Settings.Misc.THEME_MODE_DARK -> true
        else -> isSystemInDarkTheme()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GalleryTheme(
    darkTheme: Boolean = isDarkTheme(),
    dynamicColor: Boolean = false,
    ignoreUserPreference: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = if (ignoreUserPreference) isSystemInDarkTheme() else darkTheme
    val colorScheme = if (isDark) DarkColors else LightColors
    val useSystemFont by rememberUseSystemFont()

    val allowVibrations by rememberAllowVibrations()
    val context = LocalContext.current
    val defaultHapticFeedback = LocalHapticFeedback.current
    val customHapticFeedback = remember(defaultHapticFeedback, allowVibrations, context) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (allowVibrations) {
                    when (hapticFeedbackType) {
                        HapticFeedbackType.LongPress -> VibratorHelper.vibrateHeavy(context)
                        else -> VibratorHelper.vibrate(context)
                    }
                    defaultHapticFeedback.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = if (useSystemFont) SystemTypography else Typography
    ) {
        CompositionLocalProvider(
            LocalOverscrollFactory provides null,
            LocalHapticFeedback provides customHapticFeedback,
            content = content
        )
    }
}

fun colorSchemeFromSeed(seedArgb: Int, isDark: Boolean, isAmoledMode: Boolean = false): ColorScheme =
    if (isDark) DarkColors else LightColors

fun neutralColorScheme(isDark: Boolean, isAmoledMode: Boolean = false): ColorScheme =
    if (isDark) DarkColors else LightColors

@Composable
fun hardwareSwitchColors(): androidx.compose.material3.SwitchColors {
    val isDark = isDarkTheme()
    return androidx.compose.material3.SwitchDefaults.colors(
        checkedThumbColor = if (isDark) Color.Black else Color.White,
        checkedTrackColor = if (isDark) Color.White else Color.Black,
        checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = if (isDark) Color(0xFF757575) else Color(0xFF8E8E93),
        uncheckedTrackColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFE5E5EA),
        uncheckedBorderColor = if (isDark) Color(0xFF383838) else Color(0xFFC7C7CC),
        disabledUncheckedThumbColor = if (isDark) Color(0xFF48484A) else Color(0xFFAEAEB2),
        disabledUncheckedTrackColor = if (isDark) Color(0xFF141416) else Color(0xFFE5E5EA),
    )
}