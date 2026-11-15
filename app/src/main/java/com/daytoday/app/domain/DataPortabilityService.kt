package com.daytoday.app.domain

import com.daytoday.app.data.local.BehaviorEntity
import com.daytoday.app.data.local.BehaviorLogEntity
import com.daytoday.app.data.local.BehaviorPredictiveMetricEntity
import com.daytoday.app.data.local.DailyRunEntity
import com.daytoday.app.data.local.RegionalMapTileEntity
import org.json.JSONArray
import org.json.JSONObject

data class DayTodayBackupSnapshot(
    val runs: List<DailyRunEntity>,
    val behaviors: List<BehaviorEntity>,
    val logs: List<BehaviorLogEntity>,
    val tiles: List<RegionalMapTileEntity>,
    val metrics: List<BehaviorPredictiveMetricEntity>
)

object DataPortabilityService {

    const val SCHEMA_VERSION = 1

    fun exportToJson(
        snapshot: DayTodayBackupSnapshot,
        exportedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject().apply {
            put("app", "DayToday")
            put("schema_version", SCHEMA_VERSION)
            put("exported_at", exportedAtMillis)
        }

        val runsArr = JSONArray()
        snapshot.runs.forEach { r ->
            runsArr.put(
                JSONObject().apply {
                    put("date", r.date)
                    put("dawn_timestamp", r.dawnTimestamp ?: JSONObject.NULL)
                    put("restedness_rating", r.restednessRating ?: JSONObject.NULL)
                    put("energy_modality", r.energyModality ?: JSONObject.NULL)
                    put("energy_strength", r.energyStrength)
                    put("starting_tier", r.startingTier)
                    put("starting_room_id", r.startingRoomId ?: JSONObject.NULL)
                    put("explored_tile_id", r.exploredTileId ?: JSONObject.NULL)
                    put("return_home_timestamp", r.returnHomeTimestamp ?: JSONObject.NULL)
                    put("total_distance", r.totalDistance)
                    put("is_completed", r.isCompleted)
                    put("auto_closed", r.autoClosed)
                    put("sleep_notes", r.sleepNotes ?: JSONObject.NULL)
                }
            )
        }
        root.put("daily_runs", runsArr)

        val behaviorsArr = JSONArray()
        snapshot.behaviors.forEach { b ->
            behaviorsArr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("category", b.category)
                    put("base_weight", b.baseWeight)
                    put("usage_count", b.usageCount)
                    put("created_at", b.createdAt)
                }
            )
        }
        root.put("behaviors", behaviorsArr)

        val logsArr = JSONArray()
        snapshot.logs.forEach { l ->
            logsArr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("run_date", l.runDate)
                    put("behavior_id", l.behaviorId)
                    put("logged_at", l.loggedAt)
                    put("impulse_applied", l.impulseApplied)
                }
            )
        }
        root.put("behavior_logs", logsArr)

        val tilesArr = JSONArray()
        snapshot.tiles.forEach { t ->
            tilesArr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("grid_x", t.gridX)
                    put("grid_y", t.gridY)
                    put("biome_type", t.biomeType)
                    put("unlocked_on_date", t.unlockedOnDate)
                    put("has_poi", t.hasPoi)
                    put("poi_id", t.poiId ?: JSONObject.NULL)
                    put("poi_title", t.poiTitle ?: JSONObject.NULL)
                }
            )
        }
        root.put("regional_map_tiles", tilesArr)

        val metricsArr = JSONArray()
        snapshot.metrics.forEach { m ->
            metricsArr.put(
                JSONObject().apply {
                    put("behavior_id", m.behaviorId)
                    put("lag1_correlation", m.lag1Correlation)
                    put("lag2_correlation", m.lag2Correlation)
                    put("lag3_correlation", m.lag3Correlation)
                    put("composite_value", m.compositeValue)
                    put("sample_size", m.sampleSize)
                    put("updated_at", m.updatedAt)
                }
            )
        }
        root.put("behavior_predictive_metrics", metricsArr)

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): DayTodayBackupSnapshot {
        val root = JSONObject(jsonString)

        val runs = mutableListOf<DailyRunEntity>()
        val runsArr = root.optJSONArray("daily_runs") ?: JSONArray()
        for (i in 0 until runsArr.length()) {
            val o = runsArr.getJSONObject(i)
            runs.add(
                DailyRunEntity(
                    date = o.getString("date"),
                    dawnTimestamp = o.optLongOrNull("dawn_timestamp"),
                    restednessRating = o.optIntOrNull("restedness_rating"),
                    energyModality = o.optStringOrNull("energy_modality"),
                    energyStrength = o.optInt("energy_strength", 3),
                    startingTier = o.optInt("starting_tier", 3),
                    startingRoomId = o.optStringOrNull("starting_room_id"),
                    exploredTileId = o.optStringOrNull("explored_tile_id"),
                    returnHomeTimestamp = o.optLongOrNull("return_home_timestamp"),
                    totalDistance = o.optDouble("total_distance", 0.0),
                    isCompleted = o.optInt("is_completed", 0),
                    autoClosed = o.optInt("auto_closed", 0),
                    sleepNotes = o.optStringOrNull("sleep_notes")
                )
            )
        }

        val behaviors = mutableListOf<BehaviorEntity>()
        val behaviorsArr = root.optJSONArray("behaviors") ?: JSONArray()
        for (i in 0 until behaviorsArr.length()) {
            val o = behaviorsArr.getJSONObject(i)
            behaviors.add(
                BehaviorEntity(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    category = o.getString("category"),
                    baseWeight = o.optDouble("base_weight", 1.0),
                    usageCount = o.optInt("usage_count", 0),
                    createdAt = o.optLong("created_at", System.currentTimeMillis())
                )
            )
        }

        val logs = mutableListOf<BehaviorLogEntity>()
        val logsArr = root.optJSONArray("behavior_logs") ?: JSONArray()
        for (i in 0 until logsArr.length()) {
            val o = logsArr.getJSONObject(i)
            logs.add(
                BehaviorLogEntity(
                    id = o.getString("id"),
                    runDate = o.getString("run_date"),
                    behaviorId = o.getString("behavior_id"),
                    loggedAt = o.getLong("logged_at"),
                    impulseApplied = o.getDouble("impulse_applied")
                )
            )
        }

        val tiles = mutableListOf<RegionalMapTileEntity>()
        val tilesArr = root.optJSONArray("regional_map_tiles") ?: JSONArray()
        for (i in 0 until tilesArr.length()) {
            val o = tilesArr.getJSONObject(i)
            tiles.add(
                RegionalMapTileEntity(
                    id = o.getString("id"),
                    gridX = o.getInt("grid_x"),
                    gridY = o.getInt("grid_y"),
                    biomeType = o.getString("biome_type"),
                    unlockedOnDate = o.getString("unlocked_on_date"),
                    hasPoi = o.optInt("has_poi", 0),
                    poiId = o.optStringOrNull("poi_id"),
                    poiTitle = o.optStringOrNull("poi_title")
                )
            )
        }

        val metrics = mutableListOf<BehaviorPredictiveMetricEntity>()
        val metricsArr = root.optJSONArray("behavior_predictive_metrics") ?: JSONArray()
        for (i in 0 until metricsArr.length()) {
            val o = metricsArr.getJSONObject(i)
            metrics.add(
                BehaviorPredictiveMetricEntity(
                    behaviorId = o.getString("behavior_id"),
                    lag1Correlation = o.optDouble("lag1_correlation", 0.0),
                    lag2Correlation = o.optDouble("lag2_correlation", 0.0),
                    lag3Correlation = o.optDouble("lag3_correlation", 0.0),
                    compositeValue = o.optDouble("composite_value", 0.0),
                    sampleSize = o.optInt("sample_size", 0),
                    updatedAt = o.optLong("updated_at", System.currentTimeMillis())
                )
            )
        }

        return DayTodayBackupSnapshot(
            runs = runs,
            behaviors = behaviors,
            logs = logs,
            tiles = tiles,
            metrics = metrics
        )
    }

    fun exportDailyRunsCsv(runs: List<DailyRunEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("date,restedness_rating,energy_modality,energy_strength,starting_tier,starting_room_id,explored_tile_id,total_distance,is_completed,auto_closed,sleep_notes")
        for (r in runs) {
            sb.appendLine(
                listOf(
                    csvCell(r.date),
                    csvCell(r.restednessRating?.toString().orEmpty()),
                    csvCell(r.energyModality.orEmpty()),
                    csvCell(r.energyStrength.toString()),
                    csvCell(r.startingTier.toString()),
                    csvCell(r.startingRoomId.orEmpty()),
                    csvCell(r.exploredTileId.orEmpty()),
                    csvCell(String.format("%.2f", r.totalDistance)),
                    csvCell(r.isCompleted.toString()),
                    csvCell(r.autoClosed.toString()),
                    csvCell(r.sleepNotes.orEmpty())
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun exportBehaviorLogsCsv(
        logs: List<BehaviorLogEntity>,
        behaviorsById: Map<String, BehaviorEntity>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("log_id,run_date,behavior_id,behavior_title,category,logged_at_epoch_ms,impulse_applied")
        for (l in logs) {
            val behavior = behaviorsById[l.behaviorId]
            sb.appendLine(
                listOf(
                    csvCell(l.id),
                    csvCell(l.runDate),
                    csvCell(l.behaviorId),
                    csvCell(behavior?.title ?: "Unknown"),
                    csvCell(behavior?.category ?: "UNKNOWN"),
                    csvCell(l.loggedAt.toString()),
                    csvCell(String.format("%.3f", l.impulseApplied))
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun csvCell(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

    private fun JSONObject.optIntOrNull(key: String): Int? =
        if (isNull(key)) null else optInt(key)

    private fun JSONObject.optLongOrNull(key: String): Long? =
        if (isNull(key)) null else optLong(key)
}
