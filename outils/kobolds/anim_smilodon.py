"""Animations du smilodon (format GeckoLib, conventions de anims.py : rx > 0 = le membre part vers l'avant)."""
import chemins  # noqa: F401
from anims import anim

SIDED = ('epaule', 'avpatte', 'main', 'cuisse', 'tibia', 'pied', 'oreille')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def _pas(T, amp, gen, dos=0.0, rebond=0.6):
    """Allure en diagonale : avant gauche avec arriere droite. dos : ondulation du dos (course)."""
    h, q = T / 2, T / 4
    av = {0: (amp, 0, 0), h: (-amp, 0, 0), T: (amp, 0, 0)}
    av_r = {0: (-amp, 0, 0), h: (amp, 0, 0), T: (-amp, 0, 0)}
    # coude / genou qui se plie pendant que la patte revient vers l'avant
    pli = {0: (0, 0, 0), q * 3: (-gen, 0, 0), T: (0, 0, 0)}
    pli_r = {0: (0, 0, 0), q: (-gen, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}
    pli_ar = {0: (0, 0, 0), q: (gen, 0, 0), h: (0, 0, 0), T: (0, 0, 0)}
    pli_ar_r = {0: (0, 0, 0), q * 3: (gen, 0, 0), T: (0, 0, 0)}
    return {
        'epaule': {'rot': av, 'rot_r': av_r},
        'avpatte': {'rot': pli, 'rot_r': pli_r},
        'main': {'rot': {0: (-amp * 0.5, 0, 0), h: (amp * 0.6, 0, 0), T: (-amp * 0.5, 0, 0)},
                 'rot_r': {0: (amp * 0.6, 0, 0), h: (-amp * 0.5, 0, 0), T: (amp * 0.6, 0, 0)}},
        'cuisse': {'rot': av_r, 'rot_r': av},
        'tibia': {'rot': pli_ar, 'rot_r': pli_ar_r},
        'corps': {'pos': {0: (0, 0, 0), q: (0, rebond, 0), h: (0, 0, 0), h + q: (0, rebond, 0), T: (0, 0, 0)},
                  'rot': {0: (dos, 0, 2), h: (-dos, 0, -2), T: (dos, 0, 2)}},
        'cou': {'rot': {0: (2, 3, 0), h: (2, -3, 0), T: (2, 3, 0)}},
        'tete': {'rot': {0: (-2, 0, 0), q: (1, 0, 0), h: (-2, 0, 0), h + q: (1, 0, 0), T: (-2, 0, 0)}},
        'queue1': {'rot': {0: (-6, 10, 0), h: (-6, -10, 0), T: (-6, 10, 0)}},
        'queue2': {'rot': {0: (4, 12, 0), h: (4, -12, 0), T: (4, 12, 0)}},
    }


def _galop(T, amp=42):
    """Galop rassemble : les deux avant ensemble puis les deux arriere, le dos se plie et se tend."""
    h, q = T / 2, T / 4
    return {
        'epaule': {'rot': {0: (amp, 0, 0), h: (-amp, 0, 0), T: (amp, 0, 0)}, 'rot_r': {0: (amp - 10, 0, 0), h: (-amp - 6, 0, 0), T: (amp - 10, 0, 0)}},
        'avpatte': {'rot': {0: (0, 0, 0), h: (0, 0, 0), q * 3: (-50, 0, 0), T: (0, 0, 0)}},
        'main': {'rot': {0: (-20, 0, 0), h: (40, 0, 0), T: (-20, 0, 0)}},
        'cuisse': {'rot': {0: (-amp, 0, 0), h: (amp, 0, 0), T: (-amp, 0, 0)}, 'rot_r': {0: (-amp + 8, 0, 0), h: (amp + 6, 0, 0), T: (-amp + 8, 0, 0)}},
        'tibia': {'rot': {0: (20, 0, 0), q: (40, 0, 0), h: (0, 0, 0), T: (20, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), q: (-30, 0, 0), h: (10, 0, 0), T: (0, 0, 0)}},
        'corps': {'rot': {0: (-8, 0, 0), h: (8, 0, 0), T: (-8, 0, 0)}, 'pos': {0: (0, 0, 0), q: (0, 2.2, 0), h: (0, 0, 0), h + q: (0, 1.0, 0), T: (0, 0, 0)}},
        'cou': {'rot': {0: (10, 0, 0), h: (-4, 0, 0), T: (10, 0, 0)}},
        'tete': {'rot': {0: (-8, 0, 0), h: (4, 0, 0), T: (-8, 0, 0)}},
        'oreille': {'rot': {0: (20, 0, -10)}},
        'queue1': {'rot': {0: (14, 0, 0), h: (-10, 0, 0), T: (14, 0, 0)}},
        'queue2': {'rot': {0: (10, 0, 0), h: (-8, 0, 0), T: (10, 0, 0)}},
    }


def build():
    A = {}
    A['idle'] = a(5.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 2.5: (0, -0.3, 0), 5.0: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.4: (4, 16, 0), 2.4: (4, 16, 0), 3.2: (0, -10, 0), 4.2: (0, -10, 0), 5.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.9: (-26, 0, 0), 3.5: (-26, 0, 0), 3.8: (0, 0, 0), 5.0: (0, 0, 0)}},  # baillement
        'tete': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.9: (14, 0, 0), 3.5: (14, 0, 0), 3.8: (0, 0, 0), 5.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.1: (-12, 0, 10), 1.3: (0, 0, 0), 5.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 2.5: (0, 14, 0), 5.0: (0, 0, 0)}},
        'queue2': {'rot': {0: (0, 0, 0), 2.5: (-10, 20, 0), 5.0: (0, 0, 0)}},
    })
    A['walk'] = a(1.3, True, _pas(1.3, 22, 30))
    A['run'] = a(0.7, True, _pas(0.7, 34, 46, dos=4, rebond=1.4))
    A['sprint'] = a(0.5, True, _galop(0.5))
    # bond (pas de saut du cavalier, ou attaque en bondissant) : pattes avant lancees, arriere tendues
    A['saut'] = a(0.6, 'hold', {
        'corps': {'rot': {0: (10, 0, 0), 0.3: (14, 0, 0), 0.6: (4, 0, 0)}},
        'epaule': {'rot': {0: (-20, 0, 0), 0.25: (60, 0, 0), 0.6: (50, 0, 0)}},
        'avpatte': {'rot': {0: (0, 0, 0), 0.25: (-20, 0, 0), 0.6: (0, 0, 0)}},
        'main': {'rot': {0: (0, 0, 0), 0.25: (-30, 0, 0), 0.6: (-10, 0, 0)}},
        'cuisse': {'rot': {0: (20, 0, 0), 0.25: (-50, 0, 0), 0.6: (-30, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.25: (-20, 0, 0), 0.6: (10, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-40, 0, 0), 0.6: (-30, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.6: (-10, 0, 0)}},
    })
    # coup de sabres : gueule grande ouverte (110 degres comme le vrai), la tete frappe vers le bas, patte qui griffe
    A['attack'] = a(0.8, False, {
        'machoire': {'rot': {0: (0, 0, 0), 0.2: (-70, 0, 0), 0.42: (-70, 0, 0), 0.5: (-10, 0, 0), 0.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.2: (22, 0, 0), 0.42: (26, 0, 0), 0.52: (-24, 0, 0), 0.8: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.2: (10, 0, 0), 0.52: (-14, 0, 0), 0.8: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.2: (0, 1.0, 2.0), 0.52: (0, -0.6, -3.0), 0.8: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.25: (50, 0, 6), 0.52: (-10, 0, 0), 0.8: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
        'main': {'rot': {0: (0, 0, 0), 0.25: (-40, 0, 0), 0.52: (20, 0, 0), 0.8: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
    })
    # rugissement : il se ramasse, leve la tete, gueule beante
    A['cri'] = a(1.6, False, {
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-76, 0, 0), 1.3: (-76, 0, 0), 1.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 1.3: (24, 0, 0), 1.6: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.3: (16, 0, 0), 1.3: (16, 0, 0), 1.6: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.3: (6, 0, 0), 1.3: (6, 0, 0), 1.6: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, -1.2, 1.0), 1.3: (0, -1.2, 1.0), 1.6: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.3: (30, 0, -20), 1.3: (30, 0, -20), 1.6: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 1.3: (-20, 0, 0), 1.6: (0, 0, 0)}},
    })
    A['death'] = a(1.2, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.7: (0, 0, 84), 1.2: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 0.7: (0, -8, 0), 1.2: (0, -9, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.2: (10, 0, 20)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.2: (-24, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 1.2: (30, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 1.2: (-24, 0, 0)}},
    })
    return A


def build_feroce():
    """Meme jeu d'animations, plus lourd : foulees plus courtes, epaules qui roulent, gueule qui gronde au repos."""
    A = build()
    A['walk'] = a(1.5, True, _pas(1.5, 18, 26, dos=2, rebond=0.4))
    w = A['walk']['bones']
    A['idle'] = a(4.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 2.0: (0, -0.5, 0), 4.0: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 2.0: (1.5, 0, 0), 4.0: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 1.0: (-4, 14, 0), 2.0: (-4, 14, 0), 2.6: (-2, -12, 0), 3.4: (-2, -12, 0), 4.0: (0, 0, 0)}},
        # grondement : les babines tremblent, la gueule s'entrouvre un peu plus
        'machoire': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.75: (-12, 0, 0), 2.85: (-8, 0, 0), 2.95: (-12, 0, 0), 3.05: (-8, 0, 0), 3.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.8: (4, 0, 0), 3.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.8: (10, 0, -10), 3.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 12, 0), 1.0: (0, -12, 0), 2.0: (0, 12, 0), 3.0: (0, -12, 0), 4.0: (0, 12, 0)}},
        'queue2': {'rot': {0: (0, 16, 0), 1.0: (0, -16, 0), 2.0: (0, 16, 0), 3.0: (0, -16, 0), 4.0: (0, 16, 0)}},
    })
    return A
