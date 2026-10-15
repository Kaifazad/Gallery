/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.core.presentation.components

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dot.gallery.R
import com.dot.gallery.core.Settings.Misc.rememberAllowBlur
import com.dot.gallery.core.Settings.Misc.rememberAutoHideNavBar
import com.dot.gallery.feature_node.presentation.util.LocalHazeState
import com.dot.gallery.feature_node.presentation.util.NavigationItem
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.feature_node.presentation.util.rememberBottomBarInset
import com.dot.gallery.ui.core.Icons as GalleryIcons
import com.dot.gallery.ui.core.icons.AlbumsNordic
import com.dot.gallery.ui.core.icons.Photos
import com.dot.gallery.ui.theme.isDarkTheme
import dev.chrisbanes.haze.LocalHazeStyle
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.launch

@Composable
fun rememberNavigationItems(): List<NavigationItem> {
    val photosTitle = stringResource(R.string.nav_photos)
    val albumsTitle = stringResource(R.string.nav_albums)
    return remember {
        mutableListOf(
            NavigationItem(
                name = photosTitle,
                route = Screen.PhotosScreen.route,
                icon = GalleryIcons.Photos,
            ),
            NavigationItem(
                name = albumsTitle,
                route = Screen.AlbumsScreen.route,
                icon = GalleryIcons.AlbumsNordic,
            )
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Stable
@Composable
fun AppBarContainer(
    navController: NavController,
    bottomBarState: Boolean,
    paddingValues: PaddingValues,
    isScrolling: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val windowSizeClass = calculateWindowSizeClass(context as Activity)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val bottomNavItems = rememberNavigationItems()
    val useNavRail by remember(windowSizeClass) {
        mutableStateOf(windowSizeClass.widthSizeClass > WindowWidthSizeClass.Compact)
    }
    val hideNavBarSetting by rememberAutoHideNavBar()
    val anySelectedRoute = remember(backStackEntry) {
        bottomNavItems.any { it.route == navController.currentDestination?.route }
    }

    val showNavRail by remember(useNavRail, bottomBarState, anySelectedRoute) {
        derivedStateOf { useNavRail && bottomBarState && anySelectedRoute }
    }
    val showFloatingNavbar by remember(useNavRail, bottomBarState, isScrolling, hideNavBarSetting, anySelectedRoute) {
        derivedStateOf {
            !useNavRail && bottomBarState && (!isScrolling || !hideNavBarSetting) && anySelectedRoute
        }
    }
    val animatedPadding by animateDpAsState(
        targetValue = if (showNavRail) 80.dp else 0.dp,
        label = "animatedPadding"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(start = animatedPadding)) {
            content()
        }
        // Wide screen: Classic rail with modern minimal monochrome styling
        AnimatedVisibility(
            visible = showNavRail,
            enter = slideInHorizontally { it * -2 },
            exit = slideOutHorizontally { it * -2 }
        ) {
            NordicNavigationRail(
                backStackEntry = backStackEntry,
                navigationItems = bottomNavItems,
                onClick = { navigate(navController, it) }
            )
        }
        // Phone / Compact: Nordic Floating Capsule Bar
        AnimatedVisibility(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = rememberBottomBarInset(paddingValues) + 16.dp),
            visible = showFloatingNavbar,
            enter = slideInVertically { it * 2 },
            exit = slideOutVertically { it * 2 },
            content = {
                NordicCapsuleNavBar(
                    backStackEntry = backStackEntry,
                    navigationItems = bottomNavItems,
                    onClick = { navigate(navController, it) }
                )
            }
        )
    }
}

private fun navigate(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Modern Nordic Studio Floating Capsule Navigation Bar
 * Lightweight, monochrome, floating pill with smooth spring expansion.
 */
@Composable
fun NordicCapsuleNavBar(
    modifier: Modifier = Modifier,
    backStackEntry: NavBackStackEntry?,
    navigationItems: List<NavigationItem>,
    onClick: (route: String) -> Unit
) {
    val allowBlur by rememberAllowBlur()
    val isDark = isDarkTheme()
    val surfaceColor = if (isDark) Color(0xFF141414) else Color(0xFFFFFFFF)
    val borderColor = if (isDark) Color(0xFF282828) else Color(0xFFE8E8E8)

    val backgroundModifier = if (!allowBlur) {
        Modifier.background(
            color = surfaceColor,
            shape = RoundedCornerShape(100)
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(100))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(100)
            )
            .then(backgroundModifier)
            .hazeEffect(
                state = LocalHazeState.current,
                style = LocalHazeStyle.current
            ),
        color = if (allowBlur) Color.Transparent else surfaceColor,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(100)
    ) {
        Row(
            modifier = Modifier
                .padding(4.dp)
                .wrapContentWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            navigationItems.forEach { item ->
                val selected = item.route == backStackEntry?.destination?.route

                val itemBgColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "itemBgColor"
                )
                val itemContentColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "itemContentColor"
                )
                val itemPaddingHorizontal by animateDpAsState(
                    targetValue = if (selected) 20.dp else 16.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "itemPaddingHorizontal"
                )

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(100))
                        .background(itemBgColor)
                        .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) {
                                onClick(item.route)
                            }
                        }
                        .padding(horizontal = itemPaddingHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        tint = itemContentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn(tween(180)) + expandHorizontally(spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(tween(120)) + shrinkHorizontally(spring(stiffness = Spring.StiffnessMediumLow))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = item.name,
                                color = itemContentColor,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NordicNavigationRail(
    backStackEntry: NavBackStackEntry?,
    navigationItems: List<NavigationItem>,
    onClick: (route: String) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(Modifier.weight(1f))
        navigationItems.forEach { item ->
            val selected = item.route == backStackEntry?.destination?.route
            NavigationRailItem(
                selected = selected,
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                onClick = {
                    if (!selected) {
                        onClick(item.route)
                    }
                },
                label = {
                    Text(
                        text = item.name,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.name,
                        modifier = Modifier.size(24.dp)
                    )
                }
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

// Keep classic signatures for compatibility
@Composable
fun GalleryNavBar(
    modifier: Modifier,
    backStackEntry: NavBackStackEntry?,
    navigationItems: List<NavigationItem>,
    onClick: (route: String) -> Unit,
) {
    NordicCapsuleNavBar(
        modifier = modifier,
        backStackEntry = backStackEntry,
        navigationItems = navigationItems,
        onClick = onClick
    )
}

@Composable
fun ClassicNavBar(
    backStackEntry: NavBackStackEntry?,
    navigationItems: List<NavigationItem>,
    onClick: (route: String) -> Unit
) {
    NordicCapsuleNavBar(
        backStackEntry = backStackEntry,
        navigationItems = navigationItems,
        onClick = onClick
    )
}
