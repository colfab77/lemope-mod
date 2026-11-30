"""Le Dromaxe : le « chocobo du desert ». Une fleche : long, fin, profile, fait pour la vitesse.

1,6 bloc de haut (tete et collerette), environ 5 blocs de long dont plus de la moitie de queue.
Inspirations : Grand Geocoucou, velociraptor, archeopteryx, Avimimus.
- bec fin et long, deux defenses vers l'avant, deux cornes qui partent vers l'arriere, aigrette de plumes ;
- collerette de plumes autour de la nuque (elle s'ouvre pour le cri et se plaque en course) ;
- ailes emplumees a doigts griffus, repliees le long des flancs, ouvertes en fleche quand il court ;
- pattes de coureur (cuisse musclee, long metatarse, griffe en faucille) ;
- tres longue queue garnie de plumes de chaque cote et terminee par un eventail.
Unites : pixels, sol a y = 0, l'avant vers -Z, cote +1 = os '_l'. Siege : y = SIEGE_Y, z = SIEGE_Z.
"""
import math
import commun  # noqa: F401
from anims import anim
from belbe import bx
from oiseau import _pas

SIEGE_Y = 21.4
SIEGE_Z = -3.0
# couleurs du desert (index 6 = os : la version squelettique)
AILE_REPLIEE = (80, -80, 0)   # rotation de repos de l'aile gauche : repliee le long du flanc
PELAGES = ['sable', 'dune', 'mirage', 'terre', 'sel', 'crepuscule', 'os', 'ombre']


