"""Bake the workstations, furnishings and specimen models using authored block textures.

Coordinates are in sixteenths of a block. A named override paints a full
sprite on the face. Rails and structural parts use block-space UV instead.
"""

import argparse
import json
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/guogaology"
B = ASSETS / "textures/block"
M = ASSETS / "models/block"
SIDES = ("west", "east", "down", "up", "north", "south")


class Block:
    def __init__(self, name, particle, **textures):
        self.name = name
        self.textures = dict(particle=particle, **textures)
        self.parts = []

    def box(self, x, y, z, X, Y, Z, key, **special):
        assert x < X and y < Y and z < Z
        self.parts.append(((x, y, z), (X, Y, Z), key, special))

    def covered(self, low, high, k):
        # Elide a hidden face only if another cuboid covers the whole rectangle.
        axis = k // 2
        others = [i for i in range(3) if i != axis]
        return any(
            (lo if k % 2 else hi)[axis] == (high if k % 2 else low)[axis]
            and all(lo[j] <= low[j] and hi[j] >= high[j] for j in others)
            for lo, hi, _, _ in self.parts
        )

    def model(self):
        obj = {"parent": "minecraft:block/block", "textures": {}, "elements": []}
        materials = {"particle"}
        for low, high, key, sp in self.parts:
            faces = {}
            for k, side in enumerate(SIDES):
                mat = sp.get(side, key)
                if mat is None or self.covered(low, high, k):
                    continue
                face = {"texture": "#" + mat}
                if side in sp or mat in (
                    "display",
                    "bay",
                    "sigil",
                    "pad",
                    "foil",
                    "glass",
                    "panel",
                ):
                    face["uv"] = [0, 0, 16, 16]
                faces[side] = face
                materials.add(mat)
            if faces:
                obj["elements"].append({"from": list(low), "to": list(high), "faces": faces})
        for k in sorted(materials):
            v = self.textures.get(k, k)
            if not (B / (v + ".png")).is_file():
                raise FileNotFoundError(v)
            obj["textures"][k] = "guogaology:block/" + v
        return obj


def stations():
    for i in [1, 2, 3]:
        stem = f"enhancement_{i}_"
        block = Block(
            "enhancement_table" + ("" if i == 1 else "_" + str(i)),
            stem + "body",
            trim=stem + "trim",
            body=stem + "body",
            sigil=stem + "top",
            panel=stem + "gem",
            g=stem + "gem",
        )
        block.box(1, 0, 1, 15, 1, 15, "art_pitch")
        block.box(1, 1, 1, 15, 2, 15, "trim")
        block.box(4, 2, 4, 12, 3, 12, "body")
        block.box(
            4, 3, 4, 12, 9, 12, "body", north="panel", south="panel", west="panel", east="panel"
        )
        for x in [1, 12]:
            for z in [1, 12]:
                block.box(x, 2, z, x + 3, 4, z + 3, "body")
                block.box(x + 0.25, 4, z + 0.25, x + 2.75, 5, z + 2.75, "trim")
                block.box(x + 0.5, 5, z + 0.5, x + 2.5, 8, z + 2.5, "body" if i == 1 else "g")
                block.box(x + 0.25, 8, z + 0.25, x + 2.75, 9, z + 2.75, "trim")
                if i > 1:
                    block.box(x, 12, z, x + 3, 14, z + 3, "trim")
                    block.box(x + 0.5, 14, z + 0.5, x + 2.5, 15, z + 2.5, "body")
                    if i == 3:
                        block.box(x + 1, 15, z + 1, x + 2, 16, z + 2, "art_signal")
        block.box(0, 9, 0, 16, 10, 16, "trim")
        block.box(0, 10, .125, 16, 12, 15.875, "body", up="sigil")
        for j in range(i):
            u = 8 - (i - 1) + j * 2 - 0.5
            block.box(u, 10, 0, u + 1, 11, .125, "art_signal")
            block.box(u, 10, 15.875, u + 1, 11, 16, "art_signal")
        block.box(5, 12, 5, 11, 12.5, 11, "trim")
        block.box(5.5, 12.5, 5.5, 10.5, 13, 10.5, "body")
        if i == 1:
            block.box(6, 13, 6, 10, 14, 10, "panel")
        else:
            block.box(7, 13.25, 7, 9, 14, 9, "g")
            block.box(6.5, 14, 6.5, 9.5, 15.5, 9.5, "panel")
            block.box(7.25, 15.5, 7.25, 8.75, 16, 8.75, "art_signal")
            if i == 3:
                for x in [0, 15]:
                    block.box(x, 12, 5, x + 1, 13, 11, "trim")
                    block.box(x, 13, 6, x + 1, 14, 10, "body")
        yield block


