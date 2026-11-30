"""Le Belbe bleu : oiseau coureur (une sorte d'autruche), bipede, grosse tete a plaque d'oeil bleue, plumes orange.

Fidele au modele d'origine (corps trapu, cou court, enorme tete, pattes fines a trois doigts, queue en plumes)
mais agrandi, plus detaille et pret pour la selle, les petits coffres et les animations.
Unites : pixels, sol a y = 0, l'avant vers -Z, cote +1 = os '_l'. Siege du cavalier : y = 24.
"""
import math
import commun  # noqa: F401
from anims import anim
from belbe import bx
from cavaliers import ModelDy

SIEGE_Y = 24.2
SIEGE_Z = -5.0


def oiseau(m, parent, selle=True, coffres=True, style='massif'):
    def B(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        return bx(m, bone, s, 0, x, y, z, sx, sy, sz, mat, **kw)

    m.bone('corps', parent, [0, 16, -4])
    c = 'corps'
    # ---- torse trapu (lavande), ventre clair, manteau de plumes orange sur le dos et la croupe
    m.cube(c, [-5.8, 13, -15.5], [11.6, 9.2, 15.6], 'b_hide')
    m.cube(c, [-5.0, 12.2, -14.6], [10, 1.2, 13.6], 'b_belly')
    m.cube(c, [-5.2, 13.4, -16.3], [10.4, 8, 1.2], 'b_belly')                  # poitrail
    if style == 'dromaxe':
        for k, (z, h) in enumerate(((-13.0, 5.6), (-10.2, 7.0), (-1.0, 8.4), (2.0, 9.6), (5.0, 8.4), (8.0, 6.6))):   # voile dorsal
            m.cube(c, [-0.6, 22, z], [1.2, h, 1.8], 'b_crest' if k % 2 == 0 else 'b_marks')
        m.cube(c, [-4.0, 21.8, -3.2], [8, 1.2, 14], 'b_marks')
    else:
        m.cube(c, [-4.4, 21.8, -3.2], [8.8, 2.4, 14.2], 'b_crest')                  # manteau (dos, croupe)
        m.cube(c, [-3.6, 24.0, 1.8], [7.2, 1.6, 8.4], 'b_crest')
        m.cube(c, [-5.2, 21.6, -15], [10.4, 1.6, 6.2], 'b_crest')                   # epaules
    for z in (-13.4, -1.8):                                                    # bandes orange sur les flancs
        for s in (1, -1):
            B(c, s, 5.7, 14.2, z, 0.5, 7.2, 2.2, 'b_crest')
    # ---- selle
    if selle:
        if selle == 'fixe':
            s_ = c
        else:
            m.bone('selle', c, [0, 22, SIEGE_Z])
            s_ = 'selle'
        m.cube(s_, [-5.4, 22.0, -9.8], [10.8, 1.8, 9.6], 'b_leather')
        m.cube(s_, [-4.0, 23.6, -1.8], [8, 2.0, 1.6], 'b_leather')
        m.cube(s_, [-1.3, 23.6, -11.2], [2.6, 2.2, 1.8], 'b_leather')
        m.cube(s_, [-0.6, 25.6, -11.0], [1.2, 0.8, 1.2], 'b_iron')
        m.cube(s_, [-6.4, 12.2, -7.4], [12.8, 10.4, 2.0], 'b_strap')            # sangle
        for s in (1, -1):
            B(s_, s, 6.3, 16.8, -6.8, 0.5, 5.6, 1.4, 'b_strap')
            B(s_, s, 6.2, 14.6, -7.6, 0.9, 1.0, 3.0, 'b_iron')                  # etrier
            B(s_, s, 5.7, 17.4, -9.6, 0.6, 4.4, 8.4, 'b_leather')               # rabat
    # ---- petits coffres de selle
    if coffres:
        for s in (1, -1):
            nom = 'coffre' + ('_l' if s > 0 else '_r')
            m.bone(nom, c, [s * 6.2, 18, -9.2])
            B(nom, s, 6.3, 16.6, -13.2, 4.4, 5.4, 7.4, 'b_plank')
            B(nom, s, 6.1, 21.4, -13.4, 4.8, 1.6, 7.8, 'b_plank_dark')
            B(nom, s, 10.6, 18.6, -10.5, 0.5, 2.4, 1.8, 'b_iron')
            B(nom, s, 6.1, 16.4, -13.4, 4.8, 0.9, 7.8, 'b_plank_dark')
            B(nom, s, 6.1, 16.6, -11.8, 4.8, 6.8, 0.8, 'b_strap')
            B(nom, s, 6.1, 16.6, -7.8, 4.8, 6.8, 0.8, 'b_strap')
    # ---- cou court et enorme tete
    m.bone('cou', c, [0, 20, -14])
    cou = 'cou'
    if style == 'dromaxe':                                                      # long cou d'autruche
        m.cube(cou, [-3.2, 16, -20.4], [6.4, 9, 6.8], 'b_hide')
        m.cube(cou, [-2.6, 24, -22.0], [5.2, 8, 5.2], 'b_hide')
        m.cube(cou, [-2.2, 31, -24.0], [4.4, 5, 4.4], 'b_hide')
        m.cube(cou, [-2.4, 16.6, -21.2], [4.8, 9, 1.2], 'b_belly')
        m.cube(cou, [-2.0, 24.4, -22.8], [4.0, 8, 1.2], 'b_belly')
        for y, z in ((18.6, -14.8), (22.6, -16.6), (26.6, -18.4), (30.6, -20.2)):
            m.cube(cou, [-0.6, y, z], [1.2, 2.6, 1.6], 'b_crest')
        H = ModelDy(m, 8.0, 5.0)
    else:
        m.cube(cou, [-3.9, 16, -22.6], [7.8, 8.4, 8.2], 'b_hide')
        m.cube(cou, [-3.6, 20, -24.8], [7.2, 6.8, 6.6], 'b_hide')
        m.cube(cou, [-3.0, 17.2, -23.6], [6, 1.4, 6.4], 'b_belly')                  # gorge
        m.cube(cou, [-1.6, 24.6, -23], [3.2, 3.2, 8.6], 'b_crest')                  # crinière du cou
        H = m

    def BH(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        return bx(H, bone, s, 0, x, y, z, sx, sy, sz, mat, **kw)
    H.bone('tete', cou, [0, 24, -22])
    t = 'tete'
    H.cube(t, [-5.8, 20.6, -34.4], [11.6, 9.2, 11.8], 'b_hide')                 # crane
    H.cube(t, [-3.9, 21.4, -39.4], [7.8, 7.8, 5.2], 'b_hide')                   # museau
    H.cube(t, [-3.9, 28.0, -38.6], [7.8, 1.3, 5.6], 'b_crest')                  # dessus du museau
    H.cube(t, [-3.2, 26.4, -39.6], [6.4, 1.8, 0.6], 'b_crest')                  # bec : pointe
    for x in (-2.4, 0.9):
        H.cube(t, [x, 25.4, -39.7], [1.4, 1.2, 0.4], 'b_claw')                  # narines
    H.cube(t, [-5.9, 27.8, -33.8], [11.8, 1.6, 4.6], 'b_crest')                 # arcade
    for s in (1, -1):
        BH(t, s, 5.7, 23.0, -31.0, 1.2, 4.6, 4.4, 'b_eye')                       # plaque d'oeil bleue
        BH(t, s, 5.6, 22.2, -31.6, 1.0, 0.8, 5.6, 'b_crest')                     # liseres orange
        BH(t, s, 5.6, 27.4, -31.6, 1.0, 0.8, 5.6, 'b_crest')
        BH(t, s, 5.6, 22.2, -31.6, 1.0, 5.6, 0.8, 'b_crest')
        BH(t, s, 5.6, 22.2, -26.8, 1.0, 5.6, 0.8, 'b_crest')
    # crete de plumes orange (dromaxe : deux cornes courbees en arriere)
    if style == 'dromaxe':
        for s in (1, -1):
            H.horn(t, [s * 3.6, 28.4, -26.2], [s * 0.45, 0.55, 0.7], 13, 3.0, 'b_crest', bend=(-0.04, 0, 0), parts=5)
    else:
        H.cube(t, [-1.9, 29.8, -29], [3.8, 2.6, 5.2], 'b_crest')
        H.cube(t, [-1.9, 29.2, -23.8], [3.8, 4.4, 4.4], 'b_crest')
        H.cube(t, [-1.5, 32.6, -23], [3, 2.6, 3.6], 'b_crest')
        for k, (dz, hh) in enumerate(((-21.2, 5.4), (-19.4, 4.2), (-17.6, 3.0))):  # plumes qui retombent derriere
            H.cube(t, [-1.2, 28.6 - hh + 4.4, dz], [2.4, hh, 1.6], 'b_crest')
    # machoire (bec du bas, orange)
    H.bone('machoire', t, [0, 22, -30])
    mc = 'machoire'
    H.cube(mc, [-3.7, 19.8, -39.6], [7.4, 1.6, 9.6], 'b_crest')
    H.cube(mc, [-3.2, 21.4, -39.0], [6.4, 0.7, 8.6], 'b_claw')
    # ---- ailes courtes (plumes lavande bordees d'orange)
    for s in (1, -1):
        nom = 'aile' + ('_l' if s > 0 else '_r')
        m.bone(nom, c, [s * 5.8, 21, -9.6])
        B(nom, s, 5.9, 15.2, -12, 1.2, 6.6, 8, 'b_hide')
        B(nom, s, 6.4, 14.0, -10.6, 0.8, 4.2, 3.2, 'b_crest')
        B(nom, s, 6.4, 14.0, -7.2, 0.8, 3.6, 3.2, 'b_crest')
        B(nom, s, 6.4, 14.0, -3.8, 0.8, 3.0, 2.6, 'b_crest')
    # ---- pattes : cuisse puissante, tibia, metatarse, pied a trois doigts (cote +1 = '_l')
    for s in (1, -1):
        sf = '_l' if s > 0 else '_r'
        cu, ti, pi = 'cuisse' + sf, 'tibia' + sf, 'pied' + sf
        m.bone(cu, c, [s * 5.6, 16, -6.5])
        B(cu, s, 4.6, 8.8, -10.2, 2.4, 9.4, 7.4, 'b_hide')
        B(cu, s, 4.4, 14.6, -10.4, 2.8, 1.8, 7.8, 'b_crest')                    # plumes de la cuisse
        m.bone(ti, cu, [s * 5.8, 9.4, -4.6])
        B(ti, s, 5.0, 3.2, -6.4, 1.8, 7.6, 3.4, 'b_hide')                       # tibia
        B(ti, s, 4.8, 8.0, -6.6, 2.2, 1.4, 3.8, 'b_crest')                      # genou
        m.bone(pi, ti, [s * 5.9, 3.2, -4.4])
        B(pi, s, 5.2, 0.0, -9.2, 1.6, 4.0, 1.8, 'b_hide')                       # metatarse
        B(pi, s, 4.0, 0.0, -9.2, 4.2, 1.2, 1.9, 'b_claw')
        for dx in (4.2, 5.0, 5.8):
            B(pi, s, dx, 0.0, -13.4 if dx == 5.0 else -12.4, 0.9, 1.1, 5.0 if dx == 5.0 else 4.0, 'b_claw')
        B(pi, s, 5.0, 0.0, -6.0, 0.9, 1.1, 2.2, 'b_claw')                       # ergot arriere
    # ---- queue : base lavande, plumes orange en eventail
    m.bone('queue1', c, [0, 19, 0])
    m.cube('queue1', [-3.4, 15.6, -0.6], [6.8, 6, 7], 'b_hide')
    m.cube('queue1', [-2.4, 21.6, -0.2], [4.8, 1.6, 6.2], 'b_crest')
    m.bone('queue2', 'queue1', [0, 19, 6.4])
    m.cube('queue2', [-2.6, 16.8, 6.2], [5.2, 4.6, 6.4], 'b_hide')
    m.cube('queue2', [-1.8, 21.0, 6.4], [3.6, 1.6, 5.4], 'b_crest')
    m.bone('queue3', 'queue2', [0, 19, 12])
    if style == 'dromaxe':                                                      # queue a massue
        m.cube('queue3', [-1.4, 17.6, 12], [2.8, 3.2, 6], 'b_hide')
        m.cube('queue3', [-3.4, 16.4, 17.6], [6.8, 5.4, 5.4], 'b_crest')
        for s_ in (1, -1):
            bx(m, 'queue3', s_, 0, 3.0, 18.2, 19.0, 1.4, 1.4, 2.4, 'b_marks')
    else:
        m.cube('queue3', [-1.4, 17.6, 12], [2.8, 3.6, 7], 'b_crest')
        for s, ang in ((1, 30), (-1, -30), (1, 14), (-1, -14)):
            nom = 'plume_%s%d' % ('l' if s > 0 else 'r', abs(ang))
            m.bone(nom, 'queue3', [0, 19, 12], [0, ang, 0])
            m.cube(nom, [-0.9, 17.8, 12.4], [1.8, 2.6, 11], 'b_crest')
            m.cube(nom, [-0.7, 18.0, 22.6], [1.4, 2.0, 3.4], 'b_hide')
        m.cube('queue3', [-1.0, 20.2, 14], [2, 2.2, 8], 'b_hide')
    return [b.name for b in m.bones]


# ---------------------------------------------------------------------------------- animations
def _pas(duree, amp, flex, n=8, decal=0.0):
    """Course de bipede : les deux jambes en opposition de phase."""
    out = {}
    for suf, ph in (('_l', 0.0), ('_r', 0.5)):
        cu, ti, pi = {}, {}, {}
        for k in range(n + 1):
            t = k / n
            a = 2 * math.pi * (t + ph + decal)
            lift = max(0.0, math.sin(a))
            tt = round(duree * t, 3)
            cu[tt] = (amp * math.sin(a), 0, 0)
            ti[tt] = (-flex * lift - amp * 0.25 * max(0.0, -math.sin(a)), 0, 0)
            pi[tt] = (flex * 0.6 * lift + amp * 0.2 * math.sin(a), 0, 0)
        out['cuisse' + suf] = {'rot': cu}
        out['tibia' + suf] = {'rot': ti}
        out['pied' + suf] = {'rot': pi}
    return out


def animations(ph=0.0):
    A = {}

    def a(length, loop, bones):
        return anim(length, loop, bones, ())

    def sw(period, amp, axis=1, phase=0.0, base=(0, 0, 0)):
        keys = {}
        for i in range(5):
            v = list(base)
            v[axis] += amp * math.sin(2 * math.pi * (i / 4 + phase))
            keys[round(period * i / 4, 3)] = tuple(v)
        return keys

    A['idle'] = a(3.2, True, {
        'corps': {'pos': {0: (0, 0, 0), 1.6: (0, 0.35, 0), 3.2: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 1.6: (1, 0, 0), 3.2: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.8: (-4, 8, 0), 1.6: (2, 8, 0), 2.4: (-3, -9, 0), 3.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (4, -4, 0), 1.2: (10, 6, 4), 1.6: (3, 6, 0), 2.4: (-4, -6, 0), 3.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.2: (0, 0, 0), 1.4: (-5, 0, 0), 1.7: (0, 0, 0), 3.2: (0, 0, 0)}},
        'queue1': {'rot': sw(3.2, 5, 1, 0.0)},
        'queue2': {'rot': sw(3.2, 8, 1, 0.12)},
        'queue3': {'rot': sw(3.2, 10, 1, 0.25)},
        'aile_l': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (0, 0, 14), 2.5: (0, 0, 0), 3.2: (0, 0, 0)}},
        'aile_r': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (0, 0, -14), 2.5: (0, 0, 0), 3.2: (0, 0, 0)}},
    })
    A['monte'] = A['idle']
    d = 0.8
    b = _pas(d, 26, 46, decal=ph)
    b['corps'] = {'pos': {0: (0, 0.5, 0), 0.2: (0, -0.5, 0), 0.4: (0, 0.5, 0), 0.6: (0, -0.5, 0), 0.8: (0, 0.5, 0)},
                  'rot': {0: (1, 0, 3), 0.4: (1, 0, -3), 0.8: (1, 0, 3)}}
    b['cou'] = {'rot': {0: (-2, 5, 0), 0.4: (-2, -5, 0), 0.8: (-2, 5, 0)}}
    b['tete'] = {'rot': {0: (1, -6, 0), 0.2: (-4, -3, 0), 0.4: (1, 6, 0), 0.6: (-4, 3, 0), 0.8: (1, -6, 0)}}
    b['queue1'] = {'rot': sw(d, 8, 1, 0.0)}
    b['queue2'] = {'rot': sw(d, 12, 1, 0.12)}
    b['queue3'] = {'rot': sw(d, 14, 1, 0.25)}
    b['aile_l'] = {'rot': sw(d, 5, 2, 0.0)}
    b['aile_r'] = {'rot': sw(d, -5, 2, 0.0)}
    A['walk'] = a(d, True, b)
    d = 0.46
    b = _pas(d, 46, 70, n=8, decal=ph)
    b['corps'] = {'pos': {0: (0, 1.8, 0), 0.115: (0, -0.2, 0), 0.23: (0, 1.8, 0), 0.345: (0, -0.2, 0), 0.46: (0, 1.8, 0)},
                  'rot': {0: (8, 0, 2), 0.23: (8, 0, -2), 0.46: (8, 0, 2)}}
    b['cou'] = {'rot': {0: (-14, 3, 0), 0.23: (-10, -3, 0), 0.46: (-14, 3, 0)}}
    b['tete'] = {'rot': {0: (-3, 0, 0), 0.23: (2, 0, 0), 0.46: (-3, 0, 0)}}
    b['machoire'] = {'rot': {0: (-8, 0, 0), 0.23: (-3, 0, 0), 0.46: (-8, 0, 0)}}
    b['queue1'] = {'rot': sw(d, 5, 1, 0.0, (-10, 0, 0))}
    b['queue2'] = {'rot': sw(d, 7, 1, 0.12, (-6, 0, 0))}
    b['queue3'] = {'rot': sw(d, 9, 1, 0.25, (-4, 0, 0))}
    b['aile_l'] = {'rot': {0: (0, 0, 40), 0.115: (0, 0, 52), 0.23: (0, 0, 40), 0.345: (0, 0, 52), 0.46: (0, 0, 40)}}
    b['aile_r'] = {'rot': {0: (0, 0, -40), 0.115: (0, 0, -52), 0.23: (0, 0, -40), 0.345: (0, 0, -52), 0.46: (0, 0, -40)}}
    A['run'] = a(d, True, b)
    # coup : recule la tete, se cambre, coup de bec et de griffe
    A['attack'] = a(0.8, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.2: (-8, 0, 0), 0.4: (9, 0, 0), 0.8: (0, 0, 0)},
                  'pos': {0: (0, 0, 0), 0.2: (0, 0.8, 1.6), 0.4: (0, -0.4, -3.2), 0.8: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.2: (18, 0, 0), 0.4: (-30, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (14, 0, 0), 0.4: (-12, 0, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.2: (-32, 0, 0), 0.4: (-34, 0, 0), 0.5: (0, 0, 0), 0.8: (0, 0, 0)}},
        'cuisse_l': {'rot': {0: (0, 0, 0), 0.2: (-14, 0, 0), 0.4: (52, 0, 0), 0.8: (0, 0, 0)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 0.2: (-30, 0, 0), 0.4: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'cuisse_r': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.4: (-12, 0, 0), 0.8: (0, 0, 0)}},
        'aile_l': {'rot': {0: (0, 0, 0), 0.2: (0, 0, 40), 0.4: (0, 0, 20), 0.8: (0, 0, 0)}},
        'aile_r': {'rot': {0: (0, 0, 0), 0.2: (0, 0, -40), 0.4: (0, 0, -20), 0.8: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.4: (-8, 0, 0), 0.8: (0, 0, 0)}},
    })
    # cri : tete haute, bec grand ouvert, ailes ecartees, plumes dressees
    A['cri'] = a(1.4, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.4: (-9, 0, 0), 1.0: (-9, 0, 0), 1.4: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.4: (26, 0, 0), 1.0: (26, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (20, 0, 0), 0.7: (16, 8, 0), 1.0: (20, -8, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-42, 0, 0), 0.6: (-30, 0, 0), 0.8: (-42, 0, 0), 1.0: (-38, 0, 0), 1.4: (0, 0, 0)}},
        'aile_l': {'rot': {0: (0, 0, 0), 0.4: (0, 0, 70), 0.6: (0, 0, 52), 0.8: (0, 0, 70), 1.0: (0, 0, 66), 1.4: (0, 0, 0)}},
        'aile_r': {'rot': {0: (0, 0, 0), 0.4: (0, 0, -70), 0.6: (0, 0, -52), 0.8: (0, 0, -70), 1.0: (0, 0, -66), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.5: (-16, 0, 0), 1.0: (-16, 0, 0), 1.4: (0, 0, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.0: (-14, 0, 0), 1.4: (0, 0, 0)}},
    })
    A['death'] = a(1.3, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 50), 1.3: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.5: (0, -3.4, 0), 1.3: (-3, -12.6, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.3: (8, 24, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.3: (-6, 18, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (-26, 0, 0), 1.3: (-18, 0, 0)}},
        'cuisse_l': {'rot': {0: (0, 0, 0), 1.3: (40, 0, 20)}}, 'cuisse_r': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 20)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 0)}}, 'tibia_r': {'rot': {0: (0, 0, 0), 1.3: (-20, 0, 0)}},
        'aile_l': {'rot': {0: (0, 0, 0), 1.3: (0, 0, 40)}}, 'aile_r': {'rot': {0: (0, 0, 0), 1.3: (0, 0, -30)}},
        'queue1': {'rot': {0: (0, 0, 0), 1.3: (0, 26, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 1.3: (0, 30, 0)}},
    })
    return A
