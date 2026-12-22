"""Cigogne-phenix d'or : geante du ciel, futur palais volant des grues de lumiere.
De la cigogne : corps ivoire, remiges noires, bec et pattes rouges.  Du phenix : or, braises, couronne de feu.
Du paon : une traine trois fois plus longue que le corps, semee d'ocelles.  Le dos est large et plat (place du palais)."""
import math
from geo import Model
from formes_epique import P, cote, plume, chaine, aile


def build():
    m = Model('cigogne_phenix')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 42, 0])
    chaine(m, c, [[0, 41, 22], [0, 42, 13], [0, 42.5, 0], [0, 43.5, -12], [0, 46, -21]],
           [(13, 10), (21, 15), (22, 17), (15, 14)], ['e_or_duvet', 'e_ivoire', 'e_ivoire', 'e_ivoire'])
    # dos plat borde de plaques d'or
    m.cube(c, [-8, 50.6, -9], [16, 1.6, 24], 'e_or2')
    m.cube(c, [-6.6, 51.4, -7.6], [13.2, 1.2, 21.2], 'e_ivoire')
    for s in (1, -1):
        for k in range(5):
            m.segment(c, P(s, 8.4, 51, -9 + k * 5.2), [s * 0.5, 0.5, 1], 6.4, 1.2, 3.0, 'e_or')
    # poitrail : longues plumes, soleil enchasse
    rangs = ((54.0, -31.4, 0.42, 5), (50.0, -28.4, 0.2, 5), (46.0, -24.6, 0.06, 6), (41.5, -22.6, 0.25, 6), (37.4, -17.6, 0.5, 6))
    for r, (y, z, dz, n) in enumerate(rangs):
        for k in range(n):
            x = (k - (n - 1) / 2) * (2.6 if r < 2 else 3.2)
            plume(m, 'corps', [x, y, z + abs(x) * 0.16], [x * 0.05, -1, dz], 11, 4.4,
                  ('e_pl_or', 'e_pl_ivoire', 'e_pl_or', 'e_pl_ivoire', 'e_pl_feu')[r])
    m.cube(c, [-3, 47.0, -32.6], [6, 6, 1.6], 'e_or', pivot=[0, 50, -31.8], rotation=[0, 0, 45])
    m.cube(c, [-1.8, 48.2, -33.4], [3.6, 3.6, 1.6], 'e_soleil', pivot=[0, 50, -32.6], rotation=[0, 0, 45])
    for k in range(8):
        a = math.radians(k * 45)
        m.segment(c, [math.sin(a) * 3.8, 50 + math.cos(a) * 3.8, -32.0], [math.sin(a), math.cos(a), 0.1], 4.0 if k % 2 == 0 else 2.6, 1.1, 0.8, 'e_or')
    # flancs : rangs de plumes couchees
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(4):
            for k in range(4):
                x = (11.2, 11.5, 11.8, 10.9)[k]
                plume(m, c, P(s, x + 0.5 - r * 0.08, 37.6 + r * 3.7, -13.5 + k * 7.6 + (r % 2) * 3), [s * 0.02, -0.3, 1], 13, 5.6,
                      'e_pl_or' if (r + k) % 2 else 'e_pl_ivoire', droit=True, roll=s * 6)
        m.mirror_group(None)
    # cou en S (deux os)
    m.bone('cou', c, [0, 48, -18])
    chaine(m, 'cou', [[0, 47, -17], [0, 56, -27], [0, 65, -29.5]], [(11, 11), (8.4, 9)], 'e_ivoire')
    m.bone('cou2', 'cou', [0, 65, -29.5])
    chaine(m, 'cou2', [[0, 64, -29.5], [0, 73, -27.5], [0, 81, -31]], [(7.2, 7.8), (6.4, 7)], 'e_ivoire')
    for (b, y, z, w) in (('cou', 57, -26.8, 10.6), ('cou2', 67.5, -28.8, 8.8), ('cou2', 74, -27.8, 7.8)):     # colliers d'or
        m.cube(b, [-w / 2, y, z - w / 2 - 0.6], [w, 1.8, w + 1.2], 'e_or', pivot=[0, y, z], rotation=[-14 if b == 'cou' else 12, 0, 0])
    for k in range(8):                                                   # criniere d'or de la nuque
        y = 80 - k * 4.0
        z = (-26.5, -24.4, -23.0, -23.4, -24.2, -23.4, -20.6, -17.0)[k]
        b = 'cou2' if k < 4 else 'cou'
        for s in (1, -1):
            plume(m, b, [s * 1.3, y, z], [s * 0.4, -0.55, 1], 13 + k * 0.5, 4.0, 'e_pl_or' if k % 2 else 'e_pl_feu', roll=s * 38)
    # tete
    h = 'tete'
    m.bone(h, 'cou2', [0, 80, -30])
    m.cube(h, [-4.4, 79, -40], [8.8, 8, 12], 'e_ivoire')
    m.cube(h, [-3.6, 86.6, -39], [7.2, 1.6, 10], 'e_or')
    m.cube(h, [-4.7, 81, -41], [9.4, 3.8, 6], 'e_noir')
    for s in (1, -1):
        m.mirror_group('t')
        m.cube(h, [4.6 if s > 0 else -5.1, 82, -39.6], [0.5, 2.4, 3.2], 'e_oeil_or')
        m.segment(h, P(s, 4.6, 85.4, -42.5), [s * 0.14, 0.3, 1], 13, 1.4, 1.8, 'e_or')
        m.segment(h, P(s, 4.7, 81, -39), [s * 0.1, -0.7, 0.9], 6.4, 0.9, 3.0, 'e_or')
        m.mirror_group(None)
    # bec : longue lame rouge, arete d'or
    chaine(m, h, [[0, 83.2, -39.6], [0, 82.0, -50], [0, 80.4, -60], [0, 78.6, -70]], [(5.4, 4.0), (4.0, 3.0), (2.4, 2.0)], 'e_bec_rouge')
    chaine(m, h, [[0, 85.2, -39], [0, 83.6, -50], [0, 81.6, -61]], [(2.0, 1.4), (1.4, 1.1)], 'e_or')
    m.bone('machoire', h, [0, 81, -39])
    chaine(m, 'machoire', [[0, 80.4, -38.6], [0, 79.4, -50], [0, 78.3, -60], [0, 77.4, -68]], [(4.4, 2.2), (3.2, 1.8), (1.8, 1.3)], 'e_bec_rouge')
    # couronne solaire et aigrettes de feu
    m.bone('couronne', h, [0, 88, -34])
    for k in range(9):
        a = math.radians(-72 + k * 18)
        L = 9 - abs(k - 4) * 0.9
        m.segment('couronne', [math.sin(a) * 5, 85.5 + math.cos(a) * 5, -31.6], [math.sin(a), math.cos(a), 0.25], L, 1.4, 0.9, 'e_or')
        if k % 2 == 0:
            p = [math.sin(a) * (5 + L), 85.5 + math.cos(a) * (5 + L), -31.6 + L * 0.25]
            m.cube('couronne', [p[0] - 0.9, p[1] - 0.9, p[2] - 0.9], [1.8, 1.8, 1.8], 'e_soleil', pivot=p, rotation=[0, 0, 45])
    for k in range(6):
        a = math.radians(48 - k * 15)
        plume(m, h, [0, 87.6 - k * 0.8, -32 + k * 0.8], [0, math.sin(a), math.cos(a)], 21 - k * 1.2, 4.6, 'e_pl_feu', droit=True)
        for s in (1, -1):
            plume(m, h, P(s, 3, 87 - k * 1.0, -30), [s * 0.4, math.sin(a) * 0.9, math.cos(a)], 17 - k, 3.8, 'e_pl_feu' if k % 2 else 'e_pl_or', droit=True)
    for s in (1, -1):
        # ailes
        m.mirror_group('ai')
        aile(m, s, c, P(s, 9, 49, -9), (25, 29, 24), (28, 34, 46), ('e_pl_ivoire', 'e_pl_or', 'e_pl_braise', 'e_pl_braise'), 'e_or_duvet',
             ep_os=6, nb=(6, 7, 9))
        a = 'aile_' + cote(s)
        for k in range(3):
            m.segment(a, P(s, 9 + k * 5, 51.6 + k * 0.5, -13.4 - k * 0.5), [s * 0.5, 0.35, 1], 10 - k, 6.6 - k * 0.6, 1.4, 'e_or')
        m.horn('aile2_' + cote(s), P(s, 34, 52.4, -14), [s * 0.5, 0.5, -1], 7, 2.6, 'e_or', parts=3)
        m.mirror_group(None)
        # longues pattes rouges a greves d'or
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('pa')
        m.bone(cu, c, P(s, 6, 39, 6))
        chaine(m, cu, [P(s, 6, 40, 6), P(s, 6, 32, 4), P(s, 6, 25, 3)], [(8, 9), (5, 5.6)], ['e_ivoire', 'e_or_duvet'])
        m.bone(ti, cu, P(s, 6, 25, 3))
        m.segment(ti, P(s, 6, 26, 3), [0, -1, 0.12], 24, 2.2, 2.2, 'e_patte_rouge')
        m.cube(ti, [s * 6 - 1.9, 23.4, 1.4], [3.8, 3.6, 3.8], 'e_or')
        m.segment(ti, P(s, 6, 17, 2.6), [0, -1, 0.12], 9, 3.0, 2.6, 'e_or')
        m.bone(pi, ti, P(s, 6, 2, 6))
        for k in (-1, 0, 1):
            m.segment(pi, P(s, 6, 1.4, 5.6), [s * k * 0.45, -0.02, -1], 9, 1.7, 1.6, 'e_patte_rouge')
            m.horn(pi, P(s, 6 + k * 3.6, 1.3, -3), [s * k * 0.45, -0.25, -1], 3.4, 1.5, 'e_or', parts=2)
        m.segment(pi, P(s, 6, 1.4, 5.6), [0, 0, 1], 5, 1.5, 1.5, 'e_patte_rouge')
        m.mirror_group(None)
    # ---------------------------------------------------------------- traine de paon : 3 faisceaux de 4 os
    m.bone('queue', c, [0, 42, 20])
    for k in range(9):                                                   # rectrices courtes a la base
        x = k - 4
        plume(m, 'queue', [x * 1.4, 44.5 - abs(x) * 0.5, 18], [x * 0.13, -0.02, 1], 24 - abs(x), 5.4, 'e_pl_braise' if k % 2 else 'e_pl_or', roll=x * -6)
    T = 31.0
    for g, nom in ((-1, 'r'), (0, 'c'), (1, 'l')):
        brins = []
        for j in range(3 if g else 5):
            i = (j - 1 if g else j - 2)
            brins.append(dict(p=[g * 3.4 + i * 1.3, 43 - abs(g) * 0.8 - abs(i) * 0.5, 20], dx=g * 0.27 + i * (0.085 if g else 0.07),
                              dy=-0.10 + 0.05 * (abs(i) % 2), fin=(4.0, 3.45, 3.0)[abs(i)] - abs(g) * 0.12, i=i))
        par, pz = 'queue', 20
        for t in range(4):
            b = 'traine%d_%s' % (t + 1, nom)
            m.bone(b, par, [g * (3.4 + 0.27 * T * t), 42.5 - 2.4 * t, pz + T * t])
            for br in brins:
                L = min(1.0, br['fin'] - t) * T
                if L <= 0:
                    continue
                d = [br['dx'], br['dy'], 1]
                q = br['p']
                norm = math.sqrt(sum(x * x for x in d))
                dernier = br['fin'] - t <= 1.0
                m.segment(b, q, d, L + 0.4, 0.9, 0.9, 'e_or')
                for k in range(int(L // 7.5)):                               # barbes en chevron le long de la tige
                    u = k * 7.5 + 1
                    pp = [q[a] + d[a] / norm * u for a in range(3)]
                    for s in (1, -1):
                        plume(m, b, pp, [d[0] + s * 0.42, d[1] - 0.05, 1], 11, 3.6, 'e_pl_traine' if (k + t) % 2 else 'e_pl_or', roll=s * 16)
                if dernier:
                    e = [q[a] + d[a] / norm * (L - 6) for a in range(3)]
                    plume(m, b, [e[0], e[1] + 0.5, e[2]], d, 24, 15, 'e_pl_ocelle', roll=br['i'] * -8)
                    plume(m, b, [e[0], e[1] - 0.2, e[2] + 3], d, 29, 11, 'e_pl_feu', roll=br['i'] * -8)
                elif t >= 1 and (br['i'] + t) % 2 == 0:                       # ocelles semes le long de la traine
                    e = [q[a] + d[a] / norm * (L * 0.45) for a in range(3)]
                    plume(m, b, [e[0], e[1] + 0.8, e[2]], d, 15, 9.5, 'e_pl_ocelle')
                br['p'] = [q[a] + d[a] / norm * L for a in range(3)]
            par = b
    return m
