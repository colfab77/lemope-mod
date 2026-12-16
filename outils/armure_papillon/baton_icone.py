"""Icone 16x16 du baton papillon (objet tenu en main), aux couleurs de l'armure papillon.

Usage : python3 outils/armure_papillon/baton_icone.py
"""
import os
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
SORTIE = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2/textures/items/baton_papillon.png')

# baton en diagonale (bas gauche -> haut droite), papillon pose au sommet
BATON = [
    "....kk....kk....",
    "...kVvk..kvVk...",
    "..kVvvVkkVvvVk..",
    "..kvAvvkkvvAvk..",
    "..kVvvVgGVvvVk..",
    "...kVVkGgkVVk...",
    "....kkvkOkvkk...",
    "...kvAvOokAvk...",
    "....kVkOk.kVk...",
    ".....kOk...k....",
    "....kcOk........",
    "...kcck.........",
    "..kOck..........",
    ".kcck...........",
    "kcck............",
    "kk..............",
]
C = {
    'k': (16, 12, 28),      # contour (bord des ailes)
    'V': (60, 110, 220),    # aile, milieu
    'v': (96, 206, 246),    # aile, vif
    'A': (236, 240, 255),   # tache claire de l'aile
    'g': (96, 236, 228),    # gemme
    'G': (44, 150, 186),    # gemme, ombre
    'O': (226, 186, 92),    # or
    'o': (150, 108, 46),    # or sombre
    'c': (92, 66, 168),     # bois de chitine
}


def fabriquer():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, ligne in enumerate(BATON):
        assert len(ligne) == 16, (y, len(ligne))
        for x, ch in enumerate(ligne):
            if ch in C:
                im.putpixel((x, y), C[ch] + (255,))
    im.save(os.path.normpath(SORTIE))
    return im


if __name__ == '__main__':
    fabriquer().resize((256, 256), Image.NEAREST).save('/tmp/baton_papillon_apercu.png')
    print('ecrit', os.path.normpath(SORTIE))
