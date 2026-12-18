package com.hader.attendance.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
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
        var editingPerson by remember { mutableStateOf<PersonEntity?>(null) }
        var supervisorCardUser by remember { mutableStateOf<UserEntity?>(null) }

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

        loggedInMember?.let { member ->
            MemberPortalScreen(
                campaign = activeCampaign,
                person = member,
                records = allAttendance.filter { it.personId == member.id },
                onLinkMemberEmail = { pickedEmail -> viewModel.linkMemberEmail(member, pickedEmail) },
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
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") }, colors = navColors)
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.QrCodeScanner, null) }, label = { Text("الماسح") }, colors = navColors)
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.People, null) }, label = { Text(activeCampaign.memberLabel) }, colors = navColors)
                    NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Assessment, null) }, label = { Text("التقارير") }, colors = navColors)
                    NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإعدادات") }, colors = navColors)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (selectedTab) {
                    0 -> DashboardTab(activeCampaign, people, todayAttendance, allAttendance, { selectedTab = 1 }, { viewModel.deleteAttendanceRecord(it) })
                    1 -> QrAndFaceScannerScreen(activeCampaign.faceRecognitionEnabled, scanFeedback, { viewModel.handleQrScanned(it) }, { viewModel.handleFaceSignatureScanned(it) }, { viewModel.clearScanFeedback() })
                    2 -> PeopleTab(
                        campaign = activeCampaign,
                        people = people,
                        onAddPersonManual = { f, fa, fam, nid, ph, em ->
                            viewModel.registerPersonFromQrAndCheckIn(QrGenerator.generateUniqueCode(), null, f, fa, fam, nid, ph, em, false)
                        },
                        onGenerateBlankQr = { viewModel.generateBlankQrBatch(20) },
                        onShowQrCard = { selectedMemberForQr = it },
                        onEditPerson = { editingPerson = it },
                        onEnrollFace = { viewModel.startFaceEnrollment(it) },
                        onManualCheckIn = { viewModel.manualCheckIn(it) }
                    )
                    3 -> ReportsAndAuditTab(activeCampaign, people, allAttendance, auditLogs, currentUser.role == "OWNER") { imported ->
                        viewModel.importBackupFromJson(imported)
                    }
                    4 -> SettingsTab(
                        campaign = activeCampaign,
                        users = users,
                        onSaveSettings = { n, lbl, s, g, face -> viewModel.updateCampaignSettings(n, lbl, s, g, face) },
                        onToggleFaceInstant = { viewModel.setFaceRecognitionEnabledInstant(it) },
                        onAddSupervisor = { name, phone, canExport -> viewModel.addSupervisor(name, phone, canExport) },
                        onShowSupervisorCard = { supervisorCardUser = it },
                        onToggleSupervisor = { viewModel.toggleSupervisorRole(it) },
                        onOpenGmailLink = { viewModel.openGmailLinkScreen() },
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
                        Text("رمز الدخول: ${person.qrCode}", fontWeight = FontWeight.Bold)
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
            val code = sup.accessCode.ifBlank { sup.id }
            val qrBitmap: Bitmap = remember(code) { QrGenerator.createQrBitmap(code, 400) }
            AlertDialog(
                onDismissRequest = { supervisorCardUser = null },
                title = { Text("بطاقة دخول المشرف: ${sup.fullName}", fontWeight = FontWeight.Bold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "Supervisor QR", modifier = Modifier.size(200.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("رمز الدخول: $code", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        if (!sup.phone.isNullOrBlank()) Text("الجوال: ${sup.phone}", style = MaterialTheme.typography.bodySmall)
                        Text("يمكن للمشرف تسجيل الدخول بمسح هذه البطاقة أو كتابة الرمز.", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { Button(onClick = { supervisorCardUser = null }) { Text("حسناً") } }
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
    onGoToScanner: () -> Unit,
    onDeleteRecord: (AttendanceEntity) -> Unit
) {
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
            Button(onClick = onGoToScanner, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                Icon(Icons.Default.QrCodeScanner, null)
                Spacer(Modifier.width(8.dp))
                Text("ابدأ المسح (QR + الوجه)", fontWeight = FontWeight.Bold)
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
                                        TextButton(onClick = { onDeleteRecord(rec) }) { Text("حذف", color = Color(0xFFDC2626)) }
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

@Composable
private fun PeopleTab(
    campaign: CampaignEntity,
    people: List<PersonEntity>,
    onAddPersonManual: (String, String, String, String?, String?, String?) -> Unit,
    onGenerateBlankQr: () -> Unit,
    onShowQrCard: (PersonEntity) -> Unit,
    onEditPerson: (PersonEntity) -> Unit,
    onEnrollFace: (PersonEntity) -> Unit,
    onManualCheckIn: (PersonEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("REGISTERED") }

    val filtered = people.filter { p ->
        val matchesTab = when (filterMode) {
            "REGISTERED" -> !p.isPlaceholder
            "PLACEHOLDER" -> p.isPlaceholder
            else -> true
        }
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isBlank() ||
            p.fullName.lowercase().contains(q) ||
            p.qrCode.lowercase().contains(q) ||
            (p.phone ?: "").contains(q) ||
            (p.nationalId ?: "").contains(q)
        matchesTab && matchesSearch
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("إضافة جديد") }
            OutlinedButton(onClick = onGenerateBlankQr, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("توليد 20 بطاقة QR") }
        }
        val peopleCtx = LocalContext.current
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = {
                val file = ExportManager.exportAllQrSheetPdf(peopleCtx, campaign, people)
                ExportManager.shareFile(peopleCtx, file, "application/pdf", "طباعة جميع بطاقات QR")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("طباعة جميع الباركودات في ملف PDF (مرتب A4)")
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filterMode == "REGISTERED", onClick = { filterMode = "REGISTERED" }, label = { Text("المسجلون (${people.count { !it.isPlaceholder }})") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
            FilterChip(selected = filterMode == "PLACEHOLDER", onClick = { filterMode = "PLACEHOLDER" }, label = { Text("بطاقات فارغة (${people.count { it.isPlaceholder }})") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
            FilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = { Text("الكل") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark))
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { person ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(person.fullName, fontWeight = FontWeight.Bold)
                                Text("QR: ${person.qrCode} | ${person.xpPoints} XP", style = MaterialTheme.typography.bodySmall)
                                if (!person.email.isNullOrBlank()) Text("Gmail: ${person.email}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                if (person.isPlaceholder) Text("بطاقة جاهزة غير مربوطة", color = Color(0xFF0284C7), style = MaterialTheme.typography.labelSmall)
                                else if (!person.faceSignature.isNullOrBlank()) Text("بصمة الوجه مسجّلة ✅", color = Color(0xFF059669), style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { onEditPerson(person) }) { Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = EmeraldDark) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onShowQrCard(person) }) { Icon(Icons.Default.QrCode2, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("بطاقة QR") }
                            if (!person.isPlaceholder) {
                                TextButton(onClick = { onEnrollFace(person) }) { Icon(Icons.Default.Face, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(if (person.faceSignature.isNullOrBlank()) "تسجيل الوجه" else "تحديث الوجه") }
                                TextButton(onClick = { onManualCheckIn(person) }) { Text("تحضير") }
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
    onImportBackup: (com.hader.attendance.util.ImportedBackupData) -> Unit
) {
    val context = LocalContext.current
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ExportManager.parseJsonBackup(context, uri)?.let { onImportBackup(it) }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    users: List<UserEntity>,
    onSaveSettings: (String, String, String, Int, Boolean) -> Unit,
    onToggleFaceInstant: (Boolean) -> Unit,
    onAddSupervisor: (String, String?, Boolean) -> Unit,
    onShowSupervisorCard: (UserEntity) -> Unit,
    onToggleSupervisor: (UserEntity) -> Unit,
    onOpenGmailLink: () -> Unit,
    onLogout: () -> Unit
) {
    var name by remember(campaign.name) { mutableStateOf(campaign.name) }
    var memberLabel by remember(campaign.memberLabel) { mutableStateOf(campaign.memberLabel) }
    var startTime by remember(campaign.startTimeHhmm) { mutableStateOf(campaign.startTimeHhmm) }
    var grace by remember(campaign.graceMinutes) { mutableStateOf(campaign.graceMinutes.toString()) }
    var newSupName by remember { mutableStateOf("") }
    var newSupPhone by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // بطاقة الحساب السحابي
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
                    Button(onClick = onOpenGmailLink, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text(if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail الآن" else "إدارة الحساب والرفع للسحابة")
                    }
                }
            }
        }

        // بطاقة إعدادات الحملة والدوام
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("إعدادات الحملة والدوام", fontWeight = FontWeight.Bold, color = EmeraldDark)
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الحملة / المكان") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = memberLabel, onValueChange = { memberLabel = it }, label = { Text("مسمى الأشخاص (رواد، طلاب، مشاركون...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("وقت البداية (HH:mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = grace, onValueChange = { grace = it }, label = { Text("السماح (دقائق)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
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
                        onClick = { onSaveSettings(name, memberLabel, startTime, grace.toIntOrNull() ?: 10, campaign.faceRecognitionEnabled) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("حفظ إعدادات الحملة") }
                }
            }
        }

        // بطاقة إدارة المشرفين
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SupervisorAccount, null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("إدارة المشرفين", fontWeight = FontWeight.Bold, color = EmeraldDark)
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
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.fullName, fontWeight = FontWeight.Bold)
                                Text("${if (user.role == "OWNER") "مالك" else "مشرف"} • ${if (user.isActive) "نشط" else "معلّق"}", style = MaterialTheme.typography.bodySmall)
                                if (user.role == "SUPERVISOR") {
                                    Text("رمز الدخول: ${user.accessCode.ifBlank { user.id }}", color = EmeraldPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (user.role != "OWNER") {
                                Row {
                                    TextButton(onClick = { onShowSupervisorCard(user) }) { Text("بطاقة QR") }
                                    TextButton(onClick = { onToggleSupervisor(user) }) { Text(if (user.isActive) "تعليق" else "تفعيل") }
                                }
                            }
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
