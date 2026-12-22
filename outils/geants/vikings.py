"""Les geants vikings : le Jarl aux defenses de mammouth, la Guerriere au bouclier et le Berserker a l'ancre.

Des humains colossaux : dresses, nattes, armures et armes faites avec les restes de nos bateaux (mat, voile, ancre).
Unites : pixels (16 = un bloc) avant agrandissement ; sol a y = 0, avant vers -Z, cote +1 = os '_l'.
"""
import math
from geo import Model
import matieres_geants as MG
from matieres_geants import poils, peaux
from formes_geants import P, cote, plume, chaine, bloc, manteau, ceinture, tresse, poing, bouclier

PALETTES = {
    'jarl': dict(poils('v_barbe', (128, 48, 20), (188, 82, 32), (232, 142, 66)), **dict(
        poils('v_four', (96, 84, 80), (146, 134, 128), (222, 216, 212)), **dict(
            peaux('v_peau', (206, 164, 142), (224, 186, 162), (164, 116, 102), (192, 116, 98)),
            v_kilt=('tissu', (44, 62, 88), (24, 32, 50), (190, 146, 62), 'frange'), v_braie=('tissu', (74, 64, 60), (54, 46, 46), (98, 84, 74)),
            v_rune=('rune', (72, 78, 96), (178, 190, 210), (120, 226, 255)), v_regard=('regard', (222, 214, 206), (0, 0, 0), (110, 214, 255), 0.42),
            v_ecu=('ecu', (150, 34, 30), (34, 34, 42), (226, 214, 190), (218, 164, 62)), v_ecu2=('ecu', (40, 74, 120), (222, 210, 184), (226, 214, 190), (190, 60, 40)),
            v_ecu3=('ecu', (44, 92, 62), (212, 170, 70), (226, 214, 190), (236, 226, 200))))),
    'guerriere': dict(poils('v_barbe', (190, 144, 74), (228, 188, 108), (250, 228, 168)), **dict(
        poils('v_four', (196, 190, 184), (226, 222, 216), (250, 250, 250)), **dict(
            peaux('v_peau', (222, 182, 160), (236, 202, 180), (184, 134, 120), (222, 164, 144)),
            v_kilt=('tissu', (122, 30, 34), (74, 16, 26), (222, 178, 92), 'frange'), v_cape=('tissu', (122, 30, 34), (74, 16, 26), (222, 178, 92)), v_braie=('tissu', (60, 56, 70), (42, 40, 54), (84, 80, 96)),
            v_rune=('rune', (150, 160, 178), (238, 244, 252), (255, 214, 110)), v_regard=('regard', (232, 226, 220), (0, 0, 0), (96, 200, 255), 0.42),
            v_trait=('peau', (36, 92, 150), (28, 74, 128)), v_pigment=('pigment', (36, 92, 150), (64, 140, 200), 'bandes'),
            v_ecu=('ecu', (28, 66, 112), (226, 216, 194), (226, 214, 190), (214, 158, 58)), v_voile=('voile', (168, 38, 34), (226, 212, 184), 'x'),
            v_aile=('plume', (236, 236, 240), (206, 214, 228), (120, 140, 176)), v_aile2=('plume', (190, 200, 218), (150, 166, 194), (60, 76, 112))))),
    'berserker': dict(poils('v_barbe', (44, 36, 38), (74, 60, 58), (126, 106, 98)), **dict(
        poils('v_four', (74, 48, 34), (118, 80, 54), (176, 132, 92)), **dict(
            peaux('v_peau', (198, 152, 130), (216, 174, 150), (152, 104, 92), (184, 106, 90)),
            v_kilt=('tissu', (84, 66, 50), (58, 44, 36), (140, 112, 78), 'frange'), v_braie=('tissu', (66, 58, 54), (46, 40, 40), (92, 80, 70)),
            v_regard=('regard', (230, 214, 204), (0, 0, 0), (255, 120, 50), 0.42),
            v_trait=('lueur', (40, 140, 220), (120, 226, 255)), v_spirale=('pigment', (40, 140, 220), (120, 226, 255), 'spirale', 1), v_noeud=('pigment', (40, 140, 220), (120, 226, 255), 'entrelacs', 1),
            v_arbre=('pigment', (40, 140, 220), (120, 226, 255), 'arbre', 1), v_bandes=('pigment', (40, 140, 220), (120, 226, 255), 'bandes', 1),
            v_algue=('meche', (30, 58, 40), (52, 92, 54), (110, 146, 76)), v_coquille=('chapeau', (206, 196, 180), (150, 140, 130))))),
}


def palette(nom):
    MG.M.clear()
    MG.pose(MG.COMMUN)
    MG.pose(PALETTES[nom])


def squelette(m, ax, hx, y_ep=61):
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 36, 0])
    m.bone('torse', 'bassin', [0, 40, 0])
    m.bone('cou', 'torse', [0, 63, -1])
    m.bone('tete', 'cou', [0, 66, -2])
    m.bone('machoire', 'tete', [0, 69, -3])
    for s in (1, -1):
        c = cote(s)
        m.bone('cuisse_' + c, 'bassin', P(s, hx, 35, 0), (0, 0, s * 5))
        m.bone('tibia_' + c, 'cuisse_' + c, P(s, hx, 19, -1), (0, 0, -s * 3))
        m.bone('pied_' + c, 'tibia_' + c, P(s, hx, 4, 0), (0, 0, -s * 2))


def bras_os(m, s, ax, y_ep, r_bras, r_avbras, r_main=(0, 0, 0)):
    c = cote(s)
    m.bone('bras_' + c, 'torse', P(s, ax, y_ep, 0), r_bras)
    m.bone('avbras_' + c, 'bras_' + c, P(s, ax + 2, y_ep - 17, 0), r_avbras)
    m.bone('main_' + c, 'avbras_' + c, P(s, ax + 2, y_ep - 33, 0), r_main)


