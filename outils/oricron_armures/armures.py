"""Les deux armures d'oricron, refaites (dessins originaux, inspires des images du joueur).

- 'braise' : armure 1, le seigneur de braise. Lave craquelee, plaques rouges et or, deux grandes ailettes, plumet.
- 'lame'   : armure 2, la garde noire. Laque rouge et acier noir, haute crete en lame, longue criniere, cape.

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

ROUGE_NOIR, ROUGE, ROUGE_VIF = (44, 8, 14), (128, 20, 26), (214, 62, 48)
OR_OMBRE, OR, OR_VIF = (92, 58, 34), (204, 160, 100), (255, 236, 190)
NOIR_OMBRE, NOIR, NOIR_CLAIR = (12, 12, 18), (38, 37, 48), (104, 104, 124)
CHARBON, BRAISE, FEU, SOLEIL = (30, 10, 12), (196, 48, 14), (255, 134, 28), (255, 232, 140)
IVOIRE_OMBRE, IVOIRE = (150, 140, 134), (244, 238, 226)


# ---------------------------------------------------------------- formes decoupees
def decoupe(dessin, x0, y0, z0, ep, u=1.0, axe='z', corps='noir', bord='or', ep_bord=0.3):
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


def pique(nom, pivot, rot, lo, la, mat='or'):
    p = Piece(nom, pivot, rot)
    p.boites = [(-la / 2, -lo * 0.5, -la / 2, la, lo * 0.5, la, mat), (-la * 0.32, -lo * 0.8, -la * 0.32, la * 0.64, lo * 0.3, la * 0.64, mat),
                (-la * 0.16, -lo, -la * 0.16, la * 0.32, lo * 0.2, la * 0.32, mat)]
    return p


FLAMME = ['.....#', '#....#', '#...##', '##.###', '.#.##.', '.####.', '#####.', '.#####', '..####', '...##.']


def flamme(nom, pivot, rot, u=0.7):
    p = Piece(nom, pivot, rot)
    p.boites = decoupe(FLAMME, -2.0, -10 * u, 0, 0.45, u, 'z', 'flamme', 'flamme', 0)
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


def cotes(metal, gemme):
    """L'arete de poitrine : une colonne et des cotes en chevron, avec un joyau."""
    base = plaque('areteM', (0, 0.6, -3.1), (0, 0, 0), (-0.45, 0.2, -0.55, 0.9, 7.0, 0.8, metal))
    ps = []
    for k, (y, lo, r) in enumerate([(0.5, 3.9, 0.50), (2.0, 3.6, 0.42), (3.5, 2.9, 0.34), (4.9, 2.1, 0.26)]):
        c = plaque('cote%dD' % k, (-0.2, y + 0.6, -0.35), (0, 0.10, r), (-lo, -0.3, -0.3, lo, 0.62, 0.62, metal), (-lo - 0.3, -0.55, -0.4, 0.6, 1.1, 0.8, metal))
        ps += [c, miroir(c, 'cote%dG' % k)]
    j = plaque('joyauM', (0, 2.3, -0.8), (0, 0, math.pi / 4), (-1.15, -1.15, -0.3, 2.3, 2.3, 0.7, metal), (-0.75, -0.75, -0.65, 1.5, 1.5, 0.7, gemme))
    base.enfants = ps + [j]
    return base


# ---------------------------------------------------------------- armure 1 : le seigneur de braise
AILETTE = [
    '###.........',
    '#####.......',
    '.######.....',
    '..######....',
    '#..######...',
    '###.######..',
    '.#########..',
    '...#######..',
    '#...######..',
    '###.######..',
    '.#########..',
    '...######...',
    '....######..',
    '.....#####..',
    '......#####.',
    '.......####.']


