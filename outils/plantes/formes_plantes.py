"""Formes vegetales : poutres orientees, tubes a pans, feuilles courbes, fleurs, raquettes."""
import math
import numpy as np
import matieres_plantes  # noqa: F401


def seg(m, b, p, q, w, h, mat, n=(0, 1, 0), plus=0.0, **kw):
    """Poutre de p a q ; n = cote du dessus (la face « up » regarde vers n)."""
    p, q, n = np.array(p, float), np.array(q, float), np.array(n, float)
    z = q - p
    L = np.linalg.norm(z)
    z = z / L
    y = n - z * (n @ z)
    if np.linalg.norm(y) < 1e-3:
        y = np.array([0, 0, -1.0]) - z * -z[2] if abs(z[2]) < 0.9 else np.array([1.0, 0, 0]) - z * z[0]
    y = y / np.linalg.norm(y)
    x = np.cross(y, z)
    if abs(x[2]) > 0.99999:                                              # blocage de cardan : tout passe par X
        rot = [math.degrees(math.atan2(-x[2] * y[0], y[1])), -90.0 * np.sign(x[2]), 0.0]
    else:
        rot = [math.degrees(math.atan2(y[2], z[2])), math.degrees(math.asin(max(-1, min(1, -x[2])))), math.degrees(math.atan2(x[1], x[0]))]
    p = p - z * plus / 2
    return m.cube(b, [p[0] - w / 2, p[1] - h / 2, p[2]], [w, h, L + plus], mat, pivot=list(p), rotation=rot, **kw)


def pic(m, b, p, d, L, e, mat='p_epine', parts=1, courbe=(0, 0, 0)):
    """Epine : parts troncons de plus en plus fins."""
    p, d = np.array(p, float), np.array(d, float)
    d = d / np.linalg.norm(d)
    for i in range(parts):
        q = p + d * L / parts
        s = e * (1 - 0.75 * i / parts)
        seg(m, b, p, q, s, s, '%s@%d/%d' % (mat, i, parts) if parts > 1 and mat.startswith('p_') else mat, plus=0.3)
        p, d = q, d + np.array(courbe, float)
        d = d / np.linalg.norm(d)
    return p


def tube(m, b, pts, rayons, n, mats, ep=1.4, cle=None, tour=(0, 360), phase=0.0, plus=0.5, piques=None, dedans=None):
    """Surface a pans autour d'une ligne.  mats : une matiere ou une par troncon.  piques = (pas, longueur, matiere)."""
    pts = [np.array(p, float) for p in pts]
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        ax = q - p
        L = np.linalg.norm(ax)
        ax = ax / L
        ref = np.array([0, 0, -1.0]) if abs(ax[2]) < 0.8 else np.array([0, 1.0, 0])
        u = ref - ax * (ref @ ax)
        u /= np.linalg.norm(u)
        w = np.cross(u, ax)
        r0, r1 = rayons[i], rayons[i + 1]
        mat = mats if isinstance(mats, str) else mats[i]
        for k in range(n):
            a = math.radians(tour[0] + (k + 0.5 * bool(tour != (0, 360)) + phase) * (tour[1] - tour[0]) / n)
            o = u * math.cos(a) + w * math.sin(a)
            P0, P1 = p + o * r0, q + o * r1
            nor = np.cross(np.cross(P1 - P0, o), P1 - P0)
            if nor @ o < 0:
                nor = -nor
            nor = nor / (np.linalg.norm(nor) or 1)
            larg = 2 * max(r0, r1) * math.tan(math.pi / n * (tour[1] - tour[0]) / 360) + 0.15
            kw = {'uvkey': (cle, i, k % 3)} if cle else {}
            seg(m, b, P0 - nor * ep / 2, P1 - nor * ep / 2, larg, ep, mat, n=nor, plus=plus, **kw)
            if dedans:
                seg(m, b, P0 - nor * (ep + 0.2), P1 - nor * (ep + 0.2), larg, 0.4, dedans, n=nor, plus=plus)
            if piques:
                pas, lon, pm = piques
                nb = max(1, int(np.linalg.norm(P1 - P0) / pas))
                for j in range(nb):
                    c = P0 + (P1 - P0) * (j + 0.5 + 0.25 * (k % 2)) / nb
                    pic(m, b, c, o + ax * (0.25 if (j + k) % 2 else -0.15), lon * 1.15, 0.42, pm)


def feuille(m, b, p, d, n, L, larg, mat, parts=1, courbe=0.0):
    """Feuille ou petale decoupe ; courbe = degres de flexion vers l'arriere (oppose a n) a chaque morceau."""
    p, d, n = (np.array(x, float) for x in (p, d, n))
    d = d / np.linalg.norm(d)
    n = n - d * (n @ d)
    n = n / np.linalg.norm(n)
    c, s = math.cos(math.radians(courbe)), math.sin(math.radians(courbe))
    for i in range(parts):
        q = p + d * L / parts
        seg(m, b, p, q, larg, 0.3, '%s@%d/%d' % (mat, i, parts) if parts > 1 else mat, n=n, plus=0.0 if parts == 1 else 0.2, faces=['up', 'down'])
        p = q
        d, n = d * c - n * s, n * c + d * s
    return p


def repere(d):
    d = np.array(d, float)
    d = d / np.linalg.norm(d)
    u = np.cross(d, [0, 0, 1.0] if abs(d[2]) < 0.9 else [1.0, 0, 0])
    u /= np.linalg.norm(u)
    return d, u, np.cross(d, u)


def fleur(m, b, p, d, r, mat, coeur='p_nectar', n=7, rangs=2, ouverture=0.55, larg=0.62):
    """Fleur ouverte vers d."""
    d, u, w = repere(d)
    p = np.array(p, float)
    for g in range(rangs):
        for k in range(n):
            a = 2 * math.pi * (k + 0.5 * g) / n
            o = u * math.cos(a) + w * math.sin(a)
            dd = o + d * (ouverture + 0.75 * g)
            feuille(m, b, p + o * r * 0.12 + d * 0.15 * g, dd, d - o * 0.4, r * (1 - 0.2 * g), r * larg, mat, parts=2, courbe=18)
    e = r * 0.32
    seg(m, b, p, p + d * e * 1.5, e, e, coeur)
    for k in range(5):
        a = 2 * math.pi * k / 5
        o = u * math.cos(a) + w * math.sin(a)
        seg(m, b, p + o * e * 0.6, p + o * e * 1.2 + d * r * 0.55, 0.45, 0.45, 'p_epine_or')


def raquette(m, b, p, d, n, L, W, ep, mat, profil=(0.42, 0.7, 0.88, 0.97, 1.0, 0.98, 0.88, 0.62)):
    """Raquette (ou petale epais) ovale : tranches de largeurs differentes."""
    p, d = np.array(p, float), np.array(d, float)
    d = d / np.linalg.norm(d)
    N = len(profil)
    for i, k in enumerate(profil):
        seg(m, b, p + d * L * i / N, p + d * L * (i + 1) / N, W * k, ep * (0.8 + 0.2 * k), mat, n=n, plus=0.0)
    return p + d * L


def cote(s):
    return 'l' if s > 0 else 'r'
