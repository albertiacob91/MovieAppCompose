// ui/components/navigation/AppNavHost.kt
package com.example.movieappcompose2.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.movieappcompose2.ui.navigation.Routes
import com.example.movieappcompose2.ui.screens.details.DetailsScreen
import com.example.movieappcompose2.ui.screens.favorites.FavoritesScreen
import com.example.movieappcompose2.ui.screens.home.HomeScreen
import com.example.movieappcompose2.ui.screens.recents.RecentsScreen
import com.example.movieappcompose2.ui.screens.releases.ReleasesScreen
import com.example.movieappcompose2.ui.search.SearchesViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    searchesVm: SearchesViewModel,
    committedQuery: String,
    onMovieClick: (Long) -> Unit,
    onSearchSelectedFromRecents: (String) -> Unit,
    onScrollableChanged: (Boolean) -> Unit,
    isSearchMode: Boolean,
    onScrollUpHideSearch: () -> Unit
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                query = committedQuery,
                onMovieClick = onMovieClick,
                onScrollableChanged = onScrollableChanged,
                isSearchMode = isSearchMode,
                onRequestHideSearchBar = onScrollUpHideSearch
            )
        }

        // 🆕 Estrenos
        composable(Routes.RELEASES) {
            ReleasesScreen(
                onMovieClick = onMovieClick,
                onScrollableChanged = onScrollableChanged
            )
        }

        composable(Routes.RECENTS) {
            RecentsScreen(
                searchesVm = searchesVm,
                onSearchSelected = onSearchSelectedFromRecents,
                onScrollableChanged = onScrollableChanged
            )
        }

        composable (Routes.FAVORITES) {
            FavoritesScreen(
                onMovieClick = onMovieClick,
                onScrollableChanged = onScrollableChanged
            )
        }

        composable(
            route = "${Routes.DETAILS}/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.LongType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getLong("movieId") ?: return@composable
            DetailsScreen(movieId = movieId)
        }
    }
}
