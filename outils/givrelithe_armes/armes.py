"""Epee, hache, pioche, pelle et houe de givrelithe.

Dessinees debout comme celles de l'Ordre du Serment Brise (outils/chevaliers/armes.py) :
le manche suit Y, la main est en y = 0, le tranchant regarde vers -Z.
"""
import math

import numpy as np

import matieres  # noqa: F401
from geo import Model, rot_matrix


def euler(R):
    """Angles (x, y, z) en degres tels que rot_matrix(x, y, z) = R."""
    y = -math.asin(max(-1, min(1, R[2][0])))
    return [math.degrees(math.atan2(R[2][1], R[2][2])), math.degrees(y), math.degrees(math.atan2(R[1][0], R[0][0]))]


class Forge:
    def __init__(self, nom):
        self.m = Model(nom)
        self.m.bone('arme', None, [0, 0, 0])

    def cube(self, x, y, z, sx, sy, sz, mat, rot=None, piv=None, **att):
        kw = {}
        if rot:
            kw = dict(pivot=list(piv or (x + sx / 2, y + sy / 2, z + sz / 2)), rotation=list(rot))
        c = self.m.cube('arme', [x, y, z], [sx, sy, sz], mat, **kw)
        for k, v in att.items():
            setattr(c, k, v)
        return c

    def axe(self, y, h, ep, mat, prof=None, **att):
        p = prof or ep
        return self.cube(-ep / 2, y, -p / 2, ep, h, p, mat, **att)

    def bloc(self, y, h, ep, mat, z=0.0, **att):
        """Bague tournee de 45 degres : une section en losange, moins 'cube' que le reste."""
        return self.cube(-ep / 2, y, z - ep / 2, ep, h, ep, mat, rot=(0, 45, 0), **att)

    def eclat(self, base, angle, longueur, largeur, mat='g_cristal', penche=0):
        """Cristal effile. angle : 0 vers le haut, positif vers l'avant (-Z) ; penche : vers le cote."""
        R = np.array(rot_matrix(-angle, 0, penche)) @ np.array(rot_matrix(0, 45, 0))
        rot, y = euler(R), 0.0
        for k, (l, e) in enumerate(((0.42, 1.0), (0.32, 0.72), (0.26, 0.40))):
            L, s = longueur * l, largeur * e
            self.cube(base[0] - s / 2, base[1] + y, base[2] - s / 2, s, L, s, mat, rot=rot, piv=base, etage=(k, 3))
            y += L

    def lame(self, y, profil, ep):
        """Lame effilee a deux tranchants. profil : [(longueur, demi-largeur au depart), ...] puis la demi-largeur finale.
        A chaque troncon, une ame droite et deux bords inclines qui suivent l'effilement (au plus de moitie)."""
        for k in range(len(profil) - 1):
            L, bas = profil[k]
            haut = profil[k + 1][1]
            a = math.degrees(math.atan2(bas - haut, L))
            e = ep - 0.02 * k
            self.cube(-e / 2 + 0.01, y, -haut, e - 0.02, L, 2 * haut, 'g_lame', fil='ame')
            self.cube(-e / 2, y, -bas, e, L / math.cos(math.radians(a)), haut, 'g_lame', rot=(a, 0, 0), piv=(0, y, -bas), fil='av')
            self.cube(-e / 2, y, bas - haut, e, L / math.cos(math.radians(a)), haut, 'g_lame', rot=(-a, 0, 0), piv=(0, y, bas), fil='ar')
            y += L

    def manche(self, bas, haut):
        """Manche commun aux outils : bois sombre, cuir bleu, bagues d'argent, talon de glace."""
        self.axe(bas, haut - bas, 0.95, 'g_bois')
        self.axe(-2.4, 5.4, 1.12, 'g_cuir')
        for y in (-2.9, 3.0):
            self.axe(y, 0.5, 1.3, 'g_argent')
        self.axe(bas - 0.4, 1.3, 1.35, 'g_acier')
        self.eclat((0, bas - 0.2, 0), 180, 1.9, 0.9)


