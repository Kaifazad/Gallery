package com.dot.gallery.feature_node.presentation.mediaview.components.actionbuttons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dot.gallery.feature_node.domain.model.Media

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T : Media> RowScope.MediaViewButton(
    currentMedia: T?,
    imageVector: ImageVector,
    title: String,
    enabled: Boolean = true,
    followTheme: Boolean = true,
    onItemLongClick: ((T) -> Unit)? = null,
    tintColorOverride: Color? = null,
    onItemClick: (T) -> Unit
) {
    val alpha by animateFloatAsState(if (enabled) 1f else 0.4f, label = "MediaViewButtonAlpha")
    val defaultColor = MaterialTheme.colorScheme.onSurface
    val tintColor by animateColorAsState(
        targetValue = (tintColorOverride ?: defaultColor).copy(alpha = alpha),
        label = "MediaViewButtonTintColor"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                enabled = enabled,
                onClick = {
                    if (enabled) {
                        currentMedia?.let { onItemClick(it) }
                    }
                },
                onLongClick = onItemLongClick?.let { longClick ->
                    {
                        if (enabled) {
                            currentMedia?.let { longClick(it) }
                        }
                    }
                }
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                imageVector = imageVector,
                colorFilter = ColorFilter.tint(tintColor),
                contentDescription = title,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}