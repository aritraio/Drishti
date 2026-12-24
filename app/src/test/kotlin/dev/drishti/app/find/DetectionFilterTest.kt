package dev.drishti.app.find

import dev.drishti.app.camera.FloatRect
import dev.drishti.app.camera.FrameGeometry
import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.camera.FrameSize
import dev.drishti.app.camera.HorizontalZone
import dev.drishti.app.camera.IntRect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectionFilterTest {

    private val portraitGeometry900 = FrameGeometry(
        rawBufferSize = FrameSize(width = 900, height = 1200),
        rawCropRect = IntRect(0, 0, 900, 1200),
        rotationDegrees = 0,
    )

    @Test
    fun catalogMapsVerifiedDeskCandidatesAndExcludesChairCellPhoneAndNonCoco() {
        assertEquals(43, DeskItemCatalog.lookup("bottle")?.cocoIndex)
        assertEquals(46, DeskItemCatalog.lookup("Cup")?.cocoIndex)
        assertEquals(83, DeskItemCatalog.lookup(" book ")?.cocoIndex)
        assertEquals(72, DeskItemCatalog.lookup("LAPTOP")?.cocoIndex)
        assertEquals(50, DeskItemCatalog.lookup("bowl")?.cocoIndex)
        assertEquals(75, DeskItemCatalog.lookup("keyboard")?.cocoIndex)
        assertEquals(73, DeskItemCatalog.lookup("mouse")?.cocoIndex)
        assertEquals(74, DeskItemCatalog.lookup("remote")?.cocoIndex)

        assertNull(DeskItemCatalog.lookup("chair"))
        assertNull(DeskItemCatalog.lookup("cell phone"))
        assertNull(DeskItemCatalog.lookup("keys"))
        assertNull(DeskItemCatalog.lookup("wallet"))
        assertNull(DeskItemCatalog.lookup("glasses"))
        assertNull(DeskItemCatalog.lookup("pen"))
        assertNull(DeskItemCatalog.lookup("person"))
        assertNull(DeskItemCatalog.lookup("???"))
    }

    @Test
    fun filterRejectsExcludedClassesCountsIgnoredAndAssignsExactThirdZones() {
        val raw = listOf(
            // Excluded high-score detections must never surface in detections list.
            RawDetection("chair", 0.92f, FloatRect(100f, 100f, 500f, 600f)),
            RawDetection("cell phone", 0.88f, FloatRect(200f, 200f, 400f, 500f)),
            RawDetection("person", 0.95f, FloatRect(50f, 50f, 300f, 900f)),
            // Valid desk candidates at boundary centers (299 -> LEFT, 300 -> CENTRE, 600 -> RIGHT).
            RawDetection("bottle", 0.71f, FloatRect(249f, 200f, 349f, 500f)), // center 299 -> LEFT
            RawDetection("cup", 0.64f, FloatRect(250f, 200f, 350f, 500f)), // center 300 -> CENTRE
            RawDetection("book", 0.58f, FloatRect(550f, 200f, 650f, 500f)), // center 600 -> RIGHT
            // Below provisional threshold -> dropped completely (not counted as ignored object).
            RawDetection("laptop", 0.20f, FloatRect(100f, 100f, 500f, 400f)),
        )

        val filtered = DetectionFilter.filter(
            rawDetections = raw,
            geometry = portraitGeometry900,
            frameHealth = FrameHealthStatus.USABLE,
            scoreThreshold = 0.35f,
        )

        assertEquals(3, filtered.ignoredCount)
        assertEquals(3, filtered.detections.size)
        assertEquals("bottle", filtered.detections[0].item.label)
        assertEquals(HorizontalZone.LEFT, filtered.detections[0].zone)
        assertEquals("cup", filtered.detections[1].item.label)
        assertEquals(HorizontalZone.CENTRE, filtered.detections[1].zone)
        assertEquals("book", filtered.detections[2].item.label)
        assertEquals(HorizontalZone.RIGHT, filtered.detections[2].zone)
    }

    @Test
    fun darkOrBlockedFrameInvalidatesAllDetections() {
        val raw = listOf(
            RawDetection("bottle", 0.95f, FloatRect(100f, 100f, 300f, 500f)),
        )
        for (bad in listOf(FrameHealthStatus.TOO_DARK, FrameHealthStatus.UNCLEAR_OR_BLOCKED, FrameHealthStatus.INVALID)) {
            val filtered = DetectionFilter.filter(raw, portraitGeometry900, bad)
            assertTrue("Expected empty detections for $bad", filtered.detections.isEmpty())
            assertEquals(0, filtered.ignoredCount)
        }
    }

    @Test
    fun rawBufferBoxesRotateAndClipIntoVisibleCrop() {
        // Raw 1200x900 landscape frame rotated 90 deg clockwise -> upright 900x1200.
        // Raw crop [0, 0, 1200, 900] with inset top/bottom strips -> upright crop [150, 0, 750, 1200] (width 600).
        val rotatedGeometry = FrameGeometry(
            rawBufferSize = FrameSize(width = 1200, height = 900),
            rawCropRect = IntRect(0, 150, 1200, 750),
            rotationDegrees = 90,
        )
        // Raw box near y=650..750 -> upright x = 900-750..900-650 = 150..250 -> LEFT third of [150,750].
        val rawBox = FloatRect(left = 200f, top = 650f, right = 400f, bottom = 750f)
        val outsideRawBox = FloatRect(left = 200f, top = 800f, right = 400f, bottom = 890f) // upright x=10..100 outside crop

        val filtered = DetectionFilter.filter(
            rawDetections = listOf(
                RawDetection("bottle", 0.77f, rawBox, BoxCoordinateSpace.RAW_BUFFER),
                RawDetection("cup", 0.80f, outsideRawBox, BoxCoordinateSpace.RAW_BUFFER),
            ),
            geometry = rotatedGeometry,
            frameHealth = FrameHealthStatus.USABLE,
        )

        assertEquals(1, filtered.detections.size)
        assertEquals("bottle", filtered.detections[0].item.label)
        assertEquals(HorizontalZone.LEFT, filtered.detections[0].zone)
    }

    @Test
    fun diagnosticCueHandlesDarkUnclearEmptySingleDuplicateAndMultiItem() {
        assertEquals("Waiting for the first camera frame.", DeskItemCatalog.formatDiagnosticCue(null))

        val base = FindDiagnosticSnapshot(
            cameraSessionId = 1L,
            timestampNs = 100L,
            modelName = DeskItemCatalog.MODEL_DISPLAY_NAME,
            scoreThreshold = 0.35f,
            health = FrameHealthStatus.TOO_DARK,
            detections = emptyList(),
            ignoredCount = 0,
            inferenceMs = 0L,
            uprightWidth = 480,
            uprightHeight = 640,
            rotationDegrees = 90,
            cropLeft = 0,
            cropTop = 0,
            cropRight = 480,
            cropBottom = 640,
            framesReceived = 1,
            framesAnalyzed = 1,
            framesReleased = 1,
        )
        assertEquals("Image too dark.", DeskItemCatalog.formatDiagnosticCue(base))
        assertEquals("Image unclear.", DeskItemCatalog.formatDiagnosticCue(base.copy(health = FrameHealthStatus.UNCLEAR_OR_BLOCKED)))
        assertEquals("No supported desk item detected.", DeskItemCatalog.formatDiagnosticCue(base.copy(health = FrameHealthStatus.USABLE)))

        val bottle = DeskItemCatalog.lookup("bottle")!!
        val cup = DeskItemCatalog.lookup("cup")!!
        val twoItems = base.copy(
            health = FrameHealthStatus.USABLE,
            detections = listOf(
                VerifiedDetection(bottle, 0.8f, FloatRect(0f, 0f, 100f, 100f), HorizontalZone.LEFT),
                VerifiedDetection(cup, 0.6f, FloatRect(300f, 0f, 400f, 100f), HorizontalZone.RIGHT),
            ),
        )
        assertEquals("Bottle, left in view. Cup, right in view.", DeskItemCatalog.formatDiagnosticCue(twoItems))

        val duplicateBottles = base.copy(
            health = FrameHealthStatus.USABLE,
            detections = listOf(
                VerifiedDetection(bottle, 0.8f, FloatRect(0f, 0f, 100f, 100f), HorizontalZone.LEFT),
                VerifiedDetection(bottle, 0.7f, FloatRect(300f, 0f, 400f, 100f), HorizontalZone.RIGHT),
            ),
        )
        assertEquals("Multiple bottles in view.", DeskItemCatalog.formatDiagnosticCue(duplicateBottles))
    }

    @Test
    fun filterIgnoresNonFiniteAndOutOfRangeScores() {
        val raw = listOf(
            RawDetection("bottle", Float.NaN, FloatRect(10f, 10f, 200f, 200f)),
            RawDetection("cup", 1.2f, FloatRect(10f, 10f, 200f, 200f)),
            RawDetection("book", 0.50f, FloatRect(Float.POSITIVE_INFINITY, 10f, 200f, 200f)),
        )
        val filtered = DetectionFilter.filter(raw, portraitGeometry900, FrameHealthStatus.USABLE)
        assertTrue(filtered.detections.isEmpty())
        assertEquals(0, filtered.ignoredCount)
    }
}
