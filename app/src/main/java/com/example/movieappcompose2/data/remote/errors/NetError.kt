package com.example.movieappcompose2.data.remote.errors

sealed class NetError {
    object NetworkUnavailable : NetError()
    object Timeout : NetError()
    object SSL : NetError()
    object Serialization : NetError()
    data class Http(
        val code: Int,
        val message: String?,
        val body: ApiErrorBody?
    ) : NetError()

    data class Unknown(val causeMessage: String?) : NetError()
}

fun NetError.userMessage(): String = when (this) {

    NetError.NetworkUnavailable ->
        "Sin conexión. Revisa tu red e inténtalo de nuevo."

    NetError.Timeout ->
        "La solicitud tardó demasiado. Inténtalo de nuevo."

    NetError.SSL ->
        "No se pudo establecer una conexión segura (SSL)."

    NetError.Serialization ->
        "Error al interpretar la respuesta del servidor."

    is NetError.Http -> when (code) {
        400 -> "Petición incorrecta (400)."
        401 -> "No autorizado (401). Revisa tu API key."
        403 -> "Acceso prohibido (403)."
        404 -> body?.status_message ?: "Recurso no encontrado (404)."
        405 -> "Método no permitido (405)."
        408 -> "Tiempo de espera agotado (408)."
        422 -> "Datos inválidos (422)."
        429 -> "Demasiadas peticiones (429). Inténtalo más tarde."
        in 500..599 -> "Servidor no disponible ($code)."
        else -> body?.status_message ?: (message ?: "Error HTTP ($code).")
    }

    is NetError.Unknown ->
        causeMessage ?: "Error desconocido."
}
