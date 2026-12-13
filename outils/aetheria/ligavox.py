"""Icone du collier Ligavox (16 x 16) : anneau d'or tresse, plaquettes de cuivre, pierre de mana bleue.

    python3 outils/aetheria/ligavox.py        (depuis la racine du depot)
"""
import os
import math
from PIL import Image
import chemins_aetheria

OR, OR_C, OR_S = (240, 200, 92), (255, 236, 150), (150, 104, 40)
CUIVRE, CUIVRE_S = (196, 116, 64), (120, 64, 36)
MANA, MANA_C = (90, 180, 255), (210, 245, 255)


def icone():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    cx, cy = 7.5, 7.0
    for y in range(16):
        for x in range(16):
            # ellipse (collier vu un peu de dessus)
            dx, dy = (x - cx) / 6.2, (y - cy) / 5.0
            r = math.sqrt(dx * dx + dy * dy)
            if 0.72 <= r <= 1.0:
                an = math.atan2(dy, dx)
                tresse = (int((an + math.pi) / (2 * math.pi) * 18) % 2) == 0
                c = OR_C if dy < -0.3 and tresse else OR if tresse else OR_S
                px[x, y] = c + (255,)
    # plaquettes de cuivre sur les cotes
    for (x, y) in ((2, 9), (13, 9), (3, 10), (12, 10)):
        px[x, y] = CUIVRE + (255,)
    for (x, y) in ((2, 10), (13, 10)):
        px[x, y] = CUIVRE_S + (255,)
    # pendentif : monture d'or et pierre de mana
    for (x, y) in ((6, 11), (7, 11), (8, 11), (9, 11), (6, 12), (9, 12), (6, 13), (9, 13), (7, 14), (8, 14)):
        px[x, y] = OR_S + (255,)
    for (x, y) in ((7, 12), (8, 12), (7, 13), (8, 13)):
        px[x, y] = MANA + (255,)
    px[7, 12] = MANA_C + (255,)
    return im


if __name__ == '__main__':
    A = chemins_aetheria.ASSETS
    f = os.path.join(A, 'textures/items/ligavox.png')
    icone().save(f)
    print('->', f)
