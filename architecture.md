# Architecture

**Design status** — proposed implementation boundaries for one single-module **Jetpack Compose** Kotlin Android application ([D17](decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)). No runtime components exist yet. Names describe responsibilities, leaving package names and pinned library versions open. See [app layout](app/README.md) and [decisions](decisions.md).

## System boundary

Development happens in Android Studio on the Mac. Build and setup may require internet to acquire verified dependencies, model assets and phone voices. The installed phone must run both journeys independently. No account, server, remote inference, database, training service or paid GPU is part of the design.

```mermaid
flowchart TD
    U[User and TalkBack] --> UI[Accessible controls and status]
    UI --> S[Session coordinator]
    S --> P[Permission and lifecycle]
    P --> C[Rear CameraX]
    C --> F[Latest frame and geometry]
    F -->|Find stream| D[MediaPipe and EfficientDet-Lite]
    D --> Z[Target filter and zone stability]
    F -->|Read capture| O[Bundled Latin OCR]
    O --> R[Quality and reading order]
    Z --> S
    R --> S
    S --> A[Speech coordinator]
    A --> V[Installed offline voice]
    A -->|Completion or failure| S
    S --> UI
    S -->|Approved metrics only| E[Local evaluation record]
```

Only one recognition branch runs at a time. The coordinator owns mode and session identity. Adapters emit observations. They cannot speak, navigate screens or write trial logs directly.

## Responsibility and data lifetime

| Boundary | Receives | Returns or owns | Lifetime |
| --- | --- | --- | --- |
| UI | Accessible state and available actions | User intent such as Select, Capture, Stop | Screen. Keep focus predictable after every transition |
| Session | Intent, permission, lifecycle and tagged results | Current mode, generation, target, busy state and valid replay | Active task. Discard on exit |
| Camera | Active mode and preview geometry | Frame lease, monotonic timestamp, rotation and crop | Until consumer finishes or copies the required input |
| Detector | Oriented frame and model configuration | Label, score and box in a declared coordinate system | One inference |
| Find policy | Detections, target, geometry and time | Candidate, streak, latest valid zone and change event | One selection and geometry |
| Reader | A single capture and script | Ordered text in memory or retry reason | One request. Retain accepted text only for active playback |
| Speech | Tagged cue or chunk, voice and control events | Current utterance, cursor and completion event | Until cancellation or completion. Release engine at owner teardown |
| Evaluation | Anonymous case ID, structured outcomes and durations | Local trial row | Explicit evaluation only, per [data policy](docs/data.md) |

### Session transitions

| State | Event | Effect and next state |
| --- | --- | --- |
| Idle | Choose task | Check local resources and permission. Enter Selecting for Find or Ready for Read when available |
| Checking | Denied or missing dependency | Show accessible recovery. Retry rechecks prerequisites. Back returns Idle |
| Selecting | Activate verified desk item | Reset filter, start `Finding` immediately (focus alone does nothing) and speak `"Searching for [item]"` |
| Finding | Fresh stable change | Update current cue and request speech. Stay Finding |
| Finding | Dark or blocked image | Announce the issue once, suspend absence feedback, cancel directions and clear streak and replay |
| Finding | Continuous absence | Keep speech silent after initial cue; emit subtle non-speech haptic or tick every ~2 s (respecting mute/TalkBack) |
| Finding | Multiple high-confidence matches in different zones | Warn once per episode. Suspend absence feedback, clear the streak, cancel queued or speaking directions and invalidate replay |
| Finding | Miss, stale frame gap or target change | Invalidate position, candidate and pending direction. Continue searching or return to Selecting |
| Ready | Capture | Clear old replay, take one frame, run dark-frame check and enter Recognising |
| Recognising | Usable result | Split accepted text into sentences, order chunks and enter Reading |
| Recognising | Dark, empty or sparse result, or failure | Explain retry and return Ready |
| Reading | Pause or completion | Pause at a known sentence boundary or enter Finished. Resume restarts the interrupted sentence. Finished permits Repeat (whole notice) or a new capture |
| Any active state | Stop | Invalidate generation first, cancel speech and analysis, clear volatile state and replay, return to safe mode idle (`Selecting` in Find, `Ready` in Read) |
| Any mode or active state | Back/Home, exit, background or mode replacement | Invalidate generation first, cancel speech and analysis, clear volatile state and release resources. Return Idle before another task |