def epee():
    a = Forge('epee')
    # pommeau : cristal pris dans l'argent
    a.eclat((0, -4.0, 0), 180, 2.0, 1.15)
    a.bloc(-4.1, 0.8, 1.25, 'g_argent')
    a.axe(-3.4, 6.0, 0.85, 'g_cuir')
    a.axe(-0.4, 0.4, 1.0, 'g_argent')
    # garde : bloc d'acier, deux ailes d'argent relevees, pointes de glace
    a.cube(-0.75, 2.4, -1.5, 1.5, 1.7, 3.0, 'g_borde')
    for s in (-1, 1):
        a.cube(-0.5, 2.75, min(0, s * 3.4) + s * 1.1, 1.0, 0.95, 3.4, 'g_argent', rot=(-s * 20, 0, 0), piv=(0, 3.2, s * 1.2))
        a.cube(-0.62, 2.55, min(0, s * 1.3) + s * 1.1, 1.24, 1.3, 1.3, 'g_acier', rot=(-s * 20, 0, 0), piv=(0, 3.2, s * 1.2))
        a.eclat((0, 4.3, s * 4.2), -s * 18, 2.7, 0.9)
    a.cube(-0.95, 2.75, -0.5, 1.9, 1.0, 1.0, 'g_gemme', rot=(45, 0, 0))
    # lame : effilee, ame sombre au zigzag lumineux, ergots de glace pres de la garde
    a.lame(4.0, [(16.5, 1.6), (2.2, 1.0), (1.2, 0.55), (0.8, 0.28), (0, 0.14)], 0.5)
    a.cube(-0.36, 3.9, -0.75, 0.72, 14.4, 1.5, 'g_coeur')
    a.cube(-0.35, 17.77, -0.53, 0.70, 1.06, 1.06, 'g_coeur', rot=(45, 0, 0))
    a.cube(-0.48, 3.9, -1.25, 0.96, 1.5, 2.5, 'g_acier')
    for s in (-1, 1):
        for y, L in ((5.6, 2.6), (8.2, 2.0)):
            a.eclat((0, y, s * 1.15), -s * 32, L, 0.75)
    return a.m


def hache():
    a = Forge('hache')
    a.manche(-7.0, 14.0)
    a.axe(8.0, 7.2, 1.25, 'g_acier')
    a.axe(7.7, 0.5, 1.5, 'g_argent')
    # tete : ferrure bordee, croissant de glace en trois plans, barbe vers le bas
    a.cube(-0.80, 10.35, -1.9, 1.6, 3.7, 3.7, 'g_borde')
    a.cube(-0.30, 10.0, -5.8, 0.60, 4.4, 4.4, 'g_lame', fil='av')
    a.cube(-0.29, 13.0, -5.8, 0.58, 3.4, 3.6, 'g_lame', rot=(20, 0, 0), piv=(0, 13.6, -5.8), fil='av')
    a.cube(-0.28, 5.6, -5.8, 0.56, 5.8, 3.0, 'g_lame', rot=(-20, 0, 0), piv=(0, 10.8, -5.8), fil='av')
    a.cube(-0.42, 11.6, -3.4, 0.84, 1.2, 1.8, 'g_argent')
    # dos : bec de glace, pointe au sommet
    a.eclat((0, 12.2, 1.2), -102, 3.6, 1.35)
    a.bloc(14.9, 0.6, 1.15, 'g_argent')
    a.eclat((0, 15.2, 0), 0, 2.4, 1.0)
    # fourrure de yeti nouee sous la tete
    a.axe(6.0, 1.9, 1.5, 'g_poil')
    return a.m


