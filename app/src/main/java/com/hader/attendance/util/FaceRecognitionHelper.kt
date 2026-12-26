package com.hader.attendance.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceLandmark
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt

data class FaceQualityResult(
    val isReady: Boolean,
    val hintArabic: String,
    val signature: String? = null
)

data class FaceMatchDecision(
    val matched: Boolean,
    val bestScore: Float,
    val secondBestScore: Float,
    val margin: Float
)

/**
 * محرك تعرّف على الوجه محلي هجين (100% أوفلاين بدون إنترنت):
 * 1) الأولوية القصوى: نموذج ذكاء اصطناعي حقيقي MobileFaceNet (.tflite) عبر TensorFlow Lite
 *    ينتج بصمة عصبية عالية الدقة (M2:...) بطول 192 بُعداً مع تطبيع L2 وتشابه Cosine.
 * 2) الاحتياط التلقائي: في حال عدم وجود ملف النموذج، يستخدم معالم وخطوط ML Kit الكاملة (CONTOUR_MODE_ALL).
 */
object FaceRecognitionHelper {

    const val MODEL_ASSET_NAME = "mobilefacenet.tflite"
    const val EMBEDDING_PREFIX = "M2:"
    private const val INPUT_SIZE = 112

    // عتبات المطابقة للنموذج العصبي MobileFaceNet (Cosine Similarity)
    const val TFLITE_MATCH_THRESHOLD = 0.78f
    const val TFLITE_MIN_MARGIN = 0.055f

    // عتبات المطابقة لوضع المعالم الاحتياطي (ML Kit Contours)
    const val MATCH_THRESHOLD = 0.88f
    const val MIN_MARGIN = 0.040f

    @Volatile
    private var interpreter: Interpreter? = null

    @Volatile
    private var modelInitAttempted = false

    @Volatile
    private var outputDim: Int = 192

    private val modelLock = Any()

    fun initModel(context: Context): Boolean {
        if (interpreter != null) return true
        if (modelInitAttempted) return false
        synchronized(modelLock) {
            if (interpreter != null) return true
            if (modelInitAttempted) return false
            modelInitAttempted = true
            return try {
                val modelBuffer = loadModelFile(context.applicationContext, MODEL_ASSET_NAME)
                val options = Interpreter.Options().apply {
                    setNumThreads(4)
                }
                val interp = Interpreter(modelBuffer, options)
                val outShape = interp.getOutputTensor(0).shape()
                if (outShape.isNotEmpty()) {
                    outputDim = outShape.last().coerceAtLeast(1)
                }
                interpreter = interp
                true
            } catch (_: Throwable) {
                interpreter = null
                false
            }
        }
    }

    fun isNeuralModelLoaded(): Boolean = interpreter != null

    fun isNeuralSignature(sig: String?): Boolean =
        !sig.isNullOrBlank() && sig.startsWith(EMBEDDING_PREFIX)

    private fun loadModelFile(context: Context, assetName: String): MappedByteBuffer {
        context.assets.openFd(assetName).use { fd ->
            FileInputStream(fd.fileDescriptor).use { fis ->
                val channel = fis.channel
                return channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
            }
        }
    }

