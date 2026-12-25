import json
import tempfile
import unittest
from pathlib import Path

from PIL import Image

from tools.build_optional_enemy_animations import build_enemy_animations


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

    def test_builds_strips_and_manifest(self):
        self.write("enemies-skeleton1_idle.png", (192, 32))
        self.write("enemies-skeleton2_movemen.png", (320, 32))
        manifest_path = build_enemy_animations(self.root)
        manifest = json.loads(manifest_path.read_text())
        self.assertEqual(manifest["schema"], "optional-enemy-animations/1")
        self.assertEqual(manifest["fps"], 10)
        self.assertIn("100 ms", manifest["timing_source"])
        self.assertEqual(len(manifest["animations"]), 2)
        by_enemy = {(a["enemy"], a["animation"]): a for a in manifest["animations"]}
        self.assertEqual(by_enemy[("skeleton1", "idle")]["frame_count"], 6)
        self.assertEqual(by_enemy[("skeleton2", "movement")]["frame_count"], 10)
        self.assertTrue(by_enemy[("skeleton1", "idle")]["loop"])
        self.assertEqual(by_enemy[("skeleton1", "idle")]["fps"], 10)
        self.assertTrue((manifest_path.parent / "skeleton2/movement.png").is_file())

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
