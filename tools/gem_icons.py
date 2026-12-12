"""Inventory art for the nine core families."""

from PIL import Image, ImageDraw
from math import sqrt
from pixel_art import (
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


hues = ["faca6e", "fc8040", "54dd84", "99c8fc", "c883ed", "35dfd6", "7687f1", "ffbe46", "82edfb"]


def isometric_case(accent, shade, hi):
    """Point-up regular hexagon. All three visible face diagonals meet at the pixel centre."""
    case = canvas(64)
    ink = "151629"
    root3 = sqrt(3)
    # Distances are measured perpendicular to each edge so the rim stays the
    # same width along sloping and vertical sides. The viewport is even-sized.
    apothem = 31.5 * root3 / 2
    lid = mix(shade, accent, 0.42)
    left = mix(shade, accent, 0.10)
    right = mix(shade, ink, 0.28)
    crease = mix(shade, accent, 0.54)
    for y in range(64):
        for x in range(64):
            a, b = abs(x - 31.5), y - 31.5
            edge = apothem - max(a, (a + root3 * abs(b)) / 2)
            if edge < 0:
                continue
            fold = (a + root3 * b) / 2
            if edge < 1.55:
                color = ink
            elif edge < 3.7:
                color = hi if fold < 0 else accent
            elif edge < 5:
                color = crease if x < 32 else shade
            elif abs(fold) < 0.88 or (b >= 0 and a < 1):
                color = crease
            else:
                color = lid if fold < 0 else left if x < 32 else right
            dot(case, x, y, color)
    return case


def core_base(ix):
    accent = hues[ix]
    shade = mix(accent, "141b34", 0.68)
    hi = mix(accent, "ffffed", 0.5)
    a = isometric_case(accent, shade, hi)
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
    # Centre the complete glyph before the independent top-right grade badge.
    glyph = border(b, "14182d")
    glyph = glyph.crop(glyph.getbbox())
    glyph = glyph.resize((2 * glyph.width, 2 * glyph.height), Image.Resampling.NEAREST)
    a.alpha_composite(glyph, ((64 - glyph.width) // 2, (64 - glyph.height) // 2))
    return a
