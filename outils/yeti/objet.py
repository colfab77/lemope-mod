"""Texture 16x16 du Coeur du Grand Yeti : un coeur de glace lumineux. python3 outils/yeti/objet.py"""
import os
import commun
from PIL import Image

FORME = [
    "................",
    "................",
    "..aaa.....aaa...",
    ".abbba...abbba..",
    "abcccbaaabcccba.",
    "abcwcccbccccdba.",
    "abcccccccccccba.",
    "abccccccccccdba.",
    ".abccccccccdba..",
    "..abccccccdba...",
    "...abccccdba....",
    "....abccdba.....",
    ".....abdba......",
    "......aba.......",
    ".......a........",
    "................",
]
C = {'a': (30, 60, 110, 255), 'b': (70, 150, 220, 255), 'c': (150, 225, 255, 255), 'd': (90, 180, 235, 255), 'w': (255, 255, 255, 255)}
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, ligne in enumerate(FORME):
    for x, ch in enumerate(ligne):
        if ch in C:
            img.putpixel((x, y), C[ch])
# flocon au centre
for x, y in ((7, 6), (7, 7), (7, 8), (6, 7), (8, 7)):
    img.putpixel((x, y), (235, 250, 255, 255))
img.save(os.path.join(commun.ASSETS, 'textures/items/coeur_yeti.png'))
print('ok')
