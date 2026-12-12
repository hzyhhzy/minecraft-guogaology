"""Resource-scale and geometry contracts of the art branch."""
from pathlib import Path
import sys
import unittest
from itertools import combinations

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from generate_enhancement_art import B, generate, models
from generate_inventory_art import FAMILIES, T, core_icon


class ArtDirection(unittest.TestCase):
    def test_block_scale_and_mip_safety(self):
        for path in B.glob("*.png"):
            with self.subTest(path=path.name), Image.open(path) as sprite:
                if path.stem == "core_lod_tints":
                    self.assertEqual(sprite.width, sprite.height)
                    self.assertEqual(sprite.width % 16, 0)
                elif "guogao_lantern" in path.stem:
                    self.assertEqual(sprite.size, (128, 128))
                elif path.with_suffix(".png.mcmeta").exists():
                    self.assertEqual(sprite.width, 32)
                    self.assertEqual(sprite.height % 32, 0)
                else:
                    self.assertEqual(sprite.size, (32, 32))

    def test_models_fit_single_block_without_intersecting_solids(self):
        generate(check=True)
        for block in models():
            for low, high, _, _ in block.parts:
                self.assertGreaterEqual(min(low), 0, block.name)
                self.assertLessEqual(max(high), 16, block.name)
            for first, second in combinations(block.parts, 2):
                # The open-sided glass envelope is deliberately full of candy.
                if block.name == "gummy_jar" and "glass" in (first[2], second[2]):
                    continue
                self.assertTrue(
                    any(max(a, b) >= min(c, d) for a, b, c, d in
                        zip(first[0], second[0], first[1], second[1])),
                    (block.name, first, second),
                )

    def test_core_badges_and_source_art(self):
        for family in FAMILIES:
            bodies, badges = set(), set()
            for grade in range(1, 4):
                level = grade + (family == "ordinal_crystal")
                name = family + (f"_lv{level}" if level > 1 else "")
                with Image.open(T / (name + ".png")) as asset:
                    sprite = asset.convert("RGBA")
                self.assertEqual(sprite.tobytes(), core_icon(family, level).tobytes(), name)
                badges.add(sprite.crop((44, 0, 64, 28)).tobytes())
                sprite.paste((0, 0, 0, 0), (44, 0, 64, 28))
                bodies.add(sprite.tobytes())
            self.assertEqual(len(badges), 3)
            self.assertEqual(len(bodies), 1)
