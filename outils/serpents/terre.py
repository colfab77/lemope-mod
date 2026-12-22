"""Dragon de terre : molosse sans ailes, herisse de piques, ecailles en pointe, pattes enormes et griffes de fouisseur."""
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragon_terre'
PAL = {
    'dos': ('fissure', (112, 82, 58), (54, 38, 30), (255, 160, 40)),
    'dos2': ('pierre', (150, 112, 74), (78, 54, 38), (196, 156, 106)),
    'flanc': ('ecaille', (104, 66, 42), (52, 32, 24), (166, 112, 66)),
    'cote': ('ecaille', (138, 92, 52), (66, 42, 28), (204, 148, 82)),
    'ventre': ('ventre', (188, 156, 108), (110, 80, 50), (222, 194, 146)),
    'corne': ('corne', (62, 48, 42), (32, 24, 24), (236, 214, 166)),
    'ambre': ('lueur', (255, 150, 30), (190, 80, 10), (255, 220, 120)),
    'oeil': ('lueur', (255, 170, 30), (220, 90, 10), (255, 236, 150)),
    'creux': ('uni', (24, 16, 14)), 'bouche': ('uni', (120, 32, 28)), 'langue': ('uni', (170, 60, 60)),
    'dent': ('uni', (240, 228, 196)),
}


