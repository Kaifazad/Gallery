package com.dot.gallery.feature_node.domain.model.editor;

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Filter
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Keep
@Serializable
@Parcelize
enum class EditorItems : Parcelable {
    Lighting,
    Filters,
    Markup,
    Colour,
    Effects,
    More;

    @get:Composable
    val translatedName : String
        get() = when (this) {
            Lighting -> stringResource(R.string.editor_lighting)
            Filters -> stringResource(R.string.filters)
            Markup -> stringResource(R.string.markup)
            Colour -> stringResource(R.string.editor_colour)
            Effects -> stringResource(R.string.editor_effects)
            More -> stringResource(R.string.editor_more)
        }

    @IgnoredOnParcel
    val icon: ImageVector
        get() = when (this) {
            Lighting -> Icons.Rounded.WbSunny
            Filters -> Icons.Rounded.Filter
            Markup -> Icons.Rounded.Draw
            Colour -> Icons.Rounded.Palette
            Effects -> Icons.Rounded.AutoFixHigh
            More -> Icons.Rounded.MoreHoriz
        }
}

