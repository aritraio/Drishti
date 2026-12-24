# Architecture

**Design status** — proposed implementation boundaries for one Kotlin Android application. No runtime components exist yet. Names describe responsibilities, leaving package names and library versions open. See [app layout](app/README.md) and [decisions](decisions.md).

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
| Selecting | Confirm supported item | Reset filter and start Finding |
| Finding | Fresh stable change | Update current cue and request speech. Stay Finding |
| Finding | Miss, stale frame gap or target change | Invalidate position, candidate and pending direction. Continue searching or return to Selecting |
| Ready | Capture | Clear old replay, take one frame and enter Recognising |
| Recognising | Usable result | Order chunks and enter Reading |
| Recognising | Empty result or failure | Explain retry and return Ready |
| Reading | Pause or completion | Pause at a known chunk boundary or enter Finished. Resume from paused chunk. Finished permits Repeat or a new capture |
| Any active state | Stop, exit, background or mode replacement | Invalidate generation first, cancel speech and analysis, clear volatile state and release resources. Return Idle before another task |

Proposed rotation policy resets geometry and streaks, cancels in-flight work and restores a safe selection or capture-ready screen. Never restore text from disk. Recheck permission and voice on resume. Do not automatically start capture after an interruption.

## Find pipeline

1. Check model metadata and label mapping against a controlled still set. Define explicit mappings from verified labels to spoken names. Reject unknown labels and low scores. Record the score threshold and model identity with the run.
2. Attach the exact transform used for this frame. Undo detector input padding or resize as applicable, correct orientation once, and map into the displayed rear-camera crop. Clip boxes to that crop. Discard invalid or invisible boxes. A box in raw sensor coordinates cannot be compared directly to preview width.
3. For visible horizontal bounds L and R and crop origin C with positive width W, compute **x = ((L + R) / 2 − C) / W** in the same units. Apply [FIND-2](specs.md). Test boundaries with an offset crop, portrait and landscape.
4. Proposed duplicate policy chooses the highest eligible score with a deterministic tie break. Reset the streak on ambiguous identity changes. Validate against two similar objects before claiming reliable tracking. There is no persistent object identity across sessions.
5. Count distinct processed frames in time order. A miss resets the streak. A zone change starts at one and invalidates replay of the prior zone. A gap beyond the selected freshness interval resets state even without new frames. Use a timer so a frozen stream cannot leave a valid old cue.
6. On the third match, emit only a new stable cue. During cooldown keep only the latest eligible change and revalidate before speaking. A lost target clears any queued direction. Allow reacquisition after three fresh matches. Tune time limits on validation cases and record them before held-out trials.

## Read pipeline

Use one user-triggered image. Apply orientation once. Run bundled ML Kit Latin recognition locally. Reject unusable captures using a documented, validated quality rule. Preserve recognised spelling and punctuation. Order single-column blocks top to bottom, with left-to-right ordering within a line. Complex layouts, handwriting and translation are outside initial scope.

Keep only the current result in volatile memory. Split at natural boundaries. Track the last confirmed chunk so Pause can interrupt and Resume can restart the interrupted chunk. Proposed Repeat restarts the current notice. New capture, Stop or exit clears the old text. Quality failures yield a short retry prompt. Never send content to an evaluation sink. A separate recogniser adapter can later support another script without changing the speech or permission model.

## Concurrency and recovery

- Serialize state transitions. Keep inference off the UI thread. Prefer one in-flight operation and latest-only backpressure. Never accumulate a backlog of camera frames.
- Assign each request a session generation and sequence number. Accept only current mode, current generation and fresh, ordered results. Tag speech callbacks too. A cancelled operation still owns cleanup even when its output is ignored.
- Release each camera frame exactly once on success, rejection, failure and cancellation. If a library reads asynchronously, retain the lease through completion or copy required pixels before release. Do not close a borrowed image while a consumer still uses it.
- Stop bypasses cooldown and pending inference. Cancel obsolete utterances before starting replacements. Prevent TalkBack duplication by using one announcement source per event. Verify actual focus and interruptions on the phone.
- Treat resource failure as recoverable. If heat or lag grows, lower analysis rate and remeasure. Never substitute cloud processing. Disable only the unavailable branch when the other can work.
- Separate configuration from content. Persist only optional preferences such as speech rate. Use a monotonic clock for durations. Distinguish inference completion, speech request and audible onset in measurements.

## Verification boundaries

Use pure tests for geometry, streaks, cooldown, reading order and scoring. Use fake clocks and delayed adapters for cancellation and out-of-order events. On a physical device verify crop agreement, camera release, permission recovery, voice availability, TalkBack interaction, thermal behaviour and cold offline startup. See [test cards](evaluation/test-cards.md). Revisit this design if evidence requires concurrent modes, persistent content or a change in trust boundary.
