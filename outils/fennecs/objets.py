"""Icones 16x16 des objets du clan des fennecs : cage de capture (vide, pleine), oeufs de scorpion (os, braise), filet."""
import os
from PIL import Image

CAGE = [
    "................",
    ".......oo.......",
    "......o..o......",
    "....bbbbbbbb....",
    "...bwwwwwwwwb...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...b.w.ww.w.b...",
    "...bwwwwwwwwb...",
    "...bbbbbbbbbb...",
    "....dd....dd....",
    "................",
]
PLEINE = [
    "................",
    ".......oo.......",
    "......o..o......",
    "....bbbbbbbb....",
    "...bwwwwwwwwb...",
    "...b.wmwwmw.b...",
    "...bmwmwwmwmb...",
    "...bmEmwwmEmb...",
    "...bmwmmmmwmb...",
    "...bmwmwwmwmb...",
    "...b.wmwwmw.b...",
    "...b.w.ww.w.b...",
    "...bwwwwwwwwb...",
    "...bbbbbbbbbb...",
    "....dd....dd....",
    "................",
]
OEUF = [
    "................",
    "......oooo......",
    ".....oaaaao.....",
    "....oaabaaao....",
    "...oaaaaabaao...",
    "...obaaaaaaao...",
    "..oaaaaaabaaao..",
    "..oaaaaaaaaaao..",
    "..oabaaacaaaao..",
    "..oaaaaccaabao..",
    "..oaaaaacaaaao..",
    "...oaabaaaaao...",
    "...oBaaaaaaBo...",
    "....oBBBBBBo....",
    ".....oooooo.....",
    "................",
]
FILET = [
    "................",
    "..r..r..r..r....",
    "..rrrrrrrrrrr...",
    "..r..r..r..r....",
    "..rrrrrrrrrrr...",
    "..r..r..r..r....",
    "..rrrrrrrrrrr...",
    "..r..r..r..r....",
    "..rrrrrrrrrrr...",
    "..r..r..r..r....",
    "..rrrrrrrrrrr...",
    "..s..s..s..s....",
    "................",
    "................",
    "................",
    "................",
]
BASE = {'o': (40, 32, 28), 'b': (110, 76, 46), 'w': (222, 210, 180), 'd': (70, 48, 30), 'm': (90, 60, 50), 'E': (255, 170, 50),
        'r': (164, 134, 90), 's': (90, 86, 90)}


def dessin(lignes, couleurs, chemin):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, l in enumerate(lignes):
        for x, ch in enumerate(l):
            if ch in couleurs:
                im.putpixel((x, y), couleurs[ch] + (255,))
    im.save(chemin)


CHAR = [
    "........w.......",
    "........wR......",
    "........wRR.....",
    "........wRRR....",
    "........wRYRR...",
    "........wRRRRR..",
    "........wRYYRRR.",
    "........wRRRRRRR",
    "........wYYYYYYY",
    "........wwwwwwww",
    "...wwwwwwwwwwww.",
    "..b...ww....b...",
    ".bbb........bbb.",
    "bwbwb......bwbwb",
    ".bbb........bbb.",
    "..b..........b..",
]


SACOCHE = [
    "................",
    "......oooo......",
    ".....o....o.....",
    "....o......o....",
    "..oooooooooooo..",
    ".obbbbbbbbbbbbo.",
    ".obdddddddddbbo.",
    ".obdddddddddbbo.",
    ".obbbbbggbbbbbo.",
    ".obbbbbggbbbbbo.",
    ".obbbbbbbbbbbbo.",
    ".obsbbbbbbbbsbo.",
    ".obbbbbbbbbbbbo.",
    "..oooooooooooo..",
    "................",
    "................",
]


def faire(A):
    d = os.path.join(A, 'textures/items')
    os.makedirs(d, exist_ok=True)
    dessin(CAGE, BASE, os.path.join(d, 'cage_de_capture.png'))
    dessin(PLEINE, BASE, os.path.join(d, 'cage_de_capture_pleine.png'))
    os_ = dict(BASE, a=(226, 216, 190), b=(150, 136, 110), c=(90, 200, 240), B=(170, 156, 128))
    braise = dict(BASE, a=(50, 44, 46), b=(255, 130, 40), c=(255, 190, 80), B=(30, 26, 28))
    dessin(OEUF, os_, os.path.join(d, 'oeuf_scorpion_os.png'))
    dessin(OEUF, braise, os.path.join(d, 'oeuf_scorpion_braise.png'))
    dessin(CHAR, {'w': (226, 216, 190), 'b': (150, 136, 110), 'R': (176, 54, 40), 'Y': (232, 214, 176)}, os.path.join(d, 'char_a_voile.png'))
    dessin(SACOCHE, {'o': (46, 32, 22), 'b': (128, 84, 48), 'd': (96, 60, 34), 'g': (220, 180, 70), 's': (200, 190, 160)},
           os.path.join(d, 'sacoche_contrebandier.png'))
