/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.common.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun OfflineTopographicGrid(
    modifier: Modifier = Modifier,
    latitude: Double = 0.0,
    longitude: Double = 0.0,
    isDark: Boolean = true
) {
    val lineColor = if (isDark) Color(0x28FFFFFF) else Color(0x18000000)
    val accentColor = if (isDark) Color(0x4460A5FA) else Color(0x443B82F6)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val step = 20f
        var x = 0f
        while (x <= w) {
            drawLine(lineColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y <= h) {
            drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += step
        }
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawCircle(accentColor, radius = minOf(w, h) * 0.25f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
        drawCircle(accentColor, radius = minOf(w, h) * 0.42f, center = Offset(cx, cy), style = Stroke(width = 1f))
    }
}
