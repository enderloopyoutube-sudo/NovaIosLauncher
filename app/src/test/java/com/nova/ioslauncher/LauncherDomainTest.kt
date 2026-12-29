package com.nova.ioslauncher

import com.nova.ioslauncher.domain.AccentColorOption
import com.nova.ioslauncher.domain.BuiltInWidgetType
import com.nova.ioslauncher.domain.HomeAppItem
import com.nova.ioslauncher.domain.HomeFolderData
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.NovaBackupBundle
import com.nova.ioslauncher.domain.PlacedWidget
import com.nova.ioslauncher.domain.ThemeMode
import com.nova.ioslauncher.domain.WallpaperCategory
import com.nova.ioslauncher.domain.WidgetSize
import com.nova.ioslauncher.wallpaper.WallpaperCatalog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherDomainTest {

    @Test
    fun wallpaperCatalogHasAtLeast50UniqueDesignsAcrossAllCategories() {
        val all = WallpaperCatalog.all
        assertTrue("Expected at least 50 wallpapers, got ${all.size}", all.size >= 50)
        assertEquals("Wallpaper IDs must be unique", all.size, all.map { it.id }.toSet().size)

        listOf(
            WallpaperCategory.NATURE,
            WallpaperCategory.ABSTRACT,
            WallpaperCategory.GRADIENT,
            WallpaperCategory.DARK
        ).forEach { category ->
            assertTrue(
                "Category $category should have designs",
                WallpaperCatalog.byCategory(category).size >= 10
            )
        }
    }

    @Test
    fun backupBundleRoundTripsCleanly() {
        val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
        val original = NovaBackupBundle(
            preferences = LauncherPreferences(
                onboardingCompleted = true,
                themeMode = ThemeMode.LIGHT,
                accentColor = AccentColorOption.AURORA_TEAL,
                gridColumns = 5,
                gridRows = 6,
                dockSize = 5
            ),
            homeApps = listOf(HomeAppItem("com.example.one", 0, 0)),
            folders = listOf(HomeFolderData("f1", "Social", 0, 1, listOf("com.example.chat"))),
            dockPackages = listOf("com.example.phone", "com.example.browser"),
            widgets = listOf(
                PlacedWidget(
                    id = "w1",
                    type = BuiltInWidgetType.CLOCK,
                    label = "Clock",
                    page = 0,
                    orderIndex = 0,
                    size = WidgetSize.SMALL
                )
            ),
            hiddenPackages = listOf("com.example.hidden")
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<NovaBackupBundle>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun findWallpaperByIdFallsBackSafely() {
        val found = WallpaperCatalog.findById("non_existent_id")
        assertEquals(WallpaperCatalog.all.first().id, found.id)
    }
}
