"""Animations du Dragon de Sable : sans pattes, il se tient dresse sur sa queue ; quatre ailes qui battent en decale."""
import commun  # noqa: F401
from anims import anim, sway

SIDED = ('ailA1', 'ailA2', 'ailB1', 'ailB2')
QUEUE = tuple('queue%d' % i for i in range(1, 11))
# ailes repliees (cote gauche)
PLI = {'ailA1': (0, -78, 14), 'ailA2': (0, -8, 0), 'ailB1': (0, -84, 9), 'ailB2': (0, -6, 0)}


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def add(p, d):
    return tuple(p[i] + d[i] for i in range(3))


def ondule(amp, per, base=(0, 0, 0), debut=0, axe=1):
    """Ondulation de serpent qui court le long de la queue."""
    out = {}
    for i, n in enumerate(QUEUE):
        if i < debut:
            continue
        k = sway(amp + i * 0.6, per, axis=axe, phase=i % 4)
        out[n] = {'rot': {t: add(v, base) for t, v in k.items()}}
    return out


def battement(T, amp, plie=0.0, decale=0.25):
    """Les deux paires battent en decale (la petite paire suit la grande)."""
    d = T * decale
    oA = (0, -78 * plie, 14 * plie)
    oB = (0, -84 * plie, 9 * plie)
    return {
        'ailA1': {'rot': {0: add(oA, (0, 0, amp)), T / 2: add(oA, (0, 6, -amp)), T: add(oA, (0, 0, amp))}},
        'ailA2': {'rot': {0: (0, -8 * plie, 6), T * 0.3: (0, -8 * plie, 18), T * 0.7: (0, -8 * plie, -16), T: (0, -8 * plie, 6)}},
        'ailB1': {'rot': {0: add(oB, (0, 0, -amp * 0.4)), d: add(oB, (0, 0, amp * 0.9)), d + T / 2: add(oB, (0, 6, -amp * 0.9)), T: add(oB, (0, 0, -amp * 0.4))}},
        'ailB2': {'rot': {0: (0, -6 * plie, 0), d + T * 0.3: (0, -6 * plie, 16), d + T * 0.6: (0, -6 * plie, -14), T: (0, -6 * plie, 0)}},
    }


