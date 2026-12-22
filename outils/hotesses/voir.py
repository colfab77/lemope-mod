"""Planches d'apercu des deux hotesses.

    python3 outils/hotesses/voir.py DOSSIER        (depuis la racine du depot)
"""
import os
import sys
import numpy as np
from PIL import Image, ImageDraw
import chemins_hotesses  # noqa: F401
import matieres_hotesses as MH
import dense2
import texture
import geo
import anims
from rendu import render, view_matrix
from apercus import police
import hotesses
import anim_hotesses

FOND = (52, 56, 66)
TXT = (240, 214, 150)
dense2.FIN.update({'a_lace': 4, 'a_eye': 6, 'a_hair': 3})
NOMS = {'maitresse_guilde': ('Maitresse de la Grande Guilde', hotesses.maitresse),
        'veloria': ('Veloria, hotesse du village', hotesses.veloria)}
CACHER = ('arme',)


def titre(im, s, taille=20):
    ImageDraw.Draw(im).text((14, 10), s, fill=TXT, font=police(taille))


def prep(nom):
    m = NOMS[nom][1]()
    W, H, pl = dense2.pack(m)
    MH.variante(nom)
    img, gl = texture.paint(m, W, H, pl)
    return m, img, gl


def quads(m, pose=None):
    ids = {id(c) for b in CACHER if b in m.by_name for c in m.by_name[b].cubes}
    return [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose) if id(c) not in ids]


def planche(dossier, nom):
    lib = NOMS[nom][0]
    m, img, gl = prep(nom)
    A = anim_hotesses.build(m, nom)
    pose = anims.pose(A['idle'], 1.0)
    q = quads(m, pose)
    o = Image.new('RGB', (420 * 4 + 520, 760), FOND)
    for i, (n, y, p) in enumerate((('face', 0, -5), ('trois quarts', 35, -8), ('profil', 90, -3), ('dos', 200, -10))):
        im = render(q, [img], (420, 760), y, p, bg=FOND)[0]
        titre(im, n, 18)
        o.paste(im, (i * 420, 0))
    tete = {'tete', 'machoire', 'cou', 'chapeau'}
    sel = [(v, uv, 0) for v, uv, c in geo.world_quads(m, pose)
           if any(c is cc for b in tete if b in m.by_name for cc in m.by_name[b].cubes)]
    V = view_matrix(25, -5)
    Pp = np.array([v for t in sel for v in t[0]]) @ V.T
    im = render(q, [img], (520, 520), 25, -5, fit=(Pp.min(0), Pp.max(0)), bg=FOND)[0]
    titre(im, 'visage', 18)
    o.paste(im, (420 * 4, 0))
    titre(o.crop((0, 0, 1, 1)), '')
    d = ImageDraw.Draw(o)
    d.text((420 * 4 + 14, 540), lib, fill=TXT, font=police(22))
    f = os.path.join(dossier, nom + '_planche.png')
    o.save(f)
    print('->', f)


if __name__ == '__main__':
    d = sys.argv[1]
    os.makedirs(d, exist_ok=True)
    for n in sys.argv[2:] or list(NOMS):
        planche(d, n)
