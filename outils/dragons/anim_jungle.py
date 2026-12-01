"""Animations du Dragon de la Jungle (quadrupede) : repos, marche, course bondissante, saut, escalade, couche, actions."""
import commun  # noqa: F401
from anims import anim, sway

from jungle import COTES, REPLI_COTES

FLANCS = tuple('flanc%d' % j for j in range(len(COTES)))
SIDED = ('bras', 'avbras', 'main', 'cuisse', 'tibia', 'pied') + FLANCS
QUEUE = ('queue1', 'queue2', 'queue3', 'queue4', 'queue5', 'queue6')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def queue(amp, per, base=(0, 0, 0), axe=1):
    out = {}
    for i, n in enumerate(QUEUE):
        k = sway(amp + i * 2, per, axis=axe, phase=i % 4)
        out[n] = {'rot': {t: tuple(v[j] + base[j] for j in range(3)) for t, v in k.items()}}
    return out


def pas(T, amp, coude):
    """Marche en diagonale : avant gauche avec arriere droit."""
    h = T / 2
    def jambe(a0, a1):
        return {0: (a0, 0, 0), h: (a1, 0, 0), T: (a0, 0, 0)}
    return {
        'bras': {'rot': jambe(amp, -amp), 'rot_r': jambe(-amp, amp)},
        'avbras': {'rot': {0: (0, 0, 0), h * 1.5: (-coude, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), h / 2: (-coude, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}},
        'main': {'rot': jambe(-amp * 0.4, amp * 0.4), 'rot_r': jambe(amp * 0.4, -amp * 0.4)},
        'cuisse': {'rot': jambe(-amp, amp), 'rot_r': jambe(amp, -amp)},
        'tibia': {'rot': {0: (0, 0, 0), h / 2: (coude, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), h * 1.5: (coude, 0, 0), T: (0, 0, 0)}},
        'pied': {'rot': jambe(amp * 0.4, -amp * 0.4), 'rot_r': jambe(-amp * 0.4, amp * 0.4)},
    }


def build():
    A = {}
    A['idle'] = a(4.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 2: (0, -0.4, 0), 4: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 2: (2, 0, 0), 4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1: (0, 10, 4), 1.6: (0, 10, 4), 2.4: (0, -8, -3), 3.2: (0, -8, -3), 4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 2.8: (-4, 0, 0), 3.2: (0, 0, 0), 4: (0, 0, 0)}},
        **queue(4, 4.0),
    })
    A['walk'] = a(1.2, True, {
        **pas(1.2, 22, 26),
        'corps': {'rot': {0: (0, -3, -2), 0.6: (0, 3, 2), 1.2: (0, -3, -2)}},
        'cou1': {'rot': {0: (0, 3, 0), 0.6: (0, -3, 0), 1.2: (0, 3, 0)}},
        **queue(7, 1.2),
    })
    # course : galop bondissant, dos qui ondule
    T = 0.6
    A['run'] = a(T, True, {
        'corps': {'pos': {0: (0, 0, 0), T / 4: (0, 3, 0), T / 2: (0, 0, 0), T * 0.75: (0, -1, 0), T: (0, 0, 0)},
                  'rot': {0: (-6, 0, 0), T / 2: (6, 0, 0), T: (-6, 0, 0)}},
        'bras': {'rot': {0: (40, 0, 0), T / 2: (-40, 0, 0), T: (40, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), T * 0.75: (-40, 0, 0), T: (0, 0, 0)}},
        'cuisse': {'rot': {0: (-40, 0, 0), T / 2: (40, 0, 0), T: (-40, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), T / 4: (40, 0, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}},
        'cou1': {'rot': {0: (-8, 0, 0), T / 2: (-2, 0, 0), T: (-8, 0, 0)}},
        'tete': {'rot': {0: (8, 0, 0), T / 2: (2, 0, 0), T: (8, 0, 0)}},
        **queue(4, T, base=(-6, 0, 0), axe=0),
    })
    # cabre (avant le bond) : dresse sur les pattes arriere qui se plient pour pousser, pattes avant levees
    A['cabre'] = a(0.3, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.3: (42, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, 2, 3)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (-70, 0, -10)}}, 'avbras': {'rot': {0: (0, 0, 0), 0.3: (70, 0, 0)}},
        'main': {'rot': {0: (0, 0, 0), 0.3: (20, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.3: (-70, 0, 6)}}, 'tibia': {'rot': {0: (0, 0, 0), 0.3: (55, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), 0.3: (-27, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (-24, 0, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 0.3: (-14, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 0.3: (-30 if i == 0 else -5, 0, 0)}} for i, n in enumerate(QUEUE)},
    })
    # saut (en l'air) : toujours cabre, pattes arriere tendues apres la poussee, pattes avant qui griffent l'air
    A['jump'] = a(0.8, True, {
        'corps': {'rot': (30, 0, 0)},
        'bras': {'rot': {0: (-80, 0, -12), 0.4: (-55, 0, -12), 0.8: (-80, 0, -12)}}, 'avbras': {'rot': {0: (50, 0, 0), 0.4: (20, 0, 0), 0.8: (50, 0, 0)}},
        'main': {'rot': (10, 0, 0)},
        'cuisse': {'rot': (-5, 0, 6)}, 'tibia': {'rot': (-15, 0, 0)}, 'pied': {'rot': (40, 0, 0)},
        'cou1': {'rot': (-18, 0, 0)}, 'tete': {'rot': (-8, 0, 0)},
        **queue(3, 0.8, base=(-14, 0, 0)),
    })
    # escalade : le corps se dresse contre la paroi, les pattes grimpent
    A['climb'] = a(1.0, True, {
        'corps': {'rot': (70, 0, 0), 'pos': (0, 10, -6)},
        'bras': {'rot': {0: (30, 0, 12), 0.5: (-10, 0, 12), 1.0: (30, 0, 12)}, 'rot_r': {0: (-10, 0, 12), 0.5: (30, 0, 12), 1.0: (-10, 0, 12)}},
        'avbras': {'rot': (-20, 0, 0)},
        'cuisse': {'rot': {0: (-10, 0, 10), 0.5: (24, 0, 10), 1.0: (-10, 0, 10)}, 'rot_r': {0: (24, 0, 10), 0.5: (-10, 0, 10), 1.0: (24, 0, 10)}},
        'tibia': {'rot': (20, 0, 0)},
        'cou1': {'rot': (-40, 0, 0)}, 'tete': {'rot': (-10, 0, 0)},
        **queue(5, 1.0, base=(-12, 0, 0)),
    })
    # descente d'une paroi : tete en bas, comme un lezard, les pattes reculent une a une
    A['climb_down'] = a(1.0, True, {
        'corps': {'rot': (-70, 0, 0), 'pos': (0, 10, 6)},
        'bras': {'rot': {0: (-30, 0, 12), 0.5: (10, 0, 12), 1.0: (-30, 0, 12)}, 'rot_r': {0: (10, 0, 12), 0.5: (-30, 0, 12), 1.0: (10, 0, 12)}},
        'avbras': {'rot': (-20, 0, 0)},
        'cuisse': {'rot': {0: (10, 0, 10), 0.5: (-24, 0, 10), 1.0: (10, 0, 10)}, 'rot_r': {0: (-24, 0, 10), 0.5: (10, 0, 10), 1.0: (-24, 0, 10)}},
        'tibia': {'rot': (20, 0, 0)},
        'cou1': {'rot': (36, 0, 0)}, 'tete': {'rot': (20, 0, 0)},
        **queue(5, 1.0, base=(10, 0, 0)),
    })
    # couche : ventre au sol, queue enroulee en spirale (cameleon)
    A['sit'] = a(4.0, True, {
        'corps': {'pos': (0, -9, 0)},
        'bras': {'rot': (-70, 0, -10)}, 'avbras': {'rot': (80, 0, 0)}, 'main': {'rot': (-10, 0, 0)},
        'cuisse': {'rot': (-70, 0, -12)}, 'tibia': {'rot': (100, 0, 0)}, 'pied': {'rot': (-30, 0, 0)},
        'cou1': {'rot': (-20, 0, 0)}, 'tete': {'rot': {0: (14, -14, 0), 2: (12, -18, 0), 4: (14, -14, 0)}},
        **{n: {'rot': (-14 - i * 6, 0, 0)} for i, n in enumerate(QUEUE)},
    })
    # vol plane : pattes ecartees a plat, cotes deployees (membranes de flanc tendues), queue droite en gouvernail
    T = 2.0
    def flanc(j, deg):
        o = REPLI_COTES - deg
        return {'rot': {0: (0, o, 2), T / 2: (0, o - 3, -3 + j * 0.5), T: (0, o, 2)}}
    A['glide'] = a(T, True, {
        'corps': {'rot': {0: (4, 0, -3), T / 2: (2, 0, 3), T: (4, 0, -3)}},
        'bras': {'rot': (-45, 0, 70)}, 'avbras': {'rot': (0, 0, -6)}, 'main': {'rot': (40, 0, 0)},
        'cuisse': {'rot': (45, 0, 70)}, 'tibia': {'rot': (0, 0, -6)}, 'pied': {'rot': (-40, 0, 0)},
        'cou1': {'rot': (-16, 0, 0)}, 'tete': {'rot': (16, 0, 0)},
        **{n: {'rot': {0: (-2, -3, 0), T / 2: (-2, 3, 0), T: (-2, -3, 0)}} for n in QUEUE},
        **{n: flanc(j, deg) for j, (n, deg) in enumerate(zip(FLANCS, COTES))},
    })
    # pas de vrai vol : en l'air il plane
    A['fly'] = A['hover'] = A['glide']
    A['death'] = a(2.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 2: (0, 0, 80)}, 'pos': {0: (0, 0, 0), 2: (0, -10, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 2: (-20, 20, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 2: (20, 10, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1: (-30, 0, 0), 2: (-16, 0, 0)}},
    })
    # actions : morsure, coup de langue, coup de queue, cri, griffes
    A['attack'] = a(1.1, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.5: (-20, 0, 0), 1.1: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.5: (6, 0, 0), 1.1: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-40, 0, 0), 0.5: (4, 0, 0), 1.1: (0, 0, 0)}},
    })
    A['breath'] = a(1.5, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.5: (-14, 0, 0), 1.2: (-14, 0, 0), 1.5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (6, 0, 0), 1.2: (6, 0, 0), 1.5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-36, 0, 0), 1.2: (-36, 0, 0), 1.5: (0, 0, 0)}},
    })
    A['buffet'] = a(1.5, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.4: (0, 20, 0), 0.7: (0, -30, 0), 1.5: (0, 0, 0)}},
        **{n: {'rot': {0: (0, 0, 0), 0.4: (0, 20, 0), 0.7 + i * 0.03: (0, -40, 0), 1.5: (0, 0, 0)}} for i, n in enumerate(QUEUE)},
    })
    A['roar'] = a(2.2, False, {
        'cou1': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.8: (14, 0, 0), 2.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-20, 0, 0), 1.8: (-20, 0, 0), 2.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-44, 0, 0), 1.8: (-44, 0, 0), 2.2: (0, 0, 0)}},
    })
    A['flap'] = a(1.0, False, {
        'bras': {'rot': {0: (0, 0, 0), 0.3: (-60, 0, -10), 0.5: (30, 0, 0), 1.0: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.3: (-30, 0, 0), 0.5: (0, 0, 0), 1.0: (0, 0, 0)}},
    })
    return A
