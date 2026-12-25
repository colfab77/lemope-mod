"""Les deux armures d'oricron, refaites. LES COULEURS SONT CELLES DU PROPRIETAIRE, relevees sur ses anciennes textures :
rouge brique, sable, taupe, ardoise, blanc bleute, emeraude, mauve. Pas de lave, pas de flammes, pas d'or vif (son choix).

- 'croisee' : armure 1 (en jeu). Rouge et sable, deux grands ornements de heaume « a la chevalier teutonique », plumet.
- 'garde'   : armure 2 (en jeu). Rouge et ardoise, haute crete en lame, longue criniere, cape.

Reprend le moteur de outils/givrelithe_oricron/armure.py (boites ModelRenderer, atlas, miroir).
"""
import importlib.util as iu
import math
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'givrelithe_oricron'))
_sp = iu.spec_from_file_location('moteur_oricron', os.path.join(ICI, '..', 'givrelithe_oricron', 'armure.py'))
G = iu.module_from_spec(_sp)
_sp.loader.exec_module(G)
F, Piece, miroir, melange, plaque = G.F, G.Piece, G.miroir, G.melange, G.plaque
bruit, fbm = G.bruit, G.fbm
F.TW, F.TH = 256, 128
F.K = G.K = 2

ROUGE_NOIR, ROUGE, ROUGE_VIF = (74, 32, 36), (124, 54, 54), (152, 80, 76)
SABLE_OMBRE, SABLE, SABLE_VIF = (176, 132, 96), (240, 190, 140), (254, 216, 176)
TAUPE_OMBRE, TAUPE, TAUPE_VIF = (98, 84, 78), (155, 135, 125), (190, 172, 160)
NOIR_OMBRE, NOIR, NOIR_CLAIR = (26, 26, 30), (50, 50, 58), (84, 90, 110)
BLANC_OMBRE, BLANC = (150, 164, 172), (216, 226, 226)


# ---------------------------------------------------------------- formes decoupees
def decoupe(dessin, x0, y0, z0, ep, u=1.0, axe='z', corps='noir', bord='sable', ep_bord=0.3):
    """Transforme un dessin en lettres en boites : une vraie silhouette en volume, avec un lisere en relief.
    axe 'z' : le dessin est vu de face ; axe 'x' : vu de cote (la gauche du dessin est l'avant)."""
    g = [list(li.ljust(max(map(len, dessin)), '.')) for li in dessin]
    H, L = len(g), len(g[0])

    def plein(j, i):
        return 0 <= j < H and 0 <= i < L and g[j][i] != '.'
    m = [[None] * L for _ in range(H)]
    for j in range(H):
        for i in range(L):
            if plein(j, i):
                m[j][i] = corps if all(plein(j + a, i + b) for a, b in ((0, 1), (0, -1), (1, 0), (-1, 0))) else bord
    out, vu = [], [[False] * L for _ in range(H)]
    for j in range(H):
        for i in range(L):
            if m[j][i] is None or vu[j][i]:
                continue
            c, w = m[j][i], 1
            while i + w < L and m[j][i + w] == c and not vu[j][i + w]:
                w += 1
            h = 1
            while j + h < H and all(m[j + h][i + k] == c and not vu[j + h][i + k] for k in range(w)):
                h += 1
            for a in range(h):
                for b in range(w):
                    vu[j + a][i + b] = True
            e = ep + (ep_bord if c == bord else 0)
            if axe == 'z':
                out.append((x0 + i * u, y0 + j * u, z0 - e / 2, w * u, h * u, e, c))
            else:
                out.append((z0 - e / 2, y0 + j * u, x0 + i * u, e, h * u, w * u, c))
    return out


def chaine(nom, pivot, segs, mat, incline=(0, 0)):
    """Meche ou plumet : segments (longueur, largeur, epaisseur, angle) poses bout a bout vers l'arriere."""
    racine = parent = None
    lp = 0
    for k, (lo, la, ep, ang) in enumerate(segs):
        p = Piece('%s%d%s' % (nom[:-1], k, nom[-1]), pivot if parent is None else (0, 0, lp - 0.35),
                  (ang, incline[0] if k == 0 else 0, incline[1] if k == 0 else 0),
                  boites=[(-la / 2, -ep / 2, 0, la, ep, lo, '%s%d' % (mat, min(3, k)))])
        if parent is None:
            racine = p
        else:
            parent.enfants = [p]
        parent, lp = p, lo
    return racine


def pique(nom, pivot, rot, lo, la, mat='sable'):
    p = Piece(nom, pivot, rot)
    p.boites = [(-la / 2, -lo * 0.5, -la / 2, la, lo * 0.5, la, mat), (-la * 0.32, -lo * 0.8, -la * 0.32, la * 0.64, lo * 0.3, la * 0.64, mat),
                (-la * 0.16, -lo, -la * 0.16, la * 0.32, lo * 0.2, la * 0.32, mat)]
    return p


