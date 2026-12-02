"""Planches d'apercu des deux cours felines.

    python3 outils/felins/voir.py DOSSIER [cours] [vues] [pelages]
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins  # noqa: F401
import matieres_felins as MF
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import felin

FOND = (58, 60, 70)
TXT = (235, 210, 170)
dense2.FIN.update({'c_ear': 5, 'c_mane': 3, 'c_mane_tuft': 4, 'c_lace': 3, 'c_feather': 3})


def peint(rang, pelage=None):
    m = felin.build(rang)
    cour = felin.RANGS[rang][0]
    pelage = pelage or (MF.ONYX if cour == 'onyx' else MF.ALBATRE)[0]
    MF.MOTIF['type'] = felin.motif_de(rang)
    W, H, pl = dense2.pack(m)
    MF.variante(cour, pelage)
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None, cacher=None):
    if cacher is None:
        cacher = ('arme',) if m.name[6:] in felin.DEGAINE else ()
    ids = {id(c) for b in cacher for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def titre(im, s, taille=22):
    ImageDraw.Draw(im).text((16, 12), s, fill=TXT, font=police(taille))


def cour(dossier, nom, rangs, yaw=30, pitch=-6, larg=520, haut=860):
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
        titre(im, felin.RANGS[r][6], 20)
        o.paste(im, (i * larg, 0))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f)


def vues(dossier, rang):
    m, img, gl = peint(rang)
    q = quads(m)
    o = Image.new('RGB', (600 * 4, 820), FOND)
    for i, (n, y, p) in enumerate((('trois quarts', 35, -8), ('profil', 90, -3), ('face', 0, -5), ('dos', 200, -10))):
        im = render(q, [img], (600, 820), y, p, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - %s' % (felin.RANGS[rang][6], n), 20)
        o.paste(im, (i * 600, 0))
    f = os.path.join(dossier, rang + '_vues.png')
    o.save(f)
    print('->', f)


def pelages(dossier, rang):
    cour_ = felin.RANGS[rang][0]
    liste = MF.ONYX if cour_ == 'onyx' else MF.ALBATRE
    o = Image.new('RGB', (520 * 4, 820), FOND)
    for i, p in enumerate(liste):
        m, img, gl = peint(rang, p)
        im = render(quads(m), [img], (520, 820), 30, -6, glow_textures=[gl], bg=FOND)[0]
        titre(im, '%s - pelage %s' % (felin.RANGS[rang][6].split(' (')[0], p), 20)
        o.paste(im, (i * 520, 0))
    f = os.path.join(dossier, rang + '_pelages.png')
    o.save(f)
    print('->', f)


ONYX = [r for r in felin.CLASSES if r.startswith('onyx')]
ALB = [r for r in felin.CLASSES if r.startswith('albatre')]

def attaque(dossier, rang, nom=None, n=5):
    """Images-cles d'une animation (profil et trois quarts) pour verifier l'arme en main."""
    import anims
    import importlib.util
    spec = importlib.util.spec_from_file_location('fabriquer_felins', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'fabriquer.py'))
    fabriquer = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(fabriquer)
    A = fabriquer.animations(rang)
    nom = nom or fabriquer.ANIM_ATTAQUE.get(rang, 'attack')
    m, img, gl = peint(rang)
    L = A[nom]['animation_length']
    o = Image.new('RGB', (420 * n, 560 * 2), FOND)
    for row, (yaw, pitch) in enumerate(((70, -6), (25, -8))):
        for k in range(n):
            t = L * k / (n - 1) * 0.999
            cach = [b_ for b_, ch in A[nom]['bones'].items() if 'scale' in ch and ch['scale']['0.00']['vector'][0] < 0.01]
            q = quads(m, anims.pose(A[nom], t), cacher=cach)
            im = render(q, [img], (420, 560), yaw, pitch, glow_textures=[gl], bg=FOND)[0]
            titre(im, '%s t=%.2f' % (nom, t), 18)
            o.paste(im, (k * 420, row * 560))
    f = os.path.join(dossier, '%s_%s.png' % (rang, nom))
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    what = sys.argv[2:] or ['cours']
    if 'cours' in what:
        cour(d, 'cour_onyx', ONYX)
        cour(d, 'cour_albatre', ALB)
    if 'face' in what:
        cour(d, 'onyx_face', ONYX, yaw=0, pitch=-4)
        cour(d, 'albatre_face', ALB, yaw=0, pitch=-4)
    for w in what:
        if w.startswith('vues:'):
            vues(d, w[5:])
        if w.startswith('pelages:'):
            pelages(d, w[8:])
        if w.startswith('attaque:'):
            r_, _, n_ = w[8:].partition('/')
            attaque(d, r_, n_ or None)

