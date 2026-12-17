package com.appcategories.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * 设置页：Smart Launcher 目录结构（壁纸/全局外观/手势/备份/页面/其他）
 * + 子页详情；子页覆盖全部功能项。
 */
@Composable
fun SettingsScreen(
    settings: SettingsStore,
    onBack: () -> Unit,
    onWallpaper: () -> Unit = {},
    onReset: () -> Unit = {},
) {
    var section by remember { mutableStateOf<SettingsSection?>(null) }
    var picker by remember { mutableStateOf<PickerSpec?>(null) }
    var pinDialog by remember { mutableStateOf(false) }

    val current = section
    if (current != null) {
        BackHandler { section = null }
        SettingsDetail(
            section = current,
            settings = settings,
            onBack = { section = null },
            onPick = { picker = it },
            onPin = { pinDialog = true },
            onWallpaper = onWallpaper,
            onReset = onReset,
        )
    } else {
        BackHandler(onBack = onBack)
        SettingsHome(
            settings = settings,
            onBack = onBack,
            onOpen = { section = it },
        )
    }
    picker?.let { spec ->
        OptionPickerDialog(
            spec = spec,
            onDismiss = { picker = null },
        )
    }

    if (pinDialog) {
        PinDialog(
            settings = settings,
            onDismiss = { pinDialog = false },
        )
    }
}

enum class SettingsSection(val title: String, val desc: String, val glyph: String) {
    HOME("主页", "图标外观 · 网格属性 · 停靠栏 · 显示指示器", "主"),
    APP_GRID("应用网格", "启动视图 · 类别栏 · 列表切换特效", "网"),
    APPEARANCE("全局外观", "启动器主题 · 字体 · 文件夹 · 主页动画", "外"),
    GESTURES("手势与快捷键", "双击 · 快捷键 · 滑动", "手"),
    SEARCH("搜索页面", "搜索引擎 · 搜索启动页 · 结果来源", "搜"),
    WALLPAPER("壁纸", "Wallpaper Studio · Backdrops · 其他图片", "壁"),
    BACKUP("备份", "备份与恢复桌面设置", "备"),
    PRIVACY("安全和隐私", "PIN 码 · 指纹 · 隐藏应用", "安"),
    TROUBLE("故障排除", "重启 · 重置 · 还原", "故"),
}

/** 选择器描述（通用单选弹窗）。 */
data class PickerSpec(
    val title: String,
    val options: List<String>,
    val selected: String,
    val onSelect: (String) -> Unit,
)

