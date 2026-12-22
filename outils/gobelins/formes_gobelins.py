"""Formes : tout est dessine directement dans la pose de garde (points du monde), os sans rotation de repos."""
import math
import chemins_gobelins  # noqa: F401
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


def crane(m, os_, c, e, face=(0, 0, -1), mat='g_crane'):
    """Petit crane-trophee, tourne vers face."""
    haut = [0, 1, 0]
    n, u, d = repere(face, haut)
    def q(x, y, z):
        return [c[i] + (n[i] * x + u[i] * y + d[i] * z) * e for i in range(3)]
    bloc(m, os_, q(0, 0.3, -1.5), d, u, 3.0 * e, 2.8 * e, 2.4 * e, mat)
    bloc(m, os_, q(0, -1.2, -0.4), d, u, 1.8 * e, 1.9 * e, 1.0 * e, mat)
    for x in (-0.7, 0.7):
        bloc(m, os_, q(x, 0.0, 1.35), d, u, 0.25 * e, 0.85 * e, 0.9 * e, 'g_noir')
    bloc(m, os_, q(0, -0.9, 1.3), d, u, 0.2 * e, 0.4 * e, 0.5 * e, 'g_noir')


def maillons(m, os_, p, q, n, e, mat='g_fer2', fleche=0.0):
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
