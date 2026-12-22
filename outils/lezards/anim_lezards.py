"""Animations du peuple des lezards, de leurs montures et de l'hydre (conventions : outils/boss_squelettes/anims.py)."""
import math
import copy
import chemins  # noqa: F401
import anim_fennec
import anim_desert
from anims import anim

SIDED = ('bras', 'avbras', 'main', 'cuisse', 'tibia', 'pied', 'epaule', 'avpatte', 'patte1', 'patte2', 'pattebas1', 'pattebas2', 'collerette')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def seulement(A, os_):
    """Retire les pistes des os que le modele n'a pas (les oreilles des fennecs)."""
    for an in A.values():
        an['bones'] = {k: v for k, v in an['bones'].items() if k in os_}
    return A


# ====================================================================== hommes-lezards
def hommes():
    A = anim_fennec.build()
    for k in ('recharge', 'attack_naginata', 'tir_arc'):
        A.pop(k, None)
    # repos : il respire lourdement, balaie du regard d'un coup sec, la queue serpente
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.3, 0), 4.0: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 2.0: (-3, 0, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.15: (-3, 20, 5), 2.1: (-3, 20, 5), 2.25: (2, -16, -4), 3.3: (2, -16, -4), 3.5: (0, 0, 0), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (4, 0, 0), 2.0: (-5, 0, 0), 2.6: (4, 0, 0), 4.0: (4, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 2.0: (2, 0, 0), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 2.0: (3, 0, 2), 4.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 8, 0), 2.0: (-3, -8, 0), 4.0: (0, 8, 0)}},
        'queue2': {'rot': {0: (0, -5, 0), 1.0: (0, 9, 0), 3.0: (0, -9, 0), 4.0: (0, -5, 0)}},
        'queue3': {'rot': {0: (0, -14, 0), 2.0: (0, 14, 0), 4.0: (0, -14, 0)}},
        'queue4': {'rot': {0: (0, -8, 0), 1.0: (0, -18, 0), 3.0: (0, 18, 0), 4.0: (0, -8, 0)}},
    })

    def pas(T, amp, plie, bond, penche, balance):
        h, q = T / 2, T / 4
        av, ar = (amp, 0, 0), (-amp * 0.9, 0, 0)
        c = {
            'bassin': {'pos': {0: (0, -bond, 0), q: (0, bond * 0.5, 0), h: (0, -bond, 0), h + q: (0, bond * 0.5, 0), T: (0, -bond, 0)},
                       'rot': {0: (0, 5, 1), h: (0, -5, -1), T: (0, 5, 1)}},
            'torse': {'rot': {0: (-penche, -7, 0), h: (-penche, 7, 0), T: (-penche, -7, 0)}},
            'cou': {'rot': {0: (penche * 0.4, 0, 0)}},
            'tete': {'rot': {0: (penche * 0.6 + 1, 2, 0), h: (penche * 0.6 + 1, -2, 0), T: (penche * 0.6 + 1, 2, 0)}},
            'cuisse': {'rot': {0: av, h: ar, T: av}, 'rot_r': {0: ar, h: av, T: ar}},
            'tibia': {'rot': {0: (0, 0, 0), h: (6, 0, 0), h + q: (-plie, 0, 0), T: (0, 0, 0)},
                      'rot_r': {0: (6, 0, 0), q: (-plie, 0, 0), h: (0, 0, 0), T: (6, 0, 0)}},
            'pied': {'rot': {0: (-amp * 0.7, 0, 0), h: (amp * 0.7, 0, 0), h + q: (plie * 0.3, 0, 0), T: (-amp * 0.7, 0, 0)},
                     'rot_r': {0: (amp * 0.7, 0, 0), q: (plie * 0.3, 0, 0), h: (-amp * 0.7, 0, 0), T: (amp * 0.7, 0, 0)}},
            'bras': {'rot': {0: (-balance, 0, 0), h: (balance, 0, 0), T: (-balance, 0, 0)}, 'rot_r': {0: (balance, 0, 0), h: (-balance, 0, 0), T: (balance, 0, 0)}},
        }
        for i, k in ((1, 9), (2, 8), (3, 11), (4, 14)):
            s = 1 if i % 2 else -1
            c['queue%d' % i] = {'rot': {0: (-penche * 0.4 if i == 1 else 0, s * k, 0), h: (-penche * 0.4 if i == 1 else 0, -s * k, 0), T: (-penche * 0.4 if i == 1 else 0, s * k, 0)}}
        return a(T, True, c)
    A['walk'] = pas(1.0, 24, 26, 0.5, 2, 10)
    A['run'] = pas(0.58, 44, 48, 1.1, 16, 26)
    # lance : la pointe s'abaisse, le bras se detend
    A['attack_lance'] = a(0.7, False, {
        'bassin': {'pos': {0: (0, 0, 0), 0.22: (0, -0.6, 1.5), 0.36: (0, -1.0, -3.5), 0.7: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.22: (4, -28, 0), 0.36: (-10, 26, 0), 0.7: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.36: (-24, 0, 10), 0.7: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.22: (-30, 0, 6), 0.36: (68, 0, -6), 0.7: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.22: (36, 0, 0), 0.36: (-34, 0, 0), 0.7: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.22: (-86, 0, 0), 0.36: (-108, 0, 0), 0.5: (-108, 0, 0), 0.7: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.25: (-22, 0, 0), 0.5: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.22: (-6, 16, 0), 0.36: (8, -20, 0), 0.7: (0, 0, 0)}},
    })
    # sarbacane : portee a la gueule (0,3 s), joues gonflees, souffle a 0,55 s
    A['tir'] = a(1.1, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.3: (8, 0, 0), 0.5: (12, 0, 0), 0.56: (2, 0, 0), 0.8: (8, 0, 0), 1.1: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (70, 0, -20), 0.8: (70, 0, -20), 1.1: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.3: (92, 0, -34), 0.8: (92, 0, -34), 1.1: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.8: (10, 0, 0), 1.1: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.3: (-150, 0, 0), 0.8: (-150, 0, 0), 1.1: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 0.5: (10, 0, 0), 0.56: (0, 0, 0), 1.1: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.5: (6, 0, 0), 0.56: (-8, 0, 0), 1.1: (0, 0, 0)}},
    })
    # cri de guerre : buste ouvert, gueule vers le ciel, bras ecartes, la queue fouette
    A['cri'] = a(1.5, False, {
        'bassin': {'pos': {0: (0, 0, 0), 0.25: (0, -1.2, 0), 1.15: (0, -1.2, 0), 1.5: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.2: (-10, 0, 0), 0.4: (20, 0, 0), 1.1: (20, 0, 0), 1.5: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (22, 0, 0), 0.5: (22, 5, 0), 0.6: (22, -5, 0), 0.7: (22, 5, 0), 0.8: (22, -5, 0), 1.1: (22, 0, 0), 1.5: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.35: (-32, 0, 0), 1.1: (-32, 0, 0), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.4: (-10, 0, 40), 1.1: (-10, 0, 40), 1.5: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.25: (-10, 0, 6), 1.15: (-10, 0, 6), 1.5: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.25: (16, 0, 0), 1.15: (16, 0, 0), 1.5: (0, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), 0.25: (-6, 0, 0), 1.15: (-6, 0, 0), 1.5: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.4: (-10, 18, 0), 0.7: (-10, -18, 0), 1.0: (-10, 18, 0), 1.5: (0, 0, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 0.5: (0, 20, 0), 0.8: (0, -20, 0), 1.1: (0, 20, 0), 1.5: (0, 0, 0)}},
    })
    # en selle : jambes ecartees sur les flancs, queue relevee derriere le siege
    A['monte'] = a(2.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 1.0: (0, -0.3, 0), 2.0: (0, 0, 0)}},
        'torse': {'rot': {0: (6, 0, 0), 1.0: (4, 0, 0), 2.0: (6, 0, 0)}},
        'cuisse': {'rot': {0: (62, 0, 34)}}, 'tibia': {'rot': {0: (-26, 0, 0)}},
        'bras': {'rot': {0: (20, 0, 4)}, 'rot_r': {0: (0, 0, 4), 1.0: (4, 0, 4), 2.0: (0, 0, 4)}},
        'arme_g': {'rot': {0: (-20, 0, -4)}},
        'tete': {'rot': {0: (0, 0, 0), 0.7: (0, 12, 0), 1.4: (0, -10, 0), 2.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (-28, 6, 0), 1.0: (-28, -6, 0), 2.0: (-28, 6, 0)}},
        'queue2': {'rot': {0: (20, -8, 0), 1.0: (20, 8, 0), 2.0: (20, -8, 0)}},
        'queue3': {'rot': {0: (20, 10, 0), 1.0: (20, -10, 0), 2.0: (20, 10, 0)}},
    })
    import homme_lezard
    return seulement(A, {b.name for b in homme_lezard.build('jaguar').bones})


