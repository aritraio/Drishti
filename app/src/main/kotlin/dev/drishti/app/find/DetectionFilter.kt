package dev.drishti.app.find

import dev.drishti.app.camera.FrameGeometry
import dev.drishti.app.camera.FrameHealthStatus

/**
 * Pure-Kotlin filter applying camera-health gating, desk-class allowlisting,
 * score thresholding, upright-crop clipping, and exact-third zone assignment
 * (`CAM-2`, `FIND-1`, `FIND-2`, `D18`).
 */
object DetectionFilter {

    /**
     * Provisional Q3 exploration threshold for W04-A/T02 verification.
     * Tune on Dev/Val stills and validation runs before freezing Q3 in W10/W13.
     */
    const val DEFAULT_SCORE_THRESHOLD: Float = 0.35f

    const val MAX_REPORTED_DETECTIONS: Int = 3

    fun filter(
        rawDetections: List<RawDetection>,
        geometry: FrameGeometry,
        frameHealth: FrameHealthStatus,
        scoreThreshold: Float = DEFAULT_SCORE_THRESHOLD,
        maxDetections: Int = MAX_REPORTED_DETECTIONS,
    ): FilteredFrameDetections {
        require(scoreThreshold.isFinite() && scoreThreshold in 0f..1f) {
            "scoreThreshold must be in [0, 1], got $scoreThreshold"
        }
        require(maxDetections > 0) { "maxDetections must be positive, got $maxDetections" }

        // Dark, blocked, or invalid frames invalidate detections cleanly (D18).
        if (frameHealth != FrameHealthStatus.USABLE) {
            return FilteredFrameDetections(detections = emptyList(), ignoredCount = 0)
        }

        val accepted = mutableListOf<VerifiedDetection>()
        var ignored = 0

        for (raw in rawDetections) {
            if (!raw.score.isFinite() || raw.score < scoreThreshold || raw.score > 1f) {
                continue
            }
            val uprightBox = when (raw.coordinateSpace) {
                BoxCoordinateSpace.UPRIGHT_FULL_FRAME -> raw.boundingBox
                BoxCoordinateSpace.RAW_BUFFER -> geometry.rawBoxToUpright(raw.boundingBox)
            } ?: continue
            val clipped = geometry.uprightBoxToVisibleCrop(uprightBox) ?: continue

            val deskItem = DeskItemCatalog.lookup(raw.label)
            if (deskItem == null) {
                ignored++
                continue
            }

            val zone = geometry.zoneForVisibleBox(clipped) ?: continue
            accepted.add(
                VerifiedDetection(
                    item = deskItem,
                    score = raw.score,
                    visibleBox = clipped,
                    zone = zone,
                )
            )
        }

        accepted.sortWith(
            compareByDescending<VerifiedDetection> { it.score }
                .thenBy { it.item.label }
                .thenBy { it.zone.ordinal }
                .thenBy { it.visibleBox.left }
        )

        return FilteredFrameDetections(
            detections = accepted.take(maxDetections),
            ignoredCount = ignored,
        )
    }
}