# ---------------------------------------------------------------- pieces communes
def jambes_et_bottes(st):
    """st : bord (matiere des plaques), metal (liseres), fond (jambes)."""
    bord, metal, fond = st['bord'], st['metal'], st['fond']
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[(-2.35, -0.3, -2.35, 4.6, 7.2, 4.7, fond)])
    t1 = plaque('tassHautD', (-2.2, -1.0, 0), (0, 0, 0.20), (-0.8, 0, -2.9, 1.0, 3.0, 5.8, bord))
    t2 = plaque('tassBasD', (-0.2, 2.5, 0), (0, 0, -0.06), (-0.8, 0, -2.6, 0.9, 2.8, 5.2, bord))
    t1.enfants = [t2]
    av = plaque('cuisseD', (-0.4, -0.6, -2.4), (-0.10, 0, 0.06), (-1.9, 0, -0.8, 2.9, 3.4, 0.9, bord))
    jambe.enfants = [t1, av]
    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[
        (-2.5, 7.0, -2.5, 4.9, 5.1, 5.0, st['greve']),
        (-0.45, 6.8, -3.05, 0.9, 3.9, 0.8, metal),
        (-1.6, 7.9, -2.85, 3.2, 0.55, 0.5, metal), (-1.25, 9.0, -2.85, 2.5, 0.55, 0.5, metal),
        (-2.75, 10.9, -3.5, 5.3, 1.25, 6.2, bord),
        (-2.0, 11.0, -4.7, 3.8, 1.15, 1.4, bord), (-1.2, 11.2, -5.7, 2.2, 0.95, 1.2, metal), (-0.5, 11.4, -6.5, 0.8, 0.7, 1.0, metal),
        (-2.95, 8.0, -0.9, 0.6, 1.8, 1.8, metal), (-3.15, 8.4, -0.5, 0.5, 1.0, 1.0, 'emeraude'),
    ])
    genou = plaque('genouD', (0, 6.9, -2.3), (-0.12, 0, 0), (-1.7, -1.9, -1.1, 3.4, 3.2, 1.6, bord), (-1.0, -1.3, -1.5, 2.0, 2.0, 0.6, st['dome']),
                   (-2.1, -2.4, -0.7, 4.2, 0.6, 1.3, metal))
    rayons = [plaque('rayon%dD' % k, (x, -2.1, -0.3), (0, 0, r), (-0.25, -h, -0.25, 0.5, h, 0.5, metal))
              for k, (x, r, h) in enumerate([(-1.7, -0.45, 1.3), (-0.6, -0.15, 1.7), (0.6, 0.15, 1.7), (1.7, 0.45, 1.3)])]
    genou.enfants = rayons
    botte.enfants = [genou] + st['botte']
    return jambe, botte


def bras_commun(st):
    bord, metal = st['bord'], st['metal']
    bras = Piece('armorRightArm', (-5, 2, 0), boites=[
        (-3.25, -2.3, -2.3, 4.4, 7.0, 4.6, st['fond']),
        (-3.45, 4.4, -2.55, 4.9, 4.8, 5.1, st['greve']),
        (-3.75, 3.9, -2.85, 5.5, 0.9, 5.7, metal), (-3.65, 8.5, -2.75, 5.3, 0.7, 5.5, metal),
        (-3.3, 9.2, -2.4, 4.6, 1.3, 4.8, bord),
        (-3.8, 5.6, -0.9, 0.5, 1.9, 1.8, metal), (-4.0, 6.05, -0.45, 0.4, 1.0, 0.9, 'emeraude'),
    ])
    bras.enfants = [pique('coude%dD' % k, (-3.0 + 0.0, 5.0 + 1.3 * k, 2.5), (-1.95, 0, 0.35), 3.0 - 0.6 * k, 1.0, metal) for k in range(3)]
    return bras


CROIX = ['..#####..', '...###...', '...###...', '#..###..#', '#########', '#########', '#..###..#', '...###...', '...###...', '...###...', '..#####..']


def croix():
    """La croix du plastron, avec un joyau au centre."""
    p = plaque('croixM', (0, 0.9, -3.5), (0, 0, 0))
    p.boites = decoupe(CROIX, -4.5 * 0.62, 0, 0, 0.5, 0.62, 'z', 'sable', 'sable', 0)
    p.enfants = [plaque('joyauM', (0, 5.0 * 0.62, -0.3), (0, 0, math.pi / 4), (-1.15, -1.15, -0.3, 2.3, 2.3, 0.6, 'taupe'), (-0.75, -0.75, -0.6, 1.5, 1.5, 0.6, 'emeraude'))]
    return p


