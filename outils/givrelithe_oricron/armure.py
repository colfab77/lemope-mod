"""Armure de givrelithe, refaite de zero : acier noir gele, cristaux de glace, fourrure de yeti
et coeur de yeti serti dans le plastron. Decrit les pieces, range les UV et peint la texture.
Reprend le moteur de outils/armure_papillon/fabriquer.py (boites ModelRenderer, atlas, miroir).
"""
import importlib.util as iu
import math
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'dragon_royal'))
sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
from peinture import bruit, fbm  # noqa: E402

_sp = iu.spec_from_file_location('moteur_armure', os.path.join(ICI, '..', 'armure_papillon', 'fabriquer.py'))
F = iu.module_from_spec(_sp)
_sp.loader.exec_module(F)
F.TW, F.TH = 128, 128
Piece, miroir, melange = F.Piece, F.miroir, F.melange
K = F.K

ACIER_OMBRE = (16, 22, 38)
ACIER = (38, 52, 80)
ACIER_CLAIR = (92, 120, 156)
ARGENT = (150, 170, 192)
ARGENT_OMBRE = (58, 72, 98)
GLACE_FOND = (18, 66, 136)
GLACE = (70, 168, 226)
GLACE_VIVE = (206, 246, 255)
POIL = (226, 232, 238)
POIL_OMBRE = (122, 138, 160)
CUIR = (34, 28, 36)

_n = [0]


def eclat(pivot, rot, longueur, largeur, cote='D'):
    """Cristal effile : trois segments de plus en plus fins, tournes de 45 degres sur leur axe."""
    _n[0] += 1
    k = _n[0]
    a, b, c = longueur * 0.45, longueur * 0.33, longueur * 0.22
    l1, l2, l3 = largeur, largeur * 0.72, largeur * 0.4
    base = Piece('eclat%d%s' % (k, cote), pivot, rot)
    taille = Piece('taille%d%s' % (k, cote), (0, 0, 0), (0, math.pi / 4, 0), boites=[
        (-l1 / 2, -a, -l1 / 2, l1, a, l1, 'glace0'),
        (-l2 / 2, -a - b, -l2 / 2, l2, b, l2, 'glace1'),
        (-l3 / 2, -longueur, -l3 / 2, l3, c, l3, 'glace2')])
    base.enfants = [taille]
    return base


def plaque(nom, pivot, rot, *boites):
    return Piece(nom, pivot, rot, boites=list(boites))


