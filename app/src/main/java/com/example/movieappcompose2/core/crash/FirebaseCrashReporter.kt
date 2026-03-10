package com.example.movieappcompose2.core.crash

import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.crashlytics.setCustomKeys
import com.google.firebase.ktx.Firebase

class FirebaseCrashReporter : CrashReporter {

    override fun setUserId(id: String?) {
        if (id.isNullOrBlank()) Firebase.crashlytics.setUserId("guest")
        else Firebase.crashlytics.setUserId(id)
    }

    override fun setEnabled(enabled: Boolean) {
        Firebase.crashlytics.setCrashlyticsCollectionEnabled(enabled)
    }

    override fun log(message: String) {
        Firebase.crashlytics.log(message)
    }

    override fun putKeys(vararg pairs: Pair<String, Any?>) {
        Firebase.crashlytics.setCustomKeys {
            pairs.forEach { (k, v) ->
                when (v) {
                    null -> key(k, "null")
                    is Boolean -> key(k, v)
                    is Int -> key(k, v)
                    is Long -> key(k, v)
                    is Float -> key(k, v)
                    is Double -> key(k, v)
                    else -> key(k, v.toString())
                }
            }
        }
    }

    override fun recordException(throwable: Throwable, extraKeys: Map<String, Any?>) {
        if (extraKeys.isNotEmpty()) {
            putKeys(*extraKeys.entries.map { it.key to it.value }.toTypedArray())
        }
        Firebase.crashlytics.recordException(throwable)
    }
}
