package com.appcategories.data

/**
 * 自动归类结果计算（不依赖 Android 组件，便于单元测试）。
 *
 * 规则：
 * 1. 用户手动确认过的包（manual）优先级最高，自动归类永不覆盖
 * 2. 先按包名规则，再按应用名规则；都未命中返回 null（不自动归类，等用户处理）
 * 3. 自动结果与已有自动结果一致时返回 changed=false，不重复通知
 */
object AutoAssigner {

    data class Outcome(
        val packageName: String,
        val category: AppCategory,
        val changed: Boolean,
    )

    fun resolve(packageName: String, label: String, manual: Map<String, AppCategory>): AppCategory? {
        manual[packageName]?.let { return it }
        RuleBook.matchPackage(packageName)?.let { return it }
        RuleBook.matchLabel(label)?.let { return it }
        return null
    }

    fun assign(
        packageName: String,
        label: String,
        manual: Map<String, AppCategory>,
        auto: MutableMap<String, AppCategory>,
    ): Outcome? {
        if (manual.containsKey(packageName)) return null
        val category = resolve(packageName, label, manual) ?: return null
        val changed = auto[packageName] != category
        auto[packageName] = category
        return Outcome(packageName, category, changed)
    }
}
