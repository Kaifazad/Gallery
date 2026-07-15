package com.dot.gallery.feature_node.domain.model.editor

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Tonality
import androidx.compose.material.icons.rounded.Vignette
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class LightingTool {
    Brightness,
    Tone,
    Contrast,
    BlackPoint,
    WhitePoint,
    Highlights,
    Shadows,
    Vignette;

    @get:Composable
    val translatedName: String
        get() = when (this) {
            Brightness -> stringResource(R.string.tool_brightness)
            Tone -> stringResource(R.string.tool_tone)
            Contrast -> stringResource(R.string.tool_contrast)
            BlackPoint -> stringResource(R.string.tool_black_point)
            WhitePoint -> stringResource(R.string.tool_white_point)
            Highlights -> stringResource(R.string.tool_highlights)
            Shadows -> stringResource(R.string.tool_shadows)
            Vignette -> stringResource(R.string.tool_vignette)
        }

    val icon: ImageVector
        get() = when (this) {
            Brightness -> Icons.Rounded.Brightness5
            Tone -> Icons.Rounded.Tonality
            Contrast -> Icons.Rounded.Contrast
            BlackPoint -> Icons.Rounded.RadioButtonUnchecked
            WhitePoint -> Icons.Rounded.Circle
            Highlights -> Icons.Rounded.Layers
            Shadows -> Icons.Rounded.FilterDrama
            Vignette -> Icons.Rounded.Vignette
        }

    val allowNegative: Boolean
        get() = this != Vignette

    val minValue: Float
        get() = if (allowNegative) -1f else 0f

    val maxValue: Float
        get() = 1f

    val defaultValue: Float
        get() = 0f
}