# ---------------------------------------------------------------- armure 1 : la croisee
# les deux grands ornements de l'ancien modele, au meme endroit et presque a la meme taille
ORNEMENT = [
    '########.......',
    '###########....',
    '.############..',
    '...##########..',
    '......#######..',
    '.......######..',
    '........####...',
    '.##########....',
    '.##########....',
    '..#########....',
    '.......####....',
    '.......####....',
    '...########....',
    '...########....',
    '....#######....',
    '.......####....',
    '.......####....',
    '....#######....',
    '....########...',
    '.....########..',
    '........#####..',
    '.....########..',
    '..##########...',
    '.#########.....',
    '.######........']


def croisee():
    st = {'bord': 'rouge_sable', 'metal': 'sable', 'fond': 'ecaille', 'greve': 'rouge_sable', 'dome': 'dome'}
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.5, -8.6, -4.5, 9.0, 3.2, 9.0, 'rouge'),
        (-4.5, -5.4, 0.0, 9.0, 5.2, 4.5, 'rouge'),
        (-4.3, -5.5, -4.3, 8.6, 5.3, 0.4, 'visiere'),
        (-3.6, -10.0, -3.4, 7.2, 1.5, 7.2, 'rouge'), (-2.5, -11.2, -2.3, 5.0, 1.3, 5.0, 'rouge'),
        (-4.8, -6.3, -4.9, 9.6, 0.9, 9.7, 'sable'),
        (-0.5, -11.4, -3.4, 1.0, 2.0, 1.4, 'sable'), (-0.5, -8.7, -4.95, 1.0, 5.6, 0.8, 'sable'),
        (-1.3, -8.3, -5.0, 2.6, 1.7, 0.7, 'sable'), (-0.8, -8.0, -5.3, 1.6, 1.1, 0.6, 'emeraude'),
        (-1.0, -14.2, -1.0, 2.0, 3.1, 2.0, 'sable'), (-1.4, -13.0, -1.4, 2.8, 0.7, 2.8, 'sable'), (-1.4, -14.8, -1.4, 2.8, 0.8, 2.8, 'sable'),
    ])
    joue = plaque('joueD', (-4.6, -5.4, -4.7), (0, 0, -0.07), (-0.2, 0, 0, 2.7, 3.6, 0.9, 'sable'), (0.1, 3.4, 0.05, 1.7, 2.6, 0.8, 'sable'),
                  (-0.2, 0, 0.9, 0.8, 5.6, 4.2, 'rouge_sable'))
    sourc = [plaque('sourcil%dD' % k, (-1.0 - 1.0 * k, -8.5 + 0.25 * k, -4.75), (0, 0, -0.32 - 0.2 * k), (-0.2, -1.9 + 0.3 * k, -0.2, 0.42, 2.2 - 0.3 * k, 0.5, 'sable'))
             for k in range(3)]
    # tenons, puis le grand ornement : plaque taupe bordee de sable
    ail = plaque('ornementD', (-6.6, -5.0, 0.2), (0.0, 0.10, 0.0))
    ail.boites = decoupe(ORNEMENT, -10.8, -17.4, 0, 1.0, 0.92, 'z', 'taupe_grave', 'sable', 0.6)
    tenon = plaque('tenonD', (-4.6, -5.6, 0.2), (0, 0, 0), (-3.2, -0.6, -0.7, 3.2, 1.2, 1.4, 'sable'), (-3.2, 2.0, -0.6, 3.2, 0.9, 1.2, 'sable'))
    moyeu = plaque('moyeuD', (-4.6, -4.6, 0.4), (0, 0, 0), (-1.5, -1.6, -1.6, 1.6, 3.2, 3.2, 'sable'), (-1.9, -0.8, -0.8, 0.6, 1.6, 1.6, 'rubis'))
    pl = [chaine('plumeM', (0, -14.6, 0.0), [(4.0, 2.4, 2.2, 1.05), (4.4, 3.2, 2.4, -0.62), (5.0, 3.0, 2.2, -0.72), (5.2, 2.4, 1.8, -0.55), (4.4, 1.4, 1.2, -0.25)], 'crin'),
          chaine('plumeD', (-0.7, -14.4, 0.2), [(3.8, 2.0, 2.2, 0.95), (4.2, 2.6, 2.3, -0.66), (4.8, 2.5, 2.0, -0.74), (4.8, 2.0, 1.6, -0.40), (3.6, 1.1, 1.0, 0.0)], 'crin', (-0.16, 0.12)),
          chaine('plumeNoireD', (-0.5, -13.9, 0.3), [(3.4, 2.0, 1.8, 0.70), (3.8, 2.4, 1.8, -0.62), (4.2, 2.2, 1.6, -0.70), (3.8, 1.4, 1.1, -0.28)], 'crinN', (-0.10, 0.05))]
    pl += [miroir(p, p.nom[:-1] + 'G') for p in pl[1:]]
    tete.enfants = [joue, miroir(joue, 'joueG'), ail, miroir(ail, 'ornementG'), tenon, miroir(tenon, 'tenonG'), moyeu, miroir(moyeu, 'moyeuG')]
    for s in sourc:
        tete.enfants += [s, miroir(s, s.nom[:-1] + 'G')]
    tete.enfants += pl

    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.4, -0.2, -2.6, 8.8, 7.0, 5.2, 'rouge_sable'), (-4.2, 6.7, -2.5, 8.4, 1.5, 5.0, 'lamelle'), (-4.1, 8.1, -2.4, 8.2, 2.6, 4.8, 'ecaille'),
    ])
    pec = plaque('pecD', (-0.3, 0.7, -2.6), (0, 0.14, 0.05), (-4.0, 0, -0.5, 4.0, 5.2, 0.9, 'rouge'))
    col = plaque('colD', (-2.0, -0.2, 0.2), (0, 0, -0.42), (-3.9, -1.0, -3.7, 3.9, 0.9, 7.2, 'rouge_sable'), (-4.3, -1.7, -3.9, 0.8, 1.8, 7.6, 'sable'))
    dos = plaque('dosM', (0, 0.2, 2.6), (0.05, 0, 0), (-3.9, 0, 0, 7.8, 5.2, 1.0, 'rouge_sable'), (-2.7, 5.0, 0, 5.4, 2.0, 0.9, 'rouge_sable'), (-1.3, 6.8, 0, 2.6, 1.6, 0.8, 'rouge_sable'),
                 (-0.6, 1.0, 0.8, 1.2, 1.2, 0.7, 'emeraude'), (-0.3, 2.6, 0.8, 0.6, 4.6, 0.5, 'sable'), (-1.7, 3.6, 0.8, 3.4, 0.5, 0.5, 'sable'), (-1.2, 5.0, 0.8, 2.4, 0.5, 0.5, 'sable'))
    corps.enfants = [pec, miroir(pec, 'pecG'), col, miroir(col, 'colG'), dos, croix()]

    bras = bras_commun(st)
    ep = plaque('epauleD', (-0.4, -2.9, 0), (0, 0, -0.26), (-4.2, -0.9, -3.3, 5.2, 2.4, 6.6, 'rouge_sable'), (-3.5, -1.5, -2.5, 3.9, 0.8, 5.0, 'dome'))
    ep2 = plaque('epaule2D', (-2.6, -0.8, 0), (0, 0, -0.10), (-1.7, 0, -2.95, 2.4, 2.4, 5.9, 'rouge_sable'))
    ep3 = plaque('epaule3D', (-2.7, 1.5, 0), (0, 0, -0.02), (-1.3, 0, -2.7, 1.8, 1.9, 5.4, 'rouge_sable'))
    ep.enfants = [plaque('nervure%dD' % k, (-4.0, -0.9, -2.2 + 1.45 * k), (0, 0, -0.62), (-0.35, -2.0 + 0.35 * abs(k - 1.5), -0.3, 0.7, 2.4, 0.6, 'sable')) for k in range(4)]
    bras.enfants += [ep, ep2, ep3]

    ceinture = Piece('armorBelt', (0, 0, 0), boites=[(-4.5, 9.9, -2.7, 9.0, 1.4, 5.4, 'cuir'), (-1.0, 9.6, -3.2, 2.0, 1.9, 0.7, 'sable'), (-0.6, 10.0, -3.5, 1.2, 1.1, 0.5, 'rubis')])
    boucle = plaque('boucleD', (-2.7, 10.6, -2.9), (0, 0, 0), (-0.95, -0.95, -0.3, 1.9, 1.9, 0.6, 'sable'), (-0.55, -0.55, -0.55, 1.1, 1.1, 0.5, 'emeraude'),
                    (-0.2, 0.9, -0.2, 0.4, 1.6, 0.3, 'sable'), (-0.8, 1.5, -0.2, 1.6, 0.4, 0.3, 'sable'), (-0.55, 2.4, -0.2, 1.1, 1.1, 0.3, 'sable'))
    tab = plaque('tabardM', (0, 11.1, -3.15), (-0.08, 0, 0), (-2.1, 0, 0, 4.2, 11.0, 0, 'tabard'))
    tabd = plaque('tabarddosM', (0, 11.1, 2.8), (0.08, 0, 0), (-3.0, 0, 0, 6.0, 9.0, 0, 'tabard_uni'))
    ceinture.enfants = [boucle, miroir(boucle, 'boucleG'), tab, tabd]
    st['botte'] = [pique('eperonD', (-0.1, 10.2, 2.4), (-1.75, 0, 0), 3.0, 1.1, 'sable')]
    jambe, botte = jambes_et_bottes(st)
    return assembler(tete, corps, bras, ceinture, jambe, botte)


