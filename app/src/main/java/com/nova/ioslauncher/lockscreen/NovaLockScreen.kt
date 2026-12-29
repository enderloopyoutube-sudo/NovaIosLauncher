package com.nova.ioslauncher.lockscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.ioslauncher.domain.BatterySnapshot
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.NotificationPreview
import com.nova.ioslauncher.services.NovaNotificationListenerService
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.wallpaper.ProceduralWallpaperView
import com.nova.ioslauncher.wallpaper.WallpaperCatalog
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * iOS-inspired Lock Screen interface & preview overlay.
 * Explicitly respects Android OS lock-screen security — never bypasses system PIN/biometric locks.
 */
@Composable
fun NovaLockScreen(
    preferences: LauncherPreferences,
    battery: BatterySnapshot,
    notifications: List<NotificationPreview>,
    flashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenWallpaperStudio: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val notificationAccessGranted = remember {
        NovaNotificationListenerService.isPermissionGranted(context)
    }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val date = remember(nowMillis) { Date(nowMillis) }
    val timeText = remember(date, preferences.lockScreenClock24Hour) {
        SimpleDateFormat(if (preferences.lockScreenClock24Hour) "HH:mm" else "h:mm", Locale.getDefault()).format(date)
    }
    val dateText = remember(date) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(date)
    }
    val wallpaper = remember(preferences.lockScreenWallpaperId) {
        WallpaperCatalog.findById(preferences.lockScreenWallpaperId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onVerticalDrag = { _, delta -> dragAccumulator += delta },
                    onDragEnd = {
                        if (dragAccumulator < -120f) onDismiss()
                        dragAccumulator = 0f
                    }
                )
            }
    ) {
        ProceduralWallpaperView(design = wallpaper, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.45f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with lock icon & battery
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Nova Lock",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = if (battery.isCharging) Color(0xFF34C759) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${battery.percent}%",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(38.dp))

            // Date & Large iOS-inspired Digital Clock
            Text(
                text = dateText,
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 82.sp,
                fontWeight = FontWeight.Thin,
                letterSpacing = (-3).sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Notification Previews (authorized NotificationListenerService only)
            if (preferences.lockScreenShowNotifications) {
                if (!notificationAccessGranted) {
                    LiquidGlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Notification Preview (Optional)",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Grant Notification Access in Android Settings to preview notifications here. Content stays strictly on your device and Nova never bypasses Android lock security.",
                                color = Color.White.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            TextButton(onClick = onRequestNotificationAccess) {
                                Text("Enable Notification Access", color = Color(0xFF64D2FF))
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (notifications.isEmpty()) {
                            item {
                                LiquidGlassPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = "No new notifications",
                                        color = Color.White.copy(alpha = 0.75f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(notifications, key = { it.key }) { item ->
                                LiquidGlassPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.appLabel,
                                                color = Color.White.copy(alpha = 0.75f),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.postTime)),
                                                color = Color.White.copy(alpha = 0.6f),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = item.title,
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.text.isNotBlank()) {
                                            Text(
                                                text = item.text,
                                                color = Color.White.copy(alpha = 0.85f),
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (!notificationAccessGranted && preferences.lockScreenShowNotifications) {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Bottom quick buttons (Flashlight, Wallpaper, Dismiss hint)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (flashlightOn) Color.White else Color.Black.copy(alpha = 0.35f))
                        .clickable(onClick = onToggleFlashlight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = "Flashlight",
                        tint = if (flashlightOn) Color.Black else Color.White
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onDismiss() }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Return Home",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "Swipe up to close preview",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable { onDismiss(); onOpenWallpaperStudio() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = "Customize Wallpaper",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .width(134.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .clickable { onDismiss() }
            )
        }
    }
}
