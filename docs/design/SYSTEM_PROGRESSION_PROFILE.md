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

A record can only be marked executable when its provenance is LAW-verified and both verification and runtime approval are true. This is a fail-closed metadata gate, not an ability or modifier executor. The event ledger never applies effects.

Book observations are useful reference data but do not automatically become Scofox/LAW rules. Inferences and original game-design proposals remain labelled as such.

## Deliberate non-goals

This phase does not:
- award rank, attribute sublevels, ability progress or experience;
- calculate rank thresholds or percentage progress;
- infer an ability rank, subrank or progress value from use, training or elapsed time;
- derive a universal attribute formula;
- apply rank-disparity protection or combat modifiers;
- change the inherited level/XP system or its dependencies;
- replace legacy save fields.

The existing 44-point starting-attribute budget remains provisional and is not mapped to attribute ranks/sublevels. Book Three character-sheet observations support storing individual ability rank/subrank/progress, but do not establish a universal growth formula; the profile therefore stores only source-observed values.

## Save compatibility

The profile is stored as an optional Hero bundle entry. If a save predates this field, Hero restores a fresh profile with unknown rank and sublevel values. Existing legacy level, XP, HP, talents, class data, equipment and Essence identity fields are left untouched.

## Next mechanics stages

1. Add a reviewed source/rule registry adapter so only approved LAW rules can change progression state.
2. Add explicit event producers for training, ability mastery, Essence absorption and challenge outcomes; producers record facts but do not invent rewards.
3. Reconcile attribute and ability progression gates against the primary books and Scofox/LAW sources.
4. Only after numeric rules are verified and approved, add deterministic progression resolution.
5. Migrate visible level/XP UI and inherited combat dependencies separately, with old-save regression coverage.

## Validation still required

- Run Android core tests and debug APK assembly on this branch.
- Test restoration of old saves without the profile key and round-trip saves with all four tracks and event history.
- Device-test save/load and character progression UI before enabling any player-facing progression changes.
