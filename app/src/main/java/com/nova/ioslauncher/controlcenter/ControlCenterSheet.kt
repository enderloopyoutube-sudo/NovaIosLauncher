package com.nova.ioslauncher.controlcenter

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.ioslauncher.domain.BatterySnapshot
import com.nova.ioslauncher.services.SystemControlHelper
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.ui.LocalNovaGlass

@Composable
fun ControlCenterSheet(
    battery: BatterySnapshot,
    flashlightOn: Boolean,
    systemControls: SystemControlHelper,
    onToggleFlashlight: () -> Unit,
    onDismiss: () -> Unit,
    onOpenWallpaperStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockScreen: () -> Unit
) {
    val glass = LocalNovaGlass.current
    var wifiActive by remember { mutableStateOf(systemControls.isWifiEnabled()) }
    var btActive by remember { mutableStateOf(systemControls.isBluetoothEnabled()) }
    var autoRotate by remember { mutableStateOf(systemControls.isAutoRotateEnabled()) }
    var brightness by remember { mutableFloatStateOf(systemControls.getBrightnessFraction()) }
    var volume by remember { mutableFloatStateOf(systemControls.getMusicVolumeFraction()) }
    var showWriteSettingsHint by remember { mutableStateOf(!systemControls.canWriteSystemSettings()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xD80A1124), Color(0xEE050912))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${battery.percent}% · ${battery.chargingType} · ${battery.health}",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Connectivity & Media Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassPanel(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RoundControlToggle(
                                icon = Icons.Rounded.Wifi,
                                label = "Wi-Fi",
                                active = wifiActive,
                                activeColor = glass.accent,
                                onClick = {
                                    systemControls.openWifiSettings()
                                    wifiActive = systemControls.isWifiEnabled()
                                }
                            )
                            RoundControlToggle(
                                icon = Icons.Rounded.Bluetooth,
                                label = "Bluetooth",
                                active = btActive,
                                activeColor = Color(0xFF0A84FF),
                                onClick = {
                                    systemControls.openBluetoothSettings()
                                    btActive = systemControls.isBluetoothEnabled()
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            RoundControlToggle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                label = "Airplane",
                                active = false,
                                activeColor = Color(0xFFFF9F0A),
                                onClick = { systemControls.openAirplaneSettings() }
                            )
                            RoundControlToggle(
                                icon = Icons.Rounded.DoNotDisturbOn,
                                label = "Focus",
                                active = false,
                                activeColor = Color(0xFF8E5CF6),
                                onClick = { systemControls.openDoNotDisturbSettings() }
                            )
                        }
                    }
                }

                // Media Transport Glass Tile
                LiquidGlassPanel(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFFF4D8D), Color(0xFF5E5CE6)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (systemControls.isMusicActive()) "Playing Audio" else "Media Ready",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = { systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                            }
                            IconButton(
                                onClick = { systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color.White)
                            }
                            IconButton(
                                onClick = { systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Brightness & Volume Sliders
            LiquidGlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.BrightnessHigh,
                            contentDescription = "Brightness",
                            tint = Color(0xFFFFD60A),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Brightness", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${(brightness * 100).toInt()}%",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Slider(
                        value = brightness,
                        onValueChange = { value ->
                            brightness = value
                            if (!systemControls.setBrightnessFraction(value)) {
                                showWriteSettingsHint = true
                            }
                        },
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color(0xFFFFD60A),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    if (showWriteSettingsHint && !systemControls.canWriteSystemSettings()) {
                        Text(
                            text = "Tap here to allow Modify System Settings for direct brightness & rotation control",
                            color = glass.accent,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.clickable { systemControls.openWriteSettingsPermission() }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.VolumeUp,
                            contentDescription = "Volume",
                            tint = glass.accent,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable { systemControls.openVolumePanel() }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Media Volume", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${(volume * 100).toInt()}%",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Slider(
                        value = volume,
                        onValueChange = { value ->
                            volume = value
                            systemControls.setMusicVolumeFraction(value)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = glass.accent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }
            }

            // Utility Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlActionTile(
                    icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = "Flashlight",
                    subtitle = if (flashlightOn) "On" else "Off",
                    active = flashlightOn,
                    activeColor = Color(0xFFFFD60A),
                    modifier = Modifier.weight(1f),
                    onClick = onToggleFlashlight
                )
                ControlActionTile(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Rotation",
                    subtitle = if (autoRotate) "Auto" else "Locked",
                    active = autoRotate,
                    activeColor = Color(0xFFFF6B4A),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        systemControls.toggleAutoRotate()
                        autoRotate = systemControls.isAutoRotateEnabled()
                    }
                )
            }

            // Battery Info Card
            LiquidGlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { systemControls.openBatterySettings() },
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = if (battery.isCharging || battery.percent > 30) Color(0xFF34C759) else Color(0xFFFF453A),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Battery · ${battery.percent}%",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${battery.chargingType} · ${battery.temperatureC}°C · Health: ${battery.health}",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text("Details", color = glass.accent, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Launcher Shortcuts Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlActionTile(
                    icon = Icons.Rounded.Wallpaper,
                    title = "Wallpapers",
                    subtitle = "56 Designs",
                    active = false,
                    activeColor = glass.accent,
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenWallpaperStudio() }
                )
                ControlActionTile(
                    icon = Icons.Rounded.Lock,
                    title = "Lock UI",
                    subtitle = "Preview",
                    active = false,
                    activeColor = Color(0xFF8E5CF6),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenLockScreen() }
                )
                ControlActionTile(
                    icon = Icons.Rounded.Settings,
                    title = "Settings",
                    subtitle = "Customize",
                    active = false,
                    activeColor = Color(0xFF30D1C2),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenSettings() }
                )
            }
        }
    }
}

@Composable
private fun RoundControlToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun ControlActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassPanel(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        tintColor = if (active) activeColor.copy(alpha = 0.35f) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) activeColor else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
