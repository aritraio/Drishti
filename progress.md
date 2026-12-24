# Progress and session handoff

**Current position** — documentation scaffold prepared. Week 1 has not started. **0 of 8 product gates passed.** No code, build, setup verification, user research, spending records or device measurements have been supplied. The semester start date is unset.

## Next session

| Ready task | Inputs | First action | Finish when |
| --- | --- | --- | --- |
| W01-A · A | [Proposal](proposal.md), [data rules](docs/data.md), T08 | Draft one seated Find script and one Read script | Scripts, ten notice candidates, varied object list and reviewer availability or access gap recorded |
| W01-B · B | [Architecture](architecture.md), Q1, T01 | Inspect available tools and phone settings when authorized | Actual inventory, pending setup gaps, proposed focus traversal and offline voice test documented |

These tasks can proceed independently. Joint review should agree on the task wording, Stop behavior and test environment before W02. No feature implementation is part of the scaffold session.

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
| Absent-target false announcements | Trials affected / absent trials and cue count | Unmeasured | Unmeasured | — |
| First correct spoken cue | Median and p95, plus missing count | Unmeasured | Unmeasured | — |
| Clear English OCR | CER below 10% | Unmeasured | Unmeasured | — |
| Sustained inference | Two settings, ten minutes each | Unmeasured | Unmeasured | — |
| Cold offline launch | Both tasks after setup | Untested | Untested | — |
| Volunteer task completion | Attempts, help, time and limitations | No sessions recorded | No sessions recorded | — |

## Risks and dependencies

These are anticipated risks. No confirmed engineering blocker has been reported.

| Trigger | Owner | Response and proof required to close |
| --- | --- | --- |
| No access to a volunteer | A | Record outreach status without identities. Label the project technical-only until consented evidence exists |
| No usable offline voice | B | Check installed voice settings, repeat T01 offline, defer affected script |
| Candidate labels missing or confused | A | Publish verified subset and rerun T02. Record any G2 shortfall |
| Repeated or stale directions | A+B | Capture synthetic sequence, verify reset and rerun T03 and T05 |
| Interruption or heat causes lag | B | Compare lower rate and rerun T06 |
| Overlap between tuning and held-out inputs | A | Quarantine affected cases, document exclusions and rebuild split before scoring |
| Expenses exceed allowance | A+B | Resolve support costs before scheduling or limit work to technical testing |

For an actual blocker add ID, opened date, affected tasks, attempted remedies, owner, next review and precise unblock condition. Close with evidence and date. Keep the history.

## Session journal

### S00 · Documentation scaffold

- **Scope** — translated [the original brief](Drishti.md) into the project guide, architecture, delivery plan, tracking and evaluation documents. Reserved the future app directory.
- **Decisions** — separated brief requirements from proposed design defaults and outstanding questions in [decisions](decisions.md). No library versions or assets selected.
- **Evidence boundary** — repository documents only. No application checks performed. No gate advanced.
- **Handoff** — start W01-A or W01-B when requested. No known dependency between them.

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
