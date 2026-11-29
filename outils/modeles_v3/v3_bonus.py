"""Igrogne, Beezdardar et Mouton verdoyant, V3 : les modeles du joueur avec du vrai volume en plus
(crocs de sabre, criniere, griffes ; yeux a facettes, collerette, anneaux, 2e paire d'ailes ;
toison bouclee, cornes en spirale, sabots). Ses animations restent celles qui pilotent les os d'origine.
"""
import commun  # noqa: F401
import matieres  # noqa: F401
import fidele
from fidele import Fidele, cadre
from dragon import box

M = Fidele.matiere


def igrogne():
    f = Fidele('igrogne_v2', 'igrogne', 'texture_igrogne.png')
    m = f.m
    ORANGE = M('ig_orange', (214, 132, 16))
    ORANGE_S = M('ig_orange_sombre', (150, 84, 8))
    CREME = M('ig_creme', (226, 196, 120))
    IVOIRE = M('ig_ivoire', (240, 232, 206))
    ROSE = M('ig_rose', (210, 120, 120))
    NOIR = M('ig_noir', (30, 22, 14))
    # crocs de sabre et petites dents
    for x in (-2.3, 1.4):
        m.cube('head', [x, 0.6, -25.7], [0.9, 3.6, 0.9], IVOIRE)
        m.cube('head', [x + 0.2, -0.2, -25.5], [0.5, 0.8, 0.5], IVOIRE)
    for x in (-1.6, -0.2, 0.9):
        m.cube('machoir', [x, 3.9, -25.9], [0.6, 0.6, 0.5], IVOIRE)
    # truffe
    m.cube('head', [-1.0, 6.4, -26.4], [2.0, 1.0, 0.6], NOIR)
    # criniere : touffes autour du visage, plus touffue sur le haut
    for x, y, dx, dy, L in ((-6, 12.5, -0.6, 1, 3.2), (6, 12.5, 0.6, 1, 3.2), (-3, 13, -0.2, 1, 3.6), (3, 13, 0.2, 1, 3.6), (0, 13, 0, 1, 3.8),
                            (-6.2, 8, -1, 0.3, 2.8), (6.2, 8, 1, 0.3, 2.8), (-6, 3.5, -1, -0.3, 2.4), (6, 3.5, 1, -0.3, 2.4)):
        m.horn('head', [x, y, -16.2], [dx, dy, 0.4], L, 2.2, CREME, parts=3)
    # oreilles : interieur rose
    for o in ('lroreil', 'roreil'):
        c0 = m.by_name[o].cubes[0]
        cadre(f, o + '_in', o, c0)
        x = c0.origin[0]
        m.cube(o + '_in', [x + 0.8, 10.2, -20.3], [2.4, 2.4, 0.3], ROSE)
    # epines du dos plus grosses (le long de body4, body3 et body5)
    for z in (-3.0, 0.0, 3.0, 6.0):
        m.horn('body4', [0, 15.6, z], [0, 1, 0.5], 4.0, 1.6, CREME, parts=3)
    for z in (6.0, 9.0):
        m.horn('body6', [0, 12.8, z], [0, 1, 0.6], 3.0, 1.4, CREME, parts=2)
    # epaules musclees
    for s, b in ((1, 'larm'), (-1, 'rarm')):
        c0 = m.by_name[b].cubes[0]
        cadre(f, 'epaule_' + b, b, c0)
        box(m, 'epaule_' + b, s, 4.7, 7.0, -14.8, 4.6, 3.0, 4.8, ORANGE)
        box(m, 'epaule_' + b, s, 5.4, 9.8, -14.4, 3.2, 0.8, 4.0, ORANGE_S)
    # cuisses
    for s, b in ((1, 'llegs'), (-1, 'rlegs')):
        c0 = m.by_name[b].cubes[0]
        cadre(f, 'cuisse_' + b, b, c0)
        box(m, 'cuisse_' + b, s, 4.6, 9.5, 8.2, 4.8, 4.0, 5.8, ORANGE)
    # griffes recourbees
    for patte in ('larm4', 'rarm4', 'llegs4', 'rlegs4'):
        for c in list(m.by_name[patte].cubes):
            if c.mat == 'old' and c.size[0] <= 1.01:
                x, y, z = c.origin
                m.horn(patte, [x + 0.5, y + 0.6, z], [0, -0.4, -1], 1.8, 0.8, IVOIRE, bend=(20, 0, 0), parts=2)
    # touffe de queue plus fournie
    cadre(f, 'touffe', 'tail6', m.by_name['tail6'].cubes[0])
    for dx, dy in ((-1, 0), (1, 0), (0, 1), (0, -1), (-0.7, 0.7), (0.7, 0.7)):
        m.horn('touffe', [dx * 1.5, 4.2 + dy * 1.5, 55], [dx, dy, 0.9], 4.0, 1.8, CREME, parts=2)
    f.lueur(lambda rgb, a: (rgb[..., 0] > 200) & (rgb[..., 1] > 190) & (rgb[..., 2] < 60))
    f.fabriquer()
    return f


