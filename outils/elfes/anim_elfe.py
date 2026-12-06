"""Animations des elfes (celles des cours felines, sans queue) et de la biche (celles du smilodon, plus legeres)."""
import copy
import chemins  # noqa: F401
from anim_rat import a


def _sans_queue(A):
    for an in A.values():
        for q in ('queue1', 'queue2', 'queue3'):
            an['bones'].pop(q, None)
    return A


def build():
    import importlib.util
    import os
    spec = importlib.util.spec_from_file_location('fabriquer_felins', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'felins', 'fabriquer.py'))
    ff = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(ff)
    A = ff.animations()
    # repos elfique : tres droit, leger balancement, les oreilles fremissent l'une apres l'autre
    A['idle'] = a(5.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.5: (0, -0.15, 0), 5.0: (0, 0, 0)}},
        'torse': {'rot': {0: (1, 0, 0), 2.5: (-1, 0, 1), 5.0: (1, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.4: (-3, 14, 0), 2.4: (-3, 14, 0), 3.2: (0, -10, 0), 4.2: (0, -10, 0), 5.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.1: (-12, 0, 0), 1.3: (0, 0, 0), 5.0: (0, 0, 0)},
                    'rot_r': {0: (0, 0, 0), 3.4: (0, 0, 0), 3.5: (-12, 0, 0), 3.7: (0, 0, 0), 5.0: (0, 0, 0)}},
        'bras': {'rot': {0: (2, 0, 2), 2.5: (0, 0, 3), 5.0: (2, 0, 2)}},
    })
    # sort de la plante : bras leves, puis les deux mains plongent vers le sol (les racines jaillissent a 0,6 s)
    A['sort'] = a(1.2, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.4: (-10, 0, 0), 0.6: (16, 0, 0), 1.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (-14, 0, 0), 0.6: (14, 0, 0), 1.2: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.4: (150, 0, 20), 0.6: (60, 0, 10), 0.9: (60, 0, 10), 1.2: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.4: (-30, 0, 0), 0.6: (0, 0, 0), 1.2: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.6: (-20, 0, 0), 1.0: (-20, 0, 0), 1.2: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.6: (30, 0, 0), 1.0: (30, 0, 0), 1.2: (0, 0, 0)}},
    })
    return _sans_queue(A)


def build_biche():
    import anim_smilodon
    A = anim_smilodon.build()
    # la biche ne rugit pas : elle se cabre et frappe des sabots avant
    A['attack'] = a(0.8, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.3: (-28, 0, 0), 0.5: (6, 0, 0), 0.8: (0, 0, 0)},
                  'pos': {0: (0, 0, 0), 0.3: (0, 3, 0), 0.5: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.3: (60, 0, 0), 0.5: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'avpatte': {'rot': {0: (0, 0, 0), 0.3: (-70, 0, 0), 0.5: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.3: (24, 0, 0), 0.5: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.3: (14, 0, 0), 0.6: (0, 0, 0)}},
    })
    A['cri'] = a(1.2, False, {
        'cou': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.9: (-20, 0, 0), 1.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.9: (-20, 0, 0), 1.2: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.9: (-20, 0, 0), 1.2: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 1.2: (0, 0, 0)}},
    })
    return A
