"""Dragon fleur : vieux dragon des sous-bois, corps d'ecorce et de mousse, corolle geante autour du cou,
quatre grandes feuilles sur le dos, ronces, bois fleuris et bourgeon au bout de la queue."""
import math
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q
from formes_quadrupedes import poutre_axe

NOM = 'dragon_fleur'
PAL = {
    'dos': ('ecorce', (104, 74, 48), (56, 38, 28), (96, 136, 46)),
    'mousse': ('ecaille', (78, 128, 48), (36, 70, 34), (156, 196, 78)),
    'flanc': ('ecaille', (64, 104, 60), (30, 56, 40), (118, 164, 84)),
    'cote': ('ecorce', (124, 90, 58), (66, 46, 32), (112, 150, 54)),
    'ventre': ('ventre', (206, 200, 136), (128, 124, 66), (238, 234, 180)),
    'corne': ('corne', (92, 62, 44), (48, 32, 26), (206, 178, 122)),
    'epine': ('corne', (126, 36, 62), (70, 18, 40), (244, 170, 150)),
    'f1': ('plume', (62, 142, 54), (28, 86, 44), (168, 220, 92)),
    'f2': ('plume', (110, 176, 60), (54, 116, 44), (206, 240, 120)),
    'pet': ('petale', (214, 40, 110), (134, 16, 78), (255, 134, 176)),
    'pet2': ('petale', (250, 150, 186), (204, 66, 128), (255, 224, 232)),
    'pet3': ('petale', (120, 30, 110), (66, 12, 70), (190, 80, 170)),
    'coeur': ('lueur', (255, 206, 70), (240, 150, 40), (255, 242, 170)),
    'oeil': ('lueur', (255, 210, 60), (240, 140, 30), (255, 246, 180)),
    'creux': ('uni', (26, 26, 20)), 'bouche': ('uni', (150, 40, 80)), 'langue': ('uni', (214, 90, 130)),
    'dent': ('uni', (240, 234, 204)),
}


def fleur(m, os, c, axe_z, n, L, W, mats, ouvert, e=1.2, phase=0.0, courbe=0.0):
    """Corolle autour de l'axe z au point c. ouvert : part de z dans la direction des petales (+ = vers l'arriere)."""
    for i in range(n):
        a = 2 * math.pi * (i + phase) / n
        dx, dy = math.sin(a), math.cos(a)
        p, d = [c[0] + dx * axe_z, c[1] + dy * axe_z, c[2]], [dx, dy, ouvert]
        q = math.sqrt(sum(x * x for x in d))
        d = [x / q for x in d]
        for l, w in ((0.24, 0.62), (0.34, 1.0), (0.26, 0.8), (0.16, 0.42)):
            # petale a plat face a l'axe : on tourne la planche avec l'angle
            m_r = -math.degrees(a)
            mt = mats[i % len(mats)]
            p = poutre_axe(m, os, p, d, L * l, W * w, e, mt, a)
            d = [d[0], d[1], d[2] + courbe]


