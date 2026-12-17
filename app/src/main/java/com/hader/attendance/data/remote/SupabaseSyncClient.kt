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
}
