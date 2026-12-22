"""Formes : tout est dessine directement dans la pose de garde (points du monde), os sans rotation de repos."""
import math
import chemins_feuilles  # noqa: F401
from geo import Model  # noqa: F401


def cote(s):
    return 'l' if s > 0 else 'r'


def S(s, p):
    return [s * p[0], p[1], p[2]]


def add(p, d, k=1.0):
    return [p[i] + d[i] * k for i in range(3)]


def sub(a, b):
    return [a[i] - b[i] for i in range(3)]


def dot(a, b):
    return sum(a[i] * b[i] for i in range(3))


def croix(a, b):
    return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]


def norme(a):
    n = math.sqrt(dot(a, a)) or 1.0
    return [x / n for x in a]


def repere(d, u):
    d = norme(d)
    u = sub(u, [x * dot(u, d) for x in d])
    if dot(u, u) < 1e-6:
        u = croix(d, [1, 0, 0]) if abs(d[0]) < 0.9 else croix(d, [0, 1, 0])
    u = norme(u)
    return croix(u, d), u, d


def angles(n, u, d):
    ry = math.asin(max(-1, min(1, -n[2])))
    if abs(n[2]) > 0.99999:                                             # blocage de cardan : on met tout dans rx
        return [math.degrees(math.atan2(-d[1], u[1])), math.degrees(ry), 0.0]
    return [math.degrees(math.atan2(u[2], d[2])), math.degrees(ry), math.degrees(math.atan2(n[1], n[0]))]


def bloc(m, os_, p, d, u, L, larg, ep, mat, **kw):
    """Poutre de longueur L partant de p vers d ; ep : taille le long de u ; larg : taille en travers."""
    n, u, d = repere(d, u)
    return m.cube(os_, [p[0] - larg / 2, p[1] - ep / 2, p[2]], [larg, ep, L], mat, pivot=list(p), rotation=angles(n, u, d), **kw)


def barre(m, os_, p, q, larg, ep, mat, u=(0, 0, -1), rab=0.0, **kw):
    d = sub(q, p)
    L = math.sqrt(dot(d, d))
    return bloc(m, os_, add(p, d, -rab / L), d, u, L + 2 * rab, larg, ep, mat, **kw)


def chaine(m, os_, pts, tailles, mat, u=(0, 0, -1), rab=0.25):
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        barre(m, os_, p, q, tailles[i][0], tailles[i][1], mat if isinstance(mat, str) else mat[i], u, rab)


def pan(m, os_, p, d, face, L, larg, mat):
    """Tissu, meche ou plume : plan de longueur L ; face = direction vers laquelle il regarde."""
    return bloc(m, os_, p, d, face, L, larg, 0.24, mat, faces=['up', 'down'])


def pave(m, os_, c, t, mat, rot=None, **kw):
    """Cube donne par son centre."""
    o = [c[i] - t[i] / 2 for i in range(3)]
    if rot:
        kw.update(pivot=list(c), rotation=list(rot))
    return m.cube(os_, o, list(t), mat, **kw)


def paire(m, os_, c, t, mat, rot=None):
    m.mirror_group('p%d' % m._seed)
    for s in (1, -1):
        m.key_count = 0
        pave(m, os_, S(s, c), t, mat, [rot[0], s * rot[1], s * rot[2]] if rot else None)
    m.mirror_group(None)


def crane(m, os_, c, e, face=(0, 0, -1), mat='v_crane'):
    """Petit crane-trophee, tourne vers face."""
    haut = [0, 1, 0]
    n, u, d = repere(face, haut)
    def q(x, y, z):
        return [c[i] + (n[i] * x + u[i] * y + d[i] * z) * e for i in range(3)]
    bloc(m, os_, q(0, 0.3, -1.5), d, u, 3.0 * e, 2.8 * e, 2.4 * e, mat)
    bloc(m, os_, q(0, -1.2, -0.4), d, u, 1.8 * e, 1.9 * e, 1.0 * e, mat)
    for x in (-0.7, 0.7):
        bloc(m, os_, q(x, 0.0, 1.35), d, u, 0.25 * e, 0.85 * e, 0.9 * e, 'v_noir')
    bloc(m, os_, q(0, -0.9, 1.3), d, u, 0.2 * e, 0.4 * e, 0.5 * e, 'v_noir')


def maillons(m, os_, p, q, n, e, mat='v_fer2', fleche=0.0):
    """Chaine de p a q, qui pend de `fleche`."""
    pts = [[p[i] + (q[i] - p[i]) * k / n - (fleche * math.sin(math.pi * k / n) if i == 1 else 0) for i in range(3)] for k in range(n + 1)]
    for k, (a, b) in enumerate(zip(pts, pts[1:])):
        barre(m, os_, a, b, e * (1.0 if k % 2 else 0.4), e * (0.4 if k % 2 else 1.0), mat, rab=e * 0.2)


def agrandir(m, e):
    for b in m.bones:
        b.pivot = [x * e for x in b.pivot]
        for c in b.cubes:
            c.origin = [x * e for x in c.origin]
            c.size = [x * e for x in c.size]
            if c.pivot:
                c.pivot = [x * e for x in c.pivot]
    return m


