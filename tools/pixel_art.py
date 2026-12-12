"""Primitives and palette for the 0.7.7 pixel art."""

from PIL import Image, ImageDraw, ImageColor


def rgb(hexcode):
    if type(hexcode) == str:
        return ImageColor.getrgb("#" + hexcode.strip("#"))
    return hexcode


def pal(colors):
    return [rgb(col) for col in colors.split()]


def mix(a, b, k):
    return tuple(round(x + (y - x) * k) for x, y in zip(rgb(a), rgb(b)))


def canvas(n=16, c=(0, 0, 0, 0)):
    return Image.new("RGBA", n if type(n) == tuple else (n, n), rgb(c))


def line(a, xy, col, width=1):
    ImageDraw.Draw(a).line(xy, rgb(col), width)


def rect(a, xy, col):
    ImageDraw.Draw(a).rectangle(xy, rgb(col))


def poly(a, xy, col):
    ImageDraw.Draw(a).polygon(xy,rgb(col))


def dot(a, x, y, col):
    ImageDraw.Draw(a).point((x, y), rgb(col))


def diamond(a, x, y, r, col):
    for i in range(-r, r + 1):
        line(a, (x - r + abs(i), y + i, x + r - abs(i), y + i), col)


def star(a, x, y, col, r=2):
    line(a, (x - r, y, x + r, y), col)
    line(a, (x, y - r, x, y + r), col)
    if r > 2:
        diamond(a, x, y, r - 2, col)


def bevel(a, xy, hi, lo, base=None):
    x, y, u, v = xy
    if base:
        rect(a, xy, base)
    line(a, (x, v, x, y, u, y), hi)
    line(a, (x + 1, v, u, v, u, y + 1), lo)


def border(a, c):
    m = a.getchannel("A")
    b = canvas(a.size)
    for x, y in [(1, 0), (-1, 0), (0, 1), (0, -1)]:
        b.paste(rgb(c), (x, y, x + a.width, y + a.height), m)
    b.alpha_composite(a)
    return b


def pixels(a, x, y, template, colors):
    for j, row in enumerate(template.split("/")):
        for i, ch in enumerate(row):
            if ch in colors:
                dot(a, x + i, y + j, colors[ch])


alloy = [
    pal(s)
    for s in [
        "192339 273655 406182 6097ba 9bd6e3 e0ffff fbf9db bd8755 ffd694",
        "241936 392655 644386 9366bc c89eef f6dfff fff9ff 4697ab 8dfff5",
        "311730 521e42 8b2856 bd4061 fb7780 ffc398 fff8cb d78947 ffe280",
        "160e2d 302050 563580 8855cb bb86f6 efcaff fffae3 d3812f ffda6a",
    ]
]
gold = pal("372033 633548 9a5431 c6813d fabe53 ffe797 ffffe1")
teal = pal("132034 1c3b4d 225565 31898c 56c9b5 a2f7db f5ffdb")
