"""Formes communes du griffon, du loup-garou, du minotaure et de la mimique.
Ici chaque piece est orientee par sa direction ET par la direction de son dessus : pas de surprise sur les poses droites."""
import math
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'epique'))
import chemins_epique  # noqa: E402,F401
sys.path.insert(0, ICI)
RACINE, ASSETS = chemins_epique.RACINE, chemins_epique.ASSETS
import matieres_fab  # noqa: E402,F401


def P(s, x, y, z):
    return [s * x, y, z]


def cote(s):
    return 'l' if s > 0 else 'r'


def norme(v):
    g = math.sqrt(sum(x * x for x in v)) or 1
    return [x / g for x in v]


def vect(a, b):
    return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]


def plus(p, *termes):
    """p + k1*v1 + k2*v2 ..."""
    r = list(p)
    for k, v in termes:
        r = [r[i] + k * v[i] for i in range(3)]
    return r


def repere(d, haut):
    ez = norme(d)
    k = sum(a * b for a, b in zip(ez, haut))
    ey = [haut[i] - k * ez[i] for i in range(3)]
    if sum(x * x for x in ey) < 1e-6:
        ey = [0, 0, -1] if abs(ez[2]) < 0.9 else [0, 1, 0]
        k = sum(a * b for a, b in zip(ez, ey))
        ey = [ey[i] - k * ez[i] for i in range(3)]
    ey = norme(ey)
    return vect(ey, ez), ey, ez


def poutre(m, b, p, d, L, w, h, mat, haut=(0, 1, 0), **kw):
    """Poutre de p vers d ; h est mesure dans la direction « haut ».  Renvoie le bout."""
    ex, ey, ez = repere(d, haut)
    ry = -math.asin(max(-1, min(1, ex[2])))
    rot = [math.degrees(math.atan2(ey[2], ez[2])), math.degrees(ry), math.degrees(math.atan2(ex[1], ex[0]))]
    if abs(ex[2]) > 0.99999:                                          # largeur pile le long de z : le calcul general ne sait plus tourner
        rot = [math.degrees(math.atan2(-ez[1], ey[1])), math.degrees(ry), 0]
    m.cube(b, [p[0] - w / 2, p[1] - h / 2, p[2]], [w, h, L], mat, pivot=list(p), rotation=rot, **kw)
    return plus(p, (L, ez))


def lame(m, b, p, d, n, L, larg, mat):
    """Piece plate (plume, meche, tissu) dont la face regarde vers n."""
    return poutre(m, b, p, d, L, larg, 0.3, mat, haut=n, faces=['up', 'down'])


def membre(m, b, pts, tailles, mats, haut=(0, 0, -1), chev=1.0):
    """Suite de poutres ; tailles = [(largeur, epaisseur dans la direction haut)]."""
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        u = norme(d)
        w, h = tailles[i]
        poutre(m, b, plus(p, (-chev / 2, u)), d, L + chev, w, h, mats if isinstance(mats, str) else mats[i], haut)


def pelage(m, b, p, q, w, h, mats, rangs, L, larg, haut=(0, 0, -1), faces='NSEO', ecart=0.22, sens=1, debut=0.0, fin=1.0):
    """Rangs de meches autour d'un membre p->q de section w x h.  Faces : N = cote « haut », S = oppose, E et O = flancs."""
    ex, ey, ez = repere([q[k] - p[k] for k in range(3)], haut)
    lon = math.sqrt(sum((q[k] - p[k]) ** 2 for k in range(3)))
    cotes = {'N': (ey, ex, h / 2, w), 'S': ([-x for x in ey], ex, h / 2, w), 'E': (ex, ey, w / 2, h), 'O': ([-x for x in ex], ey, w / 2, h)}
    for r in range(rangs):
        u = debut + (fin - debut) * r / max(1, rangs - 1) if rangs > 1 else debut
        mat = mats if isinstance(mats, str) else mats[min(len(mats) - 1, r * len(mats) // rangs)]
        for f in faces:
            n, t, dist, etendue = cotes[f]
            nb = max(1, int(round(etendue / (larg * 0.72))))
            for k in range(nb):
                x = ((k + 0.5) / nb - 0.5) * etendue * 0.96 + (0.35 if r % 2 else -0.35)
                pos = plus(p, (u * lon, ez), (dist + 0.25 + 0.14 * (k % 2), n), (x, t))
                d = plus([sens * a for a in ez], (ecart + 0.05 * ((k + r) % 3), n), (0.12 * x / max(1, etendue) * 2, t))
                lame(m, b, pos, d, n, L * (0.88 + 0.12 * ((k * 2 + r) % 3)), larg, mat)


def corne(m, b, p, d, L, base, mat, courbe=(0, 0, 0), n=6, pointe=0.25, haut=(0, 1, 0)):
    p, d = list(p), norme(d)
    for i in range(n):
        e = base * (1 - (1 - pointe) * i / max(1, n - 1))
        f = poutre(m, b, p, d, L / n + 0.5, e, e, mat, haut)
        p = plus(p, (L / n, norme(d)))
        d = norme([d[k] + courbe[k] for k in range(3)])
    return p


def anneau(m, b, centre, axe, r, n, larg, ep, mat, haut=(0, 1, 0), a0=0, a1=360, ry=1.0):
    """Anneau de n plaques autour d'un axe ; larg = largeur le long de l'axe."""
    ex, ey, ez = repere(axe, haut)
    for k in range(n):
        a = math.radians(a0 + (a1 - a0) * (k + 0.5) / n)
        rad = plus([0, 0, 0], (math.sin(a), ex), (math.cos(a) * ry, ey))
        tan = plus([0, 0, 0], (math.cos(a), ex), (-math.sin(a) * ry, ey))
        lon = 2 * r * math.tan(math.radians(abs(a1 - a0) / n / 2)) + 0.3
        c = plus(centre, (r, rad), (-lon / 2, norme(tan)))
        poutre(m, b, c, tan, lon, larg, ep, mat, rad)
