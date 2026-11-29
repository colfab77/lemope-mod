"""Animations communes a tous les papillons geants (memes os pour toutes les especes).
Pour les ailes on ecrit rz < 0 = l'aile monte (le signe est retourne a la fin)."""
from anims import anim

SIDED = ('aile_av', 'aile_ar', 'antenne', 'patte1', 'patte2', 'patte3')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def battement(L, haut, bas, retard=0.06):
    av = {0: (0, 0, haut), L / 2: (0, 0, bas), L: (0, 0, haut)}
    ar = {0: (0, 0, haut * 0.85), L / 2 - retard: (0, 0, haut * 0.85), L / 2 + retard: (0, 0, bas * 0.85), L: (0, 0, haut * 0.85)}
    ar = {0: (0, 0, haut * 0.8), min(L, retard + L / 2): (0, 0, bas * 0.8), L: (0, 0, haut * 0.8)}
    return {'aile_av': {'rot': av}, 'aile_ar': {'rot': ar}}


def build():
    A = {}
    L = 1.2
    b = battement(L, -38, 18)
    b.update({
        'corps': {'pos': {0: (0, 0, 0), L / 2: (0, 1.5, 0), L: (0, 0, 0)}},
        'abdomen': {'rot': {0: (0, 0, 0), L / 2: (-6, 0, 0), L: (0, 0, 0)}},
        'abdomen2': {'rot': {0: (0, 0, 0), L / 2: (-8, 0, 0), L: (0, 0, 0)}},
        'antenne': {'rot': {0: (0, 0, 0), L / 2: (8, 0, 4), L: (0, 0, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), L / 2: (10, 0, 0), L: (0, 0, 0)}},
        'patte3': {'rot': {0: (0, 0, 0), L / 2: (-10, 0, 0), L: (0, 0, 0)}},
    })
    A['idle'] = a(L, True, b)
    L = 0.6
    b = battement(L, -48, 26, 0.04)
    b.update({
        'root': {'rot': {0: (14, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), L / 2: (0, 2.2, 0), L: (0, 0, 0)}},
        'abdomen': {'rot': {0: (-6, 0, 0), L / 2: (-12, 0, 0), L: (-6, 0, 0)}},
        'abdomen2': {'rot': {0: (-6, 0, 0), L / 2: (-14, 0, 0), L: (-6, 0, 0)}},
        'antenne': {'rot': {0: (30, 0, 0)}},
        'patte1': {'rot': {0: (40, 0, 0)}}, 'patte2': {'rot': {0: (40, 0, 0)}}, 'patte3': {'rot': {0: (40, 0, 0)}},
    })
    A['walk'] = a(L, True, b)
    A['sprint'] = A['walk']
    A['sneak'] = A['idle']
    # attaque : grand coup d'ailes et la tete pique en avant
    A['attack'] = a(0.8, False, {
        'aile_av': {'rot': {0: (0, 0, -30), 0.3: (0, 0, -70), 0.5: (0, 0, 40), 0.8: (0, 0, -30)}},
        'aile_ar': {'rot': {0: (0, 0, -25), 0.33: (0, 0, -60), 0.55: (0, 0, 35), 0.8: (0, 0, -25)}},
        'corps': {'pos': {0: (0, 0, 0), 0.3: (0, 3, 2), 0.5: (0, -1, -4), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-15, 0, 0), 0.5: (20, 0, 0), 0.8: (0, 0, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), 0.5: (-50, 0, 0), 0.8: (0, 0, 0)}},
    })
    # pouvoir (touche R sur la monture) : les ailes se referment au-dessus puis s'ouvrent d'un coup
    A['pouvoir'] = a(1.2, False, {
        'aile_av': {'rot': {0: (0, 0, -30), 0.5: (0, 0, -88), 0.7: (0, 0, 30), 1.2: (0, 0, -20)}},
        'aile_ar': {'rot': {0: (0, 0, -25), 0.55: (0, 0, -85), 0.75: (0, 0, 28), 1.2: (0, 0, -18)}},
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, 3, 0), 0.75: (0, -1, 0), 1.2: (0, 0, 0)}},
        'abdomen': {'rot': {0: (0, 0, 0), 0.5: (12, 0, 0), 0.75: (-20, 0, 0), 1.2: (0, 0, 0)}},
        'antenne': {'rot': {0: (0, 0, 0), 0.5: (-20, 0, 15), 1.2: (0, 0, 0)}},
    })
    A['death'] = a(2.0, 'hold', {
        'root': {'pos': {0: (0, 0, 0), 1.2: (0, -10, 0), 2.0: (0, -12, 0)}, 'rot': {0: (0, 0, 0), 2.0: (0, 0, 15)}},
        'aile_av': {'rot': {0: (0, 0, -30), 0.4: (0, 0, -80), 1.0: (0, 0, 10), 2.0: (0, 0, 30)}},
        'aile_ar': {'rot': {0: (0, 0, -25), 0.4: (0, 0, -75), 1.0: (0, 0, 10), 2.0: (0, 0, 28)}},
        'antenne': {'rot': {0: (0, 0, 0), 2.0: (-40, 0, 20)}},
        'patte1': {'rot': {0: (0, 0, 0), 2.0: (60, 0, -40)}}, 'patte2': {'rot': {0: (0, 0, 0), 2.0: (40, 0, -50)}},
        'patte3': {'rot': {0: (0, 0, 0), 2.0: (20, 0, -40)}},
    })
    for an in {id(x): x for x in A.values()}.values():
        for nom, ch in an['bones'].items():
            if nom.startswith('aile'):
                for v in ch.get('rotation', {}).values():
                    v['vector'][2] = -v['vector'][2]
    return A