# ====================================================================== lezard de guerre
def monture(K):
    A = anim_desert.lezard()
    A['sprint'] = copy.deepcopy(A['run'])
    A['sprint']['bones']['collerette_l'] = {'rotation': {'0.00': {'vector': [0, 14, 0], 'easing': 'easeInOutSine'}}}
    A['sprint']['bones']['collerette_r'] = {'rotation': {'0.00': {'vector': [0, -14, 0], 'easing': 'easeInOutSine'}}}
    # menace : il se dresse sur ses pattes avant, collerette grande ouverte
    C = anim_desert.COLLERETTE
    A['cri'] = a(1.6, False, {
        'collerette': {'rot': {0: (0, 0, 0), 0.25: C, 1.3: C, 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.25: (-38, 0, 0), 1.3: (-38, 0, 0), 1.6: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.3: (13, 0, 0), 1.3: (13, 0, 0), 1.6: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, 1.6, 0), 1.3: (0, 1.6, 0), 1.6: (0, 0, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), 0.3: (-13, 0, -16), 1.3: (-13, 0, -16), 1.6: (0, 0, 0)}},
        'pattebas1': {'rot': {0: (0, 0, 0), 0.3: (0, 0, 16), 1.3: (0, 0, 16), 1.6: (0, 0, 0)}},
        'patte2': {'rot': {0: (0, 0, 0), 0.3: (-13, 0, 0), 1.3: (-13, 0, 0), 1.6: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.3: (-6, 0, 0), 0.6: (-6, 8, 0), 0.9: (-6, -8, 0), 1.3: (-6, 0, 0), 1.6: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.3: (-10, 10, 0), 0.8: (-10, -10, 0), 1.3: (-10, 10, 0), 1.6: (0, 0, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 0.3: (0, 14, 0), 0.8: (0, -14, 0), 1.3: (0, 14, 0), 1.6: (0, 0, 0)}},
    })
    A['saut'] = a(0.8, True, {
        'corps': {'rot': {0: (8, 0, 0), 0.4: (5, 0, 0), 0.8: (8, 0, 0)}},
        'patte1': {'rot': {0: (0, 34, 16)}}, 'patte2': {'rot': {0: (0, -34, 12)}},
        'pattebas1': {'rot': {0: (0, 0, 24)}}, 'pattebas2': {'rot': {0: (0, 0, 24)}},
        'collerette': {'rot': {0: (0, 40, 0), 0.4: (0, 46, 0), 0.8: (0, 40, 0)}},
        'queue1': {'rot': {0: (8, 0, 0), 0.4: (12, 0, 0), 0.8: (8, 0, 0)}},
    })
    for an in A.values():                                             # le modele est agrandi : les deplacements aussi
        for b in an['bones'].values():
            for k in b.get('position', {}).values():
                k['vector'] = [round(x * K, 2) for x in k['vector']]
    return A


