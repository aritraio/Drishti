# Working on Drishti

These instructions apply throughout this repository. Use this file as the entry point for each AI session.

## Mission

Build toward a two-person, 16-week Android accessibility prototype at Brainware University. Someone seated at a desk should be able to choose an item, hear its position **in the camera image**, or capture a short printed notice and hear its text. Both journeys must work after setup with airplane mode enabled. The phone is the entire runtime. TalkBack users must be able to reach, understand and stop every action.

The student team owns scope and evidence. A handles models and evaluation. B handles Android and integration. You assist the assigned owner. Never represent yourself as a participant, reviewer or physical-device tester.

## At the start of a session

1. Read [the brief](Drishti.md), [progress](progress.md) and [workflow](workflow.md). Inspect the working tree and any narrower instructions. Preserve unrelated edits, including untracked files.
2. Identify the requested deliverable, its task ID in [plan](plan.md), current MVP and prerequisites. Read the relevant [specs](specs.md), [architecture](architecture.md) and [decisions](decisions.md). For tests or assets also read [data rules](docs/data.md) and [protocol](evaluation/README.md).
3. Follow the user's current scope. If asked for docs, stop at docs. If asked to continue development, pick the earliest ready task with satisfied dependencies. State the expected observable outcome and how you will check it. Surface a consequential conflict before changing scope.
4. Check what exists before prescribing commands. At scaffold creation there is no Gradle wrapper. Never generate an app, install tools, acquire assets or schedule people as a side effect of planning.

## During implementation when requested

- Work on one independently verifiable behavior at a time. Follow the ownership boundaries in [app](app/README.md). Keep Android adapters separate from direction, stability and evaluation logic. Start with the smallest deterministic example, then integrate the real adapter.
- Use Kotlin, rear CameraX, local inference and installed offline speech. Inspect the actual detector labels before exposing a choice. English precedes extensions. Keep one active mode, one owner per frame and one speech queue. Invalidate obsolete results on stop or session change.
- Test a failure alongside the happy path. Include stale callbacks for asynchronous changes, TalkBack for control changes, and offline cold launch for changes to bundled resources. Use the [test cards](evaluation/test-cards.md).
- Never add cloud fallback, telemetry, accounts, frame persistence, raw text logs, continuous listening or movement advice. Never use a private capture as a fixture. Keep held-out material out of tuning. Defer training until a documented baseline gap warrants a decision.
- Human work includes consent, volunteer contact, spending decisions and assessments of actual experience. Prepare materials when asked. Do not contact anyone or imply their approval.
- If a device, asset or participant is unavailable, finish independent checks and identify the exact outstanding check. A fake adapter can test state changes. It cannot demonstrate offline recognition.

## Before handing back

Review the diff for scope, data exposure and broken links. Run applicable checks that exist. Record what ran, environment, failures and what remains unverified. Update [progress](progress.md) using its handoff format. Update specifications and decisions when behavior or a lasting choice changes. Keep historical failures visible. Report files changed, evidence and next action. Never mark a checkpoint passed from a plan, a build alone or an unexecuted test.

For the first session, the [progress board](progress.md) distinguishes the completed scaffold from all future work. Leave this distinction intact.
