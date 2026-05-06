package com.example.emgrehabgame.data.local;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile RehabDao _rehabDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `rehab_records` (`id` TEXT NOT NULL, `patientId` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER NOT NULL, `score` INTEGER NOT NULL, `hitCount` INTEGER NOT NULL, `missCount` INTEGER NOT NULL, `avgEmg` REAL NOT NULL, `maxEmg` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `videoPath` TEXT, `uploaded` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `emg_samples` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recordId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `rawValue` INTEGER NOT NULL, `smoothedValue` REAL NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `hand_samples` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recordId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `x` REAL NOT NULL, `y` REAL NOT NULL, `confidence` REAL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `game_events` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recordId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `x` REAL NOT NULL, `y` REAL NOT NULL, `emgValue` REAL NOT NULL, `hit` INTEGER NOT NULL, `clickEvent` INTEGER NOT NULL, `score` INTEGER NOT NULL, `reactionTimeMs` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `upload_queue` (`recordId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `retryCount` INTEGER NOT NULL, `lastError` TEXT, PRIMARY KEY(`recordId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'f6c9134d6236a82577fb0bf2c2c8a750')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `rehab_records`");
        db.execSQL("DROP TABLE IF EXISTS `emg_samples`");
        db.execSQL("DROP TABLE IF EXISTS `hand_samples`");
        db.execSQL("DROP TABLE IF EXISTS `game_events`");
        db.execSQL("DROP TABLE IF EXISTS `upload_queue`");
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
        final HashMap<String, TableInfo.Column> _columnsRehabRecords = new HashMap<String, TableInfo.Column>(12);
        _columnsRehabRecords.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("patientId", new TableInfo.Column("patientId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("startedAt", new TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("endedAt", new TableInfo.Column("endedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("score", new TableInfo.Column("score", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("hitCount", new TableInfo.Column("hitCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("missCount", new TableInfo.Column("missCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("avgEmg", new TableInfo.Column("avgEmg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("maxEmg", new TableInfo.Column("maxEmg", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("videoPath", new TableInfo.Column("videoPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRehabRecords.put("uploaded", new TableInfo.Column("uploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRehabRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRehabRecords = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRehabRecords = new TableInfo("rehab_records", _columnsRehabRecords, _foreignKeysRehabRecords, _indicesRehabRecords);
        final TableInfo _existingRehabRecords = TableInfo.read(db, "rehab_records");
        if (!_infoRehabRecords.equals(_existingRehabRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "rehab_records(com.example.emgrehabgame.data.model.RehabRecord).\n"
                  + " Expected:\n" + _infoRehabRecords + "\n"
                  + " Found:\n" + _existingRehabRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsEmgSamples = new HashMap<String, TableInfo.Column>(5);
        _columnsEmgSamples.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEmgSamples.put("recordId", new TableInfo.Column("recordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEmgSamples.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEmgSamples.put("rawValue", new TableInfo.Column("rawValue", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEmgSamples.put("smoothedValue", new TableInfo.Column("smoothedValue", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysEmgSamples = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesEmgSamples = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoEmgSamples = new TableInfo("emg_samples", _columnsEmgSamples, _foreignKeysEmgSamples, _indicesEmgSamples);
        final TableInfo _existingEmgSamples = TableInfo.read(db, "emg_samples");
        if (!_infoEmgSamples.equals(_existingEmgSamples)) {
          return new RoomOpenHelper.ValidationResult(false, "emg_samples(com.example.emgrehabgame.data.model.EmgSample).\n"
                  + " Expected:\n" + _infoEmgSamples + "\n"
                  + " Found:\n" + _existingEmgSamples);
        }
        final HashMap<String, TableInfo.Column> _columnsHandSamples = new HashMap<String, TableInfo.Column>(6);
        _columnsHandSamples.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHandSamples.put("recordId", new TableInfo.Column("recordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHandSamples.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHandSamples.put("x", new TableInfo.Column("x", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHandSamples.put("y", new TableInfo.Column("y", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHandSamples.put("confidence", new TableInfo.Column("confidence", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHandSamples = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHandSamples = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHandSamples = new TableInfo("hand_samples", _columnsHandSamples, _foreignKeysHandSamples, _indicesHandSamples);
        final TableInfo _existingHandSamples = TableInfo.read(db, "hand_samples");
        if (!_infoHandSamples.equals(_existingHandSamples)) {
          return new RoomOpenHelper.ValidationResult(false, "hand_samples(com.example.emgrehabgame.data.model.HandSample).\n"
                  + " Expected:\n" + _infoHandSamples + "\n"
                  + " Found:\n" + _existingHandSamples);
        }
        final HashMap<String, TableInfo.Column> _columnsGameEvents = new HashMap<String, TableInfo.Column>(10);
        _columnsGameEvents.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("recordId", new TableInfo.Column("recordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("x", new TableInfo.Column("x", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("y", new TableInfo.Column("y", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("emgValue", new TableInfo.Column("emgValue", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("hit", new TableInfo.Column("hit", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("clickEvent", new TableInfo.Column("clickEvent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("score", new TableInfo.Column("score", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGameEvents.put("reactionTimeMs", new TableInfo.Column("reactionTimeMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysGameEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesGameEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoGameEvents = new TableInfo("game_events", _columnsGameEvents, _foreignKeysGameEvents, _indicesGameEvents);
        final TableInfo _existingGameEvents = TableInfo.read(db, "game_events");
        if (!_infoGameEvents.equals(_existingGameEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "game_events(com.example.emgrehabgame.data.model.GameEvent).\n"
                  + " Expected:\n" + _infoGameEvents + "\n"
                  + " Found:\n" + _existingGameEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsUploadQueue = new HashMap<String, TableInfo.Column>(4);
        _columnsUploadQueue.put("recordId", new TableInfo.Column("recordId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUploadQueue.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUploadQueue.put("retryCount", new TableInfo.Column("retryCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUploadQueue.put("lastError", new TableInfo.Column("lastError", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUploadQueue = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUploadQueue = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUploadQueue = new TableInfo("upload_queue", _columnsUploadQueue, _foreignKeysUploadQueue, _indicesUploadQueue);
        final TableInfo _existingUploadQueue = TableInfo.read(db, "upload_queue");
        if (!_infoUploadQueue.equals(_existingUploadQueue)) {
          return new RoomOpenHelper.ValidationResult(false, "upload_queue(com.example.emgrehabgame.data.model.UploadQueueItem).\n"
                  + " Expected:\n" + _infoUploadQueue + "\n"
                  + " Found:\n" + _existingUploadQueue);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "f6c9134d6236a82577fb0bf2c2c8a750", "3f55d6fe66239b676d5ad6a68d07c581");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "rehab_records","emg_samples","hand_samples","game_events","upload_queue");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `rehab_records`");
      _db.execSQL("DELETE FROM `emg_samples`");
      _db.execSQL("DELETE FROM `hand_samples`");
      _db.execSQL("DELETE FROM `game_events`");
      _db.execSQL("DELETE FROM `upload_queue`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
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
    _typeConvertersMap.put(RehabDao.class, RehabDao_Impl.getRequiredConverters());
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
  public RehabDao rehabDao() {
    if (_rehabDao != null) {
      return _rehabDao;
    } else {
      synchronized(this) {
        if(_rehabDao == null) {
          _rehabDao = new RehabDao_Impl(this);
        }
        return _rehabDao;
      }
    }
  }
}