def jambes(m, hx, e=1.0, botte='v_four', acier=False):
    for s in (1, -1):
        c, t, p = ['%s_%s' % (n, cote(s)) for n in ('cuisse', 'tibia', 'pied')]
        m.mirror_group('ja')
        m.segment(c, P(s, hx, 38, 0), [0, -1, -0.06], 20, 10.4 * e, 11.4 * e, 'v_braie')
        m.segment(t, P(s, hx, 20.4, -1), [0, -1, 0.08], 18, 8.2 * e, 9.2 * e, 'v_braie')
        bloc(m, t, P(s, hx, 13.6, 0.8), [9.2 * e, 7.4, 9.8 * e], 'v_braie')                       # mollet
        for k in range(4):                                            # bandes croisees autour du mollet
            for g in (1, -1):
                bloc(m, t, P(s, hx, 16.0 - k * 3.0, 0.4), [9.8 * e, 1.1, 10.4 * e], 'v_sangle', (0, 0, g * 13))
        if acier:                                                     # genouillere
            bloc(m, t, P(s, hx, 19.6, -5.8 * e), [6.8, 7.2, 2.4], 'v_fer', (-8, 0, 0))
            bloc(m, t, P(s, hx, 19.6, -7.2 * e), [4.2, 4.2, 1.4], 'v_or', (-8, 0, 45))
        else:
            bloc(m, t, P(s, hx, 19.6, -5.2 * e), [7.2, 5.6, 2.2], 'v_cuir', (-8, 0, 0))
        for r in range(2):                                            # revers de fourrure
            manteau(m, t, P(s, hx, 9.2 - r * 2.8, 0.3), 4.4 * e, 4.8 * e, 9, 6.6, 4.8, (botte + '_m', botte + '_c'), 0.32, decale=0.5 * r)
        ceinture(m, t, P(s, hx, 8.4, 0.2), 5.0 * e, 5.4 * e, 1.6, 'v_sangle', n=10)
        bloc(m, p, P(s, hx, 2.6, -2.0), [8.6 * e, 5.2, 15.0], 'v_cuir2')
        bloc(m, p, P(s, hx, 2.0, -9.6), [7.6 * e, 4.0, 3.6], 'v_cuir2')
        bloc(m, p, P(s, hx, 0.5, -2.6), [9.4 * e, 1.0, 17.4], 'v_cuir')
        bloc(m, p, P(s, hx, 3.0, -10.4), [8.0 * e, 3.2, 3.0], 'v_fer' if acier else 'v_sangle')
        for k in range(3):
            plume(m, p, P(s, hx + (k - 1) * 2.8, 6.2, -4.0), [s * (k - 1) * 0.12, -0.5, -1], 6.4, 4.2, botte + '_c')
        m.mirror_group(None)


def torse(m, prof, mats):
    """prof = (ventre l, p), (cotes l, p), (poitrine l, p) ; mats du bas vers le haut."""
    (a, b_), (c, d), (e, f) = prof
    m.segment('bassin', [0, 32, 0.4], [0, 1, 0], 9, a, b_, 'v_braie')
    chaine(m, 'torse', [[0, 39, 0.4], [0, 45, 0], [0, 52, 0], [0, 62, 0.6]], [(a, b_), (c, d), (e, f)], list(mats))
    m.segment('torse', [0, 60.5, 5.0], [0, 0.18, -1], 10, e * 0.72, 5.4, mats[2])                    # trapezes


def kilt(m, y, rx, rz, L, n=11, ouvert=26):
    manteau(m, 'bassin', [0, y, 0.3], rx, rz, n, L, 7.6, ('v_kilt',), 0.24, a0=180 + ouvert - 360, a1=180 - ouvert)


def visage(m, sourcils, nez=1.0, femme=False):
    """Tete : crane, pommettes, nez, yeux enfonces sous l'arcade. Face avant a z = -8.6."""
    h, j = 'tete', 'machoire'
    m.segment('cou', [0, 61, 1.4], [0, 1, -0.32], 9, 7.6 if femme else 10.4, 8.4 if femme else 10.0, 'v_peau_o')
    l = 9.6 if femme else 10.8
    m.cube(h, [-l / 2, 69.4, -8.4], [l, 9.8, 10.4], 'v_peau')
    m.cube(h, [-l / 2 + 0.6, 67.6, -8.0], [l - 1.2, 2.2, 8.4], 'v_peau')
    m.cube(j, [-(3.4 if femme else 4.6), 65.4, -8.6], [6.8 if femme else 9.2, 3.4, 8.0], 'v_peau')
    m.cube(j, [-(1.9 if femme else 3.0), 65.0, -9.3], [3.8 if femme else 6.0, 2.6, 2.2], 'v_peau_c')
    m.cube(h, [-1.9, 68.5, -8.9], [3.8, 0.7, 1.0], 'v_langue' if femme else 'v_peau_o')
    m.segment(h, [0, 74.8, -8.0], [0, -1, -0.34 * nez], 5.0, 2.0 if femme else 2.8, 1.8, 'v_peau_c')
    m.cube(h, [-1.4 if femme else -2.2, 69.7, -10.8 + (0.9 if femme else 0)], [2.8 if femme else 4.4, 1.9, 2.8], 'v_peau_r')
    for s in (1, -1):
        m.mirror_group('vi')
        m.cube(h, [s * 2.9 - 1.5, 73.0, -8.75], [3.0, 1.9, 0.5], 'v_regard')
        m.cube(h, [s * 2.9 - 1.9, 72.2, -9.0], [3.8, 0.8, 0.8], 'v_peau_o')
        bloc(m, h, P(s, 3.0, 75.4, -9.0), [4.4, 1.2 if femme else 1.9, 1.6], 'v_peau_o', (0, 0, s * (10 if femme else 14)))
        bloc(m, h, P(s, 3.1, 76.0, -9.5), [4.6, 0.9 if femme else 1.5, 0.9], sourcils, (0, 0, s * (12 if femme else 16)))
        bloc(m, h, P(s, 3.9, 70.9, -8.6), [2.8, 2.2, 1.4], 'v_peau_r', (0, 0, s * 12))
        m.cube(h, [s * (l / 2 + 0.4) - 0.7, 71.4, -3.6], [1.4, 3.6, 2.6], 'v_peau_r')                        # oreille
        m.mirror_group(None)


def barbe(m, rangs, L, moust=True):
    """Grande barbe en rangs de meches, moustache qui retombe."""
    j = 'machoire'
    m.cube(j, [-4.9, 63.6, -9.4], [9.8, 5.0, 7.0], 'v_barbe')
    for r in range(rangs):
        n = 6 - r % 2
        for k in range(n):
            x = (k - (n - 1) / 2) * 2.1
            plume(m, j, [x, 67.8 - r * 1.7, -9.7 - 0.25 * (rangs - r) + abs(x) * 0.12], [x * 0.055, -1, -0.10 + r * 0.05], L - (rangs - r) * L * 0.13 - abs(x) * 0.8, 3.8, ('v_barbe_c', 'v_barbe_m')[(k + r) % 2])
    for s in (1, -1):
        for k in range(4):                                            # favoris
            plume(m, j, P(s, 5.4, 70.6 - k * 0.9, -7.6 + k * 1.7), [s * 0.16, -1, -0.10], 8.6, 3.6, ('v_barbe_c', 'v_barbe_m')[k % 2], droit=True)
        if moust:
            m.segment('tete', P(s, 0.2, 69.6, -10.2), [s * 1, -0.42, 0.05], 3.8, 2.0, 2.0, 'v_barbe')
            m.segment('tete', P(s, 3.4, 68.4, -10.0), [s * 0.42, -1, 0.0], 3.6, 1.9, 1.9, 'v_barbe')
            plume(m, 'tete', P(s, 4.6, 65.6, -10.2), [s * 0.2, -1, -0.05], 5.0, 2.8, 'v_barbe_c')


