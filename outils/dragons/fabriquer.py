"""Fabrique les dragons legendaires : modele, textures (+ lueur), animations.

    python3 outils/dragons/fabriquer.py feu            (depuis n'importe ou)
    python3 outils/dragons/fabriquer.py feu --apercus DOSSIER
"""
import os
import sys
import importlib
import commun
import matieres
from PIL import Image
import texture
import geo
import anims
import pelages


def fabriquer(nom):
    A = commun.ASSETS
    mod = importlib.import_module(nom)
    m = mod.build()
    W, H, plist = texture.pack(m, 1024)
    img, glow = texture.paint(m, W, H, plist)
    os.makedirs(os.path.join(A, 'textures/entities/dragons'), exist_ok=True)
    Image.fromarray(img, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s.png' % mod.NOM))
    Image.fromarray(glow, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s_glow.png' % mod.NOM))
    # pelages : memes UV, couleurs differentes
    for i, (_, cibles) in enumerate(pelages.VARIANTES.get(nom, []), 1):
        pi, pg = pelages.peindre(m, W, H, plist, cibles)
        Image.fromarray(pi, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s_p%d.png' % (mod.NOM, i)))
        Image.fromarray(pg, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s_p%d_glow.png' % (mod.NOM, i)))
    # dernier pelage : la texture d'origine, plus contrastee (sans le plancher de luminosite), pour comparer en jeu
    n = len(pelages.VARIANTES.get(nom, [])) + 1
    plancher = matieres.plancher
    matieres.plancher = lambda col, P: col
    try:
        ci, cg = texture.paint(m, W, H, plist)
    finally:
        matieres.plancher = plancher
    Image.fromarray(ci, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s_p%d.png' % (mod.NOM, n)))
    Image.fromarray(cg, 'RGBA').save(os.path.join(A, 'textures/entities/dragons/%s_p%d_glow.png' % (mod.NOM, n)))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/%s.geo.json' % mod.NOM), bounds=(30, 14))
    # meme modele sans la selle (dragon sauvage ou pas selle) : GeckoLib ne sait pas cacher un os en jeu
    selle = {b.name for b in m.bones if b.name == 'selle'}
    if selle:
        while True:
            plus = {b.name for b in m.bones if b.parent in selle} - selle
            if not plus:
                break
            selle |= plus
        tous = m.bones
        m.bones = [b for b in tous if b.name not in selle]
        try:
            geo.export_geo(m, W, H, os.path.join(A, 'geo/%s_sauvage.geo.json' % mod.NOM), bounds=(30, 14))
        finally:
            m.bones = tous
    anims.export(importlib.import_module('anim_' + nom).build(), os.path.join(A, 'animations/%s.animation.json' % mod.NOM))
    print('%s : %d os, %d cubes, texture %dx%d' % (mod.NOM, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H))
    return m, img, glow


if __name__ == '__main__':
    fabriquer(sys.argv[1])