# ------------------------------------------------------------------ vegetal
def feuille(m, os_, p, d, face, L, larg, mat, n=1, courbe=(0, 0, 0), s=(-1, 1)):
    """Feuille ou petale, en n morceaux qui se courbent (courbe est ajoutee a la direction a chaque morceau).
    s : partie de la largeur dessinee ((-1, 0) et (0, 1) : les deux moities d'une feuille pliee)."""
    p, d, face = list(p), norme(d), list(face)
    for i in range(n):
        l = L / n
        c = bloc(m, os_, p, d, face, l + (0.15 if i < n - 1 else 0), larg, 0.24, mat, faces=['up', 'down'], mask=(i / n, (i + 1) / n, s[0], s[1]))
        if m.key_prefix is None:
            c.seed = m._seed - i                                        # meme grain sur toute la feuille
        p = add(p, d, l)
        d2 = norme(add(d, courbe))
        face = add(face, d2, -dot(face, d2))
        d = d2
    return p


def ronde(m, os_, c, rx, rz, nb, L, larg, mat, dehors=0.3, tombe=-1.0, n=1, courbe=0.0, a0=-180.0, a1=180.0, var=0.0, dec=0.0):
    """Feuilles en rond autour de c (angle 0 = devant).  courbe > 0 : le bout s'ouvre vers l'exterieur."""
    plein = abs(a1 - a0) >= 359
    for k in range(nb):
        a = math.radians(a0 + (a1 - a0) * (k + dec) / (nb if plein else max(1, nb - 1)))
        o = [math.sin(a), 0, -math.cos(a)]
        p = [c[0] + o[0] * rx, c[1] + 0.12 * (k % 2), c[2] + o[2] * rz]
        d = [o[0] * dehors, tombe, o[2] * dehors]
        f = [o[0], 0.02, o[2]] if abs(tombe) > 0.3 else [0, 1, 0]
        feuille(m, os_, p, d, f, L * (1 - var * ((k * 3) % 4) / 3.0), larg, mat, n, [o[0] * courbe, 0, o[2] * courbe])


def disque(m, os_, c, r, h, mat, axe=(0, 1, 0)):
    """Disque octogonal (4 poutres croisees) : tranche de chapeau de champignon."""
    n, u, d = repere((0, 0, 1) if abs(axe[2]) < 0.9 else (0, 1, 0), axe)
    for k in range(4):
        a = math.radians(k * 45)
        v = [d[i] * math.cos(a) + n[i] * math.sin(a) for i in range(3)]
        bloc(m, os_, add(c, v, -r), v, u, 2 * r, r * 0.829, h - 0.03 * k, mat)


class Arme(object):
    """Repere d'une arme : origine dans la main, axe du manche, sens du tranchant."""

    def __init__(self, m, os_, H, axe, fil):
        self.m, self.o, self.H = m, os_, list(H)
        self.d = norme(axe)
        self.n = norme(croix(fil, self.d))
        self.f = croix(self.d, self.n)

    def q(self, t, f=0.0, n=0.0):
        return [self.H[i] + self.d[i] * t + self.f[i] * f + self.n[i] * n for i in range(3)]

    def v(self, t, f=0.0, n=0.0):
        return [self.d[i] * t + self.f[i] * f + self.n[i] * n for i in range(3)]

    def b(self, t0, t1, larg, ep, mat, f=0.0, n=0.0, pente=0.0):
        """Troncon de t0 a t1 ; larg le long du tranchant, ep en travers ; pente : devers vers le tranchant."""
        return bloc(self.m, self.o, self.q(t0, f, n), add(self.d, self.f, pente), self.f, t1 - t0, ep, larg, mat)

    def pic(self, t, f, n, d, L, base, mat, parts=3, courbe=(0, 0, 0)):
        return self.m.horn(self.o, self.q(t, f, n), self.v(*d), L, base, mat, bend=self.v(*courbe), parts=parts)

    def lame(self, t0, L, larg, mat, nerf='v_nerf', n=1, courbe=(0, 0, 0)):
        """Lame-feuille : deux moities pliees sur la nervure, qui est en relief."""
        for s in (1, -1):
            d = self.d
            p = self.q(t0, s * larg / 4)
            feuille(self.m, self.o, p, d, add(self.n, self.f, s * 0.35), L, larg / 2, mat, n, self.v(*courbe), (0, 1) if s > 0 else (-1, 0))
            feuille(self.m, self.o, p, d, add(self.n, self.f, -s * 0.35), L, larg / 2, mat, n, self.v(*courbe), (0, 1) if s > 0 else (-1, 0))
        p, d = self.q(t0 - 0.3), self.d
        for i in range(max(n, 2)):
            l = L * 0.92 / max(n, 2)
            bloc(self.m, self.o, p, d, self.f, l + 0.2, 0.62 - 0.15 * i / n, 0.62 - 0.15 * i / n, nerf)
            p = add(p, d, l)
            d = norme(add(d, self.v(*courbe)))
