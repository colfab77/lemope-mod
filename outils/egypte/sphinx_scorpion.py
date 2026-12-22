"""Sphinx-scorpion : gardien des pyramides.  Buste de lion de calcaire, masque de pharaon d'or, carapace de scorpion aux
plaques gravees, deux pinces d'or, six pattes, longue queue a dard d'ame.  Le bas du masque s'ouvre sur des cheliceres."""
import math
from geo import Model
from formes_egypte import P, cote, plume, seg, octo, bloc, disque, ousekh, uraeus, nemes
from momies import masque

PI, RU, OR = 'g_calcaire', 'g_calc_rune', 'e_or'


def build():
    m = Model('sphinx_scorpion')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 24, 0])
    c = 'corps'
    # poitrail de lion, ventre
    octo(m, c, [0, 25.6, -17], [0, 25, -4], 21, 21, PI, k=0.78)
    octo(m, c, [0, 23, -5], [0, 22, 20], 17, 11, 'g_calcaire2', k=0.75)
    for k in range(6):                                                       # lueur entre les plaques
        m.cube(c, [-7.4, 24, -4 + k * 5.2], [14.8, 6.2 - k * 0.25, 1.6], 'g_ame')
    # sept plaques dorsales qui se chevauchent
    for k in range(7):
        z = -8 + k * 5.0
        w = (22, 23, 23, 22, 20, 17.4, 14)[k]
        y = (35.6, 35.4, 34.8, 34.0, 33.0, 31.6, 30.0)[k]
        m.segment(c, [0, y - 1.6, z], [0, 0.20, 1], 7.2, w * 0.62, 3.2, RU if k % 2 else PI)
        m.segment(c, [0, y + 0.5, z + 5.6], [0, 0.20, 1], 1.6, w * 0.64, 2.8, OR)
        for s in (1, -1):
            m.mirror_group('pl%d' % k)
            m.segment(c, P(s, w * 0.37, y - 3.4, z), [s * 0.10, 0.16, 1], 7.0, 3.0, 7.0, PI, roll=s * -38)
            m.segment(c, P(s, w * 0.46, y - 9.6, z), [s * 0.12, 0.10, 1], 6.8, 2.4, 8.4, RU if k % 2 == 0 else 'g_calcaire2', roll=s * -8)
            m.horn(c, P(s, w * 0.44, y - 4.4, z + 5), [s, 0.35, 0.9], 5.6 - k * 0.3, 2.0, OR, parts=3)
            m.mirror_group(None)
        m.horn(c, [0, y + 1.6, z + 4.6], [0, 0.8, 1], 6.0 - k * 0.35, 2.4, OR, parts=3)
    # queue : cinq anneaux, bulbe et dard
    pts = [[0, 26.5, 25], [0, 32, 36], [0, 42.5, 44], [0, 55, 46.5], [0, 66.5, 42], [0, 74, 32]]
    par = c
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        b = 'queue%d' % (i + 1)
        m.bone(b, par, p)
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        d = [x / L for x in d]
        w = (12.4, 11.4, 10.6, 10.0, 9.4)[i]
        at = lambda u, o=0, x=0: [x, p[1] + d[1] * L * u - d[2] * o * -1, p[2] + d[2] * L * u + d[1] * o * -1]   # o : vers l'exterieur (dos)
        seg(m, b, at(-0.05), at(1.0), w * 0.55, w * 0.55, 'g_ame', 0)
        octo(m, b, at(0.10), at(0.84), w, w * 0.94, PI if i % 2 else 'g_calcaire2', 0, 0.74)
        m.segment(b, at(0.10, w * 0.44), [0, d[1] + d[2] * 0.16, d[2] - d[1] * 0.16], L * 0.8, w * 0.66, 2.0, RU)
        seg(m, b, at(0.72), at(0.86), w * 1.12, w * 0.86, OR, 0)
        seg(m, b, at(0.72), at(0.86), w * 0.84, w * 1.08, OR, 0)
        for s in (1, -1):
            m.horn(b, at(0.76, w * 0.36, s * w * 0.40), [s * 0.7, d[1] * 0.6 + d[2], d[2] * 0.6 - d[1]], 5.0, 1.8, OR, parts=3)
        par = b
    b = 'dard'
    m.bone(b, par, pts[-1])
    octo(m, b, [0, 74.5, 33], [0, 74.5, 20], 11.4, 11.4, PI, 0, 0.72)
    octo(m, b, [0, 74.4, 31], [0, 74.4, 22], 12.4, 9.4, 'g_ame', 0, 0.62)
    for s in (1, -1):
        for k in range(3):
            m.horn(b, [s * 4.6, 77 - k * 2.4, 25], [s, 0.6 - k * 0.5, -0.5], 5.6, 2.0, OR, parts=3)
    p = [0, 74, 21]
    for k, (d, L, w) in enumerate((((0, -0.25, -1), 6, 6.4), ((0, -0.7, -0.8), 6, 5.2), ((0, -1, -0.35), 6.4, 4.0))):
        _, p = m.segment(b, p, d, L, w, w, OR)
    m.horn(b, [p[0], p[1] + 0.6, p[2]], [0, -1, 0.05], 11, 3.2, 'g_ame', bend=(0, 0, 0.14), parts=5)
    for s in (1, -1):
        # pattes de scorpion
        for i, (z, zc, zp) in enumerate(((-3, -8, -17), (7, 9, 12), (15, 26, 40))):
            m.mirror_group('pt%d' % i)
            f, t = 'patte%d_%s' % (i + 1, cote(s)), 'griffe%d_%s' % (i + 1, cote(s))
            a, g = P(s, 9, 23, z), P(s, 25 - (i == 2) * 2, 37 - i * 1.4, zc)
            m.bone(f, c, a)
            bloc(m, f, a, [6, 7, 6.4], 'g_calcaire2', (0, 0, s * 30))
            octo(m, f, a, g, 5.2, 7.0, PI, k=0.68)
            r = [a[k] + (g[k] - a[k]) * 0.3 for k in range(3)]
            m.segment(f, [r[0], r[1] + 3.2, r[2]], [g[k] - a[k] for k in range(3)], 13, 3.4, 1.4, RU)
            m.bone(t, f, g)
            bloc(m, t, g, [5.8, 5.8, 5.8], OR, (0, 0, 45))
            m.horn(t, [g[0], g[1] + 2, g[2]], [s * 0.7, 1, 0], 5.4, 2.2, OR, parts=3)
            h = P(s, 33 - (i == 2) * 2, 17, (zc + zp) / 2 + (zp - zc) * 0.2)
            n = P(s, 37 - (i == 2) * 2, 0.6, zp)
            octo(m, t, g, h, 4.2, 5.2, PI, k=0.7)
            bloc(m, t, h, [4.4, 3.4, 4.4], OR, (0, 0, s * 20))
            seg(m, t, h, [h[k] + (n[k] - h[k]) * 0.5 for k in range(3)], 3.2, 3.6, 'g_calcaire2')
            m.horn(t, [h[k] + (n[k] - h[k]) * 0.42 for k in range(3)], [n[k] - h[k] for k in range(3)], 10.4, 3.2, OR, parts=4)
            m.mirror_group(None)
        # pattes avant de lion
        m.mirror_group('lion')
        e, a = 'epaule_' + cote(s), 'avpatte_' + cote(s)
        m.bone(e, c, P(s, 9.6, 26, -14))
        octo(m, e, P(s, 9.8, 32, -13), P(s, 10.4, 15, -14.4), 8.0, 12.4, PI, k=0.76)
        m.segment(e, P(s, 14.0, 30.6, -13.4), [0, -1, -0.08], 12, 1.0, 7.4, RU)
        m.bone(a, e, P(s, 10.6, 15, -14))
        octo(m, a, P(s, 10.5, 15.6, -13.6), P(s, 10.6, 3, -15.4), 7.0, 8.0, PI, k=0.76)
        seg(m, a, P(s, 10.5, 13.4, -14), P(s, 10.5, 11.6, -14.2), 8.6, 9.6, OR, 0)
        seg(m, a, P(s, 10.5, 7.8, -14.8), P(s, 10.5, 6.0, -15.0), 8.4, 9.2, OR, 0)
        seg(m, a, P(s, 10.5, 11.6, -14.2), P(s, 10.5, 7.8, -14.8), 7.9, 8.9, 'g_lapis', 0)
        m.cube(a, [s * 10.6 - 4.6, 0, -23.6], [9.2, 4.6, 12.4], PI)
        for k in range(4):
            x = 10.6 + (k - 1.5) * 2.3
            m.cube(a, [s * x - 1.0, 0, -25.4], [2.0, 3.6, 3.4], PI)
            m.horn(a, P(s, x, 1.8, -25.0), [0, -0.3, -1], 4.4, 1.6, OR, parts=2)
        # bras a pince
        b1, b2, pn, dg = [q + cote(s) for q in ('pince1_', 'pince2_', 'pince3_', 'doigt_')]
        m.mirror_group('pince')
        A, B, C = P(s, 10, 32, -18), P(s, 27, 36, -22), P(s, 29.5, 31, -38)
        m.bone(b1, c, A)
        octo(m, b1, A, B, 7.0, 7.4, PI, k=0.7)
        seg(m, b1, [A[k] + (B[k] - A[k]) * 0.42 for k in range(3)], [A[k] + (B[k] - A[k]) * 0.56 for k in range(3)], 7.8, 8.2, OR, 0)
        m.bone(b2, b1, B)
        bloc(m, b2, B, [7.4, 7.4, 7.4], OR, (0, 45, 0))
        m.horn(b2, [B[0], B[1] + 3, B[2]], [s * 0.8, 1, 0.3], 7.4, 2.8, OR, parts=3)
        octo(m, b2, B, C, 6.4, 7.0, PI, k=0.7)
        m.segment(b2, [B[0], B[1] + 2.6, B[2] - 4], [C[k] - B[k] for k in range(3)], 9, 4.0, 1.6, RU)
        m.bone(pn, b2, C)
        D = P(s, 28.0, 29.6, -54)
        seg(m, pn, C, [C[0], C[1], C[2] - 2.4], 9.4, 10.4, OR)
        octo(m, pn, [C[0], C[1], C[2] - 2], D, 12.4, 14.4, PI, k=0.7)
        m.segment(pn, [C[0] + s * 5.4, C[1] + 0.4, C[2] - 3], [D[k] - C[k] for k in range(3)], 11.4, 2.0, 7.2, RU)
        m.segment(pn, [C[0], C[1] + 6.8, C[2] - 3], [D[k] - C[k] for k in range(3)], 11.4, 6.0, 1.6, 'g_nemes')
        # doigt fixe (dehors), doigt mobile (dedans)
        p = [D[0] + s * 2.8, D[1], D[2] + 1]
        for k, (d, L, w) in enumerate((((s * 0.55, 0, -1), 9, 7.6), ((s * 0.02, 0, -1), 9.5, 6.4), ((-s * 0.45, 0, -1), 9, 5.0))):
            m.segment(pn, p, d, L + 0.6, w * 0.8, w * 1.2, OR if k else PI)
            m.horn(pn, [p[0] - s * w * 0.3, p[1], p[2] - 3], [-s, 0, -0.3], 3.4, 2.4, 'g_os2', parts=2)
            nn = math.sqrt(sum(x * x for x in d))
            p = [p[j] + d[j] / nn * L for j in range(3)]
        m.horn(pn, p, [-s * 0.9, 0, -1], 7.0, 3.8, OR, parts=2)
        m.bone(dg, pn, [D[0] - s * 3.4, D[1], D[2] + 2])
        p = [D[0] - s * 3.4, D[1], D[2] + 2]
        for k, (d, L, w) in enumerate((((-s * 0.75, 0, -1), 8.5, 6.4), ((-s * 0.12, 0, -1), 9, 5.4), ((s * 0.42, 0, -1), 8.4, 4.2))):
            m.segment(dg, p, d, L + 0.6, w * 0.8, w * 1.1, OR)
            m.horn(dg, [p[0] + s * w * 0.3, p[1], p[2] - 3], [s, 0, -0.3], 3.2, 2.2, 'g_os2', parts=2)
            nn = math.sqrt(sum(x * x for x in d))
            p = [p[j] + d[j] / nn * L for j in range(3)]
        m.horn(dg, p, [s * 0.9, 0, -1], 6.0, 3.2, OR, parts=2)
        m.mirror_group(None)
    # criniere de pierre et d'or, collier
    m.bone('cou', c, [0, 33, -17])
    octo(m, 'cou', [0, 30, -14], [0, 42, -22], 13, 13, PI, k=0.76)
    for k in range(4):                                                       # nuque : plaques rayees et criniere d'or
        m.segment('cou', [0, 46.5 - k * 3.6, -14.4 + k * 2.2], [0, -1, 0.75], 5.6, 10.4 + k * 1.2, 1.8, 'g_nemes' if k % 2 else OR)
        for s in (1, -1):
            for j in range(2):
                plume(m, 'cou', P(s, 4.6 + j * 2.2, 46 - k * 3.4, -15 + k * 2.0), [s * (0.5 + j * 0.3), 0.1 - k * 0.12, 1], 12 - j * 2, 4.6, 'g_pl_or' if (k + j) % 2 else 'g_pl_lapis', roll=s * 30)
    ousekh(m, 'cou', 37.4, -20.6, 7.0, 6.4, L=8.0, n=16, rangs=2, tombe=0.7)
    disque(m, 'cou', [0, 27.0, -30.4], 3.4, 'g_ame', ep=1.6)
    for s in (1, -1):
        m.mirror_group('aile')
        for r, (mat, L) in enumerate((('g_pl_lapis', 13), ('g_pl_turquoise', 10), ('g_pl_or', 7))):
            for k in range(4):
                a = math.radians(-12 + k * 17)
                plume(m, 'cou', P(s, 2.6, 25.6 + k * 0.9, -29.4 - r * 0.45), [s * math.cos(a), math.sin(a), 0.34], L, 3.6, mat, droit=True)
        m.mirror_group(None)
    # tete : masque d'or, nemes, uraeus
    h = 'tete'
    m.bone(h, 'cou', [0, 41, -22])
    e = 1.45
    masque(m, h, 41.6, -33, e)
    m.cube(h, [-6.4, 42.6, -32.0], [12.8, 14, 11], PI)
    nemes(m, h, 57.0, -32.6, 13.6, 13.0, 6.6, pans=14.5, evase=2.4)
    uraeus(m, h, [0, 58.4, -33.4], 1.5, 'e_or', 'g_ame')
    # machoire : menton d'or et barbe ; derriere, les cheliceres
    j = 'machoire'
    m.bone(j, h, [0, 43.4, -23])
    m.cube(j, [-5.0, 40.0, -33.2], [10.0, 2.0, 10.4], OR)
    p = [0, 41.0, -32.4]
    for k in range(6):
        _, p = m.segment(j, p, [0, -1, -0.10 - k * 0.09], 1.9, 2.7 + k * 0.14, 2.7 + k * 0.14, 'g_lapis' if k % 2 else OR)
    m.segment(j, p, [0, -0.5, -1], 3.0, 3.6, 2.4, OR)
    m.cube(h, [-4.2, 41.9, -32.6], [8.4, 1.0, 9.6], 'g_ame')
    for s in (1, -1):
        m.horn(h, P(s, 2.6, 42.6, -32.4), [s * -0.1, -1, -0.1], 3.6, 1.8, 'g_griffe', parts=3)
        # fissures d'ame sur le masque
    for a, b in (([5.4, 55.6, -33.2], [3.4, 52.6, -33.4]), ([3.4, 52.6, -33.4], [5.0, 48.4, -33.4]), ([5.0, 48.4, -33.4], [3.0, 45.0, -33.4])):
        seg(m, h, a, b, 0.8, 0.8, 'g_ame', 0.2)
    return m
