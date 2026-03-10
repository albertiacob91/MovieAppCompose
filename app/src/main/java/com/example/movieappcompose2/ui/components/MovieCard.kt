// ui/components/MovieCard.kt
package com.example.movieappcompose2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieappcompose2.domain.model.Movie
import kotlinx.coroutines.flow.Flow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.movieappcompose2.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.example.movieappcompose2.ui.util.yearOrDash
import androidx.compose.ui.res.stringResource

@Composable
fun MovieCard(
    movie: Movie,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    runtimeFlow: ((Long) -> Flow<Int?>)? = null,
    headerContent: (@Composable RowScope.() -> Unit)? = null,
    footerContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val year = remember(movie.releaseDate) { movie.yearOrDash() }

    val runtime: Int? = if (runtimeFlow != null) {
        val flow = remember(movie.id) { runtimeFlow(movie.id) }
        val state = flow.collectAsState(initial = movie.runtimeMinutes)
        state.value
    } else movie.runtimeMinutes

    Card(
        onClick = { onClick(movie.id) },                // ⬅️ vuelve el click aquí
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .shadow(10.dp, MaterialTheme.shapes.medium, clip = false) // sombra fuera
            .clip(MaterialTheme.shapes.medium),                       // ripple dentro
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp,
            pressedElevation = 14.dp,
            hoveredElevation = 12.dp,
            focusedElevation = 12.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Poster
            if (movie.posterUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(movie.posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(R.string.cd_movie_poster),
                    placeholder = painterResource(R.drawable.ic_poster_placeholder),
                    error = painterResource(R.drawable.ic_poster_placeholder),
                    fallback = painterResource(R.drawable.ic_poster_placeholder),
                    modifier = Modifier
                        .width(96.dp)
                        .height(144.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(144.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.placeholder_no_poster),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                headerContent?.let {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        content = it
                    )
                    Spacer(Modifier.height(2.dp))
                }

                // Título
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Meta: rating + año + minutos
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EnhancedRatingChip(movie.voteAverage)
                    MetaChip(icon = Icons.Outlined.CalendarToday, text = year)
                    runtime?.let { MetaChip(icon = Icons.Outlined.AccessTime, text = "$it") }
                }

                // Géneros (fila simple; si quieres wrap real, te lo pongo con Accompanist)
                GenreChipsPro(genres = movie.genres, max = 4)

                footerContent?.invoke(this)
            }
        }
    }
}

/* =========================
 *  UI Helpers (pro look)
 * ========================= */

@Composable
private fun EnhancedRatingChip(rating: Double) {
    val colors = MaterialTheme.colorScheme
    val bg = when {
        rating >= 7.5 -> colors.tertiaryContainer
        rating >= 6.0 -> colors.primaryContainer
        else -> colors.errorContainer
    }
    val fg = when {
        rating >= 7.5 -> colors.onTertiaryContainer
        rating >= 6.0 -> colors.onPrimaryContainer
        else -> colors.onErrorContainer
    }

    Surface(
        shape = CircleShape,
        color = bg
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Outlined.Star,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
private fun MetaChip(icon: ImageVector, text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}


@Composable
private fun GenreChipsPro(genres: List<String>, max: Int = 6) {
    if (genres.isEmpty()) return
    val list = genres.take(max)
    FlowRow(
        mainAxisSpacing = 8.dp,
        crossAxisSpacing = 8.dp
    ) {
        list.forEach { genre ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = genre,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Stub simple: una sola fila con espacio entre chips.
 * Si quieres wrap automático, lo cambiamos por Accompanist FlowRow.
 */
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    mainAxisSpacing: Dp = 0.dp,
    crossAxisSpacing: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(mainAxisSpacing)) {
        content()
    }
}
