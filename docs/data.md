# Data and asset handling

## Default behavior

Camera pixels, text, boxes and speech content remain in memory for the active task only. Do not save screenshots, raw notices, model input dumps, transcripts, audio, identities or private paths in logs, reports, Git or AI prompts. Use synthetic examples when debugging. Review exception messages and diagnostics as well as ordinary output.

## Local evaluation records

Use a local, access-controlled location outside the checkout. Enable recording only for planned trials. Keep the run configuration in a [run note](templates/run.md). Suggested fields follow.

| Field | Allowed value |
| --- | --- |
| trial_id | Anonymous case code without initials or participant mapping |
| mode, condition | Find or Read, lighting band, orientation and script when relevant |
| expected | Verified class and zone, absent, or an anonymous notice reference ID |
| prediction | Class and zone, no cue, retry, failure or numeric edit counts. Never recognised text |
| latency_ms | Measured duration or missing with reason |
| success, error | Outcome flag and controlled failure category |

Keep separate usability observations limited to anonymous task codes, completion category, attempts, retries, duration, help, barrier categories and Stop or recovery outcomes. Never retain spoken answers. Set who can access material, retention end date and deletion owner before collection. Agree on participation, support, expenses, withdrawal and recording permissions before a session. Consent to a task does not itself authorize recording or redistribution.

### Shadow-evaluation event log (RQ1 only)

To compare 1-frame and 3-frame Find policies on identical live inputs without saving frames or clips ([D16](../decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)), explicit evaluation runs may write anonymous per-frame event rows strictly to the local access-controlled location outside Git:

| Field | Allowed value |
| --- | --- |
| trial_id, mono_ms | Anonymous case code and monotonic timestamp in milliseconds |
| present, zone, score | Boolean target detection, `left`/`centre`/`right`/`none`, numeric score |
| dark_or_blocked, multi_zone | Boolean camera-health and multi-zone duplicate flags |
| policy_1f, policy_3f | State and emit flags (plus `onStart()` offset ms when active) — never pixels, box dumps, paths or recognised text |

No routine app recording or clip storage is enabled. All 10 practice and 20 unseen printed notices are authored as **synthetic campus-style** text with zero personal data or third-party flyers ([D17](../decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)), allowing a tiny approved demo fixture to ship safely in Git. Publish only reviewed aggregates or safe synthetic examples. If sensitive material appears, stop sharing it, remove it from pending changes and alert the project owner for remediation.

## Asset register

Before adding any model, language pack, example or dependency, record the following in a reviewed entry. Note explicitly that ML Kit Latin OCR must be the **bundled** artifact (`com.google.mlkit:text-recognition`), not the unbundled Play Services download ([D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr)).

### Recorded entries

| Asset / dependency | Status | Source & version | Size / integrity | Licence & redistribution | Runtime / notes |
| --- | --- | --- | --- | --- | --- |
| CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-compose`) | Added in W03-B | Google Maven `androidx.camera:*:1.6.2` | AARs via Gradle (not stored in Git) | Apache-2.0 (`camera-core` also includes BSD-3-Clause `libyuv`) | Rear camera `Preview` + `ImageAnalysis` (`STRATEGY_KEEP_ONLY_LATEST`); `minSdk >= 23` (project uses `28`). Offline Gradle verification recorded in W03 run note |
| `efficientdet_lite0` (`int8`, v1) | Bundled in W04-B (`app/src/main/assets/models/efficientdet_lite0_int8.tflite` + `NOTICE.txt`, uncompressed via `noCompress += "tflite"`) | `storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite0/int8/1/efficientdet_lite0.tflite` | `4,602,795` B · SHA-256 `0720bf247bd76e6594ea28fa9c6f7c5242be774818997dbbeffc4da460c723bb` · MD5 `cebf64af6c35e5abd734494685064842` | Apache-2.0 (upstream MediaPipe model card; `ModelMetadata.license` omitted inside `.tflite`; attribution in `NOTICE.txt`). Trained on COCO 2017 (no COCO images redistributed) | `UINT8 [1, 320, 320, 3]`, 90-slot / 80-class `labels.txt`. Active CPU/XNNPACK detector in W04-B (`docs/w04-a-detector-baseline.md`) |
| MediaPipe Tasks Vision (`tasks-vision`, transitive `tasks-core`, `litert`, `litert-gpu`) | Added in W04-B | Google Maven `com.google.mediapipe:tasks-vision:1.5.0` | AARs via Gradle (not stored in Git); debug APK `108.5 MiB` (3 ABIs) | Apache-2.0 | `ObjectDetector` (`RunningMode.IMAGE`, `Delegate.CPU`). Transitive `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE*`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `datatransport` & `assetpacks` components removed in `AndroidManifest.xml`. `24/24` `.so` verified `>= 16 KB` `PT_LOAD` + `zipalign` |
| `efficientdet_lite0` (`float16`, v1) | Inspected only (W03-A; not bundled) | `storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite0/float16/1/efficientdet_lite0.tflite` | `7,254,339` B · SHA-256 `4b59100025bea1235a84c1038879a6cccc9f6c49f5e41144e91e74d99e780993` · MD5 `8df894b732bb95a58e0271b93dc65896` | Apache-2.0 (upstream MediaPipe model card) | `FLOAT32 [1, 320, 320, 3]`, backup if `int8` underperforms |
| `efficientdet_lite2` (`int8`, v1) | Inspected only (W03-A; not bundled) | `storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite2/int8/1/efficientdet_lite2.tflite` | `7,515,971` B · SHA-256 `b3f50554cb0ea559e90328845f7d9ba4d13c8bff372914d24e06bc8bb72fa896` · MD5 `b90c344ebbc67eec4e088ea3ca9cd4bf` | Apache-2.0 (upstream MediaPipe model card) | `UINT8 [1, 448, 448, 3]`, W11–W12 comparison vs. Lite0 (`Q5`) |

- Name, purpose, upstream source, version, file size and integrity identifier where available.
- Licence, redistribution permission, attribution text and whether bundled or installed separately.
- Compatible runtime, label map or script, required preprocessing and offline setup check.
- For evaluation materials record origin, permission scope, case groups, split, exclusions, label reviewer and known limitations without personal data.

If redistribution is unclear, keep the asset out of Git and the distributable package pending resolution. Use a cleared substitute or document permitted local acquisition. Verify that the resulting offline setup is reproducible.
