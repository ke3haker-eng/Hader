package com.hader.attendance.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.hader.attendance.data.local.entity.AttendanceEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class AttendanceDao_Impl implements AttendanceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AttendanceEntity> __insertionAdapterOfAttendanceEntity;

  private final EntityInsertionAdapter<AttendanceEntity> __insertionAdapterOfAttendanceEntity_1;

  private final EntityDeletionOrUpdateAdapter<AttendanceEntity> __updateAdapterOfAttendanceEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public AttendanceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAttendanceEntity = new EntityInsertionAdapter<AttendanceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `attendance_records` (`id`,`campaignId`,`personId`,`personNameSnapshot`,`attendanceDate`,`checkInTimeMillis`,`checkOutTimeMillis`,`status`,`lateMinutes`,`method`,`recordedByUserId`,`recordedByName`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AttendanceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getPersonId());
        statement.bindString(4, entity.getPersonNameSnapshot());
        statement.bindString(5, entity.getAttendanceDate());
        statement.bindLong(6, entity.getCheckInTimeMillis());
        if (entity.getCheckOutTimeMillis() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getCheckOutTimeMillis());
        }
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getLateMinutes());
        statement.bindString(10, entity.getMethod());
        statement.bindString(11, entity.getRecordedByUserId());
        statement.bindString(12, entity.getRecordedByName());
        final int _tmp = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp);
      }
    };
    this.__insertionAdapterOfAttendanceEntity_1 = new EntityInsertionAdapter<AttendanceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `attendance_records` (`id`,`campaignId`,`personId`,`personNameSnapshot`,`attendanceDate`,`checkInTimeMillis`,`checkOutTimeMillis`,`status`,`lateMinutes`,`method`,`recordedByUserId`,`recordedByName`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AttendanceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getPersonId());
        statement.bindString(4, entity.getPersonNameSnapshot());
        statement.bindString(5, entity.getAttendanceDate());
        statement.bindLong(6, entity.getCheckInTimeMillis());
        if (entity.getCheckOutTimeMillis() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getCheckOutTimeMillis());
        }
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getLateMinutes());
        statement.bindString(10, entity.getMethod());
        statement.bindString(11, entity.getRecordedByUserId());
        statement.bindString(12, entity.getRecordedByName());
        final int _tmp = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp);
      }
    };
    this.__updateAdapterOfAttendanceEntity = new EntityDeletionOrUpdateAdapter<AttendanceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `attendance_records` SET `id` = ?,`campaignId` = ?,`personId` = ?,`personNameSnapshot` = ?,`attendanceDate` = ?,`checkInTimeMillis` = ?,`checkOutTimeMillis` = ?,`status` = ?,`lateMinutes` = ?,`method` = ?,`recordedByUserId` = ?,`recordedByName` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AttendanceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getPersonId());
        statement.bindString(4, entity.getPersonNameSnapshot());
        statement.bindString(5, entity.getAttendanceDate());
        statement.bindLong(6, entity.getCheckInTimeMillis());
        if (entity.getCheckOutTimeMillis() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getCheckOutTimeMillis());
        }
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getLateMinutes());
        statement.bindString(10, entity.getMethod());
        statement.bindString(11, entity.getRecordedByUserId());
        statement.bindString(12, entity.getRecordedByName());
        final int _tmp = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp);
        statement.bindString(14, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM attendance_records WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertStrict(final AttendanceEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAttendanceEntity.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertIgnore(final AttendanceEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAttendanceEntity_1.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final AttendanceEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfAttendanceEntity.handle(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AttendanceEntity>> observeAll() {
    final String _sql = "SELECT * FROM attendance_records ORDER BY checkInTimeMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"attendance_records"}, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Flow<List<AttendanceEntity>> observeByDate(final String date) {
    final String _sql = "SELECT * FROM attendance_records WHERE attendanceDate = ? ORDER BY checkInTimeMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"attendance_records"}, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Flow<List<AttendanceEntity>> observeByPerson(final String personId) {
    final String _sql = "SELECT * FROM attendance_records WHERE personId = ? ORDER BY attendanceDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, personId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"attendance_records"}, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Object getRecordsForPerson(final String personId,
      final Continuation<? super List<AttendanceEntity>> $completion) {
    final String _sql = "SELECT * FROM attendance_records WHERE personId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, personId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Object findTodayRecord(final String personId, final String date,
      final Continuation<? super AttendanceEntity> $completion) {
    final String _sql = "SELECT * FROM attendance_records WHERE personId = ? AND attendanceDate = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, personId);
    _argIndex = 2;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AttendanceEntity>() {
      @Override
      @Nullable
      public AttendanceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final AttendanceEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _result = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Object getAll(final Continuation<? super List<AttendanceEntity>> $completion) {
    final String _sql = "SELECT * FROM attendance_records";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Object getUnsynced(final Continuation<? super List<AttendanceEntity>> $completion) {
    final String _sql = "SELECT * FROM attendance_records WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AttendanceEntity>>() {
      @Override
      @NonNull
      public List<AttendanceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfPersonNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "personNameSnapshot");
          final int _cursorIndexOfAttendanceDate = CursorUtil.getColumnIndexOrThrow(_cursor, "attendanceDate");
          final int _cursorIndexOfCheckInTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkInTimeMillis");
          final int _cursorIndexOfCheckOutTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "checkOutTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLateMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateMinutes");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfRecordedByUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByUserId");
          final int _cursorIndexOfRecordedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedByName");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final List<AttendanceEntity> _result = new ArrayList<AttendanceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AttendanceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final String _tmpPersonNameSnapshot;
            _tmpPersonNameSnapshot = _cursor.getString(_cursorIndexOfPersonNameSnapshot);
            final String _tmpAttendanceDate;
            _tmpAttendanceDate = _cursor.getString(_cursorIndexOfAttendanceDate);
            final long _tmpCheckInTimeMillis;
            _tmpCheckInTimeMillis = _cursor.getLong(_cursorIndexOfCheckInTimeMillis);
            final Long _tmpCheckOutTimeMillis;
            if (_cursor.isNull(_cursorIndexOfCheckOutTimeMillis)) {
              _tmpCheckOutTimeMillis = null;
            } else {
              _tmpCheckOutTimeMillis = _cursor.getLong(_cursorIndexOfCheckOutTimeMillis);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpLateMinutes;
            _tmpLateMinutes = _cursor.getInt(_cursorIndexOfLateMinutes);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpRecordedByUserId;
            _tmpRecordedByUserId = _cursor.getString(_cursorIndexOfRecordedByUserId);
            final String _tmpRecordedByName;
            _tmpRecordedByName = _cursor.getString(_cursorIndexOfRecordedByName);
            final boolean _tmpSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp != 0;
            _item = new AttendanceEntity(_tmpId,_tmpCampaignId,_tmpPersonId,_tmpPersonNameSnapshot,_tmpAttendanceDate,_tmpCheckInTimeMillis,_tmpCheckOutTimeMillis,_tmpStatus,_tmpLateMinutes,_tmpMethod,_tmpRecordedByUserId,_tmpRecordedByName,_tmpSynced);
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
  public Object markSynced(final List<String> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE attendance_records SET synced = 1 WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (String _item : ids) {
          _stmt.bindString(_argIndex, _item);
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
