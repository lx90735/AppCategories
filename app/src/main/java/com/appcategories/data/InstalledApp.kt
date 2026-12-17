package com.appcategories.data

/** 一个已安装应用在扫描时需要的全部信息（与 Android framework 解耦，便于单测）。 */
data class InstalledApp(
    val packageName: String,
    val label: String,
    val versionName: String? = null,
    val versionCode: Long = 0L,
    val firstInstallTime: Long = 0L,
    /** 在桌面上的排序序号；-Infinity 表示未知/未参与排序。 */
    val sortOrder: Float = Float.NEGATIVE_INFINITY,
    val isUserApp: Boolean = true,
    /** 从 PackageManager 取得的应用图标（JSON 序列化时会忽略），无图标时为 null。 */
    val iconBytes: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is InstalledApp) return false
        return packageName == other.packageName &&
            label == other.label &&
            versionName == other.versionName &&
            versionCode == other.versionCode &&
            firstInstallTime == other.firstInstallTime &&
            sortOrder == other.sortOrder &&
            isUserApp == other.isUserApp &&
            iconBytes.contentEquals(other.iconBytes)
    }

    override fun hashCode(): Int {
        var result = packageName.hashCode()
        result = 31 * result + label.hashCode()
        result = 31 * result + (versionName?.hashCode() ?: 0)
        result = 31 * result + versionCode.hashCode()
        result = 31 * result + firstInstallTime.hashCode()
        result = 31 * result + sortOrder.hashCode()
        result = 31 * result + isUserApp.hashCode()
        result = 31 * result + (iconBytes?.contentHashCode() ?: 0)
        return result
    }
}
