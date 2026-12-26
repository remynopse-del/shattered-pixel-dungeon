# HWFWM Ability Catalogue — ingestion and authority rules

Status: **schema plus one verified primary-source snapshot.** The 20-ability Book Three snapshot is stored separately in `hwfwm-book3-jason-ability-snapshot.json`. It is a character observation, not a universal Essence catalogue.

This catalogue is the research boundary between source observations and executable game rules. It is deliberately separate from the existing community-indexed Essence pool in `SystemCharacterCreation`.

## Source intake status

The user has explicitly authorised use of HWFWM Books 1–9 information for this project. Use concise paraphrases and structured factual data; do not reproduce lengthy passages. Source availability is a separate issue: the current Library inventory confirms extracted primary text for Books 1, 2, 3, 4 and 6; Book 5 is marked absent, and the current inventory does not confirm Books 7–9. Check Gmail and Library for those volumes before treating them as available. Existing Codex notes are research leads; primary-source facts must retain exact book/chapter/page references.

Do not claim Books 1–9 have all been reviewed. The supplied corpus is incomplete and chapter-level processing remains in progress.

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

- **Book 3, PDF page 122:** 20 individually listed abilities for Jason Asano across Dark, Blood, Sin and Doom Essences, including the displayed ability type, Iron subrank and progress percentage. Structured in `hwfwm-book3-jason-ability-snapshot.json` and marked `BOOK_CANON` / `VERIFIED` / `REFERENCE_ONLY`.
- The snapshot is not a universal catalogue, not a player starting build, and not permission to infer the effects of other abilities.
- No general random ability pool, effect database, progression formula or runtime unlock list is approved yet.
