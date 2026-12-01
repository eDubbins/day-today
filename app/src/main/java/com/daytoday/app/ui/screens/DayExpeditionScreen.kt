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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
    onToggleQuickBarBehavior: (BehaviorEntity) -> Unit = {},
    onOpenQuickBarEditor: () -> Unit = {},
    onCloseQuickBarEditor: () -> Unit = {},
    onTogglePinToQuickBar: (String) -> Unit = {},
    onSubtractBehavior: (String) -> Unit = {},
    onUndoLastLog: () -> Unit = {},
    onDeleteBehavior: (String) -> Unit = {},
    onMergeBehaviors: (sourceId: String, targetId: String) -> Unit = { _, _ -> },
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
                "Workbench, hearth & cozy couch • ${state.todayLogs.size} events today"
            RunPhase.BEDTIME_MONTAGE ->
                "Cozy candlelit rest • Tap below or wait to drift off"
            RunPhase.SLEEPING_QUARTERS ->
                "Resting safely in warm quarters • ${state.todayLogs.size} events today"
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
                    onOpenQuickBarEditor = onOpenQuickBarEditor,
                    onOpenLibrary = onOpenInsightsTab,
                    onOpenCreateDialog = onOpenCreateDialog,
                    onGoToBed = onStartBedtime,
                    onSubtractBehavior = onSubtractBehavior,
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
                    onSubtractBehavior = onSubtractBehavior,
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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Segmented color-coded visual representation of all habits tracked today
                    TodayHabitsSegmentedBar(todayLogs = state.todayLogs)

                    // Daily Quick-Toggle Bar (once-a-day on/off toggles, excluded from quick-tap suggestions)
                    DailyQuickToggleBar(
                        behaviors = state.quickBarBehaviors,
                        todayCountsByBehavior = todayCountsByBehavior,
                        onToggle = { behavior ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleQuickBarBehavior(behavior)
                        }
                    )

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
                                    fontSize = 9.sp,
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

                    // Action Bar: + Log Ad-Hoc / New & Behavior Library (incl. Manage Delete/Merge)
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

    // Full Behavior Library & Library Management Bottom Sheet
    if (state.showBehaviorLibrarySheet) {
        BehaviorLibraryBottomSheet(
            state = state,
            onDismiss = onCloseLibrary,
            onLogBehavior = { b ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLogBehavior(b)
            },
            onDeleteBehavior = onDeleteBehavior,
            onMergeBehaviors = onMergeBehaviors
        )
    }

    // + Log Ad-Hoc / New Behavior Dialog
    if (state.showCreateBehaviorDialog) {
        CreateBehaviorDialog(
            onDismiss = onCloseCreateDialog,
            onSave = onCreateBehavior
        )
    }

    // Castle Study Review Today & Journal Modal Sheet
    if (state.showStudyJournalSheet) {
        StudyReviewTodaySheet(
            state = state,
            todayCountsByBehavior = todayCountsByBehavior,
            onDismiss = onCloseStudyJournal,
            onSave = onBulkLogInStudy
        )
    }

    // Edit Daily Quick-Toggle Bar Modal Sheet (opened from Castle Study)
    if (state.showQuickBarEditorSheet) {
        EditQuickBarBottomSheet(
            allBehaviors = state.allBehaviors,
            pinnedIds = state.pinnedQuickBarIds,
            onTogglePin = { id ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTogglePinToQuickBar(id)
            },
            onDismiss = onCloseQuickBarEditor
        )
    }
}

