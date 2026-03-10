package com.example.movieappcompose2.ui.screens.favorites

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.distinctUntilChanged
import com.example.movieappcompose2.ui.components.MovieCard
import com.example.movieappcompose2.ui.components.shimmer.ShimmerMovieCard

@Composable
fun FavoritesScreen(
    vm: FavoritesViewModel = hiltViewModel(),
    onMovieClick: (Long) -> Unit,
    onScrollableChanged: (Boolean) -> Unit = {}
) {
    val lazyItems = vm.paging.collectAsLazyPagingItems()

    LaunchedEffect(lazyItems) { lazyItems.refresh() }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 2 else 1

    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState) {
        snapshotFlow { gridState.canScrollForward || gridState.canScrollBackward }
            .distinctUntilChanged()
            .collect { canScroll -> onScrollableChanged(canScroll) }
    }

    // Carga inicial con skeletons
    val isInitialLoading =
        lazyItems.itemCount == 0 &&
                lazyItems.loadState.refresh is androidx.paging.LoadState.Loading

    if (isInitialLoading) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(columns * 6) { ShimmerMovieCard() }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            count = lazyItems.itemCount,
            key = { index -> lazyItems[index]?.id ?: index.toLong() }
        ) { index ->
            val movie = lazyItems[index]
            if (movie != null) {
                MovieCard(
                    movie = movie,
                    onClick = onMovieClick,
                    runtimeFlow = vm::runtimeFlow
                )
            }
        }

        // Append con skeletons
        val appendLoading = lazyItems.loadState.append is androidx.paging.LoadState.Loading
        if (appendLoading) {
            items(columns * 2) { ShimmerMovieCard() }
        }
    }
}
