"""Animations du Chuchoteur des Ombres, grand-duc de monte (memes noms que les dragons pour le moteur Java) :
au sol il se tient penche, ailes croisees sur le dos et la tete qui pivote ; en vol, grands battements lents."""
import chemins_vampires  # noqa: F401
from anims import anim

SIDED = ('aile', 'patte')
ESSAI = {}
REPLI = (-28, 0, 6)     # ailes plaquees contre les flancs, pointes croisees sur la queue


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def fixe(v, L):
    return {0: v, L: v}


def battement(L, haut=110, bas=40):
    return {'aile': {'rot': {0: (0, 0, haut), L * 0.5: (0, 0, bas), L: (0, 0, haut)}},
            'corps': {'pos': {0: (0, 1.0, 0), L * 0.5: (0, -1.0, 0), L: (0, 1.0, 0)}},
            'patte': {'rot': fixe((50, 0, 0), L)},
            'queue': {'rot': fixe((-15, 0, 0), L)}}


def avec(*dicts):
    r = {}
    for d in dicts:
        for k, v in d.items():
            r.setdefault(k, {}).update(v)
    return r


def build():
    A = {}
    if ESSAI:
        A['essai'] = a(1.0, True, ESSAI)
    A['idle'] = a(6.0, True, {
        'tete': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.3: (0, 85, 0), 2.6: (0, 85, 0), 2.9: (6, 0, 0), 3.6: (6, 0, 12), 4.2: (0, 0, 0),
                         4.6: (0, -70, 0), 5.6: (0, -70, 0), 6.0: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 3.0: (0, -0.15, 0), 6.0: (0, 0, 0)}},
        'aile': {'rot': {0: REPLI, 5.0: REPLI, 5.2: (-28, 0, -4), 5.4: REPLI, 6.0: REPLI}},
    })
    A['sit'] = a(4.0, True, {
        'root': {'pos': fixe((0, -1.0, 0), 4.0)},
        'aile': {'rot': fixe(REPLI, 4.0)},
        'tete': {'rot': {0: (10, 0, 0), 2.0: (12, 0, 0), 4.0: (10, 0, 0)}},
    })
    for nom, L, amp in (('walk', 0.9, 30), ('run', 0.55, 45)):
        A[nom] = a(L, True, {
            'patte_l': {'rot': {0: (amp, 0, 0), L / 2: (-amp, 0, 0), L: (amp, 0, 0)}},
            'patte_r': {'rot': {0: (-amp, 0, 0), L / 2: (amp, 0, 0), L: (-amp, 0, 0)}},
            'corps': {'rot': {0: (0, 0, 4), L / 2: (0, 0, -4), L: (0, 0, 4)}, 'pos': {0: (0, 0, 0), L / 4: (0, 0.3, 0), L / 2: (0, 0, 0),
                                                                                     3 * L / 4: (0, 0.3, 0), L: (0, 0, 0)}},
            'aile': {'rot': fixe((-28, 0, 14 if nom == 'run' else 8), L)},
        })
    A['fly'] = a(1.1, True, avec(battement(1.1), {'tete': {'rot': fixe((-20, 0, 0), 1.1)}}))
    A['hover'] = a(0.7, True, avec(battement(0.7, 125, 30), {'root': {'rot': fixe((-30, 0, 0), 0.7)}, 'patte': {'rot': fixe((-20, 0, 0), 0.7)}}))
    A['glide'] = a(2.0, True, {'aile': {'rot': {0: (0, 0, 92), 1.0: (0, 0, 96), 2.0: (0, 0, 92)}}, 'tete': {'rot': fixe((-20, 0, 0), 2.0)},
                               'patte': {'rot': fixe((50, 0, 0), 2.0)}})
    A['flap'] = a(1.0, False, battement(1.0, 125, 30))
    A['buffet'] = a(1.5, False, avec(battement(0.75, 140, 20), {'root': {'rot': {0: (0, 0, 0), 0.4: (-25, 0, 0), 1.2: (-25, 0, 0), 1.5: (0, 0, 0)}}}))
    A['attack'] = a(1.0, False, {
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-25, 0, 0), 0.5: (30, 0, 0), 0.8: (30, 0, 0), 1.0: (0, 0, 0)}},
        'patte_r': {'rot': {0: (0, 0, 0), 0.3: (-70, 0, 0), 0.6: (20, 0, 0), 1.0: (0, 0, 0)}},
        'aile': {'rot': {0: REPLI, 0.3: (0, 0, 60), 0.7: (0, 0, 60), 1.0: REPLI}},
    })
    cri = {
        'tete': {'rot': {0: (0, 0, 0), 0.4: (-25, 0, 0), 2.6: (-25, 0, 0), 3.0: (0, 0, 0)}},
        'aile': {'rot': {0: REPLI, 0.4: (0, 0, 110), 2.6: (0, 0, 110), 3.0: REPLI}},
    }
    A['breath'] = a(3.0, False, cri)
    A['roar'] = a(2.2, False, {
        'tete': {'rot': {0: (0, 0, 0), 0.4: (-30, 0, 0), 1.8: (-30, 0, 0), 2.2: (0, 0, 0)}},
        'aile': {'rot': {0: REPLI, 0.4: (0, 0, 120), 1.8: (0, 0, 120), 2.2: REPLI}},
    })
    A['death'] = a(1.2, 'hold', {
        'root': {'rot': {0: (0, 0, 0), 0.7: (0, 0, 90), 1.2: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.7: (0, -1.5, 0), 1.2: (0, -1.5, 0)}},
        'aile': {'rot': fixe((0, 0, 40), 1.2)},
    })
    return A
