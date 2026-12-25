# Asset Import Manifest — First Content Slice

This manifest is an integration selection, not a copy of the source packs. Original ZIP files remain outside the repository. Only optimized, game-integrated PNGs may be committed.

## Character sheets

All character sources use transparent RGBA PNGs. The original animation frame canvases are 96×96 (FreeCharacters) or 100×100 (Tiny RPG Character pack). Inspection of the idle frames shows the visible character artwork itself is roughly 15–22 pixels high/wide, so a 32×32 game frame can preserve the original pixel detail with transparent padding and a bottom-centred anchor. Do not downscale the artwork merely to fit the 16×16 dungeon floor tile; character sprites may visually occupy more than one tile while their collision remains one cell.

| Game role | Source pack / folder | Animation | Frames | Source frame |
|---|---|---|---:|---:|
| Player starter visual | FreeCharacters / Human Soldier / No_Shadows | Idle | 6 | 96×96 |
| Player starter visual | same | Walk | 8 | 96×96 |
| Player starter visual | same | Attack 1 / Attack 2 | 8 each | 96×96 |
| Player starter visual | same | Block | 6 | 96×96 |
| Player starter visual | same | Hurt | 4 | 96×96 |
| Player starter visual | same | Death | 10 | 96×96 |
| Player starter visual | same | Jump/Fall | 6 | 96×96 |
| Early monster | FreeCharacters / Monster Slime / No_Shadows | Idle | 6 | 96×96 |
| Early monster | same | Walk | 8 | 96×96 |
| Early monster | same | Attack 1 / Attack 2 | 8 each | 96×96 |
| Early monster | same | Block | 6 | 96×96 |
| Early monster | same | Hurt | 4 | 96×96 |
| Early monster | same | Death | 10 | 96×96 |
| Early monster | same | Jump/Fall | 6 | 96×96 |
| Monster | Tiny RPG Character pack / Demon_A / no-shadow folder | Idle | 6 | 100×100 |
| Monster | same | Walk | 8 | 100×100 |
| Monster | same | Attack 01 / Attack 02 | 7 each | 100×100 |
| Monster | same | Hurt / Death | 4 each | 100×100 |
| Monster | Tiny RPG Character pack / Blood Monster_A / no-shadow folder | Idle | 6 | 100×100 |
| Monster | same | Walk | 8 | 100×100 |
| Monster | same | Attack 01 / Attack 02 | 8 each | 100×100 |
| Monster | same | Hurt / Death | 4 each | 100×100 |

### Import rules

- Build one compact atlas per character with a fixed 32×32 cell size and a metadata table mapping animation names to frame indices.
- Keep source frame order; never reorder attack, hurt or death frames by visual guesswork.
- Preserve transparency and nearest-neighbour pixel edges.
- Centre each sprite horizontally and align its feet/bottom to the same baseline. Record any animation-specific pivot correction.
- Prefer the no-shadow variants; Shattered's CharSprite already renders its own world shadow.
- Use a dedicated sprite subclass per character and preserve a one-cell gameplay footprint.
- The 96×96/100×100 full character sheets are reference sheets; use the dedicated action strips for the first implementation.

## First effects selection

Use only entries marked [Free] in the supplied asset_list.txt. The archive also contains paid-only content; do not import paid-only entries.

| Effect ID | Intended presentation use | Source frame size | Timing |
|---|---|---:|---:|
| attack_slash_001 | melee impact overlay | 32×32 small | 15 FPS |
| attack_claw_001 | monster melee impact overlay | 32×32 small | 15 FPS |
| spell_heal_001 | healing spell visual | 64×64 small | 15 FPS |
| spell_attack_up_001 | buff visual | 64×64 small | 15 FPS |
| spell_haste_001 | haste visual | 64×64 small | 15 FPS |
| spell_poison_001 | poison visual | 64×64 small | 15 FPS |
| lightning_burst_001 | lightning spell/impact | 32×32 small | 15 FPS |

The effects guide specifies 15 FPS (approximately 66.7 ms per frame). Animation timing is presentation-only; gameplay status, damage and resource costs must be resolved by the deterministic rules adapter.

## Attribution and restrictions

- **FreeCharactersAnimationsAssetPack:** use and modification are allowed for personal/commercial purposes; credit is appreciated. The supplied license prohibits redistribution/resale of the asset itself. Keep the source archive private and do not publish a standalone asset pack. Public APK redistribution should remain blocked until the game-bundling interpretation is confirmed.
- **Tiny RPG Character Asset Pack 02:** publisher listing permits personal/commercial game use and modification; do not redistribute/re-upload the source pack or its extracted files. Credit is optional/appreciated. https://zerie.itch.io/tiny-rpg-character-asset-pack-02
- **Super Pixel Effects Gigapack:** game/application bundling and commercial use are allowed; attribution is required; standalone asset-pack redistribution is forbidden. Include **“Super Pixel Effects Gigapack — Will Tice / unTied Games”** in game credits. The license also forbids using the pack as AI training material; this project uses it as visual game content, not as training data. https://untiedgames.com/files/license.txt

## Import status

- [x] Original archives re-read from the user's Gmail message, subject **Pixel d**.
- [x] Character source frame sizes and action-strip frame counts inventoried.
- [x] Free/paid effect distinction checked against the supplied asset list.
- [ ] Generate final 32×32 character atlases and animation metadata.
- [ ] Generate optimized effect strips/atlases.
- [ ] Add integrated PNGs, metadata, attribution and license notices to the game.
- [ ] Verify actual frame playback and sprite scale in the game.
