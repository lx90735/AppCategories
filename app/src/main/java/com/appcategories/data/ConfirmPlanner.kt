package com.appcategories.data

/**
 * 功能 1 的“人工确认”核心（纯函数，便于单测）。
 *
 * 确认页给每个应用默认勾选建议分类；用户可取消某个应用（不归入此类）或改到其他分类；
 * 点击“应用”后，只把“用户最终勾选”的写成人工确认（ManualAssignmentStore 的最权威来源）。
 * 同时把未勾选的应用从自动结果中移除，避免下次仍显示旧分类。
 */
object ConfirmPlanner {

    data class Plan(
        val confirmed: Map<String, AppCategory>,
        val removedAuto: List<String>,
    )

    /**
     * @param apps         本次确认页里展示的全部应用
     * @param choices      当前每个包名在确认页上的勾选状态：包名 -> 最终分类（null=不归类）
     * @param defaults     每个包的规则建议分类（用于判断“用户改过没”）
     */
    fun plan(
        apps: List<InstalledApp>,
        choices: Map<String, AppCategory?>,
        defaults: Map<String, AppCategory>,
    ): Plan {
        val confirmed = LinkedHashMap<String, AppCategory>()
        val removed = ArrayList<String>()
        for (app in apps) {
            val chosen = choices[app.packageName]
            if (chosen != null) {
                confirmed[app.packageName] = chosen
            } else {
                removed += app.packageName
            }
            @Suppress("UNUSED_VARIABLE") val ignored = defaults[app.packageName]
        }
        return Plan(confirmed, removed)
    }
}