@Composable
private fun SettingsHome(
    settings: SettingsStore,
    onBack: () -> Unit,
    onOpen: (SettingsSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
    ) {
        TopBar(title = "设置", onBack = onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = Ui.PagePad, vertical = 4.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SettingCard {
                    SettingRow(
                        title = "将 Smart Launcher 设置为默认启动器",
                        subtitle = "从系统设置选择默认桌面",
                        onClick = null,
                    )
                }
            }
            item {
                // 付费卡片（展示样式）
                SettingCard {
                    Column {
                        Text(
                            "付费",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color(0xFFF0B429),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "高级功能与智能小部件即将推出",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            items(SettingsSection.entries.size) { i ->
                val sec = SettingsSection.entries[i]
                SettingCard(onClick = { onOpen(sec) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Ui.AccentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                sec.glyph,
                                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Ui.Accent,
                            )
                        }
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                sec.title,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                sec.desc,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            "›",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SettingsDetail(
    section: SettingsSection,
    settings: SettingsStore,
    onBack: () -> Unit,
    onPick: (PickerSpec) -> Unit,
    onPin: () -> Unit,
    onWallpaper: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
    ) {
        TopBar(title = section.title, onBack = onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = Ui.PagePad, vertical = 4.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (section) {
                SettingsSection.HOME -> homeItems(settings)
                SettingsSection.APP_GRID -> gridItems(settings, onPick)
                SettingsSection.APPEARANCE -> appearanceItems(settings, onPick)
                SettingsSection.GESTURES -> gestureItems(settings, onPick)
                SettingsSection.SEARCH -> searchItems(settings, onPick)
                SettingsSection.WALLPAPER -> wallpaperCard(onWallpaper)
                SettingsSection.BACKUP -> backupCard()
                SettingsSection.PRIVACY -> privacyItems(settings, onPin)
                SettingsSection.TROUBLE -> troubleItems(settings, onReset)
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

// ---------------- 主页 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.homeItems(settings: SettingsStore) {
    item {
        SettingCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("网格列数", Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                var cols by remember { mutableIntStateOf(settings.gridColumns) }
                Text("$cols 列", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = Ui.Accent)
                Slider(
                    value = cols.toFloat(),
                    onValueChange = { cols = it.toInt() },
                    onValueChangeFinished = { settings.gridColumns = cols },
                    valueRange = 3f..6f,
                    steps = 2,
                    modifier = Modifier.padding(start = 8.dp).weight(1f),
                )
            }
        }
    }
    item {
        SettingCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("行数", Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                var rows by remember { mutableIntStateOf(settings.gridRows) }
                Text("$rows 行", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = Ui.Accent)
                Slider(
                    value = rows.toFloat(),
                    onValueChange = { rows = it.toInt() },
                    onValueChangeFinished = { settings.gridRows = rows },
                    valueRange = 4f..12f,
                    steps = 7,
                    modifier = Modifier.padding(start = 8.dp).weight(1f),
                )
            }
        }
    }
    item {
        SettingCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("图标大小", Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                var size by remember { mutableIntStateOf(settings.iconSizeDp) }
                Text("$size dp", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = Ui.Accent)
                Slider(
                    value = size.toFloat(),
                    onValueChange = { size = it.toInt() },
                    onValueChangeFinished = { settings.iconSizeDp = size },
                    valueRange = 44f..76f,
                    steps = 7,
                    modifier = Modifier.padding(start = 8.dp).weight(1f),
                )
            }
        }
    }
    item {
        SettingCard {
            SettingRow(title = "预设", value = "4×8 / 5×10 / 6×12", onClick = null)
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "显示图标名称",
                subtitle = "在图标下方显示应用名称",
                checked = settings.showLabels,
                onChange = { settings.showLabels = it },
            )
            SettingToggle(
                title = "显示指示器",
                subtitle = "显示一个标有您正在哪一页的指示器",
                checked = settings.showIndicators,
                onChange = { settings.showIndicators = it },
            )
            SettingToggle(
                title = "将新安装的应用添加到主页",
                subtitle = "新安装的应用将会自动添加到您的主页",
                checked = settings.addNewToHome,
                onChange = { settings.addNewToHome = it },
            )
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "主页循环滚动",
                subtitle = "让你可以循环滚动手机主页",
                checked = settings.loopScroll,
                onChange = { settings.loopScroll = it },
            )
        }
    }
}

// ---------------- 应用网格 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.gridItems(
    settings: SettingsStore,
    onPick: (PickerSpec) -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "启动视图",
                subtitle = "应用网格打开时定位到",
                value = startViewName(settings.startView),
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "启动视图",
                            options = listOf(
                                "last", "COMMUNICATION", "NETWORK", "GAME",
                                "MEDIA", "TOOLS", "SYSTEM", "SEARCH",
                            ),
                            selected = settings.startView,
                            onSelect = { settings.startView = it },
                        )
                    )
                },
            )
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "类别栏",
                subtitle = "底部 6 类标签栏（通讯·网络·游戏·媒体·工具·设置）",
                checked = settings.categoryBar,
                onChange = { settings.categoryBar = it },
            )
        }
    }
    item {
        SettingCard {
            SettingRow(
                title = "列表切换特效",
                value = settings.transition,
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "列表切换特效",
                            options = listOf("无", "淡入淡出", "滑动"),
                            selected = settings.transition,
                            onSelect = { settings.transition = it },
                        )
                    )
                },
            )
            SettingRow(title = "预设", value = "默认", onClick = null)
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "按名称搜索",
                subtitle = "在应用网格中显示搜索入口",
                checked = true,
                onChange = { },
            )
            SettingToggle(
                title = "隐藏未使用的应用图标",
                subtitle = "从不直接启动的应用自动隐藏",
                checked = settings.hideUnused,
                onChange = { settings.hideUnused = it },
            )
            SettingToggle(
                title = "应用启动后关闭应用页面",
                subtitle = "启动应用后关闭应用网格返回主页",
                checked = settings.closeAfterLaunch,
                onChange = { settings.closeAfterLaunch = it },
            )
        }
    }
}

