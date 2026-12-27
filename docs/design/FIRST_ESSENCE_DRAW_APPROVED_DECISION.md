# First Essence Draw — Approved Player Decision

Status: approved design decision; implementation and validation tracked separately.

## Player-facing behaviour

- The first Essence draw is **random**. Nature, background, personality, player responses, and prior choices do not bias or filter the draw.
- The draw is performed once for a newly created character, after nature/background configuration and before entering the first expedition/tutorial.
- The selected Essence is shown with its name and verified rarity classification.
- The player must explicitly confirm absorption. Once confirmed, the selection is **permanent** for that character: no reroll, preview swap, replacement, or reset-based reroll.
- Persist the generated result and confirmation atomically with character creation. Reopening the screen, restarting the app, loading a save, or retrying a failed request must not generate a new result.
- If the player exits before confirmation, preserve the same pending result. Do not silently absorb it.
- Only Essence slot 1 is filled by this initial draw; slots 2–4 remain empty until later progression conditions are satisfied.

## Canon and provenance

- **HWFWM book canon:** characters absorb Essences; rarity labels exist; the first three Essences contribute to a later Confluence Essence. The books do not define a universal gacha table or universal percentage odds.
- **Original game design:** a one-time random draw, the exact probability weights, UI presentation, and explicit confirm-before-absorption flow.
- **Scofox/LAW:** remains authoritative for any rule marked LAW-verified. Do not promote book observations, inference, or game-design values into LAW rules without the required review and approval.
- Rarity describes scarcity/classification, not a guaranteed combat-power tier. Do not automatically grant stronger abilities or numeric bonuses because a draw is rarer.
- Do not invent Essence effects, ability names, attribute bindings, prerequisites, or Confluence recipes. Populate those only from reviewed primary-source records and approved rules.

## Probability table status

The existing prototype weights are still provisional original game-design values:
- Common: 75%
- Uncommon: 18%
- Rare: 5%
- Epic: 1.5%
- Legendary: 0.5%

They total 100%. These are not HWFWM canon probabilities and are not confirmed LAW probabilities. Keep the weights data-driven and versioned; do not silently tune them. The five-stage star scale described in book passages applies to Awakening Stones and must not be copied as an Essence gacha scale.

## Required tests

1. Same character-creation seed and same ruleset version produce the same pending Essence.
2. Different seeds can produce different Essences, with no personality/nature/background weighting.
3. The draw is generated exactly once; repeated screen entry and app restart preserve it.
4. Confirmation is explicit and irreversible.
5. Abandoning before confirmation preserves the same pending result.
6. Save/load round-trip preserves the result, rarity, ruleset version, and confirmation state.
7. Slot 1 alone is populated; slots 2–4 remain empty.
8. Rarity never bypasses ability acquisition, attribute progression, rank gates, or other verified prerequisites.
9. Probability weights validate to 100% and are labelled as original game design in data and documentation.

## Tutorial integration

The draw occurs before the slime tutorial encounter. Scofox presents the draw as a restrained System panel, explains only verified facts, and waits for the player's typed/selected confirmation. After confirmation, the tutorial introduces the acquired ability only if its effect and activation rules are verified. The slime encounter then teaches movement, perception/detection, turn order, legal actions, and combat resolution using deterministic game rules. Scofox narrates outcomes but never authors or overrides them.

## Source coverage note

The currently available research audit identifies primary-text chapter locators for several Essence rarity examples in Books 1–6, but the full series audit is incomplete. Books 10–13 primary text was not verified in the available source corpus. Keep unsupported combinations and rarity classifications unresolved rather than guessing.
