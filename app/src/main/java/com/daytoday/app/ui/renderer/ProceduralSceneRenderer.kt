package com.daytoday.app.ui.renderer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.daytoday.app.domain.AwakeningStageVisual
import com.daytoday.app.domain.BiomeType
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.SceneMode
import com.daytoday.app.domain.WeatherDragState
import com.daytoday.app.domain.WindowTimeOfDay
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/**
 * Stage 1 ProceduralSceneRenderer:
 * Renders onto a virtual 320x180 logical pixel grid snapped cleanly to the host Canvas.
 */
class ProceduralSceneRenderer : SceneRenderer {

    companion object {
        const val VIRTUAL_WIDTH = 320f
        const val VIRTUAL_HEIGHT = 180f
    }

    override fun render(drawScope: DrawScope, state: SceneRenderState) {
        with(drawScope) {
            when (state.mode) {
                SceneMode.COZY_BEDROOM -> drawCozyBedroom(state)
                SceneMode.AWAKENING_MONTAGE -> drawAwakeningMontage(state)
                SceneMode.BIOME_EXPEDITION -> drawBiomeExpedition(state)
                SceneMode.CASTLE_STUDY_LOUNGE -> drawCastleStudyLounge(state)
                SceneMode.BEDTIME_TRANSITION -> drawBedtimeTransition(state)
                SceneMode.SLEEPING_BEDROOM -> drawSleepingBedroom(state)
            }
        }
    }

