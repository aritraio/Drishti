# W01-B · Environment & device inventory, Q1 proposals, focus sketch and voice check plan

**Status:** Mac CLI and connected Moto Edge 70 Fusion inventoried on 2026-12-24. The project owner heard the Settings speech preview in airplane mode. App voice selection and TalkBack traversal await T01. Q1 proposals await joint confirmation.

---

## 1. Mac development environment summary

See [docs/setup.md](setup.md) for exact paths, versions, and shell commands.

- **Verified present:** Apple M4 / 16 GiB RAM / macOS 27.0.1 (`arm64`), 145 GiB free, `git` 2.56.1, `python3` 3.9.6, Homebrew 7.0.22, `openjdk@17` (`17.0.21.1+0`), `android-commandlinetools` (`cmdline-tools/latest`), `android` CLI (`1.1.17205650`), `platform-tools` (`adb` `37.0.3`), `platforms;android-36`, `build-tools;36.0.0`, accepted SDK licenses, and cached Gradle `9.1.0` / AGP `9.0.1` / Kotlin `2.2.10` & `2.3.20` / Compose BOM `2026.03.01`.
- **Pending gaps:**
  1. `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are not yet set in `~/.zprofile` / `~/.zshrc` (so `/usr/bin/java` fails without explicit env vars).
  2. Android Studio GUI is not installed (optional if team uses headless CLI builds + existing editor).
  3. CameraX, MediaPipe Tasks Vision, and ML Kit bundled OCR are not cached yet (intentional until W02–W07).
  4. The Moto Edge 70 Fusion responded over USB/ADB.

---

## 2. Moto Edge 70 Fusion inventory (USB/ADB, 2026-12-24)

> Do **not** fill any row from online spec sheets. Capture actual values from the team's physical phone using the commands in [docs/setup.md](setup.md#moto-edge-70-fusion-inspection-steps-w01-b). Keep serial numbers, IMEIs, accounts, and personal screenshots out of Git.

| Field | Observed value | Check method |
| --- | --- | --- |
| Manufacturer / exact model | Motorola Edge 70 Fusion | `getprop ro.product.manufacturer`, `ro.product.model` |
| Android release / API level | Android 17 / API 37 | `getprop ro.build.version.release`, `ro.build.version.sdk` |
| Security patch level | 2026-11-01 | `getprop ro.build.version.security_patch` |
| CPU ABI / kernel page size | `arm64-v8a` / 4,096 bytes | `getprop ro.product.cpu.abi`, `getconf PAGE_SIZE` |
| RAM (total / typical available) | 11,723,228 kB total / 6,458,756 kB available at inspection | `/proc/meminfo` |
| Free internal storage (`/data`) | 160 GiB available at inspection | `df -h /data` |
| TalkBack / Accessibility Suite version | `17.2.0.1032531236` (`60254042`). Accessibility services were off at inspection | `dumpsys package com.google.android.marvin.talkback` |
| Default & installed TTS engines | Google TTS (`com.google.android.tts`) listed. Explicit default setting unset | `settings get secure tts_default_synth` + `query-services` |
| Offline `en-IN` voice installed? | Yes — app diagnostic reported offline `en-IN` selected (`com.google.android.tts`). Audible airplane-mode app playback awaits T01 | `DrishtiSpeech` logcat + pending T01 |
| Offline `en-US` / `en` fallback installed? | Not needed while `en-IN` is selected; fallback logic unit-tested | Phone TTS settings / `VoicePolicyTest` |
| Rear camera IDs & Camera2 level | HAL IDs 0 and 2 report rear-facing and hardware level 3. CameraX selection awaits T02 | `dumpsys media.camera` |
| Airplane-mode toggle verified? | Off during ADB inspection. Owner confirmed audible Settings preview in airplane mode | Manual phone check |
| Secondary test phone available? | *Pending* | Team inventory (optional for G8) |

---

## 3. Open Q1 items — Proposed values for joint sign-off

These are **proposals** (not finalized in [decisions.md](../decisions.md) until A+B confirm in [joint review](w01-joint-review.md)).

| Q1 item | Proposed choice | Rationale & alternatives |
| --- | --- | --- |
| `applicationId` & root namespace | `dev.drishti.app` | Avoids implying official university IT ownership (`edu.brainware.*`) unless department approves; clean, short, zero personal name. Alternative: `edu.brainware.drishti` only with faculty permission. |
| `minSdk` | **`28` (Android 9.0)** | Official MediaPipe Object Detector Android setup lists `minSdk 28` or higher as a requirement. API 28 also provides `AudioFocusRequest` (26+), `VibrationEffect` (26+), and reliable CameraX support across modern secondary phones. (Confirm against actual Maven POM when pinning in W02/W03.) |
| `compileSdk` / `targetSdk` | **`36` (Android 16)** | Uses the installed API 36 SDK. Verify the API 36 build on the Android 17 test phone. Check native library compatibility when adding ML dependencies. |
| Build toolchain | **Gradle `9.1.0` + AGP `9.0.1` + JDK `17` + Jetpack Compose** | Already cached locally on the Mac, minimizing download friction. **Risk to check in W02-B:** AGP 9.0 enforces built-in Kotlin changes and newer plugin rules — verify clean compilation with Compose + MediaPipe + ML Kit before locking; if a third-party plugin conflicts, fall back cleanly to the latest AGP `8.x` line. |
| Candidate Camera / ML dependencies (verify at pin time, **do NOT add in W01**) | CameraX `1.6.x` (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`); MediaPipe `com.google.mediapipe:tasks-vision` (`>= 0.10.26` or current stable `1.x` for 16 KB page-size support!); bundled ML Kit `com.google.mlkit:text-recognition:16.0.1` (NOT `play-services-mlkit-text-recognition`) | The target phone uses 4 KB pages. For 16 KB devices, check APK packaging alignment with `zipalign` and ELF segment alignment separately during W03/W07 builds and verify whether ML Kit v2 exposes per-element confidence scores in W07-A ([D14](../decisions.md#d14--read-scope-quality-gate-and-sentence-playback)). |
| Build environment | Headless CLI (`./gradlew`) + editor (Android Studio optional) | In W02-B, set the JDK and SDK for the session, generate the wrapper using the cached Gradle distribution if usable, then verify `./gradlew --version` and `./gradlew assembleDebug`. |

---

## 4. Portrait-locked UI & TalkBack focus traversal sketch

All screens lock orientation to **portrait** (`android:screenOrientation="portrait"` — [D15](../decisions.md#d15--stop-navigation-portrait-lock-and-audio-coordination)), while CameraX keeps `targetRotation` / `ImageProxy.imageInfo.rotationDegrees` accurate when the user tilts the phone toward a desk.

**Global accessibility rules (`UI-1`, `UI-2`):**
- Touch targets: minimum **48 × 48 dp**; primary task/action buttons target **64–72 dp** height with clear vertical spacing.
- Visible focus highlight + non-colour state indicators (text labels + icons + optional haptics).
- Predictable top-to-bottom TalkBack swipe order; no floating overlays that steal focus.
- **No** `liveRegion = Assertive` spam on rapid Find frames or heartbeat ticks; app `TextToSpeech` owns recognition output (`USAGE_ASSISTANCE_ACCESSIBILITY` / `AUDIOFOCUS_GAIN_TRANSIENT` or ducking test — verify on physical phone in T01/T05!).
- **Stop** always lands in the mode's safe idle state (`Selecting` in Find, `Ready` in Read); explicit **Back to Home** returns to `Idle`.

### Screen-by-screen traversal order (numbered = TalkBack swipe right order)

| Session state | Focus order | Control semantics & behavior |
| --- | --- | --- |
| **`Idle` (Home)** | 1. Heading: `"Drishti"`<br>2. Optional banner: missing offline English voice / error + `Retry` (only when unavailable)<br>3. Primary button: **`Find an item`**<br>4. Primary button: **`Read text`** | Heading marked `heading()`. Buttons disabled with clear explanation if required offline English voice is missing (`SYS-1`). Brief offline status text: `"Works offline after setup. Image directions only."` |
| **`Checking` (Permission / resource recovery)** | 1. Heading: `"Camera access needed"` (or missing resource title)<br>2. Plain explanation text<br>3. **`Retry`** (or **`Open settings`** if permanently denied)<br>4. **`Back to Home`** | Never loops permission prompts (`CAM-1`). Rechecks on resume after Settings return. |
| **`Selecting` (Find item picker)** | 1. Heading: `"Find an item. Choose one object."`<br>2. Stacked button: **`Bottle`**<br>3. Stacked button: **`Cup`**<br>4. Stacked button: **`Book`**<br>5. Stacked button: **`Laptop`** *(only classes verified in W03–W04!)*<br>6. **`Back to Home`** | **Single accessible activation starts searching immediately** and speaks `"Searching for [item]"`. Focusing an item alone **never** starts Find (`FIND-1`, `D18`). Backup items added only if validated. |
| **`Finding` (Active Find)** | 1. Heading / status text: `"Searching for Bottle"` (concise current state)<br>2. Decorative camera preview (`clearAndSetSemantics {}` / non-focusable so TalkBack skips it)<br>3. **`Repeat`** (replays last valid cue only; silent/disabled if none)<br>4. **`Stop`** (stops search & audio immediately → **`Selecting`**)<br>5. **`Back to Home`** (stops & releases camera → **`Idle`**) | Absence heartbeat (~2 s non-speech haptic/tick) respects mute & TalkBack. Dark/blocked or multi-zone warnings spoken once per episode; clear replay. No vertical aiming cues (`SAFE-1`). |
| **`Ready` (Read idle)** | 1. Heading: `"Read text. Hold a single-column notice in view."`<br>2. Non-focusable camera preview<br>3. Primary button: **`Capture`**<br>4. **`Back to Home`** | One activation starts one OCR capture (`READ-1`). Last retry message shown here if prior capture was dark/blank/sparse. |
| **`Recognising` (Read busy)** | 1. Status: `"Reading text"`<br>2. **`Capture`** (disabled / duplicate taps ignored)<br>3. **`Stop`** (cancels pending OCR → **`Ready`**)<br>4. **`Back to Home`** (cancels & releases → **`Idle`**) | Prevents stacked OCR requests. Late OCR callback after Stop/Back is ignored via generation ID. |
| **`Reading` / `Finished` (Read playback)** | 1. Status: `"Reading sentence X of Y"` (or `"Finished reading"` — **do not** put whole notice text into a live region)<br>2. **`Pause`** / **`Resume`** (in `Reading`; Resume restarts interrupted sentence)<br>3. **`Repeat`** (restarts whole notice)<br>4. **`Capture`** (enabled in `Finished`, or clearly labeled `"Read another notice"`)<br>5. **`Stop`** (stops speech, clears replay → **`Ready`**)<br>6. **`Back to Home`** (clears all volatile text, releases → **`Idle`**) | `Reading` never persists text on disk. Blank/dark recapture immediately invalidates prior `Repeat` buffer (`READ-2`). |

*(Note: Verify actual Compose focus traversal, initial focus placement on state transitions, and TalkBack announcement ordering directly on the Moto Edge 70 Fusion in W02-B / T01. Revisit Compose semantics if any focus trap or jump occurs.)*

---

## 5. Offline English voice check plan (`en-IN` → `en-US` → `en`, T01 prep)

**Execution status** — The project owner reported hearing the sample after tapping **Play** in Android Text-to-speech output. The project owner confirmed airplane mode was on during playback and turned it off before taking the screenshot. Settings shows Google as the preferred engine and **Use system language**. The exact voice locale is unrecorded. W02 T01 still needs an in-app offline speech, focus and Stop check.

### Target selection rule (`SYS-1`, `D17`)

When initializing `TextToSpeech` in W02-B:
1. Query `tts.voices` after `OnInitListener.onInit(TextToSpeech.SUCCESS)`.
2. Filter to voices where:
   - `voice.isNetworkConnectionRequired == false`
   - `voice.features` does **not** contain `TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED`
   - `voice.locale.language == "en"`
3. Select in priority order (stable tie-break by default/quality, avoiding network-only voices):
   1. `en-IN` (English — India)
   2. `en-US` (English — United States)
   3. Any remaining offline `en-*` / `en` voice (log locale code only in diagnostics, never text)
4. If no offline English voice passes step 2:
   - Mark offline speech **unavailable**.
   - Show an accessible setup message explaining which offline English voice pack is missing and pointing to system TTS Settings, plus a **Retry** button.
   - Disable speech-dependent actions rather than falling back to a network voice (`SYS-1`).

### Audio-focus & TalkBack coordination checks for T01 (physical phone)

1. Before enabling airplane mode: confirm at least `en-IN` (preferred) or `en-US` voice pack is downloaded in system TTS Settings.
2. Enable **airplane mode** (confirm Wi-Fi and mobile data are off).
3. Turn on **TalkBack** and run the W02 fixed-sentence shell.
4. Test **quiet delay + audio focus** with two candidates and record actual behavior on Moto Edge 70 Fusion:
   - Does `AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY` + `AUDIOFOCUS_GAIN_TRANSIENT` vs. `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` interrupt or duck TalkBack cleanly?
   - Does a brief quiet delay (e.g., 150–300 ms after focus/tap events) prevent TalkBack's `"button, double-tap to activate"` echo from colliding with app speech?
   - Does pressing **Stop** call `tts.stop()` and release audio focus immediately with zero trailing words?
5. Record the selected locale code, engine package name, observed latency impression, and any overlap inside a T01 [run note](templates/run.md).
