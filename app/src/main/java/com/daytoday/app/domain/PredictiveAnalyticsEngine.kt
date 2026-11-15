package com.daytoday.app.domain

import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.data.local.BehaviorLogEntity
import com.daytoday.app.data.local.BehaviorPredictiveMetricEntity
import com.daytoday.app.data.local.DailyRunEntity
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.math.sqrt

object PredictiveAnalyticsEngine {

    const val MIN_DAYS_FOR_SCORE = 5

    private const val W_RESTEDNESS = 0.40
    private const val W_TIER = 0.25
    private const val W_MODALITY = 0.20
    private const val W_INTENSITY = 0.15

    private const val W_LAG_1 = 0.50
    private const val W_LAG_2 = 0.35
    private const val W_LAG_3 = 0.15

    /**
     * Section 7.3 Composite Morning State Index S_t in [-1.0, +1.0]:
     * S_t = 0.40*((R_t - 3)/2) + 0.25*((Tier_t - 2.5)/2.5) + 0.20*M_val(M_t) - 0.15*((I_t - 1)/4)
     */
    fun computeMorningStateIndex(run: DailyRunEntity): Double? {
        val restedness = run.restednessRating ?: return null
        val modalityCode = run.energyModality ?: return null
        val modalityVal = EnergyModality.fromCode(modalityCode).analyticsValue
        val tier = run.startingTier.coerceIn(0, 5)
        val intensity = run.energyStrength.coerceIn(1, 5)

        val score = W_RESTEDNESS * ((restedness - 3.0) / 2.0) +
            W_TIER * ((tier - 2.5) / 2.5) +
            W_MODALITY * modalityVal -
            W_INTENSITY * ((intensity - 1.0) / 4.0)

        return score.coerceIn(-1.0, 1.0)
    }

