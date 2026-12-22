"""Escargot polaire : grosse bete de bat des glaces.  Coquille en vraie spirale (plaques d'ardoise gravees de runes,
pics de glace), manteau ondule, masque de chitine.  Les os 'harnais' (selle) et 'coffre' (coffre, lanternes)
se montrent une fois la bete equipee."""
import math
from geo import Model
from formes_epique import P, cote, chaine
from dragon import scale_bones

CZ, CY, R0 = 6.0, 19.6, 13.0


def spirale(k, pas=20.0):
    """Point k de la spirale : (y, z, rayon, angle, tour)."""
    a = math.radians(214 - k * pas)
    tour = k * pas / 360.0
    r = R0 * 0.47 ** tour
    return CY + math.sin(a) * r, CZ + math.cos(a) * r, r, a, tour


def build():
    m = Model('escargot_polaire')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 4, 4])
    # pied musculeux
    chaine(m, c, [[0, 3.0, -20], [0, 3.4, -10], [0, 3.6, 10], [0, 2.8, 20]], [(14, 6), (17, 7.2), (14, 5.6)], 'e_chair')
    chaine(m, c, [[0, 7.4, -14], [0, 8.4, -4], [0, 7.6, 14]], [(12, 4), (13, 4.4)], 'e_chair2')
    m.bone('queue', c, [0, 3, 19])
    chaine(m, 'queue', [[0, 2.8, 19], [0, 2.0, 27], [0, 1.4, 34]], [(10, 4.4), (5.6, 2.8)], 'e_chair')
    for k in range(4):
        m.horn('queue', [0, 4.6 - k * 0.7, 20 + k * 3.4], [0, 1, 0.7], 4.6 - k * 0.7, 2.0 - k * 0.2, 'e_glace', parts=2)
    # manteau ondule sur les cotes
    for s in (1, -1):
        m.bone('voile_' + cote(s), c, P(s, 7.5, 6, 0))
        m.mirror_group('v')
        for k in range(6):
            z = -19 + k * 6.4
            x = (7.0, 8.2, 8.6, 8.4, 7.4, 5.4)[k]
            y = 6.6 - 0.5 * (k == 5)
            m.cube('voile_' + cote(s), [x if s > 0 else -x - 0.4, y - 6.4, z], [0.4, 6.4, 6.8], 'e_manteau', pivot=P(s, x, y, z + 3), rotation=[0, 0, s * 30])
        m.mirror_group(None)
    m.segment(c, [0, 14.5, 2], [0, -0.3, -1], 15, 12, 9, 'e_chair2')           # attache de la coquille
    # cou dresse, gorge claire
    m.bone('cou', c, [0, 6, -15])
    chaine(m, 'cou', [[0, 5, -13], [0, 9.5, -21], [0, 16, -25]], [(12.5, 9.5), (10, 8.5)], 'e_chair')
    chaine(m, 'cou', [[0, 4.0, -20], [0, 9, -26], [0, 14, -29]], [(8, 3), (7, 3)], 'e_chair2')
    for k in range(3):                                                   # plaques de chitine sur la nuque
        m.segment('cou', [0, 10.6 + k * 3.4, -15.0 - k * 2.2], [0, 0.85, -0.55], 4.6, 9.6 - k * 1.2, 1.6, 'e_coquille2')
    # tete : masque de chitine, arcades, cornes
    h = 'tete'
    m.bone(h, 'cou', [0, 16, -24])
    m.cube(h, [-4.6, 13.4, -32], [9.2, 7.6, 9.6], 'e_chair')
    m.cube(h, [-3.8, 12.6, -34], [7.6, 4.4, 4], 'e_chair2')
    m.segment(h, [0, 21.6, -23], [0, -0.16, -1], 9, 7.4, 2.2, 'e_coquille')
    m.segment(h, [0, 20.4, -31.4], [0, -0.9, -0.62], 6.2, 5.0, 1.8, 'e_coquille2')
    m.segment(h, [0, 19.9, -32.4], [0, -0.9, -0.62], 4.0, 1.6, 1.4, 'e_rune')
    for s in (1, -1):
        m.mirror_group('te')
        m.segment(h, P(s, 3.4, 20.8, -24), [s * 0.1, -0.35, -1], 9.4, 2.6, 2.4, 'e_coquille2')
        m.horn(h, P(s, 4.4, 20.4, -25), [s * 1, 0.1, 0.35], 9, 2.6, 'e_os', bend=(0, 0.12, -0.42), parts=5)
        m.segment(h, P(s, 4.6, 16, -30), [s * 0.12, -0.5, -0.8], 5, 1.0, 3.0, 'e_coquille')        # joue
        # palpes
        for k in range(2):
            m.horn(h, P(s, 1.4 + k * 1.7, 13.6, -33.4), [s * (0.15 + k * 0.4), -0.8, -0.7], 6 - k, 1.4, 'e_chair2', bend=(0, 0.12, -0.12), parts=3)
        # yeux sur tiges : cristal luisant dans une griffe d'os
        o = 'oeil_' + cote(s)
        m.bone(o, h, P(s, 2.4, 21.5, -28))
        q = [P(s, 2.4, 20.8, -28), P(s, 4.2, 26.5, -30), P(s, 6.2, 32.5, -31)]
        chaine(m, o, q, [(2.6, 2.6), (2.0, 2.0)], ['e_chair', 'e_chair2'])
        x, y, z = q[-1]
        m.cube(o, [x - 1.8, y - 0.4, z - 1.8], [3.6, 3.6, 3.6], 'e_oeil_glace')
        m.segment(o, [x, y + 3.6, z + 2.2], [0, 0.1, -1], 5.6, 4.4, 1.0, 'e_coquille')
        for dx in (-1.9, 1.9):
            m.segment(o, [x + dx, y - 1.2, z + 1.0], [dx * 0.12, 1, -0.1], 5, 0.8, 1.2, 'e_os')
        m.mirror_group(None)
    scale_bones(m, [h, 'oeil_l', 'oeil_r'], [0, 16, -24], 1.2)
    # ---------------------------------------------------------------- coquille
    q = 'coquille'
    m.bone(q, c, [0, 9, 5])
    n = 44
    for k in range(n):
        y, z, r, a, tour = spirale(k)
        y2, z2, *_ = spirale(k + 1)
        d = [0, y2 - y, z2 - z]
        L = math.hypot(d[1], d[2])
        ep = r * 0.70
        w = 13.5 + 4.6 * tour if tour < 2 else 22.7 + 1.2 * (tour - 2)
        w -= max(0, 2 - k) * 0.6
        mat = 'e_rune' if k % 4 == 2 and tour < 1.0 else (('e_coquille' if k % 2 else 'e_coquille2') if tour < 1 else ('e_coquille3' if tour < 2 else 'e_os'))
        m.segment(q, [0, y - d[1] * 0.08, z - d[2] * 0.08], d, L * 1.2, w, ep, mat)
        if tour < 1.0 and k % 3 == 0:                                    # nervures d'os
            m.segment(q, [0, y, z], d, 1.3, w + 1.4, ep + 1.4, 'e_os')
    for s in (1, -1):                                                    # coeur de la spirale
        x = 12.0
        m.cube(q, [x - 0.4 if s > 0 else -x - 0.6, CY - 1.6, CZ - 1.6], [1.0, 3.2, 3.2], 'e_lueur', pivot=P(s, x, CY, CZ), rotation=[45, 0, 0])
        m.horn(q, P(s, x, CY, CZ), [s, 0.1, 0.15], 4.0, 2.0, 'e_glace', parts=2)
    # pics de glace : deux rangs sur les cotes, une crete a l'arriere
    m.bone('pics', q, [0, CY, CZ])
    for k in range(4, 14):
        y, z, r, a, tour = spirale(k)
        rr = r * 0.33
        ca, sa = math.cos(a), math.sin(a)
        for s in (1, -1):
            if k % 2 == 0 and k >= 8:
                m.horn('pics', P(s, 5.4, y + sa * rr, z + ca * rr), [s * 0.5, sa, ca + 0.25], 5.5 + (k % 4) * 0.9, 2.4, 'e_glace', parts=3)
        if k >= 9:
            m.horn('pics', [0, y + sa * rr, z + ca * rr], [0, sa + 0.25, ca + 0.1], 10 - abs(k - 10) * 1.5, 3.4, 'e_glace', parts=3)
    # ---------------------------------------------------------------- harnais
    b = 'harnais'
    m.bone(b, q, [0, 36, 4])
    haut = CY + 14.0
    m.cube(b, [-6.4, haut - 0.6, -2.5], [12.8, 1.2, 11.5], 'e_cuir')
    k = 'coffre'
    m.bone(k, b, [0, 38, 4])
    m.cube(k, [-5.4, haut + 0.6, 0.6], [10.8, 5.6, 7.4], 'e_bois')
    m.cube(k, [-5.8, haut + 6.0, 0.2], [11.6, 2.6, 8.2], 'e_bois')
    for x in (-4.6, 3.2):
        m.cube(k, [x, haut + 0.4, 0.0], [1.4, 8.6, 8.6], 'e_fer')
    m.cube(k, [-1.2, haut + 4.6, -0.6], [2.4, 2.8, 1.0], 'e_or')
    m.segment(k, [-5.4, haut + 9.6, 4.4], [1, 0, 0], 10.8, 3.0, 3.0, 'e_cuir')                      # couverture roulee
    # selle sur la nuque de la coquille
    m.segment(b, [0, haut - 1.8, -3.0], [0, -0.55, -1], 7.6, 9, 1.6, 'e_cuir')
    m.segment(b, [0, haut + 1.4, -2.6], [0, 1, 0.3], 4.6, 7.4, 1.2, 'e_cuir')
    m.segment(b, [0, haut - 4.6, -9.6], [0, 1, -0.3], 4.0, 2.2, 1.6, 'e_or')
    for s in (1, -1):
        m.mirror_group('hr')
        for z in (-1.6, 7.0):
            m.segment(b, P(s, 6.2, haut, z), [s * 0.28, -1, 0], 12, 0.7, 1.6, 'e_cuir')
        m.segment(k, P(s, 5.6, haut + 7, -0.5), [s * 1, 0.4, -0.4], 6, 0.9, 0.9, 'e_fer')            # potence de lanterne
        x, y, z = s * 10.8, haut + 5.4, -2.7
        m.cube(k, [x - 1.5, y - 1.8, z - 1.5], [3, 3.2, 3], 'e_soleil')
        m.cube(k, [x - 1.9, y + 1.3, z - 1.9], [3.8, 0.9, 3.8], 'e_fer')
        m.cube(k, [x - 1.9, y - 2.6, z - 1.9], [3.8, 0.9, 3.8], 'e_fer')
        m.mirror_group(None)
    return m
