"""Animations du loup a corne, du Volf, de l'hippo des sables et de l'abominotouffe (conventions : anims.py)."""
from anim_epique import a, onde


def pas(L, av, ar, plie=1.0, n=8):
    """Marche en diagonale : avant gauche avec arriere droit.  Le membre plie quand il revient vers l'avant."""
    def flex(moy, amp, d):
        return onde(L, (moy, 0, 0), (amp, 0, 0), d, n=n)
    return {
        'epaule': {'rot': flex(0, av, 0), 'rot_r': flex(0, av, 0.5)},
        'avpatte': {'rot': flex(-14 * plie, 16 * plie, 0.42), 'rot_r': flex(-14 * plie, 16 * plie, 0.92)},
        'main': {'rot': flex(8 * plie, 13 * plie, 0.36), 'rot_r': flex(8 * plie, 13 * plie, 0.86)},
        'cuisse': {'rot': flex(0, ar, 0.5), 'rot_r': flex(0, ar, 0)},
        'tibia': {'rot': flex(-6 * plie, 14 * plie, 0.9), 'rot_r': flex(-6 * plie, 14 * plie, 0.4)},
        'pied': {'rot': flex(4 * plie, 14 * plie, 0.3), 'rot_r': flex(4 * plie, 14 * plie, 0.8)},
    }


def morsure(L=0.7):
    return {
        'corps': {'rot': {0: (0, 0, 0), 0.22: (7, 0, 0), 0.38: (-7, 0, 0), L: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.22: (0, 0, 2), 0.38: (0, -1, -5), L: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.22: (18, 0, 0), 0.38: (-20, 0, 0), L: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.22: (10, 0, 0), 0.38: (-8, 0, 0), L: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.24: (-46, 0, 0), 0.4: (-2, 0, 0), L: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.2: (30, 0, 0), 0.5: (30, 0, 0), L: (0, 0, 0)}},
    }


