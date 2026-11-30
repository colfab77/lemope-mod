"""Le Dromaxe : coureur fin et aerodynamique des rivages et des dunes, ecailles de poisson et de reptile.

Corps tendu vers l'avant, cou court presque horizontal (un tiers du corps), petite tete a une corne et deux ailettes,
longues ailes fines qu'il deploie pour courir et se stabiliser, pattes hautes et musclees a griffes, queue aussi longue que le corps.
Unites : pixels, sol a y = 0, l'avant vers -Z, cote +1 = os '_l'. Siege : y = 22.2, z = SIEGE_Z.
"""
import math
import commun  # noqa: F401
from anims import anim
from belbe import bx
from cavaliers import ModelDy
from oiseau import _pas

SIEGE_Y = 22.2
SIEGE_Z = -2.5


def dromaxe(m, parent, selle=True):
    def B(bone, s, x, y, z, sx, sy, sz, mat, **kw):
        return bx(m, bone, s, 0, x, y, z, sx, sy, sz, mat, **kw)

    m.bone('corps', parent, [0, 17, -2])
    c = 'corps'
    # ---- torse fuselage
    m.cube(c, [-3.4, 14.6, -10], [6.8, 6.8, 15], 'b_hide')
    m.cube(c, [-2.8, 15.4, -12.4], [5.6, 5.4, 3], 'b_hide')                   # poitrine effilee
    m.cube(c, [-2.6, 13.9, -11], [5.2, 1.0, 15], 'b_belly')                   # ventre a plaques
    m.cube(c, [-2.4, 21.2, -9], [4.8, 0.6, 14], 'b_marks')                    # ligne du dos
    for k, z in enumerate((-8, -5, -2, 1, 4)):                                # petites ecailles dorsales
        m.cube(c, [-0.5, 21.8, z], [1.0, 1.0 + (k % 2) * 0.6, 1.6], 'b_crest')
    for s in (1, -1):
        B(c, s, 3.3, 15.6, -9, 0.4, 3.0, 4.4, 'b_marks')                      # barres sur les flancs
        B(c, s, 3.3, 15.6, -2, 0.4, 3.0, 4.4, 'b_marks')
    # ---- selle de course
    if selle:
        s_ = c
        if selle != 'fixe':
            s_ = 'selle'
            m.bone(s_, c, [0, 21, SIEGE_Z])
        m.cube(s_, [-3.6, 21.0, -6.0], [7.2, 1.2, 7.0], 'b_leather')
        m.cube(s_, [-2.6, 22.2, 0.2], [5.2, 1.2, 1.2], 'b_leather')
        m.cube(s_, [-0.8, 22.2, -7.0], [1.6, 1.4, 1.2], 'b_leather')
        m.cube(s_, [-4.0, 14.6, -4.2], [8.0, 6.6, 1.4], 'b_strap')              # sangle
        for s in (1, -1):
            B(s_, s, 3.8, 17.0, -3.8, 0.4, 4.2, 0.8, 'b_strap')
            B(s_, s, 3.6, 15.2, -4.6, 0.8, 0.8, 2.6, 'b_iron')                 # etrier
    # ---- cou court (un tiers du corps), presque horizontal
    m.bone('cou', c, [0, 18, -11.5])
    m.cube('cou', [-2.0, 16.6, -17.6], [4.0, 4.2, 6.4], 'b_hide')
    m.cube('cou', [-1.6, 16.2, -17.4], [3.2, 0.8, 6], 'b_belly')
    m.cube('cou', [-0.5, 20.8, -17], [1.0, 0.8, 5], 'b_crest')
    # ---- petite tete, une corne, deux ailettes
    m.bone('tete', 'cou', [0, 18.6, -17.4])
    t = 'tete'
    m.cube(t, [-2.4, 17.2, -22.6], [4.8, 4.2, 5.4], 'b_hide')
    m.cube(t, [-1.7, 17.6, -27.6], [3.4, 2.8, 5.2], 'b_hide')                  # museau
    m.cube(t, [-1.4, 20.2, -27.4], [2.8, 0.6, 4.6], 'b_marks')
    for x in (-1.0, 0.4):
        m.cube(t, [x, 19.4, -27.7], [0.6, 0.6, 0.3], 'b_claw')                 # narines
    for s in (1, -1):
        B(t, s, 2.3, 19.2, -23.4, 0.5, 1.0, 1.0, 'b_eye')                      # petits yeux
    m.horn(t, [0, 21.2, -21.8], [0, 0.78, -0.62], 8.5, 2.2, 'b_crest', bend=(0.03, 0, 0), parts=4)
    for s in (1, -1):
        nom = 'ailette' + ('_l' if s > 0 else '_r')
        m.bone(nom, t, [s * 2.3, 19.8, -20.6], [0, 0, s * 22])
        B(nom, s, 2.3, 19.3, -24.0, 0.5, 2.6, 5.6, 'b_crest')
        B(nom, s, 2.3, 20.9, -22.4, 0.5, 2.2, 3.4, 'b_marks')
    m.bone('machoire', t, [0, 18, -22])
    m.cube('machoire', [-1.5, 16.6, -27.2], [3.0, 1.1, 5.2], 'b_belly')
    m.cube('machoire', [-1.1, 17.6, -26.8], [2.2, 0.5, 4.4], 'b_claw')
    # ---- longues ailes fines (repliees le long du corps, deployees pour courir)
    for s in (1, -1):
        nom = 'aile' + ('_l' if s > 0 else '_r')
        m.bone(nom, c, [s * 3.4, 20.6, -6], [0, -s * 84, 0])
        B(nom, s, 3.4, 20.2, -6.8, 17, 0.9, 1.2, 'b_hide')                     # bras de l'aile
        B(nom, s, 3.4, 20.5, -5.6, 16, 0.3, 7.6, 'b_crest')                    # membrane
        B(nom, s, 8.0, 20.5, 2.0, 11, 0.3, 3.0, 'b_marks')                     # plumes de bord
        B(nom, s, 15.4, 19.6, -7.2, 1.4, 1.0, 1.6, 'b_claw')                   # griffe d'aile
    # ---- pattes hautes et musclees a griffes
    for s in (1, -1):
        sf = '_l' if s > 0 else '_r'
        cu, ti, pi = 'cuisse' + sf, 'tibia' + sf, 'pied' + sf
        m.bone(cu, c, [s * 3.2, 16.4, 0.5])
        B(cu, s, 2.0, 9.6, -2.4, 3.4, 8.2, 5.6, 'b_hide')
        B(cu, s, 1.8, 14.2, -2.6, 3.8, 1.6, 6.0, 'b_marks')
        m.bone(ti, cu, [s * 3.6, 10, 0.2])
        B(ti, s, 2.9, 3.6, -0.6, 2.2, 7.2, 2.8, 'b_hide')
        B(ti, s, 2.7, 8.6, -0.8, 2.6, 1.2, 3.2, 'b_marks')
        m.bone(pi, ti, [s * 3.9, 4, 0.8])
        B(pi, s, 3.3, 0.6, 0.0, 1.8, 3.6, 1.8, 'b_hide')
        B(pi, s, 2.2, 0.0, -3.8, 3.6, 1.0, 5.4, 'b_claw')
        for dx in (2.4, 3.3, 4.2):
            B(pi, s, dx, 0.0, -8.2, 0.9, 1.0, 4.6, 'b_claw')
        B(pi, s, 3.3, 0.0, 1.4, 0.9, 1.0, 2.2, 'b_claw')
    # ---- longue queue fine, aussi longue que le corps, avec un aileron au bout
    m.bone('queue1', c, [0, 18, 5])
    m.cube('queue1', [-2.6, 15.8, 4.6], [5.2, 4.8, 6.4], 'b_hide')
    m.cube('queue1', [-0.5, 20.6, 5], [1.0, 1.0, 5], 'b_crest')
    m.bone('queue2', 'queue1', [0, 18, 10.8])
    m.cube('queue2', [-2.1, 16.2, 10.4], [4.2, 3.9, 6.4], 'b_hide')
    m.cube('queue2', [-0.5, 20.0, 10.6], [1.0, 1.0, 5.6], 'b_crest')
    m.bone('queue3', 'queue2', [0, 18, 16.6])
    m.cube('queue3', [-1.6, 16.6, 16.2], [3.2, 3.0, 6.4], 'b_hide')
    m.bone('queue4', 'queue3', [0, 18, 22.4])
    m.cube('queue4', [-1.1, 16.9, 22.0], [2.2, 2.2, 6.4], 'b_hide')
    m.cube('queue4', [-0.3, 15.2, 26.6], [0.6, 5.4, 4.6], 'b_crest')
    m.cube('queue4', [-3.4, 17.6, 27.0], [6.8, 0.6, 3.6], 'b_crest')
    return [b.name for b in m.bones]


