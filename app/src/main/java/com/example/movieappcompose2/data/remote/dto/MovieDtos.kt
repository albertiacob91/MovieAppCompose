// data/remote/dto/MovieDtos.kt
package com.example.movieappcompose2.data.remote.dto

import com.google.gson.annotations.SerializedName
data class MoviePageDto(
    val page: Int,
    @SerializedName("results")
    val results: List<MovieDto>,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("total_results")
    val totalResults: Int
)
data class MovieDto(
    val id: Long,
    val title: String,

    @SerializedName("poster_path")
    val posterPath: String?,
    @SerializedName("backdrop_path")
    val backdropPath: String?,
    val overview: String?,
    @SerializedName("release_date")
    val releaseDate: String?,
    @SerializedName("vote_average")
    val voteAverage: Double,
    @SerializedName("genre_ids")
    val genreIds: List<Int>? = null
)
