package com.nova.ioslauncher.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.Color
import com.nova.ioslauncher.domain.WallpaperCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class WallpaperDesign(
    val id: String,
    val title: String,
    val category: WallpaperCategory,
    val colors: List<Long>,
    val accentHex: Long,
    val pattern: WallpaperPattern,
    val seed: Int
) {
    val composeColors: List<Color> get() = colors.map { Color(it) }
}

enum class WallpaperPattern {
    AURORA_MESH,
    HORIZON_MOUNTAINS,
    SILK_WAVES,
    ORBITAL_RINGS,
    PRISM_DIAGONAL,
    STARFIELD_NEBULA,
    SUNSET_DUNES,
    GLASS_SPHERES
}

/**
 * 56 original procedural wallpaper designs (14 Nature, 14 Abstract, 14 Gradient, 14 Dark).
 * All artwork is generated mathematically on-device — zero copyrighted assets, ultra-crisp at any resolution.
 */
object WallpaperCatalog {

    val all: List<WallpaperDesign> = buildList {
        // --- 14 Gradient Wallpapers ---
        val gradients = listOf(
            Triple("Nova Horizon", listOf(0xFF0A194E, 0xFF1E56A0, 0xFF38BDF8, 0xFFA5F3FC), 0xFF38BDF8),
            Triple("Prism Dawn", listOf(0xFF1E1B4B, 0xFF6D28D9, 0xFFEC4899, 0xFFFDBA74), 0xFFEC4899),
            Triple("Lagoon Drift", listOf(0xFF042F2E, 0xFF0D9488, 0xFF2DD4BF, 0xFFCCFBF1), 0xFF2DD4BF),
            Triple("Citrus Bloom", listOf(0xFF7C2D12, 0xFFEA580C, 0xFFFB923C, 0xFFFDE68A), 0xFFFB923C),
            Triple("Iris Mist", listOf(0xFF2E1065, 0xFF5B21B6, 0xFF8B5CF6, 0xFFDDD6FE), 0xFF8B5CF6),
            Triple("Berry Silk", listOf(0xFF4C0519, 0xFFBE123C, 0xFFFB7185, 0xFFFECDD3), 0xFFFB7185),
            Triple("Glacier Sky", listOf(0xFF0C4A6E, 0xFF0284C7, 0xFF7DD3FC, 0xFFE0F2FE), 0xFF7DD3FC),
            Triple("Mint Breeze", listOf(0xFF064E3B, 0xFF059669, 0xFF34D399, 0xFFD1FAE5), 0xFF34D399),
            Triple("Solar Flare", listOf(0xFF450A0A, 0xFFB91C1C, 0xFFF59E0B, 0xFFFEF08A), 0xFFF59E0B),
            Triple("Nordic Twilight", listOf(0xFF0F172A, 0xFF334155, 0xFF64748B, 0xFFCBD5E1), 0xFF94A3B8),
            Triple("Coral Reef", listOf(0xFF134E4A, 0xFF0EA5E9, 0xFFF43F5E, 0xFFFECACA), 0xFFF43F5E),
            Triple("Indigo Velvet", listOf(0xFF1E1B4B, 0xFF312E81, 0xFF4F46E5, 0xFF818CF8), 0xFF818CF8),
            Triple("Champagne Glow", listOf(0xFF292524, 0xFF78716C, 0xFFD6A87C, 0xFFFEF3C7), 0xFFD6A87C),
            Triple("Electric Orchid", listOf(0xFF3B0764, 0xFF9333EA, 0xFFE879F9, 0xFF60A5FA), 0xFFE879F9)
        )
        gradients.forEachIndexed { i, (title, colors, accent) ->
            add(
                WallpaperDesign(
                    id = "nova_grad_${"%02d".format(i + 1)}",
                    title = title,
                    category = WallpaperCategory.GRADIENT,
                    colors = colors,
                    accentHex = accent,
                    pattern = if (i % 2 == 0) WallpaperPattern.AURORA_MESH else WallpaperPattern.PRISM_DIAGONAL,
                    seed = 100 + i
                )
            )
        }

        // --- 14 Nature Wallpapers ---
        val nature = listOf(
            Triple("Alpine Dusk", listOf(0xFF0B1F3A, 0xFF1D4E89, 0xFF5FA8D3, 0xFFF4A261), 0xFFF4A261),
            Triple("Sahara Amber", listOf(0xFF3B1D0E, 0xFF9A3412, 0xFFEA580C, 0xFFFDE047), 0xFFFBBF24),
            Triple("Emerald Peaks", listOf(0xFF052E16, 0xFF14532D, 0xFF22C55E, 0xFFBBF7D0), 0xFF4ADE80),
            Triple("Arctic Fjord", listOf(0xFF082F49, 0xFF0369A1, 0xFF38BDF8, 0xFFF0F9FF), 0xFF7DD3FC),
            Triple("Cherry Ridge", listOf(0xFF2B102F, 0xFF7E22CE, 0xFFF472B6, 0xFFFCE7F3), 0xFFF472B6),
            Triple("Misty Pine", listOf(0xFF0F2027, 0xFF203A43, 0xFF2C5364, 0xFFA3C4BC), 0xFFA3C4BC),
            Triple("Canyon Echo", listOf(0xFF431407, 0xFF9A3412, 0xFFDC2626, 0xFFFDBA74), 0xFFFB923C),
            Triple("Pacific Dawn", listOf(0xFF0C2340, 0xFF0077B6, 0xFF00B4D8, 0xFFFFD166), 0xFF00B4D8),
            Triple("Autumn Valley", listOf(0xFF2C1608, 0xFF8C2F1E, 0xFFD97706, 0xFFFCD34D), 0xFFF59E0B),
            Triple("Bamboo Rain", listOf(0xFF0A2417, 0xFF1F5C3E, 0xFF52B788, 0xFFD8F3DC), 0xFF52B788),
            Triple("Redwood Sun", listOf(0xFF1C0F0A, 0xFF5C2B18, 0xFFC2410C, 0xFFFED7AA), 0xFFEA580C),
            Triple("Coral Lagoon", listOf(0xFF062C30, 0xFF05595B, 0xFF22D3EE, 0xFFFEE2E2), 0xFF22D3EE),
            Triple("Lavender Hills", listOf(0xFF1E1338, 0xFF4C1D95, 0xFFA78BFA, 0xFFF5D0FE), 0xFFA78BFA),
            Triple("Polar Horizon", listOf(0xFF021627, 0xFF0B4F6C, 0xFF20BF55, 0xFF90F1EF), 0xFF90F1EF)
        )
        nature.forEachIndexed { i, (title, colors, accent) ->
            add(
                WallpaperDesign(
                    id = "nova_nat_${"%02d".format(i + 1)}",
                    title = title,
                    category = WallpaperCategory.NATURE,
                    colors = colors,
                    accentHex = accent,
                    pattern = if (i % 3 == 1) WallpaperPattern.SUNSET_DUNES else WallpaperPattern.HORIZON_MOUNTAINS,
                    seed = 200 + i
                )
            )
        }

        // --- 14 Abstract Wallpapers ---
        val abstractDesigns = listOf(
            Triple("Liquid Glass I", listOf(0xFF0F172A, 0xFF2563EB, 0xFF38BDF8, 0xFFC084FC), 0xFF38BDF8),
            Triple("Fluid Silk", listOf(0xFF18181B, 0xFFBE185D, 0xFFF472B6, 0xFF818CF8), 0xFFF472B6),
            Triple("Orbital Echo", listOf(0xFF0C1222, 0xFF0E7490, 0xFF22D3EE, 0xFF34D399), 0xFF22D3EE),
            Triple("Chromatic Sphere", listOf(0xFF1E1B4B, 0xFF7C3AED, 0xFFEC4899, 0xFF60A5FA), 0xFFEC4899),
            Triple("Velvet Ribbon", listOf(0xFF27143A, 0xFF6D28D9, 0xFFF97316, 0xFFFACC15), 0xFFF97316),
            Triple("Frosted Ripple", listOf(0xFF162032, 0xFF0284C7, 0xFF7DD3FC, 0xFFE2E8F0), 0xFF7DD3FC),
            Triple("Amber Waves", listOf(0xFF291408, 0xFFB45309, 0xFFF59E0B, 0xFFFDE68A), 0xFFF59E0B),
            Triple("Aero Glass", listOf(0xFF0A2540, 0xFF00A8E8, 0xFF80FFDB, 0xFF6930C3), 0xFF80FFDB),
            Triple("Rose Refraction", listOf(0xFF3B0A25, 0xFFDB2777, 0xFFFB7185, 0xFFFDA4AF), 0xFFFB7185),
            Triple("Neon Pulse", listOf(0xFF0B0F1A, 0xFF06B6D4, 0xFF8B5CF6, 0xFFF43F5E), 0xFF06B6D4),
            Triple("Jade Ribbon", listOf(0xFF062925, 0xFF047857, 0xFF10B981, 0xFFA7F3D0), 0xFF10B981),
            Triple("Solar Halo", listOf(0xFF1C1917, 0xFFDC2626, 0xFFFB923C, 0xFFFEF08A), 0xFFFB923C),
            Triple("Cobalt Fold", listOf(0xFF091540, 0xFF1B2CC1, 0xFF7692FF, 0xFFABD2FA), 0xFF7692FF),
            Triple("Opal Mist", listOf(0xFF1E293B, 0xFF38BDF8, 0xFFF472B6, 0xFF34D399), 0xFF38BDF8)
        )
        abstractDesigns.forEachIndexed { i, (title, colors, accent) ->
            add(
                WallpaperDesign(
                    id = "nova_abs_${"%02d".format(i + 1)}",
                    title = title,
                    category = WallpaperCategory.ABSTRACT,
                    colors = colors,
                    accentHex = accent,
                    pattern = when (i % 3) {
                        0 -> WallpaperPattern.GLASS_SPHERES
                        1 -> WallpaperPattern.SILK_WAVES
                        else -> WallpaperPattern.ORBITAL_RINGS
                    },
                    seed = 300 + i
                )
            )
        }

        // --- 14 Dark Wallpapers ---
        val darkDesigns = listOf(
            Triple("Midnight Void", listOf(0xFF020617, 0xFF0F172A, 0xFF1E3A8A, 0xFF38BDF8), 0xFF38BDF8),
            Triple("Obsidian Aurora", listOf(0xFF030712, 0xFF064E3B, 0xFF059669, 0xFF2DD4BF), 0xFF2DD4BF),
            Triple("Deep Nebula", listOf(0xFF050214, 0xFF2E1065, 0xFF6D28D9, 0xFFE879F9), 0xFFC084FC),
            Triple("Carbon Silk", listOf(0xFF09090B, 0xFF18181B, 0xFF27272A, 0xFF52525B), 0xFFA1A1AA),
            Triple("Eclipse Red", listOf(0xFF090406, 0xFF450A0A, 0xFF991B1B, 0xFFF43F5E), 0xFFF43F5E),
            Triple("Stealth Blue", listOf(0xFF040914, 0xFF0C1E38, 0xFF1D4ED8, 0xFF60A5FA), 0xFF60A5FA),
            Triple("Phantom Gold", listOf(0xFF090806, 0xFF292524, 0xFF78350F, 0xFFFBBF24), 0xFFFBBF24),
            Triple("Cosmos Dust", listOf(0xFF02030A, 0xFF1E1B4B, 0xFF4338CA, 0xFF22D3EE), 0xFF22D3EE),
            Triple("Velvet Noir", listOf(0xFF0A0610, 0xFF3B0764, 0xFF86198F, 0xFFF472B6), 0xFFF472B6),
            Triple("Abyss Teal", listOf(0xFF020C10, 0xFF083344, 0xFF0E7490, 0xFF67E8F9), 0xFF67E8F9),
            Triple("Graphite Arc", listOf(0xFF0B0D12, 0xFF1E2430, 0xFF334155, 0xFF94A3B8), 0xFFCBD5E1),
            Triple("Solar Night", listOf(0xFF0A0604, 0xFF431407, 0xFF9A3412, 0xFFFB923C), 0xFFFB923C),
            Triple("Matrix Dusk", listOf(0xFF030A07, 0xFF052E16, 0xFF15803D, 0xFF4ADE80), 0xFF4ADE80),
            Triple("Starlight Ice", listOf(0xFF040711, 0xFF0F172A, 0xFF1E40AF, 0xFFBAE6FD), 0xFFBAE6FD)
        )
        darkDesigns.forEachIndexed { i, (title, colors, accent) ->
            add(
                WallpaperDesign(
                    id = "nova_dark_${"%02d".format(i + 1)}",
                    title = title,
                    category = WallpaperCategory.DARK,
                    colors = colors,
                    accentHex = accent,
                    pattern = if (i % 2 == 0) WallpaperPattern.STARFIELD_NEBULA else WallpaperPattern.ORBITAL_RINGS,
                    seed = 400 + i
                )
            )
        }
    }

