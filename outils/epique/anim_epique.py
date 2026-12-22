"""Animations des grandes betes epiques (format GeckoLib, conventions de dragon_royal/fennecs : anims.py).
Le Polar Puffle a deux jeux d'ailes : 'pliee' (au sol) et 'aile' (vol) ; l'echelle cache l'un ou l'autre."""
import math
from anims import anim

COTES = ('aile', 'aile2', 'aile3', 'pliee', 'patte', 'cuisse', 'tibia', 'pied', 'oeil', 'voile', 'epaule', 'avpatte', 'main', 'oreille', 'bras', 'avbras') + tuple('doigt%d%s' % (k, p) for k in range(1, 6) for p in 'abc')


def a(L, boucle, os_, echelle=None, e=1.0):
    os_ = {k: dict(v) for k, v in os_.items()}
    for v in os_.values():                                        # les positions suivent l'agrandissement du modele
        for c in ('pos', 'pos_r'):
            if c in v:
                k = v[c] if isinstance(v[c], dict) else {0: v[c]}
                v[c] = {t: tuple(x * e for x in p) for t, p in k.items()}
    d = anim(L, boucle, os_, COTES)
    for nom, s in (echelle or {}).items():
        for n in ((nom + '_l', nom + '_r') if nom in COTES else (nom,)):
            d['bones'].setdefault(n, {})['scale'] = {'0.00': {'vector': [s, s, s]}}
    return d


def onde(L, moy, amp, dephase=0.0, n=8, cycles=1):
    """Mouvement sinusoidal : moy et amp sont des triplets (rx, ry, rz)."""
    return {round(L * i / n, 3): tuple(m + x * math.sin(2 * math.pi * (cycles * i / n - dephase)) for m, x in zip(moy, amp)) for i in range(n + 1)}


SOL = {'aile': 0.001, 'pliee': 1.0}
VOL = {'aile': 1.0, 'pliee': 0.001}


