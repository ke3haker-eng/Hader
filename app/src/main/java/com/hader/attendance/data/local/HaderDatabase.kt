package com.hader.attendance.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    version = 3,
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

        fun getInstance(context: Context): HaderDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HaderDatabase::class.java,
                    "hader_attendance.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
