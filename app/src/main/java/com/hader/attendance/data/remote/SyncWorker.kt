package com.hader.attendance.data.remote

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hader.attendance.data.local.HaderDatabase
import java.util.concurrent.TimeUnit

data class SyncReport(
    val ok: Boolean,
    val pushedCampaign: Boolean = false,
    val pushedUsers: Int = 0,
    val pushedPeople: Int = 0,
    val pushedAttendance: Int = 0,
    val pushedLogs: Int = 0,
    val pulledCampaign: Boolean = false,
    val pulledUsers: Int = 0,
    val pulledPeople: Int = 0,
    val pulledAttendance: Int = 0,
    val errorMessage: String? = null
) {
    fun summaryArabic(): String {
        if (!ok && !errorMessage.isNullOrBlank()) {
            return "فشل الرفع للسحابة: $errorMessage"
        }
        return "تمت المزامنة: رفع $pushedPeople عضو، $pushedUsers مشرف، $pushedAttendance حضور | استعادة $pulledPeople عضو، $pulledUsers مشرف"
    }
}

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // عدم سحب أو رفع أي بيانات في الخلفية قبل تسجيل دخول فعلي للمستخدم
        if (!isSessionActive(applicationContext)) {
            return Result.success()
        }
        val client = SupabaseSyncClient()
        if (!client.isConfigured) {
            saveLastSyncStatus(applicationContext, "إعدادات Supabase غير مضافة في نسخة البناء")
            return Result.success()
        }

        val db = HaderDatabase.getInstance(applicationContext)
        return try {
            val report = syncAllNow(client, db, forcePushAll = false)
            saveLastSyncStatus(applicationContext, report.summaryArabic())
            if (report.ok) Result.success() else Result.retry()
        } catch (e: Exception) {
            saveLastSyncStatus(applicationContext, "خطأ مزامنة: ${e.localizedMessage ?: e.javaClass.simpleName}")
            Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "hader_periodic_sync"
        private const val PREFS_NAME = "hader_sync_prefs"
        private const val KEY_LAST_STATUS = "last_sync_status"
        private const val KEY_SESSION_ACTIVE = "is_session_active"
        private const val KEY_VERIFIED_OWNER_EMAIL = "verified_owner_email"
        private const val KEY_SESSION_ROLE = "saved_session_role"
        private const val KEY_SESSION_USER_ID = "saved_session_user_id"
        private const val KEY_SESSION_MEMBER_ID = "saved_session_member_id"

        fun saveLoginSession(context: Context, role: String, userId: String, memberId: String? = null) {
            val e = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_SESSION_ACTIVE, true)
                .putString(KEY_SESSION_ROLE, role)
                .putString(KEY_SESSION_USER_ID, userId)
            if (memberId.isNullOrBlank()) e.remove(KEY_SESSION_MEMBER_ID)
            else e.putString(KEY_SESSION_MEMBER_ID, memberId)
            e.apply()
        }

        fun getSavedSession(context: Context): Triple<String?, String?, String?> {
            val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!p.getBoolean(KEY_SESSION_ACTIVE, false)) return Triple(null, null, null)
            return Triple(
                p.getString(KEY_SESSION_ROLE, null),
                p.getString(KEY_SESSION_USER_ID, null),
                p.getString(KEY_SESSION_MEMBER_ID, null)
            )
        }

        fun clearLoginSession(context: Context) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_SESSION_ACTIVE, false)
                .remove(KEY_SESSION_ROLE)
                .remove(KEY_SESSION_USER_ID)
                .remove(KEY_SESSION_MEMBER_ID)
                .apply()
        }

        fun setSessionActive(context: Context, active: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SESSION_ACTIVE, active)
                .apply()
        }

        fun isSessionActive(context: Context): Boolean =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SESSION_ACTIVE, false)

        fun setVerifiedOwnerEmail(context: Context, email: String?) {
            val e = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            if (email.isNullOrBlank()) e.remove(KEY_VERIFIED_OWNER_EMAIL)
            else e.putString(KEY_VERIFIED_OWNER_EMAIL, email.trim().lowercase())
            e.apply()
        }

        fun getVerifiedOwnerEmail(context: Context): String? =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_VERIFIED_OWNER_EMAIL, null)

        fun saveLastSyncStatus(context: Context, status: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_STATUS, status)
                .apply()
        }

        fun getLastSyncStatus(context: Context): String? =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LAST_STATUS, null)

        suspend fun syncAllNow(
            client: SupabaseSyncClient,
            db: HaderDatabase,
            forcePushAll: Boolean = false,
            preferredOwnerEmail: String? = null
        ): SyncReport {
            if (!client.isConfigured) {
                return SyncReport(ok = false, errorMessage = "إعدادات Supabase (URL / KEY) غير مضبوطة في البناء")
            }

            val localPeopleAll = db.personDao().getAllPeople()
            val localAttAll = db.attendanceDao().getAll()
            val localCamp = db.campaignDao().getCampaign()
            val isFreshEmptyDevice = localPeopleAll.isEmpty() && localAttAll.isEmpty()

            // إذا كان الجهاز جديداً وفارغاً، اسحب كل شيء من السحابة أولاً ولا تكتب فوقه!
            if (isFreshEmptyDevice) {
                val (pCamp, pUsers, pPeople, pAtt) = pullAllIntoLocal(
                    client = client,
                    db = db,
                    overwriteSynced = true,
                    preferredOwnerEmail = preferredOwnerEmail ?: localCamp?.ownerEmail
                )
                val err = if (!pCamp && pPeople == 0 && pUsers == 0) client.lastError else null
                return SyncReport(
                    ok = err == null,
                    pulledCampaign = pCamp,
                    pulledUsers = pUsers,
                    pulledPeople = pPeople,
                    pulledAttendance = pAtt,
                    errorMessage = err
                )
            }

            // 1. رفع الحملة أولاً (شرط أساسي لمفتاح campaign_id الخارجي في Supabase)
            var pushedCampaign = false
            var targetCampaignId = localCamp?.id ?: "default-campaign"
            if (localCamp != null) {
                val campRes = client.pushCampaignResult(localCamp)
                if (!campRes.ok) {
                    return SyncReport(ok = false, errorMessage = campRes.error ?: "فشل رفع الحملة")
                }
                pushedCampaign = true
                targetCampaignId = localCamp.id
            }

            // 2. رفع المالك والمشرفين جميعاً (بصلاحياتهم وأكوادهم وإيميلاتهم وبصمات وجوههم)
            val allUsers = db.userDao().getAllUsers()
            var pushedUsers = 0
            if (allUsers.isNotEmpty()) {
                val usersRes = client.pushUsersResult(allUsers)
                if (!usersRes.ok) {
                    return SyncReport(
                        ok = false,
                        pushedCampaign = pushedCampaign,
                        errorMessage = usersRes.error ?: "فشل رفع المشرفين"
                    )
                }
                pushedUsers = allUsers.size
            }

            // 3. رفع الطلاب + بطاقات QR الفارغة
            val peopleToPush = if (forcePushAll) localPeopleAll else db.personDao().getUnsyncedPeople()
            var pushedPeople = 0
            if (peopleToPush.isNotEmpty()) {
                val peopleRes = client.pushPeopleResult(peopleToPush)
                if (!peopleRes.ok) {
                    return SyncReport(
                        ok = false,
                        pushedCampaign = pushedCampaign,
                        pushedUsers = pushedUsers,
                        errorMessage = peopleRes.error ?: "فشل رفع الطلاب"
                    )
                }
                db.personDao().markSynced(peopleToPush.map { it.id })
                pushedPeople = peopleToPush.size
            }

            // 4. رفع سجلات الحضور
            val attToPush = if (forcePushAll) localAttAll else db.attendanceDao().getUnsynced()
            var pushedAtt = 0
            if (attToPush.isNotEmpty()) {
                val attRes = client.pushAttendanceResult(attToPush)
                if (!attRes.ok) {
                    return SyncReport(
                        ok = false,
                        pushedCampaign = pushedCampaign,
                        pushedUsers = pushedUsers,
                        pushedPeople = pushedPeople,
                        errorMessage = attRes.error ?: "فشل رفع سجلات الحضور"
                    )
                }
                db.attendanceDao().markSynced(attToPush.map { it.id })
                pushedAtt = attToPush.size
            }

            // 5. رفع سجل التدقيق
            val logsToPush = if (forcePushAll) db.auditLogDao().getAll() else db.auditLogDao().getUnsynced()
            var pushedLogs = 0
            if (logsToPush.isNotEmpty()) {
                val logRes = client.pushAuditLogsResult(logsToPush)
                if (logRes.ok) {
                    db.auditLogDao().markSynced(logsToPush.map { it.id })
                    pushedLogs = logsToPush.size
                }
            }

            // 6. سحب أحدث التعديلات من الأجهزة الأخرى لنفس الحملة
            val (pulledCamp, pulledUsers, pulledPeople, pulledAtt) = pullAllIntoLocal(
                client = client,
                db = db,
                overwriteSynced = true,
                campaignIdOverride = targetCampaignId,
                preferredOwnerEmail = preferredOwnerEmail ?: localCamp?.ownerEmail
            )

            return SyncReport(
                ok = true,
                pushedCampaign = pushedCampaign,
                pushedUsers = pushedUsers,
                pushedPeople = pushedPeople,
                pushedAttendance = pushedAtt,
                pushedLogs = pushedLogs,
                pulledCampaign = pulledCamp,
                pulledUsers = pulledUsers,
                pulledPeople = pulledPeople,
                pulledAttendance = pulledAtt
            )
        }

        data class PullCounts(
            val campaignPulled: Boolean,
            val usersCount: Int,
            val peopleCount: Int,
            val attendanceCount: Int
        )

        suspend fun pullAllIntoLocal(
            client: SupabaseSyncClient,
            db: HaderDatabase,
            overwriteSynced: Boolean = true,
            campaignIdOverride: String? = null,
            preferredOwnerEmail: String? = null
        ): PullCounts {
            val remoteCamp = if (!preferredOwnerEmail.isNullOrBlank()) {
                client.pullCampaignByOwnerEmail(preferredOwnerEmail)
            } else {
                client.pullCampaign(campaignIdOverride ?: "default-campaign")
            }

            if (!preferredOwnerEmail.isNullOrBlank() && remoteCamp == null) {
                return PullCounts(campaignPulled = false, usersCount = 0, peopleCount = 0, attendanceCount = 0)
            }

            var campSaved = false
            val activeCampaignId = remoteCamp?.id ?: campaignIdOverride ?: "default-campaign"
            if (remoteCamp != null) {
                val localCamp = db.campaignDao().getCampaign()
                if (localCamp == null || localCamp.name == "حملة حاضر" || remoteCamp.ownerEmail != null) {
                    db.campaignDao().upsert(remoteCamp)
                    campSaved = true
                }
            }

            val remoteUsers = client.pullUsers(activeCampaignId)
            remoteUsers.forEach { db.userDao().upsert(it) }

            val remotePeople = client.pullPeople(activeCampaignId)
            remotePeople.forEach { remote ->
                val local = db.personDao().findById(remote.id)
                if (local == null || (overwriteSynced && local.synced)) {
                    db.personDao().upsert(remote)
                }
            }

            val remoteAtt = client.pullAttendance(activeCampaignId)
            remoteAtt.forEach { rec ->
                db.attendanceDao().insertIgnore(rec)
            }

            return PullCounts(
                campaignPulled = campSaved,
                usersCount = remoteUsers.size,
                peopleCount = remotePeople.size,
                attendanceCount = remoteAtt.size
            )
        }

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val req = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }

        fun enqueueNow(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val req = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueue(req)
        }
    }
}