@Composable
private fun TodayHabitsSegmentedBar(
    todayLogs: List<com.daytoday.app.data.local.BehaviorLogWithTitle>
) {
    val chronological = remember(todayLogs) { todayLogs.reversed() }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TODAY'S TIMELINE (${chronological.size})",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = DayTodayColors.GoldTrim
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BehaviorCategory.entries.forEach { cat ->
                    val count = chronological.count { it.category == cat.code }
                    if (count > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .height(7.dp)
                                    .background(categoryAccentColor(cat))
                            )
                            Text(
                                text = "$count",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = categoryAccentColor(cat),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(DayTodayColors.CryptSurface)
                .border(1.5.dp, DayTodayColors.GoldDim),
            contentAlignment = Alignment.Center
        ) {
            if (chronological.isEmpty()) {
                Text(
                    text = "NO HABITS RECORDED TODAY YET",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = DayTodayColors.MutedSlate
                )
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    chronological.forEachIndexed { index, log ->
                        val cat = BehaviorCategory.fromCode(log.category)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(categoryAccentColor(cat))
                        )
                        if (index < chronological.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(DayTodayColors.ObsidianBg)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuickToggleBar(
    behaviors: List<BehaviorEntity>,
    todayCountsByBehavior: Map<String, Int>,
    onToggle: (BehaviorEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DAILY QUICK BAR (${behaviors.count { (todayCountsByBehavior[it.id] ?: 0) > 0 }}/${behaviors.size})",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = DayTodayColors.BlueprintHighlight
            )
            Text(
                text = "Tap to log • Edit in Castle Study",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = DayTodayColors.MutedSlate
            )
        }
        if (behaviors.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DayTodayColors.CryptSurface)
                    .border(1.dp, DayTodayColors.SlateBorder)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "No daily habits pinned. Configure them inside Castle Study -> Quick Bar.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = DayTodayColors.MutedSlate
                )
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(behaviors, key = { it.id }) { behavior ->
                    val cat = BehaviorCategory.fromCode(behavior.category)
                    val accent = categoryAccentColor(cat)
                    val count = todayCountsByBehavior[behavior.id] ?: 0
                    val done = count > 0
                    Row(
                        modifier = Modifier
                            .background(
                                if (done) accent.copy(alpha = 0.24f) else DayTodayColors.CryptSurface
                            )
                            .border(
                                width = if (done) 1.5.dp else 1.dp,
                                color = if (done) accent else DayTodayColors.SlateBorder
                            )
                            .clickable { onToggle(behavior) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (done) accent else DayTodayColors.StonePanel
                                )
                                .border(1.dp, if (done) accent else DayTodayColors.SlateBorder)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${count}x",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = if (done) DayTodayColors.ObsidianBg else DayTodayColors.MutedSlate
                            )
                        }
                        Text(
                            text = behavior.title,
                            fontSize = 10.sp,
                            fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                            color = if (done) DayTodayColors.BoneText else DayTodayColors.MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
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
            lineHeight = 12.sp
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (todayCount > 0) "${todayCount}x today" else "0x today",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (todayCount > 0) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 9.sp,
                    color = if (todayCount > 0) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate,
                    maxLines = 1
                )
                Text(
                    text = "• ${if (isVice) "${behavior.baseWeight}" else "+${behavior.baseWeight}"}",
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
    onOpenQuickBarEditor: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenCreateDialog: () -> Unit,
    onGoToBed: () -> Unit,
    onSubtractBehavior: (String) -> Unit,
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
            text = "Take a breather by the hearth. Review or adjust today's habits, edit your daily quick bar, write in your journal, head back out, or turn in for the night.",
            fontSize = 12.sp,
            color = DayTodayColors.MutedSlate,
            lineHeight = 17.sp
        )

        TodayChroniclePanel(
            state = state,
            title = "TODAY'S CHRONICLE",
            onSubtractBehavior = onSubtractBehavior
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PixelActionButton(
                text = "Review Today & Journal",
                onClick = onOpenStudyJournal,
                containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.16f),
                borderColor = DayTodayColors.GoldTrim,
                textColor = DayTodayColors.GoldTrim,
                modifier = Modifier.weight(1f)
            )
            PixelActionButton(
                text = "Quick Bar (${state.quickBarBehaviors.size})",
                onClick = onOpenQuickBarEditor,
                borderColor = DayTodayColors.BlueprintHighlight,
                textColor = DayTodayColors.BlueprintHighlight,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PixelActionButton(
                text = "Library & Stats",
                onClick = onOpenLibrary,
                borderColor = DayTodayColors.SlateBorder,
                textColor = DayTodayColors.BoneText,
                modifier = Modifier.weight(1f)
            )
            PixelActionButton(
                text = "+ Ad-Hoc / New",
                onClick = onOpenCreateDialog,
                borderColor = DayTodayColors.SlateBorder,
                textColor = DayTodayColors.BoneText,
                modifier = Modifier.weight(1f)
            )
        }

        PixelActionButton(
            text = "Resume Trail",
            onClick = onResumeTrail,
            borderColor = DayTodayColors.BlueprintHighlight,
            textColor = DayTodayColors.BlueprintHighlight,
            modifier = Modifier.fillMaxWidth()
        )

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
    onSubtractBehavior: (String) -> Unit,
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
        TodayChroniclePanel(
            state = state,
            title = "TODAY'S CHRONICLE (SEALED)",
            onSubtractBehavior = onSubtractBehavior
        )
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
    title: String,
    onSubtractBehavior: (String) -> Unit
) {
    val tile = state.lastUnlockedTile
    val notes = state.activeRun?.sleepNotes
    val groupedCounts = remember(state.todayLogs) {
        state.todayLogs
            .groupBy { it.behaviorId }
            .mapNotNull { (behaviorId, entries) ->
                val sample = entries.firstOrNull() ?: return@mapNotNull null
                Triple(behaviorId, sample.title, entries.size)
            }
    }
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
        if (groupedCounts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            groupedCounts.take(6).forEach { (behaviorId, bTitle, count) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• $bTitle (${count}x)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.MutedSlate,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .background(DayTodayColors.CryptSurface)
                            .border(1.dp, DayTodayColors.WarmAmber)
                            .clickable { onSubtractBehavior(behaviorId) }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "-1",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = DayTodayColors.WarmAmber
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyReviewTodaySheet(
    state: DayTodayUiState,
    todayCountsByBehavior: Map<String, Int>,
    onDismiss: () -> Unit,
    onSave: (countsByBehaviorId: Map<String, Int>, journalNotes: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var journalNotes by remember(state.showStudyJournalSheet) {
        mutableStateOf(state.activeRun?.sleepNotes.orEmpty())
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BehaviorCategory?>(null) }
    val selectedDeltas = remember(state.showStudyJournalSheet) {
        androidx.compose.runtime.mutableStateMapOf<String, Int>()
    }
    val addedTotal = selectedDeltas.values.filter { it > 0 }.sum()
    val removedTotal = selectedDeltas.values.filter { it < 0 }.sumOf { -it }

    // Behaviors logged today so far (or given positive additions during this review)
    val todayIdsOrdered = remember(state.todayLogs) {
        state.todayLogs.map { it.behaviorId }.distinct()
    }
    val todayBehaviors = remember(state.allBehaviors, todayIdsOrdered, selectedDeltas.keys.toSet()) {
        val byId = state.allBehaviors.associateBy { it.id }
        val activeIds = (todayIdsOrdered + selectedDeltas.keys).distinct()
        activeIds.mapNotNull { byId[it] }
    }
    val todayBehaviorSet = todayBehaviors.map { it.id }.toSet()

    val libraryBehaviors = state.allBehaviors.filter { b ->
        b.id !in todayBehaviorSet &&
            (selectedCategory == null || b.category == selectedCategory?.code) &&
            (searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true))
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
                .height(580.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Review Today & Journal",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DayTodayColors.GoldTrim
            )
            Text(
                text = "Fine-tune today's logged habits with +/- below, add anything you missed from your library, and save evening notes.",
                fontSize = 11.sp,
                color = DayTodayColors.MutedSlate
            )
            OutlinedTextField(
                value = journalNotes,
                onValueChange = { journalNotes = it },
                label = { Text("Journal / Evening Notes", fontSize = 11.sp) },
                placeholder = { Text("How has today felt so far?", fontSize = 12.sp) },
                minLines = 2,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DayTodayColors.GoldTrim,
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
                item(key = "today_section_header") {
                    Text(
                        text = "TODAY SO FAR (${todayBehaviors.size} HABITS)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = DayTodayColors.GoldTrim
                    )
                }
                if (todayBehaviors.isEmpty()) {
                    item(key = "today_section_empty") {
                        Text(
                            text = "Nothing logged yet today — add events from your Library below.",
                            fontSize = 11.sp,
                            color = DayTodayColors.MutedSlate
                        )
                    }
                } else {
                    items(todayBehaviors, key = { "today_${it.id}" }) { behavior ->
                        ReviewBehaviorCounterRow(
                            behavior = behavior,
                            baseToday = todayCountsByBehavior[behavior.id] ?: 0,
                            delta = selectedDeltas[behavior.id] ?: 0,
                            onDeltaChange = { newDelta -> selectedDeltas[behavior.id] = newDelta }
                        )
                    }
                }

                item(key = "library_section_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ADD FROM BEHAVIOR LIBRARY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = DayTodayColors.BlueprintHighlight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filter library to add events...", fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DayTodayColors.BlueprintHighlight,
                            unfocusedBorderColor = DayTodayColors.SlateBorder,
                            focusedTextColor = DayTodayColors.BoneText,
                            unfocusedTextColor = DayTodayColors.BoneText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(5.dp))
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
                }

                items(libraryBehaviors, key = { "lib_${it.id}" }) { behavior ->
                    ReviewBehaviorCounterRow(
                        behavior = behavior,
                        baseToday = todayCountsByBehavior[behavior.id] ?: 0,
                        delta = selectedDeltas[behavior.id] ?: 0,
                        onDeltaChange = { newDelta -> selectedDeltas[behavior.id] = newDelta }
                    )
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
                val saveLabel = when {
                    addedTotal > 0 && removedTotal > 0 -> "Save (+$addedTotal / -$removedTotal)"
                    addedTotal > 0 -> "Save & Add (+$addedTotal)"
                    removedTotal > 0 -> "Save & Remove (-$removedTotal)"
                    else -> "Save Journal Notes"
                }
                PixelActionButton(
                    text = saveLabel,
                    onClick = { onSave(selectedDeltas.toMap(), journalNotes) },
                    containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.2f),
                    borderColor = DayTodayColors.GoldTrim,
                    textColor = DayTodayColors.GoldTrim,
                    modifier = Modifier.weight(0.65f)
                )
            }
        }
    }
}

@Composable
private fun ReviewBehaviorCounterRow(
    behavior: BehaviorEntity,
    baseToday: Int,
    delta: Int,
    onDeltaChange: (Int) -> Unit
) {
    val cat = BehaviorCategory.fromCode(behavior.category)
    val accent = categoryAccentColor(cat)
    val netToday = (baseToday + delta).coerceAtLeast(0)
    val highlightBorder = when {
        delta > 0 -> accent
        delta < 0 -> DayTodayColors.WarmAmber
        netToday > 0 -> accent.copy(alpha = 0.55f)
        else -> DayTodayColors.SlateBorder
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (delta != 0) highlightBorder.copy(alpha = 0.14f) else DayTodayColors.StonePanel)
            .border(1.dp, highlightBorder)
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
                text = "${cat.shortTag} • Today: ${netToday}x" +
                    if (delta != 0) " (${if (delta > 0) "+$delta" else "$delta"})" else "",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = if (delta < 0) DayTodayColors.WarmAmber else accent
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(DayTodayColors.CryptSurface)
                    .border(
                        1.dp,
                        if (netToday > 0) DayTodayColors.WarmAmber else DayTodayColors.SlateBorder
                    )
                    .clickable(enabled = netToday > 0) {
                        if (netToday > 0) onDeltaChange(delta - 1)
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "-",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (netToday > 0) DayTodayColors.WarmAmber else DayTodayColors.MutedSlate
                )
            }
            Text(
                text = "$netToday",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (netToday > 0) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
            )
            Box(
                modifier = Modifier
                    .background(DayTodayColors.CryptSurface)
                    .border(1.dp, accent)
                    .clickable { onDeltaChange(delta + 1) }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("+", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = accent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditQuickBarBottomSheet(
    allBehaviors: List<BehaviorEntity>,
    pinnedIds: Set<String>,
    onTogglePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BehaviorCategory?>(null) }

    val sorted = remember(allBehaviors, pinnedIds, searchQuery, selectedCategory) {
        allBehaviors
            .filter { b ->
                (selectedCategory == null || b.category == selectedCategory?.code) &&
                    (searchQuery.isBlank() || b.title.contains(searchQuery, ignoreCase = true))
            }
            .sortedWith(
                compareByDescending<BehaviorEntity> { it.id in pinnedIds }
                    .thenByDescending { it.usageCount }
                    .thenBy { it.title }
            )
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
                .height(540.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Daily Quick Bar",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DayTodayColors.GoldTrim
                )
                Text(
                    text = "${pinnedIds.size} pinned",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = DayTodayColors.BlueprintHighlight
                )
            }
            Text(
                text = "Pin everyday habits for one-tap logging on the journey screen (tapping multiple times adds to today's count). Pinned items are hidden from auto-populated suggestions.",
                fontSize = 11.sp,
                color = DayTodayColors.MutedSlate
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search habits to pin or unpin...", fontSize = 12.sp) },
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
                items(sorted, key = { it.id }) { behavior ->
                    val cat = BehaviorCategory.fromCode(behavior.category)
                    val accent = categoryAccentColor(cat)
                    val isPinned = behavior.id in pinnedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isPinned) accent.copy(alpha = 0.16f) else DayTodayColors.StonePanel)
                            .border(
                                width = if (isPinned) 1.5.dp else 1.dp,
                                color = if (isPinned) accent else DayTodayColors.SlateBorder
                            )
                            .clickable { onTogglePin(behavior.id) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = behavior.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DayTodayColors.BoneText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cat.displayName} • ${behavior.usageCount} uses",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = DayTodayColors.MutedSlate
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(if (isPinned) accent else DayTodayColors.CryptSurface)
                                .border(1.dp, if (isPinned) accent else DayTodayColors.SlateBorder)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isPinned) "PINNED ★" else "PIN",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (isPinned) DayTodayColors.ObsidianBg else DayTodayColors.BoneText
                            )
                        }
                    }
                }
            }
            PixelActionButton(
                text = "DONE",
                onClick = onDismiss,
                containerColor = DayTodayColors.GoldTrim.copy(alpha = 0.2f),
                borderColor = DayTodayColors.GoldTrim,
                textColor = DayTodayColors.GoldTrim,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BehaviorLibraryBottomSheet(
    state: DayTodayUiState,
    onDismiss: () -> Unit,
    onLogBehavior: (BehaviorEntity) -> Unit,
    onDeleteBehavior: (String) -> Unit,
    onMergeBehaviors: (sourceId: String, targetId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BehaviorCategory?>(null) }
    var manageMode by remember { mutableStateOf(false) }
    var mergeSourceBehavior by remember { mutableStateOf<BehaviorEntity?>(null) }
    var deleteCandidateBehavior by remember { mutableStateOf<BehaviorEntity?>(null) }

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
                .height(540.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (manageMode) "Manage Behavior Library" else "Behavior Library",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DayTodayColors.GoldTrim
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChipPixel("TAP TO LOG", !manageMode) { manageMode = false }
                    FilterChipPixel("MERGE / DEL", manageMode) { manageMode = true }
                }
            }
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
                            .then(
                                if (!manageMode) Modifier.clickable { onLogBehavior(behavior) }
                                else Modifier
                            )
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
                        if (manageMode) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(DayTodayColors.CryptSurface)
                                        .border(1.dp, DayTodayColors.BlueprintHighlight)
                                        .clickable { mergeSourceBehavior = behavior }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "MERGE",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = DayTodayColors.BlueprintHighlight
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(DayTodayColors.CryptSurface)
                                        .border(1.dp, DayTodayColors.ViceAccent)
                                        .clickable { deleteCandidateBehavior = behavior }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "DEL",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = DayTodayColors.ViceAccent
                                    )
                                }
                            }
                        } else {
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

    mergeSourceBehavior?.let { source ->
        MergeBehaviorTargetDialog(
            source = source,
            candidates = state.allBehaviors.filter { it.id != source.id },
            onDismiss = { mergeSourceBehavior = null },
            onConfirmMerge = { target ->
                onMergeBehaviors(source.id, target.id)
                mergeSourceBehavior = null
            }
        )
    }

    deleteCandidateBehavior?.let { target ->
        DeleteBehaviorConfirmDialog(
            behavior = target,
            onDismiss = { deleteCandidateBehavior = null },
            onConfirmDelete = {
                onDeleteBehavior(target.id)
                deleteCandidateBehavior = null
            }
        )
    }
}

