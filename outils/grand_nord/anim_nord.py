"""Animations des betes du Grand Nord (format GeckoLib, conventions de anims.py)."""
import copy
import nord  # noqa: F401
from anims import anim
import anim_smilodon as AS

SIDED = AS.SIDED + ('aile', 'aile2', 'oeil', 'patte', 'bec_cote')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def _fusion(an, extra):
    an = copy.deepcopy(an)
    for k, v in extra['bones'].items():
        an['bones'].setdefault(k, {}).update(v)
    return an


def quadrupede(manger=False, dodo=False, lourd=False):
    A = AS.build_feroce() if lourd else AS.build()
    w = A['walk']
    A['sneak'] = _fusion(AS.a(2.2, True, AS._pas(2.2, 14, 20)),
                         a(2.2, True, {'corps': {'pos': {0: (0, -2.0, 0)}}, 'cou': {'rot': {0: (-8, 0, 0)}}}))
    A['swim'] = _fusion(AS.a(1.6, True, AS._pas(1.6, 30, 40)),
                        a(1.6, True, {'cou': {'rot': {0: (-14, 0, 0)}}, 'tete': {'rot': {0: (-10, 0, 0)}}}))
    if manger:
        A['eat'] = a(2.4, False, {
            'cou': {'rot': {0: (0, 0, 0), 0.4: (40, 0, 0), 2.0: (40, 0, 0), 2.4: (0, 0, 0)}},
            'tete': {'rot': {0: (0, 0, 0), 0.4: (20, 0, 0), 2.0: (20, 0, 0), 2.4: (0, 0, 0)}},
            'machoire': {'rot': {0: (0, 0, 0), 0.6: (-14, 0, 0), 0.8: (0, 0, 0), 1.0: (-14, 0, 0), 1.2: (0, 0, 0), 1.4: (-14, 0, 0),
                                 1.6: (0, 0, 0), 2.4: (0, 0, 0)}},
        })
    if dodo:
        # enfoui dans le sable : le corps descend sous le sol, les yeux sur tiges depassent et regardent autour
        A['sleep'] = a(4.0, True, {
            'corps': {'pos': {0: (0, -17.0, 0)}},
            'cou': {'rot': {0: (-12, 0, 0)}},
            'tete': {'rot': {0: (-6, 0, 0)}, 'pos': {0: (0, 0, 0), 2.0: (0, 0.4, 0), 4.0: (0, 0, 0)}},
            'oeil': {'rot': {0: (-10, 0, 0), 1.0: (-10, 20, 0), 2.0: (-10, 0, 0), 3.0: (-10, -20, 0), 4.0: (-10, 0, 0)}},
            'epaule': {'rot': {0: (-60, 0, 30)}}, 'cuisse': {'rot': {0: (60, 0, 30)}},
        })
    return A


def battements(length, vitesse=0.9, amp=38):
    n = max(1, int(round(length / vitesse)))
    T = length / n
    k1, k2 = {}, {}
    for i in range(n):
        t = i * T
        k1[round(t, 3)] = (0, 0, amp)
        k1[round(t + T / 2, 3)] = (0, 0, -amp * 0.7)
        k2[round(t, 3)] = (0, 0, -amp * 0.4)
        k2[round(t + T / 2, 3)] = (0, 0, amp * 0.5)
    k1[round(length, 3)] = (0, 0, amp)
    k2[round(length, 3)] = (0, 0, -amp * 0.4)
    return {'aile': {'rot': k1}, 'aile2': {'rot': k2}}


def volf():
    """Le Volf vole tout le temps : pattes repliees, ailes qui battent dans toutes les animations."""
    A = quadrupede(lourd=True)
    vol = {'epaule': {'rot': {0: (-30, 0, 0)}}, 'avpatte': {'rot': {0: (50, 0, 0)}},
           'cuisse': {'rot': {0: (40, 0, 0)}}, 'tibia': {'rot': {0: (-30, 0, 0)}},
           'queue1': {'rot': {0: (14, 0, 0)}}}
    for nom, an in list(A.items()):
        L = an['animation_length']
        bones = battements(L, 0.55 if nom == 'sprint' else 0.9, 45 if nom in ('sprint', 'attack') else 34)
        if nom in ('walk', 'sprint', 'run', 'swim', 'sneak', 'idle'):
            bones.update(vol)
        if nom == 'death':
            bones = {'aile': {'rot': {0: (0, 0, 20), L: (0, 0, -40)}}, 'aile2': {'rot': {0: (0, 0, 0), L: (0, 0, -30)}}}
        A[nom] = _fusion(an, a(L, an.get('loop', False), bones))
    return A


