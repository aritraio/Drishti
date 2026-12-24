# Submission and offline demonstration

Use for G8. Every box starts unchecked. Link the final [run note](templates/run.md) in [progress](../progress.md).

## Reproducibility

- [ ] Record source revision, toolchain and dependency versions, model identity, supported classes, device OS and offline voices.
- [ ] Document verified build, installation, permissions, resource preparation and recovery steps in the root README.
- [ ] Check licences, notices and rights for bundled assets and the tiny shareable fixture. Exclude secrets, personal material and raw recordings.
- [ ] Have the other developer build from a clean checkout and independently reproduce one score. Document discrepancies.
- [ ] Prepare the APK and record which tested build it corresponds to. Try a second phone when available and state any coverage gap.

## Live sequence

1. Show airplane mode and confirm connectivity is off. Cold launch with the installed offline English voice (`en-IN` preferred, fallback `en-US`/`en`).
2. Focus a verified item without starting Find. Activate it once and confirm `"Searching for [item]"`. Demonstrate left, centre, right and Repeat.
3. Remove the item. Show the ~2 s absence heartbeat and that stale directions cease; demonstrate `Stop` → `Selecting` and explicit `Back`/`Home`.
4. Read an unfamiliar synthetic, plain single-column English notice. Pause, resume (restarts interrupted sentence), repeat and `Stop` → `Ready`. Capture a blank or dark page to demonstrate recovery.
5. Explain supported conditions, non-COCO and out-of-scope layout limits, false detections and deferred Hindi/Bengali spikes. Use a clearly labelled fallback recording of approved staged materials only if needed.

## Reporting

- [ ] Include baseline and final results on the same frozen cases with counts, conditions, failures, uncertainty and exclusions.
- [ ] Separate volunteer findings, internal checks and simulations. Limit claims to actual evidence. Explain deferred languages.
- [ ] Summarise actual hours and costs, individual contributions and unresolved defects.
- [ ] Write one résumé bullet per contributor using their actual contribution and measured evidence. Avoid unsupported impact claims.
