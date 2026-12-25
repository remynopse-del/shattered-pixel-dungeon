#!/usr/bin/env python3
"""Build private optional sprite atlases from the locally imported asset packs.

Generated PNGs stay under core/src/main/assets/optional_user_assets and are
ignored by Git. The source packs are never copied into the public repository.
"""
from __future__ import annotations

import argparse
import os
from pathlib import Path

from PIL import Image

SKELETON_FRAMES = (
    "pixel_poem_dungeon/Character_animation/monsters_idle/skeleton1/v1/skeleton_v1_1.png",
    "pixel_poem_dungeon/Character_animation/monsters_idle/skeleton1/v1/skeleton_v1_2.png",
    "pixel_poem_dungeon/Character_animation/monsters_idle/skeleton1/v1/skeleton_v1_3.png",
    "pixel_poem_dungeon/Character_animation/monsters_idle/skeleton1/v1/skeleton_v1_4.png",
)
FRAME_SIZE = (16, 16)


def build_skeleton_idle(project_root: Path) -> Path:
    asset_root = project_root / "core/src/main/assets/optional_user_assets"
    output = asset_root / "generated/skeleton_idle.png"
    frames = []
    for relative in SKELETON_FRAMES:
        source = asset_root / relative
        if not source.is_file():
            raise FileNotFoundError(f"Missing imported skeleton frame: {source}")
        with Image.open(source) as image:
            image.load()
            if image.size != FRAME_SIZE:
                raise ValueError(
                    f"Expected {FRAME_SIZE[0]}x{FRAME_SIZE[1]} frame at {source}, "
                    f"found {image.width}x{image.height}"
                )
            frames.append(image.convert("RGBA").copy())

    atlas = Image.new("RGBA", (FRAME_SIZE[0] * len(frames), FRAME_SIZE[1]), (0, 0, 0, 0))
    for index, frame in enumerate(frames):
        atlas.alpha_composite(frame, (index * FRAME_SIZE[0], 0))

    output.parent.mkdir(parents=True, exist_ok=True)
    temporary = output.with_suffix(".png.tmp")
    try:
        atlas.save(temporary, format="PNG", optimize=False)
        os.replace(temporary, output)
    finally:
        if temporary.exists():
            temporary.unlink()
    return output


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--project-root",
        type=Path,
        default=Path(__file__).resolve().parents[1],
    )
    args = parser.parse_args()
    output = build_skeleton_idle(args.project_root.resolve())
    print(f"Built optional skeleton idle atlas: {output}")
    print("The atlas is private/local-only and is excluded from Git.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
