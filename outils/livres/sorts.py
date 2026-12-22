#!/usr/bin/env python3
"""Fabrique l'icone de chaque sort et le blason de chaque element du Grimoire des Arcanes.
Usage, depuis la racine : python3 outils/livres/sorts.py
Sorties : textures/screens/magie/sorts/<nom du sort dans Sort.java, en minuscules>.png et textures/screens/magie/blason_<element>.png (48x48).
Pour un nouveau sort : ajouter une fonction (dessin blanc dans un carre de 32) sous son element. Sans dessin, le jeu montre le blason de l'element."""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageFilter

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "menus"))
from formes import Forme, S, courbe, feuille, hexa, spirale  # noqa: E402

DOSSIER = "src/main/resources/assets/lemopemodv2/textures/screens/magie/"
#              fond clair, fond sombre, trait
ELEMENTS = {
    "eau": (0x3F9CF0, 0x0A2350, 0xE4F6FF), "air": (0x9FDCD0, 0x1C4A4C, 0xF6FFFC), "terre": (0xB98850, 0x33200F, 0xFFEBCB),
    "feu": (0xFF7A22, 0x4A0F08, 0xFFF0B0), "obscur": (0x8D48DC, 0x160828, 0xF0DCFF), "lumiere": (0xFFD860, 0x6A4408, 0xFFFFF0),
    "plante": (0x69CC44, 0x10340F, 0xF2FFDC), "foudre": (0x62BCFF, 0x141C5C, 0xF4FCFF), "glace": (0xA6E6FF, 0x1C4468, 0xFFFFFF),
}
P = math.pi
SORTS = {}
BLASONS = {}


def de(element):
    def enr(fn):
        SORTS[fn.__name__] = (element, fn)
        return fn
    return enr


# ------------------------------------------------------------------ motifs communs
def goutte(f, x, y, r, v=255):
    f.poly([(x, y - r * 1.9)] + [(x + r * math.cos(a * P / 20), y + r * math.sin(a * P / 20)) for a in range(-4, 25)], v)


def flamme(f, x, y, h, v=255):
    """Pied en x,y ; hauteur h."""
    k = h / 20
    p = courbe((0, 0), (-9, -1), (-9, -9), (-4, -12), 20) + courbe((-4, -12), (-4, -9), (-2, -8), (-1, -9), 12) + courbe((-1, -9), (-3, -14), (0, -18), (3, -20), 20) \
        + courbe((3, -20), (2, -14), (8, -12), (8, -6), 20) + courbe((8, -6), (8, -2), (5, 0), (0, 0), 16)
    f.poly([(x + a * k, y + b * k) for a, b in p], v)


def eclair(f, x, y, h, v=255):
    k = h / 24
    f.poly([(x + a * k, y + b * k) for a, b in ((3, -12), (-7, 2), (-1, 2), (-4, 12), (7, -3), (1, -3), (5, -12))], v)


def flocon(f, x, y, r, e=1.3):
    for i in range(6):
        a = i * P / 3 + P / 6
        c, s = math.cos(a), math.sin(a)
        f.trait([(x, y), (x + r * c, y + r * s)], e)
        for d, l in ((.55, .34), (.8, .22)):
            for t in (-P / 3, P / 3):
                f.trait([(x + r * d * c, y + r * d * s), (x + r * d * c + r * l * math.cos(a + t), y + r * d * s + r * l * math.sin(a + t))], e * .75)


def etoile(f, x, y, r, n=4, q=.34, v=255, rot=0):
    f.poly([(x + (r if k % 2 == 0 else r * q) * math.sin(k * P / n + rot), y - (r if k % 2 == 0 else r * q) * math.cos(k * P / n + rot)) for k in range(2 * n)], v)


def lune(f, x, y, r, d=.45, v=255):
    g = Forme(32, 32).rond(x, y, r).rond(x + r * d, y - r * d * .5, r * .86, 0)
    f.m.paste(v, (0, 0), g.m)


def soleil(f, x, y, r, n=12, rayon=1.75):
    for i in range(n):
        a = i * 2 * P / n
        l = r * (rayon if i % 2 == 0 else rayon * .82)
        f.poly([(x + r * 1.15 * math.cos(a - .16), y + r * 1.15 * math.sin(a - .16)), (x + l * math.cos(a), y + l * math.sin(a)),
                (x + r * 1.15 * math.cos(a + .16), y + r * 1.15 * math.sin(a + .16))])
    f.rond(x, y, r)


def nuage(f, x, y, k=1.0, v=255):
    for a, b, r in ((-6, 0, 4), (-1, -3, 5.4), (5.4, -.6, 4.2)):
        f.rond(x + a * k, y + b * k, r * k, v)
    f.rect(x - 6 * k, y, x + 5.6 * k, y + 4 * k, v)


def vent(f, x, y, l, r, e=1.8):
    f.pointe([(x, y), (x + l, y)] and [(x + l * i / 30, y) for i in range(31)] + spirale(x + l, y - r, r, r * .35, P / 2, -.75, 40), e * .6, e)


def onde(f, y, a, e=2, x0=4, x1=28, n=2.0, ph=0):
    f.pointe([(x0 + (x1 - x0) * i / 60, y + a * math.sin(i / 60 * n * 2 * P + ph)) for i in range(61)], e, e)


def crane(f, x, y, k=1.0):
    f.ovale(x - 6 * k, y - 7 * k, x + 6 * k, y + 4 * k).rect(x - 3.4 * k, y + 2 * k, x + 3.4 * k, y + 7 * k)
    for s in (-1, 1):
        f.rond(x + s * 2.7 * k, y - .6 * k, 1.75 * k, 0)
    f.poly([(x, y + 1.4 * k), (x + 1.1 * k, y + 3.4 * k), (x - 1.1 * k, y + 3.4 * k)], 0)
    for d in (-1.2, 1.2):
        f.rect(x + d * k - .3 * k, y + 5 * k, x + d * k + .3 * k, y + 7.2 * k, 0)


def homme(f, x, y, k=1.0, v=255):
    """Silhouette debout, tete en x,y."""
    f.rond(x, y, 2.5 * k, v)
    f.poly([(x - 3.6 * k, y + 3.4 * k), (x + 3.6 * k, y + 3.4 * k), (x + 2.4 * k, y + 10 * k), (x + 2.6 * k, y + 17 * k), (x + .5 * k, y + 17 * k), (x, y + 11 * k),
            (x - .5 * k, y + 17 * k), (x - 2.6 * k, y + 17 * k), (x - 2.4 * k, y + 10 * k)], v)


