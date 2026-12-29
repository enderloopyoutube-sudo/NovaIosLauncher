package com.nova.ioslauncher.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.ioslauncher.BuildConfig
import com.nova.ioslauncher.customization.AccentColorPicker
import com.nova.ioslauncher.customization.EnumChipSelectorRow
import com.nova.ioslauncher.customization.IconShapePicker
import com.nova.ioslauncher.customization.LabeledSliderRow
import com.nova.ioslauncher.domain.AnimationStyle
import com.nova.ioslauncher.domain.AppRoute
import com.nova.ioslauncher.domain.BuiltInWidgetType
import com.nova.ioslauncher.domain.GestureAction
import com.nova.ioslauncher.domain.InstalledApp
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.ThemeMode
import com.nova.ioslauncher.domain.WidgetSize
import com.nova.ioslauncher.services.NovaAccessibilityService
import com.nova.ioslauncher.services.NovaNotificationListenerService
import com.nova.ioslauncher.services.SystemControlHelper
import com.nova.ioslauncher.ui.GlassSettingsRow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
private fun SettingsScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        content()
    }
}

@Composable
private fun SettingsSectionCard(
    header: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!header.isNullOrBlank()) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun SettingsDashboardScreen(
    isDefaultLauncher: Boolean,
    preferences: LauncherPreferences,
    onNavigate: (AppRoute) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(
        title = "Settings",
        subtitle = "Nova iOS Launcher v${BuildConfig.VERSION_NAME}",
        onBack = onBack
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isDefaultLauncher) {
                item {
                    SettingsSectionCard {
                        GlassSettingsRow(
                            icon = Icons.Rounded.Home,
                            iconTint = Color(0xFF0A84FF),
                            title = "Set as Default Launcher",
                            subtitle = "Make Nova your default Home app",
                            trailingText = "Set",
                            onClick = onSetDefaultLauncher
                        )
                    }
                }
            }

            item {
                SettingsSectionCard(header = "Layout & Experience") {
                    GlassSettingsRow(
                        icon = Icons.Rounded.Home,
                        iconTint = Color(0xFF0A84FF),
                        title = "Home Screen",
                        subtitle = "${preferences.gridColumns}×${preferences.gridRows} grid · ${preferences.dockSize}-app dock",
                        onClick = { onNavigate(AppRoute.SETTINGS_HOME) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Apps,
                        iconTint = Color(0xFF34C759),
                        title = "App Drawer",
                        subtitle = "Sort, categories, recents & hidden apps",
                        onClick = { onNavigate(AppRoute.SETTINGS_DRAWER) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Widgets,
                        iconTint = Color(0xFFFF9F0A),
                        title = "Widgets & Lock Screen",
                        subtitle = "Built-in widgets, Android widgets & clock",
                        onClick = { onNavigate(AppRoute.SETTINGS_WIDGETS) }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Appearance") {
                    GlassSettingsRow(
                        icon = Icons.Rounded.Style,
                        iconTint = Color(0xFF8E5CF6),
                        title = "Icons & Badges",
                        subtitle = "${preferences.iconShape.label} · ${preferences.iconSizeDp.roundToInt()}dp",
                        onClick = { onNavigate(AppRoute.SETTINGS_ICONS) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Palette,
                        iconTint = Color(0xFFFF4D8D),
                        title = "Themes & Liquid Glass",
                        subtitle = "${preferences.themeMode.label} · ${preferences.accentColor.label}",
                        onClick = { onNavigate(AppRoute.SETTINGS_THEME) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Wallpaper,
                        iconTint = Color(0xFF30D1C2),
                        title = "Wallpaper Studio",
                        subtitle = "56 original Nature, Abstract, Gradient & Dark wallpapers",
                        onClick = { onNavigate(AppRoute.WALLPAPER) }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Controls & Data") {
                    GlassSettingsRow(
                        icon = Icons.Rounded.Gesture,
                        iconTint = Color(0xFF5E5CE6),
                        title = "Gestures",
                        subtitle = "Swipe up, swipe down & double-tap lock",
                        onClick = { onNavigate(AppRoute.SETTINGS_GESTURES) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Backup,
                        iconTint = Color(0xFFFF6B4A),
                        title = "Backup & Restore",
                        subtitle = "Export or import your Nova setup as JSON",
                        onClick = { onNavigate(AppRoute.SETTINGS_BACKUP) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 66.dp))
                    GlassSettingsRow(
                        icon = Icons.Rounded.Info,
                        iconTint = Color(0xFF64D2FF),
                        title = "About & Privacy",
                        subtitle = "Version info, permissions & security policy",
                        onClick = { onNavigate(AppRoute.SETTINGS_ABOUT) }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeSettingsScreen(
    preferences: LauncherPreferences,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onResetLayout: () -> Unit,
    onBack: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    SettingsScaffold(title = "Home Screen", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Grid Layout") {
                    LabeledSliderRow(
                        title = "Columns",
                        valueText = "${preferences.gridColumns}",
                        value = preferences.gridColumns.toFloat(),
                        valueRange = 3f..6f,
                        steps = 2,
                        onValueChange = { v -> onUpdate { it.copy(gridColumns = v.roundToInt()) } }
                    )
                    LabeledSliderRow(
                        title = "Rows",
                        valueText = "${preferences.gridRows}",
                        value = preferences.gridRows.toFloat(),
                        valueRange = 4f..7f,
                        steps = 2,
                        onValueChange = { v -> onUpdate { it.copy(gridRows = v.roundToInt()) } }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Dock") {
                    LabeledSliderRow(
                        title = "Dock Capacity",
                        valueText = "${preferences.dockSize} apps",
                        value = preferences.dockSize.toFloat(),
                        valueRange = 4f..5f,
                        steps = 0,
                        onValueChange = { v -> onUpdate { it.copy(dockSize = v.roundToInt()) } }
                    )
                    SwitchRow(
                        title = "Liquid Glass Dock Panel",
                        subtitle = "Show frosted container behind dock icons",
                        checked = preferences.showDockBackground,
                        onCheckedChange = { c -> onUpdate { it.copy(showDockBackground = c) } }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Maintenance") {
                    GlassSettingsRow(
                        icon = Icons.Rounded.Refresh,
                        iconTint = Color(0xFFFF453A),
                        title = "Reset Home Layout",
                        subtitle = "Restore default apps, dock and widgets",
                        onClick = { confirmReset = true }
                    )
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Home Layout?") },
            text = { Text("Your home screen pages, folders, and widgets will be reset to defaults. Installed apps are never deleted.") },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; onResetLayout() }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AppDrawerSettingsScreen(
    preferences: LauncherPreferences,
    hiddenPackages: Set<String>,
    allApps: List<InstalledApp>,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onUnhideApp: (String) -> Unit,
    onBack: () -> Unit
) {
    val hiddenApps = remember(hiddenPackages, allApps) {
        allApps.filter { it.packageName in hiddenPackages }
    }

    SettingsScaffold(title = "App Drawer", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Organization") {
                    SwitchRow(
                        title = "Alphabetical Sorting",
                        subtitle = "Sort A–Z instead of most frequently used",
                        checked = preferences.appDrawerSortAlphabetical,
                        onCheckedChange = { c -> onUpdate { it.copy(appDrawerSortAlphabetical = c) } }
                    )
                    SwitchRow(
                        title = "Show Category Chips",
                        subtitle = "Filter installed apps by category",
                        checked = preferences.appDrawerShowCategories,
                        onCheckedChange = { c -> onUpdate { it.copy(appDrawerShowCategories = c) } }
                    )
                    SwitchRow(
                        title = "Show Recently Used",
                        subtitle = "Display your latest launched apps on top",
                        checked = preferences.appDrawerShowRecent,
                        onCheckedChange = { c -> onUpdate { it.copy(appDrawerShowRecent = c) } }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Hidden Apps (${hiddenApps.size})") {
                    if (hiddenApps.isEmpty()) {
                        Text(
                            text = "No hidden apps. Long-press any app to hide it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        hiddenApps.forEach { app ->
                            GlassSettingsRow(
                                icon = Icons.Rounded.Restore,
                                iconTint = MaterialTheme.colorScheme.primary,
                                title = app.label,
                                subtitle = app.packageName,
                                trailingText = "Show",
                                onClick = { onUnhideApp(app.packageName) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IconSettingsScreen(
    preferences: LauncherPreferences,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = "Icons & Badges", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Icon Style") {
                    IconShapePicker(
                        selected = preferences.iconShape,
                        accent = MaterialTheme.colorScheme.primary,
                        onSelect = { shape -> onUpdate { it.copy(iconShape = shape) } }
                    )
                    LabeledSliderRow(
                        title = "Icon Size",
                        valueText = "${preferences.iconSizeDp.roundToInt()} dp",
                        value = preferences.iconSizeDp,
                        valueRange = 44f..68f,
                        onValueChange = { v -> onUpdate { it.copy(iconSizeDp = v) } }
                    )
                }
            }
            item {
                SettingsSectionCard(header = "Labels & Badges") {
                    SwitchRow(
                        title = "Show App Labels",
                        subtitle = "Display app names underneath home icons",
                        checked = preferences.showAppLabels,
                        onCheckedChange = { c -> onUpdate { it.copy(showAppLabels = c) } }
                    )
                    SwitchRow(
                        title = "Notification Badges",
                        subtitle = "Requires authorized Notification Access",
                        checked = preferences.iconBadgesEnabled,
                        onCheckedChange = { c -> onUpdate { it.copy(iconBadgesEnabled = c) } }
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeSettingsScreen(
    preferences: LauncherPreferences,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = "Themes & Liquid Glass", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Appearance") {
                    EnumChipSelectorRow(
                        title = "Theme Mode",
                        entries = ThemeMode.entries,
                        selected = preferences.themeMode,
                        labelOf = { it.label },
                        onSelect = { mode -> onUpdate { it.copy(themeMode = mode) } }
                    )
                    AccentColorPicker(
                        selected = preferences.accentColor,
                        onSelect = { color -> onUpdate { it.copy(accentColor = color) } }
                    )
                }
            }
            item {
                SettingsSectionCard(header = "Liquid Glass & Motion") {
                    LabeledSliderRow(
                        title = "Blur / Frosted Intensity",
                        valueText = "${(preferences.blurIntensity * 100).roundToInt()}%",
                        value = preferences.blurIntensity,
                        valueRange = 0.1f..1.0f,
                        onValueChange = { v -> onUpdate { it.copy(blurIntensity = v) } }
                    )
                    EnumChipSelectorRow(
                        title = "Animation Feel",
                        entries = AnimationStyle.entries,
                        selected = preferences.animationStyle,
                        labelOf = { it.label },
                        onSelect = { style -> onUpdate { it.copy(animationStyle = style) } }
                    )
                }
            }
        }
    }
}

@Composable
fun GestureSettingsScreen(
    preferences: LauncherPreferences,
    systemControls: SystemControlHelper,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val accessibilityOn = remember { NovaAccessibilityService.isServiceEnabled(context) }

    SettingsScaffold(title = "Gestures", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Home Screen Gestures") {
                    GesturePickerRow(
                        title = "Swipe Up",
                        selected = preferences.swipeUpAction,
                        onSelect = { action -> onUpdate { it.copy(swipeUpAction = action) } }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    GesturePickerRow(
                        title = "Swipe Down",
                        selected = preferences.swipeDownAction,
                        onSelect = { action -> onUpdate { it.copy(swipeDownAction = action) } }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    GesturePickerRow(
                        title = "Double Tap",
                        selected = preferences.doubleTapAction,
                        onSelect = { action -> onUpdate { it.copy(doubleTapAction = action) } }
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Double-Tap to Lock Permission") {
                    GlassSettingsRow(
                        icon = if (accessibilityOn) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        iconTint = if (accessibilityOn) Color(0xFF34C759) else Color(0xFFFF9F0A),
                        title = if (accessibilityOn) "Gesture Lock Service Enabled" else "Enable Gesture Lock Service",
                        subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            "Optional Accessibility Service used ONLY to lock the screen on double-tap. Never reads screen content."
                        } else {
                            "Double-tap system lock requires Android 9.0+. Nova Lock Screen preview works on all versions."
                        },
                        trailingText = if (accessibilityOn) "Active" else "Open",
                        onClick = { systemControls.openAccessibilitySettings() }
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetAndLockSettingsScreen(
    preferences: LauncherPreferences,
    systemControls: SystemControlHelper,
    onUpdate: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onAddBuiltInWidget: (BuiltInWidgetType, WidgetSize) -> Unit,
    onRequestAndroidWidget: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notifGranted = remember { NovaNotificationListenerService.isPermissionGranted(context) }

    SettingsScaffold(title = "Widgets & Lock Screen", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Home Widgets") {
                    SwitchRow(
                        title = "Show Widgets on Home Page",
                        subtitle = "Display Clock, Weather, Battery & Calendar cards",
                        checked = preferences.showWidgetsOnHome,
                        onCheckedChange = { c -> onUpdate { it.copy(showWidgetsOnHome = c) } }
                    )
                    SwitchRow(
                        title = "Use Celsius (°C)",
                        subtitle = "Switch off for Fahrenheit (°F)",
                        checked = preferences.weatherTempUnitCelsius,
                        onCheckedChange = { c -> onUpdate { it.copy(weatherTempUnitCelsius = c) } }
                    )
                    var cityDraft by remember(preferences.weatherCityLabel) {
                        mutableStateOf(preferences.weatherCityLabel)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = cityDraft,
                            onValueChange = { cityDraft = it },
                            label = { Text("Weather City Label") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { onUpdate { it.copy(weatherCityLabel = cityDraft.trim().ifEmpty { "Local" }) } }) {
                            Text("Save")
                        }
                    }
                }
            }

            item {
                SettingsSectionCard(header = "Add Widgets") {
                    BuiltInWidgetType.entries.forEach { type ->
                        GlassSettingsRow(
                            icon = Icons.Rounded.Widgets,
                            iconTint = MaterialTheme.colorScheme.primary,
                            title = "Add ${type.label} Widget",
                            trailingText = "Add",
                            onClick = {
                                onAddBuiltInWidget(
                                    type,
                                    if (type == BuiltInWidgetType.MUSIC) WidgetSize.WIDE else WidgetSize.SMALL
                                )
                            }
                        )
                    }
                    GlassSettingsRow(
                        icon = Icons.Rounded.Widgets,
                        iconTint = Color(0xFF30D1C2),
                        title = "Add Android App Widget",
                        subtitle = "Pick from installed app widgets",
                        trailingText = "Browse",
                        onClick = onRequestAndroidWidget
                    )
                }
            }

            item {
                SettingsSectionCard(header = "Nova Lock Screen") {
                    SwitchRow(
                        title = "24-Hour Clock Format",
                        subtitle = "Applies to Clock widget & Lock Screen",
                        checked = preferences.lockScreenClock24Hour,
                        onCheckedChange = { c -> onUpdate { it.copy(lockScreenClock24Hour = c) } }
                    )
                    SwitchRow(
                        title = "Notification Preview",
                        subtitle = "Show authorized notifications on Nova Lock Screen",
                        checked = preferences.lockScreenShowNotifications,
                        onCheckedChange = { c -> onUpdate { it.copy(lockScreenShowNotifications = c) } }
                    )
                    GlassSettingsRow(
                        icon = Icons.Rounded.Security,
                        iconTint = if (notifGranted) Color(0xFF34C759) else Color(0xFFFF9F0A),
                        title = if (notifGranted) "Notification Access Granted" else "Grant Notification Access",
                        subtitle = "Strictly local preview; never leaves your device",
                        onClick = { systemControls.openNotificationAccessSettings() }
                    )
                    GlassSettingsRow(
                        icon = Icons.Rounded.Lock,
                        iconTint = Color(0xFF8E5CF6),
                        title = "Preview Nova Lock Screen",
                        subtitle = "View clock, wallpaper & notification cards",
                        onClick = onOpenLockPreview
                    )
                }
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(
    onExportJson: suspend () -> String,
    onImportJson: suspend (String) -> Result<Unit>,
    onMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var jsonText by remember { mutableStateOf("") }

    SettingsScaffold(title = "Backup & Restore", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Export your Nova preferences, home layout, folders, dock, hidden apps, and widgets as portable JSON. You can copy it or paste a saved backup below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                val exported = onExportJson()
                                jsonText = exported
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("Nova Backup", exported))
                                onMessage("Backup generated & copied to clipboard")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Export Backup") }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val result = onImportJson(jsonText)
                                if (result.isFailure) {
                                    onMessage("Invalid backup JSON: ${result.exceptionOrNull()?.message}")
                                }
                            }
                        },
                        enabled = jsonText.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Restore JSON") }
                }
            }
            item {
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = { Text("Backup JSON") },
                    minLines = 10,
                    maxLines = 20,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AboutScreen(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = "About Nova iOS Launcher", onBack = onBack) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSectionCard(header = "Application") {
                    GlassSettingsRow(
                        icon = Icons.Rounded.Info,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Nova iOS Launcher",
                        subtitle = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Original Liquid Glass Android Launcher",
                        onClick = {}
                    )
                    GlassSettingsRow(
                        icon = Icons.Rounded.Home,
                        iconTint = if (isDefaultLauncher) Color(0xFF34C759) else Color(0xFFFF9F0A),
                        title = if (isDefaultLauncher) "Active Default Launcher" else "Set as Default Launcher",
                        subtitle = "Android 8.0+ (API 26–35)",
                        onClick = onSetDefaultLauncher
                    )
                    GlassSettingsRow(
                        icon = Icons.Rounded.Refresh,
                        iconTint = Color(0xFF30D1C2),
                        title = "Replay Welcome Guide",
                        subtitle = "Review onboarding & permission explanations",
                        onClick = onReplayOnboarding
                    )
                }
            }
            item {
                SettingsSectionCard(header = "Privacy & Permissions") {
                    Text(
                        text = "Nova iOS Launcher is designed for privacy:\n" +
                            "• Zero tracking, zero analytics SDKs, zero cloud data collection.\n" +
                            "• Installed app lists remain strictly on your device.\n" +
                            "• Notification Access is optional and only used to display local previews and icon badges.\n" +
                            "• Accessibility Service is optional and only used to trigger the system lock action on double-tap.\n" +
                            "• Nova never bypasses Android lock-screen security.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun GesturePickerRow(
    title: String,
    selected: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Column(horizontalAlignment = Alignment.End) {
            TextButton(onClick = { expanded = true }) {
                Text(selected.label)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                GestureAction.entries.forEach { action ->
                    DropdownMenuItem(
                        text = { Text(action.label) },
                        onClick = {
                            expanded = false
                            onSelect(action)
                        }
                    )
                }
            }
        }
    }
}