def barde(m):
    """Barde legere du Dromaxe monte par le chevalier : chanfrein sur le museau et plastron sur la poitrine."""
    m.cube('tete', [-2.0, 20.8, -28.0], [4.0, 0.7, 6.4], 'k_armor')
    m.cube('tete', [-2.2, 20.7, -28.2], [4.4, 0.4, 0.7], 'k_gold')
    m.cube('corps', [-3.4, 15.0, -13.2], [6.8, 5.8, 1.2], 'k_armor')
    m.cube('corps', [-0.5, 15.8, -13.6], [1.0, 4.2, 0.5], 'k_gold')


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

    def queue(p, amp, base=(0, 0, 0)):
        return {'queue1': {'rot': sw(p, amp, 1, 0.0, base)}, 'queue2': {'rot': sw(p, amp * 1.3, 1, 0.12, base)},
                'queue3': {'rot': sw(p, amp * 1.6, 1, 0.25, base)}, 'queue4': {'rot': sw(p, amp * 2.0, 1, 0.37, base)}}

    def ailes(deploy, flap=0.0, d=1.0):
        """Ailes : deployees de `deploy` degres, battement optionnel."""
        out = {}
        for nom, s in (('aile_l', 1), ('aile_r', -1)):
            keys = {}
            for i in range(5):
                keys[round(d * i / 4, 3)] = (0, s * deploy, s * flap * math.sin(2 * math.pi * i / 4))
            out[nom] = {'rot': keys}
        return out

    b = {'corps': {'pos': {0: (0, 0, 0), 1.6: (0, 0.3, 0), 3.2: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 1.6: (1, 0, 0), 3.2: (0, 0, 0)}},
         'cou': {'rot': {0: (0, 0, 0), 0.8: (-3, 10, 0), 1.6: (2, 10, 0), 2.4: (-2, -10, 0), 3.2: (0, 0, 0)}},
         'tete': {'rot': {0: (0, 0, 0), 0.8: (4, -4, 0), 1.2: (9, 6, 3), 1.6: (2, 6, 0), 2.4: (-3, -6, 0), 3.2: (0, 0, 0)}},
         'ailette_l': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (0, 0, 22), 2.5: (0, 0, 0), 3.2: (0, 0, 0)}},
         'ailette_r': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.8: (0, 0, -22), 3.1: (0, 0, 0), 3.2: (0, 0, 0)}}}
    b.update(queue(3.2, 4))
    A['idle'] = a(3.2, True, b)
    A['monte'] = A['idle']
    d = 0.7
    b = _pas(d, 24, 42, decal=ph)
    b['corps'] = {'pos': {0: (0, 0.4, 0), 0.175: (0, -0.4, 0), 0.35: (0, 0.4, 0), 0.525: (0, -0.4, 0), 0.7: (0, 0.4, 0)},
                  'rot': {0: (0, 0, 2), 0.35: (0, 0, -2), 0.7: (0, 0, 2)}}
    b['cou'] = {'rot': {0: (0, 4, 0), 0.35: (0, -4, 0), 0.7: (0, 4, 0)}}
    b['tete'] = {'rot': {0: (0, -5, 0), 0.175: (-3, -2, 0), 0.35: (0, 5, 0), 0.525: (-3, 2, 0), 0.7: (0, -5, 0)}}
    b.update(queue(d, 5))
    A['walk'] = a(d, True, b)
    d = 0.4
    b = _pas(d, 50, 74, n=8, decal=ph)
    b['corps'] = {'pos': {0: (0, 1.4, 0), 0.1: (0, -0.2, 0), 0.2: (0, 1.4, 0), 0.3: (0, -0.2, 0), 0.4: (0, 1.4, 0)},
                  'rot': {0: (10, 0, 1.5), 0.2: (10, 0, -1.5), 0.4: (10, 0, 1.5)}}
    b['cou'] = {'rot': {0: (-8, 2, 0), 0.2: (-6, -2, 0), 0.4: (-8, 2, 0)}}
    b['tete'] = {'rot': {0: (-4, 0, 0), 0.2: (-1, 0, 0), 0.4: (-4, 0, 0)}}
    b['ailette_l'] = {'rot': {0: (0, 0, 40), 0.4: (0, 0, 40)}}
    b['ailette_r'] = {'rot': {0: (0, 0, -40), 0.4: (0, 0, -40)}}
    b.update(queue(d, 3, (-8, 0, 0)))
    b.update(ailes(84, 6, d))
    A['run'] = a(d, True, b)
    A['attack'] = a(0.8, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.2: (-8, 0, 0), 0.4: (9, 0, 0), 0.8: (0, 0, 0)},
                  'pos': {0: (0, 0, 0), 0.2: (0, 0.6, 1.4), 0.4: (0, -0.4, -3), 0.8: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.2: (16, 0, 0), 0.4: (-24, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (12, 0, 0), 0.4: (-12, 0, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.2: (-32, 0, 0), 0.4: (-36, 0, 0), 0.5: (0, 0, 0), 0.8: (0, 0, 0)}},
        'cuisse_l': {'rot': {0: (0, 0, 0), 0.2: (-14, 0, 0), 0.4: (52, 0, 0), 0.8: (0, 0, 0)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 0.2: (-30, 0, 0), 0.4: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'ailette_l': {'rot': {0: (0, 0, 0), 0.2: (0, 0, 45), 0.8: (0, 0, 0)}},
        'ailette_r': {'rot': {0: (0, 0, 0), 0.2: (0, 0, -45), 0.8: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.4: (-8, 0, 0), 0.8: (0, 0, 0)}}})
    A['cri'] = a(1.4, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.4: (-9, 0, 0), 1.0: (-9, 0, 0), 1.4: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.4: (26, 0, 0), 1.0: (26, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (18, 0, 0), 0.7: (14, 8, 0), 1.0: (18, -8, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-40, 0, 0), 0.6: (-28, 0, 0), 0.8: (-40, 0, 0), 1.0: (-36, 0, 0), 1.4: (0, 0, 0)}},
        'aile_l': {'rot': {0: (0, 0, 0), 0.4: (0, 84, 0), 1.0: (0, 84, 0), 1.4: (0, 0, 0)}},
        'aile_r': {'rot': {0: (0, 0, 0), 0.4: (0, -84, 0), 1.0: (0, -84, 0), 1.4: (0, 0, 0)}},
        'ailette_l': {'rot': {0: (0, 0, 0), 0.4: (0, 0, 50), 1.0: (0, 0, 50), 1.4: (0, 0, 0)}},
        'ailette_r': {'rot': {0: (0, 0, 0), 0.4: (0, 0, -50), 1.0: (0, 0, -50), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.0: (-14, 0, 0), 1.4: (0, 0, 0)}}})
    A['death'] = a(1.3, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 50), 1.3: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.5: (0, -3, 0), 1.3: (-2, -13, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.3: (8, 24, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.3: (-6, 18, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (-26, 0, 0), 1.3: (-18, 0, 0)}},
        'cuisse_l': {'rot': {0: (0, 0, 0), 1.3: (40, 0, 20)}}, 'cuisse_r': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 20)}},
        'tibia_l': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 0)}}, 'tibia_r': {'rot': {0: (0, 0, 0), 1.3: (-20, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 1.3: (0, 26, 0)}}, 'queue2': {'rot': {0: (0, 0, 0), 1.3: (0, 30, 0)}}})
    return A
