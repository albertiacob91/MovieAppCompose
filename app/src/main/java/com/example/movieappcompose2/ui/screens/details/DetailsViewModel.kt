package com.example.movieappcompose2.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.movieappcompose2.data.local.MovieDatabase
import com.example.movieappcompose2.data.mappers.toDomain
import com.example.movieappcompose2.data.remote.TmdbApi
import com.example.movieappcompose2.domain.model.CastMember
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.usecase.UseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.movieappcompose2.data.remote.errors.ApiResult
import com.example.movieappcompose2.data.remote.errors.RetrofitException
import com.example.movieappcompose2.data.remote.errors.apiCall
import com.example.movieappcompose2.data.remote.errors.userMessage

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val db: MovieDatabase,
    private val api: TmdbApi,
    private val use: UseCases
) : ViewModel() {

    data class UiState(
        val movie: Movie? = null,
        val cast: List<CastMember> = emptyList(),
        val loading: Boolean = false,
        val error: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun load(id: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            val entity = db.movieDao().byId(id)
            val baseMovie = entity?.toDomain()

            try {
                val detailsRes = async { apiCall { api.getMovieDetails(id) } }
                val creditsRes = async { apiCall { api.getMovieCredits(id) } }

                val details = when (val r = detailsRes.await()) {
                    is ApiResult.Success -> r.data
                    is ApiResult.Error -> throw RetrofitException(r.error)
                }
                val credits = when (val r = creditsRes.await()) {
                    is ApiResult.Success -> r.data
                    is ApiResult.Error -> throw RetrofitException(r.error)
                }

                db.withTransaction {
                    if (entity == null) {
                        db.movieDao().insertIgnore(
                            com.example.movieappcompose2.data.local.entity.MovieEntity(
                                id = id,
                                title = baseMovie?.title ?: details.title,
                                posterPath = details.posterPath,
                                overview = baseMovie?.overview ?: details.overview,
                                releaseDate = baseMovie?.releaseDate ?: details.releaseDate,
                                voteAverage = details.voteAverage,
                                runtimeMinutes = details.runtime,
                                isFavorite = false,
                                lastOpened = null,
                                genresCsv = null
                            )
                        )
                    }

                    db.movieDao().updateRuntimeAndMeta(
                        id = id,
                        runtime = details.runtime,
                        releaseDate = details.releaseDate,
                        voteAverage = details.voteAverage
                    )
                }

                val updated = db.movieDao().byId(id)?.toDomain() ?: baseMovie
                val cast = credits.cast.sortedBy { it.order }.take(10).map { it.toDomain() }

                _state.value = UiState(movie = updated, cast = cast, loading = false)
                updated?.let { use.markOpened(it) }

            } catch (e: RetrofitException) {
                _state.value = UiState(
                    movie = baseMovie,
                    cast = emptyList(),
                    loading = false,
                    error = e.netError.userMessage()
                )
                baseMovie?.let { use.markOpened(it) }
            } catch (e: Exception) {
                _state.value = UiState(
                    movie = baseMovie,
                    cast = emptyList(),
                    loading = false,
                    error = e.localizedMessage ?: "Error inesperado."
                )
                baseMovie?.let { use.markOpened(it) }
            }
        }
    }

    fun toggleFavorite() {
        val current = _state.value.movie ?: return
        viewModelScope.launch {
            use.toggleFav(current.id)
            _state.value = _state.value.copy(
                movie = current.copy(isFavorite = !current.isFavorite)
            )
        }
    }
}
