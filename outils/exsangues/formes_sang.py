"""Formes des Exsangues : l'Atelier du bestiaire, plus des toiles decoupees (ailes de peau, linceuls) et des membres effiles."""
import math
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'bestiaire'))
from formes_bestiaire import Atelier, P, cote  # noqa: E402,F401

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))


def moins(a, b):
    return [a[i] - b[i] for i in range(3)]


def plus(a, b, k=1.0):
    return [a[i] + b[i] * k for i in range(3)]


def scal(a, b):
    return sum(a[i] * b[i] for i in range(3))


def croix(a, b):
    return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]


def norme(a):
    n = math.sqrt(scal(a, a))
    return [x / n for x in a]


def entre(a, b, t):
    return [a[i] + (b[i] - a[i]) * t for i in range(3)]


class Sang(Atelier):
    def toile(self, os_, pts, mat, veines=None, libre=(), envers=False):
        """Plan decoupe suivant le polygone pts (points 3D a peu pres coplanaires).
        veines : point d'ou partent les nervures ; libre : numeros des aretes au bord dechire (arete i = pts[i] vers pts[i+1])."""
        if envers:                                                   # retourne le plan : la doublure passe de l'autre cote
            nb = len(pts)
            pts, libre = pts[::-1], [(nb - 2 - i) % nb for i in libre]
        o = pts[0]
        U = norme(moins(pts[1], o))
        n = [0, 0, 0]
        for i in range(1, len(pts) - 1):
            n = plus(n, croix(moins(pts[i], o), moins(pts[i + 1], o)))
        N = norme(n)
        V = croix(U, N)                                              # repere direct : U x N = V
        q = [(scal(moins(p, o), U), scal(moins(p, o), V)) for p in pts]
        x0, x1 = min(a for a, _ in q), max(a for a, _ in q)
        z0, z1 = min(b for _, b in q), max(b for _, b in q)
        ry = math.asin(max(-1, min(1, -U[2])))
        rx, rz = math.atan2(N[2], V[2]), math.atan2(U[1], U[0])
        c = self.m.cube(os_, [o[0] + x0, o[1] - 0.05, o[2] + z0], [x1 - x0, 0.1, z1 - z0], mat, pivot=list(o),
                        rotation=[math.degrees(rx), math.degrees(ry), math.degrees(rz)], faces=['up', 'down'])
        c.poly = [(a - x0, b - z0) for a, b in q]
        c.libre = set(libre)
        v = veines or pts[0]
        c.veines = (scal(moins(v, o), U) - x0, scal(moins(v, o), V) - z0)
        c.dims = (x1 - x0, z1 - z0)
        return c

    def membre(self, os_, pts, ep, mat, rab=0.4):
        """Membre effile : une poutre par troncon ; ep = [(largeur, hauteur)] aux points."""
        for i in range(len(pts) - 1):
            a, b = ep[i], ep[i + 1]
            self.poutre(os_, pts[i], pts[i + 1], (a[0] + b[0]) / 2.0, (a[1] + b[1]) / 2.0, mat, rab=rab)

    def griffe(self, os_, p, d, L, e, mat='griffe', courbe=(0, -0.25, 0)):
        self.corne(os_, p, d, L, e, mat, courbe, n=4, fin=0.25)

    def aile(self, s, parent, E, C, W, H, R, pts, mat='membrane', peau='peau', peau_s='peau_s', g='griffe', k_=1.0, nom=''):
        """Grande aile de peau : E epaule, C coude, W poignet, H attache a la hanche, R creux du bord arriere, pts bouts des doigts.
        Os : aile, avant, doigt1..n ; chaque doigt porte la membrane qui le relie au suivant (l'aile peut donc se fermer)."""
        t = cote(s)
        b, v = 'aile%s_%s' % (nom, t), 'avant%s_%s' % (nom, t)

        def e(x, y=None):
            return (x * k_, (y or x) * k_)
        self.os(b, parent, E)
        self.membre(b, [E, entre(E, C, 0.5), C], [e(4.4, 5), e(4, 4.4), e(2.8, 3)], peau)
        self.toile(b, [E, C, entre(R, C, 0.06), H], mat, veines=C, libre=(2,))
        self.os(v, b, C)
        self.membre(v, [C, entre(C, W, 0.5), W], [e(3, 3.2), e(2.8, 3), e(2.2, 2.4)], peau)
        self.griffe(v, C, (0, 0.2, 1), 5 * k_, 1.8 * k_, g)
        self.toile(v, [C, W, pts[-1], entre(entre(pts[-1], R, 0.5), W, 0.22), R], mat, veines=C, libre=(2, 3))
        pouce = plus(W, [s * 0.6, 4, -3], k_)
        self.poutre(v, W, pouce, 1.6 * k_, 1.6 * k_, peau_s, rab=0.3)
        self.griffe(v, pouce, (s * 0.1, 0.7, -1), 7 * k_, 2.0 * k_, g, courbe=(0, -0.45, 0))
        for k, q in enumerate(pts):
            d = 'doigt%s%d_%s' % (nom, k + 1, t)
            self.os(d, v, W)
            m = plus(entre(W, q, 0.46), [0, (2.2, 2.6, 1.6, 0, 0)[k], -0.6], k_)             # phalange coudee
            self.membre(d, [W, m, q], [e(1.9), e(1.4), e(0.7)], peau_s, rab=0.3)
            self.bloc(d, m, (1.9 * k_,) * 3, peau_s, (20, 30, s * 40))
            self.griffe(d, q, moins(q, m), 3.4 * k_, 0.9 * k_, g, courbe=(0, -0.1, 0))
            if k < len(pts) - 1:
                z = pts[k + 1]
                self.toile(d, [W, q, entre(entre(q, z, 0.5), W, 0.2), z], mat, veines=W, libre=(1, 2))

    def echelle(self, k):
        for b in self.m.bones:
            for c in b.cubes:
                if getattr(c, 'poly', None) and not getattr(c, 'agrandi', False):
                    c.poly = [(x * k, z * k) for x, z in c.poly]
                    c.veines = tuple(x * k for x in c.veines)
                    c.dims = tuple(x * k for x in c.dims)
        return Atelier.echelle(self, k)
