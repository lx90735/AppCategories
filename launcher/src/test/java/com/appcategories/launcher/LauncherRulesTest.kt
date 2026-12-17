package com.appcategories.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherRulesTest {

    @Test
    fun knownAppsMatchExpectedCategory() {
        assertEquals("SHOPPING", CategoryRules.match("com.taobao.taobao", "淘宝").first)
        assertEquals("MUSIC", CategoryRules.match("com.tencent.qqmusic", "QQ音乐").first)
        assertEquals("VIDEO", CategoryRules.match("com.ss.android.ugc.aweme", "抖音").first)
        assertEquals("SOCIAL", CategoryRules.match("com.tencent.mm", "微信").first)
    }

    @Test
    fun unknownAppFallsIntoUnsorted() {
        val (key, name) = CategoryRules.match("com.example.mystery", "某个未命名应用")
        assertEquals("UNSORTED", key)
        assertEquals("新应用·待确认", name)
    }

    @Test
    fun folderGroupingKeepsOrderAndSkipsEmpty() {
        val apps = listOf(
            AppItem("a", "A", "购物", "SHOPPING"),
            AppItem("b", "B", "社交", "SOCIAL"),
            AppItem("c", "C", "购物", "SHOPPING"),
        )
        val folders = LauncherModel.folders(apps, listOf("SHOPPING", "SOCIAL", "GAME"))
        assertEquals(2, folders.size)
        assertEquals("SHOPPING", folders[0].key)
        assertEquals(2, folders[0].apps.size)
        assertEquals("SOCIAL", folders[1].key)
    }

    @Test
    fun colorOfReturnsStableValue() {
        assertEquals(0xFFF97316L, LauncherModel.colorOf("SHOPPING"))
        assertTrue(LauncherModel.colorOf("UNKNOWN") != 0L)
    }
}
