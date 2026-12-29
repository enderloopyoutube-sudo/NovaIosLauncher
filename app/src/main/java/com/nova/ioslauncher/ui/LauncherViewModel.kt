package com.nova.ioslauncher.ui

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nova.ioslauncher.NovaLauncherApp
import com.nova.ioslauncher.data.AppUsageEntity
import com.nova.ioslauncher.data.HiddenAppEntity
import com.nova.ioslauncher.data.HomeItemEntity
import com.nova.ioslauncher.data.PlacedWidgetEntity
import com.nova.ioslauncher.domain.BatterySnapshot
import com.nova.ioslauncher.domain.BuiltInWidgetType
import com.nova.ioslauncher.domain.HomeAppItem
import com.nova.ioslauncher.domain.HomeFolderData
import com.nova.ioslauncher.domain.InstalledApp
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.MediaSnapshot
import com.nova.ioslauncher.domain.NovaBackupBundle
import com.nova.ioslauncher.domain.NotificationPreview
import com.nova.ioslauncher.domain.PlacedWidget
import com.nova.ioslauncher.domain.WidgetSize
import com.nova.ioslauncher.services.NovaNotificationListenerService
import com.nova.ioslauncher.services.SystemControlHelper
import com.nova.ioslauncher.services.SystemReceivers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

sealed class HomeGridEntry(val id: String, val page: Int, val orderIndex: Int) {
    class App(
        id: String,
        val packageName: String,
        page: Int,
        orderIndex: Int
    ) : HomeGridEntry(id, page, orderIndex)

