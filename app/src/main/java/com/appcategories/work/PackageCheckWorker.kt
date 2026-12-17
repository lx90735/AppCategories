package com.appcategories.work

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.appcategories.data.SeenPackageStore

/**
 * 定时巡检：进程被杀 / 广播收不到时兜底发现新安装的应用。
 * 逻辑统一在 [AutoClassifyEngine.reconcileAll] 中完成，首次运行会把存量可识别应用一并归类。
 */
class PackageCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : Worker(appContext, params) {

    override fun doWork(): Result = try {
        val context = applicationContext
        AutoClassifyEngine.reconcileAll(context)

        // 同步“已见”基线，清理已卸载的包
        val seen = SeenPackageStore(context)
        val packages = context.packageManager.getInstalledPackages(0).mapNotNull { it.packageName }
        seen.addAll(packages)
        val stale = seen.all() - packages.toSet()
        for (p in stale) seen.remove(p)
        Result.success()
    } catch (t: Throwable) {
        Result.retry()
    }
}
