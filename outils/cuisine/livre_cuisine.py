"""Icone du Livre de cuisine (meme forme que le Guide de Lemope, couverture orange, cuillere et fourchette).
Ecrit textures/items/livre_cuisine.png et models/item/livre_cuisine.json.
Usage : python3 outils/cuisine/livre_cuisine.py  (depuis la racine)"""
import json
import os
from PIL import Image

A = 'src/main/resources/assets/lemopemodv2'
# . vide, # contour, c couverture, h haut de couverture (clair), p pages, s ombre des pages, f couverts (clair), o couverts (ombre)
DESSIN = [
    '................',
    '...##########...',
    '..#hhhhhhhhhh#..',
    '..#hccccccccc#p.',
    '..#hcfcfccfcc#p.',
    '..#hcfcfcfffc#p.',
    '..#hcfffcfffc#p.',
    '..#hccocccocc#p.',
    '..#hccfcccfcc#p.',
    '..#hccfcccfcc#p.',
    '..#hccocccocc#p.',
    '..#hcccccccccc#s',
    '..#hccccccccc#s.',
    '..###########s..',
    '...ssssssssss...',
    '................',
]
COUL = {'#': (40, 18, 14), 'h': (214, 128, 58), 'c': (176, 92, 36), 'p': (236, 222, 186), 's': (200, 184, 150),
        'f': (242, 232, 214), 'o': (176, 160, 140)}


def main():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, ligne in enumerate(DESSIN):
        for x, ch in enumerate(ligne):
            if ch in COUL:
                im.putpixel((x, y), COUL[ch] + (255,))
    os.makedirs(A + '/textures/items', exist_ok=True)
    im.save(A + '/textures/items/livre_cuisine.png')
    with open(A + '/models/item/livre_cuisine.json', 'w', encoding='utf-8') as f:
        json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/livre_cuisine'}}, f, indent=2)
        f.write('\n')


if __name__ == '__main__':
    main()
