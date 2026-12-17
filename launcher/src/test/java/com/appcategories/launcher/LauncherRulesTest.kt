package com.appcategories.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherRulesTest {

    @Test
    fun knownAppsMatchSmartCategories() {
        // 购物/资讯等 -> 网络；社交/通讯 -> 通讯；音乐/视频/图库 -> 媒体
        assertEquals("NETWORK", CategoryRules.match("com.taobao.taobao", "淘宝").first)
        assertEquals("MEDIA", CategoryRules.match("com.tencent.qqmusic", "QQ音乐").first)
        assertEquals("MEDIA", CategoryRules.match("com.ss.android.ugc.aweme", "抖音").first)
        assertEquals("COMMUNICATION", CategoryRules.match("com.tencent.mm", "微信").first)
        assertEquals("GAME", CategoryRules.match("com.tencent.tmgp.sgame", "王者荣耀").first)
        assertEquals("SYSTEM", CategoryRules.match("com.android.settings", "设置").first)
    }

    @Test
    fun smartCategoriesAreTheSixLauncherClasses() {
        assertEquals(
            listOf("COMMUNICATION", "NETWORK", "GAME", "MEDIA", "TOOLS", "SYSTEM"),
            CategoryRules.ORDER,
        )
        assertEquals("通讯", CategoryRules.nameOf("COMMUNICATION"))
        assertEquals("网络", CategoryRules.nameOf("NETWORK"))
        assertEquals("游戏", CategoryRules.nameOf("GAME"))
        assertEquals("媒体", CategoryRules.nameOf("MEDIA"))
        assertEquals("工具", CategoryRules.nameOf("TOOLS"))
        assertEquals("设置", CategoryRules.nameOf("SYSTEM"))
    }

    @Test
    fun unknownAppFallsIntoDefaultCategory() {
        val (key, name) = CategoryRules.match("com.example.mystery", "某个未命名应用")
        assertTrue(key in CategoryRules.ORDER)
        assertTrue(name.isNotBlank())
    }

    @Test
    fun folderGroupingKeepsOrderAndSkipsEmpty() {
        val apps = listOf(
            AppItem("a", "A", "通讯", "COMMUNICATION"),
            AppItem("b", "B", "网络", "NETWORK"),
            AppItem("c", "C", "通讯", "COMMUNICATION"),
        )
        val folders = LauncherModel.folders(apps, listOf("COMMUNICATION", "NETWORK", "GAME"))
        assertEquals(2, folders.size)
        assertEquals("COMMUNICATION", folders[0].key)
        assertEquals(2, folders[0].apps.size)
        assertEquals("NETWORK", folders[1].key)
    }

    @Test
    fun colorOfReturnsStableValue() {
        assertEquals(0xFF10B981L, LauncherModel.colorOf("COMMUNICATION"))
        assertTrue(LauncherModel.colorOf("UNKNOWN") != 0L)
    }

    @Test
    fun clockWeatherFormatsAreNonBlank() {
        assertTrue(ClockWeather.time(0L).isNotBlank())
        assertTrue(ClockWeather.date(0L).isNotBlank())
    }
}
