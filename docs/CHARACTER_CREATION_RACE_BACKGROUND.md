# Character Creation — Race and Background

Status: **design proposal and browser prototype; not an approved canon ruleset**.

## Character creation order
1. Choose a playable nature (race).
2. Choose a background.
3. Review starting attributes and background skill tags.
4. Confirm character creation.
5. Generate the new-game seed once.
6. Commit the character and perform the deterministic starting-essence roll.
7. Scofox reports the committed result. Scofox does not choose the race, background, or essence.

Race/background choices must be stored in the character-creation event. Save/load/replay must preserve them and never reroll the essence.

## Source hierarchy
1. PROJECT SYSTEM / Scofox rules and versioned game state are authoritative.
2. This document describes proposed original game mechanics only.
3. HWFWM is inspiration, not text or ability content to copy.
4. The HWFWM community wiki is a secondary discovery index, not an official canon database.

## HWFWM research findings
The community-maintained HWFWM Natures index identifies these known essence-capable natures: Outworlder, Celestine, Draconian, Elf, Goblin, Human, Lehenik, Leonid, Merfolk, Runic, Smoulder, and Valash. It separately lists magical races such as Brightheart Smoulder and Messenger; that page describes magical races as lacking the ability to gain essences. This is secondary-source research and should be checked against licensed books or author material before being called definitive canon.

The same index describes six abilities inherent to a nature and notes that some may evolve. It lists known racial gifts for only some natures. Therefore, this prototype does not invent missing racial abilities or bonuses. The twelve entries are candidate options, not a claim that every one is fully verified or balanced for this game.

HWFWM's four attributes are Power, Speed, Spirit, and Recovery. The community reference broadly describes them as physical force/resilience, dexterity/quickness, senses/mental and essence-ability capacity, and recovery of health/stamina/mana. This game may use those four names as a deliberate homage, but the starting values and background allocations below are original game rules, not HWFWM rules.

HWFWM does not appear to define a player-selected background system that assigns starting attribute packages. Backgrounds and their stat allocations below are original Shattered System Dungeon design.

## Race rules — proposal
- Race is a player choice, never a random roll.
- Race determines the character's nature, appearance options, and eventually race-specific traits.
- Race does not change the four starting attributes in this first balance pass. This keeps the requested background-to-stat relationship clear and avoids double-counting bonuses.
- No racial combat bonus, passive, ability, resistance, or movement modifier is active until a PROJECT SYSTEM rule and a verified source-backed race profile define it.
- The prototype lists twelve known essence-capable natures from the community index. Entries with incomplete evidence remain marked as awaiting verification.
- Magical races described as unable to absorb essences are not in the ordinary starting pool because every new character currently receives a starting essence. A later alternate-origin ruleset may support them if Scofox defines their progression.

## Background rules — proposal
A background describes the character's life before entering the dungeon. It is not a class and does not lock future builds.

All characters begin with 10 in each attribute. A selected background allocates four additional points, so every background has the same total starting attribute budget of 44. The current engine's generic attribute bounds are 0–100; these starting values fit those bounds. This 10/44 scale is a prototype balance choice, not book canon.

| Background | Power | Speed | Spirit | Recovery | Focus |
|---|---:|---:|---:|---:|---|
| Guard | +3 | +0 | +0 | +1 | Weapon discipline and holding a position |
| Scout | +0 | +3 | +1 | +0 | Awareness, movement, exploration |
| Scholar | +0 | +1 | +3 | +0 | Research, memory, magical theory |
| Survivor | +0 | +1 | +0 | +3 | Endurance and recovering from hardship |
| Artisan | +2 | +0 | +2 | +0 | Craft, precision, practical problem-solving |
| Field Medic | +0 | +0 | +1 | +3 | First aid and keeping companions alive |

The focus labels are descriptive only in this prototype. Do not grant skill-check advantage, items, recipes, spells, or combat abilities until those effects have explicit rules and tests.

## Character data contract
Persist at minimum:
- character ID
- nature ID and nature-catalogue version
- background ID and background-rules version
- final four starting attributes
- new-game seed
- starting essence roll record and catalogue/rule versions
- creation event ID and provenance

Reject unknown race/background IDs, duplicate creation events, out-of-range attributes, and mismatched catalogue/rules versions. Character creation must be atomic: do not leave a character with a race/background but no committed starting essence if the creation transaction fails.

## Scofox presentation
Scofox is the in-world System identity: concise text in a speech bubble, no body/avatar/voice. Suggested sequence:
- “Nature recorded: [chosen nature].”
- “Background recorded: [chosen background].”
- “Initial attributes established.”
- After the deterministic roll commits: “Essence awakening complete: [essence] — [rarity].”

These are proposed UI strings, not claims that the engine integration exists.

## Implementation gates
1. Review the twelve candidate natures against primary book/author material where possible.
2. Approve or revise the four-attribute mapping and background packages.
3. Add versioned race/background catalogues to PROJECT SYSTEM.
4. Add an atomic, replayable character-creation event and save/load tests.
5. Add matching Java implementation and cross-language golden vectors.
6. Connect the Android character-creation UI and Scofox messages.
7. Keep browser playtest and Android APK/device tests separate.

## Research references
- HWFWM community Natures index: https://he-who-fights-with-monsters.fandom.com/wiki/Natures
- HWFWM community Human page: https://he-who-fights-with-monsters.fandom.com/wiki/Human
- HWFWM community Attributes page: https://he-who-fights-with-monsters.fandom.com/wiki/Attributes

These are fan-maintained references. They are discovery aids, not substitutes for the licensed books or author statements.
