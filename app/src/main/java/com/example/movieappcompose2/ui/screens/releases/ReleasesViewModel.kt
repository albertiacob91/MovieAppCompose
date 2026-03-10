package com.example.movieappcompose2.ui.screens.releases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieappcompose2.data.mappers.toEntity
import com.example.movieappcompose2.data.remote.TmdbApi
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.data.mappers.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReleasesViewModel @Inject constructor(
    private val api: TmdbApi
) : ViewModel() {

    data class UiState(
        val items: List<Movie> = emptyList(),
        val page: Int = 1,
        val totalPages: Int? = null,
        val initialLoading: Boolean = false,
        val loadingMore: Boolean = false,
        val endReached: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    fun initialLoad() {
        if (_state.value.items.isNotEmpty() || _state.value.initialLoading) return
        _state.value = _state.value.copy(initialLoading = true)
        viewModelScope.launch { fetch(page = 1, append = false) }
    }

    fun loadNext() {
        val s = _state.value
        if (s.loadingMore || s.initialLoading || s.endReached) return
        val next = s.page + 1
        if (s.totalPages != null && next > s.totalPages) {
            _state.value = s.copy(endReached = true)
            return
        }
        _state.value = s.copy(loadingMore = true)
        viewModelScope.launch { fetch(page = next, append = true) }
    }

    private suspend fun fetch(page: Int, append: Boolean) {
        try {
            val dto = api.getNowPlaying(page)
            val movies = dto.results.map { it.toEntity().toDomain() }
            _state.value = _state.value.copy(
                items = if (append) _state.value.items + movies else movies,
                page = page,
                totalPages = dto.totalPages,
                initialLoading = false,
                loadingMore = false,
                endReached = page >= dto.totalPages
            )
        } catch (_: Exception) {
            _state.value = _state.value.copy(initialLoading = false, loadingMore = false)
        }
    }
}
