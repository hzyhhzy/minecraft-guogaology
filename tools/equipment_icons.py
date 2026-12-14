"""Native 16px equipment sprites. The wearable armor maps have their own UVs."""
from PIL import Image, ImageDraw

from pixel_art import alloy, border, canvas, dot, gold, line, pal, pixels, teal

METALS = ("omega", "epsilon", "gamma", "true_omega")
STONE = pal("272332 403641 68616a 8b8587 b7b8af dfdfd5 fffbe4")
# Mirrored half-silhouettes. Solid outlines are added after reflection.
ARMOR = {
    "helmet": (2, (
        "....3445",
        "..345554",
        ".3454433",
        "24543333",
        "234ggggg",
        "23g11..j",
        "23g.....",
        "23g.....",
        "23g.....",
        "123.....",
        "12......",
        ".1......",
    )),
    "chestplate": (1, (
        "..45....",
        ".3554...",
        "345541..",
        "354433gg",
        "24443411",
        "133g3344",
        ".12.g345",
        "....3g34",
        "....43gj",
        "....3433",
        "....2344",
        "....2333",
        "....ghgg",
        "....1122",
    )),
    "leggings": (1, (
        "...ghggg",
        "...3443j",
        "...45443",
        "...34333",
        "...23444",
        "...23332",
        "...2321.",
        "...ggh1.",
        "...3432.",
        "...4432.",
        "...2321.",
        "...3421.",
        "...2221.",
        "...1111.",
    )),
    "boots": (3, (
        "...hggg.",
        "...3432.",
        "...3421.",
        "...3421.",
        "...2321.",
        "..g3431.",
        ".354432.",
        ".443322.",
        ".gggggg.",
        ".111111.",
    )),
}


def gear_icon(kind, tier):
    image = canvas()
    p = alloy[tier] if tier is not None else STONE
    g = teal if tier == 1 else gold
    jewel = gold if tier == 1 else teal
    colors = {str(i): p[i] for i in range(7)}
    colors.update(g=g[3], h=g[5], j=jewel[4], w="fff4ce", c="dab788", b="824635")
    if tier == 3:
        colors.update(g=g[4], h=g[6])
    if kind in ARMOR:
        y, rows = ARMOR[kind]
        pixels(image, 0, y, "/".join(rows), colors)
        if tier >= 1 and kind == "helmet":
            line(image, (1, 2, 2, 5), g[4])
            dot(image, 1, 2, g[5])
        if tier >= 2:
            x, y = {"helmet": (7, 5), "chestplate": (2, 4),
                    "leggings": (4, 9), "boots": (4, 8)}[kind]
            dot(image, x, y, g[5])
            dot(image, x, y + 1, g[4])
        if tier == 3:
            x, y = {"helmet": (7, 4), "chestplate": (3, 3),
                    "leggings": (3, 3), "boots": (2, 10)}[kind]
            dot(image, x, y, p[6])
        if tier == 3:
            if kind == "helmet":
                line(image, (7, 3, 7, 5), g[4])
                dot(image, 7, 3, g[5])
            elif kind == "chestplate":
                line(image, (4, 6, 7, 9), g[4])
                dot(image, 7, 9, jewel[5])
            elif kind == "leggings":
                line(image, (3, 2, 3, 6), g[4])
            else:
                line(image, (4, 5, 4, 7), g[4])
        image.alpha_composite(image.transpose(Image.Transpose.FLIP_LEFT_RIGHT))
    elif kind == "manuscript":
        pixels(image, 1, 1, "/".join((
            ".....222222g.",
            "..224455544gh",
            ".24444433333g",
            ".4g3333223332",
            ".4g3322h22332",
            ".3g322h1h2232",
            ".3g32h1j1h232",
            ".2g322h1h2232",
            ".2g3322h22332",
            ".2g3333223331",
            ".1222222222g1",
            ".bwwwwwwwwcc.",
            ".1cccccjjccc2",
            "..11111j1111.",
        )), colors)
    elif kind in ("sword", "pickaxe"):
        # One integer spine, x + y = 15. Reflect each bevel pair explicitly:
        # the silhouette and join stay centred even at a single pixel wide.
        def pair(x, y, upper, lower=None):
            dot(image, x, y, upper)
            if x + y != 15:
                dot(image, 15-y, 15-x, upper if lower is None else lower)

        for i in range(1, 6 if kind == "sword" else 12):
            pair(i, 15-i, "bd8052" if i % 2 else "955448")
            if i > 1:
                pair(i-1, 15-i, "dbab70", "653744")
        pair(1, 14, g[4])
        if kind == "sword":
            for i in range(6, 15):
                pair(i, 15-i, p[5] if i == 14 else p[4])
                if 7 <= i <= 14:
                    pair(i-1, 15-i, p[5], p[2])
                if 8 <= i <= 13:
                    pair(i-2, 15-i, p[3], p[1])
            for j in range(4):
                pair(5-j, 10-j, g[4] if j == 3 else g[3])
            pair(3, 7, g[5])
            pair(4, 9, g[5])
            pair(5, 9, g[3])
            pair(5, 10, jewel[4])
            pair(6, 9, jewel[5])
            if tier in (2, 3):
                for i in range(7, 12):
                    pair(i, 15-i, g[4] if tier == 2 else p[6])
            if tier == 3:
                pair(7, 7, g[5])
                pair(8, 6, g[4])
        else:
            # Draw one taper from the left tip to the eye. Its reflection
            # meets the first exactly, including both tips and the inlay.
            for y, row in enumerate(("..34454...", "12334454..", ".....2345.", ".......3g4"), 1):
                for x, ch in enumerate(row, 2):
                    if ch != ".":
                        pair(x, y, colors[ch])
            pair(10, 4, g[4])
            pair(11, 3, p[5])
            pair(11, 4, jewel[5])
            pair(10, 5, g[3])
            pair(12, 3, p[4])
            if tier in (2, 3):
                pair(7, 2, g[4])
                pair(8, 3, g[4])
            if tier == 3:
                for i in (5, 6, 7):
                    pair(i, 1, g[5])
    else:
        raise ValueError(kind)
    return border(image, p[0])


