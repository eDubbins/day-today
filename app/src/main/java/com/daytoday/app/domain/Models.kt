package com.daytoday.app.domain

import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.data.local.BehaviorPredictiveMetricEntity
import com.daytoday.app.data.local.CastleRoomEntity

enum class EnergyModality(
    val code: String,
    val displayName: String,
    val compassLabel: String,
    val biome: BiomeType,
    val analyticsValue: Double
) {
    ICE(
        code = "ICE",
        displayName = "Icy",
        compassLabel = "North • Frosted Peaks & Tundra",
        biome = BiomeType.TUNDRA,
        analyticsValue = -0.5
    ),
    FIRE(
        code = "FIRE",
        displayName = "Fiery",
        compassLabel = "South/East • Sun-Bleached Dunes",
        biome = BiomeType.DESERT,
        analyticsValue = -0.2
    ),
    CENTERED(
        code = "CENTERED",
        displayName = "Centered",
        compassLabel = "West • Emerald Meadows & Forests",
        biome = BiomeType.FOREST,
        analyticsValue = 1.0
    );

    companion object {
        fun fromCode(code: String?): EnergyModality =
            entries.firstOrNull { it.code == code } ?: CENTERED
    }
}

enum class BehaviorCategory(
    val code: String,
    val displayName: String,
    val shortTag: String
) {
    SELF_CARE("SELF_CARE", "Self-Care & Restoration", "CARE"),
    EXECUTION("EXECUTION", "Execution & Maintenance", "EXEC"),
    PLAY("PLAY", "Play & Intrinsic Growth", "PLAY"),
    VICE("VICE", "Vices & Drains", "DRAIN");

    companion object {
        fun fromCode(code: String?): BehaviorCategory =
            entries.firstOrNull { it.code == code } ?: SELF_CARE
    }
}

enum class BiomeType(
    val code: String,
    val displayName: String
) {
    CASTLE("CASTLE", "Gothic Castle"),
    TUNDRA("TUNDRA", "Frosted Peaks & Tundra"),
    DESERT("DESERT", "Sun-Bleached Dunes & Canyons"),
    FOREST("FOREST", "Emerald Meadows & Forests");

    companion object {
        fun fromCode(code: String?): BiomeType =
            entries.firstOrNull { it.code == code } ?: FOREST
    }
}

enum class RunPhase {
    DAWN_CHECKIN,
    CASTLE_BLUEPRINT,
    AWAKENING_MONTAGE,
    DAY_EXPEDITION,
    CASTLE_STUDY,
    BEDTIME_MONTAGE,
    SLEEPING_QUARTERS
}

enum class SceneMode {
    COZY_BEDROOM,
    AWAKENING_MONTAGE,
    BIOME_EXPEDITION,
    CASTLE_STUDY_LOUNGE,
    BEDTIME_TRANSITION,
    SLEEPING_BEDROOM
}

enum class WindowTimeOfDay(val label: String) {
    DAWN("Dawn"),
    DAY("Daylight"),
    DUSK("Dusk"),
    NIGHT("Night");

    companion object {
        fun fromHour(hour: Int): WindowTimeOfDay = when (hour) {
            in 5..7 -> DAWN
            in 8..16 -> DAY
            in 17..19 -> DUSK
            else -> NIGHT
        }
    }
}

enum class WeatherDragState {
    CLEAR,
    MIST,
    OVERCAST,
    LIGHT_RAIN
}

enum class AwakeningStageVisual {
    DANK_CLIFFS_CLIMB,
    ENDLESS_STAIRS_ASCENT,
    CLOISTER_SUNBEAMS_WALK,
    GOLDEN_CLOUDS_DRIFT,
    SUNRISE_STAIRCASE_PAUSE,
    COURTYARD_GATEHOUSE
}

data class AwakeningMontageStage(
    val visual: AwakeningStageVisual,
    val title: String,
    val subtitle: String,
    val caption: String,
    val stageProgress: Float,
    val stageIndex: Int,
    val totalStages: Int
)

private data class MontageStageSpec(
    val visual: AwakeningStageVisual,
    val title: String,
    val subtitle: String,
    val caption: String,
    val weight: Float
)

