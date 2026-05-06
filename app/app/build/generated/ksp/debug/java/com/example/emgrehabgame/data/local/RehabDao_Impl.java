package com.example.emgrehabgame.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.emgrehabgame.data.model.EmgSample;
import com.example.emgrehabgame.data.model.GameEvent;
import com.example.emgrehabgame.data.model.HandSample;
import com.example.emgrehabgame.data.model.RehabRecord;
import com.example.emgrehabgame.data.model.UploadQueueItem;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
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
public final class RehabDao_Impl implements RehabDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RehabRecord> __insertionAdapterOfRehabRecord;

  private final EntityInsertionAdapter<EmgSample> __insertionAdapterOfEmgSample;

  private final EntityInsertionAdapter<HandSample> __insertionAdapterOfHandSample;

  private final EntityInsertionAdapter<GameEvent> __insertionAdapterOfGameEvent;

  private final EntityInsertionAdapter<UploadQueueItem> __insertionAdapterOfUploadQueueItem;

  private final SharedSQLiteStatement __preparedStmtOfMarkUploaded;

  private final SharedSQLiteStatement __preparedStmtOfRemoveQueue;

  private final SharedSQLiteStatement __preparedStmtOfMarkQueueFail;

  public RehabDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRehabRecord = new EntityInsertionAdapter<RehabRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `rehab_records` (`id`,`patientId`,`startedAt`,`endedAt`,`score`,`hitCount`,`missCount`,`avgEmg`,`maxEmg`,`durationMs`,`videoPath`,`uploaded`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RehabRecord entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPatientId());
        statement.bindLong(3, entity.getStartedAt());
        statement.bindLong(4, entity.getEndedAt());
        statement.bindLong(5, entity.getScore());
        statement.bindLong(6, entity.getHitCount());
        statement.bindLong(7, entity.getMissCount());
        statement.bindDouble(8, entity.getAvgEmg());
        statement.bindLong(9, entity.getMaxEmg());
        statement.bindLong(10, entity.getDurationMs());
        if (entity.getVideoPath() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getVideoPath());
        }
        final int _tmp = entity.getUploaded() ? 1 : 0;
        statement.bindLong(12, _tmp);
      }
    };
    this.__insertionAdapterOfEmgSample = new EntityInsertionAdapter<EmgSample>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `emg_samples` (`localId`,`recordId`,`timestamp`,`rawValue`,`smoothedValue`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final EmgSample entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindString(2, entity.getRecordId());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindLong(4, entity.getRawValue());
        statement.bindDouble(5, entity.getSmoothedValue());
      }
    };
    this.__insertionAdapterOfHandSample = new EntityInsertionAdapter<HandSample>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `hand_samples` (`localId`,`recordId`,`timestamp`,`x`,`y`,`confidence`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HandSample entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindString(2, entity.getRecordId());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindDouble(4, entity.getX());
        statement.bindDouble(5, entity.getY());
        if (entity.getConfidence() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getConfidence());
        }
      }
    };
    this.__insertionAdapterOfGameEvent = new EntityInsertionAdapter<GameEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `game_events` (`localId`,`recordId`,`timestamp`,`x`,`y`,`emgValue`,`hit`,`clickEvent`,`score`,`reactionTimeMs`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final GameEvent entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindString(2, entity.getRecordId());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindDouble(4, entity.getX());
        statement.bindDouble(5, entity.getY());
        statement.bindDouble(6, entity.getEmgValue());
        final int _tmp = entity.getHit() ? 1 : 0;
        statement.bindLong(7, _tmp);
        final int _tmp_1 = entity.getClickEvent() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        statement.bindLong(9, entity.getScore());
        statement.bindLong(10, entity.getReactionTimeMs());
      }
    };
    this.__insertionAdapterOfUploadQueueItem = new EntityInsertionAdapter<UploadQueueItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `upload_queue` (`recordId`,`createdAt`,`retryCount`,`lastError`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UploadQueueItem entity) {
        statement.bindString(1, entity.getRecordId());
        statement.bindLong(2, entity.getCreatedAt());
        statement.bindLong(3, entity.getRetryCount());
        if (entity.getLastError() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getLastError());
        }
      }
    };
    this.__preparedStmtOfMarkUploaded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE rehab_records SET uploaded=? WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfRemoveQueue = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM upload_queue WHERE recordId=?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkQueueFail = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE upload_queue SET retryCount=retryCount+1,lastError=? WHERE recordId=?";
        return _query;
      }
    };
  }

  @Override
  public Object insertRecord(final RehabRecord record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRehabRecord.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertEmg(final List<EmgSample> samples,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfEmgSample.insert(samples);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertHand(final List<HandSample> samples,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfHandSample.insert(samples);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertEvents(final List<GameEvent> events,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfGameEvent.insert(events);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object enqueue(final UploadQueueItem item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUploadQueueItem.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object markUploaded(final String id, final boolean uploaded,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkUploaded.acquire();
        int _argIndex = 1;
        final int _tmp = uploaded ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfMarkUploaded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object removeQueue(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveQueue.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfRemoveQueue.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markQueueFail(final String id, final String error,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkQueueFail.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, error);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfMarkQueueFail.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<RehabRecord>> recordsForPatient(final String patientId) {
    final String _sql = "SELECT * FROM rehab_records WHERE patientId=? ORDER BY startedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, patientId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"rehab_records"}, new Callable<List<RehabRecord>>() {
      @Override
      @NonNull
      public List<RehabRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfHitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hitCount");
          final int _cursorIndexOfMissCount = CursorUtil.getColumnIndexOrThrow(_cursor, "missCount");
          final int _cursorIndexOfAvgEmg = CursorUtil.getColumnIndexOrThrow(_cursor, "avgEmg");
          final int _cursorIndexOfMaxEmg = CursorUtil.getColumnIndexOrThrow(_cursor, "maxEmg");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfVideoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "videoPath");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final List<RehabRecord> _result = new ArrayList<RehabRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RehabRecord _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPatientId;
            _tmpPatientId = _cursor.getString(_cursorIndexOfPatientId);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final int _tmpHitCount;
            _tmpHitCount = _cursor.getInt(_cursorIndexOfHitCount);
            final int _tmpMissCount;
            _tmpMissCount = _cursor.getInt(_cursorIndexOfMissCount);
            final double _tmpAvgEmg;
            _tmpAvgEmg = _cursor.getDouble(_cursorIndexOfAvgEmg);
            final int _tmpMaxEmg;
            _tmpMaxEmg = _cursor.getInt(_cursorIndexOfMaxEmg);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpVideoPath;
            if (_cursor.isNull(_cursorIndexOfVideoPath)) {
              _tmpVideoPath = null;
            } else {
              _tmpVideoPath = _cursor.getString(_cursorIndexOfVideoPath);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            _item = new RehabRecord(_tmpId,_tmpPatientId,_tmpStartedAt,_tmpEndedAt,_tmpScore,_tmpHitCount,_tmpMissCount,_tmpAvgEmg,_tmpMaxEmg,_tmpDurationMs,_tmpVideoPath,_tmpUploaded);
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
  public Object getRecord(final String id, final Continuation<? super RehabRecord> $completion) {
    final String _sql = "SELECT * FROM rehab_records WHERE id=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RehabRecord>() {
      @Override
      @Nullable
      public RehabRecord call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfHitCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hitCount");
          final int _cursorIndexOfMissCount = CursorUtil.getColumnIndexOrThrow(_cursor, "missCount");
          final int _cursorIndexOfAvgEmg = CursorUtil.getColumnIndexOrThrow(_cursor, "avgEmg");
          final int _cursorIndexOfMaxEmg = CursorUtil.getColumnIndexOrThrow(_cursor, "maxEmg");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfVideoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "videoPath");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final RehabRecord _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPatientId;
            _tmpPatientId = _cursor.getString(_cursorIndexOfPatientId);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final int _tmpHitCount;
            _tmpHitCount = _cursor.getInt(_cursorIndexOfHitCount);
            final int _tmpMissCount;
            _tmpMissCount = _cursor.getInt(_cursorIndexOfMissCount);
            final double _tmpAvgEmg;
            _tmpAvgEmg = _cursor.getDouble(_cursorIndexOfAvgEmg);
            final int _tmpMaxEmg;
            _tmpMaxEmg = _cursor.getInt(_cursorIndexOfMaxEmg);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpVideoPath;
            if (_cursor.isNull(_cursorIndexOfVideoPath)) {
              _tmpVideoPath = null;
            } else {
              _tmpVideoPath = _cursor.getString(_cursorIndexOfVideoPath);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            _result = new RehabRecord(_tmpId,_tmpPatientId,_tmpStartedAt,_tmpEndedAt,_tmpScore,_tmpHitCount,_tmpMissCount,_tmpAvgEmg,_tmpMaxEmg,_tmpDurationMs,_tmpVideoPath,_tmpUploaded);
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
  public Object getEmg(final String id, final Continuation<? super List<EmgSample>> $completion) {
    final String _sql = "SELECT * FROM emg_samples WHERE recordId=? ORDER BY timestamp";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<EmgSample>>() {
      @Override
      @NonNull
      public List<EmgSample> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfRawValue = CursorUtil.getColumnIndexOrThrow(_cursor, "rawValue");
          final int _cursorIndexOfSmoothedValue = CursorUtil.getColumnIndexOrThrow(_cursor, "smoothedValue");
          final List<EmgSample> _result = new ArrayList<EmgSample>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EmgSample _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpRawValue;
            _tmpRawValue = _cursor.getInt(_cursorIndexOfRawValue);
            final double _tmpSmoothedValue;
            _tmpSmoothedValue = _cursor.getDouble(_cursorIndexOfSmoothedValue);
            _item = new EmgSample(_tmpLocalId,_tmpRecordId,_tmpTimestamp,_tmpRawValue,_tmpSmoothedValue);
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
  public Object getHand(final String id, final Continuation<? super List<HandSample>> $completion) {
    final String _sql = "SELECT * FROM hand_samples WHERE recordId=? ORDER BY timestamp";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HandSample>>() {
      @Override
      @NonNull
      public List<HandSample> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfX = CursorUtil.getColumnIndexOrThrow(_cursor, "x");
          final int _cursorIndexOfY = CursorUtil.getColumnIndexOrThrow(_cursor, "y");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final List<HandSample> _result = new ArrayList<HandSample>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HandSample _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpX;
            _tmpX = _cursor.getFloat(_cursorIndexOfX);
            final float _tmpY;
            _tmpY = _cursor.getFloat(_cursorIndexOfY);
            final Float _tmpConfidence;
            if (_cursor.isNull(_cursorIndexOfConfidence)) {
              _tmpConfidence = null;
            } else {
              _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            }
            _item = new HandSample(_tmpLocalId,_tmpRecordId,_tmpTimestamp,_tmpX,_tmpY,_tmpConfidence);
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
  public Object getEvents(final String id,
      final Continuation<? super List<GameEvent>> $completion) {
    final String _sql = "SELECT * FROM game_events WHERE recordId=? ORDER BY timestamp";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameEvent>>() {
      @Override
      @NonNull
      public List<GameEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfX = CursorUtil.getColumnIndexOrThrow(_cursor, "x");
          final int _cursorIndexOfY = CursorUtil.getColumnIndexOrThrow(_cursor, "y");
          final int _cursorIndexOfEmgValue = CursorUtil.getColumnIndexOrThrow(_cursor, "emgValue");
          final int _cursorIndexOfHit = CursorUtil.getColumnIndexOrThrow(_cursor, "hit");
          final int _cursorIndexOfClickEvent = CursorUtil.getColumnIndexOrThrow(_cursor, "clickEvent");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfReactionTimeMs = CursorUtil.getColumnIndexOrThrow(_cursor, "reactionTimeMs");
          final List<GameEvent> _result = new ArrayList<GameEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameEvent _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpX;
            _tmpX = _cursor.getFloat(_cursorIndexOfX);
            final float _tmpY;
            _tmpY = _cursor.getFloat(_cursorIndexOfY);
            final double _tmpEmgValue;
            _tmpEmgValue = _cursor.getDouble(_cursorIndexOfEmgValue);
            final boolean _tmpHit;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHit);
            _tmpHit = _tmp != 0;
            final boolean _tmpClickEvent;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfClickEvent);
            _tmpClickEvent = _tmp_1 != 0;
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final long _tmpReactionTimeMs;
            _tmpReactionTimeMs = _cursor.getLong(_cursorIndexOfReactionTimeMs);
            _item = new GameEvent(_tmpLocalId,_tmpRecordId,_tmpTimestamp,_tmpX,_tmpY,_tmpEmgValue,_tmpHit,_tmpClickEvent,_tmpScore,_tmpReactionTimeMs);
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
  public Object queueItems(final Continuation<? super List<UploadQueueItem>> $completion) {
    final String _sql = "SELECT * FROM upload_queue ORDER BY createdAt";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UploadQueueItem>>() {
      @Override
      @NonNull
      public List<UploadQueueItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRetryCount = CursorUtil.getColumnIndexOrThrow(_cursor, "retryCount");
          final int _cursorIndexOfLastError = CursorUtil.getColumnIndexOrThrow(_cursor, "lastError");
          final List<UploadQueueItem> _result = new ArrayList<UploadQueueItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UploadQueueItem _item;
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final int _tmpRetryCount;
            _tmpRetryCount = _cursor.getInt(_cursorIndexOfRetryCount);
            final String _tmpLastError;
            if (_cursor.isNull(_cursorIndexOfLastError)) {
              _tmpLastError = null;
            } else {
              _tmpLastError = _cursor.getString(_cursorIndexOfLastError);
            }
            _item = new UploadQueueItem(_tmpRecordId,_tmpCreatedAt,_tmpRetryCount,_tmpLastError);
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
