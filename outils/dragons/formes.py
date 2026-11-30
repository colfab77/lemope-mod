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
