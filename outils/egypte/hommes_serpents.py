"""Hommes-serpents d'Egypte : le peuple vivant des sables blancs, buste d'homme sur corps de cobra.
- garde naja : ecailles brunes et or, coiffe de cobra rayee, khepesh et bouclier au scarabee aile ;
- pretresse du soleil : ecailles d'ivoire, longue coiffe, disque entre deux cornes, baton ankh et braise du soleil."""
import math
from geo import Model
from formes_egypte import (P, cote, plume, seg, octo, bloc, khepesh, ankh, disque, ousekh, uraeus, main_)


def corps_serpent(m, dos, ventre, crete, pr):
    """Du bassin au sol, puis une boucle : un os par troncon (queue1..queue10)."""
    pts = [[0, 21, 0], [0, 14, -2.0], [0, 7.4, -0.6], [1.0, 3.8, 6.5], [6.4, 3.3, 14], [14, 3.1, 19], [20, 2.9, 14.5], [21, 2.6, 6.5],
           [16.5, 2.3, 0.4], [18.5, 2.2, -6.6], [24.5, 3.4, -9.6]]
    larg = [10.4, 10.8, 10.2, 9.6, 8.8, 8.0, 7.0, 6.0, 4.8, 3.8]
    haut = [8.4, 9.4, 9.0, 7.6, 6.6, 6.2, 5.8, 5.2, 4.4, 3.6]
    par = 'corps'
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        b = 'queue%d' % (i + 1)
        m.bone(b, par, p)
        w, h = larg[i], haut[i]
        octo(m, b, p, q, w, h, dos, 1.8)
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(x * x for x in d))
        d = [x / L for x in d]
        if i < 3:                                                     # plaques ventrales devant
            av = [0, 0, -1] if i < 2 else [0, -0.5, -0.86]
            r = h * 0.5 - 0.1
            seg(m, b, [p[k] + av[k] * r for k in range(3)], [q[k] + av[k] * r for k in range(3)], w * 0.62, 1.4, ventre, 1.2)
        else:
            seg(m, b, [p[0], p[1] - h * 0.42, p[2]], [q[0], q[1] - h * 0.42, q[2]], w * 0.74, 1.0, ventre, 1.2)
        # dorsales : tuiles qui se chevauchent, une crete sur l'arete
        ar = [0, 0, 1] if i < 2 else [0, 0.75, 0.65] if i == 2 else [0, 1, 0]
        nb = 2
        for k in range(nb):
            u = (k + 0.1) / nb * L
            c = [p[j] + d[j] * u + ar[j] * h * 0.44 for j in range(3)]
            m.segment(b, c, [d[j] + ar[j] * 0.22 for j in range(3)], L / nb + 1.6, w * 0.6, 1.1, crete[(i * nb + k) % len(crete)])
            if i < 8:
                m.horn(b, [c[j] + ar[j] * 0.5 + d[j] * 1.5 for j in range(3)], [d[j] * 1.1 + ar[j] for j in range(3)], 3.8 - i * 0.25, 1.3, 'g_griffe', parts=2)
        if i in (4, 6, 8):                                            # bagues d'or
            seg(m, b, [p[j] + d[j] * L * 0.45 for j in range(3)], [p[j] + d[j] * L * 0.45 + d[j] * 1.8 for j in range(3)], w * 1.08, h * 1.08, 'e_or', 0)
        par = b
    # sonnette : cousins du grand serpent d'Egypte
    b = 'sonnette'
    m.bone(b, par, pts[-1])
    p, d = pts[-1], [0.55, 0.75, -0.2]
    for k in range(5):
        w = 4.4 - k * 0.55
        _, q = m.segment(b, p, d, 1.7, w, w, 'e_or', roll=45 * (k % 2))
        _, p = m.segment(b, q, d, 0.8, w * 0.6, w * 0.6, 'g_soleil')
    m.horn(b, p, d, 3.4, 1.5, 'g_griffe', parts=2)


