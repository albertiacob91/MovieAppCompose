// data/repository/MovieRepositoryImpl.kt
package com.example.movieappcompose2.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.map
import com.example.movieappcompose2.core.crash.CrashReporter
import com.example.movieappcompose2.core.crash.FeedContext
import com.example.movieappcompose2.data.local.MovieDatabase
import com.example.movieappcompose2.data.local.entity.MovieEntity
import com.example.movieappcompose2.data.local.entity.SearchQueryEntity
import com.example.movieappcompose2.data.mappers.toDomain
import com.example.movieappcompose2.data.mappers.toEntity
import com.example.movieappcompose2.data.remote.TmdbApi
import com.example.movieappcompose2.domain.model.Movie
import com.example.movieappcompose2.domain.model.SearchQuery
import com.example.movieappcompose2.domain.repository.Direction
import com.example.movieappcompose2.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class MovieRepositoryImpl(
    private val api: TmdbApi,
    private val db: MovieDatabase,
    private val crash: CrashReporter,
) : MovieRepository {

    private val pageSize = 20

    // Mapping: null → populares, texto → search(query)
    private companion object {
        const val SCOPE_POP = "popular"
        const val SCOPE_SEARCH = "search"
    }

    // Resolver de scope BD según query
    private data class Scope(val name: String, val key: String?)
    private fun normKey(query: String?) = query?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()
    private fun trimmed(query: String?) = query?.trim()?.takeIf { it.isNotEmpty() }
    private fun scopeOf(query: String?) =
        normKey(query)?.let { Scope(SCOPE_SEARCH, it) } ?: Scope(SCOPE_POP, null)

    // === Feed local reactivo ===
    override fun feedFlow(query: String?): Flow<List<Movie>> =
        db.movieDao()
            .flowByScopeOrderedAll(scopeOf(query).name, scopeOf(query).key)
            .map { it.map(MovieEntity::toDomain) }

    // === Descarga inicial de hasta N películas y persiste con ordinal ===
    override suspend fun refreshFirstN(query: String?, n: Int) {
        val scope = scopeOf(query)
        val qNet = trimmed(query)
        try {
            db.movieDao().clearScope(scope.name, scope.key)
            val entities = mutableListOf<MovieEntity>()
            var page = 1
            var fetched = 0
            while (fetched < n) {
                val dto = if (scope.name == SCOPE_POP) api.getPopular(page)
                else api.searchMovies(qNet!!, page)
                val batch = dto.results.map { it.toEntity() }
                entities += batch
                fetched += batch.size
                if (batch.isEmpty() || page >= dto.totalPages) break
                page++
            }
            db.movieDao().upsertAllIntoScopeWithOrdinal(entities.take(n), scope.name, scope.key)

        } catch (t: Throwable) {
            crash.recordException(
                t, FeedContext(
                    query = query,
                    scope = scope.name,
                    n = n
                ).asKeys()
            )
            throw t
        }
    }



    // === Carga de página: UP = prepend, DOWN = append ===
    override suspend fun loadPage(query: String?, direction: Direction, page: Int): Int? {
        val scope = scopeOf(query)
        val qNet = trimmed(query)
        return try {
            val dto = if (scope.name == SCOPE_POP) api.getPopular(page)
            else api.searchMovies(qNet!!, page)
            val batch = dto.results.map { it.toEntity() }
            when (direction) {
                Direction.UP -> db.movieDao()
                    .prependAllIntoScopeWithOrdinal(batch, scope.name, scope.key)

                Direction.DOWN -> db.movieDao()
                    .appendAllIntoScopeWithOrdinal(batch, scope.name, scope.key)
            }
            if (direction == Direction.DOWN) dto.totalPages else null
        } catch (t: Throwable) {
            crash.recordException(
                t, FeedContext(
                    query = query,
                    scope = scope.name,
                    direction = direction,
                    page = page
                ).asKeys()
            )
            throw t
        }
    }
    // === Recorte de items para mantener ventana deslizante en BD ===
    override suspend fun trim(query: String?, direction: Direction, n: Int) {
        val scope = scopeOf(query)
        try {
            when (direction) {
                Direction.UP   -> db.movieDao().trimTop(scope.name, scope.key, n)
                Direction.DOWN -> db.movieDao().trimBottom(scope.name, scope.key, n)
            }
        } catch (t: Throwable) {
            crash.recordException(
                t, FeedContext(
                    query = query,
                    scope = scope.name,
                    direction = direction,
                    n = n
                ).asKeys()
            )
            throw t
        }
    }

    // === Paging locales Favoritos y Recientes ===
    override fun recentsPaging() =
        Pager(PagingConfig(pageSize)) { db.movieDao().pagingRecents() }
            .flow.map { it.map(MovieEntity::toDomain) }

    override fun favoritesPaging() =
        Pager(PagingConfig(pageSize)) { db.movieDao().pagingFavorites() }
            .flow.map { it.map(MovieEntity::toDomain) }

    // === Quick actions: favoritos / último abierto ===
    override suspend fun toggleFavorite(id: Long) {
        val dao = db.movieDao()
        val current = dao.byId(id)
        val new = !(current?.isFavorite ?: false)
        val updated = dao.setFavorite(id, new)

        if (updated == 0 && current == null) {
            val inserted = dao.insertIgnore(
                MovieEntity(id, "(Sin título)", null, null, null, 0.0)
                    .copy(isFavorite = new)
            )
            if (inserted == -1L) dao.setFavorite(id, new)
        }
    }

    override suspend fun markOpened(movie: Movie) =
        db.movieDao().touchOpened(movie.id, System.currentTimeMillis())


    // === Runtime: flow con auto-fetch si falta en caché ===
    override fun runtime(id: Long): Flow<Int?> = flow {
        val cached = db.movieDao().runtimeNullable(id)
        if (cached == null) {
            try {
                val d = api.getMovieDetails(id)
                db.movieDao().updateRuntimeAndMeta(
                    id = id,
                    runtime = d.runtime,
                    releaseDate = d.releaseDate,
                    voteAverage = d.voteAverage
                )
            } catch (_: Exception) {
            }
        }
        emitAll(db.movieDao().runtimeFlow(id))
    }.distinctUntilChanged()

    // === Search history ===
    override suspend fun saveSearchQuery(text: String) {
        val q = text.trim().ifEmpty { return }
        val dao = db.searchDao()
        val now = System.currentTimeMillis()
        if (dao.insertIgnore(SearchQueryEntity(query = q, lastUsedTs = now)) == -1L) {
            dao.touch(q, now)
        }
    }

    override fun recentSearches(limit: Int): Flow<List<SearchQuery>> =
        db.searchDao().recent(limit).map { it.map { e -> e.toDomain() } }

    override suspend fun clearSearchHistory() =
        db.searchDao().clearAll()
}
