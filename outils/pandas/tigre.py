"""Grand tigre blanc legendaire, monture des generaux pandas.  Deux formes : 'neige' (jade, sans ailes) et 'braise' (ailes de feu).
Le harnachement est dans des os 'harnais...' et les ailes dans 'aile...' : on peut les retirer a l'export."""
import math
import chemins  # noqa: F401
from geo import Model
from formes_epique import P, cote, plume, chaine, aile
from loup import couronne
import panda


def pattes(m):
    for s in (1, -1):
        e, a, mn = 'epaule_' + cote(s), 'avpatte_' + cote(s), 'main_' + cote(s)
        m.mirror_group('av')
        m.bone(e, 'corps', P(s, 6.4, 25, -10))
        m.segment(e, P(s, 6.8, 31, -9), [0, -1, -0.1], 13, 5.6, 10.4, 't_flanc')
        m.segment(e, P(s, 7.0, 20.5, -10), [0, -1, 0.06], 9.6, 5.2, 7.0, 't_flanc')
        m.bone(a, e, P(s, 7.0, 12.4, -9.6))
        m.segment(a, P(s, 7.0, 13.6, -9.6), [0, -1, -0.05], 11.4, 4.6, 5.4, 't_flanc')
        for k in range(3):
            plume(m, e, P(s, 7.0 + (k - 1) * 1.7, 15.6, -6.6), [0, -0.9, 0.7], 6.4, 3.4, 't_m_ventre')
        for k in range(3):                                             # bracelets rayes
            m.cube(a, [s * 7.0 - 2.5, 5.0 + k * 2.7, -12.6 + k * 0.1], [5.0, 1.1, 5.8], 't_raie')
        m.bone(mn, a, P(s, 7.0, 3.2, -10))
        m.cube(mn, [s * 7.0 - 3.6, 0, -15.4], [7.2, 3.6, 8.4], 't_ventre')
        for k in range(4):
            x = 7.0 + (k - 1.5) * 1.85
            m.cube(mn, [s * x - 0.9, 0, -17.0], [1.8, 2.7, 2.6], 't_ventre')
            m.horn(mn, P(s, x, 1.3, -16.8), [0, -0.3, -1], 3.0, 1.1, 't_griffe', parts=2)
        m.mirror_group('nu')                                           # nuage de jade sur l'epaule
        m.segment(e, P(s, 9.9, 31, -9), [0, -1, -0.1], 9, 0.3, 9, 't_nuage', faces=['east', 'west'])
        m.mirror_group('ar')
        cu, ti, pi = 'cuisse_' + cote(s), 'tibia_' + cote(s), 'pied_' + cote(s)
        m.bone(cu, 'corps', P(s, 5.8, 25, 13))
        m.segment(cu, P(s, 6.0, 29.6, 14), [0, -1, -0.30], 13.4, 6.0, 12.0, 't_flanc')
        m.segment(cu, P(s, 6.2, 19.4, 10.4), [0, -1, -0.10], 7.0, 5.0, 8.0, 't_flanc')
        for k in range(3):
            plume(m, cu, P(s, 6.0 + (k - 1) * 1.8, 22 - k % 2, 17.4), [s * 0.05, -0.9, 0.7], 7.6, 4.0, 't_m_flanc')
        m.bone(ti, cu, P(s, 6.2, 13.6, 8.6))
        m.segment(ti, P(s, 6.2, 14.8, 8.0), [0, -0.85, 1], 10.4, 4.2, 5.2, 't_flanc')
        m.bone(pi, ti, P(s, 6.2, 8.6, 15.4))
        m.segment(pi, P(s, 6.2, 9.8, 15.4), [0, -1, -0.14], 8.6, 3.8, 4.2, 't_flanc')
        m.cube(pi, [s * 6.2 - 2.2, 5.2, 12.6], [4.4, 1.1, 5.0], 't_raie')
        m.cube(pi, [s * 6.2 - 3.2, 0, 8.6], [6.4, 3.0, 8.4], 't_ventre')
        for k in range(4):
            x = 6.2 + (k - 1.5) * 1.6
            m.cube(pi, [s * x - 0.8, 0, 7.4], [1.6, 2.2, 2.0], 't_ventre')
            m.horn(pi, P(s, x, 1.1, 7.6), [0, -0.3, -1], 2.6, 1.0, 't_griffe', parts=2)
        m.mirror_group(None)


