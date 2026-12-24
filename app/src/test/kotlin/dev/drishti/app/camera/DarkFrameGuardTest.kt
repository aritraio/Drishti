package dev.drishti.app.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DarkFrameGuardTest {

    @Test
    fun pitchDarkFrameIsClassifiedTooDark() {
        val y = ByteArray(100 * 100) { 8 }
        val result = DarkFrameGuard.evaluateLumaPlane(
            yPlane = y,
            width = 100,
            height = 100,
            rowStride = 100,
            pixelStride = 1,
            cropRect = IntRect(0, 0, 100, 100),
        )
        assertEquals(FrameHealthStatus.TOO_DARK, result.status)
        assertTrue(result.meanLuma < 28.0)
    }

    @Test
    fun dimUniformCoveredLensIsClassifiedUnclearOrBlocked() {
        val y = ByteArray(100 * 100) { 55 }
        val result = DarkFrameGuard.evaluateLumaPlane(
            yPlane = y,
            width = 100,
            height = 100,
            rowStride = 100,
            pixelStride = 1,
            cropRect = IntRect(0, 0, 100, 100),
        )
        assertEquals(FrameHealthStatus.UNCLEAR_OR_BLOCKED, result.status)
        assertEquals(0.0, result.lumaStdDev, 0.001)
    }

    @Test
    fun brightWellLitBlankWhiteSheetStaysUsableForFindAndDoesNotTriggerBlockedGuard() {
        val y = ByteArray(100 * 100) { 210.toByte() }
        val result = DarkFrameGuard.evaluateLumaPlane(
            yPlane = y,
            width = 100,
            height = 100,
            rowStride = 100,
            pixelStride = 1,
            cropRect = IntRect(0, 0, 100, 100),
        )
        assertEquals(FrameHealthStatus.USABLE, result.status)
        assertEquals(210.0, result.meanLuma, 0.001)
    }

    @Test
    fun texturedSceneWithRowPaddingIsClassifiedUsable() {
        val width = 40
        val height = 40
        val rowStride = 48 // Includes 8 padding bytes per row.
        val y = ByteArray(rowStride * height)
        for (r in 0 until height) {
            for (c in 0 until width) {
                y[r * rowStride + c] = if ((r + c) % 2 == 0) 60 else 180.toByte()
            }
        }
        val result = DarkFrameGuard.evaluateLumaPlane(
            yPlane = y,
            width = width,
            height = height,
            rowStride = rowStride,
            pixelStride = 1,
            cropRect = IntRect(0, 0, width, height),
        )
        assertEquals(FrameHealthStatus.USABLE, result.status)
        assertTrue(result.lumaStdDev > 40.0)
    }

    @Test
    fun evaluatesVisibleCropOnlyAndRejectsInvalidBuffer() {
        // Left half pitch dark, right half bright textured scene.
        val width = 100
        val height = 60
        val y = ByteArray(width * height)
        for (r in 0 until height) {
            for (c in 0 until width) {
                y[r * width + c] = when {
                    c < 50 -> 5
                    (r + c) % 2 == 0 -> 80
                    else -> 190.toByte()
                }
            }
        }
        assertEquals(
            FrameHealthStatus.TOO_DARK,
            DarkFrameGuard.evaluateLumaPlane(y, width, height, width, 1, IntRect(0, 0, 50, height)).status,
        )
        assertEquals(
            FrameHealthStatus.USABLE,
            DarkFrameGuard.evaluateLumaPlane(y, width, height, width, 1, IntRect(50, 0, 100, height)).status,
        )
        assertEquals(
            FrameHealthStatus.INVALID,
            DarkFrameGuard.evaluateLumaPlane(ByteArray(10), 100, 100, 100, 1, IntRect(0, 0, 100, 100)).status,
        )
        assertEquals(
            FrameHealthStatus.INVALID,
            DarkFrameGuard.evaluateLumaPlane(y, width, height, width, 1, IntRect(50, 0, 50, height)).status,
        )
    }
}
