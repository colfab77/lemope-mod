"""Planches d'apercu des Exsangues : python3 outils/exsangues/voir.py DOSSIER nom [nom...]   (option --vite : brouillon)
Une vue = (titre, modele, palette, D, pose, os caches, tour, plongee[, decor])."""
import importlib
import multiprocessing
import os
import sys
from PIL import Image, ImageDraw
import formes_sang  # noqa: F401
import peintre_sang
import dense2
import geo
from rendu import render
from apercus import police

FOND = (56, 62, 74)
NOMS = ['rampant', 'veilleur', 'pleureuse', 'ancetre']


def visibles(m, caches):
    def ok(b):
        while b:
            if caches and b.name.startswith(tuple(caches)):
                return False
            b = m.by_name[b.parent] if b.parent else None
        return True
    return {id(c) for b in m.bones if ok(b) for c in b.cubes}


def quads(m, pose, caches, tid=0):
    garde = visibles(m, caches)
    return [(v, uv, tid) for v, uv, c in geo.world_quads(m, pose) if id(c) in garde]


def peau(m, pal, D):
    w, h, pl = dense2.pack(m, W=1024, D=D)
    img, gl = peintre_sang.peindre(m, w, h, pl, pal, D)
    gl[..., :3] = (gl[..., :3] * 0.5).astype(gl.dtype)               # le jeu n'a pas de halo : on l'attenue
    return img, gl


def _une(args):
    v, taille, ss = args
    titre, m, pal, D, pose, caches, yaw, pitch = v[:8]
    img, gl = peau(m, pal, D)
    q, T, G = quads(m, pose, caches), [img], [gl]
    if len(v) > 8 and v[8]:
        d, dp = v[8]
        i2, g2 = peau(d, dp, D)
        q += quads(d, None, None, 1)
        T.append(i2)
        G.append(g2)
    im = render(q, T, taille, yaw, pitch, glow_textures=G, bg=FOND, ss=ss)[0]
    ImageDraw.Draw(im).text((16, 12), titre, fill=(240, 226, 190), font=police(22))
    return im


def planche(dossier, nom, vues, taille, cols, ss=2):
    lig = (len(vues) + cols - 1) // cols
    o = Image.new('RGB', (taille[0] * cols, taille[1] * lig), FOND)
    with multiprocessing.Pool(4) as pool:
        images = pool.map(_une, [(v, taille, ss) for v in vues], 1)
    for i, im in enumerate(images):
        o.paste(im, ((i % cols) * taille[0], (i // cols) * taille[1]))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f, sum(len(b.cubes) for b in vues[0][1].bones), 'cubes')


if __name__ == '__main__':
    args = [x for x in sys.argv[1:] if not x.startswith('--')]
    os.makedirs(args[0], exist_ok=True)
    for n in args[1:] or NOMS:
        vs, taille, cols = importlib.import_module(n).vues()
        planche(args[0], n, vs, taille, cols, 1 if '--vite' in sys.argv else 2)
