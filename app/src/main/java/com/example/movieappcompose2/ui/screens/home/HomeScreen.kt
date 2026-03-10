// HomeScreen.kt
package com.example.movieappcompose2.ui.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import com.example.movieappcompose2.ui.components.MovieCard
import com.example.movieappcompose2.domain.repository.Direction
import com.example.movieappcompose2.ui.components.shimmer.ShimmerMovieCard

@Composable
fun HomeScreen(
    query: String,
    onMovieClick: (Long) -> Unit,
    vm: HomeViewModel = hiltViewModel(),
    onScrollableChanged: (Boolean) -> Unit = {},
    isSearchMode: Boolean,                    // se mantiene por API, no se usa aquí ya
    onRequestHideSearchBar: () -> Unit = {}   // se mantiene por API, no se usa aquí ya
) {
    val state by vm.state.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 2 else 1

    val gridState = rememberSaveable(query, saver = LazyGridState.Saver) { LazyGridState() }

    var lastQuery by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(query) {
        if (lastQuery != query) {
            gridState.scrollToItem(0)
            vm.observe(query)
            lastQuery = query
        }
    }

    LaunchedEffect(gridState, query) {
        snapshotFlow { gridState.canScrollForward || gridState.canScrollBackward }
            .distinctUntilChanged()
            .collect { onScrollableChanged(it) }
    }

    LaunchedEffect(gridState, state.items.size, query) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .distinctUntilChanged()
            .collect { lastVisible ->
                val threshold = maxOf(0, state.items.size - (columns * 4))
                if (lastVisible >= threshold && !state.endReachedBottom && !state.loadingMoreDown) {
                    vm.load(Direction.DOWN)
                }
            }
    }

    LaunchedEffect(gridState, state.items.size, query) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0 }
            .distinctUntilChanged()
            .collect { firstVisible ->
                val thresholdTop = columns * 2
                if (firstVisible <= thresholdTop && !state.endReachedTop && !state.loadingMoreUp) {
                    vm.load(Direction.UP)
                }
            }
    }

    when {
        state.loading && state.items.isEmpty() -> {
            val placeholderCount = if (isLandscape) 8 else 6
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(placeholderCount) { ShimmerMovieCard() }
            }
        }
        state.error != null && state.items.isEmpty() -> {
            Text("Error: ${state.error}", modifier = Modifier.padding(16.dp))
        }
        else -> {
            key(query) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {


                    /*
                    if (BuildConfig.DEBUG) {
                        item(span = { GridItemSpan(columns) }) {
                            CrashTestButton(
                                onCrash = { vm.forceCrash() }
                            )
                        }
                    }
                    */

                    itemsIndexed(state.items, key = { _, m -> m.id }) { _, movie ->
                        MovieCard(
                            movie = movie,
                            onClick = onMovieClick,
                            runtimeFlow = vm::runtimeFlow
                        )
                    }

                    if (state.loadingMoreDown && !state.endReachedBottom) {
                        items(columns * 2, span = { GridItemSpan(1) }) { ShimmerMovieCard() }
                    }

                    if (state.loadingMoreUp && !state.endReachedTop) {
                        items(columns, span = { GridItemSpan(columns) }) {
                            Column { repeat(2) { ShimmerMovieCard() } }
                        }
                    }
                }
            }
        }
    }
}



/*@Composable
fun CrashTestButton(onCrash: () -> Unit) {
   if (BuildConfig.DEBUG) {
       androidx.compose.material3.Button(onClick = onCrash) {
           Text("CRASH TEST")
       }
   }
}
*/

