package com.dot.gallery.feature_node.domain.model.editor

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class ColourTool {
    Saturation,
    Warmth,
    Tint,
    SkinTone,
    BlueTone,
    Hue,
    BlackWhite;

    @get:Composable
    val translatedName: String
        get() = when (this) {
            Saturation -> stringResource(R.string.tool_saturation)
            Warmth -> stringResource(R.string.tool_warmth)
            Tint -> stringResource(R.string.tool_tint)
            SkinTone -> stringResource(R.string.tool_skin_tone)
            BlueTone -> stringResource(R.string.tool_blue_tone)
            Hue -> stringResource(R.string.tool_hue)
            BlackWhite -> stringResource(R.string.tool_black_white)
        }

    val icon: ImageVector
        get() = when (this) {
            Saturation -> Icons.Rounded.WaterDrop
            Warmth -> Icons.Rounded.Thermostat
            Tint -> Icons.Rounded.Palette
            SkinTone -> Icons.Rounded.InvertColors
            BlueTone -> Icons.Rounded.Waves
            Hue -> Icons.Rounded.Gradient
            BlackWhite -> Icons.Rounded.FilterBAndW
        }

    val minValue: Float get() = -1f
    val maxValue: Float get() = 1f
    val defaultValue: Float get() = 0f
}


