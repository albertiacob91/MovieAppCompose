// data/remote/dto/MovieDetailsDto.kt
package com.example.movieappcompose2.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MovieDetailsDto(
    val id: Long,
    val title: String,
    @SerializedName("poster_path")
    val posterPath: String?,
    val overview: String?,
    @SerializedName("release_date")
    val releaseDate: String?,
    @SerializedName("vote_average")
    val voteAverage: Double,
    @SerializedName("runtime")
    val runtime: Int?
)
