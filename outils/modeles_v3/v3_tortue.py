"""Reine des tortues, V3 : sa petite reine (peau verte, robe violette, couronne d'or, carapace orange,
marteau d'or) avec plus de volume : carapace bombee a ecailles, bec, couronne a rubis, jupe evasee,
ceinture et col d'or, manches bouffantes, bottes, marteau royal.
"""
import commun  # noqa: F401
import matieres  # noqa: F401
import fidele
from fidele import Fidele
from dragon import box

M = Fidele.matiere
PEAU = M('t_peau', (24, 160, 56))
PEAU_S = M('t_peau_sombre', (12, 110, 40))
BEC = M('t_bec', (196, 176, 70))
ROBE = M('t_robe', (150, 62, 180))
ROBE_C = M('t_robe_claire', (186, 86, 210))
ROBE_S = M('t_robe_sombre', (96, 20, 130))
OR = M('t_or', (222, 178, 40))
OR_S = M('t_or_sombre', (160, 116, 20))
ORANGE = M('t_carapace', (226, 98, 12))
ORANGE_S = M('t_carapace_sombre', (150, 56, 8))
BRUN = M('t_joint', (90, 38, 10))
RUBIS = M('t_rubis', (230, 30, 40), lumineux=True)
GRIS = M('t_manche', (118, 112, 119))


def build(variante='reine'):
    src = 'TortuereineRenderer.java.txt' if variante == 'reine' else 'ReinetortueavecdressRenderer.java.txt'
    tex = 'texture_tortue_reine.png' if variante == 'reine' else 'texture_tortue_reine_with_dress.png'
    f = Fidele('reine_tortue' + ('' if variante == 'reine' else '_robe'), src, tex)
    fidele.ajouter_racine(f)
    m = f.m

    # ------------------------------------------------------------- carapace bombee
    c = 'carapace'
    # cadre : bord epais tout autour de la plaque
    m.cube(c, [-4.6, 2.6, 2.0], [9.2, 0.8, 2.0], ORANGE_S)
    m.cube(c, [-4.6, 12.6, 2.0], [9.2, 0.8, 2.0], ORANGE_S)
    for s in (1, -1):
        box(m, c, s, 4.0, 3.4, 2.0, 0.6, 9.2, 2.0, ORANGE_S)
    # trois etages d'ecailles
    f.cube(c, [-3.6, 3.6, 4.0], [7.2, 8.8, 0.8], (226, 98, 12), 'plaques')
    f.cube(c, [-2.6, 4.6, 4.8], [5.2, 6.8, 0.8], (236, 120, 24), 'plaques')
    f.cube(c, [-1.4, 5.8, 5.6], [2.8, 4.4, 0.7], (246, 140, 40), 'plaques')
    m.cube(c, [-0.4, 4.2, 6.1], [0.8, 7.6, 0.5], BRUN)
    # petites pointes d'ecaille sur le bord
    for yy in (4.0, 6.8, 9.6):
        for s in (1, -1):
            box(m, c, s, 4.6, yy, 2.4, 0.7, 1.6, 1.2, ORANGE)

    # ------------------------------------------------------------- tete : bec, joues, couronne
    h = 'head'
    m.cube(h, [-1.2, 10.6, -3.6], [2.4, 1.0, 1.0], BEC)
    m.cube(h, [-2.3, 11.2, -1.6], [4.6, 1.6, 3.2], PEAU)
    # couronne : bandeau d'or et rubis, pointes plus hautes
    m.cube(h, [-2.4, 15.0, -2.4], [4.8, 1.2, 4.8], OR_S)
    m.cube(h, [-2.6, 14.8, -2.6], [5.2, 0.5, 5.2], OR)
    for x, z in ((-2.3, -2.3), (1.5, -2.3), (-2.3, 1.5), (1.5, 1.5)):
        m.cube(h, [x, 16.2, z], [0.8, 2.6, 0.8], OR)
        m.cube(h, [x + 0.1, 18.8, z + 0.1], [0.6, 0.6, 0.6], RUBIS)
    m.cube(h, [-0.6, 15.2, -2.9], [1.2, 1.2, 0.5], RUBIS)
    m.cube(h, [-0.4, 19.0, -2.2], [0.8, 1.6, 0.8], OR)

    # ------------------------------------------------------------- corps : col, ceinture, jupe evasee
    b = 'body'
    m.cube(b, [-2.6, 9.6, -1.6], [5.2, 0.8, 3.6], OR)
    m.cube(b, [-3.3, 7.2, -1.3], [6.6, 0.8, 3.6], OR_S)
    m.cube(b, [-0.6, 6.9, -1.6], [1.2, 1.2, 0.4], RUBIS)
    m.cube(b, [-3.4, 3.2, -1.5], [6.8, 2.0, 3.8], ROBE)
    m.cube(b, [-3.7, 2.5, -1.8], [7.4, 0.8, 4.3], ROBE_S)
    m.cube(b, [-3.8, 2.3, -1.9], [7.6, 0.3, 4.5], OR)
    # traine de la robe
    m.cube(b, [-3.0, 2.4, 1.4], [6.0, 1.4, 1.4], ROBE_C)

    # ------------------------------------------------------------- bras : manches bouffantes, bracelets, mains
    for nom, s in (('cube_r1_r1', 1), ('cube_r1_r2', -1)):
        box(m, nom, s, 2.5, 8.4, -4.4, 2.0, 2.2, 2.8, ROBE_C)
        box(m, nom, s, 2.7, 7.0, -4.2, 1.6, 0.6, 2.4, OR)
        box(m, nom, s, 2.9, 5.5, -4.4, 1.2, 0.8, 0.8, PEAU_S)
    # marteau royal : tete plus grande, bandes d'or et rubis, pointe
    g = 'cube_r1_r1'
    m.cube(g, [1.8, 4.87, -13.2], [3.4, 3.4, 2.4], OR)
    m.cube(g, [1.6, 4.67, -12.3], [3.8, 3.8, 0.5], OR_S)
    m.cube(g, [5.2, 5.97, -12.6], [0.3, 1.2, 1.2], RUBIS)
    m.cube(g, [1.5, 5.97, -12.6], [0.3, 1.2, 1.2], RUBIS)
    m.cube(g, [3.0, 8.2, -12.5], [1.0, 1.2, 1.0], OR_S)
    for z in (-10.0, -7.2):
        m.cube(g, [2.8, 5.87, z], [1.4, 1.4, 0.5], OR_S)

    # ------------------------------------------------------------- bottes
    for leg, s in (('leftlegs', 1), ('rightlegs', -1)):
        box(m, leg, s, 0.8, 2.4, -1.2, 2.4, 0.6, 2.4, OR)
        box(m, leg, s, 0.9, -0.05, -2.4, 2.2, 0.9, 1.0, ROBE_S)
    # petite queue
    m.cube(b, [-0.5, 3.6, 2.6], [1, 1, 1.8], PEAU)
    f.lueur(fidele.rouge)
    f.fabriquer()
    return f
