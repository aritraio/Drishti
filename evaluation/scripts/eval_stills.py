#!/usr/bin/env python3
"""W04-A EfficientDet-Lite Dev/Val still-photo runner and anonymous scorer.

Privacy rules (docs/data.md):
- Never copy, save, or embed raw images or personal paths into output reports.
- Run Dev/Val stills from a local folder outside Git (for example `raw_data/w04_stills/`).
- Output contains only anonymous trial IDs, lighting bands, labels, numeric scores,
  zones, confusion counts, and aggregate metrics.

Modes:
1. Score an already-produced anonymous predictions CSV (pure Python stdlib):
     python3 evaluation/scripts/eval_stills.py --score-csv predictions.csv --threshold 0.35

2. Run MediaPipe EfficientDet-Lite models on a local stills manifest (requires an
   isolated venv with `mediapipe` and `Pillow` installed):
     python3 evaluation/scripts/eval_stills.py \
       --manifest raw_data/w04_stills/manifest.csv \
       --model /path/to/efficientdet_lite0_int8.tflite \
       --out-csv raw_data/w04_stills/preds_lite0.csv \
       --threshold 0.35

Expected manifest CSV columns:
  trial_id,image_path,lighting,expected_label,expected_zone
  (use expected_label=absent and expected_zone=none for distractor/empty stills)
"""

from __future__ import annotations

import argparse
import csv
import sys
from collections import Counter, defaultdict
from pathlib import Path
from typing import Iterable

DESK_CANDIDATES = {
    "bottle",
    "cup",
    "book",
    "laptop",
    "bowl",
    "keyboard",
    "mouse",
    "remote",
}
EXPLICIT_EXCLUSIONS = {"chair", "cell phone"}
CONFUSION_WATCHLIST = {"wine glass", "vase", "dining table", "tv", "chair", "cell phone"}


def zone_for_box(left: float, width: float, image_width: float) -> str:
    if image_width <= 0:
        return "none"
    cx = (left + width / 2.0) / image_width
    if cx < 1.0 / 3.0:
        return "left"
    if cx < 2.0 / 3.0:
        return "centre"
    return "right"


