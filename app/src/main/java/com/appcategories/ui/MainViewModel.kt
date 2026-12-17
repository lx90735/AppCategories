package com.appcategories.ui

import android.app.Application
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.appcategories.data.AppCacheStore
import com.appcategories.data.AppCategory
import com.appcategories.data.AppClassifier
import com.appcategories.data.AppOrganizer
import com.appcategories.data.AppSettings
import com.appcategories.data.AutoAssignmentStore
import com.appcategories.data.CategoryRuleGraph
import com.appcategories.data.ConfirmPlanner
import com.appcategories.data.InstalledApp
import com.appcategories.data.ManualAssignmentStore
import com.appcategories.data.PackageScanner
import com.appcategories.data.Reason
import com.appcategories.work.AutoClassifyEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppRow(
    val app: InstalledApp,
    val category: AppCategory,
    val reason: Reason,
    val isManual: Boolean,
)

data class CategoryGroup(
    val category: AppCategory,
    val apps: List<AppRow>,
)

data class HomeUiState(
    val loading: Boolean = true,
    val groups: List<CategoryGroup> = emptyList(),
    val totalApps: Int = 0,
    val classifiedCount: Int = 0,
    val categoryFilter: AppCategory? = null,
    val searchQuery: String = "",
    val lastScanAt: Long = 0L,
    val setupCompleted: Boolean = false,
    val autoClassifyEnabled: Boolean = true,
    val notifyOnAutoClassify: Boolean = true,
    val lastAutoEventAt: Long = 0L,
    val showGuide: Boolean = false,
    val snackbar: String? = null,
    val focusPackage: String? = null,
)

