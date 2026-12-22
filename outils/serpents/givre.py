"""Serpent des glaces : grand serpent blanc a criniere de fourrure et a plumes, bois de glace sur la tete.
Deux versions : plumes blanches et bleues, ou plumes rouges."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F

NOM = 'serpent_glace'
PAL = {
    'dos': ('ecaille', (176, 206, 232), (92, 130, 176), (240, 250, 255)),
    'flanc': ('ecaille', (206, 222, 238), (128, 156, 192), (250, 253, 255)),
    'cote': ('plaque', (120, 176, 220), (58, 96, 156), (214, 242, 255)),
    'ventre': ('ventre', (150, 180, 214), (84, 112, 160), (206, 228, 246)),
    'poil': ('poil', (236, 240, 246), (182, 198, 222), (255, 255, 255)),
    'poil2': ('poil', (172, 192, 220), (118, 144, 184), (216, 230, 246)),
    'p1': ('plume', (238, 244, 252), (172, 196, 228), (255, 255, 255)),
    'p1b': ('plume', (64, 136, 214), (30, 76, 150), (150, 210, 255)),
    'p2': ('plume', (120, 184, 232), (62, 116, 184), (206, 240, 255)),
    'p2b': ('plume', (28, 54, 116), (14, 28, 70), (80, 130, 206)),
    'glace': ('cristal', (92, 196, 244), (40, 110, 190), (216, 250, 255)),
    'corne': ('corne', (70, 104, 150), (36, 58, 100), (226, 246, 255)),
    'argent': ('metal', (188, 200, 216), (96, 112, 140), (250, 253, 255)),
    'oeil': ('lueur', (90, 220, 255), (40, 150, 230), (226, 252, 255)),
    'creux': ('uni', (22, 32, 56)), 'bouche': ('uni', (62, 60, 116)), 'langue': ('uni', (92, 130, 214)),
    'dent': ('uni', (250, 252, 255)),
}
ROUGE = {
    'p1': ('plume', (206, 28, 38), (124, 10, 28), (255, 96, 80)),
    'p1b': ('plume', (54, 12, 26), (26, 6, 16), (120, 26, 40)),
    'p2': ('plume', (240, 80, 52), (164, 28, 30), (255, 170, 110)),
    'p2b': ('plume', (150, 14, 34), (84, 6, 24), (226, 60, 60)),
    'oeil': ('lueur', (255, 70, 60), (190, 24, 30), (255, 200, 170)),
    'cote': ('plaque', (128, 146, 178), (74, 40, 60), (222, 234, 250)),
}


def build(variante=None):
    pal = dict(PAL)
    if variante == 'rouge':
        pal.update(ROUGE)
    mat.palette(pal)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    larg = [20, 21, 21.5, 21, 20, 19, 17.6, 16, 14.4, 12.6, 10.8, 9, 7.4]
    ep = [w * 0.94 for w in larg]
    r0 = ep[0] * 0.53
    m.bone('corps', 'root', [0, r0, 0])
    lac = [10, 38, 64, 66, 36, -8, -46, -68, -56, -20, 18, 34]
    segs = F.au_sol([e * 0.53 for e in ep], [15] * 9 + [13] * 3, lac, r0)
    for i, up in ((9, 14), (10, 34), (11, 48)):
        segs[i] = (segs[i][0], segs[i][1], up)
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', r0, 0, 1, segs, (0, r0, 0))

    def fourrure(os, za, w, h, k, dense):
        """Echine de fourrure : deux touffes dressees, quatre couchees."""
        for s in (1, -1):
            m.mirror_group('f_%s_%d' % (os, k))
            F.touffe(m, os, P(s, w * 0.12, r0 + h * 0.42, za), [s * 0.4, 0.85, 1], 13 * dense, 6.4 * dense, 'poil', 'poil2', roulis=s * 20)
            F.touffe(m, os, P(s, w * 0.36, r0 + h * 0.3, za + 2), [s * 0.85, 0.4, 1.1], 11 * dense, 5.6 * dense, 'poil', 'poil2', roulis=s * 55)
            m.mirror_group(None)
    for i, (os, za, zb, _, _) in enumerate(q):
        w, h = larg[i + 1], ep[i + 1]
        F.anneau(m, os, r0, za, zb, w, h, cote='cote', tuiles=2 if i < 9 else 1)
        dense = w / 20
        for k in range(2):
            fourrure(os, za + 1 + k * 7, w, h, k, dense)
        # eventails de plumes par paires, comme des nageoires
        if i in (1, 5, 8):
            for s in (1, -1):
                m.mirror_group('ev%d' % i)
                for k in range(5):
                    a = math.radians(26 + k * 19)
                    F.penne(m, os, P(s, w * 0.44, r0 + 2 - k * 0.5, za + 9 - k * 1.3), [s * math.sin(a), 0.42 - 0.08 * k, math.cos(a)], (30 - abs(k - 1.5) * 3) * dense, 6 * dense,
                            *(('p1', 'p1b') if k % 2 == 0 else ('p2', 'p2b')), roulis=s * 18)
                m.mirror_group(None)
        elif i % 2 == 0 and i < 10:
            for s in (1, -1):
                m.mirror_group('gl%d' % i)
                m.horn(os, P(s, w * 0.42, r0 + 3, za + 6), [s, 0.5, 0.7], 10 * dense, 3.6 * dense, 'glace', parts=3)
                m.mirror_group(None)
    # queue : panache de plumes et pointe de glace
    b, _, z, _ = fin
    m.bone('panache', b, [0, r0, z], [0, 0, 0])
    m.cube('panache', [-4.4, r0 - 4.4, z - 2], [8.8, 8.8, 4], 'argent')
    m.horn('panache', [0, r0, z + 1], [0, 0, 1], 26, 5, 'glace', parts=5)
    for s in (1, -1):
        m.mirror_group('panache')
        for k in range(4):
            F.penne(m, 'panache', P(s, 2, r0 + 1.4 - k, z), [s * (0.28 + 0.3 * k), 0.35 - 0.22 * k, 1], 40 - k * 6, 6.2, *(('p1', 'p1b') if k % 2 == 0 else ('p2', 'p2b')), roulis=s * 15)
        F.touffe(m, 'panache', P(s, 2, r0 + 3, z), [s * 0.5, 0.9, 0.8], 13, 6, 'poil', 'poil2')
        m.mirror_group(None)

    cs = [(13, 0, 16), (13, 8, 46), (13, 8, 70), (13, 0, 76), (12, -4, 62), (11, 0, 32)]
    cl = [20.5, 20, 19, 18, 17, 16]
    c, fin = F.chaine(m, 'corps', F.ID, 'cou', r0, 0, -1, cs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(c):
        w, h = cl[i], cl[i] * 0.94
        F.anneau(m, os, r0, za, zb, w, h, cote='cote', tuiles=2)
        if i < 2:
            for k in range(2):
                fourrure(os, zb + 1 + k * 6, w, h, k, 1.05)
        else:
            # criniere : couronnes de touffes tout autour, de plus en plus fournies vers la tete
            for k in range(2):
                n = 9
                for j in range(n):
                    a = math.radians((j + 0.5 * (k % 2)) * 360 / n)
                    dedans = abs(math.sin(a / 2))   # plus longue sur le dos, plus courte sous la gorge
                    F.touffe(m, os, [math.sin(a) * w * 0.42, r0 + math.cos(a) * h * 0.42, zb + 2 + k * 6],
                             [math.sin(a) * 0.62, math.cos(a) * 0.62, 1], 20 - 6 * dedans, 8.4, 'poil', 'poil2' if (j + k) % 2 else 'poil', roulis=-math.degrees(a), e=3.6)
    # pectoral de glace
    m.cube('cou2', [-6, r0 - 12, -23], [12, 3, 9], 'argent')
    m.cube('cou2', [-3.4, r0 - 13.4, -21.4], [6.8, 3, 6], 'glace')
    b, _, z, _ = fin
    y = r0 + 1
    t, g = F.tete(m, b, y, z + 2, 22, 18, 34, gueule=20, incl=-36, crocs=9, joue=10, nez=0.5)
    for s in (1, -1):
        m.mirror_group('coiffure')
        # bois de glace a trois branches
        bout = [0, 0, 0]
        m.horn(t, P(s, 5.6, y + 8, z - 10), [s * 0.5, 1, 0.55], 32, 5, 'glace', bend=(s * 0.1, 0.02, 0.04), parts=6)
        m.horn(t, P(s, 8.6, y + 16, z - 5), [s * 0.7, 0.8, -0.8], 14, 3.6, 'glace', bend=(0, 0.2, 0), parts=3)
        m.horn(t, P(s, 12.6, y + 24, z), [s * 1, 0.4, 0.5], 12, 3.2, 'glace', bend=(0, 0.2, 0), parts=3)
        # oreilles de plumes et favoris de fourrure
        for k in range(4):
            F.penne(m, t, P(s, 9.5, y + 5 - k * 2.2, z - 6), [s * (0.7 + 0.12 * k), 0.75 - 0.42 * k, 1], 32 - k * 4, 5.6, *(('p1', 'p1b') if k % 2 == 0 else ('p2', 'p2b')), roulis=s * (30 + 15 * k))
        for k in range(4):
            F.touffe(m, t, P(s, 9.6, y + 2 - k * 2, z - 13 + k * 3), [s * 0.6, -0.12 - 0.12 * k, 1], 15, 7, 'poil', 'poil2', roulis=s * 70)
        F.touffe(m, g, P(s, 5, y - 7, z - 14), [s * 0.4, -0.8, 0.8], 13, 6, 'poil', 'poil2')
        # sourcils de fourrure
        F.touffe(m, t, P(s, 7, y + 8, z - 21), [s * 0.45, 0.5, 1], 13, 5, 'poil', roulis=s * 10)
        m.mirror_group(None)
    F.touffe(m, t, [0, y + 8, z - 18], [0, 0.5, 1], 20, 8, 'poil', 'poil2')
    F.touffe(m, g, [0, y - 7, z - 22], [0, -0.9, 0.6], 15, 6, 'poil', 'poil2')
    m.cube(t, [-2.4, y + 7.6, z - 20], [4.8, 3, 4.8], 'glace', pivot=[0, y + 8, z - 18], rotation=[-9, 45, 0])
    return m
