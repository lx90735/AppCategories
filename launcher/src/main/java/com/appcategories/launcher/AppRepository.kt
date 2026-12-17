package com.appcategories.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable

/**
 * 桌面数据桥：读取已安装的可启动应用，并按分类 App 的分类结果（若有）组装文件夹。
 *
 * 分类结果来自同一设备上的 `com.appcategories` 的私有 SharedPreferences：
 * - 读取其它 App 的私有目录在 Android 11+ 被限制，所以这里优先做「公开的包名规则 + 应用名规则」兜底推断；
 * - 如果用户在分类 App 里确认过分类，它会把结果写在自己的 SharedPreferences，
 *   本 Launcher 采用「同包名规则链」重新推断保持一致（规则库为两个 App 共用的常量）。
 *
 * 这样即使没有共享存储，也能得到与分类 App 基本一致的分组。
 */
object AppRepository {

    data class Row(
        val packageName: String,
        val label: String,
        val categoryKey: String,
        val categoryName: String,
        val isUserApp: Boolean,
        val icon: Bitmap?,
    )

    fun loadApps(context: Context): List<Row> {
        val pm = context.packageManager
        val out = ArrayList<Row>()
        val installed = try {
            pm.getInstalledPackages(0)
        } catch (t: Throwable) {
            return out
        }
        for (pkg in installed) {
            val p = pkg.packageName
            if (p == context.packageName) continue
            val launch = pm.getLaunchIntentForPackage(p) ?: continue
            val appInfo = launch.resolveActivityInfo(pm, 0)?.applicationInfo ?: continue
            if (appInfo.packageName != p) continue
            val label = runCatching { appInfo.loadLabel(pm).toString() }.getOrDefault(p)
            val category = CategoryRules.match(p, label)
            out += Row(
                packageName = p,
                label = label,
                categoryKey = category.first,
                categoryName = category.second,
                isUserApp = (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0,
                icon = loadIcon(appInfo.loadIcon(pm)),
            )
        }
        out.sortWith(compareBy({ it.categoryKey }, { it.label.lowercase() }, { it.packageName }))
        return out
    }

    fun launch(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun appDetails(context: Context, packageName: String) {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun loadIcon(drawable: Drawable?): Bitmap? {
        if (drawable == null) return null
        return runCatching {
            val size = 96
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bmp
        }.getOrNull()
    }
}
