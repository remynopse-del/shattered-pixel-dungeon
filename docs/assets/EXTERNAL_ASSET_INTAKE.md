# External game-asset intake and licence audit

Audit date: 2026-12-25  
Project: Shattered System Dungeon  
Scope: archives recovered from the user's Gmail attachments. The archives were inspected locally for structure and visual suitability; no source art has been copied into this public repository.

## Intake decisions

The packs below grant use in games (including commercial games) but prohibit redistribution/resale of the asset files. Therefore, do not commit the raw archives, extracted source PNGs, repackaged atlases, or modified source assets to this public GitHub repository. They may be used as game content only in accordance with each creator's terms. Keep original archives in the user's private storage and retain creator credit in the game's credits where requested/preferred.

| Supplied archive | Creator / source | Licence terms found on creator page | Visual/technical fit | Decision |
|---|---|---|---|---|
| `2D Pixel Dungeon Asset Pack v2.0.zip` | Pixel_Poem — https://pixel-poem.itch.io/dungeon-assetpuck | Free version may be used in free and commercial projects; modification allowed; credit appreciated, not required; no redistribution/resale. The page distinguishes the free legacy pack from newer paid additions. | Strong dungeon-theme candidate. Contains 16×16 monster animation frames and small dungeon character/tileset sheets. | Approved for in-game use subject to preserving credit and not distributing the source files separately. Do not commit archive or extracted art to public repo. |
| `Small Forest Asset Pack.zip` | rowdy41 — https://rowdy41.itch.io/small-forest | Personal and commercial games allowed; modification allowed; credit preferable; no resale of assets, including modified assets. | Strong top-down forest-prop candidate; author describes a 16×16 grid. Includes trees, bushes, fences, flowers, grass/earth/stone paths, bench and chest. | Approved for in-game use with credit. Do not commit source archive or extracted art to public repo. |
| `Pixel Art Top Down - Basic v1.2.3.zip` | Cainos — https://cainos.itch.io/pixel-art-top-down-basic | Free/commercial projects and modification allowed; credit appreciated, not required; no redistribution/resale. | 32×32 top-down props, trees, grass/stone/wall tilesets; likely a scale/style mismatch with the current 16×16 dungeon foundation unless deliberately downsampled/re-authored. | Legal for game use; hold as reference/secondary candidate. Do not mix into canonical map without a controlled visual-scale test. Do not commit source files publicly. |
| `basic tileset 32x32 pixels - sample.zip` | schwarnhild — https://schwarnhild.itch.io/basic-tileset-and-asset-pack-32x32-pixels | Creator page permits commercial/non-commercial projects and editing; prohibits redistribution/resale; credit appreciated. The supplied archive is explicitly a sample of the larger 32×32 pack. | One grass-themed 32×32 sample tilesheet; likely not a direct fit for the current 16×16 dungeon base. | Hold as visual reference only pending a 32×32 scale decision. Do not commit source file publicly. |
| `Enemy_Animations_Set.zip` | Pixel_Poem — same dungeon pack page | Page identifies this as a free animation set; general pack licence applies. | Additional idle/walk/attack/hit/death animations for selected enemies. | Candidate for a later animation compatibility review. Do not commit source files publicly. |
| Other attached archives (interiors, furniture, DungeonTale, medieval village, caves/catacombs, effects, character packs) | Creator/source not yet individually matched | Not audited yet. | Mixed styles, engines, scales and formats. | Quarantined from project integration until exact creator page and licence are identified. |

## Current project art direction constraints

- Preserve the canonical starting-town map as the primary visual/layout reference.
- Keep the established top-down 2D pixel-art camera, terrain language, scale, palette and detail density consistent.
- The existing Shattered Pixel Dungeon foundation uses compact tile/sprite scales; 32×32 packs are not automatically interchangeable.
- Treat the Pixel_Poem dungeon sprites and rowdy41 forest props as supplementary candidates, not replacements for canonical terrain or map assets.
- Any integration must preserve animation frame order, pivots, transparency, collision footprints and attribution records.

## Verified package inventory

The following hashes identify the exact received archives inspected in this audit:

- `2D Pixel Dungeon Asset Pack v2.0.zip`: `efb5711728cd031b14d1333ad71329d2622bf9f11853a7cb7d216326e1d33f9d`
- `Small Forest Asset Pack.zip`: `2756932e87ec52f4d641c8567f26009b5c63439b8cc477242f7d3f4c55548a0b`
- `basic tileset 32x32 pixels - sample.zip`: `2215ad35c8a007ff6bfee0bf54a9fa552fb49f927d64b5a9e530d8e783d8b867`
- `Pixel Art Top Down - Basic v1.2.3.zip`: `1307ddf193b5d6b1f0ff93c78dce2d793b4fa471d805eaa2164d072ce449afde`

## Not yet cleared

The archive contents and the public creator pages do not prove the provenance of every file in the email. The user's own download/purchase records should be retained. Other email attachments remain quarantined until their exact creator and licence are independently identified.

## Sources

- Pixel_Poem: https://pixel-poem.itch.io/dungeon-assetpuck
- rowdy41: https://rowdy41.itch.io/small-forest
- Cainos: https://cainos.itch.io/pixel-art-top-down-basic
- schwarnhild: https://schwarnhild.itch.io/basic-tileset-and-asset-pack-32x32-pixels
