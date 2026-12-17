package com.appcategories.launcher

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Launcher 自己的持久化存储：人工分类覆盖、收藏（App 放 Dock）、隐藏。
 * 与主 App 互不共享（Android 11+ 私有目录隔离），Launcher 只读自己的数据。
 */
class LauncherStore(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 包名 -> 分类 key（人工覆盖，优先级高于规则推断）。 */
    fun manualCategories(): Map<String, String> = readMap(KEY_MANUAL)

    fun setManualCategory(packageName: String, categoryKey: String) {
        val m = readMap(KEY_MANUAL).toMutableMap()
        m[packageName] = categoryKey
        writeMap(KEY_MANUAL, m)
    }

    fun clearManualCategory(packageName: String) {
        val m = readMap(KEY_MANUAL).toMutableMap()
        if (m.remove(packageName) != null) writeMap(KEY_MANUAL, m)
    }

    /** Dock / 收藏应用（按用户选择顺序）。 */
    fun dockApps(): List<String> = readList(KEY_DOCK)

    fun setDockApps(packages: List<String>) {
        sp.edit().putString(KEY_DOCK, packages.joinToString(",")).apply()
    }

    fun addDockApp(packageName: String) {
        val list = dockApps().toMutableList()
        if (packageName !in list) {
            list.add(packageName)
            setDockApps(list.take(MAX_DOCK))
        }
    }

    fun removeDockApp(packageName: String) {
        val list = dockApps().toMutableList()
        if (list.remove(packageName)) setDockApps(list)
    }

    /** 手动隐藏的应用（不出现在桌面上）。 */
    fun hiddenApps(): Set<String> = readList(KEY_HIDDEN).toSet()

    fun hideApp(packageName: String) {
        val s = hiddenApps().toMutableSet()
        if (s.add(packageName)) sp.edit().putString(KEY_HIDDEN, s.joinToString(",")).apply()
    }

    fun unhideApp(packageName: String) {
        val s = hiddenApps().toMutableSet()
        if (s.remove(packageName)) sp.edit().putString(KEY_HIDDEN, s.joinToString(",")).apply()
    }

    /** 自定义的文件夹顺序（分类 key 列表）。空 = 用默认 ORDER。 */
    fun folderOrder(): List<String> = readList(KEY_FOLDER_ORDER)

    fun setFolderOrder(keys: List<String>) {
        sp.edit().putString(KEY_FOLDER_ORDER, keys.joinToString(",")).apply()
    }

    /** 单个应用的图标排序值（越小越靠前）。 */
    private fun readMap(key: String): Map<String, String> {
        val raw = sp.getString(key, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val map = LinkedHashMap<String, String>()
            val it = obj.keys()
            while (it.hasNext()) {
                val k = it.next()
                map[k] = obj.optString(k, "")
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun writeMap(key: String, map: Map<String, String>) {
        val obj = JSONObject()
        for ((k, v) in map) obj.put(k, v)
        sp.edit().putString(key, obj.toString()).apply()
    }

    private fun readList(key: String): List<String> =
        sp.getString(key, null)?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    companion object {
        private const val PREFS = "launcher_store"
        private const val KEY_MANUAL = "manual_categories"
        private const val KEY_DOCK = "dock_apps"
        private const val KEY_HIDDEN = "hidden_apps"
        private const val KEY_FOLDER_ORDER = "folder_order"
        const val MAX_DOCK = 5
    }
}
