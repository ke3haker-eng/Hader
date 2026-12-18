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
import com.hader.attendance.data.remote.SyncWorker
import com.hader.attendance.util.FaceRecognitionHelper
import com.hader.attendance.util.QrGenerator
import com.hader.attendance.util.TimeAndGamification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ScanResultUi {
    data class Success(val message: String, val isLate: Boolean, val lateMinutes: Int) : ScanResultUi()
    data class Duplicate(val message: String) : ScanResultUi()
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

    private val _scanFeedback = MutableStateFlow<ScanResultUi?>(null)
    val scanFeedback: StateFlow<ScanResultUi?> = _scanFeedback.asStateFlow()

    private val _pendingUnknownQr = MutableStateFlow<Pair<String, PersonEntity?>?>(null)
    val pendingUnknownQr: StateFlow<Pair<String, PersonEntity?>?> = _pendingUnknownQr.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun unlockApp() { _isUnlocked.value = true }
    fun lockApp() { _isUnlocked.value = false }
    fun clearScanFeedback() { _scanFeedback.value = null }
    fun clearPendingUnknownQr() { _pendingUnknownQr.value = null }
    fun clearToast() { _toastMessage.value = null }
    fun openGmailLinkScreen() { _showGmailLinkScreen.value = true }
    fun closeGmailLinkScreen() { _showGmailLinkScreen.value = false }
    fun startBadgeLoginScan(role: String) { _pendingLoginScanRole.value = role; _loginError.value = null }
    fun cancelBadgeLoginScan() { _pendingLoginScanRole.value = null }
    fun startFaceEnrollment(person: PersonEntity) { _enrollingFacePerson.value = person }
    fun cancelFaceEnrollment() { _enrollingFacePerson.value = null }

    fun saveEnrolledFaceSignature(signature: String) {
        val target = _enrollingFacePerson.value ?: return
        viewModelScope.launch {
            val updated = target.copy(faceSignature = signature, synced = false, updatedAtMillis = System.currentTimeMillis())
            personDao.update(updated)
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = updated.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "ENROLL_FACE",
                    description = "تسجيل بصمة الوجه للعضو: ${updated.fullName}"
                )
            )
            _enrollingFacePerson.value = null
            _toastMessage.value = "تم حفظ بصمة وجه ${updated.fullName} بنجاح ✅"
            SyncWorker.enqueueNow(getApplication())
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
            for (person in candidates) {
                val score = FaceRecognitionHelper.matchScore(signature, person.faceSignature ?: "")
                if (score > bestScore) {
                    bestScore = score
                    best = person
                }
            }
            if (best != null && bestScore >= 0.78f) {
                recordAttendance(best, method = "FACE")
            } else {
                _scanFeedback.value = ScanResultUi.Error("لم يتم التعرّف على الوجه بثقة كافية. جرّب مسح QR.")
            }
        }
    }

    private suspend fun recordAttendance(person: PersonEntity, method: String) {
        val today = TimeAndGamification.todayDateString()
        val already = attendanceDao.findTodayRecord(person.id, today)
        if (already != null) {
            _scanFeedback.value = ScanResultUi.Duplicate(
                "${person.fullName} مسجّل حضوره بالفعل اليوم الساعة ${TimeAndGamification.formatTime(already.checkInTimeMillis)}"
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
        _scanFeedback.value = ScanResultUi.Success("تم تسجيل ${person.fullName} — $statusText", status == "LATE", lateMinutes)
        SyncWorker.enqueueNow(getApplication())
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
            val person = PersonEntity(
                id = existingPlaceholderId ?: UUID.randomUUID().toString(),
                campaignId = camp.id,
                qrCode = qrCode.ifBlank { QrGenerator.generateUniqueCode() },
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
            SyncWorker.enqueueNow(getApplication())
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
            SyncWorker.enqueueNow(getApplication())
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
            _toastMessage.value = "تم حذف ${person.fullName}"
        }
    }

    fun generateBlankQrBatch(count: Int = 20) {
        viewModelScope.launch {
            val camp = campaignDao.getCampaign() ?: CampaignEntity()
            val batch = (1..count).map {
                PersonEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = camp.id,
                    qrCode = QrGenerator.generateUniqueCode(),
                    firstName = "",
                    isPlaceholder = true,
                    synced = false
                )
            }
            personDao.insertAllIgnore(batch)
            _toastMessage.value = "تم توليد $count بطاقة QR جاهزة"
        }
    }

    fun manualCheckIn(person: PersonEntity) {
        viewModelScope.launch { recordAttendance(person, method = "MANUAL") }
    }

    fun deleteAttendanceRecord(record: AttendanceEntity) {
        viewModelScope.launch {
            attendanceDao.deleteById(record.id)
            val actor = _currentUser.value
            auditDao.insert(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    campaignId = record.campaignId,
                    actorUserId = actor.id,
                    actorName = actor.fullName,
                    actionType = "DELETE_ATTENDANCE",
                    description = "حذف سجل حضور ${record.personNameSnapshot} ليوم ${record.attendanceDate}"
                )
            )
            _toastMessage.value = "تم حذف السجل وتوثيقه في سجل التدقيق"
        }
    }

    fun updateCampaignSettings(name: String, memberLabel: String, startTimeHhmm: String, graceMinutes: Int, faceRecognitionEnabled: Boolean) {
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            campaignDao.upsert(
                current.copy(
                    name = name.trim().ifBlank { current.name },
                    memberLabel = memberLabel.trim().ifBlank { current.memberLabel },
                    startTimeHhmm = startTimeHhmm.trim().ifBlank { "08:00" },
                    graceMinutes = graceMinutes.coerceIn(0, 180),
                    faceRecognitionEnabled = faceRecognitionEnabled,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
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
            _toastMessage.value = "تمت إضافة المشرف ${sup.fullName} — رمزه: $code"
        }
    }

    fun toggleSupervisorRole(user: UserEntity) {
        if (user.role == "OWNER") return
        viewModelScope.launch {
            val updated = user.copy(isActive = !user.isActive)
            userDao.upsert(updated)
        }
    }

    fun saveOwnerEmailAndSyncAll(email: String) {
        val clean = email.trim()
        if (!clean.contains("@")) {
            _toastMessage.value = "يرجى إدخال بريد Gmail صحيح"
            return
        }
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            campaignDao.upsert(current.copy(ownerEmail = clean, updatedAtMillis = System.currentTimeMillis()))
            _showGmailLinkScreen.value = false
            _isUnlocked.value = true
            SyncWorker.enqueueNow(getApplication())
            _toastMessage.value = "تم ربط $clean وبدء رفع كل البيانات للسحابة"
        }
    }

    fun handleOAuthCallback(uriString: String) {
        if (uriString.contains("access_token=")) {
            _showGmailLinkScreen.value = false
            _isUnlocked.value = true
            SyncWorker.enqueueNow(getApplication())
            _toastMessage.value = "تم تسجيل الدخول بحساب Google بنجاح وجارٍ رفع البيانات"
        }
    }

    fun loginSupervisorByIdentifier(raw: String) {
        val query = raw.trim()
        if (query.isBlank()) {
            _loginError.value = "أدخل الرمز الشخصي أو رقم الجوال أو الاسم"
            return
        }
        viewModelScope.launch {
            val match = userDao.getAllUsers().firstOrNull {
                it.role == "SUPERVISOR" && it.isActive && (
                    it.accessCode.equals(query, ignoreCase = true) ||
                        it.phone == query ||
                        it.fullName.equals(query, ignoreCase = true) ||
                        it.id == query
                    )
            }
            if (match != null) {
                _currentUser.value = match
                _loggedInMember.value = null
                _loginError.value = null
                _pendingLoginScanRole.value = null
                _isUnlocked.value = true
                _toastMessage.value = "مرحباً ${match.fullName} (مشرف)"
            } else {
                _loginError.value = "لم يتم العثور على مشرف نشط بهذه البيانات"
            }
        }
    }

    fun loginMemberByIdentifier(raw: String) {
        val query = raw.trim()
        if (query.isBlank()) {
            _loginError.value = "أدخل رمز QR أو الهوية أو الجوال أو Gmail"
            return
        }
        viewModelScope.launch {
            val match = personDao.getAllPeople().firstOrNull {
                !it.isPlaceholder && (
                    it.qrCode.equals(query, ignoreCase = true) ||
                        it.nationalId == query ||
                        it.phone == query ||
                        it.email.equals(query, ignoreCase = true)
                    )
            }
            if (match != null) {
                _loggedInMember.value = match
                _loginError.value = null
                _pendingLoginScanRole.value = null
                _isUnlocked.value = true
            } else {
                _loginError.value = "لم يتم العثور على بيانات مطابقة لهذا الرمز أو البيانات"
            }
        }
    }

    fun logoutToLoginScreen() {
        _loggedInMember.value = null
        _showGmailLinkScreen.value = false
        _pendingLoginScanRole.value = null
        _enrollingFacePerson.value = null
        _isUnlocked.value = false
    }

    fun triggerCloudSync() {
        SyncWorker.enqueueNow(getApplication())
        _toastMessage.value = "جارٍ المزامنة مع السحابة..."
    }

    fun setFaceRecognitionEnabledInstant(enabled: Boolean) {
        viewModelScope.launch {
            val current = campaignDao.getCampaign() ?: CampaignEntity()
            campaignDao.upsert(current.copy(faceRecognitionEnabled = enabled, updatedAtMillis = System.currentTimeMillis()))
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
            SyncWorker.enqueueNow(getApplication())
        }
    }


    fun updateSupervisorPermissions(user: UserEntity, canScan: Boolean, canAdd: Boolean, canExport: Boolean) {
        if (user.role == "OWNER") return
        viewModelScope.launch {
            val updated = user.copy(canScanQr = canScan, canAddPeople = canAdd, canExport = canExport)
            userDao.upsert(updated)
            _toastMessage.value = "تم تحديث صلاحيات ${user.fullName}"
            SyncWorker.enqueueNow(getApplication())
        }
    }

}
