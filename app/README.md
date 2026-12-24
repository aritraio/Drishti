# Future Android application

This directory reserves the application module. It contains documentation only. When Android development is authorized, create the Gradle project at repository root with this module at app/. Preserve existing documents. Record actual toolchain versions, build commands and device setup in the root README once verified.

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
