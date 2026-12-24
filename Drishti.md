Drishti — Offline visual assistance for Android

Semester 6 • Brainware University • 16 weeks • Two core developers

**Goal** — Help a person locate a familiar item on a desk and read a short printed notice without sending camera frames to a server. The strongest evidence is a successful task in airplane mode on your own phone, followed by feedback from people who use accessibility tools.

## What to ship

- Two accessible controls, **Find an item** and **Read text**. Start with bottle, cup, book and chair. Provide left, centre or right cues within the image and a repeat/stop control.
- Read clear printed English first. Add Hindi after the first pass. Test Bengali separately with Tesseract and Bengali language data. Include it only if both OCR and offline speech work on the target phone.
- Defer currency identification, conversational scene descriptions, continuous listening and cloud APIs. Exclude navigation, traffic, medicine identification and hazard detection. Never announce that a path is clear.

## Infrastructure and data flow

Android Studio on the Mac → Kotlin app on the Moto Edge 70 Fusion → CameraX → local object detector or bundled OCR → short message → installed offline Android speech voice. No accounts, server, database or GPU rental.

- Use a compact EfficientDet-Lite model with compatible metadata and MediaPipe Object Detector. Inspect its label map before choosing items. Bundle model files and ML Kit Latin OCR. Install any needed voice packs before offline testing.
- Keep camera frames in memory. Rotate to display orientation and account for cropping before computing directions. Use the rear camera. Drop stale frames when processing falls behind.
- Keep a local evaluation log with anonymous trial ID, mode, lighting, expected result, prediction, latency and success. Do not log OCR content or save images by default.
- If object recognition is unreliable, narrow the class list and improve framing feedback. Avoid training a new model until a baseline shows a specific gap.

## Implementation plan

Budget about 8 hours per developer each week, or 256 core person-hours. A owns models and evaluation. B owns the application and integration. If a third developer is available, give them the integration tests and data pipeline. Members four and five can collect consented examples, label data and document usability sessions. A and B should independently check a sample of labels and keep the demo runnable without the other members.

### Weeks 1–2 — Validate the user journey

1. **A** — Ask an accessibility volunteer or instructor to review two tasks. Prepare 10 printed notices and a varied set of everyday objects.
2. **B** — Build labelled buttons with TalkBack focus order, large touch areas and a stop action. Test the installed offline voice.
3. **Checkpoint** — Read a fixed sentence in airplane mode. If user access is unavailable, identify the work as a technical prototype.

### Weeks 3–4 — Connect the camera

1. **A** — Run the detector on still photos and document supported classes, scores and common mistakes.
2. **B** — Add CameraX permission handling and preview. Bind image analysis to the screen lifecycle and release every frame after processing.
3. **Checkpoint** — Recognise two supported objects on a physical phone and recover cleanly after denying camera permission.

### Weeks 5–6 — Implement item finding

1. **A** — Normalise box centre by frame width. Split into thirds and require stable detections across three frames before speaking.
2. **B** — Add a spoken item selector and cooldown. Announce changes only, with a manual replay option.
3. **Checkpoint** — Move a bottle across all three zones and remove it. The app must stop repeating stale positions.

### Weeks 7–8 — Build text reading

1. **A** — Test bundled OCR on clear, skewed and low-light pages. Sort text blocks in reading order for single-column notices.
2. **B** — Add tap-to-capture, pause, repeat and stop. Prompt for another photo when text is sparse or blurry.
3. **Checkpoint** — Read an unfamiliar notice offline. An empty page must not produce invented words.

### Weeks 9–10 — Improve reliability

1. **A** — Tune confidence and stability settings on a validation set. Compare single-frame and three-frame results.
2. **B** — Add vibration cues, persistent preferences and optional Hindi. Test TalkBack alongside app speech.
3. **Checkpoint** — Complete both tasks without looking at the display. Fix overlapping speech before adding languages.

### Weeks 11–12 — Benchmark on device

1. **A** — Measure 10 minutes of continuous inference, response latency and errors. Compare two frame rates or input sizes.
2. **B** — Handle rotation, low battery, backgrounding and interruptions. Set a lower processing rate if heat or lag grows.
3. **Checkpoint** — Restart in airplane mode and run both tasks from a cold launch. Keep the fastest stable configuration.

### Weeks 13–14 — Test with users

1. **A** — Plan 40 item trials including absent targets and 20 unseen notices. Use different physical items and print layouts from tuning.
2. **B** — With consent, observe seated users performing both tasks. Record attempts, time and where help was needed.
3. **Checkpoint** — Separate volunteer feedback from internal tests. Resolve the two most frequent usability failures.

### Weeks 15–16 — Package the APK

1. **A** — Summarise test results by lighting, object and script. Document uncertain detections and unsupported cases.
2. **B** — Prepare APK, model credits, setup notes, test cards and offline demonstration.
3. **Checkpoint** — Install on a second phone if available. Demonstrate detection, reading, an absent item and the stop control.

## Evaluation and final demonstration

Compare immediate announcements against stability filtering on identical clips. Count wrong spoken directions and false announcements for absent items. Measure median and 95th-percentile time from request to first correct spoken cue. For OCR compute character error rate as insertions, deletions and substitutions divided by reference characters. Report each script separately.

Suggested gates are 80% correct item-and-zone trials within five seconds, under 10% character error on clear English print and no connectivity requirement after setup. Include failed attempts in the denominator. A sighted teammate testing with the screen covered cannot establish usefulness for blind users. Avoid independent mobility tests.

## Budget in Indian rupees

| Item                                                   |        Team estimate |
| ------------------------------------------------------ | -------------------: |
| Existing Android phone, local models, APK installation |                  ₹0 |
| Printed test materials                                 |             ₹0–200 |
| Local travel and volunteer expenses                    |             ₹0–800 |
| **Planned total**                                | **₹0–1,000** |

Agree on accessibility support and participant expenses before scheduling. If those exceed the allowance, revise the budget or limit claims to technical testing.

Estimates cover the whole team for four months. They assume existing phones, MacBook Air M4, internet and electricity. Labour, device purchases, public hosting and app-store publication are excluded. The local demo needs no paid API or cloud subscription. Record actual spending weekly. If training is slow, reduce model size or data volume before renting compute.

## Submission checklist

- Keep source code, dependency versions, setup instructions and a tiny shareable demo fixture in Git. Keep personal data, credentials and raw field recordings out of Git.
- Document the dataset origin, permissions, split, exclusions, hardware, model version and known failure cases. Check redistribution rights before publishing model weights or examples.
- From a fresh checkout, have a teammate reproduce one result and run the complete demo. Keep a screen recording as a fallback.
- Report baseline and final results on the same held-out cases, including sample sizes and failures. All targets in this plan are proposed acceptance criteria, not achieved results.
- Write one résumé bullet using measured results and your individual contribution. Label simulations clearly.

## Starting references

- [MediaPipe object detection on Android](https://ai.google.dev/edge/mediapipe/solutions/vision/object_detector/android)
- [ML Kit OCR setup](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) and [supported scripts](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages)
- [Tesseract language data](https://github.com/tesseract-ocr/tessdata_fast) and [Android speech API](https://developer.android.com/reference/android/speech/tts/TextToSpeech)
