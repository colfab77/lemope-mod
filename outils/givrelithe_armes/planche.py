"""Planche a montrer : python3 outils/givrelithe_armes/planche.py SORTIE.png"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
import armes  # noqa: E402
import voir  # noqa: E402
from rendu import render  # noqa: E402
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
import apercus as A  # noqa: E402

FOND, TITRE, TEXTE = voir.FOND, (240, 206, 130), (210, 208, 220)
GRIS_CLAIR = np.full((4, 4, 4), [128, 124, 138, 255], np.uint8)


def tourner(q, R, T=(0, 0, 0)):
    return [([tuple(R @ np.array(v, float) + np.array(T, float)) for v in vs], uv, t) for vs, uv, t in q]


def ancien(nom, haut):
    q, im = A.modele_json('item/givrelithethinks_' + nom)
    if q is None:
        q, im = A.icone_plate(os.path.join(A.ASSETS, 'textures/items/givrelithe_%s.png' % nom))
        q = [([(v[0], v[1], v[2]) for v in vs], uv, t) for vs, uv, t in q]
        return render(q, im, (170, haut), 0, 0, bg=FOND)[0]
    q = [([(v[0], -v[2], v[1]) for v in vs], uv, t) for vs, uv, t in q]
    return render(q, im, (170, haut), 0, 0, bg=FOND)[0]


def porteur(nom, taille):
    """Un joueur (silhouette grise), l'arme dans la main droite, a la vraie taille du jeu."""
    m = armes.TOUTES[nom][1]()
    img, gl = voir.peint(m, 4)
    # l'arme : +Y vers l'avant et un peu vers le haut, le tranchant vers le bas
    R = A.rx(math.radians(-62))
    q = [(v, uv, 0) for v, uv, _ in tourner(voir.quads(m), R, (6, 13, -1.5))]
    q += A.mannequin(1)
    fit = (np.array([-18.0, -2, 0]), np.array([18.0, 34, 0]))
    return render(q, [img, GRIS_CLAIR], taille, -62, 6, glow_textures=[gl, None], bg=FOND, fit=fit)[0]


def main(sortie):
    L, H = 530, 640
    out = Image.new('RGB', (5 * L, 70 + H + 700), FOND)
    d = ImageDraw.Draw(out)
    d.text((16, 14), 'Épée et outils de givrelithe', fill=TITRE, font=A.police(32))
    for k, (nom, (titre, f)) in enumerate(armes.TOUTES.items()):
        x = k * L
        m = f()
        img, gl = voir.peint(m, 4)
        q = voir.quads(m)
        # la meme echelle pour les cinq
        for i, (yaw, w) in enumerate(((90, 320), (40, 205))):
            l2, h2 = voir.cadre([q], yaw, -3)
            cx, demi = (l2[0] + h2[0]) / 2, 16.2
            fit = (np.array([cx - 0.1, 7.5 - demi, 0]), np.array([cx + 0.1, 7.5 + demi, 0]))
            out.paste(render(q, [img], (w, H), yaw, -3, glow_textures=[gl], bg=FOND, fit=fit)[0], (x + (0 if i == 0 else 320), 100))
        d.text((x + 16, 66), titre, fill=TITRE, font=A.police(24))
        y = 100 + H
        out.paste(ancien(nom, 250), (x + 150, y + 30))
        d.text((x + 16, y + 10), 'Avant', fill=TEXTE, font=A.police(18))
    y = 100 + H + 300
    for k, nom in enumerate(armes.TOUTES):
        out.paste(porteur(nom, (L, 370)), (k * L, y))
    d.text((16, y - 6), 'À la vraie taille, dans la main d\'un joueur', fill=TITRE, font=A.police(22))
    out.save(sortie)


if __name__ == '__main__':
    main(sys.argv[1])