def aile(f, x, y, s=1, k=1.0):
    for i, (l, a) in enumerate(((13, -.95), (12.6, -.6), (11, -.25), (8.6, .12), (6, .5))):
        feuille(f, x, y + i * .8 * k, a if s > 0 else P - a, l * k, 1.7 * k * s)


def bouclier(f, x, y, k=1.0, v=255):
    f.poly([(x, y - 10 * k), (x + 8.6 * k, y - 7 * k)] + [(x + a * k, y + b * k) for a, b in courbe((8.6, -7), (8.6, 3), (4, 8), (0, 11), 16)]
           + [(x - a * k, y + b * k) for a, b in reversed(courbe((8.6, -7), (8.6, 3), (4, 8), (0, 11), 16))], v)


def coeur(f, x, y, k=1.0, v=255):
    f.rond(x - 3.6 * k, y - 2.4 * k, 4.2 * k, v).rond(x + 3.6 * k, y - 2.4 * k, 4.2 * k, v)
    f.poly([(x - 7.3 * k, y - .4 * k), (x + 7.3 * k, y - .4 * k), (x, y + 8.4 * k)], v)


def croix(f, x, y, r, e, v=255):
    f.rect(x - e / 2, y - r, x + e / 2, y + r, v).rect(x - r, y - e / 2, x + r, y + e / 2, v)


def oeil(f, x, y, r):
    h = r * .62
    f.poly(courbe((x - r, y), (x - r * .4, y - h * 1.5), (x + r * .4, y - h * 1.5), (x + r, y)) + courbe((x + r, y), (x + r * .4, y + h * 1.5), (x - r * .4, y + h * 1.5), (x - r, y)))
    f.rond(x, y, r * .5, 0).rond(x, y, r * .27)


def main(f, x, y, k=1.0, s=1):
    f.poly([(x - 4 * k, y + 1 * k), (x + 4 * k, y + 1 * k), (x + 3 * k, y + 9 * k), (x - 3 * k, y + 9 * k)])
    for i, (a, l) in enumerate(((-.42, 7), (-.14, 9), (.12, 9), (.38, 7.4))):
        bx = x + (-3.1 + i * 2.05) * k
        f.trait([(bx, y + 2 * k), (bx + l * k * math.sin(a), y + 1 * k - l * k * math.cos(a))], 1.8 * k)
    f.trait([(x + s * 3 * k, y + 6 * k), (x + s * 7.4 * k, y + 1 * k)], 1.9 * k)


def rocher(f, x, y, r, v=255):
    f.poly([(x + r * q * math.cos(a), y + r * q * math.sin(a)) for a, q in ((0, 1), (.8, .92), (1.5, 1.02), (2.4, .94), (3.2, 1), (3.9, .9), (4.7, 1.04), (5.5, .92))], v)


def sol(f, y=27, x0=4, x1=28):
    f.trait([(x0, y), (x1, y)], 1.4)


def fleur(f, x, y, r, n=5):
    for i in range(n):
        a = i * 2 * P / n - P / 2
        f.rond(x + r * .62 * math.cos(a), y + r * .62 * math.sin(a), r * .42)
    f.rond(x, y, r * .3, 0).rond(x, y, r * .18)


def golem(f, x, y, k=1.0):
    f.rect(x - 2.6 * k, y - 9 * k, x + 2.6 * k, y - 4.6 * k)
    f.poly([(x - 6.4 * k, y - 4 * k), (x + 6.4 * k, y - 4 * k), (x + 4 * k, y + 4 * k), (x - 4 * k, y + 4 * k)])
    for s in (-1, 1):
        f.poly([(x + s * 6.8 * k, y - 4 * k), (x + s * 10 * k, y - 2.6 * k), (x + s * 9.6 * k, y + 6 * k), (x + s * 6.4 * k, y + 6 * k)])
        f.rect(*sorted((x + s * 1 * k, x + s * 4 * k)) and (min(x + s * 1 * k, x + s * 4 * k), y + 4.6 * k, max(x + s * 1 * k, x + s * 4 * k), y + 10.4 * k))
        f.rect(x + s * 1.2 * k - .5 * k, y - 7.4 * k, x + s * 1.2 * k + .5 * k, y - 6.4 * k, 0)


def fleche(f, x0, y0, x1, y1, e=1.5, t=3.6):
    a = math.atan2(y1 - y0, x1 - x0)
    f.trait([(x0, y0), (x1 - t * .7 * math.cos(a), y1 - t * .7 * math.sin(a))], e)
    f.poly([(x1, y1), (x1 - t * math.cos(a - .5), y1 - t * math.sin(a - .5)), (x1 - t * math.cos(a + .5), y1 - t * math.sin(a + .5))])


def champignon(f, x, y, k=1.0):
    f.poly([(x + a * k, y + b * k) for a, b in [(-7, 0)] + courbe((-7, 0), (-7, -9), (7, -9), (7, 0)) + [(-7, 0)]])
    f.poly([(x - 1.8 * k, y), (x + 1.8 * k, y), (x + 2.4 * k, y + 7 * k), (x - 2.4 * k, y + 7 * k)])
    for a, b, r in ((-3, -3, 1.1), (1.4, -4.6, 1.2), (4, -1.8, .9)):
        f.rond(x + a * k, y + b * k, r * k, 0)


def arbre(f, x, y, k=1.0):
    f.poly([(x - 1.4 * k, y), (x + 1.4 * k, y), (x + 1 * k, y - 8 * k), (x - 1 * k, y - 8 * k)])
    for a, b, r in ((-4.6, -10, 4.2), (4.6, -10, 4.2), (0, -14, 5.2), (0, -9, 4)):
        f.rond(x + a * k, y + b * k, r * k)


def tourbillon(f, x, y, k=1.0):
    for i, (w, dx) in enumerate(((11, 0), (9, 1), (6.6, -.6), (4.4, .8), (2.4, 0))):
        b = y - 9 * k + i * 4.6 * k
        f.pointe([(x + dx * k + w * k * math.cos(t * P / 20), b + 1.9 * k * math.sin(t * P / 20)) for t in range(-3, 24)], .8 * k, 2 * k)


# ------------------------------------------------------------------ EAU
@de("eau")
def fouet_eau(f):
    f.pointe(courbe((6, 27), (4, 10), (24, 22), (22, 10)) + spirale(18.6, 9.6, 3.4, .8, 0, -1, 50), 3.4, 1.2)
    goutte(f, 26, 24, 1.8)


