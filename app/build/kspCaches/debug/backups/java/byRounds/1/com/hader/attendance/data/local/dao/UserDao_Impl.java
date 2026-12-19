package com.hader.attendance.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.hader.attendance.data.local.entity.UserEntity;
import java.lang.Class;
import java.lang.Exception;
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
public final class UserDao_Impl implements UserDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserEntity> __insertionAdapterOfUserEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSupervisor;

  public UserDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserEntity = new EntityInsertionAdapter<UserEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_users` (`id`,`campaignId`,`fullName`,`role`,`accessCode`,`phone`,`email`,`canScanQr`,`canAddPeople`,`canExport`,`canDeleteAttendance`,`canEditSettings`,`faceSignature`,`isActive`,`linkedPersonId`,`createdAtMillis`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getFullName());
        statement.bindString(4, entity.getRole());
        statement.bindString(5, entity.getAccessCode());
        if (entity.getPhone() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getEmail());
        }
        final int _tmp = entity.getCanScanQr() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.getCanAddPeople() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        final int _tmp_2 = entity.getCanExport() ? 1 : 0;
        statement.bindLong(10, _tmp_2);
        final int _tmp_3 = entity.getCanDeleteAttendance() ? 1 : 0;
        statement.bindLong(11, _tmp_3);
        final int _tmp_4 = entity.getCanEditSettings() ? 1 : 0;
        statement.bindLong(12, _tmp_4);
        if (entity.getFaceSignature() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getFaceSignature());
        }
        final int _tmp_5 = entity.isActive() ? 1 : 0;
        statement.bindLong(14, _tmp_5);
        if (entity.getLinkedPersonId() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getLinkedPersonId());
        }
        statement.bindLong(16, entity.getCreatedAtMillis());
      }
    };
    this.__preparedStmtOfDeleteSupervisor = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM app_users WHERE id = ? AND role != 'OWNER'";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final UserEntity user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserEntity.insert(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSupervisor(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSupervisor.acquire();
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
          __preparedStmtOfDeleteSupervisor.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserEntity>> observeUsers() {
    final String _sql = "SELECT * FROM app_users ORDER BY role ASC, createdAtMillis ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"app_users"}, new Callable<List<UserEntity>>() {
      @Override
      @NonNull
      public List<UserEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "fullName");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfAccessCode = CursorUtil.getColumnIndexOrThrow(_cursor, "accessCode");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfCanScanQr = CursorUtil.getColumnIndexOrThrow(_cursor, "canScanQr");
          final int _cursorIndexOfCanAddPeople = CursorUtil.getColumnIndexOrThrow(_cursor, "canAddPeople");
          final int _cursorIndexOfCanExport = CursorUtil.getColumnIndexOrThrow(_cursor, "canExport");
          final int _cursorIndexOfCanDeleteAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "canDeleteAttendance");
          final int _cursorIndexOfCanEditSettings = CursorUtil.getColumnIndexOrThrow(_cursor, "canEditSettings");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfLinkedPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedPersonId");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final List<UserEntity> _result = new ArrayList<UserEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpFullName;
            _tmpFullName = _cursor.getString(_cursorIndexOfFullName);
            final String _tmpRole;
            _tmpRole = _cursor.getString(_cursorIndexOfRole);
            final String _tmpAccessCode;
            _tmpAccessCode = _cursor.getString(_cursorIndexOfAccessCode);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final boolean _tmpCanScanQr;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCanScanQr);
            _tmpCanScanQr = _tmp != 0;
            final boolean _tmpCanAddPeople;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCanAddPeople);
            _tmpCanAddPeople = _tmp_1 != 0;
            final boolean _tmpCanExport;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfCanExport);
            _tmpCanExport = _tmp_2 != 0;
            final boolean _tmpCanDeleteAttendance;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfCanDeleteAttendance);
            _tmpCanDeleteAttendance = _tmp_3 != 0;
            final boolean _tmpCanEditSettings;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfCanEditSettings);
            _tmpCanEditSettings = _tmp_4 != 0;
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsActive;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_5 != 0;
            final String _tmpLinkedPersonId;
            if (_cursor.isNull(_cursorIndexOfLinkedPersonId)) {
              _tmpLinkedPersonId = null;
            } else {
              _tmpLinkedPersonId = _cursor.getString(_cursorIndexOfLinkedPersonId);
            }
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            _item = new UserEntity(_tmpId,_tmpCampaignId,_tmpFullName,_tmpRole,_tmpAccessCode,_tmpPhone,_tmpEmail,_tmpCanScanQr,_tmpCanAddPeople,_tmpCanExport,_tmpCanDeleteAttendance,_tmpCanEditSettings,_tmpFaceSignature,_tmpIsActive,_tmpLinkedPersonId,_tmpCreatedAtMillis);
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
  public Object getAllUsers(final Continuation<? super List<UserEntity>> $completion) {
    final String _sql = "SELECT * FROM app_users";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserEntity>>() {
      @Override
      @NonNull
      public List<UserEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "fullName");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfAccessCode = CursorUtil.getColumnIndexOrThrow(_cursor, "accessCode");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfCanScanQr = CursorUtil.getColumnIndexOrThrow(_cursor, "canScanQr");
          final int _cursorIndexOfCanAddPeople = CursorUtil.getColumnIndexOrThrow(_cursor, "canAddPeople");
          final int _cursorIndexOfCanExport = CursorUtil.getColumnIndexOrThrow(_cursor, "canExport");
          final int _cursorIndexOfCanDeleteAttendance = CursorUtil.getColumnIndexOrThrow(_cursor, "canDeleteAttendance");
          final int _cursorIndexOfCanEditSettings = CursorUtil.getColumnIndexOrThrow(_cursor, "canEditSettings");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfLinkedPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "linkedPersonId");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final List<UserEntity> _result = new ArrayList<UserEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpFullName;
            _tmpFullName = _cursor.getString(_cursorIndexOfFullName);
            final String _tmpRole;
            _tmpRole = _cursor.getString(_cursorIndexOfRole);
            final String _tmpAccessCode;
            _tmpAccessCode = _cursor.getString(_cursorIndexOfAccessCode);
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpEmail;
            if (_cursor.isNull(_cursorIndexOfEmail)) {
              _tmpEmail = null;
            } else {
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            }
            final boolean _tmpCanScanQr;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCanScanQr);
            _tmpCanScanQr = _tmp != 0;
            final boolean _tmpCanAddPeople;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCanAddPeople);
            _tmpCanAddPeople = _tmp_1 != 0;
            final boolean _tmpCanExport;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfCanExport);
            _tmpCanExport = _tmp_2 != 0;
            final boolean _tmpCanDeleteAttendance;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfCanDeleteAttendance);
            _tmpCanDeleteAttendance = _tmp_3 != 0;
            final boolean _tmpCanEditSettings;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfCanEditSettings);
            _tmpCanEditSettings = _tmp_4 != 0;
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsActive;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_5 != 0;
            final String _tmpLinkedPersonId;
            if (_cursor.isNull(_cursorIndexOfLinkedPersonId)) {
              _tmpLinkedPersonId = null;
            } else {
              _tmpLinkedPersonId = _cursor.getString(_cursorIndexOfLinkedPersonId);
            }
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            _item = new UserEntity(_tmpId,_tmpCampaignId,_tmpFullName,_tmpRole,_tmpAccessCode,_tmpPhone,_tmpEmail,_tmpCanScanQr,_tmpCanAddPeople,_tmpCanExport,_tmpCanDeleteAttendance,_tmpCanEditSettings,_tmpFaceSignature,_tmpIsActive,_tmpLinkedPersonId,_tmpCreatedAtMillis);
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
