"""Les trolls : le Troll moussu des forets, le Troll a deux tetes des montagnes, le Troll passeur des marais.

Tout le contraire des geants : voutes, longs bras, grand nez, longues oreilles, queue de vache.  La nature leur pousse dessus.
Au soleil ils deviennent pierre (matieres_geants.petrifie).  Unites et axes : comme vikings.py.
"""
import math
from geo import Model
import matieres_geants as MG
from matieres_geants import peaux
from formes_geants import P, cote, plume, chaine, bloc, manteau, ceinture, tresse, poing, main_ouverte

NATURE = {
    't_mousse': ('mousse', (74, 110, 44), (42, 70, 34), (128, 164, 66)), 't_lichen': ('meche', (58, 84, 44), (104, 136, 70), (168, 188, 116)),
    't_fougere': ('plume', (40, 86, 40), (72, 134, 56), (142, 190, 84)), 't_ecorce': ('ecorce', (112, 82, 58), (60, 42, 34)), 't_coupe': ('tresse', (196, 154, 100), (140, 100, 62)),
    't_amanite': ('chapeau', (184, 38, 30), (244, 232, 214)), 't_pied': ('ecorce', (226, 214, 188), (180, 164, 136)), 't_lum': ('chapeau', (40, 120, 140), (130, 255, 240), 'pois'),
    't_roche': ('roche', (124, 122, 130), (70, 68, 80), (126, 142, 84)), 't_dent': ('corne', (232, 214, 160), (176, 142, 84)), 't_ongle': ('corne', (88, 76, 66), (42, 36, 36)),
    't_vide': ('peau', (28, 18, 22), (12, 8, 12)), 't_gueule': ('peau', (122, 40, 48), (74, 20, 32)), 't_langue': ('peau', (178, 84, 96), (138, 56, 74)),
    't_poire': ('regard', (226, 214, 168), (0, 0, 0), (255, 186, 40), 0.40),
}
PALETTES = {
    'mousse': dict(NATURE, **dict(peaux('t_peau', (124, 128, 92), (156, 154, 112), (88, 94, 70), (168, 118, 98)),
                                  t_crin=('meche', (44, 34, 30), (84, 62, 44), (128, 100, 64)), t_crin2=('meche', (56, 48, 34), (100, 84, 52), (146, 126, 78)))),
    'deux': dict(NATURE, **dict(peaux('t_peau', (118, 118, 134), (150, 148, 160), (82, 82, 98), (146, 112, 122)),
                                t_crin=('meche', (92, 40, 24), (150, 70, 34), (206, 122, 60)), t_crin2=('meche', (52, 46, 52), (92, 84, 90), (146, 138, 140)),
                                t_roche=('roche', (112, 112, 124), (62, 62, 76), (232, 240, 250)), t_mousse=('mousse', (232, 238, 246), (196, 208, 226), (255, 255, 255)),
                                t_poire=('regard', (230, 216, 184), (0, 0, 0), (255, 110, 40), 0.38), t_poire2=('regard', (230, 222, 190), (0, 0, 0), (180, 230, 70), 0.34),
                                t_oeuf=('peau', (170, 210, 214), (128, 168, 180)))),
    'marais': dict(NATURE, **dict(peaux('t_peau', (74, 116, 112), (150, 172, 136), (48, 80, 84), (128, 124, 104)),
                                  t_crin=('meche', (24, 50, 40), (48, 92, 56), (120, 156, 76)), t_crin2=('meche', (32, 62, 58), (62, 112, 88), (140, 180, 110)),
                                  t_mousse=('mousse', (60, 104, 62), (34, 66, 48), (120, 166, 84)), t_poire=('regard', (222, 226, 170), (0, 0, 0), (214, 240, 60), 0.42),
                                  t_osier=('tissu', (150, 114, 66), (104, 74, 44), (188, 152, 96)), t_follet=('lueur', (60, 200, 255), (220, 255, 255)),
                                  t_pot=('metal', (156, 86, 52), (232, 160, 108)), t_nenu=('chapeau', (56, 118, 60), (84, 150, 76)), t_fleur=('plume', (226, 120, 170), (246, 190, 214), (255, 240, 246)),
                                  t_filet=('maille', (150, 130, 92), (74, 62, 48)))),
}


def palette(nom, pierre=False):
    MG.M.clear()
    MG.pose(MG.COMMUN)
    MG.pose(PALETTES[nom])
    if pierre:
        MG.petrifie()


def champignon(m, b, p, d, h, r, mat='t_amanite'):
    """Pied penche et chapeau a trois etages."""
    g = math.sqrt(sum(x * x for x in d))
    u = [x / g for x in d]
    m.segment(b, p, u, h, r * 0.55, r * 0.55, 't_pied')
    q = [p[i] + u[i] * h * 0.86 for i in range(3)]
    for k, (l, e) in enumerate(((2.0, 0.46), (1.6, 0.42), (0.95, 0.30))):
        m.segment(b, q, u, r * e + 0.1, r * l, r * l, mat)
        q = [q[i] + u[i] * r * e for i in range(3)]


def fougere(m, b, p, n, L, e=2.6, mat='t_fougere', a0=0):
    for k in range(n):
        a = math.radians(a0 + 360 * k / n)
        d = [math.sin(a), 1.1, math.cos(a)]
        _, f = plume_(m, b, p, d, L * 0.55, e, mat)
        plume_(m, b, f, [d[0] * 1.2, 0.1, d[2] * 1.2], L * 0.55, e, mat)


def plume_(m, b, p, d, L, e, mat):
    return m.segment(b, p, d, L, e, 0.3, mat, faces=['up', 'down'])


def pied_nu(m, p, s, x, e=1.0, z=0.0, palme=False):
    bloc(m, p, P(s, x, 2.4 * e, z - 1.0), [8.0 * e, 4.8 * e, 12.0 * e], 't_peau')
    bloc(m, p, P(s, x, 4.6 * e, z + 0.6), [6.6 * e, 2.6 * e, 7.4 * e], 't_peau')
    for k in range(4):
        g = 1.3 if k == 0 else 1.0
        xx = x + (k - 1.4) * 2.3 * e
        m.segment(p, P(s, xx, 1.7 * e, z - 5.8 * e), [s * (k - 1.4) * 0.12, -0.05, -1], 4.6 * e * g, 2.1 * e * g, 3.0 * e * g, 't_peau_c')
        m.horn(p, P(s, xx + (k - 1.4) * 0.5, 1.7 * e, z - 9.8 * e * (1.12 if k == 0 else 1)), [s * (k - 1.4) * 0.1, -0.2, -1], 2.8 * e, 1.7 * e, 't_ongle', parts=2)
    if palme:
        m.cube(p, [s * x - 5.6 * e, 0.4, z - 10.4 * e], [11.2 * e, 0.6, 7 * e], 't_peau_o')


def queue(m, p, pts, e, touffe='t_crin'):
    """Queue de vache en deux os, toupet au bout."""
    m.bone('queue', p, pts[0])
    n = len(pts) - 1
    par = 'queue'
    for k in range(n):
        if k == n // 2:
            m.bone('queue2', 'queue', pts[k])
            par = 'queue2'
        w = e * (1 - 0.5 * k / n)
        chaine(m, par, [pts[k], pts[k + 1]], [(w, w)], 't_peau')
    d = [pts[-1][i] - pts[-2][i] for i in range(3)]
    for k in range(7):
        a = math.radians(k * 51)
        plume(m, par, pts[-1], [d[0] + math.sin(a) * 1.5, d[1] + math.cos(a) * 1.5 - 1.8, d[2] + 1.4], 10 + k % 3, 4.0, touffe, roll=k * 51)