    private fun DrawScope.px(x: Float, y: Float, w: Float, h: Float, color: Color) {
        val sx = size.width / VIRTUAL_WIDTH
        val sy = size.height / VIRTUAL_HEIGHT
        val left = floor(x) * sx
        val top = floor(y) * sy
        val right = floor(x + w) * sx
        val bottom = floor(y + h) * sy
        drawRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size((right - left).coerceAtLeast(1f), (bottom - top).coerceAtLeast(1f))
        )
    }

    private fun DrawScope.drawStoneRoomShell(dimmed: Boolean = false) {
        val brickBg = if (dimmed) Color(0xFF0E0C14) else Color(0xFF14111A)
        val brickFace = if (dimmed) Color(0xFF15121D) else Color(0xFF1B1724)
        px(0f, 0f, 320f, 180f, brickBg)
        for (row in 0..9) {
            val y = row * 14f
            val offset = if (row % 2 == 0) 0f else 12f
            for (col in 0..13) {
                px(col * 24f + offset, y, 22f, 12f, brickFace)
            }
        }
        // Wainscoting & timber floorboards
        px(0f, 124f, 320f, 12f, if (dimmed) Color(0xFF211613) else Color(0xFF2D1E19))
        px(0f, 136f, 320f, 44f, if (dimmed) Color(0xFF2B1A13) else Color(0xFF3B241A))
        for (i in 0..10) {
            px(0f, 136f + i * 4f, 320f, 1f, Color(0xFF1D100C))
        }
    }

    private fun DrawScope.drawGothicWindow(
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        timeOfDay: WindowTimeOfDay,
        clock: Float
    ) {
        px(x - 4f, y - 4f, w + 8f, h + 8f, Color(0xFF2B2E42)) // stone frame
        when (timeOfDay) {
            WindowTimeOfDay.DAWN -> {
                px(x, y, w, h * 0.45f, Color(0xFF384775))
                px(x, y + h * 0.45f, w, h * 0.3f, Color(0xFF9E5A6A))
                px(x, y + h * 0.75f, w, h * 0.25f, Color(0xFFEBA860))
                px(x + w * 0.6f, y + h * 0.62f, 8f, 8f, Color(0xFFFFE599))
            }
            WindowTimeOfDay.DAY -> {
                px(x, y, w, h * 0.6f, Color(0xFF3A7BD5))
                px(x, y + h * 0.6f, w, h * 0.4f, Color(0xFF7EC8E3))
                // Drifting pixel cloud
                val cloudX = x + ((clock * 4f) % (w - 14f))
                px(cloudX, y + 12f, 14f, 5f, Color(0xFFEBF7FF))
                px(cloudX + 3f, y + 9f, 8f, 4f, Color(0xFFFFFFFF))
                // Distant emerald ridge outside castle
                px(x, y + h - 10f, w, 10f, Color(0xFF2F5E4E))
            }
            WindowTimeOfDay.DUSK -> {
                px(x, y, w, h * 0.38f, Color(0xFF2D254D))
                px(x, y + h * 0.38f, w, h * 0.34f, Color(0xFFB34D59))
                px(x, y + h * 0.72f, w, h * 0.28f, Color(0xFFE88E4A))
                px(x + w * 0.28f, y + h * 0.56f, 8f, 8f, Color(0xFFFFBF66))
            }
            WindowTimeOfDay.NIGHT -> {
                px(x, y, w, h, Color(0xFF0D1429))
                px(x + w - 14f, y + 8f, 6f, 6f, Color(0xFFE7DFB6))
                px(x + w - 12f, y + 8f, 5f, 5f, Color(0xFF0D1429))
                px(x + 6f, y + 10f, 2f, 2f, Color(0xFFC8D6FF))
                px(x + 14f, y + 24f, 2f, 2f, Color(0xFFC8D6FF))
                px(x + w - 10f, y + 32f, 2f, 2f, Color(0xFF9BB2F0))
            }
        }
        // Gothic stone mullions
        px(x + w * 0.47f, y, 2f, h, Color(0xFF222536))
        px(x, y + h * 0.48f, w, 2f, Color(0xFF222536))
    }

    private fun DrawScope.drawHearthFireplace(
        flicker: Float,
        emberOnly: Boolean = false,
        candleLit: Boolean = true
    ) {
        val glowAlpha = if (emberOnly) 0.08f + 0.02f * flicker else 0.14f + 0.04f * flicker
        px(210f, 76f, 110f, 104f, Color(0xFFFF9233).copy(alpha = glowAlpha))
        px(244f, 48f, 58f, 88f, Color(0xFF2C2936)) // stone chimney
        px(240f, 84f, 66f, 6f, Color(0xFF443949)) // mantlepiece
        px(252f, 92f, 42f, 44f, Color(0xFF100B0C)) // firebox
        // Logs
        px(258f, 128f, 30f, 5f, Color(0xFF3F2214))
        px(262f, 124f, 22f, 5f, Color(0xFF552E1B))
        if (emberOnly) {
            px(264f, 125f, 18f, 4f, Color(0xFFC43A1C))
            px(268f, 123f, 10f, 3f, Color(0xFFEB7D23))
        } else {
            val flameH = 14f + flicker * 4f
            px(262f, 126f - flameH, 22f, flameH, Color(0xFFD94A1E))
            px(266f, 126f - flameH * 0.8f, 14f, flameH * 0.8f, Color(0xFFF39C27))
            px(270f, 126f - flameH * 0.45f, 6f, flameH * 0.45f, Color(0xFFFFE57F))
        }
        // Candle on mantle
        px(250f, 76f, 3f, 8f, Color(0xFFEBDDC0))
        if (candleLit) {
            px(250f, 72f + (if (flicker > 0) 0f else 1f), 3f, 4f, Color(0xFFFFCE54))
        }
    }

    private fun DrawScope.drawCozyBedroom(state: SceneRenderState) {
        val t = state.animClockSeconds
        val flicker = ((sin(t * 7f) + sin(t * 13f)) * 0.5f)

        drawStoneRoomShell(dimmed = false)

        // Woven crimson & gold rug
        px(78f, 146f, 164f, 24f, Color(0xFF5D1D29))
        px(84f, 149f, 152f, 18f, Color(0xFF7B2836))
        px(88f, 152f, 144f, 12f, Color(0xFF9C7A3C))
        px(92f, 154f, 136f, 8f, Color(0xFF6A222E))

        drawGothicWindow(x = 32f, y = 24f, w = 36f, h = 68f, timeOfDay = state.windowTimeOfDay, clock = t)

        // Bookshelf & warm curios in center-left
        px(92f, 46f, 52f, 88f, Color(0xFF3E261A))
        px(95f, 49f, 46f, 82f, Color(0xFF241610))
        val bookColors = listOf(Color(0xFF8E2D38), Color(0xFF2B6073), Color(0xFF8C6A2E), Color(0xFF3A6A49))
        for (shelf in 0..2) {
            val sy = 68f + shelf * 24f
            px(95f, sy, 46f, 3f, Color(0xFF4A2E20))
            for (b in 0..7) {
                val bh = 12f + ((b + shelf) % 4) * 2f
                px(98f + b * 5f, sy - bh, 4f, bh, bookColors[(b + shelf) % bookColors.size])
            }
        }

        // Cozy four-poster bed in center-right
        px(154f, 82f, 6f, 62f, Color(0xFF4E2F1E)) // left post
        px(220f, 82f, 6f, 62f, Color(0xFF4E2F1E)) // right post
        px(158f, 108f, 64f, 18f, Color(0xFF6A2331)) // blanket
        px(160f, 104f, 18f, 8f, Color(0xFFE8DCC4)) // pillow
        px(156f, 124f, 68f, 10f, Color(0xFF3D2216)) // bed frame

        drawHearthFireplace(flicker = flicker, emberOnly = false, candleLit = true)

        // Bedside nightstand & candle
        px(148f, 116f, 8f, 22f, Color(0xFF42281A))
        px(150f, 109f, 3f, 7f, Color(0xFFEBDDC0))
        px(150f, 105f, 3f, 4f, Color(0xFFFFCE54))

        // Adventurer resting peacefully near the hearth rug
        drawAdventurerSprite(
            x = 200f,
            y = 122f,
            velocity = 0.0,
            clock = t,
            carryingLantern = false
        )
    }

    /**
     * Outer Study / Den suite: Workbench on left, real-time device-clock window in center-left,
     * big cozy couch in center-right, crackling hearth on right.
     */
    private fun DrawScope.drawCastleStudyLounge(state: SceneRenderState) {
        val t = state.animClockSeconds
        val flicker = ((sin(t * 7f) + sin(t * 13f)) * 0.5f)

        drawStoneRoomShell(dimmed = false)

        // Warm emerald-and-gold woven study rug
        px(76f, 146f, 168f, 26f, Color(0xFF214A3B))
        px(82f, 149f, 156f, 20f, Color(0xFF2C634E))
        px(88f, 152f, 144f, 14f, Color(0xFF9C7A3C))
        px(92f, 154f, 136f, 10f, Color(0xFF275745))

        // Wooden Workbench on left with parchment scroll, flask & tools
        px(16f, 94f, 64f, 8f, Color(0xFF5D3A24)) // thick oak benchtop
        px(20f, 102f, 6f, 38f, Color(0xFF422818)) // left leg
        px(70f, 102f, 6f, 38f, Color(0xFF422818)) // right leg
        px(24f, 118f, 48f, 4f, Color(0xFF3A2214)) // lower shelf
        px(24f, 88f, 18f, 6f, Color(0xFFEAD9B7)) // open journal/scroll
        px(26f, 90f, 12f, 2f, Color(0xFF5C4B3B)) // journal ink lines
        px(48f, 83f, 8f, 11f, Color(0xFF4BC6B9)) // glowing alchemical flask
        px(50f, 79f, 4f, 4f, Color(0xFFB3E5FC))
        px(62f, 85f, 4f, 9f, Color(0xFFEBDDC0)) // workbench candle
        px(62f, 81f, 4f, 4f, Color(0xFFFFCE54))
        // Wall shelf & tools above workbench
        px(18f, 54f, 56f, 4f, Color(0xFF4B2E1E))
        px(22f, 42f, 5f, 12f, Color(0xFF8E2D38))
        px(28f, 44f, 5f, 10f, Color(0xFF2B6073))
        px(35f, 40f, 6f, 14f, Color(0xFF8C6A2E))

        // Real-time Gothic Window showing current device time-of-day sky
        drawGothicWindow(x = 92f, y = 20f, w = 48f, h = 72f, timeOfDay = state.windowTimeOfDay, clock = t)

        // Big Cozy Tufted Velvet Couch in center-right
        px(154f, 92f, 80f, 22f, Color(0xFF6B1E2E)) // plush backrest
        px(158f, 95f, 72f, 16f, Color(0xFF87293D)) // tufted back cushion
        px(150f, 106f, 10f, 30f, Color(0xFF561623)) // left armrest
        px(228f, 106f, 10f, 30f, Color(0xFF561623)) // right armrest
        px(160f, 114f, 68f, 14f, Color(0xFF9C3348)) // deep seat cushions
        px(158f, 128f, 72f, 8f, Color(0xFF402518))  // carved oak base
        px(214f, 102f, 12f, 10f, Color(0xFFD9B671)) // cozy throw pillow

        // Adventurer relaxing comfortably seated on the cozy couch
        px(182f, 95f, 7f, 6f, Color(0xFFDCD6E8))  // silver hair
        px(184f, 97f, 5f, 5f, Color(0xFFF0C9B5))  // face
        px(180f, 102f, 10f, 12f, Color(0xFF202437)) // coat
        px(178f, 104f, 12f, 10f, Color(0xFF6B1D2F).copy(alpha = 0.85f)) // draped cloak
        px(181f, 114f, 9f, 5f, Color(0xFF151824)) // resting legs

        // Small tea table in front of couch
        px(176f, 134f, 28f, 4f, Color(0xFF4F3120))
        px(180f, 138f, 3f, 8f, Color(0xFF3A2216))
        px(197f, 138f, 3f, 8f, Color(0xFF3A2216))
        px(186f, 129f, 6f, 5f, Color(0xFFD8D0C0)) // warm tea mug

        drawHearthFireplace(flicker = flicker, emberOnly = false, candleLit = true)
    }

    /**
     * Animated transition into bed: adventurer crosses from study doorway to the four-poster bed,
     * dims the bedside candle, and tucks beneath the covers.
     */
    private fun DrawScope.drawBedtimeTransition(state: SceneRenderState) {
        val p = state.bedtimeProgress.coerceIn(0f, 1f)
        val t = state.animClockSeconds
        val flicker = ((sin(t * 5f) + sin(t * 9f)) * 0.5f)
        val dimming = p > 0.65f

        drawStoneRoomShell(dimmed = dimming)
        drawGothicWindow(x = 32f, y = 24f, w = 36f, h = 68f, timeOfDay = state.windowTimeOfDay, clock = t)

        // Woven rug
        px(78f, 146f, 164f, 24f, Color(0xFF4A1721))
        px(88f, 152f, 144f, 12f, Color(0xFF7D6230))

        // Four-poster bed
        px(154f, 82f, 6f, 62f, Color(0xFF4E2F1E))
        px(220f, 82f, 6f, 62f, Color(0xFF4E2F1E))
        px(156f, 124f, 68f, 10f, Color(0xFF3D2216))
        px(160f, 104f, 18f, 8f, Color(0xFFE8DCC4)) // pillow

        drawHearthFireplace(flicker = flicker, emberOnly = dimming, candleLit = !dimming)

        // Nightstand & dimming candle
        px(148f, 116f, 8f, 22f, Color(0xFF42281A))
        px(150f, 109f, 3f, 7f, Color(0xFFEBDDC0))
        if (!dimming) {
            px(150f, 105f, 3f, 4f, Color(0xFFFFCE54))
        }

        if (p < 0.72f) {
            val walkP = (p / 0.72f).coerceIn(0f, 1f)
            val heroX = 78f + walkP * 86f
            px(158f, 108f, 64f, 18f, Color(0xFF6A2331))
            drawAdventurerSprite(x = heroX, y = 114f, velocity = 1.4, clock = t, carryingLantern = false)
        } else {
            // Getting tucked cozily under the blanket
            val tuckP = ((p - 0.72f) / 0.28f).coerceIn(0f, 1f)
            px(166f, 104f, 8f, 7f, Color(0xFFDCD6E8)) // hair on pillow
            px(168f, 106f, 5f, 5f, Color(0xFFF0C9B5)) // peaceful face
            val blanketWidth = 48f + tuckP * 16f
            px(172f, 108f, blanketWidth, 18f, Color(0xFF6A2331))
        }
    }

    /**
     * Peaceful sleeping quarters: glowing hearth embers, real-time window, adventurer tucked into
     * bed with gentle floating pixel Zzz particles.
     */
    private fun DrawScope.drawSleepingBedroom(state: SceneRenderState) {
        val t = state.animClockSeconds
        val flicker = ((sin(t * 4f) + sin(t * 7f)) * 0.5f)

        drawStoneRoomShell(dimmed = true)

        // Rug
        px(78f, 146f, 164f, 24f, Color(0xFF3E141C))
        px(88f, 152f, 144f, 12f, Color(0xFF69532A))

        drawGothicWindow(x = 32f, y = 24f, w = 36f, h = 68f, timeOfDay = state.windowTimeOfDay, clock = t)

        // Bookshelf silhouette
        px(92f, 46f, 52f, 88f, Color(0xFF2B1A12))
        px(95f, 49f, 46f, 82f, Color(0xFF19100C))

        // Four-poster bed with adventurer safely tucked under the blanket
        px(154f, 82f, 6f, 62f, Color(0xFF3D2417))
        px(220f, 82f, 6f, 62f, Color(0xFF3D2417))
        px(160f, 103f, 18f, 9f, Color(0xFFD6CBB3)) // pillow
        px(166f, 102f, 8f, 7f, Color(0xFFC4BED1)) // hair
        px(168f, 104f, 5f, 5f, Color(0xFFE0B8A4)) // resting face
        px(172f, 107f, 50f, 19f, Color(0xFF6A2331)) // cozy blanket
        px(156f, 124f, 68f, 10f, Color(0xFF2E1A11)) // bed frame

        drawHearthFireplace(flicker = flicker, emberOnly = true, candleLit = false)

        // Nightstand & unlit candle
        px(148f, 116f, 8f, 22f, Color(0xFF2E1B12))
        px(150f, 110f, 3f, 6f, Color(0xFFB5AA94))

        // Gentle floating pixel "Z" sleep indicators
        for (i in 0..2) {
            val cycle = ((t * 0.45f + i * 0.33f) % 1f)
            val zx = 172f + i * 6f + sin(cycle * 6f) * 2f
            val zy = 96f - cycle * 24f
            val zColor = Color(0xFFC8D6FF).copy(alpha = (1f - cycle) * 0.75f)
            px(zx, zy, 5f, 1.5f, zColor)
            px(zx + 2f, zy + 1.5f, 2f, 1.5f, zColor)
            px(zx, zy + 3f, 5f, 1.5f, zColor)
        }
    }

    private fun DrawScope.drawAwakeningMontage(state: SceneRenderState) {
        val stage = CastleTierInfo.resolveMontageStage(state.startingTier, state.montageProgress)
        val phaseP = stage.stageProgress.coerceIn(0f, 1f)
        val t = state.animClockSeconds

        when (stage.visual) {
            AwakeningStageVisual.SUITE_DOOR_OPENING -> drawSuiteDoorOpening(state.startingTier, phaseP, t)
            AwakeningStageVisual.DANK_CLIFFS_CLIMB -> drawDankCliffsClimb(phaseP, t)
            AwakeningStageVisual.ENDLESS_STAIRS_ASCENT -> drawEndlessStairsAscent(phaseP, t)
            AwakeningStageVisual.CLOISTER_SUNBEAMS_WALK -> drawCloisterSunbeamsWalk(phaseP, t)
            AwakeningStageVisual.GOLDEN_CLOUDS_DRIFT -> drawGoldenCloudsDrift(phaseP, t)
            AwakeningStageVisual.SUNRISE_STAIRCASE_PAUSE -> drawSunriseStaircasePause(phaseP, t)
            AwakeningStageVisual.COURTYARD_GATEHOUSE -> drawCourtyardGatehouse(phaseP, t)
        }
    }

    private fun DrawScope.drawSuiteDoorOpening(startingTier: Int, phaseP: Float, t: Float) {
        // Warm cozy sanctuary chamber interior framing the suite door
        drawStoneRoomShell(dimmed = false)

        // Cozy bedside sconce candles on left & right stone walls
        for (sx in listOf(58f, 256f)) {
            px(sx - 2f, 68f, 6f, 14f, Color(0xFF473429))
            val flicker = sin(t * 7.5f + sx) * 1.4f
            px(sx - 10f, 44f, 22f, 24f, Color(0xFFFFB74D).copy(alpha = 0.14f))
            px(sx - 1f, 58f - flicker, 4f, 8f, Color(0xFFFF9800))
            px(sx, 60f - flicker * 0.5f, 2f, 4f, Color(0xFFFFE082))
        }

        // Stone gothic doorway arch frame
        val doorX = 122f
        val doorY = 30f
        val doorW = 76f
        val doorH = 106f
        px(doorX - 8f, doorY - 8f, doorW + 16f, doorH + 8f, Color(0xFF2B2E42))
        px(doorX - 4f, doorY - 4f, doorW + 8f, doorH + 4f, Color(0xFF3E435C))

        // Destination room / atmosphere revealed inside the doorway as the door opens
        val floorGlowColor = when {
            startingTier <= 1 -> {
                // Dark subterranean cavern, cliff steps & subterranean water shimmer
                px(doorX, doorY, doorW, doorH, Color(0xFF070B14))
                px(doorX + 4f, doorY + 14f, 20f, 92f, Color(0xFF151E2E))
                px(doorX + 52f, doorY + 26f, 20f, 80f, Color(0xFF1A2538))
                px(doorX, doorY + 90f, doorW, 16f, Color(0xFF133A5C))
                val shimmerOff = (t * 16f) % 16f
                px(doorX + 10f + shimmerOff, doorY + 94f, 14f, 2f, Color(0xFF6CC0E5))
                Color(0xFF5FA8D3)
            }
            startingTier == 2 -> {
                // Torchlit stone cellar arches & oak barrels
                px(doorX, doorY, doorW, doorH, Color(0xFF121624))
                px(doorX, doorY + 86f, doorW, 20f, Color(0xFF282E42))
                px(doorX + 48f, doorY + 62f, 20f, 24f, Color(0xFF4F3424)) // oak barrel
                px(doorX + 48f, doorY + 68f, 20f, 3f, Color(0xFF2B2E42))
                px(doorX + 14f, doorY + 34f, 4f, 12f, Color(0xFFFFB74D)) // torch
                px(doorX + 8f, doorY + 28f, 16f, 18f, Color(0xFFFFB74D).copy(alpha = 0.22f))
                Color(0xFFE09F5A)
            }
            startingTier == 3 -> {
                // Great Hall & Cloisters with sunlit gothic lancet window
                px(doorX, doorY, doorW, doorH, Color(0xFF1B2034))
                px(doorX + 26f, doorY + 14f, 24f, 52f, Color(0xFF8DB4E2))
                px(doorX + 30f, doorY + 18f, 16f, 44f, Color(0xFFC5DCFA))
                px(doorX, doorY + 88f, doorW, 18f, Color(0xFF39364A))
                px(doorX + 18f, doorY + 66f, 40f, 40f, Color(0xFFFFE49E).copy(alpha = 0.18f))
                Color(0xFFFFE49E)
            }
            startingTier == 4 -> {
                // Grand Solar Suites with dawn sky, golden rim & crimson banner
                px(doorX, doorY, doorW, 52f, Color(0xFF2E4478))
                px(doorX, doorY + 42f, doorW, 30f, Color(0xFFE08E5C))
                px(doorX, doorY + 72f, doorW, 34f, Color(0xFF3F3547))
                px(doorX + 54f, doorY + 18f, 14f, 46f, Color(0xFF8C2434)) // crimson tapestry
                px(doorX + 18f, doorY + 52f, 20f, 20f, Color(0xFFFFE599)) // sun glow
                Color(0xFFF6C667)
            }
            else -> {
                // Celestial Spire open dawn horizon & golden cloud bank
                px(doorX, doorY, doorW, 38f, Color(0xFF1E2D5E))
                px(doorX, doorY + 38f, doorW, 36f, Color(0xFFD68659))
                px(doorX, doorY + 74f, doorW, 32f, Color(0xFFF6C667))
                px(doorX + 34f, doorY + 42f, 22f, 22f, Color(0xFFFFF0B0))
                px(doorX + 8f, doorY + 72f, 60f, 12f, Color(0xFFFFF3C4))
                Color(0xFFFFE58F)
            }
        }

        // Smooth ease-in-out opening curve across phaseP 0.14..0.64
        val openP = ((phaseP - 0.14f) / 0.50f).coerceIn(0f, 1f)
        val easedOpen = openP * openP * (3f - 2f * openP)

        // Spill light across the bedroom wooden floor proportional to door opening
        if (easedOpen > 0.05f) {
            val spillW = 28f + easedOpen * 46f
            px(
                x = doorX + (doorW - spillW) * 0.5f,
                y = 136f,
                w = spillW,
                h = 30f,
                color = floorGlowColor.copy(alpha = 0.22f * easedOpen)
            )
        }

        // Heavy oak door panel swinging inward/left from full width -> narrow hinged edge
        val currentDoorW = (doorW * (1f - easedOpen * 0.85f)).coerceAtLeast(10f)
        px(doorX, doorY, currentDoorW, doorH, Color(0xFF523222))
        px(doorX + 2f, doorY + 3f, (currentDoorW - 4f).coerceAtLeast(4f), doorH - 6f, Color(0xFF69412D))
        // Vertical plank seams
        if (currentDoorW > 28f) {
            px(doorX + currentDoorW * 0.34f, doorY + 4f, 2f, doorH - 8f, Color(0xFF3E2418))
            px(doorX + currentDoorW * 0.68f, doorY + 4f, 2f, doorH - 8f, Color(0xFF3E2418))
        }
        // Iron hinge straps & brass latch handle
        px(doorX, doorY + 20f, currentDoorW * 0.72f, 4f, Color(0xFF3A4154))
        px(doorX, doorY + 78f, currentDoorW * 0.72f, 4f, Color(0xFF3A4154))
        px(doorX + (currentDoorW - 9f).coerceAtLeast(3f), doorY + 56f, 5f, 5f, Color(0xFFE0B85A))

        // Adventurer approaches, unlatches, takes in the sight, and crosses the threshold
        val needsLantern = startingTier <= 1
        val (heroX, heroY, heroVel) = when {
            phaseP < 0.20f -> {
                val approachP = phaseP / 0.20f
                Triple(68f + approachP * 38f, 114f, 1.5)
            }
            phaseP <= 0.72f -> {
                // Standing attentively at the threshold as the door opens
                Triple(106f, 114f, 0.0)
            }
            else -> {
                val crossP = (phaseP - 0.72f) / 0.28f
                Triple(106f + crossP * 44f, 114f - crossP * 4f, 1.8)
            }
        }
        drawAdventurerSprite(x = heroX, y = heroY, velocity = heroVel, clock = t, carryingLantern = needsLantern)
    }

    private fun DrawScope.drawDankCliffsClimb(phaseP: Float, t: Float) {
        // Deep subterranean chasm backdrop
        px(0f, 0f, 320f, 180f, Color(0xFF070A12))
        px(24f, 0f, 272f, 180f, Color(0xFF0B101C))

        // Vertical cliff faces on left and right framing the central climbable rock spire
        px(0f, 0f, 82f, 180f, Color(0xFF131926))
        px(238f, 0f, 82f, 180f, Color(0xFF131926))
        px(94f, 0f, 132f, 180f, Color(0xFF182030))

        // Scrolling damp strata & dripping moss patches (scrolls downward as hero climbs up)
        val climbScroll = phaseP * 140f
        for (band in 0..9) {
            val y = ((band * 24f + climbScroll) % 210f) - 24f
            px(0f, y, 82f, 8f, Color(0xFF1C2436))
            px(238f, y + 8f, 82f, 8f, Color(0xFF1C2436))
            // Wet rock ledges alternating across the cliff face
            val ledgeX = if (band % 2 == 0) 98f else 156f
            px(ledgeX, y + 6f, 62f, 10f, Color(0xFF28344B))
            px(ledgeX + 2f, y + 4f, 58f, 3f, Color(0xFF295C52)) // damp lichen / moss
            px(ledgeX + 6f, y + 16f, 3f, 5f, Color(0xFF4CA3C9)) // water bead
        }

        // Dark underground water lapping below
        px(0f, 158f, 320f, 22f, Color(0xFF0C2338))
        val rippleOff = (t * 20f) % 24f
        for (r in 0..13) {
            px(r * 24f + rippleOff - 12f, 161f, 10f, 2f, Color(0xFF3E7CA6))
        }

        // Falling subterranean water droplets
        for (d in 0..10) {
            val dx = 36f + ((d * 29f) % 248f)
            val dy = ((d * 23f + t * 95f) % 158f)
            px(dx, dy, 2f, 6f, Color(0xFF63B8DE).copy(alpha = 0.7f))
        }

        // Adventurer scaling cliff holds upward with brass lantern
        val heroX = 136f + sin(phaseP * 14f) * 20f
        val heroY = 128f - phaseP * 76f
        val haloRadius = 38f + sin(t * 6f) * 3f
        px(
            heroX - haloRadius * 0.9f,
            heroY - haloRadius * 0.65f,
            haloRadius * 2.2f,
            haloRadius * 1.7f,
            Color(0xFFFFC154).copy(alpha = 0.16f)
        )
        drawAdventurerSprite(x = heroX, y = heroY, velocity = 1.4, clock = t, carryingLantern = true)
    }

    private fun DrawScope.drawEndlessStairsAscent(phaseP: Float, t: Float) {
        // Vaulted subterranean stone stairwell
        px(0f, 0f, 320f, 180f, Color(0xFF0B0E18))
        val scroll = phaseP * 240f
        for (row in 0..12) {
            val y = ((row * 16f + scroll) % 192f) - 16f
            px(0f, y, 320f, 14f, Color(0xFF141A29))
        }

        // Towering archway columns
        px(16f, 0f, 20f, 180f, Color(0xFF1E2438))
        px(284f, 0f, 20f, 180f, Color(0xFF1E2438))

        // Wall torch sconces
        for (s in 0..1) {
            val tx = 44f + s * 116f
            val ty = 44f + s * 18f
            px(tx, ty + 6f, 4f, 12f, Color(0xFF4A3628))
            val flicker = sin(t * 9f + s * 2f) * 1.5f
            px(tx - 1f, ty - flicker, 6f, 7f, Color(0xFFFF9B3D))
            px(tx, ty + 1f - flicker * 0.5f, 4f, 4f, Color(0xFFFFE082))
        }

        // Subterranean waterfall cascading down the right chasm
        px(236f, 0f, 28f, 180f, Color(0xFF1B3B5C))
        for (drop in 0..13) {
            val wy = ((drop * 14f + t * 88f) % 180f)
            px(240f + (drop % 3) * 7f, wy, 3f, 9f, Color(0xFF6CC0E5))
        }

        // Endless ascending stone staircase diagonal
        for (step in 0..12) {
            val sx = 34f + step * 17f
            val sy = 156f - step * 8f
            px(sx, sy, 22f, 180f - sy, Color(0xFF2B3247))
            px(sx, sy, 22f, 3f, Color(0xFF495370))
        }

        val heroX = 52f + phaseP * 146f
        val heroY = 128f - phaseP * 68f
        val haloRadius = 36f + sin(t * 6f) * 3f
        px(
            heroX - haloRadius,
            heroY - haloRadius * 0.7f,
            haloRadius * 2.2f,
            haloRadius * 1.8f,
            Color(0xFFFFC154).copy(alpha = 0.14f)
        )
        drawAdventurerSprite(x = heroX, y = heroY, velocity = 1.6, clock = t, carryingLantern = true)
    }

    private fun DrawScope.drawCloisterSunbeamsWalk(phaseP: Float, t: Float) {
        px(0f, 0f, 320f, 180f, Color(0xFF1A1B29))
        val scroll = phaseP * 180f
        val sx = size.width / VIRTUAL_WIDTH
        val sy = size.height / VIRTUAL_HEIGHT

        // Gothic lancet windows & diagonal morning sunbeams
        for (w in 0..3) {
            val wx = ((w * 96f - scroll % 96f) + 320f) % 384f - 40f
            px(wx, 18f, 24f, 64f, Color(0xFF93B8E8))
            px(wx + 4f, 22f, 16f, 56f, Color(0xFFC5DCFA))
            val beam = Path().apply {
                moveTo(wx * sx, 82f * sy)
                lineTo((wx + 24f) * sx, 82f * sy)
                lineTo((wx + 58f) * sx, 134f * sy)
                lineTo((wx + 24f) * sx, 134f * sy)
                close()
            }
            drawPath(
                path = beam,
                color = Color(0xFFFFE49E).copy(alpha = 0.16f)
            )
            // Suit of armor pedestal between windows
            px(wx + 52f, 84f, 14f, 48f, Color(0xFF475066))
            px(wx + 55f, 76f, 8f, 10f, Color(0xFF6B7691))
        }
        px(0f, 134f, 320f, 46f, Color(0xFF2D2A3A))
        px(0f, 134f, 320f, 4f, Color(0xFF4B475F))
        val heroX = 64f + phaseP * 130f
        drawAdventurerSprite(x = heroX, y = 110f, velocity = 2.0, clock = t, carryingLantern = false)
    }

    private fun DrawScope.drawGoldenCloudsDrift(phaseP: Float, t: Float) {
        // Celestial dawn sky gradient
        px(0f, 0f, 320f, 52f, Color(0xFF1D2C59))
        px(0f, 52f, 320f, 46f, Color(0xFF6A4E78))
        px(0f, 98f, 320f, 46f, Color(0xFFD68659))
        px(0f, 144f, 320f, 36f, Color(0xFFF6C667))

        // Distant Celestial Spire battlement silhouette on the left sky
        val spireLift = phaseP * 24f
        px(16f, 28f - spireLift, 32f, 90f, Color(0xFF23253D))
        px(12f, 22f - spireLift, 8f, 8f, Color(0xFF23253D))
        px(28f, 22f - spireLift, 8f, 8f, Color(0xFF23253D))
        px(42f, 22f - spireLift, 8f, 8f, Color(0xFF23253D))

        // Drifting golden dawn cloud layers rising gently upward relative to descending hero
        val cloudLift = phaseP * 48f
        for (c in 0..5) {
            val cx = ((c * 64f + t * (8f + (c % 3) * 3f)) % 360f) - 40f
            val cy = ((54f + c * 24f - cloudLift + 180f) % 150f) + 26f
            px(cx, cy, 72f, 14f, Color(0xFFFAD889).copy(alpha = 0.85f))
            px(cx + 12f, cy - 6f, 48f, 8f, Color(0xFFFFF1BF).copy(alpha = 0.9f))
            px(cx + 8f, cy + 12f, 56f, 5f, Color(0xFFD98759).copy(alpha = 0.7f))
        }

        // Adventurer buoyed gently downward on a foreground golden cloud cushion
        val heroX = 72f + phaseP * 116f
        val heroY = 38f + phaseP * 74f + sin(t * 2.5f) * 3f
        px(heroX - 20f, heroY + 22f, 54f, 10f, Color(0xFFFFF0B8))
        px(heroX - 14f, heroY + 29f, 42f, 6f, Color(0xFFE5A45C))
        drawAdventurerSprite(x = heroX, y = heroY, velocity = 0.4, clock = t, carryingLantern = false)
    }

    private fun DrawScope.drawSunriseStaircasePause(phaseP: Float, t: Float) {
        // Dawn sky brightening gently as the hero watches sunrise
        val sunGlowBoost = ((phaseP - 0.25f) * 1.4f).coerceIn(0f, 1f)
        px(0f, 0f, 320f, 62f, Color(0xFF283D6D))
        px(0f, 48f, 320f, 46f, Color(0xFFD68659))
        px(0f, 82f, 320f, 50f, Color(0xFFF6C667))

        // Rising golden sun over distant mountain horizon
        val sunY = 66f - sunGlowBoost * 16f
        px(208f, sunY, 34f, 34f, Color(0xFFFFEAA0))
        px(202f, sunY - 4f, 46f, 42f, Color(0xFFFFE082).copy(alpha = 0.25f + sin(t * 3f) * 0.08f))

        // Distant mountain silhouette under horizon
        drawMountain(baseX = 164f, baseY = 120f, width = 88f, height = 34f, rockColor = Color(0xFF473756), snowColor = Color(0xFF8C5F73))
        drawMountain(baseX = 228f, baseY = 120f, width = 92f, height = 42f, rockColor = Color(0xFF392B47), snowColor = Color(0xFF7D536B))

        // Upper stairs -> flat scenic balcony overlook in center -> lower stairs
        // Left stairs (steps 0..3): x=20..116, y=80..98
        for (step in 0..3) {
            val sx = 20f + step * 24f
            val sy = 80f + step * 6f
            px(sx, sy, 26f, 180f - sy, Color(0xFF3E3546))
            px(sx, sy, 26f, 3f, Color(0xFF8C2434)) // crimson runner
        }
        // Scenic balcony landing in center: x=116..204, y=104
        px(116f, 104f, 88f, 76f, Color(0xFF473E4D))
        px(116f, 104f, 88f, 3f, Color(0xFF8C2434))
        // Balustrade pillars along landing overlook
        px(120f, 94f, 4f, 10f, Color(0xFF6B5F73))
        px(158f, 94f, 4f, 10f, Color(0xFF6B5F73))
        px(198f, 94f, 4f, 10f, Color(0xFF6B5F73))
        px(118f, 92f, 86f, 3f, Color(0xFF7A6D82))

        // Lower stairs (steps 0..4): x=204..308, y=110..134
        for (step in 0..4) {
            val sx = 204f + step * 22f
            val sy = 110f + step * 6f
            px(sx, sy, 24f, 180f - sy, Color(0xFF3E3546))
            px(sx, sy, 24f, 3f, Color(0xFF8C2434))
        }

        // Phase progression: walk down upper steps (0..0.30), PAUSE on overlook to watch sunrise (0.30..0.72), resume down lower steps (0.72..1.0)
        val (heroX, heroY, heroVel) = when {
            phaseP < 0.30f -> {
                val p1 = phaseP / 0.30f
                Triple(36f + p1 * 116f, 58f + p1 * 24f, 2.0)
            }
            phaseP <= 0.72f -> {
                // Standing quietly at the balcony overlook watching the sunrise
                Triple(152f, 82f, 0.0)
            }
            else -> {
                val p3 = (phaseP - 0.72f) / 0.28f
                Triple(152f + p3 * 124f, 82f + p3 * 30f, 2.2)
            }
        }
        drawAdventurerSprite(x = heroX, y = heroY, velocity = heroVel, clock = t, carryingLantern = false)
    }

    private fun DrawScope.drawCourtyardGatehouse(gateP: Float, t: Float) {
        // Warm dawn sky
        px(0f, 0f, 320f, 110f, Color(0xFF3E4E7A))
        px(0f, 40f, 320f, 40f, Color(0xFF8C5F66))
        px(0f, 75f, 320f, 40f, Color(0xFFE29D62))
        // Courtyard walls & archway
        px(0f, 0f, 76f, 180f, Color(0xFF252432))
        px(244f, 0f, 76f, 180f, Color(0xFF252432))
        px(76f, 0f, 168f, 32f, Color(0xFF2F2D3D))
        // Rising iron portcullis
        val gateY = 32f - gateP * 40f
        for (bar in 0..8) {
            px(86f + bar * 18f, gateY, 4f, 94f, Color(0xFF4C556B))
        }
        for (cross in 0..3) {
            px(78f, gateY + 20f + cross * 22f, 164f, 4f, Color(0xFF3A4154))
        }
        // Sunlit cobblestone courtyard floor
        px(0f, 126f, 320f, 54f, Color(0xFF48495B))
        px(60f, 126f, 200f, 54f, Color(0xFF6B6572))
        // Adventurer stepping through the gate onto the trail
        val heroX = 96f + gateP * 92f
        drawAdventurerSprite(x = heroX, y = 104f, velocity = 2.0, clock = t, carryingLantern = false)
    }

    private fun DrawScope.drawBiomeExpedition(state: SceneRenderState) {
        val scroll = state.scrollOffset
        val strength = state.energyStrength.coerceIn(1, 5)
        val t = state.animClockSeconds
        val isDeepHeartland = strength >= 4

        when (state.biome) {
            BiomeType.TUNDRA -> drawTundraParallax(scroll, strength, isDeepHeartland, t, state.weatherDrag)
            BiomeType.DESERT -> drawDesertParallax(scroll, strength, isDeepHeartland, t, state.weatherDrag)
            BiomeType.FOREST, BiomeType.CASTLE -> drawForestParallax(scroll, strength, isDeepHeartland, t, state.weatherDrag)
        }

        // Weather atmospheric shifts (mist, overcast, or light rain) from Vices & Drains
        when (state.weatherDrag) {
            WeatherDragState.MIST -> {
                px(0f, 94f, 320f, 44f, Color(0xFFB5C4D9).copy(alpha = 0.22f))
            }
            WeatherDragState.OVERCAST -> {
                px(0f, 0f, 320f, 140f, Color(0xFF1F2735).copy(alpha = 0.28f))
            }
            WeatherDragState.LIGHT_RAIN -> {
                px(0f, 0f, 320f, 140f, Color(0xFF182233).copy(alpha = 0.32f))
                for (drop in 0..24) {
                    val rx = ((drop * 29f + t * 90f) % 320f)
                    val ry = ((drop * 37f + t * 220f) % 150f)
                    px(rx, ry, 2f, 8f, Color(0xFF9AC0E8).copy(alpha = 0.6f))
                }
            }
            WeatherDragState.CLEAR -> Unit
        }

        // Adventurer horizontal position scales with current momentum: high -> right, low -> left
        val heroX = MomentumPhysicsEngine.computeAvatarScreenX(state.velocity)
        drawAdventurerSprite(
            x = heroX,
            y = 114f,
            velocity = state.velocity,
            clock = t,
            carryingLantern = false
        )
    }

    private fun DrawScope.drawTundraParallax(
        scroll: Float,
        strength: Int,
        deepHeartland: Boolean,
        t: Float,
        weather: WeatherDragState
    ) {
        val skyTop = if (deepHeartland) Color(0xFF0E2342) else Color(0xFF1D3557)
        val skyHorizon = if (weather == WeatherDragState.CLEAR) Color(0xFF6B9AC4) else Color(0xFF4B647D)
        px(0f, 0f, 320f, 70f, skyTop)
        px(0f, 70f, 320f, 60f, skyHorizon)

        // Deep heartland aurora ribbons for high-intensity Icy runs
        if (deepHeartland) {
            for (i in 0..18) {
                val ax = i * 18f
                val ay = 18f + sin(t * 1.4f + i * 0.5f) * 8f
                px(ax, ay, 14f, 18f, Color(0xFF5DF2D6).copy(alpha = 0.22f))
            }
        }

        // Far glacier peaks (0.15x parallax), locked to world tile index
        val farWorld = scroll * 0.15f
        val farBaseTile = floor(farWorld / 80f).toInt()
        val farOff = farWorld - farBaseTile * 80f
        for (i in -1..5) {
            val worldIdx = farBaseTile + i
            val bx = i * 80f - farOff
            drawMountain(bx, 118f, 92f, 68f + (abs(worldIdx) % 2) * 14f, Color(0xFF39597A), Color(0xFFD6E9F8))
        }

        // Midground snow-dusted pine ridge (0.45x parallax)
        val midOff = (scroll * 0.45f) % 36f
        px(0f, 118f, 320f, 24f, Color(0xFF28435C))
        for (i in -1..10) {
            val tx = i * 36f - midOff
            drawPineTree(tx, 122f, Color(0xFF1C3347), Color(0xFFEAF4FC))
        }

        // Foreground frost trail (1.0x parallax)
        px(0f, 138f, 320f, 42f, Color(0xFF9EBAD1))
        px(0f, 142f, 320f, 14f, Color(0xFFC5DCEB))
        val fgOff = scroll % 28f
        for (i in -1..12) {
            px(i * 28f - fgOff, 148f, 10f, 3f, Color(0xFF7D9CB5))
            px(i * 28f - fgOff + 14f, 162f, 6f, 2f, Color(0xFF6B8AA3))
        }
    }

    private fun DrawScope.drawDesertParallax(
        scroll: Float,
        strength: Int,
        deepHeartland: Boolean,
        t: Float,
        weather: WeatherDragState
    ) {
        val skyTop = if (deepHeartland) Color(0xFF5C2233) else Color(0xFF42314A)
        val skyMid = if (weather == WeatherDragState.CLEAR) Color(0xFFC96846) else Color(0xFF8C5A52)
        val skyLow = Color(0xFFF0B35E)
        px(0f, 0f, 320f, 45f, skyTop)
        px(0f, 45f, 320f, 45f, skyMid)
        px(0f, 90f, 320f, 45f, skyLow)

        // Blazing sun disc
        val sunColor = if (deepHeartland) Color(0xFFFFF0A8) else Color(0xFFFFD878)
        px(244f, 26f, 24f, 24f, sunColor)

        // Far sandstone mesas & ruins (0.15x parallax)
        val farOff = (scroll * 0.15f) % 96f
        for (i in -1..4) {
            val mx = i * 96f - farOff
            px(mx + 12f, 72f, 64f, 52f, Color(0xFF8F3E34))
            px(mx + 4f, 86f, 80f, 38f, Color(0xFF7A322A))
            px(mx + 18f, 72f, 52f, 4f, Color(0xFFC46444))
        }

        // Midground wind-swept dunes & cacti locked to each hill's world-space index (0.45x parallax)
        val midWorld = scroll * 0.45f
        val midBaseTile = floor(midWorld / 64f).toInt()
        val midOff = midWorld - midBaseTile * 64f
        px(0f, 118f, 320f, 24f, Color(0xFFB85B38))
        for (i in -1..6) {
            val worldIdx = midBaseTile + i
            val dx = i * 64f - midOff
            px(dx, 112f, 48f, 14f, Color(0xFFD07443))
            if (abs(worldIdx) % 2 == 0) {
                // Desert saguaro cactus firmly anchored on its dune crest
                val cactusColor = Color(0xFF3E6B3C)
                px(dx + 22f, 92f, 5f, 22f, cactusColor)
                px(dx + 17f, 98f, 5f, 4f, cactusColor)
                px(dx + 17f, 93f, 3f, 6f, cactusColor)
                px(dx + 27f, 100f, 5f, 4f, cactusColor)
                px(dx + 29f, 95f, 3f, 6f, cactusColor)
            }
        }

        // Foreground terracotta canyon trail (1.0x parallax)
        px(0f, 138f, 320f, 42f, Color(0xFFC97843))
        px(0f, 142f, 320f, 16f, Color(0xFFE09457))
        val fgOff = scroll % 32f
        for (i in -1..11) {
            px(i * 32f - fgOff, 148f, 12f, 3f, Color(0xFFA65A30))
            px(i * 32f - fgOff + 18f, 160f, 5f, 4f, Color(0xFF703B24))
        }
    }

    private fun DrawScope.drawForestParallax(
        scroll: Float,
        strength: Int,
        deepHeartland: Boolean,
        t: Float,
        weather: WeatherDragState
    ) {
        val skyTop = if (deepHeartland) Color(0xFF1F4B6E) else Color(0xFF2B5876)
        val skyHorizon = if (weather == WeatherDragState.CLEAR) Color(0xFF82B8C9) else Color(0xFF607C8C)
        px(0f, 0f, 320f, 65f, skyTop)
        px(0f, 65f, 320f, 65f, skyHorizon)

        // Far rolling emerald hills (0.15x parallax)
        val farOff = (scroll * 0.15f) % 88f
        for (i in -1..4) {
            val hx = i * 88f - farOff
            px(hx, 94f, 88f, 36f, Color(0xFF2A5E56))
            px(hx + 16f, 84f, 56f, 20f, Color(0xFF337064))
        }

        // Midground old-growth oak canopies & mossy ruins (0.45x parallax)
        val midOff = (scroll * 0.45f) % 48f
        px(0f, 118f, 320f, 22f, Color(0xFF1E4735))
        for (i in -1..8) {
            val ox = i * 48f - midOff
            px(ox + 16f, 96f, 8f, 32f, Color(0xFF3D281D)) // trunk
            px(ox + 6f, 78f, 28f, 22f, Color(0xFF2B6B44)) // canopy
            px(ox + 10f, 74f, 20f, 8f, Color(0xFF3F8B57))  // sunlit crown
        }

        // Sparkling creek ribbon along meadow edge
        px(0f, 134f, 320f, 6f, Color(0xFF3F86A8))
        val rippleOff = (t * 24f) % 24f
        for (i in 0..14) {
            px(i * 24f - rippleOff, 136f, 8f, 2f, Color(0xFFA2E2F5))
        }

        // Foreground mossy trail (1.0x parallax)
        px(0f, 140f, 320f, 40f, Color(0xFF3E3024))
        px(0f, 140f, 320f, 4f, Color(0xFF4F8E4C))
        val fgOff = scroll % 26f
        for (i in -1..13) {
            px(i * 26f - fgOff, 152f, 9f, 3f, Color(0xFF5A4634))
            px(i * 26f - fgOff + 14f, 166f, 6f, 2f, Color(0xFF2B2017))
        }
    }

    private fun DrawScope.drawMountain(
        baseX: Float,
        baseY: Float,
        width: Float,
        height: Float,
        rockColor: Color,
        snowColor: Color
    ) {
        val sx = size.width / VIRTUAL_WIDTH
        val sy = size.height / VIRTUAL_HEIGHT
        val path = Path().apply {
            moveTo(baseX * sx, baseY * sy)
            lineTo((baseX + width * 0.5f) * sx, (baseY - height) * sy)
            lineTo((baseX + width) * sx, baseY * sy)
            close()
        }
        drawPath(path = path, color = rockColor)

        val cap = Path().apply {
            moveTo((baseX + width * 0.34f) * sx, (baseY - height * 0.68f) * sy)
            lineTo((baseX + width * 0.5f) * sx, (baseY - height) * sy)
            lineTo((baseX + width * 0.66f) * sx, (baseY - height * 0.68f) * sy)
            close()
        }
        drawPath(path = cap, color = snowColor)
    }

    private fun DrawScope.drawPineTree(x: Float, baseY: Float, pine: Color, snow: Color) {
        px(x + 9f, baseY - 4f, 4f, 16f, Color(0xFF2B1D17))
        px(x + 2f, baseY - 12f, 18f, 10f, pine)
        px(x + 5f, baseY - 22f, 12f, 10f, pine)
        px(x + 8f, baseY - 28f, 6f, 6f, snow)
        px(x + 5f, baseY - 14f, 12f, 3f, snow)
    }

    /**
     * Renders our gothic SotN-inspired pixel adventurer sprite on the virtual 320x180 grid.
     */
    private fun DrawScope.drawAdventurerSprite(
        x: Float,
        y: Float,
        velocity: Double,
        clock: Float,
        carryingLantern: Boolean
    ) {
        val speedNorm = velocity.toFloat().coerceIn(0f, 5f)
        val stridePhase = if (speedNorm > 0.05f) {
            sin(clock * (4f + speedNorm * 2.2f))
        } else {
            0f
        }
        val bobY = if (speedNorm > 0.05f) abs(stridePhase) * -1.5f else sin(clock * 2f) * 0.5f
        val cloakWave = if (speedNorm > 0.05f) {
            (sin(clock * (6f + speedNorm * 2f)) * 2f).toInt().toFloat()
        } else {
            0f
        }

        val py = y + bobY

        // Flowing gothic crimson-violet cloak
        px(x - 6f - (speedNorm * 0.8f), py + 8f, 8f + speedNorm * 0.8f, 13f, Color(0xFF6B1D2F))
        px(x - 8f - (speedNorm * 1.1f), py + 14f + cloakWave * 0.5f, 6f, 7f, Color(0xFF8A273D))

        // Silver hair / pale profile / dark gothic coat
        px(x + 2f, py, 7f, 6f, Color(0xFFDCD6E8))       // hair/hood highlight
        px(x + 4f, py + 2f, 5f, 5f, Color(0xFFF0C9B5))  // face
        px(x + 2f, py + 7f, 8f, 11f, Color(0xFF202437)) // coat torso
        px(x + 3f, py + 8f, 6f, 3f, Color(0xFFCFA85E))  // tarnished gold collar/trim

        // Animated legs
        val leftLegOffset = stridePhase * 3f
        val rightLegOffset = -stridePhase * 3f
        px(x + 3f + leftLegOffset, py + 18f, 3f, 6f, Color(0xFF151824))
        px(x + 7f + rightLegOffset, py + 18f, 3f, 6f, Color(0xFF2B3148))

        // Brass lantern held forward during Tier 0-1 Deep Ascent
        if (carryingLantern) {
            px(x + 11f, py + 10f, 3f, 2f, Color(0xFF9C7A3C))
            px(x + 12f, py + 12f, 4f, 5f, Color(0xFFFFD86B))
        }
    }
}
