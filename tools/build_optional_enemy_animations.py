#!/usr/bin/env python3
"""Build private optional enemy animation strips from imported user-owned art.

Source PNGs are read from core/src/main/assets/optional_user_assets/enemy_animations_source.
Generated PNGs and the manifest remain under optional_user_assets and are gitignored.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
from pathlib import Path

from PIL import Image

SOURCE_DIR = Path("enemy_animations_source")
OUTPUT_DIR = Path("generated/enemy_animations")
FRAME_SIZE = (32, 32)
NAME_RE = re.compile(r"^enemies-(skeleton1|skeleton2|vampire)_(attack|death2?|idle|movement|movemen|take_damage)\\.png$")


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def parse_name(filename: str) -> tuple[str, str]:
    match = NAME_RE.fullmatch(filename)
    if not match:
        raise ValueError(f"Unsupported enemy animation filename: {filename}")
    enemy, animation = match.groups()
    if animation == "movemen":
        animation = "movement"
    return enemy, animation


def build_enemy_animations(project_root: Path) -> Path:
    asset_root = project_root / "core/src/main/assets/optional_user_assets"
    source_root = asset_root / SOURCE_DIR
    output_root = asset_root / OUTPUT_DIR
    if not source_root.is_dir():
        raise FileNotFoundError(f"Missing imported enemy animation directory: {source_root}")

    inputs = sorted(source_root.glob("*.png"))
    if not inputs:
        raise FileNotFoundError(f"No enemy animation PNGs found in: {source_root}")

    entries = []
    seen = set()
    staged = []
    for source in inputs:
        enemy, animation = parse_name(source.name)
        key = (enemy, animation)
        if key in seen:
            raise ValueError(f"Duplicate animation after filename normalization: {key}")
        seen.add(key)
        with Image.open(source) as image:
            image.load()
            if image.height != FRAME_SIZE[1]:
                raise ValueError(f"Expected height {FRAME_SIZE[1]} at {source}, found {image.height}")
            if image.width == 0 or image.width % FRAME_SIZE[0] != 0:
                raise ValueError(f"Width must be a positive multiple of {FRAME_SIZE[0]} at {source}, found {image.width}")
            strip = image.convert("RGBA").copy()

        relative = Path(enemy) / f"{animation}.png"
        staged.append((relative, strip))
        entries.append({
            "enemy": enemy,
            "animation": animation,
            "source_filename": source.name,
            "output": (OUTPUT_DIR / relative).as_posix(),
            "frame_width": FRAME_SIZE[0],
            "frame_height": FRAME_SIZE[1],
            "frame_count": strip.width // FRAME_SIZE[0],
            "fps": None,
            "loop": animation in ("idle", "movement"),
            "source_sha256": sha256(source),
        })

    # Validate every input before replacing prior generated output.
    temporary_root = output_root.with_name(output_root.name + ".tmp")
    if temporary_root.exists():
        import shutil
        shutil.rmtree(temporary_root)
    temporary_root.mkdir(parents=True)
    try:
        for relative, strip in staged:
            target = temporary_root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            strip.save(target, format="PNG", optimize=False)
        manifest = {
            "schema": "optional-enemy-animations/1",
            "frame_size": list(FRAME_SIZE),
            "timing_policy": "fps intentionally unspecified pending source timeline review and in-game scale validation",
            "animations": entries,
        }
        (temporary_root / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\\n", encoding="utf-8")
        if output_root.exists():
            import shutil
            shutil.rmtree(output_root)
        os.replace(temporary_root, output_root)
    finally:
        if temporary_root.exists():
            import shutil
            shutil.rmtree(temporary_root)
    return output_root / "manifest.json"


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project-root", type=Path, default=Path(__file__).resolve().parents[1])
    args = parser.parse_args()
    result = build_enemy_animations(args.project_root.resolve())
    print(f"Built private optional enemy animations: {result}")
    print("Generated art remains in the gitignored optional_user_assets directory.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
