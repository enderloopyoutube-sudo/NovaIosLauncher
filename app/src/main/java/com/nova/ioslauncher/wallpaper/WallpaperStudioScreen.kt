package com.nova.ioslauncher.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nova.ioslauncher.domain.LauncherPreferences
import com.nova.ioslauncher.domain.WallpaperCategory
import com.nova.ioslauncher.ui.LiquidGlassPanel
import com.nova.ioslauncher.ui.LocalNovaGlass
import kotlinx.coroutines.launch

@Composable
fun WallpaperStudioScreen(
    preferences: LauncherPreferences,
    onBack: () -> Unit,
    onSelectHomeWallpaper: (String) -> Unit,
    onSelectLockWallpaper: (String) -> Unit,
    onToggleUseSystemWallpaper: (Boolean) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glass = LocalNovaGlass.current
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var previewDesign by remember { mutableStateOf<WallpaperDesign?>(null) }
    var isApplying by remember { mutableStateOf(false) }

    val items = remember(selectedCategory) {
        WallpaperCatalog.byCategory(selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Wallpaper Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${WallpaperCatalog.all.size} original Liquid Glass designs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // System wallpaper toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Use Android System Wallpaper",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Show live or photo wallpaper behind icons",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = preferences.useSystemWallpaper,
                onCheckedChange = onToggleUseSystemWallpaper
            )
        }

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WallpaperCategory.entries) { category ->
                val count = if (category == WallpaperCategory.ALL) {
                    WallpaperCatalog.all.size
                } else {
                    WallpaperCatalog.byCategory(category).size
                }
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text("${category.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = glass.accent,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Wallpaper Gallery Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { design ->
                val isSelected = design.id == preferences.selectedWallpaperId
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.62f)
                        .clip(RoundedCornerShape(22.dp))
                        .then(
                            if (isSelected) Modifier.border(2.5.dp, glass.accent, RoundedCornerShape(22.dp))
                            else Modifier
                        )
                        .clickable { previewDesign = design }
                ) {
                    ProceduralWallpaperView(
                        design = design,
                        widthPx = 320,
                        heightPx = 560,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Bottom label overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                            )
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = design.title,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = design.category.label,
                                color = Color.White.copy(alpha = 0.75f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active",
                            tint = glass.accent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(24.dp)
                        )
                    }
                }
            }
        }
    }

    // Full-Screen Preview & Apply Dialog
    previewDesign?.let { design ->
        Dialog(
            onDismissRequest = { if (!isApplying) previewDesign = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ProceduralWallpaperView(
                    design = design,
                    widthPx = 720,
                    heightPx = 1560,
                    modifier = Modifier.fillMaxSize()
                )

                // Mock iOS Clock preview so user sees legibility
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = design.category.label.uppercase(),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "9:41",
                        color = Color.White,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Thin
                    )
                    Text(
                        text = design.title,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                IconButton(
                    onClick = { previewDesign = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Preview", tint = Color.White)
                }

                // Bottom Apply Panel
                LiquidGlassPanel(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    shape = RoundedCornerShape(28.dp),
                    elevated = true
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isApplying) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Applying wallpaper…", color = Color.White)
                            }
                        } else {
                            Button(
                                onClick = {
                                    isApplying = true
                                    scope.launch {
                                        onSelectHomeWallpaper(design.id)
                                        onSelectLockWallpaper(design.id)
                                        onToggleUseSystemWallpaper(false)
                                        val res = WallpaperRenderer.applyToSystem(context, design, true, true)
                                        isApplying = false
                                        previewDesign = null
                                        onStatusMessage(
                                            if (res.isSuccess) "Applied to Home & Lock Screen"
                                            else "Applied inside Nova Launcher"
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Set Home & Lock Screen")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        isApplying = true
                                        scope.launch {
                                            onSelectHomeWallpaper(design.id)
                                            onToggleUseSystemWallpaper(false)
                                            WallpaperRenderer.applyToSystem(context, design, true, false)
                                            isApplying = false
                                            previewDesign = null
                                            onStatusMessage("Home Screen wallpaper updated")
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Home Only", color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = {
                                        isApplying = true
                                        scope.launch {
                                            onSelectLockWallpaper(design.id)
                                            val res = WallpaperRenderer.applyToSystem(context, design, false, true)
                                            isApplying = false
                                            previewDesign = null
                                            onStatusMessage(
                                                if (res.isSuccess) "Lock Screen wallpaper updated"
                                                else "Updated Nova Lock Screen wallpaper"
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Lock Only", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
