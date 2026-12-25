# Optional local sprite atlases

The first runtime integration is deliberately narrow: the normal skeleton enemy can use a locally generated four-frame idle animation from the approved Pixel_Poem dungeon pack. The existing shipped skeleton sheet remains responsible for run, attack, and death animations. Vault skeletons continue using the original art.

## Local Android build

1. Import the privately held source archives using the instructions in [LOCAL_ASSET_IMPORT.md](LOCAL_ASSET_IMPORT.md).
2. Install Pillow in the local Python environment: `python3 -m pip install Pillow`.
3. From the repository root run:

```sh
python3 tools/build_optional_sprite_sheets.py
```

4. Build/install the Android debug APK as usual.

The generated atlas is written to `core/src/main/assets/optional_user_assets/generated/skeleton_idle.png`. That entire optional asset directory is Git-ignored. The public repository and standard CI build therefore do not contain or redistribute the creator's PNGs.

## Runtime behaviour and fallback

- The game checks for the optional atlas before selecting it.
- When present, only the ordinary skeleton's idle loop uses the four-frame sheet.
- Run, attack and death switch back to the original game sprite sheet.
- When absent, the original idle/run/attack/death animations remain unchanged.
- The Vault skeleton retains its original sprite.
- No gameplay statistics, AI, collision, actor state, map terrain, save format or LAW rules are changed.

## Source and licence boundary

Source frames: Pixel_Poem, [2D Pixel Dungeon Asset Pack](https://pixel-poem.itch.io/dungeon-assetpuck). The existing asset audit records permission for game use and the restriction against redistributing/reselling the source assets separately. The generated atlas is a local game-use derivative and is not committed. Keep the source archive and attribution record privately available.

## Validation limits

CI can compile and test the fallback path because the private atlas is intentionally absent from the repository. A local Android build with the user's imported files is required to visually verify frame timing, scale, transparency and the idle-to-action transitions on-device.