data class CastleTierInfo(
    val tier: Int,
    val title: String,
    val somaticTheme: String,
    val architecturalDetail: String,
    val montageStyle: String
) {
    companion object {
        val ALL_TIERS: List<CastleTierInfo> = listOf(
            CastleTierInfo(
                tier = 0,
                title = "Subterranean Oubliette",
                somaticTheme = "Deepest emotional weight, exhaustion, severe executive paralysis",
                architecturalDetail = "Damp flagstones, distant dripping water, cold iron grates, submerged stones",
                montageStyle = "The Deep Ascent (Dank Cliffs & Endless Spiral Stairs)"
            ),
            CastleTierInfo(
                tier = 1,
                title = "Lower Crypts & Cisterns",
                somaticTheme = "Heaviness, low activation, lingering mental chill",
                architecturalDetail = "Dusty stone vaults, ancient sarcophagi, echoing subterranean arches",
                montageStyle = "The Deep Ascent (Cistern Cliffs & Waterfall Stairs)"
            ),
            CastleTierInfo(
                tier = 2,
                title = "Service Quarters & Cellars",
                somaticTheme = "Sluggish, quiet, functional but withdrawn",
                architecturalDetail = "Oak casks, pantry hearths, low vaulted stone ceilings",
                montageStyle = "The Cellar Ascent (Endless Stone Stairs & Cloisters)"
            ),
            CastleTierInfo(
                tier = 3,
                title = "Great Hall & Cloisters",
                somaticTheme = "Centered, neutral, grounded equilibrium",
                architecturalDetail = "Tall stained-glass windows, grand bookshelves, open archways, morning breeze",
                montageStyle = "The Cloistered Walk (Lancet Sunbeams)"
            ),
            CastleTierInfo(
                tier = 4,
                title = "Grand Solar Suites",
                somaticTheme = "Clear, motivated, energized, forward-looking",
                architecturalDetail = "Polished parquet wood, crimson tapestries, tall balcony doors framing bright sky",
                montageStyle = "The Sunlit Descent (Sunrise Pause & Grand Stair)"
            ),
            CastleTierInfo(
                tier = 5,
                title = "Celestial Spire & Tower",
                somaticTheme = "Peak inspiration, clarity, profound restedness",
                architecturalDetail = "Open-air battlements, brass astrolabes, golden sunrise pouring across the horizon",
                montageStyle = "The Celestial Descent (Golden Clouds & Sunrise Overlook)"
            )
        )

        fun forTier(tier: Int): CastleTierInfo =
            ALL_TIERS.firstOrNull { it.tier == tier } ?: ALL_TIERS[3]

        fun actionVerbForTier(tier: Int): String = when {
            tier <= 2 -> "ASCEND"
            tier == 3 -> "WALK"
            else -> "DESCEND"
        }

        fun directionGerundForTier(tier: Int): String = when {
            tier <= 2 -> "Ascending from"
            tier == 3 -> "Walking from"
            else -> "Descending from"
        }

        fun montageDurationSecondsForTier(tier: Int): Float = when (tier) {
            0 -> 11.0f
            1 -> 9.5f
            2 -> 8.2f
            3 -> 7.2f
            4 -> 8.8f
            else -> 10.5f
        }

        private val CLIFFS_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.DANK_CLIFFS_CLIMB,
            title = "Dank Subterranean Cliffs",
            subtitle = "Stage: Scaling wet limestone ledges by brass lantern",
            caption = "Your warm brass lantern pushes back the cavern chill as you find steady handholds up the mossy cliffside.",
            weight = 1.0f
        )

        private val ENDLESS_STAIRS_DEEP_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.ENDLESS_STAIRS_ASCENT,
            title = "Endless Spiral Stairs",
            subtitle = "Stage: Climbing past the underground waterfall",
            caption = "Step by unhurried step, you climb the endless ancient stonework alongside the silver roar of the subterranean falls.",
            weight = 1.0f
        )

        private val ENDLESS_STAIRS_CELLAR_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.ENDLESS_STAIRS_ASCENT,
            title = "Endless Cellar Staircase",
            subtitle = "Stage: Ascending warm torchlit stone steps",
            caption = "Past oak casks and flickering sconces, the long stone stairwell lifts you steadily toward the morning light.",
            weight = 1.0f
        )

        private val CLOISTER_WALK_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.CLOISTER_SUNBEAMS_WALK,
            title = "Sunlit Cloister Gallery",
            subtitle = "Stage: Walking past tall gothic lancet windows",
            caption = "Quiet footsteps echo beneath high vaults as diagonal shafts of morning sun warm the ancient flagstones.",
            weight = 0.9f
        )

        private val GOLDEN_CLOUDS_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.GOLDEN_CLOUDS_DRIFT,
            title = "Drifting on Golden Clouds",
            subtitle = "Stage: Floating gently down from the Celestial Spire",
            caption = "Stepping off the high battlements, luminous dawn clouds cradle your unhurried drift toward the castle wings.",
            weight = 1.0f
        )

        private val SUNRISE_PAUSE_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.SUNRISE_STAIRCASE_PAUSE,
            title = "The Sunrise Overlook",
            subtitle = "Stage: Pausing on the grand staircase to watch dawn",
            caption = "Halfway down the crimson-draped staircase, you pause on the open balcony for a few quiet moments to watch the sun rise.",
            weight = 1.2f
        )

        private val GATEHOUSE_SPEC = MontageStageSpec(
            visual = AwakeningStageVisual.COURTYARD_GATEHOUSE,
            title = "Courtyard Gatehouse",
            subtitle = "Stage: Crossing beneath the rising portcullis",
            caption = "The iron portcullis rises smoothly before you. Fresh air awaits beyond the threshold — the day is yours.",
            weight = 0.75f
        )

        fun stageSpecsForTier(tier: Int): List<AwakeningStageVisual> =
            specsForTier(tier).map { it.visual }

        private fun specsForTier(tier: Int): List<MontageStageSpec> = when (tier) {
            0 -> listOf(CLIFFS_SPEC, ENDLESS_STAIRS_DEEP_SPEC, CLOISTER_WALK_SPEC, GATEHOUSE_SPEC)
            1 -> listOf(CLIFFS_SPEC, ENDLESS_STAIRS_DEEP_SPEC, GATEHOUSE_SPEC)
            2 -> listOf(ENDLESS_STAIRS_CELLAR_SPEC, CLOISTER_WALK_SPEC, GATEHOUSE_SPEC)
            3 -> listOf(CLOISTER_WALK_SPEC, GATEHOUSE_SPEC)
            4 -> listOf(SUNRISE_PAUSE_SPEC, CLOISTER_WALK_SPEC, GATEHOUSE_SPEC)
            else -> listOf(GOLDEN_CLOUDS_SPEC, SUNRISE_PAUSE_SPEC, CLOISTER_WALK_SPEC, GATEHOUSE_SPEC)
        }

        fun resolveMontageStage(tier: Int, overallProgress: Float): AwakeningMontageStage {
            val specs = specsForTier(tier)
            val p = overallProgress.coerceIn(0f, 1f)
            val totalWeight = specs.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
            var accumulated = 0f
            for (index in specs.indices) {
                val spec = specs[index]
                val frac = spec.weight / totalWeight
                val end = accumulated + frac
                val isLast = index == specs.lastIndex
                if (p <= end || isLast) {
                    val localP = ((p - accumulated) / frac.coerceAtLeast(0.001f)).coerceIn(0f, 1f)
                    return AwakeningMontageStage(
                        visual = spec.visual,
                        title = spec.title,
                        subtitle = spec.subtitle,
                        caption = spec.caption,
                        stageProgress = localP,
                        stageIndex = index + 1,
                        totalStages = specs.size
                    )
                }
                accumulated = end
            }
            val last = specs.last()
            return AwakeningMontageStage(
                visual = last.visual,
                title = last.title,
                subtitle = last.subtitle,
                caption = last.caption,
                stageProgress = 1f,
                stageIndex = specs.size,
                totalStages = specs.size
            )
        }

        fun shortSectorLabel(tier: Int): String = when (tier) {
            5 -> "5★ Spire"
            4 -> "4★ Solar"
            3 -> "3★ Cloister"
            2 -> "2★ Cellars"
            1 -> "1★ Crypts"
            else -> "0★ Depths"
        }

        fun suggestedTierForRestedness(restedness: Int): Int =
            restedness.coerceIn(1, 5)

        fun doorwayWhisperForRestedness(restedness: Int): String = when {
            restedness <= 1 -> "Beyond the heavy oak door, you hear the distant echo of subterranean water and cold stone steps..."
            restedness == 2 -> "Beyond the oak door, cellar lanterns flicker across damp flagstones and slow winding stairs..."
            restedness == 3 -> "Beyond the oak door, cool morning air drifts calmly down the sunlit cloister arches..."
            restedness == 4 -> "Beyond the tall door, crimson banners catch an energizing dawn breeze from the high grand stair..."
            else -> "Beyond the golden-trimmed door, warm sunrise spills across open sky and high tower battlements..."
        }
    }
}

data class FloatingParticle(
    val id: Long,
    val label: String,
    val isPositive: Boolean,
    val isRecoveryBoost: Boolean,
    val xFraction: Float,
    val progress: Float
)

data class ShiftedCastleRoom(
    val room: CastleRoomEntity,
    val shiftedX: Int,
    val rowFromTop: Int
)

data class CastleCorridorSegment(
    val fromX: Int,
    val fromRow: Int,
    val toX: Int,
    val toRow: Int,
    val isVerticalShaft: Boolean
)

data class ShiftedCastleBlueprint(
    val date: String,
    val rooms: List<ShiftedCastleRoom>,
    val corridors: List<CastleCorridorSegment>,
    val columns: Int = 8,
    val rows: Int = 6
)

data class BehaviorInsightItem(
    val behavior: BehaviorEntity,
    val metric: BehaviorPredictiveMetricEntity?,
    val isThresholdMet: Boolean,
    val isProvisional: Boolean,
    val displayScore: Double,
    val scoreSourceLabel: String,
    val daysObserved: Int,
    val minimumDaysRequired: Int,
    val positiveFollowRatePercent: Int,
    val patternCallout: String
)