def modele():
    _n[0] = 0
    # ------------------------------------------------ heaume ferme, couronne de glace
    tete = Piece('armorHead', (0, 0, 0), boites=[
        (-4.6, -8.7, -4.6, 9.2, 3.4, 9.2, 'acier'),
        (-4.6, -5.3, 0.2, 9.2, 5.0, 4.4, 'acier'),
        (-4.3, -5.4, -4.35, 8.6, 5.0, 0.4, 'visiere'),
        (-4.9, -6.4, -5.0, 9.8, 1.3, 9.9, 'bandeau'),
        (-0.6, -6.6, -5.5, 1.2, 4.6, 1.0, 'argent'),
        (-0.7, -9.5, -4.2, 1.4, 0.9, 8.6, 'argent'),
        (-0.9, -7.4, -5.55, 1.8, 1.8, 0.7, 'gemme'),
    ])
    joue = plaque('joueD', (-4.7, -5.2, -4.8), (0, 0, -0.10),
                  (-0.2, 0, 0, 2.5, 5.4, 0.9, 'acier_bord'), (-0.2, 0, 0.9, 0.9, 4.9, 4.4, 'acier_bord'))
    corne = plaque('corneD', (-4.6, -6.6, -0.6), (0.0, 0.15, -1.25), (-1.4, -3.2, -1.4, 2.8, 3.6, 2.8, 'corne0'))
    corne2 = plaque('corneBD', (0, -2.9, 0), (0, 0, 0.55), (-0.9, -3.6, -0.9, 1.8, 3.8, 1.8, 'corne1'))
    corne3 = plaque('corneCD', (0, -3.3, 0), (0, 0, 0.5), (-0.55, -3.8, -0.55, 1.1, 4.0, 1.1, 'corne2'))
    corne4 = plaque('corneDD', (0, -3.6, 0), (0, 0, 0.3), (-0.3, -2.6, -0.3, 0.6, 2.8, 0.6, 'glace2'))
    corne3.enfants = [corne4]
    corne2.enfants = [corne3]
    corne.enfants = [corne2]
    c1 = eclat((-1.9, -8.2, -4.0), (0.12, 0, -0.16), 3.8, 1.2)
    c2 = eclat((-3.7, -8.0, -3.6), (0.10, 0, -0.42), 3.0, 1.1)
    tete.enfants = [joue, miroir(joue, 'joueG'), corne, miroir(corne, 'corneG'),
                    c1, miroir(c1, 'eclatCouronne1G'), c2, miroir(c2, 'eclatCouronne2G'),
                    eclat((0, -8.6, -4.3), (0.10, 0, 0), 5.4, 1.5, 'M')]

    # ------------------------------------------------ plastron, coeur de yeti, manteau de fourrure
    corps = Piece('armorBody', (0, 0, 0), boites=[
        (-4.6, -0.3, -2.8, 9.2, 7.0, 5.6, 'plastron'),
        (-4.3, 6.7, -2.5, 8.6, 1.6, 5.0, 'lame'),
        (-4.1, 8.3, -2.4, 8.2, 1.5, 4.8, 'lame'),
        (-3.4, -1.0, -3.0, 6.8, 1.2, 6.0, 'argent'),
    ])
    pec = plaque('pecD', (0, 1.0, -3.0), (0.0, 0.20, 0.10), (-4.4, 0, -0.8, 4.4, 4.6, 1.2, 'acier_bord'))
    coeur = plaque('coeurM', (0, 3.4, -3.9), (0, 0, math.pi / 4),
                   (-1.7, -1.7, -0.3, 3.4, 3.4, 0.8, 'argent'), (-1.2, -1.2, -0.8, 2.4, 2.4, 0.8, 'coeur'))
    col = plaque('colD', (-2.2, -0.2, 0.0), (0, 0, -0.18),
                 (-3.2, -1.9, -4.1, 4.0, 3.4, 8.6, 'poil'), (-1.6, -2.5, -4.5, 2.6, 2.6, 2.4, 'poil'))
    pan = plaque('panD', (-3.6, 0.6, -3.5), (-0.10, 0, 0.10), (-1.6, 0, 0, 2.8, 5.0, 0, 'poil_frange'))
    nuque = plaque("nuqueM", (0, -0.4, 2.6), (0.18, 0, 0), (-5.2, -1.8, 0, 10.4, 5.4, 1.9, 'poil'))
    cape = plaque('capeM', (0, 2.0, 3.9), (0.10, 0, 0), (-4.9, 0, 0, 9.8, 15.0, 0, 'cape'))
    dos1 = eclat((-1.9, 2.4, 3.4), (-0.75, 0, -0.45), 6.4, 1.5)
    dos2 = eclat((-1.6, 5.0, 3.4), (-1.0, 0, -0.75), 4.6, 1.2)
    corps.enfants = [pec, miroir(pec, 'pecG'), coeur, col, miroir(col, 'colG'), pan, miroir(pan, 'panG'), nuque, cape,
                     dos1, miroir(dos1, 'dos1G'), dos2, miroir(dos2, 'dos2G')]

    # ------------------------------------------------ epaulieres a etages, gantelets a griffe
    bras = Piece('armorRightArm', (-5, 2, 0), boites=[
        (-3.4, -2.4, -2.5, 4.6, 4.2, 5.0, 'acier'),
        (-3.5, 4.6, -2.6, 5.0, 4.6, 5.2, 'gantelet'),
        (-3.8, 4.1, -2.9, 5.6, 1.0, 5.8, 'argent'),
        (-3.3, 9.0, -2.4, 4.6, 1.4, 4.8, 'acier_bord'),
    ])
    ep1 = plaque('epauleHautD', (-0.6, -3.2, 0), (0, 0, -0.32),
                 (-5.0, -0.8, -3.5, 6.0, 2.2, 7.0, 'acier_bord'), (-5.4, 1.1, -3.7, 6.2, 0.7, 7.4, 'argent'))
    ep2 = plaque('epauleBasD', (-2.6, -0.6, 0), (0, 0, -0.14), (-2.0, 0, -3.1, 2.8, 2.8, 6.2, 'acier_bord'),
                 (-2.3, 2.5, -3.3, 1.2, 0.6, 6.6, 'argent'))
    ep1.enfants = [eclat((-3.6, -0.5, -1.6), (0.30, 0, -0.40), 5.6, 1.7), eclat((-2.2, -0.5, 0.6), (-0.1, 0, -0.12), 7.4, 2.0),
                   eclat((-4.2, -0.4, 1.9), (-0.35, 0, -0.62), 4.8, 1.5)]
    griffe = eclat((-3.6, 6.2, 0), (0, 0, -0.42), 5.0, 1.5)
    griffe2 = eclat((-3.6, 8.2, 0), (0, 0, -0.62), 3.6, 1.2)
    bras.enfants = [ep1, ep2, griffe, griffe2]

    # ------------------------------------------------ ceinture, tassettes, cuissards
    ceinture = Piece('armorBelt', (0, 0, 0), boites=[
        (-4.7, 9.5, -2.8, 9.4, 1.9, 5.6, 'ceinture'),
        (-1.4, 9.1, -3.5, 2.8, 2.7, 0.8, 'argent'),
        (-0.8, 9.7, -3.8, 1.6, 1.5, 0.5, 'gemme'),
    ])
    pagne = plaque('pagneM', (0, 11.2, -3.05), (-0.06, 0, 0), (-1.9, 0, 0, 3.8, 7.2, 0, 'poil_frange'))
    ceinture.enfants = [pagne]
    jambe = Piece('armorRightLeg', (-1.9, 12, 0), boites=[
        (-2.45, -0.3, -2.45, 4.8, 5.4, 4.9, 'lame'),
        (-2.35, 5.1, -2.35, 4.6, 3.2, 4.7, 'maille'),
    ])
    tass = plaque('tassetteD', (-2.3, -1.2, 0), (0, 0, 0.17), (-0.7, 0, -2.9, 1.1, 5.2, 5.8, 'acier_bord'))
    tassF = plaque('tassetteAvD', (-0.6, -0.9, -2.7), (-0.10, 0, 0.05), (-1.9, 0, -0.7, 3.0, 4.6, 0.9, 'acier_bord'))
    genou = plaque('genouD', (0, 5.0, -2.6), (-0.10, 0, math.pi / 4), (-1.35, -1.35, -0.8, 2.7, 2.7, 1.2, 'argent'))
    jambe.enfants = [tass, tassF, genou, eclat((0, 5.0, -3.0), (0.62, 0, 0), 3.0, 1.2)]

    botte = Piece('armorRightBoot', (-1.9, 12, 0), boites=[
        (-2.6, 7.4, -2.6, 5.1, 4.7, 5.2, 'gantelet'),
        (-2.9, 6.6, -2.9, 5.7, 1.7, 5.8, 'poil'),
        (-2.4, 10.0, -4.3, 4.7, 2.1, 1.9, 'acier_bord'),
        (-0.5, 8.0, -3.2, 1.0, 2.4, 0.8, 'argent'),
        (-2.1, 11.0, -5.4, 0.9, 1.1, 1.3, 'glace1'),
        (-0.5, 11.0, -5.7, 0.9, 1.1, 1.6, 'glace1'),
        (1.1, 11.0, -5.4, 0.9, 1.1, 1.3, 'glace1'),
    ])
    botte.enfants = [eclat((-2.6, 9.6, 1.0), (-0.5, 0, -0.55), 3.4, 1.2)]
    return {'tete': [tete], 'corps': [corps, bras, miroir(bras, 'armorLeftArm')],
            'ceinture': [ceinture], 'jambes': [jambe, miroir(jambe, 'armorLeftLeg')],
            'bottes': [botte, miroir(botte, 'armorLeftBoot')]}


