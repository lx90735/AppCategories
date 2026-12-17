package com.appcategories.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings = remember { SettingsStore(this) }
            val scheme = if (settings.darkMode) {
                darkColorScheme(
                    primary = Color(0xFF3B82F6),
                    background = Color(0xFF0B1220),
                    surface = Color(0xFF111A2E),
                    onSurface = Color(0xFFE6ECF5),
                    onSurfaceVariant = Color(0xFF93A1B8),
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF2563EB),
                    background = Color(0xFFF4F6FA),
                    surface = Color(0xFFFFFFFF),
                    onSurface = Color(0xFF0F172A),
                    onSurfaceVariant = Color(0xFF64748B),
                )
            }
            MaterialTheme(colorScheme = scheme) {
                DesktopScreen(settings)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopScreen(settings: SettingsStore) {
    val context = LocalContext.current
    val store = remember { LauncherStore(context) }

    var rows by remember { mutableStateOf<List<AppRepository.Row>>(emptyList()) }
    var folders by remember { mutableStateOf<List<FolderItem>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var openFolder by remember { mutableStateOf<FolderItem?>(null) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var moveTarget by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableStateOf(0) }

    LaunchedEffect(refreshTick) {
        rows = AppRepository.loadApps(context, store.manualCategories(), store.hiddenApps())
        folders = LauncherModel.folders(
            rows.map { it.toItem() },
            store.folderOrder().ifEmpty { CategoryRules.ORDER },
        )
        loaded = true
    }

    if (settingsOpen) {
        SettingsScreen(settings, onBack = { settingsOpen = false })
        return
    }

    if (searching) {
        SearchScreen(
            rows = rows,
            onBack = { searching = false },
            onLaunch = { pkg -> AppRepository.launch(context, pkg) },
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            Spacer(Modifier.height(topInset + 6.dp))

            // 顶部栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "应用分类桌面",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "${rows.size} 个应用 · ${folders.size} 个分类",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { searching = true }) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "搜索",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { settingsOpen = true }) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "设置",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (!loaded) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("正在读取应用…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.gridColumns),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(folders, key = { it.key }) { folder ->
                        FolderGridIcon(
                            folder = folder,
                            iconSizeDp = settings.iconSizeDp,
                            showLabel = settings.showLabels,
                            onClick = { openFolder = folder },
                            onLongClick = { menuFor = folder.key },
                        )
                    }
                }

                DockBar(
                    dockRows = store.dockApps().mapNotNull { pkg ->
                        rows.firstOrNull { it.packageName == pkg }
                    },
                    onLaunch = { pkg -> AppRepository.launch(context, pkg) },
                    onRemove = { pkg -> store.removeDockApp(pkg); refreshTick++ },
                )
            }
        }

        // 文件夹浮层
        openFolder?.let { folder ->
            BackHandler { openFolder = null }
            FolderOverlay(
                folder = folder,
                rows = rows,
                onClose = { openFolder = null },
                onLaunch = { pkg -> AppRepository.launch(context, pkg) },
                onLongClick = { pkg -> menuFor = pkg },
            )
        }

        // 长按菜单：分类 or 应用
        menuFor?.let { key ->
            val folder = folders.firstOrNull { it.key == key }
            if (folder != null) {
                CategoryMenu(
                    onDismiss = { menuFor = null },
                    onOpen = { openFolder = folder; menuFor = null },
                    onMoveUp = {
                        val order = folders.map { it.key }.toMutableList()
                        val i = order.indexOf(key)
                        if (i > 0) {
                            order.removeAt(i)
                            order.add(i - 1, key)
                            store.setFolderOrder(order)
                        }
                        menuFor = null
                        refreshTick++
                    },
                    onMoveDown = {
                        val order = folders.map { it.key }.toMutableList()
                        val i = order.indexOf(key)
                        if (i >= 0 && i < order.size - 1) {
                            order.removeAt(i)
                            order.add(i + 1, key)
                            store.setFolderOrder(order)
                        }
                        menuFor = null
                        refreshTick++
                    },
                )
            } else {
                AppMenu(
                    onDismiss = { menuFor = null },
                    onMoveToCategory = { moveTarget = key },
                    onAppInfo = { AppRepository.appDetails(context, key); menuFor = null },
                    onAddDock = { store.addDockApp(key); menuFor = null; openFolder = null; refreshTick++ },
                    onHide = { store.hideApp(key); menuFor = null; openFolder = null; refreshTick++ },
                )
            }
        }

        // 移动到分类弹窗
        moveTarget?.let { pkg ->
            MoveToCategoryDialog(
                appLabel = rows.firstOrNull { it.packageName == pkg }?.label ?: pkg,
                currentKey = rows.firstOrNull { it.packageName == pkg }?.categoryKey ?: "UNSORTED",
                categories = CategoryRules.ORDER,
                onPick = { catKey ->
                    store.setManualCategory(pkg, catKey)
                    moveTarget = null
                    menuFor = null
                    openFolder = null
                    refreshTick++
                },
                onDismiss = { moveTarget = null; menuFor = null },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderGridIcon(
    folder: FolderItem,
    iconSizeDp: Int,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(folder.colorHex).copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                folder.label.take(1),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(folder.colorHex),
            )
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                folder.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${folder.apps.size} 个",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockBar(
    dockRows: List<AppRepository.Row>,
    onLaunch: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    if (dockRows.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (row in dockRows.take(LauncherStore.MAX_DOCK)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.combinedClickable(
                    onClick = { onLaunch(row.packageName) },
                    onLongClick = { onRemove(row.packageName) },
                ),
            ) {
                AppIcon(row.icon, row.label, sizeDp = 48)
            }
        }
    }
}

@Composable
private fun AppIcon(icon: android.graphics.Bitmap?, label: String, sizeDp: Int = 48) {
    if (icon != null) {
        androidx.compose.foundation.Image(
            bitmap = icon.asImageBitmap(),
            contentDescription = label,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape((sizeDp / 4).dp)),
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape((sizeDp / 4).dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderOverlay(
    folder: FolderItem,
    rows: List<AppRepository.Row>,
    onClose: () -> Unit,
    onLaunch: (String) -> Unit,
    onLongClick: (String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
            .clickable(onClick = onClose),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 36.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
                .clickable(enabled = false) {},
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(folder.colorHex)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(folder.label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        folder.label,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "${folder.apps.size} 个应用",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Text(
                        "关闭",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(folder.apps, key = { it.packageName }) { app ->
                    val row = rows.firstOrNull { it.packageName == app.packageName }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .combinedClickable(
                                onClick = { onLaunch(app.packageName) },
                                onLongClick = { onLongClick(app.packageName) },
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(row?.icon, app.label, sizeDp = 44)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

private fun AppRepository.Row.toItem(): AppItem = AppItem(
    packageName = packageName,
    label = label,
    categoryName = categoryName,
    categoryKey = categoryKey,
    isUserApp = isUserApp,
)
