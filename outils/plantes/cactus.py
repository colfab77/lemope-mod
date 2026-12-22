"""Les cactus : le colosse saguaro (geant paisible), le guerrier oursin et le chamane figuier (clan des Piquants)."""
import math
from geo import Model
from formes_plantes import seg, pic, tube, feuille, fleur, raquette, cote


def colosse():
    m = Model('colosse_saguaro')
    m.bone('root', None, [0, 0, 0])
    for s in (1, -1):                                                    # deux souches en guise de jambes
        j = 'jambe_' + cote(s)
        m.bone(j, 'root', [s * 5.6, 12, 0])
        tube(m, j, [[s * 6.6, 0, 0.5], [s * 6.2, 5, 0.3], [s * 5.4, 13, 0]], [5.6, 4.8, 5.2], 8, 'p_saguaro_vieux', cle='jb', piques=(4, 2.4, 'p_epine'))
        for a in (-60, -20, 20, 60, 120, 180, 240):                      # racines
            x, z = math.sin(math.radians(a)), -math.cos(math.radians(a))
            pic(m, j, [s * 6.6 + x * 4, 2.6, z * 4], [x, -0.35, z], 6.5, 2.6, 'p_racine', parts=3, courbe=(0, 0.06, 0))
    c = 'corps'
    m.bone(c, 'root', [0, 12, 0])
    tube(m, c, [[0, y, 0] for y in (9, 13, 21, 29, 37, 43, 47, 49)], [6.5, 9.2, 10, 9.8, 9.3, 7.8, 5, 1.6], 10,
         ['p_saguaro_vieux', 'p_saguaro', 'p_saguaro', 'p_saguaro', 'p_saguaro', 'p_saguaro', 'p_saguaro'], ep=1.8, cle='cp', piques=(3.6, 2.8, 'p_epine'))
    # visage : trois creux de pic-vert dans la chair, bordes d'ecorce
    for s in (1, -1):
        m.cube(c, [s * 4.0 - 2.3, 33.0, -10.5], [4.6, 4.4, 1.4], 'e_vide')
        m.cube(c, [s * 3.9 - 1.0, 34.0, -10.8], [2.0, 2.2, 1.0], 'p_nectar')
        seg(m, c, [s * 0.9, 36.6, -11.0], [s * 7.6, 39.4, -9.6], 2.6, 2.2, 'p_saguaro_vieux', n=(0, 1, 0), plus=1)       # arcade lourde
        seg(m, c, [s * 1.4, 32.7, -10.6], [s * 6.6, 32.4, -10.4], 1.6, 1.2, 'e_bois', plus=0.6)
        for k in range(3):                                              # sourcils blancs
            feuille(m, c, [s * (2.6 + k * 1.9), 38.4 + k * 0.7, -11.4], [s * (0.5 + k * 0.3), -0.25, -0.5], [0, 0.6, -1], 5.0, 2.6, 'p_barbe')
    m.cube(c, [-1.5, 28.6, -12.6], [3, 5.6, 3], 'p_saguaro_vieux', pivot=[0, 31, -11], rotation=[-12, 0, 0])               # nez
    m.cube(c, [-4.0, 25.4, -10.6], [8.0, 2.4, 1.4], 'e_vide')
    for r in range(3):                                                   # longue barbe de « tete de vieillard »
        for k in range(6 - r):
            x = (k - (5 - r) / 2) * 2.4
            feuille(m, c, [x, 26.2 - r * 1.8, -10.9 - r * 0.5 + abs(x) * 0.12], [x * 0.05, -1, -0.12], [0, 0, -1], 11 + r * 2.4 - abs(x) * 0.7, 3.4, 'p_barbe')
    for s in (1, -1):
        feuille(m, c, [s * 1.2, 27.8, -12], [s * 1, -0.45, -0.1], [0, 0, -1], 8, 3.4, 'p_barbe')                           # moustache
    # nid de chouette : un trou sur le flanc, deux yeux
    m.cube(c, [3.0, 40.0, -7.6], [4.0, 3.6, 1.4], 'e_vide', pivot=[5, 42, -7], rotation=[18, -34, 0])
    for x in (3.7, 5.3):
        m.cube(c, [x, 41.4, -7.9], [0.9, 0.9, 0.8], 'p_seve', pivot=[5, 42, -7], rotation=[18, -34, 0])
    # couronne de fleurs et fruits
    fleur(m, c, [0, 48.8, 0], [0, 1, -0.15], 7.5, 'p_p_blanc', n=9)
    for k in range(7):
        a = math.radians(k * 360 / 7 + 26)
        x, z = math.sin(a), -math.cos(a)
        if k % 2:
            seg(m, c, [x * 6.2, 45.5, z * 6.2], [x * 8.2, 49.5, z * 8.2], 2.4, 2.4, 'p_figue')
        else:
            fleur(m, c, [x * 6.4, 45.8, z * 6.4], [x, 0.9, z], 5.2, 'p_p_blanc', n=7)
    # bras : le grand geste des saguaros
    for s in (1, -1):
        h = 3.5 if s > 0 else -2.5
        b, a2 = 'bras_' + cote(s), 'avant_bras_' + cote(s)
        m.bone(b, c, [s * 8.5, 27 + h, 0])
        tube(m, b, [[s * 7, 27 + h, 0], [s * 12.5, 26 + h, -0.5], [s * 17, 27.5 + h, -1]], [4.4, 4.6, 4.8], 8, 'p_saguaro', cle='br', piques=(4, 2.4, 'p_epine'))
        m.bone(a2, b, [s * 18, 27 + h, -1])
        tube(m, a2, [[s * 17.4, 23.6 + h, -1], [s * 18.6, 28 + h, -1.4], [s * 19.2, 36 + h, -2.4], [s * 19, 43 + h, -3], [s * 18.8, 46 + h, -3.2], [s * 18.7, 47.4 + h, -3.3]],
             [3.4, 5.2, 5.6, 5.4, 3.6, 1.0], 8, 'p_saguaro', cle='av', piques=(3.2, 3.4, 'p_epine'))
        fleur(m, a2, [s * 18.8, 47 + h, -3.3], [s * 0.1, 1, -0.1], 5.8, 'p_p_blanc', n=8)
        for k in range(3):
            aa = math.radians(k * 120 + 40)
            seg(m, a2, [s * 18.9 + math.sin(aa) * 3.8, 44.6 + h, -3 + math.cos(aa) * 3.8], [s * 18.9 + math.sin(aa) * 5, 48 + h, -3 + math.cos(aa) * 5], 2, 2, 'p_figue')
    m.bone('pousse', 'bras_l', [13, 33, 0])                              # un rejeton sur l'epaule
    tube(m, 'pousse', [[12.4, 33.5, 0], [12, 37, 0], [11.8, 40, 0], [11.8, 41.4, 0]], [2.2, 2.6, 2.2, 0.8], 6, 'p_saguaro', cle='ps', piques=(2.4, 1.6, 'p_epine'))
    fleur(m, 'pousse', [11.8, 41.2, 0], [0, 1, 0], 3.4, 'p_p_rose', n=6)
    return m


