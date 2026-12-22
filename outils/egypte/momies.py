"""Les morts d'Egypte : soldat momie (fantassin decharne) et gardien du tombeau (colosse a masque d'or qui porte
le couvercle de son propre sarcophage en bouclier).  La flamme des ames brille entre leurs bandes."""
import math
from geo import Model
from formes_egypte import (P, cote, plume, seg, octo, bloc, khepesh, disque, ousekh, uraeus, nemes, crane, main_)


def pan(m, b, p, d, L, w, mat='g_lin_sale', droit=False):
    """Bande de lin qui pend ou flotte."""
    m.segment(b, p, d, L, 0.4 if droit else w, w if droit else 0.4, mat)


def jambe(m, s, hanche, genou, cheville, w, mat, os_=False, e=1.0):
    cu, ti = 'cuisse_' + cote(s), 'tibia_' + cote(s)
    m.bone(cu, 'root', hanche)
    if os_:
        seg(m, cu, hanche, genou, 1.8, 1.8, 'g_os')
        bloc(m, cu, genou, [2.8, 2.6, 2.8], 'g_os')
    else:
        octo(m, cu, hanche, genou, w, w * 1.1, mat)
    m.bone(ti, cu, genou)
    octo(m, ti, genou, cheville, w * 0.8, w * 0.9, mat)
    m.cube(ti, [cheville[0] - 1.7 * e, 0, cheville[2] - 4.6 * e], [3.4 * e, 1.9 * e, 6.4 * e], mat)
    for k in range(3):
        m.cube(ti, [cheville[0] + (-1.5 + k * 1.1) * e, 0, cheville[2] - 5.6 * e], [0.9 * e, 1.1 * e, 1.4 * e], 'g_os')


