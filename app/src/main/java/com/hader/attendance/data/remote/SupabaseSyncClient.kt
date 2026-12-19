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
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class SyncOpResult(
    val ok: Boolean,
    val httpCode: Int = 0,
    val error: String? = null
)

class SupabaseSyncClient(
    private val baseUrl: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/'),
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    var lastError: String? = null
        private set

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

    private fun encodeQueryValue(value: String): String =
        URLEncoder.encode(value, "UTF-8")

    /**
     * مفاتيح Supabase الجديدة (sb_publishable_...) ليست JWT.
     * إرسالها داخل Authorization: Bearer يسبب HTTP 401 دائماً من PostgREST.
     * لذلك نرسلها في apikey فقط، ولا نضيف Authorization: Bearer إلا لـ JWT حقيقي (يبدأ بـ eyJ).
     */
    private fun Request.Builder.withSupabaseAuth(bearerToken: String? = null): Request.Builder {
        addHeader("apikey", anonKey)
        val jwt = bearerToken?.takeIf { it.startsWith("eyJ") }
            ?: anonKey.takeIf { it.startsWith("eyJ") }
        if (jwt != null) {
            addHeader("Authorization", "Bearer $jwt")
        }
        return this
    }

    private fun formatHttpError(table: String, code: Int, body: String): String {
        val cleanBody = body.replace("\n", " ").replace("\r", " ").trim().take(180)
        val hint = when {
            code == 401 -> "رفض المصادقة (تأكد من مفتاح Supabase وتشغيل schema.sql)"
            code == 403 -> "صلاحيات RLS تمنع الوصول — شغّل schema.sql في Supabase"
            code == 400 && cleanBody.contains("PGRST204") -> "عمود ناقص في جدول $table — شغّل schema.sql"
            code == 404 -> "جدول $table غير موجود في Supabase"
            else -> ""
        }
        return buildString {
            append("[$table] HTTP $code")
            if (hint.isNotEmpty()) append(": $hint")
            if (cleanBody.isNotEmpty()) append(" ($cleanBody)")
        }
    }

    fun pushCampaignResult(campaign: CampaignEntity, bearerToken: String? = null): SyncOpResult {
        if (!isConfigured) return SyncOpResult(false, 0, "إعدادات Supabase غير مضافة في البناء")
        val obj = JSONObject().apply {
            put("id", campaign.id)
            put("name", campaign.name)
            put("member_label", campaign.memberLabel)
            put("owner_email", campaign.ownerEmail?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
            put("start_time_hhmm", campaign.startTimeHhmm)
            put("end_time_hhmm", campaign.endTimeHhmm)
            put("grace_minutes", campaign.graceMinutes)
            put("face_recognition_enabled", campaign.faceRecognitionEnabled)
            put("updated_at", toIsoUtc(campaign.updatedAtMillis))
        }
        return postUpsertResult("campaigns", JSONArray().put(obj).toString(), "id", bearerToken)
    }

    fun pushCampaign(campaign: CampaignEntity, bearerToken: String? = null): Boolean =
        pushCampaignResult(campaign, bearerToken).ok

    fun pushUsersResult(items: List<UserEntity>, bearerToken: String? = null): SyncOpResult {
        if (!isConfigured) return SyncOpResult(false, 0, "إعدادات Supabase غير مضافة في البناء")
        if (items.isEmpty()) return SyncOpResult(true)
        val arr = JSONArray()
        items.forEach { u ->
            arr.put(JSONObject().apply {
                put("id", u.id)
                put("campaign_id", u.campaignId)
                put("full_name", u.fullName)
                put("role", u.role)
                put("access_code", u.accessCode)
                put("phone", u.phone?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("email", u.email?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("face_embedding", u.faceSignature?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("can_scan_qr", u.canScanQr)
                put("can_add_people", u.canAddPeople)
                put("can_export", u.canExport)
                put("can_delete_attendance", u.canDeleteAttendance)
                put("can_edit_settings", u.canEditSettings)
                put("is_active", u.isActive)
            })
        }
        return postUpsertResult("app_users", arr.toString(), "id", bearerToken)
    }

    fun pushUsers(items: List<UserEntity>, bearerToken: String? = null): Boolean =
        pushUsersResult(items, bearerToken).ok

    fun pushPeopleResult(items: List<PersonEntity>, bearerToken: String? = null): SyncOpResult {
        if (!isConfigured) return SyncOpResult(false, 0, "إعدادات Supabase غير مضافة في البناء")
        if (items.isEmpty()) return SyncOpResult(true)
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("campaign_id", p.campaignId)
                put("qr_code", p.qrCode)
                put("first_name", p.firstName)
                put("father_name", p.fatherName)
                put("family_name", p.familyName)
                put("national_id", p.nationalId?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("phone", p.phone?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("email", p.email?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("face_embedding", p.faceSignature?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
                put("is_placeholder", p.isPlaceholder)
                put("xp_points", p.xpPoints)
                put("updated_at", toIsoUtc(p.updatedAtMillis))
            })
        }
        return postUpsertResult("people", arr.toString(), "qr_code", bearerToken)
    }

    fun pushPeople(items: List<PersonEntity>, bearerToken: String? = null): Boolean =
        pushPeopleResult(items, bearerToken).ok

    fun pushAttendanceResult(items: List<AttendanceEntity>, bearerToken: String? = null): SyncOpResult {
        if (!isConfigured) return SyncOpResult(false, 0, "إعدادات Supabase غير مضافة في البناء")
        if (items.isEmpty()) return SyncOpResult(true)
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("campaign_id", a.campaignId)
                put("person_id", a.personId)
                put("person_name_snapshot", a.personNameSnapshot)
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
        return postUpsertResult(
            table = "attendance_records",
            bodyJson = arr.toString(),
            onConflict = "person_id,attendance_date",
            bearerToken = bearerToken,
            preferResolution = "ignore-duplicates"
        )
    }

    fun pushAttendance(items: List<AttendanceEntity>, bearerToken: String? = null): Boolean =
        pushAttendanceResult(items, bearerToken).ok

    fun deleteAttendanceRemote(personId: String, attendanceDate: String, bearerToken: String? = null): Boolean {
        if (!isConfigured) return false
        return try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/attendance_records?person_id=eq.${encodeQueryValue(personId)}&attendance_date=eq.${encodeQueryValue(attendanceDate)}")
                .withSupabaseAuth(bearerToken)
                .delete()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    lastError = formatHttpError("attendance_records", resp.code, resp.body?.string().orEmpty())
                }
                resp.isSuccessful
            }
        } catch (e: Exception) {
            lastError = "خطأ اتصال عند حذف الحضور: ${e.message}"
            false
        }
    }

    fun deletePersonRemote(personId: String, qrCode: String, bearerToken: String? = null): Boolean {
        if (!isConfigured) return false
        return try {
            val url = if (qrCode.isNotBlank()) {
                "$baseUrl/rest/v1/people?qr_code=eq.${encodeQueryValue(qrCode)}"
            } else {
                "$baseUrl/rest/v1/people?id=eq.${encodeQueryValue(personId)}"
            }
            val request = Request.Builder()
                .url(url)
                .withSupabaseAuth(bearerToken)
                .delete()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    lastError = formatHttpError("people", resp.code, resp.body?.string().orEmpty())
                }
                resp.isSuccessful
            }
        } catch (e: Exception) {
            lastError = "خطأ اتصال عند حذف الطالب: ${e.message}"
            false
        }
    }

    fun pushAuditLogsResult(items: List<AuditLogEntity>, bearerToken: String? = null): SyncOpResult {
        if (!isConfigured) return SyncOpResult(false, 0, "إعدادات Supabase غير مضافة في البناء")
        if (items.isEmpty()) return SyncOpResult(true)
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
        return postUpsertResult("audit_logs", arr.toString(), "id", bearerToken)
    }

    fun pushAuditLogs(items: List<AuditLogEntity>, bearerToken: String? = null): Boolean =
        pushAuditLogsResult(items, bearerToken).ok

    private fun postUpsertResult(
        table: String,
        bodyJson: String,
        onConflict: String,
        bearerToken: String?,
        preferResolution: String = "merge-duplicates"
    ): SyncOpResult {
        return try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$table?on_conflict=$onConflict")
                .withSupabaseAuth(bearerToken)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=$preferResolution,return=minimal")
                .post(bodyJson.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    SyncOpResult(true, resp.code, null)
                } else {
                    val err = formatHttpError(table, resp.code, resp.body?.string().orEmpty())
                    lastError = err
                    SyncOpResult(false, resp.code, err)
                }
            }
        } catch (e: Exception) {
            val err = "[$table] تعذّر الاتصال: ${e.localizedMessage ?: e.javaClass.simpleName}"
            lastError = err
            SyncOpResult(false, 0, err)
        }
    }

    private fun parseCampaignObject(o: JSONObject, fallbackId: String): CampaignEntity =
        CampaignEntity(
            id = o.optString("id", fallbackId),
            name = o.optString("name", "حاضر"),
            memberLabel = o.optString("member_label", "مشاركون"),
            ownerEmail = if (o.isNull("owner_email")) null else o.optString("owner_email").ifBlank { null },
            startTimeHhmm = o.optString("start_time_hhmm", "08:00"),
            endTimeHhmm = o.optString("end_time_hhmm", "09:00"),
            graceMinutes = o.optInt("grace_minutes", 10),
            faceRecognitionEnabled = o.optBoolean("face_recognition_enabled", false)
        )

    fun pullCampaignByOwnerEmail(email: String): CampaignEntity? {
        if (!isConfigured || email.isBlank()) return null
        val encoded = encodeQueryValue(email.trim())
        val raw = getJson("campaigns", "campaigns?owner_email=ilike.$encoded&select=*&limit=1") ?: return null
        return try {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return null
            parseCampaignObject(arr.getJSONObject(0), "default-campaign")
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات الحملة: ${e.message}"
            null
        }
    }

    fun pullCampaign(campaignId: String = "default-campaign"): CampaignEntity? {
        if (!isConfigured) return null
        val raw = getJson("campaigns", "campaigns?id=eq.${encodeQueryValue(campaignId)}&select=*&limit=1") ?: return null
        return try {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return null
            parseCampaignObject(arr.getJSONObject(0), campaignId)
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات الحملة: ${e.message}"
            null
        }
    }

    fun pullPeople(campaignId: String = "default-campaign"): List<PersonEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("people", "people?campaign_id=eq.${encodeQueryValue(campaignId)}&select=*") ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<PersonEntity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val qr = o.optString("qr_code")
                list.add(
                    PersonEntity(
                        id = o.optString("id").ifBlank { qr },
                        campaignId = o.optString("campaign_id", campaignId),
                        qrCode = qr,
                        firstName = o.optString("first_name"),
                        fatherName = o.optString("father_name"),
                        familyName = o.optString("family_name"),
                        nationalId = if (o.isNull("national_id")) null else o.optString("national_id").ifBlank { null },
                        phone = if (o.isNull("phone")) null else o.optString("phone").ifBlank { null },
                        email = if (o.isNull("email")) null else o.optString("email").ifBlank { null },
                        faceSignature = if (o.isNull("face_embedding")) null else o.optString("face_embedding").ifBlank { null },
                        isPlaceholder = o.optBoolean("is_placeholder", false),
                        xpPoints = o.optInt("xp_points", 0),
                        synced = true
                    )
                )
            }
            list
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات الطلاب: ${e.message}"
            emptyList()
        }
    }

    fun pullUsers(campaignId: String = "default-campaign"): List<UserEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("app_users", "app_users?campaign_id=eq.${encodeQueryValue(campaignId)}&select=*") ?: return emptyList()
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
                        phone = if (o.isNull("phone")) null else o.optString("phone").ifBlank { null },
                        email = if (o.isNull("email")) null else o.optString("email").ifBlank { null },
                        faceSignature = if (o.isNull("face_embedding")) null else o.optString("face_embedding").ifBlank { null },
                        canScanQr = o.optBoolean("can_scan_qr", true),
                        canAddPeople = o.optBoolean("can_add_people", true),
                        canExport = o.optBoolean("can_export", false),
                        canDeleteAttendance = o.optBoolean("can_delete_attendance", false),
                        canEditSettings = o.optBoolean("can_edit_settings", false),
                        isActive = o.optBoolean("is_active", true)
                    )
                )
            }
            list
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات المشرفين: ${e.message}"
            emptyList()
        }
    }

    fun pullAttendance(campaignId: String = "default-campaign"): List<AttendanceEntity> {
        if (!isConfigured) return emptyList()
        val raw = getJson("attendance_records", "attendance_records?campaign_id=eq.${encodeQueryValue(campaignId)}&select=*") ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<AttendanceEntity>()
            val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val checkInStr = o.optString("check_in_time").take(19)
                val checkInMs = try {
                    iso.parse(checkInStr)?.time ?: System.currentTimeMillis()
                } catch (_: Exception) {
                    System.currentTimeMillis()
                }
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
        } catch (e: Exception) {
            lastError = "خطأ قراءة سجلات الحضور: ${e.message}"
            emptyList()
        }
    }

    fun findSupervisorRemote(query: String): UserEntity? {
        if (!isConfigured || query.isBlank()) return null
        val q = encodeQueryValue(query.trim())
        val raw = getJson("app_users", "app_users?role=eq.SUPERVISOR&is_active=eq.true&or=(access_code.ilike.$q,email.ilike.$q)&select=*&limit=1") ?: return null
        return try {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return null
            val o = arr.getJSONObject(0)
            UserEntity(
                id = o.optString("id"),
                campaignId = o.optString("campaign_id", "default-campaign"),
                fullName = o.optString("full_name"),
                role = o.optString("role", "SUPERVISOR"),
                accessCode = o.optString("access_code"),
                phone = if (o.isNull("phone")) null else o.optString("phone").ifBlank { null },
                email = if (o.isNull("email")) null else o.optString("email").ifBlank { null },
                faceSignature = if (o.isNull("face_embedding")) null else o.optString("face_embedding").ifBlank { null },
                canScanQr = o.optBoolean("can_scan_qr", true),
                canAddPeople = o.optBoolean("can_add_people", true),
                canExport = o.optBoolean("can_export", false),
                canDeleteAttendance = o.optBoolean("can_delete_attendance", false),
                canEditSettings = o.optBoolean("can_edit_settings", false),
                isActive = o.optBoolean("is_active", true)
            )
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات المشرف: ${e.message}"
            null
        }
    }

    fun findMemberRemote(query: String): PersonEntity? {
        if (!isConfigured || query.isBlank()) return null
        val q = encodeQueryValue(query.trim())
        val raw = getJson("people", "people?is_placeholder=eq.false&or=(qr_code.ilike.$q,email.ilike.$q)&select=*&limit=1") ?: return null
        return try {
            val arr = JSONArray(raw)
            if (arr.length() == 0) return null
            val o = arr.getJSONObject(0)
            val qr = o.optString("qr_code")
            PersonEntity(
                id = o.optString("id").ifBlank { qr },
                campaignId = o.optString("campaign_id", "default-campaign"),
                qrCode = qr,
                firstName = o.optString("first_name"),
                fatherName = o.optString("father_name"),
                familyName = o.optString("family_name"),
                nationalId = if (o.isNull("national_id")) null else o.optString("national_id").ifBlank { null },
                phone = if (o.isNull("phone")) null else o.optString("phone").ifBlank { null },
                email = if (o.isNull("email")) null else o.optString("email").ifBlank { null },
                faceSignature = if (o.isNull("face_embedding")) null else o.optString("face_embedding").ifBlank { null },
                isPlaceholder = o.optBoolean("is_placeholder", false),
                xpPoints = o.optInt("xp_points", 0),
                synced = true
            )
        } catch (e: Exception) {
            lastError = "خطأ قراءة بيانات الطالب: ${e.message}"
            null
        }
    }

    fun fetchAuthUserEmail(accessToken: String): String? {
        if (!isConfigured || accessToken.isBlank()) return null
        return try {
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                JSONObject(body).optString("email").ifBlank { null }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun getJson(table: String, pathAndQuery: String): String? {
        return try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$pathAndQuery")
                .withSupabaseAuth(null)
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    resp.body?.string()
                } else {
                    lastError = formatHttpError(table, resp.code, resp.body?.string().orEmpty())
                    null
                }
            }
        } catch (e: Exception) {
            lastError = "[$table] تعذّر الاتصال: ${e.localizedMessage ?: e.javaClass.simpleName}"
            null
        }
    }
}
