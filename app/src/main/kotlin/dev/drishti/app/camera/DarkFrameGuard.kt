package dev.drishti.app.camera

import kotlin.math.sqrt

enum class FrameHealthStatus {
    USABLE,
    TOO_DARK,
    UNCLEAR_OR_BLOCKED,
    INVALID,
}

/**
 * Provisional Q3 thresholds for the image-relative dark/blocked-lens guard (D13, CAM-2, FIND-3).
 * Tune on physical Moto Edge 70 Fusion validation captures in W04–W09 before freezing Q3.
 *
 * `maxLowTextureMeanLuma` prevents well-lit plain white pages/walls (luma ~180–230, low stdDev)
 * from being misclassified as a blocked lens during Find. Read blank pages are rejected by OCR
 * sparsity in W07 (`READ-2`).
 */
data class FrameHealthThresholds(
    val minMeanLuma: Double = 28.0,
    val minBlockedLumaStdDev: Double = 5.5,
    val maxLowTextureMeanLuma: Double = 90.0,
)

data class FrameHealthResult(
    val status: FrameHealthStatus,
    val meanLuma: Double,
    val lumaStdDev: Double,
    val sampleCount: Int,
)

/**
 * Zero-storage, pure-Kotlin luma health check run in memory on the visible raw crop (CAM-2).
 * Never retains, logs, or exports pixel values (DATA-1).
 */
object DarkFrameGuard {

    fun evaluateLumaPlane(
        yPlane: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int,
        cropRect: IntRect,
        thresholds: FrameHealthThresholds = FrameHealthThresholds(),
        targetSamplesPerAxis: Int = 24,
    ): FrameHealthResult {
        if (width <= 0 || height <= 0 || rowStride <= 0 || pixelStride <= 0) {
            return invalid()
        }
        val minRequiredIndex = (height - 1).toLong() * rowStride + (width - 1).toLong() * pixelStride
        if (minRequiredIndex < 0L || minRequiredIndex >= yPlane.size.toLong()) {
            return invalid()
        }
        return evaluateLumaSampler(
            width = width,
            height = height,
            cropRect = cropRect,
            thresholds = thresholds,
            targetSamplesPerAxis = targetSamplesPerAxis,
        ) { row, col ->
            yPlane[row * rowStride + col * pixelStride].toInt() and 0xFF
        }
    }

    inline fun evaluateLumaSampler(
        width: Int,
        height: Int,
        cropRect: IntRect,
        thresholds: FrameHealthThresholds = FrameHealthThresholds(),
        targetSamplesPerAxis: Int = 24,
        readLuma: (row: Int, col: Int) -> Int,
    ): FrameHealthResult {
        if (width <= 0 || height <= 0 || targetSamplesPerAxis <= 0) {
            return invalid()
        }
        val clamped = cropRect.clampTo(FrameSize(width, height))
        if (!clamped.isValid) {
            return invalid()
        }

        val cols = minOf(clamped.width, targetSamplesPerAxis)
        val rows = minOf(clamped.height, targetSamplesPerAxis)
        var count = 0
        var sum = 0.0
        var sumSq = 0.0

        for (r in 0 until rows) {
            val y = clamped.top + ((r.toLong() * clamped.height) / rows).toInt().coerceIn(0, clamped.height - 1)
            for (c in 0 until cols) {
                val x = clamped.left + ((c.toLong() * clamped.width) / cols).toInt().coerceIn(0, clamped.width - 1)
                val luma = readLuma(y, x).coerceIn(0, 255).toDouble()
                count++
                sum += luma
                sumSq += luma * luma
            }
        }

        if (count == 0) return invalid()
        val mean = sum / count
        val variance = (sumSq / count - mean * mean).coerceAtLeast(0.0)
        val stdDev = sqrt(variance)

        val status = when {
            mean < thresholds.minMeanLuma -> FrameHealthStatus.TOO_DARK
            stdDev < thresholds.minBlockedLumaStdDev && mean <= thresholds.maxLowTextureMeanLuma ->
                FrameHealthStatus.UNCLEAR_OR_BLOCKED
            else -> FrameHealthStatus.USABLE
        }
        return FrameHealthResult(
            status = status,
            meanLuma = mean,
            lumaStdDev = stdDev,
            sampleCount = count,
        )
    }

    fun invalid(): FrameHealthResult = FrameHealthResult(
        status = FrameHealthStatus.INVALID,
        meanLuma = 0.0,
        lumaStdDev = 0.0,
        sampleCount = 0,
    )
}