def tete(m, feu):
    h = 'tete'
    m.bone(h, 'cou', [0, 34, -23])
    m.cube(h, [-6.4, 29.6, -33], [12.8, 10, 11.4], 't_flanc')
    m.cube(h, [-7.6, 30.4, -30.4], [15.2, 7.2, 8], 't_flanc')
    m.cube(h, [-5.2, 39.2, -31.6], [10.4, 1.6, 9], 't_dos')
    m.segment(h, [0, 35.4, -32.4], [0, -0.16, -1], 6.4, 5.4, 2.8, 't_ventre')                          # chanfrein large
    m.cube(h, [-4.4, 30.4, -38.6], [8.8, 5.0, 6.4], 't_ventre')
    m.cube(h, [-1.9, 34.6, -39.4], [3.8, 2.0, 2.4], 't_nez')
    m.cube(h, [-0.3, 31.0, -38.9], [0.6, 3.8, 0.5], 't_raie')
    m.cube(h, [-2.5, 36.4, -33.4], [5, 4.0, 0.3], 't_wang', faces=['north'])
    j = 'machoire'
    m.bone(j, h, [0, 30.8, -30.6])
    m.cube(j, [-3.6, 27.8, -37.4], [7.2, 2.4, 8.6], 't_ventre')
    m.cube(j, [-2.8, 30.1, -37.0], [5.6, 0.4, 7.6], 't_gueule')
    m.cube(h, [-3.4, 30.1, -38.0], [6.8, 0.5, 7.6], 't_gueule')
    for k in range(3):
        plume(m, j, [(k - 1) * 2, 28.2, -35.6], [(k - 1) * 0.2, -1, 0.3], 5.4, 3.2, 't_m_ventre')
    for s in (1, -1):
        m.mirror_group('te')
        m.cube(h, [2.7 if s > 0 else -5.9, 35.0, -33.5], [3.2, 1.8, 1.0], 't_oeil', pivot=P(s, 4.2, 36, -33), rotation=[0, 0, s * 16])
        m.segment(h, P(s, 2.7, 36.9, -33.6), [s * 1, 0.42, 0.1], 4.8, 1.5, 1.4, 't_raie')              # sourcil
        m.segment(h, P(s, 6.0, 36.0, -33.1), [s * 0.5, -1, 0.1], 4.6, 1.0, 0.5, 't_raie')
        m.segment(h, P(s, 6.5, 38.2, -32.4), [s * 0.12, -0.5, 1], 4.6, 0.8, 1.3, 't_raie')
        for k in range(2):                                             # rayures des joues
            m.segment(h, P(s, 7.7, 36.4 - k * 2.4, -30.0), [s * 0.03, -0.3, 1], 5.4, 0.6, 1.1, 't_raie')
        m.horn(h, P(s, 3.0, 31.2, -37.6), [s * 0.05, -1, 0.05], 5.6, 1.5, 't_croc', parts=3)
        m.horn(j, P(s, 2.3, 29.6, -36.8), [s * 0.1, 1, 0], 2.8, 1.1, 't_croc', parts=2)
        for k in range(3):                                             # moustaches
            m.segment(h, P(s, 4.3, 33.4 - k * 0.9, -37.2 + k * 0.5), [s, 0.12 - k * 0.22, 0.35], 6.6, 0.22, 0.22, 't_ventre')
        for r in range(2):                                             # grands favoris
            for k in range(5):
                plume(m, h, P(s, 7.2 - r * 0.8, 38.2 - k * 2.2, -27.4 + r * 3), [s * (0.62 - k * 0.05), 0.16 - k * 0.3, 0.75], 8.4 + r * 2 + (k % 2), 5.0,
                      ('t_m_ventre', 't_m_raie', 't_m_ventre', 't_m_flanc', 't_m_ventre')[(k + r) % 5], droit=True, roll=s * 8)
        o = 'oreille_' + cote(s)
        q = P(s, 5.2, 39.4, -25.6)
        m.bone(o, h, q, [6, 0, s * -22])
        m.cube(o, [q[0] - 2.6, 39.0, -26.6], [5.2, 3.4, 1.8], 't_raie')
        m.cube(o, [q[0] - 1.8, 42.2, -26.5], [3.6, 1.3, 1.6], 't_raie')
        m.cube(o, [q[0] - 1.6, 39.4, -26.9], [3.2, 2.8, 0.6], 't_nez')
        plume(m, o, [q[0], 39.6, -27.0], [s * 0.3, 1, -0.15], 3.8, 2.6, 't_m_ventre')
        m.mirror_group(None)


