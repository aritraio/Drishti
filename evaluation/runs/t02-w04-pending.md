# Run — T02-W04-01 (W04 partial — physical two-class & permission retest pending)

Internal technical run on the Moto Edge 70 Fusion. Keep raw notes and any photos outside Git.

- **Date / operator / reviewer:** 2026-12-24 · AI assistant (model bundling, manifest hardening, unit tests, 16 KB ELF/ZIP alignment, install, cold launch & detector/voice init check); owner B physical two-class desk detection, denial/recovery, tilt, dark-lens, TalkBack and airplane-mode checks pending (phone keyguard was locked during automated pass); owner A physical Dev/Val still-photo scoring pending.
- **Task / gate / card / protocol revision:** `W04-A` (`Active`, baseline sheet & scorer ready; physical Dev/Val photos pending), `W04-B` (`Verify`), `G2` (`Partial` — awaiting physical T02 two-class + denial-recovery pass on phone) / `T02` (plus `CAM-1`, `CAM-2`, `FIND-1`, `SYS-1`, `DATA-1`, `CTRL-1` checks).
- **Evidence type:** Deterministic JVM tests + APK packaging/alignment/manifest checks + physical install, cold launch, bundled model initialization, and offline voice discovery. **No live two-class detection accuracy, permission-denial retest, inference latency, or Dev/Val still-photo scores recorded yet.**
- **Build identity / device / OS / voice:** `dev.drishti.app` `0.3.0-w04` (`versionCode = 3`, debug APK, `113,806,346` B / `108.5 MiB`, based on `31dba07` with uncommitted W04 edits) · Motorola Edge 70 Fusion · Android 17 / API 37 · `EfficientDet-Lite0 int8` (`4,602,795` B, SHA-256 `0720bf247bd76e6594ea28fa9c6f7c5242be774818997dbbeffc4da460c723bb`) · `com.google.mediapipe:tasks-vision:1.5.0` (CPU delegate, `RunningMode.IMAGE`) · `DrishtiSpeech` selected offline voice `en-IN` (`com.google.android.tts`).
- **Settings / connectivity:** Portrait-locked (`android:screenOrientation="portrait"`), `android:allowBackup="false"`, `CAMERA` permission (`granted=true` preserved from prior install during `adb install -r`). Device state at smoke test: `airplane_mode_on = 0`, `talkback = null`, keyguard `showing = true`.
- **Case set:** Pure-Kotlin W04 `DetectionFilter` / `DeskItemCatalog` tests + W02/W03 camera, session, and speech regression tests + synthetic scorer check for `eval_stills.py`.