# ---------------------------------------------------------------- armure 2 : la garde noire
CRETE = [
    '....######....',
    '..#########...',
    '###########...',
    '.#########....',
    '...######.....',
    '...#######....',
    '...##########.',
    '...#########..',
    '...######.....',
    '..#######.....',
    '..###########.',
    '..##########..',
    '..#######.....',
    '.#########....',
    '############..',
    '##############']


def garde():
    st = {'bord': 'rouge_noir', 'metal': 'noir', 'fond': 'ecaille', 'greve': 'rouge_noir', 'dome': 'dome'}
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.5, -8.6, -4.5, 9.0, 3.4, 9.0, 'rouge'), (-4.5, -5.2, 0.0, 9.0, 5.0, 4.5, 'rouge'),
        (-4.3, -5.4, -4.3, 8.6, 5.2, 0.4, 'visiere'), (-3.7, -9.7, -3.6, 7.4, 1.2, 7.5, 'rouge'),
        (-0.8, -10.3, -4.0, 1.6, 0.8, 8.6, 'noir'), (-0.8, -9.4, 4.0, 1.6, 6.0, 0.9, 'noir'),
        (-4.8, -6.2, -4.9, 9.6, 0.8, 9.7, 'taupe'),
        (-0.55, -8.9, -5.0, 1.1, 6.6, 0.8, 'noir'), (-1.2, -8.6, -5.1, 2.4, 2.0, 0.7, 'noir'), (-0.75, -8.25, -5.45, 1.5, 1.3, 0.6, 'emeraude'),
        (-4.95, -5.0, 0.4, 0.6, 3.0, 3.0, 'noir'), (4.35, -5.0, 0.4, 0.6, 3.0, 3.0, 'noir'),
        (-5.2, -4.3, 1.1, 0.4, 1.6, 1.6, 'emeraude'), (4.8, -4.3, 1.1, 0.4, 1.6, 1.6, 'emeraude'),
    ])
    # garde-joues longs, en pointe, comme un casque antique
    joue = plaque('joueD', (-4.6, -5.4, -4.75), (0, 0, -0.04), (-0.2, 0, 0, 3.3, 3.0, 0.9, 'taupe_noir'), (0.0, 2.9, 0, 2.7, 2.4, 0.85, 'taupe_noir'), (0.5, 5.2, 0, 1.7, 1.5, 0.8, 'taupe_noir'),
                  (-0.2, 0, 0.9, 0.8, 5.4, 4.0, 'rouge_noir'))
    joue.enfants = [plaque('clouHautD', (1.5, 1.3, -0.1), (0, 0, 0), (-0.45, -0.45, -0.3, 0.9, 0.9, 0.5, 'rubis')), plaque('clouBasD', (1.35, 5.0, -0.1), (0, 0, 0), (-0.45, -0.45, -0.3, 0.9, 0.9, 0.5, 'rubis'))]
    rayon = [plaque('diademe%dD' % k, (-1.3 - 1.0 * k, -6.2, -4.9), (0, 0, -0.18 - 0.17 * k), (-0.22, -2.6 + 0.45 * k, -0.2, 0.45, 2.7 - 0.45 * k, 0.5, 'taupe')) for k in range(3)]
    crete = plaque('creteM', (0, -9.9, 0.2), (-0.10, 0, 0))
    crete.boites = decoupe(CRETE, -4.4, -12.3, 0, 1.5, 0.8, 'x', 'noir_grave', 'noir')
    cri = [chaine('criniereM', (0, -11.6, 4.4), [(3.4, 2.6, 2.2, -0.15), (4.6, 3.8, 2.3, -0.62), (5.4, 4.4, 2.1, -0.42), (5.2, 3.6, 1.6, -0.12), (3.4, 2.0, 1.0, 0.10)], 'crin'),
           chaine('criniereD', (-0.8, -10.8, 4.4), [(3.2, 1.8, 1.8, -0.35), (4.4, 2.2, 1.8, -0.65), (5.0, 2.0, 1.5, -0.30), (4.2, 1.2, 1.0, -0.05)], 'crin', (-0.28, 0.1))]
    cri.append(miroir(cri[1], 'criniereG'))
    tete.enfants = [joue, miroir(joue, 'joueG'), crete] + cri
    for r in rayon:
        tete.enfants += [r, miroir(r, r.nom[:-1] + 'G')]

    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.4, -0.2, -2.6, 8.8, 7.0, 5.2, 'ecaille'), (-4.3, 6.6, -2.6, 8.6, 1.5, 5.2, 'lamelle_noir'), (-4.2, 8.0, -2.5, 8.4, 1.4, 5.0, 'lamelle_noir'), (-4.1, 9.3, -2.4, 8.2, 1.3, 4.8, 'lamelle_noir'),
    ])
    pec = plaque('pecD', (-0.1, 0.4, -2.7), (0, 0.16, 0.06), (-4.2, 0, -0.7, 4.2, 5.0, 1.1, 'rouge_noir'))
    gorge = plaque('gorgeM', (0, -0.8, -2.7), (0.18, 0, 0), (-3.0, 0, -0.9, 6.0, 1.5, 1.2, 'noir'), (-2.0, 1.4, -0.9, 4.0, 1.0, 1.1, 'noir'))
    serre = [plaque('griffe%dD' % k, (-0.4 - 0.3 * k, 3.2 + 1.2 * k, -3.7), (0, 0.1, 0.75 - 0.2 * k), (-3.2 + 0.5 * k, -0.3, -0.3, 3.2 - 0.5 * k, 0.6, 0.6, 'taupe')) for k in range(3)]
    j = plaque('joyauM', (0, 3.0, -3.7), (0, 0, math.pi / 4), (-1.3, -1.3, -0.3, 2.6, 2.6, 0.8, 'taupe'), (-0.85, -0.85, -0.75, 1.7, 1.7, 0.7, 'emeraude'))
    colD = plaque('colD', (-2.2, -0.4, 0.4), (0, 0, -0.30), (-2.6, -2.2, -3.4, 0.9, 3.0, 6.8, 'rouge_noir'))
    dos = plaque('dosM', (0, 0, 2.6), (0.03, 0, 0), (-4.0, 0, 0, 8.0, 4.0, 1.2, 'rouge_noir'), (-0.6, 0.6, 1.0, 1.2, 9.4, 0.7, 'noir'))
    dos.enfants = [plaque('vertebre%dM' % k, (0, 1.4 + 1.9 * k, 1.5), (0.5, 0, 0), (-1.1 + 0.12 * k, -0.4, -0.2, 2.2 - 0.24 * k, 0.8, 0.9, 'taupe')) for k in range(5)]
    cape = plaque('capeM', (0, 1.6, 4.4), (0.10, 0, 0), (-4.7, 0, 0, 9.4, 17.0, 0, 'cape'))
    corps.enfants = [pec, miroir(pec, 'pecG'), gorge, j, colD, miroir(colD, 'colG'), dos, cape]
    for s in serre:
        corps.enfants += [s, miroir(s, s.nom[:-1] + 'G')]

    bras = bras_commun(st)
    # epaulieres larges, relevees en pointe
    ep = plaque('epauleD', (-0.2, -3.0, 0), (0, 0, 0.10), (-4.8, -0.7, -3.4, 5.6, 1.9, 6.8, 'rouge_noir'), (-3.6, -1.4, -2.6, 4.0, 0.9, 5.2, 'dome'))
    pointe = plaque('pointeD', (-4.6, 0.2, 0), (0, 0, 0.42), (-2.4, -0.7, -2.7, 2.6, 1.3, 5.4, 'rouge_noir'), (-3.6, -0.5, -1.7, 1.3, 0.9, 3.4, 'noir'), (-4.5, -0.3, -0.8, 1.0, 0.6, 1.6, 'noir'))
    ep.enfants = [pointe]
    ep2 = plaque('epaule2D', (-2.5, -1.0, 0), (0, 0, -0.06), (-1.5, 0, -3.0, 2.2, 2.6, 6.0, 'rouge_noir'))
    ep3 = plaque('epaule3D', (-2.5, 1.4, 0), (0, 0, 0), (-1.2, 0, -2.75, 1.7, 2.0, 5.5, 'rouge_noir'))
    bras.enfants += [ep, ep2, ep3]

    ceinture = Piece('armorBelt', (0, 0, 0), boites=[(-4.6, 10.3, -2.8, 9.2, 1.5, 5.6, 'cuir'), (-1.6, 10.0, -3.4, 3.2, 2.1, 0.8, 'noir'), (-0.8, 10.4, -3.75, 1.6, 1.3, 0.5, 'emeraude')])
    lame1 = plaque('panM', (0, 11.8, -3.2), (-0.10, 0, 0), (-1.7, 0, 0, 3.4, 8.6, 0, 'pan_rouge'))
    ruban = plaque('rubanD', (-2.3, 11.6, -3.05), (-0.06, 0, 0.06), (-0.6, 0, 0, 1.2, 9.4, 0, 'ruban'))
    ceinture.enfants = [lame1, ruban, miroir(ruban, 'rubanG')]
    st['botte'] = [pique('eperonD', (-0.1, 10.2, 2.4), (-1.75, 0, 0), 3.4, 1.2, 'noir'), pique('molletD', (-0.1, 8.2, 2.4), (-1.35, 0, 0), 2.6, 1.0, 'noir')]
    jambe, botte = jambes_et_bottes(st)
    return assembler(tete, corps, bras, ceinture, jambe, botte)


