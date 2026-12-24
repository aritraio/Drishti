# Progress and session handoff

**Current position** — documentation scaffold updated with Find recovery and proposed evaluation rules ([D12–D19](decisions.md#dated-resolution-entries)). Week 1 has not started. **0 of 8 product gates passed.** No code, build, setup verification, user research, spending records or device measurements have been supplied. The semester start date is unset.

## Next session

| Ready task | Inputs | First action | Finish when |
| --- | --- | --- | --- |
| W01-A · A | [Proposal](proposal.md), [data rules](docs/data.md), [D12–D19](decisions.md#dated-resolution-entries), T08 | Draft seated Find and Read scripts with T08 completion criteria using desk/reach COCO items (no `chair`/`cell phone`) | Scripts, ten synthetic campus-style notice candidates, varied COCO object list and reviewer availability or access gap recorded |
| W01-B · B | [Architecture](architecture.md), open items in Q1, T01 | Inspect Moto Edge 70 Fusion OS/TalkBack/voices and Android Studio/SDK path when authorized | Actual inventory, `appId`/`minSdk`, pending setup gaps, portrait-locked focus traversal and `en-IN` → `en-US`/`en` offline voice test documented |

These tasks can proceed independently. Joint review should confirm the task wording, `Stop` (`Selecting`/`Ready`) + `Back`/`Home` behavior and test environment before W02. No feature implementation has been performed.

## Gate ledger

Use [workflow states](workflow.md) for tasks. For gates use Pending, Partial, Failed or Passed. Replace a dash with a relative link to the run note, including failures. Preserve prior runs in the journal.

| Gate | MVP | Required evidence | Status | Latest evidence |
| --- | --- | --- | --- | --- |
| G1 | M0 | T01 phone, offline sentence, TalkBack order, Stop and review access | Pending | — |
| G2 | M1 | T02 two verified classes, permission recovery and frame cleanup | Pending | — |
| G3 | M1 | T03 and T05 Find, all zones, disappearance, replay and cancellation | Pending | — |
| G4 | M2 | T04 and T05 Read, novel and blank notices, both modes offline | Pending | — |
| G5 | M3 | T01 and T03–T05, nonvisual internal run, comparison and speech interaction | Pending | — |
| G6 | M3 | T06 and T07, two sustained runs, restart and selected configuration | Pending | — |
| G7 | M3 | T08 and T09, held-out report, user evidence status and fixes | Pending | — |
| G8 | M4 | T10, fresh checkout, reproduced result and release materials | Pending | — |

## Weekly tracker

IDs are defined in [plan](plan.md). Each cell tracks that owner's task for the week. Enter actual hours separately for A and B. A dash means unreported, including expenses. Enter zero only when confirmed.

| Week | A | B | Hours A / B | Team ₹ | Journal or evidence |
| --- | --- | --- | --- | --- | --- |
| 01 | Ready | Ready | — | — | — |
| 02 | Planned | Planned | — | — | — |
| 03 | Planned | Planned | — | — | — |
| 04 | Planned | Planned | — | — | — |
| 05 | Planned | Planned | — | — | — |
| 06 | Planned | Planned | — | — | — |
| 07 | Planned | Planned | — | — | — |
| 08 | Planned | Planned | — | — | — |
| 09 | Planned | Planned | — | — | — |
| 10 | Planned | Planned | — | — | — |
| 11 | Planned | Planned | — | — | — |
| 12 | Planned | Planned | — | — | — |
| 13 | Planned | Planned | — | — | — |
| 14 | Planned | Planned | — | — | — |
| 15 | Planned | Planned | — | — | — |
| 16 | Planned | Planned | — | — | — |

Planned capacity is 128 hours each. Estimated total expenses are ₹0–1,000. At weekly close add cumulative hours and costs here once reporting begins. Explain any forecast overrun and record the corresponding scope or budget decision.

## Measurement register

Keep this summary tied to a specific build and frozen case set. Add rows per configuration and script as necessary. Never substitute validation results for the final set. See [scoring rules](evaluation/README.md).

| Outcome | Proposed target or comparison | Baseline | Final | Run |
| --- | --- | --- | --- | --- |
| Correct first item and zone within five seconds | ≥80% of present trials | Unmeasured | Unmeasured | — |
| Wrong directions | Count and rate by policy | Unmeasured | Unmeasured | — |
| Absent-target false announcements | Proposed ≤1/10 live three-frame trials affected, plus total false cues | Unmeasured | Unmeasured | — |
| First correct spoken cue | Median and p95, plus missing count | Unmeasured | Unmeasured | — |
| Clear English OCR | CER below 10% | Unmeasured | Unmeasured | — |
| Sustained inference | Two settings, ten minutes each | Unmeasured | Unmeasured | — |
| Cold offline launch | Both tasks after setup | Untested | Untested | — |
| Volunteer task completion | Independent / started, assistance, time, retries, Stop and recovery | No sessions recorded | No sessions recorded | — |

## Risks and dependencies

These are anticipated risks. No confirmed engineering blocker has been reported.

| Trigger | Owner | Response and proof required to close |
| --- | --- | --- |
| No access to a volunteer | A | Record outreach status without identities. Label the project technical-only until consented evidence exists |
| No usable offline voice | B | Check installed voice settings, repeat T01 offline, defer affected script |
| Candidate labels missing or confused | A | Publish verified subset and rerun T02. Record any G2 shortfall |
| Repeated or stale directions | A+B | Capture synthetic sequence, verify reset and rerun T03 and T05 |
| TalkBack and app TTS overlap or haptic confusion | B | Tune audio focus + quiet delay and ~2 s absence heartbeat on physical phone; rerun T01, T03 and T05 |
| Interruption or heat causes lag | B | Compare EfficientDet-Lite0 vs. Lite2 or lower rate and rerun T06 |
| Overlap between tuning and held-out inputs | A | Quarantine affected cases, document exclusions and rebuild split before scoring |
| Expenses exceed allowance | A+B | Resolve support costs before scheduling or limit work to technical testing |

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