def furniture():
    block = Block(
        "server_rack", "astra_equipment_metal", bay="server_rack", m="astra_equipment_metal"
    )
    block.box(0, 0, 0, 16, 1, 16, "art_night")
    block.box(0, 15, 0, 16, 16, 16, "art_night")
    for x in [0, 14]:
        block.box(max(x, .125), 1, 0, min(x + 2, 15.875), 15, 16, "m")
        for y in [2, 12]:
            block.box(
                0 if not x else 15.875, y, 2, .125 if not x else 16, y + 2, 14, "art_night"
            )
    block.box(2, 1, 2, 14, 15, 14, "art_pitch")
    for y in [1.5, 5, 8.5, 12]:
        for z in [0.5, 14]:
            block.box(
                2,
                y,
                z,
                14,
                y + 3,
                z + 1.5,
                "m",
                **({"north": "bay"} if z < 2 else {"south": "bay"}),
            )
    yield block
    block = Block("office_desk", "office_desk", m="astra_equipment_metal")
    block.box(0, 14, 0, 16, 16, 16, "art_ivory", up="office_desk")
    block.box(0.5, 13, 0.5, 15.5, 14, 15.5, "m")
    for x in (1, 13):
        for z in (1, 13):
            block.box(x, 1, z, x + 2, 13, z + 2, "m")
        block.box(x - 0.25, 0, 0.5, x + 2.25, 1, 15.5, "art_night")
    block.box(3, 9, 12, 13, 12, 14, "m")
    for y in (7, 10):
        block.box(9, y, 3, 15, y + 3, 12, "art_ivory")
        block.box(10, y + 1, 2.5, 12.75, y + 2, 3, "m")
    yield block
    block = Block(
        "office_monitor", "office_monitor", display="office_monitor", m="astra_equipment_metal"
    )
    block.box(4, 0, 7, 12, 0.8, 13, "m")
    block.box(6.5, 0.8, 9, 9.5, 5, 11, "art_ivory")
    block.box(0.5, 4, 7.5, 15.5, 15, 9, "art_night")
    block.box(1, 4.8, 7.25, 15, 14.5, 7.5, "display", south=None)
    block.box(2, 5, 9, 14, 14, 10, "m")
    block.box(4, 6, 10, 12, 13, 11, "art_ivory")
    block.box(7, 8, 11, 9, 11, 11.3, "art_green")
    block.box(1, 0, 1, 12, 0.5, 5.5, "art_night")
    for z in (1.5, 2.75, 4):
        for x in range(2, 11, 3):
            block.box(
                x, 0.5, z, x + 2.65, 0.75, z + 0.85, "art_green" if x == 8 and z == 4 else "m"
            )
    block.box(13, 0, 1.5, 15, 0.75, 5, "art_ivory")
    yield block
    for i in (0, 1):
        name = ["chair", "nuke_chair"][i]
        fabric = name + "_top"
        block = Block(name, "chair_side", m="chair_side", pad=fabric)
        block.box(1, 7, 1, 15, 8, 15, "m")
        block.box(2, 8, 1, 14, 10, 13, "pad")
        for x in (1, 13):
            for z in (1, 13):
                block.box(x, 1, z, x + 2, 7, z + 2, "m")
                block.box(x, 0, z, x + 2, 1, z + 2, "art_brass")
            block.box(x, 8, 13, x + 2, 16, 15, "m")
            if i:
                block.box(1 if x == 1 else 14, 8, 3, 2 if x == 1 else 15, 11, 5, "m")
                block.box(x - 0.5, 11, 2, x + 1.5, 12, 13, "art_brass")
        block.box(3, 10, 13, 13, 16, 15, "pad")
        if i:
            block.box(5, 13, 12, 11, 15.5, 13, "art_wine")
        yield block


