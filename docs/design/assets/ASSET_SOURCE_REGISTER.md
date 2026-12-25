# Shattered System Dungeon — Asset Source Register

Last reviewed: 2026-12-25

This register tracks the asset packs supplied by the project owner through Gmail and the ChatGPT Library. The owner has authorised use of their supplied packs for this project. That permission does not replace each pack's own licence, and it does not automatically permit public redistribution of source archives or modified source files in this public GitHub repository.

## Retrieval audit

Checked the connected Gmail account for project asset messages and checked the ChatGPT Library for relevant source files and references.

### Gmail: 25 December 2026 — asset collection

Recovered from the message attachments during this session:

- `basic tileset 32x32 pixels - sample.zip`
- `Pixel_16_interiors_v2_free.zip`
- `DungeonTale.zip`
- `Enemy_Animations_Set.zip`
- `Small Forest Asset Pack.zip`
- `basic caves and dungeons 32x32 standard - v1.0.zip`
- `MedievalVillageExteriorv1.0.zip`
- `PixelPack_Tiles.zip`
- `2D Pixel Dungeon Asset Pack v2.0.zip`
- `RF_Catacombs_v1.0.zip`
- `dungeon-pack-free_version.zip`
- `FL_Houses_Demo_v1.0.zip` (recovered earlier)
- `Super Pixel Effects Gigapack (Free Version) v3.4.0.zip`
- `FreeCharactersAnimationsAssetPack (2).zip`
- `Tiny RPG Character Asset Pack 02 v1.01-Free Demon_A&Blood Monster_A (1).zip`

Some RAR attachments could not be retrieved by the Gmail connector in this pass: Dungeon Gathering Free Version, PP Interiors Pack Free Ver., and PPFurniturePackV1-FreeVer. Their filenames and existence are known from the email, but their bytes were not recovered.

### ChatGPT Library

Relevant material located includes:

- Pixel character/effect atlases and character roster sheets.
- PROJECT SYSTEM visual handoff/expansion art packs.
- `2D_TopDown_PixelArt_Blender_Production_Research.md`.
- HWFWM reference material and the LitRPG dungeon-design guide.

These Library items are reference sources; they are not automatically suitable as in-game runtime assets. In particular, large concept sheets require measured cropping, scale and style checks before any integration.

## Licence and integration decisions

| Source | Licence evidence found | Project handling |
|---|---|---|
| RF Catacombs v1.0 | Public domain; personal/commercial use and edits allowed; no resale of pack | Suitable for later dungeon integration; retain attribution note as courtesy |
| DungeonTale | CC BY-ND 4.0 | Only use unchanged assets with attribution; do not recolour, crop, or otherwise adapt without separate permission |
| Medieval Village Exterior v1.0 | Commercial/personal use and modification allowed; no redistribution of pack or inclusion in other downloadable packs; optional credit | Derived game tiles may be used in the game; do not publish the original pack or a repackaged copy |
| Basic Caves & Dungeons 32x32 | Commercial/non-commercial use and edits allowed; no redistribution/resale, including modified assets; credit requested | Use only as game implementation assets; do not republish the source pack or modified pack as a standalone download |
| FreeCharactersAnimationsAssetPack | Personal/commercial use and modification allowed; credit appreciated; redistribution/resale prohibited | Do not commit the pack or its modified sprite sheets to the public repository. Keep as a local source and integrate only through a distribution-compliant game build after a legal review |
| Super Pixel Effects Gigapack (Free) | Game/application bundling permitted; standalone public redistribution prohibited; attribution required; AI-training use prohibited | Eligible for a future game-only integration with credit. Combat effects remain deferred; do not add them in this Terra pass |
| Tiny RPG Character Asset Pack 02 | No licence/readme/terms file found inside the supplied ZIP | Hold; do not commit or integrate until its licence is confirmed |
| Small Forest Asset Pack | No licence file found in the supplied ZIP | Hold pending licence confirmation |
| DungeonTale/Enemy animation/other packs | Some packages contain no clear terms or have only a pack-specific notice | Verify each pack's terms before public-repository integration |

## Current first-pass Terra and dungeon use

- The existing committed `terra_ground_16.png` is a derived 16px ground atlas from the Medieval Village Exterior source. It is a game implementation asset, not a copy of the original source ZIP.
- The existing Terra map JSON and dungeon POI JSON remain prototype data and are not yet connected to a playable Terra runtime.
- Keep house interiors and furniture packs reserved for later Terra settlement upgrades and deeper dungeon levels.
- Keep the existing Shattered Pixel Dungeon generator as the baseline until optional POI placement has deterministic reachability and regression tests.
- Do not replace the game's existing player/nature sprites with large character sheets without measured frame dimensions, direction mapping, pivot consistency and a device-scale readability test.
- Do not introduce familiars, pets or followers.
- Do not introduce new combat effects in this asset pass.

## Next asset gates

1. Confirm the licences for the Tiny RPG Character, Small Forest, and remaining RAR packs.
2. Build a small measured atlas import with source attribution and frame metadata for assets whose licences allow it.
3. Validate tile size, transparent padding, frame layout, pivots and nearest-neighbour scaling.
4. Keep the Terra starting clearing visually consistent with the canonical starting-town map; use later house/interior assets only as settlement stages unlock.
5. Test on Android before promoting any new atlas to the default runtime asset set.