def braise():
    st = {'bord': 'rouge_or', 'metal': 'or', 'fond': 'lave', 'greve': 'rouge_or', 'dome': 'dome'}
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.5, -8.6, -4.5, 9.0, 3.2, 9.0, 'rouge'),
        (-4.5, -5.4, 0.0, 9.0, 5.2, 4.5, 'rouge'),
        (-4.3, -5.5, -4.3, 8.6, 5.3, 0.4, 'visiere'),
        (-3.6, -10.0, -3.4, 7.2, 1.5, 7.2, 'rouge'), (-2.5, -11.2, -2.3, 5.0, 1.3, 5.0, 'rouge'),
        (-4.8, -6.3, -4.9, 9.6, 0.9, 9.7, 'or'),
        (-0.5, -11.4, -3.4, 1.0, 2.0, 1.4, 'or'), (-0.5, -8.7, -4.95, 1.0, 5.6, 0.8, 'or'),
        (-1.3, -8.3, -5.0, 2.6, 1.7, 0.7, 'or'), (-0.8, -8.0, -5.3, 1.6, 1.1, 0.6, 'emeraude'),
        (-1.0, -14.2, -1.0, 2.0, 3.1, 2.0, 'or'), (-1.4, -13.0, -1.4, 2.8, 0.7, 2.8, 'or'), (-1.4, -14.8, -1.4, 2.8, 0.8, 2.8, 'or'),
    ])
    joue = plaque('joueD', (-4.6, -5.4, -4.7), (0, 0, -0.07), (-0.2, 0, 0, 2.7, 3.6, 0.9, 'or'), (0.1, 3.4, 0.05, 1.7, 2.6, 0.8, 'or'),
                  (-0.2, 0, 0.9, 0.8, 5.6, 4.2, 'rouge_or'))
    sourc = [plaque('sourcil%dD' % k, (-1.0 - 1.0 * k, -8.5 + 0.25 * k, -4.75), (0, 0, -0.32 - 0.2 * k), (-0.2, -1.9 + 0.3 * k, -0.2, 0.42, 2.2 - 0.3 * k, 0.5, 'or'))
             for k in range(3)]
    ail = plaque('ailetteD', (-4.9, -4.8, 0.4), (0.05, 0.26, 0.06))
    ail.boites = decoupe(AILETTE, -8.6, -9.6, 0, 1.0, 0.8, 'z', 'noir_grave', 'or')
    moyeu = plaque('moyeuD', (-4.6, -4.6, 0.4), (0, 0, 0), (-1.5, -1.6, -1.6, 1.6, 3.2, 3.2, 'or'), (-1.9, -0.8, -0.8, 0.6, 1.6, 1.6, 'rubis'))
    pend = plaque('pendantD', (-5.4, -3.0, 0.4), (0, 0, 0.1), (-0.2, 0, -0.2, 0.4, 1.6, 0.4, 'or'), (-0.6, 1.5, -0.6, 1.2, 1.4, 1.2, 'emeraude'))
    pl = [chaine('plumeM', (0, -14.6, 0.0), [(4.0, 2.4, 2.2, 1.05), (4.4, 3.2, 2.4, -0.62), (5.0, 3.0, 2.2, -0.72), (5.2, 2.4, 1.8, -0.55), (4.4, 1.4, 1.2, -0.25)], 'crin'),
          chaine('plumeD', (-0.7, -14.4, 0.2), [(3.8, 2.0, 2.2, 0.95), (4.2, 2.6, 2.3, -0.66), (4.8, 2.5, 2.0, -0.74), (4.8, 2.0, 1.6, -0.40), (3.6, 1.1, 1.0, 0.0)], 'crin', (-0.16, 0.12)),
          chaine('plumeNoireD', (-0.5, -13.9, 0.3), [(3.4, 2.0, 1.8, 0.70), (3.8, 2.4, 1.8, -0.62), (4.2, 2.2, 1.6, -0.70), (3.8, 1.4, 1.1, -0.28)], 'crinN', (-0.10, 0.05))]
    pl += [miroir(p, p.nom[:-1] + 'G') for p in pl[1:]]
    tete.enfants = [joue, miroir(joue, 'joueG'), ail, miroir(ail, 'ailetteG'), moyeu, miroir(moyeu, 'moyeuG'), pend, miroir(pend, 'pendantG')]
    for s in sourc:
        tete.enfants += [s, miroir(s, s.nom[:-1] + 'G')]
    tete.enfants += pl

    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.4, -0.2, -2.6, 8.8, 7.0, 5.2, 'lave'), (-4.15, 6.8, -2.4, 8.3, 4.0, 4.8, 'lave'),
    ])
    pec = plaque('pecD', (-0.3, 0.7, -2.6), (0, 0.14, 0.05), (-3.9, 0, -0.5, 3.8, 3.6, 0.9, 'lave'))
    col = plaque('colD', (-2.0, -0.2, 0.2), (0, 0, -0.42), (-3.9, -1.0, -3.7, 3.9, 0.9, 7.2, 'rouge_or'), (-4.3, -1.7, -3.9, 0.8, 1.8, 7.6, 'or'))
    dos = plaque('dosM', (0, 0.2, 2.6), (0.05, 0, 0), (-3.9, 0, 0, 7.8, 5.2, 1.0, 'rouge_or'), (-2.7, 5.0, 0, 5.4, 2.0, 0.9, 'rouge_or'), (-1.3, 6.8, 0, 2.6, 1.6, 0.8, 'rouge_or'),
                 (-0.6, 1.0, 0.8, 1.2, 1.2, 0.7, 'emeraude'), (-0.3, 2.6, 0.8, 0.6, 4.6, 0.5, 'or'), (-1.7, 3.6, 0.8, 3.4, 0.5, 0.5, 'or'), (-1.2, 5.0, 0.8, 2.4, 0.5, 0.5, 'or'))
    corps.enfants = [pec, miroir(pec, 'pecG'), col, miroir(col, 'colG'), dos, cotes('or', 'emeraude')]

    bras = bras_commun(st)
    ep = plaque('epauleD', (-0.4, -2.9, 0), (0, 0, -0.26), (-4.2, -0.9, -3.3, 5.2, 2.4, 6.6, 'rouge_or'), (-3.5, -1.5, -2.5, 3.9, 0.8, 5.0, 'dome'))
    ep2 = plaque('epaule2D', (-2.6, -0.8, 0), (0, 0, -0.10), (-1.7, 0, -2.95, 2.4, 2.4, 5.9, 'rouge_or'))
    ep3 = plaque('epaule3D', (-2.7, 1.5, 0), (0, 0, -0.02), (-1.3, 0, -2.7, 1.8, 1.9, 5.4, 'rouge_or'))
    ep.enfants = [plaque('nervure%dD' % k, (-4.0, -0.9, -2.2 + 1.45 * k), (0, 0, -0.62), (-0.35, -2.0 + 0.35 * abs(k - 1.5), -0.3, 0.7, 2.4, 0.6, 'or')) for k in range(4)]
    bras.enfants += [ep, ep2, ep3]

    ceinture = Piece('armorBelt', (0, 0, 0), boites=[(-4.5, 9.9, -2.7, 9.0, 1.4, 5.4, 'cuir'), (-1.0, 9.6, -3.2, 2.0, 1.9, 0.7, 'or'), (-0.6, 10.0, -3.5, 1.2, 1.1, 0.5, 'rubis')])
    boucle = plaque('boucleD', (-2.7, 10.6, -2.9), (0, 0, 0), (-0.95, -0.95, -0.3, 1.9, 1.9, 0.6, 'or'), (-0.55, -0.55, -0.55, 1.1, 1.1, 0.5, 'emeraude'),
                    (-0.2, 0.9, -0.2, 0.4, 1.6, 0.3, 'or'), (-0.8, 1.5, -0.2, 1.6, 0.4, 0.3, 'or'), (-0.55, 2.4, -0.2, 1.1, 1.1, 0.3, 'or'))
    tab = plaque('tabardM', (0, 11.1, -3.15), (-0.08, 0, 0), (-2.1, 0, 0, 4.2, 11.0, 0, 'tabard'))
    tabd = plaque('tabarddosM', (0, 11.1, 2.8), (0.08, 0, 0), (-3.0, 0, 0, 6.0, 9.0, 0, 'tabard_uni'))
    ceinture.enfants = [boucle, miroir(boucle, 'boucleG'), tab, tabd]
    st['botte'] = [flamme('feuD', (-2.4, 8.2, 0.6), (0, 0.5, -0.32), 0.62), flamme('feuBasD', (-2.2, 11.6, 2.4), (0, 1.0, -0.38), 0.5)]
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
        (-4.8, -6.2, -4.9, 9.6, 0.8, 9.7, 'or'),
        (-0.55, -8.9, -5.0, 1.1, 6.6, 0.8, 'or'), (-1.2, -8.6, -5.1, 2.4, 2.0, 0.7, 'or'), (-0.75, -8.25, -5.45, 1.5, 1.3, 0.6, 'rubis'),
        (-4.95, -5.0, 0.4, 0.6, 3.0, 3.0, 'noir'), (4.35, -5.0, 0.4, 0.6, 3.0, 3.0, 'noir'),
        (-5.2, -4.3, 1.1, 0.4, 1.6, 1.6, 'emeraude'), (4.8, -4.3, 1.1, 0.4, 1.6, 1.6, 'emeraude'),
    ])
    # garde-joues longs, en pointe, comme un casque antique
    joue = plaque('joueD', (-4.6, -5.4, -4.75), (0, 0, -0.04), (-0.2, 0, 0, 3.3, 3.0, 0.9, 'ivoire_or'), (0.0, 2.9, 0, 2.7, 2.4, 0.85, 'ivoire_or'), (0.5, 5.2, 0, 1.7, 1.5, 0.8, 'ivoire_or'),
                  (-0.2, 0, 0.9, 0.8, 5.4, 4.0, 'rouge_noir'))
    rayon = [plaque('diademe%dD' % k, (-1.3 - 1.0 * k, -6.2, -4.9), (0, 0, -0.18 - 0.17 * k), (-0.22, -2.6 + 0.45 * k, -0.2, 0.45, 2.7 - 0.45 * k, 0.5, 'or')) for k in range(3)]
    crete = plaque('creteM', (0, -9.9, 0.2), (-0.10, 0, 0))
    crete.boites = decoupe(CRETE, -4.4, -12.3, 0, 1.5, 0.8, 'x', 'noir_grave', 'noir')
    cri = [chaine('criniereM', (0, -11.6, 4.4), [(3.4, 2.6, 2.2, -0.15), (4.6, 3.8, 2.3, -0.62), (5.4, 4.4, 2.1, -0.42), (5.2, 3.6, 1.6, -0.12), (3.4, 2.0, 1.0, 0.10)], 'crin'),
           chaine('criniereD', (-0.8, -10.8, 4.4), [(3.2, 1.8, 1.8, -0.35), (4.4, 2.2, 1.8, -0.65), (5.0, 2.0, 1.5, -0.30), (4.2, 1.2, 1.0, -0.05)], 'crin', (-0.28, 0.1))]
    cri.append(miroir(cri[1], 'criniereG'))
    tete.enfants = [joue, miroir(joue, 'joueG'), crete] + cri
    for r in rayon:
        tete.enfants += [r, miroir(r, r.nom[:-1] + 'G')]

    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.4, -0.2, -2.6, 8.8, 7.0, 5.2, 'ecaille'), (-4.3, 6.6, -2.6, 8.6, 1.5, 5.2, 'lamelle'), (-4.2, 8.0, -2.5, 8.4, 1.4, 5.0, 'lamelle'), (-4.1, 9.3, -2.4, 8.2, 1.3, 4.8, 'lamelle'),
    ])
    pec = plaque('pecD', (-0.1, 0.4, -2.7), (0, 0.16, 0.06), (-4.2, 0, -0.7, 4.2, 5.0, 1.1, 'rouge_noir'))
    gorge = plaque('gorgeM', (0, -0.8, -2.7), (0.18, 0, 0), (-3.0, 0, -0.9, 6.0, 1.5, 1.2, 'noir'), (-2.0, 1.4, -0.9, 4.0, 1.0, 1.1, 'noir'))
    serre = [plaque('griffe%dD' % k, (-0.4 - 0.3 * k, 3.2 + 1.2 * k, -3.7), (0, 0.1, 0.75 - 0.2 * k), (-3.2 + 0.5 * k, -0.3, -0.3, 3.2 - 0.5 * k, 0.6, 0.6, 'or')) for k in range(3)]
    j = plaque('joyauM', (0, 3.0, -3.7), (0, 0, math.pi / 4), (-1.3, -1.3, -0.3, 2.6, 2.6, 0.8, 'or'), (-0.85, -0.85, -0.75, 1.7, 1.7, 0.7, 'emeraude'))
    colD = plaque('colD', (-2.2, -0.4, 0.4), (0, 0, -0.30), (-2.6, -2.2, -3.4, 0.9, 3.0, 6.8, 'rouge_noir'))
    dos = plaque('dosM', (0, 0, 2.6), (0.03, 0, 0), (-4.0, 0, 0, 8.0, 4.0, 1.2, 'rouge_noir'), (-0.6, 0.6, 1.0, 1.2, 9.4, 0.7, 'noir'))
    dos.enfants = [plaque('vertebre%dM' % k, (0, 1.4 + 1.9 * k, 1.5), (0.5, 0, 0), (-1.1 + 0.12 * k, -0.4, -0.2, 2.2 - 0.24 * k, 0.8, 0.9, 'or')) for k in range(5)]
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
    c = melange(base, ombre, np.clip(np.asarray(t) * 0.95, 0, 1))
    c = melange(c, vif, np.clip(0.75 - np.asarray(t) * 3.0, 0, 0.75))
    return c * (0.90 + 0.18 * bruit(Q, 2.2, graine))[:, None]


