package com.example.movieappcompose2.ui.util

fun resetSearch(
    setSearchMode: (Boolean) -> Unit,
    setQuery: (String) -> Unit,
    setCommittedQuery: (String) -> Unit,
    clearFocus: () -> Unit
) {
    setSearchMode(false)
    setQuery("")
    setCommittedQuery("")
    clearFocus()
}