# ---------------------------------------------------------------- matieres
RUNES = [  # petites runes 3x5
    ['x.x', 'xx.', 'x..', 'xx.', 'x.x'], ['.x.', 'xxx', '.x.', '.x.', 'x.x'], ['xx.', 'x.x', 'xx.', 'x..', 'x..'],
    ['x..', 'xx.', 'x.x', '.xx', '..x'], ['x.x', 'x.x', '.x.', 'x.x', 'x.x']]


def acier(Q, n, a, b, lw, lh, bord=False, graine=0):
    f = fbm(Q, 0.45, graine)
    base = melange(ACIER_OMBRE, ACIER, 0.35 + 0.75 * f)
    base = base * (0.93 + 0.14 * bruit(Q, 2.0, graine + 1))[:, None]
    base = melange(base, ACIER_CLAIR, np.clip(1 - b / max(lh, 1e-6) * 1.6, 0, 1) * 0.38)  # lumiere venue du haut
    givre = fbm(Q, 1.1, graine + 12) + 0.40 * (b / max(lh, 1e-6)) > 0.93
    base[givre] = melange(base[givre], (176, 214, 236), np.full(givre.sum(), 0.7))
    if bord and lw > 1.6 and lh > 1.6:
        d = np.minimum(np.minimum(a, lw - a), np.minimum(b, lh - b))
        m = d < 0.5
        base[m] = argent(Q[m], b[m] / lh)
        base[(d >= 0.5) & (d < 1.0)] *= 0.62
    return base


