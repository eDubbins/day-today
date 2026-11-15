package com.daytoday.app.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.data.local.CastleRoomEntity
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelActionButton
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.SceneViewport
import com.daytoday.app.ui.renderer.SceneRenderer
import com.daytoday.app.ui.theme.DayTodayColors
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

        // Symphony of the Night Cross-Section Blueprint Map
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DayTodayColors.BlueprintBg)
                .border(2.dp, DayTodayColors.BlueprintHighlight.copy(alpha = 0.7f))
        ) {
            val totalW = constraints.maxWidth.toFloat()
            val totalH = constraints.maxHeight.toFloat()
            val cols = (blueprint?.columns ?: 8).coerceAtLeast(1)
            val rows = (blueprint?.rows ?: 6).coerceAtLeast(1)
            val labelGutterPx = totalW * 0.20f
            val mapW = totalW - labelGutterPx
            val cellW = mapW / cols
            val cellH = totalH / rows

            // Blueprint grid, shifted corridors, and vertical shafts
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Fine SotN blueprint grid lines
                for (c in 0..cols) {
                    val x = labelGutterPx + c * cellW
                    drawLine(
                        color = DayTodayColors.BlueprintGrid.copy(alpha = 0.45f),
                        start = Offset(x, 0f),
                        end = Offset(x, totalH),
                        strokeWidth = 1f
                    )
                }
                for (r in 0..rows) {
                    val y = r * cellH
                    drawLine(
                        color = DayTodayColors.BlueprintGrid.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(totalW, y),
                        strokeWidth = 1.5f
                    )
                }

                // Shifted corridors & stair shafts connecting rooms
                blueprint?.corridors?.forEach { seg ->
                    val x1 = labelGutterPx + (seg.fromX + 0.5f) * cellW
                    val y1 = (seg.fromRow + 0.5f) * cellH
                    val x2 = labelGutterPx + (seg.toX + 0.5f) * cellW
                    val y2 = (seg.toRow + 0.5f) * cellH
                    drawLine(
                        color = if (seg.isVerticalShaft) DayTodayColors.GoldTrim.copy(alpha = 0.85f)
                        else DayTodayColors.BlueprintHighlight.copy(alpha = 0.7f),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = if (seg.isVerticalShaft) 3f else 4f
                    )
                }
            }

            // Tier elevation labels on the left gutter (Tier 5 at top -> Tier 0 at bottom)
            for (row in 0 until rows) {
                val tier = 5 - row
                Box(
                    modifier = Modifier
                        .offset { IntOffset(6, (row * cellH + cellH * 0.28f).roundToInt()) }
                        .width(64.dp),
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

            // Interactive Shifted Castle Room Nodes
            blueprint?.rooms?.forEach { shifted ->
                val isSelected = focusedRoom?.id == shifted.room.id
                val xPx = (labelGutterPx + shifted.shiftedX * cellW + cellW * 0.08f).roundToInt()
                val yPx = (shifted.rowFromTop * cellH + cellH * 0.14f).roundToInt()
                val nodeW = (cellW * 0.84f).coerceAtLeast(32f)
                val nodeH = (cellH * 0.72f).coerceAtLeast(24f)

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .size(
                            width = with(androidx.compose.ui.platform.LocalDensity.current) { nodeW.toDp() },
                            height = with(androidx.compose.ui.platform.LocalDensity.current) { nodeH.toDp() }
                        )
                        .background(
                            if (isSelected) DayTodayColors.GoldTrim.copy(alpha = 0.25f)
                            else DayTodayColors.BlueprintRoom.copy(alpha = 0.85f)
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) DayTodayColors.GoldTrim else DayTodayColors.BlueprintHighlight
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            focusedRoom = shifted.room
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = shifted.room.name.split(" ").first(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = DayTodayColors.BoneText,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                        if (isSelected) {
                            Text(
                                text = "★ YOU",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.sp,
                                color = DayTodayColors.GoldTrim,
                                maxLines = 1
                            )
                        }
                    }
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
