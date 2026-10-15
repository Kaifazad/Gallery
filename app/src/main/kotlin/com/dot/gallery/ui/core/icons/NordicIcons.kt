/*
 * SPDX-FileCopyrightText: 2026 Antigravity
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.ui.core.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.dot.gallery.ui.core.Icons

private var _photos: ImageVector? = null
public val Icons.Photos: ImageVector
    get() {
        if (_photos != null) return _photos!!
        _photos = Builder(
            name = "Photos",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Modern asymmetric 2x2 gallery mosaic
            // Top-left wide tile
            path(fill = SolidColor(Color.White)) {
                moveTo(5f, 3f)
                horizontalLineTo(12f)
                curveTo(13.1f, 3f, 14f, 3.9f, 14f, 5f)
                verticalLineTo(10f)
                curveTo(14f, 11.1f, 13.1f, 12f, 12f, 12f)
                horizontalLineTo(5f)
                curveTo(3.9f, 12f, 3f, 11.1f, 3f, 10f)
                verticalLineTo(5f)
                curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
                close()
            }
            // Top-right square tile
            path(fill = SolidColor(Color.White)) {
                moveTo(17f, 3f)
                horizontalLineTo(19f)
                curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f)
                verticalLineTo(10f)
                curveTo(21f, 11.1f, 20.1f, 12f, 19f, 12f)
                horizontalLineTo(17f)
                curveTo(15.9f, 12f, 15f, 11.1f, 15f, 10f)
                verticalLineTo(5f)
                curveTo(15f, 3.9f, 15.9f, 3f, 17f, 3f)
                close()
            }
            // Bottom-left square tile
            path(fill = SolidColor(Color.White)) {
                moveTo(5f, 13.5f)
                horizontalLineTo(7f)
                curveTo(8.1f, 13.5f, 9f, 14.4f, 9f, 15.5f)
                verticalLineTo(19.5f)
                curveTo(9f, 20.6f, 8.1f, 21.5f, 7f, 21.5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21.5f, 3f, 20.6f, 3f, 19.5f)
                verticalLineTo(15.5f)
                curveTo(3f, 14.4f, 3.9f, 13.5f, 5f, 13.5f)
                close()
            }
            // Bottom-right wide tile
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 13.5f)
                horizontalLineTo(19f)
                curveTo(20.1f, 13.5f, 21f, 14.4f, 21f, 15.5f)
                verticalLineTo(19.5f)
                curveTo(21f, 20.6f, 20.1f, 21.5f, 19f, 21.5f)
                horizontalLineTo(12f)
                curveTo(10.9f, 21.5f, 10f, 20.6f, 10f, 19.5f)
                verticalLineTo(15.5f)
                curveTo(10f, 14.4f, 10.9f, 13.5f, 12f, 13.5f)
                close()
            }
        }.build()
        return _photos!!
    }

private var _albumsNordic: ImageVector? = null
public val Icons.AlbumsNordic: ImageVector
    get() {
        if (_albumsNordic != null) return _albumsNordic!!
        _albumsNordic = Builder(
            name = "AlbumsNordic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Layered photo collection cards
            // Back card outline
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 4f)
                horizontalLineTo(19f)
                curveTo(20.1f, 4f, 21f, 4.9f, 21f, 6f)
                verticalLineTo(17f)
            }
            // Front card
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 7f)
                horizontalLineTo(16f)
                curveTo(17.1f, 7f, 18f, 7.9f, 18f, 9f)
                verticalLineTo(19f)
                curveTo(18f, 20.1f, 17.1f, 21f, 16f, 21f)
                horizontalLineTo(5f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                verticalLineTo(9f)
                curveTo(3f, 7.9f, 3.9f, 7f, 5f, 7f)
                close()
            }
            // Front card photo landscape line
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 17f)
                lineTo(9.5f, 13.5f)
                lineTo(12f, 16f)
                lineTo(14.5f, 13f)
                lineTo(15.5f, 14.5f)
            }
        }.build()
        return _albumsNordic!!
    }

private var _tune: ImageVector? = null
public val Icons.Tune: ImageVector
    get() {
        if (_tune != null) return _tune!!
        _tune = Builder(
            name = "Tune",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Slider rails
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round
            ) {
                // Top rail
                moveTo(3f, 7f)
                lineTo(21f, 7f)
                // Bottom rail
                moveTo(3f, 17f)
                lineTo(21f, 17f)
            }
            // Top knob
            path(fill = SolidColor(Color.White)) {
                moveTo(8.5f, 4.5f)
                curveTo(9.9f, 4.5f, 11f, 5.6f, 11f, 7f)
                curveTo(11f, 8.4f, 9.9f, 9.5f, 8.5f, 9.5f)
                curveTo(7.1f, 9.5f, 6f, 8.4f, 6f, 7f)
                curveTo(6f, 5.6f, 7.1f, 4.5f, 8.5f, 4.5f)
                close()
            }
            // Bottom knob
            path(fill = SolidColor(Color.White)) {
                moveTo(15.5f, 14.5f)
                curveTo(16.9f, 14.5f, 18f, 15.6f, 18f, 17f)
                curveTo(18f, 18.4f, 16.9f, 19.5f, 15.5f, 19.5f)
                curveTo(14.1f, 19.5f, 13f, 18.4f, 13f, 17f)
                curveTo(13f, 15.6f, 14.1f, 14.5f, 15.5f, 14.5f)
                close()
            }
        }.build()
        return _tune!!
    }

private var _heartMinimal: ImageVector? = null
public val Icons.HeartMinimal: ImageVector
    get() {
        if (_heartMinimal != null) return _heartMinimal!!
        _heartMinimal = Builder(
            name = "HeartMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 20.8f)
                curveTo(6.5f, 15.5f, 3.5f, 12.8f, 3.5f, 9.2f)
                curveTo(3.5f, 6.2f, 5.8f, 4f, 8.8f, 4f)
                curveTo(10.5f, 4f, 11.5f, 4.8f, 12f, 5.6f)
                curveTo(12.5f, 4.8f, 13.5f, 4f, 15.2f, 4f)
                curveTo(18.2f, 4f, 20.5f, 6.2f, 20.5f, 9.2f)
                curveTo(20.5f, 12.8f, 17.5f, 15.5f, 12f, 20.8f)
                close()
            }
        }.build()
        return _heartMinimal!!
    }

private var _heartFilledMinimal: ImageVector? = null
public val Icons.HeartFilledMinimal: ImageVector
    get() {
        if (_heartFilledMinimal != null) return _heartFilledMinimal!!
        _heartFilledMinimal = Builder(
            name = "HeartFilledMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 20.8f)
                curveTo(6.5f, 15.5f, 3.5f, 12.8f, 3.5f, 9.2f)
                curveTo(3.5f, 6.2f, 5.8f, 4f, 8.8f, 4f)
                curveTo(10.5f, 4f, 11.5f, 4.8f, 12f, 5.6f)
                curveTo(12.5f, 4.8f, 13.5f, 4f, 15.2f, 4f)
                curveTo(18.2f, 4f, 20.5f, 6.2f, 20.5f, 9.2f)
                curveTo(20.5f, 12.8f, 17.5f, 15.5f, 12f, 20.8f)
                close()
            }
        }.build()
        return _heartFilledMinimal!!
    }

private var _shareMinimal: ImageVector? = null
public val Icons.ShareMinimal: ImageVector
    get() {
        if (_shareMinimal != null) return _shareMinimal!!
        _shareMinimal = Builder(
            name = "ShareMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outward arrow
                moveTo(12f, 3f)
                lineTo(12f, 14f)
                moveTo(7.5f, 7.5f)
                lineTo(12f, 3f)
                lineTo(16.5f, 7.5f)
                // Bottom tray
                moveTo(4f, 12f)
                verticalLineTo(19f)
                curveTo(4f, 20.1f, 4.9f, 21f, 6f, 21f)
                horizontalLineTo(18f)
                curveTo(19.1f, 21f, 20f, 20.1f, 20f, 19f)
                verticalLineTo(12f)
            }
        }.build()
        return _shareMinimal!!
    }

private var _trashMinimal: ImageVector? = null
public val Icons.TrashMinimal: ImageVector
    get() {
        if (_trashMinimal != null) return _trashMinimal!!
        _trashMinimal = Builder(
            name = "TrashMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Lid line
                moveTo(3.5f, 6f)
                lineTo(20.5f, 6f)
                // Lid handle
                moveTo(9f, 6f)
                lineTo(9f, 4f)
                curveTo(9f, 3.4f, 9.4f, 3f, 10f, 3f)
                horizontalLineTo(14f)
                curveTo(14.6f, 3f, 15f, 3.4f, 15f, 4f)
                lineTo(15f, 6f)
                // Bin body
                moveTo(5.5f, 6f)
                lineTo(6.6f, 18.5f)
                curveTo(6.7f, 19.9f, 7.9f, 21f, 9.3f, 21f)
                horizontalLineTo(14.7f)
                curveTo(16.1f, 21f, 17.3f, 19.9f, 17.4f, 18.5f)
                lineTo(18.5f, 6f)
            }
        }.build()
        return _trashMinimal!!
    }

private var _infoMinimal: ImageVector? = null
public val Icons.InfoMinimal: ImageVector
    get() {
        if (_infoMinimal != null) return _infoMinimal!!
        _infoMinimal = Builder(
            name = "InfoMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Outer circle
                moveTo(12f, 3f)
                curveTo(17f, 3f, 21f, 7f, 21f, 12f)
                curveTo(21f, 17f, 17f, 21f, 12f, 21f)
                curveTo(7f, 21f, 3f, 17f, 3f, 12f)
                curveTo(3f, 7f, 7f, 3f, 12f, 3f)
                close()
                // Stem
                moveTo(12f, 11f)
                lineTo(12f, 16.5f)
            }
            // Dot
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7f)
                curveTo(12.6f, 7f, 13f, 7.4f, 13f, 8f)
                curveTo(13f, 8.6f, 12.6f, 9f, 12f, 9f)
                curveTo(11.4f, 9f, 11f, 8.6f, 11f, 8f)
                curveTo(11f, 7.4f, 11.4f, 7f, 12f, 7f)
                close()
            }
        }.build()
        return _infoMinimal!!
    }

private var _sortMinimal: ImageVector? = null
public val Icons.SortMinimal: ImageVector
    get() {
        if (_sortMinimal != null) return _sortMinimal!!
        _sortMinimal = Builder(
            name = "SortMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top line
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                // Middle line
                moveTo(7f, 12f)
                horizontalLineTo(17f)
                // Bottom line
                moveTo(10f, 17f)
                horizontalLineTo(14f)
            }
        }.build()
        return _sortMinimal!!
    }

private var _editMinimal: ImageVector? = null
public val Icons.EditMinimal: ImageVector
    get() {
        if (_editMinimal != null) return _editMinimal!!
        _editMinimal = Builder(
            name = "EditMinimal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 19.5f)
                lineTo(8.5f, 19f)
                lineTo(19f, 8.5f)
                curveTo(19.8f, 7.7f, 19.8f, 6.4f, 19f, 5.6f)
                lineTo(18.4f, 5f)
                curveTo(17.6f, 4.2f, 16.3f, 4.2f, 15.5f, 5f)
                lineTo(5f, 15.5f)
                lineTo(4.5f, 19.5f)
                close()
                moveTo(14f, 6.5f)
                lineTo(17.5f, 10f)
            }
        }.build()
        return _editMinimal!!
    }