@de("eau")
def source_vive(f):
    for s in (-1, 1):
        f.pointe(courbe((16, 22), (16 + s * 1, 10), (16 + s * 8, 7), (16 + s * 9, 17)), 2.4, 1.2)
    f.trait([(16, 22), (16, 7)], 1.8)
    onde(f, 24, .9, 1.6)
    onde(f, 27.4, .9, 1.4, 7, 25)


@de("eau")
def bulle_air(f):
    f.rond(15, 17, 9.4).rond(15, 17, 8, 0)
    f.pointe([(15 + 5.6 * math.cos(a * P / 30), 17 + 5.6 * math.sin(a * P / 30)) for a in range(32, 46)], 1, 1.8)
    f.rond(25, 7.6, 3).rond(25, 7.6, 1.9, 0).rond(20, 4.6, 1.2)


@de("eau")
def vague(f):
    f.poly(courbe((3, 26), (8, 24), (9, 8), (20, 6)) + courbe((20, 6), (28, 6), (29, 15), (24, 16)) + courbe((24, 16), (26, 11), (20, 10), (18, 15)) + courbe((18, 15), (17, 22), (23, 26), (29, 26)))
    onde(f, 23, .8, 1, 11, 27)
    for a, b in ((25, 20), (28, 9)):
        f.rond(a, b, .9)


@de("eau")
def marche_flots(f):
    f.poly([(11, 5), (16.6, 5), (17, 13), (23.6, 16), (24, 19), (10.6, 19), (10.6, 13)])
    onde(f, 23, 1.1, 1.8)
    onde(f, 27, 1.1, 1.5, 7, 25)


@de("eau")
def appel_pluie(f):
    nuage(f, 16, 11, 1.25)
    for a, b in ((9, 22), (15.6, 25), (22, 22)):
        goutte(f, a, b, 1.9)


@de("eau")
def geyser(f):
    f.poly([(13, 27), (19, 27), (18, 12), (14, 12)])
    for a, b, r in ((16, 8, 4.4), (10.6, 10.6, 3), (21.4, 10.6, 3), (16, 4.4, 2.4)):
        f.rond(a, b, r)
    goutte(f, 6.6, 18, 1.4)
    goutte(f, 25.4, 18, 1.4)
    onde(f, 27.6, .7, 1.4)


@de("eau")
def bulle_prison(f):
    f.rond(16, 16, 12).rond(16, 16, 10.4, 0)
    crane(f, 16, 16, .82)
    f.pointe([(16 + 8.4 * math.cos(a * P / 30), 16 + 8.4 * math.sin(a * P / 30)) for a in range(33, 43)], .8, 1.4)


@de("eau")
def maree_soin(f):
    goutte(f, 16, 18, 9)
    croix(f, 16, 17.6, 5, 3, 0)


@de("eau")
def grande_maree(f):
    f.poly(courbe((2, 28), (6, 20), (6, 5), (17, 3)) + courbe((17, 3), (27, 3), (28, 13), (22, 14)) + courbe((22, 14), (24, 8), (17, 8), (16, 14)) + courbe((16, 14), (16, 22), (24, 22), (30, 28)))
    f.poly([(20.5, 27.6), (28, 27.6), (26.6, 24.6), (21.6, 24.6)], 0)
    for a, b in ((25, 17.6), (28, 6), (30, 10)):
        f.rond(a, b, 1)


# ------------------------------------------------------------------ AIR
@de("air")
def bond_vent(f):
    f.poly([(16, 3), (23, 12), (18.4, 12), (18.4, 18), (13.6, 18), (13.6, 12), (9, 12)])
    vent(f, 5, 23, 14, 2.2)
    vent(f, 9, 28, 14, 2)


@de("air")
def bourrasque(f):
    vent(f, 3, 12, 15, 4)
    vent(f, 5, 18, 19, 3.4)
    f.pointe([(4 + i * .4, 23.4) for i in range(30)] + spirale(16, 25.8, 2.4, .8, -P / 2, .75, 30), 1, 1.8)


@de("air")
def plume(f):
    f.poly(courbe((8, 25), (6, 12), (16, 5), (26, 4)) + courbe((26, 4), (27, 14), (20, 23), (8, 25)))
    f.pointe(courbe((4, 29), (10, 22), (16, 14), (23, 7)), 1.5, .8, 0)
    f.trait([(4, 29), (8.4, 24)], 1.4)
    for a, b, c, d in ((15, 23, 13, 18), (20.6, 19, 17, 14)):
        f.trait([(a, b), (c, d)], .9, 0)


@de("air")
def manteau_vent(f):
    homme(f, 16, 8.6, .95)
    for s, a in ((1, 0), (-1, P)):
        f.pointe([(16 + 11.4 * math.cos(a + t * .05), 17 + 11.4 * math.sin(a + t * .05)) for t in range(-22, 26)], .6, 2)


@de("air")
def course_zephyr(f):
    f.poly([(13, 7), (19, 7), (19, 15), (26, 18), (27, 22), (12.6, 22), (12.6, 14)])
    for y, x in ((10, 4), (14.6, 3), (19.2, 5)):
        f.trait([(x, y), (x + 6.4, y)], 1.5)
    f.rect(12.6, 23.4, 27, 25)


@de("air")
def tourbillon_(f):
    tourbillon(f, 16, 15, 1.1)


SORTS["tourbillon"] = SORTS.pop("tourbillon_")


@de("air")
def ailes_vent(f):
    aile(f, 17.4, 15, 1, .95)
    aile(f, 14.6, 15, -1, .95)


@de("air")
def vide_air(f):
    f.rond(16, 16, 6.4).rond(16, 16, 4.8, 0)
    for i in range(6):
        a = i * P / 3 + .3
        fleche(f, 16 + 14 * math.cos(a), 16 + 14 * math.sin(a), 16 + 7.4 * math.cos(a), 16 + 7.4 * math.sin(a), 1.2, 3)


@de("air")
def courant_ascendant(f):
    for x, y0 in ((8, 26), (16, 28), (24, 26)):
        f.pointe([(x + 1.6 * math.sin(i / 4), y0 - i * .52) for i in range(34)], .8, 1.8)
        f.poly([(x, y0 - 24), (x + 4, y0 - 17.6), (x - 4, y0 - 17.6)])


