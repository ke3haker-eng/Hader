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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.hader.attendance.ui.theme.EmeraldDark
import com.hader.attendance.ui.theme.EmeraldPrimary
import com.hader.attendance.util.FaceRecognitionHelper
import java.util.concurrent.Executors

@Composable
fun QrAndFaceScannerScreen(
    faceRecognitionEnabled: Boolean,
    scanFeedback: ScanResultUi?,
    onQrDetected: (String) -> Unit,
    onFaceSignatureDetected: (String) -> Unit,
    onDismissFeedback: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var scanMode by remember { mutableStateOf("QR") } // QR or FACE
    var lastScanTime by remember { mutableStateOf(0L) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (scanMode == "QR") "امسح رمز QR لتسجيل الحضور" else "التعرّف على الوجه (اختياري)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
        )
        Spacer(Modifier.height(8.dp))

        if (faceRecognitionEnabled) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = scanMode == "QR",
                    onClick = { scanMode = "QR" },
                    label = { Text("مسح QR") }
                )
                FilterChip(
                    selected = scanMode == "FACE",
                    onClick = { scanMode = "FACE" },
                    label = { Text("الوجه (أوفلاين)") }
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        if (!hasCameraPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("التطبيق يحتاج صلاحية الكاميرا لمسح رموز QR أو التعرّف على الوجه.")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("منح صلاحية الكاميرا")
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(3.dp, EmeraldPrimary, RoundedCornerShape(20.dp))
                    .background(Color.Black, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                val executor = remember { Executors.newSingleThreadExecutor() }
                val barcodeScanner = remember { BarcodeScanning.getClient() }
                val faceDetector = remember {
                    val opts = FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                        .build()
                    FaceDetection.getClient(opts)
                }

                DisposableEffect(Unit) {
                    onDispose {
                        executor.shutdown()
                        barcodeScanner.close()
                        faceDetector.close()
                    }
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val provider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()

                            analysis.setAnalyzer(executor) { imageProxy ->
                                val now = System.currentTimeMillis()
                                val mediaImage = imageProxy.image
                                if (mediaImage != null && now - lastScanTime > 1600L) {
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    if (scanMode == "QR") {
                                        barcodeScanner.process(inputImage)
                                            .addOnSuccessListener { barcodes ->
                                                val raw = barcodes.firstOrNull()?.rawValue
                                                if (!raw.isNullOrBlank()) {
                                                    lastScanTime = System.currentTimeMillis()
                                                    onQrDetected(raw)
                                                }
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    } else {
                                        faceDetector.process(inputImage)
                                            .addOnSuccessListener { faces ->
                                                val face = faces.firstOrNull()
                                                if (face != null) {
                                                    val sig = FaceRecognitionHelper.buildGeometricSignature(face)
                                                    if (sig != null) {
                                                        lastScanTime = System.currentTimeMillis()
                                                        onFaceSignatureDetected(sig)
                                                    }
                                                }
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    }
                                } else {
                                    imageProxy.close()
                                }
                            }

                            val selector = if (scanMode == "FACE") {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            }
                            try {
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                            } catch (_: Exception) {
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )

                // إطار تصويب بصري
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        scanFeedback?.let { fb ->
            val bgColor = when (fb) {
                is ScanResultUi.Success -> if (fb.isLate) Color(0xFFFEF3C7) else Color(0xFFD1FAE5)
                is ScanResultUi.Duplicate -> Color(0xFFE0F2FE)
                is ScanResultUi.UnknownQr -> Color(0xFFEDE9FE)
                is ScanResultUi.Error -> Color(0xFFFEE2E2)
            }
            val msg = when (fb) {
                is ScanResultUi.Success -> fb.message
                is ScanResultUi.Duplicate -> fb.message
                is ScanResultUi.UnknownQr -> "بطاقة غير مسجلة: ${fb.qrCode} — افتح نافذة التسجيل السريع"
                is ScanResultUi.Error -> fb.message
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(msg, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Button(
                        onClick = onDismissFeedback,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                    ) {
                        Text("حسناً")
                    }
                }
            }
        }
    }
}
