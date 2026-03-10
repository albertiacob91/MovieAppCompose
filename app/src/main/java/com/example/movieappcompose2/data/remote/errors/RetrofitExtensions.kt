package com.example.movieappcompose2.data.remote.errors

suspend inline fun <T> apiCall(crossinline block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (t: Throwable) {
        ApiResult.Error(t.toNetError())
    }
