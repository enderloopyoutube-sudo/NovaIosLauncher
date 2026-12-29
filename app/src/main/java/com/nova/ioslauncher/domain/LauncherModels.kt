package com.nova.ioslauncher.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Serializable
enum class AccentColorOption(val label: String, val hex: Long) {
    NOVA_BLUE("Nova Blue", 0xFF0A84FF),
    AURORA_TEAL("Aurora Teal", 0xFF30D1C2),
    SUNSET_CORAL("Sunset Coral", 0xFFFF6B4A),
    IRIS_VIOLET("Iris Violet", 0xFF8E5CF6),
    EMERALD("Emerald", 0xFF34C759),
    ROSE_QUARTZ("Rose Quartz", 0xFFFF4D8D),
    AMBER_GOLD("Amber Gold", 0xFFFFB340)
}

@Serializable
enum class IconShapeOption(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
    PEBBLE("Pebble")
}

@Serializable
enum class AnimationStyle(val label: String) {
    SMOOTH("Smooth Spring"),
    FLUID("Fluid Glide"),
    SNAPPY("Snappy"),
    REDUCED("Reduced")
}

@Serializable
enum class GestureAction(val label: String) {
    NONE("None"),
    APP_DRAWER("Open App Drawer"),
    SEARCH("Open Search"),
    CONTROL_CENTER("Open Control Center"),
    LOCK_SCREEN("Lock Screen"),
    NOVA_LOCK_PREVIEW("Nova Lock Screen"),
    NOTIFICATIONS("Expand Notifications"),
    WALLPAPER_STUDIO("Wallpaper Studio"),
    SETTINGS("Launcher Settings")
}

@Serializable
enum class AppCategory(val label: String) {
    COMMUNICATION("Social & Chat"),
    MEDIA("Media & Photo"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    BROWSING("Web & News"),
    FINANCE("Finance"),
    SHOPPING("Shopping"),
    TRAVEL("Maps & Travel"),
    SYSTEM("System"),
    OTHER("Other")
}

@Serializable
enum class BuiltInWidgetType(val label: String, val defaultSpanX: Int, val defaultSpanY: Int) {
    CLOCK("Clock", 2, 1),
    CALENDAR("Calendar", 2, 1),
    WEATHER("Weather", 2, 1),
    BATTERY("Battery", 2, 1),
    MUSIC("Music", 4, 1)
}

@Serializable
enum class WidgetSize(val label: String, val spanX: Int, val spanY: Int) {
    SMALL("Small (2×1)", 2, 1),
    MEDIUM("Medium (2×2)", 2, 2),
    WIDE("Wide (4×1)", 4, 1),
    LARGE("Large (4×2)", 4, 2)
}

@Serializable
enum class WallpaperCategory(val label: String) {
    ALL("All"),
    NATURE("Nature"),
    ABSTRACT("Abstract"),
    GRADIENT("Gradient"),
    DARK("Dark")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val isSystemApp: Boolean = false,
    val lastUsedTimestamp: Long = 0L,
    val launchCount: Int = 0
) {
    val componentKey: String get() = "$packageName/$activityName"
}

@Serializable
data class HomeFolderData(
    val id: String,
    val name: String,
    val page: Int,
    val orderIndex: Int,
    val apps: List<String> // list of packageNames
)

@Serializable
data class HomeAppItem(
    val packageName: String,
    val page: Int,
    val orderIndex: Int
)

@Serializable
data class PlacedWidget(
    val id: String,
    val type: BuiltInWidgetType? = null,
    val appWidgetId: Int? = null,
    val label: String,
    val page: Int,
    val orderIndex: Int,
    val size: WidgetSize = WidgetSize.WIDE
)

@Serializable
data class LauncherPreferences(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColor: AccentColorOption = AccentColorOption.NOVA_BLUE,
    val iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val iconSizeDp: Float = 56f,
    val showAppLabels: Boolean = true,
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val dockSize: Int = 4,
    val showDockBackground: Boolean = true,
    val blurIntensity: Float = 0.72f,
    val animationStyle: AnimationStyle = AnimationStyle.SMOOTH,
    val appDrawerSortAlphabetical: Boolean = true,
    val appDrawerShowCategories: Boolean = true,
    val appDrawerShowRecent: Boolean = true,
    val swipeUpAction: GestureAction = GestureAction.APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.SEARCH,
    val doubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val selectedWallpaperId: String = "nova_grad_01",
    val useSystemWallpaper: Boolean = false,
    val lockScreenShowNotifications: Boolean = true,
    val lockScreenClock24Hour: Boolean = false,
    val lockScreenWallpaperId: String = "nova_dark_01",
    val weatherCityLabel: String = "Local",
    val showWidgetsOnHome: Boolean = true,
    val weatherTempUnitCelsius: Boolean = true,
    val iconBadgesEnabled: Boolean = true
)

@Serializable
data class NovaBackupBundle(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: LauncherPreferences,
    val homeApps: List<HomeAppItem>,
    val folders: List<HomeFolderData>,
    val dockPackages: List<String>,
    val widgets: List<PlacedWidget>,
    val hiddenPackages: List<String> = emptyList()
)

data class NotificationPreview(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postTime: Long
)

data class BatterySnapshot(
    val percent: Int = 100,
    val isCharging: Boolean = false,
    val chargingType: String = "Battery",
    val temperatureC: Float = 0f,
    val voltageMv: Int = 0,
    val health: String = "Good"
)

data class MediaSnapshot(
    val title: String = "Nothing Playing",
    val artist: String = "Tap play or open music app",
    val packageName: String? = null,
    val isPlaying: Boolean = false
)

enum class AppRoute(val route: String) {
    ONBOARDING("onboarding"),
    HOME("home"),
    SETTINGS("settings"),
    SETTINGS_HOME("settings_home"),
    SETTINGS_DRAWER("settings_drawer"),
    SETTINGS_ICONS("settings_icons"),
    SETTINGS_THEME("settings_theme"),
    SETTINGS_GESTURES("settings_gestures"),
    SETTINGS_WIDGETS("settings_widgets"),
    SETTINGS_BACKUP("settings_backup"),
    SETTINGS_ABOUT("settings_about"),
    WALLPAPER("wallpaper"),
    LOCK_SCREEN("lock_screen")
}
