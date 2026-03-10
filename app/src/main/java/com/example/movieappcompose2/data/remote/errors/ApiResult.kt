package com.example.movieappcompose2.data.remote.errors

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val error: NetError) : ApiResult<Nothing>()
}
