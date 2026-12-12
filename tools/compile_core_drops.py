"""Bake the ground-only LOD from world geometry, never from the flat inventory art.

Assign each surface to one or more oriented depth planes. The original vertex
tints, UVs, cutouts, gaps and glass are sampled per plane. Thus each drop still
has depth, facing and parallax, but only a few dozen faces per stack copy.
The output texture is a sheet of block-model UV tiles, not an item sprite.
"""
import argparse
import json
import math
from collections import defaultdict
from io import BytesIO

import numpy as np
from PIL import Image
from core_item_projection import ASSETS, mesh, texture, triangle
from generate_core_item_views import core_names, display_model

# Six local camera frames. (depth, right, down) are signed, one-based XYZ axes.
SIDES = dict(north=(-3, -1, -2), south=(3, 1, -2), west=(-1, 3, -2),
             east=(1, -3, -2), up=(2, 1, 3), down=(-2, 1, -3))
# The 0.08 separation prevents coplanar opposite slices on the central axes.
INNER = (-7.5, -4.75, -2.35, .08, 2.35, 4.75, 7.5)
OUTER = (-12., .18, 12.)
TILE, PAD = 32, 2
RESOLUTION = TILE - 2*PAD
OVERSAMPLE = 2


def rotation(axis, degrees):
    i, j = (axis+1) % 3, (axis+2) % 3
    a = math.radians(degrees)
    m = np.eye(3)
    m[i, i] = m[j, j] = math.cos(a)
    m[i, j] = -math.sin(a)
    m[j, i] = math.sin(a)
    return m


def pose(model, part):
    """Match CoreStaticPose, including the three nested absence orbits."""
    kind = model.get('motion')
    if 0 < part < 10 and kind == 'absence_orbits':
        n, c = divmod(part-1, 3)
        a, b = ((0, 2), (2, 1), (1, 2))[c]
        return rotation(a, (n*29, -n*29, n*29+17)[c]) @ rotation(b, math.sin(n)*(17, 23, 26)[c])
    if kind == 'nested' and part > 1:
        return rotation(0, math.sin(part)*14)
    return np.eye(3)


def orient(axis):
    return np.eye(3)[abs(axis)-1] * (1 if axis > 0 else -1)


def group_surfaces(model):
    planes = defaultdict(list)
    views = {k: np.array([orient(axis) for axis in frame]) for k, frame in SIDES.items()}
    for q in model['quads']:
        part = q.get('part', 1)
        m = pose(model, part)
        vs = (np.array(q['v'])-8) @ m.T
        if 0 < part < 10:
            vs *= model.get('motion_scale', 1)
        normal = m @ np.mean(q['n'], axis=0)
        colors = np.array([[(c >> i) & 255 for i in (0, 8, 16, 24)] for c in q['c']], dtype=float)
        material = texture(model['textures'][q['t']])
        for side, view in views.items():
            if view[0] @ normal < .2:
                continue
            v = vs @ view.T
            d = v[:, 0].mean()
            depths = OUTER if part >= 10 else INNER
            plane = min(depths, key=lambda x: abs(x-d))
            planes[side, plane].append((d, v[:, 1:], np.array(q['uv']), colors, material))
    return planes


def raster(faces, radius):
    n = RESOLUTION * OVERSAMPLE
    pixels = np.zeros((n, n, 4))
    for _, coords, uv, colors, src in sorted(faces, key=lambda f: f[0]):
        xy = (coords/radius+1)*(n/2)
        for ix in ([0, 1, 2], [0, 2, 3]):
            triangle(pixels, xy[ix], uv[ix], colors[ix], src, 1., False, False)
    # Downsample coverage in premultiplied colour, preserving fine wire shapes.
    pixels[:, :, :3] *= pixels[:, :, 3:]
    tile = pixels.reshape(RESOLUTION, OVERSAMPLE, RESOLUTION, OVERSAMPLE, 4).mean(axis=(1, 3))
    tile[:, :, :3] /= np.maximum(tile[:, :, 3:], 1e-8)
    tile[:, :, 3] *= 255
    return np.rint(tile).clip(0, 255).astype(np.uint8)


def bake(name):
    model = mesh(name)
    sheet = np.zeros((8*TILE, 8*TILE, 4), dtype=np.uint8)
    elements = []
    planes = group_surfaces(model)
    for (side, depth), faces in sorted(planes.items(), key=lambda item: item[0][1]):
        radius = max(1, math.ceil(max(np.abs(f[1]).max() for f in faces)))
        assert radius <= 24
        tile = raster(faces, radius)
        yy, xx = np.nonzero(tile[:, :, 3])
        if len(xx) == 0:
            continue
        y, x = (v*TILE for v in divmod(len(elements), 8))
        sheet[y:y+TILE, x:x+TILE] = np.pad(tile, ((PAD, PAD), (PAD, PAD), (0, 0)), mode='edge')
        normal, right, down = (orient(a) for a in SIDES[side])
        tl, br = np.array([xx.min(), yy.min()]), np.array([xx.max()+1, yy.max()+1])
        # Keep the exact occupied footprint; invisible padding must not inflate the drop.
        def point(p):
            u, v = (2*p/RESOLUTION-1)*radius
            return 8 + depth * normal + u * right + v * down
        a, b = point(tl), point(br)
        uv = ((np.concatenate((tl, br)) + np.array([x, y, x, y]) + PAD) * 2 / TILE).tolist()
        elements.append({'from': np.minimum(a, b).round(5).tolist(), 'to': np.maximum(a, b).round(5).tolist(),
                         'shade': False, 'faces': {side: {'uv': uv, 'texture': '#sheet'}}})
    assert 6 <= len(elements) <= 60
    result = {'ambientocclusion': False,
              'textures': {'sheet': 'guogaology:block/core_drops/'+name, 'particle': model['textures']['particle']},
              'display': {'ground': display_model(name)['display']['ground']}, 'elements': elements}
    data = BytesIO()
    Image.fromarray(sheet).save(data, format='PNG', compress_level=9)
    return result, data.getvalue()


def compile_all(check):
    before = after = 0
    for name in core_names():
        model, sheet = bake(name)
        before += len(mesh(name)['quads'])
        after += len(model['elements'])
        model_path = ASSETS/f'models/item/core_drops/{name}.json'
        atlas_path = ASSETS/f'textures/block/core_drops/{name}.png'
        if check:
            assert json.loads(model_path.read_text('utf8')) == model, name
            with Image.open(atlas_path) as actual, Image.open(BytesIO(sheet)) as expected:
                assert np.array_equal(np.asarray(actual), np.asarray(expected)), name
        else:
            model_path.parent.mkdir(parents=True, exist_ok=True)
            atlas_path.parent.mkdir(parents=True, exist_ok=True)
            model_path.write_text(json.dumps(model, separators=(',', ':'))+'\n', 'utf8', newline='\n')
            atlas_path.write_bytes(sheet)
    print(f'Ground-only core models: {before} -> {after} faces')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    compile_all(parser.parse_args().check)
