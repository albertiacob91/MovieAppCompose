package com.example.movieappcompose2.data.remote.errors

data class ApiErrorBody(
    val success: Boolean? = null,
    val status_code: Int? = null,
    val status_message: String? = null
)
