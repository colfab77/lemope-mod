"""Cocatrix : le coq-serpent des bestiaires. Buste et tete de coq de combat, ailes de chauve-souris, queue de serpent
a crochets, ergots d'acier. Silhouette de coq de combat : haut sur pattes, buste etroit, long cou. Taille du Dromaxe."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'cocatrix'
# un peu plus petit que le joueur : le modele garde ses details et le rendu en jeu le reduit d'autant (0,44)
ECHELLE = 2.27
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
    m.bone('corps', 'root', [0, 27, 1])
    c = 'corps'
    # buste de coq de combat : poitrail releve, reins fuyants
    for (o, t, r) in (((-3.8, 22.4, -8), (7.6, 9, 11), 28), ((-4.6, 24.4, -6.4), (9.2, 5.6, 9.6), 28), ((-3.5, 23.4, 1), (7, 6.6, 8), 12), ((-2.7, 24, 7.4), (5.4, 5, 5), 4)):
        m.cube(c, list(o), list(t), 'corps', pivot=[0, 27, 0], rotation=[r, 0, 0])
    for s in (1, -1):
        m.mirror_group('plumage')
        for i in range(4):
            for j in range(3):
                F.penne(m, c, P(s, 3.5 + 0.6 * (j == 1), 30 - j * 2.6 - i * 0.5, -7 + i * 3.9), [s * 0.2, -0.3, 1], 7.4, 3, 'p1' if (i + j) % 2 else 'corps', 'p2', roulis=s * 60)
        # faucilles : plumes noires qui couvrent le depart de la queue
        for k in range(4):
            F.penne(m, c, P(s, 1.4 + k * 0.6, 29 - k * 1.2, 9), [s * (0.16 + 0.2 * k), 0.9 - 0.32 * k, 1], 19 - k * 2.4, 2.8, 'p3', 'p2' if k == 1 else 'p3')
        m.mirror_group(None)
    for k in range(5):
        F.penne(m, c, [(k - 2) * 1.6, 25.4 - abs(k - 2) * 0.4, -7.4], [(k - 2) * 0.12, -1, 0.75], 7, 2.6, 'p2' if k % 2 else 'p1', 'p1')

    # pattes de rapace : cuisse emplumee, tarse ecailleux, ergot d'acier
    for s in (1, -1):
        e = 'l' if s > 0 else 'r'
        n = ['patte%d_%s' % (i, e) for i in (1, 2, 3)]
        A, B, C = P(s, 3.6, 25, 3), P(s, 5, 15.6, -2.4), P(s, 5.2, 3.6, 3)
        m.bone(n[0], c, A); m.bone(n[1], n[0], B); m.bone(n[2], n[1], C)
        m.mirror_group('patte')
        d = [B[k] - A[k] for k in range(3)]
        F.poutre(m, n[0], [A[0], A[1] + 1.5, A[2]], d, 10, 4.2, 5.6, 'corps')
        for k in range(4):
            a = k * 1.4
            F.penne(m, n[0], [A[0] + s * 1.3 * math.cos(a), A[1] - 2, A[2] - 0.6 + 1.8 * math.sin(a)], [s * 0.12 * math.cos(a), -1, -0.5 + 0.2 * math.sin(a)], 8.4, 2.6, 'p1', 'p2')
        d = [C[k] - B[k] for k in range(3)]
        F.poutre(m, n[1], B, d, 13.6, 2.1, 2.3, 'patte')
        m.horn(n[1], [B[0] - s * 0.4, 8, 1.8], [-s * 0.16, 0.4, 1], 8, 1.7, 'acier', bend=(0, 0.35, 0), parts=3)
        m.cube(n[2], [C[0] - 1.3, 0.4, C[2] - 1.8], [2.6, 3.4, 3], 'patte')
        for a in (-0.6, 0, 0.6):
            f = F.poutre(m, n[2], [C[0] + a, 1.5, C[2] - 1.5], [a, -0.04, -1], 5, 1.4, 1.5, 'patte')
            m.horn(n[2], f, [a, 0.2, -1], 3.6, 1.4, 'corne', bend=(0, -0.45, 0), parts=2)
        f = F.poutre(m, n[2], [C[0], 1.5, C[2] + 1], [0, -0.05, 1], 3, 1.8, 1.8, 'patte')
        m.horn(n[2], f, [0, 0.1, 1], 3, 1.6, 'corne', bend=(0, -0.4, 0), parts=2)
        m.mirror_group(None)
    F.aile_peau(m, c, 'aile', (3.4, 30.4, -4), 0.5, [(18, 18, 40), (0, -10, -18), (0, -8, -10)], os_mat='p1', doigts=((8, 1.05), (36, 1.0), (64, 0.86), (92, 0.7)))

    # queue de serpent : vivante, dressee, avec sa propre tete
    segs = [(6, 0, -14), (6, 14, -26), (6, 34, -18), (6, 44, 6), (6, 30, 34), (6, 0, 58), (6, -30, 74), (5.4, -36, 92), (5, -22, 122), (4.4, -6, 160)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 26, 11, 1, segs, (0, 26, 11))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 4.9 - i * 0.2
        F.anneau(m, os, 26, za, zb, w, w * 0.95, cote='cote', tuiles=1, leve=10, pli=1.2, crete='corne' if i < 7 else None, haut=2.8)
    b, _, z, _ = fin
    # la tete de serpent regarde dans le sens de la queue : passe la verticale elle serait
    # a l'envers, donc on la construit vers -z et on la bascule d'un demi-tour (axe x) avec son os
    m.bone('serpent', b, [0, 26, z], [180, 0, 0])
    t2, _ = F.tete(m, 'serpent', 26, z + 1, 6.2, 5, 9.4, gueule=20, incl=0, crocs=2.4, nom='tetequeue', joue=14)

    # cou arque et camail dore
    cs = [(5, 0, 44), (5.4, 0, 62), (5.4, 0, 72), (5, 0, 66), (4, 0, 34)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 30, -6, -1, cs, (0, 30, -6))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 6.8 - i * 0.62
        m.cube(os, [-w / 2, 30 - w / 2, zb - 1.4], [w, w, abs(za - zb) + 2.4], 'corps')
        for r in range(2):
            for j in range(7):
                a = 2 * math.pi * (j + 0.5 * r) / 7
                F.penne(m, os, [math.sin(a) * w * 0.42, 30 + math.cos(a) * w * 0.42, zb + r * 2.4], [math.sin(a) * 0.3, math.cos(a) * 0.3, 1], 9.6 - i * 0.7, 2.6,
                        'p2' if (j + r) % 2 else 'p1', 'p2', roulis=-math.degrees(a))
    b, _, z, _ = fin
    y = 30.4
    m.bone('tete', b, [0, y, z], [-38, 0, 0])
    t = 'tete'
    m.cube(t, [-2.8, y - 2.6, z - 7], [5.6, 6, 7.4], 'corps')
    m.cube(t, [-2.3, y - 2, z - 9], [4.6, 4.6, 3], 'chair')
    m.cube(t, [-1.9, y + 3, z - 8], [3.8, 1.2, 7.4], 'chair')
    # bec crochu
    m.horn(t, [0, y + 0.6, z - 8], [0, 0.02, -1], 8.6, 3.5, 'corne', bend=(0, -0.34, 0.06), parts=4)
    m.bone('tete_machoire', t, [0, y - 1.6, z - 6], [-10, 0, 0])
    m.horn('tete_machoire', [0, y - 2.2, z - 7.4], [0, -0.05, -1], 5.6, 2.4, 'corne', bend=(0, 0.1, 0), parts=3)
    m.cube('tete_machoire', [-1, y - 1.6, z - 11], [2, 0.6, 5], 'langue')
    # crete en lames, plus haute au milieu
    for k, (h, dz) in enumerate(((4, -8.4), (6.4, -6.6), (8.4, -4.4), (8, -2), (6, 0.2))):
        m.horn(t, [0, y + 3.6, z + dz], [0, 1, 0.3 + k * 0.22], h, 2.2, 'chair', bend=(0, 0, 0.12), parts=3)
    for s in (1, -1):
        m.mirror_group('coq')
        box(m, t, s, 2.1, y - 0.3, z - 7, 1.2, 2.8, 3.6, 'creux')
        box(m, t, s, 2.5, y + 0.3, z - 6.4, 1.2, 1.5, 2.4, 'oeil')
        box(m, t, s, 1.8, y + 1.7, z - 8, 2.2, 1.3, 6.2, 'chair', pivot=P(s, 2.2, y + 2, z - 4), rotation=[-14, 0, -s * 10])
        # barbillons et cornes de basilic
        m.horn(t, P(s, 1.3, y - 2, z - 7.4), [s * 0.14, -1, 0.1], 6, 2.1, 'chair', bend=(0, 0, 0.1), parts=3)
        m.horn(t, P(s, 2.3, y + 2.6, z - 1), [s * 0.4, 0.3, 1], 9, 1.8, 'corne', bend=(0, 0.16, 0), parts=3)
        for k in range(3):
            F.penne(m, t, P(s, 2.6, y + 1.6 - k * 1.7, z - 0.6), [s * 0.3, 0.2 - 0.3 * k, 1], 7, 2.3, 'p2', 'p1', roulis=s * 60)
        m.mirror_group(None)
    return m
