package com.appcategories.launcher

import android.content.Context
import android.content.SharedPreferences

/**
 * 桌面设置：网格列数、图标大小、是否显示图标名称、深色模式。
 */
class SettingsStore(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 网格列数（4 = 默认）。 */
    var gridColumns: Int
        get() = sp.getInt(KEY_COLUMNS, 4).coerceIn(3, 6)
        set(value) = sp.edit().putInt(KEY_COLUMNS, value.coerceIn(3, 6)).apply()

    /** 图标大小（dp，56 = 默认）。 */
    var iconSizeDp: Int
        get() = sp.getInt(KEY_ICON_SIZE, 56).coerceIn(40, 80)
        set(value) = sp.edit().putInt(KEY_ICON_SIZE, value.coerceIn(40, 80)).apply()

    /** 是否在图标下方显示名称。 */
    var showLabels: Boolean
        get() = sp.getBoolean(KEY_SHOW_LABELS, true)
        set(value) = sp.edit().putBoolean(KEY_SHOW_LABELS, value).apply()

    /** 深色模式。 */
    var darkMode: Boolean
        get() = sp.getBoolean(KEY_DARK, true)
        set(value) = sp.edit().putBoolean(KEY_DARK, value).apply()

    /** 是否把分类文件夹作为独立图标展示（false = 逐 App 平铺）。 */
    var showFolders: Boolean
        get() = sp.getBoolean(KEY_SHOW_FOLDERS, true)
        set(value) = sp.edit().putBoolean(KEY_SHOW_FOLDERS, value).apply()

    companion object {
        private const val PREFS = "launcher_settings"
        private const val KEY_COLUMNS = "grid_columns"
        private const val KEY_ICON_SIZE = "icon_size_dp"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_SHOW_FOLDERS = "show_folders"
    }
}
