package com.example.movieappcompose2.domain.model

data class Movie(
    val id: Long,
    val title: String,
    val posterUrl: String?,
    val overview: String,
    val releaseDate: String,
    val isFavorite: Boolean,
    val lastOpened: Long?,
    val voteAverage: Double,
    val runtimeMinutes: Int? = null,
    val genres: List<String> = emptyList()
)
