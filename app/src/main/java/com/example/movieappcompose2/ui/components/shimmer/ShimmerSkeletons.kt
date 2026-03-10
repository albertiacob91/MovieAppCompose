package com.example.movieappcompose2.ui.components.shimmer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun ShimmerLine(width: Float, heightDp: Int = 12) {
    ShimmerBox(
        Modifier
            .fillMaxWidth(width)
            .height(heightDp.dp)
            .clip(MaterialTheme.shapes.small)
    )
}

@Composable
fun ShimmerPoster(widthDp: Int, heightDp: Int) {
    ShimmerBox(
        Modifier
            .width(widthDp.dp)
            .height(heightDp.dp)
            .clip(MaterialTheme.shapes.medium)
    )
}

@Composable
fun ShimmerAvatar(sizeDp: Int = 72) {
    ShimmerBox(
        Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
    )
}