def lunettes(m, y, z, L):
    """Le dessin du cobra a lunettes, incruste d'or dans le dos de la coiffe."""
    for s in (1, -1):
        m.mirror_group('lun')
        c = P(s, L * 0.46, y + 1.6, z - 0.7)
        for k in range(8):
            a, b = math.radians(k * 45), math.radians(k * 45 + 45)
            seg(m, 'coiffe', [c[0] + s * math.sin(a) * 2.7, c[1] + math.cos(a) * 2.7, c[2] - math.sin(a) * 0.7],
                [c[0] + s * math.sin(b) * 2.7, c[1] + math.cos(b) * 2.7, c[2] - math.sin(b) * 0.7], 1.0, 1.0, 'e_or')
        bloc(m, 'coiffe', c, [2.2, 2.2, 1.0], 'g_cornaline', (0, s * 14, 45))
        seg(m, 'coiffe', P(s, L * 0.40, y - 1.0, z), P(s, 0.6, y - 6.6, z + 0.9), 1.0, 1.0, 'e_or')
        m.mirror_group(None)


def coiffe(m, rangs, dos, face, y0, z0, pointe, oeil):
    """Coiffe de cobra : cotes plates en eventail derriere la tete.  rangs = [(hauteur, demi-largeur)]."""
    for i, (y, L) in enumerate(rangs):
        zz = z0 + 0.25 * i
        m.cube('coiffe', [-3.2, y, zz - 0.6], [6.4, 3.0, 2.6], dos)
        m.cube('coiffe', [-2.4, y, zz - 1.2], [4.8, 2.9, 0.8], face[i % len(face)])
        m.segment('coiffe', [0, y + 0.4, zz + 1.8], [0, 1, 0.3], 3.4, 2.6, 1.0, face[(i + 1) % len(face)])       # arete du dos
        for s in (1, -1):
            m.mirror_group('coif%d' % i)
            d = [s, 0.10, -0.24]
            m.segment('coiffe', P(s, 2.0, y + 1.5, zz + 0.6), d, L - 1.6, 1.2, 3.1, dos)
            m.segment('coiffe', P(s, 2.0, y + 1.5, zz - 0.3), d, L - 2.6, 0.7, 2.3, face[i % len(face)])
            n = math.sqrt(sum(x * x for x in d))
            e = [P(s, 2.0, y + 1.5, zz + 0.6)[k] + d[k] / n * (L - 1.8) for k in range(3)]
            m.horn('coiffe', e, [s, 0.42 if y > y0 else 0.1, 0.1], 2.4, 1.6, pointe, parts=2)
            m.mirror_group(None)
        if oeil and i == oeil:                                        # ocelles du cobra
            for s in (1, -1):
                bloc(m, 'coiffe', P(s, L * 0.56, y + 1.8, zz - 2.6), [3.6, 3.6, 0.5], 'e_or', (0, s * -14, 45))
                bloc(m, 'coiffe', P(s, L * 0.56, y + 1.8, zz - 3.0), [2.0, 2.0, 0.5], 'g_soleil', (0, s * -14, 45))
            lunettes(m, y + 0.6, zz + 1.0, L)


def tete_cobra(m, y, z, dos, clair, ventre):
    h = 'tete'
    octo(m, h, [0, y - 1, z + 4.5], [0, y + 2.4, z - 1.5], 7.0, 7.0, dos)
    m.cube(h, [-4.4, y, z - 5], [8.8, 4.6, 7.6], dos)
    m.segment(h, [0, y + 4.4, z + 3], [0, -0.05, -1], 8.2, 6.4, 1.6, clair)
    seg(m, h, [0, y + 2.4, z - 4.6], [0, y + 1.8, z - 9.4], 6.6, 3.6, dos)
    seg(m, h, [0, y + 4.2, z - 4.4], [0, y + 3.0, z - 9.6], 4.4, 1.4, clair)
    m.cube(h, [-2.4, y + 0.2, z - 10.8], [4.8, 2.9, 1.8], dos)
    m.cube(h, [-2.9, y - 0.3, z - 9.4], [5.8, 0.6, 9], 'g_gueule')
    m.bone('machoire', h, [0, y - 0.2, z - 0.4])
    j = 'machoire'
    seg(m, j, [0, y - 1.3, z + 0.4], [0, y - 1.5, z - 5], 7.4, 2.0, ventre)
    seg(m, j, [0, y - 1.5, z - 4.6], [0, y - 1.5, z - 9.6], 5.2, 1.7, ventre)
    m.cube(j, [-2.3, y - 0.75, z - 9.2], [4.6, 0.4, 8.6], 'g_gueule')
    m.bone('langue', j, [0, y - 0.4, z - 6])
    seg(m, 'langue', [0, y - 0.3, z - 5], [0, y - 0.7, z - 12.5], 0.9, 0.4, 'g_cornaline')
    for s in (1, -1):
        m.mirror_group('tc')
        m.segment('langue', [0, y - 0.7, z - 12.3], [s * 0.5, -0.1, -1], 2.8, 0.6, 0.4, 'g_cornaline')
        m.cube(h, [3.7 if s > 0 else -4.7, y + 1.7, z - 4.6], [1.0, 1.7, 3.0], 'g_oeil_soleil')
        seg(m, h, P(s, 3.3, y + 3.4, z - 6.4), P(s, 5.2, y + 5.0, z + 2.4), 1.7, 1.5, 'e_or')           # arcade en lame
        seg(m, h, P(s, 4.5, y + 1.2, z - 5.6), P(s, 4.7, y + 0.6, z + 2.4), 0.5, 0.8, 'g_lapis')          # fard
        m.horn(h, P(s, 1.7, y + 0.3, z - 9.4), [s * 0.05, -1, 0.12], 3.4, 1.1, 'g_croc', parts=3)
        for k in range(3):
            m.horn(h, P(s, 2.6 + k * 0.4, y + 0.2, z - 7.4 + k * 2), [0, -1, 0], 1.2, 0.7, 'g_croc', parts=1)
        m.horn(j, P(s, 1.6, y - 1.0, z - 9.0), [0, 1, 0], 1.4, 0.7, 'g_croc', parts=1)
        m.cube(h, [s * 1.3 - 0.4, y + 2.0, z - 11.0], [0.8, 0.6, 0.4], 'g_noir')
        m.mirror_group(None)