def armor_sheet(tier, layer):
    """64x32 vanilla humanoid UVs. Each 4/8px panel has an even centre."""
    sheet = canvas((64, 32))
    p = alloy[tier]
    trim, stone = (teal, gold) if tier == 1 else (gold, teal)
    palette = {str(i): p[i] for i in range(7)}
    palette.update(g=trim[4 if tier == 3 else 3], h=trim[5], j=stone[4], k=stone[5])

    def face(x, y, *halves):
        pixels(sheet, x, y, "/".join(row + row[::-1] for row in halves), palette)

    if layer == 2:
        # Stop at the shin. The lower three rows and sole belong to boots.
        for x in range(0, 16, 4):
            face(x, 20, "12", "33", "23", "23", "22", "12", "gg", "24", "11")
        face(4, 16, *("22",) * 4)
        for x in (16, 28):
            face(x, 28, "22", "g3", "gg", "11")
        for x in (20, 32):
            face(x, 28, "2233", "g33g", "gggh", "1111")
        return sheet

    face(8, 0, "2333", "3444", *("3444",) * 4, "3444", "2333")
    # Keep the neck opening clear and step the rear rim down from the temples.
    # The UV rectangles for the left and right sides face opposite ways.
    for x in (0, 16):
        face(x, 8, "2333", "3444", "gggg", "233g")
    pixels(sheet, 0, 12, "22333g../1122....", palette)
    pixels(sheet, 16, 12, "..g33322/....2211", palette)
    face(24, 8, "2333", "3444", "gggg", "233g", "2333", "2233", ".122")
    face(8, 8, "2334", "344g", "gggh", "2...", "3...")
    if tier >= 2:
        face(11, 10, "k")
    if tier == 3:
        face(11, 8, "h", "g")
    for x in (20, 28):
        face(x, 16, "2333", "3444", "3444", "2333")
    for x in (16, 28):
        face(x, 20, "gg", "33", "23", "13", "23", "22", "12", "23", "23", "22", "gg", "11")
    for x in (20, 32):
        face(x, 20, "gg22", "34gg", "3444", "23g3", "223g", "233j", "1233", "2333", "2233", "1233", "gggh", "1111")
        if tier >= 2:
            face(x, 25, "23gj", "123g")
        if tier == 3:
            face(x, 22, "g444", "2g34", "23gh", "23gk")
    # Upper arm only. (48,16) is the cap at the wrist, not the other shoulder.
    face(44, 16, "23", "34", "34", "23")
    for x in range(40, 56, 4):
        face(x, 20, "gg", "34", "2g" if tier >= 2 else "34", "23", "gg", "11")
    face(8, 16, *("11",) * 4)
    for x in range(0, 16, 4):
        face(x, 26, "gg", "34", "23", "23", "gg", "11")
    return sheet