def _jambes(m, r, x, haut, mat):
    for s in (1, -1):
        j = 'jambe_' + cote(s)
        m.bone(j, 'root', [s * x, haut, 0])
        tube(m, j, [[s * x, 0.6, 0], [s * x, haut, 0]], [r, r * 0.9], 6, mat, ep=1.0, cle='jj')
        seg(m, j, [s * x, 0.9, r + 0.6], [s * (x + 0.4), 0.9, -r - 2.2], r * 2.3, 1.8, mat)
        for k in (-1, 0, 1):
            pic(m, j, [s * (x + 0.4) + k * r * 0.75, 0.8, -r - 2], [k * 0.25, 0, -1], 1.8, 0.8, 'p_epine_or')


def guerrier():
    m = Model('piquant_guerrier')
    m.bone('root', None, [0, 0, 0])
    _jambes(m, 1.9, 3.4, 5, 'p_oursin')
    c = 'corps'
    m.bone(c, 'root', [0, 5, 0])
    tube(m, c, [[0, y, 0] for y in (3.4, 5.4, 9.5, 14.5, 18.4, 20.2)], [3.4, 6.4, 7.8, 7.6, 5.2, 1.6], 12, 'p_oursin', ep=1.4, cle='gc',
         piques=(2.6, 2.6, 'p_epine_or'))
    # pagne tisse et ceinture
    tube(m, c, [[0, 8.4, 0], [0, 3.0, 0]], [8.2, 8.9], 12, 'p_poncho', ep=0.5, cle='pg')
    tube(m, c, [[0, 7.7, 0], [0, 9.3, 0]], [8.7, 8.7], 12, 'e_cuir', ep=0.8, cle='ce')
    m.cube(c, [-1.7, 7.0, -9.6], [3.4, 3.2, 1.2], 'e_or')
    m.cube(c, [-0.8, 7.8, -10], [1.6, 1.6, 0.8], 'p_figue')
    # visage
    for s in (1, -1):
        m.cube(c, [s * 3.3 - 1.7, 12.0, -8.3], [3.4, 3.2, 1.0], 'e_vide')
        m.cube(c, [s * 3.1 - 1.0, 12.4, -8.7], [2.0, 2.2, 0.8], 'p_seve')
        seg(m, c, [s * 0.6, 14.9, -8.8], [s * 6.0, 17.0, -7.6], 1.8, 1.4, 'p_oursin', plus=0.4)
        for k in range(2):                                              # peinture de guerre
            seg(m, c, [s * (2.2 + k * 1.9), 11.2, -8.35], [s * (2.6 + k * 1.9), 9.7, -8.35], 0.9, 0.4, 'e_laine', n=(0, 0, -1))
    m.cube(c, [-2.4, 10.0, -8.4], [4.8, 1.3, 1.0], 'e_vide')
    for x in (-1.9, -0.4, 1.1):
        m.cube(c, [x, 10.5, -8.7], [0.8, 0.9, 0.7], 'e_os')
    fleur(m, c, [0, 19.6, 0], [0, 1, -0.2], 8.5, 'p_p_rose', n=9, rangs=3, ouverture=0.35)
    for s in (1, -1):
        b = 'bras_' + cote(s)
        m.bone(b, c, [s * 7, 12, 0])
        main_ = [s * 12.6, 8.2, -5.4]
        tube(m, b, [[s * 6.4, 12.4, 0], [s * 10.6, 10.6, -1], [s * 12.6, 8.2, -5.4]], [1.9, 1.9, 1.7], 6, 'p_oursin', ep=1.0, cle='gb', piques=(2.8, 1.5, 'p_epine_or'))
        m.cube(b, [main_[0] - 1.8, main_[1] - 1.8, main_[2] - 1.8], [3.6, 3.6, 3.6], 'p_oursin')
        raquette(m, b, [s * 5.4, 15.6, 0], [s * 1, -0.28, 0], [0, 1, 0], 6, 6.6, 1.3, 'e_cuir', (0.8, 1, 0.8))                 # epauliere
        for k in (-1, 0, 1):
            pic(m, b, [s * 8.6, 15.4, k * 2], [s * 0.6, 1, k * 0.2], 3.6, 1.2, 'e_os', parts=2)
    # lance : hampe, epine geante, liens et plumes
    b = 'bras_r'
    m.bone('lance', b, [-12.6, 8.2, -5.8])
    seg(m, 'lance', [-12.6, -0.4, -5.8], [-12.6, 27, -5.8], 1.3, 1.3, 'e_bois')
    pic(m, 'lance', [-12.6, 26, -5.8], [0, 1, 0], 9.5, 2.6, 'e_os', parts=4)
    for a in range(4):
        x, z = math.sin(a * math.pi / 2), math.cos(a * math.pi / 2)
        pic(m, 'lance', [-12.6, 26.4, -5.8], [x, 0.4, z], 3.4, 1.0, 'p_epine_or', parts=2)
    m.cube('lance', [-13.6, 23.8, -6.8], [2, 2.4, 2], 'e_cuir')
    for k, z in enumerate((-1, 0.2, 1.4)):
        feuille(m, 'lance', [-13, 24.4 - k * 0.6, -5.8 + z], [-0.35, -1, 0.3 * k], [-1, 0, 0], 7.5 - k, 2.6, 'p_p_feu')
    # bouclier : une raquette de figuier, spirale peinte
    b = 'bras_l'
    m.bone('bouclier', b, [12.6, 8.2, -7])
    raquette(m, 'bouclier', [12.4, 0.8, -8.6], [0, 1, 0], [0.12, 0, -1], 16, 12.5, 1.8, 'p_figuier')
    seg(m, 'bouclier', [12.1, 5.0, -9.8], [12.1, 12.4, -9.8], 7.4, 0.2, 'e_tatouage', n=(0.12, 0, -1), faces=['up'])
    for y, w in ((2.6, 5), (8.8, 7), (14.6, 5)):
        for s in (1, -1):
            pic(m, 'bouclier', [12.4 + s * w * 0.86, y, -8.6 - s * 0.1], [s, 0.25 * (y - 8) / 6, -0.3], 3, 0.9, 'p_epine', parts=2)
    return m


