"""Resource-scale and geometry contracts of the art branch."""
from pathlib import Path
import json
import math
import sys
import unittest
from itertools import combinations

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from generate_enhancement_art import B, generate, models
from generate_inventory_art import FAMILIES, T, core_icon


class ArtDirection(unittest.TestCase):
    def test_astra_emblems_have_equal_pixel_aspect_and_unbroken_borders(self):
        from generate_astra_core import A, NAME, REFERENCE, square_emblems
        mesh = json.loads(REFERENCE.read_text('utf8'))['mesh']
        square_emblems(mesh)
        self.assertEqual(mesh, json.loads((A / f'core_meshes/{NAME}.json').read_text('utf8')))
        normals = set()
        trims = 0
        for face in mesh['quads']:
            if face['t'] != 'selected_body':
                continue
            vs, uv = face['v'], face['uv']
            if abs(uv[0][1] - uv[1][1]) < 1:
                self.assertTrue(max(p[1] for p in uv) <= 1/16 or min(p[1] for p in uv) >= 15/16)
                trims += 1
            else:
                self.assertAlmostEqual(math.dist(vs[0],vs[1]), math.dist(vs[1],vs[2]))
                normals.add(tuple(face['n'][0]))
        self.assertEqual(len(normals), 6)
        self.assertEqual(trims, 8)

    def test_block_scale_and_mip_safety(self):
        for path in B.glob("*.png"):
            with self.subTest(path=path.name), Image.open(path) as sprite:
                if path.stem == "core_lod_tints":
                    self.assertEqual(sprite.width, sprite.height)
                    self.assertEqual(sprite.width % 16, 0)
                elif path.with_suffix(".png.mcmeta").exists():
                    self.assertEqual(sprite.width, 32)
                    self.assertEqual(sprite.height % 32, 0)
                else:
                    self.assertEqual(sprite.size, (32, 32))

    def test_small_items_and_lamp_faces(self):
        from equipment_icons import gear_icons, METALS
        from generate_core_item_views import core_names
        from item_icons import door_icon, mineral_icon
        from lantern_art import lantern_textures
        expected = dict(gear_icons())
        expected.update({name + "_material": mineral_icon(k) for k, name in enumerate(METALS)})
        expected.update({wood + "_door": door_icon(wood == "dread") for wood in ("laver", "dread")})
        special = {name: 64 for name in core_names()}
        special.update(brand_emblem=128, guide_emblem=64, lho_guide_l=32, lho_guide_h=32, lho_guide_o=32)
        for path in T.rglob("*.png"):
            size = special.get(path.stem, 16)
            with self.subTest(item=path.name), Image.open(path) as image:
                self.assertEqual(image.size, (size, size))
                if path.stem in expected:
                    self.assertEqual(image.convert("RGBA").tobytes(), expected[path.stem].tobytes())
        for name, expected_art in lantern_textures():
            with self.subTest(lantern=name), Image.open(B / (name + ".png")) as image:
                self.assertEqual(image.size, (32, 32))
                self.assertEqual(image.convert("RGBA").tobytes(), expected_art.tobytes())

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

    def test_native_visible_extents(self):
        from material_icons import MATERIALS, material_icon, wood_icons
        sources = {name:material_icon(name) for name in MATERIALS}
        sources.update(wood_icons())
        for path in sorted(T.glob("*.png")):
            with self.subTest(name=path.name), Image.open(path) as im:
                if path.stem in sources:
                    self.assertEqual(im.convert("RGBA"), sources[path.stem])
                if im.size != (16, 16):
                    continue
                left, top, right, bottom = im.convert("RGBA").getchannel("A").getbbox()
                self.assertEqual(((right-left)%2, (bottom-top)%2), (0, 0))
                if "_bow_pulling_" not in path.stem:
                    self.assertEqual((left+right, top+bottom), (16, 16))
                if path.stem == "return_token":
                    self.assertEqual((left, top, right, bottom), (0, 0, 16, 16))

    def test_wearable_openings_and_separate_boot_uv(self):
        from equipment_icons import METALS, armor_sheet
        for tier, metal in enumerate(METALS):
            for index, part in enumerate(("humanoid","humanoid_leggings"),1):
                with Image.open(T.parent / "entity" / "equipment" / part / (metal+".png")) as img:
                    self.assertEqual(img.convert("RGBA"),armor_sheet(tier,index))
                    mask=img.getchannel("A")
                    if index==1:
                        self.assertIsNone(mask.crop((16,0,24,8)).getbbox(), metal)
                        self.assertEqual(mask.crop((44,16,48,20)).getextrema(), (255,255), metal)
                        self.assertIsNone(mask.crop((48,16,52,20)).getbbox(), metal)
                        self.assertIsNone(mask.crop((40,26,56,32)).getbbox(), metal)
                        self.assertEqual(mask.crop((8,16,12,20)).getextrema(),(255,255),metal)
                        self.assertEqual(mask.crop((0,8,8,16)),mask.crop((16,8,24,16)).transpose(Image.Transpose.FLIP_LEFT_RIGHT))
                    else:
                        self.assertIsNone(mask.crop((0,29,16,32)).getbbox(),metal)
                        self.assertIsNone(mask.crop((8,16,12,20)).getbbox(),metal)
                        self.assertEqual(mask.crop((0,20,16,29)).getextrema(),(255,255),metal)

    def test_hanging_sign_wood_is_opaque_on_both_atlases(self):
        from generate_wood_completion import hanging_atlas
        from prepare_sign_resources import legacy_hanging_texture
        for wood in ("laver","dread"):
            atlas, front=hanging_atlas(wood)
            with Image.open(B / (wood+"_hanging_sign.png")) as current:
                self.assertEqual(current.convert("RGBA"),atlas)
            for rect in ((0,0,16,6),(0,7,20,9),(0,9,16,13),(2,14,16,28),(0,16,32,26)):
                self.assertEqual(atlas.crop(rect).getchannel("A").getextrema(),(255,255))
            legacy=legacy_hanging_texture(atlas)
            self.assertEqual(legacy.crop((20,0,36,4)).getchannel("A").getextrema(),(255,255))
            with Image.open(T.parent/"gui"/"hanging_signs"/(wood+".png")) as gui:
                self.assertEqual(gui.crop((1,3,15,13)).convert("RGBA"),front)

    def test_centered_inventory_silhouettes(self):
        from equipment_icons import gear_icons, METALS
        from gem_icons import core_base
        for name, image in gear_icons():
            if name.endswith(("_sword", "_pickaxe")):
                mask = image.getchannel("A")
                self.assertEqual(mask, mask.transpose(Image.Transpose.TRANSVERSE), name)
        for name in METALS:
            for index, layer in enumerate(("humanoid", "humanoid_leggings"), 1):
                with Image.open(T.parent / "entity" / "equipment" / layer / f"{name}.png") as current:
                    with Image.open(T.parent / "models" / "armor" / f"{name}_layer_{index}.png") as old:
                        self.assertEqual(old, current)
                    if index == 1:
                        for rect in ((8, 8, 16, 16), (20, 20, 28, 32)):
                            front = current.crop(rect)
                            self.assertEqual(front, front.transpose(Image.Transpose.FLIP_LEFT_RIGHT), name)
        # Measure the cube before the deliberately asymmetric level badge.
        for family in range(len(FAMILIES)):
            mask = core_base(family).getchannel("A")
            self.assertEqual(mask.getbbox(), (5, 1, 59, 63))
            self.assertEqual(mask, mask.transpose(Image.Transpose.FLIP_LEFT_RIGHT))
            self.assertEqual(mask, mask.transpose(Image.Transpose.FLIP_TOP_BOTTOM))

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
