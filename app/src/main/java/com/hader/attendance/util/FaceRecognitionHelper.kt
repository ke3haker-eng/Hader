package com.hader.attendance.util

import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceLandmark
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

data class FaceQualityResult(
    val isReady: Boolean,
    val hintArabic: String,
    val signature: String? = null
)

/**
 * محرك تعرّف على الوجه محلي محسّن باستخدام نقاط الوجه (Facial Landmarks) من ML Kit.
 * يتحقق من جودة الوجه (حجم مناسب، استقامة الرأس، وضوح العينين والأنف والفم)
 * قبل استخراج متجه هندسي مطبّع بمسافة العينين لمقارنة أدق ومقاومة لاختلاف المسافة.
 */
object FaceRecognitionHelper {

    fun evaluateAndExtract(face: Face, frameWidth: Int, frameHeight: Int): FaceQualityResult {
        val box = face.boundingBox
        val minDim = minOf(frameWidth, frameHeight).coerceAtLeast(1)
        val faceSizeRatio = box.width().toFloat() / minDim.toFloat()

        if (faceSizeRatio < 0.24f) {
            return FaceQualityResult(false, "اقترب قليلاً من الكاميرا")
        }
        if (abs(face.headEulerAngleY) > 22f || abs(face.headEulerAngleX) > 22f) {
            return FaceQualityResult(false, "انظر مباشرةً إلى الكاميرا")
        }

        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        val nose = face.getLandmark(FaceLandmark.NOSE_BASE)?.position
        val mouthLeft = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position
        val mouthRight = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position
        val mouthBottom = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position

        if (leftEye == null || rightEye == null || nose == null || mouthLeft == null || mouthRight == null) {
            return FaceQualityResult(false, "وجّه الوجه بإضاءة واضحة داخل الدائرة")
        }

        val eyeDist = hypot(rightEye.x - leftEye.x, rightEye.y - leftEye.y).coerceAtLeast(1f)
        val midEyeX = (leftEye.x + rightEye.x) / 2f
        val midEyeY = (leftEye.y + rightEye.y) / 2f

        val leftCheek = face.getLandmark(FaceLandmark.LEFT_CHEEK)?.position
        val rightCheek = face.getLandmark(FaceLandmark.RIGHT_CHEEK)?.position
        val leftEar = face.getLandmark(FaceLandmark.LEFT_EAR)?.position
        val rightEar = face.getLandmark(FaceLandmark.RIGHT_EAR)?.position

        val features = listOf(
            // نسب المسافات المطبّعة بمسافة العينين
            hypot(nose.x - midEyeX, nose.y - midEyeY) / eyeDist,
            hypot(nose.x - leftEye.x, nose.y - leftEye.y) / eyeDist,
            hypot(nose.x - rightEye.x, nose.y - rightEye.y) / eyeDist,
            hypot(mouthRight.x - mouthLeft.x, mouthRight.y - mouthLeft.y) / eyeDist,
            hypot(mouthLeft.x - nose.x, mouthLeft.y - nose.y) / eyeDist,
            hypot(mouthRight.x - nose.x, mouthRight.y - nose.y) / eyeDist,
            (mouthBottom?.let { hypot(it.x - nose.x, it.y - nose.y) / eyeDist }) ?: 0.65f,
            (mouthBottom?.let { hypot(it.x - midEyeX, it.y - midEyeY) / eyeDist }) ?: 1.15f,
            box.width().toFloat() / eyeDist,
            box.height().toFloat() / eyeDist,
            box.width().toFloat() / box.height().toFloat().coerceAtLeast(1f),
            if (leftCheek != null && rightCheek != null) hypot(rightCheek.x - leftCheek.x, rightCheek.y - leftCheek.y) / eyeDist else 1.4f,
            if (leftEar != null && rightEar != null) hypot(rightEar.x - leftEar.x, rightEar.y - leftEar.y) / eyeDist else 2.2f,
            hypot((mouthLeft.x + mouthRight.x) / 2f - midEyeX, (mouthLeft.y + mouthRight.y) / 2f - midEyeY) / eyeDist
        )

        val sig = features.joinToString(",") { String.format(java.util.Locale.US, "%.4f", it) }
        return FaceQualityResult(true, "ممتاز! ثبت الوجه لحظة...", sig)
    }

    /**
     * يدمج عدة قراءات متتالية في بصمة واحدة أكثر ثباتاً ودقة
     */
    fun averageSignatures(signatures: List<String>): String? {
        if (signatures.isEmpty()) return null
        val vectors = signatures.map { s -> s.split(",").mapNotNull { it.toFloatOrNull() } }
        val len = vectors.firstOrNull()?.size ?: return null
        if (vectors.any { it.size != len }) return signatures.last()
        val avg = FloatArray(len) { i ->
            vectors.map { it[i] }.average().toFloat()
        }
        return avg.joinToString(",") { String.format(java.util.Locale.US, "%.4f", it) }
    }

    fun matchScore(sigA: String, sigB: String): Float {
        val a = sigA.split(",").mapNotNull { it.toFloatOrNull() }
        val b = sigB.split(",").mapNotNull { it.toFloatOrNull() }
        if (a.size != b.size || a.isEmpty()) return 0f

        var dot = 0f
        var normA = 0f
        var normB = 0f
        var sqDist = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
            val diff = a[i] - b[i]
            sqDist += diff * diff
        }
        val denom = sqrt(normA) * sqrt(normB)
        val cosine = if (denom == 0f) 0f else dot / denom
        val dist = sqrt(sqDist)
        val distScore = (1f / (1f + dist)).coerceIn(0f, 1f)
        return (cosine * 0.55f + distScore * 0.45f)
    }
}
