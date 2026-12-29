package com.nova.ioslauncher.home

import android.appwidget.AppWidgetHost
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nova.ioslauncher.domain.BatterySnapshot
import com.nova.ioslauncher.domain.BuiltInWidgetType
import com.nova.ioslauncher.domain.GestureAction
import com.nova.ioslauncher.domain.HomeFolderData
import com.nova.ioslauncher.domain.InstalledApp
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.MediaSnapshot
import com.nova.ioslauncher.domain.PlacedWidget
import com.nova.ioslauncher.domain.WidgetSize
import com.nova.ioslauncher.services.SystemControlHelper
import com.nova.ioslauncher.ui.AppIconImage
import com.nova.ioslauncher.ui.BouncyIconSlot
import com.nova.ioslauncher.ui.HomeGridEntry
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.ui.LocalNovaGlass
import com.nova.ioslauncher.wallpaper.ProceduralWallpaperView
import com.nova.ioslauncher.wallpaper.WallpaperCatalog
import com.nova.ioslauncher.widgets.NovaWidgetCard
import kotlin.math.max

@Composable
fun HomeScreen(
    installedApps: List<InstalledApp>,
    homeItems: List<HomeGridEntry>,
    dockPackages: List<String>,
    widgets: List<PlacedWidget>,
    preferences: LauncherPreferences,
    battery: BatterySnapshot,
    media: MediaSnapshot,
    badgeCounts: Map<String, Int>,
    systemControls: SystemControlHelper,
    appWidgetHost: AppWidgetHost?,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallpaperStudio: () -> Unit,
    onOpenLockScreenPreview: () -> Unit,
    onTriggerGesture: (GestureAction) -> Unit,
    onAddAppToHome: (String, Int) -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onSwapHomeItems: (String, String) -> Unit,
    onCreateFolderFromApps: (String, String) -> Unit,
    onCreateEmptyFolder: (Int) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onRemoveAppFromFolder: (String, String) -> Unit,
    onToggleDock: (String, Boolean) -> Unit,
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onAddBuiltInWidget: (BuiltInWidgetType, WidgetSize) -> Unit,
    onRequestAndroidWidget: () -> Unit,
    onCycleWidgetSize: (String) -> Unit,
    onRemoveWidget: (String) -> Unit
) {
    val glass = LocalNovaGlass.current
    val appMap = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val cols = preferences.gridColumns.coerceIn(3, 6)
    val maxPage = remember(homeItems) { max(1, (homeItems.maxOfOrNull { it.page } ?: 0) + 1) }
    val pageCount = max(2, maxPage)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

    var dragSourceId by remember { mutableStateOf<String?>(null) }
    var openFolder by remember { mutableStateOf<HomeFolderData?>(null) }
    var showAddWidgetSheet by remember { mutableStateOf(false) }
    var showHomeMenu by remember { mutableStateOf(false) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val wallpaperDesign = remember(preferences.selectedWallpaperId) {
        WallpaperCatalog.findById(preferences.selectedWallpaperId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(preferences.doubleTapAction) {
                detectTapGestures(
                    onDoubleTap = { onTriggerGesture(preferences.doubleTapAction) },
                    onLongPress = { showHomeMenu = true }
                )
            }
            .pointerInput(preferences.swipeUpAction, preferences.swipeDownAction) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onVerticalDrag = { _, dragAmount -> dragAccumulator += dragAmount },
                    onDragEnd = {
                        when {
                            dragAccumulator < -90f -> onTriggerGesture(preferences.swipeUpAction)
                            dragAccumulator > 90f -> onTriggerGesture(preferences.swipeDownAction)
                        }
                        dragAccumulator = 0f
                    }
                )
            }
    ) {
        // Built-in Liquid Glass procedural wallpaper (when not using live Android system wallpaper)
        if (!preferences.useSystemWallpaper) {
            ProceduralWallpaperView(design = wallpaperDesign, modifier = Modifier.fillMaxSize())
            // Subtle bottom scrim for icon legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.14f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.28f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Utility Bar (Quick Control Center, Wallpaper, Settings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPanel(
                    shape = CircleShape,
                    modifier = Modifier.clickable { onOpenLockScreenPreview() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock Screen Preview",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nova",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPillIconButton(
                        icon = Icons.Rounded.Widgets,
                        contentDescription = "Add Widgets",
                        onClick = { showAddWidgetSheet = true }
                    )
                    GlassPillIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Control Center",
                        onClick = onOpenControlCenter
                    )
                    GlassPillIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings
                    )
                }
            }

            // Reorder banner when drag-swap mode is active
            AnimatedVisibility(visible = dragSourceId != null) {
                LiquidGlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    tintColor = glass.accent.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tap another icon to swap or group into a folder",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { dragSourceId = null }) {
                            Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Main Swipeable Home Pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageItems = homeItems
                    .filter { it.page == page }
                    .sortedBy { it.orderIndex }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp)
                ) {
                    // Widgets Section on Page 0
                    if (page == 0 && preferences.showWidgetsOnHome && widgets.isNotEmpty()) {
                        WidgetGridSection(
                            widgets = widgets,
                            preferences = preferences,
                            battery = battery,
                            media = media,
                            systemControls = systemControls,
                            appWidgetHost = appWidgetHost,
                            onCycleSize = onCycleWidgetSize,
                            onRemove = onRemoveWidget
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Customizable App & Folder Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
                    ) {
                        items(pageItems, key = { it.id }) { entry ->
                            when (entry) {
                                is HomeGridEntry.App -> {
                                    val app = appMap[entry.packageName]
                                    if (app != null) {
                                        HomeAppCell(
                                            entryId = entry.id,
                                            app = app,
                                            preferences = preferences,
                                            badgeCount = if (preferences.iconBadgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                            isMoveSource = dragSourceId == entry.id,
                                            isMoveMode = dragSourceId != null,
                                            onClick = {
                                                val src = dragSourceId
                                                if (src != null) {
                                                    if (src != entry.id) onSwapHomeItems(src, entry.id)
                                                    dragSourceId = null
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            },
                                            onStartMove = { dragSourceId = entry.id },
                                            onGroupWithSource = {
                                                val src = dragSourceId
                                                if (src != null && src != entry.id) {
                                                    onCreateFolderFromApps(src, entry.id)
                                                    dragSourceId = null
                                                }
                                            },
                                            onAddToDock = { onToggleDock(app.packageName, true) },
                                            onRemoveFromHome = { onRemoveFromHome(entry.id) },
                                            onHide = { onHideApp(app.packageName) },
                                            onOpenInfo = { onOpenAppInfo(app.packageName) },
                                            onUninstall = { onUninstallApp(app.packageName) }
                                        )
                                    }
                                }
                                is HomeGridEntry.Folder -> {
                                    HomeFolderCell(
                                        folder = entry.folder,
                                        appMap = appMap,
                                        preferences = preferences,
                                        isMoveTarget = dragSourceId != null && dragSourceId != entry.id,
                                        onClick = {
                                            val src = dragSourceId
                                            if (src != null && src != entry.id) {
                                                onCreateFolderFromApps(src, entry.id)
                                                dragSourceId = null
                                            } else {
                                                openFolder = entry.folder
                                            }
                                        },
                                        onRemove = { onRemoveFromHome(entry.id) }
                                    )
                                }
                            }
                        }

                        // Quick App Library tile at end of last page
                        if (page == pageCount - 1) {
                            item(key = "app_library_shortcut") {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenDrawer(false) }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LiquidGlassPanel(
                                        modifier = Modifier.size(preferences.iconSizeDp.dp),
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Apps,
                                                contentDescription = "App Library",
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    if (preferences.showAppLabels) {
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = "Library",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search Pill & Page Indicator Dots (iOS style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 7.dp else 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (active) 0.95f else 0.42f))
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                LiquidGlassPanel(
                    shape = CircleShape,
                    modifier = Modifier.clickable { onOpenDrawer(true) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Search",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Customizable Liquid Glass Dock (4–5 apps)
            val displayedDock = dockPackages.take(preferences.dockSize.coerceIn(4, 5))
                .mapNotNull { appMap[it] }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                val dockContent: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (displayedDock.isEmpty()) {
                            Text(
                                text = "Long-press an app to add it to Dock",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            displayedDock.forEach { app ->
                                BouncyIconSlot(
                                    app = app,
                                    iconSizeDp = (preferences.iconSizeDp - 2f).coerceIn(46f, 60f).dp,
                                    shapeOption = preferences.iconShape,
                                    showLabel = false,
                                    badgeCount = if (preferences.iconBadgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                    animationStyle = preferences.animationStyle,
                                    onClick = { onLaunchApp(app) }
                                )
                            }
                        }
                    }
                }

                if (preferences.showDockBackground) {
                    LiquidGlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 10.dp
                    ) { dockContent() }
                } else {
                    dockContent()
                }
            }
        }

        // Open Folder Modal
        AnimatedVisibility(
            visible = openFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            openFolder?.let { folder ->
                val latestFolder = homeItems
                    .filterIsInstance<HomeGridEntry.Folder>()
                    .firstOrNull { it.id == folder.id }?.folder ?: folder
                FolderDialog(
                    folder = latestFolder,
                    appMap = appMap,
                    preferences = preferences,
                    onDismiss = { openFolder = null },
                    onLaunchApp = {
                        openFolder = null
                        onLaunchApp(it)
                    },
                    onRename = { onRenameFolder(latestFolder.id, it) },
                    onRemoveApp = { onRemoveAppFromFolder(latestFolder.id, it) }
                )
            }
        }

        // Home Long-Press Action Menu
        if (showHomeMenu) {
            AlertDialog(
                onDismissRequest = { showHomeMenu = false },
                title = { Text("Customize Home Screen") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HomeActionItem(Icons.Rounded.Widgets, "Add Widget") {
                            showHomeMenu = false; showAddWidgetSheet = true
                        }
                        HomeActionItem(Icons.Rounded.CreateNewFolder, "New Folder") {
                            showHomeMenu = false; onCreateEmptyFolder(pagerState.currentPage)
                        }
                        HomeActionItem(Icons.Rounded.Wallpaper, "Wallpaper Studio (56 Designs)") {
                            showHomeMenu = false; onOpenWallpaperStudio()
                        }
                        HomeActionItem(Icons.Rounded.Palette, "Themes & Icon Settings") {
                            showHomeMenu = false; onOpenSettings()
                        }
                        HomeActionItem(Icons.Rounded.Apps, "Open App Library") {
                            showHomeMenu = false; onOpenDrawer(false)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHomeMenu = false }) { Text("Close") }
                }
            )
        }

        // Add Widget Picker Dialog
        if (showAddWidgetSheet) {
            AlertDialog(
                onDismissRequest = { showAddWidgetSheet = false },
                title = { Text("Add Widget") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BuiltInWidgetType.entries.forEach { widgetType ->
                            HomeActionItem(Icons.Rounded.Add, "${widgetType.label} Widget") {
                                onAddBuiltInWidget(
                                    widgetType,
                                    if (widgetType == BuiltInWidgetType.MUSIC) WidgetSize.WIDE else WidgetSize.SMALL
                                )
                                showAddWidgetSheet = false
                            }
                        }
                        HomeActionItem(Icons.Rounded.Widgets, "Browse Android App Widgets") {
                            showAddWidgetSheet = false
                            onRequestAndroidWidget()
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAddWidgetSheet = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun WidgetGridSection(
    widgets: List<PlacedWidget>,
    preferences: LauncherPreferences,
    battery: BatterySnapshot,
    media: MediaSnapshot,
    systemControls: SystemControlHelper,
    appWidgetHost: AppWidgetHost?,
    onCycleSize: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val smallWidgets = widgets.filter { it.size == WidgetSize.SMALL }
        val wideWidgets = widgets.filter { it.size != WidgetSize.SMALL }

        smallWidgets.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { widget ->
                    NovaWidgetCard(
                        widget = widget,
                        preferences = preferences,
                        battery = battery,
                        media = media,
                        systemControls = systemControls,
                        appWidgetHost = appWidgetHost,
                        onCycleSize = { onCycleSize(widget.id) },
                        onRemove = { onRemove(widget.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        wideWidgets.forEach { widget ->
            NovaWidgetCard(
                widget = widget,
                preferences = preferences,
                battery = battery,
                media = media,
                systemControls = systemControls,
                appWidgetHost = appWidgetHost,
                onCycleSize = { onCycleSize(widget.id) },
                onRemove = { onRemove(widget.id) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HomeAppCell(
    entryId: String,
    app: InstalledApp,
    preferences: LauncherPreferences,
    badgeCount: Int,
    isMoveSource: Boolean,
    isMoveMode: Boolean,
    onClick: () -> Unit,
    onStartMove: () -> Unit,
    onGroupWithSource: () -> Unit,
    onAddToDock: () -> Unit,
    onRemoveFromHome: () -> Unit,
    onHide: () -> Unit,
    onOpenInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val glass = LocalNovaGlass.current
    var menuOpen by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isMoveSource) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "moveScale"
    )

    Box(contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .then(
                    if (isMoveSource) Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, glass.accent, RoundedCornerShape(18.dp))
                        .background(glass.accent.copy(alpha = 0.18f))
                    else Modifier.clip(RoundedCornerShape(16.dp))
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuOpen = true }
                )
                .padding(vertical = 4.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconImage(
                packageName = app.packageName,
                appLabel = app.label,
                sizeDp = preferences.iconSizeDp.dp,
                shapeOption = preferences.iconShape,
                badgeCount = badgeCount
            )
            if (preferences.showAppLabels) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = app.label,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            if (isMoveMode && !isMoveSource) {
                DropdownMenuItem(
                    text = { Text("Create Folder Here") },
                    leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) },
                    onClick = { menuOpen = false; onGroupWithSource() }
                )
            }
            DropdownMenuItem(
                text = { Text("Move / Rearrange") },
                leadingIcon = { Icon(Icons.Rounded.DriveFileMove, contentDescription = null) },
                onClick = { menuOpen = false; onStartMove() }
            )
            DropdownMenuItem(
                text = { Text("Add to Dock") },
                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                onClick = { menuOpen = false; onAddToDock() }
            )
            DropdownMenuItem(
                text = { Text("Remove from Home") },
                leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null) },
                onClick = { menuOpen = false; onRemoveFromHome() }
            )
            DropdownMenuItem(
                text = { Text("Hide App") },
                leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                onClick = { menuOpen = false; onHide() }
            )
            DropdownMenuItem(
                text = { Text("App Info") },
                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                onClick = { menuOpen = false; onOpenInfo() }
            )
            if (!app.isSystemApp) {
                DropdownMenuItem(
                    text = { Text("Uninstall") },
                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                    onClick = { menuOpen = false; onUninstall() }
                )
            }
        }
    }
}

@Composable
private fun HomeFolderCell(
    folder: HomeFolderData,
    appMap: Map<String, InstalledApp>,
    preferences: LauncherPreferences,
    isMoveTarget: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val glass = LocalNovaGlass.current
    var menuOpen by remember { mutableStateOf(false) }

    Box(contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = { menuOpen = true })
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassPanel(
                modifier = Modifier
                    .size(preferences.iconSizeDp.dp)
                    .then(
                        if (isMoveTarget) Modifier.border(2.dp, glass.accent, RoundedCornerShape(18.dp))
                        else Modifier
                    ),
                shape = RoundedCornerShape(18.dp)
            ) {
                val previewApps = folder.apps.mapNotNull { appMap[it] }.take(4)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        previewApps.getOrNull(0)?.let {
                            AppIconImage(it.packageName, it.label, 18.dp, preferences.iconShape)
                        }
                        previewApps.getOrNull(1)?.let {
                            AppIconImage(it.packageName, it.label, 18.dp, preferences.iconShape)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        previewApps.getOrNull(2)?.let {
                            AppIconImage(it.packageName, it.label, 18.dp, preferences.iconShape)
                        }
                        previewApps.getOrNull(3)?.let {
                            AppIconImage(it.packageName, it.label, 18.dp, preferences.iconShape)
                        }
                    }
                }
            }
            if (preferences.showAppLabels) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = folder.name,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text("Remove Folder") },
                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                onClick = { menuOpen = false; onRemove() }
            )
        }
    }
}

@Composable
private fun FolderDialog(
    folder: HomeFolderData,
    appMap: Map<String, InstalledApp>,
    preferences: LauncherPreferences,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onRename: (String) -> Unit,
    onRemoveApp: (String) -> Unit
) {
    var editingName by remember { mutableStateOf(false) }
    var draftName by remember(folder.name) { mutableStateOf(folder.name) }
    val folderApps = folder.apps.mapNotNull { appMap[it] }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            elevated = true
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (editingName) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            onRename(draftName)
                            editingName = false
                        }) { Text("Save", color = Color.White) }
                    }
                } else {
                    Text(
                        text = folder.name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { editingName = true }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (folderApps.isEmpty()) {
                    Text(
                        text = "Folder is empty. Move apps here from the Home Screen.",
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    folderApps.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(76.dp)
                                        .combinedClickable(
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onRemoveApp(app.packageName) }
                                        )
                                ) {
                                    AppIconImage(app.packageName, app.label, 52.dp, preferences.iconShape)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            repeat(3 - row.size) { Spacer(modifier = Modifier.width(76.dp)) }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Long-press an app to remove it from this folder",
                        color = Color.White.copy(alpha = 0.55f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassPillIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    LiquidGlassPanel(shape = CircleShape) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HomeActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
