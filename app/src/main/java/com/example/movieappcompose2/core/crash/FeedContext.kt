package com.example.movieappcompose2.core.crash

import com.example.movieappcompose2.domain.repository.Direction

data class FeedContext(
    val query: String?,              // null o "" = populares
    val scope: String,               // "popular" | "search"
    val direction: Direction? = null,
    val page: Int? = null,
    val n: Int? = null,              // items a refrescar/recortar
    val firstPageInWindow: Int? = null,
    val lastPageInWindow: Int? = null,
    val nextPageDown: Int? = null
) {
    fun asKeys(): Map<String, Any?> = mapOf(
        "feed.query" to (query ?: ""),
        "feed.scope" to scope,
        "feed.direction" to direction?.name,
        "feed.page" to page,
        "feed.n" to n,
        "feed.firstPageInWindow" to firstPageInWindow,
        "feed.lastPageInWindow" to lastPageInWindow,
        "feed.nextPageDown" to nextPageDown
    )
}