    fun rotateBitmap(source: Bitmap, rotationDegrees: Int): Bitmap {
        val norm = ((rotationDegrees % 360) + 360) % 360
        if (norm == 0) return source
        val matrix = Matrix().apply { postRotate(norm.toFloat()) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /**
     * يقص الوجه من الصورة المستقيمة ويستخرج البصمة العصبية (192 بُعداً) عبر MobileFaceNet.
     */
    fun extractNeuralEmbedding(uprightBitmap: Bitmap, boundingBox: Rect): String? {
        val interp = interpreter ?: return null
        val padX = (boundingBox.width() * 0.08f).toInt()
        val padY = (boundingBox.height() * 0.08f).toInt()
        val left = (boundingBox.left - padX).coerceIn(0, (uprightBitmap.width - 1).coerceAtLeast(0))
        val top = (boundingBox.top - padY).coerceIn(0, (uprightBitmap.height - 1).coerceAtLeast(0))
        val right = (boundingBox.right + padX).coerceIn(left + 1, uprightBitmap.width)
        val bottom = (boundingBox.bottom + padY).coerceIn(top + 1, uprightBitmap.height)
        val cropW = right - left
        val cropH = bottom - top
        if (cropW < 32 || cropH < 32) return null

        var cropped: Bitmap? = null
        var scaled: Bitmap? = null
        return try {
            cropped = Bitmap.createBitmap(uprightBitmap, left, top, cropW, cropH)
            scaled = Bitmap.createScaledBitmap(cropped, INPUT_SIZE, INPUT_SIZE, true)

            val inputBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * 3).apply {
                order(ByteOrder.nativeOrder())
            }
            val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
            scaled.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
            for (px in pixels) {
                val r = ((px shr 16) and 0xFF)
                val g = ((px shr 8) and 0xFF)
                val b = (px and 0xFF)
                inputBuffer.putFloat((r - 127.5f) / 128.0f)
                inputBuffer.putFloat((g - 127.5f) / 128.0f)
                inputBuffer.putFloat((b - 127.5f) / 128.0f)
            }
            inputBuffer.rewind()

            val output = Array(1) { FloatArray(outputDim) }
            synchronized(modelLock) {
                interp.run(inputBuffer, output)
            }
            val normalized = l2Normalize(output[0])
            EMBEDDING_PREFIX + normalized.joinToString(",") { String.format(Locale.US, "%.5f", it) }
        } catch (_: Throwable) {
            null
        } finally {
            if (scaled != null && scaled !== cropped && scaled !== uprightBitmap) {
                scaled.recycle()
            }
            if (cropped != null && cropped !== uprightBitmap) {
                cropped.recycle()
            }
        }
    }

    private fun l2Normalize(vec: FloatArray): FloatArray {
        var sumSq = 0f
        for (v in vec) sumSq += v * v
        val norm = sqrt(sumSq).coerceAtLeast(1e-8f)
        return FloatArray(vec.size) { i -> vec[i] / norm }
    }

    /**
     * يتحقق من جودة إطار الوجه وزاويته وحجمه، ويستخرج بصمة المعالم الاحتياطية عند الحاجة.
     */
    fun evaluateAndExtract(
        face: Face,
        frameWidth: Int,
        frameHeight: Int,
        requireContourSignature: Boolean = !isNeuralModelLoaded()
    ): FaceQualityResult {
        val box = face.boundingBox
        val minDim = minOf(frameWidth, frameHeight).coerceAtLeast(1)
        val faceSizeRatio = box.width().toFloat() / minDim.toFloat()

        if (faceSizeRatio < 0.28f) {
            return FaceQualityResult(false, "اقترب أكثر من الكاميرا حتى يملأ الوجه الإطار")
        }
        if (abs(face.headEulerAngleY) > 12f || abs(face.headEulerAngleX) > 12f || abs(face.headEulerAngleZ) > 12f) {
            return FaceQualityResult(false, "انظر مباشرةً إلى الكاميرا بدون إمالة الرأس")
        }

        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        val nose = face.getLandmark(FaceLandmark.NOSE_BASE)?.position
        val mouthLeft = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position
        val mouthRight = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position
        val mouthBottom = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position

        if (leftEye == null || rightEye == null || nose == null || mouthLeft == null || mouthRight == null || mouthBottom == null) {
            return FaceQualityResult(false, "وجّه الوجه بإضاءة واضحة داخل الدائرة")
        }

        val eyeDist = hypot(rightEye.x - leftEye.x, rightEye.y - leftEye.y)
        if (eyeDist < 12f) {
            return FaceQualityResult(false, "اقترب قليلاً لتوضيح ملامح الوجه")
        }

        if (!requireContourSignature) {
            return FaceQualityResult(true, "ممتاز! ثبّت الوجه...", null)
        }

        val midEyeX = (leftEye.x + rightEye.x) / 2f
        val midEyeY = (leftEye.y + rightEye.y) / 2f
        val mouthMidX = (mouthLeft.x + mouthRight.x) / 2f
        val mouthMidY = (mouthLeft.y + mouthRight.y) / 2f

        val feats = ArrayList<Float>(40)
        fun distN(x1: Float, y1: Float, x2: Float, y2: Float): Float = hypot(x2 - x1, y2 - y1) / eyeDist

        feats.add(distN(midEyeX, midEyeY, nose.x, nose.y))
        feats.add(distN(leftEye.x, leftEye.y, nose.x, nose.y))
        feats.add(distN(rightEye.x, rightEye.y, nose.x, nose.y))
        feats.add(distN(mouthLeft.x, mouthLeft.y, mouthRight.x, mouthRight.y))
        feats.add(distN(mouthLeft.x, mouthLeft.y, nose.x, nose.y))
        feats.add(distN(mouthRight.x, mouthRight.y, nose.x, nose.y))
        feats.add(distN(mouthBottom.x, mouthBottom.y, nose.x, nose.y))
        feats.add(distN(mouthBottom.x, mouthBottom.y, midEyeX, midEyeY))
        feats.add(distN(mouthMidX, mouthMidY, midEyeX, midEyeY))
        feats.add(distN(leftEye.x, leftEye.y, mouthLeft.x, mouthLeft.y))
        feats.add(distN(rightEye.x, rightEye.y, mouthRight.x, mouthRight.y))
        feats.add(distN(leftEye.x, leftEye.y, mouthRight.x, mouthRight.y))
        feats.add(distN(rightEye.x, rightEye.y, mouthLeft.x, mouthLeft.y))
        feats.add(box.width().toFloat() / eyeDist)
        feats.add(box.height().toFloat() / eyeDist)
        feats.add(box.width().toFloat() / box.height().toFloat().coerceAtLeast(1f))

        val oval = face.getContour(FaceContour.FACE)?.points
        val lBrow = face.getContour(FaceContour.LEFT_EYEBROW_TOP)?.points
        val rBrow = face.getContour(FaceContour.RIGHT_EYEBROW_TOP)?.points
        val lEyeC = face.getContour(FaceContour.LEFT_EYE)?.points
        val rEyeC = face.getContour(FaceContour.RIGHT_EYE)?.points
        val noseBridge = face.getContour(FaceContour.NOSE_BRIDGE)?.points
        val noseBottom = face.getContour(FaceContour.NOSE_BOTTOM)?.points
        val upperLip = face.getContour(FaceContour.UPPER_LIP_TOP)?.points
        val lowerLip = face.getContour(FaceContour.LOWER_LIP_BOTTOM)?.points

        if (oval == null || oval.size < 20 || lBrow.isNullOrEmpty() || rBrow.isNullOrEmpty() ||
            lEyeC.isNullOrEmpty() || rEyeC.isNullOrEmpty() || noseBridge.isNullOrEmpty() ||
            noseBottom.isNullOrEmpty() || upperLip.isNullOrEmpty() || lowerLip.isNullOrEmpty()
        ) {
            return FaceQualityResult(false, "ثبّت وجهك بإضاءة متوازنة لاستخراج كافة الملامح")
        }

        val forehead = oval[0]
        val chin = oval[oval.size / 2]
        val rightTemple = oval[oval.size / 6]
        val leftTemple = oval[(oval.size * 5) / 6]
        val rightJaw = oval[oval.size / 3]
        val leftJaw = oval[(oval.size * 2) / 3]
        val rightCheekPt = oval[oval.size / 4]
        val leftCheekPt = oval[(oval.size * 3) / 4]

        feats.add(distN(forehead.x, forehead.y, chin.x, chin.y))
        feats.add(distN(chin.x, chin.y, midEyeX, midEyeY))
        feats.add(distN(chin.x, chin.y, nose.x, nose.y))
        feats.add(distN(chin.x, chin.y, mouthBottom.x, mouthBottom.y))
        feats.add(distN(leftTemple.x, leftTemple.y, rightTemple.x, rightTemple.y))
        feats.add(distN(leftCheekPt.x, leftCheekPt.y, rightCheekPt.x, rightCheekPt.y))
        feats.add(distN(leftJaw.x, leftJaw.y, rightJaw.x, rightJaw.y))
        feats.add(distN(leftJaw.x, leftJaw.y, chin.x, chin.y))
        feats.add(distN(rightJaw.x, rightJaw.y, chin.x, chin.y))

        val lBrowMid = lBrow[lBrow.size / 2]
        val rBrowMid = rBrow[rBrow.size / 2]
        feats.add(distN(lBrowMid.x, lBrowMid.y, leftEye.x, leftEye.y))
        feats.add(distN(rBrowMid.x, rBrowMid.y, rightEye.x, rightEye.y))
        feats.add(distN(lBrow.first().x, lBrow.first().y, lBrow.last().x, lBrow.last().y))
        feats.add(distN(rBrow.first().x, rBrow.first().y, rBrow.last().x, rBrow.last().y))
        feats.add(distN(lEyeC.first().x, lEyeC.first().y, lEyeC[lEyeC.size / 2].x, lEyeC[lEyeC.size / 2].y))
        feats.add(distN(rEyeC.first().x, rEyeC.first().y, rEyeC[rEyeC.size / 2].x, rEyeC[rEyeC.size / 2].y))
        feats.add(distN(noseBridge.first().x, noseBridge.first().y, noseBridge.last().x, noseBridge.last().y))
        feats.add(distN(noseBottom.first().x, noseBottom.first().y, noseBottom.last().x, noseBottom.last().y))
        feats.add(distN(upperLip[upperLip.size / 2].x, upperLip[upperLip.size / 2].y, lowerLip[lowerLip.size / 2].x, lowerLip[lowerLip.size / 2].y))

        val sig = feats.joinToString(",") { String.format(Locale.US, "%.4f", it) }
        return FaceQualityResult(true, "ممتاز! ثبّت الوجه...", sig)
    }

    fun averageSignatures(signatures: List<String>): String? {
        if (signatures.isEmpty()) return null
        val isNeural = signatures.all { it.startsWith(EMBEDDING_PREFIX) }
        val vectors = signatures.map { s ->
            val raw = if (s.startsWith(EMBEDDING_PREFIX)) s.removePrefix(EMBEDDING_PREFIX) else s
            raw.split(",").mapNotNull { it.toFloatOrNull() }
        }
        val len = vectors.firstOrNull()?.size ?: return null
        if (vectors.any { it.size != len }) return signatures.last()
        val avg = FloatArray(len) { i -> vectors.map { it[i] }.average().toFloat() }
        return if (isNeural) {
            val norm = l2Normalize(avg)
            EMBEDDING_PREFIX + norm.joinToString(",") { String.format(Locale.US, "%.5f", it) }
        } else {
            avg.joinToString(",") { String.format(Locale.US, "%.4f", it) }
        }
    }

    fun matchScore(sigA: String, sigB: String): Float {
        val neuralA = sigA.startsWith(EMBEDDING_PREFIX)
        val neuralB = sigB.startsWith(EMBEDDING_PREFIX)
        // لا نقارن بصمة عصبية مع بصمة قديمة لمنع أي خطأ
        if (neuralA != neuralB) return 0f

        val rawA = if (neuralA) sigA.removePrefix(EMBEDDING_PREFIX) else sigA
        val rawB = if (neuralB) sigB.removePrefix(EMBEDDING_PREFIX) else sigB
        val a = rawA.split(",").mapNotNull { it.toFloatOrNull() }
        val b = rawB.split(",").mapNotNull { it.toFloatOrNull() }
        if (a.size != b.size || a.isEmpty()) return 0f

        var dot = 0f
        var normA = 0f
        var normB = 0f
        var sqDist = 0f
        var maxDiff = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
            val diff = abs(a[i] - b[i])
            sqDist += diff * diff
            if (diff > maxDiff) maxDiff = diff
        }
        val denom = sqrt(normA) * sqrt(normB)
        val cosine = if (denom == 0f) 0f else dot / denom

        if (neuralA && neuralB) {
            return cosine.coerceIn(0f, 1f)
        }

        val rmse = sqrt(sqDist / a.size.toFloat())
        val rmseScore = (1f / (1f + rmse * 6.0f)).coerceIn(0f, 1f)
        val maxPenalty = (1f - (maxDiff * 0.45f)).coerceIn(0.4f, 1f)
        return ((cosine * 0.45f + rmseScore * 0.55f) * maxPenalty).coerceIn(0f, 1f)
    }

    fun evaluateDecision(
        bestScore: Float,
        secondBestScore: Float,
        candidateCount: Int,
        isNeuralModel: Boolean = false
    ): FaceMatchDecision {
        val threshold = if (isNeuralModel) TFLITE_MATCH_THRESHOLD else MATCH_THRESHOLD
        val minMargin = if (isNeuralModel) TFLITE_MIN_MARGIN else MIN_MARGIN
        val margin = if (candidateCount <= 1) 1f else (bestScore - secondBestScore)
        val ok = bestScore >= threshold && (candidateCount <= 1 || margin >= minMargin)
        return FaceMatchDecision(ok, bestScore, secondBestScore, margin)
    }
}