def bras(m, s, dos, clair, coude, poing, fort, bracelet='g_lapis', epine='g_griffe'):
    """bras_x (epaule) puis avbras_x (coude).  Renvoie le poing."""
    b, a = 'bras_' + cote(s), 'avbras_' + cote(s)
    ep = P(s, 6.8 + fort * 0.8, 34.4, 0)
    m.bone(b, 'buste', ep)
    octo(m, b, ep, coude, 4.0 + fort * 0.9, 4.4 + fort * 0.9, dos)
    m.bone(a, b, coude)
    octo(m, a, coude, poing, 3.4 + fort * 0.7, 3.8 + fort * 0.7, dos)
    d = [poing[k] - coude[k] for k in range(3)]
    r = [coude[k] + d[k] * 0.42 for k in range(3)]
    t = [coude[k] + d[k] * 0.92 for k in range(3)]
    seg(m, a, r, t, 4.4 + fort * 0.6, 4.6 + fort * 0.6, 'e_or', 0)
    for u in (0.55, 0.76):
        x = [coude[k] + d[k] * u for k in range(3)]
        seg(m, a, x, [x[k] + d[k] * 0.09 for k in range(3)], 4.8 + fort * 0.6, 5.0 + fort * 0.6, bracelet, 0)
    m.horn(a, [coude[0] + s * 0.8, coude[1], coude[2] + 1.4], [s * 0.3, 0.1, 1], 3.6, 1.7, epine, parts=2)
    x = [ep[k] + (coude[k] - ep[k]) * 0.55 for k in range(3)]
    seg(m, b, x, [x[k] + (coude[k] - ep[k]) * 0.16 for k in range(3)], 4.7 + fort, 5.1 + fort, 'e_or', 0)
    return b, a, d


