# Local asset import pipeline

This repository now includes a reproducible local importer for the user-supplied
Pixel_Poem dungeon pack and rowdy41 Small Forest pack.

## Why the source art is local-only

The packs may be used as game content, but their creator terms prohibit
redistributing or reselling the source asset files separately. The public
repository therefore contains the importer, not the ZIPs or extracted PNGs.
The generated asset directory is gitignored. The built game may package the
assets as game content in accordance with the applicable creator terms.

## Import

From the repository root:

```bash
python3 tools/import_user_assets.py \
  --dungeon-zip "/path/to/2D Pixel Dungeon Asset Pack v2.0.zip" \
  --forest-zip "/path/to/Small Forest Asset Pack.zip"
```

Either ZIP may be supplied independently. The importer:
- extracts only PNG files from the expected pack root;
- rejects unsafe archive paths and non-PNG payloads;
- preserves the pack's internal directory structure;
- writes assets under `core/src/main/assets/optional_user_assets/`;
- creates `docs/assets/LOCAL_ASSET_IMPORT_MANIFEST.json` with source member,
  installed path, byte size, SHA-256, creator/source and credit note.

The optional asset directory is intentionally excluded from Git. Keep the
original ZIPs in private storage. Do not upload extracted files or repackaged
atlases to the public repository.

## Current integration boundary

This is an intake/import step, not a gameplay art replacement. Existing
Shattered Pixel Dungeon atlases, terrain, map layouts, sprite pivots and
animation timings remain unchanged. The imported assets are staged for a
separate controlled visual/runtime integration after matching dimensions,
transparency, frame ordering, collision footprint and draw layering.

The canonical starting-town map remains the visual/layout reference.
The 32×32 Cainos and schwarnhild packs are not included in this importer:
they remain secondary references until a controlled scale test is approved.

## Creator sources

- Pixel_Poem: https://pixel-poem.itch.io/dungeon-assetpuck
- rowdy41: https://rowdy41.itch.io/small-forest
