package com.appcategories.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Smart Launcher 风格的页面路由：
 * home(极简主页) <-上滑/点分类-> appGrid(应用网格) / search / settings
 */
@Composable
fun MainLauncher(settings: SettingsStore) {
    val context = LocalContext.current
    val store = remember { LauncherStore(context) }

    var rows by remember { mutableStateOf<List<AppRepository.Row>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableStateOf(0) }
    var page by remember { mutableStateOf(Page.HOME) }
    var gridCategory by remember { mutableStateOf(CategoryRules.ORDER.first()) }
    var folderMenuFor by remember { mutableStateOf<CategoryEntry?>(null) }
    var appMenuFor by remember { mutableStateOf<String?>(null) }
    var moveTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refreshTick) {
        rows = AppRepository.loadApps(context, store.manualCategories(), store.hiddenApps())
        loaded = true
    }

    val categories: List<CategoryEntry> = remember(rows) {
        buildCategoryEntries(rows, store.folderOrder())
    }

    when (page) {
        Page.HOME -> {
            SmartHomeScreen(
                categories = categories,
                onOpenCategory = { key ->
                    gridCategory = key
                    page = Page.GRID
                },
                onOpenGrid = {
                    gridCategory = CategoryRules.ORDER.first()
                    page = Page.GRID
                },
                onSearch = { page = Page.SEARCH },
                onLongPressCategory = { entry -> folderMenuFor = entry },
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
                onSelectCategory = { gridCategory = it },
                onLaunch = { pkg -> AppRepository.launch(context, pkg) },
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
            SettingsScreen(settings, onBack = { page = Page.HOME })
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
}

enum class Page { HOME, GRID, SEARCH, SETTINGS }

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
