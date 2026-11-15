package com.daytoday.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.domain.EnergyModality
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelActionButton
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.SceneViewport
import com.daytoday.app.ui.components.categoryAccentColor
import com.daytoday.app.ui.components.modalityAccentColor
import com.daytoday.app.ui.renderer.SceneRenderer
import com.daytoday.app.ui.theme.DayTodayColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DawnBedroomScreen(
    state: DayTodayUiState,
    renderer: SceneRenderer,
    onRestednessChanged: (Int) -> Unit,
    onModalityChanged: (EnergyModality) -> Unit,
    onStrengthChanged: (Int) -> Unit,
    onSleepNotesChanged: (String) -> Unit,
    onOpenCatchUp: () -> Unit,
    onCloseCatchUp: () -> Unit,
    onLogYesterdayBehavior: (BehaviorEntity) -> Unit,
    onSubmitDawnCheckIn: () -> Unit,
    onAdvanceToNextDayForTest: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
    ) {
        // Top 35% Sanctuary Chamber Viewport
        SceneViewport(
            renderer = renderer,
            renderState = state.sceneState,
            hudTitle = "SANCTUARY CHAMBER • ${state.currentLogicalDate}",
            hudSubtitle = String.format(
                "The castle shifted while you slept • Dawn Bonus %.2fx",
                state.previewTemporalMultiplier
            ),
            totalDistance = 0.0,
            showMomentumBar = false,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.35f)
        )

        // Bottom 65% Reflection Check-In
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.65f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Morning Sanctuary Check-In",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DayTodayColors.BoneText
                    )
                    Text(
                        text = "No judgment, no streaks lost. Notice how you arrived today.",
                        fontSize = 12.sp,
                        color = DayTodayColors.MutedSlate
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                PixelActionButton(
                    text = "Catch-Up (T-1)",
                    onClick = onOpenCatchUp,
                    borderColor = DayTodayColors.BlueprintHighlight,
                    textColor = DayTodayColors.BlueprintHighlight
                )
            }

            // 1. Restedness (1 to 5)
            PixelPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "1. RESTEDNESS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.GoldTrim
                    )
                    Text(
                        text = restednessLabel(state.draftRestedness),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = DayTodayColors.BoneText
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (rating in 1..5) {
                        val selected = state.draftRestedness == rating
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) DayTodayColors.GoldTrim.copy(alpha = 0.25f)
                                    else DayTodayColors.CryptSurface
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.SlateBorder
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRestednessChanged(rating)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$rating",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
                            )
                        }
                    }
                }
            }

            // 2. Energy Modality (Icy / Fiery / Centered)
            PixelPanel {
                Text(
                    text = "2. ENERGY MODALITY (SETS EXPEDITION BIOME)",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DayTodayColors.GoldTrim
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EnergyModality.entries.forEach { modality ->
                        val selected = state.draftModality == modality
                        val accent = modalityAccentColor(modality)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) accent.copy(alpha = 0.20f) else DayTodayColors.CryptSurface
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent else DayTodayColors.SlateBorder
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onModalityChanged(modality)
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = modality.displayName.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (selected) accent else DayTodayColors.BoneText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when (modality) {
                                    EnergyModality.ICE -> "North • Tundra"
                                    EnergyModality.FIRE -> "S/E • Dunes"
                                    EnergyModality.CENTERED -> "West • Forest"
                                },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = DayTodayColors.MutedSlate
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (state.draftModality) {
                        EnergyModality.ICE -> "Icy: Micro-tasks & self-care grant extra momentum to thaw executive freeze."
                        EnergyModality.FIRE -> "Fiery: Momentum builds rapidly; grounding tasks smooth out volatility."
                        EnergyModality.CENTERED -> "Centered: Balanced baseline velocity and steady cruising retention."
                    },
                    fontSize = 11.sp,
                    color = DayTodayColors.MutedSlate
                )
            }

            // 3. Energy Strength / Intensity (1 to 5)
            PixelPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "3. ENERGY INTENSITY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.GoldTrim
                    )
                    Text(
                        text = if (state.draftStrength >= 4) "Deep Heartland (${state.draftStrength}/5)"
                        else "Border Ecotone (${state.draftStrength}/5)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = modalityAccentColor(state.draftModality)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (strength in 1..5) {
                        val selected = state.draftStrength == strength
                        val accent = modalityAccentColor(state.draftModality)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) accent.copy(alpha = 0.25f) else DayTodayColors.CryptSurface
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent else DayTodayColors.SlateBorder
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStrengthChanged(strength)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$strength",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) accent else DayTodayColors.MutedSlate
                            )
                        }
                    }
                }
            }

            // Optional Sleep Notes saved on daily_runs.sleep_notes
            OutlinedTextField(
                value = state.draftSleepNotes,
                onValueChange = onSleepNotesChanged,
                label = { Text("Sleep / Morning Notes (optional)", fontSize = 12.sp) },
                placeholder = { Text("e.g., Woke early, vivid dreams, sore shoulders...", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DayTodayColors.GoldTrim,
                    unfocusedBorderColor = DayTodayColors.SlateBorder,
                    focusedTextColor = DayTodayColors.BoneText,
                    unfocusedTextColor = DayTodayColors.BoneText,
                    focusedContainerColor = DayTodayColors.CryptSurface,
                    unfocusedContainerColor = DayTodayColors.CryptSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            PixelPanel(
                borderColor = DayTodayColors.BlueprintHighlight.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "THE ENCHANTED CASTLE SHIFTED OVERNIGHT",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = DayTodayColors.BlueprintHighlight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your cozy sanctuary always anchors your sleep, while the castle around it rearranges in the dark. Unlatch the door to discover where your room landed this morning.",
                    fontSize = 11.sp,
                    color = DayTodayColors.BoneText,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = CastleTierInfo.doorwayWhisperForRestedness(state.draftRestedness),
                    fontSize = 11.sp,
                    color = DayTodayColors.GoldTrim,
                    lineHeight = 15.sp
                )
            }

            PixelActionButton(
                text = "UNLATCH YOUR DOOR • WHERE DID YOU WAKE?  >",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmitDawnCheckIn()
                },
                containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.2f),
                borderColor = DayTodayColors.GoldTrim,
                textColor = DayTodayColors.GoldTrim,
                modifier = Modifier.fillMaxWidth()
            )

            PixelActionButton(
                text = "[TEST] End Current Day & Move to Next Day >>",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAdvanceToNextDayForTest()
                },
                borderColor = DayTodayColors.WarmAmber,
                textColor = DayTodayColors.WarmAmber,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (state.showMorningCatchUpSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseCatchUp,
            sheetState = sheetState,
            containerColor = DayTodayColors.CryptSurface,
            contentColor = DayTodayColors.BoneText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Morning Catch-Up (Attributed to Yesterday T-1)",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DayTodayColors.GoldTrim
                )
                Text(
                    text = "Tap any lingering evening habits or drains from last night so the T+1 predictive engine scores today accurately.",
                    fontSize = 12.sp,
                    color = DayTodayColors.MutedSlate
                )
                if (state.yesterdayLogs.isNotEmpty()) {
                    Text(
                        text = "Already logged for yesterday (${state.yesterdayLogs.size}): " +
                            state.yesterdayLogs.take(4).joinToString { it.title },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.CenteredAccent
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    state.allBehaviors.forEach { behavior ->
                        val cat = BehaviorCategory.fromCode(behavior.category)
                        val accent = categoryAccentColor(cat)
                        Box(
                            modifier = Modifier
                                .background(DayTodayColors.StonePanel)
                                .border(1.dp, accent.copy(alpha = 0.7f))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLogYesterdayBehavior(behavior)
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "+ ${behavior.title}",
                                fontSize = 11.sp,
                                color = accent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

private fun restednessLabel(rating: Int): String = when (rating) {
    1 -> "1/5 • Exhausted"
    2 -> "2/5 • Groggy"
    3 -> "3/5 • Fair"
    4 -> "4/5 • Rested"
    else -> "5/5 • Deeply Restored"
}