def build():
    mat.palette(dict(PAL, **Q.SELLE))
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 46, 0])
    c = 'corps'
    Q.torse(m, c, [(-28, -10, 47, 36, 34), (-10, 8, 46, 38, 36), (8, 24, 45, 35, 33), (24, 38, 43, 29, 27)], cote='cote', dos='mousse')
    # carapace d'ecorce le long du dos, champignons et petites fleurs
    # epines du dos la ou se pose la selle : dans un os a part, absent du modele selle
    m.bone('sans_selle', c, [0, 62, 0])
    for k in range(5):
        z = -26 + k * 13
        m.cube(c, [-9 + k * 0.6, 60 - k * 1.1, z], [18 - k * 1.2, 5, 14], 'dos', pivot=[0, 61, z], rotation=[-10, 0, 0])
        m.horn('sans_selle' if k in (1, 2) else c, [0, 64 - k * 1.2, z + 8], [0, 1, 0.7], 13 - k, 5, 'epine', bend=(0, 0, 0.2), parts=3)
    for s in (1, -1):
        m.mirror_group('dos')
        for k in range(4):
            Q.pics(m, c, s, [(15 - k * 0.6, 55 - k, -22 + k * 14, (0.9, 0.7, 0.7), 11, 4)], mat='epine')
            box(m, c, s, 15.5 - k * 0.5, 38, -26 + k * 14, 4, 17, 12, 'dos', pivot=P(s, 17, 46, -20 + k * 14), rotation=[0, s * 7, s * 6])
        # lianes qui pendent des flancs
        for k in range(5):
            z = -20 + k * 11
            p = [s * 19, 41, z]
            Q.feuille(m, c, p, [s * 0.35, -1, 0.15], 15 + (k * 7) % 6, 5.4, 'f1' if k % 2 else 'f2', roulis=0, courbe=0.02)
        m.mirror_group(None)
        # grandes feuilles du dos : deux paires, chacune sur son os (elles pourront battre)
        for j, (z, L, W, d, up) in enumerate(((-14, 84, 27, (1, 1.05, 0.34), 30), (12, 66, 23, (1, 0.85, 0.95), 26))):
            os = 'feuille%d_%s' % (j + 1, 'l' if s > 0 else 'r')
            b = P(s, 9, 60 - j * 2, z)
            m.bone(os, c, b)
            m.mirror_group('feuille%d' % j)
            Q.feuille(m, os, b, [s * d[0], d[1], d[2]], L, W, 'f1', 'f2', roulis=-s * up, e=1.6, courbe=-0.23,
                      formes=((0.14, 0.24), (0.16, 0.72), (0.2, 1.0), (0.18, 0.9), (0.15, 0.66), (0.17, 0.32)))
            # nervure de bois
            p, dd = list(b), [s * d[0], d[1], d[2]]
            q = math.sqrt(sum(x * x for x in dd)); dd = [x / q for x in dd]
            for k, l in enumerate((0.14, 0.16, 0.2, 0.18, 0.15)):
                p = F.poutre(m, os, p, dd, L * l, 3.6 - k * 0.5, 3.4 - k * 0.4, 'dos', 0, 0.96)
                dd[1] -= 0.23
            m.mirror_group(None)
    Q.patte(m, c, 'avant', [(15, 42, -18), (20, 25, -12), (19, 11, -18)], (17, 14, 13), plaque='dos', pied=(18, 15), griffes=7, eperon=9, e_griffe=4)
    Q.patte(m, c, 'arriere', [(13, 42, 27), (18, 24, 19), (17, 12, 30)], (18, 14, 12.5), plaque='dos', pied=(17, 15), griffes=7, eperon=8, e_griffe=4)

    Q.selle(m, c, 66.4, 4, 15)

    # queue de liane et fleur de nuit
    segs = [(13, 0, -14), (13, 8, -26), (13, 20, -26), (12, 32, -12), (12, 36, 10), (11, 30, 32), (10, 18, 50)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 44, 36, 1, segs, (0, 44, 36))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 25 - i * 2.6
        F.anneau(m, os, 44, za, zb, w, w * 0.92, dos='mousse' if i % 2 else 'dos', cote='cote', tuiles=2, leve=11, crete='epine', haut=11 - i * 0.7)
        for s in (1, -1):
            m.mirror_group('fq%d' % i)
            Q.feuille(m, os, P(s, w * 0.42, 45, za + 5), [s * 0.8, 0.4, 0.7], 17 - i, 7, 'f2' if i % 2 else 'f1')
            m.mirror_group(None)
    b, _, z, _ = fin
    m.bone('bourgeon', b, [0, 44, z])
    fleur(m, 'bourgeon', (0, 44, z), 2, 6, 14, 7, ['f1'], 0.7)
    fleur(m, 'bourgeon', (0, 44, z + 2), 2, 7, 27, 11, ['pet', 'pet3'], 1.15, courbe=-0.3)
    fleur(m, 'bourgeon', (0, 44, z + 3), 1.4, 5, 20, 8, ['pet2'], 2.2, courbe=-0.3, phase=0.4)
    m.cube('bourgeon', [-3.4, 40.6, z + 2], [6.8, 6.8, 9], 'coeur')

    # long cou
    cs = [(13, 0, 30), (12, 0, 46), (12, 0, 56), (12, 0, 58), (11, 0, 46), (9, 0, 24)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 49, -25, -1, cs, (0, 49, -25))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 24 - i * 1.5
        F.anneau(m, os, 49, za, zb, w, w * 0.94, dos='mousse' if i % 2 else 'dos', cote='cote', tuiles=2, leve=11, crete='epine' if i < 4 else None, haut=10)
    # corolle : trois rangs de petales et un rang de sepales, au milieu du cou
    os, za, zb, _, _ = k0[4]
    fc = (0, 49, zb + 5)
    fleur(m, os, (0, 49, zb + 8), 7, 9, 34, 11, ['f1', 'f2'], 0.55, phase=0.5, courbe=0.12)
    fleur(m, os, (0, 49, zb + 5.6), 7, 9, 38, 17, ['pet'], 0.3, courbe=0.1)
    fleur(m, os, (0, 49, zb + 3.4), 7, 9, 27, 13.5, ['pet2'], 0.12, phase=0.5, courbe=0.06)
    fleur(m, os, (0, 49, zb + 1.4), 7, 8, 17, 8, ['pet3'], -0.05)
    for i in range(12):
        a = 2 * math.pi * i / 12
        m.horn(os, [math.sin(a) * 8, 49 + math.cos(a) * 8, zb + 1], [math.sin(a) * 0.8, math.cos(a) * 0.8, -1], 9, 2, 'coeur', parts=2)

    b, _, z, _ = fin
    y = 50
    t, g = F.tete(m, b, y, z + 2, 23, 19, 32, dos='dos', gueule=12, incl=-28, crocs=5, joue=8, nez=0.54, langue=False)
    for s in (1, -1):
        m.mirror_group('bois')
        # bois en branches, feuilles et boutons de fleurs
        m.horn(t, P(s, 6, y + 9, z - 7), [s * 0.7, 1, 0.35], 38, 5.6, 'dos', bend=(s * 0.06, 0.02, 0.05), parts=6)
        for (x, yy, zz, d, L) in ((11, 16, -4, (0.4, 0.8, -0.9), 17), (17, 24, 0, (1, 0.5, 0.2), 16), (21, 31, 2, (0.1, 1, -0.5), 13)):
            f = m.horn(t, P(s, x, y + yy, z + zz), [s * d[0], d[1], d[2]], L, 3.6, 'dos', parts=3)
            for k in range(4):
                a = math.pi * 2 * k / 4 + 0.5
                Q.feuille(m, t, f, [math.cos(a), 0.45, math.sin(a)], 7, 4.6, 'pet2' if k % 2 else 'pet', courbe=-0.1, formes=((0.4, 0.7), (0.6, 1.0)))
            m.cube(t, [f[0] - 1.4, f[1] - 0.4, f[2] - 1.4], [2.8, 2.8, 2.8], 'coeur')
        # oreilles en feuilles
        Q.feuille(m, t, P(s, 10, y + 5, z - 5), [s * 1, 0.35, 0.7], 25, 9, 'f2', 'f1', roulis=s * 25)
        Q.feuille(m, t, P(s, 10, y + 1, z - 5), [s * 0.9, -0.15, 1], 19, 7.5, 'f1', roulis=s * 35)
        m.mirror_group(None)
    # barbe de lianes
    for k in range(-1, 2):
        Q.feuille(m, g, [k * 4, y - 8, z - 16 + abs(k) * 4], [k * 0.2, -1, 0.25], 17 - abs(k) * 5, 5.4, 'f1' if k else 'f2', courbe=0.0)
    m.horn(t, [0, y + 9, z - 24], [0, 1, 0.2], 9, 4, 'epine', parts=3)
    return m
