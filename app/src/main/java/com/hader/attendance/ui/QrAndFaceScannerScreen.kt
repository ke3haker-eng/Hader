package com.hader.attendance.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Face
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.hader.attendance.ui.theme.EmeraldDark
import com.hader.attendance.ui.theme.EmeraldLight
import com.hader.attendance.ui.theme.EmeraldPrimary
import com.hader.attendance.util.FaceRecognitionHelper
import java.util.concurrent.Executors
import kotlinx.coroutines.delay

@Composable
fun QrAndFaceScannerScreen(
    faceRecognitionEnabled: Boolean,
    scanFeedback: ScanResultUi?,
    onQrDetected: (String) -> Unit,
    onFaceSignatureDetected: (String) -> Unit,
    onDismissFeedback: () -> Unit,
    enrollOnlyMode: Boolean = false,
    enrollTargetName: String? = null,
    onCancelEnroll: (() -> Unit)? = null,
    loginFaceOnly: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    // BOTH = مسح QR والوجه معاً، QR = رمز فقط، FACE = وجه فقط
    var scanMode by remember(enrollOnlyMode, loginFaceOnly, faceRecognitionEnabled) {
        mutableStateOf(
            when {
                enrollOnlyMode || loginFaceOnly -> "FACE"
                faceRecognitionEnabled -> "BOTH"
                else -> "QR"
            }
        )
    }
    var useFrontCamera by remember(enrollOnlyMode, loginFaceOnly) {
        mutableStateOf(enrollOnlyMode || loginFaceOnly)
    }
    var lastTriggerTime by remember { mutableStateOf(0L) }
    val isNeuralAi = remember { FaceRecognitionHelper.initModel(context) }
    var liveHint by remember { mutableStateOf("وجّه الكاميرا نحو الرمز أو الوجه") }
    val capturedSamples = remember { mutableStateListOf<String>() }
    var enrollReadyStartMs by remember { mutableStateOf(0L) }
    var enrollCountdownSec by remember { mutableStateOf(0) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    val executor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    val faceDetector = remember {
        val opts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setMinFaceSize(0.2f)
            .build()
        FaceDetection.getClient(opts)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(scanFeedback) {
        if (scanFeedback != null && scanFeedback !is ScanResultUi.UnknownQr) {
            delay(3200L)
            onDismissFeedback()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            executor.shutdown()
            barcodeScanner.close()
            faceDetector.close()
        }
    }

    LaunchedEffect(previewViewRef, hasCameraPermission, scanMode, useFrontCamera) {
        val previewView = previewViewRef ?: return@LaunchedEffect
        if (!hasCameraPermission) return@LaunchedEffect

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val provider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(executor) { imageProxy ->
                val mediaImage = imageProxy.image
                val now = System.currentTimeMillis()
                if (mediaImage == null || now - lastTriggerTime < 900L) {
                    imageProxy.close()
                    return@setAnalyzer
                }
                val inputImage = InputImage.fromMediaImage(
                    mediaImage,
                    imageProxy.imageInfo.rotationDegrees
                )
                val checkQr = scanMode == "QR" || scanMode == "BOTH"
                val checkFace = scanMode == "FACE" || scanMode == "BOTH"

                var pending = (if (checkQr) 1 else 0) + (if (checkFace) 1 else 0)
                fun doneOne() {
                    pending--
                    if (pending <= 0) imageProxy.close()
                }

                if (checkQr) {
                    barcodeScanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val raw = barcodes.firstOrNull()?.rawValue
                            if (!raw.isNullOrBlank() && System.currentTimeMillis() - lastTriggerTime > 1600L) {
                                lastTriggerTime = System.currentTimeMillis()
                                capturedSamples.clear()
                                liveHint = "تم التقاط QR!"
                                onQrDetected(raw)
                            }
                        }
                        .addOnCompleteListener { doneOne() }
                }

                if (checkFace) {
                    faceDetector.process(inputImage)
                        .addOnSuccessListener { faces ->
                            val face = faces.firstOrNull()
                            if (face == null) {
                                if (scanMode == "FACE") {
                                    liveHint = "ضع الوجه واضحاً داخل الدائرة"
                                    capturedSamples.clear()
                                    enrollReadyStartMs = 0L
                                    enrollCountdownSec = 0
                                }
                            } else {
                                val quality = FaceRecognitionHelper.evaluateAndExtract(
                                    face,
                                    inputImage.width,
                                    inputImage.height,
                                    requireContourSignature = !isNeuralAi
                                )
                                val resolvedSig: String? = if (!quality.isReady) {
                                    null
                                } else if (isNeuralAi) {
                                    val rawBmp = try { imageProxy.toBitmap() } catch (_: Throwable) { null }
                                    if (rawBmp != null) {
                                        val upright = FaceRecognitionHelper.rotateBitmap(rawBmp, imageProxy.imageInfo.rotationDegrees)
                                        val emb = FaceRecognitionHelper.extractNeuralEmbedding(upright, face.boundingBox)
                                        if (upright !== rawBmp) upright.recycle()
                                        rawBmp.recycle()
                                        emb
                                    } else {
                                        null
                                    }
                                } else {
                                    quality.signature
                                }
                                liveHint = quality.hintArabic
                                if (quality.isReady && resolvedSig != null) {
                                    if (enrollOnlyMode) {
                                        val tNow = System.currentTimeMillis()
                                        if (enrollReadyStartMs == 0L) {
                                            enrollReadyStartMs = tNow
                                        }
                                        val elapsed = tNow - enrollReadyStartMs
                                        val remainingSec = ((3000L - elapsed + 999L) / 1000L).toInt().coerceIn(0, 3)
                                        enrollCountdownSec = remainingSec
                                        if (elapsed < 3000L) {
                                            liveHint = "ثبّت وجهك داخل الإطار... الالتقاط خلال $remainingSec ثانية"
                                            capturedSamples.clear()
                                        } else {
                                            capturedSamples.add(resolvedSig)
                                            val needed = 3
                                            liveHint = "جارٍ التقاط البصمة (${capturedSamples.size}/$needed)..."
                                            if (capturedSamples.size >= needed) {
                                                val averaged = FaceRecognitionHelper.averageSignatures(capturedSamples.toList())
                                                capturedSamples.clear()
                                                enrollReadyStartMs = 0L
                                                enrollCountdownSec = 0
                                                if (averaged != null) {
                                                    lastTriggerTime = System.currentTimeMillis()
                                                    onFaceSignatureDetected(averaged)
                                                }
                                            }
                                        }
                                    } else {
                                        capturedSamples.add(resolvedSig)
                                        val needed = 2
                                        liveHint = "جارٍ التحقق من الوجه (${capturedSamples.size}/$needed)..."
                                        if (capturedSamples.size >= needed) {
                                            val averaged = FaceRecognitionHelper.averageSignatures(capturedSamples.toList())
                                            capturedSamples.clear()
                                            if (averaged != null) {
                                                lastTriggerTime = System.currentTimeMillis()
                                                onFaceSignatureDetected(averaged)
                                            }
                                        }
                                    }
                                } else {
                                    capturedSamples.clear()
                                    enrollReadyStartMs = 0L
                                    enrollCountdownSec = 0
                                }
                            }
                        }
                        .addOnCompleteListener { doneOne() }
                }
            }

            val selector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            } catch (_: Exception) {
                liveHint = "تعذّر تشغيل الكاميرا — اضغط زر التبديل"
            }
        }, ContextCompat.getMainExecutor(context))
    }

    val neededSamples = if (enrollOnlyMode) 3 else 2

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (enrollOnlyMode || loginFaceOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (enrollOnlyMode) "التقاط بصمة وجه: ${enrollTargetName ?: ""}"
                        else "تسجيل الدخول بالوجه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark
                    )
                    Text(liveHint, style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                    if (scanMode == "FACE" || scanMode == "BOTH") {
                        Text(
                            text = if (isNeuralAi) "الذكاء الاصطناعي المحلي: MobileFaceNet مفعّل" else "الوضع الاحتياطي: ML Kit محلي",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isNeuralAi) Color(0xFF047857) else Color(0xFFB45309)
                        )
                    }
                }
                if (onCancelEnroll != null) {
                    Button(
                        onClick = onCancelEnroll,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B))
                    ) { Text("إلغاء") }
                }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (capturedSamples.size.toFloat() / neededSamples.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                color = EmeraldPrimary,
                trackColor = EmeraldLight
            )
            Spacer(Modifier.height(10.dp))
        } else {
            Text(
                text = when (scanMode) {
                    "BOTH" -> "الماسح المدمج: QR + الوجه معاً"
                    "FACE" -> "التعرّف على الوجه (أوفلاين)"
                    else -> "امسح رمز QR لتسجيل الحضور"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (faceRecognitionEnabled) {
                    FilterChip(
                        selected = scanMode == "BOTH",
                        onClick = { scanMode = "BOTH"; capturedSamples.clear() },
                        label = { Text("QR + وجه") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark)
                    )
                }
                FilterChip(
                    selected = scanMode == "QR",
                    onClick = { scanMode = "QR"; useFrontCamera = false; capturedSamples.clear() },
                    label = { Text("QR فقط") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark)
                )
                if (faceRecognitionEnabled) {
                    FilterChip(
                        selected = scanMode == "FACE",
                        onClick = { scanMode = "FACE"; useFrontCamera = true; capturedSamples.clear() },
                        label = { Text("وجه فقط") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLight, selectedLabelColor = EmeraldDark)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (!hasCameraPermission) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("التطبيق يحتاج صلاحية الكاميرا للمسح.")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text("منح صلاحية الكاميرا") }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(3.dp, EmeraldPrimary, RoundedCornerShape(22.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            // COMPATIBLE يمنع الشاشة السوداء على أجهزة Xiaomi / MIUI
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                        }
                    }
                )

                IconButton(
                    onClick = { useFrontCamera = !useFrontCamera },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Icon(Icons.Default.Cameraswitch, contentDescription = "تبديل الكاميرا", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(if (scanMode == "FACE") 245.dp else 225.dp)
                        .border(
                            2.5.dp,
                            if (scanMode == "QR") Color.White.copy(alpha = 0.9f) else Color(0xFF34D399),
                            RoundedCornerShape(if (scanMode == "FACE") 125.dp else 22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (enrollOnlyMode && enrollCountdownSec > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(92.dp)
                                .background(EmeraldDark.copy(alpha = 0.82f), RoundedCornerShape(50))
                                .border(3.dp, Color(0xFFE7C873), RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$enrollCountdownSec",
                                color = Color.White,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(16.dp))
                        Text(" $liveHint", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        scanFeedback?.let { fb ->
            val bgColor = when (fb) {
                is ScanResultUi.Success -> if (fb.isLate) Color(0xFFFEF3C7) else Color(0xFFD1FAE5)
                is ScanResultUi.Duplicate -> Color(0xFFE0F2FE)
                is ScanResultUi.UnknownQr -> Color(0xFFCCFBF1)
                is ScanResultUi.Error -> Color(0xFFFEE2E2)
            }
            val accentColor = when (fb) {
                is ScanResultUi.Success -> if (fb.isLate) Color(0xFFB45309) else Color(0xFF047857)
                is ScanResultUi.Duplicate -> Color(0xFF0369A1)
                is ScanResultUi.UnknownQr -> EmeraldDark
                is ScanResultUi.Error -> Color(0xFFB91C1C)
            }
            val badgeText = when (fb) {
                is ScanResultUi.Success -> if (fb.isLate) "تم تسجيل الحضور الآن • متأخر (+${fb.xpGained} XP)" else "تم تسجيل الحضور الآن • في الموعد (+${fb.xpGained} XP)"
                is ScanResultUi.Duplicate -> if (fb.timeText.isNotBlank()) "مسجّل مسبقاً اليوم • الساعة ${fb.timeText}" else "مسجّل مسبقاً اليوم"
                is ScanResultUi.UnknownQr -> "بطاقة غير مسجلة"
                is ScanResultUi.Error -> "تعذّر التسجيل"
            }
            val bigTitle = when (fb) {
                is ScanResultUi.Success -> fb.studentName.ifBlank { fb.message }
                is ScanResultUi.Duplicate -> fb.studentName.ifBlank { fb.message }
                is ScanResultUi.UnknownQr -> fb.qrCode
                is ScanResultUi.Error -> fb.message
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, accentColor, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        badgeText,
                        color = accentColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        bigTitle,
                        color = EmeraldDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onDismissFeedback,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("حسناً", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
