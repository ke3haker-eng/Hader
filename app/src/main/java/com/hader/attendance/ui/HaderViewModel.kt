package com.hader.attendance.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hader.attendance.HaderApplication
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.AuditLogEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.local.entity.UserEntity
import com.hader.attendance.data.remote.SupabaseSyncClient
import com.hader.attendance.data.remote.SyncWorker
import com.hader.attendance.util.ImportedExcelData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.hader.attendance.util.FaceRecognitionHelper
import com.hader.attendance.util.QrGenerator
import com.hader.attendance.util.TimeAndGamification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ScanResultUi {
    data class Success(
        val message: String,
        val isLate: Boolean,
        val lateMinutes: Int,
        val studentName: String = "",
        val xpGained: Int = 15
    ) : ScanResultUi()
    data class Duplicate(
        val message: String,
        val studentName: String = "",
        val timeText: String = ""
    ) : ScanResultUi()
    data class UnknownQr(val qrCode: String, val existingPlaceholder: PersonEntity? = null) : ScanResultUi()
    data class Error(val message: String) : ScanResultUi()
}

class HaderViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as HaderApplication).database
    private val campaignDao = db.campaignDao()
    private val userDao = db.userDao()
    private val personDao = db.personDao()
    private val attendanceDao = db.attendanceDao()
    private val auditDao = db.auditLogDao()

    val campaign: StateFlow<CampaignEntity?> = campaignDao.observeCampaign()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val users: StateFlow<List<UserEntity>> = userDao.observeUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val people: StateFlow<List<PersonEntity>> = personDao.observePeople()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceAll: StateFlow<List<AttendanceEntity>> = attendanceDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayAttendance: StateFlow<List<AttendanceEntity>> =
        attendanceDao.observeByDate(TimeAndGamification.todayDateString())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = auditDao.observeLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentUser = MutableStateFlow(
        UserEntity(id = "owner-1", fullName = "المالك الرئيسي", role = "OWNER", canScanQr = true, canAddPeople = true, canExport = true)
    )
    val currentUser: StateFlow<UserEntity> = _currentUser.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _loggedInMember = MutableStateFlow<PersonEntity?>(null)
    val loggedInMember: StateFlow<PersonEntity?> = _loggedInMember.asStateFlow()

    private val _showGmailLinkScreen = MutableStateFlow(false)
    val showGmailLinkScreen: StateFlow<Boolean> = _showGmailLinkScreen.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _pendingLoginScanRole = MutableStateFlow<String?>(null)
    val pendingLoginScanRole: StateFlow<String?> = _pendingLoginScanRole.asStateFlow()

    private val _enrollingFacePerson = MutableStateFlow<PersonEntity?>(null)
    val enrollingFacePerson: StateFlow<PersonEntity?> = _enrollingFacePerson.asStateFlow()

    private val _enrollingFaceUser = MutableStateFlow<UserEntity?>(null)
    val enrollingFaceUser: StateFlow<UserEntity?> = _enrollingFaceUser.asStateFlow()

    private val _scanFeedback = MutableStateFlow<ScanResultUi?>(null)
    val scanFeedback: StateFlow<ScanResultUi?> = _scanFeedback.asStateFlow()

    private val _pendingUnknownQr = MutableStateFlow<Pair<String, PersonEntity?>?>(null)
    val pendingUnknownQr: StateFlow<Pair<String, PersonEntity?>?> = _pendingUnknownQr.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _syncStatusMessage = MutableStateFlow<String?>(SyncWorker.getLastSyncStatus(application))
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage.asStateFlow()

    private val isAutoSyncing = java.util.concurrent.atomic.AtomicBoolean(false)

    init {
        // استعادة الجلسة المحفوظة تلقائياً حتى يسجّل المستخدم الخروج بنفسه
        viewModelScope.launch {
            val (savedRole, savedUserId, savedMemberId) = SyncWorker.getSavedSession(getApplication())
            if (!savedRole.isNullOrBlank()) {
                when (savedRole) {
                    "OWNER" -> {
                        val owner = userDao.getAllUsers().firstOrNull { it.id == savedUserId || it.role == "OWNER" }
                        if (owner != null) {
                            _currentUser.value = owner
                            _isUnlocked.value = true
                        }
                    }
                    "SUPERVISOR" -> {
                        val sup = userDao.getAllUsers().firstOrNull { it.id == savedUserId && it.isActive }
                        if (sup != null) {
                            _currentUser.value = sup
                            _isUnlocked.value = true
                        } else {
                            SyncWorker.clearLoginSession(getApplication())
                        }
                    }
                    "MEMBER" -> {
                        val mem = savedMemberId?.let { personDao.findById(it) }
                        if (mem != null) {
                            _currentUser.value = UserEntity(
                                id = mem.id,
                                campaignId = mem.campaignId,
                                fullName = mem.fullName,
                                role = "MEMBER",
                                accessCode = mem.qrCode,
                                email = mem.email,
                                canScanQr = false,
                                canAddPeople = false,
                                canExport = false,
                                canDeleteAttendance = false,
                                canEditSettings = false
                            )
                            _loggedInMember.value = mem
                            _isUnlocked.value = true
                        } else {
                            SyncWorker.clearLoginSession(getApplication())
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            delay(2_000L)
            while (isActive) {
                runSilentAutoSync()
                delay(30_000L)
            }
        }
    }

    private fun runSilentAutoSync() {
        if (!_isUnlocked.value) return
        if (!isAutoSyncing.compareAndSet(false, true)) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = SupabaseSyncClient()
                if (!client.isConfigured) return@launch
                val report = SyncWorker.syncAllNow(client = client, db = db, forcePushAll = false)
                val summary = report.summaryArabic()
                SyncWorker.saveLastSyncStatus(getApplication(), summary)
                _syncStatusMessage.value = summary
            } catch (_: Exception) {
                // مزامنة خلفية صامتة — ستُعاد المحاولة تلقائياً في الدورة القادمة
            } finally {
                isAutoSyncing.set(false)
            }
        }
    }

    fun canUseOwnerBiometric(campaign: CampaignEntity?): Boolean {
        val verified = SyncWorker.getVerifiedOwnerEmail(getApplication())
        val campOwner = campaign?.ownerEmail?.trim()?.lowercase()
        return !verified.isNullOrBlank() && (campOwner.isNullOrBlank() || campOwner == verified)
    }

    fun unlockApp() {
        _isUnlocked.value = true
        val u = _currentUser.value
        SyncWorker.saveLoginSession(getApplication(), u.role, u.id, _loggedInMember.value?.id)
        SyncWorker.enqueueNow(getApplication())
        runSilentAutoSync()
    }

    fun unlockOwnerByBiometric(campaign: CampaignEntity?) {
        if (!canUseOwnerBiometric(campaign)) {
            _loginError.value = "يرجى تسجيل الدخول بحساب المالك المربوط (Gmail) أولاً قبل استخدام البصمة."
            return
        }
        _loginError.value = null
        unlockApp()
    }

    fun showLoginError(message: String) { _loginError.value = message }

    fun lockApp() {
        _isUnlocked.value = false
        _loggedInMember.value = null
        SyncWorker.clearLoginSession(getApplication())
    }
    fun clearScanFeedback() { _scanFeedback.value = null }
    fun clearPendingUnknownQr() { _pendingUnknownQr.value = null }
    fun clearToast() { _toastMessage.value = null }
    fun openGmailLinkScreen() { _showGmailLinkScreen.value = true }
    fun closeGmailLinkScreen() { _showGmailLinkScreen.value = false }
    fun startBadgeLoginScan(role: String) { _pendingLoginScanRole.value = role; _loginError.value = null }
    fun cancelBadgeLoginScan() { _pendingLoginScanRole.value = null }
    fun startFaceEnrollment(person: PersonEntity) { _enrollingFacePerson.value = person }
    fun cancelFaceEnrollment() { _enrollingFacePerson.value = null }

    fun startUserFaceEnrollment(user: UserEntity) { _enrollingFaceUser.value = user }
    fun cancelUserFaceEnrollment() { _enrollingFaceUser.value = null }

    fun saveEnrolledFaceSignature(signature: String) {
        val target = _enrollingFacePerson.value ?: return
        viewModelScope.launch {
            val updated = target.copy(faceSignature = signature, synced = false, updatedAtMillis = System.currentTimeMillis())
            personDao.update(updated)
            if (_loggedInMember.value?.id == updated.id) {
                _loggedInMember.value = updated
            }
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = updated.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "ENROLL_FACE",
                    description = "تسجيل / تحديث بصمة الوجه للعضو: ${updated.fullName}"
                )
            )
            _enrollingFacePerson.value = null
            _toastMessage.value = "تم حفظ بصمة وجه ${updated.fullName} بنجاح ✅"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun saveEnrolledUserFaceSignature(signature: String) {
        val target = _enrollingFaceUser.value ?: return
        viewModelScope.launch {
            val updated = target.copy(faceSignature = signature)
            userDao.upsert(updated)
            if (_currentUser.value.id == updated.id) {
                _currentUser.value = updated
            }
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = updated.campaignId,
                    actorUserId = updated.id,
                    actorName = updated.fullName,
                    actionType = "ENROLL_USER_FACE",
                    description = "تسجيل / تحديث بصمة الوجه للمشرف: ${updated.fullName}"
                )
            )
            _enrollingFaceUser.value = null
            _toastMessage.value = "تم حفظ بصمة وجهك يا ${updated.fullName} بنجاح ✅"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun linkUserEmail(user: UserEntity, email: String) {
        val clean = email.trim()
        if (!clean.contains("@")) {
            _toastMessage.value = "يرجى اختيار بريد Gmail صحيح"
            return
        }
        viewModelScope.launch {
            val updated = user.copy(email = clean)
            userDao.upsert(updated)
            if (_currentUser.value.id == updated.id) {
                _currentUser.value = updated
            }
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = updated.campaignId,
                    actorUserId = updated.id,
                    actorName = updated.fullName,
                    actionType = "LINK_USER_EMAIL",
                    description = "ربط حساب Gmail للمشرف ${updated.fullName}: $clean"
                )
            )
            _toastMessage.value = "تم ربط بريدك $clean بنجاح ✅"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun handleQrScanned(rawCode: String) {
        val code = rawCode.trim()
        if (code.isBlank()) return
        viewModelScope.launch {
            val existing = personDao.findByQrCode(code)
            if (existing == null) {
                _pendingUnknownQr.value = code to null
                _scanFeedback.value = ScanResultUi.UnknownQr(code, null)
                return@launch
            }
            if (existing.isPlaceholder) {
                _pendingUnknownQr.value = code to existing
                _scanFeedback.value = ScanResultUi.UnknownQr(code, existing)
                return@launch
            }
            recordAttendance(existing, method = "QR")
        }
    }

    fun handleFaceSignatureScanned(signature: String) {
        viewModelScope.launch {
            val candidates = personDao.getAllPeople().filter { !it.isPlaceholder && !it.faceSignature.isNullOrBlank() }
            if (candidates.isEmpty()) {
                _scanFeedback.value = ScanResultUi.Error("لا توجد بصمات وجوه مسجلة بعد. افتح ملف الطالب واضغط «تسجيل الوجه».")
                return@launch
            }
            var best: PersonEntity? = null
            var bestScore = 0f
            var secondBestScore = 0f
            for (person in candidates) {
                val score = FaceRecognitionHelper.matchScore(signature, person.faceSignature ?: "")
                if (score > bestScore) {
                    secondBestScore = bestScore
                    bestScore = score
                    best = person
                } else if (score > secondBestScore) {
                    secondBestScore = score
                }
            }
            val decision = FaceRecognitionHelper.evaluateDecision(bestScore, secondBestScore, candidates.size, isNeuralModel = FaceRecognitionHelper.isNeuralSignature(signature))
            if (best != null && decision.matched) {
                recordAttendance(best, method = "FACE")
            } else if (best != null && bestScore >= 0.78f) {
                _scanFeedback.value = ScanResultUi.Error("الوجه قريب من أكثر من طالب (ثقة غير حاسمة). يرجى مسح بطاقة QR لتفادي الخطأ.")
            } else {
                _scanFeedback.value = ScanResultUi.Error("لم يتم التعرّف على الوجه بدقة كافية. جرّب إضاءة أوضح أو امسح QR.")
            }
        }
    }

    private suspend fun recordAttendance(person: PersonEntity, method: String) {
        val today = TimeAndGamification.todayDateString()
        val already = attendanceDao.findTodayRecord(person.id, today)
        if (already != null) {
            val tStr = TimeAndGamification.formatTime(already.checkInTimeMillis)
            _scanFeedback.value = ScanResultUi.Duplicate(
                "${person.fullName} مسجّل حضوره بالفعل اليوم الساعة $tStr",
                studentName = person.fullName,
                timeText = tStr
            )
            return
        }
        val camp = campaignDao.getCampaign() ?: CampaignEntity()
        val now = System.currentTimeMillis()
        val (status, lateMinutes) = TimeAndGamification.evaluateStatus(now, camp.startTimeHhmm, camp.graceMinutes)
        val actor = _currentUser.value

        attendanceDao.insertStrict(
            AttendanceEntity(
                id = UUID.randomUUID().toString(),
                campaignId = camp.id,
                personId = person.id,
                personNameSnapshot = person.fullName,
                attendanceDate = today,
                checkInTimeMillis = now,
                status = status,
                lateMinutes = lateMinutes,
                method = method,
                recordedByUserId = actor.id,
                recordedByName = actor.fullName,
                synced = false
            )
        )
        val gainedXp = if (status == "ON_TIME") 15 else 8
        personDao.update(person.copy(xpPoints = person.xpPoints + gainedXp, synced = false, updatedAtMillis = now))
        val statusText = if (status == "ON_TIME") "في الموعد ✅ (+15 XP)" else "متأخر $lateMinutes دقيقة ⏱ (+8 XP)"
        _scanFeedback.value = ScanResultUi.Success(
            "تم تسجيل ${person.fullName} — $statusText",
            status == "LATE",
            lateMinutes,
            studentName = person.fullName,
            xpGained = gainedXp
        )
        SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
    }

    fun recordAttendanceForDate(person: PersonEntity, dateStr: String, isLate: Boolean = false) {
        val cleanDate = dateStr.trim()
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleanDate)) {
            _toastMessage.value = "صيغة التاريخ يجب أن تكون YYYY-MM-DD"
            return
        }
        viewModelScope.launch {
            val already = attendanceDao.findTodayRecord(person.id, cleanDate)
            if (already != null) {
                _toastMessage.value = "${person.fullName} مسجّل مسبقاً بتاريخ $cleanDate"
                return@launch
            }
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val actor = _currentUser.value
            val status = if (isLate) "LATE" else "ON_TIME"
            val gainedXp = if (isLate) 8 else 15
            val now = System.currentTimeMillis()
            val parsedMillis = try {
                java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                    .parse("$cleanDate ${camp.startTimeHhmm}")?.time ?: now
            } catch (_: Exception) {
                now
            }
            attendanceDao.insertStrict(
                AttendanceEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    personId = person.id,
                    personNameSnapshot = person.fullName,
                    attendanceDate = cleanDate,
                    checkInTimeMillis = parsedMillis,
                    status = status,
                    lateMinutes = if (isLate) 15 else 0,
                    method = "MANUAL_PAST",
                    recordedByUserId = actor.id,
                    recordedByName = actor.fullName,
                    synced = false
                )
            )
            personDao.update(person.copy(xpPoints = person.xpPoints + gainedXp, synced = false, updatedAtMillis = now))
            _toastMessage.value = "تم إضافة حضور ${person.fullName} بتاريخ $cleanDate (+$gainedXp XP)"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun registerPersonFromQrAndCheckIn(
        qrCode: String,
        existingPlaceholderId: String?,
        firstName: String,
        fatherName: String,
        familyName: String,
        nationalId: String?,
        phone: String?,
        email: String? = null,
        checkInImmediately: Boolean = true
    ) {
        if (firstName.isBlank()) {
            _toastMessage.value = "الاسم الأول مطلوب"
            return
        }
        viewModelScope.launch {
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val actor = _currentUser.value
            val allCodes = personDao.getAllPeople().map { it.qrCode }.toSet()
            val finalQr = qrCode.ifBlank { QrGenerator.generateUniqueNotIn(allCodes) }
            val person = PersonEntity(
                id = existingPlaceholderId ?: finalQr,
                campaignId = camp.id,
                qrCode = finalQr,
                firstName = firstName.trim(),
                fatherName = fatherName.trim(),
                familyName = familyName.trim(),
                nationalId = nationalId?.trim()?.ifBlank { null },
                phone = phone?.trim()?.ifBlank { null },
                email = email?.trim()?.ifBlank { null },
                isPlaceholder = false,
                synced = false
            )
            personDao.upsert(person)
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "ADD_PERSON",
                    description = "تسجيل ${person.fullName} وربطه بالرمز ${person.qrCode}"
                )
            )
            _pendingUnknownQr.value = null
            if (checkInImmediately) recordAttendance(person, method = "QR")
            else _toastMessage.value = "تمت إضافة ${person.fullName}"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun updatePersonDetails(
        person: PersonEntity,
        firstName: String,
        fatherName: String,
        familyName: String,
        nationalId: String?,
        phone: String?,
        email: String?
    ) {
        if (firstName.isBlank()) {
            _toastMessage.value = "الاسم الأول مطلوب"
            return
        }
        viewModelScope.launch {
            val updated = person.copy(
                firstName = firstName.trim(),
                fatherName = fatherName.trim(),
                familyName = familyName.trim(),
                nationalId = nationalId?.trim()?.ifBlank { null },
                phone = phone?.trim()?.ifBlank { null },
                email = email?.trim()?.ifBlank { null },
                isPlaceholder = false,
                synced = false,
                updatedAtMillis = System.currentTimeMillis()
            )
            personDao.update(updated)
            if (_loggedInMember.value?.id == updated.id) {
                _loggedInMember.value = updated
            }
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = updated.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "EDIT_PERSON",
                    description = "تعديل بيانات ${updated.fullName}"
                )
            )
            _toastMessage.value = "تم حفظ تعديلات ${updated.fullName}"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun linkMemberEmail(person: PersonEntity, email: String) {
        updatePersonDetails(person, person.firstName, person.fatherName, person.familyName, person.nationalId, person.phone, email)
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            personDao.deleteById(person.id)
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = person.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "DELETE_PERSON",
                    description = "حذف ملف ${person.fullName} (${person.qrCode})"
                )
            )
            withContext(Dispatchers.IO) {
                SupabaseSyncClient().deletePersonRemote(person.id, person.qrCode)
            }
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = "تم حذف ${person.fullName}"
        }
    }

    fun deletePeopleBatch(targets: List<PersonEntity>) {
        if (targets.isEmpty()) return
        viewModelScope.launch {
            val ids = targets.map { it.id }.toSet()
            targets.forEach { personDao.deleteById(it.id) }
            if (_loggedInMember.value?.id in ids) {
                _loggedInMember.value = null
            }
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val actor = _currentUser.value
            val desc = if (targets.size == 1) {
                "حذف ملف ${targets.first().fullName} (${targets.first().qrCode})"
            } else {
                "حذف جماعي لعدد ${targets.size} من ${camp.memberLabel}"
            }
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "DELETE_PEOPLE_BATCH",
                    description = desc
                )
            )
            withContext(Dispatchers.IO) {
                val client = SupabaseSyncClient()
                if (client.isConfigured) {
                    targets.forEach { client.deletePersonRemote(it.id, it.qrCode) }
                }
            }
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = if (targets.size == 1) {
                "تم حذف ${targets.first().fullName} ✅"
            } else {
                "تم حذف ${targets.size} طالب بنجاح ✅"
            }
        }
    }

    fun generateBlankQrBatch(count: Int = 20) {
        viewModelScope.launch {
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val batch = (1..count).map {
                val code = QrGenerator.generateUniqueCode()
                PersonEntity(
                    id = code,
                    campaignId = camp.id,
                    qrCode = code,
                    firstName = "",
                    isPlaceholder = true,
                    synced = false
                )
            }
            personDao.insertAllIgnore(batch)
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = "تم توليد $count بطاقة QR جاهزة وجارٍ رفعها للسحابة"
        }
    }

    fun manualCheckIn(person: PersonEntity) {
        viewModelScope.launch { recordAttendance(person, method = "MANUAL") }
    }

    private suspend fun recalculatePersonXp(personId: String): Int {
        val remaining = attendanceDao.getRecordsForPerson(personId)
        val newXp = remaining.sumOf { if (it.status == "ON_TIME") 15.toInt() else 8.toInt() }
        val person = personDao.findById(personId)
        if (person != null) {
            val updated = person.copy(
                xpPoints = newXp,
                synced = false,
                updatedAtMillis = System.currentTimeMillis()
            )
            personDao.update(updated)
            if (_loggedInMember.value?.id == updated.id) {
                _loggedInMember.value = updated
            }
        }
        return newXp
    }

    fun deleteAttendanceRecord(record: AttendanceEntity) {
        viewModelScope.launch {
            val deductedXp = if (record.status == "ON_TIME") 15 else 8
            attendanceDao.deleteById(record.id)
            val remainingXp = recalculatePersonXp(record.personId)
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = record.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "DELETE_ATTENDANCE",
                    description = "حذف سجل حضور ${record.personNameSnapshot} ليوم ${record.attendanceDate} (خصم $deductedXp XP — المتبقي $remainingXp XP)"
                )
            )
            withContext(Dispatchers.IO) {
                SupabaseSyncClient().deleteAttendanceRemote(record.personId, record.attendanceDate)
            }
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = "تم حذف السجل وخصم $deductedXp XP من ${record.personNameSnapshot}"
        }
    }

    fun updateCampaignSettings(
        name: String,
        memberLabel: String,
        startTimeHhmm: String,
        endTimeHhmm: String,
        graceMinutes: Int,
        faceRecognitionEnabled: Boolean
    ) {
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            campaignDao.upsert(
                current.copy(
                    name = name.trim().ifBlank { current.name },
                    memberLabel = memberLabel.trim().ifBlank { current.memberLabel },
                    startTimeHhmm = startTimeHhmm.trim().ifBlank { "08:00" },
                    endTimeHhmm = endTimeHhmm.trim().ifBlank { "09:00" },
                    graceMinutes = graceMinutes.coerceIn(0, 240),
                    faceRecognitionEnabled = faceRecognitionEnabled,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = "تم حفظ الإعدادات بنجاح"
        }
    }

    fun addSupervisor(fullName: String, phone: String?, canExport: Boolean) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val code = QrGenerator.generateUniqueCode("SUP")
            val sup = UserEntity(
                id = UUID.randomUUID().toString(),
                campaignId = camp.id,
                fullName = fullName.trim(),
                role = "SUPERVISOR",
                accessCode = code,
                phone = phone?.trim()?.ifBlank { null },
                canScanQr = true,
                canAddPeople = true,
                canExport = canExport,
                isActive = true
            )
            userDao.upsert(sup)
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "ADD_SUPERVISOR",
                    description = "إضافة المشرف: ${sup.fullName} (رمز الدخول: $code)"
                )
            )
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = "تمت إضافة المشرف ${sup.fullName} — رمزه: $code"
        }
    }

    fun toggleSupervisorRole(user: UserEntity) {
        if (user.role == "OWNER") return
        viewModelScope.launch {
            val updated = user.copy(isActive = !user.isActive)
            userDao.upsert(updated)
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun saveOwnerEmailAndSyncAll(email: String) {
        val clean = email.trim().lowercase()
        if (!clean.contains("@")) {
            _toastMessage.value = "يرجى إدخال بريد Gmail صحيح"
            _loginError.value = "يرجى إدخال بريد Gmail صحيح"
            return
        }
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            val localOwner = current.ownerEmail?.trim()?.lowercase().orEmpty()

            // حماية صارمة: إذا كانت الحملة المحلية مربوطة ببريد مالك آخر، يُرفض الدخول ولا يُستبدل البريد!
            if (localOwner.isNotBlank() && localOwner != clean) {
                val errMsg = "هذا البريد لا يطابق بريد مالك الحملة المسجّل على هذا الجهاز."
                _loginError.value = errMsg
                _toastMessage.value = errMsg
                return@launch
            }

            _loginError.value = null
            _toastMessage.value = "جارٍ التحقق من حساب المالك ومزامنة السحابة..."
            _syncStatusMessage.value = "جارٍ المزامنة مع Supabase..."
            val localHasData = personDao.getAllPeople().isNotEmpty() || attendanceDao.getAll().isNotEmpty()

            // فحص السحابة أولاً عند عدم وجود بريد مالك محلي (جهاز جديد أو بعد مسح البيانات)
            if (localOwner.isBlank()) {
                val cloudCheck = withContext(Dispatchers.IO) {
                    val client = SupabaseSyncClient()
                    if (!client.isConfigured) {
                        Pair<CampaignEntity?, String?>(null, null)
                    } else {
                        val matched = client.pullCampaignByOwnerEmail(clean)
                        val defaultCamp = if (matched == null) client.pullCampaign("default-campaign") else null
                        if (matched == null && defaultCamp != null && !defaultCamp.ownerEmail.isNullOrBlank() &&
                            !defaultCamp.ownerEmail.equals(clean, ignoreCase = true)
                        ) {
                            Pair(null, "لا توجد حملة مرتبطة بهذا البريد. لا يمكنك الدخول إلى حملة مالك آخر.")
                        } else {
                            Pair(matched, null)
                        }
                    }
                }
                if (cloudCheck.second != null) {
                    _loginError.value = cloudCheck.second
                    _toastMessage.value = cloudCheck.second
                    return@launch
                }
                // إذا وُجدت حملة مطابقة لهذا الإيميل على السحابة اسحبها كاملة
                val matchedRemote = cloudCheck.first
                if (matchedRemote != null) {
                    withContext(Dispatchers.IO) {
                        SyncWorker.pullAllIntoLocal(
                            client = SupabaseSyncClient(),
                            db = db,
                            overwriteSynced = true,
                            campaignIdOverride = matchedRemote.id,
                            preferredOwnerEmail = clean
                        )
                    }
                    SyncWorker.setVerifiedOwnerEmail(getApplication(), clean)
                    SyncWorker.saveLoginSession(getApplication(), _currentUser.value.role, _currentUser.value.id, null)
                    _showGmailLinkScreen.value = false
                    _isUnlocked.value = true
                    _toastMessage.value = "تم التحقق من المالك واستعادة بيانات الحملة ✅"
                    return@launch
                }
            }

            // أول ربط رسمي للمالك بهذه الحملة (أو إعادة تأكيد نفس المالك)
            campaignDao.upsert(current.copy(ownerEmail = clean, updatedAtMillis = System.currentTimeMillis()))
            val ownerUser = userDao.getAllUsers().firstOrNull { it.role == "OWNER" }
            if (ownerUser != null) {
                val updatedOwner = ownerUser.copy(email = clean)
                userDao.upsert(updatedOwner)
                if (_currentUser.value.id == updatedOwner.id) {
                    _currentUser.value = updatedOwner
                }
            }
            val report = withContext(Dispatchers.IO) {
                SyncWorker.syncAllNow(
                    client = SupabaseSyncClient(),
                    db = db,
                    forcePushAll = localHasData,
                    preferredOwnerEmail = clean
                )
            }
            val summary = report.summaryArabic()
            SyncWorker.saveLastSyncStatus(getApplication(), summary)
            _syncStatusMessage.value = summary
            SyncWorker.setVerifiedOwnerEmail(getApplication(), clean)
            SyncWorker.saveLoginSession(getApplication(), _currentUser.value.role, _currentUser.value.id, null)
            _showGmailLinkScreen.value = false
            _isUnlocked.value = true
            _toastMessage.value = if (report.ok) "تم التحقق من المالك ومزامنة كل البيانات ✅" else summary
        }
    }

    fun handleOAuthCallback(uriString: String) {
        val tokenMatch = Regex("access_token=([^&]+)").find(uriString) ?: return
        val accessToken = tokenMatch.groupValues[1]
        viewModelScope.launch {
            val oauthEmail = withContext(Dispatchers.IO) {
                SupabaseSyncClient().fetchAuthUserEmail(accessToken)
            }
            if (oauthEmail.isNullOrBlank()) {
                _loginError.value = "تعذّر التحقق من بريد حساب Google. حاول مجدداً."
                return@launch
            }
            saveOwnerEmailAndSyncAll(oauthEmail)
        }
    }

    fun loginSupervisorByIdentifier(raw: String) {
        val query = raw.trim()
        if (query.isBlank()) {
            _loginError.value = "أدخل رمز المشرف (SUP-...) أو Gmail"
            return
        }
        viewModelScope.launch {
            suspend fun findLocalSupervisor(): UserEntity? = userDao.getAllUsers().firstOrNull {
                it.role == "SUPERVISOR" && it.isActive && (
                    it.accessCode.equals(query, ignoreCase = true) ||
                        it.email.equals(query, ignoreCase = true)
                    )
            }
            var match = findLocalSupervisor()
            var remoteError: String? = null
            if (match == null) {
                _loginError.value = "جارٍ البحث في السحابة..."
                val remoteMatch = withContext(Dispatchers.IO) {
                    val client = SupabaseSyncClient()
                    if (client.isConfigured) {
                        val found = client.findSupervisorRemote(query)
                        if (found != null) {
                            SyncWorker.pullAllIntoLocal(client, db, overwriteSynced = true, campaignIdOverride = found.campaignId)
                        } else {
                            SyncWorker.pullAllIntoLocal(client, db, overwriteSynced = true)
                            remoteError = client.lastError
                        }
                        found
                    } else {
                        remoteError = "إعدادات Supabase غير مضبوطة في البناء"
                        null
                    }
                }
                match = remoteMatch ?: findLocalSupervisor()
            }
            if (match != null) {
                _currentUser.value = match
                _loggedInMember.value = null
                _loginError.value = null
                _pendingLoginScanRole.value = null
                SyncWorker.saveLoginSession(getApplication(), _currentUser.value.role, _currentUser.value.id, _loggedInMember.value?.id)
                _isUnlocked.value = true
                _toastMessage.value = "مرحباً ${match.fullName} (مشرف)"
            } else {
                _loginError.value = if (!remoteError.isNullOrBlank()) {
                    "تعذّر التحقق من السحابة: $remoteError"
                } else {
                    "لم يتم العثور على مشرف نشط بهذه البيانات (محلياً أو على السحابة)"
                }
            }
        }
    }

    fun loginMemberByIdentifier(raw: String) {
        val query = raw.trim()
        if (query.isBlank()) {
            _loginError.value = "أدخل رمز الطالب (HDR-...) أو Gmail"
            return
        }
        viewModelScope.launch {
            suspend fun findLocalMember(): PersonEntity? = personDao.getAllPeople().firstOrNull {
                !it.isPlaceholder && (
                    it.qrCode.equals(query, ignoreCase = true) ||
                        it.email.equals(query, ignoreCase = true)
                    )
            }
            var match = findLocalMember()
            var remoteError: String? = null
            if (match == null) {
                _loginError.value = "جارٍ البحث في السحابة..."
                val remoteMatch = withContext(Dispatchers.IO) {
                    val client = SupabaseSyncClient()
                    if (client.isConfigured) {
                        val found = client.findMemberRemote(query)
                        if (found != null) {
                            SyncWorker.pullAllIntoLocal(client, db, overwriteSynced = true, campaignIdOverride = found.campaignId)
                        } else {
                            SyncWorker.pullAllIntoLocal(client, db, overwriteSynced = true)
                            remoteError = client.lastError
                        }
                        found
                    } else {
                        remoteError = "إعدادات Supabase غير مضبوطة في البناء"
                        null
                    }
                }
                match = remoteMatch ?: findLocalMember()
            }
            if (match != null) {
                _loggedInMember.value = match
                _loginError.value = null
                _pendingLoginScanRole.value = null
                SyncWorker.setSessionActive(getApplication(), true)
                _isUnlocked.value = true
            } else {
                _loginError.value = if (!remoteError.isNullOrBlank()) {
                    "تعذّر التحقق من السحابة: $remoteError"
                } else {
                    "لم يتم العثور على بيانات مطابقة لهذا الرمز أو البيانات (محلياً أو على السحابة)"
                }
            }
        }
    }

    fun logoutToLoginScreen() {
        _loggedInMember.value = null
        _showGmailLinkScreen.value = false
        _pendingLoginScanRole.value = null
        _enrollingFacePerson.value = null
        SyncWorker.setSessionActive(getApplication(), false)
        _isUnlocked.value = false
    }

    fun triggerCloudSync() {
        viewModelScope.launch {
            _toastMessage.value = "جارٍ رفع ومزامنة كل البيانات مع السحابة..."
            _syncStatusMessage.value = "جارٍ المزامنة الآن..."
            val report = withContext(Dispatchers.IO) {
                SyncWorker.syncAllNow(
                    client = SupabaseSyncClient(),
                    db = db,
                    forcePushAll = true
                )
            }
            val summary = report.summaryArabic()
            SyncWorker.saveLastSyncStatus(getApplication(), summary)
            _syncStatusMessage.value = summary
            _toastMessage.value = summary
        }
    }

    fun setFaceRecognitionEnabledInstant(enabled: Boolean) {
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            campaignDao.upsert(current.copy(faceRecognitionEnabled = enabled, updatedAtMillis = System.currentTimeMillis()))
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
            _toastMessage.value = if (enabled) "تم تفعيل التعرّف على الوجه مع QR معاً ✅" else "تم إيقاف التعرّف على الوجه"
        }
    }

    fun loginMemberByFaceSignature(signature: String) {
        viewModelScope.launch {
            val candidates = personDao.getAllPeople().filter { !it.isPlaceholder && !it.faceSignature.isNullOrBlank() }
            if (candidates.isEmpty()) {
                _loginError.value = "لا توجد بصمات وجوه مسجلة بعد. اطلب من المشرف تسجيل وجهك من ملفك."
                _pendingLoginScanRole.value = null
                return@launch
            }
            var best: PersonEntity? = null
            var bestScore = 0f
            for (person in candidates) {
                val score = FaceRecognitionHelper.matchScore(signature, person.faceSignature ?: "")
                if (score > bestScore) {
                    bestScore = score
                    best = person
                }
            }
            if (best != null && bestScore >= 0.78f) {
                _loggedInMember.value = best
                _loginError.value = null
                _pendingLoginScanRole.value = null
                _isUnlocked.value = true
                _toastMessage.value = "أهلاً ${best.fullName}! تم الدخول بالوجه"
            } else {
                _loginError.value = "لم تتم مطابقة الوجه بثقة كافية — جرّب الإضاءة الواضحة أو رمز QR"
                _pendingLoginScanRole.value = null
            }
        }
    }

    fun importBackupFromJson(imported: com.hader.attendance.util.ImportedBackupData) {
        viewModelScope.launch {
            imported.campaign?.let { campaignDao.upsert(it) }
            imported.people.forEach { personDao.upsert(it) }
            imported.attendance.forEach { attendanceDao.insertIgnore(it) }
            _toastMessage.value = "تم استيراد ${imported.people.size} ملف و${imported.attendance.size} سجل حضور ✅"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }


    fun updateSupervisorPermissions(
        user: UserEntity,
        canScan: Boolean,
        canAdd: Boolean,
        canExport: Boolean,
        canDeleteAttendance: Boolean,
        canEditSettings: Boolean
    ) {
        if (user.role == "OWNER") return
        viewModelScope.launch {
            val updated = user.copy(
                canScanQr = canScan,
                canAddPeople = canAdd,
                canExport = canExport,
                canDeleteAttendance = canDeleteAttendance,
                canEditSettings = canEditSettings
            )
            userDao.upsert(updated)
            if (_currentUser.value.id == updated.id) {
                _currentUser.value = updated
            }
            _toastMessage.value = "تم تحديث صلاحيات ${user.fullName} بنجاح ✅"
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

    fun importFromExcel(imported: ImportedExcelData) {
        viewModelScope.launch {
            fun normalizeName(name: String): String =
                name.trim().lowercase().replace(Regex("\\s+"), " ")

            val allExisting = personDao.getAllPeople()
            val usedQrs = allExisting.map { it.qrCode.uppercase() }.toMutableSet()
            val existingByQr = allExisting.associateBy { it.qrCode.uppercase() }.toMutableMap()
            val existingByName = allExisting
                .filter { !it.isPlaceholder && it.fullName.isNotBlank() }
                .associateBy { normalizeName(it.fullName) }
                .toMutableMap()

            fun nextFreeQr(): String {
                var code = QrGenerator.generateUniqueCode()
                while (usedQrs.contains(code.uppercase())) {
                    code = QrGenerator.generateUniqueCode()
                }
                usedQrs.add(code.uppercase())
                return code
            }

            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val actor = _currentUser.value
            val idMap = mutableMapOf<String, String>()
            val affectedIds = mutableSetOf<String>()
            val duplicateNames = mutableListOf<String>()
            var addedCount = 0
            var updatedCount = 0
            var reassignedQrCount = 0

            imported.people.forEach { p ->
                val rawQr = p.qrCode.trim().uppercase()
                val existingQrOwner = if (rawQr.isNotBlank()) existingByQr[rawQr] else null

                if (p.isPlaceholder) {
                    if (existingQrOwner == null && rawQr.isNotBlank()) {
                        val ph = p.copy(id = rawQr, qrCode = rawQr, campaignId = camp.id, synced = false)
                        personDao.upsert(ph)
                        existingByQr[rawQr] = ph
                        usedQrs.add(rawQr)
                        idMap[p.id] = ph.id
                    }
                    return@forEach
                }

                val normName = normalizeName(p.fullName)
                val existingSameName = if (normName.isNotBlank()) existingByName[normName] else null

                // 1. إذا كان الاسم موجوداً بالفعل مسبقاً (أو مكرر داخل نفس الملف)
                if (existingSameName != null) {
                    if (rawQr.isNotBlank() && existingSameName.qrCode.equals(rawQr, ignoreCase = true)) {
                        // نفس الطالب ونفس الباركود: تحديث بياناته فقط بدون تكرار
                        val updated = existingSameName.copy(
                            firstName = p.firstName.ifBlank { existingSameName.firstName },
                            fatherName = p.fatherName.ifBlank { existingSameName.fatherName },
                            familyName = p.familyName.ifBlank { existingSameName.familyName },
                            nationalId = p.nationalId ?: existingSameName.nationalId,
                            phone = p.phone ?: existingSameName.phone,
                            email = p.email ?: existingSameName.email,
                            isPlaceholder = false,
                            synced = false,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                        personDao.update(updated)
                        existingByName[normName] = updated
                        existingByQr[updated.qrCode.uppercase()] = updated
                        idMap[p.id] = updated.id
                        affectedIds.add(updated.id)
                        updatedCount++
                    } else {
                        // اسم مكرر بباركود مختلف أو فارغ: تخطي ومنع التعارض مع التنبيه
                        duplicateNames.add(p.fullName.ifBlank { rawQr })
                        idMap[p.id] = existingSameName.id
                    }
                    return@forEach
                }

                // 2. إذا كان الباركود موجوداً ومربوطاً بطالب حقيقي آخر: امنع التعارض وامنح هذا الطالب باركود فريد جديد
                val targetQr: String
                val targetId: String
                if (existingQrOwner != null && !existingQrOwner.isPlaceholder) {
                    targetQr = nextFreeQr()
                    targetId = targetQr
                    reassignedQrCount++
                } else if (existingQrOwner != null && existingQrOwner.isPlaceholder) {
                    // بطاقة فارغة جاهزة: اربط الطالب بها
                    targetQr = existingQrOwner.qrCode
                    targetId = existingQrOwner.id
                } else if (rawQr.isNotBlank()) {
                    targetQr = rawQr
                    targetId = rawQr
                    usedQrs.add(rawQr)
                } else {
                    targetQr = nextFreeQr()
                    targetId = targetQr
                }

                val saved = p.copy(
                    id = targetId,
                    campaignId = camp.id,
                    qrCode = targetQr,
                    isPlaceholder = false,
                    synced = false,
                    updatedAtMillis = System.currentTimeMillis()
                )
                personDao.upsert(saved)
                existingByQr[targetQr.uppercase()] = saved
                if (normName.isNotBlank()) existingByName[normName] = saved
                idMap[p.id] = saved.id
                affectedIds.add(saved.id)
                addedCount++
            }

            var importedAttCount = 0
            imported.attendance.forEach { a ->
                val resolvedPersonId = idMap[a.personId] ?: a.personId
                val targetPerson = personDao.findById(resolvedPersonId)
                if (targetPerson != null) {
                    attendanceDao.insertIgnore(
                        a.copy(
                            campaignId = camp.id,
                            personId = targetPerson.id,
                            synced = false
                        )
                    )
                    affectedIds.add(targetPerson.id)
                    importedAttCount++
                }
            }

            if (importedAttCount > 0) {
                affectedIds.forEach { recalculatePersonXp(it) }
            }

            val msgParts = mutableListOf("تم استيراد Excel: إضافة $addedCount طالب، تحديث $updatedCount، حضور $importedAttCount")
            if (reassignedQrCount > 0) {
                msgParts.add("توليد باركود فريد جديد لـ $reassignedQrCount لتجنب التعارض")
            }
            if (duplicateNames.isNotEmpty()) {
                val preview = duplicateNames.distinct().take(5).joinToString("، ")
                msgParts.add("⚠️ تم تخطي ${duplicateNames.size} مكرر ($preview)")
            }
            val finalMsg = msgParts.joinToString(" — ")

            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "IMPORT_EXCEL",
                    description = if (duplicateNames.isNotEmpty()) {
                        "$finalMsg | قائمة المكررين: ${duplicateNames.distinct().joinToString("، ")}"
                    } else finalMsg
                )
            )

            _toastMessage.value = finalMsg
            SyncWorker.enqueueNow(getApplication()); runSilentAutoSync()
        }
    }

}
