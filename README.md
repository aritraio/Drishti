# Drishti

An offline Android prototype for finding a familiar object in the camera image and reading a short printed notice aloud. The intended first demonstration runs on a Moto Edge 70 Fusion in airplane mode.

**Current state — M0 Week 2 accessible shell built (simulated speech only).** Gradle 9.1.0 project, Compose UI shell, offline English voice selection, session/speech coordinators, and 20 deterministic unit tests exist under `app/` (`./gradlew testDebugUnitTest assembleDebug`). Camera, object detector, OCR, models, and measured evaluation results do not exist yet. G1 awaits human airplane-mode TalkBack verification on the Moto Edge 70 Fusion. The original [semester brief](Drishti.md) is preserved.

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
