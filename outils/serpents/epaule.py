"""Dragonnet d'epaule : de la taille d'un perroquet. Lezard d'orage couleur de geode, ecailles d'amethyste, collerette
qu'il dresse, grandes ailes de libellule-chauve-souris et queue qui s'enroule au cou de son maitre."""
import matieres_serpents as mat
from geo import Model
from dragon import box, P
import formes_serpents as F
import formes_quadrupedes as Q

NOM = 'dragonnet'
PAL = {
    'dos': ('plaque', (112, 62, 164), (54, 26, 92), (190, 136, 238)),
    'flanc': ('ecaille', (78, 66, 128), (38, 30, 72), (136, 124, 196)),
    'cote': ('plaque', (132, 82, 184), (64, 34, 104), (208, 160, 246)),
    'ventre': ('ventre', (226, 206, 232), (150, 122, 172), (250, 240, 255)),
    'corne': ('corne', (58, 42, 80), (28, 20, 44), (232, 206, 255)),
    'peau': ('petale', (64, 170, 190), (28, 88, 124), (150, 236, 236)),
    'gemme': ('cristal', (150, 90, 230), (90, 40, 170), (226, 186, 255)),
    'lum': ('lueur', (190, 130, 255), (130, 70, 230), (244, 226, 255)),
    'oeil': ('lueur', (255, 206, 80), (250, 140, 40), (255, 248, 200)),
    'creux': ('uni', (18, 12, 28)), 'bouche': ('uni', (150, 56, 100)), 'langue': ('uni', (230, 110, 150)),
    'dent': ('uni', (250, 246, 255)),
}


# construit huit fois trop grand pour garder des ecailles fines ; le rendu en jeu le reduit d'autant
ECHELLE = 8


def build():
    mat.palette(PAL)
    m = Model(NOM)
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 24, 0])
    c = 'corps'
    Q.torse(m, c, [(-14, -3, 25, 14, 15.5), (-3, 10, 24.4, 13, 14), (10, 20, 24, 12.4, 13)], cote='cote', leve=10)
    for k in range(5):
        m.horn(c, [0, 32 - k * 0.6, -11 + k * 7], [0, 1, 0.5], 9 - k * 0.7, 3.8, 'gemme' if k % 2 == 0 else 'corne', parts=3)
    m.cube(c, [-2.6, 18, -17], [5.2, 5.2, 4], 'lum', pivot=[0, 20.6, -15], rotation=[0, 0, 45])
    Q.patte(m, c, 'avant', [(6.5, 22, -9), (10, 13.5, -5), (9.6, 6.6, -10)], (8, 6, 4.8), plaque='dos', pied=(8.4, 8), griffes=5, eperon=6, e_griffe=2, doigts=4)
    Q.patte(m, c, 'arriere', [(6, 22.4, 16), (10, 14, 10), (9.4, 7.4, 18)], (9.6, 6.4, 4.8), plaque='dos', pied=(8.4, 8), griffes=5, eperon=5, e_griffe=2, doigts=4)
    F.aile_peau(m, c, 'aile', (6, 30, -7), 0.86, [(18, 18, 46), (0, -10, -20), (0, -8, -12)], os_mat='dos', griffe='gemme', doigts=((8, 1.1), (36, 1.05), (64, 0.9), (92, 0.7)))
    segs = [(10, 0, -16), (10, 10, -28), (10, 24, -22), (10, 42, -4), (9.5, 60, 14), (9.5, 84, 24), (9, 112, 26), (8, 142, 18)]
    q, fin = F.chaine(m, c, F.ID, 'queue', 24, 18, 1, segs, (0, 24, 18))
    for i, (os, za, zb, _, _) in enumerate(q):
        w = 10 - i * 0.8
        F.anneau(m, os, 24, za, zb, w, w * 0.95, cote='cote', tuiles=2, leve=8, crete='gemme' if i % 2 == 0 else 'corne', haut=5.4, pli=1.5)
    b, _, z, _ = fin
    m.bone('panache', b, [0, 24, z])
    m.horn('panache', [0, 24, z - 1], [0, 0, 1], 14, 5.6, 'gemme', parts=3)
    m.horn('panache', [0, 24, z], [0, 1, 0.8], 9, 4, 'lum', parts=3)
    for s in (1, -1):
        m.mirror_group('panache')
        m.horn('panache', P(s, 0.8, 24, z), [s * 1, 0.1, 0.8], 10, 4, 'gemme', parts=3)
        m.horn('panache', P(s, 0.8, 23, z), [s * 0.6, -0.9, 0.8], 7, 3.4, 'corne', parts=3)
        m.mirror_group(None)
    cs = [(9, 0, 34), (8.4, 0, 46), (7.6, 0, 30)]
    k0, fin = F.chaine(m, c, F.ID, 'cou', 27, -11.5, -1, cs, (0, 27, -11.5))
    for i, (os, za, zb, _, _) in enumerate(k0):
        w = 12.6 - i * 0.7
        F.anneau(m, os, 27, za, zb, w, w * 0.95, cote='cote', tuiles=2, leve=9, crete='corne', haut=5, pli=2)
    b, _, z, _ = fin
    y = 28
    # grosse tete : c'est un tout petit
    t, g = F.tete(m, b, y, z + 2, 21, 18, 25, gueule=9, incl=-30, crocs=4, joue=8, nez=0.46, langue=False)
    for s in (1, -1):
        m.mirror_group('colle')
        # collerette de peau tendue sur des epines
        for k in range(5):
            d = [s * (0.7 + 0.12 * k), 1.0 - 0.44 * k, 0.75]
            m.horn(t, P(s, 7.6, y + 6 - k * 3, z - 3), d, 25 - k * 2.4, 2.4, 'corne', parts=4)
            if k < 4:
                Q.feuille(m, t, P(s, 7.6, y + 4.6 - k * 3, z - 2.6), [d[0] + s * 0.06, d[1] - 0.22, d[2]], 20 - k * 2, 9.4, 'peau', courbe=0.0, roulis=s * 25, e=0.9, formes=((0.3, 0.55), (0.4, 1.0), (0.3, 0.9)))
        m.horn(t, P(s, 5, y + 9, z - 7), [s * 0.35, 0.7, 1], 16, 4.2, 'gemme', bend=(0, 0.14, 0), parts=4)
        m.mirror_group(None)
    m.cube(t, [-2.4, y + 8.6, z - 12], [4.8, 3.6, 4.8], 'lum', pivot=[0, y + 10, z - 9.6], rotation=[0, 45, 0])
    return m
