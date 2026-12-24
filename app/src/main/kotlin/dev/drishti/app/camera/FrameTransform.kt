package dev.drishti.app.camera

import kotlin.math.max
import kotlin.math.min

enum class HorizontalZone {
    LEFT,
    CENTRE,
    RIGHT,
}

data class FrameSize(
    val width: Int,
    val height: Int,
) {
    init {
        require(width > 0 && height > 0) { "Frame dimensions must be positive: ${width}x${height}" }
    }
}

data class IntRect(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val isValid: Boolean get() = width > 0 && height > 0

    fun clampTo(bounds: FrameSize): IntRect {
        val l = left.coerceIn(0, bounds.width)
        val t = top.coerceIn(0, bounds.height)
        val r = right.coerceIn(0, bounds.width)
        val b = bottom.coerceIn(0, bounds.height)
        return IntRect(min(l, r), min(t, b), max(l, r), max(t, b))
    }
}

data class FloatRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2f
    val isFiniteAndPositive: Boolean
        get() = left.isFinite() &&
            top.isFinite() &&
            right.isFinite() &&
            bottom.isFinite() &&
            width > 0f &&
            height > 0f
}

/**
 * Pure-Kotlin geometry contract mapping between raw sensor buffer coordinates,
 * upright rotated buffer coordinates, and the visible rear-camera crop (CAM-2, FIND-2).
 *
 * `rotationDegrees` is the clockwise rotation (0, 90, 180, 270) reported by CameraX
 * `ImageInfo.rotationDegrees` to make the raw buffer upright relative to target orientation.
 */
data class FrameGeometry(
    val rawBufferSize: FrameSize,
    val rawCropRect: IntRect,
    val rotationDegrees: Int,
) {
    init {
        require(rotationDegrees in VALID_ROTATIONS) {
            "Unsupported rotationDegrees=$rotationDegrees; expected one of $VALID_ROTATIONS"
        }
    }

    val uprightBufferSize: FrameSize = when (rotationDegrees) {
        90, 270 -> FrameSize(rawBufferSize.height, rawBufferSize.width)
        else -> rawBufferSize
    }

    val uprightCropRect: IntRect = rotateIntRectToUpright(
        rawRect = rawCropRect.clampTo(rawBufferSize),
        rawSize = rawBufferSize,
        rotationDegrees = rotationDegrees,
    ).clampTo(uprightBufferSize)

    /**
     * Converts a bounding box in raw sensor buffer coordinates to upright full-frame coordinates.
     */
    fun rawBoxToUpright(rawBox: FloatRect): FloatRect? {
        if (!rawBox.isFiniteAndPositive) return null
        val w = rawBufferSize.width.toFloat()
        val h = rawBufferSize.height.toFloat()
        val (x1, y1) = rotatePointClockwise(rawBox.left, rawBox.top, w, h, rotationDegrees)
        val (x2, y2) = rotatePointClockwise(rawBox.right, rawBox.bottom, w, h, rotationDegrees)
        val rotated = FloatRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2))
        return if (rotated.isFiniteAndPositive) rotated else null
    }

    /**
     * Clips an upright full-frame box to the visible upright crop.
     * Returns null if invalid or completely outside the visible crop.
     */
    fun uprightBoxToVisibleCrop(uprightBox: FloatRect): FloatRect? {
        if (!uprightBox.isFiniteAndPositive || !uprightCropRect.isValid) return null
        val clipped = FloatRect(
            left = max(uprightBox.left, uprightCropRect.left.toFloat()),
            top = max(uprightBox.top, uprightCropRect.top.toFloat()),
            right = min(uprightBox.right, uprightCropRect.right.toFloat()),
            bottom = min(uprightBox.bottom, uprightCropRect.bottom.toFloat()),
        )
        return if (clipped.isFiniteAndPositive) clipped else null
    }

    /**
     * Computes `x = ((L + R) / 2 - C) / W` in the visible upright crop (specs.md, architecture.md).
     * Returns null if the box is invalid or outside the visible crop.
     */
    fun normalizedCenterXInVisibleCrop(uprightBox: FloatRect): Float? {
        val clipped = uprightBoxToVisibleCrop(uprightBox) ?: return null
        val cropLeft = uprightCropRect.left.toDouble()
        val cropWidth = uprightCropRect.width.toDouble()
        if (cropWidth <= 0.0) return null
        val center = (clipped.left.toDouble() + clipped.right.toDouble()) / 2.0
        val normalized = (center - cropLeft) / cropWidth
        return if (normalized.isFinite()) normalized.toFloat() else null
    }

    /**
     * Maps an upright box directly into LEFT / CENTRE / RIGHT using cross-multiplied
     * thirds relative to `uprightCropRect` to avoid float boundary drift (FIND-2).
     */
    fun zoneForVisibleBox(uprightBox: FloatRect): HorizontalZone? {
        val clipped = uprightBoxToVisibleCrop(uprightBox) ?: return null
        val cropLeft = uprightCropRect.left.toDouble()
        val cropWidth = uprightCropRect.width.toDouble()
        if (cropWidth <= 0.0) return null
        val center = (clipped.left.toDouble() + clipped.right.toDouble()) / 2.0
        val relCenter = center - cropLeft
        if (relCenter < 0.0 || relCenter > cropWidth) return null
        val scaled = 3.0 * relCenter
        return when {
            scaled < cropWidth -> HorizontalZone.LEFT
            scaled < 2.0 * cropWidth -> HorizontalZone.CENTRE
            else -> HorizontalZone.RIGHT
        }
    }

    companion object {
        val VALID_ROTATIONS: Set<Int> = setOf(0, 90, 180, 270)

        /**
         * Maps a pre-normalized [0, 1] x coordinate into thirds.
         * Boundary convention: x < 1/3 LEFT, 1/3 <= x < 2/3 CENTRE, x >= 2/3 RIGHT.
         */
        fun zoneForNormalizedX(x: Float): HorizontalZone? {
            if (!x.isFinite() || x < 0f || x > 1f) return null
            val xd = x.toDouble()
            return when {
                xd < 1.0 / 3.0 -> HorizontalZone.LEFT
                xd < 2.0 / 3.0 -> HorizontalZone.CENTRE
                else -> HorizontalZone.RIGHT
            }
        }

        private fun rotateIntRectToUpright(
            rawRect: IntRect,
            rawSize: FrameSize,
            rotationDegrees: Int,
        ): IntRect {
            val w = rawSize.width.toFloat()
            val h = rawSize.height.toFloat()
            val (x1, y1) = rotatePointClockwise(rawRect.left.toFloat(), rawRect.top.toFloat(), w, h, rotationDegrees)
            val (x2, y2) = rotatePointClockwise(rawRect.right.toFloat(), rawRect.bottom.toFloat(), w, h, rotationDegrees)
            return IntRect(
                left = min(x1, x2).toInt(),
                top = min(y1, y2).toInt(),
                right = max(x1, x2).toInt(),
                bottom = max(y1, y2).toInt(),
            )
        }

        private fun rotatePointClockwise(
            x: Float,
            y: Float,
            rawWidth: Float,
            rawHeight: Float,
            rotationDegrees: Int,
        ): Pair<Float, Float> = when (rotationDegrees) {
            0 -> x to y
            90 -> (rawHeight - y) to x
            180 -> (rawWidth - x) to (rawHeight - y)
            270 -> y to (rawWidth - x)
            else -> error("Validated rotationDegrees=$rotationDegrees")
        }
    }
}
