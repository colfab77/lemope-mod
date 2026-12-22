"""Icones 16x16 : l'oeuf de la Matriarche et les coeurs de golem (pierre, sable)."""
import json
import os
from PIL import Image

OEUF = ["................", "......kkkk......", "....kkddddkk....", "...kddmmddddk...", "...kdmmsdddok...", "..kddmsddodddk..",
        "..kdmmddvvdddk..", "..kdsddvLLvddk..", "..kdddovLLvdok..", "..kddddvvvdddk..", "..koddddvddddk..", "...kddoddddok...",
        "...kwddddddwk...", "..kwwwkkkkwwwk..", "...kkw.kk.wkk...", "................"]
COEUR = ["................", ".....kkkkk......", "...kkccccckk....", "..kccmmccssck...", "..kcmmgccssck...", ".kccmgLgcsssck..", ".kccgLWLgcssck..",
         ".kcggLWWLggsck..", ".kccgLWLgcssck..", ".ksccgLgcccsk...", "..ksccgccvssk...", "..kssscccvvsk...", "...kksssvvkk....", ".....kkkkk......",
         "................", "................"]
PALETTES = {
    'oeuf_matriarche': (OEUF, {'k': (20, 16, 28), 'd': (52, 44, 66), 'm': (92, 80, 112), 's': (134, 120, 156), 'o': (34, 28, 46), 'v': (170, 70, 230),
                               'L': (240, 190, 255), 'w': (222, 220, 230)}),
    'coeur_golem': (COEUR, {'k': (34, 38, 42), 'c': (128, 132, 134), 'm': (164, 166, 164), 's': (88, 92, 98), 'g': (60, 190, 120), 'L': (130, 255, 180),
                            'W': (232, 255, 240), 'v': (92, 128, 58)}),
    'coeur_golem_sable': (COEUR, {'k': (66, 46, 28), 'c': (206, 172, 112), 'm': (232, 206, 150), 's': (164, 124, 76), 'g': (232, 126, 40), 'L': (255, 190, 80),
                                  'W': (255, 244, 206), 'v': (52, 120, 132)}),
}


def fabriquer(assets):
    for nom, (lignes, pal) in PALETTES.items():
        im = Image.new('RGBA', (16, 16))
        for y, l in enumerate(lignes):
            for x, c in enumerate(l):
                if c != '.':
                    im.putpixel((x, y), pal[c] + (255,))
        im.save(os.path.join(assets, 'textures/items', nom + '.png'), optimize=True)
        with open(os.path.join(assets, 'models/item', nom + '.json'), 'w') as fh:
            json.dump({'parent': 'item/generated', 'textures': {'layer0': 'lemopemodv2:items/' + nom}}, fh, indent=2)