@Composable
fun HabitLibraryManagerDialog(
    behaviors: List<BehaviorEntity>,
    onDismiss: () -> Unit,
    onDeleteBehavior: (String) -> Unit,
    onMergeBehaviors: (sourceId: String, targetId: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var mergeSource by remember { mutableStateOf<BehaviorEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<BehaviorEntity?>(null) }

    val filtered = behaviors.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayTodayColors.CryptSurface,
        title = {
            Text(
                text = "Manage Habit Library (${behaviors.size})",
                fontFamily = FontFamily.Serif,
                color = DayTodayColors.GoldTrim
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Delete accidental habits or merge duplicates into another habit while combining all past logs.",
                    fontSize = 11.sp,
                    color = DayTodayColors.MutedSlate
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search habits...", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DayTodayColors.GoldTrim,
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
                    items(filtered, key = { it.id }) { behavior ->
                        val cat = BehaviorCategory.fromCode(behavior.category)
                        val accent = categoryAccentColor(cat)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DayTodayColors.StonePanel)
                                .border(1.dp, accent.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 7.dp),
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
                                    text = "${cat.shortTag} • ${behavior.usageCount} uses",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = DayTodayColors.MutedSlate
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(DayTodayColors.CryptSurface)
                                        .border(1.dp, DayTodayColors.BlueprintHighlight)
                                        .clickable { mergeSource = behavior }
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "MERGE",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = DayTodayColors.BlueprintHighlight
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(DayTodayColors.CryptSurface)
                                        .border(1.dp, DayTodayColors.ViceAccent)
                                        .clickable { deleteCandidate = behavior }
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "DEL",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = DayTodayColors.ViceAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("DONE", color = DayTodayColors.GoldTrim, fontFamily = FontFamily.Monospace)
            }
        }
    )

    mergeSource?.let { source ->
        MergeBehaviorTargetDialog(
            source = source,
            candidates = behaviors.filter { it.id != source.id },
            onDismiss = { mergeSource = null },
            onConfirmMerge = { target ->
                onMergeBehaviors(source.id, target.id)
                mergeSource = null
            }
        )
    }

    deleteCandidate?.let { target ->
        DeleteBehaviorConfirmDialog(
            behavior = target,
            onDismiss = { deleteCandidate = null },
            onConfirmDelete = {
                onDeleteBehavior(target.id)
                deleteCandidate = null
            }
        )
    }
}