def bouclier(m, c):
    """Grand bouclier au scarabee aile (face vers -z) ; c : centre."""
    b = 'bouclier'
    x, y, z = c
    m.bone(b, 'avbras_l', c, (0, -24, 0))
    rangs = [(-14, 2.6), (-11.4, 5.0), (-8.4, 6.8), (-5, 7.8), (-1, 8.2), (3, 8.0), (6.6, 7.0), (9.6, 5.0)]
    for i, (dy, w) in enumerate(rangs):
        hh = (rangs[i + 1][0] if i + 1 < len(rangs) else 11.8) - dy
        m.cube(b, [x - w - 0.9, y + dy - 0.35, z + 0.5], [2 * w + 1.8, hh + 0.7, 1.3], 'e_or')
        m.cube(b, [x - w + 0.5, y + dy, z - 0.3], [2 * w - 1.0, hh + 0.05, 1.4], 'g_nemes' if i % 2 else 'g_lapis')
    # scarabee
    octo(m, b, [x, y - 6.2, z - 1.2], [x, y + 1.4, z - 1.2], 6.0, 3.0, 'g_turquoise')
    m.cube(b, [x - 0.3, y - 6.4, z - 3.1], [0.6, 7.2, 0.8], 'e_or')
    octo(m, b, [x, y + 1.4, z - 1.2], [x, y + 3.6, z - 1.2], 4.6, 2.6, 'g_lapis')
    m.cube(b, [x - 1.3, y + 3.6, z - 2.4], [2.6, 1.6, 1.8], 'e_or')
    disque(m, b, [x, y + 7.4, z - 1.4], 2.2, 'g_soleil', ep=1.0)
    for s in (1, -1):
        m.mirror_group('scar')
        for k in range(3):
            seg(m, b, [x + s * 2.2, y - 5 + k * 2.6, z - 1.2], [x + s * 4.8, y - 7.4 + k * 2.4, z - 1.2], 0.8, 0.8, 'e_or')
        seg(m, b, [x + s * 1.2, y + 4.6, z - 1.6], [x + s * 2.7, y + 6.4, z - 1.6], 0.8, 0.8, 'e_or')
        for r, (mat, L) in enumerate((('g_pl_cornaline', 11.5), ('g_pl_turquoise', 9), ('g_pl_or', 6))):     # ailes en eventail
            for k in range(4):
                a = math.radians(-26 + k * 19)
                plume(m, b, [x + s * 2, y - 1.6 + k * 0.6, z - 1.0 - r * 0.35 - k * 0.04], [s * math.cos(a), math.sin(a), 0], L, 3.0, mat, droit=True)
        m.mirror_group(None)


def buste(m, dos, clair, ventre, fort):
    m.bone('buste', 'corps', [0, 21, 0])
    b = 'buste'
    octo(m, b, [0, 20, 0], [0, 26.5, 0.2], 9.4 + fort, 7.6, dos)
    octo(m, b, [0, 26, 0.2], [0, 35.6, 0.2], 13.2 + fort * 1.6, 8.8 + fort, dos, k=0.82)
    seg(m, b, [0, 20, -3.6], [0, 28.4, -3.7 - fort * 0.3], 5.2, 1.2, ventre)
    seg(m, b, [0, 35.4, 1.4], [0, 40.5, 0.6], 6.4, 6.0, dos)
    for k in range(6):                                                 # dorsales
        m.segment(b, [0, 36 - k * 2.6, 4.0 + fort * 0.4], [0, -1, 0.35], 3.8, 5.0, 1.0, clair if k % 2 else 'g_lapis')
        m.horn(b, [0, 35 - k * 2.6, 4.6 + fort * 0.4], [0, -0.7, 1], 3.0, 1.2, 'g_griffe', parts=2)


