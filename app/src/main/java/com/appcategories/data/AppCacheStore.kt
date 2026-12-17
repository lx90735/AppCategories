package com.appcategories.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * 已分类应用的本机缓存（JSON 文件，只存在 App 私有目录）。
 * 用于打开首页时立即展示上次扫描结果，后台再刷新。
 */
class AppCacheStore(private val context: Context) {

    private val file = File(context.applicationContext.filesDir, "scan_cache.json")

    fun save(snapshot: PackageScanner.Snapshot) {
        runCatching {
            val root = JSONObject()
            root.put("createdAt", snapshot.createdAt)
            val arr = JSONArray()
            for (a in snapshot.apps) {
                val o = JSONObject()
                o.put("p", a.packageName)
                o.put("l", a.label)
                a.versionName?.let { o.put("v", it) }
                o.put("vc", a.versionCode)
                o.put("t", a.firstInstallTime)
                o.put("u", a.isUserApp)
                o.put("ic", a.iconBytes?.let { android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP) } ?: "")
                arr.put(o)
            }
            root.put("apps", arr)
            file.writeText(root.toString())
        }.onFailure { Log.w(TAG, "save cache failed", it) }
    }

    fun load(): PackageScanner.Snapshot? = runCatching {
        if (!file.exists()) return null
        val root = JSONObject(file.readText())
        val arr = root.optJSONArray("apps") ?: return null
        val apps = ArrayList<InstalledApp>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val ic = o.optString("ic", "")
            apps += InstalledApp(
                packageName = o.getString("p"),
                label = o.optString("l", o.getString("p")),
                versionName = if (o.has("v")) o.optString("v") else null,
                versionCode = o.optLong("vc"),
                firstInstallTime = o.optLong("t"),
                isUserApp = o.optBoolean("u", true),
                iconBytes = if (ic.isEmpty()) null else android.util.Base64.decode(ic, android.util.Base64.NO_WRAP),
            )
        }
        PackageScanner.Snapshot(
            apps = apps,
            manualAssignments = ManualAssignmentStore(context).getAll(),
            createdAt = root.optLong("createdAt"),
        )
    }.onFailure { Log.w(TAG, "load cache failed", it) }.getOrNull()

    companion object {
        private const val TAG = "AppCacheStore"
    }
}
