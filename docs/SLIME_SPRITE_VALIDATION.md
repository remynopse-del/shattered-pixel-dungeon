# Slime Sprite Validation

Status: source-strip validation passed; game renderer runtime validation pending.

## Input and scope

Validated the eight imported Slime animation strips from the user's supplied character asset pack. The effects pack is excluded. Validation used the locally staged, normalized character-only files; no third-party image binaries are committed here.

## Results

All eight strips have consistent 46 x 26 pixel frame cells, non-empty alpha content, and matching frame-image and strip dimensions.

| Animation | Frames | Cell size |
| --- | ---: | --- |
| Idle | 6 | 46 x 26 |
| Walk | 8 | 46 x 26 |
| Attack 1 | 8 | 46 x 26 |
| Attack 2 | 8 | 46 x 26 |
| Block | 6 | 46 x 26 |
| Hurt | 4 | 46 x 26 |
| Jump/fall | 6 | 46 x 26 |
| Death | 10 | 46 x 26 |
| **Total** | **56** | |

## Texture-path check

The existing SystemSlimeSprite adapter expects these runtime texture paths:

- sprites/system/monster_slime/idle.png
- sprites/system/monster_slime/walk.png
- sprites/system/monster_slime/attack1.png
- sprites/system/monster_slime/attack2.png
- sprites/system/monster_slime/block.png
- sprites/system/monster_slime/hurt.png
- sprites/system/monster_slime/jump_fall.png
- sprites/system/monster_slime/death.png

A local mock-game staging check confirms that all eight files exist at the expected paths. This is a mock staging check, not proof of a successful game build.

## Code review observations

- SystemSlimeSprite registers all eight strips using the validated 46 x 26 frame geometry and matching frame counts.
- ImportedMobSprite changes texture when a registered animation is played and keeps animation separate from combat resolution.
- The current legacy SlimeSprite class remains unchanged. The imported adapter is a separate SystemSlimeSprite class; no existing Mob is assigned to it yet.
- The imported animation FPS values are provisional visual tuning, not gameplay values.
- The game renderer has not yet been launched against these textures. No Gradle build or Android APK test is claimed.

## Next checks

1. Stage the eight local PNG strips into an actual game source checkout (the current staging directory is a mock).
2. Run the core desktop renderer or an isolated sprite scene to confirm texture loading, animation playback, and texture switching.
3. Only after renderer verification, add a test-only spawn route or fixture. Do not create a gameplay Slime definition until PROJECT SYSTEM supplies the missing authoritative creature data.
