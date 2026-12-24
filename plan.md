# Sixteen-week delivery plan

Each row targets about eight hours per person including review. Task IDs combine week and owner. The gate covers the two weeks ending on its row. Track actual status in [progress](progress.md). Weeks are relative to the team's start date.

| Week | A · Models and evaluation | B · Application and integration | Dependency or joint demonstration |
| --- | --- | --- | --- |
| 01 | W01-A Draft two seated task scripts with T08 success criteria, list desk/reach COCO objects (no `chair`/`cell phone`) and ten synthetic campus-style notice candidates, identify a reviewer | W01-B Inventory phone/OS/voices and Android Studio/SDK path, finish open parts of Q1 (`appId`, `minSdk`), sketch portrait-locked focus order and `en-IN` → `en-US`/`en` voice checks | Agree on scope, consent needs and `Stop` (`Selecting`/`Ready`) + `Back`/`Home` behavior |
| 02 | W02-A Prepare materials, offer an optional consented T01 focus and Stop review with simulated speech and record access limitations | W02-B Create Jetpack Compose accessible shell and fixed-sentence speech with audio focus + quiet delay, verify interruption | G1 · T01, offline sentence and labelled controls |
| 03 | W03-A Inspect EfficientDet-Lite metadata and rights, map desk/reach COCO labels and run stills | W03-B Add permission flow, portrait-locked rear preview, rotation metadata and lifecycle binding | Agree on frame transform, dark-frame guard and ownership |
| 04 | W04-A Record scores, errors and two viable desk classes | W04-B Integrate detector, close frames and recover from denial | G2 · T02, two classes on phone |
| 05 | W05-A Implement thirds, dark/blocked guard, multi-zone warning and three-frame policy with deterministic examples | W05-B Integrate single accessible activation (`"Searching for [item]"`), ~2 s absence heartbeat and replay state | Depends on label map and geometry |
| 06 | W06-A Exercise jitter, duplicates across zones, dark frames, misses and removal | W06-B Integrate cooldown, invalidation, immediate `Stop` → `Selecting` and explicit `Back`/`Home` | G3 · T03, T05, cross zones and remove |
| 07 | W07-A Evaluate bundled ML Kit Latin OCR (`com.google.mlkit:text-recognition`) on plain single-column clear, skewed and dim pages; check confidence exposure; order blocks | W07-B Connect single capture, dark-frame check, busy state and retry | Reuse camera and session boundaries |
| 08 | W08-A Check unfamiliar synthetic notice, out-of-scope layout failure and blank-page output. Offer an optional consented T08 walkthrough with practice materials | W08-B Integrate sentence-level pause/resume, whole-notice repeat, `Stop` → `Ready` and `Back`/`Home` | G4 · T04, T05, both tasks offline |
| 09 | W09-A Implement dual-policy in-memory shadow evaluation (1-frame vs. 3-frame on identical live stream) | W09-B Resolve TalkBack + audio focus conflicts, consider extra vibration and preferences | Record errors and timing before tuning |
| 10 | W10-A Freeze validation settings and examine residual failures | W10-B Run both tasks without viewing display; confirm English-only core (Hindi/Bengali only as post-MVP spikes) | G5 · T01, T03–T05, no speech overlap |
| 11 | W11-A Benchmark EfficientDet-Lite0 vs. Lite2 for ten minutes each | W11-B Exercise portrait-locked tilt metadata, background, interruption and low battery | Keep device and workload comparable |
| 12 | W12-A Compare latency, errors and degradation | W12-B Select stable model/setting and repeat cold offline launch | G6 · T06, T07, both tasks after restart |
| 13 | W13-A Freeze unseen cases, references, `UtteranceProgressListener.onStart()` + stopwatch check and split; prepare 40 item and 20 synthetic notice trials | W13-B Confirm support, consent and expenses before sessions, prepare observation sheet | Resolve remaining Q4 items before scoring. Separate internal and volunteer work |
| 14 | W14-A Run paired evaluation and report failures by condition | W14-B Observe consented seated tasks if possible, address two most frequent usability failures and retest | G7 · T08, T09, disclose evidence limits |
| 15 | W15-A Summarise baseline and final metrics, known failures and credits | W15-B Package APK, setup instructions, shareable fixture and demo sequence | Freeze build and distinguish any post-test changes |
| 16 | W16-A Independently reproduce one reported result and check claims | W16-B Run fresh-checkout demo, second phone if available, prepare safe fallback recording | G8 · T10 and [release checklist](docs/release.md) |

## Dependencies and fallback

The shell and still-image investigation can proceed independently. Live direction requires working camera geometry and verified labels. Reading reuses camera access and cancellation. Freeze model and settings before final scoring. If a late fix changes behavior, assign a new build identity and rerun affected checks. Disclose reused cases.

If a third developer joins, assign integration tests and evaluation tooling. Fourth and fifth contributors may collect consented examples, label data and document sessions. A and B retain independent label review and demo ownership. Reduce extras before consuming the final reproduction window.
