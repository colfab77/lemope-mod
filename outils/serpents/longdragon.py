"""Dragon long d'Orient : corps de carpe et de serpent qui ondule en l'air, ecailles d'azur nuit et ventre d'or,
criniere de flamme, bois de cerf, longues moustaches et perle dans la griffe."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragon_long'
PAL = {
    'dos': ('ecaille', (24, 74, 142), (10, 30, 78), (92, 176, 232)),
    'dos2': ('ecaille', (18, 54, 116), (8, 22, 62), (70, 146, 214)),
    'flanc': ('ecaille', (30, 92, 156), (12, 40, 92), (112, 198, 238)),
    'cote': ('ecaille', (40, 118, 176), (16, 52, 104), (150, 222, 244)),
    'ventre': ('ventre', (236, 184, 82), (158, 96, 32), (255, 230, 150)),
    'corne': ('corne', (214, 164, 74), (140, 92, 34), (255, 240, 190)),
    'or': ('metal', (238, 184, 64), (150, 94, 24), (255, 240, 166)),
    'crin': ('poil', (206, 44, 34), (128, 16, 26), (255, 128, 58)),
    'crin2': ('poil', (246, 130, 44), (188, 56, 26), (255, 214, 112)),
    'perle': ('lueur', (206, 240, 255), (120, 190, 250), (255, 255, 255)),
    'oeil': ('lueur', (255, 214, 70), (250, 140, 24), (255, 250, 190)),
    'creux': ('uni', (12, 16, 30)), 'bouche': ('uni', (150, 30, 40)), 'langue': ('uni', (220, 70, 80)),
    'dent': ('uni', (250, 244, 224)),
}
PAL.update(Q.SELLE)


def patte(m, parent, pre, y0, z, w, perle=False):
    """Petite patte repliee, serres ouvertes (deux cotes), meches de feu au coude."""
    for s in (1, -1):
        c = 'l' if s > 0 else 'r'
        A, B, C = P(s, w * 0.4, y0 - w * 0.2, z), P(s, w * 0.95, y0 - w * 0.75, z + 11), P(s, w * 0.95, y0 - w * 1.35, z - 3)
        n = ['%s%d_%s' % (pre, i, c) for i in (1, 2, 3)]
        m.bone(n[0], parent, A); m.bone(n[1], n[0], B); m.bone(n[2], n[1], C)
        m.mirror_group(pre)
        for os, p, q, e0, e1 in ((n[0], A, B, 9, 6.4), (n[1], B, C, 6.4, 5)):
            d = [q[k] - p[k] for k in range(3)]
            L = math.sqrt(sum(x * x for x in d))
            F.poutre(m, os, p, d, L * 0.6, e0 * 0.9, e0, 'flanc')
            F.poutre(m, os, [p[k] + d[k] * 0.45 for k in range(3)], d, L * 0.6, e1 * 0.9, e1, 'flanc')
            F.poutre(m, os, [p[0] + s * e0 * 0.4, p[1], p[2]], d, L * 0.8, 1.6, e1, 'cote')
        for k in range(4):
            F.touffe(m, n[1], P(s, w * 0.95, y0 - w * 0.75 + 2 - k * 1.6, z + 10), [s * 0.25, 0.5 - 0.35 * k, 1], 17 - k * 2, 5, 'crin', 'crin2')
        # serre : quatre doigts autour de la paume, et un pouce
        m.cube(n[2], [C[0] - 3.4, C[1] - 4.6, C[2] - 4], [6.8, 5.4, 7], 'flanc')
        for k in range(4):
            a = -0.8 + 0.53 * k
            f = F.poutre(m, n[2], [C[0] + a * 3, C[1] - 3, C[2] - 3], [a * 0.8, -0.35, -1], 6.4, 2.6, 2.6, 'cote')
            m.horn(n[2], f, [a * 0.5, -0.8, -1], 7, 2.6, 'corne', bend=(0, -0.4, 0.5), parts=3)
        m.horn(n[2], [C[0], C[1] - 3, C[2] + 3], [0, -0.8, 0.7], 7, 2.6, 'corne', bend=(0, -0.3, -0.4), parts=3)
        if perle and s > 0:
            for r in (0, 45):
                m.cube(n[2], [C[0] - 4, C[1] - 13, C[2] - 11], [8, 8, 8], 'perle', pivot=[C[0], C[1] - 9, C[2] - 7], rotation=[r, r, 0])
        m.mirror_group(None)


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    y0 = 52
    m.bone('corps', 'root', [0, y0, 0])
    # le corps monte et descend en grandes vagues, et serpente de cote
    N = 17
    segs = []
    for i in range(N):
        p = i / N * 2 * math.pi
        segs.append((13.5, 46 * math.sin(p * 1.25 + 0.2), 34 * math.sin(p * 1.6 + 3.5) - 2))
    larg = [20, 20.5, 21, 21, 21, 20.5, 20, 19.4, 18.6, 17.6, 16.4, 15, 13.6, 12, 10.4, 8.8, 7.4]
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', y0, 0, 1, segs, (0, y0, 0))
    m.bone('sans_selle', 'queue1', [0, y0, 6])
    for i, (os, za, zb, _, _) in enumerate(q):
        w = larg[i]
        F.anneau(m, os, y0, za, zb, w, w * 0.96, dos='dos' if i % 2 else 'dos2', cote='cote', tuiles=2, leve=11)
        # crete de feu tout le long du dos
        for k in range(3):
            z = za + 1 + k * 4.5
            F.touffe(m, 'sans_selle' if i == 0 else os, [0, y0 + w * 0.42, z], [0, 1, 0.95], 17 - i * 0.45, 4.6, 'crin', 'crin2', roulis=90, e=3)
        # filet d'or sous les flancs
        for s in (1, -1):
            m.mirror_group('or%d' % i)
            box(m, os, s, w * 0.44, y0 - w * 0.36, za, 1.8, 2.4, 13, 'or', rotation=[0, 0, 0], pivot=P(s, w * 0.44, y0 - w * 0.36, za))
            m.mirror_group(None)
    Q.selle(m, 'queue1', y0 + 10, 6, 14, 11.6, 14)
    patte(m, 'queue3', 'arrierebras', y0, 30, 21, perle=True)
    patte(m, 'queue11', 'patte', y0, 138, 17)
    b, _, z, _ = fin
    m.bone('panache', b, [0, y0, z])
    for s in (1, -1):
        m.mirror_group('panache')
        for k in range(5):
            F.touffe(m, 'panache', P(s, 1.2, y0 + 1 - k * 0.6, z - 2), [s * (0.08 + 0.24 * k), 0.36 - 0.17 * k, 1], 40 - k * 5, 8, 'crin', 'crin2', e=3)
        m.mirror_group(None)
    F.touffe(m, 'panache', [0, y0 + 2, z - 2], [0, 0.7, 1], 34, 8, 'crin', 'crin2', roulis=90, e=3)

    cs = [(13, 0, 20), (13, -8, 40), (12, -12, 54), (12, -6, 50), (11, 4, 32), (9, 6, 10)]
    k0, fin = F.chaine(m, 'corps', F.ID, 'cou', y0, 0, -1, cs, (0, y0, 0))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 20 - i * 0.7
        F.anneau(m, os, y0, za, zb, w, w * 0.96, dos='dos2' if i % 2 else 'dos', cote='cote', tuiles=2, leve=11)
        for k in range(3):
            F.touffe(m, os, [0, y0 + w * 0.42, zb + 1 + k * 4.4], [0, 1, 0.95], 18, 5, 'crin', 'crin2', roulis=90, e=3)
        # criniere qui s'epaissit vers la tete
        if i >= 3:
            for j in range(-4, 5):
                a = math.radians(j * 26)
                F.touffe(m, os, [math.sin(a) * w * 0.42, y0 + math.cos(a) * w * 0.42, zb + 4], [math.sin(a) * 0.75, math.cos(a) * 0.75, 1], 20 + i * 1.6 - abs(j), 7,
                         'crin2' if (j + i) % 3 == 0 else 'crin', 'crin2', roulis=-math.degrees(a), e=3.4)
    b, _, z, _ = fin
    y = y0 + 1
    t, g = F.tete(m, b, y, z + 2, 24, 21, 40, gueule=20, incl=-14, crocs=9, joue=10, nez=0.56, langue=True)
    # mufle de lion d'or, narines larges
    m.cube(t, [-6.6, y + 1.4, z - 40.5], [13.2, 5.4, 7], 'cote')
    m.cube(t, [-4, y + 6.4, z - 39], [8, 2.4, 5], 'or')
    for s in (1, -1):
        m.mirror_group('coiffe')
        # bois de cerf a trois andouillers
        m.horn(t, P(s, 6, y + 10, z - 9), [s * 0.5, 0.75, 1], 44, 5, 'corne', bend=(s * 0.02, 0.16, -0.1), parts=7)
        for (dx, dy, dz, d, L) in ((4, 8, 8, (0.5, 1, -0.5), 14), (8, 16, 15, (1, 0.6, 0.2), 13), (11, 26, 19, (0.1, 1, -0.7), 11)):
            m.horn(t, P(s, 6 + dx, y + 10 + dy, z - 9 + dz), [s * d[0], d[1], d[2]], L, 3, 'corne', parts=3)
        # oreilles, sourcils et favoris de feu
        Q.feuille(m, t, P(s, 10, y + 6, z - 8), [s * 1, 0.4, 0.8], 15, 7, 'cote', 'crin2', roulis=s * 20)
        for k in range(3):
            F.touffe(m, t, P(s, 9, y + 9.6, z - 20 + k * 3), [s * 0.6, 0.7, 0.8], 15 - k, 5, 'crin2', 'crin')
        for k in range(5):
            F.touffe(m, t, P(s, 11.6, y + 5 - k * 3.4, z - 7), [s * (0.85 - 0.05 * k), 0.35 - 0.24 * k, 1], 25 - k * 1.6, 7, 'crin2' if k % 2 else 'crin', 'crin2')
        # moustaches : longues, en onde
        p, d = P(s, 7, y + 1.6, z - 37), [s * 1, 0.1, -0.35]
        for k in range(8):
            p = F.poutre(m, t, p, d, 8.4, 2.3 - k * 0.2, 2.3 - k * 0.2, 'or', 0, 0.97)
            d = [s * (0.9 - 0.13 * k), 0.75 * math.sin(k * 0.9 + 0.4), -0.35 + 0.24 * k]
        F.touffe(m, g, P(s, 6, y - 8, z - 16), [s * 0.4, -1, 0.7], 16, 6, 'crin', 'crin2')
        F.touffe(m, g, P(s, 4, y - 8, z - 26), [s * 0.2, -1, 0.4], 14, 5, 'crin2', 'crin')
        m.mirror_group(None)
    F.touffe(m, g, [0, y - 8, z - 31], [0, -1, 0.2], 19, 6, 'crin', 'crin2')
    m.cube(t, [-2.4, y + 10.4, z - 16], [4.8, 3.6, 4.8], 'perle', pivot=[0, y + 11, z - 14], rotation=[0, 45, 0])
    return m
