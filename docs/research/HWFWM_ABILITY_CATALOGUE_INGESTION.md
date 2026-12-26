# HWFWM Ability Catalogue — ingestion and authority rules

Status: **schema plus one verified primary-source snapshot.** The 20-ability Book Three snapshot is stored separately in `hwfwm-book3-jason-ability-snapshot.json`. It is a character observation, not a universal Essence catalogue.

This catalogue is the research boundary between source observations and executable game rules. It is deliberately separate from the existing community-indexed Essence pool in `SystemCharacterCreation`.

## Source intake status

The user has explicitly authorised use of HWFWM Books 1–9 information for this project. Use concise paraphrases and structured factual data; do not reproduce lengthy passages. Books 1, 2, 3, 4 and 6 were already in the Library; Books 5, 7, 8 and 9 were recovered from Gmail attachments and inspected in the working session. All nine volumes are now available as source material for targeted research, but chapter-by-chapter processing remains incomplete. Existing Codex notes are research leads; primary-source facts must retain exact book/chapter/page references.

Do not claim Books 1–9 have all been reviewed. The source corpus is now available, but the chapter-level audit remains in progress.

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

- **Book 3, PDF page 122:** 20 individually listed abilities for Jason Asano across Dark, Blood, Sin and Doom Essences, including the displayed ability type, Iron subrank and progress percentage. Structured in `hwfwm-book3-jason-ability-snapshot.json`.
- **Book 3, PDF pages 128–129:** Midnight Eyes advances from Iron 9 to Bronze 0, reveals a Bronze effect and has an ability-specific all-four-attributes-Bronze advancement gate.
- **Book 3, PDF pages 297–299:** the text distinguishes magical saturation (manifestation quantity/frequency) from magical density (manifestation rank and other magical behaviour). These are separate world-state concepts; no numeric formula is supplied.
- **Book 3, PDF pages 485–486:** qualitative Power, Speed and Spirit attribute effects at Bronze are described, along with the need for adaptation/training.
- **Book 3, PDF page 633:** Power Thief is stored as a verified, source-linked ability observation in `hwfwm-book3-power-thief-ability.json`; its Essence mapping is left unknown and it remains unapproved for runtime.
- Expanded paraphrased notes are in `HWFWM_BOOK3_SYSTEM_MECHANICS_NOTES.md`.
- **Book 5, Chapter 4:** a later Jason sheet records the same 20 abilities at different progression states; Midnight Eyes has reached Silver while most others remain Bronze. The chapter also gives an ability-specific attribute-rank cap and narrative progression-time estimates. Structured in `hwfwm-book5-jason-ability-snapshot.json`.
- **Book 5, Chapter 15:** Shadow of the Reaper reaches Silver 0, with a familiar/ritual/summon panel, rank-specific vessel effects, extreme mana cost and a separate all-attributes-Silver cap. Structured in `hwfwm-book5-shadow-of-the-reaper-ability.json`.
- **Book 8, Chapter 7:** Mantle of Retribution supplies an ability-panel example with Karmic Essence, spell type, boon/retributive classifications, mana cost, cooldown, current rank and tier-specific effects. Structured in `hwfwm-book8-mantle-of-retribution-ability.json`.
- A Book 3-to-Book 5 progression comparison is stored in `hwfwm-jason-book3-to-book5-progression-comparison.json`.
- These are character-specific snapshots and ability examples, not a universal catalogue or player starting build. No general random ability pool, universal Essence-to-five-abilities mapping, progression formula or runtime unlock list is approved yet.
