package com.appcategories.data

/**
 * 把首页数据整理成“分类 -> 应用列表”（纯函数，无 Android 依赖，便于单测）。
 *
 * 排序：同一分类内先按“安装时间倒序”（新装的在前），再按应用名，保证顺序稳定。
 */
object AppOrganizer {

    data class Row(
        val app: InstalledApp,
        val category: AppCategory,
        val reason: Reason,
    )

    fun organize(
        apps: List<InstalledApp>,
        manual: Map<String, AppCategory>,
        auto: Map<String, AppCategory>,
    ): Map<AppCategory, List<Row>> {
        // 合并：手动确认优先，其次自动归类
        val combined = LinkedHashMap<String, AppCategory>(auto)
        combined.putAll(manual)

        val out = LinkedHashMap<AppCategory, MutableList<Row>>()
        for (app in apps) {
            val res = AppClassifier.classify(app, combined)
            // 严格按枚举顺序输出，便于界面稳定（UNSORTED 放在 OTHER 之前，其他分类靠前）
            out.getOrPut(res.category) { ArrayList() }.add(Row(app, res.category, res.reason))
        }
        for ((_, rows) in out) {
            rows.sortWith(
                compareByDescending<Row> { it.app.firstInstallTime }
                    .thenBy { it.app.label.lowercase() }
                    .thenBy { it.app.packageName }
            )
        }
        return out
    }
}
