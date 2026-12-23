"""Fabrique les Exsangues et leurs seigneurs : modeles, textures (et lueurs), animations, icones du pieu, du medaillon et de la canne.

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
import anim_seigneurs
import seigneurs
import arkhangrad
import anim_arkhangrad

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


ECHELLES = {'maitre': 1.16, 'duc': 1.1, 'comte': 1.12}            # les autres restent a la taille de la cour d'Arkhangrad


def seigneur(qui):
    m = {n: f for n, _, f in seigneurs.TOUS}[qui]()
    W, H, pl = dense2.pack(m, W=512, D=3)
    img, gl = peintre_sang.peindre(m, W, H, pl, seigneurs.PALS[qui], 3)
    gl[gl[..., 3] == 0] = 0
    for fin, im in (('', img), ('_glow', gl)):
        Image.fromarray(im, 'RGBA').save(os.path.join(A, 'textures/entities/texture_seigneur_%s%s.png' % (qui, fin)), optimize=True)
    agrandir(m, ECHELLES.get(qui, 1.0))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/seigneur_%s.geo.json' % qui), bounds=(4, 4))
    anims.export(anim_seigneurs.build(qui, {b.name for b in m.bones}), os.path.join(A, 'animations/seigneur_%s.animation.json' % qui))
    return '%-12s %3d os %4d cubes  texture %dx%d' % (qui, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


def noble(qui):
    """La nouvelle cour d'Arkhangrad (arkhangrad.py) : a cote de l'ancienne (outils/vampires), pour comparer en jeu."""
    m = {n: f for n, _, f in arkhangrad.TOUS}[qui]()
    W, H, pl = dense2.pack(m, W=512, D=3)
    img, gl = peintre_sang.peindre(m, W, H, pl, arkhangrad.PALS[qui], 3)
    gl[gl[..., 3] == 0] = 0
    for fin, im in (('', img), ('_glow', gl)):
        Image.fromarray(im, 'RGBA').save(os.path.join(A, 'textures/entities/vampires/arkhangrad_%s%s.png' % (qui, fin)), optimize=True)
    agrandir(m, arkhangrad.ECHELLES.get(qui, 1.0))
    geo.export_geo(m, W, H, os.path.join(A, 'geo/arkhangrad_%s.geo.json' % qui), bounds=(4, 4))
    anims.export(anim_arkhangrad.build(qui, {b.name for b in m.bones}), os.path.join(A, 'animations/arkhangrad_%s.animation.json' % qui))
    return '%-12s %3d os %4d cubes  texture %dx%d' % (qui, len(m.bones), sum(len(b.cubes) for b in m.bones), W, H)


NOBLES = [n for n, _, _ in arkhangrad.TOUS]


def un(nom):
    if nom in anim_seigneurs.TOUTES:
        return seigneur(nom)
    if nom in NOBLES:
        return noble(nom)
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
MEDAILLON = ['....o......o....', '...o........o...', '...o........o...', '....o......o....', '.....o....o.....', '......oddo......', '.....dDDDDd.....', '....dDkkkkDd....',
             '....dkrRRrkd....', '....dkRWRrkd....', '....dkrRrrkd....', '....dDkrrkDd....', '.....dDkkDd.....', '......dDDd......', '.......dd.......', '................']
CANNE = ['..............ww', '.............wW.', '............wW..', '...........wW...', '..........wW....', '.........wW.....', '........wW......', '...k...wW.......',
         '...kd.wW........', '....dDW.........', '.....Ddk........', '....kk.dk.......', '...kk...........', '.dkk............', 'dRd.............', '.d..............']
TEINTES.update({'o': (150, 112, 40), 'd': (176, 134, 48), 'D': (232, 192, 88), 'W': (250, 246, 250), 'w': (168, 172, 188)})


def icone(nom, dessin):
    im = Image.new('RGBA', (16, 16))
    for y, ligne in enumerate(dessin):
        for x, c in enumerate(ligne):
            if c in TEINTES:
                im.putpixel((x, y), TEINTES[c] + (255,))
    im.save(os.path.join(A, 'textures/items/%s.png' % nom))


if __name__ == '__main__':
    noms = sys.argv[1:] or list(LISTE) + list(anim_seigneurs.TOUTES) + NOBLES
    with multiprocessing.Pool(4) as pool:
        for ligne in pool.imap(un, noms, 1):
            print(ligne)
    for nom, dessin in (('pieu_premier_ne', PIEU), ('medaillon_du_maitre', MEDAILLON), ('canne_epee', CANNE)):
        icone(nom, dessin)
