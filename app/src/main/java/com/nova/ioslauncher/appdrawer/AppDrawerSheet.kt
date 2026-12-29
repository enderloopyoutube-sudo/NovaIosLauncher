package com.nova.ioslauncher.appdrawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nova.ioslauncher.domain.AppCategory
import com.nova.ioslauncher.domain.InstalledApp
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.ui.AppIconImage
import com.nova.ioslauncher.ui.BouncyIconSlot
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.ui.LocalNovaGlass

@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    preferences: LauncherPreferences,
    badgeCounts: Map<String, Int>,
    initialFocusSearch: Boolean = false,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAddToHome: (InstalledApp) -> Unit,
    onAddToDock: (InstalledApp) -> Unit,
    onHideApp: (InstalledApp) -> Unit,
    onOpenInfo: (InstalledApp) -> Unit,
    onUninstallApp: (InstalledApp) -> Unit,
    onToggleSortAlphabetical: () -> Unit
) {
    val glass = LocalNovaGlass.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }

    val availableCategories = remember(apps) {
        apps.map { it.category }.distinct().sortedBy { it.label }
    }

    val recentApps = remember(apps) {
        apps.filter { it.lastUsedTimestamp > 0L }
            .sortedByDescending { it.lastUsedTimestamp }
            .take(8)
    }

    val filteredApps = remember(apps, searchQuery, selectedCategory, preferences.appDrawerSortAlphabetical) {
        apps.asSequence()
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter {
                searchQuery.isBlank() ||
                    it.label.contains(searchQuery.trim(), ignoreCase = true) ||
                    it.packageName.contains(searchQuery.trim(), ignoreCase = true)
            }
            .let { seq ->
                if (preferences.appDrawerSortAlphabetical) {
                    seq.sortedBy { it.label.lowercase() }
                } else {
                    seq.sortedWith(
                        compareByDescending<InstalledApp> { it.launchCount }
                            .thenBy { it.label.lowercase() }
                    )
                }
            }
            .toList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xD80A1020),
                        Color(0xEC070C18)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Grab handle & Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "App Library",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${apps.size} installed apps",
                        color = Color.White.copy(alpha = 0.65f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSortAlphabetical) {
                        Icon(
                            imageVector = Icons.Rounded.SortByAlpha,
                            contentDescription = "Toggle Sort",
                            tint = if (preferences.appDrawerSortAlphabetical) glass.accent else Color.White.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close App Drawer",
                            tint = Color.White
                        )
                    }
                }
            }

            // Glass Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (initialFocusSearch) "Search apps…" else "Search App Library",
                        color = Color.White.copy(alpha = 0.58f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.14f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.10f),
                    focusedBorderColor = glass.accent.copy(alpha = 0.8f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = glass.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category chips
            if (preferences.appDrawerShowCategories && availableCategories.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                labelColor = Color.White.copy(alpha = 0.85f),
                                selectedContainerColor = glass.accent,
                                selectedLabelColor = Color.White
                            ),
                            border = null
                        )
                    }
                    items(availableCategories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                labelColor = Color.White.copy(alpha = 0.85f),
                                selectedContainerColor = glass.accent,
                                selectedLabelColor = Color.White
                            ),
                            border = null
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Recently used section
                if (preferences.appDrawerShowRecent && recentApps.isNotEmpty() && searchQuery.isBlank() && selectedCategory == null) {
                    item {
                        LiquidGlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Recently Used",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    items(recentApps, key = { "recent_${it.packageName}" }) { app ->
                                        BouncyIconSlot(
                                            app = app,
                                            iconSizeDp = 50.dp,
                                            shapeOption = preferences.iconShape,
                                            showLabel = true,
                                            badgeCount = if (preferences.iconBadgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                            animationStyle = preferences.animationStyle,
                                            modifier = Modifier.width(66.dp),
                                            onClick = { onLaunchApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Grid of filtered apps in chunks of 4 for smooth LazyColumn performance
                if (filteredApps.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No apps match \"$searchQuery\"",
                                color = Color.White.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    val groupedRows = filteredApps.chunked(4)
                    items(groupedRows.size, key = { idx -> "row_$idx" }) { rowIndex ->
                        val rowApps = groupedRows[rowIndex]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowApps.forEach { app ->
                                DrawerAppItem(
                                    app = app,
                                    preferences = preferences,
                                    badgeCount = if (preferences.iconBadgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { onLaunchApp(app) },
                                    onAddToHome = { onAddToHome(app) },
                                    onAddToDock = { onAddToDock(app) },
                                    onHide = { onHideApp(app) },
                                    onInfo = { onOpenInfo(app) },
                                    onUninstall = { onUninstallApp(app) }
                                )
                            }
                            repeat(4 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun DrawerAppItem(
    app: InstalledApp,
    preferences: LauncherPreferences,
    badgeCount: Int,
    modifier: Modifier = Modifier,
    onLaunch: () -> Unit,
    onAddToHome: () -> Unit,
    onAddToDock: () -> Unit,
    onHide: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuExpanded = true }
                )
                .padding(vertical = 6.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconImage(
                packageName = app.packageName,
                appLabel = app.label,
                sizeDp = preferences.iconSizeDp.dp.coerceIn(48.dp, 62.dp),
                shapeOption = preferences.iconShape,
                badgeCount = badgeCount
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Add to Home Screen") },
                leadingIcon = { Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null) },
                onClick = { menuExpanded = false; onAddToHome() }
            )
            DropdownMenuItem(
                text = { Text("Add to Dock") },
                leadingIcon = { Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null) },
                onClick = { menuExpanded = false; onAddToDock() }
            )
            DropdownMenuItem(
                text = { Text("Hide App") },
                leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                onClick = { menuExpanded = false; onHide() }
            )
            DropdownMenuItem(
                text = { Text("App Info") },
                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                onClick = { menuExpanded = false; onInfo() }
            )
            if (!app.isSystemApp) {
                DropdownMenuItem(
                    text = { Text("Uninstall") },
                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                    onClick = { menuExpanded = false; onUninstall() }
                )
            }
        }
    }
}
