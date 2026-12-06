"""Planches d'apercu du peuple des nains.

    python3 outils/nains/voir.py DOSSIER [clan] [face] [vues:RANG] [pelages:RANG] [anim:RANG/NOM]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import outils_nains  # noqa: F401
import matieres_nains as MN
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import nain

FOND = (46, 44, 50)
TXT = (236, 200, 140)
dense2.FIN.update({'n_rune': 4, 'n_eye': 6, 'n_gold': 3, 'n_beard': 3, 'n_braid': 3})


def peint(rang, pelage=None):
    m = nain.build(rang)
    W, H, pl = dense2.pack(m)
    MN.variante(pelage or MN.ORDRE[0])
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def clan(dossier, nom='nains_clan', yaw=30, pitch=-6, larg=440, haut=640, pelages=None):
    rangs = nain.CLASSES
    Q, T, G = [], [], []
    for i, r in enumerate(rangs):
        m, img, gl = peint(r, (pelages or MN.ORDRE)[i % 4])
        Q.append(quads(m)), T.append(img), G.append(gl)
    V = view_matrix(yaw, pitch)
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(rangs), haut), FOND)
    for i, r in enumerate(rangs):
        im = render(Q[i], [T[i]], (larg, haut), yaw, pitch, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, nain.RANGS[r][4])
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def vues(dossier, rang):
    m, img, gl = peint(rang)
    q = quads(m)
    o = Image.new('RGB', (560 * 4, 760), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))):
        im = render(q, [img], (560, 760), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (nain.RANGS[rang][4], n))
        o.paste(im, (i * 560, 0))
    f = os.path.join(dossier, 'nain_%s_vues.png' % rang)
    o.save(f)
    print('->', f)


def pelages(dossier, rang):
    o = Image.new('RGB', (480 * 4, 700), FOND)
    for i, p in enumerate(MN.ORDRE):
        m, img, gl = peint(rang, p)
        im = render(quads(m), [img], (480, 700), 25, -6, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (nain.RANGS[rang][4], p))
        o.paste(im, (i * 480, 0))
    f = os.path.join(dossier, 'nain_%s_pelages.png' % rang)
    o.save(f)
    print('->', f)


def anim(dossier, rang, nom, n=5):
    import anims
    import anim_nain
    A = anim_nain.nettoyer(anim_nain.build(), {b.name for b in nain.build(rang).bones})
    m, img, gl = peint(rang)
    L = A[nom]['animation_length']
    o = Image.new('RGB', (380 * n, 520 * 2), FOND)
    for row, (yaw, pitch) in enumerate(((70, -6), (25, -8))):
        for kk in range(n):
            t = L * kk / (n - 1) * 0.999
            im = render(quads(m, anims.pose(A[nom], t)), [img], (380, 520), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
            titre(im, '%s t=%.2f' % (nom, t), 16)
            o.paste(im, (kk * 380, row * 520))
    f = os.path.join(dossier, 'nain_%s_%s.png' % (rang, nom))
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['clan']
    if 'clan' in what:
        clan(d)
    if 'face' in what:
        clan(d, 'nains_face', yaw=0, pitch=-4)
    for w in what:
        if w.startswith('vues:'):
            vues(d, w[5:])
        if w.startswith('pelages:'):
            pelages(d, w[8:])
        if w.startswith('anim:'):
            r_, _, n_ = w[5:].partition('/')
            anim(d, r_, n_)
