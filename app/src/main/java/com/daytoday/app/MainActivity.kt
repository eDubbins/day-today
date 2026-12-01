package com.daytoday.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.domain.RunPhase
import com.daytoday.app.ui.AppTab
import com.daytoday.app.ui.DayTodayViewModel
import com.daytoday.app.ui.screens.AwakeningMontageScreen
import com.daytoday.app.ui.screens.CastleBlueprintScreen
import com.daytoday.app.ui.screens.DawnBedroomScreen
import com.daytoday.app.ui.screens.DayExpeditionScreen
import com.daytoday.app.ui.screens.HabitInsightsScreen
import com.daytoday.app.ui.screens.RegionalMapScreen
import com.daytoday.app.ui.screens.YesterdayReviewScreen
import com.daytoday.app.ui.theme.DayTodayColors
import com.daytoday.app.ui.theme.DayTodayTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: DayTodayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DayTodayTheme {
                DayTodayAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DayTodayAppRoot(viewModel: DayTodayViewModel) {
    val state by viewModel.uiState.collectAsState()

    // Auto-dismiss transient status banner after 3.2s
    LaunchedEffect(state.statusBannerMessage) {
        if (state.statusBannerMessage != null) {
            delay(3200L)
            viewModel.dismissBanner()
        }
    }

    Scaffold(
        containerColor = DayTodayColors.ObsidianBg,
        bottomBar = {
            GothicBottomBar(
                activeTab = state.activeTab,
                onSelectTab = viewModel::selectTab
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DayTodayColors.ObsidianBg)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = DayTodayColors.GoldTrim,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                when (state.activeTab) {
                    AppTab.EXPEDITION -> {
                        when (state.runPhase) {
                            RunPhase.YESTERDAY_REVIEW -> YesterdayReviewScreen(
                                state = state,
                                renderer = viewModel.sceneRenderer,
                                onLogYesterdayBehavior = viewModel::logCatchUpBehaviorForYesterday,
                                onRemoveYesterdayLog = viewModel::removeYesterdayLogById,
                                onContinueToDawnCheckIn = viewModel::proceedFromYesterdayReviewToDawnCheckIn,
                                onAdvanceToNextDayForTest = viewModel::advanceToNextDayForTesting
                            )
                            RunPhase.DAWN_CHECKIN -> DawnBedroomScreen(
                                state = state,
                                renderer = viewModel.sceneRenderer,
                                onRestednessChanged = viewModel::updateDraftRestedness,
                                onModalityChanged = viewModel::updateDraftModality,
                                onStrengthChanged = viewModel::updateDraftStrength,
                                onSleepNotesChanged = viewModel::updateDraftSleepNotes,
                                onOpenCatchUp = viewModel::returnToYesterdayReview,
                                onCloseCatchUp = { viewModel.setMorningCatchUpOpen(false) },
                                onLogYesterdayBehavior = viewModel::logCatchUpBehaviorForYesterday,
                                onSubmitDawnCheckIn = viewModel::submitDawnCheckIn,
                                onAdvanceToNextDayForTest = viewModel::advanceToNextDayForTesting
                            )
                            RunPhase.CASTLE_BLUEPRINT -> CastleBlueprintScreen(
                                state = state,
                                onSelectRoomAndAwaken = viewModel::selectCastleRoomAndAwaken
                            )
                            RunPhase.AWAKENING_MONTAGE -> AwakeningMontageScreen(
                                state = state,
                                renderer = viewModel.sceneRenderer,
                                onSkipMontage = viewModel::skipAwakeningMontage
                            )
                            RunPhase.DAY_EXPEDITION,
                            RunPhase.CASTLE_STUDY,
                            RunPhase.BEDTIME_MONTAGE,
                            RunPhase.SLEEPING_QUARTERS -> DayExpeditionScreen(
                                state = state,
                                renderer = viewModel.sceneRenderer,
                                onLogBehavior = viewModel::logBehavior,
                                onToggleQuickBarBehavior = viewModel::toggleQuickBarBehavior,
                                onOpenQuickBarEditor = { viewModel.setQuickBarEditorOpen(true) },
                                onCloseQuickBarEditor = { viewModel.setQuickBarEditorOpen(false) },
                                onTogglePinToQuickBar = viewModel::togglePinToQuickBar,
                                onSubtractBehavior = viewModel::removeOneTodayLogForBehavior,
                                onUndoLastLog = viewModel::undoLastTodayLog,
                                onDeleteBehavior = viewModel::deleteBehaviorFromLibrary,
                                onMergeBehaviors = viewModel::mergeBehaviorsInLibrary,
                                onOpenLibrary = { viewModel.setBehaviorLibraryOpen(true) },
                                onCloseLibrary = { viewModel.setBehaviorLibraryOpen(false) },
                                onOpenCreateDialog = { viewModel.setCreateBehaviorOpen(true) },
                                onCloseCreateDialog = { viewModel.setCreateBehaviorOpen(false) },
                                onCreateBehavior = viewModel::createAndMaybeLogBehavior,
                                onReturnToCastleStudy = viewModel::returnToCastleStudy,
                                onResumeTrailFromStudy = viewModel::resumeTrailFromStudy,
                                onOpenStudyJournal = { viewModel.setStudyJournalOpen(true) },
                                onCloseStudyJournal = { viewModel.setStudyJournalOpen(false) },
                                onBulkLogInStudy = viewModel::bulkLogBehaviorsInStudy,
                                onStartBedtime = viewModel::startBedtimeTransition,
                                onSkipBedtimeMontage = viewModel::skipBedtimeMontage,
                                onGetBackUpToStudy = viewModel::getBackUpToStudy,
                                onOpenInsightsTab = { viewModel.selectTab(AppTab.INSIGHTS) },
                                onAdvanceToNextDayForTest = viewModel::advanceToNextDayForTesting
                            )
                        }
                    }

                    AppTab.WORLD_MAP -> RegionalMapScreen(state = state)

                    AppTab.INSIGHTS -> HabitInsightsScreen(
                        state = state,
                        onOpenPortability = { viewModel.setPortabilityDialogOpen(true) },
                        onClosePortability = { viewModel.setPortabilityDialogOpen(false) },
                        onExportJson = viewModel::generateJsonExport,
                        onExportRunsCsv = viewModel::generateRunsCsv,
                        onExportLogsCsv = viewModel::generateLogsCsv,
                        onImportJson = viewModel::importJsonBackup,
                        onSeedDemoHistory = viewModel::seedTenDayDemoHistory,
                        onDeleteBehavior = viewModel::deleteBehaviorFromLibrary,
                        onMergeBehaviors = viewModel::mergeBehaviorsInLibrary
                    )
                }
            }

            // Floating Status Toast Banner
            state.statusBannerMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .background(DayTodayColors.StonePanelAlt)
                        .border(2.dp, DayTodayColors.GoldTrim)
                        .clickable { viewModel.dismissBanner() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = msg,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = DayTodayColors.GoldTrim
                    )
                }
            }
        }
    }
}

@Composable
private fun GothicBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DayTodayColors.CryptSurface)
            .border(1.dp, DayTodayColors.GoldDim)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) DayTodayColors.GoldTrim.copy(alpha = 0.2f)
                            else DayTodayColors.ObsidianBg
                        )
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.SlateBorder
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (selected) DayTodayColors.GoldTrim else DayTodayColors.MutedSlate
                    )
                }
            }
        }
    }
}
