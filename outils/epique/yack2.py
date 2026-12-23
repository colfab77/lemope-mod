"""Yack de givre (d'apres l'image du proprietaire, 23 decembre) : une proie deguisee en predateur.  Enorme bosse d'epaules,
tete basse de grand felin, longues cornes de givre tournees vers l'avant, grosses pattes griffues, tres longue queue en flamme.
Os : ceux des quadrupedes, plus queue1 a queue4."""
import math
import matieres_epique as ME
import texture
from geo import Model
from formes_epique import P, cote, plume, chaine
from loup import couronne

ME.MATIERES.update({
    'e_y_poil': ('poil', (236, 236, 232), (186, 202, 206)),
    'e_y_ombre': ('poil', (176, 194, 198), (122, 146, 156)),
    'e_y_masque': ('poil', (70, 62, 66), (36, 32, 38)),
    'e_y_m_dos': ('meche', (170, 190, 194), (232, 236, 234), (250, 214, 176)),
    'e_y_m_clair': ('meche', (206, 218, 220), (244, 244, 240), (255, 252, 246)),
    'e_y_m_ombre': ('meche', (112, 138, 150), (178, 198, 204), (228, 236, 238)),
    'e_y_corne': ('glace', (28, 96, 150), (150, 226, 250)),
    'e_y_givre': ('glace', (150, 214, 244), (240, 252, 255)),
    'e_y_racine': ('corne', (112, 118, 134), (62, 66, 82)),
    'e_y_patte': ('peau', (52, 50, 58), (26, 24, 32)),
})
for _k, _v in ME.MATIERES.items():
    if _k.startswith('e_y_'):
        texture.PAL[_k] = _v[1]


