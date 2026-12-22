"""Fumecorbeau : grand corbeau de guerre, monture des pillards.  Bec massif, barbe de gorge herissee, plumes de vol
qui se consument, et tout l'arriere du corps qui se defait en fumee semee de braises.
Deux jeux d'ailes comme le Polar Puffle : 'pliee_l/r' (au sol) et 'aile_l/r' (vol).  Equipement : os 'harnais_*'."""
import math
from geo import Model
import matieres_corbeaux  # noqa: F401
from formes_epique import P, cote, plume, chaine, aile


def volute(m, b, p, d, L, larg, mat='k_fumee', n=3, base=0):
    """Gerbe de fumee : plusieurs plans croises autour d'un axe."""
    for i in range(n):
        m.segment(b, p, d, L * (1 - 0.1 * (i % 2)), larg, 0.2, mat, roll=base + i * 180 / n, faces=['up', 'down'])


def build(harnais=True):
    m = Model('fumecorbeau')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 18, 2])
    chaine(m, c, [[0, 16, 17], [0, 17.5, 10], [0, 20, 1], [0, 23, -7], [0, 26.5, -13]],
           [(8, 7), (12.6, 11), (14.8, 13.6), (12.4, 12.6)], ['k_corps2', 'k_corps', 'k_corps', 'k_corps'])
    # manteau du dos : rangs serres, le dernier rang fume
    for r in range(5):
        for k in range(3 + r % 2):
            x = (k - (2 + r % 2) / 2) * 3.9
            plume(m, c, [x, 31.2 - r * 2.3 - abs(x) * 0.12, -10 + r * 5.2], [x * 0.03, -0.26, 1], 10.5, 5.0,
                  'k_pl2' if r < 4 else 'k_plb2', roll=-x * 4)
    # poitrail et ventre : plumes en ecailles
    for r in range(3):
        for k in range(4 - r % 2 + 1):
            n = 4 - r % 2 + 1
            x = (k - (n - 1) / 2) * 2.7
            plume(m, c, [x, 25.0 - r * 3.6, (-17.6, -15.4, -11.4)[r] + abs(x) * 0.3], [x * 0.05, -1, 0.42], 8.5, 4.2, 'k_pl' if r % 2 else 'k_pl2')
    # flancs
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(3):
            for k in range(3):
                plume(m, c, P(s, 7.6 - k * 0.45 - (r == 0) * 0.8, 14.6 + r * 3.4, -5 + k * 6.4 + (r % 2) * 2), [s * 0.0, -0.3, 1], 10.5, 4.6, 'k_pl', droit=True, roll=s * 8)
        m.mirror_group(None)
    # cou trapu
    m.bone('cou', c, [0, 26, -11])
    chaine(m, 'cou', [[0, 25, -9], [0, 32, -16], [0, 37, -19]], [(10.6, 11), (9, 9.4)], ['k_corps', 'k_tete'])
    # barbe de gorge : longues plumes lanceolees herissees
    for r in range(4):
        n = 5 - (r == 3)
        for k in range(n):
            x = (k - (n - 1) / 2) * 2.3
            plume(m, 'cou', [x, 36.4 - r * 2.7, -23.4 + r * 1.7 + abs(x) * 0.42], [x * 0.1, -1, -0.42 + r * 0.14 + abs(x) * 0.06], 8.6 + r * 0.8, 2.9,
                  'k_pl2' if (k + r) % 2 else 'k_pl', roll=x * 6)
    for s in (1, -1):                                                    # collerette des joues
        m.mirror_group('col')
        for k in range(5):
            plume(m, 'cou', P(s, 4.8 + (k % 2) * 0.5, 38.5 - k * 2.8, -16.4 + k * 0.4), [s * 0.36, -0.55, 0.9], 9.5, 3.8, 'k_pl2' if k % 2 else 'k_pl', droit=True, roll=s * 12)
        m.mirror_group(None)
    # criniere de nuque qui se consume
    for k in range(6):
        a = math.radians(50 - k * 11)
        plume(m, 'cou', [0, 43.0 - k * 2.7, -15.2 + k * 1.7], [0, math.sin(a), math.cos(a)], 10.5 - k * 0.8, 4.4, 'k_plb2', droit=True)
        for s in (1, -1):
            plume(m, 'cou', P(s, 2.6, 42.2 - k * 2.7, -15.2 + k * 1.7), [s * 0.42, math.sin(a) * 0.8, math.cos(a)], 9.5 - k * 0.7, 4.0, 'k_plb', droit=True, roll=s * 20)
    # tete : crane plat et long
    h = 'tete'
    m.bone(h, 'cou', [0, 37.5, -18])
    m.segment(h, [0, 39.2, -16.4], [0, -0.06, -1], 11, 8.8, 7.6, 'k_tete')
    m.segment(h, [0, 42.4, -15.6], [0, -0.16, -1], 11.4, 7.0, 2.4, 'k_tete')
    m.segment(h, [0, 37.0, -26], [0, -0.05, -1], 2.4, 7.2, 5.6, 'k_corps2')
    for k in range(5):                                                   # huppe couchee
        for s in ((1, -1) if k % 2 else (0,)):
            plume(m, h, [s * 2.4, 43.6 - k * 0.1, -23.5 + k * 2.1], [s * 0.12, 0.30 + k * 0.06, 1], 9.5, 3.6, 'k_pl2')
    for s in (1, -1):
        m.mirror_group('t')
        m.cube(h, [4.25 if s > 0 else -4.65, 38.0, -26.0], [0.4, 4.0, 5.4], 'k_vide')
        m.cube(h, [4.5 if s > 0 else -4.9, 38.9, -25.0], [0.4, 2.2, 2.6], 'k_oeil')
        m.cube(h, [4.75 if s > 0 else -5.15, 38.9, -24.0], [0.4, 2.2, 0.7], 'k_vide')
        m.segment(h, P(s, 4.3, 41.2, -27.4), [s * 0.10, 0.24, 1], 9.5, 1.8, 1.5, 'k_corps2')     # arcade froncee
        plume(m, h, P(s, 4.6, 38.2, -21.4), [s * 0.3, -0.12, 1], 8.5, 3.8, 'k_pl', droit=True)
        for k in range(3):                                               # soies des narines
            plume(m, h, P(s, 1.0 + k * 0.9, 41.2 - k * 0.9, -26.6), [s * 0.05, -0.10, -1], 5.6 - k * 0.5, 2.0, 'k_pl', roll=s * (10 + 25 * k))
        m.mirror_group(None)
    # bec massif et crochu
    chaine(m, h, [[0, 39.2, -26.6], [0, 39.4, -32], [0, 38.7, -38], [0, 36.6, -43], [0, 33.6, -46]], [(6.4, 5.4), (5.4, 5.2), (4.2, 4.4), (2.8, 3.2)], 'k_bec')
    m.segment(h, [0, 41.6, -27], [0, 0.0, -1], 9.5, 2.6, 1.8, 'k_bec2')
    m.segment(h, [0, 34.4, -45.4], [0, -1, -0.2], 3.0, 1.6, 1.8, 'k_bec2')
    j = 'machoire'
    m.bone(j, h, [0, 36.6, -25])
    chaine(m, j, [[0, 35.9, -25.6], [0, 35.5, -32], [0, 34.8, -39]], [(4.8, 2.2), (3.2, 1.8)], 'k_bec2')
    m.cube(j, [-1.6, 36.7, -36], [3.2, 0.4, 10], 'k_gueule')
    for s in (1, -1):
        # ailes repliees : deux rangs nets puis les remiges qui fument
        b = 'pliee_' + cote(s)
        m.bone(b, c, P(s, 6, 26, -7))
        m.mirror_group('pl')
        m.segment(b, P(s, 7.3, 26.4, -11), [s * 0.02, -0.28, 1], 13, 2.8, 7.4, 'k_corps')
        for k in range(5):
            plume(m, b, P(s, 8.5 + k * 0.12, 16.6 + k * 2.3, 2), [s * 0.01, -0.22 + k * 0.03, 1], 27 + k * 1.6, 4.4, 'k_plb', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, P(s, 9.1 + k * 0.1, 16.0 + k * 2.7, -3.6), [s * 0.02, -0.32 + k * 0.03, 1], 15, 4.4, 'k_pl', droit=True, roll=s * 8)
        for k in range(5):
            plume(m, b, P(s, 9.6 + k * 0.08, 17.6 + k * 2.6, -9), [s * 0.02, -0.36 + k * 0.03, 1], 10, 4.4, 'k_pl2', droit=True, roll=s * 8)
        m.mirror_group(None)
        # ailes ouvertes
        m.mirror_group('ao')
        fin = aile(m, s, c, P(s, 5, 27, -8), (18, 22, 17), (23, 28, 38), ('k_pl2', 'k_pl', 'k_plb', 'k_plb'), 'k_corps', ep_os=4.2, nb=(5, 6, 7))
        for i, (nom, x, z) in enumerate((('aile', 11, 5), ('aile', 19, 6), ('aile2', 28, 8), ('aile2', 38, 9), ('aile3', 50, 12))):          # trainees de fumee sous l'aile
            volute(m, nom + '_' + cote(s), P(s, x, 26.6 + i * 0.8, z), [s * (0.08 + i * 0.13), 0.02 - 0.05 * (i % 2), 1], 27 + i * 2, 11, n=2, base=20)
        m.horn('aile2_' + cote(s), [fin[0], fin[1], fin[2]] and P(s, 21, 29.4, -10.6), [s * 0.5, 0.35, -1], 6, 2.0, 'k_serre', parts=3)
        m.mirror_group(None)
        # pattes : culotte de plumes, tarse ecailleux, serres
        p = 'patte_' + cote(s)
        m.bone(p, 'root', P(s, 4.2, 15, 3))
        m.mirror_group('pt')
        m.segment(p, P(s, 4.2, 17.5, 4), [0, -1, -0.12], 8, 5.6, 6.8, 'k_corps')
        for k in range(3):
            plume(m, p, P(s, 4.2 + 2.9, 15.5, 1.6 + k * 2.2), [s * 0.05, -1, 0.05], 8.6, 3.0, 'k_pl', droit=True)
            plume(m, p, P(s, 2.4 + k * 1.8, 15, 0.4), [0, -1, 0.1], 8, 2.6, 'k_pl2')
        m.segment(p, P(s, 4.2, 9.8, 3.2), [0, -1, 0.05], 9.2, 2.3, 2.5, 'k_patte')
        for k in (-1, 0, 1):
            m.segment(p, P(s, 4.2 + k * 0.7, 1.1, 3), [s * k * 0.42, 0.0, -1], 7.4, 1.7, 1.8, 'k_patte')
            m.horn(p, P(s, 4.2 + k * 3.7, 1.3, -4.0), [s * k * 0.42, 0.1, -1], 4.2, 1.6, 'k_serre', bend=(0, -0.45, 0), parts=3)
        m.segment(p, P(s, 4.2, 1.1, 3.4), [0, 0, 1], 4.2, 1.6, 1.7, 'k_patte')
        m.horn(p, P(s, 4.2, 1.2, 7.2), [0, 0.1, 1], 3.4, 1.4, 'k_serre', bend=(0, -0.4, 0), parts=2)
        m.mirror_group(None)
    # queue : rectrices en coin, puis la fumee en trois os
    m.bone('queue', c, [0, 17, 15])
    for k in range(7):
        x = k - 3
        plume(m, 'queue', [x * 1.1, 18 - abs(x) * 0.3, 13], [x * 0.12, -0.14, 1], 23 - abs(x) * 2.2, 5.0, 'k_plb' if k % 2 else 'k_plb2', roll=-x * 5)
    par = 'queue'
    for i, (z, y, L, w, n) in enumerate(((22, 16.4, 19, 11, 3), (35, 14.6, 20, 13, 3), (49, 13.6, 22, 11, 3))):
        b = 'fumee%d' % (i + 1)
        m.bone(b, par, [0, y, z])
        for q in ((0,) if i == 2 else (-1, 1)):
            volute(m, b, [q * 2.6, y, z - 2], [q * 0.13, -0.05 + 0.03 * i, 1], L, w, 'k_fumee2' if i == 0 else 'k_fumee', n, 15 * q + i * 25)
        par = b
    if harnais:
        equiper(m)
    return m


