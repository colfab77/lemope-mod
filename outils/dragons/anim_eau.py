"""Animations du Dragon d'Eau : rampe sur ses nageoires, nage avec la queue, vole en battant ses grandes nageoires."""
import commun  # noqa: F401
from anims import anim, sway

SIDED = ('nageA1', 'nageA2', 'nageB1')
QUEUE = tuple('queue%d' % i for i in range(1, 8))


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def add(p, d):
    return tuple(p[i] + d[i] for i in range(3))


def ondule(amp, per, base=(0, 0, 0), axe=1, debut=0):
    out = {}
    for i, n in enumerate(QUEUE):
        if i < debut:
            continue
        k = sway(amp + i * 1.2, per, axis=axe, phase=i % 4)
        out[n] = {'rot': {t: add(v, base) for t, v in k.items()}}
    return out


def build():
    A = {}
    # a terre : affale, les nageoires posees
    A['idle'] = a(5.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 2.5: (0, -0.8, 0), 5: (0, 0, 0)}},
        'nageA1': {'rot': {0: (0, 0, -14), 2.5: (0, 0, -12), 5: (0, 0, -14)}}, 'nageA2': {'rot': (0, 0, -6)},
        'nageB1': {'rot': (0, 0, -10)},
        'tete': {'rot': {0: (0, 0, 0), 2: (-3, 5, 0), 4: (-3, -5, 0), 5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 3: (-5, 0, 0), 3.6: (0, 0, 0), 5: (0, 0, 0)}},
        **ondule(1.4, 5.0, axe=0),
    })
    # rampe en ramant avec les nageoires
    def ramper(T, amp):
        h = T / 2
        return a(T, True, {
            'corps': {'pos': {0: (0, 0, 0), h: (0, 2.5, 0), T: (0, 0, 0)}, 'rot': {0: (2, 0, 0), h: (-2, 0, 0), T: (2, 0, 0)}},
            'nageA1': {'rot': {0: (0, amp, -14), h * 0.6: (0, -amp, -6), h: (0, -amp, -14), T: (0, amp, -14)}},
            'nageA2': {'rot': {0: (0, 10, -4), h: (0, -10, -8), T: (0, 10, -4)}},
            'nageB1': {'rot': {0: (0, -amp * 0.5, -10), h: (0, amp * 0.5, -10), T: (0, -amp * 0.5, -10)}},
            'cou1': {'rot': {0: (-2, 0, 0), h: (2, 0, 0), T: (-2, 0, 0)}},
            **ondule(2.8, T, axe=0),
        })
    A['walk'] = ramper(2.4, 26)
    A['run'] = ramper(1.4, 34)
    # nage : grandes ondulations de haut en bas de la queue (comme une baleine ; retour de test du 7 decembre), nageoires en gouvernail
    A['swim'] = a(1.6, True, {
        'corps': {'rot': {0: (0, -4, 0), 0.8: (0, 4, 0), 1.6: (0, -4, 0)}},
        'nageA1': {'rot': {0: (0, -10, 6), 0.8: (0, -16, -6), 1.6: (0, -10, 6)}}, 'nageA2': {'rot': (0, -6, 0)},
        'nageB1': {'rot': {0: (0, -14, 4), 0.8: (0, -20, -4), 1.6: (0, -14, 4)}},
        'cou1': {'rot': {0: (0, 3, 0), 0.8: (0, -3, 0), 1.6: (0, 3, 0)}},
        **ondule(9, 1.6, axe=0),
    })
    # vol au ras des vagues : les grandes nageoires battent comme des ailes
    A['fly'] = a(1.6, True, {
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, -4, 0), 1.2: (0, 3, 0), 1.6: (0, 0, 0)}},
        'nageA1': {'rot': {0: (0, 0, 34), 0.8: (0, 6, -30), 1.6: (0, 0, 34)}},
        'nageA2': {'rot': {0: (0, 0, 4), 0.3: (0, -4, 16), 1.0: (0, 4, -14), 1.6: (0, 0, 4)}},
        'nageB1': {'rot': {0: (0, 0, 14), 0.9: (0, 0, -12), 1.6: (0, 0, 14)}},
        **ondule(4, 1.6, axe=0),
    })
    # bond hors de l'eau (dauphin, orque) : dos en arc, tete et queue plus basses que le dos, nageoires plaquees
    # en arriere, la caudale bat de haut en bas. L'inclinaison du corps (nez en l'air puis vers l'eau) suit la
    # trajectoire, cote jeu.
    A['bond'] = a(0.8, True, {
        'corps': {'rot': {0: (0, 0, -2), 0.4: (0, 0, 2), 0.8: (0, 0, -2)}},
        'cou1': {'rot': (-10, 0, 0)}, 'tete': {'rot': (-6, 0, 0)},
        'machoire': {'rot': (0, 0, 0)},
        'nageA1': {'rot': (0, -38, -10)}, 'nageA2': {'rot': (0, -12, 0)}, 'nageB1': {'rot': (0, -32, -6)},
        **{n: {'rot': {t: add(v, (3 + i * 0.8, 0, 0)) for t, v in sway(6 + i * 2, 0.8, axis=0, phase=i % 4).items()}}
           for i, n in enumerate(QUEUE)},
    })
    A['glide'] = a(3.0, True, {
        'corps': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 3), 3: (0, 0, -3)}},
        'nageA1': {'rot': {0: (0, 0, 6), 1.5: (0, 0, 2), 3: (0, 0, 6)}}, 'nageA2': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 0), 3: (0, 0, -3)}},
        **ondule(3, 3.0, axe=0),
    })
    A['hover'] = a(1.2, True, {
        'corps': {'rot': (26, 0, 0), 'pos': {0: (0, 0, 0), 0.4: (0, -3, 0), 0.9: (0, 2, 0), 1.2: (0, 0, 0)}},
        'cou1': {'rot': (-16, 0, 0)}, 'tete': {'rot': (-8, 0, 0)},
        'nageA1': {'rot': {0: (-16, 8, 36), 0.6: (16, -8, -30), 1.2: (-16, 8, 36)}},
        'nageA2': {'rot': {0: (0, 0, 6), 0.3: (0, 0, 20), 0.8: (0, 0, -18), 1.2: (0, 0, 6)}},
        'nageB1': {'rot': {0: (0, 0, 16), 0.6: (0, 0, -14), 1.2: (0, 0, 16)}},
        **ondule(5, 1.2, base=(8, 0, 0), axe=0),
    })
    A['sit'] = a(5.0, True, {
        'corps': {'pos': (0, -2, 0)},
        'nageA1': {'rot': (0, -10, -16)}, 'nageA2': {'rot': (0, -10, -6)}, 'nageB1': {'rot': (0, -10, -12)},
        'cou1': {'rot': (4, -8, 0)}, 'tete': {'rot': {0: (6, -8, 0), 2.5: (5, -10, 0), 5: (6, -8, 0)}},
        **{n: {'rot': (0, -10 - i * 2, 0)} for i, n in enumerate(QUEUE)},
    })
    A['death'] = a(3.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 3: (0, 0, 150)}, 'pos': {0: (0, 0, 0), 3: (0, 14, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1: (-30, 0, 0), 3: (-18, 0, 0)}},
        'nageA1': {'rot': {0: (0, 0, 0), 3: (0, 0, 30)}},
    })
    # actions (sans pistes de nageoires avant, pour marcher aussi en vol)
    A['attack'] = a(1.2, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.35: (8, 0, 0), 0.55: (-10, 0, 0), 1.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (-10, 0, 0), 0.55: (6, 0, 0), 1.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.35: (-34, 0, 0), 0.55: (2, 0, 0), 1.2: (0, 0, 0)}},
    })
    A['breath'] = a(3.0, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.8: (8, 0, 0), 1.0: (-6, 0, 0), 2.7: (-6, 0, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (-8, 0, 0), 1.0: (2, 0, 0), 1.6: (2, -6, 0), 2.2: (2, 6, 0), 2.7: (2, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (-4, 0, 0), 1.0: (-30, 0, 0), 2.7: (-30, 0, 0), 3.0: (0, 0, 0)}},
    })
    A['buffet'] = a(1.5, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.5: (-6, 0, 0), 0.8: (4, 0, 0), 1.5: (0, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 0.5: (-10 - i * 2, 0, 0), 0.8 + i * 0.02: (8 + i, 0, 0), 1.5: (0, 0, 0)}} for i, n in enumerate(QUEUE)},
    })
    A['roar'] = a(2.4, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.5: (10, 0, 0), 2.0: (10, 0, 0), 2.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-16, 0, 0), 1.2: (-16, 8, 0), 1.7: (-16, -8, 0), 2.0: (-16, 0, 0), 2.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-38, 0, 0), 2.0: (-38, 0, 0), 2.4: (0, 0, 0)}},
    })
    A['flap'] = a(1.0, False, {
        **{n: {'rot': {0: (0, 0, 0), 0.3: (-12, 0, 0), 0.6: (8, 0, 0), 1.0: (0, 0, 0)}} for n in QUEUE[2:]},
    })
    return A
