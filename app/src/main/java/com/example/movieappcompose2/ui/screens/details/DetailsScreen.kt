package com.example.movieappcompose2.ui.screens.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.movieappcompose2.ui.components.detail.MovieDetailsContent

@Composable
fun DetailsScreen(movieId: Long, vm: DetailsViewModel = hiltViewModel()) {
    LaunchedEffect(movieId) { vm.load(movieId) }
    val state = vm.state.collectAsStateWithLifecycle()
    state.value.movie?.let { movie ->
        MovieDetailsContent(movie = movie, cast = state.value.cast)
    }
}
