"""Cocatrix : le coq-serpent des bestiaires. Buste et tete de coq de combat, ailes de chauve-souris, queue de serpent
a crochets, ergots d'acier. Taille du Dromaxe."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'cocatrix'
PAL = {
    'dos': ('ecaille', (56, 104, 74), (24, 50, 44), (140, 190, 100)),
    'flanc': ('ecaille', (74, 122, 82), (32, 62, 50), (164, 206, 116)),
    'cote': ('ecaille', (56, 104, 74), (24, 50, 44), (140, 190, 100)),
    'ventre': ('ventre', (214, 196, 118), (136, 112, 52), (244, 230, 166)),
    'corps': ('plume', (112, 40, 30), (56, 16, 20), (186, 82, 44)),
    'p1': ('plume', (126, 42, 28), (64, 18, 20), (214, 104, 48)),
    'p2': ('plume', (226, 138, 40), (150, 66, 22), (255, 208, 102)),
    'p3': ('plume', (26, 62, 66), (12, 28, 38), (70, 150, 134)),
    'chair': ('petale', (198, 28, 34), (116, 10, 22), (255, 98, 76)),
    'peau': ('petale', (92, 34, 42), (44, 14, 26), (164, 76, 66)),
    'corne': ('corne', (190, 144, 62), (110, 74, 30), (250, 226, 160)),
    'patte': ('ecaille', (206, 158, 62), (122, 82, 30), (250, 216, 126)),
    'acier': ('metal', (150, 158, 172), (76, 82, 98), (232, 238, 248)),
    'oeil': ('lueur', (190, 255, 60), (110, 200, 20), (244, 255, 190)),
    'creux': ('uni', (18, 14, 16)), 'bouche': ('uni', (120, 24, 34)), 'langue': ('uni', (200, 60, 74)),
    'dent': ('uni', (246, 240, 216)),
}


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 21, 1])
    c = 'corps'
    # buste de coq de combat : poitrail releve, reins fuyants
    for (o, t, r) in (((-6, 15, -9), (12, 12, 13), 24), ((-7, 17.5, -7), (14, 8, 11), 24), ((-5.4, 16, 1), (10.8, 9.6, 9), 8), ((-4.2, 16.4, 8), (8.4, 7.6, 5), 0)):
        m.cube(c, list(o), list(t), 'corps', pivot=[0, 21, 0], rotation=[r, 0, 0])
    for s in (1, -1):
        m.mirror_group('plumage')
        for i in range(4):
            for j in range(3):
                F.penne(m, c, P(s, 5.2 + 0.8 * (j == 1), 25 - j * 3.6 - i * 0.6, -8 + i * 4.4), [s * 0.34, -0.42, 1], 9, 4.2, 'p1' if (i + j) % 2 else 'corps', 'p2', roulis=s * 60)
        # faucilles : plumes noires qui couvrent le depart de la queue
        for k in range(4):
            F.penne(m, c, P(s, 2 + k * 0.8, 24 - k * 1.5, 9), [s * (0.2 + 0.24 * k), 0.75 - 0.3 * k, 1], 17 - k * 2, 3.6, 'p3', 'p2' if k == 1 else 'p3')
        m.mirror_group(None)
    for k in range(5):
        F.penne(m, c, [(k - 2) * 2.4, 17 - abs(k - 2) * 0.4, -8.6], [(k - 2) * 0.18, -1, 0.35], 9, 3.6, 'p2' if k % 2 else 'p1', 'p1')

    # pattes de rapace : cuisse emplumee, tarse ecailleux, ergot d'acier
    for s in (1, -1):
        e = 'l' if s > 0 else 'r'
        n = ['patte%d_%s' % (i, e) for i in (1, 2, 3)]
        A, B, C = P(s, 5, 17.5, 3), P(s, 6.4, 10.4, -1), P(s, 6.4, 4, 3.4)
        m.bone(n[0], c, A); m.bone(n[1], n[0], B); m.bone(n[2], n[1], C)
        m.mirror_group('patte')
        d = [B[k] - A[k] for k in range(3)]
        F.poutre(m, n[0], [A[0], A[1] + 1.5, A[2]], d, 8, 6.4, 7.6, 'corps')
        for k in range(4):
            a = k * 1.4
            F.penne(m, n[0], [A[0] + s * 1.6 * math.cos(a), A[1] - 2, A[2] + 2.4 * math.sin(a)], [s * 0.25 * math.cos(a), -1, -0.35 + 0.3 * math.sin(a)], 8.4, 3.6, 'p1', 'p2')
        d = [C[k] - B[k] for k in range(3)]
        F.poutre(m, n[1], B, d, 8.6, 2.8, 3, 'patte')
        m.horn(n[1], [B[0] - s * 0.6, 6.4, 2.6], [-s * 0.2, 0.35, 1], 7, 2, 'acier', bend=(0, 0.35, 0), parts=3)
        m.cube(n[2], [C[0] - 1.8, 0.4, C[2] - 2.4], [3.6, 4, 4], 'patte')
        for a in (-0.6, 0, 0.6):
            f = F.poutre(m, n[2], [C[0] + a, 1.5, C[2] - 1.5], [a, -0.04, -1], 5.4, 1.9, 2, 'patte')
            m.horn(n[2], f, [a, 0.2, -1], 4, 1.8, 'corne', bend=(0, -0.45, 0), parts=2)
        f = F.poutre(m, n[2], [C[0], 1.5, C[2] + 1], [0, -0.05, 1], 3, 1.8, 1.8, 'patte')
        m.horn(n[2], f, [0, 0.1, 1], 3, 1.6, 'corne', bend=(0, -0.4, 0), parts=2)
        m.mirror_group(None)
    F.aile_peau(m, c, 'aile', (5, 25, -4), 0.5, [(18, 18, 40), (0, -10, -18), (0, -8, -10)], os_mat='p1', doigts=((8, 1.05), (36, 1.0), (64, 0.86), (92, 0.7)))

    # queue de serpent : vivante, dressee, avec sa propre tete
    segs = [(6, 0, -14), (6, 14, -26), (6, 34, -18), (6, 44, 6), (6, 30, 34), (6, 0, 58), (6, -30, 74), (5.4, -36, 92), (5, -22, 122), (4.4, -6, 160)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 20, 11, 1, segs, (0, 20, 11))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 6.6 - i * 0.3
        F.anneau(m, os, 20, za, zb, w, w * 0.95, cote='cote', tuiles=1, leve=10, pli=1.2, crete='corne' if i < 7 else None, haut=3.4)
    b, _, z, _ = fin
    # la tete de serpent regarde dans le sens de la queue : passe la verticale elle serait
    # a l'envers, donc on la construit vers -z et on la bascule d'un demi-tour (axe x) avec son os
    m.bone('serpent', b, [0, 20, z], [180, 0, 0])
    t2, _ = F.tete(m, 'serpent', 20, z + 1, 8, 6.4, 11, gueule=20, incl=0, crocs=2.8, nom='tetequeue', joue=14)

    # cou arque et camail dore
    cs = [(5, 0, 58), (5, 0, 70), (5, 0, 66), (4, 0, 40)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 25, -7, -1, cs, (0, 25, -7))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 9.6 - i * 0.8
        m.cube(os, [-w / 2, 25 - w / 2, zb - 1.4], [w, w, abs(za - zb) + 2.4], 'corps')
        for r in range(2):
            for j in range(9):
                a = 2 * math.pi * (j + 0.5 * r) / 9
                F.penne(m, os, [math.sin(a) * w * 0.42, 25 + math.cos(a) * w * 0.42, zb + r * 2.4], [math.sin(a) * 0.5, math.cos(a) * 0.5, 1], 10.5 - i * 0.6, 3.2,
                        'p2' if (j + r) % 2 else 'p1', 'p2', roulis=-math.degrees(a))
    b, _, z, _ = fin
    y = 25.4
    m.bone('tete', b, [0, y, z], [-38, 0, 0])
    t = 'tete'
    m.cube(t, [-3.6, y - 3, z - 7], [7.2, 7, 8], 'corps')
    m.cube(t, [-3, y - 2.4, z - 9], [6, 5.4, 3], 'chair')
    m.cube(t, [-2.6, y + 3.6, z - 8], [5.2, 1.4, 8], 'chair')
    # bec crochu
    m.horn(t, [0, y + 0.6, z - 8], [0, 0.02, -1], 8.4, 4.4, 'corne', bend=(0, -0.34, 0.06), parts=4)
    m.bone('tete_machoire', t, [0, y - 1.6, z - 6], [-10, 0, 0])
    m.horn('tete_machoire', [0, y - 2.2, z - 7.4], [0, -0.05, -1], 5.6, 3, 'corne', bend=(0, 0.1, 0), parts=3)
    m.cube('tete_machoire', [-1, y - 1.6, z - 11], [2, 0.6, 5], 'langue')
    # crete en lames, plus haute au milieu
    for k, (h, dz) in enumerate(((5, -8.4), (8, -6.4), (10, -4), (9.4, -1.4), (7, 1))):
        m.horn(t, [0, y + 4.2, z + dz], [0, 1, 0.12 + k * 0.17], h, 3, 'chair', bend=(0, 0, 0.12), parts=3)
    for s in (1, -1):
        m.mirror_group('coq')
        box(m, t, s, 2.9, y - 0.3, z - 7, 1.2, 3.2, 4, 'creux')
        box(m, t, s, 3.3, y + 0.3, z - 6.4, 1.2, 1.9, 2.6, 'oeil')
        box(m, t, s, 2.6, y + 2.2, z - 8, 2.4, 1.5, 6.4, 'chair', pivot=P(s, 3, y + 2.6, z - 4), rotation=[-14, 0, -s * 10])
        # barbillons et cornes de basilic
        m.horn(t, P(s, 1.8, y - 2.4, z - 8), [s * 0.2, -1, -0.05], 8, 3, 'chair', bend=(0, 0, 0.1), parts=3)
        m.horn(t, P(s, 3, y + 3, z - 1), [s * 0.5, 0.35, 1], 9, 2.2, 'corne', bend=(0, 0.16, 0), parts=3)
        for k in range(3):
            F.penne(m, t, P(s, 3.4, y + 2 - k * 2, z - 0.6), [s * 0.45, 0.2 - 0.3 * k, 1], 8, 2.8, 'p2', 'p1', roulis=s * 60)
        m.mirror_group(None)
    return m