def loup(e):
    A = {}
    A['idle'] = a(6.0, True, {
        'corps': {'rot': onde(6, (0, 0, 0), (0.8, 0, 0), cycles=2, n=16), 'pos': onde(6, (0, 0, 0), (0, 0.2, 0), cycles=2, n=16)},
        'cou': {'rot': {0: (0, 0, 0), 1.4: (3, 14, 0), 2.6: (3, 14, 0), 3.4: (-8, -10, 0), 4.8: (-8, -10, 0), 6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.4: (-3, 12, 0), 2.6: (-3, 12, 6), 3.4: (4, -14, 0), 4.8: (4, -14, 0), 6: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 1.7: (18, 0, 8), 1.85: (0, 0, 0), 2.0: (14, 0, 6), 2.15: (0, 0, 0), 6: (0, 0, 0)},
                    'rot_r': {0: (0, 0, 0), 4.0: (0, 0, 0), 4.1: (18, 0, -8), 4.3: (0, 0, 0), 6: (0, 0, 0)}},
        'queue1': {'rot': onde(6, (-6, 0, 0), (3, 7, 0), cycles=2, n=16)}, 'queue2': {'rot': onde(6, (0, 0, 0), (3, 10, 0), 0.15, cycles=2, n=16)},
    }, None, e)
    A['walk'] = a(1.1, True, dict(pas(1.1, 22, 22), **{
        'corps': {'rot': onde(1.1, (0, 0, 0), (1.2, 0, 1.6)), 'pos': onde(1.1, (0, 0, 0), (0, 0.6, 0), cycles=2, n=12)},
        'cou': {'rot': onde(1.1, (-6, 0, 0), (3, 0, 0), 0.1, cycles=2, n=12)}, 'tete': {'rot': onde(1.1, (5, 0, 0), (-3, 0, 0), 0.1, cycles=2, n=12)},
        'queue1': {'rot': onde(1.1, (-4, 0, 0), (0, 8, 0))}, 'queue2': {'rot': onde(1.1, (0, 0, 0), (0, 12, 0), 0.2)},
    }), None, e)
    g = lambda m, k, d: onde(0.6, (m, 0, 0), (k, 0, 0), d)
    A['sprint'] = a(0.6, True, {                                      # galop
        'corps': {'rot': g(0, 7, 0.1), 'pos': onde(0.6, (0, 1, 0), (0, 2.4, 0), 0.85)},
        'epaule': {'rot': g(6, 44, 0), 'rot_r': g(6, 44, 0.1)}, 'avpatte': {'rot': g(-26, 28, 0.42), 'rot_r': g(-26, 28, 0.52)},
        'cuisse': {'rot': g(4, 40, 0.5), 'rot_r': g(4, 40, 0.6)}, 'tibia': {'rot': g(-10, 20, 0.95), 'rot_r': g(-10, 20, 0.05)},
        'pied': {'rot': g(6, 18, 0.3), 'rot_r': g(6, 18, 0.4)},
        'cou': {'rot': g(-14, -6, 0.1)}, 'tete': {'rot': g(10, -4, 0.1)}, 'oreille': {'rot': (28, 0, 0)},
        'queue1': {'rot': g(8, 10, 0.4)}, 'queue2': {'rot': g(6, 12, 0.55)},
    }, None, e)
    A['swim'] = a(1.2, True, dict(pas(1.2, 34, 34, 1.4), corps={'pos': onde(1.2, (0, -4, 0), (0, 0.6, 0))}, cou={'rot': (16, 0, 0)}, tete={'rot': (-10, 0, 0)},
                                  queue1={'rot': onde(1.2, (6, 0, 0), (0, 10, 0))}), None, e)
    A['sneak'] = a(5.0, True, {                                      # couche, tete haute
        'corps': {'pos': onde(5, (0, -14.2, 0), (0, 0.25, 0))},
        'epaule': {'rot': (-50, 0, 0)}, 'avpatte': {'rot': (134, 0, 0)}, 'main': {'rot': (-84, 0, 0)},
        'cuisse': {'rot': (45, 0, 10)}, 'tibia': {'rot': (-64, 0, 0)}, 'pied': {'rot': (88, 0, 0)},
        'cou': {'rot': onde(5, (6, 0, 0), (2, 8, 0))}, 'tete': {'rot': onde(5, (-6, 0, 0), (2, 6, 0), 0.2)},
        'queue1': {'rot': onde(5, (6, 22, 0), (0, 3, 0))}, 'queue2': {'rot': onde(5, (24, 26, 0), (0, 5, 0), 0.2)},
    }, None, e)
    A['attack'] = a(0.7, False, morsure(), None, e)
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.7: (0, 0, 86), 1.0: (0, 0, 86)}, 'pos': {0: (0, 0, 0), 0.7: (0, -14, 0), 1.0: (0, -14, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.7: (22, 0, 0), 1.0: (22, 0, 0)}}, 'cuisse': {'rot': {0: (0, 0, 0), 0.7: (-18, 0, 0), 1.0: (-18, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.0: (-16, 0, 0)}}, 'machoire': {'rot': {0: (0, 0, 0), 1.0: (-18, 0, 0)}},
    }, None, e)
    return A


def volf(e):
    """Il vole tout le temps : pattes repliees, trois articulations d'aile qui battent l'une apres l'autre."""
    def vol(L, amp, corps, cou, haut=1.6):
        return a(L, True, {
            'corps': {'rot': onde(L, (corps, 0, 0), (2, 0, 0)), 'pos': onde(L, (0, 6, 0), (0, -haut, 0))},
            'cou': {'rot': onde(L, (cou, 0, 0), (-2, 0, 0))}, 'tete': {'rot': onde(L, (-cou * 0.6, 0, 0), (-1.5, 0, 0), 0.1)},
            'aile': {'rot': onde(L, (0, 0, 12), (5, 0, amp))}, 'aile2': {'rot': onde(L, (0, 0, 2), (0, 0, amp * 0.55), 0.14)},
            'aile3': {'rot': onde(L, (0, 0, -4), (0, 0, amp * 0.65), 0.25)},
            'epaule': {'rot': onde(L, (-34, 0, 0), (4, 0, 0), 0.2)}, 'avpatte': {'rot': (70, 0, 0)}, 'main': {'rot': (-60, 0, 0)},
            'cuisse': {'rot': onde(L, (-34, 0, 0), (4, 0, 0), 0.3)}, 'tibia': {'rot': (-14, 0, 0)}, 'pied': {'rot': (-30, 0, 0)},
            'oreille': {'rot': (16, 0, 0)}, 'queue1': {'rot': onde(L, (8, 0, 0), (5, 3, 0), 0.3)}, 'queue2': {'rot': onde(L, (4, 0, 0), (7, 5, 0), 0.45)},
        }, None, e)
    A = {'idle': vol(1.8, 36, 6, 6), 'walk': vol(1.4, 34, -5, 4), 'sprint': vol(0.9, 40, -10, 8, 2.2)}
    A['swim'], A['sneak'] = A['idle'], A['idle']
    att = morsure(0.8)
    att['epaule'] = {'rot': {0: (-34, 0, 0), 0.22: (50, 0, 0), 0.42: (-10, 0, 0), 0.8: (-34, 0, 0)}}
    att['avpatte'] = {'rot': {0: (70, 0, 0), 0.22: (20, 0, 0), 0.42: (30, 0, 0), 0.8: (70, 0, 0)}}
    att['corps']['pos'] = {0: (0, 6, 0), 0.22: (0, 8, 4), 0.38: (0, 2, -10), 0.8: (0, 6, 0)}
    A['attack'] = a(0.8, False, att, None, e)
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 1.0: (-12, 0, 40)}, 'pos': {0: (0, 6, 0), 1.0: (0, -12, 0)}},
        'aile': {'rot': {0: (0, 0, 20), 1.0: (0, 0, 10)}, 'rot_r': {0: (0, 0, -20), 1.0: (0, 0, -84)}},
        'cou': {'rot': {0: (0, 0, 0), 1.0: (-24, 0, 0)}}, 'machoire': {'rot': {0: (0, 0, 0), 1.0: (-26, 0, 0)}},
    }, None, e)
    return A


