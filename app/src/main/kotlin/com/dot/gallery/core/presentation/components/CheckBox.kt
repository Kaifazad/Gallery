package com.dot.gallery.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CheckBox(
    modifier: Modifier = Modifier,
    isChecked: Boolean,
    number: Int? = null,
    onCheck: (() -> Unit)? = null
) {
    if (onCheck != null) {
        IconButton(
            onClick = onCheck,
            modifier = modifier
        ) {
            SelectionBadge(isChecked = isChecked)
        }
    } else {
        SelectionBadge(
            isChecked = isChecked,
            modifier = modifier
        )
    }
}

@Composable
private fun SelectionBadge(
    isChecked: Boolean,
    modifier: Modifier = Modifier
) {
    if (isChecked) {
        Box(
            modifier = modifier
                .size(24.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(24.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = CircleShape
                )
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.85f),
                    shape = CircleShape
                )
        )
    }
}

