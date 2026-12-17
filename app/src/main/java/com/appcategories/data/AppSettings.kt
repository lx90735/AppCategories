package com.appcategories.data

import android.content.Context
import android.content.SharedPreferences

/** 应用级用户偏好：首次运行、自动归类开关等。 */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    /** 是否已经完成首次分类确认（完成前不自动归类新应用）。 */
    var setupCompleted: Boolean
        get() = prefs.getBoolean(KEY_SETUP_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP_COMPLETED, value).apply()

    /** 是否开启“新安装应用自动归类”。 */
    var autoClassifyEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_CLASSIFY, setupCompleted)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_CLASSIFY, value).apply()

    /** 是否在自动归类后发送通知。 */
    var notifyOnAutoClassify: Boolean
        get() = prefs.getBoolean(KEY_NOTIFY, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFY, value).apply()

    companion object {
        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_AUTO_CLASSIFY = "auto_classify_enabled"
        private const val KEY_NOTIFY = "notify_on_auto_classify"
    }
}
