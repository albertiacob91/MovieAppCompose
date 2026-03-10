// ui/util/MovieFormatters.kt
package com.example.movieappcompose2.ui.util

import com.example.movieappcompose2.domain.model.Movie

fun Movie.yearOrDash(): String =
    releaseDate.takeIf { it.length >= 4 }?.take(4) ?: "—"

fun Movie.genresLine(): String =
    if (genres.isEmpty()) "—" else genres.joinToString(" • ")

fun Movie.runtimeText(): String =
    runtimeMinutes?.let { "$it min" } ?: "— min"

