package com.daytoday.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.data.local.RegionalMapTileEntity
import com.daytoday.app.domain.BiomeType
import com.daytoday.app.domain.RegionalMapGenerator
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.biomeAccentColor
import com.daytoday.app.ui.theme.DayTodayColors
import kotlin.math.floor

@Composable
fun RegionalMapScreen(
    state: DayTodayUiState
) {
    val tiles = state.mapTiles
    var selectedTile by remember(tiles) {
        mutableStateOf(state.lastUnlockedTile ?: tiles.firstOrNull { it.gridX == 0 && it.gridY == 0 } ?: tiles.firstOrNull())
    }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    val tilePx = 76f

    val poiTiles = remember(tiles) {
        tiles.filter { it.hasPoi == 1 && it.poiTitle != null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header & Biome Counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "REGIONAL WORLD MAP",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DayTodayColors.GoldTrim
                )
                Text(
                    text = "${(tiles.size - 1).coerceAtLeast(0)} days charted • Drag map to pan, tap tile to inspect",
                    fontSize = 11.sp,
                    color = DayTodayColors.MutedSlate
                )
            }
            Text(
                text = "${poiTiles.size} POIs",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = DayTodayColors.WarmAmber
            )
        }

        // Compact Compass Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LegendPill("N: TUNDRA", DayTodayColors.IceAccent, Modifier.weight(1f))
            LegendPill("S/E: DESERT", DayTodayColors.FireAccent, Modifier.weight(1f))
            LegendPill("W: FOREST", DayTodayColors.CenteredAccent, Modifier.weight(1f))
        }

        // PS1 Tactical World Map Grid Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f)
                .background(Color(0xFF0B0E17))
                .border(2.dp, DayTodayColors.GoldDim)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            panOffset += dragAmount
                        }
                    }
                    .pointerInput(tiles) {
                        detectTapGestures { tap ->
                            val centerX = size.width / 2f + panOffset.x
                            val centerY = size.height / 2f + panOffset.y
                            val gx = floor((tap.x - centerX) / tilePx + 0.5f).toInt()
                            val gy = floor((tap.y - centerY) / tilePx + 0.5f).toInt()
                            val hit = tiles.firstOrNull { it.gridX == gx && it.gridY == gy }
                            if (hit != null) {
                                selectedTile = hit
                            }
                        }
                    }
            ) {
                val centerX = size.width / 2f + panOffset.x
                val centerY = size.height / 2f + panOffset.y

                // Subtle tactical grid lines
                val cols = (size.width / tilePx).toInt() + 4
                val rows = (size.height / tilePx).toInt() + 4
                val startCol = -cols / 2 - (panOffset.x / tilePx).toInt()
                val startRow = -rows / 2 - (panOffset.y / tilePx).toInt()

                for (c in startCol..(startCol + cols)) {
                    val x = centerX + (c - 0.5f) * tilePx
                    drawLine(
                        color = DayTodayColors.SlateBorder.copy(alpha = 0.25f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                }
                for (r in startRow..(startRow + rows)) {
                    val y = centerY + (r - 0.5f) * tilePx
                    drawLine(
                        color = DayTodayColors.SlateBorder.copy(alpha = 0.25f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                // Discovered Contiguous Tiles
                for (tile in tiles) {
                    val left = centerX + (tile.gridX - 0.5f) * tilePx
                    val top = centerY + (tile.gridY - 0.5f) * tilePx
                    val biome = BiomeType.fromCode(tile.biomeType)
                    val baseColor = when (biome) {
                        BiomeType.CASTLE -> Color(0xFF453B5E)
                        BiomeType.TUNDRA -> Color(0xFF3E6F96)
                        BiomeType.DESERT -> Color(0xFFB55D37)
                        BiomeType.FOREST -> Color(0xFF2D6B4B)
                    }
                    val accent = biomeAccentColor(biome)

                    drawRect(
                        color = baseColor,
                        topLeft = Offset(left + 2f, top + 2f),
                        size = Size(tilePx - 4f, tilePx - 4f)
                    )
                    // Pixel terrain texture inset
                    drawRect(
                        color = accent.copy(alpha = 0.35f),
                        topLeft = Offset(left + 10f, top + 10f),
                        size = Size(tilePx - 20f, tilePx - 20f)
                    )

                    // Castle keep silhouette on (0, 0)
                    if (tile.gridX == 0 && tile.gridY == 0) {
                        drawRect(
                            color = DayTodayColors.GoldTrim,
                            topLeft = Offset(left + tilePx * 0.3f, top + tilePx * 0.25f),
                            size = Size(tilePx * 0.4f, tilePx * 0.5f)
                        )
                    } else if (tile.hasPoi == 1) {
                        // Collectible POI golden star diamond
                        drawRect(
                            color = DayTodayColors.WarmAmber,
                            topLeft = Offset(left + tilePx * 0.36f, top + tilePx * 0.36f),
                            size = Size(tilePx * 0.28f, tilePx * 0.28f)
                        )
                    }

                    val isSelected = selectedTile?.id == tile.id
                    drawRect(
                        color = if (isSelected) DayTodayColors.GoldTrim else accent.copy(alpha = 0.8f),
                        topLeft = Offset(left + 2f, top + 2f),
                        size = Size(tilePx - 4f, tilePx - 4f),
                        style = Stroke(width = if (isSelected) 4f else 1.5f)
                    )
                }
            }
        }

        // Tile Inspector & Lore / Landmarks Log
        selectedTile?.let { tile ->
            val biome = BiomeType.fromCode(tile.biomeType)
            val poiLore = RegionalMapGenerator.CURATED_POIS.firstOrNull { it.id == tile.poiId }?.lore
            PixelPanel(
                borderColor = biomeAccentColor(biome),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${biome.displayName.uppercase()} (${tile.gridX}, ${tile.gridY})",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = biomeAccentColor(biome)
                    )
                    Text(
                        text = if (tile.unlockedOnDate == "ORIGIN") "CASTLE ANCHOR" else "Unlocked ${tile.unlockedOnDate}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.MutedSlate
                    )
                }
                if (tile.hasPoi == 1 && tile.poiTitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "★ ${tile.poiTitle}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DayTodayColors.WarmAmber
                    )
                    if (poiLore != null) {
                        Text(
                            text = poiLore,
                            fontSize = 12.sp,
                            color = DayTodayColors.BoneText
                        )
                    }
                }
            }
        }

        Text(
            text = "LORE & LANDMARKS LOG",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = DayTodayColors.GoldTrim
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(poiTiles, key = { it.id }) { tile ->
                val biome = BiomeType.fromCode(tile.biomeType)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DayTodayColors.StonePanel)
                        .border(1.dp, DayTodayColors.SlateBorder)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tile.poiTitle ?: "Landmark",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DayTodayColors.WarmAmber
                        )
                        Text(
                            text = "${biome.displayName} • (${tile.gridX}, ${tile.gridY})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = DayTodayColors.MutedSlate
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tile.unlockedOnDate,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.BoneText
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.6f))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = color
        )
    }
}
