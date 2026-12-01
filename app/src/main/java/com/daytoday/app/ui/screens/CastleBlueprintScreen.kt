package com.daytoday.app.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.data.local.CastleRoomEntity
import com.daytoday.app.domain.CastleConnectiveKind
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelActionButton
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.SceneViewport
import com.daytoday.app.ui.renderer.SceneRenderer
import com.daytoday.app.ui.theme.DayTodayColors
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CastleBlueprintScreen(
    state: DayTodayUiState,
    onSelectRoomAndAwaken: (CastleRoomEntity) -> Unit
) {
    val blueprint = state.castleBlueprint
    val haptic = LocalHapticFeedback.current
    val initialTier = CastleTierInfo.suggestedTierForRestedness(
        state.activeRun?.restednessRating ?: state.draftRestedness
    )
    var focusedRoom by remember(blueprint?.date, initialTier) {
        mutableStateOf(
            blueprint?.rooms?.firstOrNull { it.room.tier == initialTier }?.room
                ?: blueprint?.rooms?.firstOrNull { it.room.tier == 3 }?.room
                ?: blueprint?.rooms?.firstOrNull()?.room
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WHERE DID YOUR ROOM TAKE YOU TODAY?",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = DayTodayColors.GoldTrim
                )
                Text(
                    text = "The castle shifted in the night. Tap the chamber where you are waking up (0★ Depths to 5★ Spire).",
                    fontSize = 12.sp,
                    color = DayTodayColors.MutedSlate
                )
            }
            Text(
                text = blueprint?.date ?: "",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = DayTodayColors.GoldTrim
            )
        }

        // Symphony of the Night Sprawling Cross-Section Map
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DayTodayColors.BlueprintBg)
                .border(2.dp, DayTodayColors.BlueprintHighlight.copy(alpha = 0.75f))
        ) {
            val totalW = constraints.maxWidth.toFloat()
            val totalH = constraints.maxHeight.toFloat()
            val cols = (blueprint?.columns ?: 14).coerceAtLeast(1)
            val rows = (blueprint?.rows ?: 12).coerceAtLeast(1)
            val labelGutterPx = totalW * 0.21f
            val mapW = totalW - labelGutterPx
            val cellW = mapW / cols
            val cellH = totalH / rows

            // Tap detection across any selectable starting chamber on the castle map
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(blueprint) {
                        detectTapGestures { tap ->
                            val hit = blueprint?.rooms?.firstOrNull { sr ->
                                val rx = labelGutterPx + sr.shiftedX * cellW
                                val ry = sr.rowFromTop * cellH
                                val rw = sr.widthCells * cellW
                                val rh = sr.heightCells * cellH
                                tap.x in (rx - cellW * 0.2f)..(rx + rw + cellW * 0.2f) &&
                                    tap.y in (ry - cellH * 0.2f)..(ry + rh + cellH * 0.2f)
                            } ?: blueprint?.rooms?.minByOrNull { sr ->
                                val cx = labelGutterPx + (sr.shiftedX + sr.widthCells * 0.5f) * cellW
                                val cy = (sr.rowFromTop + sr.heightCells * 0.5f) * cellH
                                abs(tap.x - cx) + abs(tap.y - cy)
                            }
                            if (hit != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusedRoom = hit.room
                            }
                        }
                    }
            ) {
                // Faint blueprint grid lines
                for (c in 0..cols) {
                    val x = labelGutterPx + c * cellW
                    drawLine(
                        color = DayTodayColors.BlueprintGrid.copy(alpha = 0.28f),
                        start = Offset(x, 0f),
                        end = Offset(x, totalH),
                        strokeWidth = 1f
                    )
                }
                for (r in 0..rows) {
                    val y = r * cellH
                    val isTierBoundary = r % 2 == 0
                    drawLine(
                        color = DayTodayColors.BlueprintGrid.copy(alpha = if (isTierBoundary) 0.50f else 0.20f),
                        start = Offset(0f, y),
                        end = Offset(totalW, y),
                        strokeWidth = if (isTierBoundary) 1.5f else 1f
                    )
                }

                // 1. Connective SotN tissue: hallways, grand halls, shafts, towers, caverns & gatehouse
                val sotnWallColor = Color(0xFFBBD7F7)
                blueprint?.connectiveRooms?.forEach { conn ->
                    val rx = labelGutterPx + conn.x * cellW
                    val ry = conn.y * cellH
                    val rw = conn.widthCells * cellW
                    val rh = conn.heightCells * cellH
                    val fillColor = when (conn.kind) {
                        CastleConnectiveKind.GATEHOUSE -> Color(0xFF284B8C)
                        CastleConnectiveKind.GRAND_HALL -> Color(0xFF1A3E85)
                        CastleConnectiveKind.TOWER_ROOM -> Color(0xFF1F4794)
                        CastleConnectiveKind.VERTICAL_SHAFT -> Color(0xFF183673)
                        CastleConnectiveKind.CAVERN_PASSAGE -> Color(0xFF112959)
                        CastleConnectiveKind.HALLWAY -> Color(0xFF153470)
                    }
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(rx, ry),
                        size = Size(rw, rh)
                    )
                    drawRect(
                        color = sotnWallColor,
                        topLeft = Offset(rx, ry),
                        size = Size(rw, rh),
                        style = Stroke(width = 2f)
                    )
                    // Draw subtle stair shaft rungs or gate bars inside connective special rooms
                    if (conn.kind == CastleConnectiveKind.VERTICAL_SHAFT) {
                        val rungStep = (rh / 3f).coerceAtLeast(4f)
                        for (k in 1..2) {
                            drawLine(
                                color = DayTodayColors.GoldTrim.copy(alpha = 0.65f),
                                start = Offset(rx + rw * 0.25f, ry + k * rungStep),
                                end = Offset(rx + rw * 0.75f, ry + k * rungStep),
                                strokeWidth = 2f
                            )
                        }
                    } else if (conn.kind == CastleConnectiveKind.GATEHOUSE) {
                        drawRect(
                            color = DayTodayColors.GoldTrim.copy(alpha = 0.7f),
                            topLeft = Offset(rx + 2f, ry + 2f),
                            size = Size((rw - 4f).coerceAtLeast(2f), (rh - 4f).coerceAtLeast(2f)),
                            style = Stroke(width = 2f)
                        )
                    }
                }

                // 2. Selectable starting chambers (brighter arcane blue + crisp walls + gold highlight when chosen)
                blueprint?.rooms?.forEach { sr ->
                    val isSelected = focusedRoom?.id == sr.room.id
                    val rx = labelGutterPx + sr.shiftedX * cellW
                    val ry = sr.rowFromTop * cellH
                    val rw = sr.widthCells * cellW
                    val rh = sr.heightCells * cellH
                    val fillColor = if (isSelected) Color(0xFF3E6BC4) else Color(0xFF2352A8)

                    drawRect(
                        color = fillColor,
                        topLeft = Offset(rx, ry),
                        size = Size(rw, rh)
                    )
                    drawRect(
                        color = if (isSelected) DayTodayColors.GoldTrim else Color(0xFFE6F2FF),
                        topLeft = Offset(rx, ry),
                        size = Size(rw, rh),
                        style = Stroke(width = if (isSelected) 3f else 2f)
                    )
                }

                // 3. Punch SotN doorway openings between adjoining rooms & corridors
                val doorwayFill = Color(0xFF1A3E85)
                blueprint?.doorways?.forEach { door ->
                    if (door.horizontalWall) {
                        val cx = labelGutterPx + (door.x + 0.3f) * cellW
                        val cy = (door.y + 1) * cellH - 2f
                        drawRect(
                            color = doorwayFill,
                            topLeft = Offset(cx, cy),
                            size = Size(cellW * 0.4f, 4f)
                        )
                    } else {
                        val cx = labelGutterPx + (door.x + 1) * cellW - 2f
                        val cy = (door.y + 0.25f) * cellH
                        drawRect(
                            color = doorwayFill,
                            topLeft = Offset(cx, cy),
                            size = Size(4f, cellH * 0.5f)
                        )
                    }
                }
            }

            // Tier elevation labels on the left gutter spanning each 2-row tier band
            for (tier in 5 downTo 0) {
                val bandTop = (5 - tier) * 2
                Box(
                    modifier = Modifier
                        .offset { IntOffset(6, ((bandTop + 0.55f) * cellH).roundToInt()) }
                        .width(66.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = CastleTierInfo.shortSectorLabel(tier),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = if (focusedRoom?.tier == tier) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate,
                        maxLines = 1
                    )
                }
            }

            // Outer Gate marker label on Tier 3 Gatehouse
            blueprint?.let { bp ->
                val gateLabelX = (labelGutterPx + bp.gateX * cellW).roundToInt()
                val gateLabelY = ((bp.gateY - 1) * cellH + cellH * 0.6f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(gateLabelX, gateLabelY) }
                        .size(
                            width = with(androidx.compose.ui.platform.LocalDensity.current) { cellW.toDp() },
                            height = with(androidx.compose.ui.platform.LocalDensity.current) { (cellH * 0.9f).toDp() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GATE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 6.sp,
                        color = DayTodayColors.GoldTrim,
                        maxLines = 1
                    )
                }
            }

            // Compact overlay badges on Selectable Chambers (room initial + ★ YOU on selected chamber)
            blueprint?.rooms?.forEach { shifted ->
                val isSelected = focusedRoom?.id == shifted.room.id
                val xPx = (labelGutterPx + shifted.shiftedX * cellW).roundToInt()
                val yPx = (shifted.rowFromTop * cellH).roundToInt()
                val nodeW = shifted.widthCells * cellW
                val nodeH = shifted.heightCells * cellH

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .size(
                            width = with(androidx.compose.ui.platform.LocalDensity.current) { nodeW.toDp() },
                            height = with(androidx.compose.ui.platform.LocalDensity.current) { nodeH.toDp() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSelected) "★" else "•",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isSelected) 12.sp else 9.sp,
                        color = if (isSelected) DayTodayColors.GoldTrim else Color(0xFFBBD7F7),
                        maxLines = 1
                    )
                }
            }
        }

        // Selected Room & Tier Somatic Details + Confirm CTA
        val activeRoom = focusedRoom
        if (activeRoom != null) {
            val tierInfo = CastleTierInfo.forTier(activeRoom.tier)
            PixelPanel(
                borderColor = DayTodayColors.BlueprintHighlight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WAKING UP IN: ${activeRoom.name.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.GoldTrim,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${tierInfo.tier}★ • ${activeRoom.wingName}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.BlueprintHighlight
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sector: ${tierInfo.title} — ${tierInfo.somaticTheme}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DayTodayColors.BoneText
                )
                Text(
                    text = activeRoom.description ?: tierInfo.architecturalDetail,
                    fontSize = 11.sp,
                    color = DayTodayColors.MutedSlate
                )
                Spacer(modifier = Modifier.height(8.dp))
                PixelActionButton(
                    text = "STEP OUT OF YOUR ROOM & ${CastleTierInfo.actionVerbForTier(activeRoom.tier)}  >",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectRoomAndAwaken(activeRoom)
                    },
                    containerColor = DayTodayColors.BlueprintRoom.copy(alpha = 0.6f),
                    borderColor = DayTodayColors.GoldTrim,
                    textColor = DayTodayColors.GoldTrim,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AwakeningMontageScreen(
    state: DayTodayUiState,
    renderer: SceneRenderer,
    onSkipMontage: () -> Unit
) {
    val tier = state.activeRun?.startingTier ?: 3
    val tierInfo = CastleTierInfo.forTier(tier)
    val roomName = state.selectedCastleRoom?.name ?: tierInfo.title
    val stage = CastleTierInfo.resolveMontageStage(tier, state.montageProgress)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
            .padding(14.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "STAGE ${stage.stageIndex} OF ${stage.totalStages} • ${CastleTierInfo.directionGerundForTier(tier).uppercase()} TIER $tier★",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = DayTodayColors.GoldTrim
        )
        Spacer(modifier = Modifier.height(8.dp))

        SceneViewport(
            renderer = renderer,
            renderState = state.sceneState,
            hudTitle = stage.title.uppercase(),
            hudSubtitle = "$roomName • ${stage.subtitle}",
            totalDistance = 0.0,
            showMomentumBar = false,
            height = 240.dp
        )

        Spacer(modifier = Modifier.height(14.dp))

        PixelPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stage.title.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = DayTodayColors.GoldTrim
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stage.caption,
                fontSize = 13.sp,
                color = DayTodayColors.BoneText,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (stepIdx in 1..stage.totalStages) {
                    val segmentFill = when {
                        stepIdx < stage.stageIndex -> 1f
                        stepIdx == stage.stageIndex -> stage.stageProgress.coerceIn(0.08f, 1f)
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(DayTodayColors.CryptSurface)
                            .border(1.dp, DayTodayColors.SlateBorder)
                    ) {
                        if (segmentFill > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(segmentFill)
                                    .height(6.dp)
                                    .background(DayTodayColors.GoldTrim)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        PixelActionButton(
            text = "Step Straight to Gatehouse  >>",
            onClick = onSkipMontage,
            borderColor = DayTodayColors.SlateBorder,
            textColor = DayTodayColors.MutedSlate
        )
    }
}