def argent(Q, t):
    base = melange(ARGENT, ARGENT_OMBRE, 0.15 + 0.7 * np.asarray(t))
    return base * (0.88 + 0.22 * bruit(Q, 2.2, 44))[:, None]


def glace(Q, n, a, h, niveau):
    """h : 0 a la base du cristal, 1 a la pointe."""
    k = (niveau + h) / 3.0
    base = melange(GLACE_FOND, GLACE, np.clip(k * 1.9, 0, 1))
    base = melange(base, GLACE_VIVE, np.clip(k * 1.5 - 0.55, 0, 1))
    facette = 0.80 + 0.34 * (np.sin(Q[:, 1] * 1.7 + a * 3.0 + n[:, 0] * 4) > 0)
    base = base * facette[:, None]
    base[bruit(Q, 2.6, 77) > 0.86] = GLACE_VIVE
    return base


def poil(Q, a, b, graine=5):
    meche = bruit(np.stack([a * 1.9 + Q[:, 2] * 0.3, b * 0.45, Q[:, 2] * 0.2], 1), 1.0, graine)
    base = melange(POIL_OMBRE, POIL, np.clip(meche * 1.5 - 0.15, 0, 1))
    return base * (0.92 + 0.12 * bruit(Q, 3.1, graine + 1))[:, None]