def build():
    A = {}
    pli = {k: {'rot': v} for k, v in PLI.items()}
    A['idle'] = a(4.0, True, {
        **pli,
        'corps': {'pos': {0: (0, 0, 0), 2: (0, -1, 0), 4: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 2: (-1.5, 0, 0), 4: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 2: (3, 0, 0), 4: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 1: (0, 5, 0), 3: (0, -5, 0), 4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1: (-2, 6, 0), 3: (-2, -6, 0), 4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.4: (-5, 0, 0), 2.0: (0, 0, 0), 4: (0, 0, 0)}},
        **ondule(2, 4.0, debut=3),
    })
    # au sol il rampe : grande ondulation laterale, ailes entrouvertes qui l'equilibrent
    def ramper(T, amp):
        return a(T, True, {
            **{k: {'rot': add(v, (0, 22, 8) if k.endswith('1') else (0, 0, 0))} for k, v in PLI.items()},
            'corps': {'rot': {0: (0, -amp * 0.4, 0), T / 2: (0, amp * 0.4, 0), T: (0, -amp * 0.4, 0)},
                      'pos': {0: (0, 0, 0), T / 4: (0, -1.5, 0), T / 2: (0, 0, 0), T * 0.75: (0, -1.5, 0), T: (0, 0, 0)}},
            'cou1': {'rot': {0: (0, amp * 0.3, 0), T / 2: (0, -amp * 0.3, 0), T: (0, amp * 0.3, 0)}},
            **ondule(amp, T),
        })
    A['walk'] = ramper(2.0, 12)
    A['run'] = ramper(1.0, 16)
    vol = {'cou1': {'rot': (-38, 0, 0)}, 'cou2': {'rot': (-8, 0, 0)}, 'tete': {'rot': (40, 0, 0)},
           'queue1': {'rot': (-30, 0, 0)}, 'queue2': {'rot': (-25, 0, 0)}, 'queue3': {'rot': (-15, 0, 0)},
           'queue4': {'rot': (30, 0, 0)}, 'queue5': {'rot': (32, 0, 0)}}
    A['fly'] = a(1.4, True, {
        **vol, **battement(1.4, 34),
        'corps': {'pos': {0: (0, 0, 0), 0.4: (0, -4, 0), 1.0: (0, 3, 0), 1.4: (0, 0, 0)}},
        **ondule(4, 1.4, base=(0, 0, 0), debut=5),
    })
    A['glide'] = a(3.0, True, {
        **vol,
        'ailA1': {'rot': {0: (0, 0, 6), 1.5: (0, 0, 2), 3: (0, 0, 6)}}, 'ailA2': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 0), 3: (0, 0, -3)}},
        'ailB1': {'rot': {0: (0, 0, 2), 1.5: (0, 0, 6), 3: (0, 0, 2)}}, 'ailB2': {'rot': {0: (0, 0, 0), 1.5: (0, 0, -3), 3: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 3), 3: (0, 0, -3)}},
        **ondule(3, 3.0, debut=5),
    })
    A['hover'] = a(1.0, True, {
        **battement(1.0, 40),
        'corps': {'rot': (24, 0, 0), 'pos': {0: (0, 0, 0), 0.3: (0, -3, 0), 0.7: (0, 2, 0), 1.0: (0, 0, 0)}},
        'cou1': {'rot': (-24, 0, 0)}, 'tete': {'rot': (20, 0, 0)},
        **ondule(5, 2.0, base=(-4, 0, 0), debut=3),
    })
    # couche : enroule sur lui-meme
    A['sit'] = a(4.0, True, {
        **pli,
        'corps': {'pos': (0, -18, 0), 'rot': (-6, 0, 0)},
        'cou1': {'rot': (-20, 0, 0)}, 'cou2': {'rot': (-4, -16, 0)}, 'tete': {'rot': {0: (24, -18, 0), 2: (22, -22, 0), 4: (24, -18, 0)}},
        'queue1': {'rot': (-30, 0, 0)}, 'queue2': {'rot': (-25, 0, 0)}, 'queue3': {'rot': (-15, -10, 0)}, 'queue4': {'rot': (30, -30, 0)},
        'queue5': {'rot': (32, -30, 0)}, **{n: {'rot': (0, -32, 0)} for n in QUEUE[5:]},
    })
    A['death'] = a(3.0, 'hold', {
        **{k: {'rot': {0: v, 3: add(v, (0, 0, -30))}} for k, v in PLI.items()},
        'corps': {'pos': {0: (0, 0, 0), 3: (0, -34, 0)}, 'rot': {0: (0, 0, 0), 3: (0, 0, 70)}},
        'cou1': {'rot': {0: (0, 0, 0), 3: (-40, 20, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 3: (20, 20, 10)}},
        'machoire': {'rot': {0: (0, 0, 0), 1: (-40, 0, 0), 3: (-20, 0, 0)}},
    })
    # actions (sans pistes d'ailes, pour marcher aussi en vol)
    A['attack'] = a(1.1, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.5: (-24, 0, 0), 1.1: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 0.3: (8, 0, 0), 0.5: (-10, 0, 0), 1.1: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.5: (6, 0, 0), 1.1: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-40, 0, 0), 0.5: (4, 0, 0), 1.1: (0, 0, 0)}},
    })
    A['breath'] = a(3.0, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.8: (16, 0, 0), 1.0: (-14, 0, 0), 2.7: (-14, 0, 0), 3.0: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 1.0: (-6, 0, 0), 1.6: (-6, -8, 0), 2.2: (-6, 8, 0), 2.7: (-6, 0, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (-14, 0, 0), 1.0: (6, 0, 0), 2.7: (6, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (-6, 0, 0), 1.0: (-42, 0, 0), 2.7: (-42, 0, 0), 3.0: (0, 0, 0)}},
    })
    A['buffet'] = a(1.5, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 0.7: (-6, 0, 0), 1.5: (0, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 0.4: (0, 24, 0), 0.7 + i * 0.03: (0, -34, 0), 1.5: (0, 0, 0)}} for i, n in enumerate(QUEUE[3:])},
    })
    A['roar'] = a(2.2, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.8: (14, 0, 0), 2.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-24, 0, 0), 1.0: (-24, 8, 0), 1.5: (-24, -8, 0), 1.8: (-24, 0, 0), 2.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-48, 0, 0), 1.8: (-48, 0, 0), 2.2: (0, 0, 0)}},
    })
    A['flap'] = a(1.0, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.6: (6, 0, 0), 1.0: (0, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 0.3: (20, 0, 0), 0.6: (-10, 0, 0), 1.0: (0, 0, 0)}} for n in QUEUE[4:]},
    })
    return A
