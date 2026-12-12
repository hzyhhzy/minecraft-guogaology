"""32px expressions with a matching enamel field for every lamp color.

The body and face share a gradient. Keep both in the same UV space for
the single block and for the 26 pieces of a three-block lamp.
"""
from pixel_art import canvas, dot, line, mix, pal, pixels

# Cooled forehead at left/center/right, warm base at center/edge, sad forehead.
GLAZES = {
    "amber":   "5e90e8 7ac0e9 517be7 ffa948 ff9827 cc8847",
    "cyan":    "4c96fa 69c5f9 3e80fa 4edef6 28d9f9 3fb2d1",
    "rose":    "5e89f3 7ab9f3 5173f2 ff60b1 ff3fa6 cc4e9b",
    "lime":    "5398e9 70c7ea 4583e8 91f151 79ef31 74c24e",
    "violet":  "568afa 73bbfa 4974fa b46cfa a44efe 9058d4",
    "scarlet": "5e89eb 7abaec 5173ea ff6365 ff434a cc505e",
}


def lantern(color, sad):
    left, center, right, base, edge, dim = pal(GLAZES[color])
    body = canvas(32)
    for x in range(32):
        distance = abs(x - 13) / (13 if x < 13 else 18)
        cold = mix(center, left if x < 13 else right, distance)
        for y in range(32):
            warm = mix(base, edge, min(1, (distance + max(0, y - 19) / 12) * .5))
            if sad:
                ink = mix(dim, warm, min(1, y / 11))
            else:
                ink = mix(cold, warm, max(0, min(1, (y - 8) / 11)))
            dot(body, x, y, ink)
    face = body.copy()
    dark = "392337"
    light = "fff5cf"
    line(face, (12, 3, 19, 3), light)
    for mirror in (False, True):
        def stroke(x1, x2, y, color):
            if mirror:
                x1, x2 = 31 - x2, 31 - x1
            line(face, (x1, y, x2, y), color)
        stroke(9, 11, 4, light)
        for x1, x2, y in [(13, 13, 9), (12, 13, 10), (11, 12, 11),
                          (7, 10, 12), (7, 7, 11)]:
            stroke(x1, x2, y, dark)
        for y in range(16, 21):
            stroke(12 if y in (16, 20) else 11, 12 if y in (16, 20) else 13, y, dark)
        stroke(12, 12, 17, "99605a")
    pixels(face, 4, 15, "..b../..b../.hbb./.hbb./.hbb./whbbc/whbbc/.hbc./..c..",
           {"w": "d4ffff", "h": "91efff", "b": "32bfff", "c": "299bec"})
    if sad:
        pixels(face, 11, 23, "...####.../.###..###./##......##/..++++++..",
               {"#": dark, "+": mix(base, light, .48)})
    else:
        pixels(face, 11, 23, "..######../.########./.########./.##rrrr##./..######..",
               {"#": dark, "r": "bb5d52"})
    return face, body


def lantern_textures():
    for color in GLAZES:
        name = (color + "_" if color != "amber" else "") + "guogao_lantern"
        for sad in (False, True):
            face, body = lantern(color, sad)
            stem = name + ("_sad" if sad else "")
            yield stem, face
            yield stem + "_enamel", body
            if color == "amber" and not sad:
                yield "core_d/" + stem, face
                yield "core_d/" + stem + "_enamel", body
