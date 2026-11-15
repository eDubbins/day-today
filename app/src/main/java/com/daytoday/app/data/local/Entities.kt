package com.daytoday.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "daily_runs")
data class DailyRunEntity(
    @PrimaryKey
    val date: String, // ISO-8601 YYYY-MM-DD
    @ColumnInfo(name = "dawn_timestamp")
    val dawnTimestamp: Long? = null,
    @ColumnInfo(name = "restedness_rating")
    val restednessRating: Int? = null, // 1 to 5
    @ColumnInfo(name = "energy_modality")
    val energyModality: String? = null, // 'ICE', 'FIRE', 'CENTERED'
    @ColumnInfo(name = "energy_strength")
    val energyStrength: Int = 3, // 1 to 5
    @ColumnInfo(name = "starting_tier")
    val startingTier: Int = 3, // 0 to 5
    @ColumnInfo(name = "starting_room_id")
    val startingRoomId: String? = null,
    @ColumnInfo(name = "explored_tile_id")
    val exploredTileId: String? = null,
    @ColumnInfo(name = "return_home_timestamp")
    val returnHomeTimestamp: Long? = null,
    @ColumnInfo(name = "total_distance")
    val totalDistance: Double = 0.0,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Int = 0, // 0 = Active, 1 = Returned Home
    @ColumnInfo(name = "auto_closed")
    val autoClosed: Int = 0, // 1 if sealed by 4:00 AM fail-safe
    @ColumnInfo(name = "sleep_notes")
    val sleepNotes: String? = null
)

@Entity(tableName = "castle_rooms")
data class CastleRoomEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val tier: Int, // 0 to 5
    @ColumnInfo(name = "wing_name")
    val wingName: String,
    @ColumnInfo(name = "map_x")
    val mapX: Int,
    @ColumnInfo(name = "map_y")
    val mapY: Int,
    val description: String? = null
)

@Entity(
    tableName = "regional_map_tiles",
    indices = [
        Index(value = ["grid_x", "grid_y"], unique = true),
        Index(value = ["unlocked_on_date"])
    ]
)
data class RegionalMapTileEntity(
    @PrimaryKey
    val id: String, // e.g., 'tile_x_y'
    @ColumnInfo(name = "grid_x")
    val gridX: Int,
    @ColumnInfo(name = "grid_y")
    val gridY: Int,
    @ColumnInfo(name = "biome_type")
    val biomeType: String, // 'CASTLE', 'TUNDRA', 'DESERT', 'FOREST'
    @ColumnInfo(name = "unlocked_on_date")
    val unlockedOnDate: String,
    @ColumnInfo(name = "has_poi")
    val hasPoi: Int = 0,
    @ColumnInfo(name = "poi_id")
    val poiId: String? = null,
    @ColumnInfo(name = "poi_title")
    val poiTitle: String? = null
)

@Entity(tableName = "behaviors")
data class BehaviorEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val category: String, // 'SELF_CARE', 'EXECUTION', 'PLAY', 'VICE'
    @ColumnInfo(name = "base_weight")
    val baseWeight: Double = 1.0,
    @ColumnInfo(name = "usage_count")
    val usageCount: Int = 0,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

@Entity(
    tableName = "behavior_logs",
    foreignKeys = [
        ForeignKey(
            entity = DailyRunEntity::class,
            parentColumns = ["date"],
            childColumns = ["run_date"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BehaviorEntity::class,
            parentColumns = ["id"],
            childColumns = ["behavior_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["run_date"]),
        Index(value = ["behavior_id"]),
        Index(value = ["logged_at"])
    ]
)
data class BehaviorLogEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "run_date")
    val runDate: String,
    @ColumnInfo(name = "behavior_id")
    val behaviorId: String,
    @ColumnInfo(name = "logged_at")
    val loggedAt: Long,
    @ColumnInfo(name = "impulse_applied")
    val impulseApplied: Double
)

@Entity(
    tableName = "behavior_predictive_metrics",
    foreignKeys = [
        ForeignKey(
            entity = BehaviorEntity::class,
            parentColumns = ["id"],
            childColumns = ["behavior_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BehaviorPredictiveMetricEntity(
    @PrimaryKey
    @ColumnInfo(name = "behavior_id")
    val behaviorId: String,
    @ColumnInfo(name = "lag1_correlation")
    val lag1Correlation: Double = 0.0,
    @ColumnInfo(name = "lag2_correlation")
    val lag2Correlation: Double = 0.0,
    @ColumnInfo(name = "lag3_correlation")
    val lag3Correlation: Double = 0.0,
    @ColumnInfo(name = "composite_value")
    val compositeValue: Double = 0.0,
    @ColumnInfo(name = "sample_size")
    val sampleSize: Int = 0,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