def dromaxe(m, parent, selle=True):
    def B(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        return bx(m, bone, s, 0, x, y, z, sx, sy, sz, mat, **kw)

    def P(s, x, y, z):
        return [s * x, y, z]

    m.bone('corps', parent, [0, 16, 0])
    c = 'corps'
    # ---- torse en fuseau (plus haut a la poitrine, effile vers la queue)
    m.cube(c, [-3.2, 13.4, -11], [6.4, 7.0, 11], 'b_hide')
    m.cube(c, [-3.6, 13.8, 0], [7.2, 6.4, 5], 'b_hide')                        # hanches
    m.cube(c, [-2.6, 12.4, -13.2], [5.2, 6.6, 4], 'b_hide')                    # brechet
    m.cube(c, [-2.2, 12.0, -12.6], [4.4, 1.2, 13], 'b_belly')                  # ventre
    m.cube(c, [-2.6, 20.2, -10], [5.2, 0.6, 14], 'b_marks')                    # ligne du dos
    for s in (1, -1):
        B(c, s, 3.1, 14.6, -10.0, 0.4, 4.4, 1.4, 'b_marks')                    # rayures des flancs
        B(c, s, 3.1, 14.2, -6.8, 0.4, 5.0, 1.4, 'b_marks')
        B(c, s, 3.4, 14.6, 1.0, 0.4, 4.6, 1.4, 'b_marks')
    # plumes du poitrail (jabot) et du dos
    for k, z in enumerate((-13.6, -12.4)):
        m.cube(c, [-2.0 + k * 0.4, 11.0 + k * 0.6, z], [4.0 - k * 0.8, 3.0, 1.0], 'b_belly')
    for z in (-9.5, -6.5, 1.5, 4.0):
        m.segment(c, [0, 20.6, z], [0, 0.35, 1], 3.6, 2.6, 0.5, 'b_plume')
    # ---- selle de course (basse, profilee)
    if selle:
        s_ = c
        if selle != 'fixe':
            s_ = 'selle'
            m.bone(s_, c, [0, 20.4, SIEGE_Z])
        z0 = SIEGE_Z
        m.cube(s_, [-3.4, 20.2, z0 - 3.6], [6.8, 1.0, 7.2], 'b_leather')
        m.cube(s_, [-2.4, 21.2, z0 + 2.6], [4.8, 1.4, 1.2], 'b_leather')      # troussequin
        m.cube(s_, [-0.9, 21.2, z0 - 4.2], [1.8, 1.8, 1.2], 'b_leather')      # pommeau
        m.cube(s_, [-3.7, 13.2, z0 - 0.4], [7.4, 7.2, 1.2], 'b_strap')       # sangle
        for s in (1, -1):
            B(s_, s, 3.5, 15.4, z0 - 0.2, 0.4, 4.4, 0.8, 'b_strap')
            B(s_, s, 3.4, 14.8, z0 - 1.0, 0.8, 0.7, 2.4, 'b_iron')           # etrier
    # ---- cou (monte en avant, comme un oiseau coureur)
    m.bone('cou', c, [0, 17.6, -12])
    m.segment('cou', [0, 17.6, -11.6], [0, 0.42, -1], 7.6, 4.0, 4.6, 'b_hide')
    m.segment('cou', [0, 15.8, -11.6], [0, 0.42, -1], 7.0, 3.0, 1.0, 'b_belly')
    m.segment('cou', [0, 19.9, -11.0], [0, 0.42, -1], 7.4, 1.0, 1.0, 'b_marks')
    # ---- tete fine : bec, defenses, cornes vers l'arriere, aigrette, collerette
    m.bone('tete', 'cou', [0, 21.0, -18.6])
    t = 'tete'
    m.cube(t, [-2.2, 19.8, -24.2], [4.4, 4.0, 5.2], 'b_hide')                 # crane
    m.cube(t, [-1.5, 20.2, -30.0], [3.0, 2.8, 6.0], 'b_hide')                 # bec
    m.cube(t, [-1.0, 20.0, -31.4], [2.0, 2.6, 1.6], 'b_claw')                 # pointe du bec (crochue)
    m.cube(t, [-1.2, 22.8, -29.6], [2.4, 0.5, 5.2], 'b_marks')                # arete du bec
    m.cube(t, [-2.3, 23.6, -23.6], [4.6, 0.6, 3.6], 'b_marks')                # sourcils osseux
    for x in (-1.1, 0.5):
        m.cube(t, [x, 21.6, -30.2], [0.6, 0.5, 0.4], 'b_claw')                # narines
    for s in (1, -1):
        B(t, s, 2.1, 22.0, -23.0, 0.4, 1.0, 1.2, 'b_eye')                      # petits yeux
        B(t, s, 2.1, 21.6, -21.6, 0.4, 1.6, 1.6, 'b_marks')                    # masque
    # cornes qui partent vers l'arriere (et un peu vers le haut)
    for s in (1, -1):
        m.horn(t, P(s, 1.4, 23.2, -21.0), [s * 0.32, 0.34, 1], 12.0, 2.3, 'b_horn', bend=(s * 0.03, -0.09, 0), parts=5)
    # defenses vers l'avant, sous le bec
    for s in (1, -1):
        m.horn(t, P(s, 1.3, 20.2, -26.6), [s * 0.3, -0.32, -1], 6.2, 1.3, 'b_tooth', bend=(s * 0.05, 0.26, 0), parts=3)
    # aigrette (plumes de tete vers l'arriere)
    for k, (x, a) in enumerate(((0, 0.55), (-0.9, 0.35), (0.9, 0.35))):
        m.segment(t, [x, 23.9, -22.4], [x * 0.25, a, 1], 6.4 - k * 0.8, 0.9, 0.35, 'b_crest')
    m.bone('machoire', t, [0, 20.2, -24])
    m.cube('machoire', [-1.3, 19.0, -29.6], [2.6, 1.2, 5.8], 'b_belly')
    # collerette : un eventail de plumes autour de la nuque
    m.bone('collerette', t, [0, 22.0, -19.8])
    for k in range(11):
        ang = math.radians(-95 + k * 19)                                       # de bas-gauche a bas-droite, par le haut
        dx, dy = math.sin(ang), math.cos(ang)
        L = 7.0 - abs(k - 5) * 0.45
        mat = 'b_crest' if k % 2 == 0 else 'b_plume'
        m.segment('collerette', [dx * 1.8, 22.0 + dy * 1.8, -19.8], [dx, dy, 0.45], L, 2.4, 0.4, mat, roll=-math.degrees(ang))
    # ---- ailes emplumees (archeopteryx / geocoucou) : construites ouvertes, repliees le long des flancs par la rotation de l'os
    for s in (1, -1):
        nom = 'aile' + ('_l' if s > 0 else '_r')
        m.bone(nom, c, [s * 3.5, 19.0, -9.5], [AILE_REPLIEE[0], s * AILE_REPLIEE[1], s * AILE_REPLIEE[2]])
        _, coude = m.segment(nom, P(s, 3.5, 19.0, -9.5), [s, 0, 0.35], 6.0, 1.4, 1.2, 'b_hide')     # bras
        _, poignet = m.segment(nom, coude, [s, 0, -0.12], 6.0, 1.1, 1.0, 'b_hide')                    # avant-bras
        for dz, dy in ((-0.4, 0.3), (0.4, -0.3)):                                                      # doigts griffus
            m.horn(nom, [poignet[0], poignet[1] + dy, poignet[2] + dz], [s * 0.5, 0, -1], 2.6, 0.8, 'b_claw',
                   bend=(0, -0.2, 0.1), parts=2)
        # remiges : des secondaires le long du bras aux longues primaires du poignet
        for k in range(9):
            t_ = k / 8.0
            if t_ <= 0.5:
                base = [3.5 * s + (coude[0] - 3.5 * s) * t_ * 2, 19.0, -9.5 + (coude[2] + 9.5) * t_ * 2]
            else:
                base = [coude[0] + (poignet[0] - coude[0]) * (t_ - 0.5) * 2, 19.0, coude[2] + (poignet[2] - coude[2]) * (t_ - 0.5) * 2]
            L = 5.0 + 6.0 * t_ ** 1.5
            mat = 'b_crest' if k >= 7 else ('b_plume' if k % 2 else 'b_marks')
            m.segment(nom, base, [s * (0.15 + 0.5 * t_), 0, 1], L, 2.2, 0.35, mat)
    # ---- pattes de coureur
    for s in (1, -1):
        sf = '_l' if s > 0 else '_r'
        cu, ti, pi = 'cuisse' + sf, 'tibia' + sf, 'pied' + sf
        m.bone(cu, c, [s * 3.4, 16.0, 1.5])
        B(cu, s, 1.8, 9.4, -1.4, 3.8, 7.6, 5.4, 'b_hide')                      # cuisse musclee
        B(cu, s, 2.0, 9.0, 2.8, 3.4, 4.0, 1.6, 'b_plume')                      # culotte de plumes
        m.bone(ti, cu, [s * 3.7, 10.0, 1.0])
        m.segment(ti, P(s, 3.7, 10.4, 0.6), [0, -1, 0.5], 7.0, 2.4, 2.6, 'b_hide')
        m.segment(ti, P(s, 3.7, 10.4, 1.6), [0, -1, 0.5], 4.0, 2.8, 1.6, 'b_marks')
        m.bone(pi, ti, [s * 3.7, 4.2, 3.6])
        m.segment(pi, P(s, 3.7, 4.6, 3.8), [0, -1, -0.32], 4.2, 1.6, 1.6, 'b_hide')   # long metatarse
        for dx, L in ((-0.9, 3.4), (0.0, 4.4), (0.9, 3.4)):                    # trois doigts vers l'avant
            m.segment(pi, P(s, 3.7 + dx, 0.5, 2.8), [s * dx * 0.3, 0, -1], L, 0.9, 0.9, 'b_hide')
        for dx, L in ((-0.9, 3.4), (0.0, 4.4), (0.9, 3.4)):
            m.cube(pi, P(s, 3.7 + dx - 0.35 * s, 0.1, 2.8 - L - 0.9) if s > 0 else [-(3.7 + dx) - 0.35, 0.1, 2.8 - L - 0.9],
                   [0.7, 0.8, 1.2], 'b_claw')
        m.horn(pi, P(s, 3.7 - 0.9, 1.4, 2.2), [0, 0.8, -0.6], 2.8, 0.9, 'b_claw', bend=(0, -0.35, -0.1), parts=3)   # faucille
    # ---- tres longue queue, plumes de chaque cote et eventail au bout
    m.bone('queue1', c, [0, 17.4, 4.8])
    q = [('queue1', 5.2, 4.8, 6.8), ('queue2', 4.2, 4.0, 6.8), ('queue3', 3.4, 3.2, 6.6),
         ('queue4', 2.6, 2.6, 6.6), ('queue5', 2.0, 2.0, 6.6), ('queue6', 1.4, 1.5, 6.6)]
    z = 4.6
    for k, (nom, w, h, L) in enumerate(q):
        if k > 0:
            m.bone(nom, q[k - 1][0], [0, 17.4, z])
        m.cube(nom, [-w / 2, 17.4 - h / 2, z - 0.2], [w, h, L + 0.4], 'b_hide')
        m.cube(nom, [-w / 2 + 0.3, 17.4 - h / 2 - 0.3, z], [w - 0.6, 0.4, L], 'b_belly')
        m.cube(nom, [-0.4, 17.4 + h / 2, z + 0.5], [0.8, 0.5, L - 1], 'b_marks')
        if k >= 1:                                                               # plumes laterales (archeopteryx)
            for s in (1, -1):
                for j in (0.6, 4.0):
                    lp = 2.2 + k * 0.55
                    m.segment(nom, P(s, w / 2 - 0.2, 17.4, z + j), [s, 0, 1.4], lp, 1.6, 0.3, 'b_plume' if j < 1 else 'b_crest')
        z += L
    for k, a in enumerate((-50, -25, 0, 25, 50)):                                # eventail terminal
        r_ = math.radians(a)
        m.segment('queue6', [0, 17.4, z - 0.6], [math.sin(r_), 0, math.cos(r_)], 5.4 - abs(a) / 50, 2.0, 0.3,
                  'b_crest' if k % 2 == 0 else 'b_plume')
    return [b.name for b in m.bones]


def barde(m):
    """Barde legere du Dromaxe monte par le chevalier : chanfrein sur le bec et plastron sur le poitrail."""
    m.cube('tete', [-1.8, 23.0, -29.8], [3.6, 0.6, 6.0], 'k_armor')
    m.cube('tete', [-2.0, 22.9, -30.0], [4.0, 0.4, 0.7], 'k_gold')
    m.cube('corps', [-3.0, 13.0, -14.0], [6.0, 6.0, 1.0], 'k_armor')
    m.cube('corps', [-0.5, 13.8, -14.4], [1.0, 4.4, 0.5], 'k_gold')


def animations(ph=0.0):
    A = {}

    def a(length, loop, bones):
        return anim(length, loop, bones, ())

    def sw(period, amp, axis=1, phase=0.0, base=(0, 0, 0), n=4):
        keys = {}
        for i in range(n + 1):
            v = list(base)
            v[axis] += amp * math.sin(2 * math.pi * (i / n + phase))
            keys[round(period * i / n, 3)] = tuple(v)
        return keys

    def queue(p, amp, base=(0, 0, 0), axe=1):
        return {'queue%d' % (k + 1): {'rot': sw(p, amp * (1 + 0.3 * k), axe, 0.1 * k, base)} for k in range(6)}

    def ailes(f, flap=0.0, d=1.0, lever=0.0):
        """Ailes : f = 0 repliees, 1 grandes ouvertes ; flap = battement ; lever = remonte les ailes."""
        out = {}
        for nom, s in (('aile_l', 1), ('aile_r', -1)):
            keys = {}
            for i in range(5):
                keys[round(d * i / 4, 3)] = (-AILE_REPLIEE[0] * f, -s * AILE_REPLIEE[1] * f, s * (lever + flap * math.sin(2 * math.pi * i / 4)))
            out[nom] = {'rot': keys}
        return out

    def aile_cles(cles):
        """{t: (f, lever)} -> cles des deux ailes."""
        out = {'aile_l': {'rot': {}}, 'aile_r': {'rot': {}}}
        for t, (f, lever) in cles.items():
            for nom, s in (('aile_l', 1), ('aile_r', -1)):
                out[nom]['rot'][t] = (-AILE_REPLIEE[0] * f, -s * AILE_REPLIEE[1] * f, s * lever)
        return out

    # ---- repos : respire, regarde autour, gonfle la collerette
    b = {'corps': {'pos': {0: (0, 0, 0), 1.6: (0, 0.3, 0), 3.2: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 1.6: (1, 0, 0), 3.2: (0, 0, 0)}},
         'cou': {'rot': {0: (0, 0, 0), 0.8: (-3, 10, 0), 1.6: (2, 10, 0), 2.4: (-2, -10, 0), 3.2: (0, 0, 0)}},
         'tete': {'rot': {0: (0, 0, 0), 0.8: (4, -4, 0), 1.2: (9, 6, 4), 1.6: (2, 6, 0), 2.4: (-3, -6, 0), 3.2: (0, 0, 0)}},
         'collerette': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (-18, 0, 0), 2.6: (0, 0, 0), 3.2: (0, 0, 0)}}}
    b.update(queue(3.2, 3))
    A['idle'] = a(3.2, True, b)
    A['monte'] = A['idle']
    # ---- marche
    d = 0.8
    b = _pas(d, 26, 44, decal=ph)
    b['corps'] = {'pos': {0: (0, 0.4, 0), 0.2: (0, -0.3, 0), 0.4: (0, 0.4, 0), 0.6: (0, -0.3, 0), 0.8: (0, 0.4, 0)},
                  'rot': {0: (0, 0, 1.5), 0.4: (0, 0, -1.5), 0.8: (0, 0, 1.5)}}
    b['cou'] = {'rot': {0: (-3, 0, 0), 0.2: (3, 0, 0), 0.4: (-3, 0, 0), 0.6: (3, 0, 0), 0.8: (-3, 0, 0)}}
    b['tete'] = {'rot': {0: (3, 0, 0), 0.2: (-3, 0, 0), 0.4: (3, 0, 0), 0.6: (-3, 0, 0), 0.8: (3, 0, 0)}}
    b.update(queue(d, 3))
    A['walk'] = a(d, True, b)
    # ---- course : une fleche. Corps bas et tendu, cou a l'horizontale, ailes ouvertes en fleche, collerette plaquee
    d = 0.36
    b = _pas(d, 58, 80, n=8, decal=ph)
    b['corps'] = {'pos': {0: (0, -0.6, 0), 0.09: (0, -2.0, 0), 0.18: (0, -0.6, 0), 0.27: (0, -2.0, 0), 0.36: (0, -0.6, 0)},
                  'rot': {0: (4, 0, 1), 0.18: (4, 0, -1), 0.36: (4, 0, 1)}}
    b['cou'] = {'rot': {0: (-20, 0, 0), 0.18: (-18, 0, 0), 0.36: (-20, 0, 0)}}
    b['tete'] = {'rot': {0: (10, 0, 0), 0.18: (9, 0, 0), 0.36: (10, 0, 0)}}
    b['collerette'] = {'rot': {0: (30, 0, 0), 0.36: (30, 0, 0)}}
    b.update(queue(d, 1.5, (-2, 0, 0)))
    b.update(ailes(0.72, 4, d, 6))
    A['run'] = a(d, True, b)
    # ---- sprint (pointe de vitesse) : tout le corps en fleche, foulees tres rapides, ailes plaquees en arriere
    d = 0.26
    b = _pas(d, 66, 86, n=8, decal=ph)
    b['corps'] = {'pos': {0: (0, -1.4, 0), 0.065: (0, -2.8, 0), 0.13: (0, -1.4, 0), 0.195: (0, -2.8, 0), 0.26: (0, -1.4, 0)},
                  'rot': {0: (7, 0, 0.6), 0.13: (7, 0, -0.6), 0.26: (7, 0, 0.6)}}
    b['cou'] = {'rot': {0: (-27, 0, 0), 0.26: (-27, 0, 0)}}
    b['tete'] = {'rot': {0: (14, 0, 0), 0.26: (14, 0, 0)}}
    b['collerette'] = {'rot': {0: (45, 0, 0), 0.26: (45, 0, 0)}}
    b.update(queue(d, 0.8, (-1.5, 0, 0)))
    b.update(ailes(0.55, 2, d, -4))
    A['sprint'] = a(d, True, b)
    # ---- saut : pattes repliees sous le corps, ailes ouvertes pour planer, queue en balancier
    b = {'corps': {'rot': {0: (-6, 0, 0), 0.5: (4, 0, 0), 1.0: (-6, 0, 0)}},
         'cou': {'rot': {0: (-12, 0, 0), 1.0: (-12, 0, 0)}},
         'tete': {'rot': {0: (8, 0, 0), 1.0: (8, 0, 0)}},
         'collerette': {'rot': {0: (-20, 0, 0), 1.0: (-20, 0, 0)}}}
    for sf in ('_l', '_r'):
        b['cuisse' + sf] = {'rot': {0: (-38, 0, 0), 1.0: (-38, 0, 0)}}
        b['tibia' + sf] = {'rot': {0: (-70, 0, 0), 1.0: (-70, 0, 0)}}
        b['pied' + sf] = {'rot': {0: (60, 0, 0), 1.0: (60, 0, 0)}}
    b.update(queue(1.0, 3, (2, 0, 0), axe=0))
    b.update(ailes(1.0, 14, 1.0, 12))
    A['saut'] = a(1.0, True, b)
    # ---- attaque : coup de bec et de defenses, puis coup de griffe en faucille
    A['attack'] = a(0.8, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.2: (-8, 0, 0), 0.4: (9, 0, 0), 0.8: (0, 0, 0)},
                  'pos': {0: (0, 0, 0), 0.2: (0, 0.6, 1.4), 0.4: (0, -0.4, -3), 0.8: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.2: (22, 0, 0), 0.4: (-22, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (8, 14, 0), 0.4: (-10, -14, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.2: (-30, 0, 0), 0.4: (-34, 0, 0), 0.5: (0, 0, 0), 0.8: (0, 0, 0)}},
        'collerette': {'rot': {0: (0, 0, 0), 0.2: (-25, 0, 0), 0.6: (-25, 0, 0), 0.8: (0, 0, 0)}},
        'cuisse_l': {'rot': {0: (0, 0, 0), 0.25: (-30, 0, 0), 0.45: (58, 0, 0), 0.8: (0, 0, 0)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 0.25: (-40, 0, 0), 0.45: (-6, 0, 0), 0.8: (0, 0, 0)}},
        'pied_l': {'rot': {0: (0, 0, 0), 0.25: (40, 0, 0), 0.45: (-20, 0, 0), 0.8: (0, 0, 0)}},
        **aile_cles({0: (0, 0), 0.25: (0.85, 20), 0.5: (0.7, 0), 0.8: (0, 0)}),
        'queue1': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.4: (-8, 0, 0), 0.8: (0, 0, 0)}}})
    # ---- cri : collerette grande ouverte, ailes deployees, tete vers le ciel
    A['cri'] = a(1.4, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.4: (-9, 0, 0), 1.0: (-9, 0, 0), 1.4: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 1.0: (24, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (16, 0, 0), 0.7: (12, 8, 0), 1.0: (16, -8, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-38, 0, 0), 0.6: (-26, 0, 0), 0.8: (-38, 0, 0), 1.0: (-34, 0, 0), 1.4: (0, 0, 0)}},
        'collerette': {'rot': {0: (0, 0, 0), 0.4: (-30, 0, 0), 1.0: (-30, 0, 0), 1.4: (0, 0, 0)}},
        **aile_cles({0: (0, 0), 0.4: (1, 25), 0.55: (1, 5), 0.7: (1, 25), 0.85: (1, 5), 1.0: (1, 25), 1.4: (0, 0)}),
        'queue1': {'rot': {0: (0, 0, 0), 0.5: (-12, 0, 0), 1.0: (-12, 0, 0), 1.4: (0, 0, 0)}},
        'queue6': {'rot': {0: (0, 0, 0), 0.5: (-10, 0, 0), 1.0: (-10, 0, 0), 1.4: (0, 0, 0)}}})
    A['death'] = a(1.3, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 50), 1.3: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.5: (0, -3, 0), 1.3: (-2, -12, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.3: (10, 24, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.3: (-6, 18, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (-26, 0, 0), 1.3: (-18, 0, 0)}},
        'collerette': {'rot': {0: (0, 0, 0), 1.3: (30, 0, 0)}},
        **aile_cles({0: (0, 0), 1.3: (0.6, -20)}),
        'cuisse_l': {'rot': {0: (0, 0, 0), 1.3: (40, 0, 20)}}, 'cuisse_r': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 20)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 0)}}, 'tibia_r': {'rot': {0: (0, 0, 0), 1.3: (-20, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 1.3: (0, 20, 0)}}, 'queue2': {'rot': {0: (0, 0, 0), 1.3: (0, 18, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 1.3: (0, 14, 0)}}})
    return A
