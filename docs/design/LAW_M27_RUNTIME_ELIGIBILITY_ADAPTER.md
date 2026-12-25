# LAW M27 runtime eligibility adapter — JSON Schema parity

## Authoritative source

Compared directly with the current default-branch files in the user's private LAW repository:

- `Data/Rules/rule_record.schema.json` (JSON Schema draft 2020-12).
- `Scripts/Rules/RuleRecord.gd`.
- `Scripts/Rules/RuleRegistry.gd`.
- `docs/ARCHITECTURE.md`.

The schema requires non-empty `rule_id`, `title`, and `source_id`; the evidence and status enums; and boolean `executable` and `approved_for_runtime`. `constraints` is optional but, when present, must be an array of strings. Additional properties are forbidden.

The schema's conditional rule allows both runtime flags to be true only for `law_verified` + `verified`. Every other record must set both flags false.

## Java implementation

The decoded-map adapter mirrors those constraints: required/non-empty strings, known enums, strict booleans, optional-but-non-null string-array constraints, no unknown keys, and the conditional approval rule. It is metadata validation only.

## Validation

JUnit fixtures cover a fully eligible LAW record; all four non-LAW evidence classes; reference-only, pending-review and rejected statuses; missing required fields; unknown fields; null or malformed constraints; malformed booleans; unsupported enum values; contradictory approval flags; duplicate IDs; and blank IDs.

## Scope boundary

No effects are interpreted. No game rules, combat, progression, attributes, loot, encounters, or other gameplay behaviour are activated. The adapter still has no gameplay callers. The LAW repository is read-only in this task; no LAW files were changed.

This is parity with the checked-in M27 schema's relevant record validation, not a general-purpose JSON Schema engine or a production content loader.