def run_mediapipe_on_manifest(
    manifest_path: Path,
    model_path: Path,
    out_csv: Path,
    threshold: float,
) -> int:
    try:
        import mediapipe as mp
        import numpy as np
        from mediapipe.tasks import python as mp_python
        from mediapipe.tasks.python import vision
        from PIL import Image, ImageOps
    except ImportError as exc:
        print(
            f"Missing optional inference dependency ({exc.name}).\n"
            "Create an isolated venv outside Git (do not alter Gradle):\n"
            "  python3 -m venv .venv && .venv/bin/pip install mediapipe pillow numpy\n"
            "Or score an exported anonymous CSV with --score-csv.",
            file=sys.stderr,
        )
        return 2

    options = vision.ObjectDetectorOptions(
        base_options=mp_python.BaseOptions(model_asset_path=str(model_path)),
        running_mode=vision.RunningMode.IMAGE,
        score_threshold=threshold,
        max_results=10,
    )

    out_rows: list[dict[str, object]] = []
    manifest_dir = manifest_path.parent
    with vision.ObjectDetector.create_from_options(options) as detector:
        with manifest_path.open(newline="", encoding="utf-8") as fh:
            reader = csv.DictReader(fh)
            for row in reader:
                trial_id = row["trial_id"].strip()
                img_path = Path(row["image_path"].strip())
                if not img_path.is_absolute():
                    img_path = manifest_dir / img_path
                lighting = row.get("lighting", "unspecified").strip()
                expected_label = row["expected_label"].strip().lower()
                expected_zone = row.get("expected_zone", "none").strip().lower()

                with Image.open(img_path) as pil_img:
                    upright = ImageOps.exif_transpose(pil_img).convert("RGB")
                    w, _h = upright.size
                    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=np.asarray(upright))
                    result = detector.detect(mp_image)

                desk_hits = []
                excluded_hits = []
                confusion_hits = []
                for det in result.detections:
                    if not det.categories:
                        continue
                    cat = det.categories[0]
                    lbl = (cat.category_name or "").strip().lower()
                    score = float(cat.score or 0.0)
                    bb = det.bounding_box
                    z = zone_for_box(bb.origin_x, bb.width, w)
                    if lbl in DESK_CANDIDATES:
                        desk_hits.append((score, lbl, z))
                    elif lbl in EXPLICIT_EXCLUSIONS:
                        excluded_hits.append(f"{lbl}:{score:.3f}")
                    if lbl in CONFUSION_WATCHLIST:
                        confusion_hits.append(f"{lbl}:{score:.3f}")

                desk_hits.sort(reverse=True)
                if desk_hits:
                    top_score, top_label, top_zone = desk_hits[0]
                else:
                    top_score, top_label, top_zone = 0.0, "none", "none"

                out_rows.append(
                    {
                        "trial_id": trial_id,
                        "model": model_path.name,
                        "lighting": lighting,
                        "expected_label": expected_label,
                        "expected_zone": expected_zone,
                        "pred_label": top_label,
                        "pred_zone": top_zone,
                        "pred_score": f"{top_score:.4f}",
                        "excluded_hits": ";".join(excluded_hits),
                        "confusion_hits": ";".join(confusion_hits),
                    }
                )

    out_csv.parent.mkdir(parents=True, exist_ok=True)
    fieldnames = [
        "trial_id",
        "model",
        "lighting",
        "expected_label",
        "expected_zone",
        "pred_label",
        "pred_zone",
        "pred_score",
        "excluded_hits",
        "confusion_hits",
    ]
    with out_csv.open("w", newline="", encoding="utf-8") as fh:
        writer = csv.DictWriter(fh, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(out_rows)
    print(f"Wrote {len(out_rows)} anonymous prediction rows to {out_csv}")
    return score_rows(out_rows, threshold=threshold)


def score_rows(rows: Iterable[dict[str, object]], threshold: float) -> int:
    per_class_present: Counter[str] = Counter()
    per_class_correct_lbl: Counter[str] = Counter()
    per_class_correct_lbl_zone: Counter[str] = Counter()
    per_class_scores: dict[str, list[float]] = defaultdict(list)
    absent_total = 0
    absent_false_desk = 0
    confusion_counts: Counter[str] = Counter()
    excluded_total = 0
    total_rows = 0

    for row in rows:
        total_rows += 1
        expected = str(row["expected_label"]).strip().lower()
        exp_zone = str(row.get("expected_zone", "none")).strip().lower()
        pred = str(row["pred_label"]).strip().lower()
        pred_zone = str(row.get("pred_zone", "none")).strip().lower()
        score = float(row.get("pred_score", 0.0) or 0.0)

        accepted_pred = pred if (pred in DESK_CANDIDATES and score >= threshold) else "none"
        if expected == "absent":
            absent_total += 1
            if accepted_pred != "none":
                absent_false_desk += 1
        else:
            per_class_present[expected] += 1
            if accepted_pred == expected:
                per_class_correct_lbl[expected] += 1
                per_class_scores[expected].append(score)
                if exp_zone == "none" or pred_zone == exp_zone:
                    per_class_correct_lbl_zone[expected] += 1

        excl = str(row.get("excluded_hits", "")).strip()
        if excl:
            excluded_total += len([p for p in excl.split(";") if p])
        conf = str(row.get("confusion_hits", "")).strip()
        if conf:
            for item in conf.split(";"):
                lbl = item.split(":")[0].strip()
                if lbl:
                    confusion_counts[lbl] += 1

    print(f"\n=== Anonymous W04-A summary (threshold={threshold:.2f}, rows={total_rows}) ===")
    if total_rows == 0:
        print("No rows to score.")
        return 1

    viable: list[str] = []
    for cls in sorted(per_class_present):
        n = per_class_present[cls]
        ok = per_class_correct_lbl[cls]
        ok_z = per_class_correct_lbl_zone[cls]
        scores = per_class_scores[cls]
        mean_s = sum(scores) / len(scores) if scores else 0.0
        rate = ok / n if n else 0.0
        if cls in DESK_CANDIDATES and n >= 3 and rate >= 0.7:
            viable.append(cls)
        print(
            f"  {cls:10s}: label_ok={ok}/{n} ({rate*100:.0f}%) "
            f"label+zone_ok={ok_z}/{n} mean_tp_score={mean_s:.3f}"
        )

    if absent_total:
        print(f"  absent_fp : {absent_false_desk}/{absent_total} frames with false desk candidate")
    else:
        print("  absent_fp : no absent control frames provided")
    print(f"  excluded  : {excluded_total} raw chair/cell phone hits (must be filtered by DeskItemCatalog)")
    if confusion_counts:
        print(f"  watchlist : {dict(sorted(confusion_counts.items()))}")
    print(f"  preliminary viable classes (>=3 stills & >=70% label match): {viable}")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--score-csv", type=Path, help="Score an existing anonymous predictions CSV (stdlib only).")
    parser.add_argument("--manifest", type=Path, help="Local Dev/Val stills manifest CSV (outside Git).")
    parser.add_argument("--model", type=Path, help="Path to .tflite object detector model.")
    parser.add_argument("--out-csv", type=Path, help="Where to write anonymous predictions CSV (outside Git).")
    parser.add_argument("--threshold", type=float, default=0.35, help="Score threshold (provisional default 0.35).")
    args = parser.parse_args()

    if args.score_csv:
        if not args.score_csv.is_file():
            print(f"ERROR: file not found: {args.score_csv}", file=sys.stderr)
            return 2
        with args.score_csv.open(newline="", encoding="utf-8") as fh:
            return score_rows(list(csv.DictReader(fh)), threshold=args.threshold)

    if args.manifest and args.model and args.out_csv:
        if not args.manifest.is_file():
            print(f"ERROR: manifest not found: {args.manifest}", file=sys.stderr)
            return 2
        if not args.model.is_file():
            print(f"ERROR: model not found: {args.model}", file=sys.stderr)
            return 2
        return run_mediapipe_on_manifest(args.manifest, args.model, args.out_csv, args.threshold)

    parser.print_help()
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