def gear_icons():
    for tier, metal in enumerate(METALS):
        for kind in ("sword", "pickaxe", *ARMOR, "manuscript"):
            yield f"{metal}_{kind}", gear_icon(kind, tier)
    for kind in ("pickaxe", "sword"):
        yield f"number_{kind}", gear_icon(kind, None)


def bow_icon(tier, stage):
    """Mineral bow with paired limbs and one fixed NW--SE shooting axis.

    Pixel coordinates are mirrored around x==y, not independently nudged at
    each tip. The nock and entire arrow move equally in x/y while drawing, so
    the arrow stays through the grip and the fletching remains inside 16px.
    """
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    metal = alloy[tier]
    dark, mid, light, white = (metal[i] for i in (0, 3, 5, 6))
    trim = teal if tier == 1 else gold
    tip_y = (2, 2, 3, 4)[stage+1]
    # As the string bends, the two tips recede with it. The last feather
    # extends the fully drawn frame while the bowstring keeps its anchor.
    tip_x = 15 if stage == 0 else 14
    arm = ((5,5),(8,3),(11,2),(tip_x,2)) if stage <= 0 else (
        ((5,5),(8,4),(11,3),(14,3)) if stage == 1 else
        ((5,5),(8,4),(11,4),(13,4)))

    def paired_line(points, color, width=1):
        # Mirroring the raster mask avoids direction-dependent line rounding.
        layer = Image.new('RGBA', im.size)
        ImageDraw.Draw(layer).line(points, fill=color, width=width)
        im.alpha_composite(layer)
        im.alpha_composite(layer.transpose(Image.Transpose.TRANSPOSE))

    # Draw string behind limbs and arrow. Its endpoints share the same bend.
    if stage < 0:
        paired_line(((14,tip_y),(tip_y,14)), '#abb5c7')
    else:
        nock = 9+stage
        paired_line((arm[-1],(nock,nock)), '#d0d9e5')
    paired_line(arm, dark, 3)
    paired_line(arm, mid)
    paired_line(tuple((x,y-1) for x,y in arm[1:]), light)
    d.rectangle((4,4,6,6), fill=dark)
    d.point((5,5),fill=trim[4])
    d.point((11,tip_y),fill=white); d.point((tip_y,11),fill=white)
    if tier >= 1:
        d.point((8,3 if stage <= 0 else 4),fill=white)
        d.point((3 if stage <= 0 else 4,8),fill=white)
    if tier >= 2:
        d.point((10,tip_y),fill=trim[4]); d.point((tip_y,10),fill=trim[4])
    if tier == 3:
        paired_line(arm[1:], trim[4])
        d.point((13,tip_y),fill=trim[4]); d.point((tip_y,13),fill=trim[4])
    if stage >= 0:
        head, nock = stage, 9+stage
        # One arrow translates backward along its own axis; no sideward drift.
        for k in range(head+2,nock+1):
            d.point((k,k),fill='#f2e6cb')
            d.point((k+1,k),fill='#a59473'); d.point((k,k+1),fill='#a59473')
        d.polygon(((head,head),(head+2,head),(head,head+2)),fill=white)
        d.point((head+1,head+1),fill=light)
        for k in (1,2,3):
            d.point((nock+k,nock+k+1),fill='#d0d9e5')
            d.point((nock+k+1,nock+k),fill='#d0d9e5')
    return im
