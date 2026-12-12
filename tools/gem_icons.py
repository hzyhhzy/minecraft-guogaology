"""Inventory art for the nine core families and all draw positions."""

from PIL import Image, ImageDraw
from pixel_art import (
    alloy,
    gold,
    teal,
    canvas,
    line,
    rect,
    diamond,
    dot,
    mix,
    poly,
    star,
    pixels,
    border,
)


def gem(a, x, y, r, p):
    diamond(a, x, y, r + 1, p[0])
    diamond(a, x, y, r, p[2])
    diamond(a, x, y - 1, r - 1, p[4])
    star(a, x, y - 1, p[6], 1)


def bow_icon(k, stage):
    p = alloy[k]
    g = gold if k != 1 else teal
    a = canvas(32)
    t = max(stage, 0)
    x = 3 + 2 * t
    tip = 28
    path = [
        (x, tip),
        (x, 22),
        (6 + t * 2, 16),
        (11 + t, 11 + t),
        (16, 6 + t * 2),
        (22, x),
        (tip, x),
    ]
    if stage < 0:
        path = [(2, 28), (3, 22), (6, 16), (11, 11), (16, 6), (22, 3), (28, 2)]
    pull = 15 if stage < 0 else 20 + t * 4
    line(a, [path[0], (pull, pull), path[-1]], "a7b7cd", 2)
    line(a, path, p[0], 6)
    line(a, path, p[3], 4)
    line(a, [(u - 1, v - 1) for u, v in path], p[5], 2)
    for j in [0, 2, 4, 6]:
        u, v = path[j]
        diamond(a, u, v, 2, g[3])
        dot(a, u - 1, v - 1, g[6])
    if k >= 1:
        for u, v in [path[1], path[5]]:
            gem(a, u, v, 2, g)
    if k >= 2:
        u, v = path[1]
        line(a, (u + 2, v - 1, u + 6, v - 2, u + 3, v + 2), g[4], 2)
        line(a, (v - 1, u + 2, v - 2, u + 6, v + 2, u + 3), g[4], 2)
    if k == 3:
        line(a, [path[2], path[3], path[4]], g[4], 2)
    u, v = path[3]
    line(a, (u - 3, v + 3, u + 3, v - 3), p[1], 4)
    for dx in [-2, 0, 2]:
        line(a, (u + dx - 1, v - dx - 1, u + dx, v - dx), g[4], 2)
    if stage >= 0:
        tip = 1 + 4 * stage
        for x in range(tip + 2, pull + 1):
            dot(a, x, x, "f2e6cb")
            dot(a, x + 1, x, "a59473")
        poly(a, [(tip, tip), (tip + 6, tip), (tip + 3, tip + 3), (tip, tip + 6)], "dffcff")
        line(a, (tip, tip, tip + 5, tip), "ffffff")
        for x in [pull - 3, pull - 1]:
            line(a, (x - 2, x + 1, x, x, x + 1, x - 2), "d0d9e5", 2)
    # Integer line rasterization can otherwise make one bow limb a pixel wider.
    for x in range(32):
        for y in range(x):
            dot(a, y, x, a.getpixel((x, y)))
    return border(a, p[0])


hues = ["faca6e", "fc8040", "54dd84", "99c8fc", "c883ed", "35dfd6", "7687f1", "ffbe46", "82edfb"]


