# W01-A · Task scripts, desk object shortlist, practice notices and review access

**Status:** Draft prepared (2026-12-24). **No physical items collected, no notices printed, no human contacted, and no review or consent obtained.** Use with [evaluation protocol](../evaluation/README.md), [data rules](data.md), [T08](../evaluation/test-cards.md), and [D12–D19](../decisions.md#dated-resolution-entries).

---

## 1. Seated task scripts (T08 draft)

All sessions stay **seated and stationary**. Never give walking, reaching, aiming, or safety instructions (`SAFE-1`). Separate early optional walkthroughs (Week 2 T01 with simulated speech; Week 8 T08 on practice notices `P01`–`P10`) from formal Week 14 volunteer runs on unseen materials (`H01`–`H20`). Record internal team dry-runs separately from consented volunteer sessions.

### Facilitator rules before starting

1. Verify signed/recorded consent (template in Section 5) and agree on support/expenses before beginning.
2. Confirm phone is in **airplane mode**, portrait-locked, battery ≥30%, TalkBack on, and offline English voice working (record voice locale without personal details).
3. Place the phone at the seated starting position on the desk with the app open at **Home** (`Idle`).
4. Do **not** coach gestures, button names, or recovery steps unless the participant requests help or is stuck beyond the agreed pause (proposed: 60 s without progress — confirm in joint review). Log any help given.
5. Remind the participant they may press **Stop**, pause, skip, or end the session at any time without penalty.

### Script A — Find an item (desk/reach COCO target)

- **Setup (hidden from participant):** Clear the desk surface except the single verified target item (plus distractors only if running a planned distractor trial) in one predeclared horizontal zone (`left`, `centre`, or `right`). Record `trial_id`, target class, expected zone, and lighting band in the external log before starting.
- **Spoken prompt (read verbatim):**
  > "This app starts on its Home screen. Please use the phone to find the **[target item, e.g., bottle]** on the desk in front of you and tell me whether the app says it is on the left, centre, or right of the camera image. You do not need to reach for it. You can retry or stop at any time."
- **Timing:** Start at the end of the prompt with the app at Home; stop when the participant states the image zone, stops the task, or reaches the agreed timeout.
- **T08 completion criteria (per [evaluation/README.md](../evaluation/README.md#seated-task-scoring)):**
  - **Independent completion:** Participant navigates from Home to Find, activates `[target item]`, hears the spoken cue, and reports the matching image zone without coaching.
  - **Assisted completion:** Completes with facilitator hint/help (record barrier category only).
  - **Incomplete:** Stops early, times out, or reports wrong/no zone.
  - **Unstarted:** Task skipped or ended before starting.
- **Separate Stop check (run during active Find speech):**
  > "While the app is searching or speaking, please stop the app without going back to the Home screen."
  - **Success:** Participant independently activates **Stop**, app speech ceases immediately, the screen stays in `Selecting` (not Home), and no stale cue follows.
- In a separate T05 check, press Stop during absence feedback and verify that ticks or vibration cease and no delayed cue plays.

### Script B — Read a short printed notice (plain single-column English)

- **Setup:** Place one flat, unfamiliar plain single-column notice (**practice** `P01`–`P10` in Week 8; **unseen** `H01`–`H20` in Week 14) on the desk facing upward in good indoor light. Keep a **blank white sheet** ready for the separate recovery check.
- **Spoken prompt (read verbatim):**
  > "Starting from the Home screen, please use the app to capture and read the printed notice in front of you. When you finish listening, I will ask one short question about what it says. You can pause, repeat, recapture, or stop at any time."
- **Follow-up comprehension question:** Ask the single predefined factual question for that notice ID (for practice notices, see Section 3). Record **correct / incorrect / unanswered** only — never store spoken answers or transcripts.
- **T08 completion criteria:**
  - **Independent completion:** Participant enters Read, captures the notice, hears it in reading order, and answers the predefined question correctly without coaching.
  - **Assisted completion / Incomplete / Unstarted:** Classify using the same rubric as Script A.
- **Separate blank-page recovery check:**
  - Swap the notice for a blank white page (without telling the participant what is printed). Prompt: *"Please read this next sheet."*
  - **Success:** App rejects/prompts for another capture without speaking prior or invented words; the participant independently retries with a valid sheet and the app reads the notice aloud in order.
- **Separate Stop check (run once during active Read speech):**
  > "While the app is reading aloud, please stop the reading without going back to the Home screen."
  - **Success:** Participant independently activates **Stop**, app speech stops immediately, the screen stays in `Ready` (not Home), and pressing Repeat afterwards produces no stale notice text.

### Anonymous T08 observation row (keep filled sheets outside Git)

| Field | Allowed value |
| --- | --- |
| `session_id`, `evidence_type` | Anonymous ID; `early_w02`, `early_w08`, `internal`, or `consented_volunteer` |
| `mode`, `notice_or_trial_id` | `Find` / `Read` / `Stop_Find` / `Stop_Read` / `Blank_Recovery`; anonymous code |
| `outcome` | `independent` / `assisted` / `incomplete` / `unstarted` |
| `elapsed_s`, `retries` | Seconds from prompt end to finish; count of new searches or recaptures |
| `help_or_barrier` | Controlled category only (e.g., `focus_order`, `button_label`, `speech_overlap`, `framing`, `stop_discovery`, `none`) |
| `read_question_correct` | `yes` / `no` / `na` (never record the spoken answer) |
| `stop_or_blank_success` | `yes` / `no` / `na` |

### Optional Week 2 early review (T01, simulated speech)

- Not required to pass G1, but recommended if a volunteer or instructor is available ([D19](../decisions.md#d19--early-feedback-and-absent-trials)).
- With TalkBack on and airplane mode enabled, start from Home in each mode. In **Find an item**, activate a simulated item, interrupt its speech with **Stop**, and choose **Back to Home**. In **Read text**, activate the simulated capture, interrupt the fixed sentence with **Stop**, and choose **Back to Home**. Label the speech **simulated** explicitly.

---

## 2. Desk/reach COCO candidate object list

Per [D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr), only seated desk/reach COCO classes are candidates. **Exact COCO label names and actual availability in EfficientDet-Lite0 / Lite2 will be verified in W03-A** before any UI button is exposed (`FIND-1`).

| Priority | Proposed item | Variation plan for lighting & robustness | Dev set (W03–W04) | Val set (W09–W10) | Held-out set (W13–W14, keep separate!) |
| --- | --- | --- | --- | --- | --- |
| Primary 1 | `bottle` | Clear plastic, opaque steel/coloured, matte vs. glossy, upright vs. capped | Not collected | Not collected | Not collected |
| Primary 2 | `cup` | Ceramic mug, paper/plastic cup, patterned vs. plain, with/without handle visible | Not collected | Not collected | Not collected |
| Primary 3 | `book` | Thick paperback, thin notebook, bright vs. dark cover, matte vs. glossy | Not collected | Not collected | Not collected |
| Primary 4 | `laptop` | Closed vs. open lid, dark vs. silver chassis, angled slightly | Not collected | Not collected | Not collected |
| Backup 1 | `bowl` | Ceramic vs. steel, empty, light vs. dark | Not collected | Not collected | Not collected |
| Backup 2 | `keyboard` | Compact black vs. silver/white, wired vs. wireless | Not collected | Not collected | Not collected |
| Backup 3 | `mouse` | Black matte vs. light/glossy, wireless | Not collected | Not collected | Not collected |
| Backup 4 | `remote` | Standard TV/AC remote, matte dark vs. white | Not collected | Not collected | Not collected |

**Excluded classes (do NOT add without a new decision):**
- `chair` — room-level item, dropped from desk/reach scope (D12).
- `cell phone` — awkward because the user is holding the phone (D12).
- `keys`, `wallet`, `glasses`, `pens` — non-COCO items absent from standard EfficientDet-Lite label maps (D12).

**Split rule:** Use **different physical instances** for Held-out (W13–W14) than for Development/Validation. If a duplicate-zone test needs two similar items, record both instances together inside the same split.

---

## 3. Ten synthetic campus-style practice notices (`P01`–`P10`)

**Split boundary:** These 10 notices are for **Development and Practice only** (W07–W08, optional W08 T08 walkthrough, demo rehearsal). **Do NOT reuse any of `P01`–`P10` in the 20 unseen held-out notices (`H01`–`H20`, authored separately in W13-A).** All text is pure synthetic campus-style English with zero personal identifiers, real emails, real phone numbers, or third-party flyers ([D17](../decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)).

**Recommended print specification (not yet printed; estimated within ₹0–200 team budget):**
- White matte A4 or A5 sheet, landscape or portrait (single column only).
- Left-aligned plain sans-serif font (e.g., Inter, Roboto, or Arial), 16–18 pt body, 1.4 line spacing.
- High-contrast black text on white background; **no** logos, borders, icons, watermarks, tables, or second columns.
- Label the **back** of each sheet lightly with its ID (`P01`–`P10`) so the front stays pure notice text.

### Manifest

NFC code-point counts use the default normalization rule in [evaluation/README.md](../evaluation/README.md#reading-protocol) (Unicode NFC, whitespace runs collapsed to one space, outer whitespace trimmed, case and punctuation retained).

| ID | Topic | Sentences | NFC chars | T08 comprehension question | Factual answer key | Printed? |
| --- | --- | ---: | ---: | --- | --- | --- |
| `P01` | Library evening hours | 4 | 178 | What time does the central library close on weekdays? | 7:30 PM | Not printed |
| `P02` | Seminar room change | 4 | 164 | Which room hosts Friday's guest seminar? | Room 304, Block B | Not printed |
| `P03` | Lab notebook check | 4 | 176 | When is the next electronics lab notebook check? | Tuesday at 2:00 PM | Not printed |
| `P04` | Printing desk maintenance | 4 | 175 | Where should students print sheets while the main desk is closed? | Counter 2 in the annex | Not printed |
| `P05` | Shuttle timing update | 4 | 172 | What time does the afternoon campus shuttle depart? | 4:15 PM | Not printed |
| `P06` | Project draft submission | 5 | 201 | How should the Semester 6 progress draft be named? | Group code and week number | Not printed |
| `P07` | Water cooler cleaning | 4 | 197 | When is the second-floor water cooler available again? | 11:00 AM tomorrow | Not printed |
| `P08` | Quiet reading room rule | 4 | 177 | Where should students take voice calls near the reading room? | Outside in the hallway | Not printed |
| `P09` | Workshop seat confirmation | 4 | 181 | Which room and wing will host the afternoon accessibility workshop? | Room 108, East Wing | Not printed |
| `P10` | Lost-and-found desk hours | 4 | 186 | On which days is the lost-and-found desk closed? | Saturday and Sunday | Not printed |

### Exact reference texts (copy-paste to print)

- **P01:**
  > Central Library Notice. The reading hall stays open until 7:30 PM from Monday to Friday. On Saturday the desk closes at 4:00 PM. Please return borrowed books before closing time.
- **P02:**
  > Seminar Update. Friday's guest lecture has moved from Room 201 to Room 304 in Block B. The session still begins at 11:00 AM. Doors open ten minutes before the talk.
- **P03:**
  > Electronics Lab Reminder. Bring your bound lab notebook for checking on Tuesday at 2:00 PM. Each entry must include the date and circuit title. Loose sheets will not be graded.
- **P04:**
  > Printing Desk Notice. The main print counter is closed today for routine servicing. Please use Counter 2 in the annex building until 5:00 PM. Standard page limits still apply.
- **P05:**
  > Campus Shuttle Timing. The afternoon bus from the main gate now departs at 4:15 PM instead of 4:00 PM. Morning pickup times stay the same. Please arrive five minutes early.
- **P06:**
  > Project Draft Notice. Semester 6 groups must submit one printed summary before Thursday noon. Name your file with the group code and week number. Late copies need faculty approval. Keep one spare copy.
- **P07:**
  > Maintenance Notice. The second-floor water cooler is shut off for scheduled cleaning tonight. Fresh drinking water will be ready by 11:00 AM tomorrow. Please use the ground-floor station meanwhile.
- **P08:**
  > Quiet Zone Reminder. The third-floor reading room is reserved for silent study all day. Please set phones to silent before entering. Take all voice calls outside in the hallway.
- **P09:**
  > Workshop Reminder. The afternoon accessibility workshop meets in Room 108 of the East Wing. Check-in starts at 1:45 PM with no extra fee. Bring a notebook if you wish to take notes.
- **P10:**
  > Lost and Found Hours. Unclaimed desk items are held at the front office desk near Gate 1. Collection hours are 10:00 AM to 3:00 PM on weekdays. The desk is closed on Saturday and Sunday.

### Separate negative & out-of-scope physical samples (do NOT mix into primary CER)

| Sample ID | Description | Purpose | Status |
| --- | --- | --- | --- |
| `NEG-BLANK-01` | Completely blank white A4/A5 sheet | T04 / T08 blank-page rejection & recovery | Not prepared |
| `OOS-TABLE-01` | Simple 3-column synthetic class timetable (grid) | Document out-of-scope table behavior ([D14](../decisions.md#d14--read-scope-quality-gate-and-sentence-playback)) | Not prepared |
| `OOS-2COL-01` | Simple 2-column synthetic campus flyer | Document out-of-scope multi-column behavior | Not prepared |
| `OOS-HAND-01` | 2 short handwritten sentences on lined paper | Document out-of-scope handwriting behavior | Not prepared |

---

## 4. Reviewer and volunteer availability / access gap tracker

> **Important:** Per project rules, AI must never contact participants or imply approval. **No one has been contacted, scheduled, or confirmed yet.** Developer A owns outreach when authorized by the team.

| Candidate role | Outreach owner | Support / expense check | Contact status | Availability / access gap | Consent obtained? |
| --- | --- | --- | --- | --- | --- |
| Accessibility volunteer (TalkBack user, seated) | A | Agree within ₹0–800 team travel/support cap before scheduling | **Not contacted** | Pending outreach | No |
| Faculty advisor / course instructor (task wording & ethics review) | A | ₹0 (on campus) | **Not contacted** | Pending outreach | No |
| Second accessibility reviewer (optional W02/W08 early feedback) | A | Agree before scheduling | **Not contacted** | Pending outreach | No |

**Fallback if access is unavailable:** Record the access gap honestly in [progress.md](../progress.md) and frame findings strictly as a **technical prototype** tested internally (sighted teammates testing with the screen covered cannot establish usefulness for blind users).

---

## 5. Draft consent & session-info sheet (DRAFT — human review required)

> **Not approved for use yet.** Have your faculty advisor / project team review wording, retention end date, and local institutional norms (part of Q4) before printing or sharing with any participant.

- **Project title:** Drishti — Offline visual assistance prototype (Semester 6 student project, Brainware University).
- **What you will be asked to do:** While seated at a desk, try two tasks on a test Android phone in airplane mode: (1) find a familiar desk object's direction inside the camera image (left, centre, or right), and (2) capture and listen to a short printed notice. You do not need to walk, stand, or reach for objects.
- **What the app does and does not do:** All processing runs locally on the phone. It does not identify hazards, traffic, medicine, or currency, and it cannot guide movement.
- **Privacy & recordings:** By default, no photos, camera frames, recognised text, voice recordings, or videos are saved. Notes record only an anonymous session code, task outcome, timing, retries, and general barrier categories — never your name, contact details, or spoken answers. Any separate audio/video recording requires separate written permission and is **not** required to participate.
- **Voluntary participation & withdrawal:** Taking part is completely voluntary. You can pause, skip any task, press **Stop**, or leave at any time without penalty or explanation. You may ask for your anonymous session notes to be deleted up to the retention end date (**TBD — set before Q4 freeze**).
- **Support & expenses:** Any agreed local travel or support reimbursement (within the team's planned budget) will be confirmed **before** the session.
- **Contacts / deletion owner:** **TBD — fill in team lead / faculty contact offline; do not commit personal phone numbers or emails to Git.**
- **Participant confirmation (paper copy only, stored strictly outside Git):** `[ ] Voluntary participation understood` · `[ ] No recording unless separately agreed` · `[ ] Questions answered` · Date / Signature (keep off Git).
