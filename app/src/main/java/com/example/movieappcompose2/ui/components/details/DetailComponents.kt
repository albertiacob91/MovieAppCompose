package com.example.movieappcompose2.ui.components.detail

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieappcompose2.R
import com.example.movieappcompose2.domain.model.CastMember
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.ui.util.yearOrDash
import kotlinx.coroutines.launch

/* ================================
 *  Enrutador por orientación
 * ================================ */
@Composable
fun MovieDetailsContent(
    movie: Movie,
    cast: List<CastMember>
) {
    val year = remember(movie.releaseDate) { movie.yearOrDash() }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    if (isLandscape) {
        LandscapeDetails(movie, cast, year)
    } else {
        PortraitCollapsingDetails(movie, cast, year)
    }
}

/* =============================================================================
   PORTRAIT: Header colapsable sin huecos + morph suave a círculo
   ============================================================================= */
@Composable
fun PortraitCollapsingDetails(
    movie: Movie,
    cast: List<CastMember>,
    year: String
) {
    val density = LocalDensity.current
    val screenWidth = with(density) { LocalConfiguration.current.screenWidthDp.dp }
    val fullWidth = screenWidth
    val fullHeight = screenWidth * 1.5f // 2:3
    val minSize = 120.dp // círculo final

    val maxHpx = with(density) { fullHeight.toPx() }
    val minPx = with(density) { minSize.toPx() }
    val range = (maxHpx - minPx).coerceAtLeast(1f)

    var offsetPx by remember { mutableStateOf(0f) }

    val nestedScroll = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): Offset {
                val dy = available.y
                val newOffset = (offsetPx - dy).coerceIn(0f, range)
                val consumed = offsetPx - newOffset
                offsetPx = newOffset
                return Offset(0f, consumed)
            }
        }
    }

    val f = (offsetPx / range).coerceIn(0f, 1f)
    val currentWidth = lerpDp(fullWidth, minSize, f)
    val currentHeight = lerpDp(fullHeight, minSize, f)
    val sidePadding = (fullWidth - currentWidth) / 2
    val cornerDp = (minOf(currentWidth, currentHeight) / 2f) * f
    val shape = if (f >= 0.999f) CircleShape else RoundedCornerShape(cornerDp)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScroll),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            val ctx = LocalContext.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentHeight)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(ctx)
                        .data(movie.posterUrl)
                        .crossfade(false)
                        .build(),
                    contentDescription = null,
                    placeholder = painterResource(R.drawable.ic_poster_placeholder),
                    error = painterResource(R.drawable.ic_poster_placeholder),
                    fallback = painterResource(R.drawable.ic_poster_placeholder),
                    modifier = Modifier
                        .padding(horizontal = sidePadding)
                        .width(currentWidth)
                        .height(currentHeight)
                        .clip(shape)
                        .align(Alignment.TopCenter),
                    contentScale = ContentScale.Crop
                )
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    movie.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EnhancedRatingChip(movie.voteAverage)
                    MetaChip(Icons.Outlined.CalendarToday, year)
                    movie.runtimeMinutes?.let { MetaChip(Icons.Outlined.AccessTime, "$it min") }
                }
                GenreChipsPro(genres = movie.genres, max = 6)

                if (cast.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.section_cast))
                    CastSectionFixed(cast)
                }
                if (movie.overview.isNotBlank()) {
                    SectionTitle(stringResource(R.string.section_synopsis))
                    SynopsisAlways(movie.overview)
                }
            }
        }
    }
}

/* =============================================================================
   LANDSCAPE: póster sin recorte y ajustado a contenido
   ============================================================================= */
