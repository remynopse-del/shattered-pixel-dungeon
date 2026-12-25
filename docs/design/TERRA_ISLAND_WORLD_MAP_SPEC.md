# Terra Island — World Map and Rebuilding Design

## Status
Original game-design proposal. Not yet connected to runtime map generation. The original canonical starting-town map image was not present in the currently accessible search results, so this specification uses the available Elarion, Verdant Foothills, Four Realms and pixel-art production references for broad style only. Re-upload the canonical starting-town map to lock exact scale, palette, path widths and geographic continuity.

## Narrative premise
Earth's integration left most of the planet uninhabitable. The System preserved Terra as a refuge where humanity can recover. The island begins barren and develops as expeditions bring back resources, residents, knowledge and trade opportunities. Terra is a persistent hub, not a menu.

## Map composition
- One large island with a readable irregular coastline, beaches, cliffs, rocky headlands, coves and a natural harbour.
- A small initial refuge near the central-west coast: a few shelters, campfire, portal clearing and minimal dirt paths.
- A dormant System obelisk and broken ring of old stonework near the refuge.
- North: dense forest, stream and waterfall.
- Northeast: rocky highlands and cave entrance.
- East: abandoned coastal settlement ruins and shipwreck cove.
- Southeast: fertile valley, freshwater lake and marsh.
- South: windswept grassland and standing stones.
- Southwest: overgrown forest, collapsed road and old-world ruins.
- West: cliffs, narrow pass and lookout.
- Winding paths connect known locations but leave substantial wilderness for discovery.

## Geography constraints
- Streams flow downhill and connect to lakes, marshes or the sea.
- Paths route around cliffs, deep water and impassable wetlands; crossings need visible bridges or fords.
- Forest boundaries, shorelines and elevation transitions are irregular, not rectangular biome blocks.
- Landmarks are distributed with deliberate travel distances and route choices.
- Every POI has an access condition, discovery state, resource profile and optional encounter/quest hooks.
- The central refuge remains visually small at the start; future buildings occupy reserved expansion plots.

## Persistent settlement progression
1. Camp: portal, fire, temporary shelter and basic storage.
2. Safe camp: beds, water, food storage, first merchant and recovery.
3. Work yard: gathering station, blacksmith and basic crafting NPCs.
4. Settlement: housing, market stalls, farm plots, medical tent and notice board.
5. Established refuge: specialist workshops, research archive, training grounds, defensive perimeter and harbour facilities.

Unlocks must be driven by actual deposited resources, rescued/arriving NPCs, discovered recipes and completed quests. Avoid granting facilities merely because the player reached a dungeon depth.

## Hub services
- Portal: returns the player to the last safe dungeon checkpoint and back to Terra.
- Merchants: buy/sell using implemented currencies and inventory rules.
- Crafters: unlock recipes from discoveries and professions; do not fabricate item effects.
- Training: offer supported progression activities and record events.
- Research: catalogue discovered creatures, locations, materials and abilities.
- Recovery: rest and treat injuries/statuses using implemented systems.
- NPC gifts: allow an optional unwanted Essence to be gifted to a compatible NPC; NPC acquisition and future use must be persisted and visible.

## Dungeon expedition loop
Prepare on Terra → enter dungeon → explore procedural floors and POIs → fight monsters → every tenth floor trigger a boss encounter → claim boss reward and optional Essence draw → choose accept, decline, gift to an eligible NPC or sell → return to Terra → deposit resources and improve the island.

Bosses should be thematic and source-inspired, but boss abilities and rewards must be fully specified as game content. The Essence draw is a separate reward event and must never silently replace guaranteed boss loot.

## Boss cadence and Essence handling
- Boss milestone floors: 10, 20, 30, etc.
- Every milestone boss has a bespoke arena, readable telegraphs, multiple tactics and a reward summary.
- On victory, offer one optional Essence draw according to configured rarity weights. Weights are game-design balance values, not book-established odds.
- The first character Essence remains a separate forced onboarding draw; later boss draws are optional.
- Declining must not force an immediate reroll. Gift/sell options appear only if the player has an eligible recipient or merchant.
- Persist the draw result, decision and recipient/transaction so save/load cannot reroll or duplicate rewards.

