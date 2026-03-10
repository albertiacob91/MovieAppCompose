// RefreshPopularsWorker.kt
package com.example.movieappcompose2.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.movieappcompose2.domain.repository.MovieRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RefreshPopularsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    // inyecta lo que necesites:
    private val repo: MovieRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        Log.d("RefreshPopularsWorker", "🔥 Worker ejecutado!")
        return try {
            val n = inputData.getInt(KEY_N, 60)
            // tu lógica de refresco (ejemplo)
            repo.refreshFirstN(query = null, n = n)
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }

    companion object {
        const val UNIQUE_NAME = "refresh_populars"
        const val KEY_N = "n"
    }
}