def pioche():
    a = Forge('pioche')
    a.manche(-7.0, 13.0)
    a.axe(8.6, 5.0, 1.25, 'g_acier')
    a.axe(8.3, 0.5, 1.5, 'g_argent')
    a.cube(-0.95, 11.4, -1.5, 1.9, 2.5, 3.0, 'g_borde')
    a.cube(-1.1, 12.15, -0.5, 2.2, 1.0, 1.0, 'g_gemme', rot=(45, 0, 0))
    for s in (-1, 1):
        # bras d'acier qui se courbe, puis longue pointe de glace
        a.cube(-0.65, 11.8, min(0, s * 3.2) + s * 1.2, 1.3, 1.7, 3.2, 'g_acier', rot=(s * 12, 0, 0), piv=(0, 12.7, s * 1.3))
        a.cube(-0.80, 11.65, min(0, s * 0.6) + s * 3.9, 1.6, 2.0, 0.6, 'g_argent', rot=(s * 12, 0, 0), piv=(0, 12.7, s * 1.3))
        a.cube(-0.55, 11.45, min(0, s * 2.7) + s * 4.2, 1.1, 1.35, 2.7, 'g_lame', rot=(s * 26, 0, 0), piv=(0, 12.1, s * 4.2), fil='haut')
        a.eclat((0, 11.0, s * 6.3), -s * 126, 3.4, 1.0)
    a.eclat((0, 13.7, 0), 0, 1.9, 1.0)
    return a.m


def pelle():
    a = Forge('pelle')
    a.manche(-7.0, 11.0)
    a.axe(8.0, 3.6, 1.3, 'g_acier')
    a.axe(7.7, 0.5, 1.55, 'g_argent')
    # fer : epaulement d'acier, plat de glace, pointe
    a.cube(-0.5, 10.9, -2.0, 1.0, 1.3, 4.0, 'g_borde')
    a.cube(-0.30, 11.9, -1.95, 0.60, 3.8, 3.9, 'g_lame', fil='deux')
    a.lame(15.6, [(1.6, 1.95), (1.0, 1.1), (0.6, 0.55), (0, 0.28)], 0.58)
    a.cube(-0.42, 11.7, -0.75, 0.84, 3.8, 1.5, 'g_coeur')
    a.cube(-0.41, 14.97, -0.53, 0.82, 1.06, 1.06, 'g_coeur', rot=(45, 0, 0))
    a.cube(-0.75, 11.05, -0.5, 1.5, 1.0, 1.0, 'g_gemme', rot=(45, 0, 0))
    return a.m


def houe():
    a = Forge('houe')
    a.manche(-7.0, 13.0)
    a.axe(8.8, 4.6, 1.25, 'g_acier')
    a.axe(8.5, 0.5, 1.5, 'g_argent')
    a.cube(-0.95, 11.3, -1.4, 1.9, 2.3, 2.8, 'g_borde')
    a.cube(-1.1, 11.95, -0.5, 2.2, 1.0, 1.0, 'g_gemme', rot=(45, 0, 0))
    # col d'argent vers l'avant, large lame de glace qui descend
    a.cube(-0.5, 12.0, -4.2, 1.0, 1.1, 3.0, 'g_acier', rot=(-8, 0, 0), piv=(0, 12.5, -1.3))
    a.cube(-0.62, 11.0, -5.3, 1.24, 1.9, 1.5, 'g_argent')
    a.cube(-0.32, 7.6, -5.9, 0.64, 4.2, 2.4, 'g_lame', rot=(-14, 0, 0), piv=(0, 11.8, -4.6), fil='av')
    a.eclat((0, 12.2, 1.2), -112, 2.6, 1.15)
    a.eclat((0, 13.4, 0), 0, 1.7, 0.95)
    return a.m


TOUTES = {'sword': ('Épée', epee), 'axe': ('Hache', hache), 'pickaxe': ('Pioche', pioche), 'shovel': ('Pelle', pelle), 'hoe': ('Houe', houe)}