def build(tondu=False):
    m = Model('yack_givre')
    long_ = globals()['plume']

    def plume(m, b, p, d, L, larg, mat, roll=0.0, droit=False):
        """Tondu : il ne reste que la criniere rase, la barbe et le bout de la queue ; le manteau n'est plus qu'un duvet court."""
        if tondu and b not in ('tete', 'machoire', 'queue4'):
            if b == 'corps' and p[1] < 38:
                return
            L, larg = L * 0.42, larg * 0.8
        long_(m, b, p, d, L, larg, mat, roll, droit)
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 26, 4])
    # une masse qui monte des hanches fines vers une bosse d'epaules demesuree
    chaine(m, c, [[0, 24, 27], [0, 25, 14], [0, 28, 2], [0, 29, -13]], [(14, 14), (17, 18), (22, 26)], ['e_y_poil', 'e_y_poil', 'e_y_poil'])
    m.segment(c, [0, 41, 6], [0, 0.10, -1], 18, 17, 9, 'e_y_poil')
    m.segment(c, [0, 45.6, 2], [0, -0.05, -1], 11, 11, 4, 'e_y_poil')
    m.segment(c, [0, 37, -11], [0, -0.75, -1], 9, 18, 14, 'e_y_poil')
    m.cube(c, [-7, 14.6, -10], [14, 3, 26], 'e_y_ombre')
    # manteau : longs rideaux de meches sur les flancs, plus longs aux epaules
    for s in (1, -1):
        m.mirror_group('fl')
        for r in range(5):
            for k in range(7):
                z = -13 + k * 5.6 + (r % 2) * 2.4
                g = max(0, 1 - max(0, z + 2) / 26)                     # 1 aux epaules, 0 aux hanches
                y = 21 + r * (2.9 + 2.3 * g)
                x = 7.2 + 4.2 * g - max(0, r - 2) * 1.3 * g
                L = 8.5 + 4 * g
                plume(m, c, P(s, x, y, z), [s * 0.10, -0.95 + r * 0.09, 0.55 + r * 0.10], L, 6.6,
                      ('e_y_m_ombre', 'e_y_m_clair', 'e_y_m_dos', 'e_y_m_clair', 'e_y_m_clair')[r], droit=True, roll=s * (5 + r * 3))
        for k in range(6):                                                # jupe sous le ventre
            plume(m, c, P(s, 6.0, 16.6, -9 + k * 5.4), [s * 0.1, -1, 0.35], 6.5 - abs(k - 2) * 0.7, 6.4, 'e_y_m_ombre', droit=True)
        m.mirror_group(None)
    # crete de l'echine : flammes de poil dressees, qui retombent vers la croupe
    for k in range(9):
        z = -14 + k * 4.4
        y = 46.8 - 0.030 * (z + 6) ** 2 if z < 12 else 38 - (z - 12) * 0.62
        L = 15 - k * 0.8
        for i, x in enumerate((-3.4, 0, 3.4)):
            plume(m, c, [x, y - abs(x) * 0.35 - 1, z + (i % 2) * 1.6], [x * 0.10, 0.62 - k * 0.03, 1], L - abs(x) * 0.6, 6.0, 'e_y_m_dos' if i == 1 else 'e_y_m_clair',
                  roll=x * -6)
        plume(m, c, [0, y - 1, z + 1], [0, 0.8 - k * 0.03, 1], L * 0.86, 6.0, 'e_y_m_dos', droit=True)
    for k in range(4):                                                    # eclats de givre pris dans la bosse
        for s in (1, -1):
            m.mirror_group('gv')
            m.horn(c, P(s, 6.6 + (k % 2) * 1.6, 42.4 - k * 1.8, -9 + k * 5), [s * 0.8, 1, 0.6], 8.5 - k, 2.8, 'e_y_givre', parts=3)
            m.mirror_group(None)
    # ------------------------------------------------------------------ cou bas, criniere
    m.bone('cou', c, [0, 30, -13])
    chaine(m, 'cou', [[0, 30, -11], [0, 26.5, -20], [0, 24, -27]], [(18, 18), (14, 14)], 'e_y_poil')
    couronne(m, 'cou', [0, 31, -13.5], 12.4, 19, 17, 6.6, ('e_y_m_clair', 'e_y_m_dos'), 0.42, a0=-125, a1=125, ry=1.12)
    couronne(m, 'cou', [0, 28, -18], 11.2, 17, 15, 6.2, ('e_y_m_dos', 'e_y_m_clair'), 0.5, a0=-125, a1=125, ry=1.0)
    couronne(m, 'cou', [0, 25.4, -22.6], 9.6, 15, 12, 5.6, ('e_y_m_clair', 'e_y_m_clair'), 0.6, a0=-125, a1=125, ry=0.95)
    # avant de la bosse et nuque : rangs de flammes serres, du front jusqu'au sommet, chacun couvre le pied du suivant
    for k in range(8):
        y, z = 28.6 + k * 2.35, -26.6 + k * 1.75
        for i in range(5):
            x = (i - 2) * (2.6 + k * 0.42) + (0.9 if k % 2 else -0.9)
            plume(m, 'cou', [x, y - abs(x) * 0.22, z - 1.6], [x * 0.07, 1.0, 0.18 + k * 0.05], 9.5, 6.4, 'e_y_m_dos' if (k + i) % 3 == 0 else 'e_y_m_clair', roll=x * -3)
    for k in range(3):                                                    # jabot
        for x in (-6, -2, 2, 6):
            plume(m, 'cou', [x, 21.5 - k * 0.4, -23 + k * 4], [x * 0.03, -1, 0.4], 11, 5.4, 'e_y_m_ombre')
    # ------------------------------------------------------------------ tete de grand felin
    h = 'tete'
    m.bone(h, 'cou', [0, 24.5, -26])
    m.cube(h, [-6.4, 18.6, -35.6], [12.8, 11.4, 10.6], 'e_y_poil')
    m.segment(h, [0, 29.6, -26], [0, -0.12, -1], 10, 9.4, 2.2, 'e_y_poil')
    m.segment(h, [0, 26.0, -34.4], [0, -0.34, -1], 8.0, 5.6, 5.0, 'e_y_poil')                        # chanfrein
    m.segment(h, [0, 28.4, -34.0], [0, -0.42, -1], 8.8, 2.4, 1.0, 'e_y_masque')
    m.cube(h, [-5.0, 18.4, -42.0], [10, 4.8, 7], 'e_y_poil')                                            # babines larges
    m.cube(h, [-2.2, 22.6, -42.8], [4.4, 2.2, 2.0], 'e_noir')                                           # truffe
    m.cube(h, [-0.5, 19.0, -42.4], [1, 3.8, 0.8], 'e_noir')
    m.cube(h, [-4.2, 18.0, -41.4], [8.4, 0.8, 13], 'e_gueule')
    m.bone('machoire', h, [0, 18.6, -28.5])
    j = 'machoire'
    m.segment(j, [0, 16.8, -28], [0, -0.05, -1], 12.6, 8.8, 3.2, 'e_y_masque')
    m.cube(j, [-3.8, 18.0, -40.0], [7.6, 0.7, 11.4], 'e_gueule')
    m.segment(j, [0, 18.9, -31], [0, 0, -1], 8, 3.6, 0.8, 'e_langue')
    for k in range(3):                                                    # barbe
        plume(m, j, [(k - 1) * 2.6, 15.6, -37.6 + abs(k - 1) * 2], [(k - 1) * 0.12, -1, 0.35], 9 - abs(k - 1) * 2, 4.2, 'e_y_m_ombre')
        plume(m, j, [(k - 1) * 2.6, 15.6, -33.6], [(k - 1) * 0.12, -1, 0.5], 8, 4.4, 'e_y_m_ombre', droit=True)
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [s * 4.9 - 1.9, 24.4, -36.3], [3.8, 2.2, 1.2], 'e_y_masque', pivot=P(s, 4.9, 25.4, -36), rotation=[0, 0, s * 16])
        m.cube(h, [s * 4.7 - 1.3, 24.8, -36.7], [2.6, 1.3, 1.0], 'e_lueur', pivot=P(s, 4.9, 25.4, -36), rotation=[0, 0, s * 16])
        m.cube(h, [s * 6.5 - 0.4, 24.4, -35.2], [0.8, 1.8, 3.4], 'e_lueur', pivot=P(s, 6.5, 25, -34), rotation=[14, 0, 0])
        m.segment(h, P(s, 2.0, 26.0, -37.4), [s * 0.55, 0.42, 1], 8.4, 2.6, 1.8, 'e_y_poil')                # arcade froncee
        m.segment(h, P(s, 5.6, 24.0, -36.2), [s * -0.10, -1, -0.5], 6.4, 0.5, 1.6, 'e_y_masque')             # larme sombre du guepard
        m.segment(h, P(s, 6.6, 22.6, -35), [s * 0.02, -0.5, 1], 8.4, 0.5, 1.6, 'e_y_masque')
        m.cube(h, [s * 3.4 - 2.4, 18.2, -43.0], [4.8, 3.8, 3.0], 'e_y_poil', pivot=P(s, 3.4, 20, -41.6), rotation=[0, s * -12, 0])
        for k in range(3):                                                # moustaches de givre
            m.segment(h, P(s, 5.4, 19.6 + k * 0.9, -41.6), [s * 1, -0.22 + k * 0.2, 0.5], 7.5, 0.35, 0.35, 'e_y_givre')
        m.horn(h, P(s, 3.4, 18.8, -41.6), [s * 0.06, -1, 0.12], 8.0, 2.2, 'e_ivoire_dent', bend=(0, 0, 0.12), parts=4)      # sabres
        for k in range(3):
            m.horn(h, P(s, 4.2, 18.6, -38.6 + k * 2.4), [0, -1, 0], 2.0, 1.2, 'e_ivoire_dent', parts=1)
        m.horn(j, P(s, 2.4, 17.8, -39.6), [s * 0.1, 1, -0.1], 3.4, 1.4, 'e_ivoire_dent', parts=2)
        for k in range(4):                                                # joues : favoris de lynx
            plume(m, h, P(s, 6.2, 27.4 - k * 2.8, -29.6), [s * 0.6, -0.1 - k * 0.26, 1], 10 - k * 0.4, 5.0, 'e_y_m_clair' if k % 2 else 'e_y_m_dos', droit=True)
        # cornes de givre : sortent sur les cotes, plongent vers l'avant et remontent en faux
        q = P(s, 6.0, 28.4, -29.0)
        m.segment(h, q, [s * 1, 0.05, -0.12], 5.4, 6.4, 6.4, 'e_y_racine')
        m.segment(h, P(s, 10.0, 28.6, -29.4), [s * 0.8, -0.08, -0.6], 4.4, 5.6, 5.6, 'e_y_racine')
        m.horn(h, P(s, 12.4, 28.4, -31.0), [s * 0.42, -0.18, -1], 42, 5.0, 'e_y_corne', bend=(s * -0.055, 0.17, 0.045), parts=11)
        for k in range(3):                                                # givre au pied des cornes
            m.horn(h, P(s, 8.4 + k * 1.8, 31.0 - k * 0.3, -29.4 - k), [s * (0.1 + k * 0.25), 1, 0.35], 5.5 - k, 1.9, 'e_y_givre', parts=2)
        o = 'oreille_' + cote(s)
        m.bone(o, h, P(s, 6.4, 25.4, -26.6))
        m.segment(o, P(s, 6.4, 25.4, -26.6), [s * 1, -0.1, 0.35], 10.5, 4.6, 1.4, 'e_y_poil')
        m.segment(o, P(s, 6.8, 25.0, -27.2), [s * 1, -0.1, 0.35], 8.4, 2.8, 1.0, 'e_peau_rose')
        plume(m, o, P(s, 12, 23.4, -23.8), [s * 1, -0.6, 0.7], 6, 4.0, 'e_y_m_dos')
        m.mirror_group(None)
        # -------------------------------------------------------------- pattes de felin
        for av in (True, False):
            z, x = (-9.5, 9.0) if av else (18.5, 7.2)
            a, b, d = (n + '_' + cote(s) for n in (('epaule', 'avpatte', 'main') if av else ('cuisse', 'tibia', 'pied')))
            m.mirror_group('av' if av else 'ar')
            m.bone(a, c, P(s, x - 1, 25, z))
            m.bone(b, a, P(s, x, 12.5, z + (0 if av else -2)))
            m.bone(d, b, P(s, x, 4, z + (0 if av else 1)))
            if av:
                m.segment(a, P(s, x - 0.6, 32, z + 1), [s * 0.06, -1, -0.06], 15, 8.4, 13, 'e_y_poil')
                m.segment(a, P(s, x, 19, z), [0, -1, 0], 8, 7.4, 9.0, 'e_y_poil')
                m.segment(b, P(s, x, 13, z), [0, -1, -0.05], 10, 6.4, 7.0, 'e_y_poil')
            else:
                m.segment(a, P(s, x - 0.8, 28.4, z + 1), [s * 0.05, -1, -0.2], 13, 7.4, 12.4, 'e_y_poil')
                m.segment(a, P(s, x, 18, z - 0.6), [0, -1, -0.25], 6.6, 6.2, 8.6, 'e_y_poil')
                m.segment(b, P(s, x, 13.4, z - 2.4), [0, -0.9, 0.62], 7.4, 5.0, 5.8, 'e_y_poil')
                m.segment(b, P(s, x, 8.4, z + 1.4), [0, -1, -0.08], 6.4, 4.8, 5.4, 'e_y_poil')
            for k in range(5):                                            # franges longues autour de la patte
                plume(m, a, P(s, x + 3.8, 23.5 - (k % 2) * 3, z - 5 + k * 2.6), [s * 0.14, -1, 0.25], 9, 5.0, 'e_y_m_clair' if k % 2 else 'e_y_m_dos', droit=True)
            for r_ in range(2):
                for k in range(4):
                    plume(m, a, P(s, x + 4.3, 33.5 - r_ * 5, z - 6 + k * 3.6), [s * 0.16, -1, 0.4], 10, 5.6, 'e_y_m_clair' if (k + r_) % 2 else 'e_y_m_dos', droit=True)
                    if av:
                        plume(m, a, P(s, x - 4 + k * 2.6, 31 - r_ * 6, z - 6.9), [s * 0.1, -1, -0.12], 10, 5.0, 'e_y_m_clair' if (k + r_) % 2 else 'e_y_m_ombre')
            for k in range(3):
                plume(m, b, P(s, x + 3.2, 11, z - 3 + k * 3), [s * 0.2, -1, 0.3], 5.5, 4.2, 'e_y_m_dos', droit=True)
                plume(m, b, P(s, x - 2 + k * 2, 11, z - 3.4), [0, -1, -0.12], 7, 3.8, 'e_y_m_clair')
                plume(m, b, P(s, x - 2 + k * 2, 11.4, z + 3.8), [0, -0.9, 0.6], 8, 4.0, 'e_y_m_dos')
            zp = z - (0 if av else -0.6)
            g = 1.0 if av else 0.86
            m.cube(d, [s * x - 4.4 * g, 0, zp - 5.6], [8.8 * g, 4.2, 10.4], 'e_y_patte')
            for k in range(4):                                            # quatre gros doigts, griffes de givre
                xk = x + (k - 1.5) * 2.7 * g
                m.cube(d, [s * xk - 1.35 * g, 0, zp - 9.2 + abs(k - 1.5) * 1.0], [2.7 * g, 3.4, 4.6], 'e_y_patte')
                m.horn(d, P(s, xk, 2.0, zp - 8.8 + abs(k - 1.5)), [s * (k - 1.5) * 0.08, 0.05, -1], 5.8 * g, 2.1, 'e_y_corne', bend=(0, -0.22, 0), parts=3)
            m.mirror_group(None)
        m.mirror_group('cr')                                              # croupe
        for k in range(4):
            plume(m, c, P(s, 5.4, 30 - k * 3.4, 23 - k * 0.6), [s * 0.22, -0.6, 1], 11, 6.0, 'e_y_m_dos' if k % 2 else 'e_y_m_clair', droit=True)
        m.mirror_group(None)
    # ------------------------------------------------------------------ queue : plus longue que le corps, finie en flamme
    pts = [[0, 28, 26], [0, 23, 39], [0, 18.6, 53], [0, 18, 67], [0, 22, 80]]
    ep = [(6.4, 6.4), (4.8, 4.8), (3.6, 3.6), (2.6, 2.6)]
    par = c
    for i in range(4):
        q = 'queue%d' % (i + 1)
        m.bone(q, par, pts[i])
        chaine(m, q, [pts[i], pts[i + 1]], [ep[i]], 'e_y_poil', chev=1.2)
        d = [pts[i + 1][k] - pts[i][k] for k in range(3)]
        for k in range(3):
            u = (k + 0.4) / 3
            p = [pts[i][n] + d[n] * u for n in range(3)]
            plume(m, q, [p[0], p[1] + ep[i][1] * 0.42, p[2]], [0, d[1] + 5, d[2]], 9, ep[i][0] + 1.4, 'e_y_m_dos')
            plume(m, q, [p[0], p[1] - ep[i][1] * 0.3, p[2]], [0, d[1] - 6, d[2]], 9, ep[i][0] + 1, 'e_y_m_ombre', droit=True)
        par = q
    for k in range(9):
        a = math.radians(k * 40)
        r = 0.42
        plume(m, 'queue4', [math.sin(a) * 1.4, 20.6 + math.cos(a) * 1.4, 75 + (k % 3) * 2.2], [math.sin(a) * r, 0.42 + math.cos(a) * r, 1], 19 - (k % 3) * 2.6, 6.4,
              'e_y_m_dos' if k % 2 else 'e_y_m_clair', roll=-math.degrees(a))
    plume(m, 'queue4', [0, 21, 76], [0, 0.62, 1], 23, 7, 'e_y_m_dos', droit=True)
    return m


