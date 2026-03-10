// data/local/dao/MovieDao.kt
package com.example.movieappcompose2.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.example.movieappcompose2.data.local.entity.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    // =========================
    // 1) Paging
    // =========================

    /** PagingSource de recientes, ordenados por última apertura (desc) */
    @Query("SELECT * FROM movies WHERE lastOpened IS NOT NULL ORDER BY lastOpened DESC")
    fun pagingRecents(): PagingSource<Int, MovieEntity>

    /** PagingSource de favoritos, ordenados alfabéticamente por título */
    @Query("SELECT * FROM movies WHERE isFavorite != 0 ORDER BY title")
    fun pagingFavorites(): PagingSource<Int, MovieEntity>

    // =========================
    // 2) CRUD / base
    // =========================

    /** Inserta ignorando conflicto si el id ya existe; devuelve rowId o -1 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(movie: MovieEntity): Long

    /** Marca/desmarca favorito; devuelve nº filas afectadas */
    @Query("UPDATE movies SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Long, fav: Boolean): Int

    /** Actualiza marca de tiempo de última apertura */
    @Query("UPDATE movies SET lastOpened = :ts WHERE id = :id")
    suspend fun touchOpened(id: Long, ts: Long)

    /** Obtiene una película por id (o null) */
    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun byId(id: Long): MovieEntity?

    /** Obtiene varias películas por lista de ids */
    @Query("SELECT * FROM movies WHERE id IN (:ids)")
    suspend fun byIds(ids: List<Long>): List<MovieEntity>

    /** Borra películas no referenciadas (no favoritas y nunca abiertas) */
    @Query("DELETE FROM movies WHERE isFavorite = 0 AND (lastOpened IS NULL)")
    suspend fun clearNonReferenced()

    // =========================
    // 3) Runtime / meta
    // =========================

    /** Flujo del runtime (minutos) de una película por id */
    @Query("SELECT runtimeMinutes FROM movies WHERE id = :id LIMIT 1")
    fun runtimeFlow(id: Long): Flow<Int?>

    /** Runtime nullable inmediato (no flujo) por id */
    @Query("SELECT runtimeMinutes FROM movies WHERE id = :id LIMIT 1")
    suspend fun runtimeNullable(id: Long): Int?

    /** Actualiza runtime y metadatos (sin sobreescribir releaseDate si ya existe) */
    @Query(
        """
        UPDATE movies
        SET runtimeMinutes = :runtime,
            releaseDate    = COALESCE(:releaseDate, releaseDate),
            voteAverage    = :voteAverage
        WHERE id = :id
        """
    )
    suspend fun updateRuntimeAndMeta(
        id: Long,
        runtime: Int?,
        releaseDate: String?,
        voteAverage: Double
    )

    /** Actualiza solo el runtime */
    @Query("UPDATE movies SET runtimeMinutes = :minutes WHERE id = :id")
    suspend fun updateRuntime(id: Long, minutes: Int?)

    // =========================
    // 4) Scope core (upserts + clear)
    // =========================

    /** Upsert parcial dentro de un scope, fijando ordinal si no existe */
    @Query(
        """
        UPDATE movies SET
            title          = :title,
            posterPath     = :posterPath,
            overview       = :overview,
            releaseDate    = :releaseDate,
            voteAverage    = :voteAverage,
            runtimeMinutes = COALESCE(runtimeMinutes, :runtimeMinutes),
            genresCsv      = COALESCE(genresCsv, :genresCsv),
            pageScope      = :scope,
            pageScopeKey   = :scopeKey,
            ordinalInScope = COALESCE(ordinalInScope, :ordinalInScope)
        WHERE id = :id
        """
    )
    suspend fun upsertIntoScopeWithOrdinal(
        id: Long,
        title: String,
        posterPath: String?,
        overview: String?,
        releaseDate: String?,
        voteAverage: Double,
        runtimeMinutes: Int?,
        genresCsv: String?,
        scope: String,
        scopeKey: String?,
        ordinalInScope: Int
    )

    /** Upsert en lote dentro de un scope asignando ordinales consecutivos desde 1 */
    @Transaction
    suspend fun upsertAllIntoScopeWithOrdinal(movies: List<MovieEntity>, scope: String, scopeKey: String?) {
        var ordinal = 1
        for (m in movies) {
            insertIgnore(m) // garantiza existencia antes del UPDATE
            upsertIntoScopeWithOrdinal(
                id = m.id,
                title = m.title,
                posterPath = m.posterPath,
                overview = m.overview,
                releaseDate = m.releaseDate,
                voteAverage = m.voteAverage,
                runtimeMinutes = m.runtimeMinutes,
                genresCsv = m.genresCsv,
                scope = scope,
                scopeKey = scopeKey,
                ordinalInScope = ordinal
            )
            ordinal++
        }
    }

    /** Limpia todas las asignaciones de scope/ordinal de ese scope */
    @Query(
        """
        UPDATE movies
        SET ordinalInScope = NULL, pageScope = NULL, pageScopeKey = NULL
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        """
    )
    suspend fun clearScope(scope: String, scopeKey: String?)

    // =========================
    // 5) Ordinal helpers
    // =========================

    /** Devuelve el máximo ordinal actual del scope (0 si vacío) */
    @Query(
        """
        SELECT COALESCE(MAX(ordinalInScope), 0)
        FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        """
    )
    suspend fun maxOrdinalInScope(scope: String, scopeKey: String?): Int

    /** Devuelve el mínimo ordinal actual del scope (1 si vacío) */
    @Query(
        """
        SELECT COALESCE(MIN(ordinalInScope), 1)
        FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        """
    )
    suspend fun minOrdinalInScope(scope: String, scopeKey: String?): Int

    // =========================
    // 6) Append / Prepend (usa helpers)
    // =========================

    /** Añade una lista al final del scope, asignando ordinales crecientes a partir del máximo+1 */
    @Transaction
    suspend fun appendAllIntoScopeWithOrdinal(movies: List<MovieEntity>, scope: String, scopeKey: String?) {
        var ordinal = maxOrdinalInScope(scope, scopeKey) + 1
        for (m in movies) {
            insertIgnore(m)
            upsertIntoScopeWithOrdinal(
                id = m.id,
                title = m.title,
                posterPath = m.posterPath,
                overview = m.overview,
                releaseDate = m.releaseDate,
                voteAverage = m.voteAverage,
                runtimeMinutes = m.runtimeMinutes,
                genresCsv = m.genresCsv,
                scope = scope,
                scopeKey = scopeKey,
                ordinalInScope = ordinal
            )
            ordinal++
        }
    }

    /** Añade una lista al principio del scope, usando ordinales antes del mínimo actual */
    @Transaction
    suspend fun prependAllIntoScopeWithOrdinal(movies: List<MovieEntity>, scope: String, scopeKey: String?) {
        val minNow = minOrdinalInScope(scope, scopeKey)
        var ordinal = minNow - movies.size
        for (m in movies) {
            insertIgnore(m)
            upsertIntoScopeWithOrdinal(
                id = m.id,
                title = m.title,
                posterPath = m.posterPath,
                overview = m.overview,
                releaseDate = m.releaseDate,
                voteAverage = m.voteAverage,
                runtimeMinutes = m.runtimeMinutes,
                genresCsv = m.genresCsv,
                scope = scope,
                scopeKey = scopeKey,
                ordinalInScope = ordinal
            )
            ordinal++
        }
    }

    // =========================
    // 7) Flujos por scope
    // =========================

    /** Flujo limitado por scope y ordenado por ordinal ascendente */
    @Query(
        """
        SELECT * FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        ORDER BY ordinalInScope ASC
        LIMIT :limit
        """
    )
    fun flowByScopeOrdered(scope: String, scopeKey: String?, limit: Int): Flow<List<MovieEntity>>

    /** Flujo completo por scope, ordenado por ordinal ascendente */
    @Query(
        """
        SELECT * FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        ORDER BY ordinalInScope ASC
        """
    )
    fun flowByScopeOrderedAll(scope: String, scopeKey: String?): Flow<List<MovieEntity>>

    // =========================
    // 8) Ventana deslizante (ids + trims)
    // =========================

    /** Ids de los primeros n elementos del scope (por ordinal asc) */
    @Query(
        """
        SELECT id FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        ORDER BY ordinalInScope ASC
        LIMIT :n
        """
    )
    suspend fun firstNIdsInScope(scope: String, scopeKey: String?, n: Int): List<Long>

    /** Ids de los últimos n elementos del scope (por ordinal desc) */
    @Query(
        """
        SELECT id FROM movies
        WHERE pageScope = :scope
          AND ((:scopeKey IS NULL AND pageScopeKey IS NULL) OR pageScopeKey = :scopeKey)
        ORDER BY ordinalInScope DESC
        LIMIT :n
        """
    )
    suspend fun lastNIdsInScope(scope: String, scopeKey: String?, n: Int): List<Long>

    /** Limpia scope/ordinal de una lista concreta de ids */
    @Query(
        """
        UPDATE movies
        SET ordinalInScope = NULL, pageScope = NULL, pageScopeKey = NULL
        WHERE id IN (:ids)
        """
    )
    suspend fun clearScopeByIds(ids: List<Long>)

    /** Recorta n elementos desde el tope del scope (por ordinal asc) */
    @Transaction
    suspend fun trimTop(scope: String, scopeKey: String?, n: Int) {
        val ids = firstNIdsInScope(scope, scopeKey, n)
        if (ids.isNotEmpty()) clearScopeByIds(ids)
    }

    /** Recorta n elementos desde el fondo del scope (por ordinal desc) */
    @Transaction
    suspend fun trimBottom(scope: String, scopeKey: String?, n: Int) {
        val ids = lastNIdsInScope(scope, scopeKey, n)
        if (ids.isNotEmpty()) clearScopeByIds(ids)
    }
}
