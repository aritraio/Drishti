# Run — T01-W02-01 (M0 owner-run T01 passed)

Internal technical check on the Moto Edge 70 Fusion. Keep raw notes outside Git.

- **Date / operator / reviewer:** 2026-12-24 · automated build, unit tests, install, and silent screen smoke check by AI assistant; owner B ran the airplane-mode TalkBack check and confirmed all five follow-up checks worked
- **Task / gate / card / protocol revision:** `W02-B` / `G1` (`Passed`, technical only) / `T01` / current `evaluation/README.md`
- **Evidence type:** Deterministic JVM tests + physical-device install, launch, voice-discovery diagnostic, silent UI-hierarchy smoke check + owner-reported airplane-mode TalkBack and playback, interruption, backgrounding and eyes-off checks (**simulated** fixed speech; no camera, detector, or OCR).
- **Build identity / device / OS / voice:** `dev.drishti.app` `0.1.0-m0` (`versionCode = 1`, debug APK, 29 MB, based on `f0558ac` with uncommitted W01/W02 edits) · Motorola Edge 70 Fusion · Android 17 / API 37 · `DrishtiSpeech` selected offline voice `en-IN` (`com.google.android.tts`)
- **Settings / connectivity:** Portrait-locked (`android:screenOrientation="portrait"`), `android:allowBackup="false"`, zero `INTERNET`/`CAMERA`/`RECORD_AUDIO` permissions in merged manifest. Automated smoke test ran with `airplane_mode_on = 0`; owner subsequently reported testing with **airplane mode ON** and TalkBack active.
- **Case set:** M0 fixed offline simulated sentences (`Find` and `Read` checks); no unverified COCO item buttons exposed (`FIND-1`).

| Check | Observed outcome | Numerator / denominator or units | Status |
| --- | --- | --- | --- |
| Deterministic JVM unit tests (`SessionCoordinatorTest`, `SpeechCoordinatorTest`, `VoicePolicyTest`) | All passed on JDK 17 (`--offline` re-run after fixing 1 test warning; 0 compiler warnings) | 20 / 20 passed | passed |
| Debug APK build & merged manifest privacy check | Built via Gradle 9.1.0 / AGP 9.0.1 / Kotlin 2.3.20 / Compose BOM 2026.03.01; only `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` present; `TTS_SERVICE` query present | 29 MB debug APK | passed |
| Install & cold launch on Moto Edge 70 Fusion | Streamed install succeeded; cold launch `Status: ok`, `TotalTime: 1127 ms`, no `AndroidRuntime:E` crashes | 1 / 1 launch | passed |
| Offline English voice discovery (`en-IN` → `en-US` → `en`) | `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts` (no spoken text logged) | `en-IN` selected | passed |
| Silent screen navigation & UI hierarchy (`Home` → `Find SELECTING` → `Home` → `Read READY` → `Home`) | Large targets (`>= 169 px` height), simulated preview badge visible, expected labels and top-to-bottom order | 3 / 3 screens inspected | passed |
| Airplane-mode cold launch and Home traversal | Owner reported cold launch and TalkBack swipe order worked, with **Find an item** before **Read text** | Owner report | passed |
| Find simulated speech and interruption | Owner reported the fixed sentence played and **Stop** interrupted it immediately, returning to Find (`Selecting`) | Owner report | passed |
| Read simulated speech, Repeat and interruption | Owner reported the fixed sentence played, **Repeat** replayed it, and **Stop** interrupted it immediately, returning to Read (`Ready`). Replay clearing was covered by unit tests | Owner report and JVM tests | passed |
| Backgrounding during active speech | Owner reported app speech stopped when pressing device Home and Drishti returned to its Home screen | Owner report | passed |
| Eyes-off Find and Read with TalkBack | Owner reported starting and stopping both modes worked without looking. No speech overlap or visual dependency was reported | Owner report | passed |
| Optional W02 consented early reviewer session (`early_w02`) | Not contacted (access gap open) | 0 / 0 started | skipped |

## Notes & limitations

- First Gradle attempt used `--offline` and failed because transitive `androidx.navigationevent:navigationevent-android:1.0.0` was missing from cache. Re-running without `--offline` fetched it; subsequent test re-run passed `--offline`.
- `DrishtiSpeech` logged `en-IN` selection twice during the smoke test (`19:06:19` and `19:06:38`), consistent with `onResumeVoiceCheck()` running after a lifecycle stop/start cycle. The owner reported the listening checks worked. The `250 ms` quiet delay is the configured value. The owner supplied a qualitative result without timing measurements.
- `app-debug.apk` is ~29 MB mainly due to Compose/Material3 debug packaging; release shrinking is disabled in M0.
- `libandroidx.graphics.path.so` was packaged unstripped (`stripDebugDebugSymbols` warning); harmless for debug M0. Revisit APK packaging & 16 KB alignment when adding CameraX/MediaPipe/ML Kit in W03/W07.

## Owner checklist for phone retests

1. Confirm Wi-Fi and mobile data are off (**airplane mode ON**) and media/accessibility volume is audible.
2. Turn **TalkBack ON**, swipe **Drishti** away from Recents, and cold-launch **Drishti**.
3. Confirm the Home status banner shows **Offline voice ready (en-IN)** (or another offline `en-*` locale).
4. Swipe right across Home: confirm order is **Drishti** → voice status → **Find an item** → **Read text** → offline note.
5. Double-tap **Find an item** → confirm simulated disclaimer → double-tap **Start simulated item check** → confirm speech starts cleanly with the configured `250 ms` quiet delay and `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`. Swipe through the active controls and note whether TalkBack and app speech remain intelligible.
6. During speech, double-tap **Stop** → confirm immediate silence, screen stays on **Find an item** (`Selecting`), and no stale audio follows.
7. Double-tap **Back to Home** → confirm return to **Home** (`Idle`).
8. Double-tap **Read text** → double-tap **Play simulated sentence** → let it finish once and test **Repeat**. During replay, swipe to **Stop** and activate it mid-sentence. Confirm immediate silence, return to **Read text** (`Ready`), and that the previous sentence cannot be replayed from Ready.
9. Start a fresh simulated sentence, then lock the screen or press device Home while it is speaking. Confirm immediate silence, no stale app speech, and clean **Home** (`Idle`) state on return.
10. From **Home**, run both simulated modes again with eyes off the display. Use TalkBack to start playback, interrupt with **Stop**, confirm the mode's idle state, and return via **Back to Home**. Record any visual dependency, speech overlap or other failure in the table above and update [progress.md](../../progress.md).

Record the run date, installed build, actual voice locale and owner-observed outcome for each pending row. If an attempt misses active speech or a step cannot be checked, record that outcome and repeat the affected check before marking it passed. The `250 ms` delay is a configured value. Record audible overlap as an observation.
