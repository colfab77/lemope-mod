"""Icone du noyau d'aptitude (16 x 16) : cristal de mana bleu-or serti de cuivre.

    python3 outils/aetheria/noyau_icone.py        (depuis la racine du depot)
"""
import os
import math
from PIL import Image
import chemins_aetheria

BLEU_C, BLEU, BLEU_S = (215, 248, 255), (90, 185, 255), (40, 90, 190)
OR, CU = (240, 196, 80), (176, 104, 56)


def icone():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            # losange (cristal)
            d = abs(x - 7.5) / 4.6 + abs(y - 7.5) / 6.6
            if d <= 1.0:
                c = BLEU_C if d < 0.3 or (x < 7.5 and y < 7.5 and d < 0.7) else BLEU if x < 8 else BLEU_S
                px[x, y] = c + (255,)
    # monture de cuivre et d'or a la ceinture du cristal
    for x in range(3, 13):
        if px[x, 8][3]:
            px[x, 8] = (OR if x % 3 else CU) + (255,)
    for (x, y) in ((7, 0), (8, 15), (2, 8), (13, 8)):
        px[x, y] = OR + (255,)
    return im


if __name__ == '__main__':
    f = os.path.join(chemins_aetheria.ASSETS, 'textures/items/noyau_aptitude.png')
    icone().save(f)
    icone().resize((256, 256), Image.NEAREST).save('/tmp/noyau.png')
    print('->', f)
