# Evaluation protocol

This is a proposed protocol, with no results. Resolve Q4 in [decisions](../decisions.md) and date a frozen copy or record its revision before final testing. Use [test cards](test-cards.md) and a [run note](../docs/templates/run.md).

## Separate the evidence

1. **Development** uses controlled stills, synthetic sequences and ten synthetic campus-style practice notices ([D17](../decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)). Discover labels and obvious failures.
2. **Validation** uses separate objects and pages to tune confidence, stability, dark-frame, multi-zone, quality thresholds and cooldown. Select the configuration here.
3. **Held-out evaluation** uses different physical instances and unseen synthetic campus-style print layouts (zero personal data or third-party flyers; a tiny approved subset may live in Git as the demo fixture). Group related crops, frames and copies together. Freeze case IDs, conditions, scoring and build before viewing results. Both owners independently check a sample of labels and resolve disagreements.
4. **Usability** records task completion and assistance independently of algorithm accuracy. Keep internal, simulated and consented volunteer evidence separate.

Plan **40 item trials including absences** and **20 unseen synthetic campus-style notices**. A proposed allocation is 30 present trials balanced across thirds and 10 absent trials with plausible distractors. Rotate supported desk/reach COCO classes (no `chair`, `cell phone` or non-COCO items — [D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr)) and lighting and document any imbalance. Predeclare clear English and challenge subsets. Keep blank-page negative controls distinct from nonempty references. Record actual counts and exclusions. Post-MVP scripts (Hindi/Bengali) need their own cases.

## Item protocol

Fix camera position and ground truth for each trial. Start timing at confirmed request with the scene ready. Use a consistent observation window, proposed as five seconds for primary scoring and ten seconds total for late or false cues. Record audible-onset timing using `UtteranceProgressListener.onStart()` as the automated proxy, validated once with a stopwatch sanity check for speaker lag ([D16](../decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)). Document timing resolution, the proxy limitation and distinguish a queued request from `onStart()`. Mark an unavailable timestamp missing.

- **Primary rate** = present trials whose first directional announcement names the correct item and zone within five seconds / all present trials. Wrong-first, late, crash, silence and timeout are failures. Target ≥80%.
- **Wrong directions** — report wrong-zone cues and present trials affected / all present trials. Count wrong-item errors separately. Do not erase a wrong cue after a correct one.
- **Absent errors** = absent trials with any false target cue / all absent trials. Also report total false cues and the observation duration. For the live three-frame policy, propose at most **1 of 10** absent trials with a false claim over ten seconds each. Count directions and multiple-item warnings as claims. Exclude search confirmations, image-quality warnings and ticks. Two false cues in one trial count as one affected trial and two cues. Two affected trials miss the target. Report incomplete windows and any observed errors. Leave the target unverified if fewer than ten full windows are available. Keep shadow outputs separate. Silence on absent cases cannot inflate the primary rate.
- **Latency** — per trial measure request to first correct spoken cue, even after an initial mistake. Report median and nearest-rank p95 of observed durations, number timed and number without a correct cue. Never assign zero to missing results. With no successes report unavailable.

Compare immediate (1-frame) and three-frame policies via **dual-policy in-memory shadow evaluation** on the identical live detection stream ([D16](../decisions.md#d16--dual-policy-shadow-evaluation-and-latency-measurement)): run the detector once per frame, feed both policies simultaneously in memory, and save only anonymous per-frame event logs strictly outside Git (no images or clips). Hold model, crop and other settings constant. Report paired errors and policy delay, then run separate live passes to measure audible latency (`onStart()`). State clearly which figures come from shadow logic vs. live speech.

## Reading protocol

Scope primary reading scoring strictly to plain single-column synthetic campus-style English notices ([D14](../decisions.md#d14--read-scope-quality-gate-and-sentence-playback), [D17](../decisions.md#d17--ui-toolkit-voice-locale-and-synthetic-notices)). Document tables, multi-column flyers, handwriting and decorative letterheads separately as out-of-scope failures/exclusions. Freeze line order, whitespace, case, punctuation and character segmentation conventions before comparing. Proposed default is Unicode NFC, whitespace runs reduced to one space, outer whitespace removed, case and punctuation retained, Unicode code points counted. Report each script and lighting condition separately.

**CER = sum of insertions, deletions and substitutions / sum of reference characters** using minimum edit distance across each aligned reference and prediction pair, then pooling counts. A failed nonempty capture counts as deletion of the full reference. A blank reference has no CER denominator. Report blank-page and dark-frame rejections separately. Target below 10% on clear English. Compute in memory with controlled material and retain counts only. Human reading-order observations supplement the score.

## Seated task scoring

Use T08 with consent and the [data rules](../docs/data.md). Week 2 can check focus and interruption with simulated speech. Week 8 can try both tasks on practice material. Keep early feedback, internal checks and formal volunteer runs separate. Record an access gap if a review is unavailable. No early review is required to advance a gate.

Start each task at Home after the instruction. Allow retries within the same attempt. Stop timing at completion or when the attempt ends.

- **Find** succeeds when the person selects the requested item and reports its correct image zone from the spoken cue. Use a single verified target and known zone. No reaching is required.
- **Read** succeeds when the person captures an unfamiliar practice or evaluation notice as appropriate, hears it in order and answers a predefined question about it. Record correctness only. Check blank-page recovery separately by observing whether the person retries successfully.
- **Stop** gets a separate check during active speech in each mode. Count success when the person independently activates Stop, app output ceases immediately, the correct mode remains open and no stale output follows. Report successes over attempted checks by mode.

For each task report independent completions / all started attempts with retained consent. Count assisted completions and incomplete attempts separately. Report unstarted cases separately. Record elapsed time, retries (new search or recapture), help and barrier categories. For example, two independent completions, one assisted completion and one incomplete attempt give 2/4 independent completion even if one person retried. Keep these measures separate from detector and OCR scores.

## Performance and reporting

Compare **EfficientDet-Lite0 vs. EfficientDet-Lite2** (changing one variable; evaluate frame rate separately if needed) in two ten-minute continuous-inference runs on the same portrait-locked phone ([D12](../decisions.md#d12--desk-item-scope-detector-family-and-bundled-ocr), [D15](../decisions.md#d15--stop-navigation-portrait-lock-and-audio-coordination)). Record start conditions, power state, lighting, model, processed and dropped counts, latency distribution, errors, heat symptoms and early termination. Compare early and late intervals. Select the fastest stable setting that preserves accuracy and responsiveness. Repeat T07 from cold launch.

Summarise by class, zone, lighting, script and configuration with counts beside percentages. Report missed targets, missing checks and sample limits. Reproduce one calculation independently. Retain the original score if a fix requires a rerun and flag any reuse of seen cases.
