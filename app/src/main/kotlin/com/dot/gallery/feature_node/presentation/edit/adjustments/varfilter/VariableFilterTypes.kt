package com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.CropDin
import androidx.compose.material.icons.rounded.Details
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Rotate90DegreesCcw
import androidx.compose.material.icons.rounded.Texture
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tonality
import androidx.compose.material.icons.rounded.Vignette
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.ui.graphics.vector.ImageVector
import com.dot.gallery.feature_node.domain.model.editor.VariableFilter
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class VariableFilterTypes {
    // Legacy
    Brightness, Contrast, Saturation, Rotate,
    // Lighting
    Tone, BlackPoint, WhitePoint, Highlights, Shadows, Vignette,
    // Colour
    Warmth, Tint, SkinTone, BlueTone, Hue, BlackWhite,
    // Effects
    Posterize, Edges, Borders,
    // Actions
    Pop, Sharpen, Denoise;

    fun createFilter(value: Float): VariableFilter =
        when (this) {
            Brightness -> Brightness(value)
            Contrast -> Contrast(value)
            Saturation -> Saturation(value)
            Rotate -> Rotate(value)
            Tone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Tone(value)
            BlackPoint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlackPoint(value)
            WhitePoint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.WhitePoint(value)
            Highlights -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Highlights(value)
            Shadows -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Shadows(value)
            Vignette -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Vignette(value)
            Warmth -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Warmth(value)
            Tint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Tint(value)
            SkinTone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.SkinTone(value)
            BlueTone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlueTone(value)
            Hue -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Hue(value)
            BlackWhite -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlackWhite(value)
            Posterize -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Posterize(value)
            Edges -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Edges(value)
            Borders -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Borders(value)
            Pop -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Pop(value)
            Sharpen -> Sharpness(value)
            Denoise -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Denoise(value)
        }

    fun createDefaultFilter(): VariableFilter =
        when (this) {
            Brightness -> Brightness()
            Contrast -> Contrast()
            Saturation -> Saturation()
            Rotate -> Rotate()
            Tone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Tone()
            BlackPoint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlackPoint()
            WhitePoint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.WhitePoint()
            Highlights -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Highlights()
            Shadows -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Shadows()
            Vignette -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Vignette()
            Warmth -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Warmth()
            Tint -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Tint()
            SkinTone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.SkinTone()
            BlueTone -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlueTone()
            Hue -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Hue()
            BlackWhite -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.BlackWhite()
            Posterize -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Posterize()
            Edges -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Edges()
            Borders -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Borders()
            Pop -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Pop()
            Sharpen -> Sharpness()
            Denoise -> com.dot.gallery.feature_node.presentation.edit.adjustments.varfilter.Denoise()
        }

    val icon: ImageVector get() =
        when (this) {
            Brightness -> Icons.Rounded.Brightness5
            Contrast -> Icons.Rounded.Contrast
            Saturation -> Icons.Rounded.WaterDrop
            Rotate -> Icons.Rounded.Rotate90DegreesCcw
            Tone -> Icons.Rounded.Tonality
            BlackPoint -> Icons.Rounded.RadioButtonUnchecked
            WhitePoint -> Icons.Rounded.Circle
            Highlights -> Icons.Rounded.Layers
            Shadows -> Icons.Rounded.FilterDrama
            Vignette -> Icons.Rounded.Vignette
            Warmth -> Icons.Rounded.Thermostat
            Tint -> Icons.Rounded.Palette
            SkinTone -> Icons.Rounded.InvertColors
            BlueTone -> Icons.Rounded.Waves
            Hue -> Icons.Rounded.Gradient
            BlackWhite -> Icons.Rounded.FilterBAndW
            Posterize -> Icons.Rounded.Texture
            Edges -> Icons.Rounded.GridOn
            Borders -> Icons.Rounded.CropDin
            Pop -> Icons.Rounded.Contrast
            Sharpen -> Icons.Rounded.Details
            Denoise -> Icons.Rounded.Brightness4
        }
}