def hippo(e):
    A = {}
    A['idle'] = a(6.0, True, {
        'corps': {'rot': onde(6, (0, 0, 0), (0.6, 0, 0), cycles=2, n=16)},
        'cou': {'rot': {0: (0, 0, 0), 1.5: (0, 5, 0), 3.0: (0, 0, 0), 3.8: (8, 0, 0), 4.4: (8, 0, 0), 4.8: (0, 0, 0), 6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.5: (0, 6, 0), 3.0: (0, 0, 0), 3.8: (12, 0, 0), 4.4: (12, 0, 0), 4.8: (0, 0, 0), 6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 3.0: (0, 0, 0), 3.8: (-26, 0, 0), 4.4: (-28, 0, 0), 4.8: (0, 0, 0), 6: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.1: (0, 0, 30), 1.25: (0, 0, 0), 1.4: (0, 0, 30), 1.55: (0, 0, 0), 6: (0, 0, 0)}},
        'queue1': {'rot': onde(6, (0, 0, 0), (0, 10, 0), cycles=2, n=16)}, 'queue2': {'rot': onde(6, (0, 0, 0), (0, 16, 0), 0.2, cycles=2, n=16)},
    }, None, e)

    def lourd(L, amp, balance):
        o = lambda d: onde(L, (0, 0, 0), (amp, 0, 0), d)
        leve = lambda d: onde(L, (0, 0.6, 0), (0, 1.0, 0), d)
        return {
            'epaule': {'rot': o(0), 'rot_r': o(0.5), 'pos': leve(0.8), 'pos_r': leve(0.3)}, 'cuisse': {'rot': o(0.5), 'rot_r': o(0), 'pos': leve(0.3), 'pos_r': leve(0.8)},
            'main': {'rot': onde(L, (0, 0, 0), (-amp * 0.8, 0, 0)), 'rot_r': onde(L, (0, 0, 0), (-amp * 0.8, 0, 0), 0.5)},
            'pied': {'rot': onde(L, (0, 0, 0), (-amp * 0.8, 0, 0), 0.5), 'rot_r': onde(L, (0, 0, 0), (-amp * 0.8, 0, 0))},
            'corps': {'rot': onde(L, (0, 0, 0), (0.6, 0, balance)), 'pos': onde(L, (0, 0.2, 0), (0, 0.5, 0), cycles=2, n=12)},
            'cou': {'rot': onde(L, (-2, 0, 0), (2.4, 0, -balance), 0.1, cycles=1)}, 'machoire': {'rot': onde(L, (-3, 0, 0), (3, 0, 0), 0.2, cycles=2, n=12)},
            'queue1': {'rot': onde(L, (0, 0, 0), (0, 12, 0))}, 'queue2': {'rot': onde(L, (0, 0, 0), (0, 16, 0), 0.2)},
        }
    A['walk'] = a(1.5, True, lourd(1.5, 22, 2.4), None, e)
    A['sprint'] = a(0.8, True, lourd(0.8, 32, 3.4), None, e)
    A['swim'], A['sneak'] = A['walk'], A['idle']
    A['sleep'] = a(6.0, True, {                                      # enfoui : seuls les yeux, les cornes et la ruine depassent
        'corps': {'pos': onde(6, (0, -34.6, 0), (0, 0.3, 0))},
        'oeil': {'rot': {0: (0, 0, 0), 1.4: (0, 14, 0), 2.4: (0, 14, 0), 3.4: (0, -14, 0), 4.6: (0, -14, 0), 6: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 1.4: (0, 14, 0), 2.4: (0, 14, 0), 3.4: (0, -14, 0), 4.6: (0, -14, 0), 6: (0, 0, 0)}},
    }, None, e)
    A['surgit'] = a(1.3, False, {                                    # il jaillit gueule ouverte, puis retombe
        'corps': {'pos': {0: (0, -34.6, 0), 0.35: (0, 9, -4), 0.6: (0, 0, 0), 1.3: (0, 0, 0)},
                  'rot': {0: (0, 0, 0), 0.3: (24, 0, 0), 0.6: (-3, 0, 0), 0.8: (0, 0, 0), 1.3: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-46, 0, 0), 0.62: (-46, 0, 0), 0.75: (0, 0, 0), 1.3: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (18, 0, 0), 0.62: (6, 0, 0), 0.75: (0, 0, 0), 1.3: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.3: (36, 0, 0), 0.6: (0, 0, 0), 1.3: (0, 0, 0)}},
    }, None, e)
    A['attack'] = a(0.8, False, {
        'cou': {'rot': {0: (0, 0, 0), 0.28: (12, 0, 0), 0.46: (-7, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.28: (16, 0, 0), 0.46: (-3, 0, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.28: (-44, 0, 0), 0.46: (0, 0, 0), 0.8: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.28: (0, 0, 3), 0.46: (0, 0, -8), 0.8: (0, 0, 0)}},
    }, None, e)
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.7: (0, 0, 14), 1.0: (0, 0, 12)}, 'pos': {0: (0, 0, 0), 0.6: (0, -6, 0), 1.0: (0, -6, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.6: (40, 0, 40), 1.0: (40, 0, 40)}}, 'cuisse': {'rot': {0: (0, 0, 0), 0.6: (-40, 0, 40), 1.0: (-40, 0, 40)}},
        'cou': {'rot': {0: (0, 0, 0), 1.0: (-6, 0, 0)}}, 'machoire': {'rot': {0: (0, 0, 0), 0.5: (-30, 0, 0), 1.0: (-12, 0, 0)}},
    }, None, e)
    return A


