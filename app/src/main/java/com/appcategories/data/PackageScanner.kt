package com.appcategories.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.util.Log
import java.io.ByteArrayOutputStream

/**
 * 扫描本机已安装应用。只读取信息，不修改桌面布局、不卸载任何应用。
 *
 * 说明：
 * - Android 11+ 需要 QUERY_ALL_PACKAGES 才能看到本应用之外的包（Manifest 中已声明）。
 * - 图标会按 96px 缩成 PNG 字节（约几 KB），用于列表快速显示，并随快照缓存到磁盘。
 */
class PackageScanner(private val context: Context) {

    fun scan(): Snapshot {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val manual = ManualAssignmentStore(context).getAll()
        val apps = mutableListOf<InstalledApp>()

        val packages: List<android.content.pm.PackageInfo> = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "getInstalledPackages failed", t)
            emptyList()
        }

        for (pi in packages) {
            val pkg = pi.packageName
            if (pkg == selfPkg) continue // 不把本应用自己算进去
            val ai = pi.applicationInfo ?: continue
            // 只收录“有启动入口”的应用（系统组件如 com.android.providers.* 没有启动入口，自然被排除）
            val launchIntent = pm.getLaunchIntentForPackage(pkg) ?: continue
            val label = try { pm.getApplicationLabel(ai).toString() } catch (t: Throwable) { pkg }
            apps += InstalledApp(
                packageName = pkg,
                label = label,
                versionName = pi.versionName,
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pi.longVersionCode
                } else {
                    @Suppress("DEPRECATION") pi.versionCode.toLong()
                },
                firstInstallTime = pi.firstInstallTime,
                isUserApp = (ai.flags and ApplicationInfo.FLAG_SYSTEM) == 0,
                iconBytes = loadIcon(pm, pkg),
            )
            @Suppress("UNUSED_VARIABLE") val unused = launchIntent
        }

        apps.sortWith(compareBy<InstalledApp>({ it.label.lowercase() }, { it.packageName }))
        return Snapshot(apps, manual, System.currentTimeMillis())
    }

    data class Snapshot(
        val apps: List<InstalledApp>,
        val manualAssignments: Map<String, AppCategory>,
        val createdAt: Long,
    )

    private fun loadIcon(pm: PackageManager, pkg: String): ByteArray? = try {
        val drawable = pm.getApplicationIcon(pkg)
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 90, out)
        bmp.recycle()
        out.toByteArray()
    } catch (t: Throwable) {
        null
    }

    companion object {
        private const val TAG = "PackageScanner"
    }
}