def garde():
    m = Model('garde_naja')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 21, 0])
    dos, cl, ve = 'g_ec_brun', 'g_ec_sable', 'g_ventre'
    corps_serpent(m, dos, ve, ('g_ec_sable', 'g_lapis', 'g_ec_sable', 'e_or'), 1)
    buste(m, dos, cl, ve, 1.0)
    b = 'buste'
    for s in (1, -1):
        m.mirror_group('pec')
        bloc(m, b, P(s, 3.7, 32.2, -4.6), [6.8, 5.2, 2.0], cl, (8, s * -8, s * 4))
        for k in range(3):                                            # abdominaux
            bloc(m, b, P(s, 1.9, 28.2 - k * 2.5, -4.3 + k * 0.1), [3.3, 2.1, 1.4], ve)
        # epaulieres : trois lames d'or et de lapis
        e = 'bras_' + cote(s)
        m.mirror_group(None)
    bras(m, 1, dos, cl, [10.8, 26.6, 1.2], [12.2, 22.4, -6.2], 1.0)
    _, a, d = bras(m, -1, dos, cl, [-11.6, 26.4, 1.6], [-13.6, 21.6, -6.0], 1.0)
    for s in (1, -1):
        m.mirror_group('epau')
        e = 'bras_' + cote(s)
        for k, mt in enumerate(('e_or', 'g_lapis', 'e_or2')):
            m.segment(e, P(s, 5.2 + k * 0.9, 38.0 - k * 1.7, 0), [s, -0.42 - k * 0.22, 0], 6.8 - k * 0.3, 8.6 - k * 0.5, 1.3, mt)
        m.horn(e, P(s, 10.6, 36.0, 0), [s, 0.55, 0.1], 5.0, 2.0, 'g_griffe', parts=3)
        m.mirror_group(None)
    main_(m, 'avbras_l', [12.2, 22.4, -6.2], [0.1, -0.35, -1], 1, dos, 'g_griffe')
    main_(m, 'avbras_r', [-13.6, 21.6, -6.0], [-0.1, -0.35, -1], -1, dos, 'g_griffe')
    m.bone('arme', 'avbras_r', [-14, 20.6, -8.6])
    khepesh(m, 'arme', [-14, 20.6, -8.6], [0, 0.94, -0.34], [0, -0.34, -0.94], 1.12)
    bouclier(m, [14.0, 21.0, -12.0])
    # collier, ceinture, pagne
    ousekh(m, b, 37.6, 0.2, 3.6, 3.2, L=5.4)
    bloc(m, b, [0, 32.6, -7.0], [3.2, 3.2, 1.4], 'e_or', (0, 0, 45))
    bloc(m, b, [0, 32.6, -7.7], [1.9, 1.9, 1.0], 'g_soleil', (0, 0, 45))
    m.cube('corps', [-6.2, 19.4, -5.0], [12.4, 2.6, 10.0], 'e_or')
    m.cube('corps', [-6.5, 20.1, -5.3], [13.0, 1.1, 10.6], 'g_lapis')
    m.bone('pagne', 'corps', [0, 19.6, -5])
    m.segment('pagne', [0, 20, -6.0], [0, -1, -0.34], 11.5, 5.0, 0.6, 'g_lin_bleu')
    disque(m, 'pagne', [0, 20.6, -6.0], 1.9, 'g_cornaline', ep=1.2)
    for s in (1, -1):
        m.mirror_group('pag')
        m.segment('pagne', P(s, 4.4, 20, -5.4), [s * 0.16, -1, -0.24], 10.5, 4.4, 0.5, 'g_lin_fin')
        m.segment('corps', P(s, 6.2, 20, -1), [s * 0.2, -1, 0.05], 9.5, 0.5, 6.4, 'g_lin_fin')
        m.mirror_group(None)
    # tete et coiffe
    m.bone('tete', b, [0, 40, 0.5])
    m.bone('coiffe', 'tete', [0, 38, 2])
    coiffe(m, [(33.6, 6), (36.4, 9), (39.2, 11.2), (42.0, 12), (44.8, 11), (47.6, 8.2), (50.2, 5)], dos, ('e_or', 'g_lapis'), 41, 3.6, 'g_griffe', 3)
    tete_cobra(m, 42.2, -0.6, dos, cl, ve)
    m.cube('tete', [-4.7, 46.2, -4.6], [9.4, 1.5, 2.2], 'e_or')
    uraeus(m, 'tete', [0, 46.6, -4.8], 0.8)
    return m


