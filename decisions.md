# Decision record

**Brief** means the choice comes from [Drishti.md](Drishti.md). **Proposed** means a working design assumption awaiting review. **Open** means selection depends on future evidence. None of these statuses implies that a library or device has been tested.

| ID | Status | Choice and rationale | Cost or revisit trigger |
| --- | --- | --- | --- |
| D01 | Brief | Kotlin Android app, local processing and installed offline speech. Protect camera content and permit airplane-mode use. | Setup must supply assets and voices. Missing resources require recovery |
| D02 | Brief | Rear CameraX and lifecycle-bound latest-frame analysis. Timely cues matter more than processing every frame. | Frame drops affect stability delay. Measure under load |
| D03 | Brief | Start with compact EfficientDet-Lite and MediaPipe Object Detector. Inspect metadata and labels before promising items. | Narrow unsupported classes. Consider training only after identifying a measured gap |
| D04 | Brief | Use thirds of the visible image and three matching frames. Compare with immediate speech. | Stability can increase latency. Preserve the baseline for comparison |
| D05 | Brief | Bundle Latin ML Kit OCR first. Hindi follows core testing. Bengali requires separate Tesseract and voice validation. | Larger packages and more testing per script |
| D06 | Brief | In-memory frames and anonymous evaluation fields. No camera or recognised content in routine storage. | Reproduction requires approved fixtures or fresh tests |
| D07 | Proposed | Start with one app module, small adapters and pure policies. Two owners can integrate through simple contracts. | Split modules only if build or ownership friction is demonstrated |
| D08 | Proposed | One active task with generation-tagged callbacks. Stop returns idle. Rotation resets transient work. | Interrupted users may need to recapture. Review in usability trials |
| D09 | Proposed | Restart the interrupted chunk on Resume and the whole notice on Repeat. | May repeat a few words. Check comprehension and frustration |
| D10 | Proposed | Highest eligible score for duplicates, reset on ambiguous switches. | Repeated similar items can cause jumps. Validate before enabling |
| D11 | Proposed | Use the first directional cue for trial correctness. Count absent trials separately. | Also report time to first correct cue after mistakes. Freeze protocol before testing |

## Open register

| ID | Owner and deadline | Decision input | Output |
| --- | --- | --- | --- |
| Q1 | B before first build | Phone OS, installed tools, supported SDKs and project naming | App ID, UI toolkit, pinned toolchain, dependency versions and verified setup |
| Q2 | A by G2 | Actual asset metadata, licence, file size and still-image results | Model identity and supported item list |
| Q3 | A+B by G5 | Score distributions, jitter, stale gaps, repeated cues and sparse pages | Confidence, freshness, cooldown, tie and OCR quality rules |
| Q4 | A+B before held-out runs | Trial mix, timing method, reference conventions and consent arrangements | Frozen protocol, stop rules, data retention and evidence location |
| Q5 | B by G6 | Heat, lag, speech delay and failure rates across two settings | Selected processing rate or input size |
| Q6 | A+B before enabling each script | Local voice, recogniser, packaging rights and script-specific error review | Include or defer each language with reason |

For each resolution append a dated entry with ID, owner, context, alternatives, evidence link, decision, consequences and revisit condition. Link superseding entries instead of silently replacing history. Propagate changed requirements to the relevant cards and tracker.

## Starting references from the brief

Check these against the versions selected during implementation. [MediaPipe Android detector](https://ai.google.dev/edge/mediapipe/solutions/vision/object_detector/android) · [ML Kit Android OCR](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) · [Script support](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages) · [Tesseract language data](https://github.com/tesseract-ocr/tessdata_fast) · [Android speech](https://developer.android.com/reference/android/speech/tts/TextToSpeech).
