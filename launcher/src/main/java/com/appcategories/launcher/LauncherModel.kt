package com.appcategories.launcher

import android.graphics.Bitmap

/** 轻量应用数据模型（纯数据，无 Compose 依赖，便于单测与复用）。 */
data class AppItem(
    val packageName: String,
    val label: String,
    val categoryName: String,
    val categoryKey: String,
    val isUserApp: Boolean = true,
)

/** 分类文件夹：key/label/颜色 + 该分类下的应用列表。 */
data class FolderItem(
    val key: String,
    val label: String,
    val colorHex: Long,
    val apps: List<AppItem>,
)

object LauncherModel {

    /**
     * 把应用按分类组装成文件夹。
     * @param categoryOrder 分类展示顺序（可被自定义顺序覆盖）
     */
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
            out += FolderItem(
                key = key,
                label = list[0].categoryName,
                colorHex = colorOf(key),
                apps = list,
            )
        }
        return out
    }

    /** 分类 key -> 颜色（ARGB）。Smart Launcher 6 类用主色，旧 16 类保留兼容。 */
    fun colorOf(key: String): Long = when (key) {
        "COMMUNICATION" -> 0xFF10B981
        "NETWORK" -> 0xFF3B82F6
        "GAME" -> 0xFF8B5CF6
        "MEDIA" -> 0xFFEF4444
        "TOOLS" -> 0xFFF59E0B
        "SYSTEM" -> 0xFF64748B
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
