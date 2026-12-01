package com.daytoday.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class BehaviorFrequencyRow(
    @ColumnInfo(name = "behavior_id")
    val behaviorId: String,
    @ColumnInfo(name = "recent_count")
    val recentCount: Int
)

data class BehaviorLogWithTitle(
    val id: String,
    @ColumnInfo(name = "run_date")
    val runDate: String,
    @ColumnInfo(name = "behavior_id")
    val behaviorId: String,
    val title: String,
    val category: String,
    @ColumnInfo(name = "logged_at")
    val loggedAt: Long,
    @ColumnInfo(name = "impulse_applied")
    val impulseApplied: Double
)

@Dao
interface DayTodayDao {

    // --- Daily Runs ---
    @Query("SELECT * FROM daily_runs WHERE date = :date LIMIT 1")
    suspend fun getRunByDate(date: String): DailyRunEntity?

    @Query("SELECT * FROM daily_runs WHERE date = :date LIMIT 1")
    fun observeRunByDate(date: String): Flow<DailyRunEntity?>

    @Query("SELECT * FROM daily_runs WHERE is_completed = 0 ORDER BY date DESC")
    suspend fun getActiveRuns(): List<DailyRunEntity>

    @Query("SELECT * FROM daily_runs ORDER BY date ASC")
    suspend fun getAllRunsAsc(): List<DailyRunEntity>

    @Query("SELECT * FROM daily_runs ORDER BY date DESC")
    fun observeAllRunsDesc(): Flow<List<DailyRunEntity>>

    @Upsert
    suspend fun upsertRun(run: DailyRunEntity)

    @Upsert
    suspend fun upsertRuns(runs: List<DailyRunEntity>)

    @Query("UPDATE daily_runs SET total_distance = :distance WHERE date = :date")
    suspend fun updateRunDistance(date: String, distance: Double)

    @Query("UPDATE daily_runs SET sleep_notes = :notes WHERE date = :date")
    suspend fun updateSleepNotes(date: String, notes: String?)

    // --- Castle Rooms ---
    @Query("SELECT * FROM castle_rooms ORDER BY tier DESC, map_x ASC")
    suspend fun getAllCastleRooms(): List<CastleRoomEntity>

    @Query("SELECT * FROM castle_rooms ORDER BY tier DESC, map_x ASC")
    fun observeCastleRooms(): Flow<List<CastleRoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCastleRooms(rooms: List<CastleRoomEntity>)

    // --- Regional Map Tiles ---
    @Query("SELECT * FROM regional_map_tiles ORDER BY unlocked_on_date ASC")
    suspend fun getAllMapTiles(): List<RegionalMapTileEntity>

