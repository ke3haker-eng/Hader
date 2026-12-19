package com.hader.attendance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.AuditLogEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns LIMIT 1")
    fun observeCampaign(): Flow<CampaignEntity?>

    @Query("SELECT * FROM campaigns LIMIT 1")
    suspend fun getCampaign(): CampaignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(campaign: CampaignEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM app_users ORDER BY role ASC, createdAtMillis ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM app_users")
    suspend fun getAllUsers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM app_users WHERE id = :id AND role != 'OWNER'")
    suspend fun deleteSupervisor(id: String)
}

@Dao
interface PersonDao {
    @Query("SELECT * FROM people ORDER BY isPlaceholder ASC, firstName ASC")
    fun observePeople(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people")
    suspend fun getAllPeople(): List<PersonEntity>

    @Query("SELECT * FROM people WHERE qrCode = :qrCode LIMIT 1")
    suspend fun findByQrCode(qrCode: String): PersonEntity?

    @Query("SELECT * FROM people WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): PersonEntity?

    @Query("SELECT * FROM people WHERE synced = 0")
    suspend fun getUnsyncedPeople(): List<PersonEntity>

    @Query("UPDATE people SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(person: PersonEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(people: List<PersonEntity>)

    @Update
    suspend fun update(person: PersonEntity)

    @Query("DELETE FROM people WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY checkInTimeMillis DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE attendanceDate = :date ORDER BY checkInTimeMillis DESC")
    fun observeByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE personId = :personId ORDER BY attendanceDate DESC")
    fun observeByPerson(personId: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE personId = :personId")
    suspend fun getRecordsForPerson(personId: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records WHERE personId = :personId AND attendanceDate = :date LIMIT 1")
    suspend fun findTodayRecord(personId: String, date: String): AttendanceEntity?

    @Query("SELECT * FROM attendance_records")
    suspend fun getAll(): List<AttendanceEntity>

    @Query("SELECT * FROM attendance_records WHERE synced = 0")
    suspend fun getUnsynced(): List<AttendanceEntity>

    @Query("UPDATE attendance_records SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStrict(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(record: AttendanceEntity)

    @Update
    suspend fun update(record: AttendanceEntity)

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY createdAtMillis DESC LIMIT 200")
    fun observeLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs")
    suspend fun getAll(): List<AuditLogEntity>

    @Query("SELECT * FROM audit_logs WHERE synced = 0")
    suspend fun getUnsynced(): List<AuditLogEntity>

    @Query("UPDATE audit_logs SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AuditLogEntity)
}
