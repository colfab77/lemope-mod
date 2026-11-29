"""Empereur des Squelettes, V3 : le squelette du joueur (gros crane, couronne, bras tendus a griffes,
colonne qui finit en queue) habille avec la robe de roi-mage de la 1re version :
robe noire et pourpre en lambeaux, haut col, epaulieres a cranes, manches, couronne a pointes, grimoire.
"""
import math
import commun  # noqa: F401
import matieres  # noqa: F401
import fidele
from fidele import Fidele, cadre
from dragon import box

ROUGE = Fidele.matiere('braise_rouge', (230, 40, 40), lumineux=True)
ROUGE_VIF = Fidele.matiere('braise_vive', (255, 150, 120), lumineux=True)


def build():
    f = Fidele('empereur_squelettes', 'empereur_des_squelettes', 'texture_empereur_des_squelettes.png')
    m = f.m
    tete0 = m.by_name['head'].cubes[0]
    cage0 = m.by_name['1'].cubes[0]
    bas0 = m.by_name['3'].cubes[0]

    # ------------------------------------------------------------- couronne a pointes (repere du crane)
    cadre(f, 'couronne', 'head', tete0)
    c = 'couronne'
    y = 54.7  # haut du crane : 55.1
    m.cube(c, [-4.4, y, -10.9], [8.8, 2.2, 10.8], 'or_sombre')
    m.cube(c, [-4.6, y - 0.3, -11.1], [9.2, 0.7, 11.2], 'gold')
    pointes = [(0, -10.7, 9), (-2.8, -10.6, 6.5), (2.8, -10.6, 6.5), (-4.3, -7.5, 7), (4.3, -7.5, 7), (-4.3, -3.5, 5.5), (4.3, -3.5, 5.5),
               (-2.4, -0.6, 6), (2.4, -0.6, 6)]
    for x, z, L in pointes:
        m.horn(c, [x, y + 2.0, z], [x * 0.05, 1, (z + 5.5) * 0.03], L, 1.5, 'or_sombre', parts=3)
    m.cube(c, [-1.1, y + 0.5, -11.5], [2.2, 2.0, 0.8], ROUGE)
    m.cube(c, [-0.5, y + 1.0, -11.8], [1.0, 1.0, 0.4], ROUGE_VIF)
    for x in (-3.0, 2.0):
        m.cube(c, [x, y + 0.7, -11.4], [1.0, 1.2, 0.6], ROUGE)
    m.cube(c, [-0.6, y + 10.3, -11.0], [1.2, 1.2, 1.2], ROUGE_VIF)

    # ------------------------------------------------------------- manteau sur la cage (repere de la cage)
    cadre(f, 'manteau', '1', cage0)
    t = 'manteau'
    # epaules et dos couverts, la cage d'os reste visible devant
    m.cube(t, [-5.6, 41.5, 10.2], [11.2, 6.8, 8.0], 'robe_noire')
    m.cube(t, [-5.6, 33.5, 15.0], [11.2, 8.0, 3.2], 'robe_noire')
    m.cube(t, [-6.0, 46.8, 9.8], [12.0, 1.6, 8.6], 'or_sombre')
    # medaillon : crane d'or, rubis
    m.cube(t, [-1.4, 43.0, 9.6], [2.8, 2.8, 0.8], 'gold')
    m.cube(t, [-0.7, 43.7, 9.3], [1.4, 1.4, 0.4], ROUGE_VIF)
    # haut col en eventail derriere le crane
    m.bone('col', t, [0, 47.5, 16.5], [-12, 0, 0])
    for i in range(9):
        a = math.radians(-70 + 140 * i / 8)
        d = [math.sin(a), math.cos(a), 0.15]
        L = 12 - abs(i - 4) * 0.8
        mat = 'pourpre' if i % 2 else 'robe_noire'
        m.segment('col', [0, 47.0, 16.8], d, L, 4.0, 0.5, mat)
        if i % 2 == 0:
            m.segment('col', [0, 47.0, 16.5], d, L + 1, 0.9, 0.9, 'gold')
    m.cube('col', [-6, 46.2, 15.8], [12, 2.4, 2], 'gold')
    # cape dechiree qui tombe dans le dos jusqu'a la queue
    m.bone('cape', t, [0, 47, 18.2], [6, 0, 0])
    m.cube('cape', [-7, 12, 18.3], [14, 35, 0], 'pourpre_dechire', faces=['south'])
    m.cube('cape', [-7, 12, 18.2], [14, 35, 0], 'robe_noire', faces=['north'])

    # ------------------------------------------------------------- robe flottante sur la colonne
    t2 = '2'
    m.cube(t2, [-5.4, 21.5, 1.4], [10.8, 11.5, 9.4], 'robe_noire')
    m.cube(t2, [-5.8, 30.0, 1.0], [11.6, 2.4, 10.2], 'or_sombre')
    m.cube(t2, [-1.6, 29.6, 0.6], [3.2, 3.2, 0.8], 'gold')
    m.cube(t2, [-0.8, 30.4, 0.3], [1.6, 1.6, 0.4], ROUGE)
    m.cube(t2, [-2.2, 18, 0.9], [4.4, 12, 0], 'pourpre', faces=['north'])
    # grimoire enchaine a la hanche
    m.cube(t2, [5.2, 21.5, 3.0], [2.2, 6, 5], 'pourpre')
    m.cube(t2, [5.0, 21.8, 3.4], [0.4, 5.4, 4.2], 'gold')
    m.cube(t2, [7.2, 23.5, 4.8], [0.5, 1.8, 1.8], ROUGE)
    m.segment(t2, [5.6, 30, 5], [0.1, -1, 0], 3.5, 0.7, 0.7, 'chain')
    # bas de la robe : suit le mouvement de la queue
    cadre(f, 'robe_bas', '3', bas0)
    rb = 'robe_bas'
    m.cube(rb, [-6.4, 6.0, -1.6], [12.8, 17.5, 10.6], 'robe_noire')
    m.cube(rb, [-2.6, 4.0, -1.9], [5.2, 18, 0], 'pourpre_dechire', faces=['north'])
    m.cube(rb, [-6.8, 3.0, 9.2], [13.6, 16, 0], 'pourpre_dechire', faces=['south'])
    for s in (1, -1):
        box(m, rb, s, 6.6, 3.5, -1.2, 0, 15, 10, 'pourpre_dechire', faces=['east' if s > 0 else 'west'])
    # fumee d'ame rouge au bout de la queue
    m.cube('5', [-1.6, -0.5, 2.6], [3.2, 2.4, 3.2], ROUGE)
    m.cube('5', [-0.8, -1.4, 3.4], [1.6, 1.4, 1.6], ROUGE_VIF)

    # ------------------------------------------------------------- bras : epaulieres a cranes, manches, bracelets d'or
    for cote, s in (('r', 1), ('l', -1)):
        bras0 = m.by_name[cote + 'arm'].cubes[0]
        av0 = m.by_name[cote + 'arm1'].cubes[0]
        e = 'epaule_' + cote
        cadre(f, e, cote + 'arm', bras0)
        box(m, e, s, 4.4, 40.0, -3.2, 4.6, 3.4, 6.4, 'armor')
        box(m, e, s, 4.8, 43.2, -2.8, 3.8, 1.0, 5.6, 'or_sombre')
        box(m, e, s, 6.0, 39.4, -3.8, 3.0, 3.0, 1.0, 'skull')
        box(m, e, s, 6.6, 40.5, -4.1, 0.7, 0.7, 0.4, ROUGE)
        box(m, e, s, 7.7, 40.5, -4.1, 0.7, 0.7, 0.4, ROUGE)
        for k in range(3):
            m.horn(e, [s * (5.4 + k * 1.3), 44.0, -1.8 + k * 1.8], [s * 0.5, 1, 0.1 * k], 3.6 - k * 0.6, 1.2, 'horn', parts=2)
        # manche large sur le haut du bras
        box(m, e, s, 4.3, 30.5, -3.6, 4.4, 9.5, 5.2, 'robe_noire')
        box(m, e, s, 4.1, 30.0, -3.9, 4.8, 1.2, 5.8, 'or_sombre')
        # bracelet d'or sur l'avant-bras, rubis
        b = 'bracelet_' + cote
        cadre(f, b, cote + 'arm1', av0)
        box(m, b, s, 5.0, 32.6, -8.2, 2.0, 4.2, 3.2, 'or_sombre')
        box(m, b, s, 7.0, 34.0, -7.1, 0.4, 1.2, 1.0, ROUGE)
    # les yeux et les bagues d'origine brillent aussi
    f.lueur(fidele.rouge)
    f.lueur(fidele.violet)
    f.fabriquer()
    return f
