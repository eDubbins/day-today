package com.daytoday.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.BehaviorInsightItem
import com.daytoday.app.domain.PredictiveAnalyticsEngine
import com.daytoday.app.ui.DayTodayUiState
import com.daytoday.app.ui.components.PixelActionButton
import com.daytoday.app.ui.components.PixelPanel
import com.daytoday.app.ui.components.categoryAccentColor
import com.daytoday.app.ui.theme.DayTodayColors
import kotlinx.coroutines.launch

@Composable
fun HabitInsightsScreen(
    state: DayTodayUiState,
    onOpenPortability: () -> Unit,
    onClosePortability: () -> Unit,
    onExportJson: suspend () -> String,
    onExportRunsCsv: suspend () -> String,
    onExportLogsCsv: suspend () -> String,
    onImportJson: (String) -> Unit,
    onSeedDemoHistory: () -> Unit,
    onDeleteBehavior: (String) -> Unit = {},
    onMergeBehaviors: (sourceId: String, targetId: String) -> Unit = { _, _ -> }
) {
    var showManageLibraryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DayTodayColors.ObsidianBg)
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
                    text = "PREDICTIVE HABIT INSIGHTS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DayTodayColors.GoldTrim
                )
                Text(
                    text = "Multi-day lagged correlations (T+1, T+2, T+3) • 5-day minimum threshold",
                    fontSize = 11.sp,
                    color = DayTodayColors.MutedSlate
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            PixelActionButton(
                text = "Manage",
                onClick = { showManageLibraryDialog = true },
                borderColor = DayTodayColors.GoldTrim,
                textColor = DayTodayColors.GoldTrim
            )
            Spacer(modifier = Modifier.width(6.dp))
            PixelActionButton(
                text = "Backup",
                onClick = onOpenPortability,
                borderColor = DayTodayColors.BlueprintHighlight,
                textColor = DayTodayColors.BlueprintHighlight
            )
        }

        // Summary Card & Demo Data Seeder for Testing
        PixelPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RECORDED RUNS: ${state.allRunsCount} DAYS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.BoneText
                    )
                    Text(
                        text = if (state.allRunsCount < PredictiveAnalyticsEngine.MIN_DAYS_FOR_SCORE) {
                            "Showing baseline/provisional values (${state.allRunsCount}/${PredictiveAnalyticsEngine.MIN_DAYS_FOR_SCORE}d needed for full confidence)."
                        } else {
                            "Predictive engine active across T+1 (50%), T+2 (35%), T+3 (15%). Sparse behaviors remain marked Provisional."
                        },
                        fontSize = 11.sp,
                        color = DayTodayColors.MutedSlate
                    )
                }
                if (state.allRunsCount < 5) {
                    Spacer(modifier = Modifier.width(8.dp))
                    PixelActionButton(
                        text = "Seed 10d Demo",
                        onClick = onSeedDemoHistory,
                        borderColor = DayTodayColors.WarmAmber,
                        textColor = DayTodayColors.WarmAmber
                    )
                }
            }
        }

        // Ranked Behavior Insights List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.insightItems, key = { it.behavior.id }) { item ->
                InsightRowCard(item)
            }
        }
    }

    if (state.showPortabilityDialog) {
        DataPortabilityDialog(
            onDismiss = onClosePortability,
            onExportJson = onExportJson,
            onExportRunsCsv = onExportRunsCsv,
            onExportLogsCsv = onExportLogsCsv,
            onImportJson = onImportJson,
            onSeedDemoHistory = onSeedDemoHistory
        )
    }

    if (showManageLibraryDialog) {
        HabitLibraryManagerDialog(
            behaviors = state.allBehaviors,
            onDismiss = { showManageLibraryDialog = false },
            onDeleteBehavior = onDeleteBehavior,
            onMergeBehaviors = onMergeBehaviors
        )
    }
}