# ====================================================================== crapaud-tonnerre
def crapaud():
    A = {}
    gonfle = {'pos': {0: (0, 0, 0), 1.0: (0, -0.8, -1.2), 1.5: (0, 0, 0), 2.2: (0, -0.8, -1.2), 2.7: (0, 0, 0), 4.0: (0, 0, 0)},
              'rot': {0: (0, 0, 0), 1.0: (-9, 0, 0), 1.5: (0, 0, 0), 2.2: (-9, 0, 0), 2.7: (0, 0, 0), 4.0: (0, 0, 0)}}
    A['idle'] = a(4.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 1.0: (0, 0.5, 0), 2.0: (0, 0, 0), 3.0: (0, 0.5, 0), 4.0: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 1.0: (0, 0, -1), 2.0: (0, 0, 0), 3.0: (0, 0, -1), 4.0: (0, 0, 0)}},
        'gorge': gonfle,
        'tete': {'rot': {0: (0, 0, 0), 2.9: (0, 0, 0), 3.1: (-2, 7, 0), 3.7: (-2, 7, 0), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (6, 0, 0), 1.0: (2, 0, 0), 1.5: (6, 0, 0), 4.0: (6, 0, 0)}},
    })
    T = 1.2                                                           # marche lourde en diagonale
    av, ar = (16, 0, 0), (-14, 0, 0)
    A['walk'] = a(T, True, {
        'corps': {'pos': {0: (0, 0, 0), T / 4: (0, 0.9, 0), T / 2: (0, 0, 0), 3 * T / 4: (0, 0.9, 0), T: (0, 0, 0)},
                  'rot': {0: (0, 4, 2), T / 2: (0, -4, -2), T: (0, 4, 2)}},
        'tete': {'rot': {0: (0, -3, -1), T / 2: (0, 3, 1), T: (0, -3, -1)}},
        'gorge': {'rot': {0: (0, 0, 0), T / 2: (-4, 0, 0), T: (0, 0, 0)}},
        'epaule': {'rot': {0: av, T / 2: ar, 3 * T / 4: (4, 0, 10), T: av}, 'rot_r': {0: ar, T / 4: (4, 0, 10), T / 2: av, T: ar}},
        'main': {'rot': {0: (-16, 0, 0), T / 2: (14, 0, 0), T: (-16, 0, 0)}, 'rot_r': {0: (14, 0, 0), T / 2: (-16, 0, 0), T: (14, 0, 0)}},
        'cuisse': {'rot': {0: ar, T / 4: (4, 0, 6), T / 2: av, T: ar}, 'rot_r': {0: av, T / 2: ar, 3 * T / 4: (4, 0, 6), T: av}},
        'pied': {'rot': {0: (14, 0, 0), T / 2: (-16, 0, 0), T: (14, 0, 0)}, 'rot_r': {0: (-16, 0, 0), T / 2: (14, 0, 0), T: (-16, 0, 0)}},
    })

    def bonds(T, haut):
        """Tasse (0), detente (0,3 T), en l'air (0,55 T), reception (T)."""
        return a(T, True, {
            'corps': {'pos': {0: (0, -1.4, 0), 0.3 * T: (0, haut * 0.6, 0), 0.55 * T: (0, haut, 0), 0.85 * T: (0, 0, 0), T: (0, -1.4, 0)},
                      'rot': {0: (0, 0, 0), 0.3 * T: (16, 0, 0), 0.6 * T: (2, 0, 0), 0.8 * T: (-10, 0, 0), T: (0, 0, 0)}},
            'tete': {'rot': {0: (0, 0, 0), 0.3 * T: (-8, 0, 0), 0.8 * T: (8, 0, 0), T: (0, 0, 0)}},
            'epaule': {'rot': {0: (0, 0, 6), 0.3 * T: (-30, 0, 0), 0.7 * T: (44, 0, 6), 0.88 * T: (18, 0, 4), T: (0, 0, 6)}},
            'avpatte': {'rot': {0: (0, 0, 0), 0.3 * T: (-22, 0, 0), 0.7 * T: (10, 0, 0), T: (0, 0, 0)}},
            'cuisse': {'rot': {0: (4, 0, 0), 0.3 * T: (-58, 0, 0), 0.5 * T: (-64, 0, 0), 0.85 * T: (10, 0, 0), T: (4, 0, 0)}},
            'tibia': {'rot': {0: (0, 0, 0), 0.3 * T: (44, 0, 0), 0.5 * T: (30, 0, 0), 0.85 * T: (0, 0, 0), T: (0, 0, 0)}},
            'pied': {'rot': {0: (-4, 0, 0), 0.3 * T: (-46, 0, 0), 0.5 * T: (-70, 0, 0), 0.85 * T: (0, 0, 0), T: (-4, 0, 0)}},
            'gorge': {'rot': {0: (-8, 0, 0), 0.4 * T: (4, 0, 0), T: (-8, 0, 0)}},
        })
    A['run'] = bonds(0.75, 7)
    A['sprint'] = bonds(0.6, 11)
    A['saut'] = a(0.8, True, {
        'corps': {'rot': {0: (12, 0, 0), 0.4: (9, 0, 0), 0.8: (12, 0, 0)}},
        'epaule': {'rot': {0: (40, 0, 14)}}, 'avpatte': {'rot': {0: (14, 0, 0)}},
        'cuisse': {'rot': {0: (-62, 0, 6)}}, 'tibia': {'rot': {0: (34, 0, 0)}}, 'pied': {'rot': {0: (-66, 0, 0)}},
        'gorge': {'rot': {0: (-10, 0, 0), 0.4: (-4, 0, 0), 0.8: (-10, 0, 0)}},
    })
    # la langue claque : gueule grande ouverte, elle part a trois blocs et revient
    A['attack'] = a(0.6, False, {
        'corps': {'pos': {0: (0, 0, 0), 0.12: (0, 0, 2), 0.25: (0, 0, -2.5), 0.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.15: (14, 0, 0), 0.4: (10, 0, 0), 0.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.15: (-26, 0, 0), 0.42: (-26, 0, 0), 0.55: (0, 0, 0)}},
        'langue': {'pos': {0: (0, 0, 0), 0.15: (0, 0, 0), 0.27: (0, 1, -7), 0.33: (0, 1, -7), 0.45: (0, 0, 0), 0.6: (0, 0, 0)},
                   'rot': {0: (0, 0, 0), 0.15: (0, 0, 0), 0.27: (22, 0, 0), 0.33: (22, 0, 0), 0.45: (0, 0, 0)}},
        'langue2': {'pos': {0: (0, 0, 0), 0.15: (0, 0, 0), 0.27: (0, 0, -10), 0.33: (0, 0, -10), 0.45: (0, 0, 0), 0.6: (0, 0, 0)}},
        'langue3': {'pos': {0: (0, 0, 0), 0.15: (0, 0, 0), 0.27: (0, 0, -10), 0.33: (0, 0, -10), 0.45: (0, 0, 0), 0.6: (0, 0, 0)}},
    })
    # croassement-tonnerre : la gorge enfle, puis la gueule lache l'onde
    A['cri'] = a(1.6, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.6: (8, 0, 0), 0.75: (-3, 0, 0), 1.2: (-3, 0, 0), 1.6: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.6: (-8, 0, 0), 0.75: (3, 0, 0), 1.2: (3, 0, 0), 1.6: (0, 0, 0)}},
        'gorge': {'pos': {0: (0, 0, 0), 0.6: (0, -2.0, -3.4), 0.72: (0, 0, 0), 1.6: (0, 0, 0)}, 'rot': {0: (0, 0, 0), 0.6: (-16, 0, 0), 0.72: (0, 0, 0), 1.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (4, 0, 0), 0.75: (16, 0, 0), 0.85: (14, 2, 0), 0.95: (16, -2, 0), 1.05: (14, 2, 0), 1.2: (16, 0, 0), 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (6, 0, 0), 0.6: (6, 0, 0), 0.72: (-30, 0, 0), 1.2: (-30, 0, 0), 1.6: (6, 0, 0)}},
    })
    A['death'] = a(1.3, 'hold', {
        'corps': {'pos': {0: (0, 0, 0), 0.3: (0, 4, 0), 0.9: (0, 13, 0), 1.3: (0, 12, 0)}, 'rot': {0: (0, 0, 0), 0.3: (0, 0, 30), 0.9: (0, 0, 172), 1.3: (0, 0, 172)}},
        'epaule': {'rot': {0: (0, 0, 0), 1.3: (30, 0, 20)}}, 'cuisse': {'rot': {0: (0, 0, 0), 1.3: (-30, 0, 16)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-24, 0, 0), 1.3: (-16, 0, 0)}},
        'langue': {'pos': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.3: (0, 0, -6)}},
    })
    return A


