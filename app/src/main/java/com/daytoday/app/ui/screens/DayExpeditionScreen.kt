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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.EnergyModality
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.RunPhase
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelActionButton
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.SceneViewport
import com.daytoday.app.ui.components.categoryAccentColor
import com.daytoday.app.ui.renderer.SceneRenderer
import com.daytoday.app.ui.theme.DayTodayColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DayExpeditionScreen(
    state: DayTodayUiState,
    renderer: SceneRenderer,
    onLogBehavior: (BehaviorEntity) -> Unit,
    onOpenLibrary: () -> Unit,
    onCloseLibrary: () -> Unit,
    onOpenCreateDialog: () -> Unit,
    onCloseCreateDialog: () -> Unit,
    onCreateBehavior: (title: String, category: BehaviorCategory, saveToLibrary: Boolean, logNow: Boolean) -> Unit,
    onReturnToCastleStudy: () -> Unit,
    onResumeTrailFromStudy: () -> Unit,
    onOpenStudyJournal: () -> Unit,
    onCloseStudyJournal: () -> Unit,
    onBulkLogInStudy: (countsByBehaviorId: Map<String, Int>, journalNotes: String) -> Unit,
    onStartBedtime: () -> Unit,
    onSkipBedtimeMontage: () -> Unit,
    onGetBackUpToStudy: () -> Unit,
    onOpenInsightsTab: () -> Unit = {},
    onAdvanceToNextDayForTest: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val run = state.activeRun
    val modality = EnergyModality.fromCode(run?.energyModality)
    val isLowMomentumRecovery = state.velocity <= (MomentumPhysicsEngine.V_MIN * MomentumPhysicsEngine.RECOVERY_THRESHOLD_RATIO)
    val todayCountsByBehavior = remember(state.todayLogs) {
        state.todayLogs.groupingBy { it.behaviorId }.eachCount()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
    ) {
        // Top 35% Parallax Expedition / Castle Interior / Bedtime / Sleeping Viewport
        val hudTitle = when (state.runPhase) {
            RunPhase.CASTLE_STUDY -> "CASTLE STUDY & DEN • ${state.sceneState.windowTimeOfDay.label.uppercase()} WINDOW"
            RunPhase.BEDTIME_MONTAGE -> "RETIRING TO SANCTUARY • ${state.currentLogicalDate}"
            RunPhase.SLEEPING_QUARTERS -> "SANCTUARY QUARTERS • ASLEEP"
            else -> "${modality.biome.displayName.uppercase()} • TIER ${run?.startingTier ?: 3}"
        }
        val hudSubtitle = when (state.runPhase) {
            RunPhase.CASTLE_STUDY ->
                "Workbench, hearth & cozy couch • ${String.format("%.2f", state.totalDistance)} mi explored"
            RunPhase.BEDTIME_MONTAGE ->
                "Cozy candlelit rest • Tap below or wait to drift off"
            RunPhase.SLEEPING_QUARTERS ->
                "Resting safely in warm quarters • ${String.format("%.2f", state.totalDistance)} mi traveled"
            else -> if (isLowMomentumRecovery) {
                "Low Momentum: Self-Care taps grant 1.5x Recovery Boost!"
            } else {
                "${modality.displayName} Modality (Strength ${run?.energyStrength ?: 3}/5)"
            }
        }

        SceneViewport(
            renderer = renderer,
            renderState = state.sceneState,
            hudTitle = hudTitle,
            hudSubtitle = hudSubtitle,
            totalDistance = state.totalDistance,
            showMomentumBar = state.runPhase == RunPhase.DAY_EXPEDITION,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.35f)
        )

        // Bottom 65% Interactive Surface by Phase
        when (state.runPhase) {
            RunPhase.CASTLE_STUDY -> {
                CastleStudyContent(
                    state = state,
                    onResumeTrail = onResumeTrailFromStudy,
                    onOpenStudyJournal = onOpenStudyJournal,
                    onOpenLibrary = onOpenInsightsTab,
                    onOpenCreateDialog = onOpenCreateDialog,
                    onGoToBed = onStartBedtime,
                    onAdvanceToNextDayForTest = onAdvanceToNextDayForTest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.65f)
                )
            }

            RunPhase.BEDTIME_MONTAGE -> {
                BedtimeMontageContent(
                    progress = state.bedtimeProgress,
                    onSkip = onSkipBedtimeMontage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.65f)
                )
            }

            RunPhase.SLEEPING_QUARTERS -> {
                SleepingQuartersContent(
                    state = state,
                    onGetBackUp = onGetBackUpToStudy,
                    onAdvanceToNextDayForTest = onAdvanceToNextDayForTest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.65f)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.65f)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tileHeight = 56.dp
                    val tileSpacing = 8.dp

                    androidx.compose.foundation.layout.BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Reserve ~22.dp for the section header row above the grid
                        val headerReserve = 22.dp
                        val gridAvailableHeight = (maxHeight - headerReserve).coerceAtLeast(tileHeight)
                        val rowsThatFit = ((gridAvailableHeight + tileSpacing) / (tileHeight + tileSpacing))
                            .toInt()
                            .coerceAtLeast(1)
                        val maxCardsToShow = (rowsThatFit * 2).coerceAtMost(state.quickTapBehaviors.size)
                        val visibleQuickTaps = state.quickTapBehaviors.take(maxCardsToShow)
                        val pairedRows = visibleQuickTaps.chunked(2)

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(tileSpacing)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "QUICK-TAP ACTIONS (14D TOP ${visibleQuickTaps.size})",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = DayTodayColors.GoldTrim
                                )
                                Text(
                                    text = "Today: ${state.todayLogs.size} logged",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = DayTodayColors.MutedSlate
                                )
                            }

                            pairedRows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tileSpacing)
                                ) {
                                    pair.forEach { behavior ->
                                        QuickTapBehaviorTile(
                                            behavior = behavior,
                                            todayCount = todayCountsByBehavior[behavior.id] ?: 0,
                                            recoveryBoostActive = isLowMomentumRecovery &&
                                                behavior.category == BehaviorCategory.SELF_CARE.code,
                                            tileHeight = tileHeight,
                                            modifier = Modifier.weight(1f),
                                            onTap = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onLogBehavior(behavior)
                                            }
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Recent activity ticker (compact single line)
                    if (state.todayLogs.isNotEmpty()) {
                        val latest = state.todayLogs.first()
                        Text(
                            text = "Latest: ${latest.title} (${if (latest.impulseApplied >= 0) "+" else ""}${String.format("%.1f", latest.impulseApplied)})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = DayTodayColors.MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Action Bar: + Log Ad-Hoc / New & Behavior Library
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelActionButton(
                            text = "+ Ad-Hoc / New",
                            onClick = onOpenCreateDialog,
                            borderColor = DayTodayColors.BlueprintHighlight,
                            textColor = DayTodayColors.BlueprintHighlight,
                            modifier = Modifier.weight(1f)
                        )
                        PixelActionButton(
                            text = "Behavior Library (${state.allBehaviors.size})",
                            onClick = onOpenLibrary,
                            borderColor = DayTodayColors.SlateBorder,
                            textColor = DayTodayColors.BoneText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Return to Castle Study CTA (available at any point in the day)
                    PixelActionButton(
                        text = "RETURN TO CASTLE (REST IN STUDY)",
                        onClick = onReturnToCastleStudy,
                        containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.16f),
                        borderColor = DayTodayColors.GoldTrim,
                        textColor = DayTodayColors.GoldTrim,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Full Behavior Library Bottom Sheet
    if (state.showBehaviorLibrarySheet) {
        BehaviorLibraryBottomSheet(
            state = state,
            onDismiss = onCloseLibrary,
            onLogBehavior = { b ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLogBehavior(b)
            }
        )
    }

    // + Log Ad-Hoc / New Behavior Dialog
    if (state.showCreateBehaviorDialog) {
        CreateBehaviorDialog(
            onDismiss = onCloseCreateDialog,
            onSave = onCreateBehavior
        )
    }

    // Castle Study Journal & Bulk-Add Modal Sheet
    if (state.showStudyJournalSheet) {
        StudyJournalBulkLogSheet(
            state = state,
            onDismiss = onCloseStudyJournal,
            onSave = onBulkLogInStudy
        )
    }
}

@Composable
private fun QuickTapBehaviorTile(
    behavior: BehaviorEntity,
    todayCount: Int,
    recoveryBoostActive: Boolean,
    tileHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    onTap: () -> Unit
) {
    val category = BehaviorCategory.fromCode(behavior.category)
    val accent = categoryAccentColor(category)
    val isVice = category == BehaviorCategory.VICE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(tileHeight)
            .background(DayTodayColors.StonePanel)
            .border(
                width = 1.5.dp,
                color = if (recoveryBoostActive) DayTodayColors.WarmAmber else accent.copy(alpha = 0.8f)
            )
            .clickable(onClick = onTap)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = behavior.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DayTodayColors.BoneText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (recoveryBoostActive) "CARE 1.5x" else category.shortTag,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (recoveryBoostActive) DayTodayColors.WarmAmber else accent,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${todayCount}x today",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (todayCount > 0) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 9.sp,
                    color = if (todayCount > 0) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate,
                    maxLines = 1
                )
                Text(
                    text = " • ${if (isVice) "${behavior.baseWeight}" else "+${behavior.baseWeight}"}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = DayTodayColors.MutedSlate,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CastleStudyContent(
    state: DayTodayUiState,
    onResumeTrail: () -> Unit,
    onOpenStudyJournal: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenCreateDialog: () -> Unit,
    onGoToBed: () -> Unit,
    onAdvanceToNextDayForTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Castle Study & Cozy Den",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DayTodayColors.GoldTrim
        )
        Text(
            text = "Take a breather by the hearth. Log what happened back indoors, write in today's journal, head back out onto the trail, or go to bed whenever you're ready.",
            fontSize = 12.sp,
            color = DayTodayColors.MutedSlate,
            lineHeight = 17.sp
        )

        TodayChroniclePanel(state = state, title = "TODAY'S CHRONICLE")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PixelActionButton(
                text = "Journal & Bulk-Log",
                onClick = onOpenStudyJournal,
                containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.16f),
                borderColor = DayTodayColors.GoldTrim,
                textColor = DayTodayColors.GoldTrim,
                modifier = Modifier.weight(1f)
            )
            PixelActionButton(
                text = "Library (${state.allBehaviors.size})",
                onClick = onOpenLibrary,
                borderColor = DayTodayColors.SlateBorder,
                textColor = DayTodayColors.BoneText,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PixelActionButton(
                text = "+ Ad-Hoc / New",
                onClick = onOpenCreateDialog,
                borderColor = DayTodayColors.SlateBorder,
                textColor = DayTodayColors.BoneText,
                modifier = Modifier.weight(1f)
            )
            PixelActionButton(
                text = "Resume Trail",
                onClick = onResumeTrail,
                borderColor = DayTodayColors.BlueprintHighlight,
                textColor = DayTodayColors.BlueprintHighlight,
                modifier = Modifier.weight(1f)
            )
        }

        PixelActionButton(
            text = "GO TO BED (END DAY)",
            onClick = onGoToBed,
            containerColor = DayTodayColors.WarmAmber.copy(alpha = 0.18f),
            borderColor = DayTodayColors.WarmAmber,
            textColor = DayTodayColors.WarmAmber,
            modifier = Modifier.fillMaxWidth()
        )

        PixelActionButton(
            text = "[TEST] End Current Day & Move to Next Day >>",
            onClick = onAdvanceToNextDayForTest,
            borderColor = DayTodayColors.WarmAmber,
            textColor = DayTodayColors.WarmAmber,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BedtimeMontageContent(
    progress: Float,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val caption = when {
        progress < 0.35f -> "Banking the hearth embers in the Study..."
        progress < 0.7f -> "Stepping into the candlelit Sanctuary quarters..."
        else -> "Tucking into the warm canopy bed for the night..."
    }
    Column(
        modifier = modifier
            .clickable(onClick = onSkip)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Good Night, Traveler",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DayTodayColors.WarmAmber
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = caption,
            fontSize = 13.sp,
            color = DayTodayColors.BoneText
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(DayTodayColors.CryptSurface)
                .border(1.5.dp, DayTodayColors.GoldDim)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .height(10.dp)
                    .background(DayTodayColors.WarmAmber)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        PixelActionButton(
            text = "SKIP TO REST",
            onClick = onSkip,
            borderColor = DayTodayColors.SlateBorder,
            textColor = DayTodayColors.MutedSlate
        )
    }
}

@Composable
private fun SleepingQuartersContent(
    state: DayTodayUiState,
    onGetBackUp: () -> Unit,
    onAdvanceToNextDayForTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Resting in Sanctuary Quarters",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DayTodayColors.GoldTrim
        )
        TodayChroniclePanel(state = state, title = "TODAY'S CHRONICLE (SEALED)")
        Text(
            text = "Predictive correlations have recalculated. Check World Map or Insights & Data to explore your journey.",
            fontSize = 12.sp,
            color = DayTodayColors.MutedSlate
        )
        PixelActionButton(
            text = "Get Back Up (Return to Study)",
            onClick = onGetBackUp,
            containerColor = DayTodayColors.BlueprintHighlight.copy(alpha = 0.16f),
            borderColor = DayTodayColors.BlueprintHighlight,
            textColor = DayTodayColors.BlueprintHighlight,
            modifier = Modifier.fillMaxWidth()
        )
        PixelActionButton(
            text = "[TEST] End Current Day & Move to Next Day >>",
            onClick = onAdvanceToNextDayForTest,
            borderColor = DayTodayColors.WarmAmber,
            textColor = DayTodayColors.WarmAmber,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TodayChroniclePanel(
    state: DayTodayUiState,
    title: String
) {
    val tile = state.lastUnlockedTile
    val notes = state.activeRun?.sleepNotes
    PixelPanel {
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = DayTodayColors.GoldTrim
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "• Behaviors Logged: ${state.todayLogs.size}",
            fontSize = 13.sp,
            color = DayTodayColors.BoneText
        )
        Text(
            text = "• Distance Traveled: ${String.format("%.2f", state.totalDistance)} miles",
            fontSize = 13.sp,
            color = DayTodayColors.BoneText
        )
        if (!notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• Journal: $notes",
                fontSize = 12.sp,
                color = DayTodayColors.WarmAmber
            )
        }
        if (tile != null) {
            Text(
                text = "• World Map Uncovered: (${tile.gridX}, ${tile.gridY}) • ${tile.biomeType}",
                fontSize = 13.sp,
                color = DayTodayColors.BlueprintHighlight
            )
            if (tile.hasPoi == 1 && tile.poiTitle != null) {
                Text(
                    text = "★ Landmark Discovered: ${tile.poiTitle}!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DayTodayColors.WarmAmber
                )
            }
        }
        if (state.todayLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Recent today: ${state.todayLogs.take(4).joinToString(", ") { it.title }}",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = DayTodayColors.MutedSlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyJournalBulkLogSheet(
    state: DayTodayUiState,
    onDismiss: () -> Unit,
    onSave: (countsByBehaviorId: Map<String, Int>, journalNotes: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var journalNotes by remember(state.showStudyJournalSheet) {
        mutableStateOf(state.activeRun?.sleepNotes.orEmpty())
    }
    var searchQuery by remember { mutableStateOf("") }
    val selectedCounts = remember(state.showStudyJournalSheet) {
        androidx.compose.runtime.mutableStateMapOf<String, Int>()
    }
    val totalPendingLogs = selectedCounts.values.sum()

    val filteredBehaviors = state.allBehaviors.filter { b ->
        searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DayTodayColors.CryptSurface,
        contentColor = DayTodayColors.BoneText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(560.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Study Journal & Bulk-Add Today",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DayTodayColors.GoldTrim
            )
            Text(
                text = "Record notes or add multiple behaviors that happened after returning inside. Everything saves to today.",
                fontSize = 11.sp,
                color = DayTodayColors.MutedSlate
            )
            OutlinedTextField(
                value = journalNotes,
                onValueChange = { journalNotes = it },
                label = { Text("Journal / Evening Notes", fontSize = 11.sp) },
                placeholder = { Text("How is your evening going?", fontSize = 12.sp) },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DayTodayColors.GoldTrim,
                    unfocusedBorderColor = DayTodayColors.SlateBorder,
                    focusedTextColor = DayTodayColors.BoneText,
                    unfocusedTextColor = DayTodayColors.BoneText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter behaviors to bulk-add...", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DayTodayColors.BlueprintHighlight,
                    unfocusedBorderColor = DayTodayColors.SlateBorder,
                    focusedTextColor = DayTodayColors.BoneText,
                    unfocusedTextColor = DayTodayColors.BoneText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredBehaviors, key = { it.id }) { behavior ->
                    val cat = BehaviorCategory.fromCode(behavior.category)
                    val accent = categoryAccentColor(cat)
                    val count = selectedCounts[behavior.id] ?: 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (count > 0) accent.copy(alpha = 0.14f) else DayTodayColors.StonePanel)
                            .border(1.dp, if (count > 0) accent else DayTodayColors.SlateBorder)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = behavior.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = DayTodayColors.BoneText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cat.shortTag,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = accent
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(DayTodayColors.CryptSurface)
                                    .border(1.dp, DayTodayColors.SlateBorder)
                                    .clickable {
                                        if (count > 0) selectedCounts[behavior.id] = count - 1
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("-", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = DayTodayColors.BoneText)
                            }
                            Text(
                                text = "$count",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (count > 0) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
                            )
                            Box(
                                modifier = Modifier
                                    .background(DayTodayColors.CryptSurface)
                                    .border(1.dp, accent)
                                    .clickable {
                                        selectedCounts[behavior.id] = count + 1
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("+", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelActionButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    borderColor = DayTodayColors.SlateBorder,
                    textColor = DayTodayColors.MutedSlate,
                    modifier = Modifier.weight(0.35f)
                )
                PixelActionButton(
                    text = if (totalPendingLogs > 0) "Save Journal & Log (+$totalPendingLogs)" else "Save Journal Notes",
                    onClick = { onSave(selectedCounts.toMap(), journalNotes) },
                    containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.2f),
                    borderColor = DayTodayColors.GoldTrim,
                    textColor = DayTodayColors.GoldTrim,
                    modifier = Modifier.weight(0.65f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BehaviorLibraryBottomSheet(
    state: DayTodayUiState,
    onDismiss: () -> Unit,
    onLogBehavior: (BehaviorEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BehaviorCategory?>(null) }

    val insightsById = remember(state.insightItems) {
        state.insightItems.associateBy { it.behavior.id }
    }

    val filtered = state.allBehaviors.filter { b ->
        val matchesCategory = selectedCategory == null || b.category == selectedCategory?.code
        val matchesQuery = searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DayTodayColors.CryptSurface,
        contentColor = DayTodayColors.BoneText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Behavior Library (Zero-Confirmation Tap)",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DayTodayColors.GoldTrim
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search behaviors...", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DayTodayColors.GoldTrim,
                    unfocusedBorderColor = DayTodayColors.SlateBorder,
                    focusedTextColor = DayTodayColors.BoneText,
                    unfocusedTextColor = DayTodayColors.BoneText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipPixel("ALL", selectedCategory == null) { selectedCategory = null }
                BehaviorCategory.entries.forEach { cat ->
                    FilterChipPixel(cat.shortTag, selectedCategory == cat) {
                        selectedCategory = if (selectedCategory == cat) null else cat
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { behavior ->
                    val cat = BehaviorCategory.fromCode(behavior.category)
                    val accent = categoryAccentColor(cat)
                    val insight = insightsById[behavior.id]
                    val scoreLabel = when {
                        insight == null -> String.format("Est %+.2f (Prov 0d)", behavior.baseWeight * 0.25)
                        insight.isProvisional -> String.format("%+.2f (%s)", insight.displayScore, insight.scoreSourceLabel)
                        else -> String.format("Val %+.2f", insight.displayScore)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DayTodayColors.StonePanel)
                            .border(1.dp, accent.copy(alpha = 0.6f))
                            .clickable { onLogBehavior(behavior) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = behavior.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DayTodayColors.BoneText
                            )
                            Text(
                                text = "${cat.displayName}  •  Uses: ${behavior.usageCount}  •  $scoreLabel",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = DayTodayColors.MutedSlate
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (behavior.baseWeight >= 0) "+LOG" else "DRAIN",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPixel(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) DayTodayColors.GoldTrim.copy(alpha = 0.25f) else DayTodayColors.StonePanel)
            .border(1.dp, if (selected) DayTodayColors.GoldTrim else DayTodayColors.SlateBorder)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
        )
    }
}

@Composable
private fun CreateBehaviorDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, category: BehaviorCategory, saveToLibrary: Boolean, logNow: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(BehaviorCategory.SELF_CARE) }
    var saveToLibrary by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayTodayColors.CryptSurface,
        title = {
            Text(
                text = "Log Ad-Hoc / New Behavior",
                fontFamily = FontFamily.Serif,
                color = DayTodayColors.GoldTrim
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Behavior Name", fontSize = 12.sp) },
                    placeholder = { Text("e.g., Cold shower, Guitar 15m", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DayTodayColors.GoldTrim,
                        unfocusedBorderColor = DayTodayColors.SlateBorder,
                        focusedTextColor = DayTodayColors.BoneText,
                        unfocusedTextColor = DayTodayColors.BoneText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BehaviorCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        val accent = categoryAccentColor(cat)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) accent.copy(alpha = 0.25f) else DayTodayColors.StonePanel)
                                .border(1.dp, if (active) accent else DayTodayColors.SlateBorder)
                                .clickable { selectedCategory = cat }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.shortTag,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (active) accent else DayTodayColors.MutedSlate
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = saveToLibrary,
                        onCheckedChange = { saveToLibrary = it }
                    )
                    Text(
                        text = "Save to permanent Behavior Library",
                        fontSize = 12.sp,
                        color = DayTodayColors.BoneText
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onSave(title, selectedCategory, saveToLibrary, true) }
            ) {
                Text("LOG NOW", color = DayTodayColors.GoldTrim, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = DayTodayColors.MutedSlate, fontFamily = FontFamily.Monospace)
            }
        }
    )
}
