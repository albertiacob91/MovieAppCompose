package com.example.movieappcompose2.ui.screens.releases

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.ui.components.MovieCard
import com.example.movieappcompose2.ui.components.shimmer.ShimmerMovieCard

@Composable
fun ReleasesScreen(
    onMovieClick: (Long) -> Unit,
    onScrollableChanged: (Boolean) -> Unit = {},
    vm: ReleasesViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 2 else 1
    val gridState = rememberLazyGridState()

    // cargar la primera vez
    LaunchedEffect(Unit) { vm.initialLoad() }

    // detectar scroll
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.canScrollForward || gridState.canScrollBackward }
            .collect { onScrollableChanged(it) }
    }

    // trigger para cargar más al fondo
    LaunchedEffect(gridState, state.items.size) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { lastVisible ->
                val threshold = (state.items.size - columns * 3).coerceAtLeast(0)
                if (lastVisible >= threshold) vm.loadNext()
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)
    ) {
        itemsIndexed(state.items, key = { _, m: Movie -> m.id }) { _, movie ->
            MovieCard(movie = movie, onClick = onMovieClick, runtimeFlow = null)
        }

        if (state.loadingMore) {
            items(columns * 2) { ShimmerMovieCard() }
        }

        if (state.initialLoading && state.items.isEmpty()) {
            items(columns * 6) { ShimmerMovieCard() }
        }
    }
}
