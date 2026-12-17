package com.appcategories.work

import android.content.Context
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** 定时巡检已安装应用（进程被杀、广播收不到时的兜底）。 */
object PackageCheckScheduler {

    const val UNIQUE_NAME = "package_check"
    private const val TAG = "PackageCheckScheduler"

    fun schedule(context: Context) {
        try {
            val request = PeriodicWorkRequestBuilder<PackageCheckWorker>(15, TimeUnit.MINUTES)
                .setInitialDelay(5, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        } catch (t: Throwable) {
            Log.w(TAG, "schedule failed", t)
        }
    }

    fun cancel(context: Context) {
        try {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_NAME)
        } catch (t: Throwable) {
            Log.w(TAG, "cancel failed", t)
        }
    }
}