@de("air")
def ouragan(f):
    for s in (0, P):
        f.pointe([(16 + (3 + t * .27) * math.cos(s + t * .11), 16 + (3 + t * .27) * math.sin(s + t * .11)) for t in range(42)], 4.4, .8)
    f.rond(16, 16, 4.4).rond(16, 16, 2.4, 0)


# ------------------------------------------------------------------ TERRE
@de("terre")
def muraille(f):
    for l in range(4):
        d = 0 if l % 2 else 4
        for c in range(-1, 3):
            x0, x1 = max(4, 4 + c * 8 + d), min(28, 4 + c * 8 + d + 7.2)
            if x1 > x0 + 1:
                f.rect(x0, 8 + l * 5, x1, 12.2 + l * 5)


@de("terre")
def sillons(f):
    for i in range(3):
        f.pointe(courbe((5 + i * 4, 28), (9 + i * 3, 22), (13 + i * 1.5, 20), (17 + i * 3.4, 17)), 2.4, 1)
    f.trait([(6, 5), (18, 14)], 1.8)
    f.poly([(16, 16), (22, 8), (26, 13), (20, 17)])


@de("terre")
def sens_pierre(f):
    oeil(f, 16, 11.4, 10)
    for x, y, r in ((8, 25, 3), (16, 26, 3.6), (24, 25, 3)):
        f.poly([(x, y - r), (x + r * .9, y - r * .2), (x, y + r), (x - r * .9, y - r * .2)])


@de("terre")
def poing_roche(f):
    rocher(f, 19, 13, 8.6)
    f.trait([(15, 9), (19, 12), (17, 17)], 1, 0)
    for a, b, c, d in ((4, 20, 9, 16), (5, 26, 12, 20.4), (11, 28, 16, 23.4)):
        f.trait([(a, b), (c, d)], 1.6)


@de("terre")
def pilier(f):
    f.poly([(11, 28), (21, 28), (20, 13), (12, 13)])
    f.rect(9.6, 10, 22.4, 13)
    f.trait([(14, 17), (17.6, 20), (15, 24)], .9, 0)
    fleche(f, 5.6, 25, 5.6, 9)
    fleche(f, 26.4, 25, 26.4, 9)
    f.rond(16, 5.4, 2.4)


@de("terre")
def sables_mouvants(f):
    for r, e in ((12, 1.8), (8.4, 1.6), (4.8, 1.4)):
        f.pointe([(16 + r * math.cos(t * .1 + r), 21 + r * .46 * math.sin(t * .1 + r)) for t in range(54)], .7, e)
    main(f, 16, 11.4, .92)


@de("terre")
def peau_pierre(f):
    bouclier(f, 16, 16, 1.2)
    f.trait([(10, 9), (15, 14), (12, 19), (17, 26)], 1.1, 0)
    f.trait([(15, 14), (22, 12)], 1, 0)
    f.trait([(12.6, 19), (21, 20)], .9, 0)


@de("terre")
def seisme(f):
    f.poly([(3, 17), (12, 17), (14.6, 21), (12, 24), (15.4, 29), (3, 29)])
    f.poly([(29, 17), (17, 17), (18.6, 20.4), (15.6, 23.6), (19, 29), (29, 29)])
    for s in (-1, 1):
        f.pointe([(16 + s * 5.4 * math.cos(t * .1), 13 - 4.6 * math.sin(t * .1)) for t in range(2, 11)], .6, 1.6)
        f.pointe([(16 + s * 9.6 * math.cos(t * .1), 13 - 8 * math.sin(t * .1)) for t in range(2, 11)], .6, 1.6)


@de("terre")
def gardien_terre(f):
    golem(f, 16, 16, 1.12)


@de("terre")
def titan(f):
    f.poly([(8, 12), (24, 12), (28, 28), (4, 28)])
    f.poly([(11, 4), (21, 4), (22, 11), (10, 11)])
    for s in (-1, 1):
        f.rect(16 + s * 2.8 - 1.1, 6.6, 16 + s * 2.8 + 1.1, 8.2, 0)
        f.poly([(16 + s * 9, 12.4), (16 + s * 14, 15), (16 + s * 14, 25), (16 + s * 10.4, 25)])
    f.poly([(16, 15), (19, 19.4), (16, 24), (13, 19.4)], 0)


# ------------------------------------------------------------------ FEU
@de("feu")
def etincelle(f):
    etoile(f, 14.6, 17, 11, 4, .22)
    etoile(f, 25, 8, 4.4, 4, .25)
    etoile(f, 25, 25, 3, 4, .25)


@de("feu")
def trait_flamme(f):
    f.rond(21, 11, 6)
    f.poly(courbe((17, 6), (10, 12), (8, 20), (3, 28)) + courbe((3, 28), (12, 25), (20, 22), (26, 15)))
    f.rond(21.4, 10.6, 2.8, 0)
    f.trait([(4, 17), (9, 12)], 1.2)
    f.trait([(15, 28), (20, 23)], 1.2)


@de("feu")
def chaleur(f):
    flamme(f, 16, 22, 15)
    for s in (-1, 1):
        f.pointe([(16 + s * (10 + 1.6 * math.sin(i / 4)), 25 - i * .6) for i in range(30)], .8, 1.8)
    sol(f, 26.6, 8, 24)


@de("feu")
def mur_flammes(f):
    flamme(f, 8, 26, 14)
    flamme(f, 24, 26, 14)
    flamme(f, 16, 26, 20)
    f.trait([(3.6, 27.6), (28.4, 27.6)], 1.5)


@de("feu")
def forge_ardente(f):
    f.poly([(5, 16), (27, 16), (24, 19.4), (19, 20.6), (19, 24), (23, 27), (9, 27), (13, 24), (13, 20.6), (7, 19)])
    flamme(f, 16, 14.4, 11.4)


@de("feu")
def peau_braise(f):
    bouclier(f, 16, 16, 1.2)
    flamme(f, 16, 23.6, 15, 0)


@de("feu")
def souffle_dragon(f):
    f.poly([(3, 7), (11, 4), (10, 7), (15, 9), (18, 13.4), (11, 13), (14, 17), (8, 19), (3, 16)])
    f.rond(9.4, 9.6, 1, 0)
    for a, b, c, d, e in ((17, 15.6, 28, 14, 3), (15.6, 18.4, 27, 22, 3.4), (12.6, 20.6, 21, 28, 3)):
        f.pointe(courbe((a, b), ((a + c) / 2, b - 1.6), ((a + c) / 2, d + 1.6), (c, d)), 1, e)


