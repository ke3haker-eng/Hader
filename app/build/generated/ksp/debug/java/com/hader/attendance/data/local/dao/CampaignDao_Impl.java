package com.hader.attendance.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.hader.attendance.data.local.entity.CampaignEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CampaignDao_Impl implements CampaignDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CampaignEntity> __insertionAdapterOfCampaignEntity;

  public CampaignDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCampaignEntity = new EntityInsertionAdapter<CampaignEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `campaigns` (`id`,`name`,`memberLabel`,`ownerEmail`,`startTimeHhmm`,`endTimeHhmm`,`graceMinutes`,`faceRecognitionEnabled`,`requireBiometricOnStart`,`updatedAtMillis`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CampaignEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getMemberLabel());
        if (entity.getOwnerEmail() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getOwnerEmail());
        }
        statement.bindString(5, entity.getStartTimeHhmm());
        statement.bindString(6, entity.getEndTimeHhmm());
        statement.bindLong(7, entity.getGraceMinutes());
        final int _tmp = entity.getFaceRecognitionEnabled() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.getRequireBiometricOnStart() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindLong(10, entity.getUpdatedAtMillis());
      }
    };
  }

  @Override
  public Object upsert(final CampaignEntity campaign,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCampaignEntity.insert(campaign);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<CampaignEntity> observeCampaign() {
    final String _sql = "SELECT * FROM campaigns LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"campaigns"}, new Callable<CampaignEntity>() {
      @Override
      @Nullable
      public CampaignEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMemberLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "memberLabel");
          final int _cursorIndexOfOwnerEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "ownerEmail");
          final int _cursorIndexOfStartTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "startTimeHhmm");
          final int _cursorIndexOfEndTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "endTimeHhmm");
          final int _cursorIndexOfGraceMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "graceMinutes");
          final int _cursorIndexOfFaceRecognitionEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "faceRecognitionEnabled");
          final int _cursorIndexOfRequireBiometricOnStart = CursorUtil.getColumnIndexOrThrow(_cursor, "requireBiometricOnStart");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final CampaignEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMemberLabel;
            _tmpMemberLabel = _cursor.getString(_cursorIndexOfMemberLabel);
            final String _tmpOwnerEmail;
            if (_cursor.isNull(_cursorIndexOfOwnerEmail)) {
              _tmpOwnerEmail = null;
            } else {
              _tmpOwnerEmail = _cursor.getString(_cursorIndexOfOwnerEmail);
            }
            final String _tmpStartTimeHhmm;
            _tmpStartTimeHhmm = _cursor.getString(_cursorIndexOfStartTimeHhmm);
            final String _tmpEndTimeHhmm;
            _tmpEndTimeHhmm = _cursor.getString(_cursorIndexOfEndTimeHhmm);
            final int _tmpGraceMinutes;
            _tmpGraceMinutes = _cursor.getInt(_cursorIndexOfGraceMinutes);
            final boolean _tmpFaceRecognitionEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfFaceRecognitionEnabled);
            _tmpFaceRecognitionEnabled = _tmp != 0;
            final boolean _tmpRequireBiometricOnStart;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfRequireBiometricOnStart);
            _tmpRequireBiometricOnStart = _tmp_1 != 0;
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _result = new CampaignEntity(_tmpId,_tmpName,_tmpMemberLabel,_tmpOwnerEmail,_tmpStartTimeHhmm,_tmpEndTimeHhmm,_tmpGraceMinutes,_tmpFaceRecognitionEnabled,_tmpRequireBiometricOnStart,_tmpUpdatedAtMillis);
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
  public Object getCampaign(final Continuation<? super CampaignEntity> $completion) {
    final String _sql = "SELECT * FROM campaigns LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CampaignEntity>() {
      @Override
      @Nullable
      public CampaignEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMemberLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "memberLabel");
          final int _cursorIndexOfOwnerEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "ownerEmail");
          final int _cursorIndexOfStartTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "startTimeHhmm");
          final int _cursorIndexOfEndTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "endTimeHhmm");
          final int _cursorIndexOfGraceMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "graceMinutes");
          final int _cursorIndexOfFaceRecognitionEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "faceRecognitionEnabled");
          final int _cursorIndexOfRequireBiometricOnStart = CursorUtil.getColumnIndexOrThrow(_cursor, "requireBiometricOnStart");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final CampaignEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMemberLabel;
            _tmpMemberLabel = _cursor.getString(_cursorIndexOfMemberLabel);
            final String _tmpOwnerEmail;
            if (_cursor.isNull(_cursorIndexOfOwnerEmail)) {
              _tmpOwnerEmail = null;
            } else {
              _tmpOwnerEmail = _cursor.getString(_cursorIndexOfOwnerEmail);
            }
            final String _tmpStartTimeHhmm;
            _tmpStartTimeHhmm = _cursor.getString(_cursorIndexOfStartTimeHhmm);
            final String _tmpEndTimeHhmm;
            _tmpEndTimeHhmm = _cursor.getString(_cursorIndexOfEndTimeHhmm);
            final int _tmpGraceMinutes;
            _tmpGraceMinutes = _cursor.getInt(_cursorIndexOfGraceMinutes);
            final boolean _tmpFaceRecognitionEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfFaceRecognitionEnabled);
            _tmpFaceRecognitionEnabled = _tmp != 0;
            final boolean _tmpRequireBiometricOnStart;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfRequireBiometricOnStart);
            _tmpRequireBiometricOnStart = _tmp_1 != 0;
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _result = new CampaignEntity(_tmpId,_tmpName,_tmpMemberLabel,_tmpOwnerEmail,_tmpStartTimeHhmm,_tmpEndTimeHhmm,_tmpGraceMinutes,_tmpFaceRecognitionEnabled,_tmpRequireBiometricOnStart,_tmpUpdatedAtMillis);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
