# System Dungeon — book-style progression migration audit

**Date:** 2026-12-25  
**Branch base:** `feature/system-dungeon-title-screen` (PR #14)  
**Scope:** Audit the inherited Shattered Pixel Dungeon level/XP dependencies before replacing visible character levels with HWFWM-style ranks, attributes and ability progression.  
**Status:** Preliminary source audit. This document does not activate any new progression formula.

## Design authority and evidence rules

- LAW / Scofox is the authoritative game-rule source where its rules are verified.
- HWFWM book canon is the requested progression and difficulty reference.
- The separate LAW Dungeon M25–M27 repository supplies an implementation architecture: append-only progression events, evidence-gated abilities and modifiers, and fail-closed rule execution.
- A book observation does not become a LAW rule automatically.
- Inference and original implementation decisions must remain labelled separately.
- No generic XP curve, kill-count rank-up or arbitrary enemy scaling is to be introduced.

## Book-supported progression shape

The current reviewed book evidence supports separate progression tracks:

1. Overall essence-user rank: Normal → Iron → Bronze → Silver → Gold → Diamond.
2. Four attributes: Power, Speed, Spirit and Recovery, each with its own rank/sublevel.
3. Four Essence slots, with a confluence Essence formed from the first three in the ordinary observed process.
4. Five abilities associated with each Essence; ability ranks advance independently and can be gated by attribute rank.
5. A rank-progress display that appears to derive from the four attribute sublevels. The arithmetic-mean formula remains a high-confidence inference, not an explicitly stated universal rule.
6. Advancement is opportunity- and dedication-sensitive; the Silver 4 wall is a real plateau. Rank disparity affects combat, with ability-specific exceptions.

**Primary reviewed locators:** Book 1 Chs. 8, 15, 19 and 99; Book 2 Chs. 5, 7, 8 and 22; Book 3 Chs. 14, 21 and 45; Book 4 Ch. 10; Book 5 Chs. 4, 7, 15, 18, 25, 27 and 50; Book 6 Ch. 41; Book 7 Chs. 15 and 29; Book 8 Ch. 68; Book 9 Ch. 45.

## Additional book findings that affect migration

The expanded Books 4–9 review adds several important constraints:

- **Two different Silver bottlenecks:** Book 6, Chapter 41 shows individual abilities stalling at Silver 4 while attributes remain Silver 3. Book 7, Chapter 15 separately identifies all four attributes reaching Silver 4 as the recognised Silver wall. Track these separately until the exact relationship is reconciled.
- **Rank-up is not just a level increment:** Books 5 and 9 show a purge/reconstruction transition and a period of physical strain/recovery. Species-specific rank-up effects are not fully established.
- **Silver-rank encounter dynamics change:** Book 9, Chapter 85 identifies swarms of weaker monsters, balanced packs and powerful solo/pair monsters. At Silver, even weak monsters become highly resilient and one-hit kills decline; the most dangerous groups are too numerous to focus down but too tough to clear quickly.
- **Rank disparity is not the only difficulty factor:** durability, mobility, attack variety, numbers, team composition, area effects, terrain, objectives and tactical skill all matter. Specific abilities/titles can bypass particular rank protections.
- **World-state magic affects difficulty:** magical density and magical saturation are separate. Density influences manifestation strength/rank and whether rituals/equipment function; saturation influences manifestation frequency. Desolation can also penalise recovery and increase spirit-coin costs.
- **Training/mastery is independent:** core use, Essence ability rank, physical/magical conditioning, combat technique and practical mastery are separate. A character with a strong ability set can still be undertrained.
- **Challenge opportunity changes by rank:** lower-rank characters may benefit from dangerous higher-rank encounters; Silver-to-Gold progression traditionally uses challenging Silver-rank monsters because Gold-rank monsters are too dangerous to fight casually.

Primary locators and chapter notes are in [PROJECT-SYSTEM research PR #143](https://github.com/remynopse-del/PROJECT-SYSTEM/pull/143).

## Existing engine dependencies found

The following were verified directly in the current branch source. This is a targeted audit, not yet a repository-wide exhaustive search.

| Existing dependency | Source | Current behaviour | Migration risk |
|---|---|---|---|
| Character XP and level save fields | `actors/hero/Hero.java` | `lvl` and `exp` are stored in save bundles and restored. | Removing or reusing these fields can break existing saves. |
| Level cap and XP curve | `Hero.java` | Maximum level is 30; XP threshold is `5 + 5 × lvl`. | Must not be confused with HWFWM rank/sublevels. |
| Maximum health | `Hero.updateHT()` | Base max health grows by 5 for each legacy level, plus boosts and modifiers. | Cannot simply stop level-ups without replacing or preserving health progression. |
| Attack/defence skill | `Hero.earnExp()` | Both increase on each legacy level-up. | Combat balance will change if XP is removed without a verified replacement. |
| Talent tiers and points | `Hero.talentPointsAvailable()`, `Talent.tierLevelThresholds` | Talent availability and tier progression depend directly on `lvl`. | Existing talent system is class-oriented and must not be mistaken for Essence ability progression. |
| Enemy XP award | `actors/mobs/Mob.java` | Enemy XP depends on the hero level versus mob `maxLvl`; Ascension has a special XP path. | Kill-count progression is embedded in enemy death handling. |
| Item and buff advancement | `Hero.earnExp()` | XP percentage is sent to equipped/carried items and multiple buffs/trackers. | Some equipment/artifact behaviours currently piggyback on XP. |
| Loot eligibility | `Mob.rollToDropLoot()` | Loot is suppressed when hero level exceeds mob `maxLvl + 2`. | Rank migration could unintentionally suppress or inflate loot. |
| Class-specific damage | `actors/Char.java` | Priest Guiding Light bonus damage includes `5 + hero.lvl`. | Legacy class behaviour must remain compatible for old saves; neutral System characters should not inherit it. |
| Level badges | `Badges.java` | Character-level milestones at 6, 12, 18, 24 and 30. | These badges need a separate System-rank/attribute achievement design if retained. |

Additional related fields such as item upgrade levels are **not** the same as character level and must not be renamed or repurposed. Weapon and armour strength requirements currently use item upgrade level, not directly the hero's `lvl`.

## Safe migration architecture

### Phase A — preserve compatibility

- Keep the legacy `lvl` and `exp` save fields readable for old runs.
- Do not reinterpret an old level number as Iron/Bronze/Silver rank.
- Keep old HeroClass saves and existing class talents functioning.
- New System characters use a separate progression record.
- Keep dungeon depth, legacy character level, overall System rank, four attribute ranks and individual ability ranks as separate fields.

### Phase B — add a data-only System progression profile

Suggested independent records (names are implementation proposals, not book terms):

- `overall_rank`: explicit rank enum, initially unverified/normal according to the approved character-creation rule.
- `attributes`: Power, Speed, Spirit and Recovery; each stores rank and sublevel separately from the existing numeric starting attribute values.
- `essence_slots`: four slots, with essence identity, linked attribute, confluence flag and source record.
- `abilities`: per-ability rank/sublevel/progress and rank-specific effect references.
- `advancement_events`: append-only source-linked events for training, relevant ability use, mastery, essence absorption, attribute advancement, rank thresholds and challenge outcomes.
- `rule_versions`: records which verified rule set and data catalogue were used.

Unknown values remain unknown. The first version must not award progression or calculate rank-up percentages by itself.

### Phase C — connect verified rule effects

- Use the LAW rule registry eligibility contract: only `law_verified`, `verified`, `executable=true`, `approved_for_runtime=true` rules can execute.
- Ability availability must also check acquisition, suppression and requirements.
- Attribute/combat modifiers require explicit numeric values, targets, operations and stacking policies.
- Add tests for old-save migration, new neutral characters, legacy classes, rank/attribute/ability separation, and fail-closed unknown rules.

### Phase D — replace legacy visible progression

Only after all dependencies are audited and replacements are verified:
- replace the visible generic level display with overall rank and attribute progress;
- convert character level-up notifications to restrained System messages;
- decide how legacy badges map to System achievements;
- decouple item/buff advancement from generic XP;
- revisit health, attack/defence, talent, enemy XP, loot and class-specific formulas individually.

## Prohibited shortcuts

- Do not convert level 1–30 directly into Normal/Iron/Bronze/Silver.
- Do not award ranks solely for killing a fixed number of monsters.
- Do not assume each dungeon floor corresponds to one character rank.
- Do not scale all monsters to the player's current rank.
- Do not turn the inferred average-sublevel percentage into a canon formula without approval.
- Do not reuse item upgrade levels as attribute sublevels.
- Do not add familiars to the current build; the user's scope decision excludes them.

## Next source and code work

1. Complete a repository-wide search for every use of `Hero.lvl`, `Hero.exp`, `earnExp`, `maxExp`, `MAX_LEVEL`, `maxLvl`, talent thresholds and XP callbacks.
2. Review all relevant LAW source records and locate exact Scofox source references for the existing 44-point starting budget, backgrounds and nature catalogue.
3. Continue sequential chapter review and cross-volume reconciliation for Books 1–9; retrieve primary text for Books 10–13 from authorized sources.
4. Resolve the open questions on attribute mastery, rank transitions, the Silver wall, ability-rank caps, rank disparity and monster ecology before runtime formulas are enabled.

## Current build status

This audit is documentation only. The title/nature UI remains in draft PR #14; CI run #57 succeeded and the installable APK is available. Device testing remains pending.
