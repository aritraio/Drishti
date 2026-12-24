# Progress and session handoff

**Current position** — **G1 Passed (technical check), G2 Partial; 1 of 8 product gates passed; Week 4 (`0.3.0-w04`) local detector integrated and awaiting unlocked Moto Edge 70 Fusion T02 two-class + denial-recovery checks and A's physical Dev/Val stills.** W04-B bundled verified `efficientdet_lite0_int8.tflite` (Apache-2.0, `NOTICE.txt`, uncompressed `STORED`) with MediaPipe `tasks-vision:1.5.0` (CPU/XNNPACK), stripped transitive network/telemetry/asset-pack permissions and components from the merged manifest (`CAMERA` only), verified `24/24` `.so` files `>= 16 KB` `PT_LOAD` + `zipalign` aligned, passed `43/43` JVM tests (`--offline`), and verified cold launch (`1282 ms`), detector init, and `en-IN` offline voice discovery on the Moto Edge 70 Fusion. W04-A prepared `evaluation/scripts/eval_stills.py` and [W04-A baseline](docs/w04-a-detector-baseline.md) with zero fabricated scores. W02-A physical printing/desk items/outreach, A+B formal Q1/W03 sign-off, and unlocked T02-W04-01 checks remain open. The semester start date is unset.

## Next session

| Active task       | Inputs                                                                                                                               | First action                                                                                                                                                                                                                                              | Finish when                                                                                         |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| W04-B · B         | [T02-W04-01](evaluation/runs/t02-w04-pending.md), [W03 joint contract](docs/w03-joint-contracts.md)                                  | Retest the S15 TalkBack fix first, then complete steps 1–9 in [T02-W04-01](evaluation/runs/t02-w04-pending.md) (revoke Camera, airplane-mode cold launch, denial/Settings recovery, two desk classes + `chair`/`cell phone` exclusion, dark lens, tilt, TalkBack preview scroll, `Stop` unbind, `received == released`) | All 9 checks logged in [T02-W04-01](evaluation/runs/t02-w04-pending.md) and G2 evaluated          |
| W04-A / W02-A · A | [W04-A baseline](docs/w04-a-detector-baseline.md), [eval_stills.py](evaluation/scripts/eval_stills.py), [W02-A checklist](docs/w02-a-checklist.md), [print pack](docs/w02-a-materials-pack.html) | Print `P01`–`P10` + `OOS-*`, collect Dev/Val vs. Held-out desk items, shoot Dev/Val stills (outside Git), run `eval_stills.py` on `efficientdet_lite0_int8.tflite` (and optional `lite2`), and record outreach/access gap + actual ₹ cost | Anonymous Dev/Val scores, errors, and two viable desk classes recorded in [W04-A baseline](docs/w04-a-detector-baseline.md) |
| Joint · A+B       | [W01 joint review](docs/w01-joint-review.md), [W03 joint contract](docs/w03-joint-contracts.md), [decisions](decisions.md)           | Confirm Q1 defaults, `Stop`/`Back` UX, ₹0–1,000 budget, W03 frame transform / dark-frame guard / ownership contract, and the two selected desk classes                                                                                                     | Checkboxes signed off, Q1 & Q2 finalized in [decisions](decisions.md) before W05 selector/stability |

Week 4 (`0.3.0-w04`) runs **diagnostic T02 mode** with `EfficientDet-Lite0 int8` (no W05 item selector/3-frame stability and no W07 OCR yet).

## Gate ledger

Use [workflow states](workflow.md) for tasks. For gates use Pending, Partial, Failed or Passed. Replace a dash with a relative link to the run note, including failures. Preserve prior runs in the journal.

| Gate | MVP | Required evidence                                                                                                                   | Status                  | Latest evidence                                  |
| ---- | --- | ----------------------------------------------------------------------------------------------------------------------------------- | ----------------------- | ------------------------------------------------ |
| G1   | M0  | T01 on the phone with airplane mode and TalkBack, including offline speech, Stop and an eyes-off run. Record reviewer access status | Passed (technical only) | [T01-W02-01](evaluation/runs/t01-w02-pending.md) |
| G2   | M1  | T02 two verified classes, permission recovery and frame cleanup                                                                     | Partial                 | [T02-W04-01](evaluation/runs/t02-w04-pending.md) |
| G3   | M1  | T03 and T05 Find, all zones, disappearance, replay and cancellation                                                                 | Pending                 | —                                                |
| G4   | M2  | T04 and T05 Read, novel and blank notices, both modes offline                                                                       | Pending                 | —                                                |
| G5   | M3  | T01 and T03–T05, nonvisual internal run, comparison and speech interaction                                                          | Pending                 | —                                                |
| G6   | M3  | T06 and T07, two sustained runs, restart and selected configuration                                                                 | Pending                 | —                                                |
| G7   | M3  | T08 and T09, held-out report, user evidence status and fixes                                                                        | Pending                 | —                                                |
| G8   | M4  | T10, fresh checkout, reproduced result and release materials                                                                        | Pending                 | —                                                |

## Weekly tracker

IDs are defined in [plan](plan.md). Each cell tracks that owner's task for the week. Enter actual hours separately for A and B. A dash means unreported, including expenses. Enter zero only when confirmed.