def animations(e):
    """Au calme il flaire le sol ; « menace » : le grand bluff, dresse, gueule ouverte, queue fouettante."""
    import anim_betes as AB
    from anim_epique import a, onde
    queue = lambda L, ry, rx=0, c=1: {'queue%d' % (k + 1): {'rot': onde(L, (rx, 0, 0), (1.5, ry * (0.7 + 0.25 * k), 0), 0.14 * k, n=16, cycles=c)} for k in range(4)}
    A = {}
    A['idle'] = a(8.0, True, dict(queue(8, 7, 0, 2), **{
        'corps': {'rot': onde(8, (0, 0, 0), (0.6, 0, 0), cycles=3, n=24), 'pos': onde(8, (0, 0, 0), (0, 0.25, 0), cycles=3, n=24)},
        'cou': {'rot': {0: (0, 0, 0), 1.6: (4, 10, 0), 3.0: (4, 10, 0), 4.2: (-9, -4, 0), 6.4: (-9, 4, 0), 8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.6: (0, 10, 0), 3.0: (0, 10, 5), 4.2: (-4, -8, 0), 4.7: (0, -4, 0), 5.2: (-4, 2, 0), 5.7: (0, 6, 0), 6.4: (-4, 6, 0), 8: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.1: (0, 0, 20), 2.3: (0, 0, 0), 8: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 5.0: (0, 0, 0), 5.1: (0, 0, -20), 5.3: (0, 0, 0), 8: (0, 0, 0)}},
    }), None, e)
    A['walk'] = a(1.6, True, dict(AB.pas(1.6, 20, 18, 0.8), **dict(queue(1.6, 6), **{                   # epaules qui roulent, comme un felin qui rode
        'corps': {'rot': onde(1.6, (0, 0, 0), (0.8, 1.2, 2.2)), 'pos': onde(1.6, (0, 0, 0), (0, 0.4, 0), cycles=2, n=12)},
        'cou': {'rot': onde(1.6, (-2, 0, 0), (2, 0, -2.2), 0.1)}, 'tete': {'rot': onde(1.6, (2, 0, 0), (-2, 0, 0), 0.1)}})), None, e)
    A['run'] = a(0.8, True, dict(AB.pas(0.8, 38, 36, 1.2), **dict(queue(0.8, 8, -4), **{
        'corps': {'rot': onde(0.8, (0, 0, 0), (4, 0, 1.4)), 'pos': onde(0.8, (0, 0.6, 0), (0, 1.4, 0), cycles=2, n=12)},
        'cou': {'rot': onde(0.8, (4, 0, 0), (-4, 0, 0))}, 'oreille': {'rot': (16, 0, 0)}})), None, e)
    A['swim'] = a(1.4, True, dict(AB.pas(1.4, 30, 30, 1.2), **dict(queue(1.4, 10), corps={'pos': onde(1.4, (0, -4, 0), (0, 0.5, 0))}, cou={'rot': (18, 0, 0)}, tete={'rot': (-12, 0, 0)})), None, e)
    tremble = lambda rx: {round(0.6 + 0.1 * k, 2): (rx, 0, 2.0 if k % 2 else -2.0) for k in range(15)}
    haut = lambda k: -20 if k == 0 else -8                             # la queue se dresse malgre le corps cabre
    fouet = {'queue%d' % (k + 1): {'rot': {0: (0, 0, 0), 0.4: (haut(k), 0, 0), 0.8: (haut(k), 14 + 3 * k, 0), 1.2: (haut(k), -14 - 3 * k, 0), 1.6: (haut(k), 14 + 3 * k, 0),
                                                 2.0: (haut(k), -10, 0), 2.5: (0, 0, 0)}} for k in range(4)}
    A['menace'] = a(2.5, False, dict(fouet, **{
        'corps': {'rot': {0: (0, 0, 0), 0.25: (-4, 0, 0), 0.55: (9, 0, 0), 2.0: (9, 0, 0), 2.5: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.25: (0, -1.5, 2), 0.55: (0, 1.5, -2), 2.0: (0, 1.5, -2), 2.5: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.25: (-10, 0, 0), 0.55: (14, 0, 0), 2.0: (14, 0, 0), 2.5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.25: (-6, 0, 0), **tremble(-4), 2.5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-6, 0, 0), 0.6: (-42, 0, 0), 2.0: (-38, 0, 0), 2.3: (0, 0, 0), 2.5: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.3: (22, 0, -10), 2.1: (22, 0, -10), 2.5: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.3: (22, 0, 10), 2.1: (22, 0, 10), 2.5: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.55: (-9, 0, 0), 2.0: (-9, 0, 0), 2.5: (0, 0, 0)}}, 'cuisse': {'rot': {0: (0, 0, 0), 0.55: (-9, 0, 0), 2.0: (-9, 0, 0), 2.5: (0, 0, 0)}},
    }), None, e)
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.7: (0, 0, 84), 1.0: (0, 0, 82)}, 'pos': {0: (0, 0, 0), 0.7: (0, -13, 0), 1.0: (0, -13, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.7: (20, 0, 0), 1.0: (20, 0, 0)}}, 'cuisse': {'rot': {0: (0, 0, 0), 0.7: (-18, 0, 0), 1.0: (-18, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.0: (-20, 0, 0)}},
    }, None, e)
    return A


