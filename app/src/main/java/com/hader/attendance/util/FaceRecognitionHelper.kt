package com.hader.attendance.util

import com.google.mlkit.vision.face.Face
import kotlin.math.sqrt

/**
 * طبقة اختيارية خفيفة للتعرف على الوجه محلياً باستخدام ML Kit Face Detection.
 * تحسب بصمة نسب هندسية خفيفة للوجه للمطابقة السريعة أوفلاين بدون تضخيم حجم التطبيق.
 * يمكن لاحقاً ربط MobileFaceNet TFLite داخل نفس الدالة buildSignature() لمطابقة أعلى دقة.
 */
object FaceRecognitionHelper {
    fun buildGeometricSignature(face: Face): String? {
        val box = face.boundingBox
        val w = box.width().toFloat().coerceAtLeast(1f)
        val h = box.height().toFloat().coerceAtLeast(1f)
        val aspect = w / h
        val yaw = face.headEulerAngleY / 45f
        val pitch = face.headEulerAngleX / 45f
        val leftEye = face.leftEyeOpenProbability ?: 0.5f
        val rightEye = face.rightEyeOpenProbability ?: 0.5f
        val smile = face.smilingProbability ?: 0.2f
        val vec = listOf(aspect, yaw, pitch, leftEye, rightEye, smile)
        return vec.joinToString(",") { String.format("%.4f", it) }
    }

    fun cosineSimilarity(sigA: String, sigB: String): Float {
        val a = sigA.split(",").mapNotNull { it.toFloatOrNull() }
        val b = sigB.split(",").mapNotNull { it.toFloatOrNull() }
        if (a.size != b.size || a.isEmpty()) return 0f
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        val denom = sqrt(normA) * sqrt(normB)
        return if (denom == 0f) 0f else dot / denom
    }
}
