package com.example.movieappcompose2.domain.model

data class SearchQuery(
    val text: String,
    val lastUsedTs: Long
)