def laque(Q, t, graine=0):
    """Rouge verni : reflet en haut, ombre en bas, quelques rayures."""
    f = fbm(Q, 0.5, graine)
    c = melange(ROUGE, ROUGE_NOIR, np.clip(t * 0.9 + 0.35 * (f - 0.5), 0, 1))
    c = melange(c, ROUGE_VIF, np.clip(0.62 - np.abs(t - 0.16) * 4.0, 0, 0.62))
    return c * (0.94 + 0.12 * bruit(Q, 2.0, graine + 1))[:, None]


def lave(Q, graine=30):
    f = fbm(Q, 0.42, graine)
    c = melange(CHARBON, (84, 22, 20), np.clip(f * 1.2 - 0.1, 0, 1))
    # fissures : une seule famille de lignes, fines et continues, qui rougeoient autour
    d = np.abs(fbm(Q, 0.30, graine + 7) - 0.5)
    c = melange(c, BRAISE, np.clip(1 - d / 0.060, 0, 1) * 0.75)
    c[d < 0.020] = FEU
    c[d < 0.006] = SOLEIL
    return c


def joyau(a, b, lw, lh, clair, fonce):
    d = np.hypot(a - lw * 0.38, b - lh * 0.32) / (0.72 * math.hypot(lw, lh))
    return melange(clair, fonce, np.clip(d * 1.7, 0, 1))


