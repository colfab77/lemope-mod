#!/usr/bin/env python3
"""Icônes 16x16 du bestiaire (cuir brun, empreinte de patte) et du livre de la guilde (cuir bleu, blason d'or).
Même forme que le Guide de Lemope et le livre de cuisine. Écrit textures/items/<nom>.png et models/item/<nom>.json.
Usage : python3 outils/livres/icones.py  (depuis la racine)"""
import json
from PIL import Image

A = 'src/main/resources/assets/lemopemodv2'
# . vide, # contour, c couverture, h couverture claire, p pages, s ombre des pages, f dessin clair, o dessin (ombre)
LIVRE = ['................', '...##########...', '..#hhhhhhhhhh#..'] + ['..#hccccccccc#p.'] * 8 + \
        ['..#hcccccccccc#s', '..#hccccccccc#s.', '..###########s..', '...sssssssss....', '................']
MOTIFS = {
    # posé à partir de la colonne 4, ligne 3
    'livre_bestiaire': ['.........', '..f...f..', '..f.f.f..', '....f....', '.f.....f.', '...fff...', '..fffff..', '..ffoff..'],
    'livre_guilde': ['.........', '.fffffff.', '.fffofff.', '.fooooof.', '.fffofff.', '..ffoff..', '...fff...', '....f....'],
}
COUL = {
    'livre_bestiaire': {'#': (30, 18, 10), 'h': (150, 102, 58), 'c': (108, 70, 36), 'f': (240, 222, 170), 'o': (190, 160, 104)},
    'livre_guilde': {'#': (12, 18, 36), 'h': (74, 112, 176), 'c': (42, 70, 124), 'f': (242, 200, 90), 'o': (168, 34, 46)},
}


def main():
    for nom, motif in MOTIFS.items():
        coul = dict(COUL[nom], p=(236, 222, 186), s=(200, 184, 150))
        im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        for x0, y0, dessin in ((0, 0, LIVRE), (4, 3, motif)):
            for y, ligne in enumerate(dessin):
                for x, ch in enumerate(ligne):
                    if ch in coul:
                        im.putpixel((x0 + x, y0 + y), coul[ch] + (255,))
        im.save('%s/textures/items/%s.png' % (A, nom))
        with open('%s/models/item/%s.json' % (A, nom), 'w', encoding='utf-8') as f:
            json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/' + nom}}, f, indent=2)
            f.write('\n')


if __name__ == '__main__':
    main()
