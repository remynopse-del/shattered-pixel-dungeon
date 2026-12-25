# First Essence draw

## Player experience

At the beginning of a new character, after the player chooses a nature and background, the System presents a one-time first-Essence draw. The player presses **Draw Essence**, receives one permanent result, reviews its name and rarity, and then begins the expedition.

This is a gacha-like presentation created for System Dungeon. The books describe Essence manifestation, acquisition and rarity; they do not describe a literal gacha machine or provide universal percentage drop rates.

## Book evidence

- **Book 1, Chapter 7:** Jason receives a Dark Essence identified as uncommon.
- **Book 1, Chapter 20:** the Sin Essence is identified as legendary and described as belonging to the rarest category.
- **Book 1, Chapter 79:** the Might Essence is described as one of the most common Essences, while still being highly regarded and widely useful.
- **Book 2, Chapter 9:** the text explicitly describes a five-stage rarity scale for awakening stones: common is one-star, uncommon is two-star, and epic is four-star and the second-highest rarity. The same chapter describes a Rune Essence as epic/four-star.
- **Book 2, Chapter 48:** a Myriad Essence is identified as legendary.
- **Book 3, Chapter 8:** a Myriad Essence is again identified as legendary.
- **Book 3, Chapter 14:** a Discord Essence is identified as epic.
- **Book 4, Chapter 69:** a Feast Essence is identified as uncommon.
- **Book 5, Chapter 47:** Might is described as common; Potent as extremely rare; Vast as so unusual that old records were needed to identify it. The passage does not give a standard tier label for Vast.
- **Book 6, Chapter 13:** Renewal Essences are called the second-highest rarity and are valued comparably to many legendary Essences because of their specialised healing role. Dimension is described as a legendary Essence.

## Rarity interpretation

The books support the vocabulary Common, Uncommon, Rare, Epic and Legendary across their item/Essence descriptions, and explicitly describe a five-stage rarity scale for awakening stones. The exact universal star-to-name mapping for every Essence is not fully established by the passages reviewed. Common=one-star, Uncommon=two-star, and Epic=four-star/second-highest are directly described for awakening stones; the complete Essence mapping should remain versioned and source-tagged rather than assumed to be a universal numeric law.

Rarity is not a direct power ranking. A common Might Essence is highly regarded; a Renewal Essence is valuable because of its role; rare or unusual Essences may be specialised rather than universally stronger.

## Probability boundary

No universal Essence gacha/drop percentages are given in the reviewed books. The existing starting-draw weights are therefore **original game-design values**, not book canon or LAW rules:

| Rarity | Current provisional draw chance |
|---|---:|
| Common | 75.0% |
| Uncommon | 18.0% |
| Rare | 5.0% |
| Epic | 1.5% |
| Legendary | 0.5% |
| **Total** | **100.0%** |

These rates can be tuned after playtesting. They must be shown transparently in the draw interface and stored with the character's catalogue/rule version. No real-money purchases or paid rerolls are part of this design.

## Catalogue provenance

The current candidate Essence names and rarity assignments come from a versioned community-index catalogue. They are not all individually verified as publisher canon or LAW-verified. Book-attested examples are listed above; community-index-only candidates must remain explicitly labelled as such in the data and research records. The catalogue must not invent ability effects.

## Rules for the first draw

- One first Essence is drawn per new character.
- The draw is deterministic from the character's stored game seed, so reopening the reveal screen cannot change the result.
- No reroll button is offered.
- The result fills Essence slot 1 only; slots 2–4 remain empty.
- The draw reveals name and rarity only. It does not fabricate the five abilities or activate unverified effects.
- The draw is not automatically tied to the selected nature or background unless a verified rule later requires that relationship.
- The result and the exact odds/catalogue versions are saved with the character.
- Future Essences are obtained through game-world progression, not repeated opening-screen gacha pulls.

## Current code state before this feature

`SystemCharacterCreation.create()` already performs a deterministic weighted rarity roll with the weights above, selects from the community catalogue, and stores the first Essence in slot 1. The missing player-facing part is a proper draw/reveal step before the first expedition. This feature adds that reveal and makes the probability boundary explicit; it does not claim that the current weights came from the books.
