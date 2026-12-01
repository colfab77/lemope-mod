"""Animations propres aux fennecs : nomades, mais plus distingues que les rats.

On garde les attaques, sorts, tirs et la monte des rats (memes noms d'os), mais le repos,
la marche et la course sont les leurs : port de tete haut, dos droit, pas legers sur la pointe
des pieds, queue tenue a l'horizontale qui sert de balancier, oreilles qui bougent chacune a leur rythme.
Ils ne courent jamais a quatre pattes.
"""
import commun  # noqa: F401
from anim_rat import a, build as build_rat


def build():
    A = build_rat()
    # repos : droit, attentif ; les oreilles pivotent l'une apres l'autre, la queue ondule lentement
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.15, 0), 4.0: (0, 0, 0)}},
        'torse': {'rot': {0: (2, 0, 0), 2.0: (0, 0, 0), 4.0: (2, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 2.0: (-2, 0, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.8: (-3, 14, 3), 1.6: (-3, 14, 3), 2.2: (0, 0, 0), 3.0: (-2, -10, -2), 3.5: (-2, -10, -2), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.9: (0, 0, 0), 1.0: (-12, 18, 0), 1.6: (-12, 18, 0), 1.75: (0, 0, 0), 4.0: (0, 0, 0)},
                    'rot_r': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.7: (-10, 16, 0), 3.3: (-10, 16, 0), 3.45: (0, 0, 0), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (2, 0, 3), 2.0: (0, 0, 2), 4.0: (2, 0, 3)}},
        'avbras': {'rot': {0: (-8, 0, 0)}},
        'queue1': {'rot': {0: (-8, 6, 0), 2.0: (-10, -6, 0), 4.0: (-8, 6, 0)}},
        'queue2': {'rot': {0: (4, -6, 0), 2.0: (4, 6, 0), 4.0: (4, -6, 0)}},
        'queue3': {'rot': {0: (6, -8, 0), 2.0: (6, 8, 0), 4.0: (6, -8, 0)}},
    })
    # marche : pas courts et souples sur la pointe des pieds, buste droit, tete stable, bras presque immobiles
    T = 1.0
    h = T / 2
    q = T / 4
    A['walk'] = a(T, True, {
        'bassin': {'pos': {0: (0, -0.35, 0), q: (0, 0.15, 0), h: (0, -0.35, 0), h + q: (0, 0.15, 0), T: (0, -0.35, 0)},
                   'rot': {0: (0, 3, 1), h: (0, -3, -1), T: (0, 3, 1)}},
        'torse': {'rot': {0: (1, -3, -1), h: (1, 3, 1), T: (1, -3, -1)}},
        'cou': {'rot': {0: (-2, 0, 0)}},
        'tete': {'rot': {0: (1, 0, 0), q: (-1, 0, 0), h: (1, 0, 0), h + q: (-1, 0, 0), T: (1, 0, 0)}},
        'cuisse': {'rot': {0: (24, 0, 0), h: (-20, 0, 0), T: (24, 0, 0)}, 'rot_r': {0: (-20, 0, 0), h: (24, 0, 0), T: (-20, 0, 0)}},
        'tibia': {'rot': {0: (-4, 0, 0), 0.6: (-38, 0, 0), 0.85: (-14, 0, 0), T: (-4, 0, 0)},
                  'rot_r': {0: (-4, 0, 0), 0.1: (-38, 0, 0), 0.35: (-14, 0, 0), h: (-4, 0, 0), T: (-4, 0, 0)}},
        'pied': {'rot': {0: (-12, 0, 0), h: (22, 0, 0), 0.7: (10, 0, 0), T: (-12, 0, 0)},
                 'rot_r': {0: (22, 0, 0), 0.2: (10, 0, 0), h: (-12, 0, 0), T: (22, 0, 0)}},
        'bras': {'rot': {0: (-8, 0, 3), h: (8, 0, 3), T: (-8, 0, 3)}, 'rot_r': {0: (8, 0, 3), h: (-8, 0, 3), T: (8, 0, 3)}},
        'avbras': {'rot': {0: (-14, 0, 0)}},
        'oreille': {'rot': {0: (-3, 0, 0), q: (2, 0, 0), h: (-3, 0, 0), h + q: (2, 0, 0), T: (-3, 0, 0)}},
        'queue1': {'rot': {0: (-14, 5, 0), h: (-14, -5, 0), T: (-14, 5, 0)}},
        'queue2': {'rot': {0: (6, -5, 0), h: (6, 5, 0), T: (6, -5, 0)}},
        'queue3': {'rot': {0: (8, -6, 0), h: (8, 6, 0), T: (8, -6, 0)}},
    })
    # course : toujours sur deux pattes, penche en avant, grandes foulees bondissantes, queue tendue en balancier
    T = 0.56
    h = T / 2
    q = T / 4
    A['run'] = a(T, True, {
        'bassin': {'pos': {0: (0, -1.0, 0), q: (0, 0.8, 0), h: (0, -1.0, 0), h + q: (0, 0.8, 0), T: (0, -1.0, 0)},
                   'rot': {0: (-10, 4, 0), h: (-10, -4, 0), T: (-10, 4, 0)}},
        'torse': {'rot': {0: (-16, -6, 0), h: (-16, 6, 0), T: (-16, -6, 0)}},
        'cou': {'rot': {0: (10, 0, 0)}},
        'tete': {'rot': {0: (14, 0, 0), q: (11, 0, 0), h: (14, 0, 0), h + q: (11, 0, 0), T: (14, 0, 0)}},
        'oreille': {'rot': {0: (24, 0, -10)}},
        'cuisse': {'rot': {0: (52, 0, 0), h: (-34, 0, 0), T: (52, 0, 0)}, 'rot_r': {0: (-34, 0, 0), h: (52, 0, 0), T: (-34, 0, 0)}},
        'tibia': {'rot': {0: (-20, 0, 0), 0.34: (-70, 0, 0), 0.46: (-50, 0, 0), T: (-20, 0, 0)},
                  'rot_r': {0: (-20, 0, 0), 0.06: (-70, 0, 0), 0.18: (-50, 0, 0), h: (-20, 0, 0), T: (-20, 0, 0)}},
        'pied': {'rot': {0: (-18, 0, 0), h: (30, 0, 0), T: (-18, 0, 0)}, 'rot_r': {0: (30, 0, 0), h: (-18, 0, 0), T: (30, 0, 0)}},
        'bras': {'rot': {0: (-34, 0, 6), h: (40, 0, 6), T: (-34, 0, 6)}, 'rot_r': {0: (40, 0, 6), h: (-34, 0, 6), T: (40, 0, 6)}},
        'avbras': {'rot': {0: (-55, 0, 0)}},
        'queue1': {'rot': {0: (-40, 0, 0), q: (-36, 0, 0), h: (-40, 0, 0), h + q: (-36, 0, 0), T: (-40, 0, 0)}},
        'queue2': {'rot': {0: (10, 4, 0), h: (10, -4, 0), T: (10, 4, 0)}},
        'queue3': {'rot': {0: (8, -6, 0), h: (8, 6, 0), T: (8, -6, 0)}},
    })
    return A
