// data/mappers/NetworkToEntityMappers.kt
package com.example.movieappcompose2.data.mappers

import com.example.movieappcompose2.data.local.entity.MovieEntity
import com.example.movieappcompose2.data.remote.dto.MovieDto

fun MovieDto.toEntity(): MovieEntity = MovieEntity(
    id = id,
    title = title,
    posterPath = posterPath,
    overview = overview,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    genresCsv = GenreNamesEs
        .fromIds(genreIds)
        .takeIf { it.isNotEmpty() }
        ?.joinToString(",")
)
