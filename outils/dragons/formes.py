"""Formes communes aux dragons legendaires : membranes d'ailes, plumes, epines, rangees de dents."""
import math
import commun  # noqa: F401
from dragon import box, P, inside


def cote(s):
    return 'l' if s > 0 else 'r'


def membrane(m, s, poly, ranges, y, mat='membrane', step=2.0, groupe='mb'):
    """Toile d'aile faite de bandes de 2 px (plans horizontaux a la hauteur y), decoupees selon le contour poly
    (points (x, z) du cote gauche). ranges : [(os, x0, x1)] : chaque bande suit l'os de sa tranche."""
    zmin = min(p[1] for p in poly) - 2
    zmax = max(p[1] for p in poly) + 2
    for bone, x0, x1 in ranges:
        m.mirror_group('%s_%s' % (groupe, bone[:-2]))
        x = x0
        while x < x1 - 0.01:
            xc = x + step / 2
            zs = [zmin + k * 0.5 for k in range(int((zmax - zmin) * 2))]
            ins = [z for z in zs if inside(poly, xc, z)]
            if ins:
                runs = []
                start = prev = ins[0]
                for z in ins[1:]:
                    if z - prev > 0.6:
                        runs.append((start, prev))
                        start = z
                    prev = z
                runs.append((start, prev))
                for a, b in runs:
                    if b - a < 0.8:
                        continue
                    box(m, bone, s, x, y, a, step, 0, b - a + 0.5, mat, faces=['up'])
            x += step
        m.mirror_group(None)


def plume(m, bone, base, yaw, pitch, L, W, roll=0, mat='plume'):
    """Plume plate (une seule face, vue des deux cotes en jeu) qui part de base vers +Z,
    tournee de yaw (vers +x si > 0) et pitch (vers le haut si > 0)."""
    x, y, z = base
    return m.cube(bone, [x - W / 2, y, z], [W, 0, L], mat, faces=['up'], pivot=[x, y, z], rotation=[-pitch, yaw, roll])


def scallop(a, b, centre, k):
    """Point de controle entre deux pointes de doigts, tire vers le poignet (bord festonne de l'aile)."""
    mx, mz = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
    return (mx + (centre[0] - mx) * k, mz + (centre[1] - mz) * k)


def norm(d):
    n = math.sqrt(sum(x * x for x in d))
    return [x / n for x in d]


CORPS_MATS = ('ecaille', 'ecaille_clair', 'ecaille_sombre', 'ventre', 'ventre_sombre', 'acier', 'masque')


def arrondir(m, mats=CORPS_MATS, seuil=4.0):
    """Casse l'effet « caisse » : chaque gros cube de chair est remplace par trois cubes emboites
    (un par axe) qui chanfreinent ses douze aretes ; vu de loin la masse parait arrondie."""
    from geo import Cube
    for b in m.bones:
        neuf = []
        for c in b.cubes:
            if c.faces is not None or c.mat not in mats or min(c.size) < seuil:
                neuf.append(c)
                continue
            # chanfrein leger : trop profond (jusqu'a 6 px), il creusait des encoches qui laissaient voir a travers
            # le corps aux jonctions des gros blocs (poitrail, ventre, hanches, crane)
            ch = min(1.6, max(0.6, 0.1 * min(c.size)))
            for i in range(3):
                o = list(c.origin)
                s = list(c.size)
                for ax in range(3):
                    if ax != i:
                        o[ax] += ch
                        s[ax] -= 2 * ch
                key = (c.uvkey, i) if c.uvkey is not None else None
                neuf.append(Cube(o, s, c.mat, pivot=c.pivot, rotation=c.rotation, faces=None, seed=c.seed * 3 + i, uvkey=key, mask=c.mask))
        b.cubes = neuf
    return m


def troncon(m, bone, yc, za, zb, w, h, f, mat, n=3):
    """Troncon de cou ou de queue qui s'affine de za (largeur w, hauteur h) vers zb (w*f, h*f) :
    n cubes en escalier doux plutot qu'une poutre droite."""
    lo, hi = min(za, zb), max(za, zb)
    L = (hi - lo) / n
    for k in range(n):
        t = (k + 0.5) / n
        g = 1 - (1 - f) * t
        z = za + (zb - za) * k / n
        z1 = za + (zb - za) * (k + 1) / n
        a, b = min(z, z1), max(z, z1)
        ww, hh = w * g, h * g
        m.cube(bone, [-ww / 2, yc - hh / 2, a - 0.5], [ww, hh, b - a + 1], mat)
