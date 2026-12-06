"""Planches d'apercu du peuple des Flamboyants.

    python3 outils/flamboyants/voir.py DOSSIER [troupe] [vues:CASTE] [plumages:CASTE] [anim:CASTE/NOM]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_flamboyants as MV
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import oiseau

FOND = (52, 40, 44)
TXT = (255, 214, 160)


def peint(caste, i=0):
    m = oiseau.build(caste)
    W, H, pl = dense2.pack(m)
    MV.variante(oiseau.PLUMAGES[caste][i])
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None, cacher=()):
    ids = {id(c) for b in cacher for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def titre(im, s, taille=22):
    ImageDraw.Draw(im).text((16, 12), s, fill=TXT, font=police(taille))


def troupe(dossier, nom, castes, yaw=30, pitch=-6, larg=560, haut=900):
    Q, T, G = [], [], []
    for r in castes:
        m, img, gl = peint(r)
        Q.append(quads(m)), T.append(img), G.append(gl)
    V = view_matrix(yaw, pitch)
    Pp = np.array([v for q in Q for qq in q for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (larg * len(castes), haut), FOND)
    for i, r in enumerate(castes):
        im = render(Q[i], [T[i]], (larg, haut), yaw, pitch, glow_textures=[G[i]], fit=fit, bg=FOND)[0]
        titre(im, oiseau.CASTES[r][5], 20)
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def vues(dossier, caste):
    m, img, gl = peint(caste)
    q = quads(m)
    o = Image.new('RGB', (640 * 4, 860), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 210, -12))):
        im = render(q, [img], (640, 860), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (oiseau.CASTES[caste][5], n), 20)
        o.paste(im, (i * 640, 0))
    f = os.path.join(dossier, caste + '_vues.png')
    o.save(f)
    print('->', f)


def plumages(dossier, caste):
    liste = oiseau.PLUMAGES[caste]
    o = Image.new('RGB', (560 * len(liste), 860), FOND)
    for i, p in enumerate(liste):
        m, img, gl = peint(caste, i)
        im = render(quads(m), [img], (560, 860), 30, -6, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (oiseau.CASTES[caste][5].split(' (')[0], p['nom']), 20)
        o.paste(im, (i * 560, 0))
    f = os.path.join(dossier, caste + '_plumages.png')
    o.save(f)
    print('->', f)


def anim(dossier, caste, nom, n=6, yaws=((70, -6), (25, -8))):
    import anims
    import importlib.util
    spec = importlib.util.spec_from_file_location('fabriquer_flamboyants', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'fabriquer.py'))
    fab = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(fab)
    A = fab.animations()
    m, img, gl = peint(caste)
    L = A[nom]['animation_length']
    o = Image.new('RGB', (420 * n, 600 * len(yaws)), FOND)
    for row, (yaw, pitch) in enumerate(yaws):
        for k in range(n):
            t = L * k / (n - 1) * 0.999 if n > 1 else 0
            q = quads(m, anims.pose(A[nom], t))
            im = render(q, [img], (420, 600), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
            titre(im, '%s t=%.2f' % (nom, t), 18)
            o.paste(im, (k * 420, row * 600))
    f = os.path.join(dossier, '%s_%s.png' % (caste, nom))
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['troupe']
    for w in what:
        if w == 'troupe':
            troupe(d, 'troupe_flamboyante', oiseau.CLASSES)
        if w.startswith('vues:'):
            vues(d, w[5:])
        if w.startswith('plumages:'):
            plumages(d, w[9:])
        if w.startswith('anim:'):
            c_, _, n_ = w[5:].partition('/')
            anim(d, c_, n_)
