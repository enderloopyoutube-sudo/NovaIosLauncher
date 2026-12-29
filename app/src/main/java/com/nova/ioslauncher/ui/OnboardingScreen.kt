package com.nova.ioslauncher.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nova.ioslauncher.wallpaper.ProceduralWallpaperView
import com.nova.ioslauncher.wallpaper.WallpaperCatalog
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onComplete: () -> Unit
) {
    val glass = LocalNovaGlass.current
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        ProceduralWallpaperView(
            design = WallpaperCatalog.findById("nova_grad_01"),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onComplete) {
                    Text("Skip", color = Color.White.copy(alpha = 0.85f))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> OnboardingPage(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Welcome to\nNova iOS Launcher",
                        description = "A smooth, Liquid Glass Android home experience with original icons, smart folders, fluid animations, and zero bloat."
                    )
                    1 -> OnboardingPage(
                        icon = Icons.Rounded.Widgets,
                        title = "Widgets, Control Center & 56 Wallpapers",
                        description = "Customize your home grid, dock, Clock/Calendar/Weather/Battery/Music widgets, Android App Widgets, and 56 original procedural wallpapers."
                    )
                    2 -> OnboardingPage(
                        icon = Icons.Rounded.Security,
                        title = "Privacy First Permissions",
                        description = "Nova only requests permissions when you enable a feature:\n• Notification Access: Lock Screen previews & badges\n• Accessibility (optional): Double-tap to lock\n• Camera (optional): Control Center flashlight\n\nNo personal data is collected or uploaded.",
                        actionLabel = "Review Notification Access",
                        onAction = onOpenNotificationSettings
                    )
                    3 -> OnboardingPage(
                        icon = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                        title = if (isDefaultLauncher) "Nova is Ready!" else "Set as Default Launcher",
                        description = if (isDefaultLauncher) {
                            "Nova iOS Launcher is already your default Home app. Tap Get Started to customize your screen."
                        } else {
                            "Select Nova iOS Launcher as your default Home app so pressing Home always returns to your personalized layout."
                        },
                        actionLabel = if (isDefaultLauncher) null else "Set Default Launcher",
                        onAction = onSetDefaultLauncher
                    )
                }
            }

            // Pager Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 18.dp)
            ) {
                repeat(4) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(if (active) 24.dp else 8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(if (active) glass.accent else Color.White.copy(alpha = 0.35f))
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < 3) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onComplete()
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = glass.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (pagerState.currentPage < 3) "Continue" else "Get Started",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassPanel(
            modifier = Modifier.size(104.dp),
            shape = RoundedCornerShape(30.dp),
            elevated = true
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = description,
            color = Color.White.copy(alpha = 0.86f),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(22.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(actionLabel, color = Color.White)
            }
        }
    }
}
