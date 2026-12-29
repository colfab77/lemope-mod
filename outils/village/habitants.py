"""Les habits du modele provisoire des habitants (BipedModel, 64 x 32) : une robe, une capuche et deux yeux clairs dans l'ombre.

    python3 outils/village/habitants.py      (depuis la racine)
"""
import os
import random

from PIL import Image

SORTIE = 'src/main/resources/assets/lemopemodv2/textures/entities/village/'
# robe, capuche, bordure, peau
HABITS = [((92, 116, 84), (66, 86, 62), (196, 170, 104), (196, 176, 158)), ((120, 74, 62), (90, 52, 46), (214, 184, 120), (176, 152, 140)),
          ((74, 92, 126), (52, 66, 96), (190, 196, 204), (206, 190, 176)), ((136, 112, 66), (104, 84, 48), (92, 62, 40), (168, 146, 130)),
          ((104, 80, 118), (76, 58, 90), (206, 180, 128), (190, 174, 166)), ((110, 104, 98), (78, 74, 70), (168, 92, 62), (204, 184, 164))]


def boite(im, u, v, l, h, p, couleur, r, bordure=None):
    """Les faces d'un cube du modele : dessus et dessous, puis les quatre cotes."""
    def pose(x, y, c):
        b = r.randint(-7, 7)
        im.putpixel((x, y), tuple(max(0, min(255, k + b)) for k in c) + (255,))
    for x in range(u + p, u + p + 2 * l):
        for y in range(v, v + p):
            pose(x, y, couleur)
    for x in range(u, u + 2 * (l + p)):
        for y in range(v + p, v + p + h):
            pose(x, y, bordure if bordure and y == v + p + h - 1 else couleur)


def main():
    os.makedirs(SORTIE, exist_ok=True)
    for i, (robe, capuche, bord, peau) in enumerate(HABITS):
        r = random.Random(40 + i)
        im = Image.new('RGBA', (64, 32))
        boite(im, 0, 0, 8, 8, 8, peau, r)
        ombre = tuple(int(k * 0.5) for k in peau)
        for y in range(8, 16):  # le visage : ombre sous la capuche, deux yeux clairs
            for x in range(8, 16):
                c = ombre if y < 11 or x in (8, 15) else peau
                im.putpixel((x, y), c + (255,))
        for x in (10, 13):
            im.putpixel((x, 12), (232, 244, 255, 255))
        boite(im, 32, 0, 8, 8, 8, capuche, r, bord)
        for y in range(9, 16):  # la capuche est ouverte devant
            for x in range(41, 47):
                im.putpixel((x, y), (0, 0, 0, 0))
        for x in range(48, 56):  # et dessous
            for y in range(0, 8):
                im.putpixel((x, y), (0, 0, 0, 0))
        boite(im, 16, 16, 8, 12, 4, robe, r)
        for x in range(16, 40):
            im.putpixel((x, 28), bord + (255,))  # la ceinture
        for y in range(20, 32):
            im.putpixel((23, y), tuple(int(k * 0.8) for k in robe) + (255,))
        boite(im, 40, 16, 4, 12, 4, robe, r)
        for x in range(40, 56):
            im.putpixel((x, 28), bord + (255,))
            for y in (29, 30, 31):
                im.putpixel((x, y), peau + (255,))
        boite(im, 0, 16, 4, 12, 4, tuple(int(k * 0.72) for k in robe), r)
        for x in range(0, 16):
            for y in (29, 30, 31):
                im.putpixel((x, y), (64, 46, 34, 255))
        im.save(SORTIE + 'habitant_%d.png' % i)


if __name__ == '__main__':
    main()