def abomino(e):
    AV, AR = ('llegs2', 'rlegs2'), ('legs1', 'rlegs1')

    def marche(L, amp, saute):
        o = {'body': {'rot': onde(L, (0, 0, 0), (1.5, 0, 3.6)), 'pos': onde(L, (0, saute, 0), (0, saute, 0), 0.1, cycles=2, n=12)},
             'tail': {'rot': onde(L, (0, 0, 0), (0, 22, 0), cycles=2, n=12)}}
        for noms, d in ((AV, 0.0), (AR, 0.5)):
            for k, n in enumerate(noms):
                o[n] = {'rot': onde(L, (0, 0, 0), (amp, 0, 0), d + k * 0.5), 'pos': onde(L, (0, 0.5, 0), (0, 0.8, 0), d + k * 0.5 + 0.75)}
        return o
    A = {'walk': a(0.9, True, marche(0.9, 26, 0.5), None, e), 'sprint': a(0.5, True, marche(0.5, 36, 1.2), None, e)}
    A['swim'] = A['walk']
    A['idle'] = a(4.0, True, {
        'body': {'pos': onde(4, (0, 0, 0), (0, 0.3, 0)), 'rot': {0: (0, 0, 0), 2.4: (0, 0, 0), 2.7: (0, 0, 3), 3.0: (0, 0, -3), 3.3: (0, 0, 2), 3.6: (0, 0, 0), 4: (0, 0, 0)}},
        'tail': {'rot': onde(4, (0, 0, 0), (0, 18, 0), cycles=3, n=24)}}, None, e)
    A['sneak'] = a(4.0, True, {'body': {'pos': onde(4, (0, -5.5, 0), (0, 0.25, 0))}, 'tail': {'pos': (0, -5.5, 0)}}, None, e)
    A['attack'] = a(0.6, False, {                                    # coup de cornes
        'body': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.35: (-14, 0, 0), 0.6: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.2: (0, 1, 3), 0.35: (0, 1, -7), 0.6: (0, 0, 0)}}}, None, e)
    A['death'] = a(1.0, 'hold', {'all': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 90), 1.0: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.6: (0, 17, 0), 1.0: (0, 17, 0)}}}, None, e)
    return A
