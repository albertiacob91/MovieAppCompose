package com.example.movieappcompose2.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.usecase.UseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val use: UseCases
) : ViewModel() {

    val paging: Flow<PagingData<Movie>> = use.getFavorites().cachedIn(viewModelScope)

    fun toggleFavorite(id: Long) {
        viewModelScope.launch { use.toggleFav(id) }
    }

    fun runtimeFlow(movieId: Long) = use.runtime(movieId)
}