def core_base(ix):
    accent = hues[ix]
    shade = mix(accent, "141b34", 0.68)
    hi = mix(accent, "ffffed", 0.5)
    a = canvas(32)
    # Three planes of a cut gem, dark interior and separate metal shoulders.
    for j in range(3):
        x = [1, 2, 4][j]
        y = [2, 3, 5][j]
        l = 31 - x
        v = 32 - y
        poly(
            a,
            [x, 10, 15, y, 16, y, l, 10, l, 23, 16, v, 15, v, x, 23],
            ["151629", accent, shade][j],
        )
    poly(a, [3, 11, 15, 4, 16, 4, 28, 11, 16, 17, 15, 17], mix(shade, accent, 0.36))
    line(a, (3, 10, 15, 3, 16, 3, 28, 10), hi, 2)
    line(a, (3, 12, 15, 18, 16, 18, 28, 12), mix(shade, accent, 0.55))
    line(a, (15, 19, 15, 28), mix(shade, accent, 0.5), 2)
    line(a, (2, 12, 2, 22, 14, 29), mix(shade, accent, 0.66))
    for x, y in [(3, 11), (15, 28), (27, 11)]:
        diamond(a, x, y, 2, accent)
        dot(a, x, y, "fffbe5")
    b = canvas(32)
    light = "fffde2"
    if ix == 0:
        for x in [8, 20]:
            rect(b, (x, 11, x + 2, 21), hi)
        for y in [11, 20]:
            line(b, (10, y, 11, y), light, 2)
            line(b, (19, y, 20, y), light, 2)
        for y in (13, 17):
            for x in (13, 16):
                rect(b, (x, y, x + 1, y + 1), accent if (x + y) % 2 else light)
    if ix == 1:
        for x, y in [(11, 14), (18, 10)]:
            for i in range(4):
                line(b, (x - i, y + i, x + i, y + i), light if i == 0 else hi)
            rect(b, (x - 1, y + 4, x + 1, 22 if x == 11 else 18), accent)
            line(b, (x, y + 4, x, y + 7), hi)
        rect(b, (17, 20, 19, 21), hi)
    if ix == 2:
        line(b, (15, 23, 15, 13), hi, 2)
        for s in (-1, 1):
            line(b, (15, 20, 15 + s * 6, 14), accent, 2)
            diamond(b, 15 + s * 6, 14, 2, hi)
        diamond(b, 15, 12, 3, accent)
        star(b, 15, 12, light, 1)
    if ix == 3:
        d = ImageDraw.Draw(b)
        d.ellipse((9, 10, 21, 22), outline=hi, width=3)
        line(b, (8, 24, 22, 9), accent, 3)
        line(b, (8, 23, 22, 8), light)
    if ix == 4:
        ImageDraw.Draw(b).ellipse((8, 11, 18, 21), outline=hi, width=2)
        star(b, 20, 16, accent, 5)
        star(b, 20, 16, light, 3)
    if ix == 5:
        poly(b, [9, 10, 21, 10, 18, 14, 12, 14], hi)
        poly(b, [9, 15, 12, 17, 12, 20, 9, 22, 7, 19], accent)
        poly(b, [21, 15, 18, 17, 18, 20, 21, 22, 23, 19], accent)
        diamond(b, 15, 16, 2, light)
    if ix == 6:
        for r, col in [(8, hi), (6, "202247"), (4, accent), (2, light)]:
            diamond(b, 15, 16, r, col)
        for x in [7, 23]:
            star(b, x, 16, light, 1)
    if ix == 7:
        for y in range(15):
            dx = [3, 2, 1, 0][min(y, 14 - y, 3)]
            line(
                b,
                (8 + dx, 9 + y, 22 - dx, 9 + y),
                ["508ee7", "7cbded", "f2d892", "ffbd3e", "ef8d23"][min(y // 3, 4)],
            )
        for x in (11, 17):
            line(b, (x, 14, x + 2, 12) if x == 11 else (x, 12, x + 2, 14), "382133")
            rect(b, (x + 1, 15, x + 1, 16), "261834")
        pixels(b, 13, 18, ".xxx./xxxxx/xxxxx/.rrr.", {"x": "452239", "r": "cd5647"})
        diamond(b, 8, 18, 2, "79eaff")
        dot(b, 8, 17, light)
    if ix == 8:
        poly(b, [10, 13, 15, 8, 20, 13, 15, 24], accent)
        poly(b, [10, 13, 15, 8, 15, 24], hi)
        line(b, (10, 13, 20, 13), light)
        star(b, 21, 18, light, 2)
    a.alpha_composite(border(b, "14182d"))
    return a.resize((64, 64), Image.Resampling.NEAREST)
