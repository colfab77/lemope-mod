"""Animations du scorpion geant : repos (queue qui ondule), marche et course (pattes en quinconce),
attaque (pinces puis coup de dard), cri (queue dressee, pinces ouvertes), mort (sur le dos... presque)."""
import commun  # noqa
from anims import anim

SIDED = ('pince', 'chela', 'doigt', 'patte1', 'patte2', 'patte3', 'patte4', 'pattebas1', 'pattebas2', 'pattebas3', 'pattebas4')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def pattes(T, amp_y=16, amp_z=14, genou=10):
    """Marche en quinconce : 1 et 3 a gauche avec 2 et 4 a droite."""
    out = {}
    for i in range(1, 5):
        pa = (i % 2 == 1)
        k0, k1, k2 = 0.0, T / 2, T
        av = (0, amp_y, 0)
        ar = (0, -amp_y, 0)
        haut = (0, 0, amp_z)
        g = {}
        d = {}
        # cote gauche
        if pa:
            g = {k0: av, T / 4: (0, 0, amp_z), k1: ar, k2: av}
            d = {k0: ar, k1: av, 3 * T / 4: (0, 0, amp_z), k2: ar}
        else:
            g = {k0: ar, k1: av, 3 * T / 4: (0, 0, amp_z), k2: ar}
            d = {k0: av, T / 4: (0, 0, amp_z), k1: ar, k2: av}
        out['patte%d' % i] = {'rot': g, 'rot_r': d}
        out['pattebas%d' % i] = {'rot': {0: (0, 0, -genou if pa else 0), T / 2: (0, 0, 0 if pa else -genou), T: (0, 0, -genou if pa else 0)}}
    return out


def build():
    A = {}
    A['idle'] = a(3.0, True, {
        'queue1': {'rot': {0: (0, 0, 0), 1.5: (-4, 4, 0), 3.0: (0, 0, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 1.5: (-5, -3, 0), 3.0: (0, 0, 0)}},
        'dard': {'rot': {0: (0, 0, 0), 1.5: (-8, 0, 0), 3.0: (0, 0, 0)}},
        'pince': {'rot': {0: (0, 0, 0), 1.5: (0, 6, 0), 3.0: (0, 0, 0)}},
        'doigt': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (0, 22, 0), 2.4: (0, 0, 0), 3.0: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 1.5: (0, -0.3, 0), 3.0: (0, 0, 0)}},
    })
    w = pattes(0.8)
    w.update({'queue1': {'rot': {0: (0, 4, 0), 0.4: (0, -4, 0), 0.8: (0, 4, 0)}},
              'corps': {'rot': {0: (0, 2, 0), 0.4: (0, -2, 0), 0.8: (0, 2, 0)}}})
    A['walk'] = a(0.8, True, w)
    r = pattes(0.4, amp_y=24, amp_z=20, genou=14)
    r.update({'queue1': {'rot': {0: (8, 0, 0)}}, 'queue2': {'rot': {0: (6, 0, 0)}},
              'pince': {'rot': {0: (0, -14, 0)}}, 'corps': {'pos': {0: (0, 0, 0), 0.2: (0, 0.6, 0), 0.4: (0, 0, 0)}}})
    A['run'] = a(0.4, True, r)
    # pinces qui saisissent, puis le dard frappe par-dessus la tete
    A['attack'] = a(0.7, False, {
        'pince': {'rot': {0: (0, 0, 0), 0.15: (0, 20, 0), 0.3: (0, -12, 0), 0.7: (0, 0, 0)}},
        'doigt': {'rot': {0: (0, 0, 0), 0.15: (0, 30, 0), 0.3: (0, -4, 0), 0.7: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.25: (10, 0, 0), 0.45: (-22, 0, 0), 0.7: (0, 0, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 0.25: (12, 0, 0), 0.45: (-18, 0, 0), 0.7: (0, 0, 0)}},
        'queue4': {'rot': {0: (0, 0, 0), 0.25: (10, 0, 0), 0.45: (-24, 0, 0), 0.7: (0, 0, 0)}},
        'dard': {'rot': {0: (0, 0, 0), 0.25: (16, 0, 0), 0.45: (-36, 0, 0), 0.7: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.45: (-4, 0, 0), 0.7: (0, 0, 0)}},
    })
    A['cri'] = a(1.4, False, {
        'pince': {'rot': {0: (0, 0, 0), 0.3: (-20, 28, 0), 1.1: (-20, 28, 0), 1.4: (0, 0, 0)}},
        'doigt': {'rot': {0: (0, 0, 0), 0.3: (0, 34, 0), 0.6: (0, 0, 0), 0.8: (0, 34, 0), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.4: (-12, 0, 0), 1.1: (-12, 0, 0), 1.4: (0, 0, 0)}},
        'dard': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 0), 0.7: (-10, 0, 0), 0.9: (-20, 0, 0), 1.4: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.4: (-8, 0, 0), 1.1: (-8, 0, 0), 1.4: (0, 0, 0)}},
    })
    m = {'corps': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 70)}, 'pos': {0: (0, 0, 0), 1.0: (0, -4, 0)}},
         'queue1': {'rot': {0: (0, 0, 0), 1.0: (30, 0, 0)}}, 'queue3': {'rot': {0: (0, 0, 0), 1.0: (20, 0, 0)}}}
    for i in range(1, 5):
        m['patte%d' % i] = {'rot': {0: (0, 0, 0), 1.0: (0, 0, 40)}}
        m['pattebas%d' % i] = {'rot': {0: (0, 0, 0), 1.0: (0, 0, -50)}}
    A['death'] = a(1.0, 'hold', m)
    return A
