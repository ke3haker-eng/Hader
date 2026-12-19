package com.hader.attendance.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hader.attendance.data.local.dao.AttendanceDao
import com.hader.attendance.data.local.dao.AuditLogDao
import com.hader.attendance.data.local.dao.CampaignDao
import com.hader.attendance.data.local.dao.PersonDao
import com.hader.attendance.data.local.dao.UserDao
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.AuditLogEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.local.entity.UserEntity

@Database(
    entities = [
        CampaignEntity::class,
        UserEntity::class,
        PersonEntity::class,
        AttendanceEntity::class,
        AuditLogEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class HaderDatabase : RoomDatabase() {
    abstract fun campaignDao(): CampaignDao
    abstract fun userDao(): UserDao
    abstract fun personDao(): PersonDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: HaderDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE campaigns ADD COLUMN endTimeHhmm TEXT NOT NULL DEFAULT '09:00'")
                db.execSQL("ALTER TABLE app_users ADD COLUMN canDeleteAttendance INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_users ADD COLUMN canEditSettings INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_users ADD COLUMN faceSignature TEXT")
            }
        }

        fun getInstance(context: Context): HaderDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HaderDatabase::class.java,
                    "hader_attendance.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
