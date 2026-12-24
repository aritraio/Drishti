package dev.drishti.app.camera

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.util.Rational
import android.view.OrientationEventListener
import android.view.Surface
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.ViewPort
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

enum class CameraBindMode {
    OFF,
    PREVIEW_ONLY,
    PREVIEW_AND_ANALYSIS,
}

/**
 * Rear-camera CameraX lifecycle adapter enforcing single-owner frame handling (CAM-2, D15, DATA-1).
 *
 * - UI stays portrait-locked while `OrientationEventListener` keeps `targetRotation` accurate
 *   during wrist tilts toward a desk.
 * - Uses `ViewPort` (`3:4`, `FILL_CENTER`) matching the viewfinder aspect ratio so `cropRect`
 *   matches the visible crop.
 * - Drops stale frames (`STRATEGY_KEEP_ONLY_LATEST`) and closes every `ImageProxy` exactly once
 *   inside `finally`.
 * - Never logs pixels, buffers, or recognised text.
 */
class RearCameraController(
    context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val onFrameHealth: (FrameHealthSnapshot) -> Unit,
    private val onCameraError: (generation: Long, message: String) -> Unit,
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val mainExecutor = ContextCompat.getMainExecutor(appContext)
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "DrishtiCamAnalysis").apply { isDaemon = true }
    }

    private val mutableSurfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    val surfaceRequest: StateFlow<SurfaceRequest?> = mutableSurfaceRequest.asStateFlow()

    private val receivedCount = AtomicLong(0L)
    private val analyzedCount = AtomicLong(0L)
    private val releasedCount = AtomicLong(0L)

    @Volatile
    private var activeGeneration: Long = -1L

    @Volatile
    private var activeMode: CameraBindMode = CameraBindMode.OFF

    @Volatile
    private var lastReportedMs: Long = 0L

    @Volatile
    private var lastHealth: FrameHealthStatus? = null

    @Volatile
    private var lastRotation: Int = -1

    @Volatile
    private var currentAnalysisRotation: Int = Surface.ROTATION_0

    private var cameraProvider: ProcessCameraProvider? = null
    private var activePreview: Preview? = null
    private var activeAnalysis: ImageAnalysis? = null
    private var orientationListener: OrientationEventListener? = null
    private var released = false

    fun applyBinding(mode: CameraBindMode, generation: Long) {
        if (released) return
        if (mode == CameraBindMode.OFF) {
            unbind()
            return
        }
        if (activeMode == mode && activeGeneration == generation && activePreview != null) {
            return
        }
        activeMode = mode
        activeGeneration = generation
        lastReportedMs = 0L
        lastHealth = null
        lastRotation = -1
        startOrientationListener()

        val existing = cameraProvider
        if (existing != null) {
            bindWithProvider(existing, mode, generation)
            return
        }

        val future = ProcessCameraProvider.getInstance(appContext)
        future.addListener(
            {
                if (released || activeMode != mode || activeGeneration != generation) return@addListener
                val provider = try {
                    future.get()
                } catch (e: Exception) {
                    Log.w(TAG, "Camera provider unavailable: ${e.javaClass.simpleName}")
                    activeMode = CameraBindMode.OFF
                    stopOrientationListener()
                    onCameraError(generation, "Could not initialize the rear camera. Retry or return Home.")
                    return@addListener
                }
                cameraProvider = provider
                bindWithProvider(provider, mode, generation)
            },
            mainExecutor,
        )
    }

    fun unbind() {
        val wasActive = activeMode != CameraBindMode.OFF || activePreview != null || activeAnalysis != null
        activeMode = CameraBindMode.OFF
        activeGeneration = -1L
        stopOrientationListener()
        mutableSurfaceRequest.value = null
        activePreview = null
        activeAnalysis?.clearAnalyzer()
        activeAnalysis = null
        try {
            cameraProvider?.unbindAll()
        } catch (e: Exception) {
            Log.w(TAG, "unbindAll warning: ${e.javaClass.simpleName}")
        }
        if (wasActive) {
            Log.i(
                TAG,
                "Camera unbound received=${receivedCount.get()} analyzed=${analyzedCount.get()} released=${releasedCount.get()}",
            )
        }
    }

    fun release() {
        released = true
        unbind()
        analysisExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun bindWithProvider(
        provider: ProcessCameraProvider,
        mode: CameraBindMode,
        generation: Long,
    ) {
        try {
            provider.unbindAll()
            activeAnalysis?.clearAnalyzer()
            mutableSurfaceRequest.value = null

            val selector = CameraSelector.DEFAULT_BACK_CAMERA
            if (!provider.hasCamera(selector)) {
                Log.w(TAG, "No rear camera available")
                activeMode = CameraBindMode.OFF
                stopOrientationListener()
                onCameraError(generation, "No rear camera was detected on this device.")
                return
            }

            // UI is portrait-locked (D15): Preview and ViewPort stay at ROTATION_0 while
            // ImageAnalysis targetRotation tracks real device tilt via OrientationEventListener.
            val preview = Preview.Builder()
                .setTargetRotation(Surface.ROTATION_0)
                .build()
                .apply {
                    setSurfaceProvider(mainExecutor) { request ->
                        if (released || activeGeneration != generation || activeMode == CameraBindMode.OFF) {
                            request.willNotProvideSurface()
                            return@setSurfaceProvider
                        }
                        mutableSurfaceRequest.value = request
                    }
                }

            val groupBuilder = UseCaseGroup.Builder()
                .addUseCase(preview)
                .setViewPort(
                    ViewPort.Builder(Rational(3, 4), Surface.ROTATION_0)
                        .setScaleType(ViewPort.FILL_CENTER)
                        .build()
                )

            var analysis: ImageAnalysis? = null
            if (mode == CameraBindMode.PREVIEW_AND_ANALYSIS) {
                analysis = ImageAnalysis.Builder()
                    .setTargetRotation(currentAnalysisRotation)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .apply {
                        setAnalyzer(analysisExecutor) { imageProxy ->
                            processFrame(imageProxy, generation)
                        }
                    }
                groupBuilder.addUseCase(analysis)
            }

            activePreview = preview
            activeAnalysis = analysis
            provider.bindToLifecycle(lifecycleOwner, selector, groupBuilder.build())
            Log.i(TAG, "Camera bound mode=$mode analysisRotation=$currentAnalysisRotation")
        } catch (e: Exception) {
            Log.w(TAG, "Camera bind failed: ${e.javaClass.simpleName}")
            activeMode = CameraBindMode.OFF
            activePreview = null
            activeAnalysis?.clearAnalyzer()
            activeAnalysis = null
            stopOrientationListener()
            mutableSurfaceRequest.value = null
            onCameraError(generation, "Could not start the rear camera preview. Check camera access and retry.")
        }
    }

    private fun processFrame(imageProxy: ImageProxy, boundGeneration: Long) {
        receivedCount.incrementAndGet()
        try {
            if (released || activeMode != CameraBindMode.PREVIEW_AND_ANALYSIS || activeGeneration != boundGeneration) {
                return
            }

            val rotation = imageProxy.imageInfo.rotationDegrees
            if (rotation !in FrameGeometry.VALID_ROTATIONS) {
                return
            }

            val rawWidth = imageProxy.width
            val rawHeight = imageProxy.height
            val crop = imageProxy.cropRect
            val rawCrop = IntRect(crop.left, crop.top, crop.right, crop.bottom)
            val geometry = FrameGeometry(
                rawBufferSize = FrameSize(rawWidth, rawHeight),
                rawCropRect = rawCrop,
                rotationDegrees = rotation,
            )

            val yPlane = imageProxy.planes.firstOrNull()
            val healthResult = if (yPlane == null) {
                DarkFrameGuard.invalid()
            } else {
                val buffer = yPlane.buffer
                val rowStride = yPlane.rowStride
                val pixelStride = yPlane.pixelStride
                val limit = buffer.limit()
                if (rowStride <= 0 || pixelStride <= 0 || limit <= 0) {
                    DarkFrameGuard.invalid()
                } else {
                    DarkFrameGuard.evaluateLumaSampler(
                        width = rawWidth,
                        height = rawHeight,
                        cropRect = rawCrop,
                    ) { row, col ->
                        val idx = row * rowStride + col * pixelStride
                        if (idx in 0 until limit) buffer.get(idx).toInt() and 0xFF else 0
                    }
                }
            }

            val analyzed = analyzedCount.incrementAndGet()
            val nowMs = SystemClock.elapsedRealtime()
            val shouldPublish = healthResult.status != lastHealth ||
                rotation != lastRotation ||
                nowMs - lastReportedMs >= REPORT_INTERVAL_MS

            if (shouldPublish) {
                lastHealth = healthResult.status
                lastRotation = rotation
                lastReportedMs = nowMs
                val snapshot = FrameHealthSnapshot(
                    generation = boundGeneration,
                    timestampNs = imageProxy.imageInfo.timestamp,
                    uprightWidth = geometry.uprightBufferSize.width,
                    uprightHeight = geometry.uprightBufferSize.height,
                    rotationDegrees = rotation,
                    cropLeft = geometry.uprightCropRect.left,
                    cropTop = geometry.uprightCropRect.top,
                    cropRight = geometry.uprightCropRect.right,
                    cropBottom = geometry.uprightCropRect.bottom,
                    health = healthResult.status,
                    framesAnalyzed = analyzed,
                    framesReleased = releasedCount.get() + 1L, // Includes this frame closed in finally.
                )
                mainHandler.post {
                    if (!released && activeGeneration == boundGeneration && activeMode == CameraBindMode.PREVIEW_AND_ANALYSIS) {
                        onFrameHealth(snapshot)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Frame check failed: ${e.javaClass.simpleName}")
        } finally {
            imageProxy.close()
            releasedCount.incrementAndGet()
        }
    }

    private fun startOrientationListener() {
        if (orientationListener != null) return
        val listener = object : OrientationEventListener(appContext) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                val nextRotation = when (orientation) {
                    in 45..134 -> Surface.ROTATION_270
                    in 135..224 -> Surface.ROTATION_180
                    in 225..314 -> Surface.ROTATION_90
                    else -> Surface.ROTATION_0
                }
                if (nextRotation != currentAnalysisRotation) {
                    currentAnalysisRotation = nextRotation
                    activeAnalysis?.targetRotation = nextRotation
                }
            }
        }
        if (listener.canDetectOrientation()) {
            listener.enable()
            orientationListener = listener
        }
    }

    private fun stopOrientationListener() {
        orientationListener?.disable()
        orientationListener = null
    }

    companion object {
        private const val TAG = "DrishtiCamera"
        private const val REPORT_INTERVAL_MS = 250L
    }
}
