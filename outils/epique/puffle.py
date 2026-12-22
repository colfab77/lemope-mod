"""Polar Puffle : grand pelican majestueux des glaces.  Bec-hallebarde dore a lame de corne, poche de gorge
eclairee de l'interieur (il y garde l'eau du lac de Cristalfige), crete nocturne, epaulieres de glace.
Deux jeux d'ailes : 'pliee_l/r' (au sol) et 'aile_l/r' (vol) ; l'animation cache l'un ou l'autre."""
import math
from geo import Model
from formes_epique import P, cote, plume, chaine, aile


def build():
    m = Model('polar_puffle')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 14, 2])
    # tronc en quatre blocs, poitrail haut
    chaine(m, c, [[0, 11.5, 15], [0, 13.5, 9], [0, 16, 2], [0, 19, -5], [0, 22, -10]],
           [(7.5, 6.5), (11.5, 10.5), (13.5, 13), (11.5, 12)], ['e_nuit', 'e_neige2', 'e_neige', 'e_neige'])
    # plastron de longues plumes en rangs
    for r in range(4):
        for k in range(5 - r % 2):
            x = (k - (4 - r % 2) / 2) * 2.7
            plume(m, c, [x, (26.6, 23.0, 19.0, 15.0)[r], (-15.4, -15.2, -14.4, -11.4)[r] + abs(x) * 0.14], [x * 0.05, -1, (0.0, 0.02, 0.16, 0.3)[r]], 7.5, 3.6,
                  'e_pl_neige' if r % 2 == 0 else 'e_pl_glace')
    # manteau du dos : plumes nuit couchees
    for r in range(4):
        for k in range(3 + r % 2):
            x = (k - (2 + r % 2) / 2) * 3.4
            plume(m, c, [x, 25.6 - r * 2.7, -6 + r * 4.6], [x * 0.04, -0.28, 1], 9.5, 4.0, 'e_pl_nuit', roll=x * -4)
    # cou en S
    m.bone('cou', c, [0, 21, -8])
    chaine(m, 'cou', [[0, 20, -8], [0, 27, -12.5], [0, 33, -11.5], [0, 38, -9]], [(8, 8.5), (6.4, 6.8), (5.4, 5.8)],
           ['e_neige', 'e_neige', 'e_neige2'])
    for k in range(6):                                                   # criniere de nuque
        y = 37 - k * 3
        z = (-6.6, -7.2, -8.0, -8.4, -7.2, -5.4)[k]
        for s in (1, -1):
            plume(m, 'cou', [s * 0.9, y, z], [s * 0.45, -0.75, 1], 7.5 - k * 0.3, 2.6, 'e_pl_nuit', roll=s * 35)
    # tete
    h = 'tete'
    m.bone(h, 'cou', [0, 38, -9])
    m.cube(h, [-3.6, 37, -15], [7.2, 6.4, 8.4], 'e_neige')
    m.cube(h, [-3.0, 43.2, -14.4], [6.0, 1.2, 7.0], 'e_nuit')
    m.cube(h, [-3.9, 38.6, -16], [7.8, 3.4, 3.4], 'e_nuit')                   # masque
    for s in (1, -1):
        m.mirror_group('t')
        m.cube(h, [3.8 if s > 0 else -4.2, 39.6, -14.6], [0.4, 2.0, 2.4], 'e_oeil_or')
        m.segment(h, P(s, 3.9, 42.6, -17), [s * 0.12, 0.28, 1], 8.5, 1.3, 1.4, 'e_bec_or')     # arcade en lame
        m.mirror_group(None)
    # crete : eventail qui part vers l'arriere
    for k in range(8):
        a = math.radians(62 - k * 13)
        L = 11 + 5 * math.sin((k + 1) / 9 * math.pi)
        plume(m, h, [0, 43.4 - k * 0.5, -12.4 + k * 0.8], [0, math.sin(a), math.cos(a)], L, 3.4, 'e_pl_crete', droit=True)
    for s in (1, -1):
        for k in range(4):
            a = math.radians(40 - k * 17)
            plume(m, h, P(s, 2.8, 43 - k * 0.9, -9.4), [s * 0.42, math.sin(a), math.cos(a)], 11 - k, 2.8, 'e_pl_crete', droit=True)
    # bec : mandibule haute, croc, lame de corne
    chaine(m, h, [[0, 40.4, -14.6], [0, 39.6, -22], [0, 38.4, -30], [0, 37.0, -37]], [(6.2, 3.6), (5.2, 2.7), (4.4, 2.0)], 'e_bec_or')
    m.segment(h, [0, 37.6, -36.4], [0, -0.75, -1], 3.0, 3.2, 2.0, 'e_bec_fonce')
    m.segment(h, [0, 36.0, -38.2], [0, -1, 0.1], 3.0, 2.0, 1.5, 'e_bec_fonce')
    for k, (z, L) in enumerate(((-18, 6.0), (-21.5, 5.0), (-25, 3.8), (-28, 2.6))):
        m.segment(h, [0, 41 - k * 0.5, z], [0, 1, 0.55], L, 0.9, 3.4 - k * 0.4, 'e_os')
    # mandibule basse et poche lumineuse
    j = 'machoire'
    m.bone(j, h, [0, 38.4, -14])
    for s in (1, -1):
        chaine(m, j, [P(s, 2.5, 38, -13.6), P(s, 2.1, 37, -23), P(s, 0.9, 35.8, -35)], [(1.1, 1.5), (0.9, 1.2)], 'e_bec_or')
    m.cube(j, [-1.4, 35.2, -36], [2.8, 1.2, 2.2], 'e_bec_fonce')
    for (z, L, w, hh) in ((-18, 5, 4.6, 8.4), (-22.4, 4.6, 4.2, 7.0), (-26.6, 4.4, 3.4, 4.8), (-30.6, 4.2, 2.6, 2.8)):
        y = 37.6 + (z + 14) * 0.09
        m.cube(j, [-w / 2, y - hh, z], [w, hh, L], 'e_poche')
    m.cube(j, [-0.4, 28.4, -18.4], [0.8, 1.6, 4.6], 'e_bec_fonce')
    # ailes repliees : epauliere de glace et trois rangs de longues plumes sur le flanc
    for s in (1, -1):
        b = 'pliee_' + cote(s)
        m.bone(b, c, P(s, 6, 22, -5))
        m.mirror_group('pl')
        m.segment(b, P(s, 7, 24, -8), [s * 0.02, -0.35, 1], 12, 2.4, 6.4, 'e_nuit')
        for k in range(4):
            plume(m, b, P(s, 8.7, 14.6 + k * 2.3, 0.5), [s * 0.02, -0.34 + k * 0.03, 1], 18.5 + k * 1.2, 3.6, 'e_pl_nuit', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, P(s, 9.1, 13.0 + k * 2.5, -4), [s * 0.03, -0.42 + k * 0.03, 1], 12.5, 3.6, 'e_pl_glace', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, P(s, 9.5, 14.4 + k * 2.4, -8), [s * 0.03, -0.45 + k * 0.03, 1], 8.5, 3.6, 'e_pl_neige', droit=True, roll=s * 8)
        for (x, y, z, d, L, e) in ((7.4, 26, -7, (.75, 1, .5), 8, 2.4), (8.2, 25, -4, (.9, .7, .8), 6, 2.0), (6.6, 26, -3.4, (.35, 1, .9), 5.4, 1.8),
                                  (8.4, 24, -8.6, (1, .5, .1), 4.4, 1.6)):
            m.horn(b, P(s, x, y, z), [s * d[0], d[1], d[2]], L, e, 'e_glace', parts=3)
        m.mirror_group(None)
        # ailes ouvertes
        m.mirror_group('ao')
        aile(m, s, c, P(s, 5, 23, -5), (14, 16, 13), (15, 18, 24), ('e_pl_neige', 'e_pl_glace', 'e_pl_nuit', 'e_pl_nuit'), 'e_neige',
             ep_os=3.4)
        m.horn('aile_' + cote(s), P(s, 7, 24.4, -6), [s * .4, 1, .7], 7, 2.2, 'e_glace', parts=3)
        m.mirror_group(None)
        # pattes palmees
        p = 'patte_' + cote(s)
        m.bone(p, 'root', P(s, 3.6, 10, 3))
        m.mirror_group('pt')
        m.segment(p, P(s, 3.6, 12, 4), [0, -1, -0.25], 6, 4.2, 4.6, 'e_neige2')
        m.segment(p, P(s, 3.6, 7, 3), [0, -1, 0], 6.4, 1.9, 1.9, 'e_patte_nuit')
        m.cube(p, P(1, 0, 0, 0) and [s * 3.6 - 2.8, 0, -3], [5.6, 0.7, 6.2], 'e_patte_nuit')
        for k in (-1, 0, 1):
            m.segment(p, P(s, 3.6 + k * 1.2, 0.7, 2.4), [s * k * 0.3, -0.03, -1], 7, 1.0, 1.1, 'e_patte_nuit')
            m.horn(p, P(s, 3.6 + k * 3.1, 0.6, -4.4), [s * k * 0.3, -0.2, -1], 2.2, 0.9, 'e_griffe', parts=2)
        m.mirror_group(None)
    # queue en eventail
    m.bone('queue', c, [0, 12.5, 14])
    for k in range(7):
        x = (k - 3)
        plume(m, 'queue', [x * 0.9, 13 - abs(x) * 0.25, 13], [x * 0.17, -0.22, 1], 14 - abs(x) * 1.1, 3.8, 'e_pl_nuit' if k % 2 else 'e_pl_glace')
    return m
