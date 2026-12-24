# Run — T02-W03-01 (W03 partial — owner follow-up recorded)

Internal technical run on the Moto Edge 70 Fusion. Keep raw notes outside Git.

- **Date / operator / reviewer:** 2026-12-24 · AI assistant (build, unit tests, APK alignment, install, cold launch & log check); owner B physical permission-denial, rear-preview, tilt, dark-lens and TalkBack checks pending (phone was locked during ADB smoke test)
- **Task / gate / card / protocol revision:** `W03-A` (digital metadata/rights complete; physical Dev/Val stills pending), `W03-B` (`Verify`), `G2` (`Pending`, awaiting W04 two-class detector + T02 physical run) / `T02` (plus `CAM-1`, `CAM-2`, `UI-1`, `CTRL-1` checks)
- **Evidence type:** Deterministic JVM tests + APK packaging/alignment checks + physical install/cold-launch/voice-discovery smoke check. **No live camera preview, permission dialog, two-class detection, or physical still-photo scores recorded yet.**
- **Build identity / device / OS / voice:** `dev.drishti.app` `0.2.0-w03` (`versionCode = 2`, debug APK, 33 MB, based on `3ab6da6` with uncommitted W03 edits) · Motorola Edge 70 Fusion · Android 17 / API 37 · `DrishtiSpeech` selected offline voice `en-IN` (`com.google.android.tts`) · CameraX `1.6.2` (no `.tflite` model bundled yet)
- **Settings / connectivity:** Portrait-locked (`android:screenOrientation="portrait"`), `android:allowBackup="false"`, `android.permission.CAMERA` (`granted=false` after `pm clear`), zero `INTERNET`/`RECORD_AUDIO` permissions in merged manifest. Device state at install: `airplane_mode_on = 0`, `talkback = null`, keyguard `showing = true`.
- **Case set:** Pure-Kotlin W03 camera geometry/guard/permission tests + W02/W03 session & speech regression tests.

| Check | Observed outcome | Numerator / denominator or units | Status |
| --- | --- | --- | --- |
| W03-A EfficientDet-Lite metadata, checksums & COCO label map (`inspect_tflite.py`) | Inspected `efficientdet_lite0` (`int8` & `float16`) and `efficientdet_lite2` (`int8`) downloaded outside Git. MD5s matched GCS ETags; identical 90-slot / 80-class `labels.txt`; all 8 desk/reach candidates present; `chair`/`cell phone` flagged excluded; non-COCO items absent. `ModelMetadata.license` omitted inside binary; Apache-2.0 confirmed from upstream MediaPipe distribution | 3 / 3 variants inspected | passed |
| W03-A Dev/Val physical desk-item still photos | Pending A's collected physical items and phone photos (kept outside Git) | 0 / 0 photos run | skipped |
| Deterministic JVM unit tests (`CameraPermissionPolicyTest`, `DarkFrameGuardTest`, `FrameTransformTest`, `SessionCoordinatorTest`, `SpeechCoordinatorTest`, `VoicePolicyTest`) | Passed on JDK 17 (`--offline` re-run passed in 4 s; 0 failures, 0 errors, 0 skipped) | 35 / 35 passed | passed |
| Debug APK build, merged manifest & 16 KB `zipalign` check | Built via Gradle `9.1.0` / AGP `9.0.1` / Kotlin `2.3.20` / Compose BOM `2026.03.01` / CameraX `1.6.2`. `CAMERA` present; zero `INTERNET`/`RECORD_AUDIO`. `zipalign -c -P 16 -v 4` reported `Verification successful` for all 12 `.so` files (including CameraX native libs across 4 ABIs) | 33 MB debug APK, 12 / 12 `.so` OK | passed |
| Install, cold launch & offline voice discovery on Moto Edge 70 Fusion | Streamed install succeeded (`versionCode=2`, `versionName=0.2.0-w03`); `am start -W` returned `Status: ok`, `LaunchState: COLD`, `TotalTime: 1214 ms`; zero `AndroidRuntime:E` crashes; `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts` | 1 / 1 launch | passed |
| Interactive permission denial (`DENIED_CAN_RETRY` + `DENIED_PERMANENTLY`), Settings return, rear preview, tilt rotation metadata, dark/covered lens guard, frame release log & TalkBack | Skipped during automated pass because phone keyguard was locked (`mWakefulness=Dozing`, `showing=true`). Must be run unlocked by owner B (checklist below) | 0 / 6 checks run | skipped |

## Notes & limitations

