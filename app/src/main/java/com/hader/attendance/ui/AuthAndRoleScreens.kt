package com.hader.attendance.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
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

/**
 * بوابة الدخول الموحدة:
 * 1) المالك: بدء محلي أو الدخول ببصمة الجوال أو ربط حساب Gmail لرفع البيانات للسحابة.
 * 2) المشرف: الدخول برمزه الشخصي / جواله / مسح بطاقته QR.
 * 3) العضو / الطالب: الدخول برمز QR أو رقم الهوية أو الجوال لعرض بطاقته ونقاطه وحضوره.
 */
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
    var selectedMode by remember { mutableStateOf("OWNER") } // OWNER, SUPERVISOR, MEMBER
    var identifier by remember { mutableStateOf("") }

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
            tint = Color.White,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("حاضر", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(campaign.name, style = MaterialTheme.typography.titleMedium, color = EmeraldLight)
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedMode == "OWNER",
                onClick = { selectedMode = "OWNER" },
                label = { Text("المالك") }
            )
            FilterChip(
                selected = selectedMode == "SUPERVISOR",
                onClick = { selectedMode = "SUPERVISOR" },
                label = { Text("المشرف") }
            )
            FilterChip(
                selected = selectedMode == "MEMBER",
                onClick = { selectedMode = "MEMBER" },
                label = { Text(campaign.memberLabel) }
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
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
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("الدخول ببصمة الجوال")
                        }
                        OutlinedButton(
                            onClick = onOpenGmailLink,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail والرفع للسحابة"
                                else "حسابك مربوط: ${campaign.ownerEmail}"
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
                            label = { Text("الرمز الشخصي أو الجوال أو الاسم") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onSupervisorLogin(identifier) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("دخول كمشرف")
                        }
                        OutlinedButton(
                            onClick = { onScanBadgeForLogin("SUPERVISOR") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تسجيل الدخول بمسح بطاقة المشرف")
                        }
                    }

                    else -> {
                        Text("بوابة ${campaign.memberLabel}", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("رمز QR أو رقم الهوية أو الجوال") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { onMemberLogin(identifier) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("عرض بياناتي وحضوري")
                        }
                        OutlinedButton(
                            onClick = { onScanBadgeForLogin("MEMBER") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تسجيل الدخول بمسح الباركود الخاص بي")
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

/**
 * شاشة ربط حساب Gmail (Google OAuth عبر Supabase) بعد العمل محلياً أو عند بدء حملة جديدة
 */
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ربط حساب Gmail والرفع للسحابة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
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

        if (oauthUrl != null) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(oauthUrl))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الدخول عبر Google / Gmail")
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("أو أدخل بريدك Gmail لحفظه ومزامنة الحملة") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = { onSaveEmailAndSync(email) },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ربط البريد ورفع كل البيانات الآن")
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("العودة")
        }
    }
}

/**
 * واجهة العضو / الطالب الخاصة بعد تسجيل الدخول برمزه أو رقم الهوية أو مسح الباركود
 */
@Composable
fun MemberPortalScreen(
    campaign: CampaignEntity,
    person: PersonEntity,
    records: List<AttendanceEntity>,
    onLogout: () -> Unit
) {
    val qrBitmap: Bitmap = remember(person.qrCode) { QrGenerator.createQrBitmap(person.qrCode, 400) }
    val streak = TimeAndGamification.computeStreakDays(records)
    val badge = TimeAndGamification.badgeForXp(person.xpPoints)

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
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(200.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("رمزك الشخصي: ${person.qrCode}", fontWeight = FontWeight.Bold)
                    Text("النقاط: ${person.xpPoints} XP | السلسلة: $streak يوم")
                    Text("الشارة: $badge", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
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
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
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