    /**
     * Evaluates point-biserial correlation across T+1, T+2, and T+3 lags for every behavior.
     */
    fun computeAllBehaviorMetrics(
        runs: List<DailyRunEntity>,
        behaviors: List<BehaviorEntity>,
        logs: List<BehaviorLogEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<BehaviorPredictiveMetricEntity> {
        val runByDate = runs.associateBy { it.date }
        val stateByDate = runs.mapNotNull { run ->
            computeMorningStateIndex(run)?.let { run.date to it }
        }.toMap()

        val logsByDateAndBehavior = logs.groupBy { it.runDate }
            .mapValues { (_, dayLogs) -> dayLogs.map { it.behaviorId }.toSet() }

        val sortedDates = runByDate.keys.mapNotNull { dateStr ->
            runCatching { LocalDate.parse(dateStr) }.getOrNull()
        }.sorted()

        return behaviors.map { behavior ->
            val lag1Pairs = mutableListOf<Pair<Double, Double>>()
            val lag2Pairs = mutableListOf<Pair<Double, Double>>()
            val lag3Pairs = mutableListOf<Pair<Double, Double>>()

            for (date in sortedDates) {
                val dateStr = date.toString()
                val present = if (logsByDateAndBehavior[dateStr]?.contains(behavior.id) == true) 1.0 else 0.0

                stateByDate[date.plusDays(1).toString()]?.let { s1 -> lag1Pairs.add(present to s1) }
                stateByDate[date.plusDays(2).toString()]?.let { s2 -> lag2Pairs.add(present to s2) }
                stateByDate[date.plusDays(3).toString()]?.let { s3 -> lag3Pairs.add(present to s3) }
            }

            val r1 = pointBiserialCorrelation(lag1Pairs)
            val r2 = pointBiserialCorrelation(lag2Pairs)
            val r3 = pointBiserialCorrelation(lag3Pairs)
            val composite = (W_LAG_1 * r1) + (W_LAG_2 * r2) + (W_LAG_3 * r3)

            BehaviorPredictiveMetricEntity(
                behaviorId = behavior.id,
                lag1Correlation = r1,
                lag2Correlation = r2,
                lag3Correlation = r3,
                compositeValue = composite,
                sampleSize = lag1Pairs.size,
                updatedAt = nowMillis
            )
        }
    }

    /**
     * Generates rich UI insight summaries with 5-day minimum threshold and co-occurrence callouts.
     */
    fun buildInsightItems(
        runs: List<DailyRunEntity>,
        behaviors: List<BehaviorEntity>,
        logs: List<BehaviorLogEntity>,
        metrics: List<BehaviorPredictiveMetricEntity>
    ): List<BehaviorInsightItem> {
        val metricById = metrics.associateBy { it.behaviorId }
        val runByDate = runs.associateBy { it.date }
        val stateByDate = runs.mapNotNull { run ->
            computeMorningStateIndex(run)?.let { run.date to it }
        }.toMap()
        val datesWithBehavior = logs.groupBy { it.behaviorId }
            .mapValues { (_, list) -> list.map { it.runDate }.toSet() }

        return behaviors.map { behavior ->
            val metric = metricById[behavior.id]
            val loggedDates = datesWithBehavior[behavior.id].orEmpty()
            val pairedDaysCount = metric?.sampleSize ?: 0
            val isReady = pairedDaysCount >= MIN_DAYS_FOR_SCORE && loggedDates.isNotEmpty()

            // Calculate 48-hour positive/centered follow-through rate
            var followOpportunities = 0
            var positiveFollows = 0
            for (dateStr in loggedDates) {
                val baseDate = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: continue
                val d1 = baseDate.plusDays(1).toString()
                val d2 = baseDate.plusDays(2).toString()
                val s1 = stateByDate[d1]
                val s2 = stateByDate[d2]
                val r1Centered = runByDate[d1]?.energyModality == EnergyModality.CENTERED.code
                val r2Centered = runByDate[d2]?.energyModality == EnergyModality.CENTERED.code
                if (s1 != null || s2 != null) {
                    followOpportunities++
                    if ((s1 != null && s1 > 0.05) || (s2 != null && s2 > 0.05) || r1Centered || r2Centered) {
                        positiveFollows++
                    }
                }
            }

            val followRate = if (followOpportunities > 0) {
                ((positiveFollows.toDouble() / followOpportunities) * 100.0).roundToInt()
            } else {
                0
            }

            val baselineEstimate = (behavior.baseWeight * 0.25).coerceIn(-1.0, 1.0)
            val hasSufficientLagCorrelation = pairedDaysCount >= 2 &&
                loggedDates.isNotEmpty() &&
                metric != null &&
                kotlin.math.abs(metric.compositeValue) > 1e-6

            val (displayScore, scoreLabel) = when {
                isReady && metric != null -> metric.compositeValue to "CONFIRMED ($pairedDaysCount+ days)"
                hasSufficientLagCorrelation && metric != null ->
                    metric.compositeValue to "PROVISIONAL ($pairedDaysCount/$MIN_DAYS_FOR_SCORE days)"
                else -> baselineEstimate to if (loggedDates.isEmpty()) {
                    "PROVISIONAL (Baseline • 0 uses)"
                } else {
                    "PROVISIONAL ($pairedDaysCount/$MIN_DAYS_FOR_SCORE days • ${behavior.usageCount} uses)"
                }
            }

            val callout = when {
                loggedDates.isEmpty() ->
                    "Provisional baseline estimate from category weight (${String.format("%+.2f", baselineEstimate)}). Log during runs to measure personal T+1..T+3 impact."
                !isReady ->
                    "Provisional score ($pairedDaysCount/$MIN_DAYS_FOR_SCORE paired days observed, ${behavior.usageCount} uses). Confidence locks in after 5 paired days."
                followOpportunities > 0 && (metric?.compositeValue ?: 0.0) >= 0.15 ->
                    "Logging '${behavior.title}' precedes rested/centered mornings $followRate% of the time within 48h."
                followOpportunities > 0 && (metric?.compositeValue ?: 0.0) <= -0.15 ->
                    "Warning signal: frequently precedes lower-tier or restless mornings within 24–72h."
                else -> "Steady neutral impact observed across $pairedDaysCount paired days."
            }

            BehaviorInsightItem(
                behavior = behavior,
                metric = metric,
                isThresholdMet = isReady,
                isProvisional = !isReady,
                displayScore = displayScore,
                scoreSourceLabel = scoreLabel,
                daysObserved = pairedDaysCount,
                minimumDaysRequired = MIN_DAYS_FOR_SCORE,
                positiveFollowRatePercent = followRate,
                patternCallout = callout
            )
        }.sortedWith(
            compareByDescending<BehaviorInsightItem> { it.isThresholdMet }
                .thenByDescending { it.behavior.usageCount > 0 }
                .thenByDescending { it.displayScore }
                .thenByDescending { it.behavior.usageCount }
        )
    }

    /**
     * Standard Pearson / point-biserial correlation for pairs (x in {0,1}, y in [-1, 1]).
     */
    fun pointBiserialCorrelation(pairs: List<Pair<Double, Double>>): Double {
        if (pairs.size < 2) return 0.0
        val n = pairs.size.toDouble()
        val meanX = pairs.sumOf { it.first } / n
        val meanY = pairs.sumOf { it.second } / n

        var num = 0.0
        var sumSqX = 0.0
        var sumSqY = 0.0

        for ((x, y) in pairs) {
            val dx = x - meanX
            val dy = y - meanY
            num += dx * dy
            sumSqX += dx * dx
            sumSqY += dy * dy
        }

        val denom = sqrt(sumSqX * sumSqY)
        if (denom <= 1e-9) return 0.0
        return (num / denom).coerceIn(-1.0, 1.0)
    }
}
