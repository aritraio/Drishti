# W01 Joint review & pre-W02 sign-off checklist

**Status:** Open. The Week 2 M0 build exercised the proposed defaults. A and B still need to record their decisions here and finalize Q1 before Week 3 camera work. Checked inventory items indicate observed technical evidence.

Review together with [W01-A materials](w01-a-materials.md), [W01-B inventory](w01-b-inventory.md), [setup guide](setup.md), [decisions](../decisions.md), and [specs](../specs.md).

## 1. Scope & task wording

- [ ] Confirm **Find** and **Read** remain equal M2 co-pillars, English-only through M3 (`D12`).
- [ ] Confirm desk/reach COCO candidate shortlist (`bottle`, `cup`, `book`, `laptop`; backups `bowl`, `keyboard`, `mouse`, `remote`) and exclusions (`chair`, `cell phone`, non-COCO items).
- [ ] Approve verbatim seated **Find** and **Read** facilitator prompts and T08 completion criteria in [W01-A materials](w01-a-materials.md#1-seated-task-scripts-t08-draft).
- [ ] Confirm the 10 practice notices (`P01`–`P10`) remain strictly **Development/Practice only** and separate from the 20 unseen held-out notices (`H01`–`H20`, W13-A).
- [ ] Confirm `P01`–`P10` print plan fits within the ₹0–200 printing estimate (record actual ₹0 or spend once printed).

## 2. `Stop` and `Back`/`Home` behavior

- [ ] Confirm **`Stop`** immediately cancels inference/speech/haptics, clears replay, and lands in the active mode's safe idle state: **`Selecting`** (in Find) or **`Ready`** (in Read) (`D15`, `CTRL-1`).
- [ ] Confirm explicit **`Back to Home`** returns to **`Idle`** Home and releases camera/volatile state.
- [ ] Confirm single accessible activation in Find immediately starts `"Searching for [item]"` while TalkBack focus alone never starts Find (`FIND-1`, `D18`).
- [ ] Review portrait-locked TalkBack focus traversal table in [W01-B inventory](w01-b-inventory.md#4-portrait-locked-ui--talkback-focus-traversal-sketch).

## 3. Environment & Q1 decisions

- [ ] Export `JAVA_HOME` / `ANDROID_HOME` in shell profile (or agree on `local.properties` convention) — see [setup guide](setup.md).
- [ ] Decide **headless CLI** vs. installing **Android Studio** GUI.
- [x] ADB inventory recorded phone model, Android version, kernel page size, TalkBack version and rear camera metadata.
- [x] Project owner heard the Android Settings speech preview through Google TTS in airplane mode. Record the app-selected offline voice in W02-B/T01.
- [ ] Confirm **`applicationId`** (proposed: `dev.drishti.app`), **`minSdk`** (proposed: `28`), and **`compileSdk`/`targetSdk`** (proposed: `36`).
- [ ] Confirm initial W02-B toolchain plan (Gradle `9.1.0`, AGP `9.0.1` vs `8.x` fallback, JDK `17`, Jetpack Compose) and note 16 KB page-size check before bundling native ML libs in W03/W07.
  - [W02-B build evidence](../evaluation/runs/t01-w02-pending.md) records Gradle `9.1.0`, AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01` and selection of offline `en-IN`. Audible app speech in airplane mode awaits T01.

## 4. Consent, privacy, evaluation & outreach

- [ ] Confirm team/advisor review plan for the **draft consent sheet** before any volunteer contact ([W01-A Section 5](w01-a-materials.md#5-draft-consent--session-info-sheet-draft--human-review-required)).
- [ ] Confirm who owns outreach for an accessibility reviewer/volunteer and instructor (currently **Not contacted**), plus pre-agreed ₹0–800 travel/support cap.
- [ ] Confirm the ₹0–1,000 total team budget and record actual Week 2 spending in [progress](../progress.md).
- [ ] Confirm provisional absent-target rule (≤1/10 live 3-frame absent trials affected, per `D19`) and remaining Q4 items (trial mix, retention end date, access/deletion owner) before W13 freeze.

## 5. Original readiness criteria for W02

- W01-A: reviewer availability or access gap recorded; materials & printing plan agreed (physical collection/printing can finish in W02-A).
- W01-B: Moto Edge 70 Fusion actual inventory + offline English voice status recorded; `JAVA_HOME`/`ANDROID_HOME` working; Q1 `appId`/`minSdk` signed off in [decisions.md](../decisions.md).
- Joint: sections 1–4 above agreed and logged in [progress.md](../progress.md).
