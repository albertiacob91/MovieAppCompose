package com.example.movieappcompose2.ui.components.shimmer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ShimmerMovieCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ShimmerPoster(widthDp = 96, heightDp = 144)
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShimmerLine(width = 0.9f, heightDp = 16)
                ShimmerLine(width = 0.6f)
                ShimmerLine(width = 0.4f)
                ShimmerLine(width = 0.5f)
                ShimmerLine(width = 0.3f)
            }
        }
    }
}

@Composable
fun ShimmerMovieRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ShimmerPoster(widthDp = 100, heightDp = 150)
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShimmerLine(width = 0.8f, heightDp = 16)
            ShimmerLine(width = 0.5f)
            ShimmerLine(width = 0.4f)
            ShimmerLine(width = 0.6f)
        }
    }
}
