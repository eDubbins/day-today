package com.daytoday.app.ui.renderer

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.daytoday.app.domain.BiomeType
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.SceneMode
import kotlin.math.roundToInt

/**
 * Stage 2 SpriteSceneRenderer:
 * Drop-in replacement implementing the exact SceneRenderer contract.
 * Loads seamless PNG strips & sprite sheets from res/drawable-nodpi/ and draws them
 * with FilterQuality.None to preserve crisp 16/32-bit pixel art edges without blurring.
 * Gracefully falls back to ProceduralSceneRenderer for any stage whose PNG assets are
 * not yet supplied.
 */
class SpriteSceneRenderer(
    private val context: Context? = null,
    private val proceduralFallback: ProceduralSceneRenderer = ProceduralSceneRenderer()
) : SceneRenderer {

    private val bitmapCache = mutableMapOf<String, ImageBitmap?>()

    override fun render(drawScope: DrawScope, state: SceneRenderState) {
        if (context == null || state.mode != SceneMode.BIOME_EXPEDITION) {
            proceduralFallback.render(drawScope, state)
            return
        }

        val prefix = when (state.biome) {
            BiomeType.TUNDRA -> "tundra"
            BiomeType.DESERT -> "desert"
            BiomeType.FOREST, BiomeType.CASTLE -> "forest"
        }

        val sky = loadNodpiBitmap("parallax_${prefix}_sky")
        val far = loadNodpiBitmap("parallax_${prefix}_far")
        val mid = loadNodpiBitmap("parallax_${prefix}_mid")
        val heroSheet = loadNodpiBitmap("sprite_adventurer_sheet")

        if (sky == null || far == null || mid == null || heroSheet == null) {
            proceduralFallback.render(drawScope, state)
            return
        }

        val w = drawScope.size.width.roundToInt()
        val h = drawScope.size.height.roundToInt()

        // Crisp pixel-art drawing with FilterQuality.None
        drawScope.drawImage(
            image = sky,
            dstSize = IntSize(w, h),
            filterQuality = FilterQuality.None
        )
        drawTiledLayer(drawScope, far, state.scrollOffset * 0.15f, w, h)
        drawTiledLayer(drawScope, mid, state.scrollOffset * 0.45f, w, h)

        val frameCount = 4
        val frameW = heroSheet.width / frameCount
        val frameIdx = ((state.animClockSeconds * (4f + state.velocity.toFloat())).toInt()) % frameCount
        val heroX = MomentumPhysicsEngine.computeAvatarScreenX(
            velocity = state.velocity,
            minX = w * 0.10f,
            maxX = (w - frameW * 3 - w * 0.08f).coerceAtLeast(w * 0.25f)
        ).roundToInt()
        drawScope.drawImage(
            image = heroSheet,
            srcOffset = IntOffset(frameIdx * frameW, 0),
            srcSize = IntSize(frameW, heroSheet.height),
            dstOffset = IntOffset(heroX, (h * 0.62f).roundToInt()),
            dstSize = IntSize((frameW * 3), (heroSheet.height * 3)),
            filterQuality = FilterQuality.None
        )
    }

    private fun drawTiledLayer(
        drawScope: DrawScope,
        bitmap: ImageBitmap,
        offsetPx: Float,
        canvasW: Int,
        canvasH: Int
    ) {
        val scaledW = canvasW.coerceAtLeast(1)
        val shift = ((offsetPx.roundToInt() % scaledW) + scaledW) % scaledW
        drawScope.drawImage(
            image = bitmap,
            dstOffset = IntOffset(-shift, 0),
            dstSize = IntSize(scaledW, canvasH),
            filterQuality = FilterQuality.None
        )
        drawScope.drawImage(
            image = bitmap,
            dstOffset = IntOffset(scaledW - shift, 0),
            dstSize = IntSize(scaledW, canvasH),
            filterQuality = FilterQuality.None
        )
    }

    private fun loadNodpiBitmap(drawableName: String): ImageBitmap? {
        if (drawableName in bitmapCache) return bitmapCache[drawableName]
        val ctx = context ?: return null
        val resId = ctx.resources.getIdentifier(drawableName, "drawable", ctx.packageName)
        if (resId == 0) {
            bitmapCache[drawableName] = null
            return null
        }
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val decoded = BitmapFactory.decodeResource(ctx.resources, resId, opts)?.asImageBitmap()
        bitmapCache[drawableName] = decoded
        return decoded
    }
}
