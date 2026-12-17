package com.appcategories

import android.app.Application
import android.util.Log
import com.appcategories.data.AppSettings
import com.appcategories.data.PackageMonitor
import com.appcategories.work.AutoClassifyEngine
import com.appcategories.work.AutoClassifyNotifier
import com.appcategories.work.PackageCheckScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppCategoriesApp : Application() {

    /** 应用级后台作用域（轻量 IO 任务）。 */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AutoClassifyNotifier.ensureChannel(this)

        // 1) 动态注册安装/卸载监听（进程存活期间实时）
        PackageMonitor.register(this)

        // 2) 定时巡检 + 自动归类开关
        if (AppSettings(this).autoClassifyEnabled) {
            PackageCheckScheduler.schedule(this)
        }

        // 3) 补齐：已完成首次设置后，对“尚未归类但命中规则”的应用（含后台期间新装的）补归类
        appScope.launch {
            try {
                if (AppSettings(this@AppCategoriesApp).setupCompleted) {
                    val n = AutoClassifyEngine.reconcileAll(this@AppCategoriesApp)
                    if (n > 0) Log.i(TAG, "reconciled $n pending packages")
                }
            } catch (t: Throwable) {
                Log.w(TAG, "reconcile failed", t)
            }
        }
    }

    companion object {
        private const val TAG = "AppCategoriesApp"
    }
}
