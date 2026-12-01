package com.daytoday.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DayTodayDao_Impl implements DayTodayDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CastleRoomEntity> __insertionAdapterOfCastleRoomEntity;

  private final EntityInsertionAdapter<RegionalMapTileEntity> __insertionAdapterOfRegionalMapTileEntity;

  private final EntityInsertionAdapter<BehaviorLogEntity> __insertionAdapterOfBehaviorLogEntity;

  private final EntityInsertionAdapter<BehaviorPredictiveMetricEntity> __insertionAdapterOfBehaviorPredictiveMetricEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateRunDistance;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSleepNotes;

  private final SharedSQLiteStatement __preparedStmtOfIncrementBehaviorUsage;

  private final SharedSQLiteStatement __preparedStmtOfDecrementBehaviorUsage;

  private final SharedSQLiteStatement __preparedStmtOfSetBehaviorUsageCount;

  private final SharedSQLiteStatement __preparedStmtOfDeleteLogsForBehavior;

  private final SharedSQLiteStatement __preparedStmtOfDeleteMetricForBehavior;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBehaviorById;

  private final SharedSQLiteStatement __preparedStmtOfReassignBehaviorLogs;

  private final SharedSQLiteStatement __preparedStmtOfDeleteLogsForBehaviorOnDate;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBehaviorLogById;

  private final SharedSQLiteStatement __preparedStmtOfClearPredictiveMetrics;

  private final SharedSQLiteStatement __preparedStmtOfClearBehaviorLogs;

  private final SharedSQLiteStatement __preparedStmtOfClearMapTiles;

  private final SharedSQLiteStatement __preparedStmtOfClearDailyRuns;

  private final SharedSQLiteStatement __preparedStmtOfClearBehaviors;

  private final EntityUpsertionAdapter<DailyRunEntity> __upsertionAdapterOfDailyRunEntity;

  private final EntityUpsertionAdapter<BehaviorEntity> __upsertionAdapterOfBehaviorEntity;

  public DayTodayDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCastleRoomEntity = new EntityInsertionAdapter<CastleRoomEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `castle_rooms` (`id`,`name`,`tier`,`wing_name`,`map_x`,`map_y`,`description`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CastleRoomEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getTier());
        statement.bindString(4, entity.getWingName());
        statement.bindLong(5, entity.getMapX());
        statement.bindLong(6, entity.getMapY());
        if (entity.getDescription() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getDescription());
        }
      }
    };
    this.__insertionAdapterOfRegionalMapTileEntity = new EntityInsertionAdapter<RegionalMapTileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `regional_map_tiles` (`id`,`grid_x`,`grid_y`,`biome_type`,`unlocked_on_date`,`has_poi`,`poi_id`,`poi_title`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RegionalMapTileEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindLong(2, entity.getGridX());
        statement.bindLong(3, entity.getGridY());
        statement.bindString(4, entity.getBiomeType());
        statement.bindString(5, entity.getUnlockedOnDate());
        statement.bindLong(6, entity.getHasPoi());
        if (entity.getPoiId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPoiId());
        }
        if (entity.getPoiTitle() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getPoiTitle());
        }
      }
    };
    this.__insertionAdapterOfBehaviorLogEntity = new EntityInsertionAdapter<BehaviorLogEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `behavior_logs` (`id`,`run_date`,`behavior_id`,`logged_at`,`impulse_applied`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BehaviorLogEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getRunDate());
        statement.bindString(3, entity.getBehaviorId());
        statement.bindLong(4, entity.getLoggedAt());
        statement.bindDouble(5, entity.getImpulseApplied());
      }
    };
    this.__insertionAdapterOfBehaviorPredictiveMetricEntity = new EntityInsertionAdapter<BehaviorPredictiveMetricEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `behavior_predictive_metrics` (`behavior_id`,`lag1_correlation`,`lag2_correlation`,`lag3_correlation`,`composite_value`,`sample_size`,`updated_at`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BehaviorPredictiveMetricEntity entity) {
        statement.bindString(1, entity.getBehaviorId());
        statement.bindDouble(2, entity.getLag1Correlation());
        statement.bindDouble(3, entity.getLag2Correlation());
        statement.bindDouble(4, entity.getLag3Correlation());
        statement.bindDouble(5, entity.getCompositeValue());
        statement.bindLong(6, entity.getSampleSize());
        statement.bindLong(7, entity.getUpdatedAt());
      }
    };
    this.__preparedStmtOfUpdateRunDistance = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE daily_runs SET total_distance = ? WHERE date = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSleepNotes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE daily_runs SET sleep_notes = ? WHERE date = ?";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementBehaviorUsage = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE behaviors SET usage_count = usage_count + 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDecrementBehaviorUsage = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE behaviors SET usage_count = MAX(0, usage_count - 1) WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetBehaviorUsageCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE behaviors SET usage_count = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteLogsForBehavior = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_logs WHERE behavior_id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteMetricForBehavior = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_predictive_metrics WHERE behavior_id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteBehaviorById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behaviors WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfReassignBehaviorLogs = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE behavior_logs SET behavior_id = ? WHERE behavior_id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteLogsForBehaviorOnDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_logs WHERE run_date = ? AND behavior_id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteBehaviorLogById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_logs WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearPredictiveMetrics = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_predictive_metrics";
        return _query;
      }
    };
    this.__preparedStmtOfClearBehaviorLogs = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behavior_logs";
        return _query;
      }
    };
    this.__preparedStmtOfClearMapTiles = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM regional_map_tiles";
        return _query;
      }
    };
    this.__preparedStmtOfClearDailyRuns = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_runs";
        return _query;
      }
    };
    this.__preparedStmtOfClearBehaviors = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM behaviors";
        return _query;
      }
    };
    this.__upsertionAdapterOfDailyRunEntity = new EntityUpsertionAdapter<DailyRunEntity>(new EntityInsertionAdapter<DailyRunEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `daily_runs` (`date`,`dawn_timestamp`,`restedness_rating`,`energy_modality`,`energy_strength`,`starting_tier`,`starting_room_id`,`explored_tile_id`,`return_home_timestamp`,`total_distance`,`is_completed`,`auto_closed`,`sleep_notes`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyRunEntity entity) {
        statement.bindString(1, entity.getDate());
        if (entity.getDawnTimestamp() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getDawnTimestamp());
        }
        if (entity.getRestednessRating() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getRestednessRating());
        }
        if (entity.getEnergyModality() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getEnergyModality());
        }
        statement.bindLong(5, entity.getEnergyStrength());
        statement.bindLong(6, entity.getStartingTier());
        if (entity.getStartingRoomId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getStartingRoomId());
        }
        if (entity.getExploredTileId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getExploredTileId());
        }
        if (entity.getReturnHomeTimestamp() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getReturnHomeTimestamp());
        }
        statement.bindDouble(10, entity.getTotalDistance());
        statement.bindLong(11, entity.isCompleted());
        statement.bindLong(12, entity.getAutoClosed());
        if (entity.getSleepNotes() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getSleepNotes());
        }
      }
    }, new EntityDeletionOrUpdateAdapter<DailyRunEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `daily_runs` SET `date` = ?,`dawn_timestamp` = ?,`restedness_rating` = ?,`energy_modality` = ?,`energy_strength` = ?,`starting_tier` = ?,`starting_room_id` = ?,`explored_tile_id` = ?,`return_home_timestamp` = ?,`total_distance` = ?,`is_completed` = ?,`auto_closed` = ?,`sleep_notes` = ? WHERE `date` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyRunEntity entity) {
        statement.bindString(1, entity.getDate());
        if (entity.getDawnTimestamp() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getDawnTimestamp());
        }
        if (entity.getRestednessRating() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getRestednessRating());
        }
        if (entity.getEnergyModality() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getEnergyModality());
        }
        statement.bindLong(5, entity.getEnergyStrength());
        statement.bindLong(6, entity.getStartingTier());
        if (entity.getStartingRoomId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getStartingRoomId());
        }
        if (entity.getExploredTileId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getExploredTileId());
        }
        if (entity.getReturnHomeTimestamp() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getReturnHomeTimestamp());
        }
        statement.bindDouble(10, entity.getTotalDistance());
        statement.bindLong(11, entity.isCompleted());
        statement.bindLong(12, entity.getAutoClosed());
        if (entity.getSleepNotes() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getSleepNotes());
        }
        statement.bindString(14, entity.getDate());
      }
    });
    this.__upsertionAdapterOfBehaviorEntity = new EntityUpsertionAdapter<BehaviorEntity>(new EntityInsertionAdapter<BehaviorEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `behaviors` (`id`,`title`,`category`,`base_weight`,`usage_count`,`created_at`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BehaviorEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getCategory());
        statement.bindDouble(4, entity.getBaseWeight());
        statement.bindLong(5, entity.getUsageCount());
        statement.bindLong(6, entity.getCreatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<BehaviorEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `behaviors` SET `id` = ?,`title` = ?,`category` = ?,`base_weight` = ?,`usage_count` = ?,`created_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BehaviorEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getCategory());
        statement.bindDouble(4, entity.getBaseWeight());
        statement.bindLong(5, entity.getUsageCount());
        statement.bindLong(6, entity.getCreatedAt());
        statement.bindString(7, entity.getId());
      }
    });
  }

  @Override
  public Object insertCastleRooms(final List<CastleRoomEntity> rooms,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCastleRoomEntity.insert(rooms);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertMapTile(final RegionalMapTileEntity tile,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRegionalMapTileEntity.insert(tile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertMapTiles(final List<RegionalMapTileEntity> tiles,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRegionalMapTileEntity.insert(tiles);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertBehaviorLog(final BehaviorLogEntity log,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBehaviorLogEntity.insert(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertBehaviorLogs(final List<BehaviorLogEntity> logs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBehaviorLogEntity.insert(logs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertPredictiveMetrics(final List<BehaviorPredictiveMetricEntity> metrics,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBehaviorPredictiveMetricEntity.insert(metrics);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBehaviorCompletely(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> DayTodayDao.DefaultImpls.deleteBehaviorCompletely(DayTodayDao_Impl.this, behaviorId, __cont), $completion);
  }

  @Override
  public Object mergeBehaviorInto(final String sourceBehaviorId, final String targetBehaviorId,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> DayTodayDao.DefaultImpls.mergeBehaviorInto(DayTodayDao_Impl.this, sourceBehaviorId, targetBehaviorId, __cont), $completion);
  }

  @Override
  public Object removeAllLogsForBehaviorOnDate(final String runDate, final String behaviorId,
      final Continuation<? super List<BehaviorLogEntity>> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> DayTodayDao.DefaultImpls.removeAllLogsForBehaviorOnDate(DayTodayDao_Impl.this, runDate, behaviorId, __cont), $completion);
  }

  @Override
  public Object restoreFullSnapshot(final List<DailyRunEntity> runs,
      final List<BehaviorEntity> behaviors, final List<BehaviorLogEntity> logs,
      final List<RegionalMapTileEntity> tiles, final List<BehaviorPredictiveMetricEntity> metrics,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> DayTodayDao.DefaultImpls.restoreFullSnapshot(DayTodayDao_Impl.this, runs, behaviors, logs, tiles, metrics, __cont), $completion);
  }

  @Override
  public Object updateRunDistance(final String date, final double distance,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateRunDistance.acquire();
        int _argIndex = 1;
        _stmt.bindDouble(_argIndex, distance);
        _argIndex = 2;
        _stmt.bindString(_argIndex, date);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateRunDistance.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSleepNotes(final String date, final String notes,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSleepNotes.acquire();
        int _argIndex = 1;
        if (notes == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, notes);
        }
        _argIndex = 2;
        _stmt.bindString(_argIndex, date);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateSleepNotes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementBehaviorUsage(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementBehaviorUsage.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementBehaviorUsage.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object decrementBehaviorUsage(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDecrementBehaviorUsage.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDecrementBehaviorUsage.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setBehaviorUsageCount(final String behaviorId, final int usageCount,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetBehaviorUsageCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, usageCount);
        _argIndex = 2;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetBehaviorUsageCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLogsForBehavior(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteLogsForBehavior.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteLogsForBehavior.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteMetricForBehavior(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteMetricForBehavior.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteMetricForBehavior.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBehaviorById(final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBehaviorById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteBehaviorById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object reassignBehaviorLogs(final String sourceBehaviorId, final String targetBehaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfReassignBehaviorLogs.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, targetBehaviorId);
        _argIndex = 2;
        _stmt.bindString(_argIndex, sourceBehaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfReassignBehaviorLogs.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLogsForBehaviorOnDate(final String runDate, final String behaviorId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteLogsForBehaviorOnDate.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, runDate);
        _argIndex = 2;
        _stmt.bindString(_argIndex, behaviorId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteLogsForBehaviorOnDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBehaviorLogById(final String logId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBehaviorLogById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, logId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteBehaviorLogById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearPredictiveMetrics(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearPredictiveMetrics.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearPredictiveMetrics.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearBehaviorLogs(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearBehaviorLogs.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearBehaviorLogs.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearMapTiles(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearMapTiles.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearMapTiles.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearDailyRuns(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearDailyRuns.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearDailyRuns.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearBehaviors(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearBehaviors.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearBehaviors.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRun(final DailyRunEntity run, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfDailyRunEntity.upsert(run);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRuns(final List<DailyRunEntity> runs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfDailyRunEntity.upsert(runs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertBehavior(final BehaviorEntity behavior,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfBehaviorEntity.upsert(behavior);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertBehaviors(final List<BehaviorEntity> behaviors,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfBehaviorEntity.upsert(behaviors);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRunByDate(final String date,
      final Continuation<? super DailyRunEntity> $completion) {
    final String _sql = "SELECT * FROM daily_runs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DailyRunEntity>() {
      @Override
      @Nullable
      public DailyRunEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDawnTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "dawn_timestamp");
          final int _cursorIndexOfRestednessRating = CursorUtil.getColumnIndexOrThrow(_cursor, "restedness_rating");
          final int _cursorIndexOfEnergyModality = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_modality");
          final int _cursorIndexOfEnergyStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_strength");
          final int _cursorIndexOfStartingTier = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_tier");
          final int _cursorIndexOfStartingRoomId = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_room_id");
          final int _cursorIndexOfExploredTileId = CursorUtil.getColumnIndexOrThrow(_cursor, "explored_tile_id");
          final int _cursorIndexOfReturnHomeTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "return_home_timestamp");
          final int _cursorIndexOfTotalDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "total_distance");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfAutoClosed = CursorUtil.getColumnIndexOrThrow(_cursor, "auto_closed");
          final int _cursorIndexOfSleepNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_notes");
          final DailyRunEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final Long _tmpDawnTimestamp;
            if (_cursor.isNull(_cursorIndexOfDawnTimestamp)) {
              _tmpDawnTimestamp = null;
            } else {
              _tmpDawnTimestamp = _cursor.getLong(_cursorIndexOfDawnTimestamp);
            }
            final Integer _tmpRestednessRating;
            if (_cursor.isNull(_cursorIndexOfRestednessRating)) {
              _tmpRestednessRating = null;
            } else {
              _tmpRestednessRating = _cursor.getInt(_cursorIndexOfRestednessRating);
            }
            final String _tmpEnergyModality;
            if (_cursor.isNull(_cursorIndexOfEnergyModality)) {
              _tmpEnergyModality = null;
            } else {
              _tmpEnergyModality = _cursor.getString(_cursorIndexOfEnergyModality);
            }
            final int _tmpEnergyStrength;
            _tmpEnergyStrength = _cursor.getInt(_cursorIndexOfEnergyStrength);
            final int _tmpStartingTier;
            _tmpStartingTier = _cursor.getInt(_cursorIndexOfStartingTier);
            final String _tmpStartingRoomId;
            if (_cursor.isNull(_cursorIndexOfStartingRoomId)) {
              _tmpStartingRoomId = null;
            } else {
              _tmpStartingRoomId = _cursor.getString(_cursorIndexOfStartingRoomId);
            }
            final String _tmpExploredTileId;
            if (_cursor.isNull(_cursorIndexOfExploredTileId)) {
              _tmpExploredTileId = null;
            } else {
              _tmpExploredTileId = _cursor.getString(_cursorIndexOfExploredTileId);
            }
            final Long _tmpReturnHomeTimestamp;
            if (_cursor.isNull(_cursorIndexOfReturnHomeTimestamp)) {
              _tmpReturnHomeTimestamp = null;
            } else {
              _tmpReturnHomeTimestamp = _cursor.getLong(_cursorIndexOfReturnHomeTimestamp);
            }
            final double _tmpTotalDistance;
            _tmpTotalDistance = _cursor.getDouble(_cursorIndexOfTotalDistance);
            final int _tmpIsCompleted;
            _tmpIsCompleted = _cursor.getInt(_cursorIndexOfIsCompleted);
            final int _tmpAutoClosed;
            _tmpAutoClosed = _cursor.getInt(_cursorIndexOfAutoClosed);
            final String _tmpSleepNotes;
            if (_cursor.isNull(_cursorIndexOfSleepNotes)) {
              _tmpSleepNotes = null;
            } else {
              _tmpSleepNotes = _cursor.getString(_cursorIndexOfSleepNotes);
            }
            _result = new DailyRunEntity(_tmpDate,_tmpDawnTimestamp,_tmpRestednessRating,_tmpEnergyModality,_tmpEnergyStrength,_tmpStartingTier,_tmpStartingRoomId,_tmpExploredTileId,_tmpReturnHomeTimestamp,_tmpTotalDistance,_tmpIsCompleted,_tmpAutoClosed,_tmpSleepNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<DailyRunEntity> observeRunByDate(final String date) {
    final String _sql = "SELECT * FROM daily_runs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_runs"}, new Callable<DailyRunEntity>() {
      @Override
      @Nullable
      public DailyRunEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDawnTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "dawn_timestamp");
          final int _cursorIndexOfRestednessRating = CursorUtil.getColumnIndexOrThrow(_cursor, "restedness_rating");
          final int _cursorIndexOfEnergyModality = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_modality");
          final int _cursorIndexOfEnergyStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_strength");
          final int _cursorIndexOfStartingTier = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_tier");
          final int _cursorIndexOfStartingRoomId = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_room_id");
          final int _cursorIndexOfExploredTileId = CursorUtil.getColumnIndexOrThrow(_cursor, "explored_tile_id");
          final int _cursorIndexOfReturnHomeTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "return_home_timestamp");
          final int _cursorIndexOfTotalDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "total_distance");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfAutoClosed = CursorUtil.getColumnIndexOrThrow(_cursor, "auto_closed");
          final int _cursorIndexOfSleepNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_notes");
          final DailyRunEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final Long _tmpDawnTimestamp;
            if (_cursor.isNull(_cursorIndexOfDawnTimestamp)) {
              _tmpDawnTimestamp = null;
            } else {
              _tmpDawnTimestamp = _cursor.getLong(_cursorIndexOfDawnTimestamp);
            }
            final Integer _tmpRestednessRating;
            if (_cursor.isNull(_cursorIndexOfRestednessRating)) {
              _tmpRestednessRating = null;
            } else {
              _tmpRestednessRating = _cursor.getInt(_cursorIndexOfRestednessRating);
            }
            final String _tmpEnergyModality;
            if (_cursor.isNull(_cursorIndexOfEnergyModality)) {
              _tmpEnergyModality = null;
            } else {
              _tmpEnergyModality = _cursor.getString(_cursorIndexOfEnergyModality);
            }
            final int _tmpEnergyStrength;
            _tmpEnergyStrength = _cursor.getInt(_cursorIndexOfEnergyStrength);
            final int _tmpStartingTier;
            _tmpStartingTier = _cursor.getInt(_cursorIndexOfStartingTier);
            final String _tmpStartingRoomId;
            if (_cursor.isNull(_cursorIndexOfStartingRoomId)) {
              _tmpStartingRoomId = null;
            } else {
              _tmpStartingRoomId = _cursor.getString(_cursorIndexOfStartingRoomId);
            }
            final String _tmpExploredTileId;
            if (_cursor.isNull(_cursorIndexOfExploredTileId)) {
              _tmpExploredTileId = null;
            } else {
              _tmpExploredTileId = _cursor.getString(_cursorIndexOfExploredTileId);
            }
            final Long _tmpReturnHomeTimestamp;
            if (_cursor.isNull(_cursorIndexOfReturnHomeTimestamp)) {
              _tmpReturnHomeTimestamp = null;
            } else {
              _tmpReturnHomeTimestamp = _cursor.getLong(_cursorIndexOfReturnHomeTimestamp);
            }
            final double _tmpTotalDistance;
            _tmpTotalDistance = _cursor.getDouble(_cursorIndexOfTotalDistance);
            final int _tmpIsCompleted;
            _tmpIsCompleted = _cursor.getInt(_cursorIndexOfIsCompleted);
            final int _tmpAutoClosed;
            _tmpAutoClosed = _cursor.getInt(_cursorIndexOfAutoClosed);
            final String _tmpSleepNotes;
            if (_cursor.isNull(_cursorIndexOfSleepNotes)) {
              _tmpSleepNotes = null;
            } else {
              _tmpSleepNotes = _cursor.getString(_cursorIndexOfSleepNotes);
            }
            _result = new DailyRunEntity(_tmpDate,_tmpDawnTimestamp,_tmpRestednessRating,_tmpEnergyModality,_tmpEnergyStrength,_tmpStartingTier,_tmpStartingRoomId,_tmpExploredTileId,_tmpReturnHomeTimestamp,_tmpTotalDistance,_tmpIsCompleted,_tmpAutoClosed,_tmpSleepNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getActiveRuns(final Continuation<? super List<DailyRunEntity>> $completion) {
    final String _sql = "SELECT * FROM daily_runs WHERE is_completed = 0 ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailyRunEntity>>() {
      @Override
      @NonNull
      public List<DailyRunEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDawnTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "dawn_timestamp");
          final int _cursorIndexOfRestednessRating = CursorUtil.getColumnIndexOrThrow(_cursor, "restedness_rating");
          final int _cursorIndexOfEnergyModality = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_modality");
          final int _cursorIndexOfEnergyStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_strength");
          final int _cursorIndexOfStartingTier = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_tier");
          final int _cursorIndexOfStartingRoomId = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_room_id");
          final int _cursorIndexOfExploredTileId = CursorUtil.getColumnIndexOrThrow(_cursor, "explored_tile_id");
          final int _cursorIndexOfReturnHomeTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "return_home_timestamp");
          final int _cursorIndexOfTotalDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "total_distance");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfAutoClosed = CursorUtil.getColumnIndexOrThrow(_cursor, "auto_closed");
          final int _cursorIndexOfSleepNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_notes");
          final List<DailyRunEntity> _result = new ArrayList<DailyRunEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyRunEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final Long _tmpDawnTimestamp;
            if (_cursor.isNull(_cursorIndexOfDawnTimestamp)) {
              _tmpDawnTimestamp = null;
            } else {
              _tmpDawnTimestamp = _cursor.getLong(_cursorIndexOfDawnTimestamp);
            }
            final Integer _tmpRestednessRating;
            if (_cursor.isNull(_cursorIndexOfRestednessRating)) {
              _tmpRestednessRating = null;
            } else {
              _tmpRestednessRating = _cursor.getInt(_cursorIndexOfRestednessRating);
            }
            final String _tmpEnergyModality;
            if (_cursor.isNull(_cursorIndexOfEnergyModality)) {
              _tmpEnergyModality = null;
            } else {
              _tmpEnergyModality = _cursor.getString(_cursorIndexOfEnergyModality);
            }
            final int _tmpEnergyStrength;
            _tmpEnergyStrength = _cursor.getInt(_cursorIndexOfEnergyStrength);
            final int _tmpStartingTier;
            _tmpStartingTier = _cursor.getInt(_cursorIndexOfStartingTier);
            final String _tmpStartingRoomId;
            if (_cursor.isNull(_cursorIndexOfStartingRoomId)) {
              _tmpStartingRoomId = null;
            } else {
              _tmpStartingRoomId = _cursor.getString(_cursorIndexOfStartingRoomId);
            }
            final String _tmpExploredTileId;
            if (_cursor.isNull(_cursorIndexOfExploredTileId)) {
              _tmpExploredTileId = null;
            } else {
              _tmpExploredTileId = _cursor.getString(_cursorIndexOfExploredTileId);
            }
            final Long _tmpReturnHomeTimestamp;
            if (_cursor.isNull(_cursorIndexOfReturnHomeTimestamp)) {
              _tmpReturnHomeTimestamp = null;
            } else {
              _tmpReturnHomeTimestamp = _cursor.getLong(_cursorIndexOfReturnHomeTimestamp);
            }
            final double _tmpTotalDistance;
            _tmpTotalDistance = _cursor.getDouble(_cursorIndexOfTotalDistance);
            final int _tmpIsCompleted;
            _tmpIsCompleted = _cursor.getInt(_cursorIndexOfIsCompleted);
            final int _tmpAutoClosed;
            _tmpAutoClosed = _cursor.getInt(_cursorIndexOfAutoClosed);
            final String _tmpSleepNotes;
            if (_cursor.isNull(_cursorIndexOfSleepNotes)) {
              _tmpSleepNotes = null;
            } else {
              _tmpSleepNotes = _cursor.getString(_cursorIndexOfSleepNotes);
            }
            _item = new DailyRunEntity(_tmpDate,_tmpDawnTimestamp,_tmpRestednessRating,_tmpEnergyModality,_tmpEnergyStrength,_tmpStartingTier,_tmpStartingRoomId,_tmpExploredTileId,_tmpReturnHomeTimestamp,_tmpTotalDistance,_tmpIsCompleted,_tmpAutoClosed,_tmpSleepNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllRunsAsc(final Continuation<? super List<DailyRunEntity>> $completion) {
    final String _sql = "SELECT * FROM daily_runs ORDER BY date ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailyRunEntity>>() {
      @Override
      @NonNull
      public List<DailyRunEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDawnTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "dawn_timestamp");
          final int _cursorIndexOfRestednessRating = CursorUtil.getColumnIndexOrThrow(_cursor, "restedness_rating");
          final int _cursorIndexOfEnergyModality = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_modality");
          final int _cursorIndexOfEnergyStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_strength");
          final int _cursorIndexOfStartingTier = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_tier");
          final int _cursorIndexOfStartingRoomId = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_room_id");
          final int _cursorIndexOfExploredTileId = CursorUtil.getColumnIndexOrThrow(_cursor, "explored_tile_id");
          final int _cursorIndexOfReturnHomeTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "return_home_timestamp");
          final int _cursorIndexOfTotalDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "total_distance");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfAutoClosed = CursorUtil.getColumnIndexOrThrow(_cursor, "auto_closed");
          final int _cursorIndexOfSleepNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_notes");
          final List<DailyRunEntity> _result = new ArrayList<DailyRunEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyRunEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final Long _tmpDawnTimestamp;
            if (_cursor.isNull(_cursorIndexOfDawnTimestamp)) {
              _tmpDawnTimestamp = null;
            } else {
              _tmpDawnTimestamp = _cursor.getLong(_cursorIndexOfDawnTimestamp);
            }
            final Integer _tmpRestednessRating;
            if (_cursor.isNull(_cursorIndexOfRestednessRating)) {
              _tmpRestednessRating = null;
            } else {
              _tmpRestednessRating = _cursor.getInt(_cursorIndexOfRestednessRating);
            }
            final String _tmpEnergyModality;
            if (_cursor.isNull(_cursorIndexOfEnergyModality)) {
              _tmpEnergyModality = null;
            } else {
              _tmpEnergyModality = _cursor.getString(_cursorIndexOfEnergyModality);
            }
            final int _tmpEnergyStrength;
            _tmpEnergyStrength = _cursor.getInt(_cursorIndexOfEnergyStrength);
            final int _tmpStartingTier;
            _tmpStartingTier = _cursor.getInt(_cursorIndexOfStartingTier);
            final String _tmpStartingRoomId;
            if (_cursor.isNull(_cursorIndexOfStartingRoomId)) {
              _tmpStartingRoomId = null;
            } else {
              _tmpStartingRoomId = _cursor.getString(_cursorIndexOfStartingRoomId);
            }
            final String _tmpExploredTileId;
            if (_cursor.isNull(_cursorIndexOfExploredTileId)) {
              _tmpExploredTileId = null;
            } else {
              _tmpExploredTileId = _cursor.getString(_cursorIndexOfExploredTileId);
            }
            final Long _tmpReturnHomeTimestamp;
            if (_cursor.isNull(_cursorIndexOfReturnHomeTimestamp)) {
              _tmpReturnHomeTimestamp = null;
            } else {
              _tmpReturnHomeTimestamp = _cursor.getLong(_cursorIndexOfReturnHomeTimestamp);
            }
            final double _tmpTotalDistance;
            _tmpTotalDistance = _cursor.getDouble(_cursorIndexOfTotalDistance);
            final int _tmpIsCompleted;
            _tmpIsCompleted = _cursor.getInt(_cursorIndexOfIsCompleted);
            final int _tmpAutoClosed;
            _tmpAutoClosed = _cursor.getInt(_cursorIndexOfAutoClosed);
            final String _tmpSleepNotes;
            if (_cursor.isNull(_cursorIndexOfSleepNotes)) {
              _tmpSleepNotes = null;
            } else {
              _tmpSleepNotes = _cursor.getString(_cursorIndexOfSleepNotes);
            }
            _item = new DailyRunEntity(_tmpDate,_tmpDawnTimestamp,_tmpRestednessRating,_tmpEnergyModality,_tmpEnergyStrength,_tmpStartingTier,_tmpStartingRoomId,_tmpExploredTileId,_tmpReturnHomeTimestamp,_tmpTotalDistance,_tmpIsCompleted,_tmpAutoClosed,_tmpSleepNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DailyRunEntity>> observeAllRunsDesc() {
    final String _sql = "SELECT * FROM daily_runs ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_runs"}, new Callable<List<DailyRunEntity>>() {
      @Override
      @NonNull
      public List<DailyRunEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDawnTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "dawn_timestamp");
          final int _cursorIndexOfRestednessRating = CursorUtil.getColumnIndexOrThrow(_cursor, "restedness_rating");
          final int _cursorIndexOfEnergyModality = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_modality");
          final int _cursorIndexOfEnergyStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_strength");
          final int _cursorIndexOfStartingTier = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_tier");
          final int _cursorIndexOfStartingRoomId = CursorUtil.getColumnIndexOrThrow(_cursor, "starting_room_id");
          final int _cursorIndexOfExploredTileId = CursorUtil.getColumnIndexOrThrow(_cursor, "explored_tile_id");
          final int _cursorIndexOfReturnHomeTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "return_home_timestamp");
          final int _cursorIndexOfTotalDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "total_distance");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "is_completed");
          final int _cursorIndexOfAutoClosed = CursorUtil.getColumnIndexOrThrow(_cursor, "auto_closed");
          final int _cursorIndexOfSleepNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_notes");
          final List<DailyRunEntity> _result = new ArrayList<DailyRunEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyRunEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final Long _tmpDawnTimestamp;
            if (_cursor.isNull(_cursorIndexOfDawnTimestamp)) {
              _tmpDawnTimestamp = null;
            } else {
              _tmpDawnTimestamp = _cursor.getLong(_cursorIndexOfDawnTimestamp);
            }
            final Integer _tmpRestednessRating;
            if (_cursor.isNull(_cursorIndexOfRestednessRating)) {
              _tmpRestednessRating = null;
            } else {
              _tmpRestednessRating = _cursor.getInt(_cursorIndexOfRestednessRating);
            }
            final String _tmpEnergyModality;
            if (_cursor.isNull(_cursorIndexOfEnergyModality)) {
              _tmpEnergyModality = null;
            } else {
              _tmpEnergyModality = _cursor.getString(_cursorIndexOfEnergyModality);
            }
            final int _tmpEnergyStrength;
            _tmpEnergyStrength = _cursor.getInt(_cursorIndexOfEnergyStrength);
            final int _tmpStartingTier;
            _tmpStartingTier = _cursor.getInt(_cursorIndexOfStartingTier);
            final String _tmpStartingRoomId;
            if (_cursor.isNull(_cursorIndexOfStartingRoomId)) {
              _tmpStartingRoomId = null;
            } else {
              _tmpStartingRoomId = _cursor.getString(_cursorIndexOfStartingRoomId);
            }
            final String _tmpExploredTileId;
            if (_cursor.isNull(_cursorIndexOfExploredTileId)) {
              _tmpExploredTileId = null;
            } else {
              _tmpExploredTileId = _cursor.getString(_cursorIndexOfExploredTileId);
            }
            final Long _tmpReturnHomeTimestamp;
            if (_cursor.isNull(_cursorIndexOfReturnHomeTimestamp)) {
              _tmpReturnHomeTimestamp = null;
            } else {
              _tmpReturnHomeTimestamp = _cursor.getLong(_cursorIndexOfReturnHomeTimestamp);
            }
            final double _tmpTotalDistance;
            _tmpTotalDistance = _cursor.getDouble(_cursorIndexOfTotalDistance);
            final int _tmpIsCompleted;
            _tmpIsCompleted = _cursor.getInt(_cursorIndexOfIsCompleted);
            final int _tmpAutoClosed;
            _tmpAutoClosed = _cursor.getInt(_cursorIndexOfAutoClosed);
            final String _tmpSleepNotes;
            if (_cursor.isNull(_cursorIndexOfSleepNotes)) {
              _tmpSleepNotes = null;
            } else {
              _tmpSleepNotes = _cursor.getString(_cursorIndexOfSleepNotes);
            }
            _item = new DailyRunEntity(_tmpDate,_tmpDawnTimestamp,_tmpRestednessRating,_tmpEnergyModality,_tmpEnergyStrength,_tmpStartingTier,_tmpStartingRoomId,_tmpExploredTileId,_tmpReturnHomeTimestamp,_tmpTotalDistance,_tmpIsCompleted,_tmpAutoClosed,_tmpSleepNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllCastleRooms(final Continuation<? super List<CastleRoomEntity>> $completion) {
    final String _sql = "SELECT * FROM castle_rooms ORDER BY tier DESC, map_x ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CastleRoomEntity>>() {
      @Override
      @NonNull
      public List<CastleRoomEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTier = CursorUtil.getColumnIndexOrThrow(_cursor, "tier");
          final int _cursorIndexOfWingName = CursorUtil.getColumnIndexOrThrow(_cursor, "wing_name");
          final int _cursorIndexOfMapX = CursorUtil.getColumnIndexOrThrow(_cursor, "map_x");
          final int _cursorIndexOfMapY = CursorUtil.getColumnIndexOrThrow(_cursor, "map_y");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final List<CastleRoomEntity> _result = new ArrayList<CastleRoomEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CastleRoomEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpTier;
            _tmpTier = _cursor.getInt(_cursorIndexOfTier);
            final String _tmpWingName;
            _tmpWingName = _cursor.getString(_cursorIndexOfWingName);
            final int _tmpMapX;
            _tmpMapX = _cursor.getInt(_cursorIndexOfMapX);
            final int _tmpMapY;
            _tmpMapY = _cursor.getInt(_cursorIndexOfMapY);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            _item = new CastleRoomEntity(_tmpId,_tmpName,_tmpTier,_tmpWingName,_tmpMapX,_tmpMapY,_tmpDescription);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CastleRoomEntity>> observeCastleRooms() {
    final String _sql = "SELECT * FROM castle_rooms ORDER BY tier DESC, map_x ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"castle_rooms"}, new Callable<List<CastleRoomEntity>>() {
      @Override
      @NonNull
      public List<CastleRoomEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTier = CursorUtil.getColumnIndexOrThrow(_cursor, "tier");
          final int _cursorIndexOfWingName = CursorUtil.getColumnIndexOrThrow(_cursor, "wing_name");
          final int _cursorIndexOfMapX = CursorUtil.getColumnIndexOrThrow(_cursor, "map_x");
          final int _cursorIndexOfMapY = CursorUtil.getColumnIndexOrThrow(_cursor, "map_y");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final List<CastleRoomEntity> _result = new ArrayList<CastleRoomEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CastleRoomEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpTier;
            _tmpTier = _cursor.getInt(_cursorIndexOfTier);
            final String _tmpWingName;
            _tmpWingName = _cursor.getString(_cursorIndexOfWingName);
            final int _tmpMapX;
            _tmpMapX = _cursor.getInt(_cursorIndexOfMapX);
            final int _tmpMapY;
            _tmpMapY = _cursor.getInt(_cursorIndexOfMapY);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            _item = new CastleRoomEntity(_tmpId,_tmpName,_tmpTier,_tmpWingName,_tmpMapX,_tmpMapY,_tmpDescription);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllMapTiles(
      final Continuation<? super List<RegionalMapTileEntity>> $completion) {
    final String _sql = "SELECT * FROM regional_map_tiles ORDER BY unlocked_on_date ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RegionalMapTileEntity>>() {
      @Override
      @NonNull
      public List<RegionalMapTileEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGridX = CursorUtil.getColumnIndexOrThrow(_cursor, "grid_x");
          final int _cursorIndexOfGridY = CursorUtil.getColumnIndexOrThrow(_cursor, "grid_y");
          final int _cursorIndexOfBiomeType = CursorUtil.getColumnIndexOrThrow(_cursor, "biome_type");
          final int _cursorIndexOfUnlockedOnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "unlocked_on_date");
          final int _cursorIndexOfHasPoi = CursorUtil.getColumnIndexOrThrow(_cursor, "has_poi");
          final int _cursorIndexOfPoiId = CursorUtil.getColumnIndexOrThrow(_cursor, "poi_id");
          final int _cursorIndexOfPoiTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "poi_title");
          final List<RegionalMapTileEntity> _result = new ArrayList<RegionalMapTileEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RegionalMapTileEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpGridX;
            _tmpGridX = _cursor.getInt(_cursorIndexOfGridX);
            final int _tmpGridY;
            _tmpGridY = _cursor.getInt(_cursorIndexOfGridY);
            final String _tmpBiomeType;
            _tmpBiomeType = _cursor.getString(_cursorIndexOfBiomeType);
            final String _tmpUnlockedOnDate;
            _tmpUnlockedOnDate = _cursor.getString(_cursorIndexOfUnlockedOnDate);
            final int _tmpHasPoi;
            _tmpHasPoi = _cursor.getInt(_cursorIndexOfHasPoi);
            final String _tmpPoiId;
            if (_cursor.isNull(_cursorIndexOfPoiId)) {
              _tmpPoiId = null;
            } else {
              _tmpPoiId = _cursor.getString(_cursorIndexOfPoiId);
            }
            final String _tmpPoiTitle;
            if (_cursor.isNull(_cursorIndexOfPoiTitle)) {
              _tmpPoiTitle = null;
            } else {
              _tmpPoiTitle = _cursor.getString(_cursorIndexOfPoiTitle);
            }
            _item = new RegionalMapTileEntity(_tmpId,_tmpGridX,_tmpGridY,_tmpBiomeType,_tmpUnlockedOnDate,_tmpHasPoi,_tmpPoiId,_tmpPoiTitle);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<RegionalMapTileEntity>> observeAllMapTiles() {
    final String _sql = "SELECT * FROM regional_map_tiles ORDER BY unlocked_on_date ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"regional_map_tiles"}, new Callable<List<RegionalMapTileEntity>>() {
      @Override
      @NonNull
      public List<RegionalMapTileEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGridX = CursorUtil.getColumnIndexOrThrow(_cursor, "grid_x");
          final int _cursorIndexOfGridY = CursorUtil.getColumnIndexOrThrow(_cursor, "grid_y");
          final int _cursorIndexOfBiomeType = CursorUtil.getColumnIndexOrThrow(_cursor, "biome_type");
          final int _cursorIndexOfUnlockedOnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "unlocked_on_date");
          final int _cursorIndexOfHasPoi = CursorUtil.getColumnIndexOrThrow(_cursor, "has_poi");
          final int _cursorIndexOfPoiId = CursorUtil.getColumnIndexOrThrow(_cursor, "poi_id");
          final int _cursorIndexOfPoiTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "poi_title");
          final List<RegionalMapTileEntity> _result = new ArrayList<RegionalMapTileEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RegionalMapTileEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final int _tmpGridX;
            _tmpGridX = _cursor.getInt(_cursorIndexOfGridX);
            final int _tmpGridY;
            _tmpGridY = _cursor.getInt(_cursorIndexOfGridY);
            final String _tmpBiomeType;
            _tmpBiomeType = _cursor.getString(_cursorIndexOfBiomeType);
            final String _tmpUnlockedOnDate;
            _tmpUnlockedOnDate = _cursor.getString(_cursorIndexOfUnlockedOnDate);
            final int _tmpHasPoi;
            _tmpHasPoi = _cursor.getInt(_cursorIndexOfHasPoi);
            final String _tmpPoiId;
            if (_cursor.isNull(_cursorIndexOfPoiId)) {
              _tmpPoiId = null;
            } else {
              _tmpPoiId = _cursor.getString(_cursorIndexOfPoiId);
            }
            final String _tmpPoiTitle;
            if (_cursor.isNull(_cursorIndexOfPoiTitle)) {
              _tmpPoiTitle = null;
            } else {
              _tmpPoiTitle = _cursor.getString(_cursorIndexOfPoiTitle);
            }
            _item = new RegionalMapTileEntity(_tmpId,_tmpGridX,_tmpGridY,_tmpBiomeType,_tmpUnlockedOnDate,_tmpHasPoi,_tmpPoiId,_tmpPoiTitle);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllBehaviors(final Continuation<? super List<BehaviorEntity>> $completion) {
    final String _sql = "SELECT * FROM behaviors ORDER BY usage_count DESC, title ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BehaviorEntity>>() {
      @Override
      @NonNull
      public List<BehaviorEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfBaseWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "base_weight");
          final int _cursorIndexOfUsageCount = CursorUtil.getColumnIndexOrThrow(_cursor, "usage_count");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<BehaviorEntity> _result = new ArrayList<BehaviorEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpBaseWeight;
            _tmpBaseWeight = _cursor.getDouble(_cursorIndexOfBaseWeight);
            final int _tmpUsageCount;
            _tmpUsageCount = _cursor.getInt(_cursorIndexOfUsageCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new BehaviorEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpBaseWeight,_tmpUsageCount,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BehaviorEntity>> observeAllBehaviors() {
    final String _sql = "SELECT * FROM behaviors ORDER BY usage_count DESC, title ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"behaviors"}, new Callable<List<BehaviorEntity>>() {
      @Override
      @NonNull
      public List<BehaviorEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfBaseWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "base_weight");
          final int _cursorIndexOfUsageCount = CursorUtil.getColumnIndexOrThrow(_cursor, "usage_count");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<BehaviorEntity> _result = new ArrayList<BehaviorEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpBaseWeight;
            _tmpBaseWeight = _cursor.getDouble(_cursorIndexOfBaseWeight);
            final int _tmpUsageCount;
            _tmpUsageCount = _cursor.getInt(_cursorIndexOfUsageCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new BehaviorEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpBaseWeight,_tmpUsageCount,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getBehaviorById(final String id,
      final Continuation<? super BehaviorEntity> $completion) {
    final String _sql = "SELECT * FROM behaviors WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BehaviorEntity>() {
      @Override
      @Nullable
      public BehaviorEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfBaseWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "base_weight");
          final int _cursorIndexOfUsageCount = CursorUtil.getColumnIndexOrThrow(_cursor, "usage_count");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final BehaviorEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final double _tmpBaseWeight;
            _tmpBaseWeight = _cursor.getDouble(_cursorIndexOfBaseWeight);
            final int _tmpUsageCount;
            _tmpUsageCount = _cursor.getInt(_cursorIndexOfUsageCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new BehaviorEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpBaseWeight,_tmpUsageCount,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countLogsForBehavior(final String behaviorId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM behavior_logs WHERE behavior_id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, behaviorId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BehaviorLogWithTitle>> observeLogsForRun(final String runDate) {
    final String _sql = "\n"
            + "        SELECT bl.id, bl.run_date, bl.behavior_id, b.title, b.category, bl.logged_at, bl.impulse_applied\n"
            + "        FROM behavior_logs bl\n"
            + "        INNER JOIN behaviors b ON bl.behavior_id = b.id\n"
            + "        WHERE bl.run_date = ?\n"
            + "        ORDER BY bl.logged_at DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, runDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"behavior_logs",
        "behaviors"}, new Callable<List<BehaviorLogWithTitle>>() {
      @Override
      @NonNull
      public List<BehaviorLogWithTitle> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfRunDate = 1;
          final int _cursorIndexOfBehaviorId = 2;
          final int _cursorIndexOfTitle = 3;
          final int _cursorIndexOfCategory = 4;
          final int _cursorIndexOfLoggedAt = 5;
          final int _cursorIndexOfImpulseApplied = 6;
          final List<BehaviorLogWithTitle> _result = new ArrayList<BehaviorLogWithTitle>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorLogWithTitle _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _item = new BehaviorLogWithTitle(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpTitle,_tmpCategory,_tmpLoggedAt,_tmpImpulseApplied);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllBehaviorLogs(
      final Continuation<? super List<BehaviorLogEntity>> $completion) {
    final String _sql = "SELECT * FROM behavior_logs ORDER BY logged_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BehaviorLogEntity>>() {
      @Override
      @NonNull
      public List<BehaviorLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRunDate = CursorUtil.getColumnIndexOrThrow(_cursor, "run_date");
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLoggedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "logged_at");
          final int _cursorIndexOfImpulseApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "impulse_applied");
          final List<BehaviorLogEntity> _result = new ArrayList<BehaviorLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorLogEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _item = new BehaviorLogEntity(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpLoggedAt,_tmpImpulseApplied);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getBehaviorLogsForRun(final String runDate,
      final Continuation<? super List<BehaviorLogEntity>> $completion) {
    final String _sql = "SELECT * FROM behavior_logs WHERE run_date = ? ORDER BY logged_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, runDate);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BehaviorLogEntity>>() {
      @Override
      @NonNull
      public List<BehaviorLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRunDate = CursorUtil.getColumnIndexOrThrow(_cursor, "run_date");
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLoggedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "logged_at");
          final int _cursorIndexOfImpulseApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "impulse_applied");
          final List<BehaviorLogEntity> _result = new ArrayList<BehaviorLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorLogEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _item = new BehaviorLogEntity(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpLoggedAt,_tmpImpulseApplied);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLatestLogOnDate(final String runDate,
      final Continuation<? super BehaviorLogEntity> $completion) {
    final String _sql = "SELECT * FROM behavior_logs WHERE run_date = ? ORDER BY logged_at DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, runDate);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BehaviorLogEntity>() {
      @Override
      @Nullable
      public BehaviorLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRunDate = CursorUtil.getColumnIndexOrThrow(_cursor, "run_date");
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLoggedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "logged_at");
          final int _cursorIndexOfImpulseApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "impulse_applied");
          final BehaviorLogEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _result = new BehaviorLogEntity(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpLoggedAt,_tmpImpulseApplied);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLatestLogForBehaviorOnDate(final String runDate, final String behaviorId,
      final Continuation<? super BehaviorLogEntity> $completion) {
    final String _sql = "SELECT * FROM behavior_logs WHERE run_date = ? AND behavior_id = ? ORDER BY logged_at DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, runDate);
    _argIndex = 2;
    _statement.bindString(_argIndex, behaviorId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BehaviorLogEntity>() {
      @Override
      @Nullable
      public BehaviorLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRunDate = CursorUtil.getColumnIndexOrThrow(_cursor, "run_date");
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLoggedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "logged_at");
          final int _cursorIndexOfImpulseApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "impulse_applied");
          final BehaviorLogEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _result = new BehaviorLogEntity(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpLoggedAt,_tmpImpulseApplied);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLogsForBehaviorOnDate(final String runDate, final String behaviorId,
      final Continuation<? super List<BehaviorLogEntity>> $completion) {
    final String _sql = "SELECT * FROM behavior_logs WHERE run_date = ? AND behavior_id = ? ORDER BY logged_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, runDate);
    _argIndex = 2;
    _statement.bindString(_argIndex, behaviorId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BehaviorLogEntity>>() {
      @Override
      @NonNull
      public List<BehaviorLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRunDate = CursorUtil.getColumnIndexOrThrow(_cursor, "run_date");
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLoggedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "logged_at");
          final int _cursorIndexOfImpulseApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "impulse_applied");
          final List<BehaviorLogEntity> _result = new ArrayList<BehaviorLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorLogEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpRunDate;
            _tmpRunDate = _cursor.getString(_cursorIndexOfRunDate);
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final long _tmpLoggedAt;
            _tmpLoggedAt = _cursor.getLong(_cursorIndexOfLoggedAt);
            final double _tmpImpulseApplied;
            _tmpImpulseApplied = _cursor.getDouble(_cursorIndexOfImpulseApplied);
            _item = new BehaviorLogEntity(_tmpId,_tmpRunDate,_tmpBehaviorId,_tmpLoggedAt,_tmpImpulseApplied);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BehaviorFrequencyRow>> observeRollingBehaviorFrequency(
      final long sinceTimestamp) {
    final String _sql = "\n"
            + "        SELECT behavior_id, COUNT(*) AS recent_count\n"
            + "        FROM behavior_logs\n"
            + "        WHERE logged_at >= ?\n"
            + "        GROUP BY behavior_id\n"
            + "        ORDER BY recent_count DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sinceTimestamp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"behavior_logs"}, new Callable<List<BehaviorFrequencyRow>>() {
      @Override
      @NonNull
      public List<BehaviorFrequencyRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBehaviorId = 0;
          final int _cursorIndexOfRecentCount = 1;
          final List<BehaviorFrequencyRow> _result = new ArrayList<BehaviorFrequencyRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorFrequencyRow _item;
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final int _tmpRecentCount;
            _tmpRecentCount = _cursor.getInt(_cursorIndexOfRecentCount);
            _item = new BehaviorFrequencyRow(_tmpBehaviorId,_tmpRecentCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<BehaviorPredictiveMetricEntity>> observeAllPredictiveMetrics() {
    final String _sql = "SELECT * FROM behavior_predictive_metrics ORDER BY composite_value DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"behavior_predictive_metrics"}, new Callable<List<BehaviorPredictiveMetricEntity>>() {
      @Override
      @NonNull
      public List<BehaviorPredictiveMetricEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLag1Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag1_correlation");
          final int _cursorIndexOfLag2Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag2_correlation");
          final int _cursorIndexOfLag3Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag3_correlation");
          final int _cursorIndexOfCompositeValue = CursorUtil.getColumnIndexOrThrow(_cursor, "composite_value");
          final int _cursorIndexOfSampleSize = CursorUtil.getColumnIndexOrThrow(_cursor, "sample_size");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<BehaviorPredictiveMetricEntity> _result = new ArrayList<BehaviorPredictiveMetricEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorPredictiveMetricEntity _item;
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final double _tmpLag1Correlation;
            _tmpLag1Correlation = _cursor.getDouble(_cursorIndexOfLag1Correlation);
            final double _tmpLag2Correlation;
            _tmpLag2Correlation = _cursor.getDouble(_cursorIndexOfLag2Correlation);
            final double _tmpLag3Correlation;
            _tmpLag3Correlation = _cursor.getDouble(_cursorIndexOfLag3Correlation);
            final double _tmpCompositeValue;
            _tmpCompositeValue = _cursor.getDouble(_cursorIndexOfCompositeValue);
            final int _tmpSampleSize;
            _tmpSampleSize = _cursor.getInt(_cursorIndexOfSampleSize);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new BehaviorPredictiveMetricEntity(_tmpBehaviorId,_tmpLag1Correlation,_tmpLag2Correlation,_tmpLag3Correlation,_tmpCompositeValue,_tmpSampleSize,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllPredictiveMetrics(
      final Continuation<? super List<BehaviorPredictiveMetricEntity>> $completion) {
    final String _sql = "SELECT * FROM behavior_predictive_metrics";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BehaviorPredictiveMetricEntity>>() {
      @Override
      @NonNull
      public List<BehaviorPredictiveMetricEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBehaviorId = CursorUtil.getColumnIndexOrThrow(_cursor, "behavior_id");
          final int _cursorIndexOfLag1Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag1_correlation");
          final int _cursorIndexOfLag2Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag2_correlation");
          final int _cursorIndexOfLag3Correlation = CursorUtil.getColumnIndexOrThrow(_cursor, "lag3_correlation");
          final int _cursorIndexOfCompositeValue = CursorUtil.getColumnIndexOrThrow(_cursor, "composite_value");
          final int _cursorIndexOfSampleSize = CursorUtil.getColumnIndexOrThrow(_cursor, "sample_size");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<BehaviorPredictiveMetricEntity> _result = new ArrayList<BehaviorPredictiveMetricEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BehaviorPredictiveMetricEntity _item;
            final String _tmpBehaviorId;
            _tmpBehaviorId = _cursor.getString(_cursorIndexOfBehaviorId);
            final double _tmpLag1Correlation;
            _tmpLag1Correlation = _cursor.getDouble(_cursorIndexOfLag1Correlation);
            final double _tmpLag2Correlation;
            _tmpLag2Correlation = _cursor.getDouble(_cursorIndexOfLag2Correlation);
            final double _tmpLag3Correlation;
            _tmpLag3Correlation = _cursor.getDouble(_cursorIndexOfLag3Correlation);
            final double _tmpCompositeValue;
            _tmpCompositeValue = _cursor.getDouble(_cursorIndexOfCompositeValue);
            final int _tmpSampleSize;
            _tmpSampleSize = _cursor.getInt(_cursorIndexOfSampleSize);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new BehaviorPredictiveMetricEntity(_tmpBehaviorId,_tmpLag1Correlation,_tmpLag2Correlation,_tmpLag3Correlation,_tmpCompositeValue,_tmpSampleSize,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
