"""Icone de l'armure de dame de cuivre d'Aetheria (16 x 16) : cuirasse de cuivre, epaulieres, filets d'or,
coeur de mana bleu au centre.

    python3 outils/aetheria/armure_icone.py        (depuis la racine du depot)
"""
import os
from PIL import Image
import chemins_aetheria

CU_C, CU, CU_S, CU_N = (236, 160, 104), (200, 118, 64), (142, 74, 38), (84, 42, 22)
OR, OR_C = (232, 190, 84), (255, 234, 150)
MANA, MANA_C = (90, 180, 255), (210, 245, 255)

# silhouette : '#' cuivre, 'o' or, 'm' mana ; les ombres sont calculees
FORME = [
    "................",
    "..###......###..",
    ".#####....#####.",
    ".######oo######.",
    ".##o##o##o##o##.",
    "..#.########.#..",
    "....###mm###....",
    "....##mmmm##....",
    "....###mm###....",
    "....########....",
    "....#o####o#....",
    ".....######.....",
    ".....#oooo#.....",
    "....##.##.##....",
    "....##.##.##....",
    "................",
]


def icone():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    def plein(x, y):
        return 0 <= x < 16 and 0 <= y < 16 and FORME[y][x] != '.'
    for y in range(16):
        for x in range(16):
            ch = FORME[y][x]
            if ch == '.':
                continue
            if ch == 'o':
                c = OR_C if not plein(x, y - 1) or x < 8 else OR
            elif ch == 'm':
                c = MANA_C if (x, y) in ((7, 7), (7, 6)) else MANA
            else:
                bord_haut = not plein(x, y - 1)
                bord_droit = not plein(x + 1, y)
                bord_bas = not plein(x, y + 1)
                if bord_haut or (not plein(x - 1, y) and y < 9):
                    c = CU_C
                elif bord_bas or bord_droit:
                    c = CU_N
                elif x >= 9:
                    c = CU_S
                else:
                    c = CU
            px[x, y] = c + (255,)
    return im


if __name__ == '__main__':
    A = chemins_aetheria.ASSETS
    f = os.path.join(A, 'textures/items/armure_dame_cuivre.png')
    icone().save(f)
    print('->', f)
    icone().resize((256, 256), Image.NEAREST).save('/tmp/armure_icone.png')
