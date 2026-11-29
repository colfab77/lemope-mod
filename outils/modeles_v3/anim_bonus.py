"""Animations des modeles bonus : Igrogne, Beezdardar, Mouton verdoyant."""
from anims import anim


def _flip(A, test, axe):
    for an in {id(x): x for x in A.values()}.values():
        for nom, ch in an['bones'].items():
            if test(nom):
                for v in ch.get('rotation', {}).values():
                    v['vector'][axe] = -v['vector'][axe]
    return A


def igrogne():
    S = ('patte_av', 'patte_ar')

    def a(L, loop, b):
        return anim(L, loop, b, S)
    A = {}
    A['idle'] = a(3.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 1.5: (0, 0.4, 0), 3: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1: (0, 10, 0), 2: (0, -10, 0), 3: (0, 0, 0)}},
        'queue': {'rot': {0: (0, 10, 0), 1.5: (0, -10, 0), 3: (0, 10, 0)}},
        'queue2': {'rot': {0: (0, 15, 0), 1.5: (0, -15, 0), 3: (0, 15, 0)}},
    })
    for nom, L, amp in (('walk', 1.0, 30), ('sprint', 0.6, 45)):
        A[nom] = a(L, True, {
            'corps': {'pos': {0: (0, 0, 0), L / 4: (0, 1, 0), L / 2: (0, 0, 0), 3 * L / 4: (0, 1, 0), L: (0, 0, 0)}},
            'patte_av': {'rot': {0: (amp, 0, 0), L / 2: (-amp, 0, 0), L: (amp, 0, 0)}, 'rot_r': {0: (-amp, 0, 0), L / 2: (amp, 0, 0), L: (-amp, 0, 0)}},
            'patte_ar': {'rot': {0: (-amp, 0, 0), L / 2: (amp, 0, 0), L: (-amp, 0, 0)}, 'rot_r': {0: (amp, 0, 0), L / 2: (-amp, 0, 0), L: (amp, 0, 0)}},
            'queue': {'rot': {0: (0, 12, 0), L / 2: (0, -12, 0), L: (0, 12, 0)}},
            'tete': {'rot': {0: (0, 0, 0), L / 2: (4, 0, 0), L: (0, 0, 0)}},
        })
    # bond toutes griffes dehors, gueule ouverte
    A['attack'] = a(0.8, False, {
        'corps': {'pos': {0: (0, 0, 0), 0.3: (0, 4, -3), 0.55: (0, 1, -6), 0.8: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.6: (-6, 0, 0), 0.8: (0, 0, 0)}},
        'patte_av': {'rot': {0: (0, 0, 0), 0.3: (80, 0, 0), 0.55: (40, 0, 0), 0.8: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-35, 0, 0), 0.55: (5, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.8: (0, 0, 0)}},
    })
    A['death'] = a(1.5, 'hold', {'root': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 85)}, 'pos': {0: (0, 0, 0), 1.0: (-4, -4, 0)}}})
    return A


def beezdardar():
    S = ('aile_av', 'aile_ar', 'patte1', 'patte2', 'patte3')

    def a(L, loop, b):
        return anim(L, loop, b, S)
    A = {}
    # battement tres rapide (une image sur deux ailes hautes / basses)
    A['idle'] = a(2.0, True, {
        'aile_av': {'rot': {round(i * 0.05, 2): (0, 0, -40 if i % 2 == 0 else 25) for i in range(41)}},
        'aile_ar': {'rot': {round(i * 0.05, 2): (0, 0, -35 if i % 2 == 0 else 22) for i in range(41)}},
        'corps': {'pos': {0: (0, 0, 0), 1: (0, 1.5, 0), 2: (0, 0, 0)}},
        'abdomen': {'rot': {0: (0, 0, 0), 1: (-6, 0, 0), 2: (0, 0, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), 1: (10, 0, 0), 2: (0, 0, 0)}},
    })
    A['walk'] = a(2.0, True, {
        'aile_av': {'rot': {round(i * 0.04, 2): (0, 0, -45 if i % 2 == 0 else 30) for i in range(51)}},
        'aile_ar': {'rot': {round(i * 0.04, 2): (0, 0, -40 if i % 2 == 0 else 26) for i in range(51)}},
        'root': {'rot': {0: (-12, 0, 0)}},
        'patte1': {'rot': {0: (40, 0, 0)}}, 'patte2': {'rot': {0: (40, 0, 0)}}, 'patte3': {'rot': {0: (40, 0, 0)}},
    })
    A['sprint'] = A['walk']
    # piqure : l'abdomen passe sous le corps, dard en avant
    A['attack'] = a(0.8, False, {
        'abdomen': {'rot': {0: (0, 0, 0), 0.35: (-70, 0, 0), 0.5: (-90, 0, 0), 0.8: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, 2, -3), 0.8: (0, 0, 0)}},
        'aile_av': {'rot': {0: (0, 0, -40), 0.4: (0, 0, 25), 0.8: (0, 0, -40)}},
    })
    A['death'] = a(1.5, 'hold', {
        'root': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 170)}, 'pos': {0: (0, 0, 0), 1.0: (0, -6, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), 1.0: (50, 0, -30)}}, 'patte2': {'rot': {0: (0, 0, 0), 1.0: (40, 0, -40)}},
    })
    A = _flip(A, lambda n: n.startswith('aile'), 2)
    return _flip(A, lambda n: n in ('root', 'corps', 'abdomen'), 0)


def mouton():
    S = ('patte1', 'patte2', 'patte3')

    def a(L, loop, b):
        return anim(L, loop, b, S)
    A = {}
    A['idle'] = a(4.0, True, {
        'tete': {'rot': {0: (0, 0, 0), 1.2: (25, 0, 0), 2.4: (25, 0, 0), 3.0: (0, 8, 0), 4: (0, 0, 0)}},  # broute
        'corps': {'pos': {0: (0, 0, 0), 2: (0, 0.3, 0), 4: (0, 0, 0)}},
    })
    L = 1.0
    A['walk'] = a(L, True, {
        'corps': {'pos': {0: (0, 0, 0), L / 4: (0, 0.6, 0), L / 2: (0, 0, 0), 3 * L / 4: (0, 0.6, 0), L: (0, 0, 0)}},
        'patte1': {'rot': {0: (25, 0, 0), L / 2: (-25, 0, 0), L: (25, 0, 0)}, 'rot_r': {0: (-25, 0, 0), L / 2: (25, 0, 0), L: (-25, 0, 0)}},
        'patte2': {'rot': {0: (-25, 0, 0), L / 2: (25, 0, 0), L: (-25, 0, 0)}, 'rot_r': {0: (25, 0, 0), L / 2: (-25, 0, 0), L: (25, 0, 0)}},
        'patte3': {'rot': {0: (25, 0, 0), L / 2: (-25, 0, 0), L: (25, 0, 0)}, 'rot_r': {0: (-25, 0, 0), L / 2: (25, 0, 0), L: (-25, 0, 0)}},
        'tete': {'rot': {0: (0, -4, 0), L / 2: (0, 4, 0), L: (0, -4, 0)}},
    })
    A['sprint'] = A['walk']
    # coup de cornes
    A['attack'] = a(0.8, False, {
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.5: (35, 0, 0), 0.8: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.3: (0, 0, 2), 0.5: (0, 0, -3), 0.8: (0, 0, 0)}},
    })
    A['death'] = a(1.5, 'hold', {'root': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 88)}, 'pos': {0: (0, 0, 0), 1.0: (-3, -3, 0)}}})
    return _flip(A, lambda n: n in ('corps', 'tete'), 0)
