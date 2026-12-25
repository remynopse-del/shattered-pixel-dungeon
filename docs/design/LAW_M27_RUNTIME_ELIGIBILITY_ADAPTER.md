# LAW M27 runtime eligibility adapter — record compatibility

## Purpose

This milestone adds a typed Java boundary for the LAW M27 rule-record shape. It is still metadata-only: it does not interpret effects, calculate attributes or combat, mutate progression, or activate any gameplay rule.

## Source comparison

Compared against the LAW Dungeon M27 sources:

- `Scripts/Rules/RuleRecord.gd` defines `rule_id`, `title`, `evidence_class`, `source_id`, `status`, `executable`, `approved_for_runtime`, and `constraints`.
- `Scripts/Rules/RuleRegistry.gd` registers records by `rule_id` and delegates eligibility to `RuleRecord.is_executable()`.
- `docs/ARCHITECTURE.md` lists the evidence classes `book_canon`, `law_verified`, `inference`, `game_design`, and `unverified`.
- The M27 Python test commit checks the status values `reference_only`, `pending_review`, `verified`, and `rejected`.

The Java record now preserves those field names semantically, including the title, source ID and constraints. Wire enum values are converted explicitly. Unsupported values such as `community` are rejected rather than silently mapped into another evidence class.

## Eligibility

A rule is allowed only when all of the following hold:

- Evidence class is `law_verified`.
- Status is `verified`.
- `executable` is true.
- `approved_for_runtime` is true.
- `source_id` is non-empty.

Unknown IDs, duplicate IDs, missing sources, book observations, inference, original game design, unverified evidence and incomplete approval states fail closed.

## Schema limitation

The LAW M27 milestone test references `Data/Rules/rule_record.schema.json`, but that schema file was not retrievable at the inspected repository ref. Therefore this milestone mirrors the checked-in GDScript record model and the visible test contract; it does **not** claim complete JSON Schema parity or a production content loader. The loader accepts an already-decoded map and strictly checks field types and known enum values. A golden-fixture suite against the actual JSON schema remains a required follow-up once that schema is available.

## Scope boundaries

- No rule catalogue is bundled.
- No book-derived or provisional rule is promoted.
- No numeric formula, damage effect, attribute modifier, ability resolver, loot rule or progression rule is implemented.
- No networking or external Scofox service is required at runtime.
- The adapter still has no callers in the playable game.
- No schema or LAW source file was modified by this PR.

## Validation

JUnit coverage includes unknown/duplicate IDs, missing source, every evidence category, reference-only and pending-review statuses, non-executable and unapproved records, valid eligibility, decoded LAW record mapping, preservation of title/source/constraints, and malformed or unsupported field values.

The next safe step is to retrieve or add the authoritative LAW JSON Schema and shared golden fixtures. Gameplay integration remains blocked until actual LAW records are verified and approved.
