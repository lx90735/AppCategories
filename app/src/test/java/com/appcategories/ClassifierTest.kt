package com.appcategories

import com.appcategories.data.AppCategory
import com.appcategories.data.AppClassifier
import com.appcategories.data.AppOrganizer
import com.appcategories.data.AutoAssigner
import com.appcategories.data.ConfirmPlanner
import com.appcategories.data.InstalledApp
import com.appcategories.data.Reason
import com.appcategories.data.RuleBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassifierTest {

    @Test
    fun `unknown app lands in unsorted bucket`() {
        assertNull(RuleBook.match("com.example.qq.nonexistent.app", "不存在的聚合名"))
        assertNull(RuleBook.matchLabel(""))
        // 未命中任何规则 -> 进入「新应用·待确认」，而不是悄悄塞进“其他”
        val res = AppClassifier.classify(
            InstalledApp("com.example.qq.nonexistent.app", "不存在的聚合名"),
            emptyMap(),
        )
        assertEquals(AppCategory.UNSORTED, res.category)
        assertEquals(Reason.DEFAULT, res.reason)
    }

    @Test
    fun `manual choice of other is honoured`() {
        val app = InstalledApp("com.example.qq.nonexistent.app", "不存在的聚合名")
        val res = AppClassifier.classify(app, mapOf(app.packageName to AppCategory.OTHER))
        assertEquals(AppCategory.OTHER, res.category)
        assertEquals(Reason.MANUAL, res.reason)
    }

    @Test
    fun `package rules match flagship apps`() {
        assertEquals(AppCategory.SHOPPING, RuleBook.matchPackage("com.taobao.taobao"))
        assertEquals(AppCategory.SOCIAL, RuleBook.matchPackage("com.tencent.mm"))
        assertEquals(AppCategory.VIDEO, RuleBook.matchPackage("com.tencent.qqlive"))
        assertEquals(AppCategory.VIDEO, RuleBook.matchPackage("com.ss.android.ugc.aweme"))
        assertEquals(AppCategory.PHOTO, RuleBook.matchPackage("com.google.android.apps.camera"))
        assertEquals(AppCategory.FINANCE, RuleBook.matchPackage("com.eg.android.alipay.android.app"))
        assertEquals(AppCategory.TRAVEL, RuleBook.matchPackage("com.autonavi.minimap"))
        assertEquals(AppCategory.GAME, RuleBook.matchPackage("com.tencent.tmgp.sgame"))
        assertEquals(AppCategory.EDUCATION, RuleBook.matchPackage("com.youdao.dict"))
        assertEquals(AppCategory.READING, RuleBook.matchPackage("com.qidian.reader"))
    }

    @Test
    fun `label rules match chinese app names`() {
        assertEquals(AppCategory.SHOPPING, RuleBook.matchLabel("淘宝"))
        assertEquals(AppCategory.FINANCE, RuleBook.matchLabel("招商银行"))
        assertEquals(AppCategory.GAME, RuleBook.matchLabel("王者荣耀"))
        assertEquals(AppCategory.OFFICE, RuleBook.matchLabel("WPS Office"))
        assertEquals(AppCategory.TOOLS, RuleBook.matchLabel("计算器"))
    }

    @Test
    fun `package rule takes precedence over label rule`() {
        // 包名命中社交；名字含“视频”也不该被误判
        assertEquals(AppCategory.SOCIAL, RuleBook.match("com.tencent.mm", "微信视频"))
    }

    @Test
    fun `manual assignment overrides automatic rules`() {
        val app = InstalledApp("com.taobao.taobao", "淘宝")
        val res = AppClassifier.classify(app, mapOf("com.taobao.taobao" to AppCategory.TOOLS))
        assertEquals(AppCategory.TOOLS, res.category)
        assertEquals(Reason.MANUAL, res.reason)
    }

    @Test
    fun `organize groups apps and counts`() {
        val apps = listOf(
            InstalledApp("com.tencent.mm", "微信", firstInstallTime = 100),
            InstalledApp("com.taobao.taobao", "淘宝", firstInstallTime = 200),
            InstalledApp("x.y.z", "未知", firstInstallTime = 300),
        )
        val groups = AppOrganizer.organize(apps, manual = emptyMap(), auto = emptyMap())
        assertEquals(AppCategory.SOCIAL, groups[AppCategory.SOCIAL]!![0].category)
        assertEquals(AppCategory.SHOPPING, groups[AppCategory.SHOPPING]!![0].category)
        assertEquals(AppCategory.UNSORTED, groups[AppCategory.UNSORTED]!![0].category)
        assertEquals(Reason.DEFAULT, groups[AppCategory.UNSORTED]!![0].reason)
    }

    @Test
    fun `auto assigner never overwrites manual`() {
        val manual = mapOf("com.tencent.mm" to AppCategory.TOOLS)
        val auto = mutableMapOf<String, AppCategory>()
        assertNull(AutoAssigner.assign("com.tencent.mm", "微信", manual, auto))
        assertTrue(auto.isEmpty())
    }

    @Test
    fun `auto assigner classifies new package and reports change once`() {
        val auto = mutableMapOf<String, AppCategory>()
        val first = AutoAssigner.assign("com.eg.android.alipay.android.app", "支付宝", emptyMap(), auto)
        assertEquals(AppCategory.FINANCE, first!!.category)
        assertTrue(first.changed)
        val second = AutoAssigner.assign("com.eg.android.alipay.android.app", "支付宝", emptyMap(), auto)
        assertFalse(second!!.changed)
    }

    @Test
    fun `auto assigner puts unknown app into unsorted bucket`() {
        val auto = mutableMapOf<String, AppCategory>()
        // 规则未命中：仍然写入待确认桶，并标记 ruleHit=false，提醒用户去确认
        val out = AutoAssigner.assign("x.y.zzz.unknown", "完全未知的应用", emptyMap(), auto)
        assertEquals(AppCategory.UNSORTED, out!!.category)
        assertFalse(out.ruleHit)
        assertTrue(out.changed)
        assertEquals(AppCategory.UNSORTED, auto["x.y.zzz.unknown"])
    }

    @Test
    fun `auto assigner can opt out of unsorted bucket`() {
        val auto = mutableMapOf<String, AppCategory>()
        assertNull(AutoAssigner.assign("x.y.zzz.unknown", "完全未知的应用", emptyMap(), auto, allowUnsorted = false))
        assertTrue(auto.isEmpty())
    }

    @Test
    fun `confirm planner only persists checked apps`() {
        val apps = listOf(
            InstalledApp("a.a", "A"),
            InstalledApp("b.b", "B"),
            InstalledApp("c.c", "C"),
        )
        val defaults = mapOf("a.a" to AppCategory.TOOLS, "b.b" to AppCategory.SHOPPING, "c.c" to AppCategory.OTHER)
        val choices = mapOf<String, AppCategory?>("a.a" to AppCategory.TOOLS, "b.b" to null, "c.c" to AppCategory.VIDEO)
        val plan = ConfirmPlanner.plan(apps, choices, defaults)
        assertEquals(mapOf("a.a" to AppCategory.TOOLS, "c.c" to AppCategory.VIDEO), plan.confirmed)
        assertEquals(listOf("b.b"), plan.removedAuto)
    }
}
