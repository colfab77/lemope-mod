"""Animations de la Vouivre : serpent qui ondule au sol, dresse comme un cobra ; deux grandes ailes."""
import commun  # noqa: F401
from anims import anim, sway

SIDED = ('aile1', 'aile2')
QUEUE = tuple('queue%d' % i for i in range(1, 13))
REPOS = (22, -30, -32, 0, 32, 30, -2, -30, -28, 6, 26, 20)
PLI = {'aile1': (0, -80, 12), 'aile2': (0, -8, 0)}


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def add(p, d):
    return tuple(p[i] + d[i] for i in range(3))


def ondule(amp, per, axe=1, base=None, debut=0):
    """Vague qui court le long du corps ; base : decalage par segment (par defaut on annule la pose en S de repos)."""
    out = {}
    for i, n in enumerate(QUEUE):
        if i < debut:
            continue
        k = sway(amp, per, axis=axe, phase=i % 4)
        b = base(i) if base else (0, 0, 0)
        out[n] = {'rot': {t: add(v, b) for t, v in k.items()}}
    return out


def droit(i):
    # annule le S de repos (le corps se tend)
    return (0, -REPOS[i], 0)


def build():
    A = {}
    pli = {k: {'rot': v} for k, v in PLI.items()}
    A['idle'] = a(4.0, True, {
        **pli,
        'cou1': {'rot': {0: (0, 0, 0), 2: (3, 0, 0), 4: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 6, 0), 2: (0, -6, 0), 4: (0, 6, 0)}},
        'cou3': {'rot': {0: (0, -4, 0), 2: (0, 4, 0), 4: (0, -4, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1: (-2, 6, 0), 3: (-2, -6, 0), 4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.2: (-8, 0, 0), 1.5: (0, 0, 0), 4: (0, 0, 0)}},
        **ondule(4, 4.0),
    })
    def ramper(T, amp):
        return a(T, True, {
            **{k: {'rot': add(v, (0, 10, 6) if k == 'aile1' else (0, 0, 0))} for k, v in PLI.items()},
            'corps': {'rot': {0: (0, -amp * 0.5, 0), T / 2: (0, amp * 0.5, 0), T: (0, -amp * 0.5, 0)}},
            'cou1': {'rot': {0: (-10, amp * 0.3, 0), T / 2: (-10, -amp * 0.3, 0), T: (-10, amp * 0.3, 0)}},
            'tete': {'rot': (8, 0, 0)},
            **ondule(amp, T, base=droit),
        })
    A['walk'] = ramper(1.8, 26)
    A['run'] = ramper(1.0, 32)
    vol = {'cou1': {'rot': (-56, 0, 0)}, 'cou2': {'rot': (-18, 0, 0)}, 'cou3': {'rot': (14, 0, 0)}, 'tete': {'rot': (60, 0, 0)}}
    A['fly'] = a(1.6, True, {
        **vol,
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, -4, 0), 1.2: (0, 3, 0), 1.6: (0, 0, 0)}},
        'aile1': {'rot': {0: (0, 0, 32), 0.8: (0, 6, -34), 1.6: (0, 0, 32)}},
        'aile2': {'rot': {0: (0, 0, 6), 0.3: (0, -4, 18), 1.0: (0, 6, -16), 1.6: (0, 0, 6)}},
        **ondule(8, 1.6, base=droit),
    })
    A['glide'] = a(3.0, True, {
        **vol,
        'corps': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 3), 3: (0, 0, -3)}},
        'aile1': {'rot': {0: (0, 0, 6), 1.5: (0, 0, 2), 3: (0, 0, 6)}}, 'aile2': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 0), 3: (0, 0, -3)}},
        **ondule(6, 3.0, base=droit),
    })
    A['hover'] = a(1.2, True, {
        'corps': {'rot': (30, 0, 0), 'pos': {0: (0, 0, 0), 0.4: (0, -3, 0), 0.9: (0, 2, 0), 1.2: (0, 0, 0)}},
        'cou1': {'rot': (-40, 0, 0)}, 'tete': {'rot': (20, 0, 0)},
        'aile1': {'rot': {0: (-18, 10, 34), 0.6: (18, -10, -32), 1.2: (-18, 10, 34)}},
        'aile2': {'rot': {0: (0, 0, 6), 0.3: (0, 0, 22), 0.8: (0, 0, -20), 1.2: (0, 0, 6)}},
        **ondule(10, 2.4, base=lambda i: (6 if i < 3 else 0, -REPOS[i], 0)),
    })
    A['sit'] = a(4.0, True, {
        **pli,
        'cou1': {'rot': (-40, 0, 0)}, 'cou2': {'rot': (-10, -20, 0)}, 'tete': {'rot': {0: (40, -20, 0), 2: (38, -24, 0), 4: (40, -20, 0)}},
        **{n: {'rot': (0, -REPOS[i] - 34, 0)} for i, n in enumerate(QUEUE)},
    })
    A['death'] = a(3.0, 'hold', {
        **{k: {'rot': {0: v, 3: add(v, (0, 0, -20))}} for k, v in PLI.items()},
        'corps': {'rot': {0: (0, 0, 0), 3: (0, 0, 80)}},
        'cou1': {'rot': {0: (0, 0, 0), 3: (-60, 30, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 3: (50, 20, 10)}},
        'machoire': {'rot': {0: (0, 0, 0), 1: (-40, 0, 0), 3: (-24, 0, 0)}},
    })
    A['attack'] = a(1.0, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (16, 0, 0), 0.45: (-30, 0, 0), 1.0: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.45: (-14, 0, 0), 1.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.45: (20, 0, 0), 1.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-60, 0, 0), 0.45: (4, 0, 0), 1.0: (0, 0, 0)}},
    })
    A['breath'] = a(3.0, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.8: (16, 0, 0), 1.0: (-16, 0, 0), 2.7: (-16, 0, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (-14, 0, 0), 1.0: (10, 0, 0), 1.6: (10, -8, 0), 2.2: (10, 8, 0), 2.7: (10, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (-6, 0, 0), 1.0: (-50, 0, 0), 2.7: (-50, 0, 0), 3.0: (0, 0, 0)}},
    })
    A['buffet'] = a(1.5, False, {
        **{n: {'rot': {0: (0, 0, 0), 0.4: (0, 20, 0), 0.7 + i * 0.02: (0, -30, 0), 1.5: (0, 0, 0)}} for i, n in enumerate(QUEUE[4:])},
    })
    A['roar'] = a(2.2, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.8: (14, 0, 0), 2.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-24, 0, 0), 1.0: (-24, 8, 0), 1.5: (-24, -8, 0), 1.8: (-24, 0, 0), 2.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-60, 0, 0), 1.8: (-60, 0, 0), 2.2: (0, 0, 0)}},
    })
    A['flap'] = a(1.0, False, {
        **{n: {'rot': {0: (0, 0, 0), 0.3: (16, 0, 0), 0.6: (-8, 0, 0), 1.0: (0, 0, 0)}} for n in QUEUE[6:]},
    })
    return A
