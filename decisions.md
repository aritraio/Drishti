# Decision record

**Brief** means the choice comes from [Drishti.md](Drishti.md). **Proposed** means a working design assumption awaiting review. **Open** means selection depends on future evidence. None of these statuses implies that a library or device has been tested.

| ID | Status | Choice and rationale | Cost or revisit trigger |
| --- | --- | --- | --- |
| D01 | Brief | Kotlin Android app, local processing and installed offline speech. Protect camera content and permit airplane-mode use. | Setup must supply assets and voices. Missing resources require recovery |
| D02 | Brief | Rear CameraX and lifecycle-bound latest-frame analysis. Timely cues matter more than processing every frame. | Frame drops affect stability delay. Measure under load |
| D03 | Brief | Start with compact EfficientDet-Lite and MediaPipe Object Detector. Inspect metadata and labels before promising items. Refined by [D12](#d12--desk-item-scope-detector-family-and-bundled-ocr). | Narrow unsupported classes. Avoid switching families or training |
| D04 | Brief | Use thirds of the visible image and three matching frames. Compare with immediate speech. Refined by [D13](#d13--find-ux-absence-heartbeat-camera-health-and-duplicates) and [D16](#d16--dual-policy-shadow-evaluation-and-latency-measurement). | Stability can increase latency. Preserve the baseline for comparison |
| D05 | Brief | Bundle Latin ML Kit OCR first. Hindi follows core testing. Bengali requires separate Tesseract and voice validation. Refined by [D12](#d12--desk-item-scope-detector-family-and-bundled-ocr) and [D14](#d14--read-scope-quality-gate-and-sentence-playback). | English-only core M2–M3; Hindi and Bengali strictly post-MVP spikes |
| D06 | Brief | In-memory frames and anonymous evaluation fields. No camera or recognised content in routine storage. Refined by [D16](#d16--dual-policy-shadow-evaluation-and-latency-measurement). | Reproduction relies on shadow traces, synthetic fixtures or fresh tests |
| D07 | Proposed | Start with one app module, small adapters and pure policies. Two owners can integrate through simple contracts. Confirmed with Jetpack Compose in [D17](#d17--ui-toolkit-voice-locale-and-synthetic-notices). | Split modules only if build or ownership friction is demonstrated |
| D08 | Superseded | Original proposal: one active task with generation-tagged callbacks; Stop returns idle; rotation resets transient work. Superseded on Stop destination and orientation handling by [D15](#d15--stop-navigation-portrait-lock-and-audio-coordination). | Portrait lock removes accidental wrist-tilt resets; Stop keeps mode context |
| D09 | Agreed | Restart the interrupted sentence chunk on Resume and the whole notice on Repeat. Refined by [D14](#d14--read-scope-quality-gate-and-sentence-playback). | May repeat part of a sentence. Check comprehension and frustration |
| D10 | Agreed | Highest eligible score for duplicates, reset on ambiguous switches. Extended with multi-zone warning in [D13](#d13--find-ux-absence-heartbeat-camera-health-and-duplicates). | Repeated similar items can cause jumps. Validate before enabling |
| D11 | Proposed | Use the first directional cue for trial correctness. Count absent trials separately. Paired evaluation and timing refined in [D16](#d16--dual-policy-shadow-evaluation-and-latency-measurement). | Also report time to first correct cue after mistakes. Freeze protocol before testing |

## Open register

| ID | Owner and deadline | Decision input | Output |
| --- | --- | --- | --- |
| Q1 | B before first build | Partially resolved by [D17](#d17--ui-toolkit-voice-locale-and-synthetic-notices) (Jetpack Compose, single module, English voice preference). W02-B implemented with proposed defaults (`dev.drishti.app`, `minSdk = 28`, `compileSdk`/`targetSdk = 36`, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`); offline `en-IN` voice confirmed installed (`com.google.android.tts`). Human A+B sign-off in [joint review](docs/w01-joint-review.md) remains open | Confirmed app ID, `minSdk`, pinned toolchain, dependency versions and T01 offline check |
| Q2 | A by G2 | W03-A inspected `efficientdet_lite0` (`int8`/`float16`) and `efficientdet_lite2` (`int8`) metadata, hashes, Apache-2.0 upstream rights, and 90-slot / 80-class `labels.txt` ([W03-A](docs/w03-a-detector-inspection.md)). W04-B bundled `efficientdet_lite0_int8.tflite` + `NOTICE.txt` with `tasks-vision:1.5.0` (CPU/XNNPACK, offline manifest hardened — [T02-W04-01](evaluation/runs/t02-w04-pending.md)). Physical Dev/Val still-photo scores and two selected viable desk classes remain open ([W04-A](docs/w04-a-detector-baseline.md)) | Model identity and supported item list |
| Q3 | A+B by G5 | Score distributions, jitter, stale gaps, repeated cues, dark/blocked thresholds, multi-zone threshold and sparse-page heuristic (including whether pinned ML Kit v2 exposes confidence) | Confidence, freshness, cooldown, dark-frame, tie and OCR quality rules |
| Q4 | A+B before held-out runs | Partially resolved by [D16](#d16--dual-policy-shadow-evaluation-and-latency-measurement) and [D17](#d17--ui-toolkit-voice-locale-and-synthetic-notices) (shadow eval, `UtteranceProgressListener.onStart()` + stopwatch check, synthetic campus-style notices). Still open: trial mix, retention end date, access/deletion owner and consent wording | Frozen protocol, stop rules, data retention and evidence location |
| Q5 | B by G6 | Heat, lag, speech delay and failure rates comparing EfficientDet-Lite0 vs. Lite2 (and/or analysis rate if needed) | Selected model size / processing rate |
| Q6 | A+B before enabling each script | English default resolved by [D17](#d17--ui-toolkit-voice-locale-and-synthetic-notices) (`en-IN` → `en-US`/`en`). Hindi and Bengali deferred to post-MVP spikes ([D12](#d12--desk-item-scope-detector-family-and-bundled-ocr)) | Include or defer each language with reason |

## Dated resolution entries

### D12 · Desk-item scope, detector family and bundled OCR

- **Date / owner** — 2026-12-24 · A+B (design review). Refines D03, D05, Q2 and Q6.
- **Context** — [Drishti.md](Drishti.md) frames Find around "a familiar item on a desk" yet lists `chair` alongside `bottle`, `cup` and `book`. Non-COCO items (keys, wallet, glasses, pens) are absent from standard EfficientDet-Lite labels, and `cell phone` is awkward because the user holds the phone. Brainware University is in West Bengal, while the two-person core budget is ~256 hours total.
- **Alternatives considered** — keeping `chair` for room-level targets; evaluating YOLO-nano/SSD-MobileNet or transfer learning if Lite0 struggles; committing to Hindi and/or Bengali inside the core M2–M3 evaluation.
- **Decision** — Treat Find and Read as equal M2 co-pillars for a controlled offline academic prototype targeting totally blind TalkBack users (honest technical-only baseline, optional volunteer sessions). Use realistic seated desk/reach COCO classes (`bottle`, `cup`, `book`, `laptop`, plus optional `bowl`, `keyboard`, `mouse`, `remote` backups); drop `chair`, avoid `cell phone`, and exclude non-COCO items (`keys`, `wallet`, `glasses`, `pens`). Stay strictly on MediaPipe EfficientDet-Lite (comparing Lite0 vs. Lite2 in W11–W12; narrow classes/thresholds rather than switching families or training) and **bundled** ML Kit Latin OCR (`com.google.mlkit:text-recognition`, not unbundled Play Services). Keep M2–M3 English-only; Hindi (ML Kit Devanagari) and Bengali (Tesseract) are strictly post-MVP spikes.
- **Consequences / revisit** — Keeps build and offline APK reproducible with zero network downloads. Revisit only after a documented W04/W12 baseline failure warrants a separate scope decision.

### D13 · Find UX, absence heartbeat, camera health and duplicates

- **Date / owner** — 2026-12-24 · A+B (design review). Refines D04, D10 and Q3. See [D18](#d18--find-activation-and-uncertain-scenes) for current activation, warning and selection rules.
- **Context** — For a totally blind user panning a phone over a desk, silence on absence feels frozen, a dark/blocked lens yields misleading misses, and two identical items in different zones silently flip under pure highest-score selection.
- **Alternatives considered** — strict silence on absence; periodic `"Not in view"` speech; tap-to-scan Find; vertical cues or explicit aiming prompts (`"aim lower"`); announcing every occupied zone without a primary pick.
- **Decision** — Present verified items as large vertically stacked buttons; 1 tap selects the item and immediately starts searching with `"Searching for [item]"`. During continuous absence keep speech silent after that initial cue and emit a gentle non-speech haptic or subtle tick roughly every 2 s (respecting mute/TalkBack). Keep strictly 3 horizontal zones (`left`, `centre`, `right`) plus an image-relative dark/blocked-lens check (no vertical or movement instructions); dark/blocked frames invalidate streaks and replay. Retain D10 (highest score wins, reset streak on jump) and add a `"Multiple [items] in view"` warning when two high-confidence boxes occupy different zones.
- **Consequences / revisit** — Trades a slightly higher accidental-start risk (mitigated by immediate `Stop`) for fewer TalkBack taps, and keeps SAFE-1 strict while surfacing blocked-lens states. Tune heartbeat/dark/multi-zone thresholds in Q3 and verify non-confusion with TalkBack haptics in T01/T03.

### D14 · Read scope, quality gate and sentence playback

- **Date / owner** — 2026-12-24 · A+B (design review). Refines D05, D09 and Q3.
- **Context** — Single-column top-to-bottom sorting scrambles tables and multi-column flyers, and blind single-shot captures can hit covered lenses or blank frames.
- **Alternatives considered** — pre-capture text-presence polling; two-column splitting heuristics in W07–W08; whole-notice playback without Pause/Resume; sentence Back/Forward stepping.
- **Decision** — Keep single-shot capture (one frame owner) with a dark-frame check at capture. Scope Read strictly to plain single-column printed English notices; treat tables, multi-column flyers, handwriting and decorative letterheads as explicitly out of scope and document observed failures. Use a deterministic rejection heuristic (dark frame, minimum character count, plus optional mean confidence only if exposed by the pinned ML Kit Text Recognition v2 version). Split accepted text into sentences so Pause/Resume works cleanly (Resume restarts the interrupted sentence); Repeat restarts the whole notice.
- **Consequences / revisit** — Simpler, lower-heat Read path with explicit failure boundaries. Check confidence-field availability when pinning ML Kit in W07-A.

### D15 · Stop navigation, portrait lock and audio coordination

- **Date / owner** — 2026-12-24 · B (design review). Supersedes D08 on Stop destination and orientation reset.
- **Context** — Returning all the way to Home on `Stop` forces repetitive TalkBack navigation during a task. Dynamic portrait↔landscape rotation resets Find/Read during accidental wrist tilts toward a desk. Simultaneous TalkBack and app `TextToSpeech` causes overlapping speech.
- **Alternatives considered** — keeping `Stop` → Home (`Idle`); context-sensitive `Stop` (Find → Home, Read → Ready); dynamic rotation with D08 reset or seamless live re-layout; routing all Find cues or all output through TalkBack announcements.
- **Decision** — `Stop` immediately cancels speech/inference and clears replay, landing in the active mode's safe idle state (`Selecting` in Find, `Ready` in Read); an explicit `Back`/`Home` control returns to `Idle` Home. Lock the app UI to **portrait** while still applying CameraX rotation metadata properly when the device tilts. App `TextToSpeech` owns all recognition output (enabling Pause/Resume/Stop/chunking) while TalkBack stays for UI navigation, coordinated via audio focus and a brief quiet delay after UI focus announcements. Keep backgrounding/task-switch cancellation from D08.
- **Consequences / revisit** — Updates `CTRL-1`, `CAM-2`, `UI-1`/`UI-2` and `T05`/`T06`. Confirm TalkBack + audio focus coexistence directly on the target phone in T01/T05; revisit portrait lock only if real usability evidence requires landscape.

### D16 · Dual-policy shadow evaluation and latency measurement

- **Date / owner** — 2026-12-24 · A+B (design review). Refines D04, D06, D11 and Q4.
- **Context** — `docs/data.md` forbids routine saved frames/clips, while `evaluation/README.md` requires comparing immediate (1-frame) and 3-frame policies on identical inputs. Manual stopwatch timing introduces ~200–300 ms human jitter.
- **Alternatives considered** — storing local inanimate video clips for offline replay; unpaired sequential live passes; external stopwatch/video timing only; summary-only trial rows with no per-frame trace.
- **Decision** — Run **dual-policy in-memory shadow evaluation**: the live detector feeds the identical timestamped detection stream to both the 1-frame and 3-frame policies simultaneously in memory. Permit anonymous per-frame shadow-eval event logs (monotonic ms, trial ID, target present/absent, zone/none, score, dark/blocked flag, multi-zone flag, 1-frame/3-frame state and emit flags — zero pixels, text or personal paths) strictly outside Git during explicit evaluation runs. Run separate live passes to measure audible latency. Use `UtteranceProgressListener.onStart()` as the automated latency proxy, validated once with a stopwatch sanity check for speaker lag (disclosing the proxy limitation in reports).
- **Consequences / revisit** — Resolves the privacy-vs-pairing tension without storing images or clips. Still requires exact live model/threshold freeze before held-out scoring; changes to the detector itself still require fresh live runs.

### D17 · UI toolkit, voice locale and synthetic notices

- **Date / owner** — 2026-12-24 · A+B (design review). Partially resolves Q1, Q4 and Q6.
- **Context** — Setting up the Android project needs a UI toolkit choice, a predictable offline English voice policy, and privacy-safe notice text for development, evaluation and the shareable demo fixture.
- **Alternatives considered** — XML Views + ViewBinding; waiting until W01-B to choose toolkit; preferring `en-US`/`en-GB` first or system default locale; keeping all 20 unseen notices strictly outside Git.
- **Decision** — Use **Jetpack Compose** inside the single `app/` module (verifying TalkBack focus traversal on the physical phone in W02). Prefer an installed offline `en-IN` TTS voice with automatic fallback to `en-US`/`en` (showing an accessible setup warning and disabling speech-dependent actions if no offline English voice exists). Author all 10 practice and 20 unseen notices as **synthetic campus-style** plain text with zero personal data or third-party flyers so a tiny approved demo fixture can safely live in Git.
- **Consequences / revisit** — Leaves hardware OS/TalkBack inventory, Android Studio/SDK path, application ID, `minSdk` and pinned library versions open under Q1. Revisit Compose focus behavior only if W02 physical TalkBack checks reveal an unresolved framework bug.

### D18 · Find activation and uncertain scenes

- **Date and scope** — 2026-12-24. B owns activation and cancellation. A owns detection rules. Refines D10 and D13 following the [alignment check](progress.md#s02--pre-week-1-alignment-check).
- **Decision** — One accessible activation starts Find. Focus alone never starts it. A poor image takes priority over conflicting zones, which take priority over choosing a direction. Give one warning per continuous episode and clear any old direction. Highest score breaks ties only within one zone. Require fresh evidence on recovery.
- **Reason and verification** — Picking the strongest of two zones can make the cue jump. Silence can make an unusable image sound like an empty desk. Test both with [T03 and T05](evaluation/test-cards.md) before tuning thresholds in Q3. No device evidence yet.

### D19 · Early feedback and absent trials

- **Date and scope** — 2026-12-24. A owns scoring and B owns interaction checks. Refines D11 and Q4 following the [alignment check](progress.md#s02--pre-week-1-alignment-check).
- **Decision** — Offer optional early reviews in weeks 2 and 8 to catch barriers before week 14. Score independent completion separately from recognition. Propose at most one affected trial out of ten absent cases for the live three-frame policy. Keep raw counts because one case changes the rate by ten percentage points.
- **Review** — A and B confirm the [protocol](evaluation/README.md) before freezing Q4. Report missed targets and unavailable reviews. Neither proposed targets nor internal tests establish usefulness for TalkBack users.

For each subsequent resolution append a dated entry above with ID, owner, context, alternatives, evidence link, decision, consequences and revisit condition. Link superseding entries instead of silently replacing history. Propagate changed requirements to the relevant cards and tracker.

## Starting references from the brief

Check these against the versions selected during implementation. [MediaPipe Android detector](https://ai.google.dev/edge/mediapipe/solutions/vision/object_detector/android) · [ML Kit Android OCR](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) · [Script support](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages) · [Tesseract language data](https://github.com/tesseract-ocr/tessdata_fast) · [Android speech](https://developer.android.com/reference/android/speech/tts/TextToSpeech).

### W04-B · Camera layout correction (2026-12-24)

The owner reported TalkBack scrolling blocked access to the preview. For UI-2, reserve a visible, non-focusable preview with aspect-preserving fit. Allow the controls to scroll independently on smaller displays. Keep changing measurements in a user-requested snapshot so TalkBack can read stable values. Verify preview alignment and traversal on the Moto.