def beezdardar():
    f = Fidele('beezdardar_v2', 'beezdardar', 'texture_beezdardar.png')
    m = f.m
    JAUNE = M('bz_jaune', (206, 172, 10))
    JAUNE_C = M('bz_jaune_clair', (236, 206, 60))
    NOIR = M('bz_noir', (22, 18, 12))
    OEIL = M('bz_oeil', (220, 30, 30), lumineux=True)
    # gros yeux a facettes sur les cotes de la tete (devant = +z ici)
    for s in (1, -1):
        box(m, 'head', s, 3.4, 6.6, 13.6, 1.6, 5.2, 4.2, OEIL)
        box(m, 'head', s, 3.8, 7.2, 14.2, 1.4, 4.0, 3.0, 'oeil_abeille')
    # poils jaunes : collerette et dessus du thorax
    m.cube('body', [-6.0, 6.0, 10.6], [12.0, 11.0, 2.6], JAUNE)
    m.cube('body', [-4.6, 15.6, -2.0], [9.2, 1.6, 12.0], JAUNE_C)
    m.cube('body', [-5.6, 9.0, -3.6], [11.2, 6.0, 1.2], JAUNE)
    # anneaux en relief sur l'abdomen
    for z in (-9.0, -17.0, -25.0):
        m.cube('abdomen', [-9.6, 4.4, z], [19.2, 17.2, 2.4], NOIR)
    # dard plus long, en deux segments
    m.cube('abdomen', [-1.4, 8.6, -45.0], [2.8, 2.8, 3.0], NOIR)
    m.cube('abdomen', [-0.5, 9.5, -49.0], [1.0, 1.0, 4.2], NOIR)
    # pinces : mandibules plus epaisses
    for md, s in (('Rmendibule', -1), ('Lmendibule', 1)):
        c0 = m.by_name[md].cubes[0]
        m.cube(md, [c0.origin[0] + 1.0, 0.0, 14.6], [3.0, 3.0, 0.8], NOIR)
    f.lueur(fidele.rouge)
    f.fabriquer()
    return f


def mouton(tondu=False):
    src = 'MoutonverdoyantTonduRenderer.java.txt' if tondu else 'MoutonVerdoyantRenderer.java.txt'
    tex = 'texture_mouton_verdoyant_tondu.png' if tondu else 'texture_mouton_verdoyant.png'
    f = Fidele('mouton_verdoyant_v2' + ('_tondu' if tondu else ''), src, tex)
    m = f.m
    LAINE = M('mt_laine', (226, 236, 236))
    LAINE_S = M('mt_laine_ombre', (196, 210, 212))
    CORNE = M('mt_corne', (110, 38, 6))
    CORNE_C = M('mt_corne_claire', (150, 64, 18))
    SABOT = M('mt_sabot', (70, 58, 54))
    PEAU = M('mt_peau', (214, 196, 188))
    if not tondu:
        # toison bouclee : boucles sur le dos, les flancs et l'arriere
        for x, z in ((-5, -10), (0, -10), (-3, -5), (2, -5), (-5, 0), (0, 0), (-3, 5), (2, 5), (-5, 9), (0, 9)):
            m.cube('body', [x + 0.5, 16.6, z], [4.6, 2.0, 4.4], LAINE if (x + z) % 2 else LAINE_S)
        for s in (1, -1):
            for y, z in ((7, -9), (11, -4), (7, 1), (11, 6), (7.5, 9)):
                box(m, 'body', s, 6.8 if s > 0 else 5.8, y, z, 1.4, 4.2, 4.4, LAINE_S)
        m.cube('body', [-4.5, 7, 11.8], [10, 9, 1.4], LAINE_S)
        m.cube('body', [-4.5, 7, -12.2], [10, 9, 1.2], LAINE_S)
        # bonnet de laine sur la tete
        m.cube('head', [-3.4, 17.4, -15.2], [6.8, 1.8, 5.4], LAINE)
        m.cube('head', [-2.2, 18.8, -14.4], [4.4, 1.0, 3.4], LAINE_S)
        # queue de laine
        m.cube('body', [-1.0, 13, 12.0], [3, 3, 2.4], LAINE)
    else:
        m.cube('body', [-0.5, 13, 11.0], [2, 2, 1.6], PEAU)
    # sabots
    for leg in ('llegs', 'llegs1', 'llegs2', 'rlegs', 'rlegs1', 'rlegs2'):
        c0 = m.by_name[leg].cubes[0]
        x, y, z = c0.origin
        m.cube(leg, [x - 0.2, -0.05, z - 0.2], [3.4, 1.2, 3.4], SABOT)
    f.fabriquer(grain=0.012, contours=None)
    return f