def oreille(m, h, s, p, L, e=1.0, anneau=True, tombe=-0.1):
    """Longue oreille dechiree qui part sur le cote et vers l'arriere."""
    o = 'oreille_' + cote(s) + ('' if h == 'tete' else '2')
    m.bone(o, h, p)
    q = list(p)
    for i, (l, w) in enumerate(((0.36, 5.4), (0.36, 4.4), (0.34, 2.4))):
        d = [s, tombe - i * 0.16 + 0.2, 0.34 + 0.1 * i]
        m.segment(o, q, d, L * l + 0.5, 1.5 * e, w * e, 't_peau')
        m.segment(o, [q[0], q[1], q[2] - 0.55 * e], d, L * l * 0.9, 1.0 * e, w * e * 0.52, 't_peau_r')
        g = math.sqrt(sum(x * x for x in d))
        q = [q[j] + d[j] / g * L * l for j in range(3)]
        if anneau and i == 1:
            bloc(m, o, [q[0], q[1] - 3.0 * e, q[2]], [0.9, 3.4 * e, 2.6 * e], 'v_or')
    return o


def yeux(m, h, x0, ecart, Y, Z, e, mats=('t_poire', 't_poire'), sourcil='t_crin', colere=12, tailles=(1, 1)):
    for i, s in enumerate((1, -1)):
        g = e * tailles[i]
        x = x0 + s * ecart
        bloc(m, h, [x, Y, Z + 0.5], [4.6 * g, 4.2 * g, 1.6], 't_peau_o')
        bloc(m, h, [x, Y, Z - 0.2], [3.4 * g, 3.0 * g, 1.4], mats[i])
        bloc(m, h, [x, Y + 2.0 * g, Z - 0.7], [4.8 * g, 1.7 * g, 2.6], 't_peau', (0, 0, s * colere))
        bloc(m, h, [x, Y - 2.1 * g, Z - 0.3], [4.2 * g, 1.1 * g, 1.8], 't_peau_c')
        for k in range(3):
            plume(m, h, [x + (k - 1) * 1.4 * g, Y + 3.0 * g, Z - 1.6], [s * (0.25 + 0.25 * k) if sourcil else 0, 0.45 - 0.2 * abs(k - 1), -0.55], 3.8 * g, 2.4 * g, sourcil)


def nez(m, h, p, L, e, pend=0.0, verrue=True):
    """Le grand nez du troll : quatre troncons, narines larges, verrue poilue."""
    q, d = list(p), [0, -0.42, -1.0]
    for k in range(4):
        w = e * (0.78, 0.94, 1.12, 0.98)[k]
        g = math.sqrt(sum(x * x for x in d))
        u = [x / g for x in d]
        m.segment(h, q, u, L / 4 + 0.9, w, w * 0.94, 't_peau_c' if k < 1 else 't_peau_r')
        if k == 2:
            for s in (1, -1):
                bloc(m, h, [q[0] + s * w * 0.52, q[1] - w * 0.16, q[2] - L / 8], [w * 0.42, w * 0.56, w * 0.8], 't_peau_r')
            if verrue:
                bloc(m, h, [q[0] + w * 0.56, q[1] + w * 0.1, q[2] - L / 8], [1.7, 1.5, 1.7], 't_peau_o', (0, 30, 0))
                plume(m, h, [q[0] + w * 0.56 + 0.8, q[1] + w * 0.1 + 0.4, q[2] - L / 8], [0.8, 0.8, -0.3], 3.0, 1.0, 't_crin')
        q = [q[i] + u[i] * L / 4 for i in range(3)]
        d = [u[0], u[1] - 0.20 - pend, u[2]]