def soldat():
    m = Model('soldat_momie')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 14.5, 0])
    c = 'corps'
    B, BA = 'g_bande', 'g_bande_ame'
    jambe(m, 1, [2.6, 14.5, 0.4], [3.4, 8, -1.8], [3.2, 1.4, 1.2], 3.4, 'g_bande_sale')
    jambe(m, -1, [-2.6, 14.5, 0.4], [-3.6, 7.8, 0.2], [-3.4, 1.4, 3.6], 3.4, B)
    # bassin et taille creuse, cage thoracique ouverte d'un cote
    octo(m, c, [0, 13, 0.6], [0, 16.6, 0.4], 8.0, 5.4, 'g_bande_sale')
    octo(m, c, [0, 16, 0.6], [0, 20.6, 1.0], 5.2, 4.2, BA)
    m.bone('buste', c, [0, 20, 1])
    b = 'buste'
    octo(m, b, [0, 20, 1.0], [0, 28.4, -0.6], 9.6, 6.4, BA, k=0.8)
    for k in range(4):                                                 # cotes a nu, ame derriere
        y = 21.4 + k * 1.8
        seg(m, b, [-0.4, y, -3.0 - k * 0.36], [-4.9, y + 0.7, -1.9 - k * 0.36], 0.8, 1.0, 'g_os')
        seg(m, b, [-4.9, y + 0.7, -1.9 - k * 0.36], [-5.2, y + 1.2, 1.6 - k * 0.36], 0.8, 1.0, 'g_os')
    m.cube(b, [-4.4, 21.2, -3.2], [3.6, 6.6, 1.2], 'g_ame', pivot=[-2, 24, -2.6], rotation=[10, 0, 0])
    seg(m, b, [5.2, 28.6, -2.8], [-3.6, 20.6, -2.6], 3.0, 1.2, B)        # bandes croisees
    seg(m, b, [5.2, 27.6, 3.2], [-4.6, 20.0, 4.4], 3.0, 1.0, B)
    for s in (1, -1):
        bloc(m, b, P(s, 5.6, 28.4, -0.4), [4.0, 3.6, 4.6], B if s > 0 else 'g_os', (0, 0, s * -14))
    # demi-collier casse, epauliere de bronze
    ousekh(m, b, 30.0, -0.6, 2.8, 2.6, L=3.8, n=12)
    for k in range(3):
        m.segment('buste', P(1, 4.0 + k * 0.9, 31.4 - k * 1.4, -0.4), [1, -0.35 - k * 0.2, 0], 5.0, 6.0 - k * 0.4, 1.0, ('g_vert', 'g_or_use', 'g_vert')[k])
    # bras gauche : bouclier rond de cuir ; bras droit : os nu
    m.bone('bras_l', b, [6.4, 28, -0.4])
    octo(m, 'bras_l', [6.4, 28, -0.4], [8.6, 21.4, 0.6], 3.0, 3.2, B)
    m.bone('avbras_l', 'bras_l', [8.6, 21.4, 0.6])
    octo(m, 'avbras_l', [8.6, 21.4, 0.6], [8.8, 18.8, -5.0], 2.6, 2.8, BA)
    main_(m, 'avbras_l', [8.8, 18.8, -5.0], [0, -0.3, -1], 1, 'g_bande_sale', 'g_griffe', 0.75)
    m.bone('bouclier', 'avbras_l', [9.4, 19.4, -6.4], (0, -22, 0))
    x, y, z = 9.4, 19.4, -8.2
    for dy, w, hh in ((-8, 3.4, 2.4), (-5.6, 5.0, 8.6), (3.0, 4.2, 2.2), (5.2, 2.8, 1.8)):
        m.cube('bouclier', [x - w - 0.5, y + dy - 0.3, z + 0.4], [2 * w + 1, hh + 0.6, 0.8], 'g_or_use')
        m.cube('bouclier', [x - w, y + dy, z - 0.2], [2 * w, hh, 1.0], 'g_nemes_mort')
    disque(m, 'bouclier', [x, y - 1.2, z - 0.5], 2.2, 'g_ame', 'g_or_use', 1.0)
    for s in (1, -1):
        for k in range(3):
            a = math.radians(-14 + k * 24)
            plume(m, 'bouclier', [x + s * 1.8, y - 1.6 + k * 0.5, z - 0.5 - k * 0.05], [s * math.cos(a), math.sin(a), 0], 4.8, 1.8, 'g_pl_turquoise', droit=True)
    m.bone('bras_r', b, [-6.4, 28, -0.4])
    seg(m, 'bras_r', [-6.4, 28.4, -0.4], [-9.0, 22.0, 1.2], 1.6, 1.6, 'g_os')
    bloc(m, 'bras_r', [-9.0, 22, 1.2], [2.4, 2.4, 2.4], 'g_os')
    seg(m, 'bras_r', [-7.0, 27.0, 0], [-7.8, 25.0, 0.4], 2.4, 2.4, B)
    m.bone('avbras_r', 'bras_r', [-9.0, 22, 1.2])
    for o in (0.7, -0.7):
        seg(m, 'avbras_r', [-9.0, 21.8 + o, 1.2], [-9.8, 20.0 + o * 0.7, -5.0], 0.9, 0.9, 'g_os')
    seg(m, 'avbras_r', [-9.4, 20.9, -1.8], [-9.7, 20.2, -4.4], 2.6, 2.8, 'g_or_use')
    main_(m, 'avbras_r', [-9.8, 20.0, -5.0], [0, -0.2, -1], -1, 'g_os', 'g_griffe', 0.75)
    pan(m, 'avbras_r', [-9.4, 19.6, -2.4], [0.1, -1, 0.2], 7, 2.0)
    m.bone('arme', 'avbras_r', [-10, 19.4, -7])
    khepesh(m, 'arme', [-10, 19.4, -7.0], [0, 0.92, -0.4], [0, -0.4, -0.92], 0.86, 'g_vert', 'g_ebene', 'g_or_use')
    # ceinture et pagne en lambeaux
    m.cube(c, [-4.6, 14.4, -3.0], [9.2, 2.0, 6.8], 'g_cuir')
    m.cube(c, [-1.6, 13.8, -3.7], [3.2, 3.2, 1.2], 'g_or_use')
    m.bone('pagne', c, [0, 14.6, -2.6])
    m.segment('pagne', [0, 14.8, -3.2], [0, -1, -0.14], 10, 4.2, 0.5, 'g_lin_sale')
    for s in (1, -1):
        m.segment('pagne', P(s, 3.4, 14.8, -2.6), [s * 0.18, -1, -0.1], 8, 3.4, 0.5, 'g_lin')
        m.segment(c, P(s, 4.4, 14.8, 0.4), [s * 0.24, -1, 0.08], 8.4, 0.5, 5.6, 'g_lin_sale')
        m.segment(c, P(s, 2.4, 14.8, 3.4), [s * 0.08, -1, 0.3], 9.4, 4.8, 0.5, 'g_lin')
    # tete voutee vers l'avant
    m.bone('cou', b, [0, 29, -1.4])
    octo(m, 'cou', [0, 28.4, -0.8], [0, 32.4, -2.6], 3.2, 3.2, 'g_bande_sale')
    m.bone('tete', 'cou', [0, 32, -2.6])
    crane(m, 'tete', 31.4, 0.4, 0.86)
    h = 'tete'
    seg(m, h, [-3.8, 38.4, -7.2], [3.9, 35.0, -7.4], 2.4, 0.9, B)             # bande sur un oeil
    m.cube(h, [-3.7, 37.0, -6.8], [7.4, 2.8, 7.9], B)
    m.cube(h, [-3.1, 39.5, -6.0], [6.2, 0.9, 6.4], 'g_bande_sale')
    m.cube(h, [-3.6, 32.4, -1.8], [7.2, 5.0, 2.9], 'g_bande_sale')
    m.cube(h, [-3.95, 37.4, -7.1], [7.9, 1.2, 7.0], 'g_or_use')
    uraeus(m, h, [0, 37.8, -7.2], 0.55, 'g_or_use', 'g_ame')
    m.bone('bandes', h, [0, 36, 1])
    pan(m, 'bandes', [1.2, 36.6, 1.0], [0.3, -0.35, 1], 12, 2.4, 'g_lin')
    pan(m, 'bandes', [-1.0, 35.2, 1.0], [-0.25, -0.7, 1], 10, 2.2, 'g_lin_sale')
    pan(m, 'avbras_l', [9.0, 19.6, -1.6], [0.2, -1, 0.35], 8, 2.2, 'g_lin')
    pan(m, b, [3.6, 24, 4.0], [0.2, -0.6, 1], 9, 2.4, 'g_lin_sale')
    return m


