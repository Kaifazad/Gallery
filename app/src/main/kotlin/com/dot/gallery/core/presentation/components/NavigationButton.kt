/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.core.presentation.components

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.LocalMediaSelector
import com.dot.gallery.core.navigateUp

@Composable
fun NavigationButton(
    albumId: Long,
    target: String?,
    alwaysGoBack: Boolean,
) {
    val eventHandler = LocalEventHandler.current
    val selector = LocalMediaSelector.current
    val activity = LocalActivity.current
    val isSelectionActive by selector.isSelectionActive.collectAsStateWithLifecycle()
    val isChildRoute = albumId != -1L || target != null || alwaysGoBack
    val onClick: () -> Unit = {
        if (isSelectionActive) {
            selector.clearSelection()
        } else if (isChildRoute) {
            runCatching {
                (activity as? ComponentActivity)?.onBackPressedDispatcher?.onBackPressed()
            }.getOrElse {
                eventHandler.navigateUp()
            }
        }
    }
    val icon = if (isSelectionActive) Icons.Rounded.Close
    else Icons.AutoMirrored.Filled.ArrowBack

    if (isChildRoute || isSelectionActive) {
        IconButton(
            modifier = Modifier.padding(start = 4.dp),
            onClick = onClick
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.back_cd),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
