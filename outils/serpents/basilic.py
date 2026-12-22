"""Basilic, roi des serpents de l'Antiquite : enorme serpent noir-vert cuirasse de pierre, couronne de cornes et de bronze,
regard qui petrifie. Les plaques de son dos sont fendues et laissent passer la lueur du venin."""
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F

NOM = 'basilic'
PAL = {
    'dos': ('fissure', (104, 110, 104), (44, 50, 50), (170, 255, 70)),
    'dos2': ('pierre', (140, 142, 130), (66, 70, 68), (190, 190, 172)),
    'flanc': ('ecaille', (34, 66, 48), (14, 28, 26), (84, 132, 72)),
    'cote': ('ecaille', (58, 92, 54), (20, 40, 32), (134, 176, 86)),
    'ventre': ('ventre', (168, 162, 112), (84, 78, 50), (212, 208, 156)),
    'corne': ('corne', (52, 48, 46), (26, 24, 26), (222, 210, 176)),
    'bronze': ('metal', (92, 150, 122), (40, 80, 70), (214, 176, 92)),
    'or': ('metal', (214, 162, 62), (120, 76, 24), (255, 228, 140)),
    'venin': ('lueur', (140, 240, 40), (70, 160, 20), (226, 255, 130)),
    'oeil': ('lueur', (196, 255, 40), (130, 220, 20), (250, 255, 180)),
    'creux': ('uni', (12, 16, 14)), 'bouche': ('uni', (74, 96, 30)), 'langue': ('uni', (120, 40, 70)),
    'dent': ('uni', (238, 230, 196)),
}


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    larg = [32, 34, 35, 35, 33.5, 31.5, 29, 26, 23, 20, 17, 14, 11, 8.5]
    ep = [w * 0.84 for w in larg]
    r0 = ep[0] * 0.53
    m.bone('corps', 'root', [0, r0, 0])
    lac = [-14, -40, -66, -80, -62, -24, 22, 58, 78, 70, 40, 4, -30]
    segs = F.au_sol([e * 0.53 for e in ep], [18] * 10 + [16] * 3, lac, r0)
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', r0, 0, 1, segs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = larg[i + 1]
        F.anneau(m, os, r0, za, zb, w, ep[i + 1], dos='dos' if i % 2 else 'dos2', cote='cote', tuiles=2 if i < 8 else 1, leve=12)
        # crete de lames de pierre, hautes au milieu du dos ; piquants sur les flancs
        for k in range(2 if i < 9 else 1):
            m.horn(os, [0, r0 + ep[i + 1] * 0.44, za + 2 + k * 9], [0, 1, 0.7], 15 - i * 0.8 + (k % 2) * 3, 5.4 - i * 0.24, 'corne', bend=(0, -0.2, 0.25), parts=3)
        if i % 2 == 0 and i < 10:
            for s in (1, -1):
                m.mirror_group('pic%d' % i)
                m.horn(os, P(s, w * 0.44, r0 + 3, za + 7), [s * 1, 0.35, 0.8], 12 - i * 0.6, 4.4 - i * 0.2, 'corne', bend=(0, 0.1, 0.15), parts=3)
                m.mirror_group(None)
    b, _, z, _ = fin
    # masse de pierre au bout de la queue
    m.bone('masse', b, [0, r0, z], [-16, 0, 0])
    m.cube('masse', [-5.5, r0 - 4.5, z - 1], [11, 9, 13], 'dos')
    m.cube('masse', [-4, r0 - 5.6, z + 1], [8, 11.2, 9], 'dos2')
    for s in (1, -1):
        m.mirror_group('masse')
        for k in range(2):
            m.horn('masse', P(s, 4.5, r0, z + 2 + k * 6), [s, 0.2, 0.45], 10 - k * 2, 3.6, 'corne', parts=3)
        m.mirror_group(None)
    m.horn('masse', [0, r0, z + 11], [0, 0.1, 1], 10, 4, 'corne', parts=3)

    cs = [(16, 6, 14), (16, 12, 42), (15, 8, 66), (15, 0, 74), (14, -2, 60), (13, 0, 28)]
    cl = [33, 32, 30.5, 29, 27.5, 26]
    c, fin = F.chaine(m, 'corps', F.ID, 'cou', r0, 0, -1, cs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(c):
        w, h = cl[i], cl[i] * 0.84
        F.anneau(m, os, r0, za, zb, w, h, dos='dos' if i % 2 else 'dos2', cote='cote', tuiles=2, leve=12)
        for k in range(2):
            m.horn(os, [0, r0 + h * 0.44, zb + 2 + k * 8], [0, 1, 0.7], 16 + (k % 2) * 3, 5.4, 'corne', bend=(0, -0.2, 0.25), parts=3)
        for s in (1, -1):
            # sacs a venin luisants sous la gorge, cotes de pierre sur le cou
            m.mirror_group('cou%d' % i)
            if i >= 2:
                box(m, os, s, w * 0.29, r0 - h * 0.5, zb + 3, w * 0.12, h * 0.16, 7, 'venin')
                m.horn(os, P(s, w * 0.44, r0 + 2, zb + 6), [s * 1, 0.1, 0.7], 10 + i * 2, 4.4, 'corne', bend=(0, 0.12, 0.2), parts=3)
            m.mirror_group(None)
    b, _, z, _ = fin
    y = r0 + 1
    t, g = F.tete(m, b, y, z + 3, 34, 27, 42, dos='dos2', flanc='flanc', gueule=30, incl=-37, crocs=16, joue=13, nez=0.5)
    # couronne : bandeau de bronze, cabochons de venin, neuf cornes en eventail
    m.cube(t, [-13.5, y + 11, z - 16], [27, 4.4, 5], 'bronze')
    m.cube(t, [-14.4, y + 14.6, z - 16.6], [28.8, 1.6, 6.2], 'or')
    m.cube(t, [-3, y + 10.6, z - 17.6], [6, 6, 3], 'or')
    m.cube(t, [-1.8, y + 11.8, z - 18.4], [3.6, 3.6, 2], 'venin')
    m.horn(t, [0, y + 14, z - 13], [0, 1, 0.12], 25, 6, 'corne', bend=(0, 0, 0.14), parts=5)
    for s in (1, -1):
        m.mirror_group('couronne')
        for k, (x, dx, L, e) in enumerate(((5.5, 0.22, 21, 5), (10, 0.5, 19, 4.6), (13, 0.85, 17, 4.2))):
            m.horn(t, P(s, x, y + 14 - k * 1.2, z - 13 + k), [s * dx, 1, 0.2], L, e, 'corne', bend=(s * -0.05, 0.02, 0.14), parts=4)
        for x in (7, 11):
            box(m, t, s, x - 1.2, y + 11.8, z - 16.8, 2.4, 2.6, 1.6, 'venin')
        # grandes cornes de joue, vers l'arriere, et piquants de machoire
        m.horn(t, P(s, 15, y + 3, z - 6), [s * 0.8, 0.15, 1], 30, 7, 'corne', bend=(s * -0.1, 0.16, 0.05), parts=6)
        m.horn(t, P(s, 14, y - 2, z - 4), [s * 0.7, -0.3, 1], 18, 5, 'corne', bend=(s * -0.08, 0.1, 0.05), parts=4)
        for k in range(3):
            m.horn(g, P(s, 13 - k * 1.8, y - 9, z - 8 - k * 9), [s * 0.8, -0.7, 0.5], 10 - k * 2, 3.8, 'corne', parts=3)
        # filets de venin
        box(m, t, s, 6, y - 22, z - 36, 1, 5, 1, 'venin')
        m.mirror_group(None)
    for k in range(3):
        m.horn(t, [0, y + 10 - k * 1.7, z - 26 - k * 5], [0, 1, 0.5], 8 - k * 1.6, 3.6, 'corne', parts=2)
    m.cube(g, [-6, y - 5.8, z - 24], [12, 1.4, 14], 'venin')
    return m