def queue(m, feu):
    pts = [[0, 28, 17], [0, 25, 25], [0, 21, 33], [0, 21.5, 41], [0, 27.5, 47], [0, 35, 48.5]]
    par = 'corps'
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        b = 'queue%d' % (i + 1)
        m.bone(b, par, p)
        par = b
        v = [q[j] - p[j] for j in range(3)]
        L = math.sqrt(sum(x * x for x in v))
        for j in range(3):
            z = [p[n] + v[n] * j / 3 for n in range(3)]
            e = 4.6 - i * 0.35
            m.segment(b, z, v, L / 3 + 0.4, e + (0.3 if j == 1 else 0), e + (0.3 if j == 1 else 0), 't_raie' if j == 1 else 't_ventre')
    p, b = pts[-1], 'queue5'
    for r in range(8):                                                 # panache en flamme
        a = math.radians(r * 45)
        d = [math.sin(a) * 0.34, 1, -0.35 + math.cos(a) * 0.34]
        plume(m, b, [p[0], p[1] - 2, p[2]], d, 12 if r % 2 else 9, 4.6, 't_m_feu', droit=r % 4 == 2)


def harnais(m):
    """Selle de soie rouge sur armure lamellaire, poitrail, lanternes, etendard."""
    b, g = 'harnais', 'harnais_guerre'                                 # la selle seule ; le reste vient avec le harnais de guerre
    m.bone(b, 'corps', [0, 30, 0])
    m.bone(g, 'corps', [0, 30, 0])
    m.cube(b, [-7.4, 31.8, -5.2], [14.8, 1.4, 17], 'p_soie_rouge')
    for s in (1, -1):
        m.mirror_group('hs')
        panda.bloc(m, b, s, 7.8, 17.4, -4.8, 0.9, 15.4, 16.2, 'p_soie_rouge', pivot=P(s, 7.6, 32.6, 0), rotation=[0, 0, s * 9])
        for r in range(3):
            panda.bloc(m, g, s, 8.7 + r * 0.45, 26.4 - r * 3.6, -3.6, 0.9, 4.6, 13.8, 'p_lames_noir', pivot=P(s, 7.6, 32.6, 0), rotation=[0, 0, s * 9])
        m.segment(b, P(s, 9.6, 27, 3.4), [s * 0.12, -1, 0], 9, 0.7, 1.4, 't_harnais')                    # etrier
        m.cube(b, [s * 11.0 - 1.4, 16.4, 0.8], [2.8, 0.8, 5.2], 'p_or')
        m.mirror_group(None)
    m.cube(b, [-5.2, 33.0, -3.0], [10.4, 1.8, 12.6], 't_harnais')
    m.cube(b, [-4.8, 34.2, -4.4], [9.6, 4.0, 2.0], 'p_laque', pivot=[0, 34, -3], rotation=[-14, 0, 0])
    m.cube(b, [-5.6, 34.2, 8.4], [11.2, 5.4, 2.0], 'p_laque', pivot=[0, 34, 9], rotation=[16, 0, 0])
    m.cube(b, [-1.6, 36.6, -6.0], [3.2, 3.2, 1.2], 'p_or', pivot=[0, 38.2, -5.4], rotation=[-14, 0, 45])
    for s in (1, -1):                                                  # deux perches de bambou a lanterne, derriere la selle
        p = m.horn(g, P(s, 5.6, 33.4, 11), [s * 0.5, 1, 0.45], 17, 1.7, 'p_bambou', bend=(s * 0.12, -0.24, 0.1), parts=5)
        panda.lanterne(m, g, [p[0], p[1] - 7.2, p[2]], 1.25)
    # poitrail : pans lamellaires en eventail, medaillon de jade, glands
    c = 'harnais_cou'
    m.bone(c, 'corps', [0, 26, -14])
    for i in range(5):
        a = math.radians(-42 + i * 21)
        for r in range(3):
            q = [math.sin(a) * 9.8, 27 - r * 3.4, -11.0 - math.cos(a) * (8.4 - r * 0.5)]
            m.cube(c, [q[0] - 3.5, q[1] - 3.4, q[2] - 0.5], [7.0, 4.2, 1.0], 'p_lames_noir' if r != 1 else 'p_lames_rouge', pivot=q, rotation=[0, -math.degrees(a), 0])
    m.cube(c, [-2.8, 19.4, -21.4], [5.6, 5.6, 1.4], 'p_or', pivot=[0, 22.2, -21], rotation=[0, 0, 45])
    m.cube(c, [-1.5, 20.7, -22.0], [3.0, 3.0, 1.2], 'p_jade_vif', pivot=[0, 22.2, -21], rotation=[0, 0, 45])
    for i in range(5):
        a = math.radians(-42 + i * 21)
        q = [math.sin(a) * 9.6, 16.8, -11.0 - math.cos(a) * 7.6]
        m.cube(c, [q[0] - 1.0, q[1] - 0.6, q[2] - 1.0], [2, 2, 2], 'p_or')
        plume(m, c, [q[0], q[1], q[2]], [0, -1, 0.05], 6, 2.8, 'p_frange_m')
    # frontal : plaque doree et deux feuilles de bambou en cornes
    f = 'harnais_tete'
    m.bone(f, 'tete', [0, 40, -28])
    m.cube(f, [-3.6, 40.6, -31.4], [7.2, 1.2, 6.4], 'p_or')
    for s in (1, -1):
        m.horn(f, P(s, 1.6, 41.2, -30.4), [s * 0.9, 1, 0.1], 11, 1.9, 'p_or', bend=(s * -0.18, 0.2, 0.06), parts=5)
    m.cube(f, [-1.3, 41.4, -30.8], [2.6, 2.6, 1.2], 'p_jade_vif', pivot=[0, 42.7, -30], rotation=[0, 0, 45])


