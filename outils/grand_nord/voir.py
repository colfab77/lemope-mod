"""Planches d'apercu des betes du Grand Nord : python3 outils/grand_nord/voir.py DOSSIER [nom...]"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import nord  # noqa: F401
import matieres_nord as MN
import dense2
import texture
import geo
from rendu import render
from apercus import police

FOND = (56, 62, 74)


def peint(m, robe):
    W, H, pl = dense2.pack(m, D=2)
    MN.variante(robe)
    return texture.paint(m, W, H, pl)


def planche(dossier, nom, entrees, larg=520, haut=520):
    """entrees : [(titre, modele, robe, pose, yaw, pitch)] ; toutes a la meme echelle."""
    rendus = []
    for t, m, robe, pose, yaw, pitch in entrees:
        img, gl = peint(m, robe)
        rendus.append((t, [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)], img, gl, yaw, pitch))
    o = Image.new('RGB', (larg * len(rendus), haut), FOND)
    for i, (t, q, img, gl, yaw, pitch) in enumerate(rendus):
        im = render(q, [img], (larg, haut), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
        ImageDraw.Draw(im).text((14, 10), t, fill=(220, 230, 245), font=police(20))
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def planche2(dossier, nom, entrees, larg=420, haut=460):
    """Comme planche, mais entrees : [(titre, modele, fonction de teinte, pose, yaw, pitch)]."""
    o = Image.new('RGB', (larg * len(entrees), haut), FOND)
    for i, (t, m, tein, pose, yaw, pitch) in enumerate(entrees):
        W, H, pl = dense2.pack(m, D=2)
        tein()
        img, gl = texture.paint(m, W, H, pl)
        q = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]
        im = render(q, [img], (larg, haut), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
        ImageDraw.Draw(im).text((14, 10), t, fill=(220, 230, 245), font=police(20))
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)
