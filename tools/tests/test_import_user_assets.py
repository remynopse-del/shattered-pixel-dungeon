import importlib.util
import tempfile
import unittest
import zipfile
from pathlib import Path

MODULE_PATH = Path(__file__).resolve().parents[1] / "import_user_assets.py"
SPEC = importlib.util.spec_from_file_location("import_user_assets", MODULE_PATH)
MODULE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(MODULE)


class AssetImportTests(unittest.TestCase):
    def test_rejects_parent_traversal(self):
        self.assertIsNone(MODULE.safe_member("pack/../../outside.png"))

    def test_rejects_non_png_and_unexpected_root(self):
        self.assertIsNone(MODULE.safe_member("pack/readme.txt"))
        self.assertIsNone(MODULE.safe_member("other/image.png"))

    def test_imports_only_png_under_expected_pack_root(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            archive_path = root / "pack.zip"
            with zipfile.ZipFile(archive_path, "w") as archive:
                archive.writestr(
                    "2D Pixel Dungeon Asset Pack/character and tileset/test.png",
                    b"\x89PNG\r\n\x1a\nasset-test",
                )
                archive.writestr(
                    "2D Pixel Dungeon Asset Pack/readme.txt", "not an image"
                )
                archive.writestr("unrelated/ignored.png", b"ignored")
            records = MODULE.import_pack(
                archive_path, "dungeon", root / "assets"
            )
            self.assertEqual(len(records), 1)
            imported = root / "assets/pixel_poem_dungeon/character and tileset/test.png"
            self.assertTrue(imported.is_file())
            self.assertEqual(records[0]["size_bytes"], len(b"\x89PNG\r\n\x1a\nasset-test"))
            self.assertEqual(len(records[0]["sha256"]), 64)


if __name__ == "__main__":
    unittest.main()
