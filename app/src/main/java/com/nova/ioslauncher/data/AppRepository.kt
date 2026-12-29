package com.nova.ioslauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import com.nova.ioslauncher.domain.AppCategory
import com.nova.ioslauncher.domain.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    // Memory-efficient icon cache bounded by max app memory
    private val iconCache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024L / 10L).toInt().coerceAtLeast(4096)
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val selfPackage = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
            .map { info ->
                val activityInfo = info.activityInfo
                val appInfo = activityInfo.applicationInfo
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { activityInfo.packageName }
                InstalledApp(
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    label = label,
                    category = categorizeApp(appInfo, activityInfo.packageName, label),
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    suspend fun loadAppIcon(packageName: String, sizePx: Int = 168): Bitmap? =
        withContext(Dispatchers.IO) {
            iconCache.get(packageName)?.let { return@withContext it }
            runCatching {
                val drawable = pm.getApplicationIcon(packageName)
                val bitmap = drawableToBitmap(drawable, sizePx)
                iconCache.put(packageName, bitmap)
                bitmap
            }.getOrNull()
        }

    fun getCachedIcon(packageName: String): Bitmap? = iconCache.get(packageName)

    fun evictIcon(packageName: String) {
        iconCache.remove(packageName)
    }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun launchApp(packageName: String, activityName: String? = null): Boolean {
        return runCatching {
            val intent = if (!activityName.isNullOrBlank()) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(packageName, activityName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            } else {
                pm.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            }
            if (intent != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun uninstallApp(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun isDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultLauncherPicker() {
        runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val chooser = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(chooser, "Select Home App"))
            }
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width <= sizePx * 2 && drawable.bitmap.height <= sizePx * 2
        ) {
            return drawable.bitmap
        }
        val w = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
        val h = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(sizePx) ?: sizePx
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun categorizeApp(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_MAPS -> return AppCategory.TRAVEL
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.BROWSING
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
            }
        }
        val hint = "${pkg.lowercase()} ${label.lowercase()}"
        return when {
            listOf("phone", "dialer", "message", "sms", "whatsapp", "telegram", "signal", "mail", "gmail", "chat", "discord", "instagram", "facebook", "twitter", "snapchat", "social", "contact").any { hint.contains(it) } -> AppCategory.COMMUNICATION
            listOf("camera", "photo", "gallery", "music", "spotify", "youtube", "netflix", "video", "player", "audio", "podcast", "sound").any { hint.contains(it) } -> AppCategory.MEDIA
            listOf("chrome", "browser", "firefox", "edge", "brave", "news", "reddit", "search").any { hint.contains(it) } -> AppCategory.BROWSING
            listOf("calendar", "note", "doc", "sheet", "slide", "office", "drive", "task", "todo", "keep", "notion", "slack", "zoom", "meet", "teams").any { hint.contains(it) } -> AppCategory.PRODUCTIVITY
            listOf("bank", "pay", "wallet", "finance", "crypto", "stock", "upi").any { hint.contains(it) } -> AppCategory.FINANCE
            listOf("amazon", "shop", "store", "market", "flipkart", "ebay", "cart").any { hint.contains(it) } -> AppCategory.SHOPPING
            listOf("map", "uber", "lyft", "travel", "flight", "hotel", "nav", "gps").any { hint.contains(it) } -> AppCategory.TRAVEL
            listOf("game", "play", "craft", "chess", "puzzle", "arcade", "clash").any { hint.contains(it) } -> AppCategory.GAMES
            listOf("setting", "clock", "alarm", "calc", "file", "manager", "tool", "weather", "compass", "recorder", "terminal").any { hint.contains(it) } -> AppCategory.UTILITIES
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 -> AppCategory.SYSTEM
            else -> AppCategory.OTHER
        }
    }
}