def samples():
    block = Block("hydra_sprig", "hydra_sprig", s="hydra_sprig")
    block.box(6.5, 0, 6.5, 9.5, 8, 9.5, "s")
    for x, y, z in [(4, 4, 7), (9.5, 3, 7.5), (7, 2, 4), (6, 4, 9.5)]:
        block.box(x, y, z, x + 2.5, y + 2, z + 2.5, "s")
    block.box(2, 6, 6, 6, 9, 10, "s")
    block.box(2, 9, 6, 5, 10, 9, "art_green")
    block.box(10, 5, 7, 14, 8, 11, "s")
    block.box(11, 8, 8, 14, 9, 11, "art_green")
    block.box(6, 8, 6, 10, 11, 10, "art_green")
    block.box(7, 11, 7, 9, 12, 9, "art_signal")
    block.box(6, 4, 2, 10, 5, 6, "s")
    block.box(5, 6, 10, 9, 7, 14, "s")
    yield block
    block = Block("matrix_sheet", "matrix_sheet", panel="matrix_sheet")
    for j in range(3):
        u = 1 + j * 0.5
        y = j * 1.5
        block.box(u, y, u, 16 - u, y + 0.5, 16 - u, "art_night")
        block.box(u, y + 0.5, u, 16 - u, y + 1.5, 16 - u, "art_green", up="panel")
        for x in (3, 11):
            block.box(x, y + 0.5, u - 0.5, x + 2, y + 1.5, u, "art_brass")
    yield block
    block = Block("lty_yarn", "lty_yarn", cap="laver_planks", s="lty_yarn")
    for y in (0, 14):
        block.box(2, y, 2, 14, y + 2, 14, "cap")
    for y, h, u in [(2, 2, 3.5), (4, 3, 3), (7, 2, 2.75), (9, 3, 3), (12, 2, 3.5)]:
        block.box(u, y, u, 16 - u, y + h, 16 - u, "s")
    block.box(3, 2, 1, 4, 11, 2, "s")
    block.box(3, 0, 1, 4, 2, 2, "s")
    yield block
    block = Block("gummy_jar", "gummy_jar", glass="gummy_jar")
    block.box(1, 0, 1, 15, 1, 15, "art_ivory")
    block.box(1, 1, 1, 15, 12, 15, "glass", down=None, up=None)
    block.box(2, 12, 2, 14, 13, 14, "art_wine")
    block.box(1.5, 13, 1.5, 14.5, 14, 14.5, "art_brass")
    block.box(2, 14, 2, 14, 15, 14, "art_wine")
    block.box(6, 15, 6, 10, 16, 10, "art_brass")
    for j in range(2):
        for i in range(3):
            for k in range(3):
                x = 2 + i * 4
                z = 2 + k * 4
                y = 1.2 + j * 4
                t = ["art_wine", "art_green", "art_brass", "art_signal", "enhancement_2_gem"][
                    (i * 2 + k + 3 * j) % 5
                ]
                block.box(x, y, z, x + 3.6, y + 3.5, z + 3.6, t)
    yield block
    for n in ["tree_node_red", "tree_node_green", "tree_node_blue", "scg_node", "cloud_pearl"]:
        block = Block(n, n, foil=n)
        block.box(0.5, 0.5, 0.5, 15.5, 15.5, 15.5, "foil")
        for j in range(3):
            for k in [0, 15.5]:
                lo = [2, 2, 2]
                hi = [14, 14, 14]
                lo[j] = k
                hi[j] = k + 0.5
                block.box(*lo, *hi, "foil")
        yield block


def models():
    yield from stations()
    yield from furniture()
    yield from samples()


def generate(check=False):
    for block in models():
        path = M / (block.name + ".json")
        model = block.model()
        if path.is_file() and json.loads(path.read_text("utf8")) == model:
            continue
        if check:
            raise ValueError(f"Stale model {block.name}")
        print("Baking", block.name)
        path.write_text(json.dumps(model, separators=(",", ":")) + "\n", encoding="utf8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    generate(parser.parse_args().check)