def bras_chair(m, s, ax, y, e=1.0, manche=None, brassard='v_cuir', ferme=True, main='v_peau'):
    b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
    x = ax + 2
    m.mirror_group('br')
    bloc(m, b, P(s, x - 0.2, y - 1.0, 0), [9.8 * e, 9.6 * e, 10.4 * e], manche or 'v_peau', (0, 0, -s * 12))       # deltoide
    m.segment(b, P(s, x, y - 2, 0), [0, -1, 0.02], 16.5, 7.4 * e, 8.2 * e, manche or 'v_peau')
    bloc(m, b, P(s, x - 0.4, y - 9.6, -1.0), [7.8 * e, 7.4, 8.8 * e], manche or 'v_peau_c')                        # biceps
    m.segment(v, P(s, x, y - 15.6, 0), [0, -1, 0], 16.8, 6.2 * e, 6.8 * e, 'v_peau')
    bloc(m, v, P(s, x + 0.2, y - 20.0, 0), [7.8 * e, 6.6, 8.2 * e], 'v_peau')
    if brassard:
        bloc(m, v, P(s, x, y - 25.6, 0), [8.2 * e, 8.2, 8.8 * e], brassard)
        for dy in (-21.8, -29.4):
            bloc(m, v, P(s, x, y + dy, 0), [8.8 * e, 1.3, 9.4 * e], 'v_or')
        bloc(m, v, P(s, x + 4.4 * e, y - 25.6, 0), [0.9, 5.4, 5.0], 'v_galon_or')
    if ferme:
        poing(m, mn, s, P(s, x, y - 36.6, 0), (main, 'v_ongle'), e)
    m.mirror_group(None)