| Week | A       | B       | Hours A / B | Team ₹ | Journal or evidence                                                                                                                                                                                                                                    |
| ---- | ------- | ------- | ----------- | ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 01   | Active  | Active  | —           | —      | [S04](#s04--week-1-environment-audit-and-ab-preparation)                                                                                                                                                                                               |
| 02   | Active  | Done    | —           | —      | [S09](#s09--week-2-m0-shell-and-materials-pack), [S10](#s10--week-2-closeout-checklist-alignment), [S11](#s11--owner-airplane-mode-read-playback-check), [S12](#s12--owner-t01-pass-and-g1-closeout), [T01-W02-01](evaluation/runs/t01-w02-pending.md) |
| 03   | Active  | Verify  | —           | —      | [S13](#s13--week-3-model-metadata-camera-contracts-and-camerax-preview), [W03-A](docs/w03-a-detector-inspection.md), [W03 joint](docs/w03-joint-contracts.md), [T02-W03-01](evaluation/runs/t02-w03-pending.md)                                        |
| 04   | Active  | Verify  | —           | —      | [S14](#s14--week-4-efficientdet-lite0-integration-manifest-hardening-and-w04-a-baseline), [W04-A baseline](docs/w04-a-detector-baseline.md), [T02-W04-01](evaluation/runs/t02-w04-pending.md)                                                            |
| 05   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 06   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 07   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 08   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 09   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 10   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 11   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 12   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 13   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 14   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 15   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |
| 16   | Planned | Planned | —           | —      | —                                                                                                                                                                                                                                                      |

Planned capacity is 128 hours each. Estimated total expenses are ₹0–1,000. At weekly close add cumulative hours and costs here once reporting begins. Explain any forecast overrun and record the corresponding scope or budget decision.

## Measurement register

Keep this summary tied to a specific build and frozen case set. Add rows per configuration and script as necessary. Never substitute validation results for the final set. See [scoring rules](evaluation/README.md).

| Outcome                                         | Proposed target or comparison                                          | Baseline             | Final                | Run |
| ----------------------------------------------- | ---------------------------------------------------------------------- | -------------------- | -------------------- | --- |
| Correct first item and zone within five seconds | ≥80% of present trials                                                 | Unmeasured           | Unmeasured           | —   |
| Wrong directions                                | Count and rate by policy                                               | Unmeasured           | Unmeasured           | —   |
| Absent-target false announcements               | Proposed ≤1/10 live three-frame trials affected, plus total false cues | Unmeasured           | Unmeasured           | —   |
| First correct spoken cue                        | Median and p95, plus missing count                                     | Unmeasured           | Unmeasured           | —   |
| Clear English OCR                               | CER below 10%                                                          | Unmeasured           | Unmeasured           | —   |
| Sustained inference                             | Two settings, ten minutes each                                         | Unmeasured           | Unmeasured           | —   |
| Cold offline launch                             | Both tasks after setup                                                 | Untested             | Untested             | —   |
| Volunteer task completion                       | Independent / started, assistance, time, retries, Stop and recovery    | No sessions recorded | No sessions recorded | —   |

## Risks and dependencies

These are anticipated risks. No confirmed engineering blocker has been reported.

| Trigger                                          | Owner | Response and proof required to close                                                                        |
| ------------------------------------------------ | ----- | ----------------------------------------------------------------------------------------------------------- |
| No access to a volunteer                         | A     | Record outreach status without identities. Label the project technical-only until consented evidence exists |
| No usable offline voice                          | B     | Check installed voice settings, repeat T01 offline, defer affected script                                   |
| Candidate labels missing or confused             | A     | Publish verified subset and rerun T02. Record any G2 shortfall                                              |
| Repeated or stale directions                     | A+B   | Capture synthetic sequence, verify reset and rerun T03 and T05                                              |
| TalkBack and app TTS overlap or haptic confusion | B     | Tune audio focus + quiet delay and ~2 s absence heartbeat on physical phone; rerun T01, T03 and T05         |
| Interruption or heat causes lag                  | B     | Compare EfficientDet-Lite0 vs. Lite2 or lower rate and rerun T06                                            |
| Overlap between tuning and held-out inputs       | A     | Quarantine affected cases, document exclusions and rebuild split before scoring                             |
| Expenses exceed allowance                        | A+B   | Resolve support costs before scheduling or limit work to technical testing                                  |

For an actual blocker add ID, opened date, affected tasks, attempted remedies, owner, next review and precise unblock condition. Close with evidence and date. Keep the history.

## Session journal

### S00 · Documentation scaffold

- **Scope** — translated [the original brief](Drishti.md) into the project guide, architecture, delivery plan, tracking and evaluation documents. Reserved the future app directory.
- **Decisions** — separated brief requirements from proposed design defaults and outstanding questions in [decisions](decisions.md). No library versions or assets selected.
- **Evidence boundary** — repository documents only. No application checks performed. No gate advanced.
- **Handoff** — start W01-A or W01-B when requested. No known dependency between them.

### S01 · Design interview and documentation alignment

- **Date / owner / reviewer** — 2026-12-24 · project owner with AI assistant (docs-only session).
- **Task, MVP, gate, spec IDs and state** — pre-W01 design review; M0–M4 planning docs (`UI-1`, `UI-2`, `SYS-1`, `CAM-2`, `FIND-1`–`FIND-3`, `READ-1`, `READ-2`, `CTRL-1`, `DATA-1`, `SAFE-1`, `LANG-1`, `D08`–`D17`, partial `Q1`/`Q4`/`Q6`). Scaffold prepared → design aligned (0 of 8 gates passed; Week 1 not started).
- **Intended observable outcome** — reconcile working docs with agreed product, UX, architecture, privacy and evaluation decisions while preserving [Drishti.md](Drishti.md) as the original brief.
- **Changed files and reason** — updated [decisions.md](decisions.md) (added dated entries `D12`–`D17`, superseded `D08` on `Stop`/rotation, updated `Q1`/`Q4`/`Q6`), [specs.md](specs.md), [architecture.md](architecture.md), [mvps.md](mvps.md), [proposal.md](proposal.md), [plan.md](plan.md), [evaluation/README.md](evaluation/README.md), [evaluation/test-cards.md](evaluation/test-cards.md), [docs/data.md](docs/data.md), [docs/release.md](docs/release.md) and [progress.md](progress.md).
- **Checks run and environment** — local read-only tool check on macOS (`java`, `javac`, `/opt/homebrew/bin/adb`, `python3`, `git` found; `gradle`, `/Applications/Android Studio*.app`, and `~/Library/Android/sdk` not found) plus markdown link/anchor check across repository docs (result recorded at close of session).
- **Evidence links, counts and failures** — documentation updates only; no runtime tests, model files, notices or device runs exist yet.
- **Skipped checks and reason** — Gradle build, unit tests, TalkBack, offline voice and camera checks skipped because no Android project or device verification was part of this docs-only request.
- **Decisions or assumptions changed** — `D12`–`D17` recorded in [decisions.md](decisions.md): academic prototype framing, English-only M2–M3, desk/reach COCO items (no `chair`/`cell phone`/non-COCO), EfficientDet-Lite0 vs. Lite2 + bundled ML Kit Latin OCR, 1-tap Find start + `"Searching for [item]"` + ~2 s non-speech heartbeat, dark/blocked-lens guard, multi-zone duplicate warning, plain single-column Read + sentence Pause/Resume, `Stop` → `Selecting`/`Ready` + explicit `Back`/`Home`, portrait-locked UI, app TTS + audio focus/quiet delay, `en-IN` → `en-US`/`en` fallback, Jetpack Compose, dual-policy in-memory shadow evaluation with local-only anonymous event logs, `UtteranceProgressListener.onStart()` + one-time stopwatch sanity check, and synthetic campus-style notices.
- **Blocker ID, impact, owner and retest condition** — none confirmed. Note pending setup gap: Android Studio/SDK not found at default macOS paths, and Moto Edge 70 Fusion availability/OS/voices not yet verified (W01-B).
- **Hours and weekly expense update** — unreported (Week 1 has not started).
- **Next action, required input and definition of done** — start W01-A (scripts + desk/reach COCO list + 10 synthetic campus-style notices) or W01-B (hardware/OS/voice + Android Studio/SDK inventory + `appId`/`minSdk` + portrait-locked focus sketch). Done when both inventories and initial materials are recorded in [progress.md](progress.md).

### Format for each subsequent entry

Copy this block below with an increasing session ID. Update the summary above after every session.

```text
Session ID, date, owner and reviewer
Task, MVP, gate, spec IDs and prior state → current state
Intended observable outcome
Changed files and reason
Checks actually run, environment, build or revision and result
Evidence links, counts and failures
Skipped checks and specific reason
Decisions or assumptions changed
Blocker ID, impact, owner and retest condition
Hours and weekly expense update if known
Next action, required input and definition of done
```

### S02 · Pre-Week 1 alignment check

- **Date and ownership** — 2026-12-24. Documentation check for A and B. No human sign-off recorded by this check.
- **Scope and outcome** — Compare the 11 pending documentation edits with the original brief before W01-A and W01-B. M0 preparation remains Ready, G1 pending, 0 of 8 gates passed. Both offline journeys remain in M2.
- **Files and checks** — Only this handoff changed during the check. Local macOS checkout at `91ce619` with pending edits. Reviewed the diff and task mapping, ran `git diff --check` and a Python scan of 157 relative Markdown links and fragments across 18 files. No whitespace errors or unresolved local links found.
- **Open points** — Clarify one activation under TalkBack (FIND-1), duplicate warning versus direction and replay (FIND-3, T03), and how T08 records unaided completion separately from recognition scores. No design change or confirmed blocker. No Android project or device evidence to verify. Hours and expenses unreported.
- **Next** — W01-A prepares two seated scripts with success criteria, candidate objects, ten practice notices and review access status. W01-B records phone and toolchain availability, setup gaps and the focus and voice test plan for T01.

### S03 · Find recovery and evaluation criteria

- **Date and scope** — 2026-12-24. Pre-W01 documentation for A and B. M0 remains Ready, G1 pending. No human review or device result recorded.
- **Outcome and decisions** — D18 clarifies FIND-1–3 and CTRL-1 for accessible activation, warnings and fresh recovery. D19 adds optional early reviews, independent T08 scoring and a provisional T09 limit of one affected absent trial in ten. Confirm the target before Q4 freeze.
- **Changes** — Updated decisions, specs, architecture and release steps for Find. Aligned plan, protocol, cards, data rules, run template and tracker for evaluation.
- **Checks** — Local macOS checkout at `91ce619` with pending edits. The initial link scan caught the pending T08 scoring anchor. Added the section and reran the scan and `git diff --check`. No unresolved relative links or whitespace errors remained. No app exists for TalkBack, camera, offline speech or timing tests.
- **Handoff** — No confirmed blocker. Hours and costs unreported. W01-A prepares scripts with T08 criteria, candidate objects, ten practice notices and review availability or access gap. W01-B records setup inventory, gaps and the T01 focus and voice plan. No gate advanced.

### S04 · Week 1 environment audit and A/B preparation

- **Date / owner / reviewer** — 2026-12-24 · project owner with AI assistant (environment audit + Week 1 preparation docs; no Android project generated, no tools installed, no dotfiles edited, no external outreach performed).
- **Task, MVP, gate, spec IDs and state** — `W01-A`, `W01-B`, joint pre-W02 prep; M0 / G1 preparation (`UI-1`, `UI-2`, `SYS-1`, `CAM-2`, `FIND-1`, `READ-1`, `READ-2`, `CTRL-1`, `DATA-1`, `SAFE-1`, `Q1`, `T01`, `T08`). `W01-A` Ready → Active (drafts ready; physical items, printing and outreach pending); `W01-B` Ready → Active (Mac CLI audited; phone inventory, offline voice check and shell env config pending). **0 of 8 gates passed.**
- **Intended observable outcome** — verify the real Mac development environment, protect Git from local/private artifacts, and prepare actionable, privacy-safe Week 1 deliverables for both A and B plus a joint pre-W02 sign-off checklist without fabricating human approval or device observations.
- **Changed files and reason** —
  - Created [.gitignore](.gitignore) (Gradle/Android outputs, `local.properties`, keystores, IDE files, `.DS_Store`, logs, `eval_logs/`, `shadow_logs/`, `raw_data/`, `private/`, `consent_signed/`, `field_recordings/`).
  - Created [docs/setup.md](docs/setup.md) (verified Mac CLI toolchain paths/versions, remaining shell env and optional Android Studio steps, read-only Moto Edge 70 Fusion ADB inspection commands).
  - Created [docs/w01-a-materials.md](docs/w01-a-materials.md) (T08 seated Find/Read/Stop/blank-recovery scripts, anonymous observation schema, desk/reach COCO candidate shortlist with split columns, 10 synthetic campus-style practice notices `P01`–`P10` with verified NFC counts and questions, separate out-of-scope samples table, `Not contacted` reviewer tracker, and DRAFT consent sheet).
  - Created [docs/w01-b-inventory.md](docs/w01-b-inventory.md) (Mac summary, blank pending Moto Edge 70 Fusion inventory table, proposed Q1 values including `dev.drishti.app`, `minSdk = 28`, `compileSdk`/`targetSdk = 36` and 16 KB page-size note, full portrait-locked TalkBack focus traversal sketch, and `en-IN` → `en-US` → `en` offline voice selection/T01 test plan).
  - Created [docs/w01-joint-review.md](docs/w01-joint-review.md) (unchecked joint sign-off checklist before W02).
  - Updated [progress.md](progress.md) (this handoff, next-session table and Week 01 row).
- **Checks run and environment** — local read-only audit on macOS 27.0.1 (`arm64`, Apple M4, 16 GiB RAM, 145 GiB free) at revision `f0558ac`: confirmed `openjdk@17` (`17.0.21.1+0`), `android-commandlinetools`, `android` CLI (`1.1.17205650`), `adb` (`37.0.3-16887417`), `platforms;android-36`, `build-tools;36.0.0`, 8 accepted SDK licenses, `git` (`2.56.1`), `python3` (`3.9.6`), `brew` (`7.0.22`), and cached Gradle `9.1.0` / AGP `9.0.1` / Kotlin `2.2.10` & `2.3.20` / Compose BOM `2026.03.01`. Ran `adb devices -l` (0 devices attached), `git check-ignore` checks on 7 sample private/build paths (all ignored), Python verification of `P01`–`P10` sentence and Unicode NFC code-point counts (caught and corrected initial estimate mismatches), and full relative Markdown link/anchor verification (results rechecked after final edits). Web lookup confirmed candidate dependency notes (`tasks-vision` `minSdk >= 28` and 16 KB alignment starting in `0.10.26` / `1.x`, bundled `com.google.mlkit:text-recognition:16.0.1`, CameraX `1.6.x` stable).
- **Evidence links, counts and failures** — `P01`–`P10` exact NFC counts and sentence counts re-verified in Python; initial draft table estimates disagreed with script counts on 10 rows (fixed immediately). No device or runtime failures observed because no app or device run exists yet.
- **Skipped checks and reason** — shell dotfile edits (`~/.zprofile`/`~/.zshrc`) and Android Studio install skipped pending user preference; Moto Edge 70 Fusion ADB inventory, Camera2 check, `PAGE_SIZE`, TalkBack traversal and offline voice test skipped because no Android phone was connected; Gradle build/tests skipped because W02-B app creation awaits W01 joint sign-off; reviewer/volunteer outreach skipped (human-owned work).
- **Decisions or assumptions changed** — none finalized in [decisions.md](decisions.md); concrete Q1 **proposals** (`dev.drishti.app`, `minSdk = 28`, `compileSdk`/`targetSdk = 36`, headless CLI vs. Android Studio, 16 KB page-size alignment check) recorded in [docs/w01-b-inventory.md](docs/w01-b-inventory.md) for joint review.
- **Blocker ID, impact, owner and retest condition** — no confirmed blocker. Open prerequisites before W02-B/G1: shell env export (`JAVA_HOME`/`ANDROID_HOME`), Moto Edge 70 Fusion connection & offline voice check (B), reviewer outreach decision (A), and joint Q1 sign-off (A+B).
- **Hours and weekly expense update** — unreported (`—`).
- **Next action, required input and definition of done** — (1) user confirms whether to configure `~/.zprofile` with `JAVA_HOME`/`ANDROID_HOME` and whether to install Android Studio; (2) B connects Moto Edge 70 Fusion and runs ADB commands in [docs/setup.md](docs/setup.md); (3) A reviews scripts/consent draft, prints `P01`–`P10`/collects desk items and records outreach or access gap; (4) A+B sign off [docs/w01-joint-review.md](docs/w01-joint-review.md) to unlock W02-B.

### S05 · Week 1 evidence check

- **Date and scope** — 2026-12-24. W01-A and W01-B remain Active, M0/G1 pending. Checked T08, CTRL-1, SYS-1 and Q1 against the plan. No human sign-off recorded.
- **Changes and evidence** — Only this handoff changed during review. On macOS at `f0558ac` with pending edits, Python verified 10/10 NFC and sentence counts and 211 local links and fragments. Git whitespace checks covered tracked and new files. Seven sample private/build paths passed `git check-ignore`. Confirmed JDK 17, API 36 android.jar and cached Gradle 9.1.0 executable. No repository wrapper or Android project exists.
- **Findings** — T08 requires active speech for Stop and a successful retry for blank recovery. The draft allows heartbeat alone and an attempted retry. P09 asks for an unnamed building. Clarify the W02 simulated route and wrapper bootstrap. No design changes, hours or expenses recorded.
- **Next** — A resolves scoring and reviewer availability or records an access gap. B records actual phone, TalkBack and offline voice inventory. A+B confirm Q1 and joint checklist. Phone tests and build were outside this document review. No gate advanced.

### S06 · Connected phone inventory and Week 1 corrections

- **Date and scope** — 2026-12-24. W01-A and W01-B remain Active, M0/G1 pending. Reviewed T01, T05, T08 and Q1. No team sign-off, actual hours or expenses supplied.
- **Observed** — On macOS at `f0558ac` with local edits, ADB read Android 17/API 37, a 4,096-byte page size, TalkBack 17.2, Google TTS engine registration and rear camera metadata. The sandbox initially blocked the ADB server socket. A read-only retry with escalated permissions succeeded. An initial camera filter missed the metadata values. The refined filter read both rear HAL entries.
- **Changes** — Recorded the observed phone details in the inventory, setup guide, joint checklist and Q1. Updated W01-A for speech interruption, full blank-page recovery, the P09 question and separate Find and Read walkthroughs. Documented Gradle wrapper bootstrapping for W02-B and kept the SDK proposal pending joint confirmation.
- **Checks and outstanding evidence** — The link scan found an outdated setup anchor after the heading changed. Corrected it and reran the scan. All ten notice counts and the whitespace checks passed. Voice packs and audible offline playback were unverified because the read-only ADB inventory identified the engine only. No APK or product test run exists. B previews the installed English voice offline and A+B record the remaining Week 1 decisions. No gate advanced.

### S07 · Owner-reported speech preview

- **Date and scope** — 2026-12-24. W01-B and SYS-1 preparation. Week 1 remains Active and G1 is pending.
- **Evidence** — The project owner reported audible playback from the Android Text-to-speech Settings preview. The screenshot shows Google as the preferred engine, system language selection and a 5G+ indicator. The exact voice locale and connectivity during playback were unconfirmed.
- **Changes and verification** — Updated the inventory, joint checklist and this handoff. Checked relative Markdown links and whitespace on macOS at `f0558ac` with local edits. No app run or gate result recorded. Hours and costs unreported.
- **Next** — Confirm whether the successful preview was in airplane mode with Wi-Fi off. Repeat the preview under those conditions if needed. Check selected offline voice, focus traversal and Stop in W02 T01.

### S08 · Airplane-mode speech preview confirmed

- **Date and scope** — 2026-12-24. W01-B and SYS-1 preparation. W01 remains Active and G1 is pending.
- **Evidence** — The project owner confirmed the Android Settings speech preview played while airplane mode was on. The screenshot was taken after airplane mode was turned off. The Settings language was set to use the system language. Exact voice locale was not recorded.
- **Changes and checks** — Updated the inventory, joint checklist and handoff. Checked whitespace and relative Markdown links. No app test or gate result. Hours and expenses unreported.
- **Next** — Complete joint Q1 confirmation. Record the voice selected by the app and verify offline app speech, TalkBack traversal and Stop during W02-B/T01.

### S09 · Week 2 M0 shell and materials pack

- **Date / owner / reviewer** — 2026-12-24 · project owner with AI assistant (implemented W02-A digital packet + W02-B Android M0 shell; human A+B sign-off, printing, outreach, and physical TalkBack listening remain open).
- **Task, MVP, gate, spec IDs and state** — `W02-A` (Planned → Active), `W02-B` (Planned → Verify), `G1` (Pending → Partial), `UI-1`, `UI-2`, `SYS-1`, `CTRL-1`, `DATA-1`, `T01`. **0 of 8 product gates passed.**
- **Intended observable outcome** — deliver ready-to-print synthetic `P01`–`P10` / out-of-scope practice materials and an optional T01 review packet (W02-A), plus a single-module Jetpack Compose accessible shell using local offline English speech (`en-IN` → `en-US` → `en`), transient audio focus + `250 ms` quiet delay, generation-tagged cancellation, `Stop` → `Selecting`/`Ready`, and `Back to Home` → `Idle` (W02-B).
- **Changed files and reason** —
  - Created [docs/w02-a-materials-pack.html](docs/w02-a-materials-pack.html) (printable A4 pack: operator guide page 1, `P01`–`P10` single-column pages 2–11 verified verbatim against W01-A, `OOS-TABLE-01` page 12, `OOS-2COL-01` page 13), [docs/w02-a-checklist.md](docs/w02-a-checklist.md), and [evaluation/runs/t01-w02-pending.md](evaluation/runs/t01-w02-pending.md).
  - Bootstrapped Gradle `9.1.0` wrapper & project files (`settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, icons/strings/theme; gitignored `local.properties`).
  - Added pure Kotlin `VoicePolicy`, `SpeechCoordinator`, `SessionState`, `SessionCoordinator`, Android adapter `AndroidSpeechBridge`, Compose UI (`DrishtiTheme`, `DrishtiApp`, `MainActivity`), and 3 deterministic JVM test suites (`VoicePolicyTest`, `SpeechCoordinatorTest`, `SessionCoordinatorTest`).
  - Updated [README.md](README.md), [app/README.md](app/README.md), [docs/w01-b-inventory.md](docs/w01-b-inventory.md), [decisions.md](decisions.md), and [progress.md](progress.md).
- **Checks run and environment** — macOS 27.0.1 (`arm64`), JDK 17 (`17.0.21.1+0`), Android SDK API 36, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`, base commit `f0558ac` with pending W01/W02 edits:
  - Python notice parity check: `10/10` exact match between `docs/w01-a-materials.md` and `docs/w02-a-materials-pack.html`.
  - Gradle wrapper generated offline cleanly (`./gradlew`).
  - Initial `./gradlew testDebugUnitTest assembleDebug --offline --no-daemon` failed on uncached transitive `androidx.navigationevent:navigationevent-android:1.0.0`. Re-ran without `--offline`: `BUILD SUCCESSFUL in 39s` (`20/20` unit tests passed; 1 `lateinit` warning in `SessionCoordinatorTest.kt`). Fixed warning and re-ran `./gradlew testDebugUnitTest --offline --no-daemon`: `BUILD SUCCESSFUL in 6s`, `20/20` passed, 0 compiler warnings.
  - Merged manifest check: only `dev.drishti.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (zero `INTERNET`, `CAMERA`, `RECORD_AUDIO`), `android:allowBackup="false"`, `android:screenOrientation="portrait"`, `<action android:name="android.intent.action.TTS_SERVICE" />`.
  - Connected Moto Edge 70 Fusion (Android 17 / API 37, `airplane_mode_on = 0`): streamed install succeeded; cold launch `Status: ok`, `TotalTime: 1127 ms`, zero `AndroidRuntime:E` crashes; `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts`. Silent `uiautomator` dumps verified `Home`, `Find SELECTING`, `Read READY`, and return to `Home` with expected labels and large touch targets.
- **Evidence links, counts and failures** — [T01-W02-01](evaluation/runs/t01-w02-pending.md): 20/20 JVM tests passed (0 failures, 0 errors, 0 skipped); debug APK 29 MB; 1/1 cold launch; 3/3 silent screens inspected. Historical first `--offline` Gradle failure preserved above. `stripDebugDebugSymbols` warned on `libandroidx.graphics.path.so` (debug packaging only).
- **Skipped checks and reason** — audible TTS playback, TalkBack swipe order/overlap feel, immediate audible `Stop`, airplane-mode cold launch, and non-visual eyes-off run require human owner B on the phone (and connectivity was left unchanged at `airplane_mode_on = 0`). Physical printing, desk-item collection, volunteer outreach, consent review, and actual spending remain human-owned.
- **Decisions or assumptions changed** — W02-B exercised proposed Q1 values (`dev.drishti.app`, `minSdk = 28`, `compileSdk`/`targetSdk = 36`, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose) without marking human checkboxes approved in [docs/w01-joint-review.md](docs/w01-joint-review.md). No unverified COCO item buttons exposed in M0 (`FIND-1`).
- **Blocker ID, impact, owner and retest condition** — none confirmed. Note: optional accessibility reviewer remains `Not contacted` (access gap open).
- **Hours and weekly expense update** — unreported (`—`).
- **Next action, required input and definition of done** — owner B runs the 10-step checklist in [T01-W02-01](evaluation/runs/t01-w02-pending.md) in airplane mode with TalkBack ON and logs findings; owner A prints [w02-a-materials-pack.html](docs/w02-a-materials-pack.html) pages 2–13, collects desk items, and logs outreach/spend status; A+B complete [docs/w01-joint-review.md](docs/w01-joint-review.md) and finalize Q1 before W03 camera work.

### S10 · Week 2 closeout checklist alignment

- **Date / owner / reviewer** — 2026-12-24 · documentation pass by AI assistant. A and B own the remaining checks and approvals.
- **Task, MVP, gate, spec IDs and state** — `W02-A` Active, `W02-B` Verify, `G1` Partial (`M0`, `T01`, `UI-1`, `UI-2`, `SYS-1`, `CTRL-1`).
- **Intended observable outcome and changed files** — [T01-W02-01](evaluation/runs/t01-w02-pending.md) now explicitly covers the eyes-off repeat, background silence and observed speech overlap. [Joint review](docs/w01-joint-review.md) links the Q1 build evidence and lists the pending budget approval. The tracker reflects D19's optional early review and the need to record reviewer access status.
- **Checks run and environment** — macOS 27.0.1 (`arm64`). Reviewed local Markdown links, T01 and D19 alignment, and whitespace with `git diff --check`.
- **Evidence, failures and skipped checks** — Documentation only. Previous build and smoke-test evidence remains in [T01-W02-01](evaluation/runs/t01-w02-pending.md). No new runtime tests, physical observations or approvals. Actual hours and costs remain unreported.
- **Next action and finish condition** — B records the full airplane-mode TalkBack run. A records the physical materials, access status and expense. A+B complete joint review and finalize Q1 before starting Week 3 camera work.

### S11 · Owner airplane-mode Read playback check

- **Date / owner / reviewer** — 2026-12-24 · owner B (reported in chat; docs updated by AI assistant).
- **Task, MVP, gate, spec IDs and state** — `W02-B` / `G1` (`Partial`, unchanged), `T01`, `SYS-1`, `UI-1`, `UI-2`. **0 of 8 product gates passed.**
- **Intended observable outcome** — record physical airplane-mode TalkBack and simulated Read speech observations accurately without overclaiming unverified `T01` criteria.
- **Changed files and reason** — updated [T01-W02-01](evaluation/runs/t01-w02-pending.md) and [progress.md](progress.md) with owner B's reported test results.
- **Observed evidence** — owner tested the installed M0 APK on Moto Edge 70 Fusion with **airplane mode ON** and TalkBack active; reported TalkBack seemed to work fine and that clicking **Play simulated sentence** (`Read text`) spoke back audibly (camera absence noted as expected until Week 3).
- **Skipped / still unverified** — `Find` simulated speech (`Start simulated item check`), immediate mid-speech `Stop` landing in `Selecting`/`Ready` with replay cleared, `Repeat` after completion, cold launch from Recents in airplane mode, backgrounding/lock-screen silence, exact swipe-order and speech-overlap notes, and eyes-off run. Optional `early_w02` reviewer remains `Not contacted`.
- **Checks run and environment** — documentation update only; `git diff --check` and link anchor check passed. No code or build changes.
- **Decisions or assumptions changed** — none.
- **Blocker ID, impact, owner and retest condition** — none confirmed.
- **Hours and weekly expense update** — unreported (`—`).
- **Next action, required input and definition of done** — owner B confirms the remaining `T01` checks above (especially `Find` playback, `Stop` interruption in both modes, `Repeat`, background silence, and eyes-off pass) so **G1** can be evaluated for `Passed`. Owner A records physical materials/outreach/expenses, and A+B confirm [docs/w01-joint-review.md](docs/w01-joint-review.md) before Week 3 camera work.

### S12 · Owner T01 pass and G1 closeout

- **Date / owner / reviewer** — 2026-12-24 · owner B ran the phone checks and reported the outcome in chat. AI assistant updated the documentation.
- **Task, MVP, gate, spec IDs and state** — `W02-B` Verify → Done, `M0`, `G1` Partial → Passed (technical only), `T01`, `UI-1`, `UI-2`, `SYS-1`, `CTRL-1`.
- **Intended outcome and evidence** — Owner B confirmed all five follow-up checks worked on the installed build with airplane mode and TalkBack on. The checks covered cold launch and Home swipe order, simulated Find speech and immediate Stop, simulated Read speech with Repeat and immediate Stop, background silence and eyes-off start and Stop in both modes. No failures were reported. Updated [T01-W02-01](evaluation/runs/t01-w02-pending.md) and this tracker.
- **Checks run and limitations** — Reviewed run note and gate status, checked local links and ran `git diff --check` on macOS. The owner’s report is qualitative. The quiet delay was configured, with no new timing measurement. The optional reviewer was not contacted. The run is internal technical evidence. No new automated or device tests were run by the assistant. Actual hours and expenses remain unreported.
- **Next action and finish condition** — A records physical materials, reviewer access status and expenses. A+B complete the [joint review](docs/w01-joint-review.md) and finalize Q1 in [decisions](decisions.md) before Week 3 camera work.

### S13 · Week 3 model metadata, camera contracts, and CameraX preview

- **Date / owner / reviewer** — 2026-12-24 · project owner with AI assistant (implemented W03-A digital inspection + W03 joint pure-Kotlin contracts + W03-B CameraX permission & rear preview; physical Dev/Val stills, unlocked phone checks, and formal A+B review remain open).
- **Task, MVP, gate, spec IDs and state** — `W03-A` (Planned → Active), `W03-B` (Planned → Verify), `G2` (`Pending`, awaiting W04 two-class detector + T02 run), `CAM-1`, `CAM-2`, `FIND-1`, `FIND-2`, `UI-1`, `UI-2`, `CTRL-1`, `DATA-1`, `D12`, `D13`, `D15`, `Q2`. **1 of 8 product gates passed (G1 technical only).**
- **Intended observable outcome** — verify official EfficientDet-Lite0/Lite2 metadata, hashes, Apache-2.0 upstream rights, and exact COCO label map indices without committing unreviewed weights (W03-A); define pure-Kotlin `FrameGeometry`, `DarkFrameGuard`, `CameraPermissionPolicy`, and single-owner frame release contracts (Joint); and ship CameraX `1.6.2` non-looping permission recovery + portrait-locked rear preview + rotation-aware `ImageAnalysis` with zero frame leaks (W03-B).
- **Changed files and reason** —
  - Created [evaluation/scripts/inspect_tflite.py](evaluation/scripts/inspect_tflite.py) (pure-stdlib FlatBuffer/ZIP inspector), [docs/w03-a-detector-inspection.md](docs/w03-a-detector-inspection.md), [docs/w03-joint-contracts.md](docs/w03-joint-contracts.md), and [evaluation/runs/t02-w03-pending.md](evaluation/runs/t02-w03-pending.md).
  - Added CameraX `1.6.2` (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-compose`) to [gradle/libs.versions.toml](gradle/libs.versions.toml) and [app/build.gradle.kts](app/build.gradle.kts) (`versionCode = 2`, `versionName = "0.2.0-w03"`), plus `CAMERA` permission (`<uses-feature android:name="android.hardware.camera" android:required="false" />`) in [AndroidManifest.xml](app/src/main/AndroidManifest.xml).
  - Added `camera/` package: `FrameTransform.kt`, `DarkFrameGuard.kt`, `CameraPermissionPolicy.kt`, `FrameSnapshot.kt`, and `RearCameraController.kt` (separate `cameraSessionId` from speech `generation`; `Preview` locked to `Surface.ROTATION_0` while `ImageAnalysis.targetRotation` tracks device tilt; `try { ... } finally { imageProxy.close() }`).
  - Updated `SessionState.kt`, `SessionCoordinator.kt` (added `Screen.CHECKING`, preserved `CHECKING` across `onBackground()` for App Settings round-trip, revocation handling on resume, stale-callback rejection), `MainActivity.kt`, `DrishtiApp.kt` (decorative preview skipped by TalkBack via `clearAndSetSemantics {}`), `strings.xml`, and tests (`FrameTransformTest`, `DarkFrameGuardTest`, `CameraPermissionPolicyTest`, expanded `SessionCoordinatorTest`).
  - Updated [docs/data.md](docs/data.md) (Asset register entries), [decisions.md](decisions.md) (`Q2` note), [app/README.md](app/README.md), [README.md](README.md), and [progress.md](progress.md) (restored `S12` from `HEAD` after an open editor buffer momentarily reverted the file without new content, then appended `S13`).
- **Checks run and environment** — macOS 27.0.1 (`arm64`), JDK 17 (`17.0.21.1+0`), API 36 SDK, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`, CameraX `1.6.2`, base commit `3ab6da6`:
  - `inspect_tflite.py` on official `efficientdet_lite0` (`int8`, `float16`) and `efficientdet_lite2` (`int8`) downloaded to scratch outside Git: all 3 MD5s matched GCS ETags; byte-identical 90-slot / 80-class `labels.txt`; all 8 desk candidates present (`bottle` 43, `cup` 46, `bowl` 50, `laptop` 72, `mouse` 73, `remote` 74, `keyboard` 75, `book` 83); `chair` (61) and `cell phone` (76) flagged excluded; non-COCO items absent; `py_compile` clean.
  - `./gradlew testDebugUnitTest assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 41s` (0 compiler warnings).
  - `./gradlew testDebugUnitTest --offline --no-daemon`: `BUILD SUCCESSFUL in 4s`; `35/35` JVM unit tests passed (`CameraPermissionPolicyTest` 3, `DarkFrameGuardTest` 5, `FrameTransformTest` 5, `SessionCoordinatorTest` 10, `SpeechCoordinatorTest` 7, `VoicePolicyTest` 5; 0 failures/errors/skipped).
  - Merged manifest: `CAMERA` only (zero `INTERNET`/`RECORD_AUDIO`), `allowBackup="false"`, `screenOrientation="portrait"`.
  - `zipalign -c -P 16 -v 4 app-debug.apk`: all 12 `.so` entries across 4 ABIs `(OK)`, `Verification successful` (note `stripDebugDebugSymbols` warned on 3 unstripped debug libs).
  - Moto Edge 70 Fusion (Android 17 / API 37, `airplane_mode_on = 0`, `talkback = null`): streamed install succeeded; cold launch `Status: ok`, `TotalTime: 1214 ms`, zero `AndroidRuntime:E` crashes; `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts`.
- **Evidence links, counts and failures** — [T02-W03-01](evaluation/runs/t02-w03-pending.md), [W03-A](docs/w03-a-detector-inspection.md), [W03 joint](docs/w03-joint-contracts.md). Historical minor bug caught during `inspect_tflite.py` authoring (`process_units` FlatBuffer offset assumption) was fixed cleanly before final run.
- **Skipped checks and reason** — interactive permission denial (`Don't allow` twice + Settings return), upright rear preview, tilt rotation metadata, dark/covered lens guard, `received == released` unbind log, and TalkBack traversal skipped because the phone keyguard was locked (`mWakefulness=Dozing`, `showing=true`). Physical Dev/Val desk-item stills skipped because A has not yet collected the physical items/photos. Human W01 joint Q1 sign-off and W02-A printing/outreach/spend remain open.
- **Decisions or assumptions changed** — provisional Q3 `FrameHealthThresholds` (`minMeanLuma = 28.0`, `minBlockedLumaStdDev = 5.5`, `maxLowTextureMeanLuma = 90.0`) documented in `DarkFrameGuard.kt` and `docs/w03-joint-contracts.md` pending real phone calibration. `cameraSessionId` separated from speech `generation`. No `.tflite` model committed to `assets/`.
- **Blocker ID, impact, owner and retest condition** — none confirmed. Note: lock screen blocked automated ADB UI tap checks; owner B unlocks phone to finish [T02-W03-01](evaluation/runs/t02-w03-pending.md).
- **Hours and weekly expense update** — unreported (`—`).
- **Next action, required input and definition of done** — owner B runs steps 1–9 of [T02-W03-01](evaluation/runs/t02-w03-pending.md) on the unlocked Moto Edge 70 Fusion; owner A finishes W02-A materials/outreach/spend and shoots Dev/Val desk-item stills outside Git; A+B review [W01 joint review](docs/w01-joint-review.md) and [W03 joint contracts](docs/w03-joint-contracts.md) before Week 4 detector integration.

### S14 · Week 4 EfficientDet-Lite0 integration, manifest hardening, and W04-A baseline

- **Date / owner / reviewer** — 2026-12-24 · project owner with AI assistant (implemented W04-A scorer/baseline sheet + W04-B bundled MediaPipe detector, offline manifest hardening, and diagnostic T02 UI; physical two-class detection, denial-recovery retest, Dev/Val stills, and human A+B sign-off remain open).
- **Task, MVP, gate, spec IDs and state** — `W04-A` (Planned → Active), `W04-B` (Planned → Verify), `G2` (Pending → Partial), `CAM-1`, `CAM-2`, `FIND-1`, `FIND-2`, `SYS-1`, `UI-1`, `UI-2`, `CTRL-1`, `DATA-1`, `D12`, `D18`, `Q2`. **1 of 8 product gates passed (G1 technical only).**
- **Intended observable outcome** — bundle verified `efficientdet_lite0_int8.tflite` offline with Apache-2.0 attribution and zero network/telemetry permissions, run local CPU/XNNPACK detection inside the single CameraX analysis thread with exact-once frame release, filter strictly to the 8 verified COCO desk candidates (excluding `chair`, `cell phone`, and non-COCO labels), offer on-demand `"Announce current match"` speech + `Repeat`/`Stop`, and provide a privacy-safe W04-A Dev/Val stills scorer and baseline sheet.
- **Changed files and reason** —
  - Bundled verified [efficientdet_lite0_int8.tflite](app/src/main/assets/models/efficientdet_lite0_int8.tflite) (`4,602,795` B, uncompressed `noCompress += "tflite"`) and Apache-2.0 [NOTICE.txt](app/src/main/assets/models/NOTICE.txt).
  - Updated [gradle/libs.versions.toml](gradle/libs.versions.toml), [app/build.gradle.kts](app/build.gradle.kts) (`versionCode = 3`, `versionName = "0.3.0-w04"`, `com.google.mediapipe:tasks-vision:1.5.0`), and [AndroidManifest.xml](app/src/main/AndroidManifest.xml) (removed transitive `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `datatransport`, and `assetpacks` components).
  - Added `find/` package (`DetectorModels.kt`, `DeskItemCatalog.kt`, `DetectionFilter.kt`, `MediaPipeObjectDetector.kt`) and `DetectionFilterTest.kt`; removed unused `camera/FrameSnapshot.kt`.
  - Updated `RearCameraController.kt` (runs `DarkFrameGuard` first, crops+rotates visible `rawCropRect` upright in one `Bitmap.createBitmap`, executes `RunningMode.IMAGE` detection on single `DrishtiCamAnalysis` thread, recycles bitmaps and closes `ImageProxy` in `finally`), `SessionState.kt` / `SessionCoordinator.kt` (`DetectorAvailability` disables only Find if model fails, leaving Read active; `announceCurrentMatch()`, stale rejection), `MainActivity.kt`, `DrishtiApp.kt` (Home detector banner + Retry, `FindActiveScreen` controls above preview), `strings.xml`, and `SessionCoordinatorTest.kt`.
  - Added [evaluation/scripts/eval_stills.py](evaluation/scripts/eval_stills.py), [docs/w04-a-detector-baseline.md](docs/w04-a-detector-baseline.md), and [evaluation/runs/t02-w04-pending.md](evaluation/runs/t02-w04-pending.md).
  - Updated [docs/data.md](docs/data.md), [decisions.md](decisions.md), [app/README.md](app/README.md), [README.md](README.md), and [progress.md](progress.md).
- **Checks run and environment** — macOS 27.0.1 (`arm64`), JDK 17 (`17.0.21.1+0`), API 36 SDK, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`, CameraX `1.6.2`, MediaPipe `tasks-vision:1.5.0`, base commit `31dba07`:
  - `inspect_tflite.py` on bundled `efficientdet_lite0_int8.tflite`: exact `4,602,795` B, MD5 `cebf64af6c35e5abd734494685064842`, SHA-256 `0720bf247bd76e6594ea28fa9c6f7c5242be774818997dbbeffc4da460c723bb`; `unzip` confirmed `type=0` (`STORED` uncompressed) inside APK.
  - `./gradlew testDebugUnitTest assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 39s` (0 compiler warnings); `./gradlew testDebugUnitTest --offline --no-daemon`: `BUILD SUCCESSFUL in 4s`; `43/43` JVM unit tests passed (`CameraPermissionPolicyTest` 3, `DarkFrameGuardTest` 5, `DetectionFilterTest` 6, `FrameTransformTest` 5, `SessionCoordinatorTest` 12, `SpeechCoordinatorTest` 7, `VoicePolicyTest` 5; 0 fail/err/skip).
  - `py_compile` clean on `eval_stills.py` and `inspect_tflite.py`; synthetic 8-row CSV check on `eval_stills.py --score-csv` verified exact counts at `0.35` and `0.50` thresholds (synthetic test only).
  - Merged manifest check: only `CAMERA` and `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` remain (`0` network/telemetry/asset-pack permissions or services).
  - ELF `PT_LOAD` alignment + `zipalign -c -P 16 -v 4 app-debug.apk`: `24/24` `.so` files `>= 16 KB` (`0x4000`) and `Verification successful`.
  - Moto Edge 70 Fusion (Android 17 / API 37, `airplane_mode_on = 0`, `talkback = null`, keyguard locked `showing = true`): streamed install succeeded (`versionCode=3`, `versionName=0.3.0-w04`); cold launch `Status: ok`, `TotalTime: 1282 ms`; `DrishtiFind` logged `Detector initialized model=EfficientDet-Lite0 int8 threshold=0.35` (LiteRT XNNPACK delegated `253/266` nodes, zero warnings/errors); `DrishtiSpeech` logged `Selected offline voice locale=en-IN engine=com.google.android.tts`; zero `AndroidRuntime:E` crashes.
- **Evidence links, counts and failures** — [T02-W04-01](evaluation/runs/t02-w04-pending.md), [W04-A baseline](docs/w04-a-detector-baseline.md). Minor findings noted (non-blocking): debug APK grew to `108.5 MiB` due to multi-ABI `tasks-vision:1.5.0` / `litert` native libs (`stripDebugDebugSymbols` noted 7 unstripped debug libs); revisit ABI splits in W15. Note first `processDebugMainManifest` probe omitted `JAVA_HOME` and resolved immediately with Homebrew JDK 17; minor `eval_stills.py` draft `if False` placeholder was cleaned up before final check.
- **Skipped checks and reason** — interactive Camera permission denial/Settings recovery, live two-class desk detection, `chair`/`cell phone` exclusion test, dark/covered-lens response, tilt rotation alignment, TalkBack preview scroll check, `Stop` unbind, `received == released` logcat, and airplane-mode cold launch skipped because the phone keyguard was locked and `CAMERA` stayed granted from W03. Physical Dev/Val still-photo evaluation skipped because owner A has not yet collected/photographed the physical desk items.
- **Decisions or assumptions changed** — `Q2` updated with W04 bundling status; `DetectionFilter.DEFAULT_SCORE_THRESHOLD = 0.35f` documented as provisional Q3 exploration default pending real Dev/Val calibration; `tasks-vision:1.5.0` transitive network/telemetry/asset-pack components stripped at manifest merge time.
- **Blocker ID, impact, owner and retest condition** — none confirmed. Note: lock screen blocked interactive ADB tests; owner B unlocks phone to complete [T02-W04-01](evaluation/runs/t02-w04-pending.md).
- **Hours and weekly expense update** — unreported (`—`).
- **Next action, required input and definition of done** — owner B completes steps 1–9 of [T02-W04-01](evaluation/runs/t02-w04-pending.md) on the unlocked Moto Edge 70 Fusion; owner A runs physical Dev/Val stills with [eval_stills.py](evaluation/scripts/eval_stills.py) and records scores + two viable desk classes in [W04-A baseline](docs/w04-a-detector-baseline.md); A+B sign off Q1/W03/Q2 before Week 5 item selector and 3-frame stability.

### S15 · 2026-12-24 · W04-B TalkBack layout retest

- **Status and evidence** — Verify, G2 Partial. Owner reported blocked scrolling and obscured preview in [T02](evaluation/runs/t02-w04-pending.md). Early steps only approximately reported.
- **Change and checks** — UI-2 and decisions updated. Fixed preview area, separate controls and on-demand detection details. Sandbox blocked Gradle cache and ADB initially. With access, JDK 17 offline :app:testDebugUnitTest and :app:assembleDebug passed. adb install -r succeeded on Moto Edge 70 Fusion.
- **Blocker and next action** — B retests T02 with TalkBack, including preview visibility, focus, alignment, overflow gestures and Stop. No physical UI pass claimed. Hours and expenses unreported.