| Check | Observed outcome | Numerator / denominator or units | Status |
| --- | --- | --- | --- |
| Bundled model asset integrity (`inspect_tflite.py` + APK `unzip`) | Verified `efficientdet_lite0_int8.tflite` SHA-256 & MD5; bundled uncompressed (`type=0`, `STORED`, `4,602,795` B) with Apache-2.0 `NOTICE.txt` | 1 / 1 asset verified | passed |
| Merged manifest offline hardening | Removed transitive `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `datatransport` and `assetpacks` components. Only `CAMERA` and `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` remain | 0 network/telemetry perms | passed |
| Deterministic JVM unit tests (`DetectionFilterTest` 6, `SessionCoordinatorTest` 12, `CameraPermissionPolicyTest` 3, `DarkFrameGuardTest` 5, `FrameTransformTest` 5, `SpeechCoordinatorTest` 7, `VoicePolicyTest` 5) | Passed on JDK 17 (`--offline` re-run passed in 4 s; 0 failures, 0 errors, 0 skipped; 0 compiler warnings) | 43 / 43 passed | passed |
| `eval_stills.py` syntax & synthetic scorer check | `py_compile` clean; synthetic 8-row CSV verified exact numerators/denominators at `0.35` and `0.50` thresholds (synthetic test only — **not** physical accuracy!) | 8 / 8 synthetic rows checked | passed |
| 16 KB ELF `PT_LOAD` & ZIP alignment | Checked every `.so` inside `app-debug.apk` (including `libmediapipe_tasks_jni.so`, `libLiteRt.so`, `libLiteRtClGlAccelerator.so`, `liblitert_jni.so`, CameraX libs) + `zipalign -c -P 16 -v 4` | 24 / 24 `.so` `>= 16 KB` OK | passed |
| Install, cold launch, detector init & voice discovery on Moto Edge 70 Fusion | Streamed install succeeded (`versionCode=3`, `versionName=0.3.0-w04`); cold launch `Status: ok`, `LaunchState: COLD`, `TotalTime: 1282 ms`; `DrishtiFind` logged `Detector initialized model=EfficientDet-Lite0 int8 threshold=0.35`; `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts`; zero `AndroidRuntime:E` crashes | 1 / 1 launch | passed |
| Live two-class desk detection, excluded `chair`/`cell phone` filter, `Announce current match`, `Repeat`, `Stop` unbind, tilt rotation, dark-lens guard, permission denial recovery, TalkBack traversal & airplane-mode cold launch | Skipped during automated pass because phone keyguard was locked (`showing=true`) and Camera permission remained granted from W03. Owner B runs checklist below | 0 / 9 checks run | skipped |
| W04-A physical Dev/Val desk-item still photos & score report | Pending owner A's collected physical items and stills outside Git ([W04-A baseline](../../docs/w04-a-detector-baseline.md)) | 0 / 0 photos run | skipped |

## Notes & limitations

- Debug APK grew from `33 MB` (W03) to `108.5 MiB` (W04) because `com.google.mediapipe:tasks-vision:1.5.0` bundles `libmediapipe_tasks_jni.so`, `libLiteRt.so`, and `libLiteRtClGlAccelerator.so` across `arm64-v8a`, `armeabi-v7a`, and `x86_64`. `stripDebugDebugSymbols` also noted 7 unstripped debug libraries. Revisit ABI splits / release packaging in W15 (`Q5` / `docs/release.md`).
- `DetectionFilter.DEFAULT_SCORE_THRESHOLD = 0.35f` and `FrameHealthThresholds` remain **provisional Q3 defaults** pending real Dev/Val calibration.
- `DrishtiFind` / `DrishtiCamera` log only scalar counts, inference ms, rotation, and health status — zero pixels, zero excluded class labels, and zero OCR text (`DATA-1`).
- Prior W03-B TalkBack feedback (preview touch click / scrolling from preview) should be re-checked explicitly during step 5 below.
- **No phone serial numbers, camera frames, or recognised text were logged or saved.**

## Owner B checklist (T02 · unlock Moto Edge 70 Fusion first)

1. **Test permission denial recovery (`CAM-1`):** In Android App Info → **Drishti** → Permissions → **Camera** → **Don't allow** (or run `adb shell pm revoke dev.drishti.app android.permission.CAMERA`).
2. **Airplane mode offline cold launch (`SYS-1`):** Enable **airplane mode ON** (Wi-Fi off) and **TalkBack ON**. Force-close and open **Drishti (`0.3.0-w04`)**. Confirm both green Home banners appear: **Offline voice ready (`en-IN`)** and **Offline detector ready (`EfficientDet-Lite0 int8`)**.
3. Tap **Find an item** → deny Camera on prompt → confirm **Camera access needed** with **Retry** / **Back to Home** and **no prompt loop**. Press Home/reopen to verify no auto-prompt. Deny a second time if prompted to confirm **Open app settings** appears; grant Camera in Settings, press Back, and confirm landing in **Find an item** (`Selecting`).
4. Tap **Start live detector check**:
   - Place **two different desk items** (e.g., `bottle` and `cup`, or `book` and `laptop`) in the rear-camera view on a desk. Record which two classes are detected, their approximate scores (`%`), zones (`left` / `centre` / `right`), and inference `ms`.
   - Point at a **`chair`** or a second **`cell phone`** (or a person) and confirm it does **not** appear as a candidate — only `"N other object(s) ignored (outside desk allowlist)."`.
   - Cover the lens or point at a dark space → confirm **`Image too dark.`** or **`Image unclear.`** and detections clear. Uncover → detections return.
   - Tilt the phone 90° → confirm UI stays **portrait-locked**, `rotation` updates, and left/centre/right stays aligned with the visible image.
5. **TalkBack check (`UI-1`, `UI-2`):** Swipe right through **Announce current match**, **Repeat**, **Stop**, and **Back to Home**. Tap **Announce current match** (hear spoken cue offline), tap **Repeat**, then touch the preview area and try two-finger vertical scrolling (note whether any click or scroll snag remains).
6. Tap **Stop** → confirm immediate silence, camera stops, UI lands in **Find an item** (`Selecting`), and **Repeat** is cleared.
7. Tap **Back to Home** → enter **Read text** → confirm upright preview and simulated Read playback/Stop still work cleanly → **Back to Home**.
8. Optional USB log check: `adb logcat -d -s DrishtiCamera DrishtiFind` → confirm `Camera unbound received=N analyzed=M released=N` with **`received == released`** and zero pixel/text/excluded-label leakage.
9. Report results to update [W04-A baseline](../../docs/w04-a-detector-baseline.md) and decide **G2**.

### 2026-12-24 · Owner feedback and retest

Owner reported early steps working through approximately step 3 or 4, then could not scroll to the preview with TalkBack. Exact coverage unconfirmed. G2 remains partial. On the updated build, check preview visibility on entry before scrolling, swipe through Announce, Repeat, Stop and Back to Home during changing detections, then open Detection details for a fixed reading of step 4 values. Close and reopen for fresh values. Verify focus returns, Stop works, Read preview is visible and two-finger scrolling works within overflowing controls or details. Preview itself stays fixed.
