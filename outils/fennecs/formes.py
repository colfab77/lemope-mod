"""Formes du clan des fennecs : on evite l'effet « caisse ».

- chanfrein(m) : chaque cube assez gros devient trois cubes emboites qui biseautent ses douze aretes ;
- effile(...) : un membre fait de troncons de plus en plus fins, chaque troncon chanfreine ;
- lame(...) : une plaque inclinee (oreille, voile, lame) posee par son pied et son angle.
"""
import math
import commun  # noqa: F401
from geo import Cube

# matieres qui gardent leurs aretes vives (petits details, plans, lueurs)
VIVES = ('f_eye', 'f_nose', 'f_ember', 'f_glass', 's_eye', 's_ember')


def chanfrein(m, seuil=1.6, frac=0.24, maxi=1.6, sauf=VIVES):
    for b in m.bones:
        neuf = []
        for c in b.cubes:
            if c.faces is not None or c.mat in sauf or min(c.size) < seuil:
                neuf.append(c)
                continue
            ch = min(maxi, max(0.3, frac * min(c.size)))
            for i in range(3):
                o, s = list(c.origin), list(c.size)
                for ax in range(3):
                    if ax != i:
                        o[ax] += ch
                        s[ax] -= 2 * ch
                key = (c.uvkey, i) if c.uvkey is not None else None
                neuf.append(Cube(o, s, c.mat, pivot=c.pivot, rotation=c.rotation, faces=None, seed=c.seed * 3 + i, uvkey=key, mask=c.mask))
        b.cubes = neuf
    return m


def effile(m, bone, haut, sections, mat, dz=0.0, dx=0.0, chev=0.4):
    """Membre pendant (dans l'espace de l'os, vers le bas) : haut = (x, y, z) du centre du haut ;
    sections = [(longueur, largeur, epaisseur), ...] de plus en plus fines ; dz/dx : decalage total du bas."""
    x, y, z = haut
    n = len(sections)
    for k, (L, w, e) in enumerate(sections):
        ox, oz = x + dx * k / n, z + dz * k / n
        m.cube(bone, [ox - w / 2, y - L - chev / 2, oz - e / 2], [w, L + chev, e], mat)
        y -= L


def lame(m, bone, pied, larg, long_, ep, mat, rot=(0, 0, 0), avant=False, **kw):
    """Plaque dont le pied (milieu du bas) est en `pied`, qui monte vers +Y puis tournee de rot autour du pied."""
    x, y, z = pied
    return m.cube(bone, [x - larg / 2, y, z - ep / 2], [larg, long_, ep], mat, pivot=[x, y, z], rotation=list(rot), **kw)


def fuseau(m, bone, a, b, ra, rb, mat, n=3, ep=None, gonfle=0.0):
    """Troncon de a vers b (points), section ra -> rb (largeur) ; ep = rapport epaisseur/largeur ;
    gonfle > 0 : plus epais au milieu (queue touffue, abdomen)."""
    ep = ep or 1.0
    d = [b[i] - a[i] for i in range(3)]
    L = math.sqrt(sum(x * x for x in d))
    for k in range(n):
        t0, t1 = k / n, (k + 1) / n
        tm = (t0 + t1) / 2
        r = ra + (rb - ra) * tm + gonfle * math.sin(math.pi * tm)
        p = [a[i] + d[i] * t0 for i in range(3)]
        m.segment(bone, p, d, L / n + 0.5, r, r * ep, mat)


def ovoide(m, bone, a, b, R, mat, n=6, ep=1.0, oeuf=0.0, bouts=0.28):
    """Volume en oeuf de a vers b : tranches a section octogonale (deux poutres croisees) dont le rayon
    suit une ellipse ; oeuf > 0 grossit le cote b, oeuf < 0 le cote a ; bouts = rayon minimal aux extremites."""
    d = [b[i] - a[i] for i in range(3)]
    L = math.sqrt(sum(x * x for x in d))
    for k in range(n):
        t0, t1 = k / n, (k + 1) / n
        tm = (t0 + t1) / 2
        r = R * max(bouts, math.sqrt(max(0.0, 1 - (2 * tm - 1) ** 2))) * (1 + oeuf * (tm - 0.5))
        p = [a[i] + d[i] * t0 for i in range(3)]
        m.segment(bone, p, d, L / n + 0.4, 2 * r, 2 * r * ep * 0.7, mat)
        m.segment(bone, p, d, L / n + 0.4, 2 * r * 0.7, 2 * r * ep, mat)
