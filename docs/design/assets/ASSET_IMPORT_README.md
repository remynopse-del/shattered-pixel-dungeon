# Terra and dungeon first asset pass

The user confirms ownership/access to the supplied asset packs. This pass keeps the first live-facing art at a 16px cell scale and avoids importing every pack at once.

## Included
- `ASSET_SOURCE_REGISTER.md`: Gmail/Library retrieval audit, source-pack inventory and licence/redistribution decisions.
- `terra_ground_16.png`: 16px ground atlas derived from Medieval Village Exterior and the basic terrain sample.
- `terra_start_map.json`: authored island layout metadata and POI plan.
- `dungeon_poi_templates.json`: first biome-aware POI catalogue for procedural dungeon generation.
- A matching visual map preview is supplied separately as `terra_start_map.png`.

## First pass
Terra begins as a small camp with a portal and campfire, surrounded by wilderness. Resources from dungeon expeditions unlock new buildings and services. House interiors, furniture and larger village packs are reserved for later settlement stages.

The current dungeon generator remains the baseline. The POI catalogue adds abandoned camps, resource caches, monster dens, System shrines, collapsed passages, sealed stores, rare waystations, elite lairs, archives and boss approaches. The only optional Essence draw remains after milestone bosses.

## Later packs
FL Houses Demo, PP Interiors, PP Furniture and Pixel 16 Interiors are reserved for Terra upgrades. RF Catacombs, Dungeon Gathering, 2D Pixel Dungeon, DungeonTale, Enemy Animations Set, PixelPack Tiles and the larger dungeon pack remain candidates for deeper dungeon themes.

## Runtime status
- `TerraMapDefinition.java` now parses and validates the authored Terra map dimensions, start cell and POI IDs/coordinates/states. It is a data-validation layer only; it does not yet create a playable level or connect the portal transition.
This is the first art/data import, not yet a live renderer hookup. The existing generator remains unchanged until the runtime loader and Android tests are added.
