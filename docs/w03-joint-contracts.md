# W03 Joint contract · Frame transform, dark-frame guard & camera ownership

**Status:** Pure Kotlin contracts and JVM tests implemented in W03 (`app/src/main/kotlin/dev/drishti/app/camera/`). **Pending A+B joint human review** alongside [W01 joint review](w01-joint-review.md) and W04-A detector integration.

Implements the Week 3 dependency in [plan.md](../plan.md): *"Agree on frame transform, dark-frame guard and ownership."*

## 1. Frame transform contract (`FrameTransform.kt`)

### Coordinate chain (never compare raw sensor boxes directly to preview width)

1. CameraX supplies `ImageProxy` with:
   - Raw buffer size: `(rawW, rawH)` (`imageProxy.width`, `imageProxy.height`).
   - Visible crop in **raw buffer coordinates**: `imageProxy.cropRect` (`rawCropRect`), populated by CameraX `UseCaseGroup` + `ViewPort` (`FILL_CENTER`) matching the rear portrait-locked `CameraXViewfinder` aspect ratio.
   - Clockwise rotation needed to make the buffer upright relative to the target display/device orientation: `rotationDegrees = imageProxy.imageInfo.rotationDegrees` (`0`, `90`, `180`, or `270`).
2. `FrameGeometry` rotates `(rawW, rawH)` and `rawCropRect` clockwise by `rotationDegrees` to produce:
   - `uprightBufferSize` (width/height swapped for `90°` and `270°`).
   - `uprightCropRect` clamped to `[0, uprightBufferSize]`.
3. Every detector box must declare its frame space:
   - If the detector outputs **upright full-frame** coordinates (e.g., MediaPipe with `ImageProcessingOptions.rotationDegrees`), pass directly to `uprightBoxToVisibleCrop(box)`.
   - If a detector ever outputs **raw sensor** coordinates, call `rawBoxToUpright(rawBox)` first.
4. `uprightBoxToVisibleCrop(box)` clips the box against `uprightCropRect`, returning `null` if invalid or empty.
5. `normalizedCenterXInVisibleCrop(box)` computes:
   `x = ((clipped.left + clipped.right) / 2 - crop.left) / (crop.right - crop.left)`
6. `zoneForVisibleBox(box)` uses exact cross-multiplied thirds against `crop.left..crop.right` (no IEEE-754 float boundary drift):
   - `3 * (centerX - crop.left) < cropWidth` → `LEFT`
   - `3 * (centerX - crop.left) < 2 * cropWidth` → `CENTRE`
   - else → `RIGHT`
   - Matches [specs.md](../specs.md) example: for width `900` starting at `0`, centres `299 → LEFT`, `300 → CENTRE`, `599 → CENTRE`, `600 → RIGHT`.

*(Boundary check note: `CameraXViewfinder` uses `ContentScale.Crop` to match `ViewPort.FILL_CENTER`. Double-check physical box-to-preview alignment directly on the Moto Edge 70 Fusion during W04-B/T03.)*

## 2. Dark / blocked-lens guard contract (`DarkFrameGuard.kt`)

- Operates directly on the Y (luma) plane of `YUV_420_888` **in memory**, subsampling up to `24 × 24` (`576`) points inside `rawCropRect` (zero pixel copy, zero storage, zero logging of image data).
- Computes unsigned mean luma (`0..255`) and population standard deviation (`lumaStdDev`) strictly over the visible crop region.
- **Provisional Q3 thresholds (uncalibrated — tune on real phone captures in W04–W09):**
  - `INVALID`: empty/zero-size crop, non-positive strides, or zero valid samples.
  - `TOO_DARK`: `meanLuma < 28.0` → Find warning: `"Image too dark."` (`FIND-3`).
  - `UNCLEAR_OR_BLOCKED`: `lumaStdDev < 5.5 && meanLuma <= 90.0` → Find warning: `"Image unclear."` (`FIND-3`).
    - *Why the `meanLuma <= 90.0` ceiling?* A well-lit plain white sheet or blank wall has high mean luma (~180–230) and low variance; capping blocked-lens detection at `<= 90.0` avoids falsely calling bright blank surfaces "blocked lens" (Read blank pages are handled by OCR sparsity in `READ-2`).
  - `USABLE`: otherwise.
- **Episode rule (W05–W06):** On `TOO_DARK` / `UNCLEAR_OR_BLOCKED`, Find halts the ~2 s absence tick, invalidates streak and replay, cancels pending direction cues, and emits one warning per continuous episode (`D18`).

## 3. Frame ownership & lifecycle contract (`camera/` boundary)

- **One owner per frame:** `RearCameraController` receives each `ImageProxy` on a single dedicated background analysis executor (`STRATEGY_KEEP_ONLY_LATEST`, depth 1, zero backlog queue).
- **Exact-once release:** Every `ImageProxy` is wrapped in `try { ... } finally { imageProxy.close() }`, incrementing `framesReleased` even on invalid planes, exceptions, or stale generation. When W04 adds MediaPipe or W07 adds OCR, any async consumer must either copy required pixels into its own buffer before `finally` closes `ImageProxy`, or take explicit ownership of closing it.
- **No pixel/text leaks:** `RearCameraController` emits only `FrameHealthSnapshot` (scalar `generation`, `timestampNs`, upright dimensions, `rotationDegrees`, crop rect, `FrameHealthStatus`, `framesAnalyzed`, `framesReleased`). Never logs image pixels, buffers, or OCR text (`DATA-1`).
- **Lifecycle binding (`CAM-2`):**
  - `IDLE` (Home), `CHECKING` (permission recovery), and `SELECTING` (Find idle after `Stop`): **camera unbound, zero analysis**.
  - `FINDING` (Find active preview check; detector added in W04-B): rear `Preview` + `ImageAnalysis` bound to `LifecycleOwner` inside a single `UseCaseGroup` with `ViewPort`.
  - `READY` (Read ready for capture; OCR added in W07-B): rear `Preview` only (analysis off; single-shot capture arrives in W07).
  - Background (`onStop`), `Stop`, and `Back to Home`: increment session generation **before** unbinding camera & cancelling speech so late callbacks are ignored cleanly.
- **UI orientation:** Activity remains **portrait-locked** (`android:screenOrientation="portrait"` — `D15`). `targetRotation` is kept aligned to the device orientation via `OrientationEventListener` while the phone tilts, so `imageInfo.rotationDegrees` stays accurate without resetting the UI or session.
