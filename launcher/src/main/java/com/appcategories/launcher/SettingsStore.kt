package com.appcategories.launcher

import android.content.Context
import android.content.SharedPreferences

/**
 * 桌面设置（对齐 Smart Launcher 全套设置项）。
 */
class SettingsStore(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---------- 主页 / 网格 ----------
    var gridColumns: Int
        get() = sp.getInt(KEY_COLUMNS, 4).coerceIn(3, 6)
        set(value) = sp.edit().putInt(KEY_COLUMNS, value.coerceIn(3, 6)).apply()

    var gridRows: Int
        get() = sp.getInt(KEY_ROWS, 8).coerceIn(4, 12)
        set(value) = sp.edit().putInt(KEY_ROWS, value.coerceIn(4, 12)).apply()

    var iconSizeDp: Int
        get() = sp.getInt(KEY_ICON_SIZE, 56).coerceIn(40, 80)
        set(value) = sp.edit().putInt(KEY_ICON_SIZE, value.coerceIn(40, 80)).apply()

    var showLabels: Boolean
        get() = sp.getBoolean(KEY_SHOW_LABELS, true)
        set(value) = sp.edit().putBoolean(KEY_SHOW_LABELS, value).apply()

    var darkMode: Boolean
        get() = sp.getBoolean(KEY_DARK, true)
        set(value) = sp.edit().putBoolean(KEY_DARK, value).apply()

    var showFolders: Boolean
        get() = sp.getBoolean(KEY_SHOW_FOLDERS, true)
        set(value) = sp.edit().putBoolean(KEY_SHOW_FOLDERS, value).apply()

    /** 显示指示器（主页底部页码点）。 */
    var showIndicators: Boolean
        get() = sp.getBoolean(KEY_INDICATORS, true)
        set(value) = sp.edit().putBoolean(KEY_INDICATORS, value).apply()

    /** 主页循环滚动。 */
    var loopScroll: Boolean
        get() = sp.getBoolean(KEY_LOOP, false)
        set(value) = sp.edit().putBoolean(KEY_LOOP, value).apply()

    /** 新增应用自动进主页。 */
    var addNewToHome: Boolean
        get() = sp.getBoolean(KEY_NEW_APPS, true)
        set(value) = sp.edit().putBoolean(KEY_NEW_APPS, value).apply()

    /** 停靠栏启用。 */
    var dockEnabled: Boolean
        get() = sp.getBoolean(KEY_DOCK_ENABLED, true)
        set(value) = sp.edit().putBoolean(KEY_DOCK_ENABLED, value).apply()

    // ---------- 应用网格 ----------
    /** 类别栏显示。 */
    var categoryBar: Boolean
        get() = sp.getBoolean(KEY_CATEGORY_BAR, true)
        set(value) = sp.edit().putBoolean(KEY_CATEGORY_BAR, value).apply()

    /** 启动视图（应用到哪个分类/视图）。 */
    var startView: String
        get() = sp.getString(KEY_START_VIEW, "last") ?: "last"
        set(value) = sp.edit().putString(KEY_START_VIEW, value).apply()

    /** 列表切换特效。 */
    var transition: String
        get() = sp.getString(KEY_TRANSITION, "无") ?: "无"
        set(value) = sp.edit().putString(KEY_TRANSITION, value).apply()

    /** 隐藏未使用的应用图标。 */
    var hideUnused: Boolean
        get() = sp.getBoolean(KEY_HIDE_UNUSED, false)
        set(value) = sp.edit().putBoolean(KEY_HIDE_UNUSED, value).apply()

    /** 启动应用后关闭应用页面。 */
    var closeAfterLaunch: Boolean
        get() = sp.getBoolean(KEY_CLOSE_AFTER, false)
        set(value) = sp.edit().putBoolean(KEY_CLOSE_AFTER, value).apply()

    // ---------- 全局外观 ----------
    /** 启动器主题：dark / light / system。 */
    var theme: String
        get() = sp.getString(KEY_THEME, "dark") ?: "dark"
        set(value) = sp.edit().putString(KEY_THEME, value).apply()

    /** 主页动画。 */
    var homeAnimation: String
        get() = sp.getString(KEY_HOME_ANIM, "无") ?: "无"
        set(value) = sp.edit().putString(KEY_HOME_ANIM, value).apply()

    /** 模糊效果。 */
    var blur: Boolean
        get() = sp.getBoolean(KEY_BLUR, false)
        set(value) = sp.edit().putBoolean(KEY_BLUR, value).apply()

    /** 沉浸式文件夹。 */
    var immersiveFolder: Boolean
        get() = sp.getBoolean(KEY_IMMERSIVE, false)
        set(value) = sp.edit().putBoolean(KEY_IMMERSIVE, value).apply()

    /** 文件夹内容居中。 */
    var folderCenter: Boolean
        get() = sp.getBoolean(KEY_FOLDER_CENTER, true)
        set(value) = sp.edit().putBoolean(KEY_FOLDER_CENTER, value).apply()

    // ---------- 手势 ----------
    /** 双击动作。 */
    var doubleTapAction: String
        get() = sp.getString(KEY_DOUBLE_TAP, "无") ?: "无"
        set(value) = sp.edit().putString(KEY_DOUBLE_TAP, value).apply()

    /** 启用的滑动手势。 */
    var swipeGesture: Boolean
        get() = sp.getBoolean(KEY_SWIPE, true)
        set(value) = sp.edit().putBoolean(KEY_SWIPE, value).apply()

    /** 单指 / 双指。 */
    var swipeFingers: String
        get() = sp.getString(KEY_SWIPE_FINGERS, "单指") ?: "单指"
        set(value) = sp.edit().putString(KEY_SWIPE_FINGERS, value).apply()

    // ---------- 搜索 ----------
    /** 搜索引擎。 */
    var searchEngine: String
        get() = sp.getString(KEY_SEARCH_ENGINE, "Baidu") ?: "Baidu"
        set(value) = sp.edit().putString(KEY_SEARCH_ENGINE, value).apply()

    /** 搜索结果中显示隐藏应用。 */
    var searchHidden: Boolean
        get() = sp.getBoolean(KEY_SEARCH_HIDDEN, false)
        set(value) = sp.edit().putBoolean(KEY_SEARCH_HIDDEN, value).apply()

    /** 通讯录搜索开关。 */
    var searchContacts: Boolean
        get() = sp.getBoolean(KEY_SEARCH_CONTACTS, true)
        set(value) = sp.edit().putBoolean(KEY_SEARCH_CONTACTS, value).apply()

    /** Play 商店搜索开关。 */
    var searchStore: Boolean
        get() = sp.getBoolean(KEY_SEARCH_STORE, false)
        set(value) = sp.edit().putBoolean(KEY_SEARCH_STORE, value).apply()

    /** 文件搜索开关。 */
    var searchFiles: Boolean
        get() = sp.getBoolean(KEY_SEARCH_FILES, false)
        set(value) = sp.edit().putBoolean(KEY_SEARCH_FILES, value).apply()

    /** 日历搜索开关。 */
    var searchCalendar: Boolean
        get() = sp.getBoolean(KEY_SEARCH_CALENDAR, false)
        set(value) = sp.edit().putBoolean(KEY_SEARCH_CALENDAR, value).apply()

    // ---------- 安全和隐私 ----------
    /** 显示未读通知小圆点。 */
    var showBadge: Boolean
        get() = sp.getBoolean(KEY_BADGE, false)
        set(value) = sp.edit().putBoolean(KEY_BADGE, value).apply()

    /** 安全 PIN 码。 */
    var pin: String
        get() = sp.getString(KEY_PIN, "") ?: ""
        set(value) = sp.edit().putString(KEY_PIN, value).apply()

    /** 指纹解锁。 */
    var fingerprint: Boolean
        get() = sp.getBoolean(KEY_FINGERPRINT, false)
        set(value) = sp.edit().putBoolean(KEY_FINGERPRINT, value).apply()

    /** 保护主屏幕更改。 */
    var protectHome: Boolean
        get() = sp.getBoolean(KEY_PROTECT_HOME, false)
        set(value) = sp.edit().putBoolean(KEY_PROTECT_HOME, value).apply()

    /** 分享使用数据。 */
    var shareData: Boolean
        get() = sp.getBoolean(KEY_SHARE_DATA, false)
        set(value) = sp.edit().putBoolean(KEY_SHARE_DATA, value).apply()

    /** 自动错误报告。 */
    var errorReports: Boolean
        get() = sp.getBoolean(KEY_ERROR_REPORTS, false)
        set(value) = sp.edit().putBoolean(KEY_ERROR_REPORTS, value).apply()

    companion object {
        private const val PREFS = "launcher_settings"
        private const val KEY_COLUMNS = "grid_columns"
        private const val KEY_ROWS = "grid_rows"
        private const val KEY_ICON_SIZE = "icon_size_dp"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_DARK = "dark_mode"
        private const val KEY_SHOW_FOLDERS = "show_folders"
        private const val KEY_INDICATORS = "show_indicators"
        private const val KEY_LOOP = "loop_scroll"
        private const val KEY_NEW_APPS = "new_apps_home"
        private const val KEY_DOCK_ENABLED = "dock_enabled"
        private const val KEY_CATEGORY_BAR = "category_bar"
        private const val KEY_START_VIEW = "start_view"
        private const val KEY_TRANSITION = "transition"
        private const val KEY_HIDE_UNUSED = "hide_unused"
        private const val KEY_CLOSE_AFTER = "close_after_launch"
        private const val KEY_THEME = "theme"
        private const val KEY_HOME_ANIM = "home_anim"
        private const val KEY_BLUR = "blur"
        private const val KEY_IMMERSIVE = "immersive_folder"
        private const val KEY_FOLDER_CENTER = "folder_center"
        private const val KEY_DOUBLE_TAP = "double_tap"
        private const val KEY_SWIPE = "swipe_gesture"
        private const val KEY_SWIPE_FINGERS = "swipe_fingers"
        private const val KEY_SEARCH_ENGINE = "search_engine"
        private const val KEY_SEARCH_HIDDEN = "search_hidden"
        private const val KEY_SEARCH_CONTACTS = "search_contacts"
        private const val KEY_SEARCH_STORE = "search_store"
        private const val KEY_SEARCH_FILES = "search_files"
        private const val KEY_SEARCH_CALENDAR = "search_calendar"
        private const val KEY_BADGE = "badge"
        private const val KEY_PIN = "pin"
        private const val KEY_FINGERPRINT = "fingerprint"
        private const val KEY_PROTECT_HOME = "protect_home"
        private const val KEY_SHARE_DATA = "share_data"
        private const val KEY_ERROR_REPORTS = "error_reports"
    }
}
