package com.appcategories.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable

/**
 * 桌面数据桥：读取已安装的可启动应用，并按「人工分类覆盖 -> 规则推断」决定分类。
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

    /**
     * @param manual 人工分类覆盖：包名 -> 分类 key（优先级高于规则）
     * @param hidden 隐藏的应用包名集合（不出现在桌面）
     */
    fun loadApps(
        context: Context,
        manual: Map<String, String> = emptyMap(),
        hidden: Set<String> = emptySet(),
    ): List<Row> {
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
            if (p in hidden) continue
            val launch = pm.getLaunchIntentForPackage(p) ?: continue
            val appInfo = launch.resolveActivityInfo(pm, 0)?.applicationInfo ?: continue
            if (appInfo.packageName != p) continue
            val label = runCatching { appInfo.loadLabel(pm).toString() }.getOrDefault(p)
            val manualKey = manual[p]
            val category: Pair<String, String> = if (manualKey != null) {
                manualKey to CategoryRules.nameOf(manualKey)
            } else {
                CategoryRules.match(p, label)
            }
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
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bmp
        }.getOrNull()
    }
}
