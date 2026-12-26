package com.hader.attendance.ui

import android.accounts.AccountManager
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            null, null, arrayOf("com.google"), null, null, null, null
        )
        launcher.launch(intent)
    }
}

@Composable
private fun IslamicMosqueHeaderArtwork(modifier: Modifier = Modifier) {
    val gold = Color(0xFFE7C873)
    val domeColor = Color(0xFF0A3A2E)
    val domeEdge = Color(0xFF34D399).copy(alpha = 0.45f)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing moon halo & crescent at top
        val moonCenter = Offset(w * 0.22f, h * 0.24f)
        drawCircle(
            color = gold.copy(alpha = 0.14f),
            radius = h * 0.24f,
            center = moonCenter
        )
        drawCircle(
            color = gold,
            radius = h * 0.125f,
            center = moonCenter
        )
        drawCircle(
            color = Color(0xFF053326),
            radius = h * 0.105f,
            center = Offset(moonCenter.x + h * 0.055f, moonCenter.y - h * 0.025f)
        )

        // Subtle geometric stars
        val stars = listOf(
            Offset(w * 0.38f, h * 0.18f) to 3.5f,
            Offset(w * 0.56f, h * 0.14f) to 4.2f,
            Offset(w * 0.72f, h * 0.22f) to 3.2f,
            Offset(w * 0.84f, h * 0.16f) to 3.8f,
            Offset(w * 0.12f, h * 0.44f) to 2.8f,
            Offset(w * 0.65f, h * 0.34f) to 2.8f
        )
        stars.forEach { (pt, r) ->
            drawCircle(color = gold.copy(alpha = 0.75f), radius = r, center = pt)
        }

        // Left minaret
        val lmX = w * 0.18f
        drawRect(
            color = domeColor,
            topLeft = Offset(lmX, h * 0.42f),
            size = Size(w * 0.045f, h * 0.58f)
        )
        drawPath(
            path = Path().apply {
                moveTo(lmX - 4f, h * 0.43f)
                lineTo(lmX + w * 0.0225f, h * 0.26f)
                lineTo(lmX + w * 0.045f + 4f, h * 0.43f)
                close()
            },
            color = domeColor
        )
        drawLine(gold.copy(alpha = 0.7f), Offset(lmX + w * 0.0225f, h * 0.22f), Offset(lmX + w * 0.0225f, h * 0.27f), strokeWidth = 2.5f)

        // Right minaret
        val rmX = w * 0.775f
        drawRect(
            color = domeColor,
            topLeft = Offset(rmX, h * 0.42f),
            size = Size(w * 0.045f, h * 0.58f)
        )
        drawPath(
            path = Path().apply {
                moveTo(rmX - 4f, h * 0.43f)
                lineTo(rmX + w * 0.0225f, h * 0.26f)
                lineTo(rmX + w * 0.045f + 4f, h * 0.43f)
                close()
            },
            color = domeColor
        )
        drawLine(gold.copy(alpha = 0.7f), Offset(rmX + w * 0.0225f, h * 0.22f), Offset(rmX + w * 0.0225f, h * 0.27f), strokeWidth = 2.5f)

        // Side domes
        drawArc(
            color = domeColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.24f, h * 0.58f),
            size = Size(w * 0.16f, h * 0.42f)
        )
        drawArc(
            color = domeColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.60f, h * 0.58f),
            size = Size(w * 0.16f, h * 0.42f)
        )

        // Central grand mosque dome
        val mainDome = Path().apply {
            moveTo(w * 0.34f, h * 0.80f)
            cubicTo(w * 0.33f, h * 0.48f, w * 0.44f, h * 0.38f, w * 0.50f, h * 0.30f)
            cubicTo(w * 0.56f, h * 0.38f, w * 0.67f, h * 0.48f, w * 0.66f, h * 0.80f)
            close()
        }
        drawPath(mainDome, color = domeColor)
        drawPath(mainDome, color = domeEdge, style = Stroke(width = 2.2f))

        // Finial on main dome
        drawLine(gold, Offset(w * 0.50f, h * 0.23f), Offset(w * 0.50f, h * 0.31f), strokeWidth = 3f)
        drawCircle(gold, radius = 4f, center = Offset(w * 0.50f, h * 0.22f))

        // Base silhouette & warm arch
        drawRect(
            color = domeColor,
            topLeft = Offset(w * 0.08f, h * 0.78f),
            size = Size(w * 0.84f, h * 0.22f)
        )
        // Subtle arched doorway glow
        val archPath = Path().apply {
            moveTo(w * 0.455f, h)
            lineTo(w * 0.455f, h * 0.85f)
            quadraticBezierTo(w * 0.50f, h * 0.77f, w * 0.545f, h * 0.85f)
            lineTo(w * 0.545f, h)
            close()
        }
        drawPath(archPath, color = gold.copy(alpha = 0.28f))
        drawLine(gold.copy(alpha = 0.45f), Offset(0f, h - 1f), Offset(w, h - 1f), strokeWidth = 2f)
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
    // الواجهة الافتراضية دائماً هي بوابة الطلاب
    var selectedMode by remember { mutableStateOf("MEMBER") }
    var identifier by remember { mutableStateOf("") }
    val goldAccent = Color(0xFFE7C873)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF042B21), EmeraldDark, Color(0xFF0B5D4B))
                )
            )
    ) {
        // أزرار المالك والمشرف في الزاوية العلوية بشكل أنيق وخفيف
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 14.dp, end = 16.dp, start = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedMode != "MEMBER") {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .clickable { selectedMode = "MEMBER" }
                ) {
                    Text(
                        campaign.memberLabel,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selectedMode == "SUPERVISOR") goldAccent else Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (selectedMode == "SUPERVISOR") goldAccent else Color.White.copy(alpha = 0.32f),
                        RoundedCornerShape(50)
                    )
                    .clickable { selectedMode = "SUPERVISOR" }
            ) {
                Text(
                    "المشرف",
                    color = if (selectedMode == "SUPERVISOR") EmeraldDark else Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selectedMode == "OWNER") goldAccent else Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (selectedMode == "OWNER") goldAccent else Color.White.copy(alpha = 0.32f),
                        RoundedCornerShape(50)
                    )
                    .clickable { selectedMode = "OWNER" }
            ) {
                Text(
                    "المالك",
                    color = if (selectedMode == "OWNER") EmeraldDark else Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(28.dp))

            IslamicMosqueHeaderArtwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            Spacer(Modifier.height(12.dp))
            Text(
                "حاضر",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                campaign.name,
                style = MaterialTheme.typography.titleMedium,
                color = goldAccent,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "«إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا»",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldLight.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.97f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (selectedMode) {
                        "OWNER" -> {
                            Text("دخول المالك وإدارة الحملة", fontWeight = FontWeight.Bold, color = EmeraldDark, fontSize = 17.sp)
                            if (!campaign.ownerEmail.isNullOrBlank()) {
                                Button(
                                    onClick = onOwnerBiometricLogin,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Fingerprint, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("الدخول ببصمة الجوال", fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenGmailLink,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (campaign.ownerEmail.isNullOrBlank()) "ربط حساب Gmail والرفع للسحابة" else "الدخول بحساب Gmail المربوط")
                            }
                        }

                        "SUPERVISOR" -> {
                            Text("دخول المشرفين بالرمز أو الباركود", fontWeight = FontWeight.Bold, color = EmeraldDark, fontSize = 17.sp)
                            OutlinedTextField(
                                value = identifier,
                                onValueChange = { identifier = it },
                                label = { Text("الرمز (SUP-...) أو Gmail") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = { onSupervisorLogin(identifier) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("دخول كمشرف", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onScanBadgeForLogin("SUPERVISOR") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, null)
                                Spacer(Modifier.width(8.dp))
                                Text("دخول بمسح بطاقة المشرف")
                            }
                        }

                        else -> {
                            Text("بوابة ${campaign.memberLabel}", fontWeight = FontWeight.Bold, color = EmeraldDark, fontSize = 18.sp)
                            Text(
                                "أدخل رمز بطاقتك أو امسح الباركود لعرض حضورك ونقاطك",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                            OutlinedTextField(
                                value = identifier,
                                onValueChange = { identifier = it },
                                label = { Text("الرمز (HDR-...) أو Gmail") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = { onMemberLogin(identifier) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("عرض بياناتي وحضوري", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onScanBadgeForLogin("MEMBER") },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("الدخول بمسح بطاقة QR", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (!loginError.isNullOrBlank()) {
                        Text(loginError, color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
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
    var email by remember { mutableStateOf("") }
    val syncClient = remember { SupabaseSyncClient() }
    val oauthUrl = remember { syncClient.buildGoogleOAuthUrl() }
    val pickGmail = rememberGoogleAccountPicker { picked ->
        email = picked
        onSaveEmailAndSync(picked)
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ربط حساب Gmail والرفع للسحابة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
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
        Button(onClick = pickGmail, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Default.AccountCircle, null)
            Spacer(Modifier.width(8.dp))
            Text("اختر حساب Gmail من جوالك مباشرةً", fontWeight = FontWeight.Bold)
        }
        if (oauthUrl != null) {
            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(oauthUrl))) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.CloudUpload, null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الدخول الآمن عبر متصفح Google")
            }
        }
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("أو أدخل البريد يدوياً") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { onSaveEmailAndSync(email) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) { Text("حفظ البريد ورفع كل البيانات الآن") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("العودة") }
    }
}

@Composable
fun MemberPortalScreen(
    campaign: CampaignEntity,
    person: PersonEntity,
    records: List<AttendanceEntity>,
    onLinkMemberEmail: (String) -> Unit,
    onEnrollFace: () -> Unit,
    onLogout: () -> Unit
) {
    val qrBitmap: Bitmap = remember(person.qrCode) { QrGenerator.createQrBitmap(person.qrCode, 400) }
    val streak = TimeAndGamification.computeStreakDays(records)
    val badge = TimeAndGamification.badgeForXp(person.xpPoints)
    val (progress, nextGoal) = TimeAndGamification.nextBadgeProgress(person.xpPoints)
    val onTimeCount = records.count { it.status == "ON_TIME" }
    val pickGmail = rememberGoogleAccountPicker { picked -> onLinkMemberEmail(picked) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
                    .padding(18.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("أهلاً بك يا بطل! 🌟", color = EmeraldLight, style = MaterialTheme.typography.labelLarge)
                        Text(person.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${campaign.name} • ${campaign.memberLabel}", color = EmeraldLight)
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Logout, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("خروج")
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFD97706))
                        Text("${person.xpPoints} XP", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("النقاط", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFEA580C))
                        Text("$streak يوم", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("السلسلة", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Badge, null, tint = Color(0xFF059669))
                        Text("$onTimeCount / ${records.size}", fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("في الموعد", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(badge, fontWeight = FontWeight.Bold, color = EmeraldPrimary, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                        color = EmeraldPrimary,
                        trackColor = EmeraldLight
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(nextGoal, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                    Spacer(Modifier.height(12.dp))
                    Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(190.dp))
                    Spacer(Modifier.height(6.dp))
                    val mpCtx = LocalContext.current
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("رمزك الشخصي: ${person.qrCode}", fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = {
                                val cm = mpCtx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Hader QR", person.qrCode))
                                Toast.makeText(mpCtx, "تم نسخ رمزك: ${person.qrCode}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الرمز", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (!person.faceSignature.isNullOrBlank()) {
                        Text("بصمة الوجه مفعّلة للدخول السريع ✅", color = Color(0xFF059669), style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = pickGmail,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AlternateEmail, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (person.email.isNullOrBlank()) "ربط حساب Gmail من جوالي" else "حسابك المربوط: ${person.email}")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onEnrollFace,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Face, null, tint = EmeraldDark)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (person.faceSignature.isNullOrBlank()) "تسجيل بصمة الوجه الخاصة بي"
                            else "تغيير / تحديث بصمة الوجه الخاصة بي",
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text("سجل حضوري (${records.size} يوم)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        }
        if (records.isEmpty()) {
            item { Text("لا توجد سجلات حضور حتى الآن.") }
        } else {
            items(records) { rec ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(TimeAndGamification.dateWithArabicDay(rec.attendanceDate), fontWeight = FontWeight.Bold, color = EmeraldDark)
                            Text("الدخول: ${TimeAndGamification.formatTime(rec.checkInTimeMillis)} • ${rec.method}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            if (rec.status == "ON_TIME") "في الموعد ✅" else "متأخر ${rec.lateMinutes} د",
                            color = if (rec.status == "ON_TIME") Color(0xFF059669) else Color(0xFFB45309),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
