import json
import struct
import tempfile
import unittest
from pathlib import Path

from PIL import Image

from tools.build_optional_enemy_animations import (
    build_enemy_animations,
    parse_aseprite_timeline,
)


def write_aseprite(path: Path, tags, durations):
    tag_data = bytearray(struct.pack("<H", len(tags)) + b"\x00" * 8)
    for name, first_frame, last_frame in tags:
        encoded = name.encode("utf-8")
        tag_data.extend(struct.pack("<HHBH", first_frame, last_frame, 0, 0))
        tag_data.extend(b"\x00" * 6)  # reserved
        tag_data.extend(b"\x00" * 3)  # legacy tag color
        tag_data.extend(b"\x00")  # extra
        tag_data.extend(struct.pack("<H", len(encoded)))
        tag_data.extend(encoded)

    tags_chunk = struct.pack("<IH", len(tag_data) + 6, 0x2018) + tag_data
    frames = []
    for index, duration in enumerate(durations):
        chunks = tags_chunk if index == 0 else b""
        old_chunk_count = 1 if index == 0 else 0
        frame_size = 16 + len(chunks)
        frame_header = (
            struct.pack("<IHHH", frame_size, 0xF1FA, old_chunk_count, duration)
            + b"\x00" * 2
            + struct.pack("<I", 0)
        )
        frames.append(frame_header + chunks)

    file_bytes = bytearray(128)
    file_bytes.extend(b"".join(frames))
    struct.pack_into("<IHHHHH", file_bytes, 0, len(file_bytes), 0xA5E0, len(durations), 32, 32, 32)
    path.write_bytes(file_bytes)


class BuildOptionalEnemyAnimationsTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.source = self.root / "core/src/main/assets/optional_user_assets/enemy_animations_source"
        self.source.mkdir(parents=True)

    def tearDown(self):
        self.temp.cleanup()

    def write(self, name, size=(96, 32)):
        Image.new("RGBA", size, (20, 30, 40, 0)).save(self.source / name)

    def test_builds_strips_and_fallback_manifest(self):
        self.write("enemies-skeleton1_idle.png", (192, 32))
        self.write("enemies-skeleton2_movemen.png", (320, 32))
        manifest_path = build_enemy_animations(self.root)
        manifest = json.loads(manifest_path.read_text())
        self.assertEqual(manifest["schema"], "optional-enemy-animations/2")
        self.assertEqual(manifest["nominal_fps"], 10)
        self.assertIn("fallback", manifest["timing_source"])
        self.assertEqual(len(manifest["animations"]), 2)
        by_enemy = {(a["enemy"], a["animation"]): a for a in manifest["animations"]}
        self.assertEqual(by_enemy[("skeleton1", "idle")]["frame_count"], 6)
        self.assertEqual(by_enemy[("skeleton2", "movement")]["frame_count"], 10)
        self.assertEqual(by_enemy[("skeleton1", "idle")]["frame_durations_ms"], [100] * 6)
        self.assertTrue(by_enemy[("skeleton1", "idle")]["loop"])
        self.assertTrue((manifest_path.parent / "skeleton2/movement.png").is_file())

    def test_parses_variable_aseprite_frame_durations(self):
        path = self.source / "enemies.aseprite"
        write_aseprite(
            path,
            [("skeleton1_idle", 0, 1), ("skeleton1_attack", 2, 3)],
            [100, 300, 100, 100],
        )
        timeline = parse_aseprite_timeline(path)
        self.assertEqual(timeline["skeleton1_idle"], [100, 300])
        self.assertEqual(timeline["skeleton1_attack"], [100, 100])

    def test_builder_preserves_tag_durations_and_normalizes_tag_names(self):
        self.write("enemies-skeleton1_idle.png", (192, 32))
        self.write("enemies-skeleton2_movemen.png", (320, 32))
        tags = [
            ("skeleton1_idle", 0, 5),
            ("skeleton2_movemen", 6, 15),
        ]
        # A compact timeline fixture with the two tagged animations used here.
        durations = [100] * 16
        durations[15] = 300
        write_aseprite(self.source / "enemies.aseprite", tags, durations)
        manifest = json.loads(build_enemy_animations(self.root).read_text())
        by_key = {(a["enemy"], a["animation"]): a for a in manifest["animations"]}
        self.assertEqual(by_key[("skeleton1", "idle")]["frame_durations_ms"], [100] * 6)
        self.assertEqual(by_key[("skeleton2", "movement")]["frame_durations_ms"], [100] * 9 + [300])
        self.assertEqual(by_key[("skeleton2", "movement")]["duration_ms_total"], 1200)

    def test_rejects_invalid_aseprite_magic(self):
        path = self.source / "enemies.aseprite"
        header = bytearray(128)
        struct.pack_into("<IHH", header, 0, 128, 0x0000, 1)
        path.write_bytes(header)
        with self.assertRaisesRegex(ValueError, "Invalid Aseprite file magic"):
            parse_aseprite_timeline(path)

    def test_rejects_timeline_frame_count_mismatch(self):
        self.write("enemies-skeleton1_idle.png", (96, 32))
        write_aseprite(
            self.source / "enemies.aseprite",
            [("skeleton1_idle", 0, 1)],
            [100, 100],
        )
        with self.assertRaisesRegex(ValueError, "Frame-count mismatch"):
            build_enemy_animations(self.root)

    def test_rejects_wrong_height(self):
        self.write("enemies-skeleton1_idle.png", (96, 31))
        with self.assertRaises(ValueError):
            build_enemy_animations(self.root)

    def test_rejects_non_multiple_width(self):
        self.write("enemies-skeleton1_idle.png", (97, 32))
        with self.assertRaises(ValueError):
            build_enemy_animations(self.root)

    def test_missing_source_fails(self):
        with self.assertRaises(FileNotFoundError):
            build_enemy_animations(self.root)

    def test_duplicate_normalized_name_fails(self):
        self.write("enemies-skeleton2_movemen.png")
        self.write("enemies-skeleton2_movement.png")
        with self.assertRaises(ValueError):
            build_enemy_animations(self.root)


if __name__ == "__main__":
    unittest.main()