def pingouin(bebe=False):
    """Marche en se dandinant, toboggan sur le ventre (sprint), nage, attaque bec grand ouvert."""
    A = {}
    if bebe:
        ouvre = {'bec_haut': {'rot': {0: (0, 0, 0), 0.15: (30, 0, 0), 0.4: (30, 0, 0), 0.5: (0, 0, 0)}},
                 'bec_bas': {'rot': {0: (0, 0, 0), 0.15: (-30, 0, 0), 0.4: (-30, 0, 0), 0.5: (0, 0, 0)}}}
    else:
        ouvre = {'bec_haut': {'rot': {0: (0, 0, 0), 0.15: (50, 0, 0), 0.5: (50, 0, 0), 0.6: (0, 0, 0)}},
                 'bec_bas': {'rot': {0: (0, 0, 0), 0.15: (-50, 0, 0), 0.5: (-50, 0, 0), 0.6: (0, 0, 0)}},
                 'bec_cote': {'rot': {0: (0, 0, 0), 0.15: (0, -50, 0), 0.5: (0, -50, 0), 0.6: (0, 0, 0)}}}
    dandine = 14 if bebe else 8
    A['idle'] = a(4.0, True, {
        'corps': {'rot': {0: (0, 0, 0), 2.0: (-2, 0, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.0: (0, 24, 0), 1.8: (0, 24, 0), 2.4: (0, -20, 6), 3.2: (0, -20, 6), 4.0: (0, 0, 0)}},
        'aile': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 8), 4.0: (0, 0, 0)}},
    })
    if bebe:
        # maladroit : il perd l'equilibre, bat des ailes et se rattrape
        A['idle']['bones']['corps']['rotation'] = a(4.0, True, {'corps': {'rot': {
            0: (0, 0, 0), 2.6: (0, 0, 0), 2.9: (-14, 0, 10), 3.2: (6, 0, -6), 3.5: (0, 0, 0), 4.0: (0, 0, 0)}}})['bones']['corps']['rotation']
        A['idle']['bones']['aile_l'] = a(4.0, True, {'aile': {'rot': {0: (0, 0, 0), 2.7: (0, 0, 0), 2.8: (0, 0, 70), 2.95: (0, 0, 20),
                                                                         3.1: (0, 0, 70), 3.5: (0, 0, 0), 4.0: (0, 0, 0)}}})['bones']['aile_l']
        A['idle']['bones']['aile_r'] = copy.deepcopy(A['idle']['bones']['aile_l'])
        for v in A['idle']['bones']['aile_r']['rotation'].values():
            v['vector'][2] = -v['vector'][2]
    A['walk'] = a(0.8, True, {
        'corps': {'rot': {0: (0, 0, dandine), 0.4: (0, 0, -dandine), 0.8: (0, 0, dandine)},
                  'pos': {0: (0, 0, 0), 0.2: (0, 0.5, 0), 0.4: (0, 0, 0), 0.6: (0, 0.5, 0), 0.8: (0, 0, 0)}},
        'patte': {'rot': {0: (20, 0, 0), 0.4: (-20, 0, 0), 0.8: (20, 0, 0)}, 'rot_r': {0: (-20, 0, 0), 0.4: (20, 0, 0), 0.8: (-20, 0, 0)}},
        'aile': {'rot': {0: (0, 0, 12), 0.4: (0, 0, 22), 0.8: (0, 0, 12)}},
        'tete': {'rot': {0: (0, 0, -dandine * 0.6), 0.4: (0, 0, dandine * 0.6), 0.8: (0, 0, -dandine * 0.6)}},
    })
    # toboggan : a plat ventre, pousse avec les pattes
    plat = {'corps': {'rot': {0: (82, 0, 0)}, 'pos': {0: (0, 0, 0), 0.25: (0, 0.3, 0), 0.5: (0, 0, 0)}},
            'tete': {'rot': {0: (-60, 0, 0)}},
            'aile': {'rot': {0: (-60, 0, 20), 0.25: (-40, 0, 30), 0.5: (-60, 0, 20)}},
            'patte': {'rot': {0: (-70, 0, 0), 0.25: (-40, 0, 0), 0.5: (-70, 0, 0)}}}
    A['sprint'] = a(0.5, True, plat)
    A['swim'] = a(0.9, True, {
        'corps': {'rot': {0: (84, 0, 0), 0.45: (80, 0, 4), 0.9: (84, 0, 0)}},
        'tete': {'rot': {0: (-64, 0, 0)}},
        'aile': {'rot': {0: (-40, 0, 60), 0.45: (30, 0, -10), 0.9: (-40, 0, 60)}},
        'patte': {'rot': {0: (-80, 0, 0), 0.45: (-60, 0, 0), 0.9: (-80, 0, 0)}},
        'queue': {'rot': {0: (0, 10, 0), 0.45: (0, -10, 0), 0.9: (0, 10, 0)}},
    })
    A['sneak'] = a(1.4, True, {
        'corps': {'rot': {0: (24, 0, 6), 0.7: (24, 0, -6), 1.4: (24, 0, 6)}, 'pos': {0: (0, -1.0, 0)}},
        'tete': {'rot': {0: (-20, 0, 0)}},
        'patte': {'rot': {0: (10, 0, 0), 0.7: (-10, 0, 0), 1.4: (10, 0, 0)}, 'rot_r': {0: (-10, 0, 0), 0.7: (10, 0, 0), 1.4: (-10, 0, 0)}},
        'aile': {'rot': {0: (-20, 0, 30)}},
    })
    att = {'corps': {'rot': {0: (0, 0, 0), 0.15: (-10, 0, 0), 0.4: (24, 0, 0), 0.6: (0, 0, 0)}},
           'tete': {'rot': {0: (0, 0, 0), 0.15: (-20, 0, 0), 0.4: (14, 0, 0), 0.6: (0, 0, 0)}},
           'aile': {'rot': {0: (0, 0, 0), 0.15: (0, 0, 50), 0.6: (0, 0, 0)}}}
    att.update(ouvre)
    A['attack'] = a(0.6, False, att)
    mange = {'corps': {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 1.2: (0, 0, 0)}},
             'tete': {'rot': {0: (0, 0, 0), 0.3: (-30, 0, 0), 0.6: (30, 0, 0), 1.2: (0, 0, 0)}}}
    mange.update(ouvre)
    A['mange'] = a(1.2, False, mange)
    A['death'] = a(1.4, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.8: (0, 0, 90), 1.4: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.8: (0, -2.0 if not bebe else -1.0, 0)}},
        'aile': {'rot': {0: (0, 0, 0), 1.4: (0, 0, 40)}},
        'bec_bas': {'rot': {0: (0, 0, 0), 1.4: (-20, 0, 0)}},
    })
    return A
