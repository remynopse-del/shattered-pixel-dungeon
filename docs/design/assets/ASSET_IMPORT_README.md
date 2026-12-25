# Terra and dungeon first asset pass

The user confirms ownership/access to the supplied asset packs. This pass keeps the first live-facing art at a 16px cell scale and avoids importing every pack at once.

## Included
- `ASSET_SOURCE_REGISTER.md`: Gmail/Library retrieval audit, source-pack inventory and licence/redistribution decisions.
- `terra_ground_16.png`: 16px ground atlas derived from Medieval Village Exterior and the basic terrain sample.
- `terra_start_map.json`: authored island layout metadata and POI plan.
- `dungeon_poi_templates.json`: first biome-aware POI catalogue for procedural dungeon generation.
- A matching visual map preview is supplied separately as `terra_start_map.png`.

## First pass
Design intent: Terra begins as a small camp with a portal and campfire, surrounded by wilderness. The current runtime has the portal and basic geography; the campfire and shelter props are not placed yet. Resources from dungeon expeditions unlock new buildings and services. House interiors, furniture and larger village packs are reserved for later settlement stages.

The current dungeon generator remains the baseline. The POI catalogue adds abandoned camps, resource caches, monster dens, System shrines, collapsed passages, sealed stores, rare waystations, elite lairs, archives and boss approaches. The only optional Essence draw remains after milestone bosses.

## Later packs
FL Houses Demo, PP Interiors, PP Furniture and Pixel 16 Interiors are reserved for Terra upgrades. RF Catacombs, Dungeon Gathering, 2D Pixel Dungeon, DungeonTale, Enemy Animations Set, PixelPack Tiles and the larger dungeon pack remain candidates for deeper dungeon themes.

## Runtime status
- `TerraMapDefinition.java` parses and validates the authored Terra map dimensions, start cell and POI IDs/coordinates/states.
- `TerraLevel.java` creates the first deterministic, playable 48×36 refuge at depth zero, using the same start cell and geographic anchors as the JSON specification. The current layout is hard-coded; the JSON file is validated reference data, not yet the runtime source of truth.
- `TerraTerrainTilemap.java` renders the compact 16px Terra ground atlas. The portal enters dungeon floor 1, and floor 1's surface transition returns to Terra for new runs that do not hold the Amulet.
- Terra saves its enabled state and refuge progress, skips random dungeon loot, and disables the normal monster respawner. Legacy saves without the Terra flag retain their original surface/Amulet behaviour.
- This is a playable geography prototype, not final canonical map art. Campfire/shelter props, cliffs, cave, shipwreck, POI markers, NPCs, and settlement services are still future work. The original canonical starting-town map comparison is still required before finalising the art/layout.
