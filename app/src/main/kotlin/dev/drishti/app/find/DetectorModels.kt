package dev.drishti.app.find

import dev.drishti.app.camera.FloatRect
import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.camera.HorizontalZone

enum class ItemTier {
    PRIMARY,
    BACKUP,
}

enum class BoxCoordinateSpace {
    UPRIGHT_FULL_FRAME,
    RAW_BUFFER,
}

enum class DetectorAvailability {
    LOADING,
    READY,
    ERROR,
}

data class DeskItemClass(
    val label: String,
    val cocoIndex: Int,
    val tier: ItemTier,
    val spokenSingular: String,
    val spokenPlural: String,
)

data class RawDetection(
    val label: String,
    val score: Float,
    val boundingBox: FloatRect,
    val coordinateSpace: BoxCoordinateSpace = BoxCoordinateSpace.UPRIGHT_FULL_FRAME,
)

data class VerifiedDetection(
    val item: DeskItemClass,
    val score: Float,
    val visibleBox: FloatRect,
    val zone: HorizontalZone,
)

data class FilteredFrameDetections(
    val detections: List<VerifiedDetection>,
    val ignoredCount: Int,
)

/**
 * Scalar-only snapshot crossing `find/`/`camera/` to `session/`/`ui/` (DATA-1).
 * Contains zero pixel data, zero ImageProxy handles, zero OCR text, and zero
 * excluded class labels (non-desk objects are reduced to `ignoredCount`).
 */
data class FindDiagnosticSnapshot(
    val cameraSessionId: Long,
    val timestampNs: Long,
    val modelName: String,
    val scoreThreshold: Float,
    val health: FrameHealthStatus,
    val detections: List<VerifiedDetection>,
    val ignoredCount: Int,
    val inferenceMs: Long,
    val uprightWidth: Int,
    val uprightHeight: Int,
    val rotationDegrees: Int,
    val cropLeft: Int,
    val cropTop: Int,
    val cropRight: Int,
    val cropBottom: Int,
    val framesReceived: Long,
    val framesAnalyzed: Long,
    val framesReleased: Long,
)
