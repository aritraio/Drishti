package dev.drishti.app.find

import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.camera.HorizontalZone

/**
 * Verified COCO label map inspected from `efficientdet_lite0_int8.tflite` in W03-A (`Q2`, `D12`, `FIND-1`).
 *
 * Explicitly excludes:
 * - `chair` (COCO index 61): room furniture, not a seated desk/reach item.
 * - `cell phone` (COCO index 76): awkward because the user holds the phone.
 * - All non-COCO items (`keys`, `wallet`, `glasses`, `pens`) and unrelated classes (`person`, etc.).
 *
 * Note: Membership here means the label exists in the inspected model's `labels.txt`.
 * Physical Dev/Val reliability on the Moto Edge 70 Fusion is recorded separately in W04-A/T02
 * before W05 exposes item-finding selector buttons.
 */
object DeskItemCatalog {

    const val MODEL_DISPLAY_NAME: String = "EfficientDet-Lite0 int8"
    const val MODEL_ASSET_PATH: String = "models/efficientdet_lite0_int8.tflite"

    val PRIMARY_CANDIDATES: List<DeskItemClass> = listOf(
        DeskItemClass(label = "bottle", cocoIndex = 43, tier = ItemTier.PRIMARY, spokenSingular = "Bottle", spokenPlural = "bottles"),
        DeskItemClass(label = "cup", cocoIndex = 46, tier = ItemTier.PRIMARY, spokenSingular = "Cup", spokenPlural = "cups"),
        DeskItemClass(label = "book", cocoIndex = 83, tier = ItemTier.PRIMARY, spokenSingular = "Book", spokenPlural = "books"),
        DeskItemClass(label = "laptop", cocoIndex = 72, tier = ItemTier.PRIMARY, spokenSingular = "Laptop", spokenPlural = "laptops"),
    )

    val BACKUP_CANDIDATES: List<DeskItemClass> = listOf(
        DeskItemClass(label = "bowl", cocoIndex = 50, tier = ItemTier.BACKUP, spokenSingular = "Bowl", spokenPlural = "bowls"),
        DeskItemClass(label = "keyboard", cocoIndex = 75, tier = ItemTier.BACKUP, spokenSingular = "Keyboard", spokenPlural = "keyboards"),
        DeskItemClass(label = "mouse", cocoIndex = 73, tier = ItemTier.BACKUP, spokenSingular = "Mouse", spokenPlural = "mice"),
        DeskItemClass(label = "remote", cocoIndex = 74, tier = ItemTier.BACKUP, spokenSingular = "Remote", spokenPlural = "remotes"),
    )

    val ALL_CANDIDATES: List<DeskItemClass> = PRIMARY_CANDIDATES + BACKUP_CANDIDATES

    val EXPLICIT_EXCLUSIONS: Set<String> = setOf("chair", "cell phone")

    private val byNormalizedLabel: Map<String, DeskItemClass> =
        ALL_CANDIDATES.associateBy { it.label }

    fun lookup(rawLabel: String): DeskItemClass? {
        val normalized = rawLabel.trim().lowercase()
        if (normalized.isEmpty() || normalized in EXPLICIT_EXCLUSIONS) return null
        return byNormalizedLabel[normalized]
    }

    fun zoneSpokenWord(zone: HorizontalZone): String = when (zone) {
        HorizontalZone.LEFT -> "left"
        HorizontalZone.CENTRE -> "centre"
        HorizontalZone.RIGHT -> "right"
    }

    /**
     * Produces a short, SAFE-1-compliant spoken summary for W04 T02 on-demand check.
     * Contains image-relative zones only — no movement instructions, distance, or safety claims.
     */
    fun formatDiagnosticCue(snapshot: FindDiagnosticSnapshot?): String {
        if (snapshot == null) {
            return "Waiting for the first camera frame."
        }
        return when (snapshot.health) {
            FrameHealthStatus.TOO_DARK -> "Image too dark."
            FrameHealthStatus.UNCLEAR_OR_BLOCKED -> "Image unclear."
            FrameHealthStatus.INVALID -> "Camera frame unavailable."
            FrameHealthStatus.USABLE -> {
                if (snapshot.detections.isEmpty()) {
                    "No supported desk item detected."
                } else {
                    val distinctByItem = LinkedHashMap<String, MutableList<VerifiedDetection>>()
                    for (d in snapshot.detections) {
                        distinctByItem.getOrPut(d.item.label) { mutableListOf() }.add(d)
                    }
                    val clauses = distinctByItem.values.take(2).map { group ->
                        val distinctZones = group.map { it.zone }.distinct()
                        val item = group.first().item
                        if (distinctZones.size > 1) {
                            "Multiple ${item.spokenPlural} in view."
                        } else {
                            "${item.spokenSingular}, ${zoneSpokenWord(distinctZones.first())} in view."
                        }
                    }
                    clauses.joinToString(" ")
                }
            }
        }
    }
}
