#!/usr/bin/env python3
"""Build private optional enemy animation strips from imported user-owned art.

Source PNGs and the matching Aseprite timeline are read from
core/src/main/assets/optional_user_assets/enemy_animations_source.
Generated PNGs and the manifest remain under optional_user_assets and are gitignored.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import struct
from pathlib import Path

from PIL import Image

SOURCE_DIR = Path("enemy_animations_source")
OUTPUT_DIR = Path("generated/enemy_animations")
FRAME_SIZE = (32, 32)
NOMINAL_FPS = 10
NAME_RE = re.compile(
    r"^enemies-(skeleton1|skeleton2|vampire)_(attack|death2?|idle|movement|movemen|take_damage)\.png$"
)
ASEPRITE_MAGIC = 0xA5E0
ASEPRITE_FRAME_MAGIC = 0xF1FA
ASEPRITE_TAGS_CHUNK = 0x2018


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def normalize_animation_name(animation: str) -> str:
    if animation == "movemen":
        return "movement"
    if animation.endswith("_movemen"):
        return animation[:-7] + "movement"
    return animation


def parse_name(filename: str) -> tuple[str, str]:
    match = NAME_RE.fullmatch(filename)
    if not match:
        raise ValueError(f"Unsupported enemy animation filename: {filename}")
    enemy, animation = match.groups()
    return enemy, normalize_animation_name(animation)


def parse_aseprite_timeline(path: Path) -> dict[str, list[int]]:
    """Return per-tag frame durations in milliseconds from an Aseprite file."""
    data = path.read_bytes()
    if len(data) < 128:
        raise ValueError(f"Aseprite file is shorter than its 128-byte header: {path}")

    declared_size, magic, frame_count = struct.unpack_from("<IHH", data, 0)
    if magic != ASEPRITE_MAGIC:
        raise ValueError(f"Invalid Aseprite file magic in {path}")
    if declared_size != len(data):
        raise ValueError(
            f"Aseprite file size mismatch in {path}: header says {declared_size}, actual {len(data)}"
        )
    if frame_count == 0:
        raise ValueError(f"Aseprite file has no frames: {path}")

    frame_durations: list[int] = []
    tags: dict[str, tuple[int, int]] | None = None
    frame_offset = 128

    for frame_index in range(frame_count):
        if frame_offset + 16 > len(data):
            raise ValueError(f"Truncated Aseprite frame header at frame {frame_index}")
        frame_size, frame_magic, old_chunks, duration_ms = struct.unpack_from(
            "<IHHH", data, frame_offset
        )
        new_chunks = struct.unpack_from("<I", data, frame_offset + 12)[0]
        if frame_magic != ASEPRITE_FRAME_MAGIC or frame_size < 16:
            raise ValueError(f"Invalid Aseprite frame header at frame {frame_index}")
        frame_end = frame_offset + frame_size
        if frame_end > len(data):
            raise ValueError(f"Aseprite frame {frame_index} extends beyond the file")
        if duration_ms <= 0:
            raise ValueError(f"Aseprite frame {frame_index} has a non-positive duration")
        frame_durations.append(duration_ms)

        chunk_count = new_chunks or old_chunks
        chunk_offset = frame_offset + 16
        for _ in range(chunk_count):
            if chunk_offset + 6 > frame_end:
                raise ValueError(f"Truncated Aseprite chunk header in frame {frame_index}")
            chunk_size, chunk_type = struct.unpack_from("<IH", data, chunk_offset)
            if chunk_size < 6 or chunk_offset + chunk_size > frame_end:
                raise ValueError(f"Invalid Aseprite chunk size in frame {frame_index}")
            if frame_index == 0 and chunk_type == ASEPRITE_TAGS_CHUNK:
                if tags is not None:
                    raise ValueError("Aseprite file contains multiple tags chunks in its first frame")
                chunk = data[chunk_offset + 6 : chunk_offset + chunk_size]
                if len(chunk) < 10:
                    raise ValueError("Aseprite tags chunk is truncated")
                tag_count = struct.unpack_from("<H", chunk, 0)[0]
                cursor = 10  # WORD count + BYTE[8] reserved
                tags = {}
                for _tag_index in range(tag_count):
                    if cursor + 19 > len(chunk):
                        raise ValueError("Aseprite tag record is truncated")
                    first_frame, last_frame = struct.unpack_from("<HH", chunk, cursor)
                    name_length = struct.unpack_from("<H", chunk, cursor + 17)[0]
                    name_start = cursor + 19
                    name_end = name_start + name_length
                    if name_end > len(chunk):
                        raise ValueError("Aseprite tag name is truncated")
                    name = chunk[name_start:name_end].decode("utf-8")
                    if first_frame > last_frame or last_frame >= frame_count:
                        raise ValueError(f"Invalid frame range for Aseprite tag {name!r}")
                    normalized = normalize_animation_name(name)
                    if normalized in tags:
                        raise ValueError(f"Duplicate Aseprite animation tag: {normalized}")
                    tags[normalized] = (first_frame, last_frame)
                    cursor = name_end
            chunk_offset += chunk_size

        if chunk_offset != frame_end:
            raise ValueError(f"Aseprite frame {frame_index} chunk sizes do not match its frame size")
        frame_offset = frame_end

    if frame_offset != len(data):
        raise ValueError("Aseprite frame sizes do not consume the complete file")
    if tags is None or not tags:
        raise ValueError("Aseprite file has no animation tags in its first frame")

    result: dict[str, list[int]] = {}
    occupied: set[int] = set()
    for name, (first_frame, last_frame) in tags.items():
        indices = range(first_frame, last_frame + 1)
        overlap = occupied.intersection(indices)
        if overlap:
            raise ValueError(f"Aseprite tags overlap at frame {min(overlap)}")
        occupied.update(indices)
        result[name] = frame_durations[first_frame : last_frame + 1]
    return result


def build_enemy_animations(project_root: Path) -> Path:
    asset_root = project_root / "core/src/main/assets/optional_user_assets"
    source_root = asset_root / SOURCE_DIR
    output_root = asset_root / OUTPUT_DIR
    if not source_root.is_dir():
        raise FileNotFoundError(f"Missing imported enemy animation directory: {source_root}")

    inputs = sorted(source_root.glob("*.png"))
    if not inputs:
        raise FileNotFoundError(f"No enemy animation PNGs found in: {source_root}")

    timeline_path = source_root / "enemies.aseprite"
    timelines = parse_aseprite_timeline(timeline_path) if timeline_path.is_file() else None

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
                raise ValueError(
                    f"Width must be a positive multiple of {FRAME_SIZE[0]} at {source}, found {image.width}"
                )
            strip = image.convert("RGBA").copy()

        frame_count = strip.width // FRAME_SIZE[0]
        if timelines is not None:
            tag_name = f"{enemy}_{animation}"
            durations = timelines.get(tag_name)
            if durations is None:
                raise ValueError(f"Missing Aseprite timeline tag for {source.name}: {tag_name}")
            if len(durations) != frame_count:
                raise ValueError(
                    f"Frame-count mismatch for {source.name}: PNG has {frame_count}, "
                    f"Aseprite tag has {len(durations)}"
                )
            timing_source = "enemies.aseprite tag"
        else:
            durations = [100] * frame_count
            timing_source = "fallback 10 FPS; Aseprite timeline not imported"

        relative = Path(enemy) / f"{animation}.png"
        staged.append((relative, strip))
        entries.append({
            "enemy": enemy,
            "animation": animation,
            "source_filename": source.name,
            "output": (OUTPUT_DIR / relative).as_posix(),
            "frame_width": FRAME_SIZE[0],
            "frame_height": FRAME_SIZE[1],
            "frame_count": frame_count,
            "fps": NOMINAL_FPS,
            "frame_durations_ms": durations,
            "duration_ms_total": sum(durations),
            "timing_source": timing_source,
            "loop": animation in ("idle", "movement"),
            "source_sha256": sha256(source),
        })

    if timelines is not None:
        expected = {f"{enemy}_{animation}" for enemy, animation in seen}
        missing_pngs = set(timelines) - expected
        if missing_pngs:
            raise ValueError(f"Aseprite tags have no matching PNG strips: {sorted(missing_pngs)}")

    temporary_root = output_root.with_name(output_root.name + ".tmp")
    if temporary_root.exists():
        shutil.rmtree(temporary_root)
    temporary_root.mkdir(parents=True)
    try:
        for relative, strip in staged:
            target = temporary_root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            strip.save(target, format="PNG", optimize=False)
        manifest = {
            "schema": "optional-enemy-animations/2",
            "frame_size": list(FRAME_SIZE),
            "nominal_fps": NOMINAL_FPS,
            "timing_source": (
                "enemies.aseprite frame durations and animation tags"
                if timelines is not None
                else "fallback 10 FPS; import enemies.aseprite to preserve variable holds"
            ),
            "animations": entries,
        }
        (temporary_root / "manifest.json").write_text(
            json.dumps(manifest, indent=2) + "\n", encoding="utf-8"
        )
        if output_root.exists():
            shutil.rmtree(output_root)
        os.replace(temporary_root, output_root)
    finally:
        if temporary_root.exists():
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
