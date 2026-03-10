package com.example.movieappcompose2

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.movieappcompose2.core.crash.CrashReporter
import com.example.movieappcompose2.workers.RefreshPopularsWorker
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import androidx.work.Configuration as WorkConfig

@HiltAndroidApp
class MovieApp : Application(), WorkConfig.Provider {

    @Inject lateinit var crash: CrashReporter
    @Inject lateinit var workerFactory: HiltWorkerFactory

    // ✅ En WorkManager 2.7+ se sobreescribe la PROPIEDAD, no el método.
    override val workManagerConfiguration: WorkConfig
        get() = WorkConfig.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        crash.setEnabled(true)

        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0)
        }

        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        val versionName = packageInfo.versionName

        crash.setUserId("guest")
        crash.putKeys(
            "buildType" to if (BuildConfig.DEBUG) "debug" else "release",
            "versionName" to versionName,
            "versionCode" to versionCode
        )

        Firebase.crashlytics.log("App started")

        // No llames a WorkManager.initialize() aquí.
        schedulePopularRefresh()
    }

    private fun schedulePopularRefresh() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .build()

        val periodic = PeriodicWorkRequestBuilder<RefreshPopularsWorker>(
            15, TimeUnit.MINUTES,
            5, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(RefreshPopularsWorker.KEY_N to 60))
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            RefreshPopularsWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodic
        )

        val oneShot = OneTimeWorkRequestBuilder<RefreshPopularsWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(RefreshPopularsWorker.KEY_N to 60))
            .build()

        WorkManager.getInstance(this).enqueueUniqueWork(
            "refresh_populars_bootstrap",
            ExistingWorkPolicy.KEEP,
            oneShot
        )
    }
}