def masque(m, h, y, z, e=1.0, ame='g_oeil_ame', chair='e_or'):
    """Masque funeraire d'or.  (y, z) : menton et face avant ; largeur 9 e, hauteur 11 e."""
    def c(x0, y0, z0, w, hh, d, mat, rot=None):
        o = [x0 * e, y + y0 * e, z + z0 * e]
        t = [w * e, hh * e, d * e]
        m.cube(h, o, t, mat, **(dict(pivot=[o[k] + t[k] / 2 for k in range(3)], rotation=rot) if rot else {}))
    c(-4.5, 3, 0, 9, 8, 8, chair)
    c(-3.7, 0.4, 0.1, 7.4, 3, 7, chair)
    c(-0.8, 3.6, -1.3, 1.6, 4.2, 1.6, chair)                                  # nez
    c(-1.2, 3.4, -1.0, 2.4, 1.2, 1.2, chair)
    c(-1.7, 1.7, -0.6, 3.4, 0.7, 0.9, 'g_cornaline')                         # bouche
    c(-1.4, 1.1, -0.5, 2.8, 0.6, 0.8, chair)
    for s in (1, -1):
        m.mirror_group('msq')
        c(1.0 if s > 0 else -3.8, 6.2, -0.35, 2.8, 1.5, 0.5, 'g_noir')
        c(1.6 if s > 0 else -3.0, 6.4, -0.6, 1.4, 1.1, 0.5, ame)
        seg(m, h, P(s, 0.9 * e, y + 8.4 * e, z - 0.4 * e), P(s, 4.6 * e, y + 8.7 * e, z - 0.1 * e), 0.8 * e, 0.8 * e, 'g_lapis')     # sourcil
        seg(m, h, P(s, 3.6 * e, y + 6.6 * e, z - 0.2 * e), P(s, 4.7 * e, y + 6.0 * e, z + 1.4 * e), 0.7 * e, 0.7 * e, 'g_lapis')     # fard
        c(2.1 if s > 0 else -3.9, 3.4, -0.5, 1.8, 2.0, 0.8, chair, [0, 0, s * 12])                                                     # pommette
        m.mirror_group(None)


