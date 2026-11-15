package com.daytoday.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DayTodayDatabase_Impl extends DayTodayDatabase {
  private volatile DayTodayDao _dayTodayDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `daily_runs` (`date` TEXT NOT NULL, `dawn_timestamp` INTEGER, `restedness_rating` INTEGER, `energy_modality` TEXT, `energy_strength` INTEGER NOT NULL, `starting_tier` INTEGER NOT NULL, `starting_room_id` TEXT, `explored_tile_id` TEXT, `return_home_timestamp` INTEGER, `total_distance` REAL NOT NULL, `is_completed` INTEGER NOT NULL, `auto_closed` INTEGER NOT NULL, `sleep_notes` TEXT, PRIMARY KEY(`date`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `castle_rooms` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `tier` INTEGER NOT NULL, `wing_name` TEXT NOT NULL, `map_x` INTEGER NOT NULL, `map_y` INTEGER NOT NULL, `description` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `regional_map_tiles` (`id` TEXT NOT NULL, `grid_x` INTEGER NOT NULL, `grid_y` INTEGER NOT NULL, `biome_type` TEXT NOT NULL, `unlocked_on_date` TEXT NOT NULL, `has_poi` INTEGER NOT NULL, `poi_id` TEXT, `poi_title` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_regional_map_tiles_grid_x_grid_y` ON `regional_map_tiles` (`grid_x`, `grid_y`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_regional_map_tiles_unlocked_on_date` ON `regional_map_tiles` (`unlocked_on_date`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `behaviors` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `base_weight` REAL NOT NULL, `usage_count` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `behavior_logs` (`id` TEXT NOT NULL, `run_date` TEXT NOT NULL, `behavior_id` TEXT NOT NULL, `logged_at` INTEGER NOT NULL, `impulse_applied` REAL NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`run_date`) REFERENCES `daily_runs`(`date`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`behavior_id`) REFERENCES `behaviors`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_behavior_logs_run_date` ON `behavior_logs` (`run_date`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_behavior_logs_behavior_id` ON `behavior_logs` (`behavior_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_behavior_logs_logged_at` ON `behavior_logs` (`logged_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `behavior_predictive_metrics` (`behavior_id` TEXT NOT NULL, `lag1_correlation` REAL NOT NULL, `lag2_correlation` REAL NOT NULL, `lag3_correlation` REAL NOT NULL, `composite_value` REAL NOT NULL, `sample_size` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`behavior_id`), FOREIGN KEY(`behavior_id`) REFERENCES `behaviors`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '0885ba4b97565f7f8cb859a4475985e3')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `daily_runs`");
        db.execSQL("DROP TABLE IF EXISTS `castle_rooms`");
        db.execSQL("DROP TABLE IF EXISTS `regional_map_tiles`");
        db.execSQL("DROP TABLE IF EXISTS `behaviors`");
        db.execSQL("DROP TABLE IF EXISTS `behavior_logs`");
        db.execSQL("DROP TABLE IF EXISTS `behavior_predictive_metrics`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsDailyRuns = new HashMap<String, TableInfo.Column>(13);
        _columnsDailyRuns.put("date", new TableInfo.Column("date", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("dawn_timestamp", new TableInfo.Column("dawn_timestamp", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("restedness_rating", new TableInfo.Column("restedness_rating", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("energy_modality", new TableInfo.Column("energy_modality", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("energy_strength", new TableInfo.Column("energy_strength", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("starting_tier", new TableInfo.Column("starting_tier", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("starting_room_id", new TableInfo.Column("starting_room_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("explored_tile_id", new TableInfo.Column("explored_tile_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("return_home_timestamp", new TableInfo.Column("return_home_timestamp", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("total_distance", new TableInfo.Column("total_distance", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("is_completed", new TableInfo.Column("is_completed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("auto_closed", new TableInfo.Column("auto_closed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyRuns.put("sleep_notes", new TableInfo.Column("sleep_notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDailyRuns = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDailyRuns = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDailyRuns = new TableInfo("daily_runs", _columnsDailyRuns, _foreignKeysDailyRuns, _indicesDailyRuns);
        final TableInfo _existingDailyRuns = TableInfo.read(db, "daily_runs");
        if (!_infoDailyRuns.equals(_existingDailyRuns)) {
          return new RoomOpenHelper.ValidationResult(false, "daily_runs(com.daytoday.app.data.local.DailyRunEntity).\n"
                  + " Expected:\n" + _infoDailyRuns + "\n"
                  + " Found:\n" + _existingDailyRuns);
        }
        final HashMap<String, TableInfo.Column> _columnsCastleRooms = new HashMap<String, TableInfo.Column>(7);
        _columnsCastleRooms.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("tier", new TableInfo.Column("tier", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("wing_name", new TableInfo.Column("wing_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("map_x", new TableInfo.Column("map_x", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("map_y", new TableInfo.Column("map_y", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCastleRooms.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCastleRooms = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCastleRooms = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCastleRooms = new TableInfo("castle_rooms", _columnsCastleRooms, _foreignKeysCastleRooms, _indicesCastleRooms);
        final TableInfo _existingCastleRooms = TableInfo.read(db, "castle_rooms");
        if (!_infoCastleRooms.equals(_existingCastleRooms)) {
          return new RoomOpenHelper.ValidationResult(false, "castle_rooms(com.daytoday.app.data.local.CastleRoomEntity).\n"
                  + " Expected:\n" + _infoCastleRooms + "\n"
                  + " Found:\n" + _existingCastleRooms);
        }
        final HashMap<String, TableInfo.Column> _columnsRegionalMapTiles = new HashMap<String, TableInfo.Column>(8);
        _columnsRegionalMapTiles.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("grid_x", new TableInfo.Column("grid_x", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("grid_y", new TableInfo.Column("grid_y", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("biome_type", new TableInfo.Column("biome_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("unlocked_on_date", new TableInfo.Column("unlocked_on_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("has_poi", new TableInfo.Column("has_poi", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("poi_id", new TableInfo.Column("poi_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRegionalMapTiles.put("poi_title", new TableInfo.Column("poi_title", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRegionalMapTiles = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRegionalMapTiles = new HashSet<TableInfo.Index>(2);
        _indicesRegionalMapTiles.add(new TableInfo.Index("index_regional_map_tiles_grid_x_grid_y", true, Arrays.asList("grid_x", "grid_y"), Arrays.asList("ASC", "ASC")));
        _indicesRegionalMapTiles.add(new TableInfo.Index("index_regional_map_tiles_unlocked_on_date", false, Arrays.asList("unlocked_on_date"), Arrays.asList("ASC")));
        final TableInfo _infoRegionalMapTiles = new TableInfo("regional_map_tiles", _columnsRegionalMapTiles, _foreignKeysRegionalMapTiles, _indicesRegionalMapTiles);
        final TableInfo _existingRegionalMapTiles = TableInfo.read(db, "regional_map_tiles");
        if (!_infoRegionalMapTiles.equals(_existingRegionalMapTiles)) {
          return new RoomOpenHelper.ValidationResult(false, "regional_map_tiles(com.daytoday.app.data.local.RegionalMapTileEntity).\n"
                  + " Expected:\n" + _infoRegionalMapTiles + "\n"
                  + " Found:\n" + _existingRegionalMapTiles);
        }
        final HashMap<String, TableInfo.Column> _columnsBehaviors = new HashMap<String, TableInfo.Column>(6);
        _columnsBehaviors.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviors.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviors.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviors.put("base_weight", new TableInfo.Column("base_weight", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviors.put("usage_count", new TableInfo.Column("usage_count", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviors.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBehaviors = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBehaviors = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBehaviors = new TableInfo("behaviors", _columnsBehaviors, _foreignKeysBehaviors, _indicesBehaviors);
        final TableInfo _existingBehaviors = TableInfo.read(db, "behaviors");
        if (!_infoBehaviors.equals(_existingBehaviors)) {
          return new RoomOpenHelper.ValidationResult(false, "behaviors(com.daytoday.app.data.local.BehaviorEntity).\n"
                  + " Expected:\n" + _infoBehaviors + "\n"
                  + " Found:\n" + _existingBehaviors);
        }
        final HashMap<String, TableInfo.Column> _columnsBehaviorLogs = new HashMap<String, TableInfo.Column>(5);
        _columnsBehaviorLogs.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorLogs.put("run_date", new TableInfo.Column("run_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorLogs.put("behavior_id", new TableInfo.Column("behavior_id", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorLogs.put("logged_at", new TableInfo.Column("logged_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorLogs.put("impulse_applied", new TableInfo.Column("impulse_applied", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBehaviorLogs = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysBehaviorLogs.add(new TableInfo.ForeignKey("daily_runs", "CASCADE", "NO ACTION", Arrays.asList("run_date"), Arrays.asList("date")));
        _foreignKeysBehaviorLogs.add(new TableInfo.ForeignKey("behaviors", "CASCADE", "NO ACTION", Arrays.asList("behavior_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesBehaviorLogs = new HashSet<TableInfo.Index>(3);
        _indicesBehaviorLogs.add(new TableInfo.Index("index_behavior_logs_run_date", false, Arrays.asList("run_date"), Arrays.asList("ASC")));
        _indicesBehaviorLogs.add(new TableInfo.Index("index_behavior_logs_behavior_id", false, Arrays.asList("behavior_id"), Arrays.asList("ASC")));
        _indicesBehaviorLogs.add(new TableInfo.Index("index_behavior_logs_logged_at", false, Arrays.asList("logged_at"), Arrays.asList("ASC")));
        final TableInfo _infoBehaviorLogs = new TableInfo("behavior_logs", _columnsBehaviorLogs, _foreignKeysBehaviorLogs, _indicesBehaviorLogs);
        final TableInfo _existingBehaviorLogs = TableInfo.read(db, "behavior_logs");
        if (!_infoBehaviorLogs.equals(_existingBehaviorLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "behavior_logs(com.daytoday.app.data.local.BehaviorLogEntity).\n"
                  + " Expected:\n" + _infoBehaviorLogs + "\n"
                  + " Found:\n" + _existingBehaviorLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsBehaviorPredictiveMetrics = new HashMap<String, TableInfo.Column>(7);
        _columnsBehaviorPredictiveMetrics.put("behavior_id", new TableInfo.Column("behavior_id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("lag1_correlation", new TableInfo.Column("lag1_correlation", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("lag2_correlation", new TableInfo.Column("lag2_correlation", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("lag3_correlation", new TableInfo.Column("lag3_correlation", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("composite_value", new TableInfo.Column("composite_value", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("sample_size", new TableInfo.Column("sample_size", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBehaviorPredictiveMetrics.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBehaviorPredictiveMetrics = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysBehaviorPredictiveMetrics.add(new TableInfo.ForeignKey("behaviors", "CASCADE", "NO ACTION", Arrays.asList("behavior_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesBehaviorPredictiveMetrics = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBehaviorPredictiveMetrics = new TableInfo("behavior_predictive_metrics", _columnsBehaviorPredictiveMetrics, _foreignKeysBehaviorPredictiveMetrics, _indicesBehaviorPredictiveMetrics);
        final TableInfo _existingBehaviorPredictiveMetrics = TableInfo.read(db, "behavior_predictive_metrics");
        if (!_infoBehaviorPredictiveMetrics.equals(_existingBehaviorPredictiveMetrics)) {
          return new RoomOpenHelper.ValidationResult(false, "behavior_predictive_metrics(com.daytoday.app.data.local.BehaviorPredictiveMetricEntity).\n"
                  + " Expected:\n" + _infoBehaviorPredictiveMetrics + "\n"
                  + " Found:\n" + _existingBehaviorPredictiveMetrics);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "0885ba4b97565f7f8cb859a4475985e3", "b69d95ecd30d13d06ed558c7bd3199ed");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "daily_runs","castle_rooms","regional_map_tiles","behaviors","behavior_logs","behavior_predictive_metrics");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `daily_runs`");
      _db.execSQL("DELETE FROM `castle_rooms`");
      _db.execSQL("DELETE FROM `regional_map_tiles`");
      _db.execSQL("DELETE FROM `behaviors`");
      _db.execSQL("DELETE FROM `behavior_logs`");
      _db.execSQL("DELETE FROM `behavior_predictive_metrics`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(DayTodayDao.class, DayTodayDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public DayTodayDao dayTodayDao() {
    if (_dayTodayDao != null) {
      return _dayTodayDao;
    } else {
      synchronized(this) {
        if(_dayTodayDao == null) {
          _dayTodayDao = new DayTodayDao_Impl(this);
        }
        return _dayTodayDao;
      }
    }
  }
}
