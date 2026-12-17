package com.hader.attendance.ui

import android.accounts.AccountManager
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hader.attendance.data.local.entity.AttendanceEntity
import com.hader.attendance.data.local.entity.CampaignEntity
import com.hader.attendance.data.local.entity.PersonEntity
import com.hader.attendance.data.remote.SupabaseSyncClient
import com.hader.attendance.ui.theme.EmeraldDark
import com.hader.attendance.ui.theme.EmeraldLight
import com.hader.attendance.ui.theme.EmeraldPrimary
import com.hader.attendance.util.QrGenerator
import com.hader.attendance.util.TimeAndGamification

@Composable
fun rememberGoogleAccountPicker(onEmailPicked: (String) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            if (!email.isNullOrBlank()) {
                onEmailPicked(email)
            }
        }
    }
    return {
        val intent = AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null
        )
        launcher.launch(intent)
    }
}

@Composable
fun UnifiedLoginScreen(
    campaign: CampaignEntity,
    loginError: String?,
    onOwnerBiometricLogin: () -> Unit,
    onOwnerLocalStart: () -> Unit,
    onOpenGmailLink: () -> Unit,
    onSupervisorLogin: (String) -> Unit,
    onMemberLogin: (String) -> Unit,
    onScanBadgeForLogin: (String) -> Unit
) {
    var selectedMode by remember { mutableStateOf("OWNER") }
    var identifier by remember { mutableStateOf("") }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = Color.White.copy(alpha = 0.14f),
        labelColor = Color.White,
        selectedContainerColor = EmeraldLight,
        selectedLabelColor = EmeraldDark
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDark)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Fingerprint,
            contentDescription = null,
            tint = EmeraldLight,
            modifier = Modifier.size(68.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("حاضر", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(campaign.name, style = MaterialTheme.typography.titleMedium, color = EmeraldLight)
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedMode == "OWNER",
                onClick = { selectedMode = "OWNER" },
                label = { Text("المالك", fontWeight = FontWeight.Bold) },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedMode == "OWNER",
                    borderColor = Color.White.copy(alpha = 0.35f),
                    selectedBorderColor = EmeraldLight
                )
            )
            FilterChip(
                selected = selectedMode == "SUPERVISOR",
                onClick = { selectedMode = "SUPERVISOR" },
                label = { Text("المشرف", fontWeight = FontWeight.Bold) },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedMode == "SUPERVISOR",
                    borderColor = Color.White.copy(alpha = 0.35f),
                    selectedBorderColor = EmeraldLight
                )
            )
            FilterChip(
                selected = selectedMode == "MEMBER",
                onClick = { selectedMode = "MEMBER" },
                label = { Text(campaign.memberLabel, fontWeight = FontWeight.Bold) },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedMode == "MEMBER",
                    borderColor = Color.White.copy(alpha = 0.35f),
                    selectedBorderColor = EmeraldLight
                )
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (selectedMode) {
                    "OWNER" -> {
                        Text("دخول المالك وإدارة الحملة", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Button(
                            onClick = onOwnerBiometricLogin,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("الدخول ببصمة الجوال", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenGmailLink,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail والرفع للسحابة"
                                else "مربوط: ${campaign.ownerEmail}"
                            )
                        }
                        TextButton(onClick = onOwnerLocalStart) {
                            Text("البدء محلياً بدون حساب (يمكنك ربط Gmail لاحقاً)")
                        }
                    }

                    "SUPERVISOR" -> {
                        Text("دخول المشرفين بالرمز أو الباركود", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("الرمز (SUP-...) أو الجوال أو الاسم") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onSupervisorLogin(identifier) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("دخول كمشرف", fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { onScanBadgeForLogin("SUPERVISOR") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("دخول بمسح بطاقة المشرف")
                        }
                    }

                    else -> {
                        Text("بوابة ${campaign.memberLabel}", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("رمز QR أو الهوية أو الجوال أو Gmail") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onMemberLogin(identifier) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("عرض بياناتي وحضوري", fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { onScanBadgeForLogin("MEMBER") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("دخول بمسح الباركود الخاص بي")
                        }
                    }
                }

                if (!loginError.isNullOrBlank()) {
                    Text(loginError, color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun OwnerGmailLinkScreen(
    campaign: CampaignEntity,
    peopleCount: Int,
    attendanceCount: Int,
    onSaveEmailAndSync: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var email by remember(campaign.ownerEmail) { mutableStateOf(campaign.ownerEmail ?: "") }
    val syncClient = remember { SupabaseSyncClient() }
    val oauthUrl = remember { syncClient.buildGoogleOAuthUrl() }
    val pickGmail = rememberGoogleAccountPicker { picked ->
        email = picked
        onSaveEmailAndSync(picked)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ربط حساب Gmail والرفع للسحابة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("البيانات الجاهزة للرفع الآن:", fontWeight = FontWeight.Bold)
                Text("• الحملة: ${campaign.name}")
                Text("• عدد ${campaign.memberLabel}: $peopleCount")
                Text("• عدد سجلات الحضور: $attendanceCount")
                Text(
                    if (syncClient.isConfigured) "حالة الخادم السحابي: متصل وجاهز ✅"
                    else "حالة الخادم السحابي: أضف مفاتيح Supabase في GitHub Secrets لتفعيل الرفع التلقائي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldPrimary
                )
            }
        }

        Button(
            onClick = pickGmail,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.AccountCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("اختر حساب Gmail من جوالك مباشرةً", fontWeight = FontWeight.Bold)
        }

        if (oauthUrl != null) {
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(oauthUrl))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الدخول الآمن عبر متصفح Google")
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("أو أدخل البريد يدوياً") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = { onSaveEmailAndSync(email) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("حفظ البريد ورفع كل البيانات الآن")
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Text("العودة")
        }
    }
}

@Composable
fun MemberPortalScreen(
    campaign: CampaignEntity,
    person: PersonEntity,
    records: List<AttendanceEntity>,
    onLinkMemberEmail: (String) -> Unit,
    onLogout: () -> Unit
) {
    val qrBitmap: Bitmap = remember(person.qrCode) { QrGenerator.createQrBitmap(person.qrCode, 400) }
    val streak = TimeAndGamification.computeStreakDays(records)
    val badge = TimeAndGamification.badgeForXp(person.xpPoints)
    val pickGmail = rememberGoogleAccountPicker { picked -> onLinkMemberEmail(picked) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(person.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${campaign.name} • ${campaign.memberLabel}", color = EmeraldPrimary)
                }
                OutlinedButton(onClick = onLogout) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("خروج")
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(200.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("رمزك الشخصي: ${person.qrCode}", fontWeight = FontWeight.Bold)
                    Text("النقاط: ${person.xpPoints} XP | السلسلة: $streak يوم")
                    Text("الشارة: $badge", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    if (!person.faceSignature.isNullOrBlank()) {
                        Text("بصمة الوجه: مفعّلة ✅", color = Color(0xFF059669), style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = pickGmail,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AlternateEmail, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (person.email.isNullOrBlank()) "ربط حساب Gmail من جوالي"
                            else "حسابك المربوط: ${person.email}"
                        )
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Icon(Icons.Default.Badge, contentDescription = null, tint = EmeraldDark)
                Spacer(Modifier.width(6.dp))
                Text("سجل حضوري (${records.size} يوم)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        if (records.isEmpty()) {
            item { Text("لا توجد سجلات حضور حتى الآن.") }
        } else {
            items(records) { rec ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(rec.attendanceDate, fontWeight = FontWeight.Bold)
                            Text("الدخول: ${TimeAndGamification.formatTime(rec.checkInTimeMillis)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            if (rec.status == "ON_TIME") "في الموعد" else "متأخر ${rec.lateMinutes} د",
                            color = if (rec.status == "ON_TIME") Color(0xFF059669) else Color(0xFFB45309),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
