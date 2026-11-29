"""Animations du T-Rex Squelettique."""
from anims import anim

SIDED = ('bras', 'cuisse', 'tibia', 'pied')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def queue(amp, per, base=0):
    return {n: {'rot': {0: (base, amp * (i + 1) / 2, 0), per / 2: (base, -amp * (i + 1) / 2, 0), per: (base, amp * (i + 1) / 2, 0)}}
            for i, n in enumerate(('queue1', 'queue2', 'queue3', 'queue4'))}


def build():
    A = {}
    b = {'corps': {'pos': {0: (0, 0, 0), 1.5: (0, 1, 0), 3: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 1.5: (-2, 0, 0), 3: (0, 0, 0)}},
         'cou': {'rot': {0: (0, 0, 0), 1.5: (3, 0, 0), 3: (0, 0, 0)}},
         'tete': {'rot': {0: (0, 0, 0), 1: (0, 8, 0), 2: (0, -8, 0), 3: (0, 0, 0)}},
         'machoire': {'rot': {0: (0, 0, 0), 1.4: (-6, 0, 0), 1.8: (0, 0, 0), 3: (0, 0, 0)}},
         'bras': {'rot': {0: (0, 0, 0), 1.5: (10, 0, 0), 3: (0, 0, 0)}}}
    b.update(queue(6, 3.0))
    A['idle'] = a(3.0, True, b)
    L = 1.4
    b = {'corps': {'pos': {0: (0, 0, 0), L / 4: (0, 2, 0), L / 2: (0, 0, 0), 3 * L / 4: (0, 2, 0), L: (0, 0, 0)},
                   'rot': {0: (0, 0, 3), L / 2: (0, 0, -3), L: (0, 0, 3)}},
         'cou': {'rot': {0: (-3, 0, 0), L / 4: (2, 0, 0), L / 2: (-3, 0, 0), 3 * L / 4: (2, 0, 0), L: (-3, 0, 0)}},
         'tete': {'rot': {0: (2, 0, 0), L / 4: (-3, 0, 0), L / 2: (2, 0, 0), 3 * L / 4: (-3, 0, 0), L: (2, 0, 0)}},
         'cuisse': {'rot': {0: (28, 0, 0), L / 2: (-26, 0, 0), L: (28, 0, 0)}, 'rot_r': {0: (-26, 0, 0), L / 2: (28, 0, 0), L: (-26, 0, 0)}},
         'tibia': {'rot': {0: (0, 0, 0), L / 4: (-35, 0, 0), L / 2: (0, 0, 0), L: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), L / 2: (0, 0, 0), 3 * L / 4: (-35, 0, 0), L: (0, 0, 0)}},
         'pied': {'rot': {0: (-20, 0, 0), L / 2: (20, 0, 0), L: (-20, 0, 0)}, 'rot_r': {0: (20, 0, 0), L / 2: (-20, 0, 0), L: (20, 0, 0)}},
         'bras': {'rot': {0: (12, 0, 0), L / 2: (-6, 0, 0), L: (12, 0, 0)}}}
    b.update(queue(10, L))
    A['walk'] = a(L, True, b)
    # morsure
    A['attack'] = a(1.0, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.35: (-6, 0, 0), 0.55: (8, 0, 0), 1.0: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.35: (-14, 0, 0), 0.55: (16, 0, 0), 1.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (-10, 0, 0), 0.55: (12, 0, 0), 1.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.35: (-35, 0, 0), 0.55: (12, 0, 0), 1.0: (0, 0, 0)}},
    })
    A['bite'] = A['attack']
    # rugissement : il se redresse, gueule grande ouverte
    b = {'corps': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.4: (-14, 0, 0), 1.8: (0, 0, 0)}},
         'cou': {'rot': {0: (0, 0, 0), 0.5: (-22, 0, 0), 1.0: (-26, 6, 0), 1.4: (-22, -6, 0), 1.8: (0, 0, 0)}},
         'tete': {'rot': {0: (0, 0, 0), 0.5: (-12, 0, 0), 1.4: (-12, 0, 0), 1.8: (0, 0, 0)}},
         'machoire': {'rot': {0: (0, 0, 0), 0.5: (-45, 0, 0), 1.4: (-45, 0, 0), 1.8: (0, 0, 0)}},
         'bras': {'rot': {0: (0, 0, 0), 0.5: (40, 0, 20), 1.4: (40, 0, 20), 1.8: (0, 0, 0)}},
         'cuisse': {'rot': {0: (0, 0, 0), 0.5: (10, 0, 0), 1.4: (10, 0, 0), 1.8: (0, 0, 0)}}}
    for i, n in enumerate(('queue1', 'queue2', 'queue3', 'queue4')):
        b[n] = {'rot': {0: (0, 0, 0), 0.5: (12, 0, 0), 0.8: (12, 8, 0), 1.1: (12, -8, 0), 1.4: (12, 0, 0), 1.8: (0, 0, 0)}}
    A['roar'] = a(1.8, False, b)
    # charge : tete basse, il fonce
    L = 0.6
    b = {'corps': {'rot': {0: (10, 0, 0)}, 'pos': {0: (0, 0, 0), L / 2: (0, 3, 0), L: (0, 0, 0)}},
         'cou': {'rot': {0: (14, 0, 0)}},
         'tete': {'rot': {0: (8, 0, 0)}},
         'machoire': {'rot': {0: (-25, 0, 0)}},
         'cuisse': {'rot': {0: (40, 0, 0), L / 2: (-40, 0, 0), L: (40, 0, 0)}, 'rot_r': {0: (-40, 0, 0), L / 2: (40, 0, 0), L: (-40, 0, 0)}},
         'tibia': {'rot': {0: (-10, 0, 0), L / 4: (-45, 0, 0), L / 2: (0, 0, 0), L: (-10, 0, 0)}},
         'bras': {'rot': {0: (-30, 0, 0)}}}
    b.update(queue(6, L, base=-8))
    A['charge'] = a(L * 3, False, {k: {kk: ({t + L * j: v for j in range(3) for t, v in vv.items()} if len(vv) > 1 else vv)
                                       for kk, vv in ch.items()} for k, ch in b.items()})
    A['death'] = a(3.0, 'hold', {
        'root': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 10), 2.0: (0, 0, 80), 3.0: (0, 0, 88)},
                 'pos': {0: (0, 0, 0), 2.0: (-6, -6, 0), 3.0: (-8, -10, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.6: (-30, 0, 0), 2.0: (20, 0, 0), 3.0: (30, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.6: (-40, 0, 0), 3.0: (-30, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 2.0: (20, 0, 20), 3.0: (25, 0, 25)}},
        'queue1': {'rot': {0: (0, 0, 0), 2.0: (-10, 0, 0)}},
    })
    # corps horizontal : pour le corps, le cou, la tete et la queue, rx > 0 doit lever le bout
    for an in {id(x): x for x in A.values()}.values():
        for nom, ch in an['bones'].items():
            if nom in ('corps', 'cou', 'tete') or nom.startswith('queue'):
                for v in ch.get('rotation', {}).values():
                    v['vector'][0] = -v['vector'][0]
    return A
