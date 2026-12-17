package com.appcategories.data

import java.util.concurrent.ConcurrentHashMap

/**
 * 用户确认记录沉淀下来的“经验关键词”：用户手动把某个不认识的应用归到某类后，
 * 记住该应用命中的关键词（包名片段/应用名关键词），后续新装应用若命中则沿用该分类。
 *
 * 纯内存提示层，不持久化；命中优先级低于规则库，高于“其他”。
 */
object CategoryRuleGraph {

    private val keywordToCategory = ConcurrentHashMap<String, AppCategory>()

    fun record(packageName: String, label: String, category: AppCategory) {
        val kws = RuleBook.matchedKeywords(packageName) + RuleBook.matchedLabelKeywords(label)
        for (kw in kws) {
            if (kw.length >= 2) keywordToCategory[kw] = category
        }
    }

    fun infer(packageName: String, label: String): AppCategory? {
        for ((kw, cat) in keywordToCategory) {
            if (packageName.contains(kw, ignoreCase = true) || label.contains(kw, ignoreCase = true)) return cat
        }
        return null
    }

    fun clear() = keywordToCategory.clear()
}
