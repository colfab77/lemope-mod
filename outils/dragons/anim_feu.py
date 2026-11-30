"""Animations du Dragon de Feu (format GeckoLib). Au sol il marche sur ses poignets, ailes repliees.

Angles dans le sens direct (comme le modele), ecrits pour le cote gauche ; le droit est le miroir.
"""
import commun  # noqa: F401
from anims import anim, sway

SIDED = ('aile1', 'aile2', 'aile3', 'doigt0', 'doigt1', 'doigt2', 'doigt3', 'cuisse', 'tibia', 'pied', 'orteils')
# ailes repliees : il s'appuie sur ses poignets (trouve par outils/dragons/essai_pli.py)
PLI = {'aile1': (6.0, 3.7, -31.5), 'aile2': (42.5, 13.5, -85.4), 'aile3': (60.1, -11.7, -86.6),
       'doigt0': (0, -87.7, 0), 'doigt1': (0, -52.9, 0), 'doigt2': (0, -20.9, 0), 'doigt3': (0, 0, 0)}
QUEUE = ('queue1', 'queue2', 'queue3', 'queue4', 'queue5')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def add(p, d):
    return tuple(p[i] + d[i] for i in range(3))


def pli(extra=None, sauf=()):
    d = {k: {'rot': v} for k, v in PLI.items() if k not in sauf}
    d.update(extra or {})
    return d


def queue(amp, per, base=(0, 0, 0)):
    return {n: {'rot': {t: add(v, base) for t, v in sway(amp + i * 2.5, per, phase=i % 4).items()}} for i, n in enumerate(QUEUE)}


