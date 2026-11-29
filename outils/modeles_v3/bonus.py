"""Modeles bonus plus jolis : Igrogne (tigre sauvage), Beezdardar (abeille geante), Mouton verdoyant (laine de mousse).

build(nom) avec nom dans VARIANTES. Unites : pixels Minecraft. Sol a y = 0, la tete vers -Z.
"""
import commun  # noqa: F401
import matieres  # noqa: F401
from geo import Model
from dragon import box, P

VARIANTES = ('igrogne', 'beezdardar', 'mouton', 'mouton_tondu')


def cote(s):
    return 'l' if s > 0 else 'r'


def igrogne():
    m = Model('igrogne_v2')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 18, 0])
    c = 'corps'
    m.cube(c, [-6, 12, -12], [12, 12, 13], 'tigre')          # poitrail puissant
    m.cube(c, [-5, 13, 1], [10, 10, 12], 'tigre')            # arriere
    m.cube(c, [-5, 11.5, -11], [10, 2, 22], 'tigre_ventre')  # ventre clair
    m.cube(c, [-6.5, 17, -13], [13, 8, 5], 'tigre')          # epaules
    # crete de poils herisses sur le dos (comme l'ancien)
    for k, z in enumerate(range(-10, 12, 4)):
        m.horn(c, [0, 24, z], [0, 1, 0.6], 3.5 - abs(k - 2) * 0.3, 2, 'tigre_sombre', parts=2)
    # tete
    m.bone('tete', c, [0, 21, -13])
    h = 'tete'
    m.cube(h, [-5, 16, -22], [10, 9, 9], 'tigre')
    m.cube(h, [-3.5, 15.5, -25.5], [7, 5, 4], 'tigre_ventre')   # museau
    m.cube(h, [-1.2, 19, -25.8], [2.4, 1.6, 0.6], 'nez')
    m.cube(h, [-6.2, 15.5, -19], [12.4, 6, 5], 'tigre_ventre')  # favoris
    for s in (1, -1):
        m.mirror_group('visage')
        box(m, h, s, 1.6, 21, -22.2, 2.2, 1.4, 0.5, 'oeil_tigre')
        box(m, h, s, 2.2, 21, -22.4, 0.8, 1.4, 0.4, 'socket')
        box(m, h, s, 3, 25, -18, 2.4, 2.6, 1.6, 'tigre_sombre')   # oreilles
        box(m, h, s, 3.4, 25, -18.3, 1.6, 1.8, 0.5, 'tigre_ventre')
        m.segment(h, P(s, 2, 16, -24.5), [0, -1, -0.05], 4.5, 1, 1.2, 'croc')   # crocs de sabre
        m.mirror_group(None)
    m.bone('machoire', h, [0, 16, -18])
    m.cube('machoire', [-3, 13.5, -25], [6, 2.5, 7], 'tigre_ventre')
    # queue
    m.bone('queue', c, [0, 21, 13], [-30, 0, 0])
    m.cube('queue', [-1.2, 19.8, 13], [2.4, 2.4, 10], 'tigre')
    m.bone('queue2', 'queue', [0, 21, 23], [20, 0, 0])
    m.cube('queue2', [-1, 20, 23], [2, 2, 9], 'tigre')
    m.cube('queue2', [-1.8, 19.2, 31], [3.6, 3.6, 4], 'tigre_sombre')  # touffe
    # pattes
    for nom, z, haut in (('patte_av', -8, 13), ('patte_ar', 8, 14)):
        for s in (1, -1):
            b = '%s_%s' % (nom, cote(s))
            m.bone(b, c, P(s, 4, haut, z))
            m.mirror_group(nom)
            box(m, b, s, 2, 3, z - 2.2, 4.4, haut - 2, 4.4, 'tigre')
            box(m, b, s, 1.6, 0, z - 3.4, 5.2, 3, 5.6, 'tigre_ventre')
            for k in range(3):
                box(m, b, s, 2 + k * 1.6, 0, z - 3.9, 0.8, 1, 0.6, 'claw')
            m.mirror_group(None)
    return m


