"""Griffon a monter : tete, serres et ailes d'aigle, arriere-train de lion.
Deux jeux d'ailes comme le Polar Puffle : 'pliee_*' au sol, 'aile_*' en vol.  L'os 'harnais' (selle) se cache s'il est sauvage."""
import math
from geo import Model
from formes_fab import P, cote, lame, membre, pelage, poutre, corne, plus, anneau
from formes_epique import aile


def build():
    m = Model('griffon')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    H = (0, 1, 0)
    m.bone(c, 'root', [0, 26, 2])
    membre(m, c, [[0, 25.6, 17], [0, 25.4, 9], [0, 26, 0], [0, 27.5, -8], [0, 29, -14]],
           [(11, 12), (10, 11.5), (12.5, 13.5), (13, 15)], ['g_poil', 'g_poil', 'g_dos', 'g_poitrail'], H)
    m.cube(c, [-4, 19, 1], [8, 2.4, 13], 'g_ventre')
    # limite plumes / poil : les plumes du dos recouvrent la croupe du lion
    for r in range(5):
        for k in range(3 + r % 2):
            x = (k - (2 + r % 2) / 2) * 3.6
            lame(m, c, [x, 34.6 - r * 0.55, -9 + r * 4.6], [x * 0.05, 0.12, 1], [x * 0.09, 1, -0.1], 10, 4.4, 'g_pl_pc' if r % 2 else 'g_pl_gc')
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(3):
            for k in range(3):
                lame(m, c, P(s, 6.6 - k * 0.2, 31 - r * 3.6, -6 + k * 5 + r), [s * 0.05, -0.35, 1], [s, 0.1, 0], 9.5, 4.8, 'g_pl_poitrail' if (r + k) % 2 else 'g_pl_pc')
        m.mirror_group(None)
    pelage(m, c, [0, 25.8, 6], [0, 25.6, 17], 11, 12, 'g_meche', 3, 7, 4.6, H, 'NEO', 0.12)
    # poitrail : cascade de plumes
    for r in range(6):
        for k in range(5 - r % 2):
            x = (k - (4 - r % 2) / 2) * 3.0
            y, z = ((35.5, -17.6), (32.6, -17.8), (29.4, -17.6), (26.2, -16.6), (23, -14.8), (20.6, -12))[r]
            lame(m, c, [x, y, z + abs(x) * 0.22], [x * 0.05, -1, 0.05 + r * 0.09], [x * 0.10, 0.1, -1], 8, 4.4, ('g_pl_tete', 'g_pl_tete', 'g_pl_poitrail')[r % 3] if r < 4 else 'g_pl_poitrail')
    # cou arque
    m.bone('cou', c, [0, 30, -12])
    membre(m, 'cou', [[0, 29, -11], [0, 37, -17], [0, 44, -18.5]], [(10.5, 11.5), (8.6, 9.4)], ['g_poitrail', 'g_tete'], (0, 0, -1))
    for r, (y, z, ray, L) in enumerate(((33, -14, 5.9, 11), (37.4, -16.6, 5.2, 10), (41.4, -17.6, 4.8, 9))):      # collerette
        for k in range(13):
            a = math.radians(-168 + k * 28)
            n = [math.sin(a), 0, math.cos(a)]
            lame(m, 'cou', [n[0] * ray, y + 0.4 * (k % 2), z + n[2] * (ray + 0.6)], [n[0] * 0.45, -1, n[2] * 0.45 + 0.25], [n[0], 0.3, n[2]], L * (0.9 + 0.1 * (k % 2)), 4.0,
                 ('g_pl_poitrail', 'g_pl_tete', 'g_pl_tete')[r])
    # tete d'aigle
    h = 'tete'
    m.bone(h, 'cou', [0, 43, -18])
    m.cube(h, [-4.2, 41.6, -26.4], [8.4, 7.6, 10.4], 'g_tete')
    m.cube(h, [-3.4, 48.8, -25.6], [6.8, 1.5, 9], 'g_tete')
    poutre(m, h, [0, 49.8, -16.6], [0, -0.12, -1], 11.4, 3.4, 1.4, 'g_dos')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [3.9 if s > 0 else -4.6, 43.8, -26.8], [0.7, 3.4, 5.4], 'g_masque')
        m.cube(h, [4.45 if s > 0 else -4.85, 44.7, -25.6], [0.4, 2.0, 2.6], 'g_oeil')
        poutre(m, h, P(s, 3.4, 46.7, -28.4), [s * 0.16, 0.20, 1], 9, 2.4, 1.5, 'g_bec', H)                         # arcade severe
        for k in range(4):                                                                                        # joues
            lame(m, h, P(s, 4.3, 47.2 - k * 1.7, -19.6), [s * 0.35, 0.25 - k * 0.3, 1], [s, 0.1, -0.3], 8.5 - k * 0.5, 3.4, 'g_pl_tete')
        for k in range(4):                                                                                        # aigrettes en oreilles
            a = math.radians(66 - k * 15)
            lame(m, h, P(s, 3.0, 49.2 - k * 0.4, -21.4 + k * 1.2), [s * (0.42 + 0.05 * k), math.sin(a), math.cos(a)], [s * 0.5, 0.1, -0.9], 13 - k * 1.3, 3.8, 'g_pl_crete')
        m.mirror_group(None)
    for k in range(6):                                                                                            # crete de nuque
        a = math.radians(38 - k * 17)
        lame(m, h if k < 4 else 'cou', [0, 49.8 - k * 1.7, -17.6 + 0.3 * k], [0, math.sin(a), math.cos(a)], [1, 0, 0], 10.5 - k * 0.5, 4.0, 'g_pl_crete' if k % 2 == 0 else 'g_pl_gc')
    # bec crochu
    membre(m, h, [[0, 45.2, -26], [0, 45.0, -29.4], [0, 44.0, -32]], [(5.6, 5.4), (4.4, 4.8)], 'g_bec', H, 0.6)
    poutre(m, h, [0, 44.8, -31.4], [0, -0.85, -0.8], 3.4, 3.4, 3.8, 'g_bec', (0, 1, -1))
    poutre(m, h, [0, 42.8, -33.6], [0, -1, 0.22], 4.0, 2.2, 2.2, 'g_becpointe', (0, 0, -1))
    m.cube(h, [-3.0, 45.4, -28.4], [6.0, 2.9, 2.4], 'g_bec')
    for s in (1, -1):
        m.cube(h, [s * 2.2 - 0.3, 46, -30.4], [0.6, 0.9, 1.2], 'g_masque')
    j = 'machoire'
    m.bone(j, h, [0, 42.8, -25])
    membre(m, j, [[0, 42.2, -24.6], [0, 42.0, -29], [0, 41.8, -31.2]], [(4.8, 1.9), (3.2, 1.5)], 'g_bec', H, 0.5)
    m.cube(j, [-1.2, 42.7, -31], [2.4, 0.5, 6], 'l_langue')
    for k in range(3):                                                                                            # barbiche
        lame(m, j, [(k - 1) * 1.6, 41.6, -26.4], [(k - 1) * 0.12, -1, 0.25], [0, 0, -1], 5.5, 2.8, 'g_pl_tete')
    for s in (1, -1):
        # ---------------------------------------------------- pattes avant : serres d'aigle
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.mirror_group('av')
        m.bone(e, c, P(s, 5.6, 26, -9))
        membre(m, e, [P(s, 6, 28, -9), P(s, 6.4, 20, -9.6), P(s, 6.4, 13.4, -7.6)], [(5.4, 9), (4.4, 6.4)], ['g_poitrail', 'g_poitrail'])
        pelage(m, e, P(s, 6, 29, -9), P(s, 6.4, 14, -8), 5.4, 7.6, ('g_pl_pc', 'g_pl_poitrail', 'g_pl_poitrail'), 4, 7.0, 3.8, ecart=0.14)
        m.bone(a, e, P(s, 6.4, 13.4, -7.6))
        membre(m, a, [P(s, 6.4, 14, -7.6), P(s, 6.4, 2.6, -9.4)], [(2.8, 3)], 'g_serre')
        for k in range(4):
            m.cube(a, [s * 6.4 - 1.7, 4.0 + k * 2.3, -11.2 + k * 0.36], [3.4, 1.3, 1.6], 'g_bec')
        m.bone(mn, a, P(s, 6.4, 2.6, -9.4))
        for k in (-1, 0, 1):
            d = [s * k * 0.48, 0.02, -1]
            f = poutre(m, mn, P(s, 6.4 + k * 0.6, 2.2, -9), [d[0], 0.12, -1], 4.2, 2.0, 2.2, 'g_serre')
            f = poutre(m, mn, f, [d[0], -0.28, -1], 3.6, 1.8, 1.9, 'g_serre')
            corne(m, mn, f, [d[0], 0.1, -1], 4.0, 1.6, 'g_becpointe', (0, -0.36, 0), 4)
        f = poutre(m, mn, P(s, 6.4, 2.0, -9), [0, -0.1, 1], 3.0, 1.9, 1.9, 'g_serre')
        corne(m, mn, f, [0, 0.05, 1], 3.0, 1.4, 'g_becpointe', (0, -0.3, 0), 3)
        # ---------------------------------------------------- pattes arriere de lion
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.mirror_group('ar')
        m.bone(cu, c, P(s, 5, 26, 12))
        membre(m, cu, [P(s, 5.4, 28.5, 13.4), P(s, 6, 20, 10.4), P(s, 6, 13.4, 8)], [(5.6, 12), (4.8, 8)], 'g_poil')
        pelage(m, cu, P(s, 5.4, 28, 13.6), P(s, 6, 15, 8.8), 5.6, 10, 'g_meche', 4, 6.6, 4.6, ecart=0.10, faces='SEO')
        m.bone(ti, cu, P(s, 6, 14, 8))
        membre(m, ti, [P(s, 6, 15, 7.6), P(s, 6, 8.6, 15)], [(3.6, 4.6)], 'g_poil')
        lame(m, ti, P(s, 6, 10.6, 15.6), [0, -0.4, 1], [0, 1, 0.4], 5, 3.6, 'g_meche')
        m.bone(pi, ti, P(s, 6, 8.6, 15))
        membre(m, pi, [P(s, 6, 9.4, 15), P(s, 6, 1.6, 13)], [(3.2, 3.4)], 'g_poil')
        m.cube(pi, [s * 6 - 2.7, 0, 7.6], [5.4, 3.0, 7], 'g_poil')
        for k in range(4):
            x = 6 + (k - 1.5) * 1.4
            m.cube(pi, [s * x - 0.65, 0, 6.4], [1.3, 2.2, 2.2], 'g_ventre')
            corne(m, pi, P(s, x, 0.9, 6.6), [0, -0.25, -1], 1.6, 0.7, 'g_becpointe', n=2)
        # ---------------------------------------------------- ailes repliees : trois etages de plumes, pointes au-dela de la croupe
        b = 'pliee_' + cote(s)
        m.mirror_group('pl')
        m.bone(b, c, P(s, 6, 33, -8))
        membre(m, b, [P(s, 7, 30, -5), P(s, 9.4, 38.5, -11)], [(3.6, 5)], 'g_dos', (0, 0, -1))
        membre(m, b, [P(s, 9.4, 38.5, -11), P(s, 9.6, 34.6, 5)], [(3.0, 5.6)], 'g_dos', H)
        n = [s, 0.12, 0]
        for k in range(6):
            lame(m, b, P(s, 9.5 - k * 0.18, 35.4 - k * 2.2, 2 - k * 0.8), [s * -0.03, 0.03 - k * 0.055, 1], n, 29 - k * 2.4, 4.2, 'g_pl_rm')
        for k in range(6):
            lame(m, b, P(s, 10.1 - k * 0.12, 36.8 - k * 2.4, -4.4 - k * 0.4), [s * 0.0, -0.06 - k * 0.05, 1], n, 17 - k * 0.8, 4.4, 'g_pl_gc')
        for k in range(6):
            lame(m, b, P(s, 10.7 - k * 0.1, 38.4 - k * 2.4, -10.4 + k * 0.3), [s * 0.02, -0.12 - k * 0.05, 1], n, 11.5, 4.4, 'g_pl_pc')
        for k in range(4):
            lame(m, b, P(s, 11.1, 38.8 - k * 2.4, -12.4 + k * 0.5), [s * 0.04, -0.2 - k * 0.06, 1], n, 7, 3.8, 'g_pl_poitrail')
        # ---------------------------------------------------- ailes ouvertes
        m.mirror_group('ao')
        aile(m, s, c, P(s, 5.4, 33, -7), (19, 22, 18), (20, 25, 35), ('g_pl_pc', 'g_pl_gc', 'g_pl_rm', 'g_pl_rm'), 'g_dos', ep_os=4.4, nb=(6, 7, 9))
        m.mirror_group(None)
    # queue de lion terminee par un eventail de plumes
    q = [[0, 28.6, 16.6], [0, 26.8, 25], [0, 20.6, 33], [0, 19, 42]]
    for k in range(3):
        b = 'queue%d' % (k + 1)
        m.bone(b, 'queue%d' % k if k else c, q[k])
        membre(m, b, q[k:k + 2], [(2.6 - k * 0.3, 2.6 - k * 0.3)], 'g_poil', H)
    for k in range(7):
        x = k - 3
        lame(m, 'queue3', [x * 0.3, 19.6, 38], [x * 0.16, 0.02, 1], [-x * 0.1, 1, 0], 17 - abs(x) * 1.6, 4.4, 'g_pl_rm' if k % 2 else 'g_pl_crete')
    pelage(m, 'queue3', q[2], [0, 19.3, 39], 2.2, 2.2, 'g_meche2', 3, 7, 3.4, H, ecart=0.3)
    harnais(m)
    return m


