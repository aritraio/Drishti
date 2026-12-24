# W04-A · Detector baseline sheet & two viable desk classes

**Status:** Pending owner A's physical Dev/Val desk-item photos and Moto Edge 70 Fusion live verification. **Zero physical still-photo scores have been measured or claimed yet.**

Use with [W03-A detector inspection](w03-a-detector-inspection.md), [W02-A checklist](w02-a-checklist.md), [data rules](data.md), [D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr), [Q2](../decisions.md#open-register), and [T02](../evaluation/test-cards.md).

## 1. Fixed W04 configuration under test

- **Bundled asset:** `app/src/main/assets/models/efficientdet_lite0_int8.tflite` (`4,602,795` B, SHA-256 `0720bf247bd76e6594ea28fa9c6f7c5242be774818997dbbeffc4da460c723bb`, Apache-2.0, CPU delegate).
- **Candidate allowlist (`DeskItemCatalog`):**
  - Primary: `bottle` (`43`), `cup` (`46`), `book` (`83`), `laptop` (`72`).
  - Backups: `bowl` (`50`), `keyboard` (`75`), `mouse` (`73`), `remote` (`74`).
- **Hard runtime exclusions (`FIND-1`, `D12`):** `chair` (`61`), `cell phone` (`76`), and all other COCO / non-COCO labels (counted as scalar `ignoredCount` only — never displayed or logged by name).
- **Provisional Q3 exploration threshold:** `0.35` (`DetectionFilter.DEFAULT_SCORE_THRESHOLD`). Re-tune only on Dev/Val stills and validation runs before freezing Q3.

## 2. How owner A records Dev/Val still-photo scores (outside Git)

1. Collect physical Dev/Val desk items (keep separate **Held-out** instances reserved for W13-A).
2. Capture upright photos on the Moto Edge 70 Fusion under bright, normal, and dim desk lighting, plus at least 3 **absent** empty-desk/distractor photos. Keep raw photos strictly outside Git (e.g. `raw_data/w04_stills/`).
3. Create `raw_data/w04_stills/manifest.csv` with columns:
   `trial_id,image_path,lighting,expected_label,expected_zone`
4. Run [eval_stills.py](../evaluation/scripts/eval_stills.py) in an isolated local `.venv` (outside Git):

```bash
python3 -m venv .venv && .venv/bin/pip install mediapipe pillow
.venv/bin/python evaluation/scripts/eval_stills.py \
  --manifest raw_data/w04_stills/manifest.csv \
  --model app/src/main/assets/models/efficientdet_lite0_int8.tflite \
  --out-csv raw_data/w04_stills/preds_lite0.csv \
  --threshold 0.35
```

5. Repeat with `efficientdet_lite2` (`int8`) if downloaded outside Git to preview W11–W12 (`Q5`) gaps early. Copy **only** the anonymous aggregate counts and error patterns into Section 3 below.

## 3. Observed Dev/Val baseline results (pending — do not fill with guesses)

| Class (`labels.txt` idx) | Tier | Stills tested | Correct label (`@0.35`) | Correct label + zone | Mean TP score | Common mistakes / confusions (`vase`, `wine glass`, `dining table`, `tv`, etc.) | Viable for G2 / W05? |
| --- | --- | ---: | ---: | ---: | ---: | --- | --- |
| `bottle` (`43`) | Primary | Unmeasured | — | — | — | Watch clear plastic/glass vs. `vase` | Pending |
| `cup` (`46`) | Primary | Unmeasured | — | — | — | Watch clear glass vs. `wine glass` / `bowl` | Pending |
| `book` (`83`) | Primary | Unmeasured | — | — | — | Watch flat cover/spine angles and dim lighting | Pending |
| `laptop` (`72`) | Primary | Unmeasured | — | — | — | Watch closed lid vs. `dining table`, open screen vs. `tv` | Pending |
| `bowl` (`50`) | Backup | Unmeasured | — | — | — | — | Pending |
| `keyboard` (`75`) | Backup | Unmeasured | — | — | — | — | Pending |
| `mouse` (`73`) | Backup | Unmeasured | — | — | — | — | Pending |
| `remote` (`74`) | Backup | Unmeasured | — | — | — | — | Pending |
| `absent` (empty/distractors) | Control | Unmeasured | — | — | — | False desk-candidate count / total frames | Pending |

## 4. Two selected viable desk classes for G2 & W05 (pending)

- **Selected class 1:** Unselected (awaiting physical Dev/Val + Moto Edge 70 Fusion T02 check).
- **Selected class 2:** Unselected (awaiting physical Dev/Val + Moto Edge 70 Fusion T02 check).
- **Threshold decision (`0.35` vs. `0.45` / `0.50`):** Pending Dev/Val curve.
- **Confirmed fallback if `bottle` is unreliable:** Document substitute here before W05-A (`mvps.md`).
- **A+B sign-off:** Pending.
