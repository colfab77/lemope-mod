"""Petit dragon nocturne : fin, rapide, silencieux. Silhouette de lynx en obsidienne, longues lames d'oreilles couchees,
ailes de nuit constellees d'etoiles, croissant de lune au front et au bout de la queue."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

# dragon_nocturn (sans e) est deja la monture des vampires : d'ou ce nom
NOM = 'dragon_nuit'
PAL = {
    'dos': ('plaque', (38, 40, 62), (16, 16, 30), (92, 96, 150)),
    'flanc': ('ecaille', (28, 30, 48), (12, 12, 22), (66, 70, 112)),
    'cote': ('plaque', (46, 46, 78), (20, 18, 38), (104, 104, 170)),
    'ventre': ('ventre', (84, 78, 122), (40, 34, 66), (132, 124, 182)),
    'corne': ('corne', (30, 28, 42), (14, 12, 22), (164, 160, 214)),
    'peau': ('petale', (52, 40, 104), (22, 18, 56), (108, 88, 190)),
    'lune': ('lueur', (176, 206, 255), (96, 130, 240), (244, 250, 255)),
    'argent': ('metal', (166, 172, 200), (84, 88, 116), (236, 240, 255)),
    'oeil': ('lueur', (150, 232, 255), (70, 150, 240), (240, 255, 255)),
    'creux': ('uni', (8, 8, 16)), 'bouche': ('uni', (84, 30, 70)), 'langue': ('uni', (150, 70, 130)),
    'dent': ('uni', (228, 230, 244)),
}
PAL.update(Q.SELLE)
PAL['selle_drap'] = ('tissu', (44, 44, 104), (22, 20, 58), (176, 184, 220))
PAL['selle_metal'] = PAL['argent']


def croissant(m, os, c, R, e, mat_, n=7, ouvre=200, plan='xy', depart=0):
    """Croissant de lune : arc de blocs plus epais au milieu. depart = angle du milieu (0 = vers le haut)."""
    pts = [(math.radians(depart - ouvre / 2 + ouvre * i / n)) for i in range(n + 1)]
    for i in range(n):
        a, b = pts[i], pts[i + 1]
        ep = e * (0.35 + 0.85 * math.sin(math.pi * (i + 0.5) / n))

        def q(t):
            u, v = math.sin(t) * R, math.cos(t) * R
            return [c[0] + u, c[1] + v, c[2]] if plan == 'xy' else [c[0], c[1] + v, c[2] + u]
        p0, p1 = q(a), q(b)
        d = [p1[k] - p0[k] for k in range(3)]
        F.poutre(m, os, p0, d, math.sqrt(sum(x * x for x in d)) + 0.7, ep if plan == 'xy' else 2.2, 2.2 if plan == 'xy' else ep, mat_)


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 30, 0])
    c = 'corps'
    # poitrail bombe, taille de levrier
    Q.torse(m, c, [(-16, -5, 31, 16, 18), (-5, 6, 31, 13.5, 14.5), (6, 16, 31.5, 11.5, 11.5), (16, 25, 31, 13.5, 13.5)], cote='cote', leve=9)
    m.bone('sans_selle', c, [0, 38, 0])
    for k in range(6):
        m.horn('sans_selle' if 1 <= k <= 3 else c, [0, 39.5 - abs(k - 1) * 0.8, -13 + k * 6.5], [0, 0.6, 1], 9 - k * 0.4, 2.6, 'corne', bend=(0, 0.05, 0), parts=2)
    m.cube(c, [-2.2, 26, -18.4], [4.4, 4.4, 3], 'lune', pivot=[0, 28, -17], rotation=[0, 0, 45])
    for s in (1, -1):
        m.mirror_group('epaule')
        box(m, c, s, 5.5, 29, -15, 5, 9, 11, 'dos', pivot=P(s, 7, 33, -10), rotation=[-10, s * 8, -s * 16])
        m.horn(c, P(s, 9, 36, -8), [s * 0.5, 0.35, 1], 13, 2.8, 'corne', bend=(-s * 0.05, 0.08, 0), parts=3)
        box(m, c, s, 4, 28, 14, 4.4, 9, 10, 'dos', pivot=P(s, 6, 32, 18), rotation=[8, 0, -s * 14])
        # etoiles sur les flancs
        for (y, z) in ((33, -2), (30, 4), (34, 9), (31, 20)):
            box(m, c, s, 6.3, y, z, 1.1, 1.3, 1.3, 'lune')
        m.mirror_group(None)
    Q.selle(m, c, 38.4, 2, 11, 8.6, 13)
    Q.patte(m, c, 'avant', [(7, 28, -11), (9.5, 17, -6), (9, 7.5, -11)], (9, 6, 4.6), plaque='dos', pied=(8, 8), griffes=5, eperon=7, e_griffe=1.9)
    Q.patte(m, c, 'arriere', [(6, 30, 20), (9, 18, 12), (8.5, 9.5, 24)], (11, 6.4, 4.4), plaque='dos', pied=(7.6, 8), griffes=5, eperon=6, e_griffe=1.9)
    F.aile_peau(m, c, 'aile', (6, 38, -8), 0.92, [(16, 16, 40), (0, -10, -20), (0, -8, -10)], griffe='argent', os_mat='dos', doigts=((8, 1.12), (34, 1.1), (60, 0.94), (88, 0.76)))
    # etoiles cousues dans la peau des ailes
    for s in (1, -1):
        os = 'aile3_' + ('l' if s > 0 else 'r')
        x, y, z = m.by_name[os].pivot
        m.mirror_group('ciel')
        for a, r, e in ((16, 24, 2), (24, 38, 1.4), (30, 16, 1.4), (44, 30, 2.4), (52, 42, 1.4), (62, 22, 1.4), (72, 34, 2), (82, 18, 1.4)):
            t = math.radians(a)
            px, pz = x + s * math.cos(t) * r, z + math.sin(t) * r
            m.cube(os, [px - e / 2, y - 1.6, pz - e / 2], [e, 2.6, e], 'lune', pivot=[px, y, pz], rotation=[0, 45, 0])
        m.mirror_group(None)

    segs = [(9, 0, -10), (9, 0, -22), (9, 0, -30), (9, 0, -26), (9, 0, -12), (9, 0, 8), (9, 0, 28), (8, 0, 44)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 31.5, 24, 1, segs, (0, 31.5, 24))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 9 - i * 0.75
        F.anneau(m, os, 31.5, za, zb, w, w * 0.95, cote='cote', tuiles=2, leve=8, crete='corne', haut=6 - i * 0.4, pli=1.5)
    b, _, z, _ = fin
    m.bone('panache', b, [0, 31.5, z])
    # faux d'argent en croissant et deux ailerons de nuit
    croissant(m, 'panache', [0, 31.5, z + 11], 11, 5, 'argent', plan='yz', depart=90, ouvre=210)
    croissant(m, 'panache', [0, 31.5, z + 10], 8.4, 2.4, 'lune', plan='yz', depart=90, ouvre=150)
    for s in (1, -1):
        m.mirror_group('aileron')
        for k in range(3):
            Q.feuille(m, 'panache', P(s, 1, 31.5, z - 2), [s * (0.5 + 0.4 * k), 0.05, 1], 24 - k * 5, 6, 'peau', courbe=0.0)
        m.mirror_group(None)

    cs = [(8, 0, 28), (8, 0, 40), (7, 0, 44), (6, 0, 26)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 33, -13, -1, cs, (0, 33, -13))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 12.5 - i * 1.1
        F.anneau(m, os, 33, za, zb, w, w * 0.96, cote='cote', tuiles=2, leve=9, crete='corne', haut=8 - i, pli=1.6)
    b, _, z, _ = fin
    y = 33.5
    t, g = F.tete(m, b, y, z + 1.6, 15, 12, 22, gueule=8, incl=-30, crocs=4, joue=10, nez=0.4, langue=False)
    for s in (1, -1):
        m.mirror_group('oreilles')
        # longues lames d'oreilles couchees, doublees de peau
        m.horn(t, P(s, 5, y + 5, z - 6), [s * 0.4, 0.42, 1], 27, 4, 'corne', bend=(s * 0.03, 0.09, 0), parts=5)
        Q.feuille(m, t, P(s, 6, y + 3.6, z - 5), [s * 0.62, 0.3, 1], 23, 7, 'peau', courbe=0.07, roulis=s * 30)
        m.horn(t, P(s, 6.5, y + 1, z - 4), [s * 0.8, 0.02, 1], 17, 3, 'corne', bend=(0, 0.1, 0), parts=4)
        Q.feuille(m, t, P(s, 6.5, y - 1, z - 4), [s * 0.9, -0.1, 1], 13, 5, 'peau', courbe=0.05, roulis=s * 40)
        m.horn(g, P(s, 4, y - 4, z - 9), [s * 0.5, -0.4, 1], 7, 2, 'corne', parts=2)
        m.mirror_group(None)
    croissant(m, t, [0, y + 9.6, z - 9.5], 3.6, 2, 'lune', plan='xy', depart=180, ouvre=210, n=6)
    return m
