// domain/usecase/UseCases.kt
package com.example.movieappcompose2.domain.usecase

import androidx.paging.PagingData
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.model.SearchQuery
import com.example.movieappcompose2.domain.repository.Direction
import com.example.movieappcompose2.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow

// ===== Feed unificado =====
class FeedFlow(private val repo: MovieRepository) {
    operator fun invoke(query: String? = null): Flow<List<Movie>> = repo.feedFlow(query)
}
class RefreshFeed(private val repo: MovieRepository) {
    suspend operator fun invoke(query: String? = null, n: Int = 60) = repo.refreshFirstN(query, n)
}

// ✅ Nuevos unificados
class LoadPage(private val repo: MovieRepository) {
    suspend operator fun invoke(query: String?, direction: Direction, page: Int): Int? =
        repo.loadPage(query, direction, page)
}
class TrimFeed(private val repo: MovieRepository) {
    suspend operator fun invoke(query: String?, direction: Direction, n: Int) =
        repo.trim(query, direction, n)
}

// ===== existentes =====
class GetRecentsPaging(private val repo: MovieRepository) {
    operator fun invoke(): Flow<PagingData<Movie>> = repo.recentsPaging()
}
class GetFavoritesPaging(private val repo: MovieRepository) {
    operator fun invoke(): Flow<PagingData<Movie>> = repo.favoritesPaging()
}
class ToggleFavorite(private val repo: MovieRepository) {
    suspend operator fun invoke(id: Long) = repo.toggleFavorite(id)
}
class MarkOpened(private val repo: MovieRepository) {
    suspend operator fun invoke(movie: Movie) = repo.markOpened(movie)
}
class Runtime(private val repo: MovieRepository) {
    operator fun invoke(id: Long) = repo.runtime(id)
}
class SaveSearchQuery(private val repo: MovieRepository) {
    suspend operator fun invoke(text: String) = repo.saveSearchQuery(text)
}
class RecentSearches(private val repo: MovieRepository) {
    operator fun invoke(limit: Int = 20): Flow<List<SearchQuery>> = repo.recentSearches(limit)
}
class ClearSearchHistory(private val repo: MovieRepository) {
    suspend operator fun invoke() = repo.clearSearchHistory()
}


// ===== agrupador =====
data class UseCases(
    val feedFlow: FeedFlow,
    val refreshFeed: RefreshFeed,
    val loadPage: LoadPage,
    val trimFeed: TrimFeed,

    val getRecents: GetRecentsPaging,
    val getFavorites: GetFavoritesPaging,
    val toggleFav: ToggleFavorite,
    val markOpened: MarkOpened,
    val runtime: Runtime,
    val saveSearch: SaveSearchQuery,
    val recentSearches: RecentSearches,
    val clearSearchHistory: ClearSearchHistory,

)
