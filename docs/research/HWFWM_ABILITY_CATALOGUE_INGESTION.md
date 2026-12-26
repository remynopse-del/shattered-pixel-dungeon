# HWFWM Ability Catalogue — ingestion and authority rules

Status: **schema only; no canonical ability entries are approved in this file yet.**

This catalogue is the research boundary between source observations and executable game rules. It is deliberately separate from the existing community-indexed Essence pool in `SystemCharacterCreation`.

## Source intake status

The current Library inventory records HWFWM Books 1–9 as discovered by email, with source/permission review pending. The inventory explicitly prohibits further full-text extraction until lawful source and permission are verified. Existing Codex notes are retained as research leads, not a substitute for re-opening and checking an authorised primary source.

Do not add new book-derived names, ability types, effects, costs, cooldowns, rank values or ability sets from those attachments while this gate remains unresolved.

## Record schema

Each candidate ability record should contain:

| Field | Meaning |
|---|---|
| `ability_id` | Stable internal identifier; do not use a guessed or recycled name. |
| `essence_id` | Exact Essence identifier from the separate Essence catalogue. |
| `display_name` | Exact source spelling once checked against an authorised source. |
| `ability_type` | Exact source label, or `UNKNOWN`; do not infer a type from the effect. |
| `source_class` | `BOOK_CANON`, `LAW_VERIFIED`, `COMMUNITY`, `INFERENCE`, `GAME_DESIGN`, or `UNKNOWN`. |
| `source_ref` | Book and chapter/scene, or document and section/page; must be specific enough to re-open. |
| `review_status` | `PENDING`, `VERIFIED`, `CONFLICTED`, or `REJECTED`. |
| `paraphrase` | Concise factual summary; no copied passages. |
| `rank_observed` | Rank explicitly shown or `UNKNOWN`. |
| `subrank_observed` | Explicit subrank or `UNKNOWN`. |
| `progress_observed` | Explicit percentage/value or `UNKNOWN`. |
| `mechanics` | Structured, source-backed fields for activation, target, range, duration, costs, cooldown, scaling, conditions, limitations and counters. Unknown fields stay unknown. |
| `implementation_status` | `REFERENCE_ONLY` until a separate LAW rule has been verified and approved for runtime. |

## Review workflow

1. **Intake:** create a candidate with `PENDING` status and a precise source reference. Do not add it to runtime selection.
2. **Primary-source check:** verify exact name, Essence association, type, rank and mechanics against an authorised edition. Record page/chapter/scene and whether the text is explicit exposition, System text, character belief or an observed one-off.
3. **Conflict check:** compare other reviewed volumes. Preserve conflicting observations; do not silently overwrite earlier records.
4. **Canon approval:** set `VERIFIED` only after the source check. A wiki, Reddit post or fan compendium can help locate a candidate but cannot independently establish book canon.
5. **LAW gate:** book-canon status does not make a mechanic executable. Only a separately verified Scofox/LAW rule with the required runtime approval can change `implementation_status` from `REFERENCE_ONLY`.
6. **Implementation:** connect the reviewed definition to the Hero's existing Essence identity. Keep the existing data-only progression ledger; do not infer ability effects or award progression from the catalogue.

## Authority separation

- **Book canon:** what an authorised primary text explicitly establishes or depicts.
- **Scofox/LAW:** the user's authoritative implementation rules. Keep exact rule references and approval separate from book citations.
- **Community:** fan wikis, Reddit and fan-built databases; discovery aids only.
- **Inference:** a reasoned interpretation that is not explicitly stated.
- **Game design:** original mechanics created for this implementation.

A book example is not automatically a universal rule. A community summary is not a book citation. A book observation is not automatically an executable LAW rule.

## Current approved data

**None.** This document defines the ingestion format only. The runtime catalogue must remain empty until source review is complete. Do not populate it with placeholder canon, assumed ability names, guessed type labels or fan-created combinations.