# ====================================================================== LE JARL
def jarl():
    palette('jarl')
    m = Model('geant_jarl')
    ax, hx, y = 14.5, 7.4, 60
    squelette(m, ax, hx)
    bras_os(m, -1, ax, y, (8, 0, -16), (50, 0, 6), (0, 0, 0))
    bras_os(m, 1, ax, y, (-6, 0, 15), (44, -26, 0))
    jambes(m, hx, 1.12, acier=True)
    torse(m, ((21, 15), (25, 17.5), (27.5, 17)), ('v_lamelle', 'v_lamelle', 'v_lamelle'))
    bloc(m, 'torse', [0, 44.4, -7.6], [19, 9.6, 5.0], 'v_lamelle')                                    # panse
    kilt(m, 38.6, 13.4, 9.2, 18.5, 14, 18)
    for k in range(3):                                                # tablier de mailles et pointe de fer
        plume(m, 'bassin', [(k - 1) * 4.6, 38, -9.8], [(k - 1) * 0.05, -1, -0.10], 16 - abs(k - 1) * 3, 5.0, 'v_kilt')
    bloc(m, 'bassin', [0, 32.4, -10.8], [6.0, 11, 0.9], 'v_galon_or', (6, 0, 0))
    ceinture(m, 'bassin', [0, 39.6, -0.4], 12.0, 9.8, 4.4, 'v_cuir2', 1.4)
    ceinture(m, 'bassin', [0, 41.6, -0.4], 12.3, 10.1, 0.9, 'v_or', 1.4)
    ceinture(m, 'bassin', [0, 37.6, -0.4], 12.3, 10.1, 0.9, 'v_or', 1.4)
    # boucle : tete d'ours en or
    b = 'bassin'
    bloc(m, b, [0, 39.8, -11.4], [8.0, 7.2, 2.4], 'v_or')
    bloc(m, b, [0, 38.6, -12.9], [4.2, 3.4, 2.2], 'v_or')
    bloc(m, b, [0, 39.6, -14.0], [1.8, 1.2, 0.7], 'v_fer2')
    for s in (1, -1):
        bloc(m, b, P(s, 3.4, 43.6, -11.4), [2.6, 2.4, 1.6], 'v_or2')
        bloc(m, b, P(s, 2.2, 41.0, -12.7), [1.2, 0.9, 0.5], 'e_lueur')
        m.horn(b, P(s, 1.4, 37.2, -13.6), [0, -1, -0.1], 2.4, 1.0, 'v_dent', parts=2)
    # trophees : boucliers a taille d'homme pendus a la hanche
    for i, (x, yy, z, ry, mat) in enumerate(((15.4, 31.0, -8.6, -52, 'v_ecu2'), (18.4, 29.0, 2.6, -96, 'v_ecu3'), (-15.6, 30.6, -8.2, 54, 'v_ecu3'))):
        n = 'trophee%d' % i
        m.bone(n, 'bassin', [x, yy + 6.6, z], (0, ry, 0))
        bouclier(m, n, [x, yy, z], 5.6, mat, n=7, breches=(5,) if i == 1 else ())
        m.segment(n, [x, yy + 4.6, z + 0.4], [0, 1, 0.1], 5, 0.8, 0.8, 'v_corde')
    # baudrier et grande fibule
    for s in (1, -1):
        m.segment('torse', P(s, 9.6, 61.6, -7.6), [-s * 1.0, -1.02, -0.14], 26, 2.8, 1.4, 'v_cuir')
    for ro in (0, 45):
        bloc(m, 'torse', [0, 51.6, -10.6], [6.4, 6.4, 1.8], 'v_or', (0, 0, ro))
    bloc(m, 'torse', [0, 51.6, -11.8], [3.2, 3.2, 1.2], 'e_lueur', (0, 0, 45))
    # peau d'ours sur les epaules, trois rangs
    for r in range(3):
        manteau(m, 'torse', [0, 65.4 - r * 2.4, 0.6], 11.0 + r * 2.3, 6.6 + r * 1.5, 18, 11.5, 6.4, ('v_four_c', 'v_four_m'), 0.62 - r * 0.12, decale=0.5 * (r % 2))
    m.bone('cape', 'torse', [0, 62, 8.4], (-7, 0, 0))
    for r in range(6):
        for k in range(6 - r % 2):
            x = (k - (5 - r % 2) / 2) * 5.0
            plume(m, 'cape', [x * (1 + r * 0.03), 62 - r * 8.0, 9.6 - (r % 2) * 0.4 - abs(x) * 0.06], [x * 0.012, -1, 0.05], 14.5, 7.6, ('v_four_m', 'v_four_c')[(r + k) % 2], roll=0)
    m.cube('cape', [-10.4, 22, 8.6], [20.8, 40, 0.6], 'v_four')
    for s in (1, -1):
        bras_chair(m, s, ax, y, 1.08, manche='v_maille', brassard='v_fer')
        c = 'bras_' + cote(s)
        m.mirror_group('sp')
        for k in range(3):                                            # spalieres : lames bordees d'or
            q = P(s, ax + 1.6 + k * 1.7, y + 5.6 - k * 3.6, 0)
            bloc(m, c, q, [12.6 - k * 1.2, 3.0, 14.2 - k * 0.9], 'v_fer', (0, 0, -s * (14 + k * 13)))
            bloc(m, c, [q[0] + s * 0.3, q[1] - 1.5, 0], [13.0 - k * 1.2, 0.9, 14.7 - k * 0.9], 'v_or', (0, 0, -s * (14 + k * 13)))
        m.mirror_group(None)
        for i, (dx, z, L) in enumerate(((3.6, -4.0, 5.5), (4.6, 0.4, 7.5), (3.6, 4.6, 5.0))):
            m.horn(c, P(s, ax + dx, y + 6.4, z), [s * 0.7, 1, z * 0.05], L, 2.3, 'v_os', bend=(-s * 0.12, 0.1, 0), parts=3)
    # ---------------------------------------------------------------- tete
    h = 'tete'
    visage(m, 'v_barbe')
    barbe(m, 5, 25)
    # trois nattes baguees dans la barbe
    m.bone('natte', 'machoire', [0, 64, -10])
    tresse(m, 'natte', [0, 62.4, -12.4], [0, -1, -0.10], 21, 4.6, 'v_barbe_t', 'v_barbe_c', noeuds=6)
    for s in (1, -1):
        tresse(m, 'natte', P(s, 4.4, 63.6, -11.4), [s * 0.16, -1, -0.10], 15, 3.4, 'v_barbe_t', 'v_barbe_c', noeuds=5)
        tresse(m, h, P(s, 6.4, 71.0, -4.4), [s * 0.34, -1, -0.24], 19, 3.0, 'v_barbe_t', 'v_barbe_c', noeuds=6, courbe=(-s * 0.05, 0, -0.03))
    # casque : calotte, arete, lunettes, nasal, camail
    m.cube(h, [-6.4, 76.6, -9.2], [12.8, 3.4, 12.6], 'v_fer')
    m.cube(h, [-5.6, 80.0, -8.2], [11.2, 2.4, 10.8], 'v_fer')
    m.cube(h, [-4.2, 82.4, -6.6], [8.4, 1.6, 7.8], 'v_fer')
    m.cube(h, [-6.9, 76.4, -9.8], [13.8, 2.0, 13.8], 'v_galon_or')
    m.cube(h, [-1.1, 78.2, -9.5], [2.2, 6.4, 13.4], 'v_or')
    m.horn(h, [0, 83.6, -3], [0, 1, 0.1], 5.0, 2.8, 'v_or', parts=3)
    m.segment(h, [0, 77.6, -10.2], [0, -1, -0.24], 6.4, 2.0, 1.0, 'v_or')
    for s in (1, -1):
        m.mirror_group('cq')
        bloc(m, h, P(s, 3.1, 76.2, -10.0), [5.0, 1.1, 1.3], 'v_or', (0, 0, s * 8))                 # lunettes
        bloc(m, h, P(s, 3.0, 71.8, -9.7), [4.6, 0.9, 1.0], 'v_or', (0, 0, -s * 6))
        bloc(m, h, P(s, 5.6, 74.0, -9.4), [0.9, 4.4, 1.2], 'v_or')
        m.mirror_group(None)
        # defenses de mammouth : sortent sur le cote, plongent puis remontent devant
        n = 'defense_' + cote(s)
        m.bone(n, h, P(s, 6.6, 79.5, -3.4))
        for ro in (0, 45):
            m.segment(n, P(s, 5.6, 79.4, -3.4), [s, 0.12, 0.1], 3.6, 6.2, 6.2, 'v_fer2', roll=ro)
        m.segment(n, P(s, 8.6, 79.8, -3.1), [s, 0.12, 0.1], 1.6, 6.6, 6.6, 'v_or', roll=20)
        p, d = P(s, 9.4, 79.9, -3.0), [s * 1.0, 0.05, 0.05]
        K = 12
        for k in range(K):
            t = k / K
            g = math.sqrt(sum(q * q for q in d))
            u = [q / g for q in d]
            e = 5.2 * (1 - t) ** 0.7 + 0.7
            L = 3.3
            m.segment(n, p, u, L + 1.3, e, e, 'v_os2' if k < 2 else 'v_os', roll=0)
            if k in (3, 7):
                m.segment(n, p, u, 1.7, e + 0.9, e + 0.9, 'v_or')
            p = [p[i] + u[i] * L for i in range(3)]
            an = (0.06, 0.16, -0.10) if k < 3 else (-0.13, 0.24, -0.13) if k < 7 else (-0.13, 0.10, 0.02)
            d = [u[0] + s * an[0], u[1] + an[1], u[2] + an[2]]
    manteau(m, h, [0, 77, -2.4], 6.6, 6.2, 11, 12.5, 5.0, ('v_barbe_m', 'v_barbe_c'), 0.18, a0=-108, a1=108)
    # ---------------------------------------------------------------- hache runique, plus haute que lui
    hx_, hy = -(ax + 2), y - 36.6
    m.bone('arme', 'main_r', [hx_, hy, 0], (-58, 0, 17))
    m.bone('fer', 'arme', [hx_, hy, 0], (0, 52, 0))                        # la hache tourne sur son manche : on voit le fer de face
    hache(m, 'fer', hx_, hy)
    return m


def hache(m, b, x, y):
    bas, haut = y - 22, y + 58
    for k in range(5):
        L = (haut - bas) / 5
        m.segment(b, [x, bas + k * L, 0], [0, 1, 0], L + 0.2, 3.4, 3.4, 'v_bois2', roll=45 * (k % 2) * 0)
    for k in range(6):
        bloc(m, b, [x, y - 7 + k * 2.6, 0], [4.0, 1.3, 4.0], 'v_sangle', (0, 0, 14 if k % 2 else -14))
    for yy in (bas + 1, bas + 12, haut - 26, haut - 21):
        bloc(m, b, [x, yy, 0], [4.6, 1.8, 4.6], 'v_or')
    m.horn(b, [x, bas + 0.5, 0], [0, -1, 0], 5, 3.6, 'v_fer', parts=2)
    yc = haut - 8
    bloc(m, b, [x, yc, 0], [5.6, 15, 6.0], 'v_fer2')
    bloc(m, b, [x, yc + 8, 0], [6.4, 2.0, 7.0], 'v_or')
    bloc(m, b, [x, yc - 8, 0], [6.4, 2.0, 7.0], 'v_or')
    m.horn(b, [x, haut + 1, 0], [0, 1, 0], 11, 4.0, 'v_acier', parts=3)
    for s in (1, -1):                                                 # deux fers en croissant, l'un plus grand
        g = 1.0 if s < 0 else 0.72
        z0 = 2.6
        for k, (l, h) in enumerate(((4.6, 9), (4.4, 11.5), (3.4, 15), (2.8, 19))):
            bloc(m, b, [x, yc, s * (z0 + l * g / 2)], [2.8 - k * 0.45, h * g, l * g + 0.2], 'v_rune' if k < 2 else 'v_fer')
            z0 += l * g
        for i in range(-4, 5):                                        # tranchant en arc de cercle
            a = math.radians(i * 13)
            R = 17 * g
            bloc(m, b, [x, yc + math.sin(a) * R, s * (z0 + 1.6 * g - R + math.cos(a) * R)], [0.9, 4.6 * g, 5.4 * g], 'v_acier', (-s * i * 13, 0, 0))
        m.horn(b, [x, yc + 12 * g, s * (z0 - 3.4 * g)], [0, 1, s * 0.25], 6.0 * g, 2.2, 'v_acier', bend=(0, 0.1, -s * 0.25), parts=3)
        m.horn(b, [x, yc - 12 * g, s * (z0 - 3.4 * g)], [0, -1, s * 0.25], 8.6 * g, 2.4, 'v_acier', bend=(0, -0.1, -s * 0.3), parts=3)