def planche(f):
    import voir
    m = build()
    t = voir.peint(m)
    assis = {'corps': (24, 0, 0, 0, -8, 6), 'cou': (-6, 0, 0, 0, 0, 0), 'tete': (-10, 18, 0, 0, 0, 0)}
    charge = {'cou': (-14, 0, 0, 0, 0, 0), 'tete': (-8, 0, 0, 0, 0, 0), 'machoire': (-26, 0, 0, 0, 0, 0), 'queue1': (18, 14, 0, 0, 0, 0), 'queue2': (12, 16, 0, 0, 0, 0),
              'queue3': (10, 14, 0, 0, 0, 0), 'epaule_l': (30, 0, 0, 0, 0, 0), 'epaule_r': (-16, 0, 0, 0, 0, 0), 'cuisse_l': (-20, 0, 0, 0, 0, 0), 'cuisse_r': (18, 0, 0, 0, 0, 0)}
    T = (760, 600)
    voir.planche(f, [('Yack de givre (a cote : un joueur)', voir.vue(m, None, [], 38, -8, T, t, voir.joueur([30, 0, -14]))),
                     ('profil', voir.vue(m, None, [], 90, -4, T, t)), ('face', voir.vue(m, None, [], 0, -4, T, t)),
                     ('il montre les crocs', voir.vue(m, charge, [], 50, -10, T, t)), ('dos', voir.vue(m, None, [], 215, -18, T, t)),
                     ('tete', voir.vue(m, charge, ['corps_', 'queue', 'cuisse', 'epaule'], 24, 2, T, t))], 2)
    print(sum(len(b.cubes) for b in m.bones), 'cubes', t[0].shape)
    voir.mesure(m, None, ('zzz',), 1.0)


if __name__ == '__main__':
    import sys
    planche(sys.argv[1])