@Composable
private fun MergeBehaviorTargetDialog(
    source: BehaviorEntity,
    candidates: List<BehaviorEntity>,
    onDismiss: () -> Unit,
    onConfirmMerge: (BehaviorEntity) -> Unit
) {
    var filterQuery by remember { mutableStateOf("") }
    var chosenTarget by remember { mutableStateOf<BehaviorEntity?>(null) }

    val sortedCandidates = remember(candidates, source.id, filterQuery) {
        candidates
            .filter { filterQuery.isBlank() || it.title.contains(filterQuery, ignoreCase = true) }
            .sortedWith(
                compareByDescending<BehaviorEntity> { it.category == source.category }
                    .thenByDescending { it.usageCount }
                    .thenBy { it.title }
            )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayTodayColors.CryptSurface,
        title = {
            Text(
                text = "Merge \"${source.title}\"",
                fontFamily = FontFamily.Serif,
                color = DayTodayColors.BlueprintHighlight
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select the target habit to keep. All ${source.usageCount} logged uses and history from \"${source.title}\" will combine into the selected habit.",
                    fontSize = 11.sp,
                    color = DayTodayColors.BoneText
                )
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Filter target habits...", fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DayTodayColors.GoldTrim,
                        unfocusedBorderColor = DayTodayColors.SlateBorder,
                        focusedTextColor = DayTodayColors.BoneText,
                        unfocusedTextColor = DayTodayColors.BoneText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(sortedCandidates, key = { it.id }) { candidate ->
                        val selected = chosenTarget?.id == candidate.id
                        val accent = categoryAccentColor(BehaviorCategory.fromCode(candidate.category))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selected) DayTodayColors.GoldTrim.copy(alpha = 0.2f) else DayTodayColors.StonePanel)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.SlateBorder
                                )
                                .clickable { chosenTarget = candidate }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = candidate.title,
                                fontSize = 12.sp,
                                color = DayTodayColors.BoneText,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${candidate.usageCount} uses",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = accent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = chosenTarget != null,
                onClick = { chosenTarget?.let(onConfirmMerge) }
            ) {
                Text("MERGE DATA", color = DayTodayColors.GoldTrim, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = DayTodayColors.MutedSlate, fontFamily = FontFamily.Monospace)
            }
        }
    )
}

@Composable
private fun DeleteBehaviorConfirmDialog(
    behavior: BehaviorEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayTodayColors.CryptSurface,
        title = {
            Text(
                text = "Delete \"${behavior.title}\"?",
                fontFamily = FontFamily.Serif,
                color = DayTodayColors.ViceAccent
            )
        },
        text = {
            Text(
                text = "This permanently removes \"${behavior.title}\" and all ${behavior.usageCount} logged events associated with it. If you want to keep the history under another name, use MERGE instead.",
                fontSize = 12.sp,
                color = DayTodayColors.BoneText,
                lineHeight = 17.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmDelete) {
                Text("DELETE", color = DayTodayColors.ViceAccent, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = DayTodayColors.MutedSlate, fontFamily = FontFamily.Monospace)
            }
        }
    )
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