def pretresse():
    m = Model('pretresse_naja')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 21, 0])
    dos, cl, ve = 'g_ec_ivoire', 'g_ec_lapis', 'g_ventre_iv'
    corps_serpent(m, dos, ve, ('g_ec_lapis', 'e_or', 'g_ec_lapis', 'g_turquoise'), 0)
    buste(m, dos, cl, ve, -1.0)
    b = 'buste'
    # plastron de plumes d'or
    for s in (1, -1):
        m.mirror_group('pl')
        bloc(m, b, P(s, 2.9, 31.8, -4.0), [5.2, 4.6, 2.8], 'e_or', (14, s * -8, 0))
        for k in range(3):
            plume(m, b, P(s, 0.8 + k * 1.7, 30.4, -5.0 + k * 0.4), [s * 0.12 * k, -1, 0.06], 6.4 - k, 2.4, ('g_pl_turquoise', 'g_pl_lapis', 'g_pl_cornaline')[k])
        m.mirror_group(None)
    bras(m, 1, dos, cl, [10.6, 28.0, -1.4], [12.0, 30.4, -8.2], -0.6, 'g_turquoise', 'e_or')
    bras(m, -1, dos, cl, [-10.4, 27.0, 0.6], [-12.4, 26.0, -6.4], -0.6, 'g_turquoise', 'e_or')
    main_(m, 'avbras_l', [12.0, 30.4, -8.2], [0.1, 0.5, -1], 1, dos, 'e_or', 0.9, True)
    main_(m, 'avbras_r', [-12.4, 26.0, -6.4], [-0.1, 0, -1], -1, dos, 'e_or', 0.9)
    # braise du soleil au-dessus de la paume
    m.bone('braise', 'avbras_l', [12.6, 38, -12.4])
    for t, r in (((4.4, 4.4, 4.4), (0, 0, 0)), ((3.8, 3.8, 3.8), (45, 0, 45)), ((3.6, 3.6, 3.6), (0, 45, 45))):
        bloc(m, 'braise', [12.6, 38, -12.4], t, 'g_soleil', r)
    for k in range(8):
        a = math.radians(k * 45)
        plume(m, 'braise', [12.6 + math.sin(a) * 2.4, 37 + (k % 2) * 1.0, -12.4 + math.cos(a) * 2.4], [math.sin(a) * 0.6, 1.0, math.cos(a) * 0.6], 6.0 + (k % 2) * 1.6, 2.4,
              'g_flamme_sol', droit=k % 4 == 2)
    # baton ankh
    m.bone('arme', 'avbras_r', [-13, 25.6, -9])
    x, z = -13.0, -9.0
    seg(m, 'arme', [x, 1, z], [x, 47, z], 1.3, 1.3, 'g_ebene')
    for y, w in ((1, 2.4), (12, 1.9), (20, 1.9), (31, 1.9), (38, 2.0), (44.6, 2.6)):
        m.cube('arme', [x - w / 2, y, z - w / 2], [w, 1.5, w], 'e_or')
    for s in (1, -1):
        m.horn('arme', P(1, x + s * 0.8, 45, z), [s, 0.9, 0], 8, 1.5, 'e_or', bend=(s * -0.12, 0.25, 0), parts=4)
        m.segment('arme', [x + s * 0.6, 43.8, z], [s * 0.35, -1, 0.1], 11, 1.6, 0.3, 'g_lin_fin')
    ankh(m, 'arme', [x, 53.2, z], 0.95, 'e_or', 'g_soleil')
    # collier, voiles
    ousekh(m, b, 37.2, 0.2, 3.0, 2.8, L=5.0, rangs=1)
    for s in (1, -1):
        m.mirror_group('voi')
        e = 'bras_' + cote(s)
        m.segment(e, P(s, 4.6, 37.4, 0), [s, -0.40, 0], 5.4, 6.4, 1.2, 'e_or')
        m.segment(e, P(s, 5.6, 36.2, 0), [s, -0.62, 0], 5.2, 5.8, 1.1, 'g_turquoise')
        m.segment(e, P(s, 7.6, 34.6, 3.0), [s * 0.22, -1, 0.20], 17, 5.4, 0.4, 'g_lin_fin')
        m.segment('corps', P(s, 4.8, 20.4, -0.5), [s * 0.30, -1, 0.06], 14, 0.5, 7.4, 'g_lin_fin')
        m.segment('corps', P(s, 3.6, 20.4, 4.2), [s * 0.14, -1, 0.42], 14, 5.6, 0.5, 'g_lin_fin')
        m.mirror_group(None)
    m.cube('corps', [-5.4, 19.6, -4.6], [10.8, 2.2, 9.2], 'e_or')
    m.bone('pagne', 'corps', [0, 19.6, -5])
    m.segment('pagne', [0, 20.4, -5.8], [0, -1, -0.34], 12, 4.6, 0.5, 'g_lin_bleu')
    disque(m, 'pagne', [0, 20.8, -5.6], 1.7, 'g_soleil', ep=1.0)
    m.bone('tete', b, [0, 40, 0.5])
    m.bone('coiffe', 'tete', [0, 38, 2])
    coiffe(m, [(27.6, 4.4), (30.4, 6.4), (33.2, 8.4), (36.0, 10), (38.8, 11), (41.6, 11), (44.4, 9.8), (47.2, 7.4), (49.6, 4.6)], dos,
           ('g_lapis', 'e_or', 'g_turquoise', 'e_or'), 39, 3.4, 'e_or', 5)
    tete_cobra(m, 42.2, -0.6, dos, cl, ve)
    # couronne : cornes en lyre et disque solaire
    m.cube('tete', [-4.7, 46.2, -4.8], [9.4, 1.8, 7.6], 'e_or')
    m.cube('tete', [-3.6, 47.8, -4.0], [7.2, 1.8, 6.0], 'g_lapis')
    m.bone('couronne', 'tete', [0, 49, -1])
    for s in (1, -1):
        m.horn('couronne', P(s, 2.6, 49, -1), [s, 0.55, 0], 15, 2.0, 'e_or', bend=(s * -0.24, 0.12, 0), parts=6)
    disque(m, 'couronne', [0, 55.4, -1], 3.9, 'g_soleil', ep=1.5)
    uraeus(m, 'tete', [0, 47.4, -5.0], 0.7)
    return m
