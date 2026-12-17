package com.hader.attendance

import android.app.Application
import com.hader.attendance.data.local.HaderDatabase
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.UserEntity
import com.hader.attendance.data.remote.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HaderApplication : Application() {
    val database by lazy { HaderDatabase.getInstance(this) }
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            if (database.campaignDao().getCampaign() == null) {
                database.campaignDao().upsert(
                    CampaignEntity(
                        id = "default-campaign",
                        name = "حملة حاضر",
                        memberLabel = "مشاركون",
                        startTimeHhmm = "08:00",
                        graceMinutes = 10,
                        faceRecognitionEnabled = false
                    )
                )
            }
            if (database.userDao().getAllUsers().isEmpty()) {
                database.userDao().upsert(
                    UserEntity(
                        id = "owner-1",
                        fullName = "المالك الرئيسي",
                        role = "OWNER",
                        canScanQr = true,
                        canAddPeople = true,
                        canExport = true,
                        isActive = true
                    )
                )
            }
        }
        SyncWorker.schedulePeriodic(this)
    }
}