def chamane():
    m = Model('piquant_chamane')
    m.bone('root', None, [0, 0, 0])
    _jambes(m, 1.7, 3.0, 6, 'p_figuier2')
    c = 'corps'
    m.bone(c, 'root', [0, 6, 0])
    raquette(m, c, [0, 4.6, 0], [0, 1, 0], [0, 0, -1], 15, 11.5, 6.5, 'p_figuier2')
    # grand poncho en deux etages, franges de feuilles
    tube(m, c, [[0, 18.6, 0], [0, 15, 0], [0, 5.6, 0]], [4.6, 7.8, 9.4], 10, 'p_poncho2', ep=0.6, cle='po')
    tube(m, c, [[0, 19.2, 0], [0, 15.4, 0], [0, 11.6, 0]], [4.8, 8.8, 9.8], 10, 'p_poncho', ep=0.6, cle='po2')
    for k in range(12):
        a = math.radians(k * 30)
        x, z = math.sin(a), -math.cos(a)
        feuille(m, c, [x * 9.0, 6.2, z * 9.0], [x * 0.12, -1, z * 0.12], [x, 0, z], 4.6, 3.4, 'p_f_agave')
    for k in range(7):                                                   # collier : graines, crocs, figue qui luit
        a = math.radians(-54 + k * 18)
        x, z, y = math.sin(a) * 9.2, -math.cos(a) * 9.2, 13.2 + abs(k - 3) * 1.1
        if k == 3:
            m.cube(c, [-1.4, y - 2.2, z - 1.6], [2.8, 3.2, 2.0], 'p_figue')
        elif k % 2:
            pic(m, c, [x, y + 0.6, z - 0.3], [0, -1, -0.1], 3.2, 1.2, 'e_os', parts=2)
        else:
            m.cube(c, [x - 0.9, y - 0.8, z - 1.0], [1.8, 1.8, 1.8], 'e_or')
    # tete : une grande raquette, masque d'or
    h = 'tete'
    m.bone(h, c, [0, 19, 0])
    raquette(m, h, [0, 18, 0], [0, 1, -0.04], [0, 0, -1], 14, 12, 5.4, 'p_figuier')
    for s in (1, -1):
        m.cube(h, [s * 2.9 - 1.9, 25.0, -3.6], [3.8, 2.6, 1.0], 'e_vide')
        m.cube(h, [s * 2.7 - 1.2, 25.2, -4.0], [2.4, 1.3, 0.8], 'p_figue')
        seg(m, h, [s * 0.5, 27.8, -3.9], [s * 5.8, 28.8, -3.4], 1.4, 1.4, 'e_or', plus=0.3)
        for k in range(3):
            feuille(m, h, [s * (1.0 + k), 21.8, -3.6], [s * (0.25 + k * 0.4), -1, -0.2], [0, 0, -1], 6.4 - k * 1.2, 2.2, 'p_barbe')
        seg(m, h, [s * 5.6, 24.6, -0.6], [s * 6.6, 21.0, -0.6], 1.6, 1.6, 'e_or')                                              # pendants
        m.cube(h, [s * 6.7 - 1, 19.0, -1.6], [2, 2, 2], 'p_figue')
    m.cube(h, [-0.9, 23.2, -4.6], [1.8, 5.0, 1.8], 'p_figuier2')
    m.cube(h, [-2.0, 21.6, -3.6], [4.0, 0.9, 1.0], 'e_vide')
    # ramure : raquettes en eventail, figues luisantes et fleurs sur la tranche
    for k, (a, L, W) in enumerate(((-80, 9.5, 6.4), (-41, 11.5, 7.2), (0, 14, 8.0), (41, 11.5, 7.2), (80, 9.5, 6.4))):
        r = 'ramure%d' % k
        ar = math.radians(a)
        dx, dy = math.sin(ar), math.cos(ar)
        p0 = [dx * 4.6, 25.6 + dy * 5.4, 0.2 + (k % 2) * 2.6]
        m.bone(r, h, p0)
        raquette(m, r, p0, [dx, dy, 0], [0, 0, -1], L, W, 2.4, 'p_figuier' if k % 2 == 0 else 'p_figuier2')
        for j, u in enumerate((-0.62, -0.2, 0.2, 0.62)):
            q = [p0[0] + dx * L * (1.0 - abs(u) * 0.38) + dy * u * W * 0.62, p0[1] + dy * L * (1.0 - abs(u) * 0.38) - dx * u * W * 0.62, p0[2]]
            d = [dx + dy * u, dy - dx * u, 0]
            if (j + k) % 4 == 1:
                fleur(m, r, q, d, 4.4, 'p_p_feu', n=6)
            else:
                seg(m, r, q, [q[0] + d[0] * 2.8, q[1] + d[1] * 2.8, q[2]], 2.0, 2.0, 'p_figue')
        for j in range(3):
            pic(m, r, [p0[0] + dx * L * (0.3 + j * 0.22) + (j - 1) * 1.4, p0[1] + dy * L * (0.3 + j * 0.22), p0[2] - 1.2], [0.2 * (j - 1), 0.2, -1], 2.2, 0.5, 'p_epine')
    for s in (1, -1):
        b = 'bras_' + cote(s)
        m.bone(b, c, [s * 7, 15, 0])
        raquette(m, b, [s * 6.6, 15.6, -0.6], [s * 1, -0.5, -0.5], [0, 1, 0], 7.5, 4.6, 2.6, 'p_figuier')
        raquette(m, b, [s * 12.4, 12.4, -3.4], [s * 0.25, 0.1 if s < 0 else 0.5, -1], [0, 1, 0], 7, 4.2, 2.4, 'p_figuier2')
    # baton : bois tors, agave lumineux, calebasses
    b = 'baton'
    m.bone(b, 'bras_r', [-14, 12.8, -10])
    pts = [[-14, 0, -10], [-14.8, 8, -10.6], [-13.6, 16, -9.6], [-14.6, 25, -10.4], [-14.2, 31, -10]]
    for p, q in zip(pts, pts[1:]):
        seg(m, b, p, q, 1.6, 1.6, 'e_bois', n=(0, 0, -1), plus=0.8)
    for g, (n, el, L) in enumerate(((9, 0.25, 7.5), (7, 0.9, 8), (5, 2.2, 8))):
        for k in range(n):
            a = 2 * math.pi * (k + g * 0.4) / n
            o = [math.sin(a), el, math.cos(a)]
            feuille(m, b, [-14.2, 30.6 + g * 0.7, -10], o, [-math.sin(a) * el, 1, -math.cos(a) * el], L, 2.8, 'p_f_agave', parts=2, courbe=-10)
    m.cube(b, [-15.6, 31.4, -11.4], [2.8, 3.4, 2.8], 'p_seve')
    for k, (x, L) in enumerate(((-17.4, 4.5), (-11.4, 6.5))):
        seg(m, b, [-14.4, 26.4, -10.2], [x, 25.4, -10.2], 0.7, 0.7, 'e_bois', n=(0, 0, -1))
        seg(m, b, [x, 25.6, -10.2], [x, 25.6 - L, -10.2], 0.4, 0.4, 'e_corde', n=(0, 0, -1))
        m.cube(b, [x - 1.3, 23.0 - L, -11.5], [2.6, 2.8, 2.6], 'e_bec_or')
        m.cube(b, [x - 0.8, 25.4 - L, -11], [1.6, 1.2, 1.6], 'e_bec_fonce')
    return m