@de("feu")
def meteore(f):
    rocher(f, 11.6, 20.4, 7)
    for a, b in ((9.6, 19), (13.6, 22), (12.6, 17.4)):
        f.rond(a, b, 1.1, 0)
    for a, b, c, d, e in ((15, 13.6, 27, 3.4, 2.4), (18.8, 16, 29, 8.4, 2), (11, 12, 19.6, 3.4, 2)):
        f.pointe([(a + (c - a) * i / 30, b + (d - b) * i / 30) for i in range(31)], e, .4)


@de("feu")
def phenix(f):
    for s in (-1, 1):
        aile(f, 16 + s * 1.6, 14.6, s, .9)
    f.ovale(13.6, 10, 18.4, 21)
    f.rond(16, 8, 2.8).poly([(18, 7), (21.4, 8.4), (18, 9.4)])
    for a in (-.45, 0, .45):
        feuille(f, 16, 19, P / 2 + a, 10, 1.6)
    f.poly([(15, 5.6), (16, 1.6), (17.4, 5.4)])


@de("feu")
def coeur_volcan(f):
    f.poly([(2.6, 28), (11.4, 14), (20.6, 14), (29.4, 28)])
    f.poly([(12.6, 14), (19.4, 14), (18, 17), (18.4, 22), (16, 25), (15.6, 19), (13.6, 18)], 0)
    for x, h in ((16, 11.4), (11, 7), (21, 7)):
        flamme(f, x, 13, h)
    f.rond(5.6, 8, 1.5).rond(26.4, 7, 1.7)


# ------------------------------------------------------------------ OBSCUR
@de("obscur")
def voile_ombre(f):
    f.poly(courbe((16, 3), (6, 4), (8, 18), (4, 28)) + [(9, 26), (12, 29), (16, 26.6), (20, 29), (23, 26), (28, 28)] + courbe((28, 28), (24, 18), (26, 4), (16, 3)))
    f.ovale(11, 8, 21, 18, 0)
    for s in (-1, 1):
        f.poly([(16 + s * 1.2, 13), (16 + s * 4, 11.4), (16 + s * 3.4, 14)])


@de("obscur")
def souffle_torche(f):
    f.poly([(9, 15), (14, 13), (19, 27), (15.6, 28.4)])
    f.pointe(courbe((11, 11), (6, 7), (15, 7), (11, 2.6)), 1.8, .6)
    vent(f, 16, 9, 9, 2.2)
    vent(f, 18, 15, 8, 2)


@de("obscur")
def yeux_nuit(f):
    for s in (-1, 1):
        f.poly(courbe((16 + s * 2, 17), (16 + s * 5, 9), (16 + s * 11, 9), (16 + s * 14, 12)) + courbe((16 + s * 14, 12), (16 + s * 12, 20), (16 + s * 6, 22), (16 + s * 2, 17)))
        f.ovale(16 + s * 8 - 1.4, 10.4, 16 + s * 8 + 1.4, 19.4, 0)
    lune(f, 16, 5.6, 3)
    f.poly([(14.6, 23), (17.4, 23), (16, 25)])


@de("obscur")
def pas_ombre(f):
    homme(f, 21, 7, 1.05)
    g = Forme(32, 32)
    homme(g, 9, 8, .95)
    f.m.paste(130, (0, 0), g.m)
    f.pointe([(9 + i * .28, 27.6 + .6 * math.sin(i / 3)) for i in range(46)], .6, 1.4)


@de("obscur")
def mains_ombre(f):
    main(f, 9.4, 13, .9, 1)
    main(f, 22.6, 13, .9, -1)
    f.ovale(3, 21, 29, 28)
    f.ovale(7, 23, 25, 26.4, 0)


@de("obscur")
def nuit_noire(f):
    lune(f, 15, 16, 11)
    for a, b, r in ((21, 11, 3), (26, 18, 2.2), (20.6, 21, 1.8)):
        etoile(f, a, b, r, 4, .3)


@de("obscur")
def double_ombre(f):
    g = Forme(32, 32)
    homme(g, 21, 6.4, 1.15)
    f.m.paste(120, (0, 0), g.m)
    homme(f, 12, 6.4, 1.15, 0)
    homme(f, 11, 6.4, 1.15)


@de("obscur")
def drain_ombre(f):
    coeur(f, 10.6, 11, .95)
    f.pointe(courbe((13, 16), (12, 25), (21, 27), (24, 20)) + spirale(21.6, 19.4, 2.6, .6, 0, -1, 40), 2.6, .9)
    for a, b in ((22, 8), (26, 12), (18, 21)):
        goutte(f, a, b, 1.4)


@de("obscur")
def appel_nuit(f):
    f.rond(16, 16, 13).rond(16, 16, 11.8, 0)
    lune(f, 15, 16, 7.6)
    for i in range(8):
        a = i * P / 4
        f.rond(16 + 12.4 * math.cos(a), 16 + 12.4 * math.sin(a), 1.5)


@de("obscur")
def eclipse(f):
    soleil(f, 16, 16, 8, 16, 1.75)
    f.rond(16, 16, 8.8, 0)
    f.rond(16, 16, 7.4, 90)
    f.rond(20.6, 11, 1.4)


# ------------------------------------------------------------------ LUMIERE
@de("lumiere")
def lueur(f):
    f.rond(16, 16, 4.6)
    for i in range(8):
        a = i * P / 4
        f.trait([(16 + 7.4 * math.cos(a), 16 + 7.4 * math.sin(a)), (16 + (11.6 if i % 2 == 0 else 9.6) * math.cos(a), 16 + (11.6 if i % 2 == 0 else 9.6) * math.sin(a))], 1.6)


@de("lumiere")
def soin_mineur(f):
    coeur(f, 16, 15.4, 1.45)
    croix(f, 16, 15, 4.4, 2.8, 0)


@de("lumiere")
def eclat_aveuglant(f):
    etoile(f, 16, 16, 14, 8, .42)
    f.rond(16, 16, 4, 0).rond(16, 16, 2.6)


@de("lumiere")
def lance_solaire(f):
    f.trait([(4, 28), (20, 12)], 2.2)
    f.poly([(29, 3), (24.6, 14.6), (21.6, 13.4), (18.6, 10.4), (17.4, 7.4)])
    for a, b, c, d in ((12, 5, 14.4, 9), (6, 10, 10, 12), (27, 20, 23, 17.6), (22, 26, 20, 22)):
        f.trait([(a, b), (c, d)], 1.4)


