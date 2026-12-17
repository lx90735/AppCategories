package com.appcategories.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * 人工确认后的分类结果（包名 -> 分类）。
 *
 * 这是“用户意图”的唯一可信来源：
 * - 功能 1（首次分类）：确认页里每个应用的勾选/取消，最终写到这里
 * - 功能 2（自动归类）：新安装应用先查这里（同包名曾经手动分过类），再查规则库
 * 数据只存在本机 App 私有目录（SharedPreferences），不联网、不上传。
 */
class ManualAssignmentStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAll(): Map<String, AppCategory> {
        val out = LinkedHashMap<String, AppCategory>()
        for (entry in prefs.all) {
            val name = entry.value as? String ?: continue
            val cat = runCatching { AppCategory.valueOf(name) }.getOrNull() ?: continue
            out[entry.key] = cat
        }
        return out
    }

    fun get(packageName: String): AppCategory? {
        val name = prefs.getString(packageName, null) ?: return null
        return runCatching { AppCategory.valueOf(name) }.getOrNull()
    }

    fun put(packageName: String, category: AppCategory) {
        prefs.edit().putString(packageName, category.name).apply()
    }

    fun remove(packageName: String) {
        prefs.edit().remove(packageName).apply()
    }

    /** 批量写入（确认页“应用”按钮），一次 commit 减少写放大。 */
    fun putAll(map: Map<String, AppCategory>) {
        if (map.isEmpty()) return
        val editor = prefs.edit()
        for ((pkg, cat) in map) editor.putString(pkg, cat.name)
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "manual_assignments"
        private const val TAG = "ManualAssignStore"

        /** 供迁移/调试使用：清空全部人工确认。 */
        fun clear(context: Context) {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().clear().apply()
            Log.i(TAG, "manual assignments cleared")
        }
    }
}
