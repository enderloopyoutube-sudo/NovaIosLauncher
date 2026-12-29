package com.nova.ioslauncher.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.nova.ioslauncher.domain.BatterySnapshot
import com.nova.ioslauncher.domain.BuiltInWidgetType
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.MediaSnapshot
import com.nova.ioslauncher.domain.PlacedWidget
import com.nova.ioslauncher.domain.WidgetSize
import com.nova.ioslauncher.services.SystemControlHelper
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.ui.LocalNovaGlass
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NovaWidgetCard(
    widget: PlacedWidget,
    preferences: LauncherPreferences,
    battery: BatterySnapshot,
    media: MediaSnapshot,
    systemControls: SystemControlHelper,
    appWidgetHost: AppWidgetHost?,
    onCycleSize: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    val heightDp = when (widget.size) {
        WidgetSize.SMALL, WidgetSize.WIDE -> 112.dp
        WidgetSize.MEDIUM, WidgetSize.LARGE -> 168.dp
    }

    Box(modifier = modifier) {
        LiquidGlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp)
                .combinedClickable(
                    onClick = {
                        when (widget.type) {
                            BuiltInWidgetType.BATTERY -> systemControls.openBatterySettings()
                            else -> Unit
                        }
                    },
                    onLongClick = { menuOpen = true }
                ),
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 6.dp
        ) {
            when {
                widget.appWidgetId != null && appWidgetHost != null -> {
                    AndroidAppWidgetContainer(
                        appWidgetId = widget.appWidgetId,
                        appWidgetHost = appWidgetHost,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    )
                }
                widget.type == BuiltInWidgetType.CLOCK -> ClockWidgetContent(preferences.lockScreenClock24Hour)
                widget.type == BuiltInWidgetType.CALENDAR -> CalendarWidgetContent()
                widget.type == BuiltInWidgetType.WEATHER -> WeatherWidgetContent(
                    city = preferences.weatherCityLabel,
                    celsius = preferences.weatherTempUnitCelsius
                )
                widget.type == BuiltInWidgetType.BATTERY -> BatteryWidgetContent(battery)
                widget.type == BuiltInWidgetType.MUSIC -> MusicWidgetContent(media, systemControls)
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(widget.label, color = Color.White)
                    }
                }
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text("Resize (${widget.size.label})") },
                onClick = {
                    menuOpen = false
                    onCycleSize()
                }
            )
            DropdownMenuItem(
                text = { Text("Remove Widget") },
                leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null) },
                onClick = {
                    menuOpen = false
                    onRemove()
                }
            )
        }
    }
}

@Composable
private fun AndroidAppWidgetContainer(
    appWidgetId: Int,
    appWidgetHost: AppWidgetHost,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = {
            val mgr = AppWidgetManager.getInstance(context)
            val info = mgr.getAppWidgetInfo(appWidgetId)
            val hostView: AppWidgetHostView = appWidgetHost.createView(context, appWidgetId, info)
            hostView.setAppWidget(appWidgetId, info)
            hostView
        }
    )
}

@Composable
private fun ClockWidgetContent(use24Hour: Boolean) {
    val accent = LocalNovaGlass.current.accent
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val date = remember(nowMillis) { Date(nowMillis) }
    val timeText = remember(date, use24Hour) {
        SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm", Locale.getDefault()).format(date)
    }
    val amPm = remember(date, use24Hour) {
        if (use24Hour) "" else SimpleDateFormat("a", Locale.getDefault()).format(date)
    }
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal analog dial
        Canvas(modifier = Modifier.size(56.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f
            drawCircle(color = Color.White.copy(alpha = 0.14f), radius = r)
            drawCircle(color = Color.White.copy(alpha = 0.35f), radius = r, style = Stroke(1.5f))

            val hourAngle = ((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f - 90f) * (Math.PI / 180.0)
            val minAngle = (cal.get(Calendar.MINUTE) * 6f - 90f) * (Math.PI / 180.0)
            val secAngle = (cal.get(Calendar.SECOND) * 6f - 90f) * (Math.PI / 180.0)

            drawLine(
                Color.White, center,
                Offset(center.x + (cos(hourAngle) * r * 0.48).toFloat(), center.y + (sin(hourAngle) * r * 0.48).toFloat()),
                strokeWidth = 4.5f, cap = StrokeCap.Round
            )
            drawLine(
                Color.White, center,
                Offset(center.x + (cos(minAngle) * r * 0.7).toFloat(), center.y + (sin(minAngle) * r * 0.7).toFloat()),
                strokeWidth = 3f, cap = StrokeCap.Round
            )
            drawLine(
                accent, center,
                Offset(center.x + (cos(secAngle) * r * 0.78).toFloat(), center.y + (sin(secAngle) * r * 0.78).toFloat()),
                strokeWidth = 1.8f, cap = StrokeCap.Round
            )
            drawCircle(accent, radius = 3.5f, center = center)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1).sp
            )
            Text(
                text = if (amPm.isNotEmpty()) amPm else "Local Time",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun CalendarWidgetContent() {
    val now = remember { Date() }
    val weekday = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now).uppercase() }
    val dayNumber = remember(now) { SimpleDateFormat("d", Locale.getDefault()).format(now) }
    val monthYear = remember(now) { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = weekday,
            color = Color(0xFFFF6B4A),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Text(
            text = dayNumber,
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 36.sp
        )
        Text(
            text = monthYear,
            color = Color.White.copy(alpha = 0.78f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeatherWidgetContent(city: String, celsius: Boolean) {
    val tempDisplay = if (celsius) "24°" else "75°"
    val rangeDisplay = if (celsius) "H:28° L:18°" else "H:82° L:64°"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0x551D4ED8), Color(0x3338BDF8))
                )
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = city,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = "Sunny",
                tint = Color(0xFFFFD60A),
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = tempDisplay,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Light
        )
        Text(
            text = "Clear · $rangeDisplay",
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun BatteryWidgetContent(battery: BatterySnapshot) {
    val ringColor = when {
        battery.isCharging -> Color(0xFF34C759)
        battery.percent <= 20 -> Color(0xFFFF453A)
        battery.percent <= 40 -> Color(0xFFFFD60A)
        else -> Color(0xFF30D158)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx())
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = (battery.percent / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx())
                )
            }
            Icon(
                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${battery.percent}%",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = battery.chargingType,
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = battery.health,
                color = ringColor,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun MusicWidgetContent(media: MediaSnapshot, systemControls: SystemControlHelper) {
    var localPlaying by remember(media.isPlaying) { mutableStateOf(media.isPlaying) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF4D8D), Color(0xFF8E5CF6))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = "Music",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (localPlaying) "Now Playing" else media.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (localPlaying) "Media Controls Active" else media.artist,
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = { systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
                .clickable {
                    localPlaying = !localPlaying
                    systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (localPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = "Play/Pause",
                tint = Color.White
            )
        }
        IconButton(onClick = { systemControls.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
        }
    }
}
