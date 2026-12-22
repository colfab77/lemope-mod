"""Poutre orientee : direction ET face superieure imposees (Model.segment tourne le roulis autour de Z du monde)."""
import math


def _n(v):
    g = math.sqrt(sum(x * x for x in v)) or 1.0
    return [x / g for x in v]


def croix(a, b):
    return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]


def lame(m, b, p, d, L, w, h, mat, haut=(0, 1, 0), **kw):
    """Part de p vers d ; largeur w en travers, epaisseur h le long de `haut` (redresse perpendiculairement a d)."""
    z = _n(d)
    x = _n(croix(haut, z))
    y = croix(z, x)
    ry = -math.degrees(math.asin(max(-1, min(1, x[2]))))
    rx = math.degrees(math.atan2(y[2], z[2]))
    rz = math.degrees(math.atan2(x[1], x[0]))
    m.cube(b, [p[0] - w / 2.0, p[1] - h / 2.0, p[2]], [w, h, L], mat, pivot=list(p), rotation=[rx, ry, rz], **kw)
    return [p[i] + z[i] * L for i in range(3)]


def plan(m, b, p, d, L, w, mat, haut=(0, 1, 0), ep=0.3):
    """Lame visible des deux cotes seulement (nageoire, meche, voile)."""
    return lame(m, b, p, d, L, w, ep, mat, haut, faces=['up', 'down'])


def tronc(m, b, p, d, L, w, h, mat, mat2=None, rab=0.6, haut=(0, 1, 0)):
    """Volume a huit pans : deux poutres croisees."""
    z = _n(d)
    q = [p[i] - z[i] * rab / 2 for i in range(3)]
    lame(m, b, q, d, L + rab, w, h * 0.68, mat, haut)
    lame(m, b, q, d, L + rab * 0.9, w * 0.68, h, mat2 or mat, haut)
