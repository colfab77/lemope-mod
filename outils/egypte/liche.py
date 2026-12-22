"""Hierophante des ames : la liche d'Egypte.  Pretre-roi mort qui flotte, cage thoracique ouverte sur un scarabee d'ame,
grandes ailes de bandelettes, haute couronne, sceptre au crane de chacal, quatre vases canopes en orbite."""
import math
from geo import Model
from formes_egypte import P, cote, plume, seg, octo, bloc, ankh, disque, ousekh, uraeus, crane, main_  # noqa: F401


def canope(m, nom, c, tete):
    """Vase canope : corps de calcaire grave, couvercle a tete (homme, chacal, faucon, babouin)."""
    x, y, z = c
    m.bone(nom, 'vases', c)
    b = nom
    m.cube(b, [x - 1.9, y - 5, z - 1.9], [3.8, 1.2, 3.8], 'e_or')
    m.cube(b, [x - 2.2, y - 3.9, z - 2.2], [4.4, 1.6, 4.4], 'g_calcaire')
    m.cube(b, [x - 2.6, y - 2.4, z - 2.6], [5.2, 4.0, 5.2], 'g_calc_rune')
    m.cube(b, [x - 2.0, y + 1.5, z - 2.0], [4.0, 0.8, 4.0], 'g_ame')
    m.cube(b, [x - 2.4, y + 2.2, z - 2.4], [4.8, 0.9, 4.8], 'e_or')
    mt = {'homme': 'e_or', 'chacal': 'g_noir', 'faucon': 'g_lapis', 'babouin': 'g_turquoise'}[tete]
    m.cube(b, [x - 1.7, y + 3.0, z - 1.7], [3.4, 3.0, 3.4], mt)
    if tete == 'chacal':
        m.cube(b, [x - 0.8, y + 3.4, z - 4.6], [1.6, 1.3, 3.2], mt)
        for s in (1, -1):
            m.horn(b, [x + s * 1.1, y + 5.8, z - 0.4], [s * 0.15, 1, 0], 3.6, 1.2, mt, parts=2)
    elif tete == 'faucon':
        m.segment(b, [x, y + 4.4, z - 1.4], [0, -0.45, -1], 2.4, 1.3, 1.2, 'e_or')
    elif tete == 'babouin':
        m.cube(b, [x - 1.1, y + 3.1, z - 3.0], [2.2, 1.5, 1.6], 'g_os')
        m.cube(b, [x - 2.2, y + 4.4, z - 1.2], [4.4, 1.7, 3.0], mt)
    else:
        m.cube(b, [x - 2.1, y + 3.2, z - 1.0], [4.2, 3.4, 3.0], 'g_nemes')
        m.cube(b, [x - 0.4, y + 1.9, z - 2.2], [0.8, 1.6, 0.8], 'g_lapis')
    for s in (1, -1):
        m.cube(b, [x + s * 0.9 - 0.4, y + 4.7, z - 2.0], [0.8, 0.6, 0.5], 'g_oeil_ame')
    for k in range(3):                                                       # flamme d'ame sous le vase
        a = math.radians(k * 120)
        plume(m, b, [x + math.sin(a) * 0.8, y - 5, z + math.cos(a) * 0.8], [math.sin(a) * 0.2, -1, math.cos(a) * 0.2], 5.0 - k * 0.8, 2.2, 'g_flamme', droit=k == 1)


