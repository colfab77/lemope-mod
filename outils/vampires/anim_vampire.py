"""Animations de la Cour vampire : celles des elfes (marche, course, attaque, mort...) + les leurs.

- idle : port noble, mains jointes devant soi, la tete toise lentement ;
- sort : magie du sang, les deux mains montent, paumes ouvertes, la tete part en arriere puis tout se referme ;
- salut : reverence de cour (quand on leur parle).
"""
import chemins_vampires  # noqa: F401
import anim_elfe
from anim_rat import a

OS_ABSENTS = ('oreille_l', 'oreille_r', 'queue1', 'queue2', 'queue3')


def build():
    A = anim_elfe.build()
    for an in A.values():
        for o in OS_ABSENTS:
            an['bones'].pop(o, None)
    A['idle_ombrelle'] = A['idle']          # Lilispera garde son ombrelle droite (repos des elfes)
    A['idle'] = a(6.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 3.0: (0, -0.1, 0), 6.0: (0, 0, 0)}},
        'torse': {'rot': {0: (-2, 0, 0), 3.0: (-3, 0, 1), 6.0: (-2, 0, 0)}},
        'tete': {'rot': {0: (-4, 0, 0), 1.8: (-6, 16, 0), 2.8: (-6, 16, 0), 4.2: (-3, -12, 0), 5.2: (-3, -12, 0), 6.0: (-4, 0, 0)}},
        'bras': {'rot': {0: (8, 0, -6), 6.0: (8, 0, -6)}},
        'avbras': {'rot': {0: (24, 34, 0), 3.0: (26, 34, 0), 6.0: (24, 34, 0)}},
    })
    A['sort'] = a(1.5, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.5: (-12, 0, 0), 0.9: (-12, 0, 0), 1.2: (6, 0, 0), 1.5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (-22, 0, 0), 0.9: (-22, 0, 0), 1.2: (8, 0, 0), 1.5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 0.9: (-14, 0, 0), 1.1: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.5: (100, 0, 40), 0.9: (110, 0, 46), 1.2: (40, 0, 10), 1.5: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.5: (-20, 0, 0), 0.9: (-30, 0, 0), 1.2: (0, 0, 0), 1.5: (0, 0, 0)}},
    })
    A['salut'] = a(2.0, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.6: (22, 0, 0), 1.4: (22, 0, 0), 2.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (10, 0, 0), 1.4: (10, 0, 0), 2.0: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.6: (60, 0, -30), 1.4: (60, 0, -30), 2.0: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0)},
                   'rot_r': {0: (0, 0, 0), 0.6: (40, 60, 0), 1.4: (40, 60, 0), 2.0: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0)},
                   'rot_l': {0: (0, 0, 0), 0.6: (14, 0, 0), 1.4: (14, 0, 0), 2.0: (0, 0, 0)}},
    })
    return A