def peindre_point(mat, P, n, Pg, a, b, lw, lh):
    """a, b : position sur la face en unites (b vers le bas) ; lw, lh : taille de la face."""
    N = len(P)
    Q = Pg * np.array([1, -1, 1])
    alpha = np.full(N, 255.0)
    t = b / max(lh, 1e-6)
    devant = n[:, 2] < -0.6
    vertical = np.abs(n[:, 1]) < 0.6
    if mat in ('acier', 'acier_bord', 'lame', 'plastron', 'gantelet'):
        rgb = acier(Q, n, a, b, lw, lh, mat in ('acier_bord', 'gantelet'))
        if mat == 'lame':
            bas = vertical & (lh - b < 0.5)
            rgb[bas] = argent(Q[bas], 0.4 * np.ones(bas.sum()))
            rgb[vertical & (b < 0.5)] *= 0.6
        if mat == 'gantelet' and vertical[0] and lw > 3:
            m = (np.abs(np.abs(a - lw / 2) - (b - 1.2) * 0.5) < 0.3) & (b > 1.2) & (b < lh - 1)
            rgb[m] = GLACE
        if mat == 'plastron' and devant[0]:
            rgb *= 0.8
    elif mat == 'argent':
        rgb = argent(Q, t)
    elif mat == 'bandeau':
        rgb = argent(Q, t * 0.8 + 0.2)
        if vertical[0]:
            c = (np.floor(a * 2).astype(int) % 5)
            l = np.floor(b * 2).astype(int)
            rune = (l == 1) & np.isin(c, (0, 1, 3)) | (l == 0) & (c == 1)
            rgb[rune] = GLACE
    elif mat == 'visiere':
        rgb = np.tile(np.array((7, 9, 16), float), (N, 1)) * (0.8 + 0.5 * bruit(Q, 2, 3))[:, None]
        if devant[0]:
            x = np.abs(Pg[:, 0])
            y = Pg[:, 1]
            oeil = (x > 0.8) & (x < 3.0) & ((y > -4.9 - (x - 0.9) * 0.0) & (y < -3.9) & (y > -4.2 - (x - 0.9) * 0.5))
            rgb[oeil] = GLACE
            rgb[oeil & (x < 2.1)] = GLACE_VIVE
            souffle = (y > -2.6) & (np.floor(a * 2).astype(int) % 2 == 0)
            rgb[souffle] = (30, 42, 66)
    elif mat in ('gemme', 'coeur'):
        d = np.hypot(a - lw / 2, b - lh / 2) / (0.5 * math.hypot(lw, lh))
        rgb = melange(GLACE_VIVE, (32, 110, 214), np.clip(d * 1.25, 0, 1))
        if mat == 'coeur':
            v = np.abs(fbm(Q, 1.3, 91, 2) - 0.5) < 0.05
            rgb[v & (d > 0.3)] = (14, 50, 140)
    elif mat.startswith('glace'):
        h = 1 - t if vertical[0] else np.full(N, 1.0 if n[0, 1] > 0 else 0.0)
        rgb = glace(Q, n, a, h, int(mat[-1]))
    elif mat.startswith('corne'):
        k = (int(mat[-1]) + ((1 - t) if vertical[0] else np.full(N, 0.5))) / 3
        rgb = melange((26, 30, 46), (120, 146, 176), np.clip(k * 1.3, 0, 1))
        rgb = melange(rgb, GLACE_VIVE, np.clip(k * 2.2 - 1.35, 0, 1))
        rgb[np.floor(b * 2).astype(int) % 3 == 0] *= 0.72
    elif mat == 'poil':
        rgb = poil(Q, a, b)
        if vertical[0] and lh > 1.2:
            rgb = melange(rgb, POIL_OMBRE, np.clip(t * 1.3 - 0.55, 0, 0.8))
            dent = lh - b < 0.5 + 1.1 * bruit(np.stack([np.floor(a * 2), 0 * a, 0 * a], 1), 1.0, 8)
            rgb[dent] = np.array((70, 84, 108))
    elif mat == 'poil_frange':
        rgb = melange(poil(Q, a, b), POIL_OMBRE, np.clip(t - 0.35, 0, 0.8))
        fin = lh * (0.62 + 0.38 * bruit(np.stack([np.floor(a * 2), 0 * a, 0 * a], 1), 0.8, 21))
        alpha[b > fin] = 0
    elif mat == 'cape':
        pli = 0.5 + 0.5 * np.sin(a * 1.9 + fbm(Q, 0.3, 61) * 3)
        rgb = melange((14, 20, 40), (38, 54, 92), pli * 0.8)
        brod = (np.minimum(a, lw - a) < 0.5)
        rgb[brod] = argent(Q[brod], t[brod])
        # grande rune de givre au centre
        u, v = np.floor((a - lw / 2) * 1.0 + 3).astype(int), np.floor((b - 4.0) * 1.0).astype(int)
        dessin = ['x..x..x', 'x..x..x', '.x.x.x.', '..xxx..', '...x...', '..xxx..', '...x...', '...x...', '...x...']
        for j, li in enumerate(dessin):
            for i, ch in enumerate(li):
                if ch == 'x':
                    rgb[(np.floor(a - lw / 2 + 3.5) == i) & (v == j)] = GLACE
        gel = np.clip((t - 0.72) * 3 + 0.5 * (bruit(Q, 1.5, 63) - 0.5), 0, 0.85)
        rgb = melange(rgb, (166, 206, 232), gel)
        fin = lh * (0.80 + 0.20 * bruit(np.stack([np.floor(a * 1.0), 0 * a, 0 * a], 1), 0.9, 62))
        alpha[b > fin] = 0
    elif mat == 'ceinture':
        rgb = melange(CUIR, (70, 58, 66), fbm(Q, 1.0, 3))
        rgb[(b < 0.5) | (lh - b < 0.5)] = ARGENT_OMBRE
    elif mat == 'maille':
        c = (np.floor(a * 2) + np.floor(b * 2)).astype(int) % 2
        rgb = np.where((c == 0)[:, None], np.array((52, 60, 80.0)), np.array((26, 30, 44.0)))
    else:
        raise ValueError(mat)
    return np.concatenate([np.clip(rgb, 0, 255), alpha[:, None]], 1)


