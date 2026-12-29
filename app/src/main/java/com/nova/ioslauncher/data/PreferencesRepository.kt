package com.nova.ioslauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nova.ioslauncher.domain.AccentColorOption
import com.nova.ioslauncher.domain.AnimationStyle
import com.nova.ioslauncher.domain.GestureAction
import com.nova.ioslauncher.domain.IconShapeOption
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_launcher_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val DOCK_SIZE = intPreferencesKey("dock_size")
        val SHOW_DOCK_BG = booleanPreferencesKey("show_dock_bg")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val ANIMATION_STYLE = stringPreferencesKey("animation_style")
        val DRAWER_SORT_ALPHA = booleanPreferencesKey("drawer_sort_alpha")
        val DRAWER_SHOW_CATEGORIES = booleanPreferencesKey("drawer_show_categories")
        val DRAWER_SHOW_RECENT = booleanPreferencesKey("drawer_show_recent")
        val SWIPE_UP_ACTION = stringPreferencesKey("swipe_up_action")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val SELECTED_WALLPAPER_ID = stringPreferencesKey("selected_wallpaper_id")
        val USE_SYSTEM_WALLPAPER = booleanPreferencesKey("use_system_wallpaper")
        val LOCK_SHOW_NOTIFICATIONS = booleanPreferencesKey("lock_show_notifications")
        val LOCK_CLOCK_24H = booleanPreferencesKey("lock_clock_24h")
        val LOCK_WALLPAPER_ID = stringPreferencesKey("lock_wallpaper_id")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val SHOW_WIDGETS_ON_HOME = booleanPreferencesKey("show_widgets_on_home")
        val WEATHER_CELSIUS = booleanPreferencesKey("weather_celsius")
        val ICON_BADGES = booleanPreferencesKey("icon_badges")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.novaDataStore.data.map { prefs ->
        LauncherPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
            accentColor = enumOrDefault(prefs[Keys.ACCENT_COLOR], AccentColorOption.NOVA_BLUE),
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeOption.SQUIRCLE),
            iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: 56f,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 6),
            gridRows = (prefs[Keys.GRID_ROWS] ?: 5).coerceIn(4, 7),
            dockSize = (prefs[Keys.DOCK_SIZE] ?: 4).coerceIn(4, 5),
            showDockBackground = prefs[Keys.SHOW_DOCK_BG] ?: true,
            blurIntensity = (prefs[Keys.BLUR_INTENSITY] ?: 0.72f).coerceIn(0.1f, 1.0f),
            animationStyle = enumOrDefault(prefs[Keys.ANIMATION_STYLE], AnimationStyle.SMOOTH),
            appDrawerSortAlphabetical = prefs[Keys.DRAWER_SORT_ALPHA] ?: true,
            appDrawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
            appDrawerShowRecent = prefs[Keys.DRAWER_SHOW_RECENT] ?: true,
            swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP_ACTION], GestureAction.APP_DRAWER),
            swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], GestureAction.SEARCH),
            doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], GestureAction.LOCK_SCREEN),
            selectedWallpaperId = prefs[Keys.SELECTED_WALLPAPER_ID] ?: "nova_grad_01",
            useSystemWallpaper = prefs[Keys.USE_SYSTEM_WALLPAPER] ?: false,
            lockScreenShowNotifications = prefs[Keys.LOCK_SHOW_NOTIFICATIONS] ?: true,
            lockScreenClock24Hour = prefs[Keys.LOCK_CLOCK_24H] ?: false,
            lockScreenWallpaperId = prefs[Keys.LOCK_WALLPAPER_ID] ?: "nova_dark_01",
            weatherCityLabel = prefs[Keys.WEATHER_CITY] ?: "Local",
            showWidgetsOnHome = prefs[Keys.SHOW_WIDGETS_ON_HOME] ?: true,
            weatherTempUnitCelsius = prefs[Keys.WEATHER_CELSIUS] ?: true,
            iconBadgesEnabled = prefs[Keys.ICON_BADGES] ?: true
        )
    }

    suspend fun update(transform: (LauncherPreferences) -> LauncherPreferences) {
        context.novaDataStore.edit { prefs ->
            val current = LauncherPreferences(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
                accentColor = enumOrDefault(prefs[Keys.ACCENT_COLOR], AccentColorOption.NOVA_BLUE),
                iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeOption.SQUIRCLE),
                iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: 56f,
                showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
                gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
                gridRows = prefs[Keys.GRID_ROWS] ?: 5,
                dockSize = prefs[Keys.DOCK_SIZE] ?: 4,
                showDockBackground = prefs[Keys.SHOW_DOCK_BG] ?: true,
                blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 0.72f,
                animationStyle = enumOrDefault(prefs[Keys.ANIMATION_STYLE], AnimationStyle.SMOOTH),
                appDrawerSortAlphabetical = prefs[Keys.DRAWER_SORT_ALPHA] ?: true,
                appDrawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: true,
                appDrawerShowRecent = prefs[Keys.DRAWER_SHOW_RECENT] ?: true,
                swipeUpAction = enumOrDefault(prefs[Keys.SWIPE_UP_ACTION], GestureAction.APP_DRAWER),
                swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], GestureAction.SEARCH),
                doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], GestureAction.LOCK_SCREEN),
                selectedWallpaperId = prefs[Keys.SELECTED_WALLPAPER_ID] ?: "nova_grad_01",
                useSystemWallpaper = prefs[Keys.USE_SYSTEM_WALLPAPER] ?: false,
                lockScreenShowNotifications = prefs[Keys.LOCK_SHOW_NOTIFICATIONS] ?: true,
                lockScreenClock24Hour = prefs[Keys.LOCK_CLOCK_24H] ?: false,
                lockScreenWallpaperId = prefs[Keys.LOCK_WALLPAPER_ID] ?: "nova_dark_01",
                weatherCityLabel = prefs[Keys.WEATHER_CITY] ?: "Local",
                showWidgetsOnHome = prefs[Keys.SHOW_WIDGETS_ON_HOME] ?: true,
                weatherTempUnitCelsius = prefs[Keys.WEATHER_CELSIUS] ?: true,
                iconBadgesEnabled = prefs[Keys.ICON_BADGES] ?: true
            )
            writePreferences(prefs, transform(current))
        }
    }

    suspend fun replaceAll(newPrefs: LauncherPreferences) {
        context.novaDataStore.edit { prefs -> writePreferences(prefs, newPrefs) }
    }

    private fun writePreferences(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        value: LauncherPreferences
    ) {
        prefs[Keys.ONBOARDING_COMPLETED] = value.onboardingCompleted
        prefs[Keys.THEME_MODE] = value.themeMode.name
        prefs[Keys.ACCENT_COLOR] = value.accentColor.name
        prefs[Keys.ICON_SHAPE] = value.iconShape.name
        prefs[Keys.ICON_SIZE_DP] = value.iconSizeDp.coerceIn(44f, 68f)
        prefs[Keys.SHOW_APP_LABELS] = value.showAppLabels
        prefs[Keys.GRID_COLUMNS] = value.gridColumns.coerceIn(3, 6)
        prefs[Keys.GRID_ROWS] = value.gridRows.coerceIn(4, 7)
        prefs[Keys.DOCK_SIZE] = value.dockSize.coerceIn(4, 5)
        prefs[Keys.SHOW_DOCK_BG] = value.showDockBackground
        prefs[Keys.BLUR_INTENSITY] = value.blurIntensity.coerceIn(0.1f, 1.0f)
        prefs[Keys.ANIMATION_STYLE] = value.animationStyle.name
        prefs[Keys.DRAWER_SORT_ALPHA] = value.appDrawerSortAlphabetical
        prefs[Keys.DRAWER_SHOW_CATEGORIES] = value.appDrawerShowCategories
        prefs[Keys.DRAWER_SHOW_RECENT] = value.appDrawerShowRecent
        prefs[Keys.SWIPE_UP_ACTION] = value.swipeUpAction.name
        prefs[Keys.SWIPE_DOWN_ACTION] = value.swipeDownAction.name
        prefs[Keys.DOUBLE_TAP_ACTION] = value.doubleTapAction.name
        prefs[Keys.SELECTED_WALLPAPER_ID] = value.selectedWallpaperId
        prefs[Keys.USE_SYSTEM_WALLPAPER] = value.useSystemWallpaper
        prefs[Keys.LOCK_SHOW_NOTIFICATIONS] = value.lockScreenShowNotifications
        prefs[Keys.LOCK_CLOCK_24H] = value.lockScreenClock24Hour
        prefs[Keys.LOCK_WALLPAPER_ID] = value.lockScreenWallpaperId
        prefs[Keys.WEATHER_CITY] = value.weatherCityLabel
        prefs[Keys.SHOW_WIDGETS_ON_HOME] = value.showWidgetsOnHome
        prefs[Keys.WEATHER_CELSIUS] = value.weatherTempUnitCelsius
        prefs[Keys.ICON_BADGES] = value.iconBadgesEnabled
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