## Procedural dungeon map expansion
- Keep deterministic generation from a saved seed.
- Increase floor dimensions only after mobile performance and readability tests.
- Generate more points of interest from weighted, biome-aware templates: shrines, abandoned camps, monster lairs, sealed vaults, resource pockets, collapsed halls, altars, faction outposts, puzzle rooms, hidden passages and boss approaches.
- POI placement must respect connectivity, reachability, collision, room spacing and the floor's encounter budget.
- Every floor needs a navigable main route, optional branches and a clear exit objective.
- Use world/biome context, dungeon depth, prior discoveries and faction state to select POIs; avoid a repetitive random-table-only feel.
- Never reveal undiscovered POIs on the map.

## UI direction
- Terra map: clean parchment/slate map with fog-of-war, discovered POI markers, route lines and an optional legend.
- Settlement: tap buildings/plots to open contextual speech-bubble panels; no unnecessary permanent UI.
- Dungeon: compact mobile HUD; map and journal are on demand; boss milestones receive a clear encounter banner.
- Essence draw: show name, rarity and a concise decision panel; distinguish rarity from power.
- System messages remain text-only, brief and context-sensitive. Silence is intentional.

## Art direction references
Use the available Elarion and Verdant Foothills concepts for dense natural detail, village-scale landmarks, rivers/waterfalls, timber-and-stone structures, paths and readable POIs. Use the Four Realms pixel-art reference for top-down settlement density and palette consistency. Use the Mystical Ruins reference for overgrown Earth remnants, abandoned roads, shrines and underground/cavern motifs. These are visual guidance, not canon maps or direct assets.


## Email asset selection — simple first pass
The user's 25 December 2026 asset email has now been inspected. Keep the initial implementation deliberately small:
- Terra's first camp should use the game's existing compatible tile language for its ground, paths, portal clearing and basic props. Keep most of the island undeveloped.
- For later settlement buildings and interior prototypes, use the **FL Houses Demo v1.0** pack first; its included license permits personal/commercial use and modification, with credit optional.
- Use **Medieval Village Exterior v1.0** sparingly for later village structures and props; its included license permits personal/commercial use and modification, with credit appreciated.
- For dungeon variety, preserve the existing Shattered Pixel Dungeon generator and art as the baseline. Add only a few data-driven POI room templates first. The **Basic Caves & Dungeons 32x32 Standard v1.0** pack is a candidate for cave-themed tiles if its tile size can be integrated cleanly; its included license permits commercial/non-commercial use and editing, prohibits redistribution/resale of the pack, and requests creator credit.
- **RF Catacombs v1.0** is a later decorative prop option; its included license states public-domain use, including commercial use, with credit appreciated.

Keep the other email packs reserved for later review: the PP interiors/furniture packs, Pixel 16 interiors, Small Forest Asset Pack, 2D Pixel Dungeon Asset Pack, Enemy Animations Set, DungeonTale, PixelPack Tiles and dungeon-pack-free. Their inspected attachments did not include sufficient license text to clear them for shipping. The two PNG previews are references, not source packs.

Do not combine 16px, 32px and 48px art in a single live tileset. Do not replace the current dungeon renderer just to use a new pack. First prototype with current tiles, then introduce one new pack at a time after scale, palette, licensing and Android memory checks. See `docs/design/EMAIL_ASSET_INTEGRATION_PLAN.md` for the full asset triage and implementation order.

## Implementation phases
A. Lock the canonical map style after the original starting-town map is re-uploaded or found.
B. Produce a tile/POI atlas and a static Terra geography prototype.
C. Implement seed-stable island layout and fog-of-war.
D. Implement persistent settlement plots and resource-driven unlocks.
E. Connect portal, services, NPCs, quests and dungeon returns.
F. Expand procedural dungeon POIs and boss milestones.
G. Migrate the UI screens and validate portrait Android performance.

## Acceptance tests
- Same seed regenerates identical island geography.
- Every POI is reachable or explicitly marked as locked/unreachable by design.
- Water, cliffs and paths have no impossible connections.
- Terra changes persist after leaving/re-entering and after save/load.
- Depositing resources unlocks the correct facility exactly once.
- Boss milestone floors trigger exactly one boss reward event.
- Essence decision persists and cannot be duplicated by reload.
- Mobile frame time and memory remain within agreed limits.