"""Mineral sprites and the two flat door items. Placed door textures stay independent."""
from pixel_art import alloy, canvas, mix, pal, pixels


def mineral_icon(tier):
    glyph = (
        "......./#..#..#/#..#..#/#..#..#/.##.##.",
        "..####./.#...../..###../.#...../..####.",
        ".#####./.#...../.#...../.#...../.#.....",
        "..###../.#...#./.#...#./.#...#./..#.#../.##.##.",
    )[tier]
    p = alloy[tier]
    trim = ["c49465", "4da09f", "cb703d", "f3ad38"][tier]
    icon = canvas()
    pixels(icon, 1, 1, "/".join((
        "....000000....",
        "..0055555500..",
        ".054666555540.",
        ".045444444430.",
        "05433333333230",
        "04322222222230",
        "04322222222230",
        "04322222222230",
        "04322222222230",
        "03322222222220",
        ".032222222210.",
        ".011vvvvvv110.",
        "..00tttttt00..",
        "....000000....",
    )), {**{str(i): p[i] for i in range(7)}, "t": trim, "v": mix(p[1], trim, .55)})
    pixels(icon, 4, 5 if tier == 3 else 6, glyph, {"#": p[6]})
    return icon


def door_icon(dread):
    wood = pal("182b2b 24403c 426559 688875 ffc96c" if dread else
               "352039 563959 90678a c29bb1 68f0eb")
    icon = canvas()
    pixels(icon, 4, 0, "/".join((
        "03333320", "02.21.20", "02.21.20", "022hh220",
        "02.12.20", "02.12.20", "02222220", "01111110",
        "03333320", "0h211210", "01211210", "01211210",
        "01211210", "01211210", "02222220", "00000000",
    )), {**{str(i): wood[i] for i in range(4)}, "h": wood[4]})
    return icon
