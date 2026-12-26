# Optional enemy animation strips

The user-owned `Enemy_Animations_Set.zip` is an approved private project input. Do not commit its original archive, extracted source PNGs, generated PNGs, or `.aseprite` file to the public repository.

## Import and build

1. Extract all 16 PNG strips and `enemies.aseprite` into `core/src/main/assets/optional_user_assets/enemy_animations_source/`.
2. Install Pillow in the local build environment.
3. Run `python tools/build_optional_enemy_animations.py`.
4. The builder creates `generated/enemy_animations/<enemy>/<animation>.png` and a `manifest.json` beneath the existing gitignored `optional_user_assets` directory.

The builder validates the complete PNG set before replacing generated output, enforces 32×32 frames, preserves frame order and alpha, normalizes the source typo `movemen` to `movement`, rejects duplicate names, and records source hashes and frame counts. It also parses the Aseprite animation tags and checks every tagged animation against its PNG strip's frame count.

## Timing and runtime integration

The supplied Aseprite timeline contains 162 frames: 160 frames are 100 ms and two are 300 ms. The longer holds are the final frames of `skeleton2_death` and `skeleton2_death2`. The PNG strips contain 162 frames in total. The manifest preserves each animation's individual `frame_durations_ms` array; 10 FPS is only the nominal base cadence, not a claim that every frame has equal duration.

If `enemies.aseprite` is omitted, the builder records a clearly labelled 10 FPS fallback with 100 ms per frame. Include the source timeline for production builds so deliberate holds are not lost. Idle and movement are provisionally marked as looping; attack, damage and death are one-shot. The loop flags remain a game-side convention to validate.

Runtime code must synchronize hit/damage presentation with actual combat callbacks, keep collision independent from visual dimensions, and retain the shipped sprite as a fallback. This PR builds and validates private animation assets; it does not yet map the 32×32 strips into gameplay.

The current 32×32 art has not yet been approved for direct gameplay use. The game's existing skeleton atlas uses 16×16 cells. A 32×32 sprite can alter visual footprint, origin, depth sorting, health-bar placement and screen readability. Test those in a private local build before enabling any replacement. Do not map the supplied `vampire` art to a game enemy until its intended entity match is confirmed.

## Asset inventory

- skeleton1: attack 9, death 17, idle 6, movement 10, take_damage 5
- skeleton2: attack 15, death 15, death2 15, idle 6, movement 10, take_damage 5
- vampire: attack 16, death 14, idle 6, movement 8, take_damage 5

All strips are 32 pixels high and their widths are exact multiples of 32. The original `enemies-skeleton2_movemen.png` filename is retained in the manifest while its generated animation name is normalized.