def beezdardar():
    m = Model('beezdardar_v2')
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 16, 0])
    c = 'corps'
    m.cube(c, [-5, 11, -6], [10, 10, 11], 'abeille_noir')   # thorax velu
    m.cube(c, [-5.5, 13, -6.5], [11, 6, 2], 'abeille')      # collier jaune
    m.cube(c, [-4, 20.5, -4], [8, 1.5, 8], 'abeille')
    # abdomen raye avec dard
    m.bone('abdomen', c, [0, 15, 5], [18, 0, 0])
    for i, (w, L) in enumerate(((10, 4), (11, 4), (10, 4), (8, 3.5), (5.5, 3))):
        z = 5 + sum(x[1] for x in ((10, 4), (11, 4), (10, 4), (8, 3.5), (5.5, 3))[:i])
        mat = 'abeille' if i % 2 == 0 else 'abeille_noir'
        m.cube('abdomen', [-w / 2, 15 - w / 2, z], [w, w, L], mat)
    m.horn('abdomen', [0, 15, 23], [0, -0.1, 1], 7, 1.8, 'dard', parts=3)
    # tete : grands yeux rouges, mandibules, antennes coudees
    m.bone('tete', c, [0, 16, -6])
    h = 'tete'
    m.cube(h, [-4, 12, -12], [8, 8, 6], 'abeille_noir')
    m.cube(h, [-2.5, 11.5, -13], [5, 3, 1.5], 'abeille')
    for s in (1, -1):
        m.mirror_group('yeux')
        box(m, h, s, 2.5, 13.5, -11.5, 2.2, 5, 4.5, 'oeil_abeille')
        m.horn(h, P(s, 1.5, 12, -12.5), [s * -0.6, -0.5, -1], 4, 1.4, 'dard', bend=(s * -0.25, 0, 0.1), parts=2)
        m.polyline(h, [P(s, 1.4, 20, -10), P(s, 2.5, 25, -12), P(s, 4, 26, -17)], 0.7, 0.7, 'abeille_noir')
        m.mirror_group(None)
    # 4 ailes (plans)
    for s in (1, -1):
        for nom, z0, L, D, y in (('aile_av', -5, 22, 9, 21.2), ('aile_ar', 1, 15, 7, 21)):
            b = '%s_%s' % (nom, cote(s))
            m.bone(b, c, P(s, 3, y, z0 + 2), [0, s * -20, s * 10])
            box(m, b, s, 3, y, z0, L, 0, D, 'aile_insecte', faces=['up'])
    # 6 pattes
    for i, z in enumerate((-4, -0.5, 3)):
        for s in (1, -1):
            b = 'patte%d_%s' % (i + 1, cote(s))
            m.bone(b, c, P(s, 4, 12, z))
            m.mirror_group('patte%d' % i)
            m.polyline(b, [P(s, 4, 12, z), P(s, 8, 9, z + (i - 1) * 2), P(s, 9, 1, z + (i - 1) * 4)], 1.2, 1.2, 'abeille_noir')
            m.mirror_group(None)
    return m


def mouton(tondu=False):
    m = Model('mouton_verdoyant_v2' + ('_tondu' if tondu else ''))
    m.bone('root', None, [0, 0, 0])
    m.bone('corps', 'root', [0, 13, 0])
    c = 'corps'
    if tondu:
        m.cube(c, [-5, 9, -9], [10, 9, 18], 'peau_mouton')
        m.cube(c, [-5.3, 15, -8], [10.6, 3.3, 16], 'mousse')   # duvet de mousse qui repousse
    else:
        # grosse toison de mousse, bombee
        m.cube(c, [-7.5, 8, -10.5], [15, 12, 21], 'mousse')
        m.cube(c, [-6.5, 19.5, -9], [13, 2.5, 18], 'mousse_clair')
        for s in (1, -1):
            m.mirror_group('flancs')
            box(m, c, s, 7.2, 10, -8, 1.2, 8, 16, 'mousse_clair')
            m.mirror_group(None)
        # petites fleurs et pousses sur le dos
        for x, z, mat in ((-3, -5, 'jade'), (2, 0, 'or_tortue'), (-1, 5, 'jade'), (4, 6, 'perle'), (-4, 2, 'or_tortue')):
            m.cube(c, [x, 22, z], [1.2, 1.6, 1.2], mat)
            m.cube(c, [x - 0.4, 23.4, z - 0.4], [2, 0.8, 2], mat)
        m.cube(c, [-1.5, 6, 9.5], [3, 3, 2], 'mousse')  # queue
    # tete
    m.bone('tete', c, [0, 17, -10])
    h = 'tete'
    m.cube(h, [-3.5, 13, -17], [7, 7, 7], 'peau_mouton')
    m.cube(h, [-2.6, 12.5, -18.2], [5.2, 4, 1.5], 'peau_mouton')
    m.cube(h, [-1, 14.5, -18.5], [2, 1, 0.4], 'nez')
    if not tondu:
        m.cube(h, [-4, 19, -16], [8, 3, 6], 'mousse')   # frange de mousse
    for s in (1, -1):
        m.mirror_group('visage')
        box(m, h, s, 1, 16.5, -17.2, 1.6, 1.6, 0.4, 'perle')
        box(m, h, s, 1.4, 16.5, -17.4, 0.8, 1.2, 0.4, 'oeil_tortue')
        box(m, h, s, 3.5, 15.5, -14, 2.5, 1.5, 2, 'peau_mouton')  # oreilles
        # cornes de bois enroulees
        pts = [P(s, 3, 19, -13), P(s, 6, 21, -12), P(s, 8, 19, -10), P(s, 8, 15.5, -11), P(s, 6.5, 14, -13.5), P(s, 5.5, 15.5, -15)]
        m.polyline(h, pts, 2, 2, 'corne_bois')
        m.mirror_group(None)
    # 6 pattes (comme l'ancien mouton verdoyant)
    for i, z in enumerate((-7, 0, 7)):
        for s in (1, -1):
            b = 'patte%d_%s' % (i + 1, cote(s))
            m.bone(b, c, P(s, 3.5, 9, z))
            m.mirror_group('patte')
            box(m, b, s, 2, 2, z - 1.5, 3, 7.5, 3, 'peau_mouton')
            box(m, b, s, 1.8, 0, z - 1.7, 3.4, 2.2, 3.4, 'sabot')
            if not tondu:
                box(m, b, s, 1.6, 6, z - 2, 3.8, 3, 4, 'mousse')
            m.mirror_group(None)
    return m


def build(nom='igrogne', _x=False):
    return {'igrogne': igrogne, 'beezdardar': beezdardar, 'mouton': mouton, 'mouton_tondu': lambda: mouton(True)}[nom]()
