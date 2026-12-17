package com.appcategories.work

import android.content.Context
import android.util.Log
import com.appcategories.data.AppInfoQuery
import com.appcategories.data.AppSettings
import com.appcategories.data.AutoAssigner
import com.appcategories.data.AutoAssignmentStore
import com.appcategories.data.ManualAssignmentStore

/** Android 组件入口：运行时广播、WorkManager 轮询、启动对账共用。 */
object AutoClassifyEngine {

    private const val TAG = "AutoClassifyEngine"

    /** 处理单个包。null 表示无需或无法归类；changed=true 表示本次真实写入了归类结果。 */
    fun handleNewPackage(context: Context, packageName: String): AutoAssigner.Outcome? {
        if (packageName == context.packageName) return null
        val settings = AppSettings(context)
        if (!settings.setupCompleted || !settings.autoClassifyEnabled) return null
        if (!AppInfoQuery.hasLauncherIntent(context, packageName)) return null
        val label = AppInfoQuery.labelOf(context, packageName) ?: return null

        val manual = ManualAssignmentStore(context).getAll()
        val autoStore = AutoAssignmentStore(context)
        val auto = autoStore.getAll().toMutableMap()

        val outcome = AutoAssigner.assign(packageName, label, manual, auto) ?: return null
        if (outcome.changed) {
            autoStore.put(packageName, outcome.category)
            autoStore.markAutoEvent(System.currentTimeMillis())
            if (settings.notifyOnAutoClassify) {
                if (outcome.ruleHit) {
                    AutoClassifyNotifier.notifyAutoClassified(
                        context,
                        label = label,
                        categoryName = outcome.category.displayName,
                        packageName = packageName,
                    )
                } else {
                    AutoClassifyNotifier.notifyNeedsConfirmation(context, label = label, packageName = packageName)
                }
            }
        }
        return outcome
    }

    /**
     * 对账：为“尚未归类但命中规则”的包补归类。
     * 覆盖场景：设置完成前的存量应用、后台被杀期间新装的应用、规则升级后新识别的应用。
     */
    fun reconcileAll(context: Context): Int {
        val settings = AppSettings(context)
        if (!settings.autoClassifyEnabled) return 0
        val manual = ManualAssignmentStore(context).getAll()
        val autoStore = AutoAssignmentStore(context)
        val auto = autoStore.getAll().toMutableMap()
        var count = 0
        val packages = try {
            context.packageManager.getInstalledPackages(0).mapNotNull { it.packageName }
        } catch (t: Throwable) {
            Log.w(TAG, "getInstalledPackages failed", t)
            return 0
        }
        for (pkg in packages) {
            if (pkg == context.packageName) continue
            if (manual.containsKey(pkg) || auto.containsKey(pkg)) continue
            if (!AppInfoQuery.hasLauncherIntent(context, pkg)) continue
            val label = AppInfoQuery.labelOf(context, pkg) ?: continue
            val outcome = AutoAssigner.assign(pkg, label, manual, auto) ?: continue
            if (outcome.changed) {
                autoStore.put(outcome.packageName, outcome.category)
                count++
            }
        }
        if (count > 0) autoStore.markAutoEvent(System.currentTimeMillis())
        return count
    }
}
