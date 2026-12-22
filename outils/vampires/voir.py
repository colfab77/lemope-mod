"""Planches d'apercu de la Cour vampire.

    python3 outils/vampires/voir.py DOSSIER [cour] [vues] [portraits] [poses]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins_vampires  # noqa: F401
import matieres_vampires as MV
import dense2
import texture
import geo
import anims
from rendu import render, view_matrix
from apercus import police
import vampire
import anim_vampire

FOND = (40, 36, 48)
TXT = (230, 190, 200)
NOMS = {'lilispera': 'Lady Lilispera', 'lyssandra': 'Lyssandra Voilesang', 'vermilia': 'Duchesse Vermilia Noctivagant',
        'sanguina': 'Sanguina, la Reine', 'mordred': 'Mordred Noir-de-Nocturn', 'ravena': 'Comtesse Ravena Mortefaille',
        'maximilien': 'Maximilien de Bloodworth', 'vladislav': 'Vladislav Sombreflamme', 'varlock': 'Varlock Coeur-de-Nuit'}
CACHES = ('arme', 'arme_g')


def peint(qui):
    m = vampire.build(qui)
    W, H, pl = dense2.pack(m)
    MV.variante(qui)
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def sauver(o, dossier, nom):
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def cour(dossier, yaw=25):
    items = []
    for q in MV.ORDRE:
        m, img, gl = peint(q)
        items.append((q, quads(m), img, gl))
    V = view_matrix(yaw, -6)
    Pp = np.array([v for it in items for qq in it[1] for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (400 * len(items), 760), FOND)
    for i, (q, qd, img, gl) in enumerate(items):
        im = render(qd, [img], (400, 760), yaw, -6, glow_textures=[gl], fit=fit, bg=FOND)[0]
        titre(im, NOMS[q], 17)
        o.paste(im, (i * 400, 0))
    sauver(o, dossier, 'cour_vampire')


def vues(dossier, qui):
    m, img, gl = peint(qui)
    q = quads(m)
    o = Image.new('RGB', (440 * 4, 780), FOND)
    for i, (n, y, p) in enumerate((('face', 0, -5), ('trois quarts', 35, -8), ('profil', 90, -3), ('dos', 200, -10))):
        im = render(q, [img], (440, 780), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (NOMS[qui], n), 17)
        o.paste(im, (i * 440, 0))
    sauver(o, dossier, 'vues_%s' % qui)


def portraits(dossier):
    o = Image.new('RGB', (360 * len(MV.ORDRE), 400), FOND)
    for i, qui in enumerate(MV.ORDRE):
        m, img, gl = peint(qui)
        q = quads(m)
        tete = {'tete', 'machoire', 'cou'}
        sel = [v for vv, uv, c in geo.world_quads(m) if any(c is cc for b in tete for cc in m.by_name[b].cubes) for v in vv]
        V = view_matrix(20, -4)
        Pp = np.array(sel) @ V.T
        lo, hi = Pp.min(0), Pp.max(0)
        pad = (hi - lo) * 0.35
        im = render(q, [img], (360, 400), 20, -4, glow_textures=[gl], fit=(lo - pad, hi + pad), bg=FOND)[0]
        titre(im, NOMS[qui], 15)
        o.paste(im, (i * 360, 0))
    sauver(o, dossier, 'cour_visages')


def poses(dossier, qui, liste, yaw=35):
    m, img, gl = peint(qui)
    A = anim_vampire.build()
    items = []
    for an, tt, lib in liste:
        items.append((lib, quads(m, anims.pose(A[an], tt))))
    V = view_matrix(yaw, -6)
    Pp = np.array([v for it in items for qq in it[1] for v in qq[0]]) @ V.T
    fit = (Pp.min(0), Pp.max(0))
    o = Image.new('RGB', (420 * len(items), 760), FOND)
    for i, (lib, qd) in enumerate(items):
        im = render(qd, [img], (420, 760), yaw, -6, glow_textures=[gl], fit=fit, bg=FOND)[0]
        titre(im, lib, 17)
        o.paste(im, (i * 420, 0))
    sauver(o, dossier, 'poses_%s' % qui)


POSES = [('idle', 1.5, 'Repos'), ('walk', 0.25, 'Marche'), ('attack', 0.25, 'Griffes'), ('sort', 0.6, 'Magie du sang'),
         ('death', 1.0, 'Vaincu')]

if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:] or ['cour', 'portraits']:
        if w == 'cour':
            cour(d)
        elif w == 'portraits':
            portraits(d)
        elif w == 'vues':
            for q in MV.ORDRE:
                vues(d, q)
        elif w.startswith('vues_'):
            vues(d, w[5:])
        elif w == 'poses':
            poses(d, 'lilispera', POSES)