# ====================================================================== LE TROLL MOUSSU
def mousse(pierre=False):
    palette('mousse', pierre)
    m = Model('troll_moussu')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 24, 3])
    t, h, j = 'torse', 'tete', 'machoire'
    m.segment('bassin', [0, 19.5, 3], [0, 1, 0], 10, 19, 14, 't_peau')
    m.bone(t, 'bassin', [0, 27, 3])
    chaine(m, t, [[0, 25, 3.4], [0, 34, 3.4], [0, 44, 1.0], [0, 53, -4.5]], [(22, 17), (26, 19), (25, 17)], ['t_peau', 't_peau', 't_peau'], 2.2)
    bloc(m, t, [0, 31, -5.4], [19, 13, 6], 't_peau_c', (-8, 0, 0))                                      # bedaine
    bloc(m, t, [0, 29.6, -8.7], [2.0, 2.0, 0.8], 't_vide', (0, 0, 20))
    for s in (1, -1):
        bloc(m, t, P(s, 5.6, 42.4, -8.4), [10.4, 7.6, 4.0], 't_peau_c', (14, -s * 10, s * 6))
    # ---- le jardin du dos
    for (x, y, z, l, hh, p, a) in ((0, 55.4, 0, 20, 4.6, 14, 26), (-7.4, 50.6, 9.6, 13, 5.2, 11, 52), (6.8, 48.4, 11.2, 14, 5.2, 11, 60), (-3.0, 41.6, 14.0, 15, 5, 10, 78), (8.4, 38.6, 13.2, 9, 4.4, 9, 80)):
        bloc(m, t, [x, y, z], [l, hh, p], 't_mousse', (a, x * 1.2, 0))
    for (x, y, z, l) in ((-9.6, 55.0, 4.6, 7.6), (9.4, 53.6, 5.2, 6.4), (1.6, 48.8, 12.4, 6.4)):
        bloc(m, t, [x, y, z], [l, l * 0.8, l * 0.9], 't_roche', (24, x * 5, x * 2))
    champignon(m, t, [-3.6, 55.0, 4.0], [-0.12, 1, 0.24], 10.5, 5.0)
    champignon(m, t, [1.6, 56.0, 3.2], [0.22, 1, 0.10], 6.8, 3.4)
    champignon(m, t, [-7.2, 53.0, 8.6], [-0.4, 1, 0.5], 5.6, 2.8)
    champignon(m, t, [8.2, 48.6, 13.4], [0.4, 0.7, 0.8], 5.4, 2.5, 't_lum')
    champignon(m, t, [4.6, 45.4, 15.0], [0.1, 0.6, 1], 4.6, 2.0, 't_lum')
    champignon(m, t, [10.6, 45.8, 12.4], [0.8, 0.7, 0.7], 3.8, 1.7, 't_lum')
    fougere(m, t, [6.4, 55.0, 4.0], 7, 14, 3.0)
    fougere(m, t, [-6.6, 44.8, 14.4], 6, 11, 2.6, a0=20)
    for r in range(3):                                                # lichens qui pendent du dos et des flancs
        for k in range(7):
            x = (k - 3) * 3.9 + (r % 2) * 1.6
            plume(m, t, [x, 50.4 - r * 7.4, 11.6 + r * 1.6 - abs(x) * 0.22], [x * 0.02, -1, 0.16], 12.5 - (k % 3), 4.8, ('t_lichen', 't_crin2')[(k + r) % 3 == 0])
    for s in (1, -1):
        for k in range(4):
            plume(m, t, P(s, 12.6, 49 - k * 1.2, -5 + k * 3.8), [s * 0.12, -1, 0], 13 - k % 2 * 2, 5.0, ('t_lichen', 't_crin2')[k % 2], droit=True)
    for k in range(5):                                                # poils de la poitrine
        plume(m, t, [(k - 2) * 2.6, 45.6 - abs(k - 2) * 0.6, -11.0], [(k - 2) * 0.05, -1, -0.12], 7.4, 3.6, 't_crin2')
    # ---- pagne d'ecorce et de peaux, corde, os
    ceinture(m, 'bassin', [0, 25.4, 2.6], 11.6, 9.4, 2.6, 'v_corde', 1.8)
    manteau(m, 'bassin', [0, 25, 2.6], 11.8, 9.6, 15, 14, 6.0, ('t_crin', 't_crin2', 't_crin'), 0.24)
    for x, L in ((-5, 11), (0, 14), (5, 10.5)):
        m.segment('bassin', [x, 25, -7.8], [x * 0.03, -1, -0.12], L, 4.6, 0.9, 't_ecorce')
    m.segment('bassin', [-7.6, 23.4, -9.0], [1, -0.16, 0], 9.6, 1.5, 1.5, 'v_os')
    for x in (-8.2, 1.8):
        for q in (0.9, -0.9):
            bloc(m, 'bassin', [x, 22.8 + q + (0.4 if x < 0 else -0.6), -9.0], [2.0, 1.9, 1.9], 'v_os')
    # ---- jambes courtes et arquees
    for s in (1, -1):
        c, ti, p = ['%s_%s' % (n, cote(s)) for n in ('cuisse', 'tibia', 'pied')]
        m.mirror_group('ja')
        m.bone(c, 'bassin', P(s, 7.4, 22, 3), (0, 0, s * 4))
        m.segment(c, P(s, 7.2, 23, 3), [s * 0.16, -1, -0.28], 13, 9.4, 10.4, 't_peau')
        m.bone(ti, c, P(s, 9.0, 12, 0))
        m.segment(ti, P(s, 9.0, 13.4, -0.4), [0, -1, 0.24], 11, 7.4, 8.0, 't_peau')
        bloc(m, ti, P(s, 9.0, 12.6, -3.8), [6.2, 5.4, 2.6], 't_peau_c')                                  # genou
        manteau(m, ti, P(s, 9.0, 11.0, 0.6), 3.8, 4.2, 8, 8.4, 4.6, ('t_crin2', 't_crin'), 0.30)
        m.bone(p, ti, P(s, 9.0, 4, 2), (0, 0, -s * 4))
        pied_nu(m, p, s, 9.2, 1.14, 1.4)
        m.mirror_group(None)
    # ---- bras immenses
    for s in (1, -1):
        b, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(b, t, P(s, 13, 49, -4), (8, 0, s * 12))
        m.mirror_group('br')
        bloc(m, b, P(s, 14.4, 48.2, -4), [10.4, 10.4, 12], 't_peau', (0, 0, -s * 18))
        m.segment(b, P(s, 14.8, 49, -4), [s * 0.05, -1, 0.05], 20, 7.6, 8.6, 't_peau')
        m.bone(v, b, P(s, 15.6, 30, -3), (22 if s > 0 else 44, 0, 0))
        m.segment(v, P(s, 15.6, 31.4, -3), [0, -1, 0], 18, 7.6, 8.4, 't_peau')
        bloc(m, v, P(s, 15.8, 23, -3), [9.2, 10, 9.8], 't_peau')
        bloc(m, v, P(s, 15.6, 31.0, -0.4), [5.4, 5.0, 4.6], 't_peau_c', (30, 0, 0))                      # coude
        for r in range(2):
            manteau(m, v, P(s, 15.7, 29.4 - r * 4.4, -2.6), 4.4, 4.8, 9, 10.6, 5.0, ('t_crin2', 't_lichen', 't_crin'), 0.24, decale=0.5 * r)
        m.mirror_group(None)
        bloc(m, b, P(s, 14.8, 53.0, -3.6), [11, 3.8, 12.4], 't_mousse', (0, 0, -s * 16))
        for k in range(4):
            plume(m, b, P(s, 19.6, 52.0 - (k % 2), -8.4 + k * 3.2), [s * 0.20, -1, 0], 12 - k % 2 * 3, 4.6, 't_lichen', droit=True)
        m.bone(mn, v, P(s, 15.6, 14, -3), (0, 0, 0))
        if s > 0:
            m.mirror_group('mn')
            main_ouverte(m, mn, s, P(s, 15.6, 14.4, -3), ('t_peau', 't_peau_c', 't_ongle'), 1.28)
            m.mirror_group(None)
        else:
            poing(m, mn, s, P(s, 15.6, 11.0, -3), ('t_peau', 't_ongle'), 1.12)
    champignon(m, 'bras_r', [-17.4, 53, -5], [-0.5, 1, -0.1], 5.4, 2.6)
    champignon(m, 'bras_r', [-15.0, 54, -1], [-0.1, 1, 0.2], 3.6, 1.8)
    # ---- tete basse, projetee en avant
    m.bone('cou', t, [0, 50, -9])
    m.segment('cou', [0, 48.4, -4], [0, 0.02, -1], 11, 13, 13, 't_peau_o')
    m.bone(h, 'cou', [0, 49, -14])
    m.cube(h, [-8.2, 46.0, -25], [16.4, 11.6, 13.4], 't_peau')
    m.cube(h, [-6.6, 57.0, -23], [13.2, 2.8, 10.6], 't_peau')
    m.cube(h, [-8.8, 44.0, -25.8], [17.6, 4.4, 11.4], 't_peau_c')
    m.cube(h, [-7.2, 43.6, -25.0], [14.4, 0.7, 9], 't_gueule')
    yeux(m, h, 0, 4.6, 53.2, -25.4, 1.06, colere=9)
    nez(m, h, [0, 53.4, -24.4], 15.5, 6.2, 0.10)
    m.bone(j, h, [0, 44.6, -15])
    m.cube(j, [-8.6, 38.0, -26.4], [17.2, 4.8, 13], 't_peau')
    m.cube(j, [-6.4, 36.4, -25.4], [12.8, 2.4, 9], 't_peau_c')
    m.cube(j, [-7.0, 42.6, -25.4], [14, 0.6, 9], 't_gueule')
    m.cube(j, [-3.0, 42.8, -25], [6, 1.0, 9], 't_langue')
    m.cube(j, [-9.0, 41.6, -27.0], [18, 1.8, 2.2], 't_peau_r')                                         # grosse levre
    for x, L, e, hh in ((-6.6, 4.6, 2.2, 1), (-3.2, 2.4, 1.9, 1), (2.4, 2.0, 1.7, 1), (5.2, 3.2, 2.1, 1)):
        bloc(m, j, [x, 43.2 + L / 2, -25.9], [e, L, 1.6], 't_dent', (0, 0, x * 1.4))
    for x, L in ((-4.8, 2.6), (3.9, 3.0)):
        bloc(m, h, [x, 43.6 - L / 2, -25.2], [1.9, L, 1.5], 't_dent', (0, 0, -x))
    for s in (1, -1):
        bloc(m, h, P(s, 6.8, 48.4, -24.9), [4.4, 3.4, 2.4], 't_peau_c', (0, 0, s * 18))
        oreille(m, h, s, P(s, 7.6, 52.6, -18), 19, 1.22, s > 0, -0.12)
        for k in range(4):
            plume(m, h, P(s, 8.4, 56.8 - k * 1.2, -22.6 + k * 2.9), [s * 0.34, -1, 0.10], 12.5 + k, 5.0, ('t_crin', 't_crin2')[k % 2], droit=k < 2)
    for r in range(4):                                                # tignasse avec brindilles
        for k in range(5):
            x = (k - 2) * 3.4
            plume(m, h, [x, 60.0 - r * 0.8, -21 + r * 3.0], [x * 0.09, 0.62 - r * 0.32, 0.5 if r else -0.05], 9.5 + r * 1.4 - (k % 2) * 2, 5.4, ('t_crin', 't_crin2', 't_crin')[(r + k) % 3], roll=-x * 4)
    for (x, z, d) in ((3.6, -19, (0.5, 1, 0.1)), (-4.4, -17, (-0.7, 1, 0.3))):
        _, f = m.segment(h, [x, 59, z], d, 9, 1.3, 1.3, 't_ecorce')
        m.segment(h, [x + d[0] * 4, 59 + 4.4, z + d[2] * 4], [d[0] * 2.4, 0.8, -0.5], 5.2, 0.9, 0.9, 't_ecorce')
        for k in range(3):
            plume_(m, h, [f[0], f[1] - 1.4, f[2]], [math.sin(k * 2.1), 0.5, math.cos(k * 2.1)], 4.4, 2.8, 't_fougere')
    for r in range(2):                                                # barbiche de lichen
        for k in range(5 - r):
            x = (k - (4 - r) / 2) * 2.9
            plume(m, j, [x, 38.0 - r, -25.4 + r * 2.6], [x * 0.04, -1, -0.06], 12.5 - abs(x) * 0.7 + r * 2, 4.6, ('t_lichen', 't_crin2')[(k + r) % 2])
    queue(m, 'bassin', [[0, 24, 11], [2, 17, 17], [5, 10, 20], [9, 7, 24], [13, 9, 28]], 3.6)
    # ---- gourdin : une souche arrachee, racines en l'air
    lx, ly, lz = -15.6, 11.0, -3
    m.bone('arme', 'main_r', [lx, ly, lz], (-62, 0, 30))
    a = 'arme'
    m.segment(a, [lx, ly - 13, lz], [0, 1, 0], 25, 4.6, 4.6, 't_ecorce')
    m.segment(a, [lx, ly + 10, lz], [0.02, 1, 0], 15, 7.2, 7.2, 't_ecorce')
    m.segment(a, [lx, ly + 23, lz], [0.02, 1, 0], 16, 10.4, 10.4, 't_ecorce', roll=20)
    bloc(m, a, [lx, ly - 13.2, lz], [4.0, 0.8, 4.0], 't_coupe')
    for k in range(8):
        an = math.radians(k * 45 + 10)
        d = [math.sin(an) * 0.9, 0.75 + 0.3 * (k % 2), math.cos(an) * 0.9]
        m.horn(a, [lx + math.sin(an) * 3.4, ly + 35.0, lz + math.cos(an) * 3.4], d, 15 - (k % 3) * 2.6, 4.2, 't_ecorce', bend=(0.12 * (-1) ** k, -0.22 + 0.2 * (k % 2), 0.1), parts=5)
    bloc(m, a, [lx, ly + 38.4, lz], [11, 4.4, 11], 't_mousse', (0, 20, 4))
    for (dx, dz, yy) in ((5.0, 1.0, 29), (-1, -5.2, 26), (-5, 2, 31)):
        champignon(m, a, [lx + dx, ly + yy, lz + dz], [dx * 0.3, 0.5, dz * 0.3], 3.6, 2.0, 't_lum')
    return m


