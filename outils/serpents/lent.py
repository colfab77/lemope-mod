"""Petit dragon lent : trapu, placide, toujours en route. Peau d'ardoise bleue, plaques de cuivre martelees par les ans,
ailerons trop petits pour voler, machoire de prognathe et bat de voyage sur le dos."""
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragon_lent'
PAL = {
    'dos': ('plaque', (176, 104, 58), (92, 46, 28), (238, 170, 104)),
    'flanc': ('ecaille', (82, 106, 124), (42, 56, 74), (138, 168, 182)),
    'cote': ('ecaille', (100, 126, 142), (52, 68, 86), (162, 190, 200)),
    'ventre': ('ventre', (202, 190, 156), (126, 112, 84), (236, 226, 194)),
    'corne': ('corne', (78, 66, 60), (40, 32, 32), (232, 214, 178)),
    'peau': ('petale', (200, 122, 66), (124, 62, 36), (244, 180, 112)),
    'cuir': ('tissu', (98, 60, 38), (62, 36, 24), (146, 94, 56)),
    'drap': ('tissu', (40, 78, 96), (22, 48, 66), (214, 172, 84)),
    'bois': ('ecorce', (118, 82, 52), (66, 42, 28), (156, 116, 74)),
    'metal': ('metal', (188, 150, 78), (106, 76, 34), (246, 220, 150)),
    'feu': ('lueur', (255, 190, 80), (240, 120, 30), (255, 240, 180)),
    'oeil': ('lueur', (255, 200, 84), (230, 128, 30), (255, 244, 186)),
    'creux': ('uni', (20, 22, 28)), 'bouche': ('uni', (132, 56, 56)), 'langue': ('uni', (196, 96, 96)),
    'dent': ('uni', (238, 230, 206)),
}


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 21, 0])
    c = 'corps'
    Q.torse(m, c, [(-20, -8, 23, 26, 22), (-8, 6, 22.5, 30, 24), (6, 18, 22.5, 28, 23), (18, 28, 22, 22, 19)], cote='cote', leve=10)
    for s in (1, -1):
        m.mirror_group('plaques')
        for k in range(4):
            box(m, c, s, 11.5 - (k == 3) * 2, 20 - (k == 3), -19 + k * 11.5, 3.6, 13, 11.5, 'dos', pivot=P(s, 13, 28, -16 + k * 11.5), rotation=[-5, s * 6, -s * 14])
            m.horn(c, P(s, 14.6 - (k == 3) * 2, 24, -10 + k * 11.5), [s * 1, 0.35, 0.7], 8, 3.6, 'corne', parts=3)
        m.mirror_group(None)
    for k in (0, 4):
        m.cube(c, [-6, 33.4 - (k > 0) * 2.4, -20 + k * 11], [12, 3, 10], 'dos', pivot=[0, 34, -20 + k * 11], rotation=[-8, 0, 0])
        m.horn(c, [0, 35.6 - (k > 0) * 2.4, -13 + k * 11], [0, 1, 0.5], 7, 4, 'corne', parts=3)
    # sans le bat, les plaques du dos sont completes
    m.bone('sans_selle', c, [0, 33, 0])
    for k in (1, 2, 3):
        m.cube('sans_selle', [-6, 33 - (k == 3), -20 + k * 11], [12, 3, 10], 'dos', pivot=[0, 34, -20 + k * 11], rotation=[-8, 0, 0])
        m.horn('sans_selle', [0, 35.2 - (k == 3), -13 + k * 11], [0, 1, 0.5], 7, 4, 'corne', parts=3)
    Q.patte(m, c, 'avant', [(10, 20, -14), (13, 13, -10), (12.5, 7, -14)], (13.5, 11, 10), plaque='cote', pied=(13, 11), griffes=5, eperon=0, e_griffe=3.2, doigts=3)
    Q.patte(m, c, 'arriere', [(9, 20, 20), (12, 13, 15), (11.5, 7, 21)], (14, 11, 10), plaque='cote', pied=(13, 11), griffes=5, eperon=0, e_griffe=3.2, doigts=3)
    # ailerons : de vraies ailes, mais bien trop petites
    F.aile_peau(m, c, 'aile', (9, 33, -12), 0.36, [(18, 22, 34), (0, -8, -16), (0, -8, -8)], os_mat='cote', bras=0.8, pans=2, e=0.9)

    segs = [(9, 0, -14), (9, 6, -24), (9, 12, -20), (8, 18, -6), (8, 20, 10), (7, 16, 24)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 21, 27, 1, segs, (0, 21, 27))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 17.5 - i * 2
        F.anneau(m, os, 21, za, zb, w, w * 0.9, cote='cote', tuiles=1, leve=11, crete='corne', haut=7 - i * 0.6, pli=2)
    b, _, z, _ = fin
    m.bone('masse', b, [0, 21, z])
    m.cube('masse', [-5.5, 17, z - 2], [11, 8, 10], 'dos')
    m.cube('masse', [-4, 15.6, z - 0.6], [8, 11, 7], 'dos')
    for s in (1, -1):
        m.mirror_group('masse')
        m.horn('masse', P(s, 5, 21, z + 2), [s * 1, 0.1, 0.5], 7, 3.4, 'corne', parts=3)
        m.mirror_group(None)

    cs = [(8, 0, 14), (7, 0, 24), (6, 0, 14)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 24, -18, -1, cs, (0, 24, -18))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 20 - i * 1.4
        F.anneau(m, os, 24, za, zb, w, w * 0.9, cote='cote', tuiles=1, leve=12, crete='corne', haut=8)
    b, _, z, _ = fin
    y = 24.5
    t, g = F.tete(m, b, y, z + 2, 22, 18, 23, gueule=7, incl=-10, crocs=3, joue=5, nez=0.74, langue=False)
    m.cube(t, [-5.6, y + 1.6, z - 24.6], [11.2, 4.6, 4], 'dos')
    m.horn(t, [0, y + 5, z - 20], [0, 1, -0.2], 9, 5, 'corne', bend=(0, 0, 0.2), parts=3)
    for s in (1, -1):
        m.mirror_group('tete2')
        # cornes de belier enroulees
        m.horn(t, P(s, 7, y + 8, z - 6), [s * 0.9, 0.5, 0.9], 34, 6, 'corne', bend=(s * 0.03, -0.32, -0.36), parts=8)
        Q.feuille(m, t, P(s, 9.6, y + 3, z - 3), [s * 1, -0.25, 0.5], 13, 6.6, 'cote', 'peau', roulis=s * 15)
        # defenses qui remontent de la machoire
        m.horn(g, P(s, 6.8, y - 5, z - 17), [s * 0.45, 1, -0.2], 10, 3.4, 'dent', bend=(-s * 0.1, 0, 0.1), parts=4)
        for k in range(3):
            m.horn(g, P(s, 8 - k * 1.6, y - 7, z - 3 - k * 6), [s * 0.5, -1, 0.3], 6 - k, 2.4, 'corne', parts=2)
        m.mirror_group(None)
    # bat de voyage : tapis, siege, rouleaux, tonnelet et lanterne
    m.bone('selle', c, [0, 35, 0])
    e = 'selle'
    m.cube(e, [-13, 35, -9], [26, 1.4, 27], 'drap')
    m.cube(e, [-7, 36.2, -7], [14, 3, 14], 'cuir')
    m.cube(e, [-6, 38.6, 5], [12, 7, 2.6], 'cuir', pivot=[0, 39, 6], rotation=[12, 0, 0])
    m.cube(e, [-2, 38.6, -8], [4, 4.6, 2.4], 'metal')
    m.cube(e, [-12.5, 36.4, 10], [25, 6, 6.4], 'cuir')
    m.cube(e, [-14, 36.8, 10.6], [28, 5.2, 5.2], 'drap')
    for s in (1, -1):
        m.mirror_group('selle')
        box(m, e, s, 15.6, 21, -8, 1.2, 15, 25, 'drap', pivot=P(s, 15.6, 36, 0), rotation=[0, 0, s * 4])
        box(m, e, s, 12, 35, -9, 4.6, 1.3, 27, 'drap')
        box(m, e, s, 16.8, 23, -5, 5, 10, 9, 'cuir')
        box(m, e, s, 16.6, 31, -5.6, 6, 3, 10.2, 'cuir')
        box(m, e, s, 21.8, 28.6, -1.8, 1, 3, 2.6, 'metal')
        m.mirror_group(None)
    box(m, e, 1, 17, 22, 7, 7, 9, 9, 'bois')
    box(m, e, 1, 16.6, 24, 6.6, 7.8, 1.6, 9.8, 'metal')
    box(m, e, 1, 16.6, 28, 6.6, 7.8, 1.6, 9.8, 'metal')
    box(m, e, -1, 19, 23, 9.4, 5, 6.6, 5, 'feu')
    for yy in (22, 29.4):
        box(m, e, -1, 18.2, yy, 8.6, 6.6, 1.4, 6.6, 'metal')
    box(m, e, -1, 21, 30.6, 11.4, 1.2, 5, 1.2, 'metal')
    return m
