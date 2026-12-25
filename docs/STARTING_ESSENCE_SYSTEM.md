# Starting Essence — design and integration contract

Status: **proposed game rule; data/reference branch only**. No player-generation or combat code has been changed yet.

## Product decision

Every newly created game/run begins with exactly one randomly assigned essence. The player has four essence slots in the character record; slot 1 is populated at game creation and the remaining slots remain empty until later game rules award additional essences.

The starting essence belongs to the player character, not Scofox. Scofox is the separate text-only in-world System identity and may explain the result, but cannot choose, reroll, or fabricate it.

## Source hierarchy

1. PROJECT SYSTEM/Scofox deterministic rules and versioned game state are authoritative for all mechanics, seed handling, persistence, and progression.
2. This project's reviewed essence catalogue supplies names and rarity labels as a reference input.
3. He Who Fights with Monsters is thematic/mechanical inspiration, not text or ability content to copy.
4. The community-maintained HWFWM wiki index is a discovery aid, not primary canon. Its page says entries are drawn from book appearances, official sources, or author disclosures. Verify individual records against licensed books/author sources where practical.

The HWFWM reference describes five rarity tiers: Common, Uncommon, Rare, Epic, and Legendary. It also cautions that rarity does not mean one essence is inherently stronger than another. It does **not** publish numeric percentage odds for a random starting essence. The percentages below are therefore an original Shattered System Dungeon design proposal, not book canon.

## Proposed starting rarity distribution

| Rarity | Chance per new game | Weight out of 10,000 |
|---|---:|---:|
| Common | 75% | 7,500 |
| Uncommon | 18% | 1,800 |
| Rare | 5% | 500 |
| Epic | 1.5% | 150 |
| Legendary | 0.5% | 50 |
| **Total** | **100%** | **10,000** |

After selecting a rarity, select uniformly from the eligible essences in that rarity. This makes every essence in a tier equally likely within that tier. The chance of a particular essence is its tier chance divided by the number of eligible entries in that tier.

Current reference-index counts: Common 89, Uncommon 24, Rare 11, Epic 12, Legendary 6. Five additional names have unknown rarity. The five unknown-rarity names remain in the catalogue for research, but are **not** eligible for random assignment until their rarity is supported. Do not guess their tier.

## Starting-roll lifecycle

- Generate or receive the new game's seed once at new-game creation.
- Use the PROJECT SYSTEM deterministic RNG contract to select rarity and then essence.
- Store the selected essence ID, rarity, catalogue/ruleset version, and roll provenance in the initial player state/event journal.
- Saving, loading, closing the app, or replaying the same creation event must never reroll the essence.
- A genuinely new game gets a new seed and a new roll.
- No free reroll button. Any future reroll item or special event must be an explicit, rules-defined mechanic with an auditable event.
- Enforce no duplicate essence IDs in a character's four slots.
- Starting essence is an identity/progression record only until PROJECT SYSTEM defines the actual essence ability catalogue and balance. Do not invent attributes, attacks, spells, passive bonuses, or skill trees from an essence's name.

## Ability/progression inspiration

The HWFWM model has essence-specific ability potential, with awakening influenced by the essence combination and user context. For our game, preserve the broad idea of an essence identity shaping later progression, but implement original abilities under PROJECT SYSTEM. Do not copy named abilities, prose, or exact character builds. Do not create a confluence essence at game start: it is a later progression milestone after the player has acquired the required number of base essences, according to a future approved rule.

## Catalogue coverage

The accompanying `essence-catalogue-reference.json` records 147 names:
- 89 Common
- 24 Uncommon
- 11 Rare
- 12 Epic
- 6 Legendary
- 5 Unknown rarity

The catalogue stores names and rarity only. It deliberately omits copyrighted ability descriptions, named character builds, and unsupported effects. It is a community-indexed reference and must be reviewed before use as a final in-game canon catalogue.

## Implementation gates

1. Approve the proposed percentages or replace them with a different original distribution.
2. Add an engine-neutral, deterministic essence-roll operation to PROJECT SYSTEM (seeded, versioned, replayable, validated against the catalogue).
3. Add golden tests proving the same seed/ruleset always produces the same essence, the weights sum to 10,000, no unknown-rarity entry is selected, and save/load does not reroll.
4. Add the player creation adapter in Shattered System Dungeon; Scofox only reports the committed result.
5. Add the Essence Configuration panel: one occupied slot, three empty slots, exact rarity label, and an inspect view. No fabricated ability details.
6. Add a browser playtest after each major change and a separate Android build/device check before release.

## Research caveats

- Numeric rarity probabilities are not specified in the HWFWM source material located during this research.
- The known-essence list is maintained by a fan wiki; it is not an official publisher catalogue.
- Entries with unknown rarity are included for completeness but withheld from the roll.
- Divine essences and confluence essences are separate concepts and are not mixed into the ordinary starting pool in this first version.
- This adaptation should use original game text, ability names, effects, and balancing.
