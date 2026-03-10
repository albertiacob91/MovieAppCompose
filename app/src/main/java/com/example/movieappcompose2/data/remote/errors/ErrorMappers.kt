package com.example.movieappcompose2.data.remote.errors

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.EOFException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

private fun parseApiErrorBody(body: ResponseBody?): ApiErrorBody? = try {
    body?.charStream()?.use { reader ->
        Gson().fromJson(reader, ApiErrorBody::class.java)
    }
} catch (_: Exception) {
    null
}
fun Throwable.toNetError(): NetError = when (this) {
    is HttpException -> {
        val code = code()
        val body = parseApiErrorBody(response()?.errorBody())
        NetError.Http(code, message(), body)
    }
    is UnknownHostException -> NetError.NetworkUnavailable
    is SocketTimeoutException -> NetError.Timeout
    is SSLHandshakeException, is SSLPeerUnverifiedException -> NetError.SSL
    is JsonSyntaxException, is EOFException -> NetError.Serialization
    is IOException -> NetError.NetworkUnavailable
    else -> NetError.Unknown(message)
}