@Composable
private fun InsightRowCard(item: BehaviorInsightItem) {
    val category = BehaviorCategory.fromCode(item.behavior.category)
    val accent = categoryAccentColor(category)
    val metric = item.metric
    val isVice = category == BehaviorCategory.VICE || item.behavior.baseWeight < 0
    val momentumText = if (isVice) "${item.behavior.baseWeight}" else "+${item.behavior.baseWeight}"
    val valueColor = when {
        item.displayScore >= 0.10 -> DayTodayColors.SelfCareAccent
        item.displayScore <= -0.10 -> DayTodayColors.ViceAccent
        item.isProvisional -> DayTodayColors.WarmAmber
        else -> DayTodayColors.GoldTrim
    }

    PixelPanel(
        borderColor = accent.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.behavior.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DayTodayColors.BoneText
                )
                Text(
                    text = "${category.displayName}  •  Run: $momentumText  •  Uses: ${item.behavior.usageCount}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .background(valueColor.copy(alpha = 0.16f))
                        .border(1.dp, valueColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = String.format("%+.2f", item.displayScore),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = valueColor
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.scoreSourceLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isProvisional) DayTodayColors.WarmAmber else DayTodayColors.GoldTrim
                )
            }
        }

        if (metric != null && item.daysObserved >= 2) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LagBadge("T+1", metric.lag1Correlation)
                LagBadge("T+2", metric.lag2Correlation)
                LagBadge("T+3", metric.lag3Correlation)
                Text(
                    text = "48h Centered: ${item.positiveFollowRatePercent}%",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = if (item.isProvisional) DayTodayColors.WarmAmber else DayTodayColors.GoldTrim
                )
            }
        } else if (item.isProvisional) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "PROVISIONAL ESTIMATE • Baseline weight scaled until ${item.minimumDaysRequired}d & active uses accrue",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = DayTodayColors.WarmAmber
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.patternCallout,
            fontSize = 12.sp,
            color = DayTodayColors.MutedSlate
        )
    }
}

@Composable
private fun LagBadge(label: String, corr: Double) {
    Text(
        text = String.format("%s:%+.2f", label, corr),
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        color = DayTodayColors.BoneText
    )
}

@Composable
private fun DataPortabilityDialog(
    onDismiss: () -> Unit,
    onExportJson: suspend () -> String,
    onExportRunsCsv: suspend () -> String,
    onExportLogsCsv: suspend () -> String,
    onImportJson: (String) -> Unit,
    onSeedDemoHistory: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var previewPayload by remember { mutableStateOf("") }
    var importInput by remember { mutableStateOf("") }
    var previewTitle by remember { mutableStateOf("Select an export format below") }

    fun shareText(subject: String, payload: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, payload)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayTodayColors.CryptSurface,
        title = {
            Text(
                text = "Offline Data Portability & Backup",
                fontFamily = FontFamily.Serif,
                color = DayTodayColors.GoldTrim
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "100% local-first Room SQLite storage. Export full schema-versioned JSON or flat CSV for spreadsheets/Obsidian.",
                    fontSize = 12.sp,
                    color = DayTodayColors.BoneText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PixelActionButton(
                        text = "JSON Backup",
                        onClick = {
                            scope.launch {
                                previewTitle = "Full JSON Backup"
                                previewPayload = onExportJson()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PixelActionButton(
                        text = "Runs CSV",
                        onClick = {
                            scope.launch {
                                previewTitle = "daily_runs.csv"
                                previewPayload = onExportRunsCsv()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PixelActionButton(
                        text = "Logs CSV",
                        onClick = {
                            scope.launch {
                                previewTitle = "behavior_logs.csv"
                                previewPayload = onExportLogsCsv()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (previewPayload.isNotEmpty()) {
                    Text(
                        text = previewTitle,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.BlueprintHighlight
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(DayTodayColors.ObsidianBg)
                            .border(1.dp, DayTodayColors.SlateBorder)
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = previewPayload.take(1800),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = DayTodayColors.BoneText
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PixelActionButton(
                            text = "Copy",
                            onClick = { clipboard.setText(AnnotatedString(previewPayload)) },
                            modifier = Modifier.weight(1f)
                        )
                        PixelActionButton(
                            text = "Share",
                            onClick = { shareText(previewTitle, previewPayload) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = importInput,
                    onValueChange = { importInput = it },
                    label = { Text("Restore from JSON Backup (paste here)", fontSize = 11.sp) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DayTodayColors.GoldTrim,
                        unfocusedBorderColor = DayTodayColors.SlateBorder,
                        focusedTextColor = DayTodayColors.BoneText,
                        unfocusedTextColor = DayTodayColors.BoneText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelActionButton(
                        text = "Restore JSON",
                        enabled = importInput.isNotBlank(),
                        onClick = { onImportJson(importInput) },
                        borderColor = DayTodayColors.SelfCareAccent,
                        textColor = DayTodayColors.SelfCareAccent,
                        modifier = Modifier.weight(1f)
                    )
                    PixelActionButton(
                        text = "Seed 10d Demo",
                        onClick = {
                            onSeedDemoHistory()
                            onDismiss()
                        },
                        borderColor = DayTodayColors.WarmAmber,
                        textColor = DayTodayColors.WarmAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = DayTodayColors.GoldTrim, fontFamily = FontFamily.Monospace)
            }
        }
    )
}