def assembler(tete, corps, bras, ceinture, jambe, botte):
    return {'tete': [tete], 'corps': [corps, bras, miroir(bras, 'armorLeftArm')], 'ceinture': [ceinture],
            'jambes': [jambe, miroir(jambe, 'armorLeftLeg')], 'bottes': [botte, miroir(botte, 'armorLeftBoot')]}


# ---------------------------------------------------------------- matieres
def metal(Q, t, ombre, base, vif, graine):
    c = melange(base, ombre, np.clip(np.asarray(t) * 0.8 - 0.1, 0, 1))
    c = melange(c, vif, np.clip(0.75 - np.asarray(t) * 3.0, 0, 0.75))
    return c * (0.90 + 0.18 * bruit(Q, 2.2, graine))[:, None]


def laque(Q, t, graine=0):
    """Rouge verni : reflet en haut, ombre en bas, quelques rayures."""
    f = fbm(Q, 0.5, graine)
    c = melange(ROUGE, ROUGE_NOIR, np.clip(t * 0.65 - 0.05 + 0.35 * (f - 0.5), 0, 1))
    c = melange(c, ROUGE_VIF, np.clip(0.62 - np.abs(t - 0.16) * 4.0, 0, 0.62))
    return c * (0.94 + 0.12 * bruit(Q, 2.0, graine + 1))[:, None]