@Composable
fun LandscapeDetails(
    movie: Movie,
    cast: List<CastMember>,
    year: String
) {
    val density = LocalDensity.current
    var contentHeightPx by remember { mutableStateOf(0) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val targetPosterHeightPx = if (contentHeightPx > 0) {
            kotlin.math.min(contentHeightPx.toFloat(), maxHeightPx)
        } else {
            maxHeightPx
        }
        val targetPosterHeight = with(density) { targetPosterHeightPx.toDp() }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Poster(
                posterUrl = movie.posterUrl,
                modifier = Modifier
                    .height(targetPosterHeight)
                    .aspectRatio(2f / 3f, matchHeightConstraintsFirst = true)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .onGloballyPositioned { layoutCoordinates ->
                        contentHeightPx = layoutCoordinates.size.height
                    },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    movie.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EnhancedRatingChip(movie.voteAverage)
                    MetaChip(Icons.Outlined.CalendarToday, year)
                    movie.runtimeMinutes?.let { MetaChip(Icons.Outlined.AccessTime, "$it min") }
                }

                GenreChipsPro(genres = movie.genres, max = 8)

                if (movie.overview.isNotBlank()) {
                    SectionTitle(stringResource(R.string.section_synopsis))
                    SynopsisAlways(text = movie.overview)
                }

                if (cast.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.section_cast))
                    CastSectionFixed(cast = cast)
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

/* =============================================================================
   Composables y helpers reutilizables
   ============================================================================= */
@Composable
fun Poster(posterUrl: String?, modifier: Modifier) {
    if (posterUrl != null) {
        AsyncImage(
            model = posterUrl,
            contentDescription = stringResource(R.string.cd_movie_poster),
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit
        )
    } else {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.placeholder_no_poster),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

private val CastRowHeight = 156.dp

@Composable
fun CastSectionFixed(cast: List<CastMember>) {
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val page = 3

    val canBack by remember {
        derivedStateOf { state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > 0 }
    }
    val canFwd by remember {
        derivedStateOf { (state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) < (cast.size - 1) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CastRowHeight)
    ) {
        LazyRow(
            state = state,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(cast, key = { it.id }) { person ->
                CastCardFixed(
                    name = person.name,
                    character = person.character,
                    photoUrl = person.profileUrl
                )
            }
        }

        if (canBack) {
            ArrowSide(
                enabled = true,
                onClick = {
                    val target = (state.firstVisibleItemIndex - page).coerceAtLeast(0)
                    scope.launch { state.animateScrollToItem(target) }
                },
                chevronLeft = true,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            EdgeScrim(Alignment.CenterStart)
        }

        if (canFwd) {
            ArrowSide(
                enabled = true,
                onClick = {
                    val lastVisible = state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    val base = maxOf(lastVisible, state.firstVisibleItemIndex)
                    val target = (base + page).coerceAtMost(cast.lastIndex)
                    scope.launch { state.animateScrollToItem(target) }
                },
                chevronLeft = false,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
            EdgeScrim(Alignment.CenterEnd)
        }
    }
}

@Composable
private fun ArrowSide(
    enabled: Boolean,
    onClick: () -> Unit,
    chevronLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    val content = MaterialTheme.colorScheme.onSurface
    Surface(
        shape = CircleShape,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        color = bg,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled
        ) {
            Icon(
                imageVector = if (chevronLeft) Icons.Outlined.ChevronLeft else Icons.Outlined.ChevronRight,
                contentDescription = if (chevronLeft) stringResource(R.string.cd_prev) else stringResource(R.string.cd_next),
                tint = if (enabled) content else content.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun BoxScope.EdgeScrim(alignment: Alignment) {
    val isStart = alignment == Alignment.CenterStart
    val grad = Brush.horizontalGradient(
        colors = if (isStart)
            listOf(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), Color.Transparent)
        else
            listOf(Color.Transparent, MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
    )
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(24.dp)
            .align(alignment)
            .background(grad)
    )
}

@Composable
private fun CastCardFixed(
    name: String,
    character: String?,
    photoUrl: String?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(96.dp)
            .fillMaxHeight()
    ) {
        val ctx = LocalContext.current
        Surface(
            shape = CircleShape,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            if (photoUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(ctx)
                        .data(photoUrl)
                        .crossfade(false)
                        .build(),
                    contentDescription = name,
                    placeholder = painterResource(R.drawable.ic_avatar_placeholder),
                    error = painterResource(R.drawable.ic_avatar_placeholder),
                    fallback = painterResource(R.drawable.ic_avatar_placeholder),
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("—") }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        val role = character?.takeIf { it.isNotBlank() } ?: " "
        Text(
            role,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            minLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SynopsisAlways(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        lineHeight = MaterialTheme.typography.bodyMedium.fontSize * 1.4f
    )
}

@Composable
fun EnhancedRatingChip(rating: Double) {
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Star,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
fun MetaChip(icon: ImageVector, text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun GenreChipsPro(genres: List<String>, max: Int = 8) {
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
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1
                )
            }
        }
    }
}

/** Stub simple para no añadir dependencias; fila única. */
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

/* ===== Utils ===== */
@Composable
fun lerpDp(start: Dp, end: Dp, fraction: Float): Dp {
    return start + (end - start) * fraction
}
