// data/mappers/CreditsMappers.kt
package com.example.movieappcompose2.data.mappers

import com.example.movieappcompose2.data.Util
import com.example.movieappcompose2.data.remote.dto.CastDto
import com.example.movieappcompose2.domain.model.CastMember

fun CastDto.toDomain(): CastMember = CastMember(
    id = id,
    name = name,
    character = character,
    profileUrl = profilePath?.let { Util.TMDB_IMG_BASE_URL + it }
)
