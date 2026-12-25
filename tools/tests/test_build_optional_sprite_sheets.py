import importlib.util
import tempfile
import unittest
from pathlib import Path

from PIL import Image

MODULE_PATH = Path(__file__).resolve().parents[1] / "build_optional_sprite_sheets.py"
SPEC = importlib.util.spec_from_file_location("build_optional_sprite_sheets", MODULE_PATH)
MODULE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(MODULE)


class OptionalSpriteSheetTests(unittest.TestCase):
    def test_builds_four_ordered_frames_into_one_atlas(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            asset_root = root / "core/src/main/assets/optional_user_assets"
            for index, relative in enumerate(MODULE.SKELETON_FRAMES):
                path = asset_root / relative
                path.parent.mkdir(parents=True, exist_ok=True)
                Image.new("RGBA", (16, 16), (index + 1, 0, 0, 255)).save(path)

            output = MODULE.build_skeleton_idle(root)
            self.assertEqual(
                output.relative_to(root).as_posix(),
                "core/src/main/assets/optional_user_assets/generated/skeleton_idle.png",
            )
            with Image.open(output) as atlas:
                self.assertEqual(atlas.size, (64, 16))
                self.assertEqual(atlas.getpixel((0, 0)), (1, 0, 0, 255))
                self.assertEqual(atlas.getpixel((16, 0)), (2, 0, 0, 255))
                self.assertEqual(atlas.getpixel((32, 0)), (3, 0, 0, 255))
                self.assertEqual(atlas.getpixel((48, 0)), (4, 0, 0, 255))

    def test_rejects_wrong_frame_dimensions(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            asset_root = root / "core/src/main/assets/optional_user_assets"
            for relative in MODULE.SKELETON_FRAMES:
                path = asset_root / relative
                path.parent.mkdir(parents=True, exist_ok=True)
                Image.new("RGBA", (16, 16)).save(path)
            Image.new("RGBA", (15, 16)).save(asset_root / MODULE.SKELETON_FRAMES[2])
            with self.assertRaises(ValueError):
                MODULE.build_skeleton_idle(root)

    def test_missing_frame_fails_without_creating_atlas(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            with self.assertRaises(FileNotFoundError):
                MODULE.build_skeleton_idle(root)
            self.assertFalse(
                (root / "core/src/main/assets/optional_user_assets/generated/skeleton_idle.png").exists()
            )


if __name__ == "__main__":
    unittest.main()
