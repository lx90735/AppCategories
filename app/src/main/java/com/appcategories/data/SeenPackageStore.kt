package com.appcategories.data

import android.content.Context
import android.content.SharedPreferences

/** 已见过的包集合：用于判断“新安装”（广播与定时巡检共用，避免重复通知）。 */
class SeenPackageStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("seen_packages", Context.MODE_PRIVATE)

    fun all(): Set<String> = prefs.all.keys.toSet()

    fun contains(packageName: String): Boolean = prefs.contains(packageName)

    fun add(packageName: String, installTime: Long = System.currentTimeMillis()) {
        prefs.edit().putLong(packageName, installTime).apply()
    }

    fun addAll(packages: Collection<String>) {
        if (packages.isEmpty()) return
        val now = System.currentTimeMillis()
        val e = prefs.edit()
        for (p in packages) e.putLong(p, now)
        e.apply()
    }

    fun remove(packageName: String) {
        if (prefs.contains(packageName)) prefs.edit().remove(packageName).apply()
    }
}
