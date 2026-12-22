"""Phenix : grand rapace de braise, entre l'aigle imperial et le paon. Plumage pourpre et or, coeur incandescent visible
entre les plumes, huppe de flammes et longue traine ocellee."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'phenix'
PAL = {
    'corps': ('plume', (150, 24, 32), (76, 8, 24), (232, 82, 42)),
    'p1': ('plume', (196, 40, 30), (110, 14, 24), (255, 124, 50)),
    'p2': ('plume', (244, 136, 34), (178, 62, 20), (255, 214, 96)),
    'p3': ('plume', (255, 206, 86), (232, 132, 36), (255, 248, 190)),
    'nuit': ('plume', (74, 16, 40), (34, 6, 24), (168, 40, 60)),
    'braise': ('lueur', (255, 168, 50), (246, 88, 22), (255, 240, 160)),
    'or': ('metal', (240, 184, 62), (156, 92, 24), (255, 242, 170)),
    'corne': ('corne', (72, 44, 40), (34, 20, 24), (248, 206, 120)),
    'patte': ('ecaille', (214, 156, 54), (128, 76, 26), (255, 222, 126)),
    'oeil': ('lueur', (255, 250, 190), (255, 190, 60), (255, 255, 240)),
    'ocelle': ('lueur', (90, 210, 255), (40, 120, 230), (220, 250, 255)),
    'creux': ('uni', (34, 8, 14)), 'langue': ('uni', (230, 120, 70)),
}
PAL.update(Q.SELLE)
PAL['selle_drap'] = ('tissu', (92, 20, 58), (52, 10, 36), (240, 184, 62))


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    y0 = 40
    m.bone('corps', 'root', [0, y0, 0])
    c = 'corps'
    for (o, t, r) in (((-8, y0 - 9, -14), (16, 17, 16), 14), ((-9.4, y0 - 5.6, -11), (18, 11, 14), 14), ((-7.4, y0 - 7.6, 0), (14.8, 14, 14), 4), ((-5.4, y0 - 6, 12), (10.8, 10, 10), -4)):
        m.cube(c, list(o), list(t), 'corps', pivot=[0, y0, 0], rotation=[r, 0, 0])
    # coeur incandescent : il luit entre les plumes du poitrail
    m.cube(c, [-4, y0 - 7, -16.4], [8, 8, 5], 'braise', pivot=[0, y0 - 3, -14], rotation=[14, 0, 45])
    for s in (1, -1):
        m.mirror_group('plumage')
        for i in range(6):
            for j in range(4):
                F.penne(m, c, P(s, 7.4 + 0.8 * (j == 1) - 0.3 * i, y0 + 6 - j * 4 - i * 0.4, -12 + i * 4.8), [s * 0.36, -0.34, 1], 12, 5, ('p1', 'corps', 'nuit')[(i + j) % 3], 'p2', roulis=s * 60)
        for k in range(4):
            F.penne(m, c, P(s, 2 + k * 1.9, y0 + 3 - k * 2.6, -14.4), [s * (0.15 + 0.13 * k), -1, -0.1], 13 - k, 4.4, 'p2' if k % 2 else 'p1', 'p3')
        m.mirror_group(None)
    F.aile(m, c, 'aile', (7, y0 + 6, -9), 1.0, [('nuit', 'p2'), ('p1', 'p3'), ('p2', 'p3')], [(20, 14, 46), (0, -10, -18), (0, -8, -14)], os_mat='p1', n_mains=8)
    # rubis de braise le long du bras de l'aile
    for s in (1, -1):
        for i, x in ((1, 11), (2, 13)):
            os = 'aile%d_%s' % (i, 'l' if s > 0 else 'r')
            p = m.by_name[os].pivot
            m.cube(os, [p[0] + s * x - 1.8, p[1] + 1.6, p[2] - 3], [3.6, 3.2, 3.6], 'braise', pivot=[p[0] + s * x, p[1] + 3, p[2] - 1.2], rotation=[0, 45, 0])

    Q.selle(m, c, y0 + 8.4, 3, 11, 9.4, 11)
    # serres repliees en vol
    for s in (1, -1):
        e = 'l' if s > 0 else 'r'
        n = ['patte%d_%s' % (i, e) for i in (1, 2, 3)]
        A, B, C = P(s, 5, y0 - 6, 5), P(s, 6.4, y0 - 15, 2), P(s, 6.4, y0 - 23, 9)
        m.bone(n[0], c, A); m.bone(n[1], n[0], B); m.bone(n[2], n[1], C)
        m.mirror_group('patte')
        d = [B[k] - A[k] for k in range(3)]
        F.poutre(m, n[0], [A[0], A[1] + 2, A[2]], d, 11, 7.4, 8.6, 'corps')
        for k in range(5):
            a = k * 1.25
            F.penne(m, n[0], [A[0] + 2 * math.cos(a), A[1] - 3, A[2] + 3 * math.sin(a)], [0.25 * math.cos(a), -1, -0.3 + 0.3 * math.sin(a)], 11, 4.4, 'p1', 'p2')
        F.poutre(m, n[1], B, [C[k] - B[k] for k in range(3)], 11, 3.4, 3.6, 'patte')
        m.cube(n[2], [C[0] - 2.2, C[1] - 3, C[2] - 2.4], [4.4, 4.4, 4.8], 'patte')
        for a in (-0.6, 0, 0.6):
            f = F.poutre(m, n[2], [C[0] + a * 2, C[1] - 1.6, C[2] - 1], [a, -0.75, -0.8], 6.6, 2.4, 2.4, 'patte')
            m.horn(n[2], f, [a * 0.8, -1, -0.5], 6.4, 2.4, 'corne', bend=(0, -0.1, 0.45), parts=3)
        m.horn(n[2], [C[0], C[1] - 1.6, C[2] + 2], [0, -0.8, 0.7], 8, 2.4, 'corne', bend=(0, -0.2, -0.4), parts=3)
        m.mirror_group(None)

    # traine : cinq rubans de plumes, chacun en trois os, avec son ocelle
    for k, (x, la, L) in enumerate(((0, 0, 1.0), (3, 11, 0.9), (-3, -11, 0.9), (5, 24, 0.74), (-5, -24, 0.74))):
        segs = [(26 * L, la, -16 - abs(la) * 0.3), (26 * L, la * 1.25, -8), (24 * L, la * 1.4, 10)]
        q, fin = F.chaine(m, c, F.ID, 'traine%d_' % k, y0 + 1, 18, 1, segs, (0, y0 + 1, 18))
        for i, (os, za, zb, _, _) in enumerate(q):
            lg = abs(zb - za)
            w = (6.4, 5, 3.8)[i]
            m.cube(os, [-0.9 + x * (i == 0) * 0.5, y0 + 0.2, za], [1.8, 1.8, lg + 1], 'or')
            for s in (1, -1):
                m.mirror_group('traine%d' % abs(la))
                for j in range(5):
                    F.penne(m, os, [0, y0 + 1 - 0.1 * j, za + j * lg / 5], [s * (0.42 - 0.03 * i), 0, 1], w * 2.6, w, ('p1', 'nuit', 'p2')[(i + j) % 3], 'p2' if i < 2 else 'p3')
                m.mirror_group(None)
        b, _, z, _ = fin
        for s in (1, -1):
            for j in range(3):
                F.penne(m, b, [0, y0 + 1, z - 2], [s * (0.15 + 0.4 * j), 0, 1], 17 - 3 * j, 5.4, 'p2', 'p3')
        m.cube(b, [-3.4, y0 - 0.2, z + 0.6], [6.8, 2.8, 6.8], 'or', pivot=[0, y0, z + 4], rotation=[0, 45, 0])
        m.cube(b, [-2.1, y0 - 0.8, z + 1.9], [4.2, 4, 4.2], 'ocelle', pivot=[0, y0, z + 4], rotation=[0, 45, 0])

    cs = [(8, 0, 34), (8, 0, 50), (7, 0, 52), (6, 0, 30)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', y0 + 2, -11, -1, cs, (0, y0 + 2, -11))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 13.4 - i * 1.6
        m.cube(os, [-w / 2, y0 + 2 - w / 2, zb - 1.6], [w, w, abs(za - zb) + 3], 'corps')
        for r in range(2):
            for j in range(10):
                a = 2 * math.pi * (j + 0.5 * r) / 10
                F.penne(m, os, [math.sin(a) * w * 0.43, y0 + 2 + math.cos(a) * w * 0.43, zb + r * 3.4], [math.sin(a) * 0.45, math.cos(a) * 0.45, 1], 12 - i, 4.2,
                        ('p1', 'corps', 'p2')[(j + r + i) % 3], 'p2' if i < 2 else 'p3', roulis=-math.degrees(a))
    m.cube('cou1', [-8.2, y0 - 6, -17], [16.4, 16, 3], 'or')
    b, _, z, _ = fin
    y = y0 + 2.6
    m.bone('tete', b, [0, y, z], [-30, 0, 0])
    t = 'tete'
    m.cube(t, [-4.6, y - 4, z - 9], [9.2, 9, 10.4], 'corps')
    m.cube(t, [-3.8, y - 3.2, z - 12], [7.6, 7, 4], 'p1')
    m.cube(t, [-3.4, y + 4.2, z - 11.4], [6.8, 1.8, 12], 'or', pivot=[0, y + 4, z - 4], rotation=[-6, 0, 0])
    m.horn(t, [0, y + 0.6, z - 11], [0, 0.04, -1], 12.4, 6, 'corne', bend=(0, -0.36, 0.07), parts=5)
    m.bone('tete_machoire', t, [0, y - 2.2, z - 8], [-9, 0, 0])
    m.horn('tete_machoire', [0, y - 2.8, z - 10], [0, -0.02, -1], 7.6, 3.6, 'corne', bend=(0, 0.08, 0), parts=3)
    m.cube('tete_machoire', [-1.2, y - 2, z - 15], [2.4, 0.7, 7], 'langue')
    # huppe de flammes
    for k in range(-3, 4):
        F.penne(m, t, [k * 1.1, y + 5, z - 5 + abs(k) * 1.2], [k * 0.17, 0.85 - 0.07 * abs(k), 0.85], 27 - abs(k) * 3.4, 3.8, 'p1' if k % 2 else 'p2', 'braise' if k % 2 == 0 else 'p3', bout=0.34, roulis=90 if k == 0 else 0)
    for s in (1, -1):
        m.mirror_group('masque')
        box(m, t, s, 3.8, y - 0.6, z - 9.4, 1.4, 4, 5.4, 'creux')
        box(m, t, s, 4.3, y + 0.2, z - 8.6, 1.4, 2.2, 3.4, 'oeil')
        box(m, t, s, 3.2, y + 2.6, z - 11, 3, 1.8, 9, 'or', pivot=P(s, 4, y + 3, z - 6), rotation=[-13, 0, -s * 10])
        for k in range(4):
            F.penne(m, t, P(s, 4.6, y + 3 - k * 2.2, z - 2), [s * 0.5, 0.35 - 0.3 * k, 1], 13 - k, 3.8, 'p2', 'p3', roulis=s * 60)
        m.mirror_group(None)
    return m
