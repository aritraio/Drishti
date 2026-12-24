# Data and asset handling

## Default behavior

Camera pixels, text, boxes and speech content remain in memory for the active task only. Do not save screenshots, raw notices, model input dumps, transcripts, audio, identities or private paths in logs, reports, Git or AI prompts. Use synthetic examples when debugging. Review exception messages and diagnostics as well as ordinary output.

## Local evaluation records

Use a local, access-controlled location outside the checkout. Enable recording only for planned trials. Keep the run configuration in a [run note](templates/run.md). Suggested fields follow.

| Field | Allowed value |
| --- | --- |
| trial_id | Anonymous case code without initials or participant mapping |
| mode, condition | Find or Read, lighting band, orientation and script when relevant |
| expected | Verified class and zone, absent, or an anonymous notice reference ID |
| prediction | Class and zone, no cue, retry, failure or numeric edit counts. Never recognised text |
| latency_ms | Measured duration or missing with reason |
| success, error | Outcome flag and controlled failure category |

Keep separate usability observations limited to anonymous task codes, attempts, duration, help and barrier categories. Set who can access material, retention end date and deletion owner before collection. Agree on participation, support, expenses, withdrawal and recording permissions before a session. Consent to a task does not itself authorize recording or redistribution.

For paired comparisons prefer approved synthetic materials or an in-memory detection stream. Any separately collected clip requires a defined purpose, permission, restricted storage and deletion plan. No routine app recording. Publish only reviewed aggregates or safe synthetic examples. If sensitive material appears, stop sharing it, remove it from pending changes and alert the project owner for remediation.

## Asset register

Before adding any model, language pack, example or dependency, record the following in a reviewed entry. No assets have been selected yet.

- Name, purpose, upstream source, version, file size and integrity identifier where available.
- Licence, redistribution permission, attribution text and whether bundled or installed separately.
- Compatible runtime, label map or script, required preprocessing and offline setup check.
- For evaluation materials record origin, permission scope, case groups, split, exclusions, label reviewer and known limitations without personal data.

If redistribution is unclear, keep the asset out of Git and the distributable package pending resolution. Use a cleared substitute or document permitted local acquisition. Verify that the resulting offline setup is reproducible.
