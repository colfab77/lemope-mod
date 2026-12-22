"""Dragon de lumiere : grand fauve de porcelaine blanche et d'or, a quatre pattes, ailes de plumes dorees
et aureole de lances solaires derriere la tete."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragon_lumiere'
PAL = {
    'dos': ('plaque', (244, 240, 228), (214, 168, 70), (255, 255, 250)),
    'flanc': ('ecaille', (226, 220, 208), (166, 152, 140), (255, 252, 240)),
    'cote': ('plaque', (232, 226, 214), (190, 146, 62), (255, 255, 250)),
    'ventre': ('ventre', (232, 190, 96), (156, 106, 38), (255, 232, 160)),
    'corne': ('corne', (206, 154, 52), (134, 88, 26), (255, 242, 190)),
    'or': ('metal', (238, 186, 66), (150, 98, 26), (255, 242, 170)),
    'lum': ('lueur', (255, 214, 110), (244, 170, 50), (255, 248, 210)),
    'p1': ('plume', (248, 244, 234), (206, 190, 164), (255, 255, 255)),
    'p2': ('plume', (246, 200, 88), (190, 130, 38), (255, 240, 170)),
    'p3': ('plume', (118, 190, 226), (62, 120, 176), (210, 244, 255)),
    'oeil': ('lueur', (90, 214, 255), (30, 140, 230), (236, 252, 255)),
    'creux': ('uni', (54, 42, 44)), 'bouche': ('uni', (168, 74, 74)), 'langue': ('uni', (222, 124, 120)),
    'dent': ('uni', (255, 252, 240)),
}


def build():
    mat.palette(dict(PAL, **Q.SELLE))
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 56, 0])
    c = 'corps'
    # poitrail de lion, taille fine
    Q.torse(m, c, [(-24, -8, 57, 29, 32), (-8, 8, 57, 25, 27), (8, 22, 57, 21.5, 22), (22, 36, 56, 24, 25)], cote='cote', leve=9)
    # epines du dos la ou se pose la selle : dans un os a part, absent du modele selle
    m.bone('sans_selle', c, [0, 72, 0])
    for k in range(6):
        m.horn('sans_selle' if k in (1, 2, 3) else c, [0, 73 - abs(k - 1) * 0.9, -20 + k * 9], [0, 1, 0.9], 13 - k * 0.6, 3.8, 'corne', bend=(0, -0.15, 0.2), parts=3)
    # plastron : trois pointes d'or et un coeur de lumiere
    m.cube(c, [-9, 44, -28], [18, 17, 6], 'dos')
    m.cube(c, [-4.4, 50, -30.5], [8.8, 8.8, 4], 'or')
    m.cube(c, [-3, 51.4, -31.6], [6, 6, 3], 'lum')
    m.horn(c, [0, 47, -27], [0, -1, -0.1], 14, 6, 'or', parts=3)
    for s in (1, -1):
        m.mirror_group('armure')
        for k in range(3):
            box(m, c, s, 11 + k * 0.5, 47 + k * 6, -25, 7.5, 5, 17, 'dos' if k != 1 else 'or', pivot=P(s, 13, 50 + k * 6, -24), rotation=[0, s * 12, -s * (10 + k * 8)])
        m.horn(c, P(s, 16, 66, -20), [s * 0.9, 0.7, 0.7], 18, 5, 'corne', bend=(s * -0.1, 0.12, 0), parts=4)
        box(m, c, s, 10, 50, 22, 5, 14, 15, 'dos', pivot=P(s, 12, 56, 28), rotation=[6, 0, -s * 12])
        m.mirror_group(None)
    Q.patte(m, c, 'avant', [(12, 52, -17), (16, 32, -8), (15, 13, -16)], (15, 10.5, 8), plaque='dos', pied=(13, 13), griffes=9, eperon=13, e_griffe=3)
    Q.patte(m, c, 'arriere', [(11, 54, 29), (15, 34, 17), (14, 17, 36)], (18, 11, 7.6), plaque='dos', pied=(12.5, 13), griffes=8, eperon=9, e_griffe=3)
    F.aile(m, c, 'aile', (10, 69, -14), 1.12, [('p1', 'p2'), ('p1', 'p3'), ('p2', 'p1')], [(26, 16, 52), (0, -12, -18), (0, -10, -14)], os_mat='or')

    Q.selle(m, c, 72, 3, 14, 13.5, 20)

    # queue fine de felin, bout en soleil
    segs = [(12, 0, -16), (12, -6, -34), (12, -16, -44), (12, -28, -34), (12, -36, -10), (12, -34, 16), (11, -26, 38), (11, -14, 54)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 57, 34, 1, segs, (0, 57, 34))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 16 - i * 1.35
        F.anneau(m, os, 57, za, zb, w, w * 0.95, cote='cote', tuiles=2, leve=9, crete='corne', haut=9 - i * 0.6)
    b, _, z, _ = fin
    m.bone('panache', b, [0, 57, z])
    m.cube('panache', [-4.4, 52.6, z - 2], [8.8, 8.8, 4], 'or')
    m.horn('panache', [0, 57, z], [0, 0, 1], 24, 5, 'lum', parts=4)
    for s in (1, -1):
        m.mirror_group('panache')
        for k in range(4):
            F.penne(m, 'panache', P(s, 2, 57, z), [s * (0.3 + 0.32 * k), 0.12 - 0.05 * k, 1], 33 - k * 5, 6, 'p1' if k % 2 == 0 else 'p2', 'p2' if k % 2 == 0 else 'p3')
        m.mirror_group(None)

    cs = [(11, 0, 40), (11, 0, 54), (11, 0, 58), (10, 0, 48), (9, 0, 26)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 60, -20, -1, cs, (0, 60, -20))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 21 - i * 1.5
        F.anneau(m, os, 60, za, zb, w, w * 0.96, cote='cote', tuiles=2, leve=10)
        # criniere de plumes, comme un lion
        for k in range(2):
            for j in range(-3, 4):
                a = math.radians(j * 30)
                F.penne(m, os, [math.sin(a) * w * 0.4, 60 + math.cos(a) * w * 0.4, zb + 2 + k * 5], [math.sin(a) * 0.6, math.cos(a) * 0.6, 1], 18 - abs(j), 6.2,
                        'p1' if (j + k) % 2 else 'p2', 'p2' if (j + k) % 2 else 'p1', roulis=-math.degrees(a), bout=0.25)
    b, _, z, _ = fin
    y = 61
    t, g = F.tete(m, b, y, z + 2, 21, 18, 34, gueule=14, incl=-32, crocs=6, joue=8, nez=0.44, langue=False)
    for s in (1, -1):
        m.mirror_group('coiffe')
        m.horn(t, P(s, 6, y + 8, z - 7), [s * 0.45, 0.6, 1], 38, 5.4, 'corne', bend=(s * 0.02, 0.17, -0.09), parts=7)
        m.horn(t, P(s, 9, y + 3, z - 5), [s * 0.8, 0.1, 1], 22, 4.4, 'corne', bend=(s * -0.05, 0.16, 0), parts=5)
        m.horn(t, P(s, 9, y - 2, z - 6), [s * 0.7, -0.3, 1], 15, 3.8, 'corne', bend=(0, 0.1, 0), parts=4)
        box(m, t, s, 8.6, y - 3, z - 13, 2.2, 7, 12, 'or', pivot=P(s, 9, y, z - 13), rotation=[0, s * 8, 0])
        m.horn(g, P(s, 5, y - 6, z - 18), [s * 0.4, -0.7, 0.8], 9, 3, 'corne', parts=3)
        m.mirror_group(None)
    m.cube(t, [-3, y + 7.6, z - 27], [6, 2.4, 20], 'or', pivot=[0, y + 8, z - 10], rotation=[-9, 0, 0])
    m.cube(t, [-1.9, y + 9.4, z - 14], [3.8, 2.6, 3.8], 'lum', pivot=[0, y + 10, z - 12], rotation=[0, 45, 0])
    # aureole : anneau d'or et lances de lumiere, sur son propre os (il pourra tourner)
    cy, cz = y + 9, z + 11
    m.bone('aureole', t, [0, cy, cz], [18, 0, 0])
    N, R = 16, 23
    for i in range(N):
        a = 2 * math.pi * i / N
        x0, y1 = math.sin(a) * R, cy + math.cos(a) * R
        a2 = 2 * math.pi * (i + 1) / N
        d = [math.sin(a2) * R - x0, cy + math.cos(a2) * R - y1, 0]
        F.poutre(m, 'aureole', [x0, y1, cz], d, math.hypot(d[0], d[1]) + 0.8, 3, 3, 'or')
        if i % 2 == 0:
            m.horn('aureole', [x0, y1, cz], [math.sin(a), math.cos(a), 0], 15 if i % 4 == 0 else 10, 3.6, 'lum' if i % 4 == 0 else 'or', parts=3)
    return m