# ====================================================================== LA GUERRIERE AU BOUCLIER
def guerriere():
    palette('guerriere')
    m = Model('geante_bouclier')
    ax, hx, y = 11.4, 6.0, 60
    squelette(m, ax, hx)
    bras_os(m, -1, ax, y, (10, 0, -20), (62, 0, 6))
    bras_os(m, 1, ax, y, (10, 0, 20), (58, 0, -6))
    jambes(m, hx, 0.92, acier=True)
    torse(m, ((15, 11), (16, 12), (20, 13.5)), ('v_maille', 'v_maille', 'v_maille'))
    t, b = 'torse', 'bassin'
    m.segment(b, [0, 31, 0.6], [0, 1, 0], 7, 18.6, 13, 'v_maille')
    # cuirasse d'acier, bord dore
    bloc(m, t, [0, 55.4, -6.4], [17.6, 9.4, 3.6], 'v_acier', (4, 0, 0))
    for s in (1, -1):
        bloc(m, t, P(s, 4.5, 54.4, -8.2), [8.4, 7.4, 3.4], 'v_acier', (8, -s * 14, 0))
        bloc(m, t, P(s, 4.5, 50.6, -8.2), [8.6, 1.2, 3.8], 'v_or', (8, -s * 14, 0))
        m.segment(t, P(s, 8.2, 60.8, -6.6), [-s, -0.42, -0.1], 9.0, 1.5, 1.2, 'v_or')
        for k in range(3):
            bloc(m, t, P(s, 5.8 - k * 0.7, 48.6 - k * 2.6, -5.6 + k * 0.2), [6.4, 2.2, 2.6], 'v_acier', (0, -s * 16, -s * 12))
    bloc(m, t, [0, 58.0, -9.0], [3.4, 3.4, 1.6], 'v_or', (0, 0, 45))
    bloc(m, t, [0, 58.0, -10.0], [1.8, 1.8, 1.0], 'e_soleil', (0, 0, 45))
    ceinture(m, b, [0, 40.0, 0], 8.6, 6.8, 3.4, 'v_cuir2', 1.4)
    for ro in (0, 45):
        bloc(m, b, [0, 40.2, -7.6], [5.0, 5.0, 1.6], 'v_or', (0, 0, ro))
    kilt(m, 38.6, 9.2, 7.0, 15.5, 11, 24)
    for s in (1, -1):                                                 # tassettes
        for k in range(3):
            bloc(m, b, P(s, 9.6 + k * 0.9, 35.4 - k * 4.0, 0), [1.6, 4.8, 9.6 - k], 'v_acier', (0, 0, s * 13))
            bloc(m, b, P(s, 10.2 + k * 0.9, 33.4 - k * 4.0, 0), [1.6, 0.9, 10.0 - k], 'v_or', (0, 0, s * 13))
    plume(m, b, [0, 38, -8.4], [0, -1, -0.10], 19, 8.0, 'v_kilt')
    # corne a boire et dague a la ceinture
    m.horn(b, [-8.4, 37.4, -6.4], [-0.2, -1, -0.3], 11, 3.4, 'v_os', bend=(0.1, 0.18, -0.32), parts=5)
    bloc(m, b, [-8.4, 37.6, -6.4], [4.2, 1.4, 4.2], 'v_or')
    # col de renard blanc et longue cape rouge
    for r in range(2):
        manteau(m, t, [0, 64.2 - r * 2.2, 0.4], 7.4 + r * 2.2, 5.0 + r * 1.4, 15, 8.8, 5.4, ('v_four_c', 'v_four_m'), 0.72 - r * 0.16, decale=0.5 * r)
    m.bone('cape', t, [0, 62, 6.4], (-8, 0, 0))
    for k in range(5):
        x = (k - 2) * 4.6
        for r in range(3):
            plume(m, 'cape', [x * (1 + r * 0.10), 62 - r * 15, 7.6 + (k % 2) * 0.7], [x * 0.012, -1, 0.04], 17, 5.6 + r * 0.5, 'v_kilt' if r == 2 else 'v_cape')
    for s in (1, -1):
        bras_chair(m, s, ax, y, 0.80, brassard='v_acier')
        c = 'bras_' + cote(s)
        for k in range(3):
            q = P(s, ax + 1.6 + k * 1.3, y + 2.6 - k * 2.9, 0)
            bloc(m, c, q, [9.4 - k, 2.6, 11 - k * 0.7], 'v_acier', (0, 0, -s * (16 + k * 14)))
            bloc(m, c, [q[0] + s * 0.3, q[1] - 1.3, 0], [9.7 - k, 0.8, 11.4 - k * 0.7], 'v_or', (0, 0, -s * (16 + k * 14)))
        m.cube(c, [s * (ax + 5.05) - 0.05, y - 14, -2.6], [0.1, 6.0, 5.2], 'v_pigment', faces=['east' if s > 0 else 'west'])
    # ---------------------------------------------------------------- tete
    h = 'tete'
    visage(m, 'v_barbe', 0.8, True)
    for s in (1, -1):                                                 # peinture de guerre sous les yeux
        for k in range(2):
            bloc(m, h, P(s, 3.5, 71.5 - k * 1.4, -9.35), [3.4 - k * 0.8, 0.7, 0.3], 'v_trait', (0, 0, s * 10))
    m.cube(h, [-5.4, 76.4, -8.8], [10.8, 3.0, 11.2], 'v_acier')
    m.cube(h, [-4.6, 79.4, -7.8], [9.2, 2.2, 9.4], 'v_acier')
    m.cube(h, [-3.2, 81.6, -6.2], [6.4, 1.2, 6.4], 'v_acier')
    m.cube(h, [-5.8, 76.2, -9.3], [11.6, 1.8, 12.2], 'v_galon_or')
    m.cube(h, [-0.9, 77.8, -9.4], [1.8, 5.6, 12.4], 'v_or')
    m.segment(h, [0, 78.6, -9.4], [0, -1, -0.12], 4.4, 1.7, 0.9, 'v_or')
    m.horn(h, [0, 82.4, -8.0], [0, 1, -0.4], 4.4, 2.0, 'v_or', parts=2)
    for s in (1, -1):
        n = 'aile_' + cote(s)
        m.bone(n, h, P(s, 5.6, 78.4, -4))
        for ro in (0, 45):
            m.segment(n, P(s, 5.0, 78.4, -4.4), [s, 0, 0], 2.0, 4.0, 4.0, 'v_or', roll=ro)
        for r, (N, L, mat) in enumerate(((7, 19, 'v_aile2'), (6, 14, 'v_aile'), (4, 8.5, 'v_aile'))):
            for k in range(N):
                a = math.radians(84 - k * (62 / N) - r * 3)
                plume(m, n, P(s, 6.0 + (2 - r) * 0.35, 78.0 - k * 0.5, -4.0 + k * 0.9), [s * (0.30 - r * 0.02), math.sin(a), math.cos(a)], L * (1 - 0.07 * k), 3.6, mat, droit=True)
        # joues du casque, meches, longues nattes sur la poitrine
        bloc(m, h, P(s, 5.2, 72.6, -6.4), [1.0, 6.4, 4.0], 'v_acier', (0, 0, s * 4))
        bloc(m, h, P(s, 5.6, 72.6, -8.2), [1.0, 6.8, 0.9], 'v_or', (0, 0, s * 4))
        tresse(m, h, P(s, 5.8, 69.6, -5.6), [s * 0.42, -1, -0.42], 29, 4.0, 'v_barbe_t', 'v_barbe_c', noeuds=8, courbe=(-s * 0.07, 0, 0.035))
        for k in range(3):
            plume(m, h, P(s, 5.4, 76.0, -5 + k * 2.4), [s * 0.2, -1, 0.1], 11, 3.8, ('v_barbe_c', 'v_barbe_m')[k % 2], droit=True)
    for r in range(3):
        for k in range(5):
            x = (k - 2) * 2.2
            plume(m, h, [x, 76.4 - r * 3.4, 2.2 + r * 0.5], [x * 0.03, -1, 0.16], 17 + r * 3, 4.4, ('v_barbe_c', 'v_barbe_m')[(k + r) % 2])
    # ---------------------------------------------------------------- bouclier geant au bras gauche
    c = 'main_l'
    x, yy = ax + 2, y - 36.6
    m.bone('ecu', c, [x, yy + 8, 0], (-76, -34, -14))
    bouclier(m, 'ecu', [x + 2, yy + 9, -9], 21, 'v_ecu', n=11, breches=(9,))
    # lance taillee dans un mat, banniere faite d'une voile
    lx, ly = -(ax + 2), y - 36.6
    m.bone('arme', 'main_r', [lx, ly, 0], (-72, 0, 14))
    bas, haut = ly - 22, ly + 66
    m.segment('arme', [lx, bas, 0], [0, 1, 0], haut - bas, 2.9, 2.9, 'v_bois')
    for q in (bas + 1, ly - 9, ly + 9, haut - 30, haut - 3):
        bloc(m, 'arme', [lx, q, 0], [4.0, 2.0, 4.0], 'v_or' if q > ly else 'v_fer')
    bloc(m, 'arme', [lx, haut + 2, 0], [4.6, 5.0, 3.4], 'v_fer2')
    for k, (l, w) in enumerate(((5.5, 8.6), (6, 6.8), (5.5, 4.6), (4, 2.2))):
        y0 = haut + 4.0 + (0, 5.5, 11.5, 17)[k]
        bloc(m, 'arme', [lx, y0 + l / 2, 0], [w, l + 0.2, 1.8 - k * 0.3], 'v_rune' if k < 2 else 'v_acier')
    for s in (1, -1):
        m.horn('arme', [lx + s * 3.6, haut + 5.5, 0], [s, -0.5, 0], 5, 2.0, 'v_acier', bend=(0, 0.5, 0), parts=3)
    m.segment('arme', [lx + 1, haut - 5, 0], [-1, 0.06, 0], 24, 1.7, 1.7, 'v_bois')                    # vergue
    m.bone('voile', 'arme', [lx, haut - 5, 0], (4, 0, 0))
    m.cube('voile', [lx - 22, haut - 35, 0.6], [20.4, 30.6, 0.3], 'v_voile', faces=['north', 'south'], uvkey=('voile', 0))
    for k in range(5):
        bloc(m, 'arme', [lx - 3 - k * 4.4, haut - 4.6 + k * 0.26, 0.2], [1.1, 2.6, 2.6], 'v_corde')
    return m


