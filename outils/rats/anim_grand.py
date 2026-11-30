"""Animations du grand vautour de guerre. La plateforme est portee par la racine : elle suit seulement
le balancement vertical du corps (jamais son inclinaison), pour que l'equipage reste dessus."""
import commun  # noqa
from anim_rat import a, _ailes

PONTS = ('plateforme', 'plat_tour', 'plat_fort', 'plat_logi', 'plat_mili')


def avec_pont(d, pos):
    for b in PONTS:
        d[b] = {'pos': pos}
    return d


def build():
    A = {}
    A['idle'] = a(3.0, True, {
        'cou': {'rot': {0: (0, 0, 0), 1.5: (-5, 0, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (6, 22, 0), 1.0: (6, 22, 0), 1.8: (-4, -22, 0), 2.2: (-4, -22, 0), 3.0: (0, 0, 0)}},
        'bec_bas': {'rot': {0: (0, 0, 0), 2.4: (0, 0, 0), 2.5: (16, 0, 0), 2.7: (0, 0, 0)}},
        'queue': {'rot': {0: (0, 0, 0), 1.5: (4, 0, 0), 3.0: (0, 0, 0)}},
        'aile1': {'rot': {0: (0, 0, 0), 1.5: (0, 0, 3), 3.0: (0, 0, 0)}},
    })
    pas = {0: (0, 0, 0), 0.3: (0, 1, 0), 0.6: (0, 0, 0), 0.9: (0, 1, 0), 1.2: (0, 0, 0)}
    A['walk'] = a(1.2, True, avec_pont({
        'corps': {'rot': {0: (0, 0, 4), 0.6: (0, 0, -4), 1.2: (0, 0, 4)}, 'pos': pas},
        'cuisse': {'rot': {0: (-22, 0, 0), 0.6: (22, 0, 0), 1.2: (-22, 0, 0)}, 'rot_r': {0: (22, 0, 0), 0.6: (-22, 0, 0), 1.2: (22, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.3: (22, 0, 0), 0.6: (0, 0, 0), 1.2: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.6: (0, 0, 0), 0.9: (22, 0, 0), 1.2: (0, 0, 0)}},
        'cou': {'rot': {0: (6, 0, 0), 0.6: (-6, 0, 0), 1.2: (6, 0, 0)}},
        'tete': {'rot': {0: (-5, 0, 0), 0.6: (5, 0, 0), 1.2: (-5, 0, 0)}},
    }, pas))
    A['run'] = A['walk']
    bat = {0: (0, -2, 0), 0.3: (0, 2, 0), 0.6: (0, -2, 0), 1.2: (0, -2, 0)}
    vol = avec_pont({
        'corps': {'pos': bat},
        'cou': {'rot': {0: (-36, 0, 0)}},
        'cou2': {'rot': {0: (14, 0, 0)}},
        'tete': {'rot': {0: (30, 0, 0)}},
        'cuisse': {'rot': {0: (-75, 0, 0)}},
        'tibia': {'rot': {0: (40, 0, 0)}},
        'queue': {'rot': {0: (12, 0, 0)}},
    }, bat)
    vol.update(_ailes({0: 32, 0.6: -30, 1.2: 32}, {0: 10, 0.6: -14, 1.2: 10}, {0: 12, 0.6: -18, 1.2: 12}))
    A['vol'] = a(1.2, True, vol)
    plane = dict(vol)
    plane.update(_ailes({0: 5, 2.0: 1, 4.0: 5}, {0: -4}, {0: 6, 2.0: 10, 4.0: 6}))
    plane['corps'] = {'rot': {0: (0, 0, -3), 2.0: (0, 0, 3), 4.0: (0, 0, -3)}}
    avec_pont(plane, {0: (0, 0, 0)})
    A['plane'] = a(4.0, True, plane)
    A['attack'] = a(0.8, False, {
        'cou': {'rot': {0: (0, 0, 0), 0.3: (28, 0, 0), 0.45: (-36, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.45: (28, 0, 0), 0.8: (0, 0, 0)}},
        'bec_bas': {'rot': {0: (0, 0, 0), 0.3: (32, 0, 0), 0.47: (0, 0, 0)}},
    })
    # pique : serres lancees en avant pour saisir
    pique = dict(vol)
    pique.update(_ailes({0: 30, 0.3: 55, 0.6: -20, 1.0: 30}, {0: 0, 0.3: 30, 1.0: 0}, {0: 0}))
    pique['cuisse'] = {'rot': {0: (-75, 0, 0), 0.3: (-115, 0, 0), 0.55: (-25, 0, 0), 1.0: (-60, 0, 0)}}
    pique['tibia'] = {'rot': {0: (40, 0, 0), 0.3: (5, 0, 0), 1.0: (30, 0, 0)}}
    pique['bec_bas'] = {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 0.6: (0, 0, 0)}}
    A['pique'] = a(1.0, False, pique)
    # emporte sa proie : pattes pendantes serrees, battements lourds
    porte = dict(vol)
    porte['cuisse'] = {'rot': {0: (-10, 0, 0)}}
    porte['tibia'] = {'rot': {0: (10, 0, 0)}}
    porte.update(_ailes({0: 40, 0.5: -34, 1.0: 40}, {0: 12, 0.5: -16, 1.0: 12}, {0: 14, 0.5: -20, 1.0: 14}))
    A['porte'] = a(1.0, True, porte)
    A['death'] = a(1.6, 'hold', dict({
        'corps': {'pos': {0: (0, 0, 0), 1.2: (0, -16, 0), 1.6: (0, -16, 0)}, 'rot': {0: (0, 0, 0), 1.2: (0, 0, 70), 1.6: (0, 0, 70)}},
        'cou': {'rot': {0: (0, 0, 0), 1.2: (-50, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (30, 0, 20)}},
        'bec_bas': {'rot': {0: (0, 0, 0), 0.6: (25, 0, 0)}},
    }, **_ailes({0: -10, 1.2: -40})))
    return A