def build(feu=False, selle=True):
    m = Model('tigre_blanc_feu' if feu else 'tigre_blanc')
    m.bone('root', None, [0, 0, 0])
    c = 'corps'
    m.bone(c, 'root', [0, 24, 0])
    chaine(m, c, [[0, 25.6, 20], [0, 25, 9], [0, 25, -3], [0, 26.4, -15.5]], [(12.4, 13), (12.4, 12.4), (15.4, 16)], 't_flanc')
    m.segment(c, [0, 33.6, -14], [0, -0.05, 1], 33, 7.4, 2.4, 't_dos')
    m.cube(c, [-5.4, 17.0, -14], [10.8, 3, 14], 't_ventre')
    m.cube(c, [-4.8, 18.4, -1], [9.6, 2.4, 17], 't_ventre')
    for s in (1, -1):
        m.mirror_group('vt')
        for k in range(6):
            plume(m, c, P(s, 4.6, 18.4 + (k > 3) * 0.8, -10 + k * 4.2), [s * 0.16, -1, 0.5], 6.0, 4.6, 't_m_ventre', droit=k % 2 == 0)
        for r in range(3):                                             # flancs : meches couchees, rangs clairs et raies alternes
            for k in range(7):
                x = (7.8, 7.8, 7.2, 6.4, 6.3, 6.3, 6.3)[k]
                plume(m, c, P(s, x, 21.6 + r * 4.2, -8 + k * 4.3 + (r % 2) * 1.2), [s * 0.05, -0.75, 1], 7.6, 4.6,
                      't_m_raie' if (k + r) % 3 == 1 else 't_m_ventre' if r == 0 else 't_m_flanc', droit=True)
        for k in range(4):                                             # croupe
            plume(m, c, P(s, 4.6 - k % 2, 32.4 - k * 2.0, 18.6 + k * 0.5), [s * 0.3, -0.7, 1], 6.4, 4.6, 't_m_raie' if k % 2 else 't_m_dos', droit=k > 1)
        m.mirror_group(None)
    for k in range(9):                                                 # echine herissee
        plume(m, c, [0, 34.6 - k * 0.15, -6 + k * 2.9], [0, 0.4, 1], 6.4, 7.0, 't_m_raie' if k % 2 else 't_m_dos')
    m.bone('cou', c, [0, 28, -13])
    chaine(m, 'cou', [[0, 27.5, -11], [0, 32, -19.5], [0, 34.4, -24.5]], [(12.4, 13), (10.8, 11)], 't_flanc')
    couronne(m, 'cou', [0, 29.4, -16], 7.0, 16, 11, 6.0, ('t_m_ventre', 't_m_raie', 't_m_flanc'), 0.3, ry=1.08)
    couronne(m, 'cou', [0, 32.0, -20.4], 6.4, 15, 11, 5.6, ('t_m_ventre', 't_m_flanc', 't_m_raie'), 0.5)
    for r in range(2):                                                 # jabot
        for i in range(4 - r):
            plume(m, 'cou', [(i - (3 - r) / 2) * 3.2, 27 - r * 3.4, -23 + r * 3.0], [0, -1, 0.3], 8.6, 4.8, 't_m_ventre')
    for k in range(6):                                                 # criniere d'echine en flammes, lumineuse au bout
        plume(m, 'cou' if k < 2 else c, [0, 39 - k * 1.1, -20 + k * 2.6], [0, 1.0 - k * 0.05, 1], 9.6 - k * 0.6, 4.4, 't_m_feu', droit=True)
    tete(m, feu)
    pattes(m)
    queue(m, feu)
    if feu:
        for s in (1, -1):
            m.mirror_group('ai')
            aile(m, s, c, P(s, 6.4, 33, -8), (19, 22, 18), (24, 31, 40), ('e_pl_ivoire', 'e_pl_feu', 'e_pl_braise', 'e_pl_braise'), 'e_or_duvet', ep_os=3.4,
                 nb=(6, 7, 9))
            m.mirror_group(None)
    if selle:
        harnais(m)
    return m
