package com.appcategories.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 自动归类结果（包名 -> 分类）。
 * 与 ManualAssignmentStore 的区别：
 * - ManualAssignmentStore = 用户亲手确认的结果（最高优先级，不被自动覆盖）
 * - AutoAssignmentStore   = 新安装应用自动写入的结果（可被用户再次修改）
 * - 两者共同决定应用在首页显示的最终分类
 */
class AutoAssignmentStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val meta: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_META, Context.MODE_PRIVATE)

    fun getAll(): Map<String, AppCategory> {
        val out = LinkedHashMap<String, AppCategory>()
        for ((k, v) in prefs.all) {
            val name = v as? String ?: continue
            val cat = runCatching { AppCategory.valueOf(name) }.getOrNull() ?: continue
            out[k] = cat
        }
        return out
    }

    fun get(packageName: String): AppCategory? =
        prefs.getString(packageName, null)?.let { runCatching { AppCategory.valueOf(it) }.getOrNull() }

    fun put(packageName: String, category: AppCategory) {
        prefs.edit().putString(packageName, category.name).apply()
    }

    fun remove(packageName: String) {
        if (prefs.contains(packageName)) prefs.edit().remove(packageName).apply()
    }

    /** 记录某次自动归类发生的时间（用于设置页展示“最近一次自动归类”）。 */
    fun markAutoEvent(timeMillis: Long) {
        meta.edit().putLong(KEY_LAST_EVENT, timeMillis).apply()
    }

    fun lastEventTime(): Long = meta.getLong(KEY_LAST_EVENT, 0L)

    companion object {
        private const val PREFS_NAME = "auto_assignments"
        private const val PREFS_META = "auto_assignment_meta"
        private const val KEY_LAST_EVENT = "last_event_time"

        fun clear(context: Context) {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
            context.applicationContext.getSharedPreferences(PREFS_META, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }
}
