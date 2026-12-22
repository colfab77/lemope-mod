"""Tarasque : la bete de la legende provencale. Tete de lion, carapace de tortue herissee, six pattes d'ours,
queue ecailleuse terminee par un dard, collier et chaine brisee."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'tarasque'
PAL = {
    'dos': ('plaque', (126, 38, 34), (58, 18, 24), (204, 92, 58)),
    'dos2': ('plaque', (92, 30, 36), (196, 142, 62), (160, 62, 50)),
    'flanc': ('ecaille', (150, 106, 56), (80, 52, 32), (208, 160, 92)),
    'cote': ('ecaille', (172, 122, 62), (94, 60, 36), (226, 180, 108)),
    'ventre': ('ventre', (196, 164, 112), (118, 84, 54), (232, 206, 160)),
    'corne': ('corne', (54, 42, 44), (28, 22, 26), (236, 218, 180)),
    'crin': ('poil', (62, 34, 34), (30, 18, 22), (112, 56, 44)),
    'crin2': ('poil', (156, 62, 36), (92, 34, 26), (222, 118, 58)),
    'fer': ('metal', (92, 96, 108), (46, 48, 58), (168, 174, 188)),
    'or': ('metal', (214, 162, 62), (120, 76, 24), (255, 228, 140)),
    'dard': ('lueur', (226, 70, 40), (150, 24, 20), (255, 180, 90)),
    'oeil': ('lueur', (255, 96, 30), (210, 40, 16), (255, 214, 110)),
    'creux': ('uni', (24, 14, 16)), 'bouche': ('uni', (116, 24, 30)), 'langue': ('uni', (190, 70, 74)),
    'dent': ('uni', (244, 234, 204)),
}


def build():
    mat.palette(dict(PAL, **Q.SELLE))
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 34, 0])
    c = 'corps'
    Q.torse(m, c, [(-34, -14, 31, 40, 26), (-14, 6, 30, 44, 26), (6, 26, 30, 43, 26), (26, 42, 30, 36, 24)], cote='cote', dos='flanc')
    # carapace : trois etages d'ecailles en gradins, chaque plaque porte un pic
    m.bone('carapace', c, [0, 44, 4])
    k = 'carapace'
    m.cube(k, [-27, 38, -33], [54, 8, 76], 'dos2')
    m.cube(k, [-23, 44, -29], [46, 10, 67], 'dos')
    m.cube(k, [-15, 52, -23], [30, 8, 54], 'dos')
    # epines du dos la ou se pose la selle : dans un os a part, absent du modele selle
    m.bone('sans_selle', k, [0, 60, 0])
    for i in range(5):
        z = -33 + i * 15.4
        t = 1 - abs(i - 1.8) * 0.09
        # rang central
        m.cube(k, [-8, 57 * 1.0 - abs(i - 1.8) * 1.6, z], [16, 5, 15], 'dos', pivot=[0, 60, z], rotation=[-9, 0, 0])
        m.horn('sans_selle' if i in (1, 2) else k, [0, 60 - abs(i - 1.8) * 1.6, z + 8], [0, 1, 0.35], 25 * t, 8.4, 'corne', bend=(0, 0, 0.12), parts=4)
        for s in (1, -1):
            m.mirror_group('car%d' % i)
            box(m, k, s, 6, 52 - abs(i - 1.8), z, 18, 5, 14.6, 'dos', pivot=P(s, 8, 58, z), rotation=[-7, 0, -s * 30])
            box(m, k, s, 20, 43 - abs(i - 1.8), z + 0.4, 13, 5, 14, 'dos2', pivot=P(s, 21, 47, z), rotation=[-5, 0, -s * 52])
            m.horn(k, P(s, 17, 55 - abs(i - 1.8), z + 8), [s * 0.6, 1, 0.35], 21 * t, 7, 'corne', bend=(0, 0, 0.12), parts=4)
            m.horn(k, P(s, 26, 46 - abs(i - 1.8), z + 8), [s * 1, 0.55, 0.35], 17 * t, 6, 'corne', bend=(0, 0.06, 0.1), parts=3)
            m.horn(k, P(s, 26.5, 40, z + 8), [s * 1, -0.1, 0.3], 9, 4.6, 'corne', parts=2)
            m.mirror_group(None)
    # six pattes d'ours
    for pre, z, dz in (('avant', -25, 6), ('milieu', 4, 3), ('arriere', 33, -6)):
        Q.patte(m, c, pre, [(18, 31, z), (25, 20, z + dz), (24, 10, z - 3)], (16.5, 13, 11.5), plaque='cote', pied=(18, 15), griffes=11, eperon=8 if pre != 'milieu' else 0, e_griffe=4.4, ouvert=50)
        for s in (1, -1):
            os = '%s2_%s' % (pre, 'l' if s > 0 else 'r')
            m.mirror_group('poils' + pre)
            for j in range(4):
                F.touffe(m, os, P(s, 25 + 5 * math.sin(j * 1.6), 18, z + dz + 7 * math.cos(j * 1.6)), [s * math.sin(j * 1.6) * 0.4, -1, math.cos(j * 1.6) * 0.4], 13, 8, 'crin', 'crin2', roulis=0)
            m.mirror_group(None)

    Q.selle(m, 'carapace', 63.4, 2, 15)

    # queue de serpent, bout en dard de scorpion
    segs = [(13, 0, 8), (13, 8, 26), (13, 14, 42), (13, 16, 60), (12, 14, 84), (12, 8, 112), (11, 4, 142), (10, 0, 170)]
    # au dela de la verticale la queue revient vers l'avant
    q, fin = F.chaine(m, c, F.ID, 'queue', 32, 40, 1, segs, (0, 32, 40))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 24 - i * 1.9
        F.anneau(m, os, 32, za, zb, w, w * 0.9, dos='dos', cote='dos2', tuiles=2, leve=12, crete='corne', haut=11 - i * 0.5)
    b, _, z, _ = fin
    m.bone('dard', b, [0, 32, z], [14, 0, 0])
    m.cube('dard', [-6, 26, z - 1], [12, 12, 11], 'dos')
    m.cube('dard', [-7.4, 28, z + 1], [14.8, 8, 7], 'dos2')
    m.cube('dard', [-3, 24.6, z + 2], [6, 15, 5], 'dard')
    m.horn('dard', [0, 32, z + 9], [0, 0, 1], 24, 7, 'corne', bend=(0, -0.24, 0), parts=5)
    for s in (1, -1):
        m.mirror_group('dard')
        m.horn('dard', P(s, 5, 32, z + 8), [s * 0.8, 0, 1], 12, 4, 'corne', bend=(s * -0.3, -0.1, 0), parts=3)
        m.mirror_group(None)

    cs = [(11, 0, 20), (11, 0, 28), (9, 0, 14)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 34, -32, -1, cs, (0, 34, -32))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 32 - i * 2
        F.anneau(m, os, 34, za, zb, w, w * 0.9, dos='cote', cote='cote', tuiles=1)
        for r in range(2):
            n = 13
            for j in range(n):
                a = 2 * math.pi * (j + 0.5 * r) / n
                L = 27 - 7 * abs(math.sin(a / 2)) + i * 2
                F.touffe(m, os, [math.sin(a) * w * 0.42, 34 + math.cos(a) * w * 0.4, zb + 3 + r * 5], [math.sin(a) * 0.95, math.cos(a) * 0.95, 0.9], L, 10, 'crin2' if (j + r + i) % 3 == 0 else 'crin',
                         'crin2', roulis=-math.degrees(a), e=4.6)
    b, _, z, _ = fin
    y = 35
    # tete de lion : courte, haute, museau carre
    t, g = F.tete(m, b, y, z + 3, 32, 30, 32, dos='cote', flanc='flanc', gueule=26, incl=-14, crocs=12, joue=6, nez=0.66, langue=False)
    m.cube(t, [-3.6, y + 3.2, z - 35], [7.2, 3.2, 4], 'corne')
    m.cube(t, [-4.6, y + 8, z - 31], [9.2, 4.6, 20], 'cote', pivot=[0, y + 9, z - 14], rotation=[-12, 0, 0])
    for s in (1, -1):
        m.mirror_group('lion')
        # babines
        box(m, t, s, 1, y - 7, z - 33, 10.5, 8, 9, 'cote', pivot=P(s, 1, y, z - 32), rotation=[0, s * -10, s * 6])
        # oreilles rondes a pointe, cornes de belier courtes
        box(m, t, s, 11, y + 12, z - 8, 9, 10, 4, 'flanc', pivot=P(s, 13, y + 12, z - 6), rotation=[-14, s * 18, -s * 28])
        box(m, t, s, 12.6, y + 13, z - 8.7, 5.6, 7, 1.4, 'bouche', pivot=P(s, 13, y + 12, z - 6), rotation=[-14, s * 18, -s * 28])
        m.horn(t, P(s, 8, y + 13, z - 11), [s * 0.8, 1, 0.3], 32, 7.6, 'corne', bend=(s * 0.02, -0.12, -0.24), parts=7)
        for j in range(4):
            F.touffe(m, t, P(s, 13.4, y + 8 - j * 6, z - 5), [s * 1, 0.5 - 0.35 * j, 0.7], 21, 9, 'crin2' if j % 2 else 'crin', 'crin2', roulis=s * 60, e=4)
        F.touffe(m, g, P(s, 5, y - 11, z - 20), [s * 0.4, -1, 0.3], 16, 7, 'crin2', 'crin')
        F.touffe(m, t, P(s, 5, y + 14, z - 14), [s * 0.4, 0.9, 0.8], 19, 9, 'crin', 'crin2')
        m.mirror_group(None)
    F.touffe(m, g, [0, y - 11, z - 23], [0, -1, 0.2], 20, 8, 'crin', 'crin2')
    # collier de fer et chaine brisee
    m.bone('chaine', 'cou1', [0, 20, -40])
    for i in range(4):
        w = (6, 2.4) if i % 2 == 0 else (2.4, 6)
        m.cube('chaine', [-w[0] / 2, 15 - i * 5 + 4, -41 - w[1] / 2], [w[0], 6, w[1]], 'fer')
    return m
