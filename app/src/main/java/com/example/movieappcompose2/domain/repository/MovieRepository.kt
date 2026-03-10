package com.example.movieappcompose2.domain.repository

import android.graphics.Path
import androidx.paging.PagingData
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.model.SearchQuery
import kotlinx.coroutines.flow.Flow
enum class Direction { UP, DOWN }


interface MovieRepository {

    // ✅ Unificados
    fun feedFlow(query: String? = null): Flow<List<Movie>>
    suspend fun refreshFirstN(query: String? = null, n: Int = 60)

    suspend fun loadPage(query: String?, direction: Direction, page: Int): Int?
    suspend fun trim(query: String?, direction: Direction, n: Int)


    // ===== Local / otros =====
    fun recentsPaging(): Flow<PagingData<Movie>>
    fun favoritesPaging(): Flow<PagingData<Movie>>
    suspend fun toggleFavorite(id: Long)
    suspend fun markOpened(movie: Movie)
    fun runtime(id: Long): Flow<Int?>
    suspend fun saveSearchQuery(text: String)
    fun recentSearches(limit: Int = 10): Flow<List<SearchQuery>>
    suspend fun clearSearchHistory()

}
