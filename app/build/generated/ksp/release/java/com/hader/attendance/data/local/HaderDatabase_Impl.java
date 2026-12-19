package com.hader.attendance.data.local;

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
import com.hader.attendance.data.local.dao.AttendanceDao;
import com.hader.attendance.data.local.dao.AttendanceDao_Impl;
import com.hader.attendance.data.local.dao.AuditLogDao;
import com.hader.attendance.data.local.dao.AuditLogDao_Impl;
import com.hader.attendance.data.local.dao.CampaignDao;
import com.hader.attendance.data.local.dao.CampaignDao_Impl;
import com.hader.attendance.data.local.dao.PersonDao;
import com.hader.attendance.data.local.dao.PersonDao_Impl;
import com.hader.attendance.data.local.dao.UserDao;
import com.hader.attendance.data.local.dao.UserDao_Impl;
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
public final class HaderDatabase_Impl extends HaderDatabase {
  private volatile CampaignDao _campaignDao;

  private volatile UserDao _userDao;

  private volatile PersonDao _personDao;

  private volatile AttendanceDao _attendanceDao;

  private volatile AuditLogDao _auditLogDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `campaigns` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `memberLabel` TEXT NOT NULL, `ownerEmail` TEXT, `startTimeHhmm` TEXT NOT NULL, `endTimeHhmm` TEXT NOT NULL, `graceMinutes` INTEGER NOT NULL, `faceRecognitionEnabled` INTEGER NOT NULL, `requireBiometricOnStart` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_users` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `fullName` TEXT NOT NULL, `role` TEXT NOT NULL, `accessCode` TEXT NOT NULL, `phone` TEXT, `email` TEXT, `canScanQr` INTEGER NOT NULL, `canAddPeople` INTEGER NOT NULL, `canExport` INTEGER NOT NULL, `canDeleteAttendance` INTEGER NOT NULL, `canEditSettings` INTEGER NOT NULL, `faceSignature` TEXT, `isActive` INTEGER NOT NULL, `linkedPersonId` TEXT, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `people` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `qrCode` TEXT NOT NULL, `firstName` TEXT NOT NULL, `fatherName` TEXT NOT NULL, `familyName` TEXT NOT NULL, `nationalId` TEXT, `phone` TEXT, `email` TEXT, `faceSignature` TEXT, `isPlaceholder` INTEGER NOT NULL, `xpPoints` INTEGER NOT NULL, `synced` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_people_qrCode` ON `people` (`qrCode`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `attendance_records` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `personId` TEXT NOT NULL, `personNameSnapshot` TEXT NOT NULL, `attendanceDate` TEXT NOT NULL, `checkInTimeMillis` INTEGER NOT NULL, `checkOutTimeMillis` INTEGER, `status` TEXT NOT NULL, `lateMinutes` INTEGER NOT NULL, `method` TEXT NOT NULL, `recordedByUserId` TEXT NOT NULL, `recordedByName` TEXT NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_attendance_records_personId_attendanceDate` ON `attendance_records` (`personId`, `attendanceDate`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `audit_logs` (`id` TEXT NOT NULL, `campaignId` TEXT NOT NULL, `actorUserId` TEXT NOT NULL, `actorName` TEXT NOT NULL, `actionType` TEXT NOT NULL, `description` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'bd9a662385fa93fb43d82668a62b1937')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `campaigns`");
        db.execSQL("DROP TABLE IF EXISTS `app_users`");
        db.execSQL("DROP TABLE IF EXISTS `people`");
        db.execSQL("DROP TABLE IF EXISTS `attendance_records`");
        db.execSQL("DROP TABLE IF EXISTS `audit_logs`");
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
        final HashMap<String, TableInfo.Column> _columnsCampaigns = new HashMap<String, TableInfo.Column>(10);
        _columnsCampaigns.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("memberLabel", new TableInfo.Column("memberLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("ownerEmail", new TableInfo.Column("ownerEmail", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("startTimeHhmm", new TableInfo.Column("startTimeHhmm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("endTimeHhmm", new TableInfo.Column("endTimeHhmm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("graceMinutes", new TableInfo.Column("graceMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("faceRecognitionEnabled", new TableInfo.Column("faceRecognitionEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("requireBiometricOnStart", new TableInfo.Column("requireBiometricOnStart", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCampaigns.put("updatedAtMillis", new TableInfo.Column("updatedAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCampaigns = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCampaigns = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCampaigns = new TableInfo("campaigns", _columnsCampaigns, _foreignKeysCampaigns, _indicesCampaigns);
        final TableInfo _existingCampaigns = TableInfo.read(db, "campaigns");
        if (!_infoCampaigns.equals(_existingCampaigns)) {
          return new RoomOpenHelper.ValidationResult(false, "campaigns(com.hader.attendance.data.local.entity.CampaignEntity).\n"
                  + " Expected:\n" + _infoCampaigns + "\n"
                  + " Found:\n" + _existingCampaigns);
        }
        final HashMap<String, TableInfo.Column> _columnsAppUsers = new HashMap<String, TableInfo.Column>(16);
        _columnsAppUsers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("campaignId", new TableInfo.Column("campaignId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("fullName", new TableInfo.Column("fullName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("role", new TableInfo.Column("role", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("accessCode", new TableInfo.Column("accessCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("phone", new TableInfo.Column("phone", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("email", new TableInfo.Column("email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("canScanQr", new TableInfo.Column("canScanQr", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("canAddPeople", new TableInfo.Column("canAddPeople", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("canExport", new TableInfo.Column("canExport", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("canDeleteAttendance", new TableInfo.Column("canDeleteAttendance", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("canEditSettings", new TableInfo.Column("canEditSettings", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("faceSignature", new TableInfo.Column("faceSignature", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("linkedPersonId", new TableInfo.Column("linkedPersonId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsers.put("createdAtMillis", new TableInfo.Column("createdAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppUsers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppUsers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppUsers = new TableInfo("app_users", _columnsAppUsers, _foreignKeysAppUsers, _indicesAppUsers);
        final TableInfo _existingAppUsers = TableInfo.read(db, "app_users");
        if (!_infoAppUsers.equals(_existingAppUsers)) {
          return new RoomOpenHelper.ValidationResult(false, "app_users(com.hader.attendance.data.local.entity.UserEntity).\n"
                  + " Expected:\n" + _infoAppUsers + "\n"
                  + " Found:\n" + _existingAppUsers);
        }
        final HashMap<String, TableInfo.Column> _columnsPeople = new HashMap<String, TableInfo.Column>(15);
        _columnsPeople.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("campaignId", new TableInfo.Column("campaignId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("qrCode", new TableInfo.Column("qrCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("firstName", new TableInfo.Column("firstName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("fatherName", new TableInfo.Column("fatherName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("familyName", new TableInfo.Column("familyName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("nationalId", new TableInfo.Column("nationalId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("phone", new TableInfo.Column("phone", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("email", new TableInfo.Column("email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("faceSignature", new TableInfo.Column("faceSignature", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("isPlaceholder", new TableInfo.Column("isPlaceholder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("xpPoints", new TableInfo.Column("xpPoints", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("createdAtMillis", new TableInfo.Column("createdAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("updatedAtMillis", new TableInfo.Column("updatedAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPeople = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPeople = new HashSet<TableInfo.Index>(1);
        _indicesPeople.add(new TableInfo.Index("index_people_qrCode", true, Arrays.asList("qrCode"), Arrays.asList("ASC")));
        final TableInfo _infoPeople = new TableInfo("people", _columnsPeople, _foreignKeysPeople, _indicesPeople);
        final TableInfo _existingPeople = TableInfo.read(db, "people");
        if (!_infoPeople.equals(_existingPeople)) {
          return new RoomOpenHelper.ValidationResult(false, "people(com.hader.attendance.data.local.entity.PersonEntity).\n"
                  + " Expected:\n" + _infoPeople + "\n"
                  + " Found:\n" + _existingPeople);
        }
        final HashMap<String, TableInfo.Column> _columnsAttendanceRecords = new HashMap<String, TableInfo.Column>(13);
        _columnsAttendanceRecords.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("campaignId", new TableInfo.Column("campaignId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("personId", new TableInfo.Column("personId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("personNameSnapshot", new TableInfo.Column("personNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("attendanceDate", new TableInfo.Column("attendanceDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("checkInTimeMillis", new TableInfo.Column("checkInTimeMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("checkOutTimeMillis", new TableInfo.Column("checkOutTimeMillis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("lateMinutes", new TableInfo.Column("lateMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("method", new TableInfo.Column("method", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("recordedByUserId", new TableInfo.Column("recordedByUserId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("recordedByName", new TableInfo.Column("recordedByName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAttendanceRecords.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAttendanceRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAttendanceRecords = new HashSet<TableInfo.Index>(1);
        _indicesAttendanceRecords.add(new TableInfo.Index("index_attendance_records_personId_attendanceDate", true, Arrays.asList("personId", "attendanceDate"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoAttendanceRecords = new TableInfo("attendance_records", _columnsAttendanceRecords, _foreignKeysAttendanceRecords, _indicesAttendanceRecords);
        final TableInfo _existingAttendanceRecords = TableInfo.read(db, "attendance_records");
        if (!_infoAttendanceRecords.equals(_existingAttendanceRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "attendance_records(com.hader.attendance.data.local.entity.AttendanceEntity).\n"
                  + " Expected:\n" + _infoAttendanceRecords + "\n"
                  + " Found:\n" + _existingAttendanceRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsAuditLogs = new HashMap<String, TableInfo.Column>(8);
        _columnsAuditLogs.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("campaignId", new TableInfo.Column("campaignId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("actorUserId", new TableInfo.Column("actorUserId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("actorName", new TableInfo.Column("actorName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("actionType", new TableInfo.Column("actionType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("createdAtMillis", new TableInfo.Column("createdAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAuditLogs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAuditLogs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAuditLogs = new TableInfo("audit_logs", _columnsAuditLogs, _foreignKeysAuditLogs, _indicesAuditLogs);
        final TableInfo _existingAuditLogs = TableInfo.read(db, "audit_logs");
        if (!_infoAuditLogs.equals(_existingAuditLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "audit_logs(com.hader.attendance.data.local.entity.AuditLogEntity).\n"
                  + " Expected:\n" + _infoAuditLogs + "\n"
                  + " Found:\n" + _existingAuditLogs);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "bd9a662385fa93fb43d82668a62b1937", "6e9963a05248bf56c832003f4514ac49");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "campaigns","app_users","people","attendance_records","audit_logs");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `campaigns`");
      _db.execSQL("DELETE FROM `app_users`");
      _db.execSQL("DELETE FROM `people`");
      _db.execSQL("DELETE FROM `attendance_records`");
      _db.execSQL("DELETE FROM `audit_logs`");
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
    _typeConvertersMap.put(CampaignDao.class, CampaignDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserDao.class, UserDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PersonDao.class, PersonDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AttendanceDao.class, AttendanceDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AuditLogDao.class, AuditLogDao_Impl.getRequiredConverters());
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
  public CampaignDao campaignDao() {
    if (_campaignDao != null) {
      return _campaignDao;
    } else {
      synchronized(this) {
        if(_campaignDao == null) {
          _campaignDao = new CampaignDao_Impl(this);
        }
        return _campaignDao;
      }
    }
  }

  @Override
  public UserDao userDao() {
    if (_userDao != null) {
      return _userDao;
    } else {
      synchronized(this) {
        if(_userDao == null) {
          _userDao = new UserDao_Impl(this);
        }
        return _userDao;
      }
    }
  }

  @Override
  public PersonDao personDao() {
    if (_personDao != null) {
      return _personDao;
    } else {
      synchronized(this) {
        if(_personDao == null) {
          _personDao = new PersonDao_Impl(this);
        }
        return _personDao;
      }
    }
  }

  @Override
  public AttendanceDao attendanceDao() {
    if (_attendanceDao != null) {
      return _attendanceDao;
    } else {
      synchronized(this) {
        if(_attendanceDao == null) {
          _attendanceDao = new AttendanceDao_Impl(this);
        }
        return _attendanceDao;
      }
    }
  }

  @Override
  public AuditLogDao auditLogDao() {
    if (_auditLogDao != null) {
      return _auditLogDao;
    } else {
      synchronized(this) {
        if(_auditLogDao == null) {
          _auditLogDao = new AuditLogDao_Impl(this);
        }
        return _auditLogDao;
      }
    }
  }
}
