package com.appcategories.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Smart Launcher 风格页面路由：
 * home(极简主页) ←上滑/点分类→ appGrid / search / settings
 */
@Composable
fun MainLauncher(settings: SettingsStore) {
    val context = LocalContext.current
    val store = remember { LauncherStore(context) }

    var rows by remember { mutableStateOf<List<AppRepository.Row>>(emptyList()) }
    var refreshTick by remember { mutableStateOf(0) }
    var page by remember { mutableStateOf(Page.HOME) }
    var gridCategory by remember { mutableStateOf(CategoryRules.ORDER.first()) }
    var folderMenuFor by remember { mutableStateOf<CategoryEntry?>(null) }
    var appMenuFor by remember { mutableStateOf<String?>(null) }
    var moveTarget by remember { mutableStateOf<String?>(null) }
    var editMenuFor by remember { mutableStateOf(false) }

    LaunchedEffect(refreshTick) {
        rows = AppRepository.loadApps(context, store.manualCategories(), store.hiddenApps())
    }

    val categories: List<CategoryEntry> = remember(rows) {
        buildCategoryEntries(rows, store.folderOrder())
    }
    val dockApps: List<AppRepository.Row> = remember(rows, store.dockApps()) {
        store.dockApps().mapNotNull { pkg -> rows.firstOrNull { it.packageName == pkg } }
    }

    when (page) {
        Page.HOME -> {
            SmartHomeScreen(
                categories = categories,
                dockApps = if (settings.dockEnabled) dockApps else emptyList(),
                showLabels = settings.showLabels,
                showBadge = settings.showBadge,
                onOpenCategory = { key ->
                    gridCategory = key
                    page = Page.GRID
                },
                onOpenGrid = {
                    gridCategory = if (settings.startView in CategoryRules.ORDER) settings.startView
                    else CategoryRules.ORDER.first()
                    page = Page.GRID
                },
                onSearch = { page = Page.SEARCH },
                onLongPressCategory = { entry -> folderMenuFor = entry },
                onLongPressHome = { editMenuFor = true },
                onLaunch = { pkg -> AppRepository.launch(context, pkg) },
                onSettings = { page = Page.SETTINGS },
            )
            BackHandler { /* 主页不退出 */ }
        }

        Page.GRID -> {
            val apps = remember(rows, gridCategory) {
                rows.filter { it.categoryKey == gridCategory }
            }
            BackHandler { page = Page.HOME }
            AppGridScreen(
                entries = categories,
                selectedKey = gridCategory,
                apps = apps,
                columns = settings.gridColumns,
                iconSizeDp = settings.iconSizeDp,
                showLabels = settings.showLabels,
                showCategoryBar = settings.categoryBar,
                onSelectCategory = { gridCategory = it },
                onLaunch = { pkg ->
                    AppRepository.launch(context, pkg)
                    if (settings.closeAfterLaunch) page = Page.HOME
                },
                onLongClick = { pkg -> appMenuFor = pkg },
                onBack = { page = Page.HOME },
                onSearch = { page = Page.SEARCH },
            )
        }

        Page.SEARCH -> {
            BackHandler { page = Page.HOME }
            SearchScreen(
                rows = rows,
                onBack = { page = Page.HOME },
                onLaunch = { pkg -> AppRepository.launch(context, pkg) },
            )
        }

        Page.SETTINGS -> {
            BackHandler { page = Page.HOME }
            SettingsScreen(
                settings = settings,
                onBack = { page = Page.HOME },
            )
        }
    }

    // 长按分类菜单
    folderMenuFor?.let { entry ->
        val index = categories.indexOfFirst { it.key == entry.key }
        CategoryMenu(
            onDismiss = { folderMenuFor = null },
            onOpen = { gridCategory = entry.key; page = Page.GRID; folderMenuFor = null },
            onMoveUp = {
                val order = categories.map { it.key }.toMutableList()
                if (index > 0) {
                    val k = order.removeAt(index)
                    order.add(index - 1, k)
                    store.setFolderOrder(order)
                }
                folderMenuFor = null
                refreshTick++
            },
            onMoveDown = {
                val order = categories.map { it.key }.toMutableList()
                if (index >= 0 && index < order.size - 1) {
                    val k = order.removeAt(index)
                    order.add(index + 1, k)
                    store.setFolderOrder(order)
                }
                folderMenuFor = null
                refreshTick++
            },
        )
    }

    // 长按应用菜单
    appMenuFor?.let { pkg ->
        AppMenu(
            onDismiss = { appMenuFor = null },
            onMoveToCategory = { moveTarget = pkg },
            onAppInfo = { AppRepository.appDetails(context, pkg); appMenuFor = null },
            onAddDock = { store.addDockApp(pkg); appMenuFor = null; refreshTick++ },
            onHide = { store.hideApp(pkg); appMenuFor = null; refreshTick++ },
        )
    }

    // 移动到分类弹窗
    moveTarget?.let { pkg ->
        MoveToCategoryDialog(
            appLabel = rows.firstOrNull { it.packageName == pkg }?.label ?: pkg,
            currentKey = rows.firstOrNull { it.packageName == pkg }?.categoryKey ?: "TOOLS",
            categories = CategoryRules.ORDER,
            onPick = { catKey ->
                store.setManualCategory(pkg, catKey)
                moveTarget = null
                appMenuFor = null
                refreshTick++
            },
            onDismiss = { moveTarget = null; appMenuFor = null },
        )
    }

    // 主页长按 = 编辑模式菜单
    if (editMenuFor) {
        EditMenuDialog(
            onDismiss = { editMenuFor = false },
            onAddIcon = { editMenuFor = false; page = Page.GRID },
            onWallpaper = { editMenuFor = false; page = Page.SETTINGS },
            onAppearance = { editMenuFor = false; page = Page.SETTINGS },
            onSettings = { editMenuFor = false; page = Page.SETTINGS },
        )
    }
}

enum class Page { HOME, GRID, SEARCH, SETTINGS }

/** 主页长按编辑菜单（Smart Launcher 的编辑模式入口）。 */
@Composable
private fun EditMenuDialog(
    onDismiss: () -> Unit,
    onAddIcon: () -> Unit,
    onWallpaper: () -> Unit,
    onAppearance: () -> Unit,
    onSettings: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(22.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "主页编辑",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                EditRow("添加图标", "进入应用网格选择应用", onAddIcon)
                EditRow("壁纸", "设置桌面壁纸", onWallpaper)
                EditRow("全局外观", "主题 / 图标 / 字体 / 动画", onAppearance)
                EditRow("显示所有设置", "打开完整设置页", onSettings)
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun EditRow(title: String, sub: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 把应用列表按 6 类聚合成分类展示模型（固定顺序，空分类也保留）。 */
private fun buildCategoryEntries(
    rows: List<AppRepository.Row>,
    customOrder: List<String>,
): List<CategoryEntry> {
    val order = customOrder.ifEmpty { CategoryRules.ORDER }
        .filter { it in CategoryRules.ORDER }
        .ifEmpty { CategoryRules.ORDER }
    val counts = rows.groupingBy { it.categoryKey }.eachCount()
    return order.map { key ->
        CategoryEntry(
            key = key,
            name = CategoryRules.nameOf(key),
            colorHex = LauncherModel.colorOf(key),
            count = counts[key] ?: 0,
        )
    }
}
