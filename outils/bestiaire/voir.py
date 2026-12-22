"""Planches d'apercu du bestiaire : python3 outils/bestiaire/voir.py DOSSIER nom [nom...] (sans nom : tout)."""
import importlib
import multiprocessing
import os
import sys
from PIL import Image, ImageDraw
import chemins_bestiaire  # noqa: F401
import dense2
import geo
import peintre
from rendu import render
from apercus import police

FOND = (56, 62, 74)
NOMS = ['fenrir', 'decharne', 'taureau', 'golem', 'araignee', 'hippocampe', 'flakes']


def vue(modele, pal, D, pose, yaw, pitch, taille, titre=None, fit=None, W=512):
    w, h, pl = dense2.pack(modele, W=W, D=D)
    img, gl = peintre.peindre(modele, w, h, pl, pal, D)
    q = [(v, uv, 0) for v, uv, c in geo.world_quads(modele, pose)]
    im, fit = render(q, [img], taille, yaw, pitch, glow_textures=[gl], bg=FOND, fit=fit)
    if titre:
        ImageDraw.Draw(im).text((16, 12), titre, fill=(240, 226, 190), font=police(22))
    return im, fit


def _une(args):
    (titre, mod, pal, D, pose, yaw, pitch), taille = args
    return vue(mod, pal, D, pose, yaw, pitch, taille, titre)[0]


def planche(dossier, nom, vues, taille, cols):
    lig = (len(vues) + cols - 1) // cols
    o = Image.new('RGB', (taille[0] * cols, taille[1] * lig), FOND)
    with multiprocessing.Pool(min(4, len(vues))) as pool:            # une vue par coeur
        images = pool.map(_une, [(v, taille) for v in vues], 1)
    for i, im in enumerate(images):
        o.paste(im, ((i % cols) * taille[0], (i // cols) * taille[1]))
    f = os.path.join(dossier, nom + '.png')
    o.save(f)
    print('->', f, sum(len(b.cubes) for b in vues[0][1].bones), 'cubes')


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for n in sys.argv[2:] or NOMS:
        mod = importlib.import_module(n)
        vues, taille, cols = mod.vues()
        planche(d, n, vues, taille, cols)
