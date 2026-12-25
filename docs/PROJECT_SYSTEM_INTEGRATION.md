# Shattered System Dungeon — Integration Plan

Status: foundation / architecture milestone  
Target: Android-first roguelike based on this fork  
Rules authority: [PROJECT SYSTEM](https://github.com/remynopse-del/PROJECT-SYSTEM)

Detailed audits: [PROJECT SYSTEM rules coverage](./PROJECT_SYSTEM_RULES_AUDIT.md) · [licensed asset import manifest](./ASSET_IMPORT_MANIFEST.md)

## Project boundary

This repository is the user's fork and is the intended working codebase. Keep all work on feature branches and review it through pull requests. Do not change the upstream repository.

The game is a heavily customized fork, not a cosmetic reskin. Shattered's dungeon exploration, turn-based movement, procedural floor structure, inventory interaction, and mobile input are the starting gameplay framework. PROJECT SYSTEM is authoritative for all game-world rules and content.

## Authority order

1. PROJECT SYSTEM's versioned, validated rules and content definitions.
2. This game's deterministic adapter and save-state representation.
3. Presentation-only descriptions and System messages.

The adapter must not invent missing values. If a PROJECT SYSTEM field or rule is unavailable, mark it unresolved and keep the feature disabled or use an explicitly approved fallback. Never let a visual effect, animation, or generated narrative decide damage, status, rarity, progression, or encounter outcomes.

## Systems to replace or govern

- Player races, classes/archetypes, attributes, skills, abilities, spells and advancement.
- Level/experience progression, thresholds, rewards and stat growth.
- Item tiers, rarity, affixes, equipment and loot generation.
- Monster races/species, enemy abilities, resistances, behaviours and encounter difficulty.
- Dungeon generation constraints, floor themes, hazards, quests, events and rewards.
- Combat resolution, damage, critical outcomes, statuses, cooldowns and resource costs.
- Death, revival, save migration and long-term progression rules.

The game adapter should consume canonical PROJECT SYSTEM data rather than duplicating balance constants across Java classes.

## Architecture direction

Create a dedicated integration package under the game's existing Java namespace, with clear boundaries:

- `system/data`: versioned data models and identifiers imported from PROJECT SYSTEM exports.
- `system/rules`: deterministic rule interfaces and validation; no presentation dependencies.
- `system/bridge`: translates game actions/state to PROJECT SYSTEM rule calls and translates results back.
- `system/content`: monster, race, class, ability, spell, item and encounter registries.
- `system/ui`: restrained text-only System notifications; no voice or physical avatar.

Initial interface responsibilities:
- Validate whether an action is legal.
- Resolve combat and status changes deterministically.
- Resolve XP, level advancement and rewards.
- Resolve loot rarity and item generation.
- Validate monster and encounter definitions.
- Record the ruleset version in saves so updates can migrate safely.

The existing game engine remains responsible for grid/pathfinding, turn scheduling, rendering, input, audio, and persistence mechanics. The bridge must be the only route for rules-governed gameplay outcomes.

## Asset intake and licensing

The user's Gmail message with subject **Pixel d** supplied three archives:

1. **FreeCharactersAnimationsAssetPack** — Human Soldier Sword & Shield and Slime animation sheets. The included license allows use/modification in games, with credit appreciated, and prohibits redistributing the asset pack itself. Keep source archives out of public releases; use only as integrated game content.
2. **Tiny RPG Character Asset Pack 02** — Demon_A and Blood Monster_A animation sheets. The publisher's listing states personal/commercial game use and modification are allowed, but standalone redistribution/re-upload is prohibited. Credit is appreciated but not required. Source: https://zerie.itch.io/tiny-rpg-character-asset-pack-02
3. **Super Pixel Effects Gigapack (Free Version)** — effect frame collections. The pack permits in-game bundling, requires attribution, and prohibits standalone pack redistribution. Add this credit to the in-game credits: **“Super Pixel Effects Gigapack — Will Tice / unTied Games”**. The supplied guide recommends approximately 15 FPS (about 67 ms per frame).

Do not commit raw ZIP archives or expose a standalone extracted asset library. Add only optimized, integrated sprite sheets/frames needed by the game, retain license text/attribution, and maintain an asset manifest containing original filename, derived game path, author, license, and intended use.

**Asset import status:** audited from the supplied email archives; no binary assets have been imported into this repository yet.

## Existing code touchpoints to inspect during implementation

- Sprite/resource declarations: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Assets.java`
- Existing sprite sheets and sprite classes: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/`
- Existing visual effects: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/effects/`
- Actor/hero/monster logic: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/`
- Item/equipment logic: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/`
- Bundled visuals: `core/src/main/assets/sprites/`

Prefer custom extension sheets and new asset paths where practical so upstream sprite sheets are not overwritten unnecessarily. Replace existing visuals only after all animation frame sizes, frame order, pivots, transparency, and sprite bounds are validated.

## Android identity and release requirements

Before producing a distributable build, change the inherited app identity to a distinct game identity:
- app display name and title-screen graphics;
- unique application package ID;
- app developer contact;
- app icon and store-facing visuals;
- release version name/code and update-feed configuration.

Do not impersonate the upstream app. Preserve the required GPL-3.0 license notices and publish corresponding source for distributed modifications. Keep the existing signing key private; create a separate release signing key only when the user is ready to distribute.

The current fork's build configuration reports Shattered Pixel Dungeon 4.0.4, Java 11, Android min SDK 21, compile/target SDK 37, and LibGDX 1.14.2. Verify the actual Gradle toolchain and Android build before setting release requirements.

## Milestones

### M0 — Repository and asset audit
- [x] Confirm user's fork and default branch.
- [x] Confirm Android and core modules.
- [x] Audit the three supplied asset archives and license constraints.
- [x] Inspect PROJECT SYSTEM's current Python simulation contract and identify implemented actions versus missing content catalogues.
- [x] Inventory core actor/sprite/effect touchpoints and source animation frame layouts.
- [ ] Define a versioned Java port contract and cross-language golden fixtures.

### M1 — Rules adapter foundation
- [x] Add the first isolated Java progression contract in `system/rules/ProjectSystemRuleset.java` (versioned ruleset descriptor, XP grants, level calculation and skill-unlock prerequisites).
- [x] Add JUnit tests for prototype defaults, level boundaries, XP caps and skill prerequisites.
- [ ] Expand the Java port to combat, inventory, quests, seeded random rolls, event journal and replay.
- [ ] Define versioned content IDs and deterministic result contracts for the remaining domains.
- [ ] Ensure old game constants cannot silently override canonical rules.

### M2 — First playable content slice
- [ ] Import one licensed hero animation set and one monster set.
- [ ] Import a small set of licensed spell/combat effects with correct timing.
- [ ] Wire one PROJECT SYSTEM-defined player archetype, one ability, one spell, and a small bestiary slice.
- [ ] Keep all balance values sourced from canonical data.

### M3 — Dungeon integration
- [ ] Replace or govern encounter, loot, rarity, floor difficulty and progression.
- [ ] Add quests/events only when backed by canonical rules/content or explicitly approved original definitions.
- [ ] Add text-only, context-sensitive System notifications.

### M4 — Android validation
- [ ] Build debug APK.
- [ ] Test install, launch, touch controls, saves, animations, combat and performance on the user's Android device.
- [ ] Fix defects and repeat build.
- [ ] Produce signed release APK only when requested and signing setup is safely configured.

## Current limitations

This is an early implementation foundation, not a playable build. The first Java progression contract and JUnit tests have been added, and a standalone Java 11 smoke harness for the same progression logic passed. The repository Gradle/JUnit suite and Android APK build have not yet been run. The Java rules class is not connected to Hero, Mob, Item or save-state gameplay yet. No sprite binaries or app identity changes have been committed. PROJECT SYSTEM's current RPG kernel is Python and does not yet define all requested races, classes, spells, abilities, rarity tiers or bestiary data. Continue the offline Java port with parity tests before wiring game actions; add content only when canonical definitions exist.
