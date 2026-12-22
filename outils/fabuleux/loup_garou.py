"""Loup-garou de pleine lune : debout, voute, bras trop longs, sur les restes de ses habits d'homme.
Rien a voir avec les loups du Grand Nord (quadrupedes, cornes, glace) : silhouette de cauchemar, marque de lune sur le torse."""
import math
from geo import Model
from formes_fab import P, cote, lame, membre, pelage, poutre, corne, anneau

AV = (0, 0, -1)
H = (0, 1, 0)


def build():
    m = Model('loup_garou')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 23, 4])
    membre(m, c, [[0, 19.6, 4.4], [0, 25.4, 4]], [(10.6, 8)], 'l_pantalon')
    anneau(m, c, [0, 25.6, 4], [0, 1, 0], 5.2, 8, 1.9, 1.4, 'l_cuir', AV)
    m.cube(c, [-1.6, 24.4, -2.4], [3.2, 2.6, 1.0], 'l_boucle')
    t = 'torse'
    m.bone(t, c, [0, 26, 4])
    membre(m, t, [[0, 25.5, 4], [0, 32, 2.6]], [(9.4, 7)], 'l_peau')
    membre(m, t, [[0, 31, 3], [0, 37.5, 0], [0, 43.6, -5]], [(15.4, 10.6), (17.6, 11)], ['l_flanc', 'l_dos'])
    # muscles du ventre et pectoraux
    for r in range(3):
        for s in (1, -1):
            m.mirror_group('ab%d' % r)
            poutre(m, t, P(s, 2.1, 26.3 + r * 2.7, 0.2 - r * 0.7), [0, 1, -0.22], 2.5, 3.7, 1.4, 'l_peau', AV)
            m.mirror_group(None)
    for s in (1, -1):
        m.mirror_group('pec')
        poutre(m, t, P(s, 3.8, 34.0, -5.4), [0, 1, -0.62], 7.0, 7.2, 3.0, 'l_peau', AV)
        for k in range(3):                                                     # cotes saillantes
            poutre(m, t, P(s, 1.6, 33.6 - k * 1.9, -4.6 + k * 0.7), [s * 1, 0.22, 0.12], 5.6, 1.1, 1.1, 'l_peau')
        m.mirror_group(None)
    lame(m, t, [0, 33.8, -7.5], [0, 1, -0.62], [0, 0.6, -1], 7.0, 7.0, 'l_lune')
    # flancs et dos en fourrure
    for r in range(4):
        for s in (1, -1):
            m.mirror_group('fl%d' % r)
            for k in range(3):
                lame(m, t, P(s, 7.2 + r * 0.45, 33.4 + r * 2.9, 6 - r * 2 - k * 3.4), [s * 0.22, -1, 0.35], [s, 0.2, 0.1 - 0.35 * (k == 2)], 6.6, 5, ('l_m_clair', 'l_m_flanc', 'l_m_flanc', 'l_m_dos')[r])
            m.mirror_group(None)
        for k in range(5):
            x = (k - 2) * 3.4
            y, z = ((30.5, 7.6), (35.5, 7.0), (40, 4.4), (44.4, 1.0))[r]
            lame(m, t, [x, y, z], [x * 0.03, -1, 0.6 - r * 0.02], [x * 0.05, 0.4, 1], 10, 5, 'l_m_dos' if r != 1 else 'l_m_flanc')
    # criniere herissee de l'echine
    for k in range(9):
        y, z = 47 - k * 2.4, -7 + k * 1.75
        for x in (-2.6, 0, 2.6):
            lame(m, t, [x, y, z], [x * 0.16, 0.42 - k * 0.05, 1], [x * 0.3, 1, -0.3], 10.5 - k * 0.6, 4.4, 'l_m_dos')
        lame(m, t, [0, y, z], [0, 0.75 - k * 0.05, 1], [1, 0, 0], 9.5 - k * 0.6, 5, 'l_m_dos')
    # cou et tete basse, portee en avant
    m.bone('cou', t, [0, 43, -7])
    membre(m, 'cou', [[0, 41.5, -4], [0, 45.2, -13]], [(11, 10.5)], 'l_flanc', H)
    for r, (y, z, ray, L) in enumerate(((42.6, -7.4, 6.6, 12), (44.4, -11, 6.0, 10.5))):
        for k in range(14):
            a = math.radians(k * 360 / 14 + r * 12)
            n = [math.sin(a), math.cos(a), 0]
            bas = n[1] < -0.3
            if bas and r == 0:                                                 # le torse reste nu : on y voit la marque de lune
                continue
            lame(m, 'cou', [n[0] * ray, y + n[1] * ray * 0.92, z + (k % 2)], [n[0] * 0.5, n[1] * 0.5 - 0.28 * (1 - abs(n[1])) - (0.5 if bas else 0), 1 if not bas else 0.4], [n[0], n[1], -0.4], L if not bas else 4.4, 5,
                 'l_m_clair' if bas else ('l_m_flanc' if r else 'l_m_dos'))
    h = 'tete'
    m.bone(h, 'cou', [0, 45.4, -12])
    m.cube(h, [-4.8, 42.6, -20], [9.6, 7.4, 9], 'l_flanc')
    poutre(m, h, [0, 50, -11.6], [0, -0.1, -1], 9.4, 7, 1.6, 'l_dos', H)
    membre(m, h, [[0, 46.6, -19.4], [0, 46, -24.4], [0, 45.4, -29]], [(6.6, 5), (5.4, 4)], ['l_flanc', 'l_clair'], H, 0.6)
    poutre(m, h, [0, 49, -19], [0, -0.14, -1], 10, 2.8, 1.2, 'l_dos', H)
    for k in range(3):                                                         # babines plissees
        m.cube(h, [-3.6 + k * 0.4, 47.6 - k * 0.45, -21.8 - k * 2], [7.2 - k * 0.8, 1.0, 1.0], 'l_dos')
    m.cube(h, [-1.9, 46.0, -30.4], [3.8, 2.5, 2.2], 'l_nez')
    m.cube(h, [-2.5, 43.2, -28.4], [5, 0.6, 10], 'l_gueule')
    j = 'machoire'
    m.bone(j, h, [0, 43.4, -17])
    membre(m, j, [[0, 42.2, -16.4], [0, 41.8, -22.4], [0, 41.6, -28]], [(6, 2.4), (4.4, 1.9)], 'l_clair', H, 0.5)
    m.cube(j, [-2.2, 42.9, -27.4], [4.4, 0.5, 10.6], 'l_gueule')
    membre(m, j, [[0, 43.6, -18], [0, 43.9, -25.6]], [(2.6, 0.7)], 'l_langue', H)
    for k in range(3):
        lame(m, j, [(k - 1) * 1.8, 41.0, -20], [(k - 1) * 0.1, -1, 0.5], [0, 0.4, -1], 6.5, 3.2, 'l_m_clair')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [3.0 if s > 0 else -5.1, 46.6, -20.9], [2.1, 1.5, 2.2], 'l_oeil', pivot=P(s, 4, 47.2, -20), rotation=[0, 0, s * 18])
        poutre(m, h, P(s, 1.8, 48.6, -22.6), [s * 0.42, 0.34, 1], 9, 2.6, 1.9, 'l_dos', H)
        m.cube(h, [s * 4.0 - 1.0, 45.3, -21.2], [2.0, 1.2, 2.0], 'l_nez', pivot=P(s, 4, 46, -20), rotation=[0, 0, s * 18])
        for k in range(4):
            lame(m, h, P(s, 4.9, 48.6 - k * 1.9, -15.4), [s * 0.6, 0.15 - k * 0.42, 1], [s, 0, -0.5], 9 - k * 0.4, 4.4, ('l_m_dos', 'l_m_flanc', 'l_m_flanc', 'l_m_clair')[k])
        corne(m, h, P(s, 2.1, 43.8, -27.6), [s * 0.05, -1, -0.05], 3.6, 1.2, 'l_croc', n=2)
        for k in range(4):
            corne(m, h, P(s, 2.5 + k * 0.15, 43.4, -25.6 + k * 1.8), [0, -1, 0], 1.7 - 0.2 * (k % 2), 0.8, 'l_croc', n=1)
        corne(m, j, P(s, 1.7, 42.6, -27), [s * 0.12, 1, -0.05], 3.2, 1.1, 'l_croc', n=2)
        for k in range(3):
            corne(m, j, P(s, 2.0 + k * 0.2, 42.8, -24.8 + k * 2), [0, 1, 0], 1.5, 0.7, 'l_croc', n=1)
        # oreilles couchees, l'une dechiree
        o = 'oreille_' + cote(s)
        q = P(s, 3.8, 49.6, -13.6)
        m.bone(o, h, q)
        d = [s * 0.5, 0.85, 0.7]
        for i, (l0, L, e) in enumerate(((0, 3.8, 4.4), (3.4, 3.4, 3.3), (6.4, 3.2, 2.1), (9.2, 2.6, 1.0))):
            if s < 0 and i == 3:
                continue
            g = math.sqrt(sum(x * x for x in d))
            p = [q[k] + d[k] / g * l0 for k in range(3)]
            poutre(m, o, p, d, L, e, 1.4, 'l_dos', (s * 0.3, 0, -1))
            if i < 3:
                poutre(m, o, [p[0], p[1], p[2] - 0.5], d, L, e * 0.5, 1.1, 'l_peau', (s * 0.3, 0, -1))
        m.mirror_group(None)
        # ---------------------------------------------------------------- bras demesures
        b, a, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        ep, co, po = P(s, 10, 41.6, -4), P(s, 13.4, 30, 0.5), P(s, 14, 18.4, -5.6)
        m.mirror_group('br')
        m.bone(b, t, ep)
        membre(m, b, [P(s, 9.2, 43.4, -4.4), P(s, 11.6, 36, -2), co], [(7.4, 8), (5.6, 6.2)], ['l_dos', 'l_flanc'])
        pelage(m, b, P(s, 9.4, 45, -4.6), co, 6.6, 7.4, ('l_m_dos', 'l_m_dos', 'l_m_flanc'), 4, 7.0, 4.6, ecart=0.12, fin=0.8)
        m.bone(a, b, co)
        membre(m, a, [co, po], [(5.0, 5.6)], 'l_flanc')
        pelage(m, a, co, po, 5.0, 5.6, ('l_m_flanc', 'l_m_flanc', 'l_m_clair'), 3, 6.0, 4.0, ecart=0.2, fin=0.5)
        for k in range(3):                                                     # fanon au coude
            lame(m, a, P(s, 13.5, 30 - k * 2.4, 2.6 - k * 1.2), [0, -0.5, 1], [s, 0, 0], 8 - k, 4.4, 'l_m_dos')
        m.bone(mn, a, po)
        poutre(m, mn, P(s, 14, 19.4, -5.2), [0, -1, -0.32], 6.6, 5.6, 3.6, 'l_peau', AV)
        for k in range(4):
            x = 14 + (k - 1.5) * 1.6
            f = poutre(m, mn, P(s, x, 13.6, -7.4 + abs(k - 1.5) * 0.3), [s * (k - 1.5) * 0.14, -1, -0.42], 3.8, 1.5, 1.7, 'l_peau', AV)
            f = poutre(m, mn, f, [s * (k - 1.5) * 0.10, -1, 0.02], 3.0, 1.3, 1.5, 'l_peau', AV)
            corne(m, mn, f, [s * (k - 1.5) * 0.06, -1, -0.10], 6.0, 1.4, 'l_griffe', (0, -0.05, 0.22), 4, 0.3)
        f = poutre(m, mn, P(s, 11.6, 17.6, -6.4), [-s * 0.5, -1, -0.7], 4.0, 1.6, 1.8, 'l_peau', AV)
        corne(m, mn, f, [-s * 0.2, -1, -0.5], 4.6, 1.4, 'l_griffe', (0, -0.05, 0.2), 3, 0.3)
        m.mirror_group(None)
        # ---------------------------------------------------------------- jambes de loup, pantalon en lambeaux
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        ha, ge, ja, ch = P(s, 4, 22, 4), P(s, 6.8, 13.6, -2.4), P(s, 6.6, 7.4, 6.6), P(s, 6.6, 1.6, 4)
        m.mirror_group('ja')
        m.bone(cu, c, ha)
        membre(m, cu, [ha, ge], [(6.6, 8)], 'l_pantalon')
        for k in range(8):
            an = math.radians(k * 45)
            n = [math.sin(an), 0, math.cos(an)]
            lame(m, cu, [ge[0] + n[0] * 3.4 - s * 0.6, 16.6 + (k % 2), ge[2] + 1.4 + n[2] * 4.2], [n[0] * 0.2, -1, n[2] * 0.2 - 0.1], n, 6.4 - (k % 3), 3.6, 'l_pantalon')
        m.bone(ti, cu, ge)
        membre(m, ti, [ge, ja], [(4.4, 5)], 'l_flanc', H)
        pelage(m, ti, ge, ja, 4.4, 5, 'l_m_flanc', 3, 5.8, 4, H, ecart=0.24)
        m.bone(pi, ti, ja)
        membre(m, pi, [ja, ch], [(3.4, 3.8)], 'l_flanc')
        pelage(m, pi, ja, ch, 3.4, 3.8, 'l_m_clair', 2, 4.2, 3.4, ecart=0.24, fin=0.5)
        m.cube(pi, [s * 6.6 - 3, 0, -2.6], [6, 2.9, 7.4], 'l_dos')
        for k in range(4):
            x = 6.6 + (k - 1.5) * 1.6
            m.cube(pi, [s * x - 0.75, 0, -4.4], [1.5, 2.1, 2.6], 'l_peau')
            corne(m, pi, P(s, x, 1.1, -4.2), [0, 0, -1], 3.2, 1.0, 'l_griffe', (0, -0.14, 0), 3, 0.3)
        m.mirror_group(None)
    # manche de chemise dechiree sur le bras gauche, lambeau dans le dos
    d = [2.4, -7.4, 2.4]
    poutre(m, 'bras_l', [8.6, 45.4, -5], d, 8.6, 9.6, 10.2, 'l_chemise', AV)
    for k in range(10):
        an = math.radians(k * 36)
        n = [math.sin(an), 0.2, math.cos(an)]
        lame(m, 'bras_l', [10.9 + n[0] * 4.8, 38.6, -2.6 + n[2] * 5.1], [0.25 + n[0] * 0.2, -1, 0.3 + n[2] * 0.2], n, 6.6 - (k % 3) * 1.2, 3.6, 'l_chemise')
    for k in range(3):
        lame(m, t, [7.4 - k * 3.0, 45.6 - k * 0.2, 1.8], [-0.05, -1, 0.62], [0, 0.6, 1], 13 - k * 3.4, 3.6, 'l_chemise')
    # fers brises au poignet droit
    anneau(m, 'avbras_r', [-14, 19.6, -5.0], [0, 1, 0.5], 4.5, 8, 2.4, 1.2, 'l_fer', AV)
    for k in range(5):
        l = k % 2
        m.cube('avbras_r', [-19 - 0.4 - 0.5 * l, 17.6 - k * 2.0, -5.4 - 0.5 * (1 - l)], [0.8 + 1.0 * l, 2.6, 1.8 - 1.0 * l], 'l_fer')
    # queue
    m.bone('queue1', c, [0, 23.6, 8])
    membre(m, 'queue1', [[0, 23.6, 7], [0, 19.6, 14]], [(3, 3)], 'l_dos', H)
    pelage(m, 'queue1', [0, 23.6, 7.4], [0, 20, 13], 3, 3, 'l_m_dos', 3, 7, 4, H, ecart=0.3)
    m.bone('queue2', 'queue1', [0, 19.6, 14])
    membre(m, 'queue2', [[0, 19.6, 14], [0, 13.4, 18.4]], [(2.6, 2.6)], 'l_flanc', H)
    pelage(m, 'queue2', [0, 19.6, 14], [0, 13.4, 18.4], 2.6, 2.6, ('l_m_dos', 'l_m_flanc', 'l_m_clair'), 4, 8, 4.2, H, ecart=0.22)
    return m