// ---------------- 全局外观 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.appearanceItems(
    settings: SettingsStore,
    onPick: (PickerSpec) -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "启动器主题",
                value = themeName(settings.theme),
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "启动器主题",
                            options = listOf("dark", "light", "system"),
                            selected = settings.theme,
                            onSelect = { settings.theme = it },
                        )
                    )
                },
            )
            SettingRow(title = "环境主题", value = "壁纸取色", onClick = null)
            SettingRow(title = "编辑主题", value = "自定义", onClick = null)
            SettingRow(title = "图标外观", value = "默认图标", onClick = null)
            SettingRow(title = "小部件", value = "默认", onClick = null)
        }
    }
    item {
        SettingCard {
            SettingRow(title = "字体", value = "标题 / 正文", onClick = null)
            SettingRow(title = "文件夹", value = "沉浸式 · 居中", onClick = null)
            SettingRow(
                title = "主页动画",
                value = settings.homeAnimation,
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "主页动画",
                            options = listOf("无", "模糊效果", "Fade out", "Android 13", "Free Fall"),
                            selected = settings.homeAnimation,
                            onSelect = { settings.homeAnimation = it },
                        )
                    )
                },
            )
            SettingToggle(
                title = "模糊效果",
                checked = settings.blur,
                onChange = { settings.blur = it },
            )
        }
    }
}

// ---------------- 手势与快捷键 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.gestureItems(
    settings: SettingsStore,
    onPick: (PickerSpec) -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "双击",
                value = settings.doubleTapAction,
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "双击动作",
                            options = listOf("无", "打开搜索", "打开设置", "关闭屏幕"),
                            selected = settings.doubleTapAction,
                            onSelect = { settings.doubleTapAction = it },
                        )
                    )
                },
            )
            SettingRow(title = "快捷键", value = "未设置", onClick = null)
            SettingRow(title = "智能屏幕关闭", value = "PRO", onClick = null)
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "启用滑动手势",
                subtitle = "主页上滑进入应用网格",
                checked = settings.swipeGesture,
                onChange = { settings.swipeGesture = it },
            )
            SettingRow(
                title = "滑动手势手指",
                value = settings.swipeFingers,
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "滑动手势手指",
                            options = listOf("单指", "双指"),
                            selected = settings.swipeFingers,
                            onSelect = { settings.swipeFingers = it },
                        )
                    )
                },
            )
        }
    }
}

// ---------------- 搜索页面 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.searchItems(
    settings: SettingsStore,
    onPick: (PickerSpec) -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "搜索引擎供应商",
                value = settings.searchEngine,
                onClick = {
                    onPick(
                        PickerSpec(
                            title = "搜索引擎供应商",
                            options = listOf("Baidu", "Google", "Bing"),
                            selected = settings.searchEngine,
                            onSelect = { settings.searchEngine = it },
                        )
                    )
                },
            )
            SettingToggle(
                title = "在搜索结果中显示隐藏的应用",
                checked = settings.searchHidden,
                onChange = { settings.searchHidden = it },
            )
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "在通讯簿中查找联系人",
                subtitle = "在您通讯簿中查找联系人",
                checked = settings.searchContacts,
                onChange = { settings.searchContacts = it },
            )
            SettingToggle(
                title = "在 Play 商店搜索应用",
                checked = settings.searchStore,
                onChange = { settings.searchStore = it },
            )
            SettingToggle(
                title = "查找设备上的文件",
                checked = settings.searchFiles,
                onChange = { settings.searchFiles = it },
            )
            SettingToggle(
                title = "查找日历中的事件",
                checked = settings.searchCalendar,
                onChange = { settings.searchCalendar = it },
            )
        }
    }
}

// ---------------- 壁纸 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.wallpaperCard(onWallpaper: () -> Unit) {
    item {
        SettingCard {
            SettingRow(title = "Wallpaper Studio", subtitle = "获取更多 / 创建", onClick = onWallpaper)
            SettingRow(title = "Backdrops wallpapers", subtitle = "获取更多", onClick = onWallpaper)
            SettingRow(title = "壁纸", subtitle = "系统壁纸", onClick = onWallpaper)
            SettingRow(title = "其他图片", subtitle = "从相册选择", onClick = onWallpaper)
        }
    }
}

// ---------------- 备份 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.backupCard() {
    item {
        SettingCard {
            SettingRow(
                title = "选择备份文件夹",
                subtitle = "从 Android 11 开始需要选择文件夹来存储备份",
                onClick = null,
            )
            SettingRow(title = "从备份文件中恢复", onClick = null)
        }
    }
}

