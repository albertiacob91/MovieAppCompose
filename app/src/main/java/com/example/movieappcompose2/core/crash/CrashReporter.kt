package com.example.movieappcompose2.core.crash

interface CrashReporter {
    fun setUserId(id: String?)
    fun setEnabled(enabled: Boolean)
    fun log(message: String)

    /** Añade claves contextuales (se acumulan en la sesión). */
    fun putKeys(vararg pairs: Pair<String, Any?>)

    /** Registra una excepción (no tiene por qué crashear la app). */
    fun recordException(throwable: Throwable, extraKeys: Map<String, Any?> = emptyMap())
}
