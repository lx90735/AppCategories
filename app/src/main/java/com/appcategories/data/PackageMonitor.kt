package com.appcategories.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.ContextCompat
import com.appcategories.work.AutoClassifyEngine
import java.util.concurrent.Executors

/**
 * 安装/卸载实时监听（进程存活期间）。
 *
 * 兼容性（Android 8.0+ 隐式广播限制，官方文档：后台执行限制/广播限制）：
 * PACKAGE_ADDED 属于隐式广播，清单静态注册在 Android 8+ 收不到，因此这里使用
 * Context.registerReceiver 动态注册。进程被杀后由 WorkManager 定时巡检 + 启动对账兜底。
 *
 * 能力边界：广播只让本应用知道“装了新应用”，本应用无法、也不会修改桌面图标位置。
 */
object PackageMonitor {

    private const val TAG = "PackageMonitor"
    private val executor = Executors.newSingleThreadExecutor()

    private var appReceiver: BroadcastReceiver? = null

    /** 在 Application.onCreate 中调用一次即可（进程生命周期内有效）。 */
    fun register(app: Context) {
        if (appReceiver != null) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
            addDataScheme("package")
        }
        val r = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val pkg = intent.data?.schemeSpecificPart ?: return
                when (intent.action) {
                    Intent.ACTION_PACKAGE_ADDED -> {
                        val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                        if (!replacing) onPackageInstalled(app, pkg)
                    }
                    Intent.ACTION_PACKAGE_FULLY_REMOVED -> onPackageRemoved(app, pkg)
                }
            }
        }
        try {
            ContextCompat.registerReceiver(app, r, filter, ContextCompat.RECEIVER_EXPORTED)
            appReceiver = r
        } catch (t: Throwable) {
            Log.w(TAG, "registerReceiver failed", t)
        }
    }

    private fun onPackageInstalled(app: Context, packageName: String) {
        if (packageName == app.packageName) return
        val seen = SeenPackageStore(app)
        if (seen.contains(packageName)) return
        seen.add(packageName)
        executor.execute {
            try {
                // 包刚安装完，PackageManager 信息可能短暂未就绪，稍等再读
                Thread.sleep(300)
                AutoClassifyEngine.handleNewPackage(app, packageName)
            } catch (t: Throwable) {
                Log.w(TAG, "auto classify failed for $packageName", t)
            }
        }
    }

    private fun onPackageRemoved(app: Context, packageName: String) {
        // 只清理自动结果；人工确认保留，重装同包名时沿用用户的选择
        AutoAssignmentStore(app).remove(packageName)
        SeenPackageStore(app).remove(packageName)
    }
}