def equiper(m):
    """Harnachement de pillard : chanfrein de fer et d'os, selle a dossier, tapis rouge, sacs de butin, lanterne volee, trophees."""
    b = 'harnais_corps'
    m.bone(b, 'corps', [0, 26, -2])
    for s in (1, -1):
        m.mirror_group('hc')
        m.segment(b, P(s, 2.0, 29.6, -4), [s * 1, -0.42, 0], 9.2, 0.7, 13.5, 'k_cuir2')
        for k in range(3):                                               # tapis de selle en pans
            m.segment(b, P(s, 10.3, 26.6, -8.0 + k * 4.4), [s * 0.06, -1, 0.12], 12 - (k == 2) * 2, 0.5, 5.6, 'k_rouge')
        m.segment(b, P(s, 11.0, 27.0, -4.5), [s * 0.05, -1, 0], 11.5, 0.7, 1.4, 'k_cuir')          # etriviere
        m.cube(b, [s * 11.9 - 1.7, 13.8, -6.6], [3.4, 0.8, 4.2], 'k_fer')
        m.cube(b, [s * 11.9 - 1.7 if s > 0 else s * 11.9 + 1.1, 14.4, -6.0], [0.6, 3, 3.0], 'k_fer')
        m.mirror_group(None)
    # selle
    m.segment(b, [0, 31.0, -7.4], [0, -0.12, 1], 13, 7.4, 3.4, 'k_cuir')
    m.segment(b, [0, 32.9, -5.0], [0, -0.05, 1], 9.6, 6.2, 1.2, 'k_rouge2')
    m.segment(b, [0, 30.8, -7.4], [0, 1, -0.35], 5.2, 4.4, 1.8, 'k_cuir')
    m.horn(b, [0, 35, -8.8], [0, 1, -0.5], 4, 1.8, 'k_os', parts=3)
    m.segment(b, [0, 29.0, 4.8], [0, 1, 0.4], 8.4, 7.0, 1.6, 'k_cuir')
    for s in (1, -1):
        m.horn(b, P(s, 3.0, 34, 6.8), [s * 0.45, 1, 0.35], 6, 1.6, 'k_os', bend=(-s * 0.12, 0, 0), parts=4)
    # butin : sacs, coffret, chandelier et coupe qui depassent
    m.cube(b, [6.6, 20.4, 3.6], [5.4, 6.2, 7.6], 'k_sac')
    m.cube(b, [6.0, 21.4, 4.4], [6.8, 4.4, 6.0], 'k_sac')
    m.cube(b, [7.4, 27.2, 5.4], [3.8, 2.2, 4.2], 'k_sac')
    m.cube(b, [7.7, 26.4, 5.9], [3.2, 1.0, 3.2], 'k_corde')
    m.cube(b, [-12.2, 22.4, 4.6], [6.0, 4.4, 7.4], 'k_bois')
    m.cube(b, [-12.6, 26.6, 4.2], [6.8, 2.2, 8.2], 'k_bois')
    for z in (5.2, 9.8):
        m.cube(b, [-12.8, 22.2, z], [7.0, 6.8, 1.2], 'k_or')
    m.cube(b, [-13.2, 25.4, 7.4], [0.8, 2.2, 1.8], 'k_or')
    m.segment(b, [-6, 28.4, 9.4], [-0.3, 1, 0.3], 7.5, 0.9, 0.9, 'k_or')
    for x in (-1, 0, 1):
        m.segment(b, [-6 - 2.0 + x * 2.2, 34.0 - abs(x) * 0.5, 11.4], [0, 1, 0.1], 2.6, 1.0, 1.0, 'k_or')
    m.segment(b, [-10.4, 34.0, 11.4], [1, 0, 0], 4.8, 0.7, 0.7, 'k_or')
    # lanterne pendue a l'arriere
    m.segment(b, [0, 34.4, 7.4], [0.0, 0.5, 1], 8.5, 0.9, 0.9, 'k_fer2')
    m.cube(b, [-0.3, 34.6, 14.2], [0.6, 3.6, 0.6], 'k_fer2')
    m.cube(b, [-1.7, 30.2, 12.8], [3.4, 0.8, 3.4], 'k_fer2')
    m.cube(b, [-1.2, 31.0, 13.3], [2.4, 3.0, 2.4], 'k_braise')
    m.cube(b, [-1.7, 34.0, 12.8], [3.4, 0.9, 3.4], 'k_fer2')
    # collier de trophees sur le poitrail
    h = 'harnais_cou'
    m.bone(h, 'cou', [0, 28, -14])
    for s in (1, -1):
        m.segment(h, P(s, 6.2, 31.5, -10.5), [-s * 0.42, -0.62, -1], 14, 1.0, 1.7, 'k_cuir')
    for k, (x, mt) in enumerate(((-3.6, 'k_or'), (-1.3, 'k_os'), (1.3, 'k_os'), (3.6, 'k_or'))):
        z = -21.6 + abs(x) * 0.9
        if mt == 'k_or':
            m.cube(h, [x - 1.3, 21.4, z - 0.6], [2.6, 2.6, 0.7], 'k_or', pivot=[x, 22.7, z], rotation=[0, 0, 45])
        else:
            m.horn(h, [x, 24, z], [x * 0.1, -1, -0.1], 5.4, 1.4, 'k_os', parts=3)
    # chanfrein de fer, crete de lames et rune de braise
    t = 'harnais_tete'
    m.bone(t, 'tete', [0, 42, -22])
    m.segment(t, [0, 44.2, -17.4], [0, -0.17, -1], 10.6, 5.8, 0.9, 'k_fer')
    m.segment(t, [0, 43.0, -27.4], [0, -0.22, -1], 7.4, 4.0, 0.9, 'k_fer')
    m.segment(t, [0, 41.2, -34.4], [0, -0.3, -1], 4.6, 2.8, 0.8, 'k_or')
    m.cube(t, [-1.2, 43.0, -26.0], [2.4, 1.4, 2.4], 'k_braise', pivot=[0, 43.6, -24.8], rotation=[0, 45, 0])
    for k in range(4):
        m.segment(t, [0, 44.4 - k * 0.5, -18.2 - k * 2.7], [0, 1, 0.75], 6.4 - k * 1.1, 0.8, 2.6 - k * 0.3, 'k_lame')
    for s in (1, -1):
        m.mirror_group('ht')
        m.segment(t, P(s, 3.4, 43.7, -26.8), [s * 0.12, 0.10, 1], 10, 2.4, 0.9, 'k_fer', roll=-s * 38)
        m.horn(t, P(s, 4.4, 43.6, -18.4), [s * 0.5, 0.55, 1], 8, 2.0, 'k_os', bend=(-s * 0.06, 0.22, 0), parts=4)
        m.segment(t, P(s, 4.7, 36.6, -26.6), [s * 0.02, 0.05, 1], 8.6, 0.6, 1.3, 'k_cuir')
        m.cube(t, [s * 4.9 - 0.5, 35.4, -27.4], [1.0, 2.2, 2.2], 'k_or')
        m.segment(t, P(s, 4.9, 36.2, -26), [s * 0.16, -0.32, 1], 21, 0.5, 0.9, 'k_cuir')         # renes
        m.mirror_group(None)