// ---------------- 安全和隐私 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.privacyItems(
    settings: SettingsStore,
    onPin: () -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "安全 PIN 码",
                subtitle = if (settings.pin.isBlank()) "未设置 PIN 码，点击进行创建" else "已设置 PIN 码",
                value = if (settings.pin.isBlank()) null else "已设置",
                onClick = onPin,
            )
            SettingToggle(
                title = "指纹解锁",
                subtitle = "允许使用指纹来替代 PIN",
                checked = settings.fingerprint,
                onChange = { settings.fingerprint = it },
            )
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "保护隐藏应用",
                subtitle = "您可以使用 PIN 码或生物识别验证来保护您的应用",
                checked = settings.protectHome,
                onChange = { settings.protectHome = it },
            )
            SettingToggle(
                title = "保护主屏幕更改",
                subtitle = "解锁主屏幕更改时需要验证",
                checked = settings.protectHome,
                onChange = { settings.protectHome = it },
            )
            SettingRow(title = "在搜索结果中显示隐藏的应用", onClick = null)
        }
    }
    item {
        SettingCard {
            SettingToggle(
                title = "Share usage data",
                subtitle = "Thanks to this, we will be able to focus our efforts on the feature you use the most!",
                checked = settings.shareData,
                onChange = { settings.shareData = it },
            )
            SettingToggle(
                title = "Automatic error reports",
                subtitle = "Eventual problems you may experience will be automatically reported to us.",
                checked = settings.errorReports,
                onChange = { settings.errorReports = it },
            )
        }
    }
}

// ---------------- 故障排除 ----------------
private fun androidx.compose.foundation.lazy.LazyListScope.troubleItems(
    settings: SettingsStore,
    onReset: () -> Unit,
) {
    item {
        SettingCard {
            SettingRow(
                title = "重启 Smart Launcher",
                subtitle = "尝试重启启动器来消除错误问题",
                onClick = onReset,
            )
            SettingRow(
                title = "重置默认启动器",
                subtitle = "通过此选项可切换到默认启动器",
                onClick = null,
            )
            SettingRow(title = "常见问题", subtitle = "在我们的常见问题列表中寻找答案", onClick = null)
            SettingRow(title = "报告崩溃", subtitle = "遇到错误或崩溃？请向我们发送报告", onClick = null)
            SettingRow(title = "向社区咨询", subtitle = "有建议或者需要帮助？", onClick = null)
            SettingRow(title = "还原 Smart Launcher", subtitle = "清除数据并重新安装", onClick = null)
        }
    }
}

// ---------------- 通用选择器 / PIN ----------------
@Composable
private fun OptionPickerDialog(spec: PickerSpec, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                .padding(18.dp),
        ) {
            Text(
                spec.title,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            for (opt in spec.options) {
                val on = opt == spec.selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) Ui.AccentSoft else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable {
                            spec.onSelect(opt)
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        optionLabel(opt),
                        modifier = Modifier.weight(1f),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = if (on) Ui.Accent else androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    )
                    if (on) Text("✓", color = Ui.Accent)
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text("取消", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun optionLabel(opt: String): String = when (opt) {
    "dark" -> "深色"
    "light" -> "浅色"
    "system" -> "跟随系统"
    "last" -> "最后一次打开的类别"
    "COMMUNICATION" -> "通讯"
    "NETWORK" -> "网络"
    "GAME" -> "游戏"
    "MEDIA" -> "媒体"
    "TOOLS" -> "工具"
    "SYSTEM" -> "设置"
    "SEARCH" -> "搜索"
    else -> opt
}

@Composable
private fun PinDialog(settings: SettingsStore, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                .padding(18.dp),
        ) {
            Text(
                "安全 PIN 码",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "输入 4 位数字作为 PIN 码（留空保存 = 清除）",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            androidx.compose.material3.OutlinedTextField(
                value = input,
                onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) input = v },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                TextButton(onClick = {
                    settings.pin = input.trim()
                    onDismiss()
                }) { Text("保存", color = Ui.Accent) }
            }
        }
    }
}

private fun startViewName(key: String): String = when (key) {
    "last" -> "最后一次打开的类别"
    "SEARCH" -> "搜索"
    else -> CategoryRules.nameOf(key)
}

private fun themeName(key: String): String = when (key) {
    "light" -> "浅色"
    "system" -> "跟随系统"
    else -> "深色"
}