@de("lumiere")
def purification(f):
    goutte(f, 13, 19.6, 7.4)
    etoile(f, 13, 19, 4.6, 4, .3, 0)
    etoile(f, 25, 9, 5, 4, .28)
    etoile(f, 25.4, 22, 3, 4, .28)
    etoile(f, 5, 7, 2.6, 4, .28)


@de("lumiere")
def egide(f):
    bouclier(f, 16, 16, 1.25)
    bouclier(f, 16, 16, 1.02, 0)
    bouclier(f, 16, 16, .88)
    etoile(f, 16, 14.6, 5.6, 4, .34, 0)


@de("lumiere")
def sanctuaire(f):
    f.poly([(16, 3), (28, 10.6), (4, 10.6)])
    for x in (6, 12.2, 18.4, 24.6):
        f.rect(x - .6, 12, x + 2, 23)
    f.rect(4, 24, 28, 26).rect(3, 26.6, 29, 28.4)
    f.rond(16, 8, 1.5, 0)


@de("lumiere")
def appel_aube(f):
    g = Forme(32, 32)
    soleil(g, 16, 20, 7, 16, 1.95)
    g.rect(0, 20.6, 32, 32, 0)
    f.m.paste(255, (0, 0), g.m)
    f.trait([(3, 22.6), (29, 22.6)], 1.5)
    f.trait([(8, 26), (24, 26)], 1.3)


@de("lumiere")
def ailes_lumiere(f):
    aile(f, 18, 18, 1, .95)
    aile(f, 14, 18, -1, .95)
    f.pointe([(16 + 5 * math.cos(t * P / 20), 6 + 1.7 * math.sin(t * P / 20)) for t in range(41)], 1.2, 1.2)


@de("lumiere")
def jugement(f):
    f.poly([(12.4, 2), (19.6, 2), (21, 24), (11, 24)])
    f.poly([(14.8, 2), (17.2, 2), (17.6, 24), (14.4, 24)], 150)
    for r, e in ((12, 1.6), (7.6, 1.2)):
        f.pointe([(16 + r * math.cos(t * P / 20), 25 + r * .3 * math.sin(t * P / 20)) for t in range(41)], e, e)
    for s in (-1, 1):
        for a, b in ((7, 7), (9, 14)):
            etoile(f, 16 + s * a * 1.3, b, 2.4, 4, .3)


# ------------------------------------------------------------------ PLANTE
@de("plante")
def croissance(f):
    f.pointe(courbe((16, 28), (15.4, 20), (16.6, 14), (16, 8)), 1.8, 1.2)
    feuille(f, 16, 19, -.6, 11, 3)
    feuille(f, 16, 22, P + .6, 11, -3)
    feuille(f, 16, 11, -P / 2 - .1, 8, 2.2)
    sol(f, 28, 8, 24)


