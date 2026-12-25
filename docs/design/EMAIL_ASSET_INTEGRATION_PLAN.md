# Email Asset Integration Plan

## Goal
Use the assets from the user's 25 December 2026 email to make Terra and procedural dungeon floors easier to build, without turning the first playable version into a large art-integration project.

## Keep the first pass small

### Terra — first playable pass
- Keep the current game's tile scale and camera conventions. Do not rescale or mix several tile sizes in the same map.
- Start with a small camp clearing, portal, fire, a few paths, grass, trees, rocks and a stream. The island remains mostly wilderness; buildings and cleared land appear only after the player brings resources back.
- Use the **Medieval Village Exterior v1.0** pack only for a small number of later settlement buildings/props when needed. Its included license permits commercial and personal projects, permits modification, and asks for no mandatory credit (credit is appreciated).
- Use the **FL Houses Demo v1.0** pack for later house shells and interior room/furniture prototypes. Its included license permits commercial and personal projects and modification; credit is optional. Do not build the initial camp out of a large house set.
- Keep the map layout and POIs data-driven so the island can expand without replacing the map.

### Procedural dungeon — first playable pass
- Keep the existing Shattered Pixel Dungeon room/corridor generation and existing in-game visual language as the baseline. First improve variety through room/POI templates, not by replacing the whole renderer.
- Use the **Basic Caves & Dungeons 32x32 Standard v1.0** tiles only where its 32x32 scale can be supported cleanly. Its included license allows commercial/non-commercial use and editing, prohibits redistribution/resale of the pack, and requests credit to sch warn hild / the creator at schwarnhild.itch.io.
- The **RF Catacombs v1.0** props can be considered for later underground rooms; its included public-domain license allows personal/commercial use and editing, with credit appreciated.
- Add a few simple POI templates first: abandoned camp, resource cache, shrine/altar, monster den, sealed room and optional side chamber. Keep the main route readable and all POIs reachable.

## Reserve for later
These email attachments are useful but should not be imported into the first pass:
- **PP Interiors Pack Free Ver.**, **PPFurniturePackV1-FreeVer**, and **Pixel_16_interiors_v2_free** — later interiors/furniture. No license text was included in the inspected attachments; confirm the asset terms before redistribution or shipping.
- **Small Forest Asset Pack** — potentially useful for decorative foliage, fences, benches and chests; no license text was included in the inspected attachment. Confirm terms first.
- **2D Pixel Dungeon Asset Pack v2.0**, **Enemy_Animations_Set**, **DungeonTale**, **PixelPack_Tiles**, and **dungeon-pack-free_version** — hold for later review. The inspected email attachments did not include sufficient license terms for these packs. Some are visually useful, but do not ship them until their license/attribution terms are confirmed.
- **Premium Pack (1).png** and **zeo254-completed-commission.png** are previews/reference images, not a substitute for the source assets or license terms.

## Implementation order
1. Preserve the current game tiles and room generation; prototype a compact Terra camp using existing compatible assets.
2. Add one reusable building shell and one interior room as a later settlement-upgrade test, using FL Houses assets.
3. Add the first small dungeon POI templates and validate deterministic generation/reachability.
4. Add cave tiles and catacomb props only after tile-scale and palette tests.
5. Expand to deeper-floor themes and more detailed interiors after mobile memory/performance checks.

## Technical rules
- Keep imported art in clearly named, source-attributed folders. Do not rename away source identity.
- Preserve original files and licenses; make only derived sprite sheets for the game's actual tile format.
- Do not mix 16px, 32px and 48px tiles in one tileset without an explicit conversion pass.
- Use deterministic seeds for procedural layouts; visual decoration must not change collision or path connectivity.
- Keep all art optional to the procedural template system so missing art cannot break save loading or map generation.
- Before shipping, verify the license for every individual asset pack and include required attribution in the game's credits.
