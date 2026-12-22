"""Planches d'apercu du clan de Noel : python3 outils/noel/voir.py DOSSIER [planche] [vues:NOM] [tete:NOM]"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins_noel  # noqa: F401
import matieres_noel as MN
import dense2
import texture
import geo
from rendu import render, view_matrix
from apercus import police
import noel
import anims
import anim_noel

FOND, TXT = (34, 38, 50), (240, 214, 150)
VAR = {'garde': 'sapin', 'artificier': 'garance', 'archer': 'nuit'}
TITRES = {'pere': 'Père Noël', 'mere': 'Mère Noël', 'fouettard': 'Père Fouettard', 'garde': 'Lutin garde', 'artificier': 'Lutin artificier',
          'archer': 'Lutin archer', 'cadeau': 'Cadeau piégé', 'traineau': 'Traîneau de guerre'}


def peint(n):
    m = noel.MODELES[n]()
    W, H, pl = dense2.pack(m, W=1024 if n == 'traineau' else 512)
    MN.variante(VAR.get(n))
    img, gl = texture.paint(m, W, H, pl)
    print(n, len(m.bones), 'os', sum(len(b.cubes) for b in m.bones), 'cubes', W, H)
    return m, img, gl


def quads(m, pose=None):
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)]


def ecrire(im, s, t=22):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(t))


def image(n, taille, yaw, pitch, px=None, tete=False, pose=None, bas=30):
    """px = pixels ecran par pixel de modele (meme echelle entre creatures)."""
    m, img, gl = n if isinstance(n, tuple) else peint(n)
    q = quads(m, pose)
    fit = None
    V = view_matrix(yaw, pitch)
    if tete:
        ids = {id(c) for b in ('tete', 'machoire') for c in m.by_name[b].cubes}
        pts = np.array([v for vv, uv, c in geo.world_quads(m, pose) if id(c) in ids for v in vv]) @ V.T
        fit = (pts.min(0), pts.max(0))
    elif px:
        pts = np.array([v for t in q for v in t[0]]) @ V.T
        cx = (pts[:, 0].min() + pts[:, 0].max()) / 2
        w, h = taille[0] / px, taille[1] / px
        y0 = pts[:, 1].min() - bas / px
        fit = (np.array([cx - w / 2, y0, pts[:, 2].min()]), np.array([cx + w / 2, y0 + h, pts[:, 2].max()]))
    return render(q, [img], taille, yaw, pitch, glow_textures=[gl], fit=fit, bg=FOND)[0]


def vues(d, n):
    p = peint(n)
    o = Image.new('RGB', (2000, 800), FOND)
    for i, (y, a) in enumerate(((0, -5), (35, -8), (90, -4), (205, -10))):
        o.paste(image(p, (500, 800), y, a), (i * 500, 0))
    ecrire(o, TITRES[n])
    o.save(os.path.join(d, 'vues_%s.png' % n))


def planche(d):
    """Tout le clan a la meme echelle, puis le traineau."""
    rang = [('pere', 470), ('mere', 400), ('fouettard', 470), ('garde', 270), ('artificier', 250), ('archer', 230), ('cadeau', 230)]
    L = sum(w for _, w in rang)
    o = Image.new('RGB', (L, 580 + 760), FOND)
    x = 0
    for n, w in rang:
        im = image(n, (w, 580), 28, -7, px=11.5)
        ecrire(im, TITRES[n], 20)
        o.paste(im, (x, 0))
        x += w
    p = peint('traineau')
    a, b = image(p, (L // 2, 760), 42, -12), image(p, (L - L // 2, 760), 215, -16)
    ecrire(a, TITRES['traineau'], 20)
    o.paste(a, (0, 580))
    o.paste(b, (L // 2, 580))
    o.save(os.path.join(d, 'clan_de_noel.png'))


POSES = {'pere': [('idle', 1.4), ('walk', 0.25), ('carillon', 0.45), ('carillon', 0.75), ('pluie', 0.95), ('attack_marteau', 0.5)],
         'mere': [('idle', 1.4), ('walk', 0.25), ('sort', 0.5), ('sort', 0.8), ('salut', 1.0), ('death', 1.3)],
         'fouettard': [('idle', 1.0), ('walk', 0.25), ('run', 0.14), ('fouet', 0.35), ('fouet', 0.6), ('death', 1.3)],
         'garde': [('idle', 0.6), ('walk', 0.25), ('run', 0.14), ('attack_naginata', 0.35), ('attack_naginata', 0.55), ('bloque', 0.4)],
         'artificier': [('idle', 0.6), ('run', 0.14), ('lance', 0.35), ('lance', 0.52)],
         'archer': [('idle', 0.6), ('tir_arc', 0.4), ('tir_arc', 0.8), ('tir_arc', 1.1)],
         'cadeau': [('dodo', 0.0), ('idle', 0.4), ('walk', 0.1), ('amorce', 0.3), ('amorce', 1.4)],
         'traineau': [('idle', 1.5), ('walk', 0.2), ('vol', 0.3), ('vol', 0.7)]}


def poses(d, n):
    p, A = peint(n), anim_noel.de(n)
    w = 620 if n == 'traineau' else 380
    o = Image.new('RGB', (w * len(POSES[n]), 560), FOND)
    for i, (an, t) in enumerate(POSES[n]):
        im = image(p, (w, 560), 40, -8, px={'traineau': 6.5, 'cadeau': 17}.get(n, 13 if n in VAR else 8.5), pose=anims.pose(A[an], t))
        ecrire(im, '%s %.2f' % (an, t), 17)
        o.paste(im, (i * w, 0))
    o.save(os.path.join(d, 'poses_%s.png' % n))


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for w in sys.argv[2:]:
        k, _, n = w.partition(':')
        if k == 'planche':
            planche(d)
        elif k == 'vues':
            vues(d, n)
        elif k == 'poses':
            poses(d, n)
        elif k == 'tete':
            p = peint(n)
            o = Image.new('RGB', (1500, 500), FOND)
            for i, y in enumerate((0, 32, 80)):
                o.paste(image(p, (500, 500), y, -4, tete=True), (i * 500, 0))
            o.save(os.path.join(d, 'tete_%s.png' % n))
