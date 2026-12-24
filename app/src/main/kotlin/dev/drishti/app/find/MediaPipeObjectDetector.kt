package dev.drishti.app.find

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector
import dev.drishti.app.camera.FloatRect
import java.io.Closeable

data class DetectorInferenceOutput(
    val rawDetections: List<RawDetection>,
    val inferenceMs: Long,
)

/**
 * Local MediaPipe EfficientDet-Lite0 (`int8`) adapter running in `RunningMode.IMAGE` (D03, D12, CAM-2).
 *
 * Threading invariant:
 * - Call [initialize], [detect], and [close] strictly from the single dedicated camera analysis
 *   executor thread so native memory is never released while inference is executing.
 * - Uses CPU delegate and the bundled asset path only — zero network downloads, zero GPU shader
 *   variability, zero pixel/label logging.
 */
class MediaPipeObjectDetector(
    context: Context,
    private val modelAssetPath: String = DeskItemCatalog.MODEL_ASSET_PATH,
    val scoreThreshold: Float = DetectionFilter.DEFAULT_SCORE_THRESHOLD,
    private val maxRawResults: Int = MAX_RAW_RESULTS,
) : Closeable {

    private val appContext = context.applicationContext
    private var detector: ObjectDetector? = null

    val isReady: Boolean
        get() = detector != null

    /**
     * Loads the bundled `.tflite` model from APK assets. Returns `null` on success,
     * or a user-facing recovery message on failure (never crashes the app).
     */
    fun initialize(): String? {
        if (detector != null) return null
        return try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath(modelAssetPath)
                .setDelegate(Delegate.CPU)
                .build()
            val options = ObjectDetector.ObjectDetectorOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.IMAGE)
                .setScoreThreshold(scoreThreshold)
                .setMaxResults(maxRawResults)
                .build()
            detector = ObjectDetector.createFromOptions(appContext, options)
            Log.i(TAG, "Detector initialized model=${DeskItemCatalog.MODEL_DISPLAY_NAME} threshold=$scoreThreshold")
            null
        } catch (e: Exception) {
            Log.w(TAG, "Detector init failed: ${e.javaClass.simpleName}")
            detector = null
            "Bundled object detector could not be loaded offline. Retry or return Home; Read text remains available."
        } catch (e: LinkageError) {
            Log.w(TAG, "Detector native library load failed: ${e.javaClass.simpleName}")
            detector = null
            "Bundled detector runtime failed to load on this device. Read text remains available."
        }
    }

    /**
     * Runs synchronous CPU inference on an already-upright visible-crop [Bitmap].
     * Caller retains ownership of recycling [uprightCroppedBitmap].
     */
    fun detect(uprightCroppedBitmap: Bitmap): DetectorInferenceOutput {
        val activeDetector = detector
            ?: error("MediaPipeObjectDetector.detect called before successful initialize()")
        val startedMs = SystemClock.elapsedRealtime()
        val mpImage = BitmapImageBuilder(uprightCroppedBitmap).build()
        val result = activeDetector.detect(mpImage)
        val elapsedMs = (SystemClock.elapsedRealtime() - startedMs).coerceAtLeast(0L)

        val raw = ArrayList<RawDetection>(result.detections().size)
        for (detection in result.detections()) {
            val topCategory = detection.categories().maxByOrNull { it.score() } ?: continue
            val box = detection.boundingBox()
            raw.add(
                RawDetection(
                    label = topCategory.categoryName() ?: "",
                    score = topCategory.score(),
                    boundingBox = FloatRect(
                        left = box.left,
                        top = box.top,
                        right = box.right,
                        bottom = box.bottom,
                    ),
                    coordinateSpace = BoxCoordinateSpace.UPRIGHT_FULL_FRAME,
                )
            )
        }
        return DetectorInferenceOutput(rawDetections = raw, inferenceMs = elapsedMs)
    }

    override fun close() {
        val existing = detector
        detector = null
        if (existing != null) {
            try {
                existing.close()
                Log.i(TAG, "Detector closed")
            } catch (e: Exception) {
                Log.w(TAG, "Detector close warning: ${e.javaClass.simpleName}")
            }
        }
    }

    companion object {
        private const val TAG = "DrishtiFind"
        private const val MAX_RAW_RESULTS = 20
    }
}
