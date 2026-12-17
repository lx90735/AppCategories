package com.appcategories.data

/**
 * 应用分类定义。
 *
 * color / iconKey 为主题和图标映射用的简单键值，UI 层负责解析，避免数据层依赖 Compose。
 */
enum class AppCategory(
    val displayName: String,
    val colorHex: Long,
    val iconKey: String,
) {
    SHOPPING("购物", 0xFFF97316, "shopping"),
    SOCIAL("社交", 0xFF10B981, "social"),
    PHOTO("摄影", 0xFF6366F1, "photo"),
    VIDEO("视频", 0xFFEF4444, "video"),
    MUSIC("音乐", 0xFFFB7185, "music"),
    NEWS("新闻", 0xFF0EA5E9, "news"),
    READING("阅读", 0xFFF59E0B, "reading"),
    FINANCE("金融", 0xFF16A34A, "finance"),
    TRAVEL("出行", 0xFF3B82F6, "travel"),
    TOOLS("工具", 0xFF14B8A6, "tools"),
    EDUCATION("教育", 0xFF0D9488, "education"),
    HEALTH("健康", 0xFF22C55E, "health"),
    GAME("游戏", 0xFF8B5CF6, "game"),
    OFFICE("办公", 0xFF64748B, "office"),
    LIFE("生活", 0xFFEC4899, "life"),
    OTHER("其他", 0xFF94A3B8, "other"),

    /**
     * 新应用·待确认：新装应用没有命中任何规则时先放这里，由用户决定并入已有分类还是保持未归类。
     * 它不是一个「内容分类」，不能由规则自动命中，只能由用户的确认动作产生。
     */
    UNSORTED("新应用·待确认", 0xFFF59E0B, "unsorted"),
}
