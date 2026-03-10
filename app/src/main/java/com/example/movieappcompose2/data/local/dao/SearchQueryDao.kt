package com.example.movieappcompose2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movieappcompose2.data.local.entity.SearchQueryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchQueryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: SearchQueryEntity): Long

    @Query("UPDATE search_queries SET lastUsedTs = :ts WHERE query = :query")
    suspend fun touch(query: String, ts: Long): Int

    @Query("SELECT * FROM search_queries ORDER BY lastUsedTs DESC LIMIT :limit")
    fun recent(limit: Int = 10): Flow<List<SearchQueryEntity>>

    @Query("DELETE FROM search_queries")
    suspend fun clearAll()
}
