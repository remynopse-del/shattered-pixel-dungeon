# PROJECT SYSTEM Rules Audit for Shattered System Dungeon

Audit date: 2026-12-25  
Source repository: https://github.com/remynopse-del/PROJECT-SYSTEM  
Source branch: main

## Finding

PROJECT SYSTEM contains a real, deterministic RPG/world-simulation prototype, but it is not yet a complete content/rules catalogue for every system requested for the dungeon game. The dungeon must not treat unimplemented mechanics as if PROJECT SYSTEM already defines them.

The core implementation is currently Python. The game fork is Java 11 with LibGDX. The Python package cannot be called directly from the Android Java game without introducing and maintaining an embedded Python runtime. The preferred phone-first approach is a carefully tested Java port of the offline deterministic rules contract, with shared golden test cases to prove parity with the Python reference implementation.

Do not make the game dependent on the deployed Scofox research control plane or an internet connection for combat, progression, encounters, saves, or other core gameplay.

## Verified implemented simulation contract

Source: [simulation.py](https://github.com/remynopse-del/PROJECT-SYSTEM/blob/main/src/project_system/simulation.py)  
Design note: [SYSTEM_SIMULATION.md](https://github.com/remynopse-del/PROJECT-SYSTEM/blob/main/docs/SYSTEM_SIMULATION.md)

Current Python constants:
- Engine version: 0.1.0
- Save schema version: 1
- Default ruleset ID: project-system-core
- Default ruleset version: 1
- Attribute bounds: 0–100
- Experience: 100 XP per level
- Maximum level: 100

Current deterministic actions:
- add_entity
- adjust_attribute
- skill_check
- grant_xp
- unlock_skill
- inventory_change
- quest_transition
- combat_attack

The engine also has deterministic seeded random rolls, event sequence/tick tracking, an append-only SHA-256 event hash chain, replay verification, and JSON save/load validation. Lifetime XP determines level; unspent XP is tracked separately for skill costs.

These defaults are a prototype contract, not a finished balance bible. The game must record the exact source engine/ruleset version and must not silently change a save's active rules.

## Related prototypes

PROJECT SYSTEM also contains separate Python modules and design notes for:
- Context-aware encounter selection: deterministic pattern matching over location, tick, time, biome, player actions, nearby clues, ecology, faction signals and cooldown history. No match intentionally means no encounter.
- Habitat ecology: simple deterministic population/resource abstraction with transparent reason tags.
- NPC behaviour: explicit goals, context, needs, schedules and bounded local memory; idle is valid when no goal matches.

These are prototypes. They are not a fully integrated persistent dungeon-world simulation and do not yet provide all of the detailed content definitions required by the game.

## Requested content not yet established as canonical data

The current audited PROJECT SYSTEM simulation files do not provide a complete authoritative catalogue for:
- player races and their racial traits;
- player classes/archetypes and class-specific progression;
- full attribute definitions, derived stats and stat-growth curves;
- a complete ability/skill tree with all effects and prerequisites;
- spell catalogue, costs, cooldowns, scaling, targeting and status effects;
- rarity tiers, affix pools, item templates, equipment slots and loot tables;
- full monster/bestiary catalogue, resistances, abilities, drops and level bands;
- floor/biome difficulty curves, bosses, quest objectives and reward definitions;
- comprehensive status-effect stacking, duration, resistance and dispel rules.

Until those definitions exist in PROJECT SYSTEM, keep them explicitly marked as unresolved or awaiting canonical authoring. Do not quietly retain Shattered balance values under a PROJECT SYSTEM label. A future original game definition must be clearly labelled as a new, user-approved game rule rather than an existing PROJECT SYSTEM rule.

## Required integration strategy

1. Keep the gameplay rules offline and deterministic on Android.
2. Port the implemented Python kernel into a dedicated Java package; do not duplicate balance constants across Hero, Mob, Item or UI classes.
3. Maintain cross-language golden fixtures for the same initial state, seed and action sequence. Compare events, outcomes, final state, and replay verification.
4. Port encounter/ecology/NPC prototypes only after the basic rules adapter is validated.
5. Add new races, classes, abilities, spells, rarity, items and bestiary definitions only after canonical data is committed to PROJECT SYSTEM or the user explicitly approves new game-specific definitions.
6. Keep System text and visual effects presentation-only. They may describe validated outcomes but cannot create or alter them.
7. Version the game adapter, ruleset, save schema and content bundle independently, with explicit migration tests.

## Acceptance tests for the first Java rules port

- Same seeded skill-check and combat sequences produce the same outcomes as Python.
- XP grants, level calculation, unspent XP and skill unlock validation match Python.
- Inventory stack limits and quest transitions reject the same invalid operations.
- Event order, ticks, canonical serialization and SHA-256 chain are stable.
- A modified event or mismatched final state is rejected during replay/load.
- No network call is required for any of these tests.
