# MVPs and release boundaries

These are cumulative demonstrations. Weeks are targets. Record the actual result of each gate in [progress](progress.md). Gate IDs map to the [plan](plan.md) and [test cards](evaluation/test-cards.md).

| Increment | Target | Demonstrate | Exit evidence |
| --- | --- | --- | --- |
| M0 · Accessible shell | G1, week 2 | Reach both labelled controls and interrupt a fixed offline sentence | Focus order, voice and Stop observations on phone. Explicitly label simulated content |
| M1 · Find an item | G2–G3, week 6 | Recover from denial, recognise two validated classes, select one, follow it across thirds and remove it | Label inventory, device run, stability trace, replay and stale-cue checks |
| M2 · Two-task MVP | G4, week 8 | Complete Find and read an unfamiliar single-column English notice offline | End-to-end run, ordered reading, pause, repeat, stop and blank-page result |
| M3 · Evaluated prototype | G5, G6 and G7, week 14 | Use both modes without looking, sustain operation, compare configurations and test unseen cases | Benchmark, held-out report and separately identified usability evidence or explicit technical-only limitation |
| M4 · Submission | G8, week 16 | Reproduce from a clean checkout and demonstrate on device | Release checklist, APK, credits, setup, limitations and demo record |

**Minimum useful product is M2.** M0 and M1 reduce integration risk. M2 establishes functionality. Quantitative targets are assessed later and must be reported even when missed.

## Conditional work

- Candidate items are seated desk/reach COCO classes (`bottle`, `cup`, `book`, `laptop`, plus optional `bowl`, `keyboard`, `mouse`, `remote` backups — [D12](decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr)). `chair` is dropped, `cell phone` is avoided, and non-COCO items (`keys`, `wallet`, `glasses`, `pens`) are excluded. Validate metadata and physical performance before listing a class. If `bottle` fails validation, document a substitute for the three-zone demonstration. Fewer than two reliable classes leaves G2 unmet.
- Core M2–M3 is **English-only**. Try Hindi (ML Kit Devanagari) and Bengali (Tesseract) strictly as post-MVP spikes only after English and speech interaction pass. Validate each bundled recogniser and installed offline voice independently. Hide any language missing either capability. Report each script separately.
- Stay strictly on MediaPipe EfficientDet-Lite (Lite0 vs. Lite2 benchmark) and bundled ML Kit Latin OCR (`com.google.mlkit:text-recognition`, not unbundled Play Services). Narrow classes/thresholds before considering any later change.
- Add vibration cues (beyond the ~2 s absence heartbeat) and saved non-sensitive preferences during reliability work when core controls are stable. No saved captures or speech history.
- If time runs short, defer extra languages and classes, document missing evidence and preserve the two-task demo. Do not relax a metric after seeing results.
