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
import com.hader.attendance.data.local.entity.PersonEntity;
import java.lang.Class;
import java.lang.Exception;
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
public final class PersonDao_Impl implements PersonDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PersonEntity> __insertionAdapterOfPersonEntity;

  private final EntityInsertionAdapter<PersonEntity> __insertionAdapterOfPersonEntity_1;

  private final EntityDeletionOrUpdateAdapter<PersonEntity> __updateAdapterOfPersonEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public PersonDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPersonEntity = new EntityInsertionAdapter<PersonEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `people` (`id`,`campaignId`,`qrCode`,`firstName`,`fatherName`,`familyName`,`nationalId`,`phone`,`email`,`faceSignature`,`isPlaceholder`,`xpPoints`,`synced`,`createdAtMillis`,`updatedAtMillis`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getQrCode());
        statement.bindString(4, entity.getFirstName());
        statement.bindString(5, entity.getFatherName());
        statement.bindString(6, entity.getFamilyName());
        if (entity.getNationalId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNationalId());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getEmail());
        }
        if (entity.getFaceSignature() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getFaceSignature());
        }
        final int _tmp = entity.isPlaceholder() ? 1 : 0;
        statement.bindLong(11, _tmp);
        statement.bindLong(12, entity.getXpPoints());
        final int _tmp_1 = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        statement.bindLong(14, entity.getCreatedAtMillis());
        statement.bindLong(15, entity.getUpdatedAtMillis());
      }
    };
    this.__insertionAdapterOfPersonEntity_1 = new EntityInsertionAdapter<PersonEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `people` (`id`,`campaignId`,`qrCode`,`firstName`,`fatherName`,`familyName`,`nationalId`,`phone`,`email`,`faceSignature`,`isPlaceholder`,`xpPoints`,`synced`,`createdAtMillis`,`updatedAtMillis`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getQrCode());
        statement.bindString(4, entity.getFirstName());
        statement.bindString(5, entity.getFatherName());
        statement.bindString(6, entity.getFamilyName());
        if (entity.getNationalId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNationalId());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getEmail());
        }
        if (entity.getFaceSignature() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getFaceSignature());
        }
        final int _tmp = entity.isPlaceholder() ? 1 : 0;
        statement.bindLong(11, _tmp);
        statement.bindLong(12, entity.getXpPoints());
        final int _tmp_1 = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        statement.bindLong(14, entity.getCreatedAtMillis());
        statement.bindLong(15, entity.getUpdatedAtMillis());
      }
    };
    this.__updateAdapterOfPersonEntity = new EntityDeletionOrUpdateAdapter<PersonEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `people` SET `id` = ?,`campaignId` = ?,`qrCode` = ?,`firstName` = ?,`fatherName` = ?,`familyName` = ?,`nationalId` = ?,`phone` = ?,`email` = ?,`faceSignature` = ?,`isPlaceholder` = ?,`xpPoints` = ?,`synced` = ?,`createdAtMillis` = ?,`updatedAtMillis` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCampaignId());
        statement.bindString(3, entity.getQrCode());
        statement.bindString(4, entity.getFirstName());
        statement.bindString(5, entity.getFatherName());
        statement.bindString(6, entity.getFamilyName());
        if (entity.getNationalId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNationalId());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getPhone());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getEmail());
        }
        if (entity.getFaceSignature() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getFaceSignature());
        }
        final int _tmp = entity.isPlaceholder() ? 1 : 0;
        statement.bindLong(11, _tmp);
        statement.bindLong(12, entity.getXpPoints());
        final int _tmp_1 = entity.getSynced() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        statement.bindLong(14, entity.getCreatedAtMillis());
        statement.bindLong(15, entity.getUpdatedAtMillis());
        statement.bindString(16, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM people WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final PersonEntity person, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPersonEntity.insert(person);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAllIgnore(final List<PersonEntity> people,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPersonEntity_1.insert(people);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final PersonEntity person, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPersonEntity.handle(person);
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
  public Flow<List<PersonEntity>> observePeople() {
    final String _sql = "SELECT * FROM people ORDER BY isPlaceholder ASC, firstName ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"people"}, new Callable<List<PersonEntity>>() {
      @Override
      @NonNull
      public List<PersonEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfQrCode = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCode");
          final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "firstName");
          final int _cursorIndexOfFatherName = CursorUtil.getColumnIndexOrThrow(_cursor, "fatherName");
          final int _cursorIndexOfFamilyName = CursorUtil.getColumnIndexOrThrow(_cursor, "familyName");
          final int _cursorIndexOfNationalId = CursorUtil.getColumnIndexOrThrow(_cursor, "nationalId");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsPlaceholder = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaceholder");
          final int _cursorIndexOfXpPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "xpPoints");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<PersonEntity> _result = new ArrayList<PersonEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpQrCode;
            _tmpQrCode = _cursor.getString(_cursorIndexOfQrCode);
            final String _tmpFirstName;
            _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
            final String _tmpFatherName;
            _tmpFatherName = _cursor.getString(_cursorIndexOfFatherName);
            final String _tmpFamilyName;
            _tmpFamilyName = _cursor.getString(_cursorIndexOfFamilyName);
            final String _tmpNationalId;
            if (_cursor.isNull(_cursorIndexOfNationalId)) {
              _tmpNationalId = null;
            } else {
              _tmpNationalId = _cursor.getString(_cursorIndexOfNationalId);
            }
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
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsPlaceholder;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPlaceholder);
            _tmpIsPlaceholder = _tmp != 0;
            final int _tmpXpPoints;
            _tmpXpPoints = _cursor.getInt(_cursorIndexOfXpPoints);
            final boolean _tmpSynced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp_1 != 0;
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new PersonEntity(_tmpId,_tmpCampaignId,_tmpQrCode,_tmpFirstName,_tmpFatherName,_tmpFamilyName,_tmpNationalId,_tmpPhone,_tmpEmail,_tmpFaceSignature,_tmpIsPlaceholder,_tmpXpPoints,_tmpSynced,_tmpCreatedAtMillis,_tmpUpdatedAtMillis);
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
  public Object getAllPeople(final Continuation<? super List<PersonEntity>> $completion) {
    final String _sql = "SELECT * FROM people";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PersonEntity>>() {
      @Override
      @NonNull
      public List<PersonEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfQrCode = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCode");
          final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "firstName");
          final int _cursorIndexOfFatherName = CursorUtil.getColumnIndexOrThrow(_cursor, "fatherName");
          final int _cursorIndexOfFamilyName = CursorUtil.getColumnIndexOrThrow(_cursor, "familyName");
          final int _cursorIndexOfNationalId = CursorUtil.getColumnIndexOrThrow(_cursor, "nationalId");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsPlaceholder = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaceholder");
          final int _cursorIndexOfXpPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "xpPoints");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<PersonEntity> _result = new ArrayList<PersonEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpQrCode;
            _tmpQrCode = _cursor.getString(_cursorIndexOfQrCode);
            final String _tmpFirstName;
            _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
            final String _tmpFatherName;
            _tmpFatherName = _cursor.getString(_cursorIndexOfFatherName);
            final String _tmpFamilyName;
            _tmpFamilyName = _cursor.getString(_cursorIndexOfFamilyName);
            final String _tmpNationalId;
            if (_cursor.isNull(_cursorIndexOfNationalId)) {
              _tmpNationalId = null;
            } else {
              _tmpNationalId = _cursor.getString(_cursorIndexOfNationalId);
            }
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
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsPlaceholder;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPlaceholder);
            _tmpIsPlaceholder = _tmp != 0;
            final int _tmpXpPoints;
            _tmpXpPoints = _cursor.getInt(_cursorIndexOfXpPoints);
            final boolean _tmpSynced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp_1 != 0;
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new PersonEntity(_tmpId,_tmpCampaignId,_tmpQrCode,_tmpFirstName,_tmpFatherName,_tmpFamilyName,_tmpNationalId,_tmpPhone,_tmpEmail,_tmpFaceSignature,_tmpIsPlaceholder,_tmpXpPoints,_tmpSynced,_tmpCreatedAtMillis,_tmpUpdatedAtMillis);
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
  public Object findByQrCode(final String qrCode,
      final Continuation<? super PersonEntity> $completion) {
    final String _sql = "SELECT * FROM people WHERE qrCode = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, qrCode);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PersonEntity>() {
      @Override
      @Nullable
      public PersonEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfQrCode = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCode");
          final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "firstName");
          final int _cursorIndexOfFatherName = CursorUtil.getColumnIndexOrThrow(_cursor, "fatherName");
          final int _cursorIndexOfFamilyName = CursorUtil.getColumnIndexOrThrow(_cursor, "familyName");
          final int _cursorIndexOfNationalId = CursorUtil.getColumnIndexOrThrow(_cursor, "nationalId");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsPlaceholder = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaceholder");
          final int _cursorIndexOfXpPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "xpPoints");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final PersonEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpQrCode;
            _tmpQrCode = _cursor.getString(_cursorIndexOfQrCode);
            final String _tmpFirstName;
            _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
            final String _tmpFatherName;
            _tmpFatherName = _cursor.getString(_cursorIndexOfFatherName);
            final String _tmpFamilyName;
            _tmpFamilyName = _cursor.getString(_cursorIndexOfFamilyName);
            final String _tmpNationalId;
            if (_cursor.isNull(_cursorIndexOfNationalId)) {
              _tmpNationalId = null;
            } else {
              _tmpNationalId = _cursor.getString(_cursorIndexOfNationalId);
            }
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
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsPlaceholder;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPlaceholder);
            _tmpIsPlaceholder = _tmp != 0;
            final int _tmpXpPoints;
            _tmpXpPoints = _cursor.getInt(_cursorIndexOfXpPoints);
            final boolean _tmpSynced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp_1 != 0;
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _result = new PersonEntity(_tmpId,_tmpCampaignId,_tmpQrCode,_tmpFirstName,_tmpFatherName,_tmpFamilyName,_tmpNationalId,_tmpPhone,_tmpEmail,_tmpFaceSignature,_tmpIsPlaceholder,_tmpXpPoints,_tmpSynced,_tmpCreatedAtMillis,_tmpUpdatedAtMillis);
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
  public Object findById(final String id, final Continuation<? super PersonEntity> $completion) {
    final String _sql = "SELECT * FROM people WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PersonEntity>() {
      @Override
      @Nullable
      public PersonEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfQrCode = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCode");
          final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "firstName");
          final int _cursorIndexOfFatherName = CursorUtil.getColumnIndexOrThrow(_cursor, "fatherName");
          final int _cursorIndexOfFamilyName = CursorUtil.getColumnIndexOrThrow(_cursor, "familyName");
          final int _cursorIndexOfNationalId = CursorUtil.getColumnIndexOrThrow(_cursor, "nationalId");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsPlaceholder = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaceholder");
          final int _cursorIndexOfXpPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "xpPoints");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final PersonEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpQrCode;
            _tmpQrCode = _cursor.getString(_cursorIndexOfQrCode);
            final String _tmpFirstName;
            _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
            final String _tmpFatherName;
            _tmpFatherName = _cursor.getString(_cursorIndexOfFatherName);
            final String _tmpFamilyName;
            _tmpFamilyName = _cursor.getString(_cursorIndexOfFamilyName);
            final String _tmpNationalId;
            if (_cursor.isNull(_cursorIndexOfNationalId)) {
              _tmpNationalId = null;
            } else {
              _tmpNationalId = _cursor.getString(_cursorIndexOfNationalId);
            }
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
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsPlaceholder;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPlaceholder);
            _tmpIsPlaceholder = _tmp != 0;
            final int _tmpXpPoints;
            _tmpXpPoints = _cursor.getInt(_cursorIndexOfXpPoints);
            final boolean _tmpSynced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp_1 != 0;
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _result = new PersonEntity(_tmpId,_tmpCampaignId,_tmpQrCode,_tmpFirstName,_tmpFatherName,_tmpFamilyName,_tmpNationalId,_tmpPhone,_tmpEmail,_tmpFaceSignature,_tmpIsPlaceholder,_tmpXpPoints,_tmpSynced,_tmpCreatedAtMillis,_tmpUpdatedAtMillis);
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
  public Object getUnsyncedPeople(final Continuation<? super List<PersonEntity>> $completion) {
    final String _sql = "SELECT * FROM people WHERE synced = 0 AND isPlaceholder = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PersonEntity>>() {
      @Override
      @NonNull
      public List<PersonEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCampaignId = CursorUtil.getColumnIndexOrThrow(_cursor, "campaignId");
          final int _cursorIndexOfQrCode = CursorUtil.getColumnIndexOrThrow(_cursor, "qrCode");
          final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "firstName");
          final int _cursorIndexOfFatherName = CursorUtil.getColumnIndexOrThrow(_cursor, "fatherName");
          final int _cursorIndexOfFamilyName = CursorUtil.getColumnIndexOrThrow(_cursor, "familyName");
          final int _cursorIndexOfNationalId = CursorUtil.getColumnIndexOrThrow(_cursor, "nationalId");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfFaceSignature = CursorUtil.getColumnIndexOrThrow(_cursor, "faceSignature");
          final int _cursorIndexOfIsPlaceholder = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaceholder");
          final int _cursorIndexOfXpPoints = CursorUtil.getColumnIndexOrThrow(_cursor, "xpPoints");
          final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
          final int _cursorIndexOfCreatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMillis");
          final int _cursorIndexOfUpdatedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMillis");
          final List<PersonEntity> _result = new ArrayList<PersonEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCampaignId;
            _tmpCampaignId = _cursor.getString(_cursorIndexOfCampaignId);
            final String _tmpQrCode;
            _tmpQrCode = _cursor.getString(_cursorIndexOfQrCode);
            final String _tmpFirstName;
            _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
            final String _tmpFatherName;
            _tmpFatherName = _cursor.getString(_cursorIndexOfFatherName);
            final String _tmpFamilyName;
            _tmpFamilyName = _cursor.getString(_cursorIndexOfFamilyName);
            final String _tmpNationalId;
            if (_cursor.isNull(_cursorIndexOfNationalId)) {
              _tmpNationalId = null;
            } else {
              _tmpNationalId = _cursor.getString(_cursorIndexOfNationalId);
            }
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
            final String _tmpFaceSignature;
            if (_cursor.isNull(_cursorIndexOfFaceSignature)) {
              _tmpFaceSignature = null;
            } else {
              _tmpFaceSignature = _cursor.getString(_cursorIndexOfFaceSignature);
            }
            final boolean _tmpIsPlaceholder;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPlaceholder);
            _tmpIsPlaceholder = _tmp != 0;
            final int _tmpXpPoints;
            _tmpXpPoints = _cursor.getInt(_cursorIndexOfXpPoints);
            final boolean _tmpSynced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
            _tmpSynced = _tmp_1 != 0;
            final long _tmpCreatedAtMillis;
            _tmpCreatedAtMillis = _cursor.getLong(_cursorIndexOfCreatedAtMillis);
            final long _tmpUpdatedAtMillis;
            _tmpUpdatedAtMillis = _cursor.getLong(_cursorIndexOfUpdatedAtMillis);
            _item = new PersonEntity(_tmpId,_tmpCampaignId,_tmpQrCode,_tmpFirstName,_tmpFatherName,_tmpFamilyName,_tmpNationalId,_tmpPhone,_tmpEmail,_tmpFaceSignature,_tmpIsPlaceholder,_tmpXpPoints,_tmpSynced,_tmpCreatedAtMillis,_tmpUpdatedAtMillis);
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
        _stringBuilder.append("UPDATE people SET synced = 1 WHERE id IN (");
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
