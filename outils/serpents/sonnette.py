"""Serpent a sonnette d'Egypte : cobra-crotale geant, garde des tombeaux. Coiffe rayee or et lapis, collier ousekh,
disque solaire entre deux cornes de vipere, sonnette d'anneaux d'or au bout de la queue."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F

NOM = 'serpent_sonnette'
PAL = {
    'dos': ('ecaille', (196, 138, 52), (112, 66, 24), (246, 204, 104)),
    'dos2': ('ecaille', (34, 62, 138), (14, 26, 70), (76, 128, 214)),
    'flanc': ('ecaille', (150, 96, 42), (84, 48, 20), (206, 152, 76)),
    'ventre': ('ventre', (226, 200, 144), (148, 104, 58), (250, 234, 190)),
    'corne': ('corne', (46, 34, 34), (22, 16, 18), (226, 196, 140)),
    'or': ('metal', (232, 176, 52), (140, 86, 20), (255, 236, 150)),
    'lapis': ('plaque', (32, 66, 158), (218, 164, 50), (92, 146, 236)),
    'rubis': ('lueur', (214, 40, 34), (120, 14, 18), (255, 130, 90)),
    'soleil': ('lueur', (255, 150, 30), (222, 96, 16), (255, 222, 120)),
    'sonnette': ('metal', (214, 158, 60), (96, 54, 20), (255, 224, 140)),
    'oeil': ('lueur', (255, 190, 40), (255, 120, 20), (255, 240, 150)),
    'creux': ('uni', (26, 14, 14)), 'bouche': ('uni', (128, 28, 36)), 'langue': ('uni', (190, 30, 50)),
    'dent': ('uni', (246, 236, 210)),
}


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    r0 = 10.5
    m.bone('corps', 'root', [0, r0, 0])
    # queue : grandes ondulations au sol, le bout dresse pour faire sonner
    n = 13
    larg = [21, 21.5, 21.5, 21, 20, 19, 17.5, 16, 14, 12, 10, 8.4, 7, 6]
    ep = [w * 0.92 for w in larg]
    lac = [6, 34, 62, 72, 52, 14, -30, -62, -70, -46, -8, 26, 40]
    segs = F.au_sol([e * 0.53 for e in ep], [15] * 9 + [13] * 4, lac, r0)
    for i, up in ((11, 34), (12, 66)):
        segs[i] = (segs[i][0], segs[i][1], up)
    q, fin = F.chaine(m, 'corps', F.ID, 'queue', r0, 0, 1, segs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(q):
        F.anneau(m, os, r0, za, zb, larg[i + 1], ep[i + 1], dos='dos2' if i % 3 == 1 else 'dos', crete='corne' if i % 1 == 0 and i < 11 else None, haut=7 - i * 0.35, tuiles=2 if i < 9 else 1)
    # sonnette : anneaux d'or qui se resserrent, braises entre eux
    b, _, z, _ = fin
    m.bone('sonnette', b, [0, r0, z], [-14, 0, 0])
    for k in range(6):
        w = 10.5 - k * 1.1
        zz = z + k * 5
        m.cube('sonnette', [-w / 2, r0 - w * 0.36, zz], [w, w * 0.72, 3.4], 'sonnette')
        m.cube('sonnette', [-w * 0.36, r0 - w / 2, zz + 0.3], [w * 0.72, w, 2.8], 'sonnette')
        m.cube('sonnette', [-w * 0.27, r0 - w * 0.27, zz + 3], [w * 0.54, w * 0.54, 2.6], 'soleil')
    m.horn('sonnette', [0, r0, z + 29], [0, 0, 1], 9, 3.6, 'corne', parts=3)

    # cou dresse
    cs = [(13, 0, 14), (13, -8, 44), (13, -6, 72), (13, 0, 84), (13, 2, 86), (12, 2, 70), (10, 0, 44)]
    cl = [21, 20, 18.5, 17, 16, 15, 14]
    c, fin = F.chaine(m, 'corps', F.ID, 'cou', r0, 0, -1, cs, (0, r0, 0))
    for i, (os, za, zb, _, _) in enumerate(c):
        F.anneau(m, os, r0, za, zb, cl[i], cl[i] * 0.88, dos='dos2' if i % 3 == 1 else 'dos', crete='corne' if i < 5 else None, haut=7, tuiles=2)
        # coiffe : cotes rayees or et lapis, plates, en ailes de cobra
        env = {2: 10, 3: 24, 4: 31, 5: 27, 6: 16}.get(i)
        if env:
            a, bb = zb, za
            L = bb - a
            for s in (1, -1):
                m.mirror_group('coiffe%d' % i)
                nb = 3
                for k in range(nb):
                    zz = a + k * L / nb
                    e = env * (1 - 0.06 * abs(k - 1))
                    mt = 'or' if (k + i * nb) % 2 else 'lapis'
                    box(m, os, s, 4, r0 - 1.5, zz, e, 2.6, L / nb + 0.5, mt, pivot=P(s, 5, r0, zz), rotation=[0, s * -8, s * -16])
                    # pointe de chaque cote
                    box(m, os, s, 4 + e, r0 - 0.9, zz + 0.6, 4, 1.6, L / nb - 1, 'corne', pivot=P(s, 5, r0, zz), rotation=[0, s * -8, s * -16])
                m.mirror_group(None)
        if i == 2:
            # collier ousekh : deux rangs et un scarabee de rubis
            for s in (1, -1):
                m.mirror_group('collier')
                box(m, os, s, 0, r0 - 11, zb - 2, 12, 3, 5, 'or', pivot=P(s, 0, r0 - 9, zb), rotation=[0, 0, s * 22])
                box(m, os, s, 0, r0 - 10.4, zb + 3, 12, 2.6, 4, 'lapis', pivot=P(s, 0, r0 - 9, zb), rotation=[0, 0, s * 22])
                box(m, os, s, 9.4, r0 - 7, zb - 2, 2.6, 15, 6, 'or')
                m.mirror_group(None)
            m.cube(os, [-11, r0 + 7.5, zb - 2], [22, 3, 6], 'or')
            m.cube(os, [-2.6, r0 - 13.2, zb - 1.6], [5.2, 4, 5.2], 'rubis')
    b, _, z, _ = fin
    y = r0 + 1
    t, g = F.tete(m, b, y, z + 2, 23, 18, 30, gueule=26, incl=-50, crocs=11)
    # cornes de vipere et disque solaire
    for s in (1, -1):
        m.mirror_group('coiffure')
        m.horn(t, P(s, 6.5, y + 8, z - 11), [s * 0.75, 1, -0.05], 25, 4.4, 'corne', bend=(s * -0.24, 0.1, 0.02), parts=6)
        for k in range(3):
            m.horn(t, P(s, 10 + k, y + 3 - k * 3, z - 2 + k), [s * 1, 0.25 - k * 0.3, 1.1], 11 - k * 2, 3, 'corne', parts=3)
        # bandeau d'or au front
        box(m, t, s, 0, y + 8.6, z - 13, 8, 2.4, 3.4, 'or', pivot=P(s, 0, y + 9, z - 12), rotation=[0, s * -10, s * -10])
        # fard de l'oeil
        box(m, t, s, 9.3, y + 0.2, z - 15, 1, 1.4, 11, 'lapis', pivot=P(s, 9, y, z - 15), rotation=[8, s * 14, 0])
        m.mirror_group(None)
    zz, yc = z - 11, y + 20
    m.cube(t, [-7, yc - 4, zz - 1.4], [14, 8, 2.8], 'soleil')
    m.cube(t, [-4, yc - 7, zz - 1.4], [8, 14, 2.8], 'soleil')
    m.cube(t, [-6, yc - 6, zz - 1], [12, 12, 2], 'or')
    m.cube(t, [-1.6, y + 9, zz - 6], [3.2, 5, 7], 'or')
    m.horn(t, [0, y + 13, zz - 4], [0, 0.6, -1], 6, 2.8, 'or', parts=2)
    return m
