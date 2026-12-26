package com.hader.attendance.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.AuditLogEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.local.entity.UserEntity
import com.hader.attendance.ui.theme.EmeraldDark
import com.hader.attendance.ui.theme.EmeraldLight
import com.hader.attendance.ui.theme.EmeraldPrimary
import com.hader.attendance.util.BiometricHelper
import android.app.TimePickerDialog
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import com.hader.attendance.util.ExcelManager
import com.hader.attendance.util.ImportedExcelData
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import com.hader.attendance.util.ExportManager
import com.hader.attendance.util.QrGenerator
import com.hader.attendance.util.TimeAndGamification

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HaderRootApp(
    viewModel: HaderViewModel,
    activity: FragmentActivity
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val isUnlocked by viewModel.isUnlocked.collectAsState()
        val showGmailLink by viewModel.showGmailLinkScreen.collectAsState()
        val loggedInMember by viewModel.loggedInMember.collectAsState()
        val pendingBadgeRole by viewModel.pendingLoginScanRole.collectAsState()
        val enrollingFacePerson by viewModel.enrollingFacePerson.collectAsState()
        val enrollingFaceUser by viewModel.enrollingFaceUser.collectAsState()
        val loginError by viewModel.loginError.collectAsState()
        val campaign by viewModel.campaign.collectAsState()
        val people by viewModel.people.collectAsState()
        val todayAttendance by viewModel.todayAttendance.collectAsState()
        val allAttendance by viewModel.attendanceAll.collectAsState()
        val auditLogs by viewModel.auditLogs.collectAsState()
        val users by viewModel.users.collectAsState()
        val currentUser by viewModel.currentUser.collectAsState()
        val scanFeedback by viewModel.scanFeedback.collectAsState()
        val pendingUnknownQr by viewModel.pendingUnknownQr.collectAsState()
        val toastMessage by viewModel.toastMessage.collectAsState()
        val syncStatusMessage by viewModel.syncStatusMessage.collectAsState()

        val activeCampaign = campaign ?: CampaignEntity()
        val snackbarHostState = remember { SnackbarHostState() }
        var selectedTab by remember { mutableIntStateOf(0) }
        var selectedMemberForQr by remember { mutableStateOf<PersonEntity?>(null) }
        var editingPerson by remember { mutableStateOf<PersonEntity?>(null) }
        var supervisorCardUser by remember { mutableStateOf<UserEntity?>(null) }
    var editingSupervisorPerms by remember { mutableStateOf<UserEntity?>(null) }

        LaunchedEffect(toastMessage) {
            toastMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearToast()
            }
        }

        if (showGmailLink) {
            OwnerGmailLinkScreen(
                campaign = activeCampaign,
                peopleCount = people.count { !it.isPlaceholder },
                attendanceCount = allAttendance.size,
                onSaveEmailAndSync = { viewModel.saveOwnerEmailAndSyncAll(it) },
                onBack = { viewModel.closeGmailLinkScreen() }
            )
            return@CompositionLocalProvider
        }

        if (pendingBadgeRole != null) {
            val isFaceLogin = pendingBadgeRole == "MEMBER_FACE"
            Column(modifier = Modifier.fillMaxSize()) {
                TextButton(onClick = { viewModel.cancelBadgeLoginScan() }, modifier = Modifier.padding(8.dp)) {
                    Text("إلغاء والعودة لتسجيل الدخول")
                }
                QrAndFaceScannerScreen(
                    faceRecognitionEnabled = isFaceLogin,
                    scanFeedback = scanFeedback,
                    onQrDetected = { code ->
                        if (pendingBadgeRole == "SUPERVISOR") viewModel.loginSupervisorByIdentifier(code)
                        else viewModel.loginMemberByIdentifier(code)
                    },
                    onFaceSignatureDetected = { sig ->
                        if (isFaceLogin) viewModel.loginMemberByFaceSignature(sig)
                    },
                    onDismissFeedback = { viewModel.clearScanFeedback() },
                    loginFaceOnly = isFaceLogin
                )
            }
            return@CompositionLocalProvider
        }

        enrollingFacePerson?.let { target ->
            QrAndFaceScannerScreen(
                faceRecognitionEnabled = true,
                scanFeedback = null,
                onQrDetected = {},
                onFaceSignatureDetected = { sig -> viewModel.saveEnrolledFaceSignature(sig) },
                onDismissFeedback = {},
                enrollOnlyMode = true,
                enrollTargetName = target.fullName,
                onCancelEnroll = { viewModel.cancelFaceEnrollment() }
            )
            return@CompositionLocalProvider
        }

        enrollingFaceUser?.let { target ->
            QrAndFaceScannerScreen(
                faceRecognitionEnabled = true,
                scanFeedback = null,
                onQrDetected = {},
                onFaceSignatureDetected = { sig -> viewModel.saveEnrolledUserFaceSignature(sig) },
                onDismissFeedback = {},
                enrollOnlyMode = true,
                enrollTargetName = target.fullName,
                onCancelEnroll = { viewModel.cancelUserFaceEnrollment() }
            )
            return@CompositionLocalProvider
        }

        if (!isUnlocked) {
            UnifiedLoginScreen(
                campaign = activeCampaign,
                loginError = loginError,
                onOwnerBiometricLogin = {
                    if (!viewModel.canUseOwnerBiometric(activeCampaign)) {
                        viewModel.showLoginError("يرجى تسجيل الدخول بحساب المالك المربوط (Gmail) أولاً قبل استخدام البصمة.")
                    } else {
                        BiometricHelper.authenticate(
                            activity = activity,
                            onSuccess = { viewModel.unlockOwnerByBiometric(activeCampaign) },
                            onError = { err -> viewModel.showLoginError("فشل التحقق بالبصمة: $err") }
                        )
                    }
                },
                onOwnerLocalStart = { viewModel.openGmailLinkScreen() },
                onOpenGmailLink = { viewModel.openGmailLinkScreen() },
                onSupervisorLogin = { viewModel.loginSupervisorByIdentifier(it) },
                onMemberLogin = { viewModel.loginMemberByIdentifier(it) },
                onScanBadgeForLogin = { viewModel.startBadgeLoginScan(it) }
            )
            return@CompositionLocalProvider
        }

        loggedInMember?.let { member ->
            MemberPortalScreen(
                campaign = activeCampaign,
                person = member,
                records = allAttendance.filter { it.personId == member.id },
                onLinkMemberEmail = { pickedEmail -> viewModel.linkMemberEmail(member, pickedEmail) },
                onEnrollFace = { viewModel.startFaceEnrollment(member) },
                onLogout = { viewModel.logoutToLoginScreen() }
            )
            return@CompositionLocalProvider
        }

        val navColors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldDark,
            selectedTextColor = EmeraldDark,
            indicatorColor = EmeraldLight,
            unselectedIconColor = Color(0xFF64748B),
            unselectedTextColor = Color(0xFF64748B)
        )

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("حاضر — ${activeCampaign.name}", fontWeight = FontWeight.Bold)
                            Text(
                                "${currentUser.fullName} (${if (currentUser.role == "OWNER") "مالك" else "مشرف"})",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldLight
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = EmeraldDark,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    actions = {
                        if (currentUser.role == "OWNER") {
                            IconButton(onClick = { viewModel.openGmailLinkScreen() }) {
                                Icon(Icons.Default.CloudUpload, contentDescription = "ربط Gmail")
                            }
                        }
                        IconButton(onClick = { viewModel.triggerCloudSync() }) {
                            Icon(Icons.Default.CloudSync, contentDescription = "مزامنة السحابة")
                        }
                    }
                )
            },
            bottomBar = {
                val isOwnerRole = currentUser.role == "OWNER"
                val allowScan = isOwnerRole || currentUser.canScanQr
                val allowReports = isOwnerRole || currentUser.canExport
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") }, colors = navColors)
                    if (allowScan) {
                        NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.QrCodeScanner, null) }, label = { Text("الماسح") }, colors = navColors)
                    }
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.People, null) }, label = { Text(activeCampaign.memberLabel) }, colors = navColors)
                    if (allowReports) {
                        NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Assessment, null) }, label = { Text("التقارير") }, colors = navColors)
                    }
                    NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text(if (isOwnerRole || currentUser.canEditSettings) "الإعدادات" else "حسابي") }, colors = navColors)
                }
            }
        ) { innerPadding ->
            val isOwnerRole = currentUser.role == "OWNER"
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (selectedTab) {
                    0 -> DashboardTab(
                        campaign = activeCampaign,
                        people = people,
                        todayAttendance = todayAttendance,
                        allAttendance = allAttendance,
                        canScan = isOwnerRole || currentUser.canScanQr,
                        canDelete = isOwnerRole || currentUser.canDeleteAttendance,
                        onOpenScanner = { selectedTab = 1 },
                        onDeleteAttendance = { viewModel.deleteAttendanceRecord(it) }
                    )
                    1 -> QrAndFaceScannerScreen(activeCampaign.faceRecognitionEnabled, scanFeedback, { viewModel.handleQrScanned(it) }, { viewModel.handleFaceSignatureScanned(it) }, { viewModel.clearScanFeedback() })
                    2 -> PeopleTab(
                        campaign = activeCampaign,
                        people = people,
                        todayAttendance = todayAttendance,
                        allAttendance = allAttendance,
                        canAddOrEdit = isOwnerRole || currentUser.canAddPeople,
                        onAddPersonManual = { f, fa, fam, nid, ph, em ->
                            viewModel.registerPersonFromQrAndCheckIn(QrGenerator.generateUniqueCode(), null, f, fa, fam, nid, ph, em, false)
                        },
                        onGenerateBlankQr = { viewModel.generateBlankQrBatch(20) },
                        onShowQrCard = { selectedMemberForQr = it },
                        onEditPerson = { editingPerson = it },
                        onEnrollFace = { viewModel.startFaceEnrollment(it) },
                        onManualCheckIn = { viewModel.manualCheckIn(it) },
                        onAddPastAttendance = { p, d, late -> viewModel.recordAttendanceForDate(p, d, late) },
                        onDeletePerson = { viewModel.deletePerson(it) },
                        onDeletePeopleBatch = { viewModel.deletePeopleBatch(it) }
                    )
                    3 -> ReportsAndAuditTab(
                        campaign = activeCampaign,
                        people = people,
                        allAttendance = allAttendance,
                        auditLogs = auditLogs,
                        isOwner = isOwnerRole,
                        onImportBackup = { imported -> viewModel.importBackupFromJson(imported) },
                        onImportExcel = { imported -> viewModel.importFromExcel(imported) }
                    )
                    4 -> SettingsTab(
                        campaign = activeCampaign,
                        currentUser = currentUser,
                        users = users,
                        onSaveSettings = { n, lbl, s, e, g, face -> viewModel.updateCampaignSettings(n, lbl, s, e, g, face) },
                        onToggleFaceInstant = { viewModel.setFaceRecognitionEnabledInstant(it) },
                        onAddSupervisor = { name, phone, canExport -> viewModel.addSupervisor(name, phone, canExport) },
                        onShowSupervisorCard = { supervisorCardUser = it },
                        onEditSupervisorPermissions = { editingSupervisorPerms = it },
                        onToggleSupervisor = { viewModel.toggleSupervisorRole(it) },
                        onOpenGmailLink = { viewModel.openGmailLinkScreen() },
                        onLinkCurrentUserEmail = { email -> viewModel.linkUserEmail(currentUser, email) },
                        onEnrollCurrentUserFace = { viewModel.startUserFaceEnrollment(currentUser) },
                        syncStatusMessage = syncStatusMessage,
                        onSyncNow = { viewModel.triggerCloudSync() },
                        onLogout = { viewModel.logoutToLoginScreen() }
                    )
                }
            }
        }

        pendingUnknownQr?.let { (qrCode, placeholder) ->
            QuickAddUnknownQrDialog(
                qrCode = qrCode,
                memberLabel = activeCampaign.memberLabel,
                onDismiss = { viewModel.clearPendingUnknownQr() },
                onSave = { f, fa, fam, nid, ph, em ->
                    viewModel.registerPersonFromQrAndCheckIn(qrCode, placeholder?.id, f, fa, fam, nid, ph, em, true)
                }
            )
        }

        editingPerson?.let { person ->
            EditPersonDialog(
                person = person,
                memberLabel = activeCampaign.memberLabel,
                onDismiss = { editingPerson = null },
                onSave = { f, fa, fam, nid, ph, em ->
                    viewModel.updatePersonDetails(person, f, fa, fam, nid, ph, em)
                    editingPerson = null
                },
                onEnrollFace = {
                    editingPerson = null
                    viewModel.startFaceEnrollment(person)
                },
                onDelete = {
                    viewModel.deletePerson(person)
                    editingPerson = null
                }
            )
        }

        selectedMemberForQr?.let { person ->
            val context = LocalContext.current
            val qrBitmap: Bitmap = remember(person.qrCode) { QrGenerator.createQrBitmap(person.qrCode, 400) }
            val streak = TimeAndGamification.computeStreakDays(allAttendance.filter { it.personId == person.id })
            val badge = TimeAndGamification.badgeForXp(person.xpPoints)

            AlertDialog(
                onDismissRequest = { selectedMemberForQr = null },
                title = { Text(person.fullName, fontWeight = FontWeight.Bold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(210.dp))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("رمز الدخول: ${person.qrCode}", fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hader QR", person.qrCode))
                                    Toast.makeText(context, "تم نسخ الرمز: ${person.qrCode}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الرمز", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!person.email.isNullOrBlank()) {
                            Text("Gmail: ${person.email}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                        }
                        Text("النقاط: ${person.xpPoints} XP | السلسلة: $streak يوم")
                        Text("الشارة: $badge", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val file = ExportManager.exportMemberCardPdf(context, activeCampaign, person)
                        ExportManager.shareFile(context, file, "application/pdf", "مشاركة بطاقة QR")
                    }) { Text("تصدير بطاقة PDF") }
                },
                dismissButton = { TextButton(onClick = { selectedMemberForQr = null }) { Text("إغلاق") } }
            )
        }

        supervisorCardUser?.let { sup ->
            val supCtx = LocalContext.current
            val code = sup.accessCode.ifBlank { sup.id }
            val qrBitmap: Bitmap = remember(code) { QrGenerator.createQrBitmap(code, 400) }
            AlertDialog(
                onDismissRequest = { supervisorCardUser = null },
                title = { Text("بطاقة دخول المشرف: ${sup.fullName}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "Supervisor QR", modifier = Modifier.size(200.dp))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("رمز الدخول: $code", fontWeight = FontWeight.Bold, color = EmeraldDark)
                            IconButton(
                                onClick = {
                                    val cm = supCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hader Supervisor Code", code))
                                    Toast.makeText(supCtx, "تم نسخ رمز المشرف: $code", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ رمز المشرف", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!sup.phone.isNullOrBlank()) Text("الجوال: ${sup.phone}", style = MaterialTheme.typography.bodySmall)
                        Text("يمكن للمشرف تسجيل الدخول بمسح هذه البطاقة أو كتابة الرمز.", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { Button(onClick = { supervisorCardUser = null }) { Text("حسناً") } }
            )
        }

        editingSupervisorPerms?.let { sup ->
            SupervisorPermissionsDialog(
                supervisor = sup,
                onDismiss = { editingSupervisorPerms = null },
                onSave = { canScan, canAdd, canExp, canDel, canEditSet ->
                    viewModel.updateSupervisorPermissions(sup, canScan, canAdd, canExp, canDel, canEditSet)
                    editingSupervisorPerms = null
                }
            )
        }
    }
}

@Composable
private fun DashboardTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    todayAttendance: List<AttendanceEntity>,
    allAttendance: List<AttendanceEntity>,
    canScan: Boolean,
    canDelete: Boolean,
    onOpenScanner: () -> Unit,
    onDeleteAttendance: (AttendanceEntity) -> Unit
) {
    val dashCtx = LocalContext.current
    val registered = people.filter { !it.isPlaceholder }
    val blankQrCount = people.count { it.isPlaceholder }
    val onTimeCount = todayAttendance.count { it.status == "ON_TIME" }
    val lateCount = todayAttendance.count { it.status == "LATE" }

    // تصنيف أفضل 5 ملتزمين ديناميكياً حسب مسمى الحملة
    val topFive = remember(registered) {
        registered.sortedByDescending { it.xpPoints }.take(5)
    }

    // تجميع الحضور حسب الأيام (مطوية وقابلة للفتح بسلاسة)
    val groupedByDay = remember(allAttendance) {
        allAttendance.groupBy { it.attendanceDate }.toSortedMap(compareByDescending { it })
    }
    val expandedDays = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("حضور اليوم", "${todayAttendance.size}", Modifier.weight(1f), EmeraldPrimary)
                StatCard("في الموعد", "$onTimeCount", Modifier.weight(1f), Color(0xFF059669))
                StatCard("متأخر", "$lateCount", Modifier.weight(1f), Color(0xFFD97706))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("إجمالي ${campaign.memberLabel}", "${registered.size}", Modifier.weight(1f), EmeraldDark)
                StatCard("بطاقات QR فارغة", "$blankQrCount", Modifier.weight(1f), Color(0xFF475569))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canScan) {
                    Button(onClick = onOpenScanner, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                        Icon(Icons.Default.QrCodeScanner, null)
                        Spacer(Modifier.width(8.dp))
                        Text("ابدأ المسح (QR + الوجه)", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val file = ExcelManager.exportRankingXlsx(dashCtx, campaign, people, allAttendance)
                        ExportManager.shareFile(dashCtx, file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "تصدير ترتيب الحضور Excel")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.TableChart, null, modifier = Modifier.size(18.dp), tint = EmeraldDark)
                    Spacer(Modifier.width(6.dp))
                    Text("تصدير Excel مرتّب (الأكثر حضوراً إلى الأقل)", color = EmeraldDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        // لوحة أفضل 5 ملتزمين
        if (topFive.isNotEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFD97706))
                            Spacer(Modifier.width(6.dp))
                            Text("أفضل 5 ملتزمين من ${campaign.memberLabel}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        }
                        topFive.forEachIndexed { idx, p ->
                            val medal = when (idx) {
                                0 -> "🥇"
                                1 -> "🥈"
                                2 -> "🥉"
                                else -> "#${idx + 1}"
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("$medal  ${p.fullName}", fontWeight = if (idx < 3) FontWeight.Bold else FontWeight.Normal)
                                Text("${p.xpPoints} XP", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("سجل الأيام (اضغط على اليوم لعرض الحضور)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (groupedByDay.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Text("لا توجد سجلات حضور بعد.", modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(groupedByDay.entries.toList()) { (dateStr, recs) ->
                val isExpanded = expandedDays[dateStr] ?: (dateStr == TimeAndGamification.todayDateString())
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDays[dateStr] = !isExpanded }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(TimeAndGamification.dateWithArabicDay(dateStr), fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("${recs.size} مسجل حضور", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                            }
                            Icon(if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = EmeraldDark)
                        }
                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalDivider(color = Color(0xFFE2E8F0))
                                recs.forEach { rec ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.personNameSnapshot, fontWeight = FontWeight.Bold)
                                            Text("${TimeAndGamification.formatTime(rec.checkInTimeMillis)} | ${rec.method}", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                if (rec.status == "ON_TIME") "في الموعد ✅" else "متأخر ${rec.lateMinutes} دقيقة",
                                                color = if (rec.status == "ON_TIME") Color(0xFF059669) else Color(0xFFB45309),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        if (canDelete) { TextButton(onClick = { onDeleteAttendance(rec) }) { Text("حذف", color = Color(0xFFDC2626)) } }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier, accent: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF475569))
        }
    }
}

private fun sessionDurationHours(startHhmm: String, endHhmm: String): Double {
    return try {
        val sp = startHhmm.split(":")
        val ep = endHhmm.split(":")
        val sMin = (sp.getOrNull(0)?.toIntOrNull() ?: 8) * 60 + (sp.getOrNull(1)?.toIntOrNull() ?: 0)
        val eMin = (ep.getOrNull(0)?.toIntOrNull() ?: 9) * 60 + (ep.getOrNull(1)?.toIntOrNull() ?: 0)
        val diff = if (eMin > sMin) eMin - sMin else 60
        diff / 60.0
    } catch (_: Exception) {
        1.0
    }
}

@Composable
private fun PeopleTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    todayAttendance: List<AttendanceEntity>,
    allAttendance: List<AttendanceEntity>,
    canAddOrEdit: Boolean,
    onAddPersonManual: (String, String, String, String?, String?, String?) -> Unit,
    onGenerateBlankQr: () -> Unit,
    onShowQrCard: (PersonEntity) -> Unit,
    onEditPerson: (PersonEntity) -> Unit,
    onEnrollFace: (PersonEntity) -> Unit,
    onManualCheckIn: (PersonEntity) -> Unit,
    onAddPastAttendance: (PersonEntity, String, Boolean) -> Unit,
    onDeletePerson: (PersonEntity) -> Unit,
    onDeletePeopleBatch: (List<PersonEntity>) -> Unit
) {
    val peopleCtx = LocalContext.current
    val presentTodayIds = remember(todayAttendance) { todayAttendance.map { it.personId }.toSet() }
    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("REGISTERED") }
    var detailPerson by remember { mutableStateOf<PersonEntity?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDeleteTargets by remember { mutableStateOf<List<PersonEntity>?>(null) }
    var pastAttendanceTarget by remember { mutableStateOf<PersonEntity?>(null) }

    val filtered = people.filter { p ->
        val matchesTab = when (filterMode) {
            "REGISTERED" -> !p.isPlaceholder
            "PLACEHOLDER" -> p.isPlaceholder
            else -> true
        }
        val q = TimeAndGamification.normalizeArabicSearch(searchQuery)
        val matchesSearch = q.isBlank() ||
            TimeAndGamification.normalizeArabicSearch(p.fullName).contains(q) ||
            p.qrCode.lowercase().contains(searchQuery.trim().lowercase()) ||
            (p.phone ?: "").contains(searchQuery.trim()) ||
            (p.nationalId ?: "").contains(searchQuery.trim())
        matchesTab && matchesSearch
    }

    val byPersonAtt = remember(allAttendance) { allAttendance.groupBy { it.personId } }
    val rankedIds = remember(people, byPersonAtt) {
        people.filter { !it.isPlaceholder }
            .sortedWith(
                compareByDescending<PersonEntity> { byPersonAtt[it.id]?.size ?: 0 }
                    .thenByDescending { byPersonAtt[it.id]?.count { r -> r.status == "ON_TIME" } ?: 0 }
                    .thenByDescending { it.xpPoints }
                    .thenBy { it.fullName }
            )
            .map { it.id }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (canAddOrEdit) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("إضافة جديد") }
                OutlinedButton(onClick = onGenerateBlankQr, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("توليد 20 بطاقة QR") }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val file = ExportManager.exportAllQrSheetPdf(peopleCtx, campaign, people)
                    ExportManager.shareFile(peopleCtx, file, "application/pdf", "طباعة جميع بطاقات QR")
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("بطاقات PDF")
            }
            OutlinedButton(
                onClick = {
                    val file = ExcelManager.exportRankingXlsx(peopleCtx, campaign, people, allAttendance)
                    ExportManager.shareFile(peopleCtx, file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "تصدير الترتيب Excel")
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.TableChart, null, modifier = Modifier.size(16.dp), tint = EmeraldDark)
                Spacer(Modifier.width(4.dp))
                Text("ترتيب Excel", color = EmeraldDark)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("بحث بالاسم أو QR أو الجوال أو الهوية") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = filterMode == "REGISTERED", onClick = { filterMode = "REGISTERED" }, label = { Text("المسجلون (${people.count { !it.isPlaceholder }})") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
                FilterChip(selected = filterMode == "PLACEHOLDER", onClick = { filterMode = "PLACEHOLDER" }, label = { Text("فارغة (${people.count { it.isPlaceholder }})") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
                FilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = { Text("الكل") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
            }
        }
        if (canAddOrEdit && filtered.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            if (!selectionMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = { selectionMode = true; selectedIds = emptySet() },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.SelectAll, null, modifier = Modifier.size(16.dp), tint = EmeraldDark)
                        Spacer(Modifier.width(4.dp))
                        Text("تحديد / حذف", color = EmeraldDark)
                    }
                }
            } else {
                Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    val allIds = filtered.map { it.id }.toSet()
                                    selectedIds = if (selectedIds.size == allIds.size && allIds.isNotEmpty()) emptySet() else allIds
                                }
                            ) {
                                Text(if (selectedIds.size == filtered.size && filtered.isNotEmpty()) "إلغاء الكل" else "تحديد الكل", fontWeight = FontWeight.Bold)
                            }
                            Text("(${selectedIds.size})", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB91C1C), fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    val targets = people.filter { selectedIds.contains(it.id) }
                                    if (targets.isNotEmpty()) {
                                        val file = ExportManager.exportAllQrSheetPdf(peopleCtx, campaign, targets)
                                        ExportManager.shareFile(peopleCtx, file, "application/pdf", "بطاقات الطلاب المحددين (${targets.size})")
                                    }
                                },
                                enabled = selectedIds.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF للمحددين", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    val targets = people.filter { selectedIds.contains(it.id) }
                                    if (targets.isNotEmpty()) pendingDeleteTargets = targets
                                },
                                enabled = selectedIds.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("حذف", maxLines = 1)
                            }
                            IconButton(onClick = { selectionMode = false; selectedIds = emptySet() }) {
                                Icon(Icons.Default.Close, contentDescription = "إغلاق التحديد")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { person ->
                val isSelected = selectedIds.contains(person.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (selectionMode) {
                                selectedIds = if (isSelected) selectedIds - person.id else selectedIds + person.id
                            } else {
                                detailPerson = person
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFFEF2F2) else Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            if (selectionMode) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selectedIds = if (checked) selectedIds + person.id else selectedIds - person.id
                                    }
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(person.fullName, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("QR: ${person.qrCode} | ${person.xpPoints} XP", style = MaterialTheme.typography.bodySmall)
                                    IconButton(
                                        onClick = {
                                            val cm = peopleCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Hader QR", person.qrCode))
                                            Toast.makeText(peopleCtx, "تم نسخ الرمز: ${person.qrCode}", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الرمز", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                if (!person.email.isNullOrBlank()) Text("Gmail: ${person.email}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                if (person.isPlaceholder) Text("بطاقة جاهزة غير مربوطة", color = Color(0xFF0284C7), style = MaterialTheme.typography.labelSmall)
                                else if (!person.faceSignature.isNullOrBlank()) Text("بصمة الوجه مسجّلة ✅", color = Color(0xFF059669), style = MaterialTheme.typography.labelSmall)
                            }
                            if (canAddOrEdit && !selectionMode) {
                                Row {
                                    IconButton(onClick = { onEditPerson(person) }) { Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = EmeraldDark) }
                                    IconButton(onClick = { pendingDeleteTargets = listOf(person) }) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFDC2626)) }
                                }
                            }
                        }
                        if (!selectionMode) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { detailPerson = person }) { Text("التفاصيل") }
                                TextButton(onClick = { onShowQrCard(person) }) { Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("QR") }
                                if (!person.isPlaceholder) {
                                    TextButton(onClick = { onEnrollFace(person) }) { Icon(Icons.Default.Face, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(if (person.faceSignature.isNullOrBlank()) "الوجه" else "تحديث") }
                                    val isPresentToday = presentTodayIds.contains(person.id)
                                    TextButton(onClick = { onManualCheckIn(person) }) {
                                        Text(if (isPresentToday) "حاضر" else "تحضير", color = if (isPresentToday) Color(0xFF059669) else EmeraldPrimary, fontWeight = if (isPresentToday) FontWeight.Bold else FontWeight.Normal)
                                        if (isPresentToday) {
                                            Spacer(Modifier.width(3.dp))
                                            Icon(Icons.Default.CheckCircle, contentDescription = "حاضر اليوم", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        QuickAddUnknownQrDialog("توليد تلقائي", campaign.memberLabel, { showAddDialog = false }) { f, fa, fam, nid, ph, em ->
            onAddPersonManual(f, fa, fam, nid, ph, em)
            showAddDialog = false
        }
    }

    // نافذة تفاصيل الطالب الكاملة عند الضغط على اسمه
    detailPerson?.let { p ->
        val pRecords = (byPersonAtt[p.id] ?: emptyList()).sortedByDescending { it.checkInTimeMillis }
        val onTimeCount = pRecords.count { it.status == "ON_TIME" }
        val lateCount = pRecords.count { it.status == "LATE" }
        val totalDays = pRecords.size
        val hoursPerDay = sessionDurationHours(campaign.startTimeHhmm, campaign.endTimeHhmm)
        val totalHours = totalDays * hoursPerDay
        val hoursText = if (totalHours % 1.0 == 0.0) "${totalHours.toInt()} ساعة" else String.format(java.util.Locale.US, "%.1f ساعة", totalHours)
        val rankIndex = rankedIds.indexOf(p.id)
        val rankText = if (rankIndex >= 0) "#${rankIndex + 1} من ${rankedIds.size}" else "غير مصنّف"

        AlertDialog(
            onDismissRequest = { detailPerson = null },
            title = { Text(p.fullName, fontWeight = FontWeight.Bold, color = EmeraldDark) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("الرمز: ${p.qrCode}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        IconButton(
                            onClick = {
                                val cm = peopleCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Hader QR", p.qrCode))
                                Toast.makeText(peopleCtx, "تم نسخ الرمز: ${p.qrCode}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (!p.nationalId.isNullOrBlank()) Text("رقم الهوية: ${p.nationalId}", style = MaterialTheme.typography.bodySmall)
                    if (!p.phone.isNullOrBlank()) Text("الجوال: ${p.phone}", style = MaterialTheme.typography.bodySmall)
                    if (!p.email.isNullOrBlank()) Text("Gmail: ${p.email}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                    Text("بصمة الوجه: ${if (p.faceSignature.isNullOrBlank()) "غير مسجّلة" else "مسجّلة ✅"}", style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Surface(color = EmeraldLight.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("الترتيب العام: $rankText", fontWeight = FontWeight.Bold, color = EmeraldDark)
                            Text("أيام الحضور: $totalDays يوم   |   الساعات: $hoursText", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text("في الموعد: $onTimeCount   |   متأخر: $lateCount   |   النقاط: ${p.xpPoints} XP", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Text("سجل الحضور (${pRecords.size}):", fontWeight = FontWeight.Bold, color = EmeraldDark)
                    if (pRecords.isEmpty()) {
                        Text("لا توجد سجلات حضور لهذا الطالب بعد.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                    } else {
                        pRecords.forEach { r ->
                            Surface(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("${TimeAndGamification.arabicDayName(r.attendanceDate)} — ${r.attendanceDate}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    val st = if (r.status == "ON_TIME") "في الموعد ✅ (+15 XP)" else "متأخر ${r.lateMinutes} دقيقة (+8 XP)"
                                    Text("الساعة ${TimeAndGamification.formatTime(r.checkInTimeMillis)} | $st", style = MaterialTheme.typography.labelSmall)
                                    Text("الطريقة: ${r.method} | بواسطة: ${r.recordedByName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                }
                            }
                        }
                    }

                    if (canAddOrEdit) {
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { detailPerson = null; pastAttendanceTarget = p },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("تسجيل حضور ليوم سابق", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { detailPerson = null; onEditPerson(p) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                                Text("تعديل", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(onClick = { detailPerson = null; onShowQrCard(p) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                                Text("بطاقة QR", style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = { detailPerson = null; pendingDeleteTargets = listOf(p) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("حذف", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { detailPerson = null }) { Text("إغلاق") } }
        )
    }

    // نافذة إضافة حضور ليوم سابق
    pastAttendanceTarget?.let { target ->
        val sdf = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US) }
        val todayStr = remember { sdf.format(java.util.Date()) }
        val yesterdayStr = remember { sdf.format(java.util.Date(System.currentTimeMillis() - 86400000L)) }
        val twoDaysStr = remember { sdf.format(java.util.Date(System.currentTimeMillis() - 2 * 86400000L)) }
        var pickedDate by remember(target.id) { mutableStateOf(yesterdayStr) }
        var isLatePick by remember(target.id) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { pastAttendanceTarget = null },
            title = { Text("تسجيل حضور ليوم سابق", fontWeight = FontWeight.Bold, color = EmeraldDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(target.fullName, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = pickedDate == todayStr, onClick = { pickedDate = todayStr }, label = { Text("اليوم") })
                        FilterChip(selected = pickedDate == yesterdayStr, onClick = { pickedDate = yesterdayStr }, label = { Text("أمس") })
                        FilterChip(selected = pickedDate == twoDaysStr, onClick = { pickedDate = twoDaysStr }, label = { Text("قبل يومين") })
                    }
                    OutlinedTextField(
                        value = pickedDate,
                        onValueChange = { pickedDate = it },
                        label = { Text("التاريخ (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isLatePick,
                            onClick = { isLatePick = false },
                            label = { Text("في الموعد (+15 XP)") }
                        )
                        FilterChip(
                            selected = isLatePick,
                            onClick = { isLatePick = true },
                            label = { Text("متأخر (+8 XP)") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddPastAttendance(target, pickedDate, isLatePick)
                        pastAttendanceTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("تسجيل الحضور") }
            },
            dismissButton = {
                TextButton(onClick = { pastAttendanceTarget = null }) { Text("إلغاء") }
            }
        )
    }

    // رسالة تأكيد إلزامية قبل أي عملية حذف (فردي أو محدد أو الكل)
    pendingDeleteTargets?.let { targets ->
        val count = targets.size
        val titleText = if (count == 1) "تأكيد حذف الطالب" else "تأكيد حذف $count طالب"
        val bodyText = if (count == 1) {
            "هل أنت متأكد من حذف «${targets.first().fullName}» (${targets.first().qrCode})؟ سيتم حذفه نهائياً من التطبيق والسحابة."
        } else {
            "هل أنت متأكد من حذف عدد $count من الطلاب؟ سيتم حذفهم نهائياً من التطبيق والسحابة ولا يمكن التراجع عن ذلك."
        }
        AlertDialog(
            onDismissRequest = { pendingDeleteTargets = null },
            title = { Text(titleText, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C)) },
            text = { Text(bodyText) },
            confirmButton = {
                Button(
                    onClick = {
                        if (count == 1) {
                            onDeletePerson(targets.first())
                        } else {
                            onDeletePeopleBatch(targets)
                        }
                        selectedIds = selectedIds - targets.map { it.id }.toSet()
                        if (selectedIds.isEmpty()) selectionMode = false
                        pendingDeleteTargets = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("نعم، تأكيد الحذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTargets = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun QuickAddUnknownQrDialog(
    qrCode: String,
    memberLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String?, String?) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var first by remember { mutableStateOf("") }
    var father by remember { mutableStateOf("") }
    var family by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val pickGmail = rememberGoogleAccountPicker { picked -> email = picked }

    val nextAction = KeyboardOptions(imeAction = ImeAction.Next)
    val moveNext = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل جديد ضمن $memberLabel", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الرمز المرتبط: $qrCode", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("الاسم الأول *") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = father, onValueChange = { father = it }, label = { Text("اسم الأب") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = family, onValueChange = { family = it }, label = { Text("العائلة") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("رقم الهوية (اختياري)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next), keyboardActions = moveNext)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الجوال (اختياري)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next), keyboardActions = moveNext)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Gmail (اختياري)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }))
                    IconButton(onClick = pickGmail) { Icon(Icons.Default.AlternateEmail, contentDescription = "اختر Gmail", tint = EmeraldPrimary) }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(first, father, family, nationalId, phone, email) }) { Text("حفظ وتسجيل الحضور") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun EditPersonDialog(
    person: PersonEntity,
    memberLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String?, String?) -> Unit,
    onEnrollFace: () -> Unit,
    onDelete: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var first by remember { mutableStateOf(person.firstName) }
    var father by remember { mutableStateOf(person.fatherName) }
    var family by remember { mutableStateOf(person.familyName) }
    var nationalId by remember { mutableStateOf(person.nationalId ?: "") }
    var phone by remember { mutableStateOf(person.phone ?: "") }
    var email by remember { mutableStateOf(person.email ?: "") }
    val pickGmail = rememberGoogleAccountPicker { picked -> email = picked }

    val nextAction = KeyboardOptions(imeAction = ImeAction.Next)
    val moveNext = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تعديل ملف ($memberLabel)", fontWeight = FontWeight.Bold)
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFDC2626)) }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("رمز QR: ${person.qrCode}", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("الاسم الأول *") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = father, onValueChange = { father = it }, label = { Text("اسم الأب") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = family, onValueChange = { family = it }, label = { Text("العائلة") }, singleLine = true, keyboardOptions = nextAction, keyboardActions = moveNext)
                OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("رقم الهوية") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next), keyboardActions = moveNext)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الجوال") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next), keyboardActions = moveNext)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("حساب Gmail") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }))
                    IconButton(onClick = pickGmail) { Icon(Icons.Default.AlternateEmail, contentDescription = "اختر Gmail", tint = EmeraldPrimary) }
                }
                OutlinedButton(onClick = onEnrollFace, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Face, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (person.faceSignature.isNullOrBlank()) "تسجيل بصمة الوجه الآن" else "تحديث بصمة الوجه ✅")
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(first, father, family, nationalId, phone, email) }) { Text("حفظ التعديلات") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun ReportsAndAuditTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    allAttendance: List<AttendanceEntity>,
    auditLogs: List<AuditLogEntity>,
    isOwner: Boolean,
    onImportBackup: (com.hader.attendance.util.ImportedBackupData) -> Unit,
    onImportExcel: (ImportedExcelData) -> Unit
) {
    val context = LocalContext.current
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ExportManager.parseJsonBackup(context, uri)?.let { onImportBackup(it) }
        }
    }
    val importExcelLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ExcelManager.importFromXlsx(context, uri, campaign.id)?.let { onImportExcel(it) }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ملفات Excel الكاملة (تصدير واستيراد)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Button(
                        onClick = {
                            val file = ExcelManager.exportFullWorkbookXlsx(context, campaign, people, allAttendance)
                            ExportManager.shareFile(context, file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "مشاركة ملف Excel الكامل")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF065F46)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.TableChart, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير Excel كامل ومنظم (جميع البيانات)")
                    }
                    OutlinedButton(
                        onClick = {
                            val file = ExcelManager.exportRankingXlsx(context, campaign, people, allAttendance)
                            ExportManager.shareFile(context, file, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "مشاركة ترتيب الحضور Excel")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(18.dp), tint = Color(0xFFD97706))
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير Excel مرتّب (الأكثر حضوراً إلى الأقل)")
                    }
                    Button(
                        onClick = {
                            importExcelLauncher.launch(arrayOf(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/octet-stream",
                                "*/*"
                            ))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استيراد / استقبال بيانات من Excel (.xlsx)")
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("التصدير والاستيراد والنسخ الاحتياطي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val file = ExportManager.exportAttendanceCsv(context, campaign, allAttendance)
                            ExportManager.shareFile(context, file, "text/csv", "مشاركة تقرير CSV")
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.FileUpload, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تصدير CSV")
                        }
                        OutlinedButton(onClick = {
                            val file = ExportManager.exportJsonBackup(context, campaign, people, allAttendance)
                            ExportManager.shareFile(context, file, "application/json", "حفظ نسخة احتياطية JSON")
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.FileUpload, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("نسخة JSON")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val file = ExportManager.exportAllQrSheetPdf(context, campaign, people)
                            ExportManager.shareFile(context, file, "application/pdf", "طباعة جميع بطاقات QR")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.QrCode2, null)
                        Spacer(Modifier.width(6.dp))
                        Text("استخراج جميع الباركودات PDF للطباعة (A4)")
                    }
                    OutlinedButton(
                        onClick = {
                            val file = ExportManager.exportAttendanceReportPdf(context, campaign, allAttendance)
                            ExportManager.shareFile(context, file, "application/pdf", "مشاركة تقرير الحضور PDF")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("تصدير تقرير الحضور الكامل (PDF)") }
                    Button(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, null)
                        Spacer(Modifier.width(6.dp))
                        Text("استقبال / استيراد نسخة احتياطية JSON")
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text("سجل التدقيق (Audit Log — للمالك)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (!isOwner) {
            item { Text("سجل التدقيق متاح للمالك فقط.") }
        } else if (auditLogs.isEmpty()) {
            item { Text("لا توجد عمليات مسجلة بعد.") }
        } else {
            items(auditLogs) { log ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(log.description, fontWeight = FontWeight.Medium)
                        Text("${log.actorName} • ${TimeAndGamification.formatDateTime(log.createdAtMillis)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    campaign: CampaignEntity,
    currentUser: UserEntity,
    users: List<UserEntity>,
    onSaveSettings: (String, String, String, String, Int, Boolean) -> Unit,
    onToggleFaceInstant: (Boolean) -> Unit,
    onAddSupervisor: (String, String?, Boolean) -> Unit,
    onShowSupervisorCard: (UserEntity) -> Unit,
    onEditSupervisorPermissions: (UserEntity) -> Unit,
    onToggleSupervisor: (UserEntity) -> Unit,
    onOpenGmailLink: () -> Unit,
    onLinkCurrentUserEmail: (String) -> Unit,
    onEnrollCurrentUserFace: () -> Unit,
    syncStatusMessage: String?,
    onSyncNow: () -> Unit,
    onLogout: () -> Unit
) {
    val pickCurrentUserGmail = rememberGoogleAccountPicker { picked -> onLinkCurrentUserEmail(picked) }
    val context = LocalContext.current
    val isOwner = currentUser.role == "OWNER"
    val canEditCampaign = isOwner || currentUser.canEditSettings

    // واجهة المشرف الخاصة عندما لا يملك صلاحية تعديل الإعدادات
    if (!canEditCampaign) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SupervisorAccount, null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("حساب مشرف • ${campaign.name}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                            }
                        }
                        if (currentUser.accessCode.isNotBlank()) {
                            Text("رمز الدخول: ${currentUser.accessCode}", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                        if (!currentUser.email.isNullOrBlank()) {
                            Text("حساب Gmail: ${currentUser.email}", color = EmeraldPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                        if (!currentUser.faceSignature.isNullOrBlank()) {
                            Text("بصمة الوجه مسجّلة ✅", color = Color(0xFF059669), style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = pickCurrentUserGmail,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AlternateEmail, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (currentUser.email.isNullOrBlank()) "ربط حساب Gmail من جوالي" else "تغيير حساب Gmail المربوط")
                        }
                        OutlinedButton(
                            onClick = onEnrollCurrentUserFace,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Face, null, modifier = Modifier.size(18.dp), tint = EmeraldDark)
                            Spacer(Modifier.width(6.dp))
                            Text(if (currentUser.faceSignature.isNullOrBlank()) "تسجيل بصمة الوجه الخاصة بي" else "تغيير / تحديث بصمة الوجه الخاصة بي", color = EmeraldDark)
                        }
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                        Text("صلاحياتك الحالية (محددة من المالك):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        val perms = listOf(
                            "مسح الحضور (QR + وجه)" to currentUser.canScanQr,
                            "إضافة وتعديل ${campaign.memberLabel}" to currentUser.canAddPeople,
                            "عرض التقارير والتصدير" to currentUser.canExport,
                            "حذف سجل حضور" to currentUser.canDeleteAttendance,
                            "تعديل إعدادات الحملة" to currentUser.canEditSettings
                        )
                        perms.forEach { (label, enabled) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    if (enabled) "مسموح ✓" else "غير متاح",
                                    color = if (enabled) Color(0xFF059669) else Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("أوقات الدوام المعتمدة", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("البداية: ${campaign.startTimeHhmm}   |   النهاية: ${campaign.endTimeHhmm}", style = MaterialTheme.typography.bodyMedium)
                        Text("فترة السماح قبل احتساب التأخير: ${campaign.graceMinutes} دقيقة", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مزامنة البيانات مع السحابة الآن")
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("تسجيل الخروج / تبديل الدور", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    var name by remember(campaign.name) { mutableStateOf(campaign.name) }
    var memberLabel by remember(campaign.memberLabel) { mutableStateOf(campaign.memberLabel) }
    var startTime by remember(campaign.startTimeHhmm) { mutableStateOf(campaign.startTimeHhmm) }
    var endTime by remember(campaign.endTimeHhmm) { mutableStateOf(campaign.endTimeHhmm) }
    var grace by remember(campaign.graceMinutes) { mutableStateOf(campaign.graceMinutes.toString()) }
    var newSupName by remember { mutableStateOf("") }
    var newSupPhone by remember { mutableStateOf("") }

    fun openClockPicker(currentHhmm: String, onPicked: (String) -> Unit) {
        val parts = currentHhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        TimePickerDialog(context, { _, hour, minute ->
            onPicked(String.format(java.util.Locale.US, "%02d:%02d", hour, minute))
        }, h, m, true).show()
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // بطاقة الحساب السحابي (للمالك فقط)
        if (isOwner) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudUpload, null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("الحساب السحابي والمزامنة", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        }
                        Text(
                            if (campaign.ownerEmail.isNullOrBlank()) "غير مربوط بحساب Gmail بعد"
                            else "مربوط: ${campaign.ownerEmail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                        syncStatusMessage?.takeIf { it.isNotBlank() }?.let { statusText ->
                            val isErr = statusText.contains("فشل") || statusText.contains("HTTP")
                            Surface(
                                color = if (isErr) Color(0xFFFEF2F2) else Color(0xFFECFDF5),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    statusText,
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isErr) Color(0xFFB91C1C) else EmeraldDark
                                )
                            }
                        }
                        Button(onClick = onSyncNow, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("رفع ومزامنة كل البيانات الآن")
                        }
                        OutlinedButton(onClick = onOpenGmailLink, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Text(if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail الآن" else "تغيير حساب Gmail المربوط")
                        }
                    }
                }
            }
        }

        // بطاقة إعدادات الحملة والدوام مع منتقي الساعة
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("إعدادات الحملة والدوام", fontWeight = FontWeight.Bold, color = EmeraldDark)
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الحملة (مثال: رجال الفجر)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = memberLabel, onValueChange = { memberLabel = it }, label = { Text("مسمى الأشخاص (رواد، طلاب، مشاركون...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Text("أوقات الدوام (اضغط لاختيار الساعة)", style = MaterialTheme.typography.labelMedium, color = EmeraldDark, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { openClockPicker(startTime) { startTime = it } },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Schedule, null, modifier = Modifier.size(18.dp), tint = EmeraldPrimary)
                            Spacer(Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("البداية", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                Text(startTime, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            }
                        }
                        OutlinedButton(
                            onClick = { openClockPicker(endTime) { endTime = it } },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Schedule, null, modifier = Modifier.size(18.dp), tint = Color(0xFFD97706))
                            Spacer(Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("النهاية", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                Text(endTime, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = grace,
                        onValueChange = { grace = it.filter { ch -> ch.isDigit() } },
                        label = { Text("فترة السماح / دقائق التأخير") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 30, 60).forEach { mins ->
                            FilterChip(
                                selected = grace.toIntOrNull() == mins,
                                onClick = { grace = mins.toString() },
                                label = { Text("${mins}د") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تفعيل التعرّف على الوجه مع QR", fontWeight = FontWeight.Medium)
                            Text("يحفظ فوراً ويعمل جنباً إلى جنب مع QR", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                        }
                        Switch(
                            checked = campaign.faceRecognitionEnabled,
                            onCheckedChange = { onToggleFaceInstant(it) }
                        )
                    }
                    Button(
                        onClick = { onSaveSettings(name, memberLabel, startTime, endTime, grace.toIntOrNull() ?: 10, campaign.faceRecognitionEnabled) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("حفظ إعدادات الحملة") }
                }
            }
        }

        // بطاقة إدارة المشرفين (للمالك فقط)
        if (isOwner) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SupervisorAccount, null, tint = EmeraldPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("إدارة المشرفين وصلاحياتهم", fontWeight = FontWeight.Bold, color = EmeraldDark)
                            }
                            val activeSups = users.filter { it.role == "SUPERVISOR" && it.isActive }
                            if (activeSups.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        val file = ExportManager.exportSupervisorCardsPdf(context, campaign, activeSups)
                                        ExportManager.shareFile(context, file, "application/pdf", "بطاقات المشرفين (${activeSups.size})")
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp), tint = EmeraldDark)
                                    Spacer(Modifier.width(4.dp))
                                    Text("بطاقات المشرفين PDF", color = EmeraldDark, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                        OutlinedTextField(value = newSupName, onValueChange = { newSupName = it }, label = { Text("اسم المشرف الجديد") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newSupPhone, onValueChange = { newSupPhone = it }, label = { Text("رقم الجوال (اختياري)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                            Button(onClick = {
                                onAddSupervisor(newSupName, newSupPhone, false)
                                newSupName = ""
                                newSupPhone = ""
                            }) { Text("إضافة") }
                        }
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                        users.forEach { user ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.fullName, fontWeight = FontWeight.Bold)
                                        Text("${if (user.role == "OWNER") "مالك" else "مشرف"} • ${if (user.isActive) "نشط" else "معلّق"}", style = MaterialTheme.typography.bodySmall)
                                        if (user.role == "SUPERVISOR") {
                                            val supCode = user.accessCode.ifBlank { user.id }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("رمز الدخول: $supCode", color = EmeraldPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                IconButton(
                                                    onClick = {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText("Hader Supervisor Code", supCode))
                                                        Toast.makeText(context, "تم نسخ رمز المشرف: $supCode", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ رمز المشرف", tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (user.role != "OWNER") {
                                        IconButton(onClick = { onEditSupervisorPermissions(user) }) {
                                            Icon(Icons.Default.Security, contentDescription = "صلاحيات المشرف", tint = EmeraldDark)
                                        }
                                    }
                                }
                                if (user.role != "OWNER") {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { onEditSupervisorPermissions(user) }) { Text("الصلاحيات") }
                                        TextButton(onClick = { onShowSupervisorCard(user) }) { Text("بطاقة QR") }
                                        TextButton(onClick = { onToggleSupervisor(user) }) { Text(if (user.isActive) "تعليق" else "تفعيل") }
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                Text("تسجيل الخروج / تبديل الدور", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SupervisorPermissionsDialog(
    supervisor: UserEntity,
    onDismiss: () -> Unit,
    onSave: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    var canScan by remember { mutableStateOf(supervisor.canScanQr) }
    var canAdd by remember { mutableStateOf(supervisor.canAddPeople) }
    var canExport by remember { mutableStateOf(supervisor.canExport) }
    var canDelete by remember { mutableStateOf(supervisor.canDeleteAttendance) }
    var canEditSettings by remember { mutableStateOf(supervisor.canEditSettings) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("صلاحيات المشرف: ${supervisor.fullName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PermissionRow("مسح الحضور (QR + وجه)", canScan) { canScan = it }
                PermissionRow("إضافة وتعديل الطلاب", canAdd) { canAdd = it }
                PermissionRow("عرض التقارير والتصدير (Excel/PDF)", canExport) { canExport = it }
                PermissionRow("حذف سجل حضور (مع خصم النقاط)", canDelete) { canDelete = it }
                PermissionRow("تعديل إعدادات الحملة", canEditSettings) { canEditSettings = it }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(canScan, canAdd, canExport, canDelete, canEditSettings) }) { Text("حفظ الصلاحيات") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun PermissionRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
