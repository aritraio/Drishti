package dev.drishti.app.camera

/**
 * Scalar-only frame metadata crossing the `camera/` boundary to `session/` (DATA-1).
 * Contains zero pixel data, zero ImageProxy handles, and zero recognised text.
 */
data class FrameHealthSnapshot(
    val generation: Long,
    val timestampNs: Long,
    val uprightWidth: Int,
    val uprightHeight: Int,
    val rotationDegrees: Int,
    val cropLeft: Int,
    val cropTop: Int,
    val cropRight: Int,
    val cropBottom: Int,
    val health: FrameHealthStatus,
    val framesAnalyzed: Long,
    val framesReleased: Long,
)
