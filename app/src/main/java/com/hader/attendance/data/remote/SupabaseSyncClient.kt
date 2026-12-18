package com.hader.attendance.data.remote

import android.net.Uri
import com.hader.attendance.BuildConfig
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.AuditLogEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.local.entity.UserEntity
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class SupabaseSyncClient(
    private val baseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/'),
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    val isConfigured: Boolean
        get() = baseUrl.startsWith("http") && anonKey.isNotBlank()

    fun buildGoogleOAuthUrl(redirectTo: String = "hader://auth/callback"): String? {
        if (!isConfigured) return null
        return "$baseUrl/auth/v1/authorize?provider=google&redirect_to=${Uri.encode(redirectTo)}"
    }

    private fun toIsoUtc(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    fun pushCampaign(campaign: CampaignEntity, bearerToken: String? = null): Boolean {
        if (!isConfigured) return false
        val obj = JSONObject().apply {
            put("id", campaign.id)
            put("name", campaign.name)
            put("member_label", campaign.memberLabel)
            put("start_time_hhmm", campaign.startTimeHhmm)
            put("grace_minutes", campaign.graceMinutes)
            put("face_recognition_enabled", campaign.faceRecognitionEnabled)
        }
        return postUpsert("campaigns", JSONArray().put(obj).toString(), "id", bearerToken)
    }

    fun pushUsers(items: List<UserEntity>, bearerToken: String? = null): Boolean {
        if (!isConfigured || items.isEmpty()) return false
        val arr = JSONArray()
        items.forEach { u ->
            arr.put(JSONObject().apply {
                put("id", u.id)
                put("campaign_id", u.campaignId)
                put("full_name", u.fullName)
                put("role", u.role)
                put("access_code", u.accessCode)
                put("phone", u.phone)
                put("email", u.email)
                put("can_scan_qr", u.canScanQr)
                put("can_add_people", u.canAddPeople)
                put("can_export", u.canExport)
                put("is_active", u.isActive)
            })
        }
        return postUpsert("app_users", arr.toString(), "id", bearerToken)
    }

    fun pushPeople(items: List<PersonEntity>, bearerToken: String? = null): Boolean {
        if (!isConfigured || items.isEmpty()) return false
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("campaign_id", p.campaignId)
                put("qr_code", p.qrCode)
                put("first_name", p.firstName)
                put("father_name", p.fatherName)
                put("family_name", p.familyName)
                put("national_id", p.nationalId)
                put("phone", p.phone)
                put("email", p.email)
                put("face_embedding", p.faceSignature)
                put("is_placeholder", p.isPlaceholder)
                put("xp_points", p.xpPoints)
            })
        }
        return postUpsert("people", arr.toString(), "id", bearerToken)
    }

    fun pushAttendance(items: List<AttendanceEntity>, bearerToken: String? = null): Boolean {
        if (!isConfigured || items.isEmpty()) return false
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("campaign_id", a.campaignId)
                put("person_id", a.personId)
                put("attendance_date", a.attendanceDate)
                put("check_in_time", toIsoUtc(a.checkInTimeMillis))
                a.checkOutTimeMillis?.let { put("check_out_time", toIsoUtc(it)) }
                put("status", a.status)
                put("late_minutes", a.lateMinutes)
                put("method", a.method)
                put("recorded_by_user_id", a.recordedByUserId)
                put("recorded_by_name", a.recordedByName)
            })
        }
        return postUpsert("attendance_records", arr.toString(), "person_id,attendance_date", bearerToken)
    }

    fun pushAuditLogs(items: List<AuditLogEntity>, bearerToken: String? = null): Boolean {
        if (!isConfigured || items.isEmpty()) return false
        val arr = JSONArray()
        items.forEach { l ->
            arr.put(JSONObject().apply {
                put("id", l.id)
                put("campaign_id", l.campaignId)
                put("actor_user_id", l.actorUserId)
                put("actor_name", l.actorName)
                put("action_type", l.actionType)
                put("description", l.description)
                put("created_at", toIsoUtc(l.createdAtMillis))
            })
        }
        return postUpsert("audit_logs", arr.toString(), "id", bearerToken)
    }

    private fun postUpsert(
        table: String,
        bodyJson: String,
        onConflict: String,
        bearerToken: String?
    ): Boolean {
        val token = bearerToken?.takeIf { it.isNotBlank() } ?: anonKey
        return try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$table?on_conflict=$onConflict")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(bodyJson.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { it.isSuccessful }
        } catch (_: Exception) {
            false
        }
    }

    fun pullPeople(campaignId: String = "default-campaign"): List<PersonEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("people?campaign_id=eq.$campaignId&select=*") ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<PersonEntity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    PersonEntity(
                        id = o.optString("id"),
                        campaignId = o.optString("campaign_id", campaignId),
                        qrCode = o.optString("qr_code"),
                        firstName = o.optString("first_name"),
                        fatherName = o.optString("father_name"),
                        familyName = o.optString("family_name"),
                        nationalId = o.optString("national_id").ifBlank { null },
                        phone = o.optString("phone").ifBlank { null },
                        email = o.optString("email").ifBlank { null },
                        faceSignature = o.optString("face_embedding").ifBlank { null },
                        isPlaceholder = o.optBoolean("is_placeholder", false),
                        xpPoints = o.optInt("xp_points", 0),
                        synced = true
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun pullUsers(campaignId: String = "default-campaign"): List<UserEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("app_users?campaign_id=eq.$campaignId&select=*") ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<UserEntity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    UserEntity(
                        id = o.optString("id"),
                        campaignId = o.optString("campaign_id", campaignId),
                        fullName = o.optString("full_name"),
                        role = o.optString("role", "SUPERVISOR"),
                        accessCode = o.optString("access_code"),
                        phone = o.optString("phone").ifBlank { null },
                        email = o.optString("email").ifBlank { null },
                        canScanQr = o.optBoolean("can_scan_qr", true),
                        canAddPeople = o.optBoolean("can_add_people", true),
                        canExport = o.optBoolean("can_export", false),
                        isActive = o.optBoolean("is_active", true)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun pullAttendance(campaignId: String = "default-campaign"): List<AttendanceEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("attendance_records?campaign_id=eq.$campaignId&select=*") ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<AttendanceEntity>()
            val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val checkInStr = o.optString("check_in_time").take(19)
                val checkInMs = try { iso.parse(checkInStr)?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
                list.add(
                    AttendanceEntity(
                        id = o.optString("id"),
                        campaignId = o.optString("campaign_id", campaignId),
                        personId = o.optString("person_id"),
                        personNameSnapshot = o.optString("person_name_snapshot").ifBlank { "عضو" },
                        attendanceDate = o.optString("attendance_date"),
                        checkInTimeMillis = checkInMs,
                        status = o.optString("status", "ON_TIME"),
                        lateMinutes = o.optInt("late_minutes", 0),
                        method = o.optString("method", "QR"),
                        recordedByUserId = o.optString("recorded_by_user_id"),
                        recordedByName = o.optString("recorded_by_name"),
                        synced = true
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun getJson(pathAndQuery: String): String? {
        return try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$pathAndQuery")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

}
