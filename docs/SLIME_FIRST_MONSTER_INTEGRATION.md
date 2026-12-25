# First Monster Integration: Slime

Status: integration contract only; not spawnable yet.

## Purpose

Use the imported Slime as the first end-to-end monster presentation test in Shattered System Dungeon. The imported animation set is a visual resource. It must not supply or imply gameplay rules.

## Source-of-truth order

1. PROJECT SYSTEM defines all game-facing monster identity, attributes, combat, perception, progression, rarity, abilities, rewards, ecology, and encounter eligibility.
2. Shattered Pixel Dungeon supplies the grid, actor scheduling, pathfinding, rendering, persistence hooks, and input framework.
3. HWFWM is thematic inspiration for ecology, threat pacing, creature identity, and progression only. Do not copy named lore, creatures, prose, or powers.
4. The Slime artwork and animation strips define appearance and presentation only.

## What is ready

- The imported Slime has eight dedicated animation strips: idle, walk, attack1, attack2, block, hurt, jump/fall, and death.
- The sprite adapter can select separate textures for registered animations.
- Animation callbacks are presentation-only. They must not decide whether an attack hits, how much damage is dealt, whether a block succeeds, or whether an entity dies.
- The source asset files remain local build inputs and must not be committed or redistributed.

## Gameplay mapping

| Resolved game event | Presentation |
| --- | --- |
| Actor is waiting | idle |
| Actor legally changes grid cell | walk |
| Rules engine resolves default attack action | attack1 |
| Rules engine explicitly selects an alternate attack action | attack2 |
| Rules engine resolves a successful defensive action | block |
| Rules engine resolves incoming damage | hurt |
| Framework performs a legal jump/fall movement | jump/fall |
| Authoritative state changes to defeated/dead | death |

A missing animation is not a missing gameplay action; use the engine's safe fallback presentation.

## Blockers before spawning a real Slime

The current authoritative PROJECT SYSTEM catalogue has not yet supplied a reviewed Slime definition with:
- stable species/creature ID and taxonomy;
- habitat and encounter eligibility;
- attributes, health, defence, attack resolution, speed, perception, and threat rating;
- intelligence/behaviour profile and legal action set;
- abilities, resistances, vulnerabilities, and status interactions;
- level scaling, rarity, experience/rewards, and loot;
- persistence/versioning fields and golden test fixtures.

Do not fill these gaps with values copied from the Pixel Dungeon Rat or inferred from the Slime artwork. Do not mark the Slime as common, weak, splitting, poisonous, regenerative, or magical until those facts exist in the approved ruleset.

## Safe next implementation sequence

1. Validate all eight local Slime strips load and play in a renderer-only preview.
2. Add a texture-registration test for every animation and verify the animation-to-texture mapping.
3. Add a PROJECT SYSTEM Slime definition and deterministic combat/AI fixtures before making a spawnable Mob subclass.
4. Implement a thin Java adapter that consumes the approved definition and delegates every gameplay decision to the deterministic rules layer.
5. Add save/load and replay tests; then spawn the Slime in a small isolated test room.
6. Build and test the Android APK only after licensed local assets are staged in the actual game checkout.

## Acceptance criteria

- No arbitrary gameplay values are added to the Slime class.
- No combat or progression result depends on animation timing or frame count.
- The same rules inputs and seed produce the same gameplay result.
- The sprite falls back safely if an optional strip is unavailable.
- The original asset binaries are not committed to GitHub.
- A successful compile is not described as a playable or Android-tested build.
