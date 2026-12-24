# Behavioral specifications

The following are acceptance conditions for future work. Proposed defaults in [decisions](decisions.md) can be revised before evaluation. Every row has a corresponding [test card](evaluation/test-cards.md).

| ID | Required behavior | Check |
| --- | --- | --- |
| UI-1 | Home exposes **Find an item** then **Read text** in predictable TalkBack order. Give controls meaningful names, large touch areas, visible focus and non-colour feedback. Proposed minimum touch target is 48 × 48 dp. | T01 |
| UI-2 | Show reachable Repeat and Stop in active tasks. Announce state changes once. Avoid duplicate TalkBack and app speech. Never require visual confirmation or continuous microphone access. | T01, T05 |
| SYS-1 | After setup, cold launch and both tasks work in airplane mode. If the chosen offline voice or bundled resource is missing, explain the missing component through accessible UI, offer retry or return, and disable the affected action. | T01, T07 |
| CAM-1 | Request camera access on entering a camera task. On denial explain why, allow return and retry or settings when required. Recheck after returning. Never loop permission prompts. | T02 |
| CAM-2 | Use the rear camera. Align detections with the visible upright crop. Drop old frames under load, release every frame, and stop analysis outside the active screen. | T02, T06 |
| FIND-1 | Offer only verified classes through a selector that speaks the current choice. Confirm selection before analysing. Ignore other classes. | T02, T03 |
| FIND-2 | For the selected target, use the centre of its visible box. Left is x below 1/3, centre is 1/3 through values below 2/3, right is 2/3 or greater. Require three consecutive accepted observations of the same target and zone. | T03 |
| FIND-3 | Speak a short cue such as “Bottle, left in view.” Suppress unchanged cues. Respect cooldown for changes. On loss invalidate the old position and replay. An absent target must never produce a guessed direction. | T03 |
| READ-1 | Enter a ready state. One explicit capture starts one OCR request. Read clear printed English from a single column in order. Ignore duplicate taps while busy. | T04 |
| READ-2 | On empty, sparse or unusable input, prompt for another capture. Never reuse earlier words or complete missing content. Allow pause, resume, repeat and stop for accepted text. | T04, T05 |
| CTRL-1 | Stop immediately interrupts app speech, invalidates pending results, clears replay and returns to idle. Repeat intentionally replays only valid current output. Switching tasks, leaving the screen or backgrounding must prevent late speech. | T05, T06 |
| DATA-1 | Process locally in memory. No frame, recognised text, personal identifier or speech transcript in logs, analytics or saved state. Evaluation records use only the approved fields. | T07 |
| SAFE-1 | Give image-relative descriptions only. Never instruct movement, infer distance, say that a path is clear or claim safety. | T03, T08 |
| LANG-1 | Expose an additional language only after a successful offline recognition and speech check for that language on the target phone. | T07 |

## Acceptance examples

- With no previous cue, observations left, left, miss, left, left produce silence. A further left produces one cue. A fourth consecutive left adds none. Manual Repeat can replay it while valid.
- For a 900-unit visible width starting at zero, centres 299, 300, 599 and 600 map to left, centre, centre and right. Recompute after rotation or a change of crop.
- Capture A, press Stop, start Find, then receive OCR A. Find stays active and A remains silent.
- Read a valid notice, then capture a blank page. Repeat must never speak the prior notice.

## Proposed evaluation gates

At least 80% of present-target trials produce the correct item and zone within five seconds. Clear English character error rate must be below 10%. Report absent-target errors separately. Both tasks must run without connectivity after setup. [Evaluation](evaluation/README.md) records timing, failures and unresolved thresholds. A missed gate remains visible in the final report.
