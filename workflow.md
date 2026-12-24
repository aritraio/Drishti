# Development workflow

Use this process for the 16-week project. It combines short development tasks with fortnightly demonstrations. The unit of progress is an observable behavior with evidence. A generated file or an agent's summary alone cannot establish device performance.

## 1. Orient and select work

Read [AGENTS.md](AGENTS.md) and [progress](progress.md), then find the matching row in [plan](plan.md). Check the actual worktree and latest evidence. If the tracker is stale, reconcile it with observed facts before starting. Respect a narrower user request.

Choose one ready task per owner. A and B can proceed independently where inputs permit. Pick a shared example first when an interface crosses ownership. For example, B supplies an upright cropped frame description and A supplies expected zones for three synthetic boxes. Agree on coordinate units, ownership, errors and cancellation before wiring either side.

| State | Entry rule | Next move |
| --- | --- | --- |
| Planned | Scope known, prerequisite outstanding | Identify dependency or split independent preparation |
| Ready | Owner, outcome, input and check identified | Claim task and mark Active |
| Active | Work has started | Implement smallest slice, record checks or blocker |
| Verify | Deliverable exists, required check outstanding | Name tester, environment and card |
| Blocked | A dependency prevents the next required action | Record cause, unblock owner and retest condition |
| Done | Acceptance demonstrated and evidence linked | Update gate, risks and next task |
| Deferred | Explicitly moved outside current increment | Record reason, decision and revisit condition |

An implementation task and its gate can have different states. A unit-tested policy may be Done while the physical demonstration remains in Verify. Do not mark work Active merely because it is on the roadmap.

## 2. Prepare a task

Use the [task template](docs/templates/task.md) for complex work or put its fields directly in a progress entry. Write the expected result in user terms. Include one failure case, any privacy implications, and the exact evidence needed. Split work that cannot fit the weekly allowance. Reserve time for integration and reporting.

**Example future brief** — W05-A, FIND-2 and FIND-3, T03. Given an upright visible crop and timestamped detections, return one direction after three matching observations. A miss clears replay. Use synthetic boxes and a fake clock. Keep CameraX, model changes and speech outside this task. B cross-checks boundary cases. This example records no completed work.

## 3. Run a development session

1. Inspect existing code, dependencies and pending edits. Record the starting revision when available. Identify files the other owner is changing. Avoid overwriting concurrent edits.
2. Specify the smallest failing example or manual reproduction. For missing hardware, define a deterministic substitute and name the physical check it leaves open.
3. Change one behavior. Keep model output, policy and speech separate. Reuse established conventions. Never add a dependency solely to prepare a later milestone.
4. Check normal, error and interrupted paths. For camera or voice changes, include a late result after Stop. For data changes, inspect sample output for accidental content.
5. Run available focused checks, then applicable integration checks. Record exact commands and outcomes. A skipped command is unverified. If an attempt fails, keep the failure and diagnosis alongside the later rerun.
6. Review the diff against task scope. Check for raw assets, text, local paths containing identities, credentials and generated build output. Keep project documentation synchronized. Commit or publish only when requested.

## 4. Integrate and review

A reviews model labels, transforms, thresholds, scoring and data provenance. B reviews lifecycle, permissions, accessibility, resource cleanup and speech. The other developer checks the shared boundary using the agreed example. A and B independently verify a sample of labels. Resolve disagreements before freezing cases. Extra contributors can support tests or consented data work without becoming a dependency.

| Change | Minimum evidence | Additional integration check |
| --- | --- | --- |
| Documents only | Links resolve, IDs and scope agree, original brief preserved | Verify plans and results are clearly separated |
| Direction or stability | Boundary, jitter, miss, duplicate and timeout examples | Move a real item across zones and remove it |
| Camera or session | Denied permission, cancellation and stale callback traces | Rotation, resume, release and new task on phone |
| OCR or speech | Empty capture, order and playback state checks | Unfamiliar print, TalkBack and offline voice |
| Asset or library | Origin, version, rights, size and setup change | Fresh install and offline regression |
| Evaluation | Known example with expected numerator and denominator | Second reviewer reproduces one score |

If integration fails, isolate the first boundary with incorrect output. Record a reproducible case using safe synthetic inputs. Fix the smallest responsible component. Rerun the failed case and adjacent regression cards. If the design must change, update [decisions](decisions.md) before treating the new behavior as a requirement.

## 5. Close each week and gate

At the end of each week log effort, expenses, completed IDs, outstanding risks and next action in [progress](progress.md). At fortnight end run the mapped cards together on the specified device. Capture build identity, configuration, setup, environment, expected outcome, observed outcome and reviewer in a [run note](docs/templates/run.md). Keep private inputs outside Git.

A gate passes only when every required check has evidence. Record a partial run as partial. For failure, keep the gate open and identify a retest. For unavailable volunteers, continue technical testing and label the limitation. Never replace missing user evidence with an internal simulation. If capacity runs short, use [MVP priorities](mvps.md) and record any scope decision.

## 6. Leave a resumable handoff

Update the task and gate rows, append a dated entry, and replace the next-session summary. Link safe evidence using relative paths. Name the first action the next person can take, its prerequisite and the exact condition for finishing. Do not overwrite earlier observations. When two sessions edit the tracker, merge both histories and reconcile the current state.

| If this changes | Update here |
| --- | --- |
| Intended outcome or scope | [Proposal](proposal.md), [MVPs](mvps.md) |
| Observable behavior | [Specs](specs.md), [cards](evaluation/test-cards.md) |
| Long-lived design choice | [Decisions](decisions.md), [architecture](architecture.md) |
| Sequencing or ownership | [Plan](plan.md) |
| Actual work, obstacles or costs | [Progress](progress.md) |
| Measurement definition | [Protocol](evaluation/README.md) and run version |

## Suggested prompts for later sessions

- “Read AGENTS.md and progress.md. Work only on W01-A. Prepare the task scripts and a materials inventory. Distinguish proposed materials from items actually collected.”
- “Review W05-A against FIND-2 and FIND-3. Check crop offsets, boundary equality, missed frames and stale replay. Report findings before changing code.”
- “Resume the first Verify item. Use its test card, log only observed results and leave unavailable phone checks open.”