def barbe(m, h, y, z, L, e=1.0):
    p = [0, y, z]
    for k in range(5):
        _, p = m.segment(h, p, [0, -1, -0.12 - k * 0.1], L / 5, (1.7 + k * 0.12) * e, (1.7 + k * 0.12) * e, 'g_lapis' if k % 2 == 0 else 'e_or')
    m.segment(h, p, [0, -0.6, -1], 1.8 * e, 2.2 * e, 1.6 * e, 'e_or')


def gardien():
    m = Model('gardien_tombeau')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 20, 0])
    c = 'corps'
    B, BA, BS = 'g_bande', 'g_bande_ame', 'g_bande_sale'
    jambe(m, 1, [5.0, 20, 0], [6.4, 11, -2.6], [6.2, 2.4, 0.6], 7.2, B, e=1.75)
    jambe(m, -1, [-5.0, 20, 0], [-6.6, 11, -0.4], [-6.6, 2.4, 3.2], 7.2, BA, e=1.75)
    for s in (1, -1):                                                   # jambieres
        t = 'tibia_' + cote(s)
        z = -1.4 if s > 0 else 1.0
        m.segment(t, P(s, 6.4, 12.4, z - 4.4), [0, -1, 0.26], 8.8, 5.6, 1.4, 'e_or')
        m.segment(t, P(s, 6.4, 11.4, z - 5.2), [0, -1, 0.26], 6.0, 2.4, 1.0, 'g_lapis')
        bloc(m, t, P(s, 6.4, 12.4, z - 4.4), [5.0, 4.0, 3.0], 'e_or', (0, 0, 45))
    octo(m, c, [0, 18, 0], [0, 23.6, 0], 15, 10.4, BS, k=0.8)
    octo(m, c, [0, 23, 0], [0, 29, -0.4], 12.6, 9.4, BA, k=0.8)
    m.bone('buste', c, [0, 28, 0])
    b = 'buste'
    octo(m, b, [0, 28, -0.4], [0, 40.6, -2.4], 20, 12.6, BA, k=0.82)
    seg(m, b, [8.6, 40.6, -7.0], [-7.4, 28.4, -5.6], 4.4, 1.6, B)
    seg(m, b, [-8.6, 40.6, -7.2], [7.4, 28.4, -5.8], 4.4, 1.2, BS)
    # scarabee de coeur, ailes sur la poitrine
    octo(m, b, [0, 30.6, -7.6], [0, 35.6, -8.2], 5.0, 3.0, 'g_turquoise')
    m.cube(b, [-1.6, 35.6, -9.0], [3.2, 1.8, 2.0], 'e_or')
    disque(m, b, [0, 39.6, -9.4], 2.2, 'g_ame', ep=1.2)
    for s in (1, -1):
        m.mirror_group('ail')
        for r, (mat, L) in enumerate((('g_pl_lapis', 10.5), ('g_pl_turquoise', 8), ('g_pl_or', 5.6))):
            for k in range(4):
                a = math.radians(-20 + k * 17)
                plume(m, b, P(s, 1.8, 32.6 + k * 0.7, -8.0 - r * 0.4 - k * 0.05), [s * math.cos(a), math.sin(a), 0.16], L, 2.8, mat, droit=True)
        # epaules : trois lames et tete de cobra
        e = 'bras_' + cote(s)
        m.bone(e, b, P(s, 11.4, 38.6, -1.6))
        for k, mt in enumerate(('e_or', 'g_nemes', 'e_or2', 'g_lapis')):
            m.segment(e, P(s, 7.6 + k * 1.1, 43.6 - k * 2.0, -1.6), [s, -0.34 - k * 0.24, 0], 9.6 - k * 0.6, 12.4 - k * 0.8, 1.6, mt)
        m.mirror_group(None)
        uraeus(m, e, P(s, 14.4, 43.0, -2.2), 1.15, 'e_or', 'g_ame')
    ousekh(m, b, 43.6, -1.4, 5.0, 4.4, L=6.6, n=14)
    # bras gauche et couvercle de sarcophage
    octo(m, 'bras_l', [11.6, 38.6, -1.6], [14.6, 28.6, -0.4], 7.2, 7.4, B)
    m.bone('avbras_l', 'bras_l', [14.6, 28.6, -0.4])
    octo(m, 'avbras_l', [14.6, 28.6, -0.4], [14.6, 24.6, -9.0], 6.2, 6.6, BA)
    main_(m, 'avbras_l', [14.6, 24.6, -9.0], [0, -0.3, -1], 1, BS, 'g_griffe', 1.3)
    sarcophage(m, 'avbras_l', [16.0, 24.4, -14.0])
    octo(m, 'bras_r', [-11.6, 38.6, -1.6], [-15.4, 28.6, 0.6], 7.2, 7.4, BA)
    m.bone('avbras_r', 'bras_r', [-15.4, 28.6, 0.6])
    octo(m, 'avbras_r', [-15.4, 28.6, 0.6], [-16.6, 24.4, -8.4], 6.2, 6.6, B)
    seg(m, 'avbras_r', [-15.9, 26.8, -3.2], [-16.5, 24.9, -7.4], 7.4, 7.8, 'e_or')
    seg(m, 'avbras_r', [-16.05, 26.2, -4.4], [-16.3, 25.5, -6.0], 7.9, 8.3, 'g_lapis')
    main_(m, 'avbras_r', [-16.6, 24.4, -8.4], [0, -0.3, -1], -1, BS, 'g_griffe', 1.35)
    m.bone('arme', 'avbras_r', [-17.2, 23.2, -12])
    khepesh(m, 'arme', [-17.2, 23.2, -12.0], [0, 0.95, -0.3], [0, -0.3, -0.95], 1.6, 'g_bronze', 'g_ebene', 'e_or', 4.0)
    # ceinture, pagne
    m.cube(c, [-8.6, 19.6, -6.4], [17.2, 3.0, 12.8], 'e_or')
    m.cube(c, [-8.9, 20.5, -6.7], [17.8, 1.2, 13.4], 'g_lapis')
    m.bone('pagne', c, [0, 20, -6.4])
    m.segment('pagne', [0, 20.4, -7.0], [0, -1, -0.16], 15, 6.4, 0.7, 'g_lin_bleu')
    disque(m, 'pagne', [0, 21.0, -7.4], 2.6, 'g_ame', ep=1.3)
    for s in (1, -1):
        m.mirror_group('pg')
        m.segment('pagne', P(s, 5.6, 20.2, -6.2), [s * 0.14, -1, -0.12], 11, 5.8, 0.6, 'g_lin')
        m.segment(c, P(s, 8.4, 20.2, 0), [s * 0.26, -1, 0.06], 12, 0.6, 10.4, 'g_lin_sale')
        m.segment(c, P(s, 4.0, 20.2, 6.0), [s * 0.06, -1, 0.2], 14, 8.0, 0.6, 'g_lin')
        m.mirror_group(None)
    pan(m, b, [6, 36, 4.6], [0.3, -0.7, 1], 14, 3.2, 'g_lin')
    pan(m, b, [-5, 33, 5.0], [-0.2, -0.8, 1], 12, 3.0, 'g_lin_sale')
    pan(m, 'avbras_r', [-16, 24, -4], [-0.1, -1, 0.3], 11, 2.8, 'g_lin')
    # tete : masque d'or fendu et nemes
    m.bone('tete', b, [0, 43, -2.6])
    h = 'tete'
    octo(m, h, [0, 40.6, -2], [0, 46, -3], 7, 7, BS)
    masque(m, h, 44.4, -8.4, 0.95)
    nemes(m, h, 54.6, -8.0, 9.4, 8.6, 4.4, pans=9.6, evase=1.5)
    uraeus(m, h, [0, 55.4, -8.6], 0.95, 'e_or', 'g_ame')
    barbe(m, h, 45.0, -7.4, 7.0, 0.95)
    for p, q in (([-3.6, 54, -8.7], [-2.4, 51.6, -8.9]), ([-2.4, 51.6, -8.9], [-3.4, 49.6, -8.9]), ([-3.4, 49.6, -8.9], [-1.8, 47.0, -8.9])):
        seg(m, h, p, q, 0.6, 0.6, 'g_ame', 0.2)                                    # fissure ou l'ame filtre
    return m


