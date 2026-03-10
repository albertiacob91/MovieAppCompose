// data/mappers/searchQueryMappers.kt
package com.example.movieappcompose2.data.mappers

import com.example.movieappcompose2.data.local.entity.SearchQueryEntity
import com.example.movieappcompose2.domain.model.SearchQuery

fun SearchQueryEntity.toDomain(): SearchQuery =
    SearchQuery(
        text = query,
        lastUsedTs = lastUsedTs
    )
