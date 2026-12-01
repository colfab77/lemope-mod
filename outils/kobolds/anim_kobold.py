"""Animations des kobolds : celles des fennecs (memes os), mais ils courent a quatre pattes comme les rats
(des chiens !) et leur repos est voute, le museau qui flaire le vent."""
import chemins  # noqa: F401
import anim_fennec
import anim_rat
from anim_rat import a


def build():
    A = anim_fennec.build()
    A['run'] = anim_rat.build()['run']
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.2, 0), 4.0: (0, 0, 0)}},
        'torse': {'rot': {0: (-2, 0, 0), 2.0: (-4, 0, 0), 4.0: (-2, 0, 0)}},
        # il flaire : petits coups de museau vers le haut, puis regarde de cote
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.4: (-6, 0, 0), 0.5: (-10, 0, 0), 0.6: (-6, 0, 0), 0.9: (0, 0, 0),
                         2.0: (0, 0, 0), 2.6: (2, 18, 4), 3.3: (2, 18, 4), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 3.0: (0, 0, 0), 3.15: (-10, 0, 0), 3.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 2.5: (0, 0, 0), 2.6: (-10, 14, 0), 3.3: (-10, 14, 0), 3.45: (0, 0, 0), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (4, 0, 3), 2.0: (2, 0, 4), 4.0: (4, 0, 3)}},
        'avbras': {'rot': {0: (-10, 0, 0)}},
        'queue1': {'rot': {0: (0, 6, 0), 1.0: (0, -6, 0), 2.0: (0, 6, 0), 3.0: (0, -6, 0), 4.0: (0, 6, 0)}},
        'queue2': {'rot': {0: (0, 8, 0), 1.0: (0, -8, 0), 2.0: (0, 8, 0), 3.0: (0, -8, 0), 4.0: (0, 8, 0)}},
    })
    return A
