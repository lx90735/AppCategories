package com.appcategories.data

/**
 * 自动归类结果计算（不依赖 Android 组件，便于单元测试）。
 *
 * 判定链（回答“新装 App 是并入已有分类，还是单独开一个分类”）：
 * 1. 用户手动确认过的包（manual）优先级最高，自动归类永不覆盖
 * 2. 规则库命中（包名 -> 应用名）→ 归入该「已有分类」
 * 3. 都未命中 → 返回 null：由引擎把该包记入 UNSORTED（新应用·待确认）这个“单独分类”
 * 4. 自动结果与已有自动结果一致时返回 changed=false，不重复通知
 */
object AutoAssigner {

    data class Outcome(
        val packageName: String,
        val category: AppCategory,
        val changed: Boolean,
        /** 是否命中规则（true=并入已有分类，false=进入待确认分类） */
        val ruleHit: Boolean,
    )

    /** 规则命中返回分类；未命中返回 null（由调用方按“待确认”处理）。 */
    fun resolve(packageName: String, label: String, manual: Map<String, AppCategory>): AppCategory? {
        manual[packageName]?.let { return it }
        RuleBook.matchPackage(packageName)?.let { return it }
        RuleBook.matchLabel(label)?.let { return it }
        return null
    }

    /**
     * @param allowUnsorted true 时，未命中规则的包也会返回 UNSORTED 的 Outcome（用于“先放进待确认”），
     *                      false 时未命中返回 null（用于确认页里“不归类”的场景）
     */
    fun assign(
        packageName: String,
        label: String,
        manual: Map<String, AppCategory>,
        auto: MutableMap<String, AppCategory>,
        allowUnsorted: Boolean = true,
    ): Outcome? {
        if (manual.containsKey(packageName)) return null
        val hit = resolve(packageName, label, manual)
        val category = hit ?: if (allowUnsorted) AppCategory.UNSORTED else return null
        val changed = auto[packageName] != category
        auto[packageName] = category
        return Outcome(packageName, category, changed, ruleHit = hit != null)
    }

    /** 该分类是否属于「已有内容分类」（即排除待确认/其他这两个兜底桶）。 */
    fun isContentCategory(category: AppCategory): Boolean =
        category != AppCategory.UNSORTED && category != AppCategory.OTHER
}
