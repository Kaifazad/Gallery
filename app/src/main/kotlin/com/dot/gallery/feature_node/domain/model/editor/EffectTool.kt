package com.dot.gallery.feature_node.domain.model.editor

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CropDin
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Texture
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class EffectTool {
    Posterize,
    Edges,
    Borders;

    @get:Composable
    val translatedName: String
        get() = when (this) {
            Posterize -> stringResource(R.string.effect_posterize)
            Edges -> stringResource(R.string.effect_edges)
            Borders -> stringResource(R.string.effect_borders)
        }

    val icon: ImageVector
        get() = when (this) {
            Posterize -> Icons.Rounded.Texture
            Edges -> Icons.Rounded.GridOn
            Borders -> Icons.Rounded.CropDin
        }
}