    @Query("SELECT * FROM regional_map_tiles ORDER BY unlocked_on_date ASC")
    fun observeAllMapTiles(): Flow<List<RegionalMapTileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMapTile(tile: RegionalMapTileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMapTiles(tiles: List<RegionalMapTileEntity>)

    // --- Behaviors ---
    @Query("SELECT * FROM behaviors ORDER BY usage_count DESC, title ASC")
    suspend fun getAllBehaviors(): List<BehaviorEntity>

    @Query("SELECT * FROM behaviors ORDER BY usage_count DESC, title ASC")
    fun observeAllBehaviors(): Flow<List<BehaviorEntity>>

    @Query("SELECT * FROM behaviors WHERE id = :id LIMIT 1")
    suspend fun getBehaviorById(id: String): BehaviorEntity?

    @Upsert
    suspend fun upsertBehavior(behavior: BehaviorEntity)

    @Upsert
    suspend fun upsertBehaviors(behaviors: List<BehaviorEntity>)

    @Query("UPDATE behaviors SET usage_count = usage_count + 1 WHERE id = :behaviorId")
    suspend fun incrementBehaviorUsage(behaviorId: String)

    @Query("UPDATE behaviors SET usage_count = MAX(0, usage_count - 1) WHERE id = :behaviorId")
    suspend fun decrementBehaviorUsage(behaviorId: String)

    @Query("UPDATE behaviors SET usage_count = :usageCount WHERE id = :behaviorId")
    suspend fun setBehaviorUsageCount(behaviorId: String, usageCount: Int)

    @Query("DELETE FROM behavior_logs WHERE behavior_id = :behaviorId")
    suspend fun deleteLogsForBehavior(behaviorId: String)

    @Query("DELETE FROM behavior_predictive_metrics WHERE behavior_id = :behaviorId")
    suspend fun deleteMetricForBehavior(behaviorId: String)

    @Query("DELETE FROM behaviors WHERE id = :behaviorId")
    suspend fun deleteBehaviorById(behaviorId: String)

    @Query("UPDATE behavior_logs SET behavior_id = :targetBehaviorId WHERE behavior_id = :sourceBehaviorId")
    suspend fun reassignBehaviorLogs(sourceBehaviorId: String, targetBehaviorId: String)

    @Query("SELECT COUNT(*) FROM behavior_logs WHERE behavior_id = :behaviorId")
    suspend fun countLogsForBehavior(behaviorId: String): Int

    @Transaction
    suspend fun deleteBehaviorCompletely(behaviorId: String) {
        deleteLogsForBehavior(behaviorId)
        deleteMetricForBehavior(behaviorId)
        deleteBehaviorById(behaviorId)
    }

    @Transaction
    suspend fun mergeBehaviorInto(sourceBehaviorId: String, targetBehaviorId: String) {
        if (sourceBehaviorId == targetBehaviorId) return
        val source = getBehaviorById(sourceBehaviorId) ?: return
        val target = getBehaviorById(targetBehaviorId) ?: return
        reassignBehaviorLogs(sourceBehaviorId, targetBehaviorId)
        val combinedUsage = maxOf(
            source.usageCount + target.usageCount,
            countLogsForBehavior(targetBehaviorId)
        )
        setBehaviorUsageCount(targetBehaviorId, combinedUsage)
        deleteMetricForBehavior(sourceBehaviorId)
        deleteBehaviorById(sourceBehaviorId)
    }

    // --- Behavior Logs ---
    @Query(
        """
        SELECT bl.id, bl.run_date, bl.behavior_id, b.title, b.category, bl.logged_at, bl.impulse_applied
        FROM behavior_logs bl
        INNER JOIN behaviors b ON bl.behavior_id = b.id
        WHERE bl.run_date = :runDate
        ORDER BY bl.logged_at DESC
        """
    )
    fun observeLogsForRun(runDate: String): Flow<List<BehaviorLogWithTitle>>

    @Query("SELECT * FROM behavior_logs ORDER BY logged_at ASC")
    suspend fun getAllBehaviorLogs(): List<BehaviorLogEntity>

    @Query("SELECT * FROM behavior_logs WHERE run_date = :runDate ORDER BY logged_at ASC")
    suspend fun getBehaviorLogsForRun(runDate: String): List<BehaviorLogEntity>

    @Query("SELECT * FROM behavior_logs WHERE run_date = :runDate ORDER BY logged_at DESC LIMIT 1")
    suspend fun getLatestLogOnDate(runDate: String): BehaviorLogEntity?

    @Query(
        "SELECT * FROM behavior_logs WHERE run_date = :runDate AND behavior_id = :behaviorId ORDER BY logged_at DESC LIMIT 1"
    )
    suspend fun getLatestLogForBehaviorOnDate(runDate: String, behaviorId: String): BehaviorLogEntity?

    @Query("SELECT * FROM behavior_logs WHERE run_date = :runDate AND behavior_id = :behaviorId ORDER BY logged_at DESC")
    suspend fun getLogsForBehaviorOnDate(runDate: String, behaviorId: String): List<BehaviorLogEntity>

    @Query("DELETE FROM behavior_logs WHERE run_date = :runDate AND behavior_id = :behaviorId")
    suspend fun deleteLogsForBehaviorOnDate(runDate: String, behaviorId: String)

    @Query("DELETE FROM behavior_logs WHERE id = :logId")
    suspend fun deleteBehaviorLogById(logId: String)

    @Transaction
    suspend fun removeAllLogsForBehaviorOnDate(runDate: String, behaviorId: String): List<BehaviorLogEntity> {
        val logs = getLogsForBehaviorOnDate(runDate, behaviorId)
        if (logs.isEmpty()) return emptyList()
        deleteLogsForBehaviorOnDate(runDate, behaviorId)
        val cur = getBehaviorById(behaviorId)
        if (cur != null) {
            setBehaviorUsageCount(behaviorId, (cur.usageCount - logs.size).coerceAtLeast(0))
        }
        return logs
    }

    @Query(
        """
        SELECT behavior_id, COUNT(*) AS recent_count
        FROM behavior_logs
        WHERE logged_at >= :sinceTimestamp
        GROUP BY behavior_id
        ORDER BY recent_count DESC
        """
    )
    fun observeRollingBehaviorFrequency(sinceTimestamp: Long): Flow<List<BehaviorFrequencyRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehaviorLog(log: BehaviorLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehaviorLogs(logs: List<BehaviorLogEntity>)

    // --- Predictive Metrics ---
    @Query("SELECT * FROM behavior_predictive_metrics ORDER BY composite_value DESC")
    fun observeAllPredictiveMetrics(): Flow<List<BehaviorPredictiveMetricEntity>>

    @Query("SELECT * FROM behavior_predictive_metrics")
    suspend fun getAllPredictiveMetrics(): List<BehaviorPredictiveMetricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPredictiveMetrics(metrics: List<BehaviorPredictiveMetricEntity>)

    @Query("DELETE FROM behavior_predictive_metrics")
    suspend fun clearPredictiveMetrics()

    // --- Reset / Restore Helpers ---
    @Query("DELETE FROM behavior_logs")
    suspend fun clearBehaviorLogs()

    @Query("DELETE FROM regional_map_tiles")
    suspend fun clearMapTiles()

    @Query("DELETE FROM daily_runs")
    suspend fun clearDailyRuns()

    @Query("DELETE FROM behaviors")
    suspend fun clearBehaviors()

    @Transaction
    suspend fun restoreFullSnapshot(
        runs: List<DailyRunEntity>,
        behaviors: List<BehaviorEntity>,
        logs: List<BehaviorLogEntity>,
        tiles: List<RegionalMapTileEntity>,
        metrics: List<BehaviorPredictiveMetricEntity>
    ) {
        clearPredictiveMetrics()
        clearBehaviorLogs()
        clearMapTiles()
        clearDailyRuns()
        clearBehaviors()
        upsertBehaviors(behaviors)
        upsertRuns(runs)
        insertBehaviorLogs(logs)
        upsertMapTiles(tiles)
        upsertPredictiveMetrics(metrics)
    }
}
