package com.example.movieappcompose2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val posterPath: String?,
    val overview: String?,
    val releaseDate: String?,
    val voteAverage: Double = 0.0,
    val runtimeMinutes: Int? = null,
    val isFavorite: Boolean = false,
    val lastOpened: Long? = null,
    val genresCsv: String? = null,
    val pageNumber: Int? = null,
    val pageScope: String? = null,
    val pageScopeKey: String? = null,
    val ordinalInScope: Int? = null
)