    fun findById(id: String): WallpaperDesign =
        all.firstOrNull { it.id == id } ?: all.first()

    fun byCategory(category: WallpaperCategory): List<WallpaperDesign> =
        if (category == WallpaperCategory.ALL) all else all.filter { it.category == category }
}

/**
 * Renders any WallpaperDesign to a crisp Android Bitmap and applies it via WallpaperManager.
 */
object WallpaperRenderer {

    fun renderBitmap(design: WallpaperDesign, width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val intColors = design.colors.map { it.toInt() }.toIntArray()
        val positions = floatArrayOf(0f, 0.36f, 0.72f, 1f).take(intColors.size).toFloatArray()

        // Base multi-stop diagonal gradient
        paint.shader = LinearGradient(
            0f, 0f, width * 0.85f, height.toFloat(),
            intColors, positions, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        val w = width.toFloat()
        val h = height.toFloat()
        val s = design.seed.toFloat()

        when (design.pattern) {
            WallpaperPattern.AURORA_MESH -> {
                drawOrb(canvas, w * 0.2f, h * 0.22f, w * 0.75f, design.accentHex, 0.45f)
                drawOrb(canvas, w * 0.85f, h * 0.55f, w * 0.8f, design.colors.last(), 0.38f)
                drawOrb(canvas, w * 0.4f, h * 0.85f, w * 0.65f, design.colors[1], 0.40f)
            }
            WallpaperPattern.PRISM_DIAGONAL -> {
                paint.shader = LinearGradient(
                    0f, h * 0.2f, w, h * 0.8f,
                    intArrayOf(0x33FFFFFF, 0x00FFFFFF, 0x22FFFFFF),
                    null,
                    Shader.TileMode.CLAMP
                )
                val path = Path().apply {
                    moveTo(0f, h * 0.28f)
                    lineTo(w, h * 0.08f)
                    lineTo(w, h * 0.48f)
                    lineTo(0f, h * 0.74f)
                    close()
                }
                canvas.drawPath(path, paint)
                paint.shader = null
                drawOrb(canvas, w * 0.75f, h * 0.25f, w * 0.55f, design.accentHex, 0.35f)
            }
            WallpaperPattern.HORIZON_MOUNTAINS -> {
                drawOrb(canvas, w * 0.5f, h * 0.34f, w * 0.48f, design.colors.last(), 0.52f)
                drawMountainLayer(canvas, w, h, 0.54f, 0.09f, s, design.colors[2], 0.62f)
                drawMountainLayer(canvas, w, h, 0.65f, 0.11f, s + 2.1f, design.colors[1], 0.78f)
                drawMountainLayer(canvas, w, h, 0.78f, 0.08f, s + 4.3f, design.colors[0], 0.92f)
            }
            WallpaperPattern.SUNSET_DUNES -> {
                drawOrb(canvas, w * 0.52f, h * 0.36f, w * 0.28f, 0xFFFFFFFF, 0.65f)
                drawOrb(canvas, w * 0.52f, h * 0.36f, w * 0.65f, design.accentHex, 0.38f)
                drawWaveLayer(canvas, w, h, 0.55f, 0.06f, s, design.colors[2], 0.78f)
                drawWaveLayer(canvas, w, h, 0.67f, 0.08f, s + 1.5f, design.colors[1], 0.88f)
                drawWaveLayer(canvas, w, h, 0.80f, 0.07f, s + 3.0f, design.colors[0], 0.95f)
            }
            WallpaperPattern.SILK_WAVES -> {
                for (layer in 0..4) {
                    drawWaveLayer(
                        canvas, w, h,
                        0.28f + layer * 0.14f,
                        0.09f,
                        s + layer * 1.1f,
                        if (layer % 2 == 0) design.accentHex else design.colors.last(),
                        0.22f + layer * 0.05f
                    )
                }
            }
            WallpaperPattern.ORBITAL_RINGS -> {
                drawOrb(canvas, w * 0.5f, h * 0.45f, w * 0.6f, design.accentHex, 0.28f)
                paint.style = Paint.Style.STROKE
                for (i in 1..5) {
                    paint.color = android.graphics.Color.argb(
                        (70 - i * 10).coerceAtLeast(18), 255, 255, 255
                    )
                    paint.strokeWidth = w * (0.008f + i * 0.004f)
                    canvas.drawCircle(w * 0.5f, h * 0.44f, w * (0.18f + i * 0.11f), paint)
                }
                paint.style = Paint.Style.FILL
            }
            WallpaperPattern.GLASS_SPHERES -> {
                drawOrb(canvas, w * 0.28f, h * 0.30f, w * 0.38f, design.colors.last(), 0.44f)
                drawOrb(canvas, w * 0.76f, h * 0.48f, w * 0.44f, design.accentHex, 0.48f)
                drawOrb(canvas, w * 0.35f, h * 0.74f, w * 0.35f, design.colors[1], 0.42f)
                paint.style = Paint.Style.STROKE
                paint.color = android.graphics.Color.argb(65, 255, 255, 255)
                paint.strokeWidth = w * 0.004f
                canvas.drawCircle(w * 0.28f, h * 0.30f, w * 0.22f, paint)
                canvas.drawCircle(w * 0.76f, h * 0.48f, w * 0.28f, paint)
                paint.style = Paint.Style.FILL
            }
            WallpaperPattern.STARFIELD_NEBULA -> {
                drawOrb(canvas, w * 0.25f, h * 0.32f, w * 0.72f, design.accentHex, 0.28f)
                drawOrb(canvas, w * 0.80f, h * 0.68f, w * 0.65f, design.colors[2], 0.26f)
                var seedVal = design.seed * 7919
                repeat(90) {
                    seedVal = (seedVal * 1103515245 + 12345) and 0x7FFFFFFF
                    val sx = (seedVal % 1000) / 1000f * w
                    seedVal = (seedVal * 1103515245 + 12345) and 0x7FFFFFFF
                    val sy = (seedVal % 1000) / 1000f * h
                    val r = ((seedVal % 4) + 1) * (w / 480f)
                    val alpha = 90 + (seedVal % 140)
                    paint.color = android.graphics.Color.argb(alpha, 255, 255, 255)
                    canvas.drawCircle(sx, sy, r, paint)
                }
            }
        }
        return bitmap
    }

    private fun drawOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, colorHex: Long, alpha: Float) {
        val base = colorHex.toInt()
        val r = android.graphics.Color.red(base)
        val g = android.graphics.Color.green(base)
        val b = android.graphics.Color.blue(base)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    android.graphics.Color.argb((alpha * 255).toInt().coerceIn(0, 255), r, g, b),
                    android.graphics.Color.argb(0, r, g, b)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    private fun drawMountainLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        baseY: Float,
        amp: Float,
        phase: Float,
        colorHex: Long,
        alpha: Float
    ) {
        val path = Path().apply {
            moveTo(0f, h)
            val steps = 20
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val x = t * w
                val ridge = sin(t * PI * 2.5 + phase).toFloat() * 0.6f +
                    cos(t * PI * 5.0 + phase * 1.4f).toFloat() * 0.4f
                val y = h * (baseY + ridge * amp)
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }
        val base = colorHex.toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(
                (alpha * 255).toInt().coerceIn(0, 255),
                android.graphics.Color.red(base),
                android.graphics.Color.green(base),
                android.graphics.Color.blue(base)
            )
        }
        canvas.drawPath(path, paint)
    }

    private fun drawWaveLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        baseY: Float,
        amp: Float,
        phase: Float,
        colorHex: Long,
        alpha: Float
    ) {
        val path = Path().apply {
            moveTo(0f, h)
            val steps = 32
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val x = t * w
                val y = h * (baseY + sin(t * PI * 2.0 + phase).toFloat() * amp)
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }
        val base = colorHex.toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(
                (alpha * 255).toInt().coerceIn(0, 255),
                android.graphics.Color.red(base),
                android.graphics.Color.green(base),
                android.graphics.Color.blue(base)
            )
        }
        canvas.drawPath(path, paint)
    }

    suspend fun applyToSystem(
        context: Context,
        design: WallpaperDesign,
        targetHome: Boolean,
        targetLock: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val metrics = context.resources.displayMetrics
            val w = metrics.widthPixels.coerceIn(720, 1440)
            val h = metrics.heightPixels.coerceIn(1280, 3200)
            val bitmap = renderBitmap(design, w, h)
            val wm = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                var flags = 0
                if (targetHome) flags = flags or WallpaperManager.FLAG_SYSTEM
                if (targetLock) flags = flags or WallpaperManager.FLAG_LOCK
                if (flags == 0) flags = WallpaperManager.FLAG_SYSTEM
                wm.setBitmap(bitmap, null, true, flags)
            } else {
                wm.setBitmap(bitmap)
            }
            bitmap.recycle()
        }
    }
}
