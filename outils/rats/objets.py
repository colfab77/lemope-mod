"""Textures 16x16 des objets de la tribu : raton de monte, oeufs de vautour (messager, grand vautour)."""
import os
from PIL import Image

RATON = [
    "................",
    "................",
    "....oo..........",
    "...oPPo.oo......",
    "...oPoo oPo.....",
    "....oggggoo.....",
    "...ogGgggggo....",
    "..oRggggggggo...",
    ".nggggggggggo...",
    "..ogggggggggo...",
    "...oggGggggo.tt.",
    "....oggggggot..t",
    ".....pp..pp...t.",
    "..............t.",
    "................",
    "................",
]
OEUF = [
    "................",
    "......oooo......",
    ".....obbbbo.....",
    "....obbwbbbo....",
    "...obbbbbdbbo...",
    "...obdbbbbbbo...",
    "..obbbbbbdbbbo..",
    "..obbbbbbbbbbo..",
    "..obdbbbcbbbbo..",
    "..obbbbccbbdbo..",
    "..obbbbbcbbbbo..",
    "...obbdbbbbbo...",
    "...oBbbbbbbBo...",
    "....oBBBBBBo....",
    ".....oooooo.....",
    "................",
]
OEUF_GRAND = [
    "................",
    "......oooo......",
    ".....owwwwo.....",
    "....owwkwwwo....",
    "...owwwwwkwwo...",
    "...owkwwwwwwo...",
    "..owwwwwwkwwwo..",
    "..owwwwwwwwwwo..",
    "..owkwwwcwwwwo..",
    "..owwwwccwwkwo..",
    "..owwwwwcwwwwo..",
    "...owwkwwwwwo...",
    "...oYwwwwwwYo...",
    "....oYYYYYYo....",
    ".....oooooo.....",
    "................",
]
C = {'k': (40, 32, 28), 'Y': (220, 176, 70), 'o': (40, 34, 36), 'g': (128, 122, 120), 'G': (96, 92, 92), 'P': (214, 150, 156), 'R': (255, 50, 50), 'n': (190, 110, 120),
     'p': (214, 150, 156), 't': (196, 140, 144), 'b': (200, 176, 136), 'B': (160, 136, 100), 'w': (236, 224, 196), 'd': (96, 70, 46),
     'c': (60, 44, 30)}


def dessin(rows, out):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in C:
                img.putpixel((x, y), C[ch] + (255,))
    img.save(out)


def faire(A):
    d = os.path.join(A, 'textures/items')
    dessin(RATON, os.path.join(d, 'raton_de_monte.png'))
    dessin(OEUF, os.path.join(d, 'oeuf_vautour_guerre.png'))
    dessin(OEUF_GRAND, os.path.join(d, 'oeuf_grand_vautour.png'))
