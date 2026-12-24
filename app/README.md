# Future Android application

This directory contains the Week 4 (`0.3.0-w04`) Android application module (`dev.drishti.app`, Jetpack Compose, `minSdk = 28`, `compileSdk`/`targetSdk = 36`, Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, CameraX `1.6.2`, MediaPipe `tasks-vision:1.5.0`). Currently implemented packages: `ui/`, `session/`, `speech/`, `camera/` (permission flow, portrait-locked rear `Preview` + `ImageAnalysis`, `FrameGeometry`, `DarkFrameGuard`), and `find/` (`DeskItemCatalog`, `DetectionFilter`, `MediaPipeObjectDetector` with bundled `assets/models/efficientdet_lite0_int8.tflite` + Apache-2.0 `NOTICE.txt`; diagnostic T02 mode only — W05 adds item selector/stability and W07 adds OCR). Record toolchain updates, build commands and device setup in the root README and [docs/setup.md](../docs/setup.md).

## Suggested layout inside the future Kotlin source root

| Area | Responsibility | Primary owner |
| --- | --- | --- |
| ui/ | Controls, focus order, error states and accessible status | B |
| session/ | State transitions, cancellation and mode routing | B |
| camera/ | CameraX binding, frame ownership and preview transforms | B with A reviewing geometry |
| find/ | Detector adapter, label mapping, direction and stability | A |
| read/ | OCR adapters, quality checks and ordering | A |
| speech/ | Voice selection, interruptions, playback and replay | B |
| evaluation/ | Optional structured observations without content | A with B integrating |

Keep these as package boundaries initially. Choose the application ID before creating sources. Keep policies testable without the phone. Place deterministic tests under src/test and Android integration tests under src/androidTest when those source sets exist. Add approved distributable assets under src/main/assets only after documenting rights and versions. Keep private evaluation material outside the repository.

Use [architecture](../architecture.md) for contracts and [specs](../specs.md) for acceptance behavior.
