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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun YesterdayReviewScreen(
    state: DayTodayUiState,
    renderer: SceneRenderer,
    onLogYesterdayBehavior: (BehaviorEntity) -> Unit,
    onRemoveYesterdayLog: (logId: String, behaviorId: String) -> Unit,
    onContinueToDawnCheckIn: () -> Unit,
    onAdvanceToNextDayForTest: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val chronologicalYesterday = remember(state.yesterdayLogs) { state.yesterdayLogs.reversed() }
    val timeFormatter = remember {
        DateTimeFormatter.ofPattern("h:mm a").withZone(ZoneId.systemDefault())
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BehaviorCategory?>(null) }

    val addableBehaviors = remember(state.allBehaviors, searchQuery, selectedCategory) {
        state.allBehaviors.filter { b ->
            val catOk = selectedCategory == null || b.category == selectedCategory?.code
            val qOk = searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
    ) {
        SceneViewport(
            renderer = renderer,
            renderState = state.sceneState,
            hudTitle = "DAWN HEARTH • YESTERDAY'S CHRONICLE",
            hudSubtitle = "${chronologicalYesterday.size} events recorded yesterday • Review before dawn",
            showMomentumBar = false,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.72f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // In-Universe Guided Reflection Prompt
            PixelPanel(
                borderColor = DayTodayColors.BlueprintHighlight.copy(alpha = 0.8f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "HEARTHSIDE REFLECTION • BEFORE THE CASTLE WAKES",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = DayTodayColors.BlueprintHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Before today's expedition begins, take a quiet look back at yesterday's trail. Did a late meal, evening wind-down, quiet win, or late scroll happen after you retired?",
                    fontSize = 11.sp,
                    color = DayTodayColors.BoneText,
                    lineHeight = 15.sp
                )
            }

            // Chronological List of All Yesterday's Logged Occurrences with Individual Removal
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "yesterday_logged_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YESTERDAY IN ORDER (${chronologicalYesterday.size})",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = DayTodayColors.GoldTrim
                        )
                        if (state.yesterdayRun?.sleepNotes?.isNotBlank() == true) {
                            Text(
                                text = "Note saved",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = DayTodayColors.WarmAmber
                            )
                        }
                    }
                }

                if (chronologicalYesterday.isEmpty()) {
                    item(key = "yesterday_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DayTodayColors.StonePanel)
                                .border(1.dp, DayTodayColors.SlateBorder)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "No events recorded for yesterday yet. Tap any event below if you'd like to reconstruct yesterday, or skip straight into today.",
                                fontSize = 11.sp,
                                color = DayTodayColors.MutedSlate
                            )
                        }
                    }
                } else {
                    items(chronologicalYesterday, key = { it.id }) { entry ->
                        val cat = BehaviorCategory.fromCode(entry.category)
                        val accent = categoryAccentColor(cat)
                        val timeStr = runCatching {
                            timeFormatter.format(Instant.ofEpochMilli(entry.loggedAt))
                        }.getOrDefault("")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DayTodayColors.StonePanel)
                                .border(1.dp, accent.copy(alpha = 0.6f))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DayTodayColors.BoneText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${cat.shortTag}  •  $timeStr  •  ${if (entry.impulseApplied >= 0) "+" else ""}${String.format("%.1f", entry.impulseApplied)}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(DayTodayColors.CryptSurface)
                                    .border(1.dp, DayTodayColors.ViceAccent.copy(alpha = 0.85f))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRemoveYesterdayLog(entry.id, entry.behaviorId)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "REMOVE",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = DayTodayColors.ViceAccent
                                )
                            }
                        }
                    }
                }

                // Add Forgotten Events to Yesterday
                item(key = "yesterday_add_header") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ADD MISSED EVENT TO YESTERDAY (T-1)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = DayTodayColors.BlueprintHighlight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search habits to add to yesterday...", fontSize = 11.sp) },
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val allSelected = selectedCategory == null
                        Box(
                            modifier = Modifier
                                .background(if (allSelected) DayTodayColors.GoldTrim.copy(alpha = 0.2f) else DayTodayColors.StonePanel)
                                .border(1.dp, if (allSelected) DayTodayColors.GoldTrim else DayTodayColors.SlateBorder)
                                .clickable { selectedCategory = null }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ALL",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = if (allSelected) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
                            )
                        }
                        BehaviorCategory.entries.forEach { cat ->
                            val selected = selectedCategory == cat
                            val accent = categoryAccentColor(cat)
                            Box(
                                modifier = Modifier
                                    .background(if (selected) accent.copy(alpha = 0.22f) else DayTodayColors.StonePanel)
                                    .border(1.dp, if (selected) accent else DayTodayColors.SlateBorder)
                                    .clickable { selectedCategory = if (selected) null else cat }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cat.shortTag,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = if (selected) accent else DayTodayColors.MutedSlate
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        addableBehaviors.forEach { behavior ->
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
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "+ ${behavior.title}",
                                    fontSize = 11.sp,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }

            // Primary Navigation to Restedness / Energy Check-In
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelActionButton(
                    text = "Skip Review",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onContinueToDawnCheckIn()
                    },
                    borderColor = DayTodayColors.SlateBorder,
                    textColor = DayTodayColors.MutedSlate,
                    modifier = Modifier.weight(0.35f)
                )
                PixelActionButton(
                    text = "BEGIN TODAY'S CHECK-IN  >",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onContinueToDawnCheckIn()
                    },
                    containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.2f),
                    borderColor = DayTodayColors.GoldTrim,
                    textColor = DayTodayColors.GoldTrim,
                    modifier = Modifier.weight(0.65f)
                )
            }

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
}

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
                    text = "Yesterday (${state.yesterdayLogs.size})",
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
