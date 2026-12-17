package com.appcategories.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** 轻量的包查询封装，只读 app 信息，避免 worker 依赖完整的 Scanner。 */
object AppInfoQuery {

    fun labelOf(context: Context, packageName: String): String? = try {
        val pm = context.packageManager
        val ai = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getApplicationInfo(packageName, 0)
        }
        pm.getApplicationLabel(ai).toString()
    } catch (t: Throwable) {
        null
    }

    fun versionNameOf(context: Context, packageName: String): String? = try {
        val pm = context.packageManager
        val pi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, 0)
        }
        pi.versionName
    } catch (t: Throwable) {
        null
    }

    fun firstInstallTimeOf(context: Context, packageName: String): Long = try {
        val pm = context.packageManager
        val pi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, 0)
        }
        pi.firstInstallTime
    } catch (t: Throwable) {
        0L
    }

    fun hasLauncherIntent(context: Context, packageName: String): Boolean =
        try { context.packageManager.getLaunchIntentForPackage(packageName) != null } catch (t: Throwable) { false }
}