# un embleme a nous : une goutte de feu dans un croissant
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
    if mat in ('rouge', 'rouge_or', 'rouge_noir', 'dome', 'lamelle'):
        rgb = laque(Q, t, 3)
        if mat == 'dome':
            d = np.hypot((a - lw * 0.4) / lw, (b - lh * 0.35) / lh)
            rgb = melange(rgb, ROUGE_VIF, np.clip(0.7 - d * 2.2, 0, 0.7))
        if mat == 'lamelle' and vertical:
            rgb[b < 0.5] *= 0.45
            m = lh - b < 0.5
            rgb[m] = metal(Q[m], np.full(m.sum(), 0.4), OR_OMBRE, OR, OR_VIF, 5)
        if mat in ('rouge_or', 'rouge_noir') and lw > 1.4 and lh > 1.4:
            d = np.minimum(np.minimum(a, lw - a), np.minimum(b, lh - b))
            m = d < 0.5
            cs = (OR_OMBRE, OR, OR_VIF) if mat == 'rouge_or' else (NOIR_OMBRE, NOIR, NOIR_CLAIR)
            rgb[m] = metal(Q[m], t[m], *cs, 5)
            fil = (d >= 0.5) & (d < 1.0)
            if mat == 'rouge_noir' and min(lw, lh) > 2.8:
                rgb[fil] = melange(rgb[fil], OR, np.full(fil.sum(), 0.6))
            else:
                rgb[fil] *= 0.55
    elif mat == 'or':
        rgb = metal(Q, t, OR_OMBRE, OR, OR_VIF, 5)
    elif mat in ('noir', 'noir_grave'):
        rgb = metal(Q, t * 0.8 if mat == 'noir' else 0.45 + 0.3 * fbm(Q, 0.5, 9), NOIR_OMBRE, NOIR, NOIR_CLAIR, 9)
        if mat == 'noir_grave':
            f = fbm(Q, 0.4, 51)
            rgb = melange(rgb, (96, 30, 26), np.clip(f - 0.35, 0, 0.5))
            v = np.abs(fbm(Q, 0.42, 88) - 0.5) < 0.022  # braises qui couvent dans le metal
            rgb[v] = melange(np.tile(np.array(BRAISE, float), (v.sum(), 1)), FEU, np.full(v.sum(), 0.3))
    elif mat == 'ivoire_or':
        rgb = melange(IVOIRE, IVOIRE_OMBRE, np.clip(t * 0.9 + 0.3 * (fbm(Q, 0.8, 6) - 0.5), 0, 1))
        m = np.minimum(a, lw - a) < 0.5
        rgb[m] = metal(Q[m], t[m], OR_OMBRE, OR, OR_VIF, 5)
    elif mat == 'lave':
        rgb = lave(Q)
    elif mat == 'ecaille':
        r = np.floor(b * 1.0).astype(int)
        u = (a + 0.5 * (r % 2)) % 1.0
        rgb = melange((58, 16, 22), NOIR_OMBRE, np.clip((b % 1.0) * 0.9, 0, 1))
        rgb[u < 0.5] *= 0.72
        rgb[(b % 1.0 < 0.5) & (u >= 0.5)] = (104, 32, 34)
    elif mat == 'visiere':
        rgb = np.tile(np.array((10, 5, 8), float), (N, 1)) * (0.8 + 0.5 * bruit(Q, 2, 3))[:, None]
        if devant:
            x, y = np.abs(Pg[:, 0]), Pg[:, 1]
            o = (x > 0.7) & (x < 2.6) & (y > -4.7) & (y < -3.4) & (y > -4.7 + 0.0 * x) & (y > -4.0 - (x - 0.7) * 0.45)
            rgb[o] = FEU
            rgb[o & (x < 1.8)] = SOLEIL
            s = (y > -2.2) & (x < 1.6)
            rgb[s] = melange(rgb[s], BRAISE, np.clip((y[s] + 2.2) * 0.35, 0, 0.7))
    elif mat == 'emeraude':
        rgb = joyau(a, b, lw, lh, (176, 255, 222), (4, 92, 84))
    elif mat == 'rubis':
        rgb = joyau(a, b, lw, lh, (255, 176, 226), (110, 14, 84))
    elif mat == 'cuir':
        rgb = melange((26, 18, 22), (66, 42, 40), fbm(Q, 1.0, 3))
        rgb[(b < 0.5) | (lh - b < 0.5)] = OR_OMBRE
    elif mat.startswith('crin'):
        nr = mat[4] == 'N'
        meche = bruit(np.stack([Pg[:, 0] * 2.0, np.full(N, n[0, 1] * 3.0) + Pg[:, 1] * 0.12, Pg[:, 2] * 0.10], 1), 1.0, 15)
        rgb = melange((134, 136, 156), (250, 250, 255), np.clip(meche * 1.7 - 0.25, 0, 1))
        if nr:
            rgb = melange((16, 15, 22), (74, 74, 92), np.clip(meche * 1.6 - 0.3, 0, 1))
        else:
            rgb[meche < 0.24] = (62, 62, 78)
        rgb *= 0.92 if vertical else 1.0
    elif mat == 'flamme':
        h = np.clip((-(P[:, 1]) - 0.2) / 6.4, 0, 1)
        h = h + 0.18 * (fbm(Q, 0.7, 70) - 0.5)
        rgb = melange(SOLEIL, FEU, np.clip(h * 2.4, 0, 1))
        rgb = melange(rgb, BRAISE, np.clip(h * 2.4 - 0.9, 0, 1))
        rgb = melange(rgb, (70, 10, 16), np.clip(h * 3.0 - 2.0, 0, 0.9))
    elif mat in ('tabard', 'tabard_uni', 'ruban', 'pan_rouge', 'cape'):
        pli = 0.5 + 0.5 * np.sin(a * (2.2 if lw < 5 else 1.7) + fbm(Q, 0.3, 61) * 3)
        if mat in ('pan_rouge', 'cape'):
            rgb = melange((52, 8, 22), (138, 24, 40), pli * 0.9)
        else:
            rgb = melange(IVOIRE_OMBRE, IVOIRE, 0.25 + 0.75 * pli)
        rgb *= (1.03 - 0.18 * t)[:, None]
        if mat == 'tabard':
            poser(rgb, a, b, lw / 2 - 1.75, 1.6, 0.5, EMBLEME, (30, 18, 26))
            c = np.abs(a - lw / 2) < 0.5
            rgb[c & (b > 8.0) & (np.floor(b * 2).astype(int) % 2 == 0)] = (140, 24, 30)
        if mat == 'cape':
            poser(rgb, a, b, lw / 2 - 3.5, 3.0, 1.0, EMBLEME, OR)
        bordure = np.minimum(a, lw - a) < 0.5
        if mat in ('tabard', 'pan_rouge', 'cape', 'tabard_uni'):
            rgb[bordure] = melange(OR, OR_OMBRE, t[bordure])
        if mat == 'ruban':
            m = (np.floor(b * 1.0).astype(int) % 4 == 2) & (np.abs(a - lw / 2) < 0.4)
            rgb[m] = (140, 24, 30)
        # bas en queue d'hirondelle ou dechire et brule
        if mat == 'cape':
            fin = lh * (0.84 + 0.16 * bruit(np.stack([np.floor(a), 0 * a, 0 * a], 1), 0.9, 62))
        elif mat in ('tabard', 'tabard_uni'):
            fin = lh - 2.4 * (1 - np.abs(a - lw / 2) / max(lw / 2, 1e-6))
        else:
            fin = lh - 1.8 * np.abs(a - lw / 2) / max(lw / 2, 1e-6)
        if mat != 'ruban':
            feu = fin - b
            rgb[feu < 1.5] = melange(rgb[feu < 1.5], (44, 14, 14), np.full((feu < 1.5).sum(), 0.7))
            rgb[feu < 0.6] = FEU
        alpha[b > fin] = 0
    else:
        raise ValueError(mat)
    return np.concatenate([np.clip(rgb, 0, 255), alpha[:, None]], 1)


MODELES = {'braise': braise, 'lame': garde}


def construire(nom):
    m = MODELES[nom]()
    tout = [p for k in ('tete', 'corps', 'ceinture', 'jambes', 'bottes') for p in m[k]]
    pos = F.ranger(F.toutes(tout))
    return m, tout, pos, G.peindre(tout, pos, peindre_point)
