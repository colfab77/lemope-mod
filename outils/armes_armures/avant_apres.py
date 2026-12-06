"""Planche avant / apres pour les armes repeintes (lot 1)."""
import sys
import numpy as np
from PIL import Image, ImageDraw
import apercus as A
from rendu import render
import lot1_armes as L

NOMS = {'epeesqueletique': 'Épée Squelettique', 'epeesquelettique_4': 'Charognarde', 'hachesquelettique': 'Hache Mortuaire',
        'lancesquelettique': 'Galop macabre', 'lamedoublefauxnecromancie': 'Les Jumelles Trancheuses'}


def planche(nouvelles, sortie, avant=True):
    cartes = []
    for item, img in nouvelles.items():
        q0, i0 = A.modele_json('item/' + item)
        q1, i1 = A.modele_json('item/' + item, img)
        v = A.meilleure_vue(q1)
        W, H = 1100, 470
        out = Image.new('RGB', (W, H), (18, 16, 24))
        x = 0
        if avant:
            a, _ = render(q0, i0, (300, 420), v[0], v[1], bg=A.fond_clair(300, 420))
            out.paste(a, (0, 48)); x = 310
        b, _ = render(q1, i1, (420, 420), v[0], v[1], bg=A.fond_clair(420, 420))
        c, _ = render(q1, i1, (360, 420), v[0] + 40, v[1] + 18, bg=A.fond_clair(360, 420))
        out.paste(b, (x, 48)); out.paste(c, (x + 420, 48))
        d = ImageDraw.Draw(out)
        d.text((10, 8), NOMS[item], fill=(255, 220, 160), font=A.police(26))
        if avant:
            d.text((10, 448), 'avant', fill=(190, 180, 200), font=A.police(16))
            d.text((320, 448), 'après', fill=(190, 180, 200), font=A.police(16))
        cartes.append(out)
    w, h = cartes[0].size
    g = Image.new('RGB', (w, h * len(cartes)), (10, 9, 14))
    for i, c in enumerate(cartes):
        g.paste(c, (0, i * h))
    g.save(sortie)


if __name__ == '__main__':
    planche(L.fabriquer(False), sys.argv[1] if len(sys.argv) > 1 else '/tmp/lot1_avant_apres.png')
