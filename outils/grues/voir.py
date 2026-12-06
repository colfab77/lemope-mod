"""Planches d'apercu du peuple des Grues de lumiere.

    python3 outils/grues/voir.py DOSSIER [peuple] [face] [vues:RANG] [plumages:RANG] [attaque:RANG/anim]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_grues as MG
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import grue

FOND = (58, 62, 74)
TXT = (240, 220, 170)
FIN = {'p_remige': 4, 'p_aigrette': 4, 'p_soie': 3, 'p_oeil': 4, 'p_couverte': 3, 'c_gem': 3}
dense2.FIN.update(FIN)


def peint(rang, plumage='neige'):
    m = grue.build(rang)
    W, H, pl = dense2.pack(m)
    grue.palette(rang, plumage)
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None, cacher=()):
    ids = {id(c) for b in cacher for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def peuple(dossier, nom, rangs, yaw=30, pitch=-6, larg=460, haut=900):
    Q, T, G = [], [], []
    for r in rangs:
        m, img, gl = peint(r)
        Q.append(quads(m)), T.append(img), G.append(gl)
    V = view_matrix(yaw, pitch)
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(rangs), haut), FOND)
    for i, r in enumerate(rangs):
        im = render(Q[i], [T[i]], (larg, haut), yaw, pitch, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, grue.RANGS[r][3], 18)
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def vues(dossier, rang):
    m, img, gl = peint(rang)
    q = quads(m)
    o = Image.new('RGB', (560 * 4, 900), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))):
        im = render(q, [img], (560, 900), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (grue.RANGS[rang][3], n), 18)
        o.paste(im, (i * 560, 0))
    f = os.path.join(dossier, rang + '_vues.png')
    o.save(f)
    print('->', f)


def plumages(dossier, rang):
    o = Image.new('RGB', (460 * 4, 900), FOND)
    for i, p in enumerate(MG.PLUMAGES):
        m, img, gl = peint(rang, p)
        im = render(quads(m), [img], (460, 900), 30, -6, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (grue.RANGS[rang][3].split(' (')[0], p), 18)
        o.paste(im, (i * 460, 0))
    f = os.path.join(dossier, rang + '_plumages.png')
    o.save(f)
    print('->', f)


def attaque(dossier, rang, nom=None, n=5):
    import anims
    import fabriquer
    A = fabriquer.animations()
    nom = nom or fabriquer.ANIM_ATTAQUE.get(rang, 'attack')
    m, img, gl = peint(rang)
    L = A[nom]['animation_length']
    o = Image.new('RGB', (400 * n, 600 * 2), FOND)
    for row, (yaw, pitch) in enumerate(((70, -6), (25, -8))):
        for k in range(n):
            t = L * k / (n - 1) * 0.999
            cach = [b_ for b_, ch in A[nom]['bones'].items() if 'scale' in ch and ch['scale']['0.00']['vector'][0] < 0.01]
            q = quads(m, anims.pose(A[nom], t), cacher=cach)
            im = render(q, [img], (400, 600), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
            titre(im, '%s t=%.2f' % (nom, t), 16)
            o.paste(im, (k * 400, row * 600))
    f = os.path.join(dossier, '%s_%s.png' % (rang, nom))
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['peuple']
    if 'peuple' in what:
        peuple(d, 'grues_peuple', grue.CLASSES)
    if 'face' in what:
        peuple(d, 'grues_face', grue.CLASSES, yaw=0, pitch=-4)
    if 'profil' in what:
        peuple(d, 'grues_profil', grue.CLASSES, yaw=90, pitch=-3)
    for w in what:
        if w.startswith('vues:'):
            vues(d, w[5:])
        if w.startswith('plumages:'):
            plumages(d, w[9:])
        if w.startswith('attaque:'):
            r_, _, n_ = w[8:].partition('/')
            attaque(d, r_, n_ or None)
