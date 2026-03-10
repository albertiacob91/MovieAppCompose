// data/mappers/EntityToDomainMappers.kt
package com.example.movieappcompose2.data.mappers

import com.example.movieappcompose2.data.Util
import com.example.movieappcompose2.data.local.entity.MovieEntity
import com.example.movieappcompose2.domain.model.Movie

fun MovieEntity.toDomain(): Movie = Movie(
    id = id,
    title = title,
    posterUrl = posterPath?.let { Util.TMDB_IMG_BASE_URL + it },
    overview = overview.orEmpty(),
    releaseDate = releaseDate.orEmpty(),  // Movie exige un valor no nulo
    isFavorite = isFavorite,
    lastOpened = lastOpened,
    voteAverage = voteAverage,
    runtimeMinutes = runtimeMinutes,
    genres = genresCsv
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?: emptyList()
)