# ====================================================================== LE BERSERKER
def berserker():
    palette('berserker')
    m = Model('geant_berserker')
    ax, hx, y = 14.0, 7.0, 60
    squelette(m, ax, hx)
    bras_os(m, -1, ax, y, (6, 0, -18), (34, 0, 4))
    bras_os(m, 1, ax, y, (-8, 0, 20), (46, -20, 0))
    jambes(m, hx, 1.06)
    t, b, h = 'torse', 'bassin', 'tete'
    torse(m, ((18, 12.5), (22, 14), (27, 15.5)), ('v_peau', 'v_peau', 'v_peau'))
    for s in (1, -1):                                                 # musculature
        m.mirror_group('mu')
        bloc(m, t, P(s, 6.0, 55.8, -7.4), [11.6, 8.4, 3.4], 'v_peau_c', (6, -s * 8, s * 4))
        for k in range(3):
            bloc(m, t, P(s, 2.8, 49.4 - k * 3.5, -6.6 + k * 0.1), [5.0, 3.1, 1.8], 'v_peau_c')
        bloc(m, t, P(s, 9.4, 47.6, -3.2), [3.4, 9.6, 8.6], 'v_peau', (0, 0, -s * 10))
        bloc(m, t, P(s, 6.0, 53.0, 7.2), [10.4, 14, 2.4], 'v_peau', (-4, 0, s * 6))
        m.mirror_group(None)
        m.cube(t, [s * 6.4 - 4.4, 51.8, -9.6], [8.8, 8.8, 0.1], 'v_spirale', faces=['north'], pivot=P(s, 6.0, 55.8, -7.4), rotation=[6, -s * 8, s * 4])
    m.cube(t, [-2.7, 41.2, -7.85], [5.4, 9.6, 0.1], 'v_noeud', faces=['north'])
    m.cube(t, [-8, 45.6, 8.75], [16, 15, 0.1], 'v_arbre', faces=['south'])
    for (x, yy, a, L) in ((-3.4, 52.6, 32, 11), (7.4, 46.6, -24, 7)):                               # cicatrices
        bloc(m, t, [x, yy, -9.35 if yy > 50 else -7.7], [L, 0.8, 0.5], 'v_peau_r', (0, 0, a))
    ceinture(m, b, [0, 39.4, -0.2], 10.4, 7.8, 5.0, 'v_cuir', 1.6)
    ceinture(m, b, [0, 39.4, -0.2], 10.9, 8.3, 1.3, 'v_corde', 1.4)
    for r in range(2):
        manteau(m, b, [0, 38.4 - r * 4.0, 0], 13.0, 8.8, 17, 15 - r * 2, 6.6, ('v_four_c', 'v_four_m'), 0.26, decale=0.5 * r)
    plume(m, b, [0, 37.6, -11.0], [0, -1, -0.20], 20, 8.0, 'v_kilt')
    for s in (1, -1):                                                 # cranes d'hommes a la ceinture
        q = P(s, 7.4, 34.0, -12.6)
        bloc(m, b, q, [4.6, 4.4, 4.6], 'v_os')
        bloc(m, b, [q[0], q[1] - 2.7, q[2] - 0.5], [3.2, 1.5, 3.4], 'v_os')
        for g in (1, -1):
            bloc(m, b, [q[0] + g * 1.1, q[1] - 0.2, q[2] - 2.2], [1.3, 1.4, 0.7], 'v_vide')
        m.segment(b, [q[0], q[1] + 2, q[2]], [0, 1, 0.2], 3.4, 0.8, 0.8, 'v_corde')
    # collier de crocs
    for k in range(9):
        a = math.radians(-64 + k * 16)
        p = [math.sin(a) * 9.4, 60.2 - math.cos(a) * 3.4, -5.4 - math.cos(a) * 4.2]
        bloc(m, t, p, [2.4, 1.4, 1.4], 'v_corde', (0, 0, math.degrees(a) * 0.5))
        m.horn(t, [p[0], p[1] - 0.4, p[2] - 0.2], [math.sin(a) * 0.3, -1, -0.2], 4.4 - abs(k - 4) * 0.4, 1.6, 'v_dent', bend=(0, 0, -0.1), parts=3)
    # ---------------------------------------------------------------- depouille d'ours : cape et capuche
    for r in range(3):
        manteau(m, t, [0, 65.0 - r * 2.2, 1.4], 9.6 + r * 2.6, 6.0 + r * 1.2, 14, 10.5, 6.6, ('v_four_m', 'v_four_c'), 0.58 - r * 0.10, a0=-122, a1=122, decale=0.5 * (r % 2))
    m.bone('cape', t, [0, 62, 7.8], (-6, 0, 0))
    m.cube('cape', [-10, 26, 9.4], [20, 36, 0.7], 'v_four')
    for r in range(5):
        for k in range(5 + r % 2):
            x = (k - (4 + r % 2) / 2) * 4.6
            plume(m, 'cape', [x, 62 - r * 7.4, 10.8], [x * 0.02, -1, 0.10], 13, 7.4, ('v_four_c', 'v_four_m')[(r + k) % 2])
    for s in (1, -1):                                                 # pattes de l'ours nouees sur la poitrine
        m.segment(t, P(s, 11, 63.4, -3.0), [-s * 0.42, -1, -0.62], 10.0, 5.2, 4.2, 'v_four')
        q = P(s, 8.0, 54.6, -9.6)
        bloc(m, t, q, [6.2, 4.0, 4.6], 'v_four', (24, 0, -s * 16))
        for k in range(4):
            m.horn(t, [q[0] + (k - 1.5) * 1.5, q[1] - 1.4, q[2] - 1.4], [0, -1, -0.35], 3.2, 1.2, 'v_ongle', parts=2)
    visage(m, 'v_barbe', 1.1)
    for s in (1, -1):
        for k in range(2):
            bloc(m, h, P(s, 4.0, 71.7 - k * 1.4, -9.45), [3.4 - k * 0.8, 0.7, 0.3], 'v_trait', (0, 0, s * 12))
    barbe(m, 4, 19)
    tresse(m, 'machoire', [-2.0, 63.0, -11.4], [-0.08, -1, -0.12], 13, 3.6, 'v_barbe_t', 'v_barbe_c', 'v_os', 5)
    tresse(m, 'machoire', [2.0, 63.0, -11.4], [0.08, -1, -0.12], 13, 3.6, 'v_barbe_t', 'v_barbe_c', 'v_os', 5)
    m.bone('ours', h, [0, 78, -2])
    o = 'ours'
    m.cube(o, [-7.4, 77.4, -9.6], [14.8, 7.4, 14.4], 'v_four')
    m.cube(o, [-6.0, 84.4, -8.0], [12.0, 1.8, 11], 'v_four')
    m.cube(o, [-3.7, 78.0, -18.0], [7.4, 4.8, 9.4], 'v_four')                                       # museau qui s'avance
    m.cube(o, [-3.0, 82.4, -16.6], [6.0, 1.2, 7.6], 'v_four')
    m.cube(o, [-2.0, 81.0, -19.0], [4.0, 2.8, 2.2], 'v_vide')
    m.cube(o, [-3.4, 77.2, -17.4], [6.8, 1.0, 9], 'v_gueule')
    for s in (1, -1):
        m.horn(o, P(s, 2.9, 78.0, -17.2), [0, -1, -0.05], 5.0, 1.7, 'v_dent', parts=3)
        for k in range(3):
            m.horn(o, P(s, 3.3, 78.0, -14.8 + k * 1.9), [0, -1, 0], 2.0, 1.2, 'v_dent', parts=1)
        bloc(m, o, P(s, 4.7, 83.2, -10.0), [2.4, 1.5, 1.0], 'v_vide', (0, 0, s * 14))
        bloc(m, o, P(s, 4.7, 84.6, -9.8), [4.0, 1.6, 2.6], 'v_four', (0, 0, s * 18))
        bloc(m, o, P(s, 7.0, 86.2, -3.4), [4.4, 4.6, 2.2], 'v_four', (0, 0, -s * 18))                # oreille
        bloc(m, o, P(s, 7.0, 86.0, -4.6), [2.6, 2.8, 0.6], 'v_peau_o', (0, 0, -s * 18))
        for k in range(4):
            plume(m, o, P(s, 7.6, 82.6 - k * 0.7, -8.6 + k * 3.6), [s * 0.36, -1, 0.05], 13.5, 5.8, ('v_four_c', 'v_four_m')[k % 2], droit=True)
    for r in range(3):
        for k in range(4 + r % 2):
            x = (k - (3 + r % 2) / 2) * 3.4
            plume(m, o, [x, 85.8 - r * 1.6, -7 + r * 4.4], [x * 0.06, 0.16 - r * 0.34, 1], 9.6, 5.4, ('v_four_m', 'v_four_c')[(r + k) % 2], roll=-x * 3)
    for r in range(3):                                                # la fourrure descend sur la nuque
        for k in range(4 + r % 2):
            x = (k - (3 + r % 2) / 2) * 3.2
            plume(m, o, [x, 80 - r * 4.2, 4.6 + r * 0.9], [x * 0.04, -1, 0.22], 12, 6.0, ('v_four_m', 'v_four_c')[(r + k) % 2])
    for s in (1, -1):
        bras_chair(m, s, ax, y, 1.12, brassard='v_four' if s > 0 else 'v_cuir')
        c, v = 'bras_' + cote(s), 'avbras_' + cote(s)
        x = ax + 2
        f = 'east' if s > 0 else 'west'
        m.cube(c, [s * (x + 4.6) - 0.05, y - 14.6, -4.0], [0.1, 10, 8], 'v_noeud', faces=[f])
        m.cube(c, [s * x - 4.0, y - 14, -6.1], [8, 7.6, 0.1], 'v_bandes', faces=['north'])
        bloc(m, c, P(s, x, y - 14.8, 0), [9.2, 1.4, 10], 'v_or')
        bloc(m, c, P(s, x + 0.6, y - 1.6, 0), [9.6, 9.0, 8.6], 'v_peau', (0, 0, s * 26))              # epaule arrondie
        if s:                                                         # epaulieres de fourrure et de crocs
            manteau(m, c, P(s, x - 1, y + 5.4, 0), 4.0, 5.2, 12, 11.5, 6.0, ('v_four_c', 'v_four_m'), 0.62)
            bloc(m, c, P(s, x - 0.6, y + 4.6, 0), [9.4, 2.6, 10.4], 'v_cuir', (0, 0, -s * 12))
            for z in (-3.4, 0, 3.4):
                m.horn(c, P(s, x, y + 5.6, z), [s * 0.5, 1, z * 0.06], 5.6 - abs(z) * 0.3, 2.0, 'v_dent', bend=(-s * 0.12, 0, 0), parts=3)
        if s > 0:
            manteau(m, v, P(s, x, y - 21, 0), 4.2, 4.6, 9, 9.6, 5.0, ('v_four_c', 'v_four_m'), 0.22)
    # ---------------------------------------------------------------- ancre de drakkar, chaine enroulee au bras gauche
    lx, ly = -(ax + 2), y - 36.6
    m.bone('arme', 'main_r', [lx, ly, 0], (-46, 0, 22))
    ancre(m, 'arme', lx, ly)
    m.bone('chaine', 'main_l', [ax + 2, ly, 0], (-32, 0, -14))
    maillons(m, 'chaine', [ax + 2, ly - 1, -1], 9)
    for k in range(3):
        bloc(m, 'avbras_l', [ax + 2, y - 24 - k * 2.6, 0], [9.8, 1.4, 10.6], 'v_rouille', (0, 0, 16))
    return m


