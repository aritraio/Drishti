package dev.drishti.app.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FrameTransformTest {

    @Test
    fun specBoundaryExampleMapsExactThirdsOn900WideCrop() {
        val geom = FrameGeometry(
            rawBufferSize = FrameSize(900, 600),
            rawCropRect = IntRect(0, 0, 900, 600),
            rotationDegrees = 0,
        )

        // Centres 299, 300, 599, 600 -> LEFT, CENTRE, CENTRE, RIGHT (specs.md)
        assertEquals(HorizontalZone.LEFT, geom.zoneForVisibleBox(FloatRect(289f, 100f, 309f, 200f)))
        assertEquals(HorizontalZone.CENTRE, geom.zoneForVisibleBox(FloatRect(290f, 100f, 310f, 200f)))
        assertEquals(HorizontalZone.CENTRE, geom.zoneForVisibleBox(FloatRect(589f, 100f, 609f, 200f)))
        assertEquals(HorizontalZone.RIGHT, geom.zoneForVisibleBox(FloatRect(590f, 100f, 610f, 200f)))
    }

    @Test
    fun offsetCropShiftsOriginBeforeZoneClassification() {
        // Visible crop spans x in [100, 1000) (width 900, origin 100).
        val geom = FrameGeometry(
            rawBufferSize = FrameSize(1200, 800),
            rawCropRect = IntRect(100, 50, 1000, 750),
            rotationDegrees = 0,
        )
        // Upright box centre at 399 -> relative 299 -> LEFT
        assertEquals(HorizontalZone.LEFT, geom.zoneForVisibleBox(FloatRect(389f, 200f, 409f, 300f)))
        // Upright box centre at 400 -> relative 300 -> CENTRE
        assertEquals(HorizontalZone.CENTRE, geom.zoneForVisibleBox(FloatRect(390f, 200f, 410f, 300f)))
        // Upright box centre at 699 -> relative 599 -> CENTRE
        assertEquals(HorizontalZone.CENTRE, geom.zoneForVisibleBox(FloatRect(689f, 200f, 709f, 300f)))
        // Upright box centre at 700 -> relative 600 -> RIGHT
        assertEquals(HorizontalZone.RIGHT, geom.zoneForVisibleBox(FloatRect(690f, 200f, 710f, 300f)))
    }

    @Test
    fun rotated90CropSwapsAxesAndMapsRawBoxConsistently() {
        // Raw sensor 1280x720 rotated 90° clockwise -> upright 720x1280.
        // Raw crop [100, 60, 1180, 660] -> upright crop [720-660=60, 100, 720-60=660, 1180] (600x1080).
        val geom = FrameGeometry(
            rawBufferSize = FrameSize(1280, 720),
            rawCropRect = IntRect(100, 60, 1180, 660),
            rotationDegrees = 90,
        )
        assertEquals(FrameSize(720, 1280), geom.uprightBufferSize)
        assertEquals(IntRect(60, 100, 660, 1180), geom.uprightCropRect)

        // Box near top of raw sensor (small y) rotates to RIGHT in upright frame.
        val rawNearTop = FloatRect(500f, 100f, 600f, 180f)
        val upright = geom.rawBoxToUpright(rawNearTop)
        assertNotNull(upright)
        assertEquals(HorizontalZone.RIGHT, geom.zoneForVisibleBox(upright!!))
        assertEquals((580f - 60f) / 600f, geom.normalizedCenterXInVisibleCrop(upright)!!, 0.0001f)
    }

    @Test
    fun rotated180And270PreserveValidBoundsAndRejectOutsideBoxes() {
        val geom180 = FrameGeometry(
            rawBufferSize = FrameSize(600, 400),
            rawCropRect = IntRect(0, 0, 150, 400),
            rotationDegrees = 180,
        )
        assertEquals(IntRect(450, 0, 600, 400), geom180.uprightCropRect)
        // Box entirely left of upright crop must be discarded.
        assertNull(geom180.uprightBoxToVisibleCrop(FloatRect(10f, 10f, 200f, 100f)))
        assertNull(geom180.zoneForVisibleBox(FloatRect(10f, 10f, 200f, 100f)))

        val geom270 = FrameGeometry(
            rawBufferSize = FrameSize(800, 600),
            rawCropRect = IntRect(0, 0, 800, 600),
            rotationDegrees = 270,
        )
        assertEquals(FrameSize(600, 800), geom270.uprightBufferSize)
        assertEquals(IntRect(0, 0, 600, 800), geom270.uprightCropRect)
        // Partially overhanging box is clipped before computing centre.
        val clipped = geom270.uprightBoxToVisibleCrop(FloatRect(500f, 100f, 700f, 200f))
        assertEquals(FloatRect(500f, 100f, 600f, 200f), clipped)
        assertEquals(HorizontalZone.RIGHT, geom270.zoneForVisibleBox(FloatRect(500f, 100f, 700f, 200f)))
    }

    @Test
    fun invalidBoxesAndOutOfRangeNormalizedValuesReturnNull() {
        val geom = FrameGeometry(
            rawBufferSize = FrameSize(300, 300),
            rawCropRect = IntRect(0, 0, 300, 300),
            rotationDegrees = 0,
        )
        assertNull(geom.zoneForVisibleBox(FloatRect(Float.NaN, 0f, 50f, 50f)))
        assertNull(geom.zoneForVisibleBox(FloatRect(100f, 100f, 100f, 200f)))
        assertNull(FrameGeometry.zoneForNormalizedX(-0.01f))
        assertNull(FrameGeometry.zoneForNormalizedX(1.01f))
        assertNull(FrameGeometry.zoneForNormalizedX(Float.POSITIVE_INFINITY))
        assertEquals(HorizontalZone.LEFT, FrameGeometry.zoneForNormalizedX(0f))
        assertEquals(HorizontalZone.RIGHT, FrameGeometry.zoneForNormalizedX(1f))
    }
}