def sarcophage(m, par, c):
    """Couvercle de sarcophage : silhouette d'epaules et de pieds, visage d'or, bras croises, colonne de signes."""
    b = 'bouclier'
    x, y, z = c
    m.bone(b, par, c, (0, -20, 0))
    rangs = [(-21, 5.2, 4), (-17, 5.8, 6), (-11, 6.8, 7), (-4, 8.0, 7), (3, 9.0, 6), (9, 7.6, 2.4), (11.4, 5.8, 7.4), (18.8, 4.6, 1.8)]
    for i, (dy, w, hh) in enumerate(rangs):
        m.cube(b, [x - w - 0.9, y + dy - 0.4, z + 0.8], [2 * w + 1.8, hh + 0.8, 2.0], 'e_or')
        m.cube(b, [x - w + 0.3, y + dy, z - 0.8], [2 * w - 0.6, hh + 0.05, 2.0], 'g_nemes' if i in (0, 6, 7) else 'g_lapis')
    m.cube(b, [x - 2.8, y - 17, z - 1.6], [5.6, 17.6, 1.6], 'g_calc_rune')
    for s in (1, -1):
        seg(m, b, [x + s * 3.1, y - 17, z - 1.2], [x + s * 3.1, y + 0.6, z - 1.2], 0.9, 1.6, 'e_or')
    for k in range(5):                                                        # collier
        for s in (1, -1):
            m.segment(b, [x + s * (0.4 + k * 1.3), y + 10.4 - k * 0.5, z - 1.5], [s * 0.16 * k, -1, 0], 4.4, 1.6, 0.8, 'g_ousekh')
    for s in (1, -1):                                                         # bras croises, crosse et fleau
        seg(m, b, [x + s * 7.0, y + 4.6, z - 1.8], [x - s * 3.2, y + 2.0, z - 2.2], 2.4, 1.8, 'e_or')
        seg(m, b, [x - s * 3.4, y + 0.6, z - 2.8], [x - s * 5.6, y + 8.8, z - 2.6], 0.9, 0.9, 'g_turquoise' if s > 0 else 'g_cornaline')
    m.cube(b, [x - 2.9, y + 11.8, z - 2.8], [5.8, 6.4, 2.6], 'e_or')
    m.cube(b, [x - 0.5, y + 13.4, z - 3.5], [1.0, 2.4, 1.0], 'e_or')
    m.cube(b, [x - 1.0, y + 12.6, z - 3.1], [2.0, 0.5, 0.6], 'g_cornaline')
    for s in (1, -1):
        m.cube(b, [x + s * 1.6 - 0.8, y + 15.2, z - 3.1], [1.6, 0.8, 0.6], 'g_ame')
        seg(m, b, [x + s * 3.8, y + 18.4, z - 1.4], [x + s * 4.8, y + 9.6, z - 1.4], 1.8, 2.0, 'g_nemes')
