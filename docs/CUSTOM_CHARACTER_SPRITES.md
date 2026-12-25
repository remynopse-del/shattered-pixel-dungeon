# Imported character sprite adapter

This branch adds a reusable `ImportedMobSprite` and four concrete visual adapters:

- `SystemSlimeSprite`
- `SystemDemonSprite`
- `SystemBloodMonsterSprite`
- `SystemHumanSoldierSprite` (NPC/ally prototype only; not a hero replacement)

## Runtime texture layout

The game expects locally staged animation-strip textures at:

```text
core/src/main/assets/sprites/system/
  monster_slime/{idle,walk,attack1,attack2,block,hurt,jump_fall,death}.png
  demon_a/{idle,walk,attack01,attack02,hurt,death}.png
  blood_monster_a/{idle,walk,attack01,attack02,hurt,death}.png
  human_soldier/{idle,walk,attack1,attack2,block,hurt,jump_fall,death}.png
```

Each PNG is one complete horizontal strip from the matching source animation, normalized to a compact frame size and aligned to a fixed baseline. The private importer writes these strips as `<asset_id>/<animation>/sheet.png`; copy them to the runtime names above. Do not commit the third-party binary art to the public source repository.

## Engine behaviour

The adapter builds a `TextureFilm` for each animation and records which texture belongs to each `MovieClip.Animation`. Before playback it switches to the matching texture, then delegates to `CharSprite.play`. Existing movement, attack-completion callbacks, death fade, shadows, status effects and health indicators remain in the original superclass.

The normalized engine frame sizes are Human Soldier 49×34, Slime 46×26, Demon_A 52×29, and Blood Monster_A 46×30. The common imported shadow width is reduced to 0.5 of the frame width to keep the ground shadow proportional to the visible artwork. The initial FPS values are provisional visual tuning, not combat timing. The four source strips are single-direction sequences; no directional support is claimed.

## Additional animation hooks

The adapter now exposes alternate attack, block, hurt, and jump/fall animations for the source strips that include them. These are presentation hooks for future actor/event integration. They must be called only after the corresponding PROJECT SYSTEM action has already been resolved; no animation frame may determine a hit, damage value, status duration, or progression result.

## Not connected yet

No existing Mob class has been assigned these sprites. This is intentional: the local texture files are not in the repository, and no PROJECT SYSTEM bestiary mapping has yet approved which game mob each asset should represent. Assigning the classes before staging textures would cause missing-texture failures. Human Soldier is not connected to HeroSprite.

## Required validation

1. Run the private importer against the original email ZIPs (all 28 dedicated strips plus four master reference sheets).
2. Copy all 28 engine-ready animation strips to the paths above.
3. Run the Java/Gradle tests and desktop build.
4. Connect one test mob and verify idle, move, both attacks, block, hurt, jump/fall, and death.
5. Add the remaining mobs only after the first visual test succeeds.
6. Build and install the Android APK after desktop validation.


## Continuous integration

The parent integration branch now includes a GitHub Actions workflow that runs `./gradlew :core:test` on pull requests. This sprite branch is stacked on that integration branch so the same core test job can validate the combined rules and sprite code. A passing CI result is still required before either pull request is marked ready for review.
