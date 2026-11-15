package com.daytoday.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.BiomeType
import com.daytoday.app.domain.EnergyModality
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.SceneMode
import com.daytoday.app.ui.renderer.SceneRenderState
import com.daytoday.app.ui.renderer.SceneRenderer
import com.daytoday.app.ui.theme.DayTodayColors
import kotlin.math.roundToInt

fun categoryAccentColor(category: BehaviorCategory): Color = when (category) {
    BehaviorCategory.SELF_CARE -> DayTodayColors.SelfCareAccent
    BehaviorCategory.EXECUTION -> DayTodayColors.ExecutionAccent
    BehaviorCategory.PLAY -> DayTodayColors.PlayAccent
    BehaviorCategory.VICE -> DayTodayColors.ViceAccent
}

fun modalityAccentColor(modality: EnergyModality): Color = when (modality) {
    EnergyModality.ICE -> DayTodayColors.IceAccent
    EnergyModality.FIRE -> DayTodayColors.FireAccent
    EnergyModality.CENTERED -> DayTodayColors.CenteredAccent
}

fun biomeAccentColor(biome: BiomeType): Color = when (biome) {
    BiomeType.CASTLE -> DayTodayColors.GoldTrim
    BiomeType.TUNDRA -> DayTodayColors.IceAccent
    BiomeType.DESERT -> DayTodayColors.FireAccent
    BiomeType.FOREST -> DayTodayColors.CenteredAccent
}

@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = DayTodayColors.StonePanel,
    borderColor: Color = DayTodayColors.GoldDim,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .background(backgroundColor, RectangleShape)
            .border(2.dp, borderColor, RectangleShape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PixelActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DayTodayColors.StonePanelAlt,
    borderColor: Color = DayTodayColors.GoldTrim,
    textColor: Color = DayTodayColors.BoneText,
    enabled: Boolean = true
) {
    val stateAlpha = if (enabled) 1f else 0.45f
    val effectiveBgColor = containerColor.copy(alpha = (containerColor.alpha * stateAlpha).coerceIn(0f, 1f))
    Box(
        modifier = modifier
            .background(effectiveBgColor, RoundedCornerShape(2.dp))
            .border(2.dp, borderColor.copy(alpha = stateAlpha), RoundedCornerShape(2.dp))
            .clip(RoundedCornerShape(2.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor.copy(alpha = stateAlpha),
                fontSize = 12.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SceneViewport(
    renderer: SceneRenderer,
    renderState: SceneRenderState,
    hudTitle: String,
    hudSubtitle: String,
    totalDistance: Double,
    showMomentumBar: Boolean,
    modifier: Modifier = Modifier,
    height: Dp? = null
) {
    val boxModifier = if (height != null) {
        modifier
            .fillMaxWidth()
            .height(height)
    } else {
        modifier.fillMaxWidth()
    }

    BoxWithConstraints(
        modifier = boxModifier
            .background(DayTodayColors.ObsidianBg)
            .border(2.dp, DayTodayColors.GoldDim)
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            renderer.render(this, renderState)
        }

        // Floating impulse particle callouts (+Momentum / Recovery / Drag)
        renderState.particles.forEach { particle ->
            val xPx = (widthPx * particle.xFraction).roundToInt().coerceIn(20, (widthPx - 120).roundToInt().coerceAtLeast(24))
            val yPx = (heightPx * (0.72f - particle.progress * 0.56f)).roundToInt()
            val badgeBg = when {
                particle.isRecoveryBoost -> DayTodayColors.WarmAmber
                particle.isPositive -> DayTodayColors.SelfCareAccent
                else -> DayTodayColors.ViceAccent
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .background(DayTodayColors.ObsidianBg.copy(alpha = (1f - particle.progress * 0.65f) * 0.88f))
                    .border(1.dp, badgeBg.copy(alpha = 1f - particle.progress * 0.65f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = particle.label,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = badgeBg.copy(alpha = 1f - particle.progress * 0.45f)
                )
            }
        }

        // Compact Top HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .background(DayTodayColors.ObsidianBg.copy(alpha = 0.62f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hudTitle,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.GoldTrim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = hudSubtitle,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DayTodayColors.BoneText.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (renderState.mode == SceneMode.BIOME_EXPEDITION) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format("%.2f mi", totalDistance),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = DayTodayColors.BlueprintHighlight
                    )
                }
            }

            if (showMomentumBar) {
                Spacer(modifier = Modifier.height(4.dp))
                val fraction = ((renderState.velocity - MomentumPhysicsEngine.V_MIN) /
                    (MomentumPhysicsEngine.V_MAX - MomentumPhysicsEngine.V_MIN))
                    .toFloat()
                    .coerceIn(0.06f, 1f)
                val barColor = when {
                    renderState.velocity <= MomentumPhysicsEngine.V_MIN * MomentumPhysicsEngine.RECOVERY_THRESHOLD_RATIO ->
                        DayTodayColors.WarmAmber
                    else -> biomeAccentColor(renderState.biome)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MOMENTUM",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = DayTodayColors.MutedSlate
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .background(DayTodayColors.CryptSurface)
                            .border(1.dp, DayTodayColors.SlateBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(7.dp)
                                .background(barColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format("%.1fx", renderState.velocity),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                }
            }
        }
    }
}