@de("plante")
def lianes(f):
    for x, s in ((10, 1), (21, -1)):
        f.pointe([(x + s * 3 * math.sin(i / 7), 29 - i * .5) for i in range(52)], 2, 1)
        for i in (8, 20, 32, 44):
            a = -.5 if (i // 12) % 2 else P + .5
            feuille(f, x + s * 3 * math.sin(i / 7), 29 - i * .5, a, 6, 1.7 if a < 0 else -1.7)


@de("plante")
def floraison(f):
    fleur(f, 16, 13, 9.6, 6)
    f.pointe(courbe((16, 20), (16, 24), (15, 26), (14, 29)), 1.6, 1.2)
    feuille(f, 15.4, 26, -.4, 8, 2)


@de("plante")
def seve_soin(f):
    feuille(f, 6, 26, -P / 4 - .1, 27, 6.6)
    f.trait([(4, 28.4), (8, 24)], 1.5)
    croix(f, 16.6, 15.6, 4, 2.4, 0)


@de("plante")
def pousse_arbre(f):
    arbre(f, 16, 28, 1.25)


@de("plante")
def spores(f):
    champignon(f, 14, 19, 1.15)
    for a, b, r in ((25, 10, 1.4), (28, 15, 1), (23, 4.6, 1.1), (5, 7, 1.2), (28, 22, 1.3), (3.8, 14, .9)):
        f.rond(a, b, r)


@de("plante")
def mur_ronces(f):
    for y, p in ((9, 0), (17, 2), (25, 4)):
        pts = [(3 + i * .44, y + 2 * math.sin(i / 6 + p)) for i in range(60)]
        f.pointe(pts, 1.8, 1.8)
        for i in range(5, 58, 9):
            a, b = pts[i]
            s = -1 if (i // 9) % 2 else 1
            f.poly([(a - 1.4, b), (a + 1.4, b), (a + .8, b + s * 4.4)])


@de("plante")
def benediction(f):
    for x, a in ((16, 0), (10.6, -.24), (21.4, .24)):
        for i in range(6):
            t = 8 + i * 2.5
            cx, cy = x + (28 - t) * a * -.0 + (16 - t) * a * -1 * .5, t
            for s in (-1, 1):
                feuille(f, cx, cy, -P / 2 + s * .7 + a, 4.4, 1.2)
        f.trait([(x - 8 * a * .5, 28), (x + 4 * a, 8)], 1)
    f.trait([(9, 23), (23, 23)], 1.8)


@de("plante")
def plante_carnivore(f):
    g = Forme(32, 32).rond(16, 11, 9).poly([(16, 11), (34, 5), (34, 17)], 0)
    f.m.paste(255, (0, 0), g.m)
    for i in range(3):
        t = 3.4 + i * 2.4
        for s in (-1, 1):
            a = s * .32
            x, y = 16 + t * math.cos(a), 11 + t * math.sin(a)
            f.poly([(x - .9, y), (x + .9, y), (x, y - s * 2)])
    f.rond(14, 6.6, 1.2, 0)
    f.pointe(courbe((12, 19), (9, 23), (17, 24), (16, 29)), 2.2, 1.8)
    feuille(f, 15.6, 27, -.35, 9, 2.4)
    feuille(f, 15.6, 27, P + .35, 9, -2.4)


@de("plante")
def eveil_foret(f):
    arbre(f, 16, 24, 1.32)
    f.poly([(12.6, 28.6), (14.4, 17), (17.6, 17), (19.4, 28.6), (16, 25.4)])
    for s in (-1, 1):
        f.poly([(16 + s * 1.6, 12), (16 + s * 5, 10), (16 + s * 4.4, 13.4)], 0)
        f.pointe(courbe((16 + s * 2, 20), (16 + s * 7, 20), (16 + s * 9, 22), (16 + s * 10, 26)), 1.8, .8)
    f.poly([(13.4, 15), (18.6, 15), (17, 17), (15, 17)], 0)


# ------------------------------------------------------------------ FOUDRE
@de("foudre")
def decharge(f):
    main(f, 13, 16.6, 1.1)
    eclair(f, 25, 9, 12)
    f.trait([(3.6, 8), (6.4, 10.6)], 1.3)
    f.trait([(3, 15), (6, 15.6)], 1.3)


@de("foudre")
def courant(f):
    f.poly([(6, 28), (20, 28), (18, 23), (8, 23)])
    f.trait([(13, 23), (20.6, 9)], 2.2)
    f.rond(21.4, 7.6, 3)
    eclair(f, 26, 19.4, 11)


@de("foudre")
def trait_eclair(f):
    f.poly([(2.6, 20), (14, 11), (13.4, 15), (22.4, 9.6), (22, 6.6), (29.6, 9), (25.4, 16), (24.4, 13), (11, 21.6), (11.6, 17.4)])
    f.trait([(9, 27), (17, 22)], 1.3)


@de("foudre")
def survolte(f):
    homme(f, 16, 7.6, 1.12)
    eclair(f, 5.4, 14, 13)
    eclair(f, 26.6, 14, 13)


@de("foudre")
def chaine_eclairs(f):
    pts = [(4, 24), (10, 9), (18, 22), (27, 7)]
    for (a, b), (c, d) in zip(pts, pts[1:]):
        m = ((a + c) / 2, (b + d) / 2)
        f.trait([(a, b), (m[0] + 1.8, m[1] - .4), (m[0] - 1.8, m[1] + .4), (c, d)], 1.4)
    for a, b in pts:
        f.rond(a, b, 3)
        f.rond(a, b, 1.3, 0)


@de("foudre")
def champ_statique(f):
    f.rond(16, 16, 4.4)
    for i in range(6):
        a = i * P / 3
        p = [(16 + r * math.cos(a + w), 16 + r * math.sin(a + w)) for r, w in ((6.4, 0), (9, .16), (10, -.14), (13.6, .05))]
        f.trait(p, 1.3)


@de("foudre")
def eclair_appele(f):
    nuage(f, 16, 9, 1.2)
    eclair(f, 16, 21, 17)
    f.trait([(8, 29), (24, 29)], 1.2)


@de("foudre")
def boule_foudre(f):
    f.rond(16, 16, 10.6).rond(16, 16, 9.2, 0)
    eclair(f, 16, 16, 15)
    for i in range(7):
        a = i * 2 * P / 7 + .3
        f.trait([(16 + 11.6 * math.cos(a), 16 + 11.6 * math.sin(a)), (16 + 14 * math.cos(a + .1), 16 + 14 * math.sin(a + .1))], 1.4)


@de("foudre")
def pas_eclair(f):
    f.poly([(15, 6), (20.4, 6), (20.8, 14), (27, 17), (27.6, 20.6), (14.4, 20.6), (14.4, 14)])
    f.poly([(12.6, 8), (3, 17), (8, 17), (4, 26), (13, 15.6), (8.6, 15.6)])
    f.trait([(12, 24.6), (27, 24.6)], 1.4)


@de("foudre")
def colere_dieu_dragon(f):
    f.poly([(16, 26), (11.4, 20), (6, 18), (8, 13), (4, 4), (11, 9), (13.6, 8), (16, 10), (18.4, 8), (21, 9), (28, 4), (24, 13), (26, 18), (20.6, 20)])
    for s in (-1, 1):
        f.poly([(16 + s * 2, 15.6), (16 + s * 6, 13), (16 + s * 5.4, 16.6)], 0)
        f.rond(16 + s * 1.4, 22, .7, 0)
        eclair(f, 16 + s * 10.4, 24.6, 9)


# ------------------------------------------------------------------ GLACE
@de("glace")
def eclat_givre(f):
    f.poly([(28, 4), (20, 17), (13, 21), (11, 19), (15, 12)])
    f.trait([(27, 5), (13, 19)], .8, 0)
    for a, b, c, d in ((3.6, 28, 9.4, 22.4), (3, 21, 7, 17.6), (10.6, 29, 14, 25)):
        f.trait([(a, b), (c, d)], 1.4)


@de("glace")
def pas_gele(f):
    f.poly([(11, 4), (16.6, 4), (17, 12), (23.6, 15), (24, 18), (10.6, 18), (10.6, 12)])
    f.poly([(4, 21), (28, 21), (25, 24), (22, 23), (19.6, 28), (17, 23.4), (13, 26), (11, 23), (7, 25)])


@de("glace")
def patinoire(f):
    f.ovale(3, 14, 29, 27).ovale(5, 15.6, 27, 25.4, 0)
    f.trait([(9, 22), (16, 18)], 1.2)
    f.trait([(15, 23), (23, 18.6)], 1.2)
    flocon(f, 16, 7.4, 5.6, 1.1)


@de("glace")
def prison_givre(f):
    f.poly([(16, 2), (26, 8), (26, 24), (16, 30), (6, 24), (6, 8)]).poly([(16, 3.8), (24.4, 9), (24.4, 23), (16, 28.2), (7.6, 23), (7.6, 9)], 0)
    homme(f, 16, 9.4, .82)
    f.trait([(10, 8.6), (10, 14)], 1)


@de("glace")
def stalactites(f):
    f.rect(3, 4, 29, 6.4)
    for x, l, w in ((6.4, 12, 2.4), (12, 20, 3), (18.6, 15, 2.8), (25, 22, 2.8)):
        f.poly([(x - w, 6), (x + w, 6), (x, 6 + l)])
        f.trait([(x - w * .3, 8), (x - .2, 6 + l * .55)], .6, 0)
    f.rond(18.6, 26, 1.2)


@de("glace")
def armure_givre(f):
    f.poly([(6, 5), (12, 5), (13.4, 8.6), (18.6, 8.6), (20, 5), (26, 5), (28, 13), (23.4, 14.6), (23.4, 24), (16, 28.4), (8.6, 24), (8.6, 14.6), (4, 13)])
    g = Forme(32, 32)
    flocon(g, 16, 17, 6, 1.1)
    f.m.paste(0, (0, 0), g.m)


@de("glace")
def blizzard(f):
    vent(f, 3, 11, 13, 3)
    vent(f, 4, 25, 18, 2.8)
    flocon(f, 23, 9.6, 5, 1)
    flocon(f, 9, 17.6, 4.4, 1)
    flocon(f, 27, 20, 3, .8)


@de("glace")
def sentinelle_givre(f):
    f.rond(16, 22.4, 6.6).rond(16, 11, 5)
    for s in (-1, 1):
        f.rond(16 + s * 1.9, 10, .9, 0)
        f.trait([(16 + s * 6, 20), (16 + s * 11.6, 14)], 1.3)
        f.trait([(16 + s * 10.4, 15.4), (16 + s * 13, 16)], 1)
    f.poly([(15.4, 11.4), (20.6, 12.4), (15.4, 13)], 0)
    f.poly([(10.6, 7), (12, 2), (14.4, 4.6), (16, 1), (17.6, 4.6), (20, 2), (21.4, 7)])


@de("glace")
def souffle_glacial(f):
    f.poly([(3, 14), (3, 18), (27, 27), (22, 21.6), (29, 20), (22.6, 16), (29, 12), (22, 10.4), (27, 5)])
    flocon_ = Forme(32, 32)
    flocon(flocon_, 18, 16, 4.6, 1.1)
    f.m.paste(0, (0, 0), flocon_.m)


@de("glace")
def ere_glaciaire(f):
    flocon(f, 16, 14, 12.6, 1.8)
    f.poly([(3, 29), (7, 22), (10, 25.4), (13, 20.6), (16, 25), (19, 20.6), (22, 25.4), (25, 22), (29, 29)])


# ------------------------------------------------------------------ blasons des elements
BLASONS["eau"] = lambda f: (goutte(f, 16, 18.6, 9.4), f.pointe([(16 + 6 * math.cos(a * P / 30), 18.6 + 6 * math.sin(a * P / 30)) for a in range(3, 17)], .8, 1.8, 0))
BLASONS["air"] = lambda f: (vent(f, 3, 12.6, 15, 4.4, 2.6), vent(f, 6, 19.4, 18, 3.6, 2.4),
                            f.pointe([(4 + i * .42, 24.4) for i in range(30)] + spirale(17, 26.6, 2.2, .8, -P / 2, .7, 30), 1.2, 2.2))
BLASONS["terre"] = lambda f: (f.poly([(2.6, 27), (12, 8), (17, 16), (20.4, 11), (29.4, 27)]), f.poly([(12, 8), (15, 13), (12.6, 14.6), (10.4, 13), (9, 14)], 0),
                              f.poly([(16, 27), (20.4, 18), (24, 27)], 150))
BLASONS["feu"] = lambda f: (flamme(f, 16, 28, 25), flamme(f, 16.4, 27, 11.4, 0))
BLASONS["obscur"] = lambda f: (lune(f, 14.6, 16, 12), etoile(f, 22.6, 14.6, 4.6, 4, .3))
BLASONS["lumiere"] = lambda f: (soleil(f, 16, 16, 7.4, 16, 1.85), f.rond(16, 16, 5.6, 0), f.rond(16, 16, 4))
BLASONS["plante"] = lambda f: (feuille(f, 6, 27, -P / 4 - .08, 28, 7.6), f.pointe([(4 + i * .62, 29 - i * .66) for i in range(32)], 1.7, .5, 0),
                               [f.trait([(9 + i * 4, 23.6 - i * 4.2), (13.4 + i * 4, 23.4 - i * 4.2)], .8, 0) for i in range(3)], f.trait([(4, 29), (7, 26)], 1.6))
BLASONS["foudre"] = lambda f: (eclair(f, 16, 16, 27),)
BLASONS["glace"] = lambda f: (flocon(f, 16, 16, 13, 2),)


def image(element, dessin, blason=False):
    clair, sombre, trait = (np.array(hexa(c)[:3], dtype=np.float32) for c in ELEMENTS[element])
    n = 32 * S
    yy, xx = np.mgrid[0:n, 0:n].astype(np.float32)
    r = np.hypot(xx / S - 16, yy / S - 13) / 19
    k = np.clip(1 - r, 0, 1)[..., None] ** 1.1
    rgb = sombre * .75 + (clair * .82 - sombre * .75) * k
    # rayons discrets derriere le dessin
    a = np.arctan2(yy - n / 2, xx - n / 2)
    rgb *= (1 + .07 * np.sign(np.sin(a * 12)))[..., None]
    bord = np.minimum(np.minimum(xx, n - xx), np.minimum(yy, n - yy)) / S
    rgb *= (.55 + .45 * np.clip(bord / 4, 0, 1))[..., None]
    im = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    f = Forme(32, 32)
    dessin(f)
    m = f.m

    def couche(masque, couleur, force):
        c = Image.new("RGBA", im.size, tuple(int(v) for v in couleur) + (255,))
        c.putalpha(masque.point(lambda v: min(255, int(v * force))))
        im.alpha_composite(c)
    couche(m.filter(ImageFilter.GaussianBlur(3.2 * S)), np.minimum(clair * 1.15 + 20, 255), 1.1)
    ombre = Image.new("L", m.size, 0)
    ombre.paste(m, (int(.9 * S), int(1.1 * S)))
    couche(ombre.filter(ImageFilter.GaussianBlur(.7 * S)), sombre * .35, .85)
    couche(m, trait, 1)
    # le bas du dessin prend la couleur de l'element
    g = Image.fromarray((np.clip((yy / n - .45) / .55, 0, 1) * 150).astype(np.uint8))
    c = Image.new("RGBA", im.size, tuple(int(v) for v in clair) + (255,))
    c.putalpha(Image.fromarray((np.asarray(m, dtype=np.float32) * np.asarray(g, dtype=np.float32) / 255).astype(np.uint8)))
    im.alpha_composite(c)
    if blason:
        d = Forme(32, 32).rond(16, 16, 15.8)
        im.putalpha(d.m)
    return im.resize((48, 48), Image.BOX)


def main_():
    os.makedirs(DOSSIER + "sorts", exist_ok=True)
    for e, d in BLASONS.items():
        image(e, d, True).save(DOSSIER + "blason_%s.png" % e)
    for nom, (e, d) in SORTS.items():
        image(e, d).save(DOSSIER + "sorts/%s.png" % nom)
    print(len(BLASONS), "blasons,", len(SORTS), "sorts")


if __name__ == "__main__":
    main_()