def harnais(m):
    b, H = 'harnais', (0, 1, 0)
    m.bone(b, 'corps', [0, 34, 0])
    m.cube(b, [-7.4, 34.8, -2.4], [14.8, 1.0, 13.4], 'g_tapis')
    for s in (1, -1):
        m.mirror_group('ha')
        poutre(m, b, P(s, 7.2, 35.4, 7.4), [s * 0.22, -1, 0.04], 11, 7.6, 0.8, 'g_tapis', (s, 0.2, 0))
        poutre(m, b, P(s, 6.9, 33, 1.2), [s * 0.05, -1, 0], 14.5, 1.8, 1.0, 'e_cuir', (s, 0, 0))                       # sangle
        # sacoche derriere l'aile
        m.cube(b, [s * 10.4 - 1.9, 26, 5.6], [3.8, 5.6, 6], 'e_cuir')
        m.cube(b, [s * 10.7 - 2.0, 30.4, 5.2], [4.2, 1.8, 6.8], 'e_cuir')
        m.cube(b, [s * 12.7 - 0.4, 29.0, 7.8], [0.8, 2.4, 1.6], 'e_or')
        m.mirror_group(None)
    m.cube(b, [-4.2, 35.6, -0.6], [8.4, 2.0, 10], 'e_cuir')
    poutre(m, b, [0, 36.8, 8.6], [0, 1, 0.32], 5.4, 8.6, 1.6, 'e_cuir', (0, 0, 1))
    poutre(m, b, [0, 41.6, 10.2], [0, 1, 0.32], 1.2, 9.2, 2.0, 'e_or', (0, 0, 1))
    poutre(m, b, [0, 36.8, 0.2], [0, 1, -0.3], 3.8, 4.0, 1.6, 'e_cuir', (0, 0, 1))
    m.cube(b, [-1.4, 40.2, -2.0], [2.8, 1.6, 2.4], 'e_or')
    # bride et chanfrein
    t = 'bride'
    m.bone(t, 'tete', [0, 45, -24])
    m.cube(t, [-3.3, 47.9, -28.8], [6.6, 0.8, 1.6], 'e_or')
    m.cube(t, [-1.5, 49.6, -26.8], [3.0, 1.0, 4.4], 'e_or')
    m.cube(t, [-0.9, 50.3, -25.8], [1.8, 0.8, 1.8], 'g_gemme')
    for s in (1, -1):
        m.cube(t, [s * 3.1 - 0.35, 42.2, -28.6], [0.7, 6, 1.2], 'e_cuir')
        m.cube(t, [s * 3.3 - 0.6, 42.0, -29.0], [1.2, 1.8, 1.8], 'e_or')
    # collier de poitrail : medaillon ailé
    g = 'plastron'
    m.bone(g, 'cou', [0, 31, -18])
    anneau(m, g, [0, 32.0, -13.6], [0, 1, -0.45], 9.6, 10, 2.0, 1.1, 'e_cuir', (0, 0, -1), -100, 100)
    m.cube(g, [-2.6, 25.2, -25.2], [5.2, 5.2, 1.4], 'e_or', pivot=[0, 27.8, -24.6], rotation=[0, 0, 45])
    m.cube(g, [-1.4, 26.4, -25.9], [2.8, 2.8, 1.4], 'g_gemme', pivot=[0, 27.8, -25.2], rotation=[0, 0, 45])
