package com.appcategories.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import kotlin.math.roundToInt

/** 设置页（Smart Launcher 风格目录结构）：主页 / 应用网格 / 全局外观 / 手势与快捷键 / 壁纸 / 备份。 */
@Composable
fun SettingsScreen(settings: SettingsStore, onBack: () -> Unit) {
    var section by remember { mutableStateOf<SettingsSection?>(null) }

    val current = section
    if (current != null) {
        BackHandler { section = null }
        SettingsSectionDetail(
            section = current,
            settings = settings,
            onBack = { section = null },
        )
    } else {
        BackHandler(onBack = onBack)
        SettingsHome(settings, onBack = onBack, onOpen = { section = it })
    }
}

enum class SettingsSection(val title: String, val desc: String, val icon: String) {
    HOME("主页", "图标外观 · 网格属性 · 停靠栏 · 显示指示器", "主"),
    APP_GRID("应用网格", "启动视图 · 类别栏 · 列表切换特效", "网"),
    APPEARANCE("全局外观", "启动器主题 · 图标外观 · 字体 · 模糊效果", "外"),
    GESTURES("手势与快捷键", "双击 · 快捷键", "手"),
    WALLPAPER("壁纸", "设置桌面壁纸", "壁"),
    BACKUP("备份", "备份与恢复桌面设置", "备"),
}

@Composable
private fun SettingsHome(
    settings: SettingsStore,
    onBack: () -> Unit,
    onOpen: (SettingsSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "←",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
            Text(
                "设置",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SettingsCard {
                    SettingToggle(
                        title = "显示未读通知小圆点",
                        checked = settings.showLabels,
                        onChange = { settings.showLabels = it },
                    )
                }
            }
            items(SettingsSection.entries.size) { i ->
                val sec = SettingsSection.entries[i]
                SettingsCard(
                    onClick = { onOpen(sec) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            sec.icon,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(36.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                sec.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                sec.desc,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            "›",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionDetail(
    section: SettingsSection,
    settings: SettingsStore,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "←",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
            Text(
                section.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (section) {
                SettingsSection.HOME -> {
                    item {
                        SettingsCard {
                            Text("网格列数", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            var cols by remember { mutableIntStateOf(settings.gridColumns) }
                            Text("$cols 列", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Slider(
                                value = cols.toFloat(),
                                onValueChange = { cols = it.roundToInt() },
                                onValueChangeFinished = { settings.gridColumns = cols },
                                valueRange = 3f..6f,
                                steps = 2,
                            )
                        }
                    }
                    item {
                        SettingsCard {
                            Text("图标大小", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            var size by remember { mutableIntStateOf(settings.iconSizeDp) }
                            Text("$size dp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Slider(
                                value = size.toFloat(),
                                onValueChange = { size = it.roundToInt() },
                                onValueChangeFinished = { settings.iconSizeDp = size },
                                valueRange = 44f..76f,
                                steps = 7,
                            )
                        }
                    }
                    item {
                        SettingsCard {
                            var labels by remember { mutableStateOf(settings.showLabels) }
                            SettingToggle("显示图标名称", labels) { labels = it; settings.showLabels = it }
                        }
                    }
                }
                SettingsSection.APP_GRID -> {
                    item {
                        SettingsCard {
                            var dark by remember { mutableStateOf(settings.darkMode) }
                            SettingToggle("深色模式", dark) { dark = it; settings.darkMode = it }
                        }
                    }
                    item {
                        SettingsCard {
                            Text("类别栏", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "通讯 · 网络 · 游戏 · 媒体 · 工具 · 设置",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item {
                        SettingsCard {
                            Text("启动视图", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "最后一次打开的类别",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                SettingsSection.APPEARANCE -> {
                    item {
                        SettingsCard {
                            var dark by remember { mutableStateOf(settings.darkMode) }
                            SettingToggle("深色模式", dark) { dark = it; settings.darkMode = it }
                        }
                    }
                    item {
                        SettingsCard {
                            Text("启动器主题", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("跟随深色模式", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        SettingsCard {
                            Text("模糊效果", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("默认", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SettingsSection.GESTURES -> {
                    item {
                        SettingsCard {
                            Text("双击", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("无", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        SettingsCard {
                            Text("快捷键", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("未设置", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SettingsSection.WALLPAPER -> {
                    item {
                        SettingsCard {
                            Text("壁纸", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("使用系统壁纸", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SettingsSection.BACKUP -> {
                    item {
                        SettingsCard {
                            Text("备份", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("桌面设置保存在本机", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val base = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surface)
    val mod = if (onClick != null) base.clickable(onClick = onClick) else base
    Column(modifier = mod.padding(16.dp)) {
        content()
    }
}

@Composable
private fun SettingToggle(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