def puffle(e):
    A = {}
    A['idle'] = a(5.0, True, {
        'corps': {'rot': onde(5, (0, 0, 0), (1.2, 0, 0))},
        'cou': {'rot': {0: (0, 0, 0), 1.2: (-4, 10, 0), 2.2: (-4, 10, 0), 3.0: (4, -12, 0), 4.2: (4, -12, 0), 5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (4, 14, 0), 2.2: (4, 14, 4), 3.0: (-4, -14, 0), 4.2: (-4, -14, -4), 5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 2.3: (0, 0, 0), 2.45: (-10, 0, 0), 2.6: (0, 0, 0), 2.75: (-10, 0, 0), 2.9: (0, 0, 0), 5: (0, 0, 0)}},
        'pliee': {'rot': {0: (0, 0, 0), 3.4: (0, 0, 0), 3.6: (0, 0, 12), 3.9: (0, 0, 2), 4.1: (0, 0, 10), 4.4: (0, 0, 0), 5: (0, 0, 0)}},
        'queue': {'rot': onde(5, (0, 0, 0), (3, 4, 0))},
    }, SOL, e)
    A['walk'] = a(1.1, True, {
        'corps': {'rot': onde(1.1, (0, 0, 0), (0, 0, 4)), 'pos': onde(1.1, (0, 0.3, 0), (0, 0.4, 0), cycles=2, n=12)},
        'cou': {'rot': onde(1.1, (0, 0, 0), (6, 0, -3), cycles=2, n=12)},
        'tete': {'rot': onde(1.1, (0, 0, 0), (-6, 0, 0), cycles=2, n=12)},
        'patte': {'rot': onde(1.1, (0, 0, 0), (26, 0, 0)), 'rot_r': onde(1.1, (0, 0, 0), (-26, 0, 0))},
        'queue': {'rot': onde(1.1, (0, 0, 0), (0, 8, 0))},
    }, SOL, e)
    vol = {'patte': {'rot': (-78, 0, 0), 'pos': (0, 2, 2)}}
    A['vol'] = a(1.5, True, dict(vol, **{
        'corps': {'rot': onde(1.5, (-14, 0, 0), (2, 0, 0)), 'pos': onde(1.5, (0, 0, 0), (0, -1.6, 0))},
        'cou': {'rot': onde(1.5, (34, 0, 0), (-3, 0, 0))}, 'tete': {'rot': onde(1.5, (-18, 0, 0), (2, 0, 0))},
        'aile': {'rot': onde(1.5, (0, 0, 6), (6, 0, 34))}, 'aile2': {'rot': onde(1.5, (0, 0, 0), (0, 0, 22), 0.14)},
        'aile3': {'rot': onde(1.5, (0, 0, -4), (0, 0, 26), 0.24)}, 'queue': {'rot': onde(1.5, (6, 0, 0), (6, 0, 0), 0.3)},
    }), VOL, e)
    A['swim'] = a(3.0, True, {
        'corps': {'rot': onde(3, (0, 0, 0), (2, 0, 3)), 'pos': onde(3, (0, -7, 0), (0, 0.6, 0))},
        'patte': {'rot': onde(3, (-30, 0, 0), (26, 0, 0), cycles=2, n=12), 'rot_r': onde(3, (-30, 0, 0), (-26, 0, 0), cycles=2, n=12), 'pos': (0, -6, 0)},
        'cou': {'rot': onde(3, (0, 0, 0), (3, 4, 0))},
    }, SOL, e)
    A['sneak'] = a(4.0, True, {                                      # sommeil : couche, tete posee dans les plumes du dos
        'corps': {'rot': (6, 0, 0), 'pos': onde(4, (0, -7.6, 0), (0, 0.25, 0))},
        'patte': {'rot': (0, 0, 0), 'pos': (0, -0.2, 0)},
        'cou': {'rot': onde(4, (24, 40, 0), (1.5, 0, 0))}, 'tete': {'rot': (-34, 60, 0)},
    }, SOL, e)
    A['attack'] = a(0.7, False, {
        'cou': {'rot': {0: (0, 0, 0), 0.2: (24, 0, 0), 0.38: (-46, 0, 0), 0.7: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (-18, 0, 0), 0.38: (24, 0, 0), 0.7: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.2: (-32, 0, 0), 0.4: (0, 0, 0), 0.7: (0, 0, 0)}},
    }, None, e)
    mange = {
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-34, 0, 0), 0.6: (0, 0, 0), 1.1: (-8, 0, 0), 1.3: (0, 0, 0), 1.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 0), 0.9: (34, 0, 0), 1.3: (34, 0, 0), 1.6: (0, 0, 0)}}}
    A['mange_sol'] = a(1.6, False, dict(mange, cou={'rot': {0: (0, 0, 0), 0.3: (-52, 0, 0), 0.9: (10, 0, 0), 1.6: (0, 0, 0)}}), None, e)
    A['mange_air'] = a(1.6, False, dict(mange), None, e)
    A['death'] = a(1.4, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.8: (6, 0, 82), 1.4: (6, 0, 82)}, 'pos': {0: (0, 0, 0), 0.8: (0, -7, 0), 1.4: (0, -7, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.4: (-24, 0, 0)}}, 'machoire': {'rot': {0: (0, 0, 0), 1.4: (-20, 0, 0)}},
        'patte': {'rot': {0: (0, 0, 0), 0.8: (0, 0, 60), 1.4: (0, 0, 60)}, 'rot_r': {0: (0, 0, 0), 0.8: (0, 0, -80), 1.4: (0, 0, -80)}},
    }, SOL, e)
    return A


