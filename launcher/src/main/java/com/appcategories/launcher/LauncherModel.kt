package com.appcategories.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * 轻量图标/应用 GUI 模型（纯数据，无 Compose 依赖，便于单测与复用）。
 */
data class AppItem(
    val packageName: String,
    val label: String,
    val categoryName: String,
    val categoryKey: String,
    val isUserApp: Boolean = true,
)

data class FolderItem(
    val key: String,
    val label: String,
    val colorHex: Long,
    val apps: List<AppItem>,
)

/**
 * 把首页数据按「分类 -> 文件夹」组装。
 * 纯函数：输入已排好序的应用列表，输出保持传入顺序的分组（空分组不输出）。
 */
object LauncherModel {

    fun folders(
        apps: List<AppItem>,
        categoryOrder: List<String>,
    ): List<FolderItem> {
        val byKey = LinkedHashMap<String, MutableList<AppItem>>()
        for (a in apps) {
            byKey.getOrPut(a.categoryKey) { ArrayList() }.add(a)
        }
        val order = ArrayList<String>()
        order += categoryOrder
        for (k in byKey.keys) if (k !in order) order += k
        val out = ArrayList<FolderItem>()
        for (key in order) {
            val list = byKey[key] ?: continue
            if (list.isEmpty()) continue
            val first = list[0]
            out += FolderItem(
                key = key,
                label = first.categoryName,
                colorHex = colorOf(key),
                apps = list,
            )
        }
        return out
    }

    fun categoryIdOf(code: String): Int = code.hashCode()

    private fun colorOf(key: String): Long = when (key) {
        "SHOPPING" -> 0xFFF97316
        "SOCIAL" -> 0xFF10B981
        "PHOTO" -> 0xFF6366F1
        "VIDEO" -> 0xFFEF4444
        "MUSIC" -> 0xFFFB7185
        "NEWS" -> 0xFF0EA5E9
        "READING" -> 0xFFF59E0B
        "FINANCE" -> 0xFF16A34A
        "TRAVEL" -> 0xFF3B82F6
        "TOOLS" -> 0xFF14B8A6
        "EDUCATION" -> 0xFF0D9488
        "HEALTH" -> 0xFF22C55E
        "GAME" -> 0xFF8B5CF6
        "OFFICE" -> 0xFF64748B
        "LIFE" -> 0xFFEC4899
        "UNSORTED" -> 0xFFF59E0B
        else -> 0xFF94A3B8
    }
}
