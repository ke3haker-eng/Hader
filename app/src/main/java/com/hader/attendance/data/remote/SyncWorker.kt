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

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val client = SupabaseSyncClient()
        if (!client.isConfigured) return Result.success()

        val db = HaderDatabase.getInstance(applicationContext)
        return try {
            val people = db.personDao().getUnsyncedPeople()
            if (people.isNotEmpty() && client.pushPeople(people)) {
                db.personDao().markSynced(people.map { it.id })
            }

            val attendance = db.attendanceDao().getUnsynced()
            if (attendance.isNotEmpty() && client.pushAttendance(attendance)) {
                db.attendanceDao().markSynced(attendance.map { it.id })
            }

            val logs = db.auditLogDao().getUnsynced()
            if (logs.isNotEmpty() && client.pushAuditLogs(logs)) {
                db.auditLogDao().markSynced(logs.map { it.id })
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "hader_periodic_sync"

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
