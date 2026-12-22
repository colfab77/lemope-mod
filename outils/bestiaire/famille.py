"""Toutes les creatures a la meme echelle, a cote d'un joueur : python3 outils/bestiaire/famille.py DOSSIER"""
import math
import multiprocessing
import os
import sys
import numpy as np
from PIL import ImageDraw
from formes_bestiaire import Atelier, P
import dense2
import geo
import peintre
import araignee
import decharne
import fenrir
import flakes
import golem
import hippocampe
import taureau
from rendu import render
from apercus import police
from voir import FOND


def joueur():
    a = Atelier('joueur')
    a.os('root', None, [0, 0, 0])
    a.paire('root', (2, 6, 0), (4, 12, 4), 'pantalon')
    a.bloc('root', (0, 18, 0), (8, 12, 4), 'haut')
    a.paire('root', (6, 18, 0), (4, 12, 4), 'peau')
    a.bloc('root', (0, 28, 0), (8, 8, 8), 'peau')
    a.bloc('root', (0, 31, 0.3), (8.4, 2.6, 8.6), 'cheveux')
    return a.m


PJ = {'peau': ('uni', (196, 146, 114)), 'haut': ('uni', (40, 160, 160)), 'pantalon': ('uni', (62, 58, 140)), 'cheveux': ('uni', (60, 40, 28))}


def liste():
    """(nom, modele, palette, D, pose, tour, place en x, place en z)"""
    return [
        ('Taureau céleste', taureau.build(), taureau.PAL, 1, None, 34, -262, 40),
        ('Fenrir', fenrir.build(), fenrir.PAL, 1, None, 36, -128, 0),
        ('Joueur', joueur(), PJ, 1, None, 25, -62, -40),
        ('Flake', flakes.cueilleur(), flakes.PAL, 3, None, 25, -36, -40),
        ('Golem', golem.build(), golem.PIERRE, 1, None, 24, 14, 60),
        ('Hippocampe', hippocampe.build(), hippocampe.BASE, 2, None, 40, 80, -10),
        ('Le Décharné', decharne.build(), decharne.PAL, 1, decharne.GUETTE, 24, 130, 0),
        ('La Matriarche', araignee.build(), araignee.NOIRE, 1, None, -28, 222, 0),
    ]


def prepare(e):
    nom, m, pal, D, pose, tour, px, pz = e
    w, h, pl = dense2.pack(m, D=D)
    img, gl = peintre.peindre(m, w, h, pl, pal, D)
    g = math.radians(tour)
    c, s = math.cos(g), math.sin(g)
    q = [([(v[0] * c + v[2] * s + px, v[1], -v[0] * s + v[2] * c + pz) for v in vs], uv) for vs, uv, _ in geo.world_quads(m, pose)]
    return nom, px, img, gl, q


if __name__ == '__main__':
    with multiprocessing.Pool(4) as pool:
        pre = pool.map(prepare, liste(), 1)
    quads, tex, glo = [], [], []
    for i, (nom, px, img, gl, q) in enumerate(pre):
        tex.append(img)
        glo.append(gl)
        quads += [(v, uv, i) for v, uv in q]
    taille = (2400, 760)
    im, (lo, hi) = render(quads, tex, taille, 0, -5, glow_textures=glo, bg=FOND, ss=1 if '--vite' in sys.argv else 2)
    k = min(taille[0] * 0.9 / (hi[0] - lo[0]), taille[1] * 0.86 / (hi[1] - lo[1]))
    d = ImageDraw.Draw(im)
    for nom, px, _, _, q in pre:
        ys = [v[1] for vs, _ in q for v in vs]
        x = (px - (lo[0] + hi[0]) / 2) * k + taille[0] / 2
        for j, t in enumerate((nom, '%.1f blocs' % (max(ys) / 16.0))):
            f = police(20 if j == 0 else 16)
            d.text((x - d.textlength(t, font=f) / 2, taille[1] - 52 + j * 24), t, fill=(240, 226, 190), font=f)
        print(nom, 'haut %.1f' % (max(ys) / 16), 'bas %.1f px' % min(ys))
    im.save(os.path.join(sys.argv[1], 'toutes_a_l_echelle.png'))
