package com.hader.attendance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole { OWNER, SUPERVISOR, MEMBER }
enum class AttendanceStatus { ON_TIME, LATE }
enum class CheckInMethod { QR, FACE, MANUAL }

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String = "default-campaign",
    val name: String = "حملة حاضر",
    val memberLabel: String = "مشاركون",
    val ownerEmail: String? = null,
    val startTimeHhmm: String = "08:00",
    val endTimeHhmm: String = "09:00",
    val graceMinutes: Int = 10,
    val faceRecognitionEnabled: Boolean = false,
    val requireBiometricOnStart: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_users")
data class UserEntity(
    @PrimaryKey val id: String,
    val campaignId: String = "default-campaign",
    val fullName: String,
    val role: String, // OWNER, SUPERVISOR, MEMBER
    val accessCode: String = "",
    val phone: String? = null,
    val email: String? = null,
    val canScanQr: Boolean = true,
    val canAddPeople: Boolean = true,
    val canExport: Boolean = false,
    val canDeleteAttendance: Boolean = false,
    val canEditSettings: Boolean = false,
    val faceSignature: String? = null,
    val isActive: Boolean = true,
    val linkedPersonId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "people",
    indices = [Index(value = ["qrCode"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey val id: String,
    val campaignId: String = "default-campaign",
    val qrCode: String,
    val firstName: String,
    val fatherName: String = "",
    val familyName: String = "",
    val nationalId: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val faceSignature: String? = null,
    val isPlaceholder: Boolean = false,
    val xpPoints: Int = 0,
    val synced: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val fullName: String
        get() = listOf(firstName, fatherName, familyName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "بطاقة جاهزة ($qrCode)" }
}

@Entity(
    tableName = "attendance_records",
    indices = [Index(value = ["personId", "attendanceDate"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val campaignId: String = "default-campaign",
    val personId: String,
    val personNameSnapshot: String,
    val attendanceDate: String,
    val checkInTimeMillis: Long,
    val checkOutTimeMillis: Long? = null,
    val status: String,
    val lateMinutes: Int = 0,
    val method: String,
    val recordedByUserId: String,
    val recordedByName: String,
    val synced: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val campaignId: String = "default-campaign",
    val actorUserId: String,
    val actorName: String,
    val actionType: String,
    val description: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