def peindre(racines, pos, point=None):
    """point : la fonction qui peint les matieres (celles de la givrelithe par defaut)."""
    point = point or peindre_point
    img = np.zeros((F.TH * K, F.TW * K, 4), np.uint8)

    def visite(p, parent):
        M, T = F.matrice(p, parent)
        if not hasattr(p, 'source'):
            for bo in p.boites:
                x, y, z, w, h, d, mat = bo
                u, v = pos[id(bo)]
                for verts, (ua, ub, va, vb) in F.faces_boite(x, y, z, w, h, d, u, v, False):
                    lw, lh = abs(ub - ua), abs(vb - va)
                    x0, x1 = sorted((ua * K, ub * K))
                    y0, y1 = sorted((va * K, vb * K))
                    ix0, ix1 = int(math.floor(x0 + 1e-6)), int(math.ceil(x1 - 1e-6))
                    iy0, iy1 = int(math.floor(y0 + 1e-6)), int(math.ceil(y1 - 1e-6))
                    if ix1 <= ix0 or iy1 <= iy0:
                        continue
                    jj, ii = np.mgrid[iy0:iy1, ix0:ix1]
                    s = np.clip((ii + 0.5 - ua * K) / ((ub - ua) * K), 0, 1).ravel()
                    t = np.clip((jj + 0.5 - va * K) / ((vb - va) * K), 0, 1).ravel()
                    V = np.array(verts, float)
                    Pl = V[0] + s[:, None] * (V[1] - V[0]) + t[:, None] * (V[3] - V[0])
                    nrm = np.cross(V[1] - V[0], V[3] - V[0])
                    nn = np.linalg.norm(nrm)
                    nrm = nrm / nn if nn > 1e-9 else np.array([0, 0, -1.0])
                    if np.dot(nrm, V.mean(0) - np.array([x + w / 2, y + h / 2, z + d / 2])) < 0:
                        nrm = -nrm
                    # normale en repere local (Y vers le haut) : le dessin suit la piece, pas l'inclinaison
                    ng = np.repeat(nrm[None], len(Pl), 0) * np.array([1, -1, 1])
                    Pg = (M @ Pl.T).T + T
                    r = point(mat, Pl, ng, Pg, s * lw, t * lh, lw, lh)
                    img[iy0:iy1, ix0:ix1] = r.reshape(iy1 - iy0, ix1 - ix0, 4).astype(np.uint8)
        for e in p.enfants:
            visite(e, (M, T))

    for p in racines:
        visite(p, None)
    return img


def construire():
    m = modele()
    tout = [p for k in ('tete', 'corps', 'ceinture', 'jambes', 'bottes') for p in m[k]]
    pos = F.ranger(F.toutes(tout))
    return m, tout, pos, peindre(tout, pos)
