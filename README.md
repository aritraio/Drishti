# Drishti

An offline Android prototype for finding a familiar object in the camera image and reading a short printed notice aloud. The intended first demonstration runs on a Moto Edge 70 Fusion in airplane mode.

**Current state — Week 4 (`0.3.0-w04`) local EfficientDet-Lite0 detector integrated, awaiting physical T02 two-class & denial-recovery run.** G1 passed (technical check on Moto Edge 70 Fusion with airplane mode and TalkBack). The Gradle `9.1.0` project bundles `efficientdet_lite0_int8.tflite` (Apache-2.0, CPU/XNNPACK via MediaPipe `tasks-vision:1.5.0`, uncompressed in APK, transitive network/telemetry permissions stripped), CameraX `1.6.2` rear preview + `ImageAnalysis`, `DeskItemCatalog`/`DetectionFilter` (excluding `chair`, `cell phone`, and non-COCO labels), and `43` passing JVM unit tests (`./gradlew testDebugUnitTest assembleDebug`). See [T02-W04-01](evaluation/runs/t02-w04-pending.md) and [W04-A baseline](docs/w04-a-detector-baseline.md). Item selector/3-frame stability arrives in Week 5; OCR arrives in Week 7. The original [semester brief](Drishti.md) is preserved.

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
