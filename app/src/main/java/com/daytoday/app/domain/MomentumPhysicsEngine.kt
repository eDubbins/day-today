package com.daytoday.app.domain

import java.time.LocalTime
import kotlin.math.max
import kotlin.math.min

data class ImpulseResult(
    val newVelocity: Double,
    val impulseApplied: Double,
    val distanceGain: Double,
    val recoveryBoostTriggered: Boolean,
    val stabilizationTriggered: Boolean
)

object MomentumPhysicsEngine {

    const val V_MIN: Double = 1.0
    const val V_MAX: Double = 5.0
    const val RECOVERY_THRESHOLD_RATIO: Double = 1.2
    const val RECOVERY_MULTIPLIER: Double = 1.5

    /**
     * Temporal Momentum Multiplier (T_mult) per Section 2.1:
     * - Pre-8:00 AM: 1.0
     * - 8:00 AM - 10:00 AM: Linear decay 1.0 -> 0.5
     * - 10:00 AM - 12:00 PM: Linear decay 0.5 -> 0.1
     * - Post-12:00 PM: 0.0
     */
    fun computeTemporalMultiplier(time: LocalTime): Double {
        val minuteOfDay = time.hour * 60 + time.minute + (time.second / 60.0)
        return when {
            minuteOfDay < 8 * 60 -> 1.0
            minuteOfDay < 10 * 60 -> {
                val fraction = (minuteOfDay - 8 * 60) / 120.0
                1.0 - (0.5 * fraction)
            }
            minuteOfDay < 12 * 60 -> {
                val fraction = (minuteOfDay - 10 * 60) / 120.0
                0.5 - (0.4 * fraction)
            }
            else -> 0.0
        }
    }

    /**
     * Computes Initial Run Velocity V_0 scaled by T_mult, always >= V_MIN.
     */
    fun computeInitialVelocity(
        checkInTime: LocalTime,
        startingTier: Int
    ): Double {
        val tMult = computeTemporalMultiplier(checkInTime)
        val tierFactor = 1.4 + (startingTier.coerceIn(0, 5) * 0.18)
        return (V_MIN + (tMult * tierFactor)).coerceIn(V_MIN, V_MAX)
    }

    /**
     * Computes the initial departure distance (3.6 to 6.6 miles) upon leaving the castle gates.
     */
    fun computeInitialDistance(
        checkInTime: LocalTime,
        startingTier: Int
    ): Double {
        val tMult = computeTemporalMultiplier(checkInTime)
        return 3.6 + (startingTier.coerceIn(0, 5) * 0.4) + (tMult * 1.0)
    }

    /**
     * Applies a logged behavior's kinetic impulse or vice drag to current velocity.
     */
    fun applyBehaviorImpulse(
        currentVelocity: Double,
        category: BehaviorCategory,
        baseWeight: Double,
        modality: EnergyModality
    ): ImpulseResult {
        var effectiveWeight = baseWeight
        var recoveryBoost = false
        var stabilization = false

        when (modality) {
            EnergyModality.ICE -> {
                // Micro-task sensitivity boost: small maintenance and self-care yield 1.35x impulse
                if (effectiveWeight > 0 &&
                    (category == BehaviorCategory.SELF_CARE ||
                        (category == BehaviorCategory.EXECUTION && baseWeight <= 1.15))
                ) {
                    effectiveWeight *= 1.35
                }
            }
            EnergyModality.FIRE -> {
                // Velocity builds rapidly, and grounding tasks stabilize volatility
                if (effectiveWeight > 0) {
                    effectiveWeight *= 1.2
                    if (category == BehaviorCategory.SELF_CARE || category == BehaviorCategory.EXECUTION) {
                        stabilization = true
                    }
                }
            }
            EnergyModality.CENTERED -> {
                // Balanced linear baseline
            }
        }

        // Section 4.2: Self-Care Recovery Multiplier when V(t) <= 1.2 * V_min
        if (effectiveWeight > 0 &&
            category == BehaviorCategory.SELF_CARE &&
            currentVelocity <= (V_MIN * RECOVERY_THRESHOLD_RATIO)
        ) {
            effectiveWeight *= RECOVERY_MULTIPLIER
            recoveryBoost = true
        }

        val velocityDelta = effectiveWeight * 0.55
        val newVelocity = (currentVelocity + velocityDelta).coerceIn(V_MIN, V_MAX)
        val distanceGain = if (effectiveWeight > 0) {
            effectiveWeight * (0.78 + (newVelocity * 0.18))
        } else {
            0.0
        }

        return ImpulseResult(
            newVelocity = newVelocity,
            impulseApplied = effectiveWeight,
            distanceGain = distanceGain,
            recoveryBoostTriggered = recoveryBoost,
            stabilizationTriggered = stabilization
        )
    }

    /**
     * Smoothly decays velocity back toward V_MIN over elapsed dtSeconds.
     * Vices steepen decay temporarily; grounding on Fiery runs smooths volatility.
     */
    fun stepVelocityDecay(
        currentVelocity: Double,
        dtSeconds: Float,
        modality: EnergyModality,
        viceDragActive: Boolean,
        fireStabilized: Boolean
    ): Double {
        if (currentVelocity <= V_MIN) return V_MIN
        val baseDecayPerSec = when (modality) {
            EnergyModality.CENTERED -> 0.0030
            EnergyModality.ICE -> 0.0038
            EnergyModality.FIRE -> if (fireStabilized) 0.0028 else 0.0055
        }
        val dragMultiplier = if (viceDragActive) 2.2 else 1.0
        val decayed = currentVelocity - (baseDecayPerSec * dragMultiplier * dtSeconds)
        return max(V_MIN, min(V_MAX, decayed))
    }

    /**
     * Computes gentle passive cruising distance per frame without runaway accumulation.
     */
    fun distanceDeltaForFrame(velocity: Double, dtSeconds: Float): Double {
        return velocity * dtSeconds * 0.00045
    }

    /**
     * Maps current momentum velocity [V_MIN, V_MAX] to horizontal avatar X coordinate
     * on the virtual viewport so high momentum advances right and low momentum falls left.
     */
    fun computeAvatarScreenX(
        velocity: Double,
        minX: Float = 36f,
        maxX: Float = 252f
    ): Float {
        val fraction = ((velocity - V_MIN) / (V_MAX - V_MIN))
            .toFloat()
            .coerceIn(0f, 1f)
        return minX + fraction * (maxX - minX)
    }
}