Lock the app UI to **portrait** ([D15](decisions.md#d15--stop-navigation-portrait-lock-and-audio-coordination)) so accidental wrist tilts toward a desk do not reset active work, while CameraX rotation metadata still aligns frame transforms properly. Never restore text from disk. Recheck permission and offline voice availability on resume. Do not automatically start capture after an interruption.

## Find pipeline

1. Check EfficientDet-Lite metadata and label mapping against a controlled still set. Restrict candidates to seated desk/reach COCO classes (`bottle`, `cup`, `book`, `laptop`, plus optional `bowl`, `keyboard`, `mouse`, `remote` backups; no `chair`, no `cell phone`, no non-COCO items — [D12](decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr)). Define explicit mappings from verified labels to spoken names. Reject unknown labels and low scores. Record the score threshold and model identity with the run.
2. Run an image-relative dark/blocked-lens check before updating the streak. On unusable input skip selection, halt absence feedback, reset the streak, clear replay and cancel pending or speaking directions. Announce the image issue once per continuous episode per [FIND-3](specs.md).
3. Attach the exact transform used for this frame using CameraX rotation metadata. Undo detector input padding or resize as applicable, correct orientation once, and map into the displayed rear-camera crop. Clip boxes to that crop. Discard invalid or invisible boxes. A box in raw sensor coordinates cannot be compared directly to preview width.
4. For visible horizontal bounds L and R and crop origin C with positive width W, compute **x = ((L + R) / 2 − C) / W** in the same units. Apply [FIND-2](specs.md). Test boundaries with an offset crop and tilted device metadata.
5. Check conflicting zones before ranking. If high-confidence matches span zones, warn once and skip selection. Otherwise choose the highest eligible score with a deterministic tie break and reset on identity jumps ([D18](decisions.md#d18--find-activation-and-uncertain-scenes)). There is no persistent object identity across sessions.
6. Count distinct processed frames in time order. A miss or dark/blocked frame resets the streak. A zone change starts at one and invalidates replay of the prior zone. A gap beyond the selected freshness interval resets state even without new frames. Use a timer so a frozen stream cannot leave a valid old cue.
7. On the third match, emit only a new stable cue. During cooldown keep only the latest eligible change and revalidate before speaking. Run the ~2 s heartbeat only on a fresh usable stream with no match. Cancel obsolete warnings on state change. Clear unchanged-cue suppression on loss or warning so the same zone can be announced again. Allow reacquisition after three fresh matches. Tune time limits and thresholds on validation cases (Q3) and record them before held-out trials.
8. During explicit RQ1 evaluation runs, feed the identical timestamped in-memory detection stream simultaneously into the active policy and the shadow policy (1-frame vs. 3-frame) so policy errors are paired without storing frames ([D16](decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)).

## Read pipeline

Use one user-triggered image with a dark-frame check right at capture. Apply orientation once. Run **bundled** ML Kit Latin recognition (`com.google.mlkit:text-recognition`, not unbundled Play Services) locally. Scope strictly to plain single-column printed English notices; tables, multi-column flyers, handwriting and decorative letterheads are explicitly out of scope ([D14](decisions.md#d14--read-scope-quality-gate-and-sentence-playback)). Reject unusable captures using a documented deterministic rule (dark frame, minimum character count, plus optional mean confidence only if exposed by the pinned ML Kit version). Preserve recognised spelling and punctuation. Order single-column blocks top to bottom, with left-to-right ordering within a line. Translation is outside scope.

Keep only the current result in volatile memory. Split accepted text into sentences so Pause interrupts cleanly and Resume restarts the interrupted sentence. Repeat restarts the whole notice. New capture, Stop, Back/Home or exit clears the old text. Quality failures yield a short retry prompt. Never send content to an evaluation sink. A separate recogniser adapter may later support Hindi or Bengali as post-MVP spikes without changing the speech or permission model.

## Concurrency and recovery

- Serialize state transitions. Keep inference off the UI thread. Prefer one in-flight operation and latest-only backpressure. Never accumulate a backlog of camera frames.
- Assign each request a session generation and sequence number. Accept only current mode, current generation and fresh, ordered results. Tag speech callbacks too. A cancelled operation still owns cleanup even when its output is ignored.
- Release each camera frame exactly once on success, rejection, failure and cancellation. If a library reads asynchronously, retain the lease through completion or copy required pixels before release. Do not close a borrowed image while a consumer still uses it.
- App `TextToSpeech` owns all recognition output (preferring installed offline `en-IN` with fallback to `en-US`/`en` — [D17](decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)) while TalkBack handles UI navigation, coordinated via audio focus and a brief quiet delay after focus announcements ([D15](decisions.md#d15--stop-navigation-portrait-lock-and-audio-coordination)). Stop bypasses cooldown and pending inference. Cancel obsolete utterances before starting replacements. Verify actual focus, haptics and interruptions on the phone.
- Treat resource failure as recoverable. If heat or lag grows, switch to the lighter EfficientDet-Lite0 setting or lower analysis rate and remeasure. Never substitute cloud processing. Disable only the unavailable branch when the other can work.
- Separate configuration from content. Persist only optional preferences such as speech rate. Use a monotonic clock for durations and `UtteranceProgressListener.onStart()` as the automated latency proxy in evaluation runs (with a one-time stopwatch sanity check for speaker lag — [D16](decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)).

## Verification boundaries

Use pure tests for geometry, dark-frame guards, streaks, multi-zone warnings, shadow-policy pairing, cooldown, sentence splitting, reading order and scoring. Use fake clocks and delayed adapters for cancellation and out-of-order events. On a physical device verify crop agreement, portrait lock + CameraX tilt metadata, camera release, permission recovery, offline `en-IN`/`en-US` voice availability, TalkBack/audio-focus coexistence, absence heartbeat, thermal behaviour across Lite0 vs. Lite2 and cold offline startup. See [test cards](evaluation/test-cards.md). Revisit this design if evidence requires concurrent modes, persistent content or a change in trust boundary.