**Owner B follow-up.** B reported that the camera preview and permission flow seemed to work and that buttons activated. B found TalkBack frustrating and reported pressing more than once to activate controls. The control, gesture sequence and focus behavior were unspecified. This is an internal observation. The exact permission sequence, preview geometry and tilt, dark/covered-lens response, TalkBack traversal and activation, and camera cleanup remain individually unverified.

**TalkBack scroll follow-up.** B reported that scrolling to buttons below the visible area did not work with TalkBack enabled. An updated W03 debug build places the task controls before the camera preview in Find and Read. It built offline with 35 passing JVM tests and installed on the Moto Edge 70 Fusion. Retest on the phone with TalkBack enabled: swipe right through the controls until **Stop**, then double-tap once. Check **Back to Home** in Find and during Read playback. Check two-finger vertical scrolling wherever the layout still extends beyond the screen. Device accessibility results remain pending.

**Owner retest and preview touch follow-up.** B reported that the TalkBack scroll change seemed to work. B then reported a small click when touching the preview and difficulty scrolling from that area. The W03 camera use cases are preview and in-memory analysis, with no still-capture action. The updated build explicitly hides the decorative preview from accessibility and places Find frame status above it. The build passed 35 JVM tests and installed on the Moto. The source of the audible click and on-device behavior of the updated preview remain unverified. Retest by touching the preview and swiping up with two fingers from the preview on an overflowing screen. Check for a click, focus changes and scrolling.

**Owner verdict on the updated build.** B reported testing the build, said the other features worked, and considered it a pass overall. The preview click and individual checklist outcomes were unspecified in this follow-up. G2 remains pending for the Week 4 two-class detector check.

- `stripDebugDebugSymbols` logged that `libandroidx.graphics.path.so`, `libimage_processing_util_jni.so`, and `libsurface_util_jni.so` were packaged unstripped (debug packaging only).
- `zipalign -c -P 16 -v 4` checks ZIP-level 16 KB alignment; re-verify ELF `LOAD` segment alignment and packaging again in W04-B when `com.google.mediapipe:tasks-vision` adds native JNI libraries.
- `FrameHealthThresholds` (`minMeanLuma = 28.0`, `minBlockedLumaStdDev = 5.5`, `maxLowTextureMeanLuma = 90.0`) are **provisional Q3 defaults** awaiting real Moto Edge 70 Fusion calibration across dim rooms, covered lenses, and bright white paper.
- `DrishtiApp` uses `clearAndSetSemantics { hideFromAccessibility() }` to keep the decorative preview out of TalkBack focus. Verify traversal and touch exploration on the phone.
- **No phone serial numbers, camera frames, or recognised text were logged or saved.**

## Owner B checklist (unlock Moto Edge 70 Fusion first)

1. Confirm **Drishti** (`0.2.0-w03`) is installed with Camera permission currently **denied** (fresh state).
2. Enable **TalkBack** (and optionally **airplane mode ON** to verify offline launch too).
3. Tap **Find an item** → when the system Camera prompt appears, tap **Don't allow**. Confirm Drishti shows **Camera access needed** / **Permission required** with **Retry** and **Back to Home**, with **no repeated dialog loop**.
4. Press Home, reopen Drishti → confirm it stays on **Camera access needed** without auto-prompting.
5. Tap **Retry** → tap **Don't allow** again (Android permanent denial). Confirm UI switches to **Permission blocked** with **Open app settings** and **Back to Home**.
6. Tap **Open app settings** → grant **Camera** → press Back to return to Drishti. Confirm it lands directly in **Find an item** (`Selecting`), with camera still off until you start preview.
7. Tap **Start camera preview check**:
   - Confirm rear camera preview appears upright and fills the portrait `3:4` frame.
   - Check the status card updates with upright dimensions, `rotation` degrees (tilt the phone 90° and verify UI stays portrait-locked while `rotation` updates and preview stays usable!), and `frames X/X released`.
   - Cover the lens with a finger or point at a dark space → confirm status changes to **`Image too dark.`** or **`Image unclear.`**; uncover → returns to **`Image lighting usable`**.
   - Swipe TalkBack right across the screen → confirm TalkBack skips the preview box and reaches **Repeat**, **Stop**, and **Back to Home** cleanly.
   - Tap **Stop** → confirm speech stops immediately, UI returns to **Find an item** (`Selecting`), and camera turns off.
8. Tap **Back to Home**, then tap **Read text** → confirm upright rear preview appears, **Play simulated sentence** and **Stop** still work, and **Back to Home** returns Home cleanly with camera off.
9. Over USB (optional), verify `adb logcat -d -s DrishtiCamera` shows `Camera unbound received=N analyzed=M released=N` with **`received == released`** and zero pixel/text data.
