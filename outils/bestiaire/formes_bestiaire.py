"""Formes franches (peu de cubes ronds, beaucoup d'aretes) partagees par les creatures du bestiaire.

Tout se dessine pour le cote +1 (os '_l') ; le cote -1 est le miroir. Avant vers -Z, sol a y = 0, 16 px = un bloc.
"""
import chemins_bestiaire  # noqa: F401
from geo import Model  # noqa: F401


def cote(s):
    return 'l' if s > 0 else 'r'


def P(s, x, y, z):
    return [s * x, y, z]


class Atelier(object):
    """Raccourcis de dessin autour d'un Model."""

    def __init__(self, nom):
        self.m = Model(nom)

    def os(self, nom, parent, pivot, rot=(0, 0, 0)):
        return self.m.bone(nom, parent, pivot, rot)

    def bloc(self, os_, centre, taille, mat, rot=None, **kw):
        """Cube donne par son centre, tourne autour de ce centre."""
        o = [centre[i] - taille[i] / 2.0 for i in range(3)]
        if rot:
            kw.update(pivot=list(centre), rotation=list(rot))
        return self.m.cube(os_, o, list(taille), mat, **kw)

    def paire(self, os_, centre, taille, mat, rot=None):
        """Le meme bloc a gauche et a droite, sur le meme os."""
        for s in (1, -1):
            self.cote(os_, s, centre, taille, mat, rot)

    def cote(self, os_, s, centre, taille, mat, rot=None):
        r = [rot[0], s * rot[1], s * rot[2]] if rot else None
        return self.bloc(os_, P(s, *centre), taille, mat, r)

    def poutre(self, os_, a, b, l, h, mat, roll=0, rab=0.0):
        """Poutre du point a au point b (section l x h), prolongee de rab a chaque bout."""
        d = [b[i] - a[i] for i in range(3)]
        n = sum(x * x for x in d) ** 0.5
        d = [x / n for x in d]
        a = [a[i] - d[i] * rab for i in range(3)]
        return self.m.segment(os_, a, d, n + 2 * rab, l, h, mat, roll=roll)[1]

    def meche(self, os_, p, d, L, l, mat, ep=None, bout=None, roll=0):
        """Touffe de poils plate et pointue : trois troncons qui s'affinent."""
        ep = ep or l * 0.5
        n = sum(x * x for x in d) ** 0.5
        d = [x / n for x in d]
        q = list(p)
        for t, k in ((0.42, 1.0), (0.33, 0.7), (0.25, 0.38)):
            self.m.segment(os_, q, d, L * t + 0.2, l * k, ep * k, bout if (bout and k < 0.5) else mat, roll=roll)
            q = [q[i] + d[i] * L * t for i in range(3)]

    def corne(self, os_, p, d, L, base, mat, courbe=(0, 0, 0), n=5, bout=None, fin=0.2):
        """Corne courbe ; les derniers troncons prennent la matiere bout."""
        q, d = list(p), list(d)
        for i in range(n):
            t = i / float(n - 1) if n > 1 else 0
            e = base * (1 - (1 - fin) * t)
            _, f = self.m.segment(os_, q, d, L / n + 0.5, e, e, bout if (bout and t > 0.55) else mat)
            g = sum(x * x for x in d) ** 0.5
            q = [q[k] + d[k] / g * L / n for k in range(3)]
            d = [d[k] / g + courbe[k] for k in range(3)]
        return q

    def plume(self, os_, p, d, L, l, mat, bout=None, ep=0.7, roll=0):
        n = sum(x * x for x in d) ** 0.5
        d = [x / n for x in d]
        self.m.segment(os_, p, d, L * 0.72, l, ep, mat, roll=roll)
        q = [p[i] + d[i] * L * 0.70 for i in range(3)]
        self.m.segment(os_, q, d, L * 0.2, l * 0.78, ep * 0.8, bout or mat, roll=roll)
        q = [p[i] + d[i] * L * 0.88 for i in range(3)]
        self.m.segment(os_, q, d, L * 0.12, l * 0.42, ep * 0.6, bout or mat, roll=roll)

    def chaine(self, os_, p, d, n, t, mat):
        """Maillons alternes le long de d."""
        g = sum(x * x for x in d) ** 0.5
        d = [x / g for x in d]
        for i in range(n):
            q = [p[k] + d[k] * i * t * 1.5 for k in range(3)]
            self.m.segment(os_, q, d, t * 2.0, t * 1.3 if i % 2 else t * 0.45, t * 0.45 if i % 2 else t * 1.3, mat)

    def echelle(self, k):
        """Agrandit tout le modele autour du sol."""
        for b in self.m.bones:
            b.pivot = [x * k for x in b.pivot]
            for c in b.cubes:
                c.origin = [x * k for x in c.origin]
                c.size = [x * k for x in c.size]
                if c.pivot:
                    c.pivot = [x * k for x in c.pivot]
        return self.m