def escargot(e):
    A = {}
    A['idle'] = a(5.0, True, {
        'cou': {'rot': onde(5, (0, 0, 0), (3, 4, 0))}, 'tete': {'rot': onde(5, (0, 0, 0), (2, 6, 2), 0.2)},
        'oeil': {'rot': onde(5, (0, 0, 0), (8, 0, 6), cycles=2, n=16), 'rot_r': onde(5, (0, 0, 0), (-8, 0, 6), 0.2, cycles=2, n=16)},
        'coquille': {'rot': onde(5, (0, 0, 0), (1, 0, 0)), 'pos': onde(5, (0, 0, 0), (0, 0.25, 0))},
        'voile': {'rot': onde(5, (0, 0, 0), (0, 0, 7), cycles=2, n=16)}, 'queue': {'rot': onde(5, (0, 0, 0), (0, 6, 0))},
    }, None, e)
    A['walk'] = a(2.4, True, {                                       # le corps avance en vague, la coquille balance
        'corps': {'pos': onde(2.4, (0, 0, 0), (0, 0.3, 0.9))},
        'cou': {'rot': onde(2.4, (4, 0, 0), (6, 0, 0)), 'pos': onde(2.4, (0, 0, -0.6), (0, 0, -1.4))},
        'tete': {'rot': onde(2.4, (-4, 0, 0), (-5, 0, 0), 0.1)},
        'coquille': {'rot': onde(2.4, (0, 0, 0), (2.4, 0, 2.2), 0.2)},
        'queue': {'rot': onde(2.4, (0, 0, 0), (3, 5, 0), 0.4), 'pos': onde(2.4, (0, 0, 0), (0, 0, 1.2), 0.5)},
        'voile': {'rot': onde(2.4, (0, 0, 0), (0, 0, 12), cycles=2, n=16)},
        'oeil': {'rot': onde(2.4, (6, 0, 0), (6, 0, 4), 0.2), 'rot_r': onde(2.4, (6, 0, 0), (6, 0, -4), 0.35)},
    }, None, e)
    A['swim'] = A['walk']
    A['sneak'] = a(3.0, True, {                                      # rentre dans sa coquille
        'cou': {'pos': (0, 2, 13)}, 'queue': {'pos': (0, 1, -10)}, 'coquille': {'pos': onde(3, (0, -3, 0), (0, 0.15, 0))},
        'voile': {'rot': (0, 0, -20)},
    }, {'cou': 0.2, 'queue': 0.35}, e)
    A['chaud'] = a(1.6, True, {
        'cou': {'rot': onde(1.6, (-6, 0, 0), (5, 0, 8), cycles=2, n=16)}, 'tete': {'rot': onde(1.6, (0, 0, 0), (0, 0, 10), 0.2, cycles=2, n=16)},
        'oeil': {'rot': onde(1.6, (0, 0, 0), (0, 0, 14), cycles=2, n=16)}, 'coquille': {'rot': onde(1.6, (0, 0, 0), (0, 0, 4), cycles=2, n=16)},
        'voile': {'rot': onde(1.6, (0, 0, 10), (0, 0, 14), cycles=2, n=16)},
    }, None, e)
    A['death'] = a(1.6, 'hold', {
        'cou': {'rot': {0: (0, 0, 0), 0.8: (-26, 0, 0), 1.6: (-30, 0, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 0.8: (6, 0, 14), 1.6: (8, 0, 16)}},
        'oeil': {'rot': {0: (0, 0, 0), 1.6: (-60, 0, 20)}},
        'coquille': {'rot': {0: (0, 0, 0), 0.9: (0, 0, 0), 1.6: (0, 0, 16)}, 'pos': {0: (0, 0, 0), 1.6: (0, -3, 0)}},
        'voile': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 36)}},
    }, None, e)
    return A


def phenix(e):
    def vol(L, amp, haut):
        os_ = {
            'root': {'pos': onde(L, (0, -34, 0), (0, -haut, 0))},
            'corps': {'rot': onde(L, (0, 0, 0), (1.5, 0, 0))},
            'cou': {'rot': onde(L, (10, 0, 0), (-3, 0, 0))}, 'cou2': {'rot': onde(L, (0, 0, 0), (3, 0, 0), 0.1)}, 'tete': {'rot': onde(L, (-6, 0, 0), (-2, 0, 0), 0.1)},
            'aile': {'rot': onde(L, (0, 0, 8), (4, 0, amp))}, 'aile2': {'rot': onde(L, (0, 0, -3), (0, 0, amp * 0.6), 0.13)},
            'aile3': {'rot': onde(L, (0, 0, -8), (0, 0, amp * 0.75), 0.23)},
            'cuisse': {'rot': (-70, 0, 0)}, 'tibia': {'rot': (-14, 0, 0)}, 'pied': {'rot': (-60, 0, 0)}}
        for g, d in (('l', 0.0), ('c', 0.08), ('r', 0.16)):
            for t, m in ((1, 6), (2, 5), (3, -7), (4, -9)):
                os_['traine%d_%s' % (t, g)] = {'rot': onde(L, (m, 0, 0), (3 + 1.6 * t, 2 + t, 0), 0.12 * t + d)}
        return a(L, True, os_, None, e)
    A = {'vol': vol(4.0, 24, 1.6), 'surplace': vol(2.4, 34, 2.4)}
    A['death'] = a(3.0, 'hold', {
        'root': {'pos': (0, -34, 0)}, 'corps': {'rot': {0: (0, 0, 0), 3: (-30, 0, 25)}}, 'cou': {'rot': {0: (10, 0, 0), 3: (-40, 0, 0)}},
        'aile': {'rot': {0: (0, 0, 8), 3: (0, 0, 60)}}, 'cuisse': {'rot': (-70, 0, 0)}}, None, e)
    return A
