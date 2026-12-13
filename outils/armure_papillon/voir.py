"""Planche de l'armure papillon (vues, ailes en vol, icones), avec l'ancienne armure si fournie.

Usage : python3 outils/armure_papillon/voir.py <sortie.png> [image_avant.png]
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import apercus as A  # noqa: E402
from rendu import render  # noqa: E402
import importlib.util as iu  # noqa: E402

sp = iu.spec_from_file_location('armure_papillon_fab', os.path.join(ICI, 'fabriquer.py'))
F = iu.module_from_spec(sp)
sp.loader.exec_module(F)


def main(sortie, avant=None):
    m, tout, pos, img = F.construire()
    gris = np.full((4, 4, 4), [70, 66, 78, 255], np.uint8)
    W, H = 300, 420
    vues = [(0, 8, 0.0, 'face'), (35, 8, 0.0, 'trois quarts'), (150, 14, 0.0, 'dos'), (180, 6, 0.0, 'de dos'),
            (200, 25, 0.5, 'ailes en vol')]
    haut = 0
    if avant:
        av = Image.open(avant).convert('RGB')
        haut = av.size[1] + 40
    out = Image.new('RGB', (W * len(vues), haut + H + 230), (18, 16, 24))
    d = ImageDraw.Draw(out)
    if avant:
        d.text((10, 6), 'Avant', fill=(255, 220, 160), font=A.police(24))
        out.paste(av, (0, 40))
    d.text((10, haut + 6), 'Après : armure du papillon', fill=(255, 220, 160), font=A.police(24))
    for k, (yaw, pit, bat, nom) in enumerate(vues):
        q = F.quads(tout, pos, 0, battement=bat) + A.mannequin(1)
        r, _ = render(q, [img, gris], (W, H), yaw, pit, bg=A.fond_clair(W, H))
        out.paste(r, (k * W, haut + 40))
        d.text((k * W + 10, haut + 40 + H - 24), nom, fill=(200, 190, 215), font=A.police(15))
    y = haut + H + 60
    d.text((10, y), 'Icônes dans l\'inventaire', fill=(255, 220, 160), font=A.police(18))
    for k, (nom, lignes) in enumerate(F.ICONES.items()):
        case = Image.new('RGBA', (100, 100), (139, 139, 139, 255))
        case.alpha_composite(F.icone(lignes).resize((96, 96), Image.NEAREST), (2, 2))
        out.paste(case.convert('RGB'), (20 + k * 120, y + 34))
    t = Image.fromarray(img)
    fond = Image.new('RGBA', t.size, (44, 40, 52, 255))
    fond.alpha_composite(t)
    fond = fond.resize((t.size[0] * 2 // 2 * 1, t.size[1]), Image.NEAREST)
    out.paste(fond.convert('RGB').resize((300, 150), Image.NEAREST), (W * len(vues) - 320, y + 10))
    out.save(sortie)


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else '/tmp/armure_papillon/planche.png',
         sys.argv[2] if len(sys.argv) > 2 else None)
    print('ok')
