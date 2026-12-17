package com.appcategories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.appcategories.data.AppCategory
import com.appcategories.data.InstalledApp
import com.appcategories.ui.MainViewModel
import com.appcategories.ui.common.AppIcon
import com.appcategories.ui.theme.color
import com.appcategories.ui.theme.icon

/**
 * 功能 1 的人工确认页：
 * 自动给出建议分类 -> 用户逐个核对，勾选=归入该分类，取消=不归类 -> 点“应用”才真正写入。
 */
@Composable
fun ConfirmScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
) {
    val state by vm.confirm.collectAsStateWithLifecycle()
    var showConfirmDialog by remember { mutableStateOf(false) }

    val q = state.searchQuery.trim().lowercase()
    val filtered = remember(state.apps, state.searchQuery) {
        if (q.isEmpty()) state.apps
        else state.apps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }
    val selectedCount = state.choices.values.count { it != null }
    val allChecked = state.apps.isNotEmpty() && state.apps.all { state.choices[it.packageName] != null }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("确认分类", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "自动分类已给出建议，请核对后应用",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SurfaceChip(
                    text = if (allChecked) "全部取消" else "全部勾选",
                    onClick = { vm.toggleConfirmAll(!allChecked) },
                    primary = false,
                )
            }
        },
        bottomBar = {
            BottomApplyBar(
                total = state.apps.size,
                selected = selectedCount,
                onReset = { vm.resetConfirmToDefault() },
                onApply = { showConfirmDialog = true },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            TextField(
                value = state.searchQuery,
                onValueChange = { vm.setConfirmQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                placeholder = { Text("搜索应用名或包名") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "点击右侧分类可切换；取消勾选表示「不归入分类」；只影响本应用内的分类结果，不会改动桌面",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))

            if (state.loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("正在读取已安装应用…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("没有匹配的应用", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.packageName }) { item ->
                        ConfirmRow(
                            app = item,
                            chosen = state.choices[item.packageName],
                            icon = vm.iconFor(item),
                            onToggle = {
                                val cur = state.choices[item.packageName]
                                vm.toggleConfirmChoice(
                                    item.packageName,
                                    if (cur == null) state.defaultCategories[item.packageName] ?: AppCategory.UNSORTED else null,
                                )
                            },
                            onPickCategory = { cat ->
                                vm.toggleConfirmChoice(item.packageName, cat)
                            },
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val filteredConfirmed = state.choices.values.count { it != null }
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("确认应用分类结果？") },
            text = {
                Text(
                    "将保存 $filteredConfirmed 个应用的分类结果，其余 ${state.apps.size - filteredConfirmed} 个应用不归类。\n\n" +
                        "保存后：新安装的应用会自动按这套规则归位；你仍可随时在这里修改。"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    vm.applyConfirm { onBack() }
                }) { Text("确认应用", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("再看看") }
            },
        )
    }
}

@Composable
private fun ConfirmRow(
    app: InstalledApp,
    chosen: AppCategory?,
    icon: androidx.compose.ui.graphics.ImageBitmap?,
    onToggle: () -> Unit,
    onPickCategory: (AppCategory) -> Unit,
) {
    val checked = chosen != null
    var showPicker by remember(app.packageName) { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = if (checked) 1.5.dp else 1.dp,
                    color = if (checked) {
                        (chosen?.color ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(20.dp),
                )
                .clickable(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 勾选状态
            Icon(
                imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (checked) "已勾选" else "未勾选",
                tint = if (checked) (chosen?.color ?: MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(4.dp))
            AppIcon(app.label, icon, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    app.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            // 分类胶囊：点击展开分类选择
            SurfaceChipWithIcon(
                category = chosen,
                onClick = { showPicker = !showPicker },
            )
        }

        if (showPicker) {
            CategoryPickerGrid(
                current = chosen,
                onPick = { cat ->
                    onPickCategory(cat)
                    showPicker = false
                },
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun CategoryPickerGrid(
    current: AppCategory?,
    onPick: (AppCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val list = AppCategory.entries.filter { it != AppCategory.UNSORTED }
        for (row in list.chunked(4)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (cat in row) {
                    val active = current == cat
                    androidx.compose.material3.Surface(
                        onClick = { onPick(cat) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) cat.color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            Icon(cat.icon, contentDescription = null, tint = cat.color, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.height(3.dp))
                            Text(cat.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SurfaceChip(text: String, onClick: () -> Unit, primary: Boolean) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (primary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (primary) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun SurfaceChipWithIcon(
    category: AppCategory?,
    onClick: () -> Unit,
) {
    if (category == null) {
        androidx.compose.material3.Surface(
            onClick = onClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Text(
                "不归类",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    } else {
        androidx.compose.material3.Surface(
            onClick = onClick,
            shape = CircleShape,
            color = category.color.copy(alpha = 0.16f),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Icon(category.icon, contentDescription = null, tint = category.color, modifier = Modifier.size(14.dp))
                Text(
                    category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = category.color,
                )
                Icon(Icons.Filled.Check, contentDescription = null, tint = category.color, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
private fun BottomApplyBar(
    total: Int,
    selected: Int,
    onReset: () -> Unit,
    onApply: () -> Unit,
) {
    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("已确认 $selected / $total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "点「应用」后才生效",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            androidx.compose.material3.Surface(
                onClick = onReset,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    "重置建议",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
            androidx.compose.material3.Surface(
                onClick = onApply,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Text(
                    "应用",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}