def joyau(a, b, lw, lh, clair, fonce):
    d = np.hypot(a - lw * 0.38, b - lh * 0.32) / (0.72 * math.hypot(lw, lh))
    return melange(clair, fonce, np.clip(d * 1.7, 0, 1))


# un embleme a nous : une goutte dans un croissant
EMBLEME = ['...x...', '..xx...', '..xxx..', '.xx.xx.', '.x.x.x.', 'x..x..x', 'x.xxx.x', 'xx...xx', '.xxxxx.', '...x...', '..x.x..', '...x...']


def poser(rgb, a, b, x0, y0, pas, dessin, couleur):
    i, j = np.floor((a - x0) / pas).astype(int), np.floor((b - y0) / pas).astype(int)
    for y, li in enumerate(dessin):
        for x, ch in enumerate(li):
            if ch == 'x':
                rgb[(i == x) & (j == y)] = couleur


def peindre_point(mat, P, n, Pg, a, b, lw, lh):
    N = len(P)
    Q = Pg * np.array([1, -1, 1])
    alpha = np.full(N, 255.0)
    t = b / max(lh, 1e-6)
    vertical = abs(n[0, 1]) < 0.6
    if not vertical:
        t = np.full(N, 0.05 if n[0, 1] > 0 else 0.95)
    devant = n[0, 2] < -0.6
    if mat.startswith(('rouge', 'dome', 'lamelle')):
        rgb = laque(Q, t, 3)
        if mat == 'dome':
            d = np.hypot((a - lw * 0.4) / lw, (b - lh * 0.35) / lh)
            rgb = melange(rgb, ROUGE_VIF, np.clip(0.8 - d * 2.2, 0, 0.8))
        if mat.startswith('lamelle') and vertical:
            rgb[b < 0.5] *= 0.55
            m = lh - b < 0.5
            cs = (TAUPE_OMBRE, TAUPE, TAUPE_VIF) if mat.endswith('noir') else (SABLE_OMBRE, SABLE, SABLE_VIF)
            rgb[m] = metal(Q[m], np.full(m.sum(), 0.4), *cs, 5)
        if mat in ('rouge_sable', 'rouge_noir') and lw > 1.4 and lh > 1.4:
            d = np.minimum(np.minimum(a, lw - a), np.minimum(b, lh - b))
            m = d < 0.5
            cs = (SABLE_OMBRE, SABLE, SABLE_VIF) if mat == 'rouge_sable' else (NOIR_OMBRE, NOIR, NOIR_CLAIR)
            rgb[m] = metal(Q[m], t[m], *cs, 5)
            rgb[(d >= 0.5) & (d < 1.0)] *= 0.72
    elif mat == 'sable':
        rgb = metal(Q, t, SABLE_OMBRE, SABLE, SABLE_VIF, 5)
    elif mat in ('taupe', 'taupe_grave', 'taupe_noir'):
        rgb = metal(Q, t * 0.8 if mat != 'taupe_grave' else 0.25 + 0.5 * fbm(Q, 0.4, 51), TAUPE_OMBRE, TAUPE, TAUPE_VIF, 6)
        if mat == 'taupe_noir':
            m = (np.minimum(a, lw - a) < 0.5) & vertical
            rgb[m] = metal(Q[m], t[m], NOIR_OMBRE, NOIR, NOIR_CLAIR, 5)
    elif mat in ('noir', 'noir_grave'):
        rgb = metal(Q, t * 0.8 if mat == 'noir' else 0.3 + 0.5 * fbm(Q, 0.5, 9), NOIR_OMBRE, NOIR, NOIR_CLAIR, 9)
    elif mat == 'ecaille':
        r = np.floor(b * 1.0).astype(int)
        u = (a + 0.5 * (r % 2)) % 1.0
        rgb = melange((104, 46, 48), ROUGE_NOIR, np.clip((b % 1.0) * 0.9, 0, 1))
        rgb[u < 0.5] *= 0.72
        rgb[(b % 1.0 < 0.5) & (u >= 0.5)] = (140, 70, 70)
    elif mat == 'visiere':
        rgb = np.tile(np.array((20, 18, 22), float), (N, 1)) * (0.8 + 0.5 * bruit(Q, 2, 3))[:, None]
        if devant:
            x, y = np.abs(Pg[:, 0]), Pg[:, 1]
            o = (x > 0.7) & (x < 2.6) & (y > -4.7) & (y < -3.4) & (y > -4.7 + 0.0 * x) & (y > -4.0 - (x - 0.7) * 0.45)
            rgb[o] = (10, 140, 66)
            rgb[o & (x < 1.8)] = (150, 240, 186)
            s = (y > -2.4) & (np.floor(a * 2).astype(int) % 2 == 0)
            rgb[s] = NOIR
    elif mat == 'emeraude':
        rgb = joyau(a, b, lw, lh, (96, 214, 138), (8, 104, 48))
    elif mat == 'rubis':
        rgb = joyau(a, b, lw, lh, (196, 128, 164), (104, 50, 82))
    elif mat == 'cuir':
        rgb = melange((26, 18, 22), (66, 42, 40), fbm(Q, 1.0, 3))
        rgb[(b < 0.5) | (lh - b < 0.5)] = NOIR_CLAIR
    elif mat.startswith('crin'):
        nr = mat[4] == 'N'
        meche = bruit(np.stack([Pg[:, 0] * 2.0, np.full(N, n[0, 1] * 3.0) + Pg[:, 1] * 0.12, Pg[:, 2] * 0.10], 1), 1.0, 15)
        rgb = melange((166, 178, 186), (226, 234, 236), np.clip(meche * 1.7 - 0.25, 0, 1))
        if nr:
            rgb = melange((16, 15, 22), (74, 74, 92), np.clip(meche * 1.6 - 0.3, 0, 1))
        else:
            rgb[meche < 0.24] = (110, 114, 124)
        rgb *= 0.92 if vertical else 1.0
    elif mat in ('tabard', 'tabard_uni', 'ruban', 'pan_rouge', 'cape'):
        pli = 0.5 + 0.5 * np.sin(a * (2.2 if lw < 5 else 1.7) + fbm(Q, 0.3, 61) * 3)
        if mat in ('pan_rouge', 'cape'):
            rgb = melange(ROUGE_NOIR, (140, 66, 64), pli * 0.9)
        else:
            rgb = melange(BLANC_OMBRE, BLANC, 0.25 + 0.75 * pli)
        rgb *= (1.03 - 0.18 * t)[:, None]
        if mat == 'tabard':
            poser(rgb, a, b, lw / 2 - 1.75, 1.6, 0.5, EMBLEME, (40, 40, 40))
            c = np.abs(a - lw / 2) < 0.5
            rgb[c & (b > 8.0) & (np.floor(b * 2).astype(int) % 2 == 0)] = ROUGE
        if mat == 'cape':
            poser(rgb, a, b, lw / 2 - 3.5, 3.0, 1.0, EMBLEME, TAUPE)
        bordure = np.minimum(a, lw - a) < 0.5
        if mat in ('tabard', 'pan_rouge', 'cape', 'tabard_uni'):
            rgb[bordure] = melange(SABLE, SABLE_OMBRE, t[bordure]) if mat.startswith('tabard') else melange(NOIR_CLAIR, NOIR, t[bordure])
        if mat == 'ruban':
            m = (np.floor(b * 1.0).astype(int) % 4 == 2) & (np.abs(a - lw / 2) < 0.4)
            rgb[m] = ROUGE
        # bas en queue d'hirondelle ou dechire
        if mat == 'cape':
            fin = lh * (0.84 + 0.16 * bruit(np.stack([np.floor(a), 0 * a, 0 * a], 1), 0.9, 62))
        elif mat in ('tabard', 'tabard_uni'):
            fin = lh - 2.4 * (1 - np.abs(a - lw / 2) / max(lw / 2, 1e-6))
        else:
            fin = lh - 1.8 * np.abs(a - lw / 2) / max(lw / 2, 1e-6)
        ourlet = fin - b < 0.7
        rgb[ourlet] = melange(rgb[ourlet], NOIR, np.full(ourlet.sum(), 0.75))
        alpha[b > fin] = 0
    else:
        raise ValueError(mat)
    return np.concatenate([np.clip(rgb, 0, 255), alpha[:, None]], 1)


MODELES = {'croisee': croisee, 'garde': garde}


def construire(nom):
    m = MODELES[nom]()
    tout = [p for k in ('tete', 'corps', 'ceinture', 'jambes', 'bottes') for p in m[k]]
    pos = F.ranger(F.toutes(tout))
    return m, tout, pos, G.peindre(tout, pos, peindre_point)
