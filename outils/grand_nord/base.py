"""Squelette commun des quadrupedes du Grand Nord (memes noms d'os que le smilodon des kobolds,
pour reprendre ses allures) : root, corps, cou, tete, machoire, oreille_l/r, epaule/avpatte/main_l/r,
cuisse/tibia/pied_l/r, queue1, queue2.  Unites : pixels, sol a y = 0, l'avant vers -Z."""
import nord  # noqa: F401
from geo import Model  # noqa: F401
from dragon import box, P
from formes import ovoide, fuseau, lame  # noqa: F401


def cote(s):
    return 'l' if s > 0 else 'r'


def pattes_avant(m, x, y, z, r, mat='f_fur', pied='f_fur_dark', griffes=4, sabot=None):
    """Patte avant du point d'attache (x, y, z) jusqu'au sol."""
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        yc = y * 0.48
        m.bone(e, 'corps', P(s, x, y, z))
        ovoide(m, e, P(s, x, y + r * 0.6, z - 0.4), P(s, x, yc, z + 0.6), r, mat, n=3, ep=1.1, oeuf=-0.3, bouts=0.6)
        m.bone(a, e, P(s, x, yc, z + 0.6))
        ovoide(m, a, P(s, x, yc + 0.6, z + 0.6), P(s, x, 2.0, z), r * 0.72, mat, n=3, ep=1.05, bouts=0.8)
        m.bone(mn, a, P(s, x, 2.0, z))
        if sabot:
            box(m, mn, s, x - r * 0.75, 0.0, z - r * 0.8, r * 1.5, 2.6, r * 1.6, sabot)
        else:
            box(m, mn, s, x - r * 0.75, 0.0, z - r * 1.1, r * 1.5, 2.2, r * 1.9, pied)
            for k in range(griffes):
                dx = (k - (griffes - 1) / 2) * r * 1.2 / max(1, griffes - 1)
                m.horn(mn, P(s, x + dx, 0.7, z - r * 1.1), [0, -0.3, -1], 1.4, 0.6, 'f_claw', parts=1)


def pattes_arriere(m, x, y, z, r, mat='f_fur', pied='f_fur_dark', griffes=3, sabot=None):
    for s in (1, -1):
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        yg, yj = y * 0.5, y * 0.24
        m.bone(cu, 'corps', P(s, x, y, z))
        ovoide(m, cu, P(s, x, y + r * 0.7, z + 0.6), P(s, x, yg, z - 1.6), r * 1.1, mat, n=4, ep=1.1, oeuf=-0.4, bouts=0.55)
        m.bone(ti, cu, P(s, x, yg, z - 1.6))
        ovoide(m, ti, P(s, x, yg + 0.4, z - 1.8), P(s, x, yj, z + 1.4), r * 0.62, mat, n=2, ep=1.0, bouts=0.8)
        m.bone(pi, ti, P(s, x, yj, z + 1.4))
        ovoide(m, pi, P(s, x, yj + 0.4, z + 1.4), P(s, x, 1.2, z + 0.4), r * 0.5, pied if not sabot else mat, n=2, ep=1.0, bouts=0.9)
        if sabot:
            box(m, pi, s, x - r * 0.7, 0.0, z - r * 0.9, r * 1.4, 2.6, r * 1.5, sabot)
        else:
            box(m, pi, s, x - r * 0.7, 0.0, z - r * 1.4, r * 1.4, 2.0, r * 1.8, pied)
            for k in range(griffes):
                dx = (k - (griffes - 1) / 2) * r * 1.0 / max(1, griffes - 1)
                m.horn(pi, P(s, x + dx, 0.7, z - r * 1.4), [0, -0.3, -1], 1.2, 0.55, 'f_claw', parts=1)
