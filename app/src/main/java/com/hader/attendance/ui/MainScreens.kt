package com.hader.attendance.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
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

        val activeCampaign = campaign ?: CampaignEntity()
        val snackbarHostState = remember { SnackbarHostState() }
        var selectedTab by remember { mutableIntStateOf(0) }
        var selectedMemberForQr by remember { mutableStateOf<PersonEntity?>(null) }

        LaunchedEffect(toastMessage) {
            toastMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearToast()
            }
        }

        // شاشة ربط Gmail بعد العمل محلياً أو لبدء حملة سحابية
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

        // شاشة مسح البطاقة لتسجيل الدخول (مشرف أو عضو)
        if (pendingBadgeRole != null) {
            Column(modifier = Modifier.fillMaxSize()) {
                TextButton(onClick = { viewModel.cancelBadgeLoginScan() }, modifier = Modifier.padding(8.dp)) {
                    Text("إلغاء والعودة لتسجيل الدخول")
                }
                QrAndFaceScannerScreen(
                    faceRecognitionEnabled = false,
                    scanFeedback = scanFeedback,
                    onQrDetected = { code ->
                        if (pendingBadgeRole == "SUPERVISOR") {
                            viewModel.loginSupervisorByIdentifier(code)
                        } else {
                            viewModel.loginMemberByIdentifier(code)
                        }
                    },
                    onFaceSignatureDetected = {},
                    onDismissFeedback = { viewModel.clearScanFeedback() }
                )
            }
            return@CompositionLocalProvider
        }

        // بوابة تسجيل الدخول الموحدة (مالك / مشرف / عضو أو طالب)
        if (!isUnlocked) {
            UnifiedLoginScreen(
                campaign = activeCampaign,
                loginError = loginError,
                onOwnerBiometricLogin = {
                    BiometricHelper.authenticate(
                        activity = activity,
                        onSuccess = { viewModel.unlockApp() },
                        onError = { viewModel.unlockApp() }
                    )
                },
                onOwnerLocalStart = { viewModel.unlockApp() },
                onOpenGmailLink = { viewModel.openGmailLinkScreen() },
                onSupervisorLogin = { viewModel.loginSupervisorByIdentifier(it) },
                onMemberLogin = { viewModel.loginMemberByIdentifier(it) },
                onScanBadgeForLogin = { viewModel.startBadgeLoginScan(it) }
            )
            return@CompositionLocalProvider
        }

        // واجهة العضو / الطالب المستقلة
        loggedInMember?.let { member ->
            MemberPortalScreen(
                campaign = activeCampaign,
                person = member,
                records = allAttendance.filter { it.personId == member.id },
                onLogout = { viewModel.logoutToLoginScreen() }
            )
            return@CompositionLocalProvider
        }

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
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("الرئيسية") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) }, label = { Text("الماسح") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.People, contentDescription = null) }, label = { Text(activeCampaign.memberLabel) })
                    NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Assessment, contentDescription = null) }, label = { Text("التقارير") })
                    NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Default.Settings, contentDescription = null) }, label = { Text("الإعدادات") })
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (selectedTab) {
                    0 -> DashboardTab(activeCampaign, people, todayAttendance, { selectedTab = 1 }, { viewModel.deleteAttendanceRecord(it) })
                    1 -> QrAndFaceScannerScreen(activeCampaign.faceRecognitionEnabled, scanFeedback, { viewModel.handleQrScanned(it) }, { viewModel.handleFaceSignatureScanned(it) }, { viewModel.clearScanFeedback() })
                    2 -> PeopleTab(activeCampaign, people, { f, fa, fam, nid, ph -> viewModel.registerPersonFromQrAndCheckIn(QrGenerator.generateUniqueCode(), null, f, fa, fam, nid, ph, false) }, { viewModel.generateBlankQrBatch(20) }, { selectedMemberForQr = it }, { viewModel.manualCheckIn(it) })
                    3 -> ReportsAndAuditTab(activeCampaign, people, allAttendance, auditLogs, currentUser.role == "OWNER")
                    4 -> SettingsTab(activeCampaign, users, { n, lbl, s, g, face -> viewModel.updateCampaignSettings(n, lbl, s, g, face) }, { name, canExport -> viewModel.addSupervisor(name, canExport) }, { viewModel.toggleSupervisorRole(it) }, { viewModel.openGmailLinkScreen() }, { viewModel.logoutToLoginScreen() })
                }
            }
        }

        pendingUnknownQr?.let { (qrCode, placeholder) ->
            QuickAddUnknownQrDialog(
                qrCode = qrCode,
                memberLabel = activeCampaign.memberLabel,
                onDismiss = { viewModel.clearPendingUnknownQr() },
                onSave = { f, fa, fam, nid, ph ->
                    viewModel.registerPersonFromQrAndCheckIn(qrCode, placeholder?.id, f, fa, fam, nid, ph, true)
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
                        Text("الرمز: ${person.qrCode}", fontWeight = FontWeight.Medium)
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
                dismissButton = {
                    TextButton(onClick = { selectedMemberForQr = null }) { Text("إغلاق") }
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
    onGoToScanner: () -> Unit,
    onDeleteRecord: (AttendanceEntity) -> Unit
) {
    val registeredCount = people.count { !it.isPlaceholder }
    val blankQrCount = people.count { it.isPlaceholder }
    val onTimeCount = todayAttendance.count { it.status == "ON_TIME" }
    val lateCount = todayAttendance.count { it.status == "LATE" }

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
                StatCard("إجمالي ${campaign.memberLabel}", "$registeredCount", Modifier.weight(1f), EmeraldDark)
                StatCard("بطاقات QR فارغة", "$blankQrCount", Modifier.weight(1f), Color(0xFF475569))
            }
        }
        item {
            Button(onClick = onGoToScanner, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("ابدأ مسح QR لتسجيل الحضور", fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text("سجل حضور اليوم (${TimeAndGamification.todayDateString()})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (todayAttendance.isEmpty()) {
            item { Card(modifier = Modifier.fillMaxWidth()) { Text("لا يوجد حضور مسجّل اليوم بعد.", modifier = Modifier.padding(16.dp)) } }
        } else {
            items(todayAttendance) { rec ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.personNameSnapshot, fontWeight = FontWeight.Bold)
                            Text("الوقت: ${TimeAndGamification.formatTime(rec.checkInTimeMillis)} | ${rec.method}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                if (rec.status == "ON_TIME") "في الموعد" else "متأخر ${rec.lateMinutes} دقيقة",
                                color = if (rec.status == "ON_TIME") Color(0xFF059669) else Color(0xFFB45309),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        TextButton(onClick = { onDeleteRecord(rec) }) { Text("حذف", color = Color(0xFFDC2626)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier, accent: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF475569))
        }
    }
}

@Composable
private fun PeopleTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    onAddPersonManual: (String, String, String, String?, String?) -> Unit,
    onGenerateBlankQr: () -> Unit,
    onShowQrCard: (PersonEntity) -> Unit,
    onManualCheckIn: (PersonEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f)) { Text("إضافة جديد") }
            OutlinedButton(onClick = onGenerateBlankQr, modifier = Modifier.weight(1f)) { Text("توليد 20 بطاقة QR") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(people) { person ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(person.fullName, fontWeight = FontWeight.Bold)
                            Text("QR: ${person.qrCode} | ${person.xpPoints} XP", style = MaterialTheme.typography.bodySmall)
                            if (person.isPlaceholder) {
                                Text("بطاقة جاهزة غير مربوطة", color = Color(0xFF7C3AED), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Row {
                            TextButton(onClick = { onShowQrCard(person) }) { Text("بطاقة QR") }
                            if (!person.isPlaceholder) {
                                TextButton(onClick = { onManualCheckIn(person) }) { Text("تحضير") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        QuickAddUnknownQrDialog("توليد تلقائي", campaign.memberLabel, { showAddDialog = false }) { f, fa, fam, nid, ph ->
            onAddPersonManual(f, fa, fam, nid, ph)
            showAddDialog = false
        }
    }
}

@Composable
private fun QuickAddUnknownQrDialog(
    qrCode: String,
    memberLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String?) -> Unit
) {
    var first by remember { mutableStateOf("") }
    var father by remember { mutableStateOf("") }
    var family by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل جديد ضمن $memberLabel", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الرمز المرتبط: $qrCode", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("الاسم الأول *") }, singleLine = true)
                OutlinedTextField(value = father, onValueChange = { father = it }, label = { Text("اسم الأب") }, singleLine = true)
                OutlinedTextField(value = family, onValueChange = { family = it }, label = { Text("العائلة") }, singleLine = true)
                OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("رقم الهوية (اختياري)") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الجوال (اختياري)") }, singleLine = true)
            }
        },
        confirmButton = { Button(onClick = { onSave(first, father, family, nationalId, phone) }) { Text("حفظ وتسجيل الحضور") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun ReportsAndAuditTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    allAttendance: List<AttendanceEntity>,
    auditLogs: List<AuditLogEntity>,
    isOwner: Boolean
) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("التصدير والنسخ الاحتياطي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val file = ExportManager.exportAttendanceCsv(context, campaign, allAttendance)
                    ExportManager.shareFile(context, file, "text/csv", "مشاركة تقرير CSV")
                }, modifier = Modifier.weight(1f)) { Text("تصدير CSV") }
                OutlinedButton(onClick = {
                    val file = ExportManager.exportJsonBackup(context, campaign, people, allAttendance)
                    ExportManager.shareFile(context, file, "application/json", "حفظ نسخة احتياطية JSON")
                }, modifier = Modifier.weight(1f)) { Text("نسخة JSON") }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("سجل التدقيق (Audit Log — للمالك)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (!isOwner) {
            item { Text("سجل التدقيق متاح للمالك فقط.") }
        } else if (auditLogs.isEmpty()) {
            item { Text("لا توجد عمليات مسجلة بعد.") }
        } else {
            items(auditLogs) { log ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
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
    users: List<UserEntity>,
    onSaveSettings: (String, String, String, Int, Boolean) -> Unit,
    onAddSupervisor: (String, Boolean) -> Unit,
    onToggleSupervisor: (UserEntity) -> Unit,
    onOpenGmailLink: () -> Unit,
    onLogout: () -> Unit
) {
    var name by remember(campaign.name) { mutableStateOf(campaign.name) }
    var memberLabel by remember(campaign.memberLabel) { mutableStateOf(campaign.memberLabel) }
    var startTime by remember(campaign.startTimeHhmm) { mutableStateOf(campaign.startTimeHhmm) }
    var grace by remember(campaign.graceMinutes) { mutableStateOf(campaign.graceMinutes.toString()) }
    var faceEnabled by remember(campaign.faceRecognitionEnabled) { mutableStateOf(campaign.faceRecognitionEnabled) }
    var newSupName by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Button(onClick = onOpenGmailLink, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                Icon(Icons.Default.CloudUpload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail والرفع للسحابة" else "الحساب السحابي: ${campaign.ownerEmail}")
            }
        }
        item { Text("إعدادات المالك والحملة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الحملة / المكان") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = memberLabel, onValueChange = { memberLabel = it }, label = { Text("مسمى الأشخاص (رواد، طلاب، مشاركون...)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("وقت بداية الدوام (HH:mm)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = grace, onValueChange = { grace = it }, label = { Text("فترة السماح بالدقائق") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تفعيل التعرّف على الوجه (خيار إضافي)")
                Switch(checked = faceEnabled, onCheckedChange = { faceEnabled = it })
            }
        }
        item { Button(onClick = { onSaveSettings(name, memberLabel, startTime, grace.toIntOrNull() ?: 10, faceEnabled) }, modifier = Modifier.fillMaxWidth()) { Text("حفظ الإعدادات") } }
        item {
            Spacer(Modifier.height(8.dp))
            Text("إدارة المشرفين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newSupName, onValueChange = { newSupName = it }, label = { Text("اسم المشرف الجديد") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { onAddSupervisor(newSupName, false); newSupName = "" }) { Text("إضافة") }
            }
        }
        items(users) { user ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(user.fullName, fontWeight = FontWeight.Bold)
                        Text("${user.role} • ${if (user.isActive) "نشط" else "معلّق"}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (user.role != "OWNER") {
                        TextButton(onClick = { onToggleSupervisor(user) }) { Text(if (user.isActive) "تعليق" else "تفعيل") }
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Text("تسجيل الخروج / تبديل الدور")
            }
        }
    }
}
