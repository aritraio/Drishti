# Test cards

Record each attempt in a [run note](../docs/templates/run.md). Cards are instructions, not test results. Run only the relevant mode for early gates and both after G4.

| ID | Setup and actions | Observe and record |
| --- | --- | --- |
| T01 · Accessible shell | Install a local voice. Enable airplane mode and TalkBack. Traverse Home and active controls, speak a fixed sentence, press Stop. Repeat without viewing the screen. | Labels, focus order, touch areas, competing speech, interruption and any visual dependency. Label fixed speech as simulated |
| T02 · Camera | Deny permission, return, retry and grant through available controls. Show two verified objects. Leave and re-enter. | No prompt loop, correct labels, preview recovery and released frames on error and exit |
| T03 · Find | Use boundary examples in [specs](../specs.md), offset crop and rotated cases. Select bottle or documented substitute. Move through thirds, hold, repeat, remove and reintroduce. Add a distractor and a second similar item. | First cue after three matches, no repeated unchanged speech, no stale replay on loss or frozen input, correct image-relative directions |
| T04 · Read | Capture unfamiliar clear print, skewed and dim pages, then a blank page. Double-tap capture while busy. Pause, resume and repeat. | Single request, ordered text, understandable retry, no prior or invented words on blank. Record error counts only |
| T05 · Cancellation | Stop during inference, during speech and while paused. Switch mode before a delayed result returns. Try Repeat. | Immediate silence from app, no late utterance, stale text or direction. Next task works |
| T06 · Lifecycle and load | Rotate, background, interrupt and resume. Check low-battery behavior. Run the two sustained configurations from the [protocol](README.md). | Recovered controls, no leaked camera ownership, correct crop and no stale callback. Log lag, failures and chosen setting |
| T07 · Offline and privacy | After setup disable connectivity, restart phone, cold launch and perform both tasks. Check missing-resource recovery with a controlled unavailable configuration. Inspect storage and logs using synthetic content. | No network dependency, clear resource message, no content retained. Repeat per optional script |
| T08 · Seated tasks | Obtain consent before volunteer work. Ask the person to find a desk item and read a notice using the controls. Avoid coaching unless requested or needed. Allow stopping at any point. | Attempts, completion, elapsed time, help and recurring barriers. Separate internal observations. Resolve and retest the two most frequent issues if present |
| T09 · Held-out comparison | Freeze cases and run baseline and selected configuration on the same approved inputs. Score all attempts. | Case counts, absences, first cue, median and p95, CER by script, failed attempts and exclusions |
| T10 · Reproduction | Second teammate starts from clean checkout, follows setup, reproduces one result and demonstrates both modes, absence and Stop. Try another phone if available. | Build and device identities, discrepancies, second-phone availability and [release checklist](../docs/release.md) |

Never conduct mobility trials. Stop a session on request, discomfort or unsafe circumstances. Document incomplete attempts separately from planned cases that were never run.
