"""Icones 16x16 de l'orbe des liens (vide et habitee) : une sphere de verre sur un socle d'or, avec une laisse enroulee.
Et le sac des liens : une bourse de cuir fermee par un cordon, une orbe en fermoir.
Usage : python3 outils/familiers/fabriquer.py  (depuis la racine du depot)"""
import math, os
from PIL import Image

SORTIE = 'src/main/resources/assets/lemopemodv2/textures/items'
CX, CY, R = 7.5, 6.5, 5.6


def orbe(pleine):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - CX, y - CY
            d = math.hypot(dx, dy)
            if d > R + 0.5:
                continue
            if d > R - 0.7:  # contour du verre
                px[x, y] = (40, 70, 96, 255)
                continue
            t = d / R
            if pleine:
                # tourbillon d'ame : cyan au coeur, violet au bord, spirale plus claire
                a = math.atan2(dy, dx)
                spi = 0.5 + 0.5 * math.sin(3 * a + d * 1.6)
                r = int(70 + 90 * t + 40 * spi)
                g = int(200 - 120 * t + 30 * spi)
                b = int(235 - 20 * t)
                px[x, y] = (min(r, 255), max(g, 0), b, 255)
            else:
                # verre vide, bleu pale, plus sombre vers le bord
                v = int(205 - 70 * t)
                px[x, y] = (v - 30, v, min(v + 35, 255), 200)
    # reflets
    for (x, y) in [(5, 3), (4, 4), (5, 4), (4, 5)]:
        px[x, y] = (255, 255, 255, 255)
    px[10, 9] = (235, 245, 255, 230)
    if pleine:
        for (x, y) in [(7, 6), (8, 7), (7, 7), (8, 6)]:
            px[x, y] = (240, 255, 255, 255)
    # socle d'or
    or_c, or_f, or_s = (250, 214, 92, 255), (200, 150, 40, 255), (120, 80, 24, 255)
    for x in range(4, 12):
        px[x, 12] = or_c if x < 9 else or_f
    for x in range(3, 13):
        px[x, 13] = or_f if 4 < x < 11 else or_s
    for x in range(4, 12):
        px[x, 14] = or_s
    # laisse enroulee sur le socle
    for (x, y) in [(2, 12), (2, 13), (13, 12), (13, 13), (14, 11)]:
        px[x, y] = (150, 104, 60, 255)
    return im


SAC = [
    "................",
    "......c..c......",
    ".......cc.......",
    ".....oaoaoao....",
    "......oaaao.....",
    ".....obbbbbo....",
    "....obbbbbbbo...",
    "...obbbhbbbbbo..",
    "...obbhbbGGbbo..",
    "..obbbbbGQQGbbo.",
    "..obbbbbGQQGbbo.",
    "..obbbbbbGGbbbo.",
    "..obdbbbbbbbbdo.",
    "...oddbbbbbddo..",
    "....oodddddoo...",
    "................",
]
COUL_SAC = {'o': (52, 30, 18), 'b': (140, 88, 50), 'h': (178, 122, 74), 'd': (100, 60, 32), 'a': (230, 196, 120),
            'c': (210, 180, 110), 'G': (250, 214, 92), 'Q': (130, 210, 240)}


def sac():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, ligne in enumerate(SAC):
        for x, ch in enumerate(ligne):
            if ch in COUL_SAC:
                im.putpixel((x, y), COUL_SAC[ch] + (255,))
    return im


if __name__ == '__main__':
    os.makedirs(SORTIE, exist_ok=True)
    orbe(False).save(os.path.join(SORTIE, 'orbe_des_liens.png'))
    orbe(True).save(os.path.join(SORTIE, 'orbe_des_liens_pleine.png'))
    sac().save(os.path.join(SORTIE, 'sac_des_liens.png'))
    print('ok')
