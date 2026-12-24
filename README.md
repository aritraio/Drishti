# Drishti

An offline Android prototype for finding a familiar object in the camera image and reading a short printed notice aloud. The intended first demonstration runs on a Moto Edge 70 Fusion in airplane mode.

**Current state — Week 3 (`0.2.0-w03`) camera preview, permission flow, and EfficientDet-Lite inspection ready.** G1 passed (technical check on Moto Edge 70 Fusion with airplane mode and TalkBack). Gradle `9.1.0` project now includes CameraX `1.6.2` rear preview + `ImageAnalysis`, `FrameGeometry`, `DarkFrameGuard`, non-looping `CAMERA` permission recovery, and `35` passing JVM unit tests (`./gradlew testDebugUnitTest assembleDebug`). EfficientDet-Lite0/Lite2 metadata, rights, and COCO label maps are documented in [W03-A](docs/w03-a-detector-inspection.md) (no `.tflite` model bundled yet; OCR comes in Week 7). Interactive unlocked phone checks for T02 and A's physical desk-item stills remain open. The original [semester brief](Drishti.md) is preserved.

## Where to start

| Question | Read or update |
| --- | --- |
| What should a new AI session do? | [AGENTS.md](AGENTS.md) |
| Why build this and what can we afford? | [Proposal](proposal.md) |
| What is the smallest useful release? | [MVPs](mvps.md) |
| What exactly should happen? | [Specifications](specs.md) |
| Where does each responsibility belong? | [Architecture](architecture.md) and [app layout](app/README.md) |
| How do humans and agents work together? | [Workflow](workflow.md) |
| Which choices are settled or still open? | [Decision record](decisions.md) |
| Who does what each fortnight? | [Plan](plan.md) |
| What actually happened and what comes next? | [Progress](progress.md) |
| How do we verify a claim? | [Evaluation protocol](evaluation/README.md) and [test cards](evaluation/test-cards.md) |
| What can go in Git? | [Data and asset handling](docs/data.md) |
| What goes into the handover? | [Release checklist](docs/release.md) |

Start the first authorized development session with **W01-A** or **W01-B** in [progress](progress.md). The roadmap is a backlog. A documentation task does not authorize implementation.

The app gives image-relative cues only. It cannot establish safe movement or identify hazards. Keep all trials seated and stationary.