# ====================================================================== LE TROLL A DEUX TETES
def deux(pierre=False):
    palette('deux', pierre)
    m = Model('troll_deux_tetes')
    m.bone('root', None, [0, 0, 0])
    m.bone('bassin', 'root', [0, 33, 2])
    b, t = 'bassin', 'torse'
    m.segment(b, [0, 27, 2], [0, 1, 0], 12, 25, 18, 't_peau')
    m.bone(t, b, [0, 37, 2])
    chaine(m, t, [[0, 35, 2], [0, 46, 2], [0, 58, 0.6], [0, 69, -2.4]], [(28, 20), (34, 22.5), (41, 21.5)], ['t_peau', 't_peau', 't_peau'], 2.2)
    bloc(m, t, [0, 43, -8.2], [25, 17, 7], 't_peau_c', (-4, 0, 0))
    bloc(m, t, [0, 40.4, -11.8], [2.4, 2.4, 0.8], 't_vide', (0, 0, 14))
    for s in (1, -1):
        bloc(m, t, P(s, 9.2, 58.6, -9.4), [17.4, 12, 5.4], 't_peau_c', (6, -s * 9, s * 5))
        bloc(m, t, P(s, 15.2, 46.6, -1), [5, 14, 16], 't_peau_o', (0, 0, -s * 8))
        for k in range(3):                                            # plis du ventre
            bloc(m, t, P(s, 6.0, 48.8 - k * 4.4, -11.5), [11 - k, 0.7, 0.8], 't_peau_o', (0, 0, s * (6 - k * 4)))
    # ---- dalles de rocher sur le dos et les epaules, neige posee dessus
    for (x, y, z, l, hh, p, a, zz) in ((0, 70.5, 6.4, 21, 7, 14, 24, 3), (-10.5, 63.5, 11.4, 17, 14, 7, -14, 12), (10.2, 62.0, 11.8, 18, 13, 7, -10, -9), (-1.0, 51.0, 13.2, 22, 13, 6.4, 4, 5),
                                   (-13, 51.6, 11, 10, 11, 6, 2, 16), (13.6, 49.8, 11, 9, 10, 6, 2, -14)):
        bloc(m, t, [x, y, z], [l, hh, p], 't_roche', (a, 0, zz))
        bloc(m, t, [x, y + hh / 2 + 0.2, z - 0.4], [l * 0.92, 3.6, p * 0.9], 't_mousse', (a, 0, zz))
    for (x, y, z, d, L, e) in ((-4, 73, 9, (-0.25, 1, 0.6), 15, 6.4), (5, 72.4, 9.6, (0.3, 1, 0.7), 12, 5.6), (0.6, 64, 14.4, (0, 0.8, 1), 11, 5.4), (-9, 60, 14, (-0.4, 0.7, 1), 8.6, 4.6), (9.4, 57.6, 14.4, (0.4, 0.6, 1), 9.4, 4.8)):
        m.horn(t, [x, y, z], list(d), L, e, 't_roche', parts=3)
    # ---- chaudron, crane de vache et peaux a la ceinture
    ceinture(m, b, [0, 37.0, 1.4], 16.4, 12.0, 4.0, 'v_cuir', 2.0, 16)
    ceinture(m, b, [0, 37.0, 1.4], 17.0, 12.6, 1.2, 'v_corde', 1.8, 16)
    for r in range(2):
        manteau(m, b, [0, 36.0 - r * 4.4, 1.6], 16.4, 11.8, 18, 17 - r * 2, 7.4, ('t_crin2', 't_crin', 't_crin2'), 0.20, decale=0.5 * r)
    q = [0, 34.6, -14.2]
    bloc(m, b, q, [6.6, 6.0, 4.0], 'v_os')
    bloc(m, b, [0, 30.2, -15.0], [4.6, 5.4, 3.4], 'v_os', (8, 0, 0))
    for s in (1, -1):
        bloc(m, b, P(s, 2.0, 34.6, -16.2), [1.7, 1.9, 0.6], 'v_vide')
        bloc(m, b, P(s, 1.0, 28.4, -16.6), [1.0, 1.2, 0.6], 'v_vide')
        m.horn(b, P(s, 3.0, 36.4, -14.4), [s, 0.12, -0.05], 10, 2.4, 'v_os', bend=(-s * 0.18, 0.34, -0.1), parts=4)
    m.bone('chaudron', b, [14.6, 35.4, -7.4])
    for k, (l, hh, y) in enumerate(((8.4, 2.0, 21.6), (10.4, 4.6, 25), (9.2, 1.6, 28))):
        for ro in (0, 45):
            bloc(m, 'chaudron', [16.4, y, -9.0], [l * 0.92, hh, l * 0.92], 'v_fer2', (0, ro, 0))
    bloc(m, 'chaudron', [16.4, 28.7, -9.0], [6.6, 0.5, 6.6], 't_lum')
    for s in (1, -1):
        m.segment('chaudron', [16.4 + s * 4.4, 28, -9.0], [-s * 0.55, 1, 0], 8.6, 0.9, 0.9, 'v_fer')
    # ---- jambes piliers
    for s in (1, -1):
        c, ti, p = ['%s_%s' % (n, cote(s)) for n in ('cuisse', 'tibia', 'pied')]
        m.mirror_group('ja')
        m.bone(c, b, P(s, 10, 31, 2), (0, 0, s * 4))
        m.segment(c, P(s, 10, 32.6, 2), [s * 0.10, -1, -0.16], 18, 13.4, 14.4, 't_peau')
        m.bone(ti, c, P(s, 11.4, 16, -0.4))
        m.segment(ti, P(s, 11.4, 17.6, -0.6), [0, -1, 0.14], 15, 10.8, 11.4, 't_peau')
        bloc(m, ti, P(s, 11.4, 17.2, -6.2), [8.6, 7.0, 3.4], 't_roche', (-6, 0, s * 6))
        for k in range(3):
            bloc(m, ti, P(s, 11.4, 11.4 - k * 2.4, 0.4), [11.6, 1.3, 12.4], 'v_corde', (0, 0, 9 if k % 2 else -9))
        m.bone(p, ti, P(s, 11.4, 5, 1.6), (0, 0, -s * 4))
        pied_nu(m, p, s, 11.4, 1.5, 1.4)
        m.mirror_group(None)
    # ---- bras
    for s in (1, -1):
        br, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(br, t, P(s, 21, 65, -1), (4 if s > 0 else 12, 0, s * 14))
        m.mirror_group('br')
        bloc(m, br, P(s, 23, 63.4, -1), [14, 14, 16], 't_peau', (0, 0, -s * 16))
        m.segment(br, P(s, 23.4, 64, -1), [s * 0.03, -1, 0.04], 24, 11, 12, 't_peau')
        bloc(m, br, P(s, 23.6, 51, -2), [12, 11, 13.4], 't_peau_c')
        m.bone(v, br, P(s, 24, 41, 0), (26 if s > 0 else 42, 0, 0))
        m.segment(v, P(s, 24, 43, 0), [0, -1, 0], 22, 10.4, 11.4, 't_peau')
        bloc(m, v, P(s, 24.2, 33, 0), [13, 13, 14], 't_peau')
        m.mirror_group(None)
        for (dx, y, z, l, hh, pr, a) in ((1.6, 70.0, -1, 17, 6.6, 19, 14), (6.6, 65.0, -2, 7, 11, 16, 24)):
            bloc(m, br, P(s, 22 + dx, y, z), [l, hh, pr], 't_roche', (0, s * 6, -s * a))
            bloc(m, br, P(s, 22 + dx, y + hh / 2 + 0.2, z), [l * 0.94, 3.4, pr * 0.92], 't_mousse', (0, s * 6, -s * a))
        for z, L in ((-6, 7), (1, 10), (6, 6.6)):
            m.horn(br, P(s, 26, 71.4, z), [s * 0.6, 1, z * 0.03], L, 4.4, 't_roche', parts=3)
        if s > 0:                                                     # manchette de roche
            for k in range(3):
                bloc(m, v, [24.4, 36.0 - k * 5.0, -0.2], [15.4 - k, 4.4, 16 - k], 't_roche', (0, k * 9, (k - 1) * 6))
        else:
            for k in range(5):
                bloc(m, v, [-24, 37 - k * 2.5, 0], [13.6, 1.5, 14.6], 'v_corde', (0, 0, 8 if k % 2 else -8))
        m.bone(mn, v, P(s, 24, 21, 0))
        if s > 0:
            main_ouverte(m, mn, s, P(s, 24, 21.6, 0), ('t_peau', 't_peau_c', 't_ongle'), 1.72)
        else:
            poing(m, mn, s, P(s, 24, 17, 0), ('t_peau', 't_ongle'), 1.5)
    # ================= tete gauche (cote +) : le mechant, crete rousse, machoire en avant
    m.bone('cou', t, [9.4, 68, -4], (0, -10, -9))
    X = 9.6
    m.segment('cou', [X, 65, -3], [0, 0.72, -1], 13, 11.4, 11.4, 't_peau_o')
    h, j = 'tete', 'machoire'
    m.bone(h, 'cou', [X, 72, -9])
    m.cube(h, [X - 7, 71.6, -19.4], [14, 11, 13.4], 't_peau')
    m.cube(h, [X - 5.6, 82.2, -17.6], [11.2, 2.6, 10.6], 't_peau')
    m.cube(h, [X - 7.4, 69.6, -20.2], [14.8, 4.2, 11], 't_peau_c')
    m.cube(h, [X - 6, 69.2, -19.6], [12, 0.7, 8], 't_gueule')
    bloc(m, h, [X, 80.6, -20.4], [14.6, 2.8, 3.4], 't_peau_o')
    yeux(m, h, X, 3.8, 77.9, -20.0, 0.96, sourcil='t_crin', colere=19)
    nez(m, h, [X, 77.0, -19.6], 8.0, 5.2, -0.05, False)
    m.segment(h, [X - 3.2, 73.8, -26.2], [1, 0, 0], 6.4, 1.1, 1.1, 'v_os')                              # os dans le nez
    m.bone(j, h, [X, 70.6, -11])
    m.cube(j, [X - 7.6, 64.6, -21.6], [15.2, 4.8, 13], 't_peau')
    m.cube(j, [X - 5.4, 63.0, -21.0], [10.8, 2.4, 8], 't_peau_c')
    m.cube(j, [X - 6.2, 69.0, -20.8], [12.4, 0.6, 8], 't_gueule')
    m.cube(j, [X - 7.9, 67.8, -22.2], [15.8, 1.7, 2.0], 't_peau_r')
    for s in (1, -1):
        m.horn(j, [X + s * 5.2, 69.0, -21.2], [s * 0.12, 1, -0.12], 6.8 if s > 0 else 4.4, 2.7, 't_dent', bend=(-s * 0.08, 0, 0.10), parts=3)
    for k in range(4):
        bloc(m, j, [X - 3.0 + k * 2.0, 70.0, -21.2], [1.6, 2.2 + (k % 2), 1.4], 't_dent', (0, 0, (k - 1.5) * 5))
    oreille(m, h, 1, [X + 6.6, 77.4, -13], 14, 1.15, True, 0.12)
    oreille(m, h, -1, [X - 6.6, 78.4, -13], 7.5, 0.9, False, 0.5)
    for k in range(7):                                                # crete de guerrier
        for q_ in (1, -1):
            plume(m, h, [X + q_ * 0.7, 84.0 - max(0, k - 4) * 1.6, -18 + k * 2.3], [q_ * 0.16, 1 - k * 0.12, -0.25 + k * 0.17], 11.5 - abs(k - 2.5) * 0.9, 5.4, 't_crin', droit=True)
    for k in range(4):
        plume(m, j, [X + (k - 1.5) * 2.8, 64.4, -21.2], [(k - 1.5) * 0.08, -1, -0.12], 9.0 - abs(k - 1.5), 4.4, 't_crin')
    # ================= tete droite (cote -) : le benet, chauve, grand nez, un nid sur le crane
    m.bone('cou2', t, [-9.4, 67, -4], (0, 12, 12))
    X = -10.4
    m.segment('cou2', [X, 62.4, -3], [0, 0.42, -1], 14, 11, 11.4, 't_peau_o')
    h, j = 'tete2', 'machoire2'
    m.bone(h, 'cou2', [X, 68, -10])
    m.cube(h, [X - 6.4, 66.8, -21], [12.8, 12.8, 13], 't_peau')
    m.cube(h, [X - 5.2, 79.2, -19.6], [10.4, 2.6, 10.4], 't_peau')
    m.cube(h, [X - 6.9, 65.0, -21.8], [13.8, 4.0, 11], 't_peau_c')
    m.cube(h, [X - 5.4, 64.6, -21.0], [10.8, 0.7, 8], 't_gueule')
    yeux(m, h, X, 3.4, 74.4, -21.6, 0.94, mats=('t_poire2', 't_poire2'), sourcil='t_crin2', colere=-14, tailles=(0.82, 1.24))
    nez(m, h, [X, 73.6, -21.0], 13.5, 5.2, 0.12)
    m.bone(j, h, [X, 66, -12], (-9, 0, 0))
    m.cube(j, [X - 6.4, 60.6, -21.8], [12.8, 4.0, 12], 't_peau')
    m.cube(j, [X - 5.2, 64.4, -21.0], [10.4, 0.5, 8], 't_gueule')
    m.cube(j, [X - 6.7, 63.2, -22.4], [13.4, 1.5, 1.9], 't_peau_r')
    m.cube(j, [X + 0.8, 60.0, -24.2], [3.8, 4.8, 1.0], 't_langue')                                    # langue pendante
    m.cube(j, [X + 0.8, 64.4, -24.0], [3.8, 0.9, 9], 't_langue')
    for x, L in ((-4.4, 2.6), (-1.8, 3.4)):
        bloc(m, j, [X + x, 64.6 + L / 2, -21.4], [2.0, L, 1.4], 't_dent', (0, 0, x))
    bloc(m, h, [X + 2.6, 63.6, -21.0], [2.2, 2.8, 1.4], 't_dent')
    oreille(m, h, -1, [X - 6.0, 73.6, -14], 16, 1.2, True, -0.30)
    oreille(m, h, 1, [X + 6.0, 73.6, -14], 8.0, 1.0, False, 0.2)
    for r in range(2):                                                # nid et trois oeufs
        for k in range(12):
            a = math.radians(k * 30 + r * 15)
            m.segment(h, [X + math.sin(a) * 4.6, 82.4 + r * 1.3, -14.6 + math.cos(a) * 4.6], [math.cos(a) + 0.25 * math.sin(a), 0.14 * (-1) ** k, -math.sin(a) + 0.25 * math.cos(a)], 5.6, 1.2, 1.2, 't_ecorce')
    for k in range(3):
        a = math.radians(k * 120 + 40)
        bloc(m, h, [X + math.sin(a) * 1.8, 84.6, -14.6 + math.cos(a) * 1.8], [2.4, 3.2, 2.4], 't_oeuf', (10, k * 40, 8))
    for s in (1, -1):
        for k in range(3):
            plume(m, h, [X + s * 6.2, 74 - k * 0.8, -13 + k * 2.6], [s * 0.3, -1, 0.15], 10, 4.4, 't_crin2', droit=k == 0)
    queue(m, b, [[0, 34, 11], [-3, 25, 18], [-7, 15, 22], [-12, 9, 27], [-17, 10, 32]], 4.8, 't_crin')
    # ---- masse : un rocher ficele au bout d'un tronc
    lx, ly = -24, 17.0
    m.bone('arme', 'main_r', [lx, ly, 0], (-66, 0, 42))
    a = 'arme'
    m.segment(a, [lx, ly - 15, 0], [0, 1, 0], 66, 6.0, 6.0, 't_ecorce')
    for dy, an in ((14, 40), (26, 200)):
        t_ = math.radians(an)
        m.horn(a, [lx + math.sin(t_) * 2.4, ly + dy, math.cos(t_) * 2.4], [math.sin(t_), 0.7, math.cos(t_)], 6, 2.6, 't_ecorce', parts=2)
    c = [lx, ly + 46, 0]
    bloc(m, a, c, [19, 21, 22], 't_roche', (4, 10, 6))
    bloc(m, a, [c[0], c[1] + 1, c[2]], [23, 14, 17], 't_roche', (-6, -8, -8))
    bloc(m, a, [c[0], c[1] - 1, c[2]], [14, 17, 27], 't_roche', (8, 4, 0))
    bloc(m, a, [c[0], c[1] + 11.4, c[2]], [15, 4, 17], 't_mousse', (4, 10, 6))
    for ro in (34, -34):
        for q_ in (-3, 0, 3):
            bloc(m, a, [c[0], c[1] + 10.9, c[2] + q_ * 0.7], [15, 1.7, 2.0], 'v_corde', (0, ro, 0))
            for s in (1, -1):
                bloc(m, a, [c[0] + s * 12.0, c[1] + q_ * 0.66, c[2]], [1.8, 1.7, 19], 'v_corde', (ro, 0, 0))
                bloc(m, a, [c[0], c[1] + q_ * 0.66, c[2] + s * 13.8], [17, 1.7, 1.6], 'v_corde', (0, 0, ro))
    return m