def maillons(m, b, p, n):
    x, y, z = p
    for k in range(n):
        yy = y - k * 3.3
        if k % 2:
            for s in (1, -1):
                bloc(m, b, [x + s * 1.1, yy, z], [0.9, 4.2, 0.9], 'v_rouille')
            for q in (1.9, -1.9):
                bloc(m, b, [x, yy + q, z], [2.8, 0.9, 0.9], 'v_rouille')
        else:
            for s in (1, -1):
                bloc(m, b, [x, yy, z + s * 1.1], [0.9, 4.2, 0.9], 'v_rouille')
            for q in (1.9, -1.9):
                bloc(m, b, [x, yy + q, z], [0.9, 0.9, 2.8], 'v_rouille')


def ancre(m, b, x, y):
    """Ancre tenue par la verge, pattes en haut : une arme de naufrageur, avec algues et coquillages."""
    bas, haut = y - 17, y + 47
    m.segment(b, [x, bas, 0], [0, 1, 0], haut - bas, 3.6, 3.6, 'v_rouille')
    for k in range(5):
        bloc(m, b, [x, y - 5.4 + k * 2.7, 0], [4.4, 1.4, 4.4], 'v_corde', (0, 0, 12 if k % 2 else -12))
    for k in range(8):                                                # anneau
        a = math.radians(k * 45)
        a1 = math.radians(k * 45 + 45)
        p, q = [x + math.sin(a) * 4, bas - 4 + math.cos(a) * 4, 0], [x + math.sin(a1) * 4, bas - 4 + math.cos(a1) * 4, 0]
        m.segment(b, p, [q[i] - p[i] for i in range(3)], math.dist(p, q) + 0.4, 1.5, 1.5, 'v_fer')
    m.segment(b, [x, bas + 5, -13], [0, 0, 1], 26, 2.9, 2.9, 'v_bois2')                                # jas de bois
    for z in (-11.6, 11.6, -4, 4):
        bloc(m, b, [x, bas + 5, z], [3.6, 3.6, 1.6], 'v_fer')
    for s in (1, -1):                                                 # deux bras courbes et leurs pattes
        p = [x, haut - 1, 0]
        for k in range(6):
            a = math.radians(14 - k * 15)
            d = [0, math.sin(a), s * math.cos(a)]
            e = 5.0 - k * 0.45
            _, q = m.segment(b, p, d, 4.8, e, e, 'v_rouille')
            p = [p[i] + d[i] * 4.3 for i in range(3)]
        m.horn(b, p, [0, -1, s * 0.35], 6, 3.0, 'v_acier', parts=2)
        for k, (w, l) in enumerate(((11, 4.6), (8.4, 4), (5, 3.6))):
            bloc(m, b, [x, p[1] + 6 - k * 3.8, p[2] - s * (2.6 - k * 0.5)], [w, l, 1.6], 'v_fer', (-s * 14, 0, 0))
        for i, (yy, z) in enumerate(((haut - 1, 5), (haut - 3, 11))):
            bloc(m, b, [x + 2.2 * (1 if i else -1), yy, s * z], [1.8, 1.8, 1.8], 'v_coquille', (20, 30, 10))
        for k in range(3):
            plume(m, b, [x + (k - 1) * 1.6, haut - 3 - k * 0.5, s * (3 + k * 4.4)], [(k - 1) * 0.1, -1, 0], 11 - k * 1.6, 3.6, 'v_algue', droit=k == 1)
    bloc(m, b, [x, haut, 0], [5.6, 6.4, 7.2], 'v_fer2')
    m.horn(b, [x, haut + 2.6, 0], [0, 1, 0], 8, 4.0, 'v_acier', parts=2)
