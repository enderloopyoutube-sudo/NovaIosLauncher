package com.nova.ioslauncher.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.ioslauncher.domain.AccentColorOption
import com.nova.ioslauncher.domain.AnimationStyle
import com.nova.ioslauncher.domain.IconShapeOption
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.ThemeMode

data class NovaGlassTokens(
    val isDark: Boolean,
    val accent: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val textOnWallpaper: Color,
    val textSecondaryOnWallpaper: Color,
    val blurIntensity: Float,
    val animationStyle: AnimationStyle,
    val iconShape: IconShapeOption
)

val LocalNovaGlass = staticCompositionLocalOf {
    NovaGlassTokens(
        isDark = true,
        accent = Color(0xFF0A84FF),
        glassSurface = Color(0x66141928),
        glassSurfaceElevated = Color(0x991A2236),
        glassBorder = Color(0x3DFFFFFF),
        glassHighlight = Color(0x28FFFFFF),
        textOnWallpaper = Color.White,
        textSecondaryOnWallpaper = Color(0xCCFFFFFF),
        blurIntensity = 0.72f,
        animationStyle = AnimationStyle.SMOOTH,
        iconShape = IconShapeOption.SQUIRCLE
    )
}

private val NovaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Thin,
        fontSize = 72.sp,
        lineHeight = 76.sp,
        letterSpacing = (-2.0).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp
    )
)

fun iconShapeFor(option: IconShapeOption): Shape = when (option) {
    IconShapeOption.SQUIRCLE -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val c = w * 0.22f
        moveTo(w * 0.5f, 0f)
        cubicTo(w - c * 0.3f, 0f, w, c * 0.3f, w, h * 0.5f)
        cubicTo(w, h - c * 0.3f, w - c * 0.3f, h, w * 0.5f, h)
        cubicTo(c * 0.3f, h, 0f, h - c * 0.3f, 0f, h * 0.5f)
        cubicTo(0f, c * 0.3f, c * 0.3f, 0f, w * 0.5f, 0f)
        close()
    }
    IconShapeOption.ROUNDED -> RoundedCornerShape(24)
    IconShapeOption.CIRCLE -> CircleShape
    IconShapeOption.PEBBLE -> RoundedCornerShape(
        topStartPercent = 36,
        topEndPercent = 24,
        bottomEndPercent = 36,
        bottomStartPercent = 24
    )
}

@Composable
fun NovaIosLauncherTheme(
    preferences: LauncherPreferences,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (preferences.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val accent = Color(preferences.accentColor.hex)
    val blur = preferences.blurIntensity.coerceIn(0.1f, 1.0f)

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = Color(0xFF64D2FF),
            tertiary = Color(0xFFBF5AF2),
            background = Color(0xFF070A12),
            onBackground = Color(0xFFF5F7FA),
            surface = Color(0xFF101522),
            onSurface = Color(0xFFF5F7FA),
            surfaceVariant = Color(0xFF1C2336),
            onSurfaceVariant = Color(0xFFB4BED2),
            outline = Color(0x33FFFFFF)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = Color(0xFF007AFF),
            tertiary = Color(0xFFAF52DE),
            background = Color(0xFFF2F5FC),
            onBackground = Color(0xFF0E1420),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0E1420),
            surfaceVariant = Color(0xFFE4EAF5),
            onSurfaceVariant = Color(0xFF4F5C73),
            outline = Color(0x260E1420)
        )
    }

    val glassTokens = NovaGlassTokens(
        isDark = useDark,
        accent = accent,
        glassSurface = if (useDark) {
            Color(0xFF111829).copy(alpha = 0.28f + blur * 0.34f)
        } else {
            Color(0xFFFFFFFF).copy(alpha = 0.34f + blur * 0.34f)
        },
        glassSurfaceElevated = if (useDark) {
            Color(0xFF172036).copy(alpha = 0.45f + blur * 0.35f)
        } else {
            Color(0xFFF9FBFF).copy(alpha = 0.52f + blur * 0.34f)
        },
        glassBorder = if (useDark) {
            Color.White.copy(alpha = 0.14f + blur * 0.14f)
        } else {
            Color.White.copy(alpha = 0.52f + blur * 0.25f)
        },
        glassHighlight = Color.White.copy(alpha = if (useDark) 0.14f else 0.38f),
        textOnWallpaper = Color.White,
        textSecondaryOnWallpaper = Color(0xCCFFFFFF),
        blurIntensity = blur,
        animationStyle = preferences.animationStyle,
        iconShape = preferences.iconShape
    )

    CompositionLocalProvider(LocalNovaGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NovaTypography,
            content = content
        )
    }
}

fun accentColor(option: AccentColorOption): Color = Color(option.hex)
