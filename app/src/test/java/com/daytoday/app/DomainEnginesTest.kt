package com.daytoday.app

import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.data.local.BehaviorLogEntity
import com.daytoday.app.data.local.DailyRunEntity
import com.daytoday.app.data.local.SeedData
import com.daytoday.app.domain.AwakeningStageVisual
import com.daytoday.app.domain.BehaviorCategory
import com.daytoday.app.domain.CastleBlueprintShifter
import com.daytoday.app.domain.CastleTierInfo
import com.daytoday.app.domain.EnergyModality
import com.daytoday.app.domain.MomentumPhysicsEngine
import com.daytoday.app.domain.PredictiveAnalyticsEngine
import com.daytoday.app.domain.RegionalMapGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs
import kotlin.random.Random

class DomainEnginesTest {

    @Test
    fun temporalMomentumMultiplier_matchesAllTimeBrackets() {
        assertEquals(1.0, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(6, 30)), 1e-4)
        assertEquals(1.0, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(8, 0)), 1e-4)
        assertEquals(0.75, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(9, 0)), 1e-4)
        assertEquals(0.50, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(10, 0)), 1e-4)
        assertEquals(0.30, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(11, 0)), 1e-4)
        assertEquals(0.0, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(12, 0)), 1e-4)
        assertEquals(0.0, MomentumPhysicsEngine.computeTemporalMultiplier(LocalTime.of(18, 45)), 1e-4)
    }

    @Test
    fun momentumPhysics_enforcesSafetyFloorAndRecoveryBoost() {
        // Vice drag never pushes velocity below V_MIN
        val floorDrop = MomentumPhysicsEngine.applyBehaviorImpulse(
            currentVelocity = MomentumPhysicsEngine.V_MIN,
            category = BehaviorCategory.VICE,
            baseWeight = -1.5,
            modality = EnergyModality.CENTERED
        )
        assertEquals(MomentumPhysicsEngine.V_MIN, floorDrop.newVelocity, 1e-6)

        // At V <= 1.2 * V_min, Self-Care triggers 1.5x recovery boost
        val recovery = MomentumPhysicsEngine.applyBehaviorImpulse(
            currentVelocity = 1.15,
            category = BehaviorCategory.SELF_CARE,
            baseWeight = 1.0,
            modality = EnergyModality.CENTERED
        )
        assertTrue(recovery.recoveryBoostTriggered)
        assertEquals(1.5, recovery.impulseApplied, 1e-6)

        // Above 1.2 * V_min, recovery boost does not trigger
        val normal = MomentumPhysicsEngine.applyBehaviorImpulse(
            currentVelocity = 1.5,
            category = BehaviorCategory.SELF_CARE,
            baseWeight = 1.0,
            modality = EnergyModality.CENTERED
        )
        assertFalse(normal.recoveryBoostTriggered)
        assertEquals(1.0, normal.impulseApplied, 1e-6)
    }

    @Test
    fun momentumPhysics_appliesIceMicroTaskSensitivityBoost() {
        val iceCare = MomentumPhysicsEngine.applyBehaviorImpulse(
            currentVelocity = 2.0,
            category = BehaviorCategory.SELF_CARE,
            baseWeight = 1.0,
            modality = EnergyModality.ICE
        )
        assertEquals(1.35, iceCare.impulseApplied, 1e-6)

        val iceMicroExec = MomentumPhysicsEngine.applyBehaviorImpulse(
            currentVelocity = 2.0,
            category = BehaviorCategory.EXECUTION,
            baseWeight = 1.0,
            modality = EnergyModality.ICE
        )
        assertEquals(1.35, iceMicroExec.impulseApplied, 1e-6)
    }

    @Test
    fun predictiveAnalytics_computesMorningStateIndexAndLaggedCorrelation() {
        val highMorning = DailyRunEntity(
            date = "2026-11-10",
            restednessRating = 5,
            energyModality = EnergyModality.CENTERED.code,
            energyStrength = 1,
            startingTier = 5
        )
        val sHigh = PredictiveAnalyticsEngine.computeMorningStateIndex(highMorning)!!
        assertEquals(0.85, sHigh, 1e-4)

        val lowMorning = DailyRunEntity(
            date = "2026-11-11",
            restednessRating = 1,
            energyModality = EnergyModality.ICE.code,
            energyStrength = 5,
            startingTier = 0
        )
        val sLow = PredictiveAnalyticsEngine.computeMorningStateIndex(lowMorning)!!
        assertEquals(-0.90, sLow, 1e-4)

        // Build 6 consecutive days where wind_down precedes higher S_{t+1}
        val baseDate = LocalDate.of(2026, 11, 1)
        val runs = (0 until 7).map { offset ->
            val goodToday = offset % 2 == 1 // odd days are high because even days had wind_down
            DailyRunEntity(
                date = baseDate.plusDays(offset.toLong()).toString(),
                restednessRating = if (goodToday) 5 else 1,
                energyModality = if (goodToday) EnergyModality.CENTERED.code else EnergyModality.ICE.code,
                energyStrength = if (goodToday) 1 else 5,
                startingTier = if (goodToday) 5 else 0
            )
        }
        val windDown = BehaviorEntity(
            id = "wind_down",
            title = "Screen-Free Wind-Down",
            category = BehaviorCategory.SELF_CARE.code,
            baseWeight = 1.4,
            usageCount = 3,
            createdAt = 1L
        )
        val logs = listOf(0, 2, 4).mapIndexed { idx, offset ->
            BehaviorLogEntity(
                id = "log_$idx",
                runDate = baseDate.plusDays(offset.toLong()).toString(),
                behaviorId = windDown.id,
                loggedAt = 1000L + idx,
                impulseApplied = 1.4
            )
        }

        val metrics = PredictiveAnalyticsEngine.computeAllBehaviorMetrics(runs, listOf(windDown), logs)
        val m = metrics.single()
        assertEquals(6, m.sampleSize)
        assertTrue("Expected positive T+1 correlation, was ${m.lag1Correlation}", m.lag1Correlation > 0.8)

        val insights = PredictiveAnalyticsEngine.buildInsightItems(runs, listOf(windDown), logs, metrics)
        assertTrue(insights.single().isThresholdMet)
        assertFalse(insights.single().isProvisional)
        assertTrue(insights.single().scoreSourceLabel.startsWith("CONFIRMED"))
    }

    @Test
    fun distancePhysics_hitsFifteenToFortyMilesOverTwelveActivities() {
        val passiveOneSec = MomentumPhysicsEngine.distanceDeltaForFrame(velocity = 2.0, dtSeconds = 1.0f)
        assertEquals(0.0009, passiveOneSec, 1e-6)

        fun simulateDay(
            time: LocalTime,
            tier: Int,
            modality: EnergyModality,
            activities: List<Pair<BehaviorCategory, Double>>
        ): Double {
            var v = MomentumPhysicsEngine.computeInitialVelocity(time, tier)
            var dist = MomentumPhysicsEngine.computeInitialDistance(time, tier)
            var stabilized = false
            for ((cat, weight) in activities) {
                val res = MomentumPhysicsEngine.applyBehaviorImpulse(v, cat, weight, modality)
                v = res.newVelocity
                dist += res.distanceGain
                stabilized = stabilized || res.stabilizationTriggered
                // Simulate 2 minutes on trail between actions
                repeat(120) {
                    v = MomentumPhysicsEngine.stepVelocityDecay(v, 1.0f, modality, cat == BehaviorCategory.VICE, stabilized)
                    dist += MomentumPhysicsEngine.distanceDeltaForFrame(v, 1.0f)
                }
            }
            return dist
        }

        val mixedLowDay = List(10) { BehaviorCategory.SELF_CARE to 1.0 } + List(2) { BehaviorCategory.VICE to -1.2 }
        val lowDist = simulateDay(LocalTime.of(13, 0), tier = 1, EnergyModality.CENTERED, mixedLowDay)
        assertTrue("Expected low/mixed 12-activity day in 15..40 mi, got $lowDist", lowDist in 15.0..40.0)

        val balancedDay = List(6) { BehaviorCategory.EXECUTION to 1.1 } + List(6) { BehaviorCategory.SELF_CARE to 1.1 }
        val midDist = simulateDay(LocalTime.of(9, 0), tier = 3, EnergyModality.CENTERED, balancedDay)
        assertTrue("Expected balanced 12-activity day in 15..40 mi, got $midDist", midDist in 15.0..40.0)

        val fieryHighDay = List(6) { BehaviorCategory.SELF_CARE to 1.05 } + List(6) { BehaviorCategory.EXECUTION to 1.05 }
        val highDist = simulateDay(LocalTime.of(7, 0), tier = 5, EnergyModality.FIRE, fieryHighDay)
        assertTrue("Expected fiery high 12-activity day in 15..40 mi, got $highDist", highDist in 15.0..40.0)
    }

    @Test
    fun windowTimeOfDay_mapsAllHoursCorrectly() {
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DAWN, com.daytoday.app.domain.WindowTimeOfDay.fromHour(5))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DAWN, com.daytoday.app.domain.WindowTimeOfDay.fromHour(7))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DAY, com.daytoday.app.domain.WindowTimeOfDay.fromHour(8))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DAY, com.daytoday.app.domain.WindowTimeOfDay.fromHour(16))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DUSK, com.daytoday.app.domain.WindowTimeOfDay.fromHour(17))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.DUSK, com.daytoday.app.domain.WindowTimeOfDay.fromHour(19))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.NIGHT, com.daytoday.app.domain.WindowTimeOfDay.fromHour(20))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.NIGHT, com.daytoday.app.domain.WindowTimeOfDay.fromHour(21))
        assertEquals(com.daytoday.app.domain.WindowTimeOfDay.NIGHT, com.daytoday.app.domain.WindowTimeOfDay.fromHour(3))
    }

    @Test
    fun predictiveAnalytics_populatesProvisionalAndBaselineScoresBeforeFiveDays() {
        val baseDate = LocalDate.of(2026, 11, 1)
        val runs = (0 until 3).map { offset ->
            DailyRunEntity(
                date = baseDate.plusDays(offset.toLong()).toString(),
                restednessRating = if (offset == 1) 5 else 2,
                energyModality = if (offset == 1) EnergyModality.CENTERED.code else EnergyModality.ICE.code,
                energyStrength = if (offset == 1) 1 else 4,
                startingTier = if (offset == 1) 5 else 1
            )
        }
        val activeCare = BehaviorEntity(
            id = "care_1",
            title = "Hydrate",
            category = BehaviorCategory.SELF_CARE.code,
            baseWeight = 1.2,
            usageCount = 1,
            createdAt = 1L
        )
        val unusedVice = BehaviorEntity(
            id = "vice_0",
            title = "Late Scroll",
            category = BehaviorCategory.VICE.code,
            baseWeight = -1.2,
            usageCount = 0,
            createdAt = 1L
        )
        val logs = listOf(
            BehaviorLogEntity(
                id = "l1",
                runDate = baseDate.toString(),
                behaviorId = activeCare.id,
                loggedAt = 1000L,
                impulseApplied = 1.2
            )
        )

        val behaviors = listOf(activeCare, unusedVice)
        val metrics = PredictiveAnalyticsEngine.computeAllBehaviorMetrics(runs, behaviors, logs)
        val items = PredictiveAnalyticsEngine.buildInsightItems(runs, behaviors, logs, metrics)
            .associateBy { it.behavior.id }

        val careItem = items.getValue(activeCare.id)
        assertTrue(careItem.isProvisional)
        assertFalse(careItem.isThresholdMet)
        assertTrue(careItem.scoreSourceLabel.contains("PROVISIONAL", ignoreCase = true))
        assertTrue(careItem.displayScore > 0.0)

        val viceItem = items.getValue(unusedVice.id)
        assertTrue(viceItem.isProvisional)
        assertFalse(viceItem.isThresholdMet)
        assertTrue(viceItem.scoreSourceLabel.contains("PROVISIONAL", ignoreCase = true))
        assertEquals(-0.30, viceItem.displayScore, 1e-6)
    }

    @Test
    fun regionalMapGenerator_placesContiguousDirectionalTiles() {
        val tiles = mutableListOf(SeedData.initialCastleOriginTile())
        val rng = Random(123L)
        val modalities = listOf(EnergyModality.ICE, EnergyModality.FIRE, EnergyModality.CENTERED)

        for (day in 1..15) {
            val modality = modalities[day % modalities.size]
            val next = RegionalMapGenerator.uncoverNextTile(
                existingTiles = tiles,
                modality = modality,
                unlockedOnDate = "2026-11-${day.toString().padStart(2, '0')}",
                random = rng
            )
            // Must not overlap existing coordinates
            assertTrue(tiles.none { it.gridX == next.gridX && it.gridY == next.gridY })
            // Must be orthogonally adjacent to at least one existing tile
            val hasAdjacent = tiles.any {
                (abs(it.gridX - next.gridX) + abs(it.gridY - next.gridY)) == 1
            }
            assertTrue("Tile (${next.gridX}, ${next.gridY}) is not adjacent", hasAdjacent)
            tiles.add(next)
        }
    }

    @Test
    fun castleBlueprintShifter_isDeterministicPerDateAndCollisionFree() {
        val rooms = SeedData.initialCastleRooms()
        val bpA1 = CastleBlueprintShifter.generateBlueprintForDate("2026-11-14", rooms)
        val bpA2 = CastleBlueprintShifter.generateBlueprintForDate("2026-11-14", rooms)
        val bpB = CastleBlueprintShifter.generateBlueprintForDate("2026-11-15", rooms)

        assertEquals(14, bpA1.columns)
        assertEquals(12, bpA1.rows)
        assertEquals(bpA1.rooms.map { it.shiftedX to it.rowFromTop }, bpA2.rooms.map { it.shiftedX to it.rowFromTop })
        assertNotEquals(bpA1.rooms.map { it.shiftedX }, bpB.rooms.map { it.shiftedX })
        assertTrue("Expected connective SotN castle hallways/rooms", bpA1.connectiveRooms.isNotEmpty())
        assertTrue("Expected doorway cutouts between connected sections", bpA1.doorways.isNotEmpty())

        // Verify zero cell collisions across all selectable chambers and connective rooms
        val occupiedCells = mutableSetOf<Pair<Int, Int>>()
        bpA1.rooms.forEach { sr ->
            for (dy in 0 until sr.heightCells) {
                for (dx in 0 until sr.widthCells) {
                    val cell = (sr.shiftedX + dx) to (sr.rowFromTop + dy)
                    assertTrue("Collision on chamber cell $cell", occupiedCells.add(cell))
                }
            }
        }
        bpA1.connectiveRooms.forEach { conn ->
            for (dy in 0 until conn.heightCells) {
                for (dx in 0 until conn.widthCells) {
                    val cell = (conn.x + dx) to (conn.y + dy)
                    assertTrue("Collision on connective cell $cell", occupiedCells.add(cell))
                }
            }
        }
    }

    @Test
    fun awakeningMontage_scalesDurationAndDirectionByTier() {
        assertEquals("ASCEND", CastleTierInfo.actionVerbForTier(0))
        assertEquals("ASCEND", CastleTierInfo.actionVerbForTier(1))
        assertEquals("ASCEND", CastleTierInfo.actionVerbForTier(2))
        assertEquals("WALK", CastleTierInfo.actionVerbForTier(3))
        assertEquals("DESCEND", CastleTierInfo.actionVerbForTier(4))
        assertEquals("DESCEND", CastleTierInfo.actionVerbForTier(5))

        val d0 = CastleTierInfo.montageDurationSecondsForTier(0)
        val d1 = CastleTierInfo.montageDurationSecondsForTier(1)
        val d2 = CastleTierInfo.montageDurationSecondsForTier(2)
        val d3 = CastleTierInfo.montageDurationSecondsForTier(3)
        val d4 = CastleTierInfo.montageDurationSecondsForTier(4)
        val d5 = CastleTierInfo.montageDurationSecondsForTier(5)

        assertTrue(d3 in 30.0f..45.0f)
        assertTrue(d0 in 30.0f..46.0f)
        assertTrue(d0 > d1 && d1 > d2 && d2 > d3)
        assertTrue(d5 > d4 && d4 > d3)

        val tier0Stages = CastleTierInfo.stageSpecsForTier(0)
        assertEquals(5, tier0Stages.size)
        assertEquals(AwakeningStageVisual.SUITE_DOOR_OPENING, tier0Stages[0])
        assertEquals(AwakeningStageVisual.DANK_CLIFFS_CLIMB, tier0Stages[1])
        assertEquals(AwakeningStageVisual.ENDLESS_STAIRS_ASCENT, tier0Stages[2])
        assertEquals(AwakeningStageVisual.COURTYARD_GATEHOUSE, tier0Stages.last())

        val tier3Stages = CastleTierInfo.stageSpecsForTier(3)
        assertEquals(3, tier3Stages.size)
        assertEquals(AwakeningStageVisual.SUITE_DOOR_OPENING, tier3Stages[0])
        assertEquals(AwakeningStageVisual.CLOISTER_SUNBEAMS_WALK, tier3Stages[1])
        assertEquals(AwakeningStageVisual.COURTYARD_GATEHOUSE, tier3Stages.last())

        val tier5Stages = CastleTierInfo.stageSpecsForTier(5)
        assertEquals(5, tier5Stages.size)
        assertEquals(AwakeningStageVisual.SUITE_DOOR_OPENING, tier5Stages[0])
        assertEquals(AwakeningStageVisual.GOLDEN_CLOUDS_DRIFT, tier5Stages[1])
        assertEquals(AwakeningStageVisual.SUNRISE_STAIRCASE_PAUSE, tier5Stages[2])
        assertEquals(AwakeningStageVisual.COURTYARD_GATEHOUSE, tier5Stages.last())

        val startStage = CastleTierInfo.resolveMontageStage(5, 0.05f)
        assertEquals(AwakeningStageVisual.SUITE_DOOR_OPENING, startStage.visual)
        assertEquals(1, startStage.stageIndex)
        assertEquals(5, startStage.totalStages)

        val endStage = CastleTierInfo.resolveMontageStage(5, 0.99f)
        assertEquals(AwakeningStageVisual.COURTYARD_GATEHOUSE, endStage.visual)
        assertEquals(5, endStage.stageIndex)

        assertEquals("0★ Depths", CastleTierInfo.shortSectorLabel(0))
        assertEquals("5★ Spire", CastleTierInfo.shortSectorLabel(5))
        assertEquals(1, CastleTierInfo.suggestedTierForRestedness(0))
        assertEquals(5, CastleTierInfo.suggestedTierForRestedness(5))
        assertTrue(CastleTierInfo.doorwayWhisperForRestedness(1).contains("subterranean"))
        assertTrue(CastleTierInfo.doorwayWhisperForRestedness(5).contains("sunrise"))
    }

    @Test
    fun avatarScreenX_progressesRightWithMomentumAndLeftWhenLow() {
        val lowX = MomentumPhysicsEngine.computeAvatarScreenX(MomentumPhysicsEngine.V_MIN)
        val midX = MomentumPhysicsEngine.computeAvatarScreenX(
            (MomentumPhysicsEngine.V_MIN + MomentumPhysicsEngine.V_MAX) / 2.0
        )
        val highX = MomentumPhysicsEngine.computeAvatarScreenX(MomentumPhysicsEngine.V_MAX)

        assertEquals(36f, lowX, 0.01f)
        assertEquals(252f, highX, 0.01f)
        assertTrue(midX > lowX && highX > midX)
    }
}
