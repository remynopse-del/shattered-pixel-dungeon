#!/usr/bin/env python3
"""Import locally-owned/licensed Shattered System Dungeon art packs.

The source ZIPs and extracted PNGs stay on the developer's machine. The
repository tracks this importer and its generated provenance manifest only.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import shutil
import zipfile
from pathlib import Path, PurePosixPath

PACKS = {
    "dungeon": {
        "folder": "pixel_poem_dungeon",
        "prefix": "2D Pixel Dungeon Asset Pack/",
        "source": "Pixel_Poem — https://pixel-poem.itch.io/dungeon-assetpuck",
        "archive": "2D Pixel Dungeon Asset Pack v2.0.zip",
        "credit": "Credit appreciated; do not redistribute source assets separately.",
    },
    "forest": {
        "folder": "rowdy41_small_forest",
        "prefix": "Small Forest Asset Pack/",
        "source": "rowdy41 — https://rowdy41.itch.io/small-forest",
        "archive": "Small Forest Asset Pack.zip",
        "credit": "Credit preferred; do not resell or redistribute source assets separately.",
    },
}


def safe_member(name: str) -> PurePosixPath | None:
    path = PurePosixPath(name)
    if path.is_absolute() or any(part in ("", ".", "..") for part in path.parts):
        return None
    if not path.parts or not path.parts[-1].lower().endswith(".png"):
        return None
    return path


def import_pack(zip_path: Path, key: str, output_root: Path) -> list[dict]:
    spec = PACKS[key]
    if not zip_path.is_file():
        raise FileNotFoundError(f"Asset archive not found: {zip_path}")
    imported = []
    destination = output_root / spec["folder"]
    # Re-imports replace only this generated pack folder, preventing stale files.
    if destination.exists():
        shutil.rmtree(destination)
    with zipfile.ZipFile(zip_path) as archive:
        for info in archive.infolist():
            if info.is_dir() or not info.filename.startswith(spec["prefix"]):
                continue
            member = safe_member(info.filename)
            if member is None:
                continue
            relative = PurePosixPath(*member.parts[1:])
            target = destination.joinpath(*relative.parts)
            target.parent.mkdir(parents=True, exist_ok=True)
            data = archive.read(info)
            if not data.startswith(b"\x89PNG\r\n\x1a\n"):
                continue
            target.write_bytes(data)
            imported.append({
                "pack": key,
                "source_archive": zip_path.name,
                "source_member": info.filename,
                "installed_path": (Path("core/src/main/assets/optional_user_assets") / spec["folder"] / relative).as_posix(),
                "size_bytes": len(data),
                "sha256": hashlib.sha256(data).hexdigest(),
                "creator_source": spec["source"],
                "credit_note": spec["credit"],
            })
    return imported


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dungeon-zip", type=Path, help="Pixel_Poem dungeon pack ZIP")
    parser.add_argument("--forest-zip", type=Path, help="rowdy41 forest pack ZIP")
    parser.add_argument("--project-root", type=Path, default=Path(__file__).resolve().parents[1])
    args = parser.parse_args()

    if not args.dungeon_zip and not args.forest_zip:
        parser.error("provide at least one of --dungeon-zip or --forest-zip")

    root = args.project_root.resolve()
    output_root = root / "core/src/main/assets/optional_user_assets"
    manifest = []
    if args.dungeon_zip:
        manifest.extend(import_pack(args.dungeon_zip.resolve(), "dungeon", output_root))
    if args.forest_zip:
        manifest.extend(import_pack(args.forest_zip.resolve(), "forest", output_root))

    manifest_path = root / "docs/assets/LOCAL_ASSET_IMPORT_MANIFEST.json"
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(json.dumps({
        "format_version": 1,
        "note": "Local-only import record. PNG files are intentionally gitignored; retain source ZIPs privately.",
        "assets": sorted(manifest, key=lambda item: item["installed_path"]),
    }, indent=2) + "\n", encoding="utf-8")
    print(f"Imported {len(manifest)} PNG files into {output_root}")
    print(f"Provenance manifest: {manifest_path}")
    print("The optional_user_assets directory is gitignored and will not be committed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
