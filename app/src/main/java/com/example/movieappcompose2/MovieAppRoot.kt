// MovieAppRoot.kt
package com.example.movieappcompose2

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.movieappcompose2.ui.components.bars.HomeSearchBar
import com.example.movieappcompose2.ui.components.bars.MainBottomBar
import com.example.movieappcompose2.ui.components.bars.MainTopBar
import com.example.movieappcompose2.ui.components.navigation.AppNavHost
import com.example.movieappcompose2.ui.navigation.Routes
import com.example.movieappcompose2.ui.screens.details.DetailsViewModel
import com.example.movieappcompose2.ui.search.SearchesViewModel
import com.example.movieappcompose2.ui.util.resetSearch
import androidx.compose.ui.res.stringResource
import com.example.movieappcompose2.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieAppRoot() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var searchMode by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var committedQuery by rememberSaveable { mutableStateOf("") }
    var showConfirmClear by rememberSaveable { mutableStateOf(false) }
    var canCollapseAppBar by rememberSaveable { mutableStateOf(true) }

    val focus = LocalFocusManager.current

    val searchesVm: SearchesViewModel = hiltViewModel()
    val recentSearches by searchesVm.recent()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val isDetails = currentRoute?.startsWith("${Routes.DETAILS}/") == true
    val showSearchBar = searchMode && currentRoute == Routes.HOME

    val appBarState = rememberTopAppBarState()
    val scrollBehavior = enterAlwaysScrollBehavior(appBarState)

    LaunchedEffect(currentRoute, canCollapseAppBar) {
        appBarState.heightOffset = 0f
        appBarState.contentOffset = 0f
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute == Routes.FAVORITES || currentRoute == Routes.RECENTS) {
            resetSearch(
                setSearchMode = { searchMode = it },
                setQuery = { query = it },
                setCommittedQuery = { committedQuery = it },
                clearFocus = { focus.clearFocus() }
            )
        }
    }

    fun hideSearchBarOnScrollDown() {
        if (searchMode) {
            searchMode = false
            focus.clearFocus()
        }
    }

    fun submitSearch() {
        val q = query.trim()
        committedQuery = if (q.isNotEmpty()) {
            searchesVm.save(q)
            q
        } else ""
        focus.clearFocus()
    }

    fun toggleSearchModeFromIcon() {
        val willShow = !searchMode
        searchMode = willShow
        if (!willShow) {
            resetSearch(
                setSearchMode = { searchMode = it },
                setQuery = { query = it },
                setCommittedQuery = { committedQuery = it },
                clearFocus = { focus.clearFocus() }
            )
        }
    }

    // ⬇️ Interceptor global: oculta el buscador en el primer pixel de scroll hacia abajo
    val hideOnScrollConnection = remember(searchMode) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (searchMode && available.y < -0.5f) {  // umbral muy sensible
                    hideSearchBarOnScrollDown()
                }
                return Offset.Zero
            }
        }
    }

    // Orden importa: primero hide, luego app bar
    val scaffoldModifier =
        if (canCollapseAppBar) {
            Modifier
                .nestedScroll(hideOnScrollConnection)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        } else {
            Modifier.nestedScroll(hideOnScrollConnection)
        }

    if (showSearchBar) {
        BackHandler {
            resetSearch(
                setSearchMode = { searchMode = it },
                setQuery = { query = it },
                setCommittedQuery = { committedQuery = it },
                clearFocus = { focus.clearFocus() }
            )
        }
    }

    // VM de detalles para icono favorito
    val detailsVm: DetailsViewModel? =
        if (isDetails && navBackStackEntry != null) hiltViewModel(navBackStackEntry!!) else null
    val detailsState by detailsVm?.state?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(null) }
    val detailsTitle = detailsState?.movie?.title ?: stringResource(R.string.title_details)
    val detailsIsFav = detailsState?.movie?.isFavorite == true

    Scaffold(
        modifier = scaffoldModifier,
        topBar = {
            MainTopBar(
                isDetails = isDetails,
                title = when {
                    isDetails -> detailsTitle
                    currentRoute == Routes.FAVORITES -> stringResource(R.string.title_favorites)
                    currentRoute == Routes.RECENTS -> stringResource(R.string.title_recents)
                    currentRoute == Routes.RELEASES -> stringResource(R.string.title_releases)
                    else -> stringResource(R.string.title_home)
                    },
                isFav = detailsIsFav,
                showSearchIcon = currentRoute == Routes.HOME,
                showClearHistoryAction = currentRoute == Routes.RECENTS && recentSearches.isNotEmpty(),
                onBack = { navController.popBackStack() },
                onToggleFavorite = { detailsVm?.toggleFavorite() },
                onSearchIconClick = { toggleSearchModeFromIcon() },
                onClearHistoryClick = { showConfirmClear = true },
                scrollBehavior = scrollBehavior,

                // 🆕: muestra el icono de Recientes cuando estás en HOME
                showRecentsIcon = currentRoute == Routes.HOME,
                onRecentsClick = {
                    // navega a la lista de búsquedas recientes
                    navController.navigate(Routes.RECENTS) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    }
                }
            )
        },
        bottomBar = {
            if (!isDetails) {
                MainBottomBar(
                    currentRoute = currentRoute,
                    onHomeClick = {
                        resetSearch(
                            setSearchMode = { searchMode = it },
                            setQuery = { query = it },
                            setCommittedQuery = { committedQuery = it },
                            clearFocus = { focus.clearFocus() }
                        )
                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        }
                    },
                    // onRecentsClick = { ... } // ❌ eliminado
                    onFavoritesClick = {
                        navController.navigate(Routes.FAVORITES) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        }
                    },
                    // 🆕 Estrenos
                    onReleasesClick = {
                        resetSearch(
                            setSearchMode = { searchMode = it },
                            setQuery = { query = it },
                            setCommittedQuery = { committedQuery = it },
                            clearFocus = { focus.clearFocus() }
                        )
                        navController.navigate(Routes.RELEASES) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .animateContentSize() // suaviza el cambio de altura
        ) {
            // Buscador animado
            AnimatedVisibility(
                visible = showSearchBar,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(durationMillis = 100)
                ) + fadeOut(tween(100))
            ) {
                HomeSearchBar(
                    value = query,
                    onValueChange = { newText ->
                        query = newText
                        if (newText.isBlank()) committedQuery = ""
                    },
                    onSearch = { submitSearch() },
                    onClear = {
                        query = ""
                        committedQuery = ""
                        focus.clearFocus()
                    }
                )
            }

            AppNavHost(
                navController = navController,
                searchesVm = searchesVm,
                committedQuery = committedQuery,
                onMovieClick = { id -> navController.navigate("${Routes.DETAILS}/$id") },
                onSearchSelectedFromRecents = { text ->
                    searchMode = true
                    query = text
                    committedQuery = text
                    navController.navigate(Routes.HOME) { launchSingleTop = true }
                },
                onScrollableChanged = { canScroll -> canCollapseAppBar = canScroll },
                isSearchMode = searchMode,
                onScrollUpHideSearch = { hideSearchBarOnScrollDown() }
            )
        }
    }
    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text(stringResource(R.string.dialog_clear_history_title)) },
            text = { Text(stringResource(R.string.dialog_clear_history_message)) },
            confirmButton = {
                TextButton(onClick = {
                    searchesVm.clearAll()     // ⬅️ borra de verdad
                    showConfirmClear = false  // cierra el diálogo
                }) {
                    Text(stringResource(R.string.dialog_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}