# ====================================================================== hydre
N, V = range(1, 6), range(1, 5)


def _cous(T, rx=2.2, ry=4.0, tete=5.0, tours=1, n=8):
    """Les cinq cous ondulent chacun a son rythme ; la boucle se referme (nombre entier de tours)."""
    out = {}
    for c in N:
        ph = c * 1.9
        for v in V:
            r = {}
            for i in range(n * tours + 1):
                t = T * i / (n * tours)
                w = 2 * math.pi * tours * t / T + ph - v * 0.7
                r[round(t, 3)] = (round(math.sin(w) * rx, 2), round(math.cos(w * 1.0 + 0.6) * ry, 2), 0)
            out['cou%d_%d' % (c, v)] = {'rot': r}
        out['tete%d' % c] = {'rot': {round(T * i / (n * tours), 3): (round(-math.sin(2 * math.pi * i / n + ph) * tete, 2), round(-math.cos(2 * math.pi * i / n + ph) * tete, 2), 0)
                                     for i in range(n * tours + 1)}}
        out['machoire%d' % c] = {'rot': {round(T * i / (n * tours), 3): (round(8 + 7 * math.sin(4 * math.pi * i / n + ph), 2), 0, 0) for i in range(n * tours + 1)}}
    return out


def _queue(T, ry, rx=0.0, dec=0.8):
    out = {}
    for i in range(1, 7):
        k = ry * (0.6 + 0.12 * i)
        out['queue%d' % i] = {'rot': {round(T * j / 8, 3): (round(math.sin(4 * math.pi * j / 8 - i * dec) * rx, 2), round(math.sin(2 * math.pi * j / 8 - i * dec) * k, 2), 0) for j in range(9)}}
    return out