data class ConfirmUiState(
    val apps: List<InstalledApp> = emptyList(),
    val choices: Map<String, AppCategory?> = emptyMap(),
    val defaultCategories: Map<String, AppCategory> = emptyMap(),
    val searchQuery: String = "",
    val loading: Boolean = true,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val scanner = PackageScanner(app)
    private val cache = AppCacheStore(app)
    private val manualStore = ManualAssignmentStore(app)
    private val autoStore = AutoAssignmentStore(app)
    private val settings = AppSettings(app)

    private val _home = MutableStateFlow(HomeUiState())
    val home: StateFlow<HomeUiState> = _home.asStateFlow()

    private val _confirm = MutableStateFlow(ConfirmUiState())
    val confirm: StateFlow<ConfirmUiState> = _confirm.asStateFlow()

    private val iconCache = HashMap<String, ImageBitmap>()

    init {
        val cached = cache.load()
        if (cached != null && cached.apps.isNotEmpty()) {
            _home.update { it.copy(loading = false) }
            applySnapshot(cached)
        }
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _home.update { it.copy(loading = true) }
            val snapshot = withContext(Dispatchers.IO) {
                runCatching { scanner.scan().also { cache.save(it) } }
                    .onFailure { Log.w(TAG, "scan failed", it) }
                    .getOrNull()
            }
            if (snapshot != null) applySnapshot(snapshot)
            _home.update { it.copy(loading = false) }
        }
    }

    private fun applySnapshot(snapshot: PackageScanner.Snapshot) {
        val manual = manualStore.getAll()
        val auto = autoStore.getAll()
        val organized = AppOrganizer.organize(snapshot.apps, manual, auto)
        val groups = organized.entries
            .filter { it.value.isNotEmpty() }
            .sortedWith(
                compareByDescending<Map.Entry<AppCategory, List<AppOrganizer.Row>>> { it.value.size }
                    .thenBy { it.key.ordinal }
            )
            .map { (cat, rows) ->
                CategoryGroup(
                    category = cat,
                    apps = rows.map { r ->
                        AppRow(
                            app = r.app,
                            category = r.category,
                            reason = r.reason,
                            isManual = manual.containsKey(r.app.packageName),
                        )
                    },
                )
            }
        val classified = snapshot.apps.count { it.packageName in manual || it.packageName in auto }
        _home.update {
            it.copy(
                groups = groups,
                totalApps = snapshot.apps.size,
                classifiedCount = classified,
                lastScanAt = snapshot.createdAt,
                setupCompleted = settings.setupCompleted,
                autoClassifyEnabled = settings.autoClassifyEnabled,
                notifyOnAutoClassify = settings.notifyOnAutoClassify,
                lastAutoEventAt = autoStore.lastEventTime(),
            )
        }
    }

    // ---------------- 确认页 ----------------

    fun openConfirm() {
        viewModelScope.launch {
            _confirm.update { it.copy(loading = true) }
            val snapshot = withContext(Dispatchers.IO) {
                runCatching { scanner.scan().also { cache.save(it) } }.getOrNull()
            } ?: run {
                _confirm.update { it.copy(loading = false) }
                return@launch
            }
            val manual = manualStore.getAll()
            val auto = autoStore.getAll()
            val defaults = LinkedHashMap<String, AppCategory>()
            val choices = LinkedHashMap<String, AppCategory?>()
            for (a in snapshot.apps) {
                // 确认页默认建议：手工确认优先 -> 规则链；未命中的明确落到待确认桶
                val guess = manual[a.packageName]
                    ?: AppClassifier.classify(a, mapOf()).takeIf { it.reason != Reason.DEFAULT }?.category
                    ?: AppCategory.UNSORTED
                defaults[a.packageName] = guess
                choices[a.packageName] = guess
            }
            _confirm.update {
                ConfirmUiState(
                    apps = snapshot.apps,
                    choices = choices,
                    defaultCategories = defaults,
                    loading = false,
                )
            }
        }
    }

    fun setConfirmQuery(q: String) = _confirm.update { it.copy(searchQuery = q) }

    fun toggleConfirmChoice(packageName: String, category: AppCategory?) {
        _confirm.update { it.copy(choices = it.choices + (packageName to category)) }
    }

    fun toggleConfirmAll(checked: Boolean) {
        _confirm.update { state ->
            val newChoices = LinkedHashMap<String, AppCategory?>()
            for (a in state.apps) {
                newChoices[a.packageName] = if (checked) {
                    state.defaultCategories[a.packageName] ?: AppCategory.UNSORTED
                } else {
                    null
                }
            }
            state.copy(choices = newChoices)
        }
    }

    fun resetConfirmToDefault() {
        _confirm.update { it.copy(choices = it.defaultCategories) }
    }

    fun applyConfirm(onDone: () -> Unit) {
        val state = _confirm.value
        val plan = ConfirmPlanner.plan(state.apps, state.choices, state.defaultCategories)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                for (pkg in plan.removedAuto) {
                    manualStore.remove(pkg)
                    // 未勾选的包：只清自动记录，下一次扫描会重新落入「新应用·待确认」，不会留在待确认里消失
                    autoStore.remove(pkg)
                }
                manualStore.putAll(plan.confirmed)
                for ((pkg, cat) in plan.confirmed) {
                    val item = state.apps.firstOrNull { it.packageName == pkg } ?: continue
                    CategoryRuleGraph.record(pkg, item.label, cat)
                }
                settings.setupCompleted = true
                AutoClassifyEngine.reconcileAll(app)
            }
            refreshAll()
            onDone()
        }
    }

    // ---------------- 首页可见数据（搜索/分类筛选，纯客户端过滤） ----------------

    fun visible(state: HomeUiState = _home.value): List<CategoryGroup> {
        val q = state.searchQuery.trim().lowercase()
        var groups: List<CategoryGroup> = state.groups
        state.categoryFilter?.let { f -> groups = groups.filter { it.category == f } }
        if (q.isNotEmpty()) {
            groups = groups.mapNotNull { g ->
                val hitLabel = g.category.displayName.lowercase().contains(q)
                val rows = if (hitLabel) g.apps else g.apps.filter {
                    it.app.label.lowercase().contains(q) || it.app.packageName.lowercase().contains(q)
                }
                if (rows.isEmpty()) null else g.copy(apps = rows)
            }
        }
        return groups
    }

    // ---------------- 首页交互 ----------------

    fun setFilter(category: AppCategory?) = _home.update { it.copy(categoryFilter = category) }

    fun setSearch(q: String) = _home.update { it.copy(searchQuery = q) }

    fun reassign(packageName: String, category: AppCategory) {
        viewModelScope.launch {
            manualStore.put(packageName, category)
            autoStore.remove(packageName)
            refreshAll()
        }
    }

    fun restoreAuto(packageName: String) {
        viewModelScope.launch {
            manualStore.remove(packageName)
            autoStore.remove(packageName)
            refreshAll()
        }
    }

    /** 从待确认桶里把应用移除（不再自动归类，等同于不归类）。 */
    fun ignoreApp(packageName: String) {
        viewModelScope.launch {
            manualStore.remove(packageName)
            autoStore.remove(packageName)
            refreshAll()
        }
    }

    fun launchApp(packageName: String) {
        val intent = app.packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            _home.update { it.copy(snackbar = "无法启动该应用") }
            return
        }
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
        } catch (t: Throwable) {
            _home.update { it.copy(snackbar = "无法启动该应用") }
        }
    }

    fun appDetails(packageName: String) {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
    }

    // ---------------- 设置 ----------------

    fun setAutoClassify(enabled: Boolean) {
        settings.autoClassifyEnabled = enabled
        if (enabled) {
            viewModelScope.launch(Dispatchers.IO) { AutoClassifyEngine.reconcileAll(app) }
        }
        refreshAll()
    }

    fun setNotify(enabled: Boolean) {
        settings.notifyOnAutoClassify = enabled
        refreshAll()
    }

    fun showGuide(show: Boolean) = _home.update { it.copy(showGuide = show) }

    fun setFocusPackage(pkg: String?) = _home.update { it.copy(focusPackage = pkg) }

    fun clearSnackbar() = _home.update { it.copy(snackbar = null) }

    fun iconFor(app: InstalledApp): ImageBitmap? {
        val bytes = app.iconBytes ?: return null
        iconCache[app.packageName]?.let { return it }
        val bmp = runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        if (bmp != null) iconCache[app.packageName] = bmp
        return bmp
    }

    /** 清空全部人工确认与自动归类记录，恢复初始状态（危险操作：需用户在对话框二次确认）。 */
    fun resetAllData(onDone: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                ManualAssignmentStore.clear(app)
                AutoAssignmentStore.clear(app)
                CategoryRuleGraph.clear()
                settings.setupCompleted = false
            }
            refreshAll()
            onDone()
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}
