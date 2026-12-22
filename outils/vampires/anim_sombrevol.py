"""Animations de Sombrevol (memes noms que les dragons pour le moteur Java).
Au sol : ailes repliees le long du corps comme une cape ; en vol : grands battements lents."""
import chemins_vampires  # noqa: F401
from anims import anim

SIDED = ('bras', 'avbras', 'doigt1', 'doigt2', 'doigt3', 'doigt4', 'patte', 'oreille')
ESSAI = {}
SOL = -6.0          # le modele est pose pattes en l air : on le descend au sol


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def fixe(v, L):
    return {0: v, L: v}


def replie(L, z=-25, souffle=0.0):
    """Ailes repliees le long du corps (tenue au sol)."""
    return {
        'bras': {'rot': {0: (0, -70, z), L / 2: (0, -70, z - souffle), L: (0, -70, z)}},
        'avbras': {'rot': fixe((0, 155, 0), L)},
        'doigt1': {'rot': fixe((0, -165, 0), L)},
        'doigt2': {'rot': fixe((0, -170, 0), L)},
        'doigt3': {'rot': fixe((0, -172, 0), L)},
        'doigt4': {'rot': fixe((0, -168, 0), L)},
    }


def battement(L, haut=34, bas=-38, pli=18):
    """Un battement d'ailes complet : on leve (ailes un peu pliees), on abat (ailes tendues)."""
    return {
        'bras': {'rot': {0: (0, 0, haut), L * 0.5: (0, 6, bas), L: (0, 0, haut)}},
        'avbras': {'rot': {0: (0, -pli, 10), L * 0.5: (0, 0, -8), L: (0, -pli, 10)}},
        'doigt1': {'rot': {0: (0, -pli, 6), L * 0.5: (0, 0, -6), L: (0, -pli, 6)}},
        'doigt2': {'rot': {0: (0, -pli * 0.8, 6), L * 0.5: (0, 0, -6), L: (0, -pli * 0.8, 6)}},
        'doigt3': {'rot': {0: (0, -pli * 0.5, 4), L * 0.5: (0, 0, -4), L: (0, -pli * 0.5, 4)}},
        'doigt4': {'rot': {0: (0, 0, 2), L: (0, 0, 2)}},
    }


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
    A['idle'] = a(4.0, True, avec(replie(4.0, souffle=4), {
        'root': {'pos': fixe((0, SOL, 0), 4.0)},
        'corps': {'pos': {0: (0, 0, 0), 2.0: (0, 0.4, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (0, 25, 0), 2.0: (0, 25, 0), 2.6: (-10, -20, 0), 3.4: (-10, -20, 0), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 2.8: (0, 0, 0), 2.9: (0, 0, -10), 3.0: (0, 0, 0), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (-10, 0, 0), 4.0: (-10, 0, 0)}},
    }))
    A['sit'] = a(4.0, True, avec(replie(4.0, z=-35, souffle=3), {
        'root': {'pos': fixe((0, SOL - 3, 0), 4.0)},
        'patte': {'rot': fixe((-50, 0, 0), 4.0)},
        'machoire': {'rot': fixe((-14, 0, 0), 4.0)},
        'tete': {'rot': {0: (8, 0, 0), 2.0: (10, 0, 0), 4.0: (8, 0, 0)}},
    }))
    for nom, L, amp in (('walk', 1.0, 22), ('run', 0.6, 34)):
        A[nom] = a(L, True, avec(replie(L, z=-30), {
            'root': {'pos': {0: (0, SOL, 0), L / 4: (0, SOL + 0.8, 0), L / 2: (0, SOL, 0), 3 * L / 4: (0, SOL + 0.8, 0), L: (0, SOL, 0)}},
            'patte_l': {'rot': {0: (amp, 0, 0), L / 2: (-amp, 0, 0), L: (amp, 0, 0)}},
            'patte_r': {'rot': {0: (-amp, 0, 0), L / 2: (amp, 0, 0), L: (-amp, 0, 0)}},
            'bras_l': {'rot': {0: (0, -70, -25), L / 2: (0, -55, -35), L: (0, -70, -25)}},
            'bras_r': {'rot': {0: (0, -55, -35), L / 2: (0, -70, -25), L: (0, -55, -35)}},
            'corps': {'rot': {0: (0, 0, 3), L / 2: (0, 0, -3), L: (0, 0, 3)}},
        }))
    vol = {
        'corps': {'pos': {0: (0, -1.5, 0), 0.6: (0, 1.5, 0), 1.2: (0, -1.5, 0)}},
        'patte': {'rot': fixe((60, 0, 0), 1.2)},
        'tete': {'rot': fixe((-6, 0, 0), 1.2)},
        'oreille': {'rot': fixe((-30, 0, 0), 1.2)},
    }
    A['fly'] = a(1.2, True, avec(battement(1.2), vol))
    A['hover'] = a(0.7, True, avec(battement(0.7, 48, -46, 26), vol, {
        'root': {'rot': fixe((-38, 0, 0), 0.7)},
        'tete': {'rot': fixe((30, 0, 0), 0.7)},
        'patte': {'rot': fixe((10, 0, 0), 0.7)},
    }))
    A['glide'] = a(2.0, True, avec(vol, {
        'bras': {'rot': {0: (0, 0, 4), 1.0: (0, 0, 8), 2.0: (0, 0, 4)}},
        'corps': {'pos': fixe((0, 0, 0), 2.0)},
    }))
    A['flap'] = a(1.0, False, battement(1.0, 50, -50, 20))
    A['buffet'] = a(1.5, False, avec(battement(0.75, 60, -60, 10), {
        'root': {'rot': {0: (0, 0, 0), 0.4: (-30, 0, 0), 1.2: (-30, 0, 0), 1.5: (0, 0, 0)}},
    }))
    A['attack'] = a(1.1, False, {
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-25, 0, 0), 0.5: (20, 0, 0), 0.8: (20, 0, 0), 1.1: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (25, 0, 0), 0.5: (-12, 0, 0), 1.1: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.5: (0, 0, -4), 1.1: (0, 0, 0)}},
    })
    # cri de chauve-souris : gueule grande ouverte, oreilles plaquees, ailes a demi ouvertes
    cri = {
        'tete': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 0), 2.6: (-20, 0, 0), 3.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.4: (32, 0, 0), 2.6: (32, 0, 0), 3.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.4: (-35, 0, 0), 2.6: (-35, 0, 0), 3.0: (0, 0, 0)}},
    }
    A['breath'] = a(3.0, False, cri)
    A['roar'] = a(2.2, False, avec({k: v for k, v in cri.items()}, {
        'bras': {'rot': {0: (0, 0, 0), 0.4: (0, -10, 40), 1.8: (0, -10, 40), 2.2: (0, 0, 0)}},
    }))
    A['death'] = a(1.4, 'hold', avec(replie(1.4, z=-10), {
        'root': {'pos': {0: (0, SOL, 0), 0.8: (0, SOL - 2, 0), 1.4: (0, SOL - 2, 0)},
                 'rot': {0: (0, 0, 0), 0.8: (0, 0, 80), 1.4: (0, 0, 80)}},
        'machoire': {'rot': fixe((20, 0, 0), 1.4)},
    }))
    return A