def build():
    m = Model('hierophante')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 24, 0])
    c = 'corps'
    # colonne vertebrale et bassin d'os
    for k in range(5):
        m.cube(c, [-1.4, 23 + k * 2.0, -0.6], [2.8, 1.5, 2.8], 'g_os')
        m.horn(c, [0, 23.8 + k * 2.0, 2], [0, -0.3, 1], 2.4, 1.1, 'g_os2', parts=2)
    m.cube(c, [-5.6, 20.6, -3.4], [11.2, 3.0, 7.4], 'e_or')
    m.cube(c, [-5.9, 21.4, -3.7], [11.8, 1.2, 8.0], 'g_lapis')
    disque(m, c, [0, 22.0, -4.4], 2.3, 'g_ame', ep=1.2)
    # robe : trois couronnes de lin dechire qui finissent en flammes d'ame
    m.bone('robe', c, [0, 21, 0])
    for r, (n, L, y0, rx, rz, ev, mat, w) in enumerate(((9, 20, 19.6, 3.6, 2.6, 0.12, 'g_lin_nuit', 4.0), (10, 15.5, 20.4, 5.0, 3.4, 0.26, 'g_lin_sale', 4.4), (10, 10, 21.0, 5.6, 3.8, 0.42, 'g_lin', 4.4))):
        for i in range(n):
            a = 2 * math.pi * (i + 0.5 * (r % 2)) / n
            sx, cz = math.sin(a), math.cos(a)
            LL = L * (0.86 + 0.2 * ((i * 5 + r) % 3) / 2)
            p = [sx * rx, y0, cz * rz]
            # panneau tangent : segment vertical tourne autour de y par le roulis
            m.segment('robe', p, [sx * ev, -1, cz * ev + 0.05], LL, w, 0.4, mat, roll=0) if abs(cz) > 0.7 else \
                m.segment('robe', p, [sx * ev, -1, cz * ev + 0.05], LL, 0.4 if abs(sx) > 0.9 else w * 0.7, w if abs(sx) > 0.9 else w * 0.7, mat)
    for i in range(7):
        a = 2 * math.pi * i / 7
        plume(m, 'robe', [math.sin(a) * 2.2, 9 + (i % 2) * 2, math.cos(a) * 2.0], [math.sin(a) * 0.15, -1, math.cos(a) * 0.15 + 0.1], 9 + (i % 3) * 1.6, 3.4, 'g_flamme', droit=i % 2 == 0)
    m.segment('robe', [0, 20.8, -4.0], [0, -1, -0.12], 16, 4.6, 0.6, 'g_lin_bleu')
    for k in range(3):
        bloc(m, 'robe', [0, 17.4 - k * 3.6, -4.9 - k * 0.45], [2.0, 2.0, 0.9], ('g_cornaline', 'g_turquoise', 'g_ame')[k], (0, 0, 45))
    # cage thoracique
    m.bone('buste', c, [0, 32, 0])
    b = 'buste'
    m.cube(b, [-1.3, 31, 0.8], [2.6, 9, 2.6], 'g_os')
    m.cube(b, [-0.9, 33.4, -5.0], [1.8, 5.8, 1.2], 'g_os')
    for s in (1, -1):
        m.mirror_group('cote')
        for k in range(5):
            y = 31.4 + k * 1.85
            w = (4.2, 5.2, 5.7, 5.8, 5.4)[k]
            pts = [P(s, 1.0, y + 0.8, 2.6), P(s, w, y + 0.5, 1.6), P(s, w + 0.2, y - 0.3, -2.0), P(s, 1.0 if k > 1 else 2.8, y - 0.6 + (k > 1) * 0.8, -4.8)]
            for p, q in zip(pts, pts[1:]):
                seg(m, b, p, q, 1.0, 1.1, 'g_os')
        seg(m, b, P(s, 0.6, 40.2, -3.6), P(s, 7.4, 41.0, -0.4), 1.4, 1.4, 'g_os')
        m.mirror_group(None)
    m.bone('coeur', b, [0, 35.6, -1.2])                                       # scarabee d'ame
    bloc(m, 'coeur', [0, 35.6, -1.2], [4.0, 4.0, 3.0], 'g_ame', (0, 0, 45))
    octo(m, 'coeur', [0, 33.6, -2.4], [0, 37.0, -2.4], 3.0, 1.8, 'g_turquoise')
    for s in (1, -1):
        for k in range(3):
            a = math.radians(-20 + k * 28)
            plume(m, 'coeur', [s * 0.8, 35 + k * 0.4, -2.6], [s * math.cos(a), math.sin(a), 0.1], 4.4, 1.8, 'g_flamme', droit=True)
    seg(m, b, [0, 40, 1.4], [0, 44.4, 0.2], 2.4, 2.4, 'g_os')
    ousekh(m, b, 42.4, -0.2, 3.4, 3.0, L=5.0, n=14, rangs=2, tombe=0.42)
    for s in (1, -1):
        m.mirror_group('ep')
        e = 'bras_' + cote(s)
        m.bone(e, b, P(s, 8.2, 40.4, 0))
        for k, mt in enumerate(('e_or', 'g_lapis', 'e_or2')):
            m.segment(e, P(s, 5.8 + k, 43.6 - k * 1.6, 0), [s, -0.2 - k * 0.24, 0], 8.0 - k * 0.4, 8.0 - k * 0.6, 1.3, mt)
        for k in range(4):                                                     # pointes de plumes d'or
            m.horn(e, P(s, 12.0 + (k % 2) * 0.6, 42.4 - k * 0.2, -3 + k * 2), [s, 0.8, -0.3 + k * 0.2], 5.4, 1.4, 'e_or', parts=3)
        m.mirror_group(None)
    # ailes de bandelettes : chaque plume est une bande de lin
    for s in (1, -1):
        m.mirror_group('aib')
        a_ = 'ailes_' + cote(s)
        m.bone(a_, b, P(s, 3, 40, 3.4))
        for k in range(9):
            a = math.radians(58 - k * 15.5)
            L = 25 - abs(k - 2) * 1.5
            d = [s * math.cos(a), math.sin(a), 0.42]
            p = P(s, 3.4 + k * 0.15, 40.5 - k * 0.8, 3.4 + k * 0.15)
            m.segment(a_, p, d, L * 0.42, 1.2, 1.3, 'g_os')
            m.segment(a_, p, [d[0], d[1], d[2] + 0.02], L, 0.35, 3.6, ('g_lin_nuit', 'g_lin', 'g_lin_sale')[k % 3])
            plume(m, a_, [p[0], p[1], p[2] - 0.5], d, L * 0.6, 3.0, ('g_pl_lapis', 'g_pl_turquoise')[k % 2], droit=True)
        m.mirror_group(None)
    # bras d'os sous des manches de bandes
    octo(m, 'bras_l', [8.4, 40.2, 0], [11.6, 33.4, -1.0], 2.8, 2.8, 'g_bande_ame')
    m.bone('avbras_l', 'bras_l', [11.6, 33.4, -1])
    for o in (0.6, -0.6):
        seg(m, 'avbras_l', [11.6, 33.4 + o, -1], [13.6, 37.0 + o, -8.0], 0.9, 0.9, 'g_os')
    seg(m, 'avbras_l', [12.4, 34.9, -3.8], [13.1, 36.1, -6.4], 3.2, 3.2, 'e_or')
    main_(m, 'avbras_l', [13.6, 37.0, -8.0], [0.15, 0.5, -1], 1, 'g_os', 'g_griffe', 0.95, True)
    m.bone('sort', 'avbras_l', [14.4, 44.4, -12.6])                          # crane d'ame qui brule
    for t, r in (((4.2, 4.2, 4.2), (0, 0, 0)), ((3.6, 3.6, 3.6), (45, 0, 45))):
        bloc(m, 'sort', [14.4, 44.4, -12.6], t, 'g_ame', r)
    for k in range(9):
        a = math.radians(k * 40)
        plume(m, 'sort', [14.4 + math.sin(a) * 1.9, 43.4 + (k % 3) * 0.8, -12.6 + math.cos(a) * 1.9], [math.sin(a) * 0.4, 1, math.cos(a) * 0.4 + 0.3], 6.5 + (k % 3) * 1.8, 2.4, 'g_flamme', droit=k % 3 == 1)
    octo(m, 'bras_r', [-8.4, 40.2, 0], [-12.0, 33.0, 0.4], 2.8, 2.8, 'g_bande_ame')
    m.bone('avbras_r', 'bras_r', [-12, 33, 0.4])
    for o in (0.6, -0.6):
        seg(m, 'avbras_r', [-12, 33 + o, 0.4], [-13.8, 31.6 + o, -6.6], 0.9, 0.9, 'g_os')
    seg(m, 'avbras_r', [-12.7, 32.4, -2.4], [-13.4, 31.9, -5.0], 3.2, 3.2, 'e_or')
    main_(m, 'avbras_r', [-13.8, 31.6, -6.6], [-0.1, 0, -1], -1, 'g_os', 'g_griffe', 0.95)
    for s, a_ in ((1, 'avbras_l'), (-1, 'avbras_r')):
        q = P(s, 11.8, 32.6, -0.4)
        for k in range(3):
            m.segment(a_, [q[0] + s * k * 0.6, q[1] + (k * 0.8 if s > 0 else 0), q[2] - k * 1.8], [s * 0.1, -1, 0.25], 13 - k * 2, 2.8, 0.4, ('g_lin', 'g_lin_sale', 'g_lin_nuit')[k])
    # sceptre : hampe, crane de chacal, cornes et ankh d'ame
    m.bone('arme', 'avbras_r', [-14.2, 31.4, -9.4])
    x, z = -14.2, -9.4
    seg(m, 'arme', [x, 8, z], [x, 54, z], 1.4, 1.4, 'g_ebene')
    m.horn('arme', [x, 9, z], [0, -1, 0], 5, 1.8, 'e_or', parts=3)
    for y, w in ((9, 2.4), (18, 2.0), (26, 2.0), (37, 2.0), (45, 2.2), (52, 3.0)):
        m.cube('arme', [x - w / 2, y, z - w / 2], [w, 1.5, w], 'e_or')
    m.cube('arme', [x - 2.0, 54, z - 2.6], [4.0, 3.8, 5.0], 'g_os')               # crane de chacal
    m.cube('arme', [x - 1.2, 54, z - 7.6], [2.4, 2.0, 5.2], 'g_os')
    m.cube('arme', [x - 1.0, 53.0, z - 7.0], [2.0, 0.9, 6.0], 'g_os2')
    for s in (1, -1):
        m.cube('arme', [x + s * 1.75 - 0.4, 55.4, z - 2.4], [0.8, 1.2, 1.6], 'g_oeil_ame')
        m.horn('arme', [x + s * 1.4, 57.6, z + 0.6], [s * 0.2, 1, 0.1], 5.4, 1.7, 'g_os2', parts=3)
        m.horn('arme', [x + s * 1.6, 53.4, z + 1], [s, 0.5, 0.2], 13, 1.5, 'e_or', bend=(s * -0.3, 0.2, 0), parts=6)
        m.segment('arme', [x + s * 0.8, 52, z], [s * 0.4, -1, 0.15], 11, 1.8, 0.3, 'g_lin_nuit')
    disque(m, 'arme', [x, 63.4, z + 0.4], 2.6, 'g_ame', ep=1.2)
    # tete et couronne
    m.bone('tete', b, [0, 44, 0])
    h = 'tete'
    crane(m, h, 43.4, 3.0, 1.0)
    m.cube(h, [-4.5, 50.4, -5.4], [9.0, 2.0, 9.2], 'e_or')
    m.cube(h, [-4.7, 51.0, -5.6], [9.4, 0.9, 9.6], 'g_lapis')
    m.bone('couronne', h, [0, 52, -1])
    k_ = 'couronne'
    for i, (w, hh, mt) in enumerate(((8.0, 3.0, 'g_nemes'), (6.8, 3.0, 'g_nemes'), (5.8, 3.0, 'g_nemes'), (4.8, 2.6, 'e_or'), (3.4, 2.0, 'e_or'))):
        y = 52.2 + sum((3.0, 3.0, 3.0, 2.6, 2.0)[:i]) * 0.95
        m.cube(k_, [-w / 2, y, -1 - w / 2 + i * 0.5], [w, hh, w], mt)
    bloc(m, k_, [0, 66.6, 1.4], [3.0, 3.0, 3.0], 'g_ame', (45, 0, 45))
    for s in (1, -1):
        m.mirror_group('cou')
        for j in range(5):                                                   # hautes plumes de maat de chaque cote
            plume(m, k_, P(s, 3.6, 52.4 + j * 0.4, -2.6 + j * 1.5), [s * (0.46 - j * 0.03), 1, 0.05 + j * 0.16], 14 - j * 1.4, 3.4, ('g_pl_turquoise', 'g_pl_lapis')[j % 2], droit=False, roll=0)
        m.horn(k_, P(s, 4.0, 52.4, -3), [s, 0.22, -0.2], 11, 2.0, 'e_or', bend=(s * -0.16, 0.24, 0), parts=5)
        m.segment(h, P(s, 4.6, 50.6, -0.6), [s * 0.16, -1, -0.1], 9.5, 1.6, 5.2, 'g_nemes')
        m.segment(h, P(s, 5.2, 50.6, 1.6), [s * 0.36, -1, 0.1], 9.0, 1.4, 4.4, 'g_nemes_mort')
        m.mirror_group(None)
    m.cube(h, [-4.4, 42.6, 2.4], [8.8, 8.4, 1.8], 'g_nemes')
    uraeus(m, h, [0, 51.4, -5.8], 0.8, 'e_or', 'g_ame')
    p = [0, 41.6, -5.0]
    for k in range(4):                                                        # barbe postiche
        _, p = m.segment('machoire', p, [0, -1, -0.12 - k * 0.1], 1.5, 1.6, 1.6, 'g_lapis' if k % 2 else 'e_or')
    # vases canopes en orbite
    m.bone('vases', 'root', [0, 26, 0])
    for nom, tete, a, y in (('vase1', 'chacal', 40, 21), ('vase2', 'faucon', 130, 27), ('vase3', 'homme', 222, 22), ('vase4', 'babouin', 322, 17)):
        r = 21
        canope(m, nom, [math.sin(math.radians(a)) * r, y, -math.cos(math.radians(a)) * r * 0.8], tete)
    return m
