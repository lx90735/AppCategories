package com.appcategories.data

/** 分类依据：便于在界面和日志中解释“为什么分到这个类别”。 */
enum class Reason {
    /** 用户手动设置（优先级最高） */
    MANUAL,
    /** 包名规则命中 */
    PACKAGE_RULE,
    /** 应用名关键词命中 */
    LABEL_RULE,
    /** 未命中任何规则，先进入「新应用·待确认」，等用户处理 */
    DEFAULT,
}

data class ClassifyResult(val category: AppCategory, val reason: Reason)

/**
 * 分类核心（优先级从高到低）：
 * 1. 手动确认（manual）
 * 2. 包名规则
 * 3. 应用名规则
 * 4. 兜底：UNSORTED（新应用·待确认）——绝不悄悄塞进「其他」
 */
object AppClassifier {

    fun classify(app: InstalledApp, manualAssignments: Map<String, AppCategory>): ClassifyResult {
        manualAssignments[app.packageName]?.let { return ClassifyResult(it, Reason.MANUAL) }
        RuleBook.matchPackage(app.packageName)?.let { return ClassifyResult(it, Reason.PACKAGE_RULE) }
        RuleBook.matchLabel(app.label)?.let { return ClassifyResult(it, Reason.LABEL_RULE) }
        CategoryRuleGraph.infer(app.packageName, app.label)?.let { return ClassifyResult(it, Reason.PACKAGE_RULE) }
        return ClassifyResult(AppCategory.UNSORTED, Reason.DEFAULT)
    }
}