    class Folder(
        val folder: HomeFolderData
    ) : HomeGridEntry(folder.id, folder.page, folder.orderIndex)
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NovaLauncherApp
    private val db = app.database
    private val prefsRepo = app.preferencesRepository
    val appRepo = app.appRepository
    val systemControls = SystemControlHelper(application)

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val preferences: StateFlow<LauncherPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherPreferences())

    private val _installedAppsRaw = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = combine(
        _installedAppsRaw,
        db.appUsageDao().observeAll(),
        db.hiddenAppDao().observeAll()
    ) { apps, usageList, hiddenList ->
        val usageMap = usageList.associateBy { it.packageName }
        val hiddenSet = hiddenList.map { it.packageName }.toSet()
        apps
            .filterNot { it.packageName in hiddenSet }
            .map { info ->
                val usage = usageMap[info.packageName]
                info.copy(
                    lastUsedTimestamp = usage?.lastLaunchedAt ?: 0L,
                    launchCount = usage?.launchCount ?: 0
                )
            }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allInstalledIncludingHidden: StateFlow<List<InstalledApp>> = _installedAppsRaw.asStateFlow()

    val hiddenPackages: StateFlow<Set<String>> = db.hiddenAppDao().observeAll()
        .combine(_installedAppsRaw) { hidden, _ -> hidden.map { it.packageName }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val homeItems: StateFlow<List<HomeGridEntry>> = db.homeItemDao().observeAll()
        .combine(_installedAppsRaw) { entities, apps ->
            val installedSet = apps.map { it.packageName }.toSet()
            entities
                .filter { it.itemType != "DOCK" }
                .mapNotNull { entity ->
                    when (entity.itemType) {
                        "APP" -> {
                            val pkg = entity.packageName ?: return@mapNotNull null
                            if (installedSet.isNotEmpty() && pkg !in installedSet) return@mapNotNull null
                            HomeGridEntry.App(entity.id, pkg, entity.page, entity.orderIndex)
                        }
                        "FOLDER" -> {
                            val pkgs = entity.folderAppsJson?.let {
                                runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
                            }.orEmpty().filter { installedSet.isEmpty() || it in installedSet }
                            HomeGridEntry.Folder(
                                HomeFolderData(
                                    id = entity.id,
                                    name = entity.folderName ?: "Folder",
                                    page = entity.page,
                                    orderIndex = entity.orderIndex,
                                    apps = pkgs
                                )
                            )
                        }
                        else -> null
                    }
                }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val dockPackages: StateFlow<List<String>> = db.homeItemDao().observeAll()
        .combine(_installedAppsRaw) { entities, apps ->
            val installedSet = apps.map { it.packageName }.toSet()
            entities
                .filter { it.itemType == "DOCK" }
                .sortedBy { it.orderIndex }
                .mapNotNull { it.packageName }
                .filter { installedSet.isEmpty() || it in installedSet }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val widgets: StateFlow<List<PlacedWidget>> = db.widgetDao().observeAll()
        .combine(preferences) { entities, _ ->
            entities.map { entity ->
                PlacedWidget(
                    id = entity.id,
                    type = entity.builtInType?.let { runCatching { BuiltInWidgetType.valueOf(it) }.getOrNull() },
                    appWidgetId = entity.appWidgetId,
                    label = entity.label,
                    page = entity.page,
                    orderIndex = entity.orderIndex,
                    size = runCatching { WidgetSize.valueOf(entity.sizeName) }.getOrDefault(WidgetSize.WIDE)
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val notifications: StateFlow<List<NotificationPreview>> = NovaNotificationListenerService.notifications
    val badgeCounts: StateFlow<Map<String, Int>> = NovaNotificationListenerService.badgeCounts

    private val _battery = MutableStateFlow(BatterySnapshot())
    val battery: StateFlow<BatterySnapshot> = _battery.asStateFlow()

    private val _media = MutableStateFlow(MediaSnapshot())
    val media: StateFlow<MediaSnapshot> = _media.asStateFlow()

    private val _flashlightOn = MutableStateFlow(false)
    val flashlightOn: StateFlow<Boolean> = _flashlightOn.asStateFlow()

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        refreshAppsAndSeedIfNeeded()
        refreshBattery()
        refreshDefaultLauncherStatus()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun refreshDefaultLauncherStatus() {
        _isDefaultLauncher.value = appRepo.isDefaultLauncher()
    }

    fun refreshBattery(intent: Intent? = null) {
        val batteryIntent = intent ?: app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        _battery.value = SystemReceivers.readBatterySnapshot(batteryIntent)
        _media.value = _media.value.copy(
            isPlaying = systemControls.isMusicActive(),
            title = if (systemControls.isMusicActive()) "Audio Playing" else "Nothing Playing"
        )
    }

    fun refreshAppsAndSeedIfNeeded(changedPackage: String? = null) {
        viewModelScope.launch {
            if (changedPackage != null) {
                appRepo.evictIcon(changedPackage)
            }
            val apps = appRepo.loadInstalledApps()
            _installedAppsRaw.value = apps
            seedDefaultsIfEmpty(apps)
        }
    }

    private suspend fun seedDefaultsIfEmpty(apps: List<InstalledApp>) = withContext(Dispatchers.IO) {
        val existingHome = db.homeItemDao().getAll()
        if (existingHome.isEmpty() && apps.isNotEmpty()) {
            val dockPreferred = apps.take(4)
            val dockEntities = dockPreferred.mapIndexed { index, appInfo ->
                HomeItemEntity(
                    id = "dock_${appInfo.packageName}",
                    itemType = "DOCK",
                    packageName = appInfo.packageName,
                    page = -1,
                    orderIndex = index
                )
            }
            val remaining = apps.drop(4).take(24)
            val perPage = 12
            val homeEntities = remaining.mapIndexed { index, appInfo ->
                HomeItemEntity(
                    id = "app_${appInfo.packageName}",
                    itemType = "APP",
                    packageName = appInfo.packageName,
                    page = index / perPage,
                    orderIndex = index % perPage
                )
            }
            db.homeItemDao().upsertAll(dockEntities + homeEntities)
        }

        val existingWidgets = db.widgetDao().getAll()
        if (existingWidgets.isEmpty()) {
            db.widgetDao().upsertAll(
                listOf(
                    PlacedWidgetEntity(
                        id = "widget_clock_default",
                        builtInType = BuiltInWidgetType.CLOCK.name,
                        label = "Clock",
                        page = 0,
                        orderIndex = 0,
                        sizeName = WidgetSize.SMALL.name
                    ),
                    PlacedWidgetEntity(
                        id = "widget_weather_default",
                        builtInType = BuiltInWidgetType.WEATHER.name,
                        label = "Weather",
                        page = 0,
                        orderIndex = 1,
                        sizeName = WidgetSize.SMALL.name
                    ),
                    PlacedWidgetEntity(
                        id = "widget_battery_default",
                        builtInType = BuiltInWidgetType.BATTERY.name,
                        label = "Battery",
                        page = 0,
                        orderIndex = 2,
                        sizeName = WidgetSize.SMALL.name
                    ),
                    PlacedWidgetEntity(
                        id = "widget_calendar_default",
                        builtInType = BuiltInWidgetType.CALENDAR.name,
                        label = "Calendar",
                        page = 0,
                        orderIndex = 3,
                        sizeName = WidgetSize.SMALL.name
                    )
                )
            )
        }
    }

    fun launchApp(packageName: String, activityName: String? = null) {
        val launched = appRepo.launchApp(packageName, activityName)
        if (launched) {
            viewModelScope.launch(Dispatchers.IO) {
                val prev = db.appUsageDao().getByPackage(packageName)
                db.appUsageDao().upsert(
                    AppUsageEntity(
                        packageName = packageName,
                        launchCount = (prev?.launchCount ?: 0) + 1,
                        lastLaunchedAt = System.currentTimeMillis()
                    )
                )
            }
        } else {
            _statusMessage.value = "Unable to open this app"
        }
    }

    fun updatePreferences(transform: (LauncherPreferences) -> LauncherPreferences) {
        viewModelScope.launch {
            prefsRepo.update(transform)
        }
    }

    fun toggleFlashlight() {
        val target = !_flashlightOn.value
        if (systemControls.setFlashlight(target)) {
            _flashlightOn.value = target
        } else {
            _statusMessage.value = if (systemControls.hasFlashlight()) {
                "Camera permission or flashlight access unavailable"
            } else {
                "No flashlight detected on this device"
            }
        }
    }

    fun addAppToHome(packageName: String, page: Int = 0) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.homeItemDao().getAll().filter { it.itemType != "DOCK" && it.page == page }
            val nextIndex = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
            db.homeItemDao().upsert(
                HomeItemEntity(
                    id = "app_${packageName}",
                    itemType = "APP",
                    packageName = packageName,
                    page = page,
                    orderIndex = nextIndex
                )
            )
            _statusMessage.value = "Added to Home Screen"
        }
    }

    fun removeFromHome(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            db.homeItemDao().deleteById(id)
        }
    }

    fun swapHomeItems(fromId: String, toId: String) {
        if (fromId == toId) return
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.homeItemDao().getAll()
            val from = all.firstOrNull { it.id == fromId } ?: return@launch
            val to = all.firstOrNull { it.id == toId } ?: return@launch
            db.homeItemDao().upsertAll(
                listOf(
                    from.copy(page = to.page, orderIndex = to.orderIndex),
                    to.copy(page = from.page, orderIndex = from.orderIndex)
                )
            )
        }
    }

    fun createFolderFromApps(sourceId: String, targetId: String, name: String = "Folder") {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.homeItemDao().getAll()
            val src = all.firstOrNull { it.id == sourceId } ?: return@launch
            val dst = all.firstOrNull { it.id == targetId } ?: return@launch
            if (src.itemType != "APP") return@launch
            val srcPkg = src.packageName ?: return@launch

            if (dst.itemType == "FOLDER") {
                val existing = dst.folderAppsJson?.let {
                    runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
                }.orEmpty()
                val updated = (existing + srcPkg).distinct()
                db.homeItemDao().upsert(dst.copy(folderAppsJson = json.encodeToString(updated)))
                db.homeItemDao().deleteById(src.id)
            } else if (dst.itemType == "APP") {
                val dstPkg = dst.packageName ?: return@launch
                val folderId = "folder_${UUID.randomUUID().toString().take(8)}"
                db.homeItemDao().upsert(
                    HomeItemEntity(
                        id = folderId,
                        itemType = "FOLDER",
                        folderName = name,
                        folderAppsJson = json.encodeToString(listOf(dstPkg, srcPkg)),
                        page = dst.page,
                        orderIndex = dst.orderIndex
                    )
                )
                db.homeItemDao().deleteById(src.id)
                db.homeItemDao().deleteById(dst.id)
            }
        }
    }

    fun createEmptyFolder(page: Int = 0, name: String = "New Folder") {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.homeItemDao().getAll().filter { it.itemType != "DOCK" && it.page == page }
            val nextIndex = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
            val folderId = "folder_${UUID.randomUUID().toString().take(8)}"
            db.homeItemDao().upsert(
                HomeItemEntity(
                    id = folderId,
                    itemType = "FOLDER",
                    folderName = name,
                    folderAppsJson = json.encodeToString(emptyList<String>()),
                    page = page,
                    orderIndex = nextIndex
                )
            )
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.homeItemDao().getAll()
            val folder = all.firstOrNull { it.id == folderId && it.itemType == "FOLDER" } ?: return@launch
            db.homeItemDao().upsert(folder.copy(folderName = newName.trim().ifEmpty { "Folder" }))
        }
    }

    fun addAppToFolder(folderId: String, packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.homeItemDao().getAll()
            val folder = all.firstOrNull { it.id == folderId && it.itemType == "FOLDER" } ?: return@launch
            val existing = folder.folderAppsJson?.let {
                runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
            }.orEmpty()
            db.homeItemDao().upsert(
                folder.copy(folderAppsJson = json.encodeToString((existing + packageName).distinct()))
            )
        }
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.homeItemDao().getAll()
            val folder = all.firstOrNull { it.id == folderId && it.itemType == "FOLDER" } ?: return@launch
            val existing = folder.folderAppsJson?.let {
                runCatching { json.decodeFromString<List<String>>(it) }.getOrNull()
            }.orEmpty().filterNot { it == packageName }
            if (existing.isEmpty()) {
                db.homeItemDao().deleteById(folderId)
            } else {
                db.homeItemDao().upsert(folder.copy(folderAppsJson = json.encodeToString(existing)))
            }
        }
    }

    fun updateDock(packageName: String, add: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDock = db.homeItemDao().getAll().filter { it.itemType == "DOCK" }
            if (add) {
                val maxSize = preferences.value.dockSize.coerceIn(4, 5)
                if (currentDock.any { it.packageName == packageName }) return@launch
                if (currentDock.size >= maxSize) {
                    _statusMessage.value = "Dock is full ($maxSize apps max)"
                    return@launch
                }
                db.homeItemDao().upsert(
                    HomeItemEntity(
                        id = "dock_$packageName",
                        itemType = "DOCK",
                        packageName = packageName,
                        page = -1,
                        orderIndex = (currentDock.maxOfOrNull { it.orderIndex } ?: -1) + 1
                    )
                )
            } else {
                db.homeItemDao().deleteById("dock_$packageName")
            }
        }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (hidden) {
                db.hiddenAppDao().hide(HiddenAppEntity(packageName))
                _statusMessage.value = "App hidden (restore in App Drawer settings)"
            } else {
                db.hiddenAppDao().unhide(packageName)
            }
        }
    }

    fun addBuiltInWidget(type: BuiltInWidgetType, size: WidgetSize = WidgetSize.SMALL) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.widgetDao().getAll()
            val nextIndex = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
            db.widgetDao().upsert(
                PlacedWidgetEntity(
                    id = "widget_${type.name.lowercase()}_${UUID.randomUUID().toString().take(6)}",
                    builtInType = type.name,
                    label = type.label,
                    page = 0,
                    orderIndex = nextIndex,
                    sizeName = size.name
                )
            )
            _statusMessage.value = "${type.label} widget added"
        }
    }

    fun addAppWidget(appWidgetId: Int, label: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.widgetDao().getAll()
            val nextIndex = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
            db.widgetDao().upsert(
                PlacedWidgetEntity(
                    id = "appwidget_$appWidgetId",
                    appWidgetId = appWidgetId,
                    label = label,
                    page = 0,
                    orderIndex = nextIndex,
                    sizeName = WidgetSize.WIDE.name
                )
            )
            _statusMessage.value = "Added $label widget"
        }
    }

    fun cycleWidgetSize(widgetId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.widgetDao().getAll().firstOrNull { it.id == widgetId } ?: return@launch
            val values = WidgetSize.entries
            val curIdx = values.indexOfFirst { it.name == current.sizeName }.coerceAtLeast(0)
            val nextSize = values[(curIdx + 1) % values.size]
            db.widgetDao().upsert(current.copy(sizeName = nextSize.name))
        }
    }

    fun removeWidget(widgetId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            db.widgetDao().deleteById(widgetId)
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch(Dispatchers.IO) {
            db.homeItemDao().clearAll()
            db.widgetDao().clearAll()
            seedDefaultsIfEmpty(_installedAppsRaw.value)
            _statusMessage.value = "Home layout reset to defaults"
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.preferencesFlow.first()
        val items = db.homeItemDao().getAll()
        val homeApps = items.filter { it.itemType == "APP" && it.packageName != null }.map {
            HomeAppItem(it.packageName!!, it.page, it.orderIndex)
        }
        val folders = items.filter { it.itemType == "FOLDER" }.map {
            val pkgs = it.folderAppsJson?.let { raw ->
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
            }.orEmpty()
            HomeFolderData(it.id, it.folderName ?: "Folder", it.page, it.orderIndex, pkgs)
        }
        val dock = items.filter { it.itemType == "DOCK" && it.packageName != null }
            .sortedBy { it.orderIndex }
            .map { it.packageName!! }
        val widgetEntities = db.widgetDao().getAll().map {
            PlacedWidget(
                id = it.id,
                type = it.builtInType?.let { t -> runCatching { BuiltInWidgetType.valueOf(t) }.getOrNull() },
                appWidgetId = it.appWidgetId,
                label = it.label,
                page = it.page,
                orderIndex = it.orderIndex,
                size = runCatching { WidgetSize.valueOf(it.sizeName) }.getOrDefault(WidgetSize.WIDE)
            )
        }
        val hidden = db.hiddenAppDao().getAll().map { it.packageName }
        json.encodeToString(
            NovaBackupBundle(
                preferences = prefs,
                homeApps = homeApps,
                folders = folders,
                dockPackages = dock,
                widgets = widgetEntities,
                hiddenPackages = hidden
            )
        )
    }

    suspend fun importBackupJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bundle = json.decodeFromString<NovaBackupBundle>(rawJson)
            prefsRepo.replaceAll(bundle.preferences)
            db.homeItemDao().clearAll()
            val entities = mutableListOf<HomeItemEntity>()
            bundle.homeApps.forEach {
                entities.add(
                    HomeItemEntity(
                        id = "app_${it.packageName}",
                        itemType = "APP",
                        packageName = it.packageName,
                        page = it.page,
                        orderIndex = it.orderIndex
                    )
                )
            }
            bundle.folders.forEach {
                entities.add(
                    HomeItemEntity(
                        id = it.id,
                        itemType = "FOLDER",
                        folderName = it.name,
                        folderAppsJson = json.encodeToString(it.apps),
                        page = it.page,
                        orderIndex = it.orderIndex
                    )
                )
            }
            bundle.dockPackages.forEachIndexed { idx, pkg ->
                entities.add(
                    HomeItemEntity(
                        id = "dock_$pkg",
                        itemType = "DOCK",
                        packageName = pkg,
                        page = -1,
                        orderIndex = idx
                    )
                )
            }
            db.homeItemDao().upsertAll(entities)

            db.widgetDao().clearAll()
            db.widgetDao().upsertAll(
                bundle.widgets.map {
                    PlacedWidgetEntity(
                        id = it.id,
                        builtInType = it.type?.name,
                        appWidgetId = it.appWidgetId,
                        label = it.label,
                        page = it.page,
                        orderIndex = it.orderIndex,
                        sizeName = it.size.name
                    )
                }
            )

            db.hiddenAppDao().clearAll()
            bundle.hiddenPackages.forEach { db.hiddenAppDao().hide(HiddenAppEntity(it)) }
            _statusMessage.value = "Backup restored successfully"
        }
    }
}
