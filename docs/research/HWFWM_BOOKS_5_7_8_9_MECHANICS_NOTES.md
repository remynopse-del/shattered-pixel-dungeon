# HWFWM Books 5 and 7–9 — progression and ability research notes

Status: primary EPUB source material recovered from the user's Gmail attachments and inspected for the topics below. This is a targeted mechanics pass, not a complete chapter-by-chapter audit of these volumes.

## Book 5

### Chapter 4 — “Breakneck Pace”
- Jason's character sheet records four Essences (Dark/Speed, Blood/Power, Sin/Recovery, Doom/Spirit) and five individually tracked abilities under each Essence. The current values are stored in `hwfwm-book5-jason-ability-snapshot.json`.
- The snapshot shows one ability (Midnight Eyes) at Silver 0, while most of Jason's other abilities remain Bronze 7–9. It is direct evidence that abilities belonging to the same character can be at different rank/subrank/progress states.
- Midnight Eyes is described as a perception special ability. Its listed rank effects progress from seeing through darkness (Iron), to sensing magic (Bronze), to enhanced aura senses (Silver). The panel gives no base cost and no cooldown.
- Midnight Eyes is specifically capped until all four attributes reach Silver rank. This is an ability-specific condition, not a universal advancement gate.
- Jason estimates his own Iron-to-Bronze progression took about fifteen months and describes three years as a standard but flexible Bronze-to-Silver timeframe. He identifies opportunity and dedication as major factors, with monster surges able to accelerate progress and later stages of a rank being harder.
- Implementation boundary: do not turn those time estimates into timers, XP thresholds or universal rank-up rules. They are narrative estimates, not a progression formula.

### Chapter 15 — “Another Step Forward”
- Shadow of the Reaper advances from Bronze 9 (100%) to Silver 0 (00%). Its panel identifies it as a familiar with ritual/summon classification, extreme mana cost and no cooldown.
- Its rank effects are distinct: Iron summons the familiar; Bronze gives the familiar Bronze-rank vessels with additional abilities; Silver gives it Silver-rank vessels with additional abilities.
- This ability also cannot advance further until all four attributes reach Silver. That is a second explicit example of an ability-specific rank cap, not evidence that every ability shares the condition.
- Jason must resummon the familiar before it can use its new Silver-rank strength. The scene highlights resource-intensive vessels and the need for rank-appropriate summoning materials.
- Structured panel: `hwfwm-book5-shadow-of-the-reaper-ability.json`.

## Book 7

### Chapter 5 — “I’ve Seen Your Best”
- Essence and Awakening Stone selection can be deliberately planned, including the order in which they are used, to influence the eventual ability set.
- The discussion stresses that this is not guaranteed. Attempts to avoid or target certain ability categories can go wrong; the Magic Society in Rimaros has developed expertise over decades/centuries.
- Implementation boundary: represent planned acquisition as probabilistic or uncertain only if Scofox/LAW rules authorise it. Do not hardcode guaranteed outcomes from a chosen Essence/stone sequence.

### Chapter 11 — “Don’t Say You Weren’t Warned”
- A Builder-related conversion is described as replacing Essence powers with less potent physical transformations while increasing the subject's rank. The trade is immediate power/obedience at the expense of the original Essence ability set and long-term growth.
- Treat this as a special conversion process, not a normal rank-up path.

### Chapter 32 — “Supply Chain Problems”
- A redeemed core is described as immediately raising an Essence user's rank by one, while removing their existing Essence abilities and replacing them with fewer, less predictable powers.
- The source states that it does not work on Gold-rankers. It also describes the resulting individual as not equivalent to an ordinary adventurer of that new rank, despite being strong enough to fight monsters.
- Implementation boundary: this is a rare, costly, consequential conversion mechanic; do not implement it as a routine consumable or as a free rank-up. Its source-specific conditions and costs need further review before any runtime proposal.

### Chapter 26 — “An Old Friend That He Had No Time For”
- The discussion contrasts Essence users' broader variety of powers with monsters' greater vitality. It notes that larger monsters tend to have fewer powers but greater vitality.
- Treat this as an observed tendency, not a universal monster-generation formula.

## Book 8

### Chapter 5 — “You Don’t Have it in You”
- Estella is described as having four aura Essence powers, compared with the usual one. This is explicitly presented as unusual and explains her exceptional aura perception and strength for her rank.
- Do not use this character-specific exception to change the default number of aura abilities or Essence slots.

### Chapter 7 — “Special Boy”
- The Mantle of Retribution ability panel records a structured ability definition: Karmic Essence, spell, boon/retributive classification, low mana cost, 10-second cooldown, current Silver 1 (96%), and separate Iron/Bronze/Silver effects.
- This is a useful primary-source example for the catalogue schema: identity, type, category/tags, cost, cooldown, current rank and rank-specific effect descriptions must be independently stored.
- The effect changes with rank; do not flatten the panel into one timeless effect description.

### Chapter 9 — “Opportunists”
- Another account of implanted cores describes Essence powers becoming unusable and being replaced with weaker, less numerous and not entirely predictable alternatives, while the implantation raises the subject by one rank.
- It also identifies obedience/control as part of the process. Cross-check the Book 7 redeemed-core description before treating terminology or variants as identical.

## Book 9

### Chapter 10 — “If You’re Going to Punish Someone”
- A familiar ability associated with a frog Essence can cover a broad range of magical frogs and frog-like beasts, not just one exact species. A familiar's manifestation can therefore vary by region and available creature ecology.
- Implementation boundary: familiar definitions may need a creature-family or ecological compatibility model rather than a single fixed monster ID. This remains a design inference until supported by Scofox/LAW rules.

### Chapter 18 — “The Only Person Who Thinks It’s Obvious”
- A combat-ritual Essence ability is described as extremely rare. The scene also illustrates that timing, cooldown awareness and setup can determine whether a specialised ability lands effectively.
- Do not infer that combat rituals are a normal ability category for all Essence users.

### Chapter 20 — “The Only Wound You Can Truly Suffer”
- Personal time-acceleration abilities are described as common among skill-focused melee adventurers with Swift Essences, and can also appear through other Essences or Awakening Stones.
- This is a prevalence observation, not a guaranteed Swift Essence ability.

## Cross-book implementation conclusions

1. Keep per-ability progression independent; Books 3 and 5 both show five abilities per Essence with distinct individual ranks/subranks/progress.
2. Store ability type, category, cost, cooldown and rank-specific effects as separate fields. Book 8 provides a concrete panel example.
3. Support ability-specific advancement gates, but only when explicitly recorded for that ability (Midnight Eyes in Book 5).
4. Preserve uncertainty around Essence/Awakening Stone acquisition; deliberate selection can influence results but does not guarantee outcomes (Book 7).
5. Treat core-based conversion/rank advancement as exceptional, destructive and distinct from ordinary Essence progression (Books 7–8).
6. Keep character-specific exceptions (Estella's four aura powers) separate from defaults.
7. Keep all these records `REFERENCE_ONLY` until the corresponding Scofox/LAW runtime rule is independently verified and approved.

## Scope and source availability
- Books 1–4 and 6 were already present in the Library.
- Books 5, 7, 8 and 9 were recovered from the user's Gmail attachments.
- Books 1–9 are now available as source material for this project, but this does not mean every chapter has been reviewed. Book 5 and Books 7–9 received this targeted mechanics pass only; Books 1–4 and 6 remain at their recorded chapter-audit checkpoints.
- No full book text has been added to the public game repository. Only concise paraphrased mechanics notes and structured factual status data are committed.
