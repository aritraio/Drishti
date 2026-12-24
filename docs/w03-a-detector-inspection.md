# W03-A · EfficientDet-Lite metadata, rights, COCO label map & still-photo runner

**Status:** Digital metadata, hash, licence, and label-map inspection completed on 2026-12-24 using official Google MediaPipe `.tflite` downloads stored in a temporary scratch directory outside Git. **Model weights are NOT bundled into `app/src/main/assets/` yet** (pending A+B review and W04-B detector integration). **Still-photo evaluation on the team's physical Dev/Val desk items awaits A's collected items/photos.**

Use with [data rules](data.md#asset-register), [D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr), [specs](../specs.md), [Q2](../decisions.md#open-register), and [W02-A checklist](w02-a-checklist.md).

## 1. Inspected artifacts (exact measurements)

Reproduce anytime without touching Git using [inspect_tflite.py](../evaluation/scripts/inspect_tflite.py):

```bash
python3 evaluation/scripts/inspect_tflite.py <path-to-model>.tflite
```

| Model variant | Source URL | Exact bytes | MD5 (matches GCS ETag) | SHA-256 | Input tensor | Output tensors | Metadata / converter |
| --- | --- | ---: | --- | --- | --- | --- | --- |
| `efficientdet_lite0` (`int8`, v1) | `https://storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite0/int8/1/efficientdet_lite0.tflite` | `4,602,795` (~4.39 MiB) | `cebf64af6c35e5abd734494685064842` | `0720bf247bd76e6594ea28fa9c6f7c5242be774818997dbbeffc4da460c723bb` | `serving_default_images:0` `UINT8 [1, 320, 320, 3]` (`scale=0.0078125`, `zp=127`) | `score`: `FLOAT32 [1, 19206, 90]`<br>`location`: `FLOAT32 [1, 19206, 4]` | `ObjectDetector` v1, `TFLITE_METADATA` `M001` (`min_parser_version=1.5.0`), converter `2.13.0`, `min_runtime=1.14.0` |
| `efficientdet_lite0` (`float16`, v1) | `https://storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite0/float16/1/efficientdet_lite0.tflite` | `7,254,339` (~6.92 MiB) | `8df894b732bb95a58e0271b93dc65896` | `4b59100025bea1235a84c1038879a6cccc9f6c49f5e41144e91e74d99e780993` | `serving_default_images:0` `FLOAT32 [1, 320, 320, 3]` | `score`: `FLOAT32 [1, 19206, 90]`<br>`location`: `FLOAT32 [1, 19206, 4]` | Same metadata (`reduced_precision_support=fp16accfp32`), `min_runtime=1.15.0` |
| `efficientdet_lite2` (`int8`, v1) | `https://storage.googleapis.com/mediapipe-models/object_detector/efficientdet_lite2/int8/1/efficientdet_lite2.tflite` | `7,515,971` (~7.17 MiB) | `b90c344ebbc67eec4e088ea3ca9cd4bf` | `b3f50554cb0ea559e90328845f7d9ba4d13c8bff372914d24e06bc8bb72fa896` | `serving_default_images:0` `UINT8 [1, 448, 448, 3]` (`scale=0.0078125`, `zp=127`) | `score`: `FLOAT32 [1, 37629, 90]`<br>`location`: `FLOAT32 [1, 37629, 4]` | `ObjectDetector` v1, `TFLITE_METADATA` `M001` (`min_parser_version=1.5.0`), converter `2.13.0`, `min_runtime=1.14.0` |

*Last-modified header on all three GCS objects:* `Thu, 27 Apr 2023 22:53:31–38 GMT`.

### Note on embedded metadata & licence / rights

- **Embedded FlatBuffer (`M001`):** `name = "ObjectDetector"`, `version = "1"`, `author = "MediaPipe"`, `min_parser_version = "1.5.0"`. Input metadata name is `image`; output metadata names are `score` and `location`; appended ZIP entry is `labels.txt` (identical SHA-256 `f8803ef7900160c629d570848dfda4175e21667bf7b71f73f8ece4938c9f2bf2` across all three files).
- **License gap inside binary:** The FlatBuffer `ModelMetadata.license` field (`root[5]`) is **not populated** inside the `.tflite` files themselves.
- **Upstream licence (verified from MediaPipe Object Detector distribution):** Google distributes the pre-trained MediaPipe EfficientDet-Lite model binaries under the **Apache License, Version 2.0** (commercial and academic redistribution permitted with attribution, license text, and notice of modifications). Trained on **COCO 2017** (we do **not** redistribute any COCO dataset images).
- **Candidate runtime dependency (verified on Google Maven, NOT added to `app/build.gradle.kts` until W04-B):** `com.google.mediapipe:tasks-vision` latest stable is `1.5.0` (16 KB ELF page-size support landed starting at `0.10.26` / `1.x`). Verify exact ELF segment alignment and APK packaging when integrating in W04-B.

### Recommendation for W04-B baseline & W11–W12 comparison

- Start W04-B integration with **`efficientdet_lite0` (`int8`)** (~4.39 MiB, 320×320 input) for fastest startup and smallest APK footprint.
- Compare against **`efficientdet_lite2` (`int8`)** (~7.17 MiB, 448×448 input) in W11–W12 (`T06`, `Q5`) while keeping runtime settings comparable.
- Keep `efficientdet_lite0` (`float16`) documented as a fallback only if `int8` quantization shows an unusual accuracy drop on desk items.

## 2. Verified COCO label map (`labels.txt` — 90 slots, 80 named classes)

All three inspected models contain byte-identical `labels.txt` (90 lines, 10 `???` placeholders, 80 named COCO classes).

### Desk/reach candidate mapping (`FIND-1`, `D12`)

| Exact model label | Index (0-based) | Tier | Proposed spoken name | UI status in W03 |
| --- | ---: | --- | --- | --- |
| `bottle` | `43` | Primary 1 | `Bottle` | Hidden until W04 still + phone check |
| `cup` | `46` | Primary 2 | `Cup` | Hidden until W04 still + phone check |
| `book` | `83` | Primary 3 | `Book` | Hidden until W04 still + phone check |
| `laptop` | `72` | Primary 4 | `Laptop` | Hidden until W04 still + phone check |
| `bowl` | `50` | Backup | `Bowl` | Hidden (backup only) |
| `keyboard` | `75` | Backup | `Keyboard` | Hidden (backup only) |
| `mouse` | `73` | Backup | `Mouse` | Hidden (backup only) |
| `remote` | `74` | Backup | `Remote` | Hidden (backup only) |

### Explicit exclusions & absent non-COCO items

| Item | Present in `labels.txt`? | Policy (`D12`, `FIND-1`) |
| --- | --- | --- |
| `chair` | Yes (index `61`) | **Must NOT expose** — room furniture, not a seated desk/reach item |
| `cell phone` | Yes (index `76`) | **Must NOT expose** — awkward because the user holds the phone |
| `keys`, `wallet`, `glasses`, `eyeglasses`, `pen`, `pencil` | **No** (0 hits) | **Excluded** — absent from COCO 80-class vocabulary |

*(Wait: check `wine glass` / `vase` / `dining table` confusions when running stills in W03-A/W04-A — e.g., clear glass cups vs. `wine glass` or bottles vs. `vase`!)*

## 3. Still-photo evaluation status (pending physical Dev/Val photos)

- **Observed so far:** Metadata, checksums, licence source, and label-map indices verified deterministically. **Zero physical desk-item still-photo scores have been measured yet** because owner A has not yet collected the physical Dev/Val desk items (`docs/w02-a-checklist.md` Section 2).
- **Important:** Do **not** use downloaded web photos or private user photos as Git fixtures. Capture Dev/Val still photos on the Moto Edge 70 Fusion under varied desk lighting, keep raw photos **outside Git** (e.g. `raw_data/w03_stills/`), and record only anonymous aggregate counts, scores, and confusion notes in a W03/W04 run note.
- **How owner A can run stills once items are photographed (local Python venv, outside Git):**
  1. Check `mediapipe` Python wheel availability (optional local tooling; do not alter project Gradle files).
  2. Run `efficientdet_lite0_int8.tflite` and `efficientdet_lite2_int8.tflite` across identical Dev/Val stills at score threshold `0.30` (exploratory) and `0.50` to inspect top detections, false positives (especially `vase`, `wine glass`, `cell phone`, `chair`), and low-score misses.
  3. Record at least **two viable desk/reach classes** and observed mistakes in W04-A before unlocking `FIND-1` buttons on the phone (`G2`).