def _frappe(c, t0, t1, t2, fin, allonge):
    """Le cou c se ramasse (t0), se detend en claquant (t1) et revient (fin)."""
    o = {}
    for v, (recul, detente) in enumerate(((10, -allonge), (12, -allonge * 0.9), (-8, allonge * 0.35), (-14, allonge * 0.55)), 1):
        o['cou%d_%d' % (c, v)] = {'rot': {0: (0, 0, 0), t0: (recul, 0, 0), t1: (detente, 0, 0), t2: (detente * 0.9, 0, 0), fin: (0, 0, 0)}}
    o['tete%d' % c] = {'rot': {0: (0, 0, 0), t0: (14, 0, 0), t1: (allonge * 0.5, 0, 0), t2: (allonge * 0.4, 0, 0), fin: (0, 0, 0)}}
    o['machoire%d' % c] = {'rot': {0: (0, 0, 0), t0: (-22, 0, 0), t1 - 0.03: (-26, 0, 0), t1 + 0.06: (22, 0, 0), t2: (22, 0, 0), fin: (0, 0, 0)}}
    return o


def _pattes(T, amp, lev):
    av, ar = (amp, 0, 0), (-amp, 0, 0)
    out = {}
    for h, m, p, inv in (('epaule', 'avpatte', 'main', False), ('cuisse', 'tibia', 'pied', True)):
        A_ = {0: av, T / 2: ar, 3 * T / 4: (0, 0, 3), T: av}
        B_ = {0: ar, T / 4: (0, 0, 3), T / 2: av, T: ar}
        p1 = {0: (0, 0, 0), T / 2: (0, 0, 0), 3 * T / 4: (-lev, 0, 0), T: (0, 0, 0)}
        p2 = {0: (0, 0, 0), T / 4: (-lev, 0, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}
        q1 = {0: (-amp, 0, 0), T / 2: (amp, 0, 0), 3 * T / 4: (lev * 0.7, 0, 0), T: (-amp, 0, 0)}
        q2 = {0: (amp, 0, 0), T / 4: (lev * 0.7, 0, 0), T / 2: (-amp, 0, 0), T: (amp, 0, 0)}
        if inv:
            A_, B_, p1, p2, q1, q2 = B_, A_, p2, p1, q2, q1
        out[h] = {'rot': A_, 'rot_r': B_}
        out[m] = {'rot': p1, 'rot_r': p2}
        out[p] = {'rot': q1, 'rot_r': q2}
    return out


def hydre():
    A = {}
    T = 6.0
    r = _cous(T)
    r.update(_queue(T, 5))
    r['corps'] = {'pos': {0: (0, 0, 0), 1.5: (0, 0.8, 0), 3.0: (0, 0, 0), 4.5: (0, 0.8, 0), 6.0: (0, 0, 0)}}
    A['idle'] = a(T, True, r)
    for nom, T, amp, lev in (('walk', 2.4, 13, 22), ('run', 1.5, 17, 28)):
        r = _cous(T, 3.0, 4.0, 5.0)
        r.update(_queue(T, 8))
        r.update(_pattes(T, amp, lev))
        r['corps'] = {'pos': {0: (0, 0, 0), T / 4: (0, 2.0, 0), T / 2: (0, 0, 0), 3 * T / 4: (0, 2.0, 0), T: (0, 0, 0)},
                      'rot': {0: (0, 2.5, 1.5), T / 2: (0, -2.5, -1.5), T: (0, 2.5, 1.5)}}
        A[nom] = a(T, True, r)
    # morsures : trois tetes, l'une apres l'autre
    F = 1.5
    r = {}
    r.update(_frappe(3, 0.3, 0.45, 0.6, F, 22))
    r.update(_frappe(2, 0.5, 0.7, 0.85, F, 21))
    r.update(_frappe(4, 0.7, 0.95, 1.1, F, 15))
    r['corps'] = {'pos': {0: (0, 0, 0), 0.3: (0, 0, 4), 0.5: (0, -2, -5), 1.0: (0, -2, -5), F: (0, 0, 0)}}
    A['morsure'] = a(F, False, r)
    # souffle d'acide : les cous se dressent, les gorges s'allument, puis les cinq gueules balaient devant elles
    F = 3.0
    r = {}
    for c in N:
        s = {1: 1, 2: 0.5, 3: 0, 4: -0.5, 5: -1}[c]
        for v in V:
            k = 1 if v < 3 else -0.45
            b = {0: (0, 0, 0), 0.7: (7 * k, s * 3, 0), 1.0: (-8 * k, -s * 4, 0)}
            for j in range(5):
                b[round(1.3 + j * 0.3, 2)] = (-8 * k, -s * 4 + (4 if j % 2 else -4), 0)
            b[F] = (0, 0, 0)
            r['cou%d_%d' % (c, v)] = {'rot': b}
        r['tete%d' % c] = {'rot': {0: (0, 0, 0), 0.7: (18, 0, 0), 1.0: (2, 0, 0), 2.5: (2, 0, 0), F: (0, 0, 0)}}
        r['machoire%d' % c] = {'rot': {0: (0, 0, 0), 0.7: (16, 0, 0), 0.95: (-20, 0, 0), 2.5: (-20, 0, 0), F: (0, 0, 0)}}
    r['corps'] = {'rot': {0: (0, 0, 0), 0.7: (3, 0, 0), 1.0: (-2, 0, 0), 2.5: (-2, 0, 0), F: (0, 0, 0)}}
    A['souffle'] = a(F, False, r)
    # coup de queue : elle s'enroule d'un cote puis balaie toute la largeur
    F = 1.6
    r = {'corps': {'rot': {0: (0, 0, 0), 0.5: (0, -16, 0), 0.85: (0, 26, 0), 1.1: (0, 26, 0), F: (0, 0, 0)}}}
    for i in range(1, 7):
        r['queue%d' % i] = {'rot': {0: (0, 0, 0), 0.5: (0, 13, 0), 0.7: (0, 6, 0), 0.9: (0, -20, 0), 1.1: (0, -14, 0), F: (0, 0, 0)}}
    A['queue'] = a(F, False, r)
    # cri : elle se cabre, les cinq gueules hurlent au ciel
    F = 2.6
    r = {'corps': {'rot': {0: (0, 0, 0), 0.5: (-3, 0, 0), 0.8: (6, 0, 0), 2.0: (6, 0, 0), F: (0, 0, 0)}}}
    for x in ('epaule', 'cuisse'):
        r[x] = {'rot': {0: (0, 0, 0), 0.5: (3, 0, 0), 0.8: (-6, 0, 0), 2.0: (-6, 0, 0), F: (0, 0, 0)}}
    for c in N:
        s = {1: 1, 2: 0.6, 3: 0, 4: -0.6, 5: -1}[c]
        for v in V:
            b = {0: (0, 0, 0), 0.5: (-4, 0, 0), 0.8: (6 if v < 3 else 2, -s * 5, 0)}
            for j in range(5):
                b[round(1.0 + j * 0.2, 2)] = (6 if v < 3 else 2, -s * 5 + (2 if (j + c) % 2 else -2), 0)
            b[F] = (0, 0, 0)
            r['cou%d_%d' % (c, v)] = {'rot': b}
        r['tete%d' % c] = {'rot': {0: (0, 0, 0), 0.5: (-10, 0, 0), 0.8: (30, 0, 0), 2.0: (30, 0, 0), F: (0, 0, 0)}}
        r['machoire%d' % c] = {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 0.8: (-22, 0, 0), 2.0: (-22, 0, 0), F: (0, 0, 0)}}
    A['cri'] = a(F, False, r)
    # mort : les cous retombent l'un apres l'autre, le corps s'affaisse
    F = 4.0
    r = {'corps': {'pos': {0: (0, 0, 0), 1.6: (0, -3, 0), 2.6: (0, -11, 0), 4.0: (0, -11, 0)}, 'rot': {0: (0, 0, 0), 1.6: (4, 0, 0), 2.6: (0, 0, 7), 4.0: (0, 0, 7)}},
         'epaule': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 2.6: (30, 0, 34), 4.0: (30, 0, 34)}},
         'avpatte': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 2.6: (30, 0, 0), 4.0: (30, 0, 0)}},
         'cuisse': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 2.6: (-20, 0, 34), 4.0: (-20, 0, 34)}},
         'tibia': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 2.6: (-20, 0, 0), 4.0: (-20, 0, 0)}}}
    for c, t in ((1, 0.4), (5, 0.8), (4, 1.2), (2, 1.6), (3, 2.0)):
        # rampe : le cou se dresse une derniere fois puis bascule vers le sol
        bas = {1: (-26, -30, 12, 14), 5: (-22, -10, 12, 12), 4: (-30, -24, 8, 16), 2: (-32, -34, 6, 14), 3: (-36, -36, 4, 14)}[c]
        for v in V:
            r['cou%d_%d' % (c, v)] = {'rot': {0: (0, 0, 0), t: (8, 0, 0), t + 1.0: (bas[v - 1], 0, 0), t + 1.15: (bas[v - 1] * 0.94, 0, 0), t + 1.3: (bas[v - 1], 0, 0)}}
        r['tete%d' % c] = {'rot': {0: (0, 0, 0), t: (24, 0, 0), t + 1.0: (6, 0, 14 if c % 2 else -14), 4.0: (6, 0, 14 if c % 2 else -14)}}
        r['machoire%d' % c] = {'rot': {0: (0, 0, 0), t: (-16, 0, 0), t + 1.0: (10, 0, 0), 4.0: (10, 0, 0)}}
    for i in range(1, 7):
        r['queue%d' % i] = {'rot': {0: (0, 0, 0), 1.0: (0, 8, 0), 2.6: (0, 5 if i % 2 else -3, 0)}}
    A['death'] = a(F, 'hold', r)
    return A
