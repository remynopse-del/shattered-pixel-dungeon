# Hybrid exploration and encounter combat

## Player-facing direction

System Dungeon will use a 2D, top-down, grid-based adaptation of the exploration/combat rhythm in Baldur's Gate 3. The reference is the mode transition and tactical decision space, not its 3D presentation or copied rules.

- **Exploration:** real-time movement and world activity. The player can travel, inspect, sneak, gather, interact and prepare without consuming a full combat turn for every step.
- **Combat:** discrete initiative-based turns begin only when a hostile detects the player or the player initiates a hostile attack.
- **Return to exploration:** combat ends when the encounter is resolved or the player successfully disengages and hostiles lose contact.

The existing Pixel Dungeon grid, maps, sprite scale and Android touch controls remain the foundation. This is not a move to 3D.

## Trigger rules

The intended start triggers are:

1. `enemy_detected_player`: a hostile obtains a valid perception result for the player.
2. `player_attacked_hostile`: the player attacks a hostile with a melee, ranged or ability action.

Mere proximity is not detection. Perception can use line of sight, light, stealth, sound/noise and creature-specific senses. A creature's actual senses and the environment determine whether it notices the player.

A detected hostile should be able to alert nearby allies when its species, faction or communication ability supports that response. Do not alert every monster on the floor by default.

## Combat turn structure

Combat uses a stable initiative order, with ties resolved deterministically from the encounter seed. An attack that starts combat is preserved as the opening action rather than discarded when the mode changes.

Each combatant receives a flexible turn budget. The final action economy is to be defined from verified LAW/Scofox rules and approved game design, but the architecture must support:

- movement and repositioning;
- a primary action;
- quick/secondary actions where an ability explicitly allows them;
- reactions triggered by a defined event;
- item use, interaction, defence, waiting and escape.

Do not import D&D/BG3 numerical action costs, ranges, cooldowns or damage values. Ability records need explicit action type, targets, range, resource costs, duration, cooldown, rank requirements, limitations and counters. Unverified effects remain unavailable.

## Encounter lifecycle

Suggested states:

- `EXPLORATION`: real-time world clock and ambient AI.
- `COMBAT_STARTING`: collect combatants, preserve the initiating action and compute initiative.
- `COMBAT_ACTIVE`: freeze exploration-time simulation and process the encounter in initiative order.
- `COMBAT_SEARCHING`: hostiles have lost direct sight but are investigating last-known information; combat has not yet ended.
- `COMBAT_ENDED`: victory, escape or disengagement is confirmed; resume the world clock.

A player should not leave combat merely because one enemy is temporarily outside the camera. Hostile awareness, distance, line of sight, last-known position and active threats determine whether disengagement succeeds.

## Technical constraints and migration

The current Shattered Pixel Dungeon engine is turn-driven: `Actor.process()` schedules the hero, mobs, buffs and environmental actors on the same action-time timeline. `Hero.act()` consumes time for movement and actions, and mob AI runs in the actor scheduler. Changing only the combat UI would not create real-time exploration.

Implementation must therefore be staged:

1. **Encounter domain model:** explicit mode states, perception evaluation, trigger records, stable initiative, opening-action preservation, action ownership, end reasons and save/load validation.
2. **Exploration clock:** introduce a separate, bounded real-time world tick. Convert ambient AI, environment and movement deliberately; do not simply run every existing turn-based buff at frame rate.
3. **Mode transition adapter:** pause exploration simulation on combat start, enter the initiative scheduler, and resume it only after a validated combat end.
4. **Action economy and abilities:** integrate verified LAW/Scofox ability records and source-approved game-design rules. Keep effects deterministic and auditable.
5. **Mobile controls and UI:** exploration touch movement, stealth/sense indicators, combat initiative strip, ability bar, target selection, movement range and reaction prompts.
6. **Regression and device tests:** save/load during both modes, surprise attacks, multiple enemies, interrupted movement, app pause/resume, low frame rate and Android touch testing.

## Existing source alignment

- PROJECT SYSTEM's `src/project_system/combat.py` provides an engine-neutral model for perception, detection triggers, stable initiative, exactly-once action IDs, turn ownership, defeated actors and serializable encounter state.
- PROJECT SYSTEM's `docs/ENCOUNTER_GENERATION.md` requires context-aware encounters and accepts silence/no encounter as a valid outcome.
- Shattered Pixel Dungeon's `Mob.act()` already calculates enemy field-of-view and AI state, while `Actor.process()` owns the turn scheduler. Those are integration points, not proof that real-time exploration is already implemented.
- LAW M25–M27 supplies the evidence-gated ability/rule architecture. It does not provide numeric combat costs or a complete imported codex.



## Implemented domain-model foundation

The current implementation branch adds:

- `SystemPerception`: deterministic visual, auditory and creature-specific sense checks. Proximity by itself never detects the player.
- `SystemCombatEncounter`: the two requested encounter triggers, stable initiative, preserved opening attacks, unique action IDs, turn ownership, configurable movement/main/bonus/reaction/free action budgets, and explicit encounter end reasons.
- JUnit tests for perception, stable initiative, opening attacks, movement plus abilities, off-turn reactions and victory.

These classes are deliberately engine-neutral. They do not yet call `Mob.act()`, change `Actor.process()`, or alter the current playable turn loop. The next integration stage must connect Mob detection and Hero attacks to the encounter controller, then implement a separate real-time exploration clock. Do not describe this branch as having playable real-time exploration yet.

## Explicit non-goals

- No familiars, pets, followers or party companions are introduced by this change.
- No automatic level-based monster scaling.
- No proximity-only detection.
- No fabricated ability effects, action costs or cooldowns.
- No copying of BG3's rules or assets.
- No replacement of the existing 2D grid with 3D.
