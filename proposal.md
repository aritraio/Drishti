# Project proposal

**Drishti · Semester 6 · Brainware University · 16 weeks**

A person looking for a cup on a desk may only need to know which part of the camera image contains it. Someone holding a notice may only need a few printed lines spoken back. Drishti tests whether a phone can support both tasks locally, with explicit controls and a reliable way to interrupt speech.

## Research questions

1. Does waiting for three consistent detections reduce wrong directions and false announcements enough to justify the delay?
2. Can a first-time user capture an unfamiliar English notice, hear it in order, and recover from an empty capture without visual help?
3. Which errors remain after a cold offline launch, prolonged use and changes in lighting?

Compare immediate and filtered cues via dual-policy in-memory shadow evaluation on identical live detection streams ([D16](decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)). Score plain single-column English reading against synthetic campus-style references ([D17](decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)). Observe task attempts separately from recognition accuracy. The [protocol](evaluation/README.md) defines the denominators. Technical testing alone supports claims about the prototype only (volunteers are optional if access is secured).

## Deliverables and constraints

The intended submission includes source, reproducible setup, APK, asset credits, test cards, a shareable fixture, a results summary and a fallback recording. The primary proof is a live offline demonstration. No public hosting or store release is planned.

Two core developers each budget roughly 8 hours per week, 128 hours each, 256 hours combined. Assume an existing MacBook Air M4, Android Studio, Moto Edge 70 Fusion, internet for initial setup and electricity. Keep both core journeys maintainable by A and B without extra contributors.

| Team expense for the semester | Estimate |
| --- | ---: |
| Existing phone, local inference and APK installation | ₹0 |
| Printing | ₹0–200 |
| Local travel and volunteer expenses | ₹0–800 |
| Total | ₹0–1,000 |

Labour and hardware purchases are excluded. Track actuals weekly in [progress](progress.md). Agree on support and expenses before scheduling sessions. Revise the allowance or limit the study to technical evidence if support costs exceed it.

## Scope control

Protect Stop, accessible operation, local processing and honest evaluation first. Focus M2–M3 on English-only, realistic desk/reach COCO items (no `chair`, `cell phone` or non-COCO items such as keys, wallet, glasses or pens), and MediaPipe EfficientDet-Lite + bundled ML Kit Latin OCR ([D12](decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr)). Reduce the item list if needed. Defer Hindi/Bengali spikes before reducing core testing. No currency identification, scene conversation, navigation, traffic advice, medicine identification or hazard assessment. See [MVPs](mvps.md) for release boundaries and [decisions](decisions.md) for unresolved choices.
