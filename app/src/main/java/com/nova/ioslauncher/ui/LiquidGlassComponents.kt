package com.nova.ioslauncher.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.ioslauncher.NovaLauncherApp
import com.nova.ioslauncher.domain.AnimationStyle
import com.nova.ioslauncher.domain.IconShapeOption
import com.nova.ioslauncher.domain.InstalledApp

/**
 * Translucent Liquid Glass panel with subtle top sheen and luminous border highlight.
 */
@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    elevated: Boolean = false,
    tintColor: Color? = null,
    borderColor: Color? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalNovaGlass.current
    val base = tintColor ?: if (elevated) glass.glassSurfaceElevated else glass.glassSurface
    val border = borderColor ?: glass.glassBorder
    val highlight = glass.glassHighlight

    Box(
        modifier = modifier
            .then(
                if (shadowElevation > 0.dp) Modifier.shadow(shadowElevation, shape, clip = false)
                else Modifier
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        base.copy(alpha = (base.alpha + 0.08f).coerceAtMost(0.95f)),
                        base,
                        base.copy(alpha = (base.alpha - 0.05f).coerceAtLeast(0.15f))
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .drawBehind {
                // Specular top sheen imitating liquid glass refraction
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(highlight, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.42f
                    )
                )
            }
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        border,
                        border.copy(alpha = border.alpha * 0.35f),
                        border.copy(alpha = border.alpha * 0.7f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun AppIconImage(
    packageName: String,
    appLabel: String,
    sizeDp: Dp,
    shapeOption: IconShapeOption,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appRepo = remember(context) {
        (context.applicationContext as NovaLauncherApp).appRepository
    }
    var bitmap by remember(packageName) { mutableStateOf<Bitmap?>(appRepo.getCachedIcon(packageName)) }

    LaunchedEffect(packageName) {
        if (bitmap == null) {
            bitmap = appRepo.loadAppIcon(packageName)
        }
    }

    val shape = remember(shapeOption) { iconShapeFor(shapeOption) }
    val monogram = remember(appLabel) {
        appLabel.trim().take(1).uppercase().ifEmpty { "A" }
    }
    val fallbackColor = remember(packageName) {
        val palette = listOf(
            Color(0xFF0A84FF), Color(0xFF30D1C2), Color(0xFFFF6B4A),
            Color(0xFF8E5CF6), Color(0xFF34C759), Color(0xFFFF4D8D),
            Color(0xFFFFB340), Color(0xFF5E5CE6)
        )
        palette[kotlin.math.abs(packageName.hashCode()) % palette.size]
    }

    Box(modifier = modifier.size(sizeDp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(4.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.35f))
                .clip(shape)
                .background(if (bitmap != null) Color.White.copy(alpha = 0.08f) else fallbackColor),
            contentAlignment = Alignment.Center
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded.asImageBitmap(),
                    contentDescription = appLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = monogram,
                    color = Color.White,
                    fontSize = (sizeDp.value * 0.42f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(if (badgeCount > 9) 20.dp else 18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun BouncyIconSlot(
    app: InstalledApp,
    iconSizeDp: Dp,
    shapeOption: IconShapeOption,
    showLabel: Boolean,
    badgeCount: Int = 0,
    animationStyle: AnimationStyle = AnimationStyle.SMOOTH,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = when (animationStyle) {
            AnimationStyle.REDUCED -> spring(stiffness = Spring.StiffnessHigh)
            AnimationStyle.SNAPPY -> spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
            AnimationStyle.FLUID -> spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow)
            AnimationStyle.SMOOTH -> spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "iconScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconImage(
            packageName = app.packageName,
            appLabel = app.label,
            sizeDp = iconSizeDp,
            shapeOption = shapeOption,
            badgeCount = badgeCount
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GlassSettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