def build():
    A = {}
    A['idle'] = a(4.0, True, pli({
        'corps': {'pos': {0: (0, 0, 0), 2: (0, -0.8, 0), 4: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 2: (-1.2, 0, 0), 4: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 2: (3, 0, 0), 4: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 1: (0, 4, 0), 2: (-2, 0, 0), 3: (0, -4, 0), 4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1: (-2, 6, 0), 2: (0, 0, 0), 3: (-2, -6, 0), 4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.4: (-6, 0, 0), 2.0: (0, 0, 0), 4: (0, 0, 0)}},
        'aile1': {'rot': {0: PLI['aile1'], 2: add(PLI['aile1'], (0, 0, 2)), 4: PLI['aile1']}},
        **queue(3, 4.0),
    }))
    # marche lourde a quatre appuis (poignets + pattes), en diagonale
    def marche(T, amp):
        h = T / 2
        return a(T, True, pli({
            'corps': {'pos': {0: (0, 0, 0), h / 2: (0, -2, 0), h: (0, 0, 0), h * 1.5: (0, -2, 0), T: (0, 0, 0)},
                      'rot': {0: (0, -3, -2), h: (0, 3, 2), T: (0, -3, -2)}},
            'aile1': {'rot': {0: add(PLI['aile1'], (amp, 0, 0)), h: add(PLI['aile1'], (-amp, 0, 4)), T: add(PLI['aile1'], (amp, 0, 0))},
                      'rot_r': {0: add(PLI['aile1'], (-amp, 0, 4)), h: add(PLI['aile1'], (amp, 0, 0)), T: add(PLI['aile1'], (-amp, 0, 4))}},
            'aile2': {'rot': {0: PLI['aile2'], h / 2: add(PLI['aile2'], (0, 0, 14)), h: PLI['aile2'], T: PLI['aile2']},
                      'rot_r': {0: PLI['aile2'], h: PLI['aile2'], h * 1.5: add(PLI['aile2'], (0, 0, 14)), T: PLI['aile2']}},
            'cuisse': {'rot': {0: (-amp, 0, 0), h: (amp, 0, 0), T: (-amp, 0, 0)}, 'rot_r': {0: (amp, 0, 0), h: (-amp, 0, 0), T: (amp, 0, 0)}},
            'tibia': {'rot': {0: (0, 0, 0), h * 1.5: (-amp, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), h / 2: (-amp, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}},
            'pied': {'rot': {0: (amp * 0.5, 0, 0), h: (-amp * 0.5, 0, 0), T: (amp * 0.5, 0, 0)},
                     'rot_r': {0: (-amp * 0.5, 0, 0), h: (amp * 0.5, 0, 0), T: (-amp * 0.5, 0, 0)}},
            'cou1': {'rot': {0: (0, 0, 0), h / 2: (3, 0, 0), h: (0, 0, 0), h * 1.5: (3, 0, 0), T: (0, 0, 0)}},
            'cou2': {'rot': {0: (0, 3, 0), h: (0, -3, 0), T: (0, 3, 0)}},
            'tete': {'rot': {0: (-2, -3, 0), h: (-2, 3, 0), T: (-2, -3, 0)}},
            **queue(5, T),
        }))
    A['walk'] = marche(2.2, 16)
    A['run'] = marche(1.2, 26)
    # vol : grands battements, pattes repliees, cou tendu vers l'avant
    vol_corps = {'cou1': {'rot': (-34, 0, 0)}, 'cou2': {'rot': (-8, 0, 0)}, 'cou3': {'rot': (4, 0, 0)}, 'tete': {'rot': (36, 0, 0)},
                 'cuisse': {'rot': (-62, 0, 0)}, 'tibia': {'rot': (60, 0, 0)}, 'pied': {'rot': (-30, 0, 0)}, 'orteils': {'rot': (40, 0, 0)}}
    A['fly'] = a(1.8, True, {
        **vol_corps,
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, -5, 0), 1.3: (0, 4, 0), 1.8: (0, 0, 0)}, 'rot': {0: (2, 0, 0), 0.9: (-2, 0, 0), 1.8: (2, 0, 0)}},
        'aile1': {'rot': {0: (0, 0, 30), 0.8: (0, 6, -38), 1.8: (0, 0, 30)}},
        'aile2': {'rot': {0: (0, 0, 6), 0.3: (0, -4, 18), 1.0: (0, 6, -14), 1.8: (0, 0, 6)}},
        'aile3': {'rot': {0: (0, 0, 0), 0.5: (0, -6, 20), 1.2: (0, 8, -14), 1.8: (0, 0, 0)}},
        'doigt0': {'rot': {0: (0, -4, 0), 1.0: (0, 4, 0), 1.8: (0, -4, 0)}},
        'tete': {'rot': {0: (38, 0, 0), 0.9: (33, 0, 0), 1.8: (38, 0, 0)}},
        'queue1': {'rot': {0: (-12, 0, 0), 0.9: (-9, 0, 0), 1.8: (-12, 0, 0)}},
        'queue2': {'rot': {0: (-6, -6, 0), 0.9: (-4, 6, 0), 1.8: (-6, -6, 0)}},
        'queue3': {'rot': {0: (4, -8, 0), 0.9: (2, 8, 0), 1.8: (4, -8, 0)}},
        'queue4': {'rot': {0: (8, -8, 0), 0.9: (6, 8, 0), 1.8: (8, -8, 0)}},
        'queue5': {'rot': {0: (8, -6, 0), 0.9: (6, 6, 0), 1.8: (8, -6, 0)}},
    })
    # plane : ailes grandes ouvertes, a peine un frisson
    A['glide'] = a(3.0, True, {
        **vol_corps,
        'corps': {'pos': {0: (0, 0, 0), 1.5: (0, -2, 0), 3: (0, 0, 0)}, 'rot': {0: (0, 0, -3), 1.5: (0, 0, 3), 3: (0, 0, -3)}},
        'aile1': {'rot': {0: (0, 0, 8), 1.5: (0, 0, 4), 3: (0, 0, 8)}},
        'aile2': {'rot': {0: (0, 0, -4), 1.5: (0, 0, -1), 3: (0, 0, -4)}},
        'aile3': {'rot': {0: (0, 0, -3), 1.5: (0, 0, 2), 3: (0, 0, -3)}},
        **{n: {'rot': {0: (2, -4, 0), 1.5: (2, 4, 0), 3: (2, -4, 0)}} for n in QUEUE[1:]},
    })
    # vol sur place : corps dresse, battements amples vers l'avant
    A['hover'] = a(1.4, True, {
        'corps': {'rot': (34, 0, 0), 'pos': {0: (0, 0, 0), 0.4: (0, -4, 0), 1.0: (0, 3, 0), 1.4: (0, 0, 0)}},
        'cou1': {'rot': (-34, 0, 0)}, 'cou2': {'rot': (-8, 0, 0)}, 'tete': {'rot': (30, 0, 0)},
        'aile1': {'rot': {0: (-20, 10, 34), 0.7: (20, -10, -34), 1.4: (-20, 10, 34)}},
        'aile2': {'rot': {0: (0, 0, 6), 0.3: (0, 0, 24), 0.9: (0, 0, -22), 1.4: (0, 0, 6)}},
        'aile3': {'rot': {0: (0, 0, 0), 0.4: (0, 0, 26), 1.0: (0, 0, -24), 1.4: (0, 0, 0)}},
        'cuisse': {'rot': (10, 0, 0)}, 'tibia': {'rot': (20, 0, 0)}, 'pied': {'rot': (10, 0, 0)}, 'orteils': {'rot': (30, 0, 0)},
        'queue1': {'rot': (-16, 0, 0)}, **{n: {'rot': {0: (-6, 6, 0), 0.7: (-6, -6, 0), 1.4: (-6, 6, 0)}} for n in QUEUE[1:]},
    })
    # morsure
    A['attack'] = a(1.1, False, ({
        'cou1': {'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.5: (-24, 0, 0), 1.1: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 0.3: (8, 0, 0), 0.5: (-10, 0, 0), 1.1: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.5: (6, 0, 0), 1.1: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-40, 0, 0), 0.5: (4, 0, 0), 0.7: (-6, 0, 0), 1.1: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, 0, -6), 1.1: (0, 0, 0)}},
    }))
    # frappe d'ailes : il se cabre et rabat ses deux ailes devant lui (impact 0,7 s)
    A['buffet'] = a(1.5, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.45: (26, 0, 0), 0.7: (8, 0, 0), 1.5: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.45: (0, 6, 0), 0.7: (0, 0, 0)}},
        'aile1': {'rot': {0: PLI['aile1'], 0.45: (0, -25, 38), 0.7: (0, 50, 4), 1.1: (0, 50, 4), 1.5: PLI['aile1']}},
        'aile2': {'rot': {0: PLI['aile2'], 0.45: (0, 0, 0), 0.7: (0, 10, 0), 1.1: (0, 10, 0), 1.5: PLI['aile2']}},
        'aile3': {'rot': {0: PLI['aile3'], 0.45: (0, 0, 0), 0.7: (0, 16, 0), 1.1: (0, 16, 0), 1.5: PLI['aile3']}},
        **{k: {'rot': {0: PLI[k], 0.45: (0, 0, 0), 1.1: (0, 0, 0), 1.5: PLI[k]}} for k in ('doigt0', 'doigt1', 'doigt2')},
        'cuisse': {'rot': {0: (0, 0, 0), 0.45: (-24, 0, 0), 0.7: (-8, 0, 0), 1.5: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.45: (10, 0, 0), 1.5: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 0.45: (-16, 0, 0), 0.7: (-24, 0, 0), 1.5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.45: (10, 0, 0), 0.7: (24, 0, 0), 1.5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-36, 0, 0), 1.1: (-30, 0, 0), 1.5: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.45: (-14, 0, 0), 1.5: (0, 0, 0)}},
    })
    # souffle de feu : il se gonfle (0,8 s) puis crache en balayant (jusqu'a 3 s)
    A['breath'] = a(3.0, False, ({
        'corps': {'rot': {0: (0, 0, 0), 0.8: (-8, 0, 0), 1.0: (3, 0, 0), 2.7: (3, 0, 0), 3.0: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 0.8: (16, 0, 0), 1.0: (-14, 0, 0), 2.7: (-14, 0, 0), 3.0: (0, 0, 0)}},
        'cou2': {'rot': {0: (0, 0, 0), 0.8: (10, 0, 0), 1.0: (-6, 0, 0), 1.6: (-6, -8, 0), 2.2: (-6, 8, 0), 2.7: (-6, 0, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (-14, 0, 0), 1.0: (6, 0, 0), 2.7: (6, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.8: (-6, 0, 0), 1.0: (-42, 0, 0), 2.7: (-42, 0, 0), 3.0: (0, 0, 0)}},
    }))
    # rugissement : tete dressee, ailes a moitie ouvertes
    A['roar'] = a(2.2, False, ({
        'corps': {'rot': {0: (0, 0, 0), 0.5: (-12, 0, 0), 1.8: (-12, 0, 0), 2.2: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.8: (14, 0, 0), 2.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-24, 0, 0), 1.0: (-24, 8, 0), 1.5: (-24, -8, 0), 1.8: (-24, 0, 0), 2.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-48, 0, 0), 1.8: (-48, 0, 0), 2.2: (0, 0, 0)}},
    }))
    # couche : ventre au sol, cou enroule, queue posee
    A['sit'] = a(4.0, True, pli({
        'corps': {'pos': {0: (0, -14, 0), 2: (0, -15, 0), 4: (0, -14, 0)}, 'rot': (4, 0, 0)},
        'aile1': {'rot': add(PLI['aile1'], (0, 0, 10))}, 'aile2': {'rot': add(PLI['aile2'], (0, 0, 10))},
        'cuisse': {'rot': (30, 0, -4)}, 'tibia': {'rot': (-38, 0, 0)}, 'pied': {'rot': (10, 0, 0)},
        'cou1': {'rot': (-22, 0, 0)}, 'cou2': {'rot': (-4, -10, 0)}, 'cou3': {'rot': (2, -12, 0)},
        'tete': {'rot': {0: (18, -8, 0), 2: (16, -10, 0), 4: (18, -8, 0)}},
        'queue1': {'rot': (14, -6, 0)}, 'queue2': {'rot': (6, -18, 0)}, 'queue3': {'rot': (2, -22, 0)}, 'queue4': {'rot': (0, -24, 0)}, 'queue5': {'rot': (-2, -20, 0)},
    }))
    # grand battement en vol (pluie de braises)
    A['flap'] = a(1.0, False, {
        'aile1': {'rot': {0: (0, 0, 10), 0.35: (0, -10, 50), 0.6: (0, 10, -50), 1.0: (0, 0, 10)}},
        'aile2': {'rot': {0: (0, 0, 0), 0.35: (0, 0, 20), 0.6: (0, 0, -20), 1.0: (0, 0, 0)}},
        'aile3': {'rot': {0: (0, 0, 0), 0.4: (0, 0, 24), 0.7: (0, 0, -24), 1.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (-30, 0, 0), 0.8: (0, 0, 0)}},
    })
    A['death'] = a(3.0, 'hold', pli({
        'corps': {'pos': {0: (0, 0, 0), 1.0: (0, -18, 0), 3.0: (0, -30, 0)}, 'rot': {0: (0, 0, 0), 1.0: (-10, 0, 0), 3.0: (0, 0, 30)}},
        'cuisse': {'rot': {0: (0, 0, 0), 3.0: (-40, 0, -10)}}, 'tibia': {'rot': {0: (0, 0, 0), 3.0: (90, 0, 0)}},
        'aile1': {'rot': {0: PLI['aile1'], 3.0: add(PLI['aile1'], (0, 0, 40))}},
        'cou1': {'rot': {0: (0, 0, 0), 1.0: (20, 0, 0), 3.0: (-40, 0, 0)}}, 'cou2': {'rot': {0: (0, 0, 0), 3.0: (-10, 20, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.0: (-30, 0, 0), 3.0: (20, 20, 10)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.0: (-46, 0, 0), 3.0: (-20, 0, 0)}},
    }))
    return A