# ====================================================================== LE TROLL PASSEUR
def marais(pierre=False):
    palette('marais', pierre)
    m = Model('troll_passeur')
    m.bone('root', None, [0, 0, 0])
    b, t, h, j = 'bassin', 'torse', 'tete', 'machoire'
    m.bone(b, 'root', [0, 17, 4])
    m.segment(b, [0, 14, 4], [0, 1, 0], 7, 12.5, 10, 't_peau')
    m.bone(t, b, [0, 20, 4])
    chaine(m, t, [[0, 18.6, 4.4], [0, 26, 4.8], [0, 33, 2.0], [0, 37.4, -3.4]], [(13.6, 11.4), (15.4, 12), (15, 10.4)], ['t_peau', 't_peau', 't_peau'], 1.8)
    bloc(m, t, [0, 23.4, -1.4], [11.4, 9.4, 4.6], 't_peau_c', (-10, 0, 0))
    for k in range(3):
        bloc(m, t, [0, 26.6 - k * 2.7, -3.8 + k * 0.2], [8.6 - k * 0.6, 0.7, 1.2], 't_peau_o')
    # ---- pagne de filet, algues
    ceinture(m, b, [0, 19.4, 4], 7.8, 6.6, 2.0, 'v_corde', 1.4, 12)
    manteau(m, b, [0, 19, 4], 8.0, 6.8, 13, 11, 4.4, ('t_crin', 't_crin2'), 0.24)
    for k in range(3):
        plume(m, b, [(k - 1) * 3.6, 18.8, -3.6], [(k - 1) * 0.06, -1, -0.16], 9.4 - abs(k - 1), 4.0, 't_osier')
    m.segment(b, [6.4, 18.6, -1.8], [0.3, -1, -0.2], 2.6, 0.7, 0.7, 'v_corde')                        # bourse du peage
    bloc(m, b, [7.4, 14.0, -2.6], [4.4, 4.6, 4.2], 'v_cuir', (0, 0, 8))
    bloc(m, b, [7.2, 16.4, -2.5], [2.6, 1.4, 2.6], 'v_or')
    # ---- jambes de grenouille
    for s in (1, -1):
        c, ti, p = ['%s_%s' % (n, cote(s)) for n in ('cuisse', 'tibia', 'pied')]
        m.mirror_group('ja')
        m.bone(c, b, P(s, 5.4, 16, 4))
        m.segment(c, P(s, 5.2, 16.6, 4.4), [s * 0.62, -0.42, -1], 10.4, 6.0, 6.8, 't_peau')
        m.bone(ti, c, P(s, 10.0, 12.6, -4))
        m.segment(ti, P(s, 10.0, 13.6, -4.6), [-s * 0.06, -1, 0.42], 12, 4.8, 5.2, 't_peau')
        bloc(m, ti, P(s, 10.0, 12.8, -6.0), [5.0, 4.6, 3.4], 't_peau_c')
        for k in range(3):
            plume(m, ti, P(s, 11.8, 11.6 - k * 1.8, -4.2 + k * 1.4), [s * 0.3, -1, 0.3], 7, 3.6, 't_crin', droit=True)
        m.bone(p, ti, P(s, 9.6, 3.4, 0))
        pied_nu(m, p, s, 9.8, 0.92, 0.6, True)
        m.mirror_group(None)
    # ---- bras tres longs, mains palmees
    for s in (1, -1):
        br, v, mn = 'bras_' + cote(s), 'avbras_' + cote(s), 'main_' + cote(s)
        m.bone(br, t, P(s, 8, 35, -2), (-4 if s > 0 else 20, 0, s * 14))
        m.mirror_group('br')
        bloc(m, br, P(s, 8.8, 34.6, -2), [6.6, 6.8, 7.4], 't_peau', (0, 0, -s * 16))
        m.segment(br, P(s, 9, 35, -2), [s * 0.05, -1, 0.05], 15, 4.6, 5.2, 't_peau')
        m.bone(v, br, P(s, 9.7, 20.8, -1.4), (40 if s > 0 else 58, 0, 0))
        m.segment(v, P(s, 9.7, 22, -1.4), [0, -1, 0], 14, 4.2, 4.8, 't_peau')
        bloc(m, v, P(s, 9.8, 17, -1.4), [5.4, 7, 6.0], 't_peau')
        for k in range(4):                                            # nageoire d'algue sous l'avant-bras
            plume(m, v, P(s, 9.8, 20.6 - k * 2.6, 1.0), [s * 0.1, -0.7, 1], 7.6 - k, 3.4, ('t_crin', 't_crin2')[k % 2], droit=True)
        m.mirror_group(None)
        m.bone(mn, v, P(s, 9.7, 8.6, -1.4))
        if s > 0:
            main_ouverte(m, mn, s, P(s, 9.7, 9.0, -1.4), ('t_peau', 't_peau_c', 't_ongle'), 0.84, 1.25, True)
        else:
            poing(m, mn, s, P(s, 9.7, 6.2, -1.4), ('t_peau', 't_ongle'), 0.72)
    # ---- tete : nez pointu interminable, petits yeux ronds, rideau d'algues, nenuphar sur le crane
    m.bone('cou', t, [0, 36, -6])
    m.segment('cou', [0, 34.4, -3.6], [0, 0.12, -1], 8, 7.4, 7.6, 't_peau_o')
    m.bone(h, 'cou', [0, 36.4, -9.6])
    m.cube(h, [-5.4, 34.6, -18.6], [10.8, 8.4, 10], 't_peau')
    m.cube(h, [-4.4, 42.6, -17.4], [8.8, 2.0, 8], 't_peau')
    m.cube(h, [-6.0, 33.0, -19.4], [12, 3.0, 9.4], 't_peau_c')
    m.cube(h, [-5.0, 32.7, -18.8], [10, 0.6, 7], 't_gueule')
    yeux(m, h, 0, 3.4, 40.0, -19.0, 0.90, sourcil='t_crin2', colere=8, tailles=(1.12, 0.94))
    q, d = [0, 39.4, -18.6], [0, -0.16, -1]
    for k in range(5):                                                # nez : tombe puis se releve
        e = (3.6, 3.6, 3.2, 2.5, 1.8)[k]
        g = math.sqrt(sum(x * x for x in d))
        u = [x / g for x in d]
        m.segment(h, q, u, 4.0, e, e, 't_peau_c' if k < 2 else 't_peau_r')
        q = [q[i] + u[i] * 3.4 for i in range(3)]
        d = [0.03, u[1] + (-0.24, -0.12, 0.16, 0.34, 0)[k], u[2]]
    bloc(m, h, [1.6, 39.4, -25.0], [1.5, 1.4, 1.5], 't_peau_o', (0, 30, 0))
    m.bone(j, h, [0, 33.4, -11], (-7, 0, 0))
    m.cube(j, [-5.8, 29.6, -19.6], [11.6, 3.0, 10], 't_peau')
    m.cube(j, [-3.6, 28.4, -19.0], [7.2, 1.8, 6], 't_peau_c')
    m.cube(j, [-4.8, 32.4, -18.8], [9.6, 0.5, 7], 't_gueule')
    m.cube(j, [-6.1, 31.6, -20.0], [12.2, 1.2, 1.6], 't_peau_r')
    for k in range(6):                                                # rangee de petites dents pointues
        x = (k - 2.5) * 1.8
        m.horn(j, [x, 32.4, -19.4], [0, 1, 0], 1.8 + (k * 7 % 3) * 0.7, 1.1, 't_dent', parts=2)
        if k % 2:
            m.horn(h, [x - 0.9, 33.2, -19.0], [0, -1, 0], 2.0, 1.1, 't_dent', parts=2)
    for s in (1, -1):
        oreille(m, h, s, P(s, 5.0, 39.4, -13.6), 14, 0.86, s < 0, 0.10)
        for k in range(5):
            plume(m, h, P(s, 5.4 + (k % 2) * 0.5, 43.4 - k * 0.7, -17 + k * 2.2), [s * 0.26, -1, 0.05 + 0.05 * k], 14 + k * 1.4, 4.0, ('t_crin', 't_crin2')[k % 2], droit=k in (0, 2))
    for r in range(3):
        for k in range(4):
            x = (k - 1.5) * 2.9
            plume(m, h, [x, 44.8 - r * 1.4, -13 + r * 2.6], [x * 0.08, 0.05 - r * 0.3, 1], 11 + r * 2, 4.4, ('t_crin', 't_crin2')[(r + k) % 2], roll=-x * 6)
    for k in range(3):
        plume(m, h, [(k - 1) * 3.4, 45.0, -16.4], [(k - 1) * 0.3, -0.25, -1], 5.0, 4.0, 't_crin2')
    for ro in (0, 45):
        bloc(m, h, [0.8, 45.4, -13.4], [10.4, 0.8, 10.4], 't_nenu', (-5, ro, 4))
    for k in range(8):
        a = math.radians(k * 45)
        plume_(m, h, [2.2, 45.8, -14.2], [math.sin(a), 0.5 + 0.7 * (k % 2), math.cos(a)], 4.8, 2.8, 't_fleur')
    bloc(m, h, [2.2, 46.8, -14.2], [1.6, 1.4, 1.6], 'v_or')
    for r in range(2):                                                # barbiche
        for k in range(3):
            x = (k - 1) * 2.6
            plume(m, j, [x, 29.4, -18.8 + r * 2.4], [x * 0.05, -1, -0.12], 9.4 + r * 2 - abs(x) * 0.6, 3.6, ('t_crin2', 't_crin')[(k + r) % 2])
    queue(m, b, [[0, 17, 9], [-1, 12, 13.6], [-3, 6, 16.4], [-6, 3, 19.4], [-10, 4.4, 22]], 2.6)
    # ---- hotte d'osier pleine de ce qu'il a pris aux voyageurs
    o = 'hotte'
    m.bone(o, t, [0, 34, 8], (-16, 0, 0))
    m.cube(o, [-7.0, 22, 9.4], [14, 15, 10.6], 't_osier')
    m.cube(o, [-7.8, 36.4, 8.6], [15.6, 1.8, 12.2], 'v_corde')
    m.cube(o, [-7.5, 21.6, 9.0], [15, 1.6, 11.6], 'v_corde')
    m.cube(o, [-7.4, 29, 9.1], [14.8, 1.2, 11.3], 'v_corde')
    for s in (1, -1):
        m.segment(t, P(s, 5.6, 37.6, 3.0), [0, 0.06, -1], 8.4, 2.0, 0.9, 'v_cuir')
        m.segment(t, P(s, 5.8, 38.0, -5.0), [-s * 0.1, -1, 0.16], 14, 2.0, 0.9, 'v_cuir')
    m.segment(o, [-4, 33, 13], [-0.3, 1, 0.1], 17, 1.6, 1.6, 'v_bois')                                # rame
    m.segment(o, [-8.8, 48.6, 14.4], [-0.3, 1, 0.1], 9.6, 5.0, 1.0, 'v_bois')
    m.segment(o, [3.4, 34, 12.6], [0.22, 1, -0.05], 12, 1.0, 1.9, 'v_acier')                          # epee d'aventurier
    bloc(m, o, [5.0, 41.4, 12.3], [5.4, 1.2, 1.4], 'v_or', (0, 0, -12))
    bloc(m, o, [5.6, 46.0, 12.0], [1.6, 1.6, 1.6], 'v_or', (0, 0, -12))
    bloc(m, o, [5.4, 44.0, 12.1], [1.2, 3.4, 1.2], 'v_cuir', (0, 0, -12))
    bloc(m, o, [2.6, 39.0, 16.4], [6.0, 4.4, 5.4], 't_pot', (8, 20, 12))                               # marmite de cuivre
    bloc(m, o, [2.2, 41.6, 16.4], [6.8, 1.0, 6.2], 't_pot', (8, 20, 12))
    bloc(m, o, [-1.4, 38.4, 11.6], [5.6, 4.6, 4.4], 'v_cuir', (0, 24, -10))
    m.segment(o, [-7.4, 33, 14.4], [-0.12, -1, 0], 3.2, 0.6, 0.6, 'v_corde')                           # poissons pendus
    for k, x in enumerate((-8.2, 8.2)):
        f = [x, 29.4 - k * 1.4, 14.4 - k * 2]
        bloc(m, o, f, [1.6, 6.0, 3.2], 'v_acier')
        bloc(m, o, [f[0], f[1] + 3.6, f[2]], [1.4, 2.0, 2.2], 'v_fer')
        m.horn(o, [f[0], f[1] - 2.8, f[2]], [0, -1, 0], 2.8, 3.0, 'v_acier', parts=2)
    bloc(m, t, [0, 38.6, 3.2], [13, 3.6, 7], 't_mousse', (24, 0, 0))
    champignon(m, t, [-6.6, 37.6, 0.4], [-0.6, 1, 0.1], 3.8, 1.8, 't_lum')
    champignon(m, t, [-7.8, 35.6, 2.6], [-1, 0.6, 0.2], 3.0, 1.4, 't_lum')
    # ---- perche de passeur, lanterne ou il a enferme un feu follet
    lx, ly, lz = -9.7, 6.2, -1.4
    m.bone('arme', 'main_r', [lx, ly, lz], (-80, 0, 14))
    a = 'arme'
    p = [lx, ly - 15, lz]
    for k, (dx, L) in enumerate(((0.05, 15), (-0.05, 16), (0.06, 15), (-0.02, 12))):
        _, p = m.segment(a, p, [dx, 1, 0], L, 2.2 - k * 0.15, 2.2 - k * 0.15, 't_ecorce')
    d = [0, 0.7, -1]
    for k in range(5):
        _, p = m.segment(a, p, d, 3.4, 1.7 - k * 0.12, 1.7 - k * 0.12, 't_ecorce')
        d = [0, d[1] - 0.42, d[2] + (0.05 if k < 3 else 0.5)]
    m.bone('lanterne', a, p, (14, 0, -8))
    x, y, z = p
    m.segment('lanterne', [x, y + 0.4, z], [0, -1, 0], 3.4, 0.7, 0.7, 'v_fer')
    m.cube('lanterne', [x - 2.0, y - 4.6, z - 2.0], [4, 1.6, 4], 'v_rouille')
    m.cube('lanterne', [x - 3.0, y - 5.6, z - 3.0], [6, 1.2, 6], 'v_rouille')
    m.cube('lanterne', [x - 3.0, y - 13.0, z - 3.0], [6, 1.2, 6], 'v_rouille')
    for i in (1, -1):
        for k in (1, -1):
            m.cube('lanterne', [x + i * 2.4 - 0.45, y - 12, z + k * 2.4 - 0.45], [0.9, 6.8, 0.9], 'v_rouille')
    m.cube('lanterne', [x - 1.5, y - 10.8, z - 1.5], [3, 3.4, 3], 't_follet')
    m.horn('lanterne', [x, y - 7.6, z], [0.1, 1, 0], 2.4, 1.8, 't_follet', parts=2)
    return m