def build():
    mat.palette(dict(PAL, **Q.SELLE))
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 40, 0])
    c = 'corps'
    # epaules massives, croupe plus basse
    Q.torse(m, c, [(-34, -14, 43, 46, 38), (-14, 6, 42, 43, 36), (6, 24, 39, 39, 32), (24, 40, 36, 34, 28)], cote='cote', dos='dos2')
    for s in (1, -1):
        m.mirror_group('epaules')
        # epaulieres de pierre
        box(m, c, s, 17, 44, -34, 9, 16, 22, 'dos', pivot=P(s, 20, 50, -24), rotation=[-8, s * 8, -s * 18])
        box(m, c, s, 13, 40, 16, 8, 15, 20, 'dos', pivot=P(s, 16, 46, 26), rotation=[8, s * -4, -s * 16])
        Q.pics(m, c, s, [(23, 58, -30, (0.7, 0.9, 0.3), 24, 8), (25, 54, -20, (0.9, 0.7, 0.6), 21, 7), (26, 46, -28, (1, 0.25, 0.3), 17, 6),
                         (20, 52, 20, (0.8, 0.8, 0.7), 17, 6), (21, 46, 30, (0.9, 0.5, 0.9), 15, 5.4)], parts=4)
        for k in range(5):
            Q.pics(m, c, s, [(19 - k * 0.8, 40 - (k % 2) * 5, -10 + k * 7, (1, 0.25, 0.7), 11, 4.2)])
            Q.pics(m, c, s, [(12, 60 - k * 2.6, -26 + k * 12, (0.55, 1, 0.6), 15 - k, 5)])
        m.mirror_group(None)
    # epines du dos la ou se pose la selle : dans un os a part, absent du modele selle
    m.bone('sans_selle', c, [0, 60, 0])
    for k in range(7):
        m.horn('sans_selle' if k in (2, 3) else c, [0, 60 - max(0, k - 2) * 2.1, -32 + k * 11], [0, 1, 0.55], 24 - abs(k - 1.5) * 1.8, 8 - k * 0.3, 'corne', bend=(0, -0.05, 0.22), parts=4)
    Q.patte(m, c, 'avant', [(19, 40, -24), (27, 24, -15), (25, 11, -25)], (23, 17, 15), plaque='dos2', pied=(23, 20), griffes=17, eperon=16, e_griffe=5.4, ouvert=56)
    Q.patte(m, c, 'arriere', [(15, 36, 28), (22, 21, 18), (21, 11, 34)], (22, 16, 12.5), plaque='dos2', pied=(19, 17), griffes=12, eperon=10, e_griffe=4.6)

    Q.selle(m, c, 62, 2, 15)

    # queue courte et lourde, terminee en masse herissee
    larg = [30, 27, 24, 21, 18, 15.5, 13]
    segs = [(13, 0, -10), (13, 8, -22), (13, 18, -20), (13, 26, -10), (12, 24, 4), (11, 14, 12), ]
    q, fin = F.chaine(m, c, F.ID, 'queue', 35, 38, 1, segs, (0, 35, 38))
    for i, (os, za, zb, _, _) in enumerate(q):
        w, h = larg[i], larg[i] * 0.82
        F.anneau(m, os, 35, za, zb, w, h, dos='dos2' if i % 2 else 'dos', cote='cote', tuiles=2, leve=13, crete='corne', haut=17 - i * 1.4)
        for s in (1, -1):
            m.mirror_group('q%d' % i)
            m.horn(os, P(s, w * 0.44, 36, za + 5), [s, 0.35, 0.8], 14 - i, 4.8 - i * 0.3, 'corne', bend=(0, 0.08, 0.1), parts=3)
            m.mirror_group(None)
    b, _, z, _ = fin
    m.bone('masse', b, [0, 35, z], [0, 0, 0])
    m.cube('masse', [-11, 26, z - 1], [22, 18, 17], 'dos2')
    m.cube('masse', [-8.5, 24, z + 1], [17, 22, 13], 'dos')
    m.cube('masse', [-13, 29, z + 2], [26, 12, 11], 'dos')
    for s in (1, -1):
        m.mirror_group('masse')
        Q.pics(m, 'masse', s, [(11, 36, z + 4, (1, 0.2, 0.3), 14, 5.4), (10, 40, z + 12, (0.8, 0.6, 0.8), 13, 5), (6, 44, z + 5, (0.4, 1, 0.3), 12, 4.6), (10, 30, z + 12, (0.8, -0.2, 0.9), 12, 4.6)])
        m.mirror_group(None)
    m.horn('masse', [0, 35, z + 15], [0, 0.15, 1], 15, 6, 'corne', parts=3)

    # cou de taureau, tete basse
    cs = [(12, 0, 6), (11, 0, 10), (9, 0, 2)]
    cl = [38, 35, 32]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 44, -32, -1, cs, (0, 44, -32))
    for i, (os, za, zb, _, _) in enumerate(k0):
        F.anneau(m, os, 44, za, zb, cl[i], cl[i] * 0.86, dos='dos2', cote='cote', tuiles=2, leve=14, crete='corne', haut=19 - i * 2)
        for s in (1, -1):
            m.mirror_group('cou%d' % i)
            for k in range(3):
                m.horn(os, P(s, cl[i] * (0.46 - 0.04 * k), 52 - k * 8, zb + 5), [s * 1, 0.7 - 0.6 * k, 0.7], 15 - k * 2, 5, 'corne', bend=(0, 0.05, 0.1), parts=3)
            m.mirror_group(None)
    b, _, z, _ = fin
    y = 44
    t, g = F.tete(m, b, y, z + 4, 38, 30, 42, dos='dos2', gueule=20, incl=-16, crocs=11, joue=9, nez=0.62, langue=False)
    for s in (1, -1):
        m.mirror_group('cornes')
        # cornes de taureau : vers l'exterieur, puis vers l'avant et le haut
        m.horn(t, P(s, 14, y + 12, z - 6), [s * 1, 0.25, 0.25], 50, 11, 'corne', bend=(s * -0.16, 0.07, -0.26), parts=9)
        m.horn(t, P(s, 16, y + 2, z - 3), [s * 0.8, -0.1, 0.9], 21, 7, 'corne', bend=(0, 0.08, -0.05), parts=4)
        for k in range(3):
            m.horn(t, P(s, 11 - k * 2.4, y + 13 - k * 1.4, z - 15 - k * 8), [s * 0.35, 1, 0.4], 10 - k * 2, 4.4, 'corne', parts=3)
            m.horn(g, P(s, 14 - k * 2.6, y - 10, z - 6 - k * 11), [s * 0.7, -0.6, 0.3], 11 - k * 2, 4.4, 'corne', parts=3)
        # defenses de la machoire
        m.horn(g, P(s, 11, y - 6, z - 30), [s * 0.5, 1, -0.4], 17, 5, 'dent', bend=(s * -0.14, 0.05, 0.12), parts=4)
        m.mirror_group(None)
    m.horn(t, [0, y + 8, z - 36], [0, 0.9, -0.6], 20, 8.5, 'corne', bend=(0, 0.1, 0.22), parts=5)
    m.cube(t, [-3, y + 11.6, z - 18], [6, 4, 6], 'ambre', pivot=[0, y + 12, z - 15], rotation=[-9, 45, 0])
    return m
