package com.daytoday.app.ui.renderer

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.daytoday.app.domain.BiomeType
import com.daytoday.app.domain.FloatingParticle
import com.daytoday.app.domain.SceneMode
import com.daytoday.app.domain.WeatherDragState
import com.daytoday.app.domain.WindowTimeOfDay

data class SceneRenderState(
    val mode: SceneMode = SceneMode.COZY_BEDROOM,
    val biome: BiomeType = BiomeType.FOREST,
    val energyStrength: Int = 3,
    val velocity: Double = 1.0,
    val scrollOffset: Float = 0f,
    val animClockSeconds: Float = 0f,
    val startingTier: Int = 3,
    val montageProgress: Float = 0f,
    val bedtimeProgress: Float = 0f,
    val windowTimeOfDay: WindowTimeOfDay = WindowTimeOfDay.DAY,
    val weatherDrag: WeatherDragState = WeatherDragState.CLEAR,
    val particles: List<FloatingParticle> = emptyList()
)

interface SceneRenderer {
    fun render(drawScope: DrawScope, state: SceneRenderState)
}
