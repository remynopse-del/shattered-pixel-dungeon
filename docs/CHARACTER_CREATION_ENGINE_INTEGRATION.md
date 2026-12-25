# Character Creation — Android Engine Integration Plan

Status: first Java integration slice implemented on a draft branch; Android build and device validation are pending. The Java adapter mirrors the versioned PROJECT SYSTEM rules and does not call the Python service at runtime.

## Scope of this milestone

Integrate the existing Shattered Pixel Dungeon new-game flow with the approved first-pass character-creation data:

1. Player selects a nature (race).
2. Player selects a background.
3. The game previews the four starting attributes.
4. Player confirms the choices.
5. A new character seed is generated exactly once.
6. The starting essence is rolled deterministically from that seed and the versioned essence catalogue.
7. The committed choices and roll are saved with the character.
8. Scofox displays a concise text message confirming the committed result.

**Explicitly out of scope:** familiars, companions, pets, follower actors, familiar inventory, familiar progression, and any new party/ally system. Existing upstream game mechanics are not to be expanded into a familiar feature as part of this work.

## Product and design constraints

- Preserve the existing Pixel Dungeon turn-based dungeon loop, floor structure, combat, inventory, and save compatibility.
- Do not replace the existing hero-class selection until the new character-creation flow has a tested mapping to the existing engine. Nature and background are character identity data, not a replacement class system.
- Nature is selected by the player and does not alter starting attributes in this first balance pass.
- Background is selected by the player and applies the four-point starting allocation.
- Base attributes are Power 10, Speed 10, Spirit 10, Recovery 10. Each background allocates four points, giving a total of 44.
- Backgrounds: Guard (+3 Power, +1 Recovery); Scout (+3 Speed, +1 Spirit); Scholar (+3 Spirit, +1 Speed); Survivor (+3 Recovery, +1 Speed); Artisan (+2 Power, +2 Spirit); Field Medic (+3 Recovery, +1 Spirit).
- Candidate natures remain a proposed list from secondary HWFWM references until primary-source verification is complete. Do not label unverified traits as book canon.
- Scofox is text-only: no avatar, voice, or physical character. Messages are contextual and sparse. Do not interrupt ordinary movement or combat with chatter.
- The first essence is generated once for a genuinely new character. Loading, continuing, restoring, or replaying a save must never reroll it.
- Scofox may explain and report a committed result but must not choose a nature/background or reroll the essence.

## Required engine data

Persist a versioned character-creation record with at least:

- schema version
- character creation event ID
- character ID
- nature ID and nature catalogue version
- background ID and background rules version
- final Power, Speed, Spirit, and Recovery values
- one-time seed or equivalent deterministic roll provenance
- starting essence ID, rarity, and essence catalogue/rules version
- commit status or integrity marker

Use the engine's existing save/Bundle conventions. Avoid introducing a second independent save file unless the existing save architecture makes it unavoidable.

## Transaction and save/load rules

- Validate nature/background IDs and attribute bounds before committing.
- Generate the seed only after the player confirms.
- Compute the essence from the same versioned catalogue/rules used by the character record.
- Commit the full creation record as one logical operation. A failed creation must not leave a half-created character that can later receive a different essence.
- Save/load must preserve the exact choices, attributes, seed/provenance, and essence.
- Repeated loading or retrying a completed creation event must be idempotent.
- A genuinely new character receives one roll; an existing save receives none.
- Unknown or incompatible schema/catalogue versions must fail safely with a clear recovery path, not silently reroll.

## Pixel Dungeon compatibility

- The character-creation screens are outside the dungeon simulation and consume no world turns.
- After creation, the normal Shattered Pixel Dungeon action scheduler remains authoritative.
- No character-creation UI callback may advance an Actor or spend a turn.
- Do not change hero movement, attack timing, mob scheduling, floor generation, or item action costs in this milestone.
- Existing class-specific balance and equipment remain unchanged until a separate reviewed design defines how nature/background interact with them.

## Scofox presentation

Only show confirmation after the save transaction succeeds. Suggested concise messages:

- “Nature recorded: [nature].”
- “Background recorded: [background].”
- “Initial attributes established.”
- “Essence awakening complete: [essence] — [rarity].”

If the transaction fails, show a clear error and do not claim the character was created.

## Implementation status

Implemented in the current draft branch:

- Nature selection (12 candidate choices, paginated for phone-sized windows).
- Background selection (six packages) and live attribute preview.
- Confirm/cancel flow before the new game starts.
- Java deterministic SHA-256 counter roll adapter matching the PROJECT SYSTEM rarity-first/essence-second algorithm and its versioned 142-entry roll-eligible catalogue.
- One starting essence in slot 1; slots 2–4 remain empty.
- Nature, background, attributes, seed, essence, rarity weights, and catalogue/rule versions stored in the existing Hero Bundle save.
- Core JUnit tests for all background budgets, exact stat packages, deterministic repeat rolls, first-slot-only assignment, and invalid choices.
- Android workflow now triggers for this branch and its PR target.

Not yet validated or implemented:

- CI build/test result is pending; do not treat the feature as build-verified until the workflow completes successfully.
- No Android device playtest of the new character-creation screens yet.
- The four new attributes are stored and previewed as character-sheet data only. They do not alter existing Shattered Pixel Dungeon combat formulas yet.
- No Scofox post-creation text bubble is wired yet; the confirmation is currently the character-selection UI.
- Cross-language golden-vector comparison against Python is still required.
- Save/load roundtrip and app-restart behaviour need device-level verification.

## Browser playtest

A static browser interaction prototype is available at:

`https://htmlpreview.github.io/?https://raw.githubusercontent.com/remynopse-del/shattered-pixel-dungeon/feature/character-creation-engine-integration/playtest/native-character-creation/index.html`

It mirrors the selection and stat-preview flow and uses the same seeded essence algorithm. It is a prototype, not a browser build of the full game; manual interaction verification remains outstanding.

## Remaining implementation sequence

1. Verify the CI result for core tests and Android debug assembly.
2. Add fixed Python/Java golden vectors for deterministic essence rolls.
3. Add a character-sheet view for the stored nature, background, attributes, and essence.
4. Add restrained Scofox text-only confirmation after the creation data is committed.
5. Verify save/continue and app restart on Android without rerolling the essence.
6. Keep the PR draft and unmerged until review and device testing.

## Acceptance tests

- Every background produces the exact four values specified above and total 44.
- Nature selection is preserved and does not silently change the background attributes.
- Cancel/back before confirmation creates no character and consumes no essence roll.
- Confirming a new character creates exactly one seed and one essence result.
- Saving and loading preserves the same essence and all selected values.
- Reopening an existing save does not roll again.
- A failed save does not leave a partial character.
- Character-creation screens do not advance dungeon turns or actor time.
- Existing hero classes and baseline dungeon gameplay still work.
- No familiar/companion feature is introduced by this milestone.

## Release and review gates

- Keep this work on a feature branch stacked on the app-identity branch.
- Do not merge PR #8 or this follow-up automatically.
- Do not claim Android integration until the Java code, tests, APK, and device playtest demonstrate it.
- Keep browser prototypes labelled as prototypes; they are not the full game.
