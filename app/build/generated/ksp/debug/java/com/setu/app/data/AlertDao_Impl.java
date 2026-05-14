package com.setu.app.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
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
public final class AlertDao_Impl implements AlertDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Alert> __insertionAdapterOfAlert;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public AlertDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAlert = new EntityInsertionAdapter<Alert>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `alerts` (`id`,`raisedAtMillis`,`raisedByName`,`latitude`,`longitude`,`accuracyMeters`,`audioFilePath`,`status`,`notifiedVolunteerCount`,`notifiedCircleCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Alert entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRaisedAtMillis());
        statement.bindString(3, entity.getRaisedByName());
        statement.bindDouble(4, entity.getLatitude());
        statement.bindDouble(5, entity.getLongitude());
        statement.bindDouble(6, entity.getAccuracyMeters());
        if (entity.getAudioFilePath() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getAudioFilePath());
        }
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getNotifiedVolunteerCount());
        statement.bindLong(10, entity.getNotifiedCircleCount());
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE alerts SET status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM alerts WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Alert alert, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfAlert.insertAndReturnId(alert);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final long id, final String status,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Alert>> observeAll() {
    final String _sql = "SELECT * FROM alerts ORDER BY raisedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"alerts"}, new Callable<List<Alert>>() {
      @Override
      @NonNull
      public List<Alert> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRaisedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "raisedAtMillis");
          final int _cursorIndexOfRaisedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "raisedByName");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfAccuracyMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracyMeters");
          final int _cursorIndexOfAudioFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "audioFilePath");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfNotifiedVolunteerCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notifiedVolunteerCount");
          final int _cursorIndexOfNotifiedCircleCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notifiedCircleCount");
          final List<Alert> _result = new ArrayList<Alert>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Alert _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRaisedAtMillis;
            _tmpRaisedAtMillis = _cursor.getLong(_cursorIndexOfRaisedAtMillis);
            final String _tmpRaisedByName;
            _tmpRaisedByName = _cursor.getString(_cursorIndexOfRaisedByName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpAccuracyMeters;
            _tmpAccuracyMeters = _cursor.getFloat(_cursorIndexOfAccuracyMeters);
            final String _tmpAudioFilePath;
            if (_cursor.isNull(_cursorIndexOfAudioFilePath)) {
              _tmpAudioFilePath = null;
            } else {
              _tmpAudioFilePath = _cursor.getString(_cursorIndexOfAudioFilePath);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpNotifiedVolunteerCount;
            _tmpNotifiedVolunteerCount = _cursor.getInt(_cursorIndexOfNotifiedVolunteerCount);
            final int _tmpNotifiedCircleCount;
            _tmpNotifiedCircleCount = _cursor.getInt(_cursorIndexOfNotifiedCircleCount);
            _item = new Alert(_tmpId,_tmpRaisedAtMillis,_tmpRaisedByName,_tmpLatitude,_tmpLongitude,_tmpAccuracyMeters,_tmpAudioFilePath,_tmpStatus,_tmpNotifiedVolunteerCount,_tmpNotifiedCircleCount);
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
  public Flow<List<Alert>> observeByStatus(final String status) {
    final String _sql = "SELECT * FROM alerts WHERE status = ? ORDER BY raisedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, status);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"alerts"}, new Callable<List<Alert>>() {
      @Override
      @NonNull
      public List<Alert> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRaisedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "raisedAtMillis");
          final int _cursorIndexOfRaisedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "raisedByName");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfAccuracyMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracyMeters");
          final int _cursorIndexOfAudioFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "audioFilePath");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfNotifiedVolunteerCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notifiedVolunteerCount");
          final int _cursorIndexOfNotifiedCircleCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notifiedCircleCount");
          final List<Alert> _result = new ArrayList<Alert>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Alert _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRaisedAtMillis;
            _tmpRaisedAtMillis = _cursor.getLong(_cursorIndexOfRaisedAtMillis);
            final String _tmpRaisedByName;
            _tmpRaisedByName = _cursor.getString(_cursorIndexOfRaisedByName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpAccuracyMeters;
            _tmpAccuracyMeters = _cursor.getFloat(_cursorIndexOfAccuracyMeters);
            final String _tmpAudioFilePath;
            if (_cursor.isNull(_cursorIndexOfAudioFilePath)) {
              _tmpAudioFilePath = null;
            } else {
              _tmpAudioFilePath = _cursor.getString(_cursorIndexOfAudioFilePath);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpNotifiedVolunteerCount;
            _tmpNotifiedVolunteerCount = _cursor.getInt(_cursorIndexOfNotifiedVolunteerCount);
            final int _tmpNotifiedCircleCount;
            _tmpNotifiedCircleCount = _cursor.getInt(_cursorIndexOfNotifiedCircleCount);
            _item = new Alert(_tmpId,_tmpRaisedAtMillis,_tmpRaisedByName,_tmpLatitude,_tmpLongitude,_tmpAccuracyMeters,_tmpAudioFilePath,_tmpStatus,_tmpNotifiedVolunteerCount,_tmpNotifiedCircleCount);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
