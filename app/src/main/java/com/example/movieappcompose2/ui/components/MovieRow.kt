package com.example.movieappcompose2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieappcompose2.domain.model.Movie
import kotlinx.coroutines.flow.Flow
import com.example.movieappcompose2.ui.util.*
import com.example.movieappcompose2.R
import com.example.movieappcompose2.ui.components.chips.GenreChips
import com.example.movieappcompose2.ui.components.chips.RatingChip


@Composable
fun MovieRow(
    movie: Movie,
    onClick: (Long) -> Unit,
    runtimeFlow: ((Long) -> Flow<Int?>)? = null,
    rank: Int? = null // 🆕 número de orden
) {
    val year = remember(movie.releaseDate) { movie.yearOrDash() }

    val runtime: Int? = if (runtimeFlow != null) {
        val flow = remember(movie.id) { runtimeFlow(movie.id) }
        val state = flow.collectAsState(initial = movie.runtimeMinutes)
        state.value
    } else movie.runtimeMinutes

    val genreLine = remember(movie.genres) { movie.genresLine() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(movie.id) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (rank != null) {
            Text(
                text = "$rank.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .width(32.dp)
                    .padding(top = 4.dp),
                textAlign = TextAlign.End
            )
            Spacer(Modifier.width(8.dp))
        }

        if (movie.posterUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(movie.posterUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_poster_placeholder),
                error = painterResource(R.drawable.ic_poster_placeholder),
                fallback = painterResource(R.drawable.ic_poster_placeholder),
                modifier = Modifier
                    .width(100.dp)
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sin\ncarátula",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = (runtime?.let { "$it min" } ?: "— min"))
            Text(text = year)
            GenreChips(movie.genres)
            RatingChip(movie.voteAverage)
        }
    }
}
