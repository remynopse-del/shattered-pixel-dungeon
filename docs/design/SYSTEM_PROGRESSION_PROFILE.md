# System progression profile and event history

## Purpose

This is the first data-only implementation step in the progression migration. It gives the Hero a save-persisted place to record System rank/attribute state and a source-linked history of progression events without activating unverified advancement rules.

## Stored state

- Overall rank: `UNKNOWN`, `NORMAL`, `IRON`, `BRONZE`, `SILVER`, `GOLD`, or `DIAMOND`.
- Four independent attribute tracks: Power, Speed, Spirit and Recovery. Each stores its own rank and sublevel.
- Individual ability tracks, keyed by Essence ID and ability ID, store the source-observed ability type label, rank, subrank and progress percentage separately. Each observation retains provenance and a source reference. Unknown type is an empty string; unknown subrank/progress use `-1`; values are never calculated or awarded by this profile.
- `SystemAbilityProgression` connects observations to the Hero's existing four Essence identity slots. It rejects an observation for an Essence the Hero does not currently have. Ability IDs and type labels remain source-supplied: this adapter does not yet validate them against a complete, source-reviewed ability catalogue, nor invent the Essence's five ability names or effects.
- Unknown rank/sublevel values remain explicit. A sublevel of `-1` means unknown, not zero.
- Existing numeric starting attributes and four Essence identity slots remain separate Hero fields; this profile does not duplicate or reinterpret them.
- Append-only progression events record training, ability use, mastery, Essence absorption, attribute advancement, rank thresholds and challenge outcomes.
- Each event stores an ID, sequence, subject, provenance, source reference, explanatory detail and verification/runtime-approval flags.

## Provenance and execution boundary

Provenance is one of:

- `LAW_VERIFIED`
- `BOOK_CANON`
- `INFERENCE`
- `GAME_DESIGN`
- `UNKNOWN`

A record can be marked executable when it is a verified, explicitly approved book-canon rule. Book canon is the primary rules authority for this project. A verified and explicitly approved Scofox/LAW record may also pass as a secondary implementation cross-check. Inference, original game design and unknown records cannot pass this gate. This is a fail-closed metadata gate, not an ability or modifier executor; the event ledger never applies effects.

Book-derived rules should be implemented from the books first, preserving scope, conditions, exceptions and contradictions across volumes. Scofox/LAW may clarify project-specific implementation constraints or expose conflicts, but it does not silently override the books. If a genuine conflict remains, record it for review rather than silently merging the rules. Missing or invalid provenance is restored as `UNKNOWN`; restored events are rechecked against the same book-primary gate.

## Static ability-definition layer

`SystemAbilityDefinition` is immutable catalogue metadata, separate from the Hero save profile. It stores Essence and ability IDs, descriptive name/type, description, classifications, resource-cost and cooldown labels, rank-specific effect descriptions, an optional ability-specific advancement gate, provenance, source reference and review flags. Rank effects and classifications are defensively copied and exposed as unmodifiable collections.

Definitions do not award progression, execute effects, or populate a character's ability list. Per-character rank/subrank/progress remains in `SystemProgressionProfile.AbilityTrack`. Missing cost, cooldown, effect or gate information remains blank/unknown rather than being guessed. A definition passes the metadata eligibility gate when it is verified and explicitly approved as `BOOK_CANON` (primary authority) or `LAW_VERIFIED` (secondary cross-check). This gate is not an effect executor. Inference, game-design and unknown definitions remain reference-only.

No named ability definitions are being bulk-imported from the current book notes: the catalogue needs individually reviewed source records, and the Library inventory flags some email-discovered book attachments as requiring source/permission review. This avoids treating an earlier summary or a fan list as a verified primary-source record.

## Deliberate non-goals

This phase does not:
- award rank, attribute sublevels, ability progress or experience;
- calculate rank thresholds or percentage progress;
- infer an ability rank, subrank or progress value from use, training or elapsed time;
- treat a character's Essence ability set as the guaranteed ability list for every holder of that Essence;
- apply one ability's rank cap to other abilities;
- derive a universal attribute formula;
- apply rank-disparity protection or combat modifiers;
- change the inherited level/XP system or its dependencies;
- replace legacy save fields.

The existing 44-point starting-attribute budget remains provisional and is not mapped to attribute ranks/sublevels. Book Three (PDF p. 122) and Book Five (Chapter 4) each show Jason's 20 abilities with independent types, ranks, subranks and progress. The later snapshot demonstrates that one ability can reach Silver while others remain Bronze. Book Five also records ability-specific attribute-rank caps for Midnight Eyes and Shadow of the Reaper; these are per-ability observations, not universal gates. Book Seven discusses how Essence/Awakening Stone choices and their order can influence acquisition without guaranteeing a result. Therefore, do not hardcode a fixed five-ability set for every Essence. Store character-specific, source-observed ability identities and progression only.

## Save compatibility

The profile is stored as an optional Hero bundle entry. If a save predates this field, Hero restores a fresh profile with unknown rank and sublevel values. Existing legacy level, XP, HP, talents, class data, equipment and Essence identity fields are left untouched.

## Next mechanics stages

1. Keep the Book 3/Book 5 character snapshots and Book 8 ability-panel examples as reference-only definitions; do not import them as a generic player loadout.
2. Add a reviewed source/rule registry adapter so verified, explicitly approved book-canon rules can drive progression; use Scofox/LAW as secondary cross-checks.
3. Add explicit event producers for training, ability mastery, Essence absorption and challenge outcomes; producers record facts but do not invent rewards.
4. Reconcile attribute and ability progression gates against the primary books and Scofox/LAW sources.
5. Only after numeric rules are verified and approved, add deterministic progression resolution.
6. Migrate visible level/XP UI and inherited combat dependencies separately, with old-save regression coverage.

## Validation still required

- Run Android core tests and debug APK assembly on this branch.
- Test restoration of old saves without the profile key and round-trip saves with all four tracks and event history.
- Device-test save/load and character progression UI before enabling any player-facing progression changes.
