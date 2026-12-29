package com.nova.ioslauncher

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nova.ioslauncher.appdrawer.AppDrawerSheet
import com.nova.ioslauncher.controlcenter.ControlCenterSheet
import com.nova.ioslauncher.domain.AppRoute
import com.nova.ioslauncher.domain.GestureAction
import com.nova.ioslauncher.home.HomeScreen
import com.nova.ioslauncher.lockscreen.NovaLockScreen
import com.nova.ioslauncher.services.NovaAccessibilityService
import com.nova.ioslauncher.services.SystemReceivers
import com.nova.ioslauncher.settings.AboutScreen
import com.nova.ioslauncher.settings.AppDrawerSettingsScreen
import com.nova.ioslauncher.settings.BackupRestoreScreen
import com.nova.ioslauncher.settings.GestureSettingsScreen
import com.nova.ioslauncher.settings.HomeSettingsScreen
import com.nova.ioslauncher.settings.IconSettingsScreen
import com.nova.ioslauncher.settings.SettingsDashboardScreen
import com.nova.ioslauncher.settings.ThemeSettingsScreen
import com.nova.ioslauncher.settings.WidgetAndLockSettingsScreen
import com.nova.ioslauncher.ui.LauncherViewModel
import com.nova.ioslauncher.ui.NovaIosLauncherTheme
import com.nova.ioslauncher.ui.OnboardingScreen
import com.nova.ioslauncher.wallpaper.WallpaperStudioScreen

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost
    private var pendingWidgetId: Int = -1

    private var packageReceiver: BroadcastReceiver? = null
    private var batteryReceiver: BroadcastReceiver? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleFlashlight()
        } else {
            viewModel.showMessage("Camera permission is needed to control the flashlight")
        }
    }

    private val widgetPickLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingWidgetId != -1) {
            val id = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
            val info = appWidgetManager.getAppWidgetInfo(id)
            if (info?.configure != null) {
                val cfgIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                    component = info.configure
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                }
                widgetConfigureLauncher.launch(cfgIntent)
            } else {
                val label = info?.loadLabel(packageManager) ?: "Android Widget"
                viewModel.addAppWidget(id, label)
                pendingWidgetId = -1
            }
        } else if (pendingWidgetId != -1) {
            appWidgetHost.deleteAppWidgetId(pendingWidgetId)
            pendingWidgetId = -1
        }
    }

    private val widgetConfigureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingWidgetId != -1) {
            val info = appWidgetManager.getAppWidgetInfo(pendingWidgetId)
            val label = info?.loadLabel(packageManager) ?: "Android Widget"
            viewModel.addAppWidget(pendingWidgetId, label)
        } else if (pendingWidgetId != -1) {
            appWidgetHost.deleteAppWidgetId(pendingWidgetId)
        }
        pendingWidgetId = -1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)

        packageReceiver = SystemReceivers.createPackageChangeReceiver { pkg ->
            viewModel.refreshAppsAndSeedIfNeeded(pkg)
        }
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: Intent?) {
                viewModel.refreshBattery(intent)
            }
        }

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
            val allInstalled by viewModel.allInstalledIncludingHidden.collectAsStateWithLifecycle()
            val hiddenPackages by viewModel.hiddenPackages.collectAsStateWithLifecycle()
            val homeItems by viewModel.homeItems.collectAsStateWithLifecycle()
            val dockPackages by viewModel.dockPackages.collectAsStateWithLifecycle()
            val widgets by viewModel.widgets.collectAsStateWithLifecycle()
            val battery by viewModel.battery.collectAsStateWithLifecycle()
            val media by viewModel.media.collectAsStateWithLifecycle()
            val notifications by viewModel.notifications.collectAsStateWithLifecycle()
            val badgeCounts by viewModel.badgeCounts.collectAsStateWithLifecycle()
            val flashlightOn by viewModel.flashlightOn.collectAsStateWithLifecycle()
            val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

            var drawerVisible by remember { mutableStateOf(false) }
            var drawerFocusSearch by remember { mutableStateOf(false) }
            var controlCenterVisible by remember { mutableStateOf(false) }
            val navController = rememberNavController()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(statusMessage) {
                val msg = statusMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusMessage()
                }
            }

            fun requestFlashlightToggle() {
                val hasCamPerm = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamPerm || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                    viewModel.toggleFlashlight()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            fun triggerGesture(action: GestureAction) {
                when (action) {
                    GestureAction.NONE -> Unit
                    GestureAction.APP_DRAWER -> {
                        drawerFocusSearch = false
                        drawerVisible = true
                    }
                    GestureAction.SEARCH -> {
                        drawerFocusSearch = true
                        drawerVisible = true
                    }
                    GestureAction.CONTROL_CENTER -> controlCenterVisible = true
                    GestureAction.LOCK_SCREEN -> {
                        if (!NovaAccessibilityService.lockScreenIfSupported()) {
                            navController.navigate(AppRoute.LOCK_SCREEN.route)
                            viewModel.showMessage("Enable Gesture Lock in Settings for hardware screen-off")
                        }
                    }
                    GestureAction.NOVA_LOCK_PREVIEW -> navController.navigate(AppRoute.LOCK_SCREEN.route)
                    GestureAction.NOTIFICATIONS -> viewModel.systemControls.expandNotificationShade()
                    GestureAction.WALLPAPER_STUDIO -> navController.navigate(AppRoute.WALLPAPER.route)
                    GestureAction.SETTINGS -> navController.navigate(AppRoute.SETTINGS.route)
                }
            }

            val startDest = if (preferences.onboardingCompleted) AppRoute.HOME.route else AppRoute.ONBOARDING.route

            NovaIosLauncherTheme(preferences = preferences) {
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = startDest
                    ) {
                        composable(AppRoute.ONBOARDING.route) {
                            OnboardingScreen(
                                isDefaultLauncher = isDefaultLauncher,
                                onSetDefaultLauncher = { viewModel.appRepo.openDefaultLauncherPicker() },
                                onOpenNotificationSettings = {
                                    viewModel.systemControls.openNotificationAccessSettings()
                                },
                                onComplete = {
                                    viewModel.updatePreferences { it.copy(onboardingCompleted = true) }
                                    navController.navigate(AppRoute.HOME.route) {
                                        popUpTo(AppRoute.ONBOARDING.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(AppRoute.HOME.route) {
                            // Keep back press on home from exiting launcher when overlays are open
                            BackHandler(enabled = drawerVisible || controlCenterVisible) {
                                drawerVisible = false
                                controlCenterVisible = false
                            }

                            HomeScreen(
                                installedApps = installedApps,
                                homeItems = homeItems,
                                dockPackages = dockPackages,
                                widgets = widgets,
                                preferences = preferences,
                                battery = battery,
                                media = media,
                                badgeCounts = badgeCounts,
                                systemControls = viewModel.systemControls,
                                appWidgetHost = appWidgetHost,
                                onLaunchApp = { viewModel.launchApp(it.packageName, it.activityName) },
                                onOpenDrawer = { focusSearch ->
                                    drawerFocusSearch = focusSearch
                                    drawerVisible = true
                                },
                                onOpenControlCenter = { controlCenterVisible = true },
                                onOpenSettings = { navController.navigate(AppRoute.SETTINGS.route) },
                                onOpenWallpaperStudio = { navController.navigate(AppRoute.WALLPAPER.route) },
                                onOpenLockScreenPreview = { navController.navigate(AppRoute.LOCK_SCREEN.route) },
                                onTriggerGesture = ::triggerGesture,
                                onAddAppToHome = viewModel::addAppToHome,
                                onRemoveFromHome = viewModel::removeFromHome,
                                onSwapHomeItems = viewModel::swapHomeItems,
                                onCreateFolderFromApps = { src, dst -> viewModel.createFolderFromApps(src, dst) },
                                onCreateEmptyFolder = { page -> viewModel.createEmptyFolder(page) },
                                onRenameFolder = viewModel::renameFolder,
                                onRemoveAppFromFolder = viewModel::removeAppFromFolder,
                                onToggleDock = viewModel::updateDock,
                                onHideApp = { viewModel.setAppHidden(it, true) },
                                onOpenAppInfo = { viewModel.appRepo.openAppInfo(it) },
                                onUninstallApp = { viewModel.appRepo.uninstallApp(it) },
                                onAddBuiltInWidget = viewModel::addBuiltInWidget,
                                onRequestAndroidWidget = ::launchAndroidWidgetPicker,
                                onCycleWidgetSize = viewModel::cycleWidgetSize,
                                onRemoveWidget = viewModel::removeWidget
                            )
                        }

                        composable(AppRoute.SETTINGS.route) {
                            SettingsDashboardScreen(
                                isDefaultLauncher = isDefaultLauncher,
                                preferences = preferences,
                                onNavigate = { route -> navController.navigate(route.route) },
                                onSetDefaultLauncher = { viewModel.appRepo.openDefaultLauncherPicker() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_HOME.route) {
                            HomeSettingsScreen(
                                preferences = preferences,
                                onUpdate = viewModel::updatePreferences,
                                onResetLayout = viewModel::resetHomeLayout,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_DRAWER.route) {
                            AppDrawerSettingsScreen(
                                preferences = preferences,
                                hiddenPackages = hiddenPackages,
                                allApps = allInstalled,
                                onUpdate = viewModel::updatePreferences,
                                onUnhideApp = { pkg -> viewModel.setAppHidden(pkg, false) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_ICONS.route) {
                            IconSettingsScreen(
                                preferences = preferences,
                                onUpdate = viewModel::updatePreferences,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_THEME.route) {
                            ThemeSettingsScreen(
                                preferences = preferences,
                                onUpdate = viewModel::updatePreferences,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_GESTURES.route) {
                            GestureSettingsScreen(
                                preferences = preferences,
                                systemControls = viewModel.systemControls,
                                onUpdate = viewModel::updatePreferences,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_WIDGETS.route) {
                            WidgetAndLockSettingsScreen(
                                preferences = preferences,
                                systemControls = viewModel.systemControls,
                                onUpdate = viewModel::updatePreferences,
                                onAddBuiltInWidget = viewModel::addBuiltInWidget,
                                onRequestAndroidWidget = ::launchAndroidWidgetPicker,
                                onOpenLockPreview = { navController.navigate(AppRoute.LOCK_SCREEN.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_BACKUP.route) {
                            BackupRestoreScreen(
                                onExportJson = viewModel::exportBackupJson,
                                onImportJson = viewModel::importBackupJson,
                                onMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SETTINGS_ABOUT.route) {
                            AboutScreen(
                                isDefaultLauncher = isDefaultLauncher,
                                onSetDefaultLauncher = { viewModel.appRepo.openDefaultLauncherPicker() },
                                onReplayOnboarding = {
                                    viewModel.updatePreferences { it.copy(onboardingCompleted = false) }
                                    navController.navigate(AppRoute.ONBOARDING.route) {
                                        popUpTo(AppRoute.HOME.route) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.WALLPAPER.route) {
                            WallpaperStudioScreen(
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onSelectHomeWallpaper = { id ->
                                    viewModel.updatePreferences { it.copy(selectedWallpaperId = id) }
                                },
                                onSelectLockWallpaper = { id ->
                                    viewModel.updatePreferences { it.copy(lockScreenWallpaperId = id) }
                                },
                                onToggleUseSystemWallpaper = { enabled ->
                                    viewModel.updatePreferences { it.copy(useSystemWallpaper = enabled) }
                                },
                                onStatusMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoute.LOCK_SCREEN.route) {
                            NovaLockScreen(
                                preferences = preferences,
                                battery = battery,
                                notifications = notifications,
                                flashlightOn = flashlightOn,
                                onToggleFlashlight = ::requestFlashlightToggle,
                                onOpenWallpaperStudio = { navController.navigate(AppRoute.WALLPAPER.route) },
                                onRequestNotificationAccess = {
                                    viewModel.systemControls.openNotificationAccessSettings()
                                },
                                onDismiss = { navController.popBackStack() }
                            )
                        }
                    }

                    // Smooth App Drawer Overlay
                    AnimatedVisibility(
                        visible = drawerVisible,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
                    ) {
                        AppDrawerSheet(
                            apps = installedApps,
                            preferences = preferences,
                            badgeCounts = badgeCounts,
                            initialFocusSearch = drawerFocusSearch,
                            onDismiss = { drawerVisible = false },
                            onLaunchApp = {
                                drawerVisible = false
                                viewModel.launchApp(it.packageName, it.activityName)
                            },
                            onAddToHome = { viewModel.addAppToHome(it.packageName) },
                            onAddToDock = { viewModel.updateDock(it.packageName, true) },
                            onHideApp = { viewModel.setAppHidden(it.packageName, true) },
                            onOpenInfo = { viewModel.appRepo.openAppInfo(it.packageName) },
                            onUninstallApp = { viewModel.appRepo.uninstallApp(it.packageName) },
                            onToggleSortAlphabetical = {
                                viewModel.updatePreferences {
                                    it.copy(appDrawerSortAlphabetical = !it.appDrawerSortAlphabetical)
                                }
                            }
                        )
                    }

                    // Smooth Control Center Overlay
                    AnimatedVisibility(
                        visible = controlCenterVisible,
                        enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut()
                    ) {
                        ControlCenterSheet(
                            battery = battery,
                            flashlightOn = flashlightOn,
                            systemControls = viewModel.systemControls,
                            onToggleFlashlight = ::requestFlashlightToggle,
                            onDismiss = { controlCenterVisible = false },
                            onOpenWallpaperStudio = { navController.navigate(AppRoute.WALLPAPER.route) },
                            onOpenSettings = { navController.navigate(AppRoute.SETTINGS.route) },
                            onOpenLockScreen = { navController.navigate(AppRoute.LOCK_SCREEN.route) }
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp)
                    )
                }
            }
        }
    }

    private fun launchAndroidWidgetPicker() {
        runCatching {
            pendingWidgetId = appWidgetHost.allocateAppWidgetId()
            val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
            }
            widgetPickLauncher.launch(pickIntent)
        }.onFailure {
            viewModel.showMessage("Android Widget Picker is unavailable on this device")
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
        packageReceiver?.let { receiver ->
            registerReceiver(receiver, SystemReceivers.packageFilter())
        }
        batteryReceiver?.let { receiver ->
            registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultLauncherStatus()
        viewModel.refreshBattery()
    }

    override fun onStop() {
        super.onStop()
        runCatching { appWidgetHost.stopListening() }
        packageReceiver?.let { runCatching { unregisterReceiver(it) } }
        batteryReceiver?.let { runCatching { unregisterReceiver(it) } }
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 2048
    }
}
