# Evaluation protocol

This is a proposed protocol, with no results. Resolve Q4 in [decisions](../decisions.md) and date a frozen copy or record its revision before final testing. Use [test cards](test-cards.md) and a [run note](../docs/templates/run.md).

## Separate the evidence

1. **Development** uses controlled stills, synthetic sequences and ten practice notices. Discover labels and obvious failures.
2. **Validation** uses separate objects and pages to tune confidence, stability, quality thresholds and cooldown. Select the configuration here.
3. **Held-out evaluation** uses different physical instances and unseen print layouts. Group related crops, frames and copies together. Freeze case IDs, conditions, scoring and build before viewing results. Both owners independently check a sample of labels and resolve disagreements.
4. **Usability** records task completion and assistance independently of algorithm accuracy. Keep internal, simulated and consented volunteer evidence separate.

Plan **40 item trials including absences** and **20 unseen notices**. A proposed allocation is 30 present trials balanced across thirds and 10 absent trials with plausible distractors. Rotate supported classes and lighting and document any imbalance. Predeclare clear English and challenge subsets. Keep blank-page negative controls distinct from nonempty references. Record actual counts and exclusions. Additional scripts need their own cases.

## Item protocol

Fix camera position and ground truth for each trial. Start timing at confirmed request with the scene ready. Use a consistent observation window, proposed as five seconds for primary scoring and ten seconds total for late or false cues. Time the onset of audible speech, distinguishing it from a queued request. Document timing resolution and measurement method. Mark an unavailable timestamp missing.

- **Primary rate** = present trials whose first directional announcement names the correct item and zone within five seconds / all present trials. Wrong-first, late, crash, silence and timeout are failures. Target ≥80%.
- **Wrong directions** — report wrong-zone cues and present trials affected / all present trials. Count wrong-item errors separately. Do not erase a wrong cue after a correct one.
- **Absent errors** = absent trials with any false target cue / all absent trials. Also report total false cues and the observation duration. Silence on absent cases cannot inflate the primary rate.
- **Latency** — per trial measure request to first correct spoken cue, even after an initial mistake. Report median and nearest-rank p95 of observed durations, number timed and number without a correct cue. Never assign zero to missing results. With no successes report unavailable.

Compare immediate and three-frame policies on identical approved clips or the same in-memory detection sequence. Hold model, crop and other settings constant. Report paired errors and delay. State whether a comparison used replay or live speech. Offline replay of detections alone cannot establish audible latency.

## Reading protocol

Use reference text from approved evaluation materials. Freeze line order, whitespace, case, punctuation and character segmentation conventions before comparing. Proposed default is Unicode NFC, whitespace runs reduced to one space, outer whitespace removed, case and punctuation retained, Unicode code points counted. Report each script and lighting condition separately.

**CER = sum of insertions, deletions and substitutions / sum of reference characters** using minimum edit distance across each aligned reference and prediction pair, then pooling counts. A failed nonempty capture counts as deletion of the full reference. A blank reference has no CER denominator. Report blank-page false readings separately. Target below 10% on clear English. Compute in memory with controlled material and retain counts only. Human reading-order observations supplement the score.

## Performance and reporting

For each of two frame rates or input sizes run ten minutes of continuous inference on the same phone. Change one variable. Record start conditions, power state, lighting, model, processed and dropped counts, latency distribution, errors, heat symptoms and early termination. Compare early and late intervals. Select the fastest stable setting that preserves accuracy and responsiveness. Repeat T07 from cold launch.

Summarise by class, zone, lighting, script and configuration with counts beside percentages. Report missed targets, missing checks and sample limits. Reproduce one calculation independently. Retain the original score if a fix requires a rerun and flag any reuse of seen cases.
