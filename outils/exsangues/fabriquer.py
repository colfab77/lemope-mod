"""Fabrique les Exsangues en jeu : modeles, textures (et lueurs), animations, icone du pieu.

    python3 outils/exsangues/fabriquer.py [nom...]     (depuis la racine du depot ; sans nom : tout)

Rendu en jeu : exsangue/ExsangueRendu.java (il cache les ailes ouvertes ou repliees selon l'etat).
"""
import importlib
import multiprocessing
import os
import sys
from PIL import Image
import formes_sang  # noqa: F401
import chemins_bestiaire
import anims
import dense2
import geo
import peintre_sang
import anim_exsangues

A = chemins_bestiaire.ASSETS
# nom en jeu -> (module, bornes du modele, {suffixe: palette}, echelle)
LISTE = {'rampant': ('rampant', (6, 4), {'': 'PAL', '_affame': 'AFFAME'}, 1.0),
         'veilleur': ('veilleur', (12, 9), {'': 'PAL'}, 1.0),
         'pleureuse': ('pleureuse', (8, 7), {'': 'PAL'}, 1.0),
         'premier_ne': ('ancetre', (22, 14), {'': 'PAL'}, 2.0)}


def agrandir(m, k):
    for b in m.bones:
        b.pivot = [x * k for x in b.pivot]
        for c in b.cubes:
            c.origin, c.size = [x * k for x in c.origin], [x * k for x in c.size]
            if c.pivot:
                c.pivot = [x * k for x in c.pivot]


def un(nom):
    mod, bornes, robes, k = LISTE[nom]
    mod = importlib.import_module(mod)
    m = mod.build()
    W, H, pl = dense2.pack(m, W=1024 if nom == 'premier_ne' else 512, D=2)
    for suf, pal in robes.items():
        img, gl = peintre_sang.peindre(m, W, H, pl, getattr(mod, pal), 2)
        gl[gl[..., 3] == 0] = 0
        for fin, im in (('', img), ('_glow', gl)):
            Image.fromarray(im, 'RGBA').save(os.path.join(A, 'textures/entities/texture_exsangue_%s%s%s.png' % (nom, suf, fin)), optimize=True)
    if k != 1.0:
        agrandir(m, k)
    geo.export_geo(m, W, H, os.path.join(A, 'geo/exsangue_%s.geo.json' % nom), bounds=bornes)
    an = anim_exsangues.TOUTES[nom]()
    connus = {b.name for b in m.bones}
    for n, x in an.items():
        inconnus = set(x['bones']) - connus
        if inconnus:                                        # GeckoLib plante sur un os absent du modele
            raise ValueError('%s / %s : os absents %s' % (nom, n, sorted(inconnus)))
    anims.export(an, os.path.join(A, 'animations/exsangue_%s.animation.json' % nom))
    return '%-12s %3d os %4d cubes  texture %dx%d' % (nom, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


# le pieu du Premier-Ne, 16 x 16 : bois noirci, fer, et du sang qui ne seche pas
PIEU = ['............kk..', '...........kbbk.', '..........kbBbk.', '.........kfbbk..', '........kFffk...', '.......kbBfk....', '......kbBbk.....', '.....kbBbk......',
        '....kbbrk.......', '....kbrk........', '...krRk.........', '..kRrk..........', '..krk...........', '.kRk............', '.kk.....r.......', '................']
TEINTES = {'k': (24, 14, 18), 'b': (86, 58, 42), 'B': (120, 84, 58), 'f': (92, 92, 102), 'F': (152, 152, 164), 'r': (150, 14, 26), 'R': (236, 40, 40)}


def pieu():
    im = Image.new('RGBA', (16, 16))
    for y, ligne in enumerate(PIEU):
        for x, c in enumerate(ligne):
            if c in TEINTES:
                im.putpixel((x, y), TEINTES[c] + (255,))
    im.save(os.path.join(A, 'textures/items/pieu_premier_ne.png'))


if __name__ == '__main__':
    noms = sys.argv[1:] or list(LISTE)
    with multiprocessing.Pool(4) as pool:
        for ligne in pool.imap(un, noms, 1):
            print(ligne)
    pieu()
