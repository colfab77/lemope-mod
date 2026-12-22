"""Animations du clan de Noel : celles des elfes (marche, course, marteau, arc, sort, mort) + les leurs.

rx > 0 : un membre qui pend part vers l'avant ; cote droit = miroir du gauche, sauf 'rot_r'.
"""
import copy
import chemins_noel  # noqa: F401
import anim_elfe
from anim_rat import a

Z = (0, 0, 0)
FOUET = ['fouet%d' % i for i in range(1, 7)]


def _base(oreilles=False):
    A = anim_elfe.build()
    garde = ('idle', 'walk', 'run', 'attack', 'attack_marteau', 'attack_naginata', 'bloque', 'sort', 'tir_arc', 'cri', 'death')
    A = {k: copy.deepcopy(v) for k, v in A.items() if k in garde}
    for an in A.values():
        if not oreilles:
            for o in ('oreille_l', 'oreille_r'):
                an['bones'].pop(o, None)
    A['salut'] = a(2.0, False, {
        'torse': {'rot': {0: Z, 0.6: (-20, 0, 0), 1.4: (-20, 0, 0), 2.0: Z}},
        'tete': {'rot': {0: Z, 0.6: (-8, 0, 0), 1.4: (-8, 0, 0), 2.0: Z}},
        'bras': {'rot': {0: Z, 0.6: (50, -30, 0), 1.4: (50, -30, 0), 2.0: Z}, 'rot_r': {0: Z, 2.0: Z}},
    })
    return A


def _cape(A, os_='cape'):
    """La cape flotte avec la marche (autre rythme au repos)."""
    for n, k in (('idle', 2), ('walk', 12), ('run', 26)):
        T = A[n]['animation_length']
        A[n]['bones'].update(a(T, True, {os_: {'rot': {0: (k, 0, 0), T / 2: (k * 1.4 + 1, 0, 0), T: (k, 0, 0)}}})['bones'])
    return A


def pere():
    A = _cape(_base())
    # lourd : il s'appuie sur le marteau, la hotte pese
    A['idle'] = a(5.0, True, {
        'bassin': {'pos': {0: Z, 2.5: (0, -0.25, 0), 5.0: Z}},
        'torse': {'rot': {0: (-3, 0, 0), 2.5: (-1, 0, 1), 5.0: (-3, 0, 0)}},
        'tete': {'rot': {0: Z, 1.4: (0, 18, 0), 2.4: (0, 18, 0), 3.4: (-4, -14, 0), 4.4: (-4, -14, 0), 5.0: Z}},
        'machoire': {'rot': {0: Z, 2.5: (-3, 0, 0), 5.0: Z}},
        'bras': {'rot': {0: (0, 0, 4), 2.5: (-2, 0, 6), 5.0: (0, 0, 4)}},
        'cape': {'rot': {0: (2, 0, 0), 2.5: (4, 0, 0), 5.0: (2, 0, 0)}},
        'hotte': {'rot': {0: Z, 2.5: (-2, 0, 0), 5.0: Z}},
    })
    # coup de carillon : le marteau monte a deux mains puis ecrase le sol (choc a 0,7 s)
    A['carillon'] = a(1.6, False, {
        'bassin': {'pos': {0: Z, 0.45: (0, 0.6, 0), 0.7: (0, -3.4, 0), 1.2: (0, -3.4, 0), 1.6: Z}},
        'torse': {'rot': {0: Z, 0.45: (22, 0, 0), 0.7: (-38, 0, 0), 1.2: (-38, 0, 0), 1.6: Z}},
        'tete': {'rot': {0: Z, 0.45: (-10, 0, 0), 0.7: (26, 0, 0), 1.2: (26, 0, 0), 1.6: Z}},
        'machoire': {'rot': {0: Z, 0.45: (-16, 0, 0), 0.8: (-16, 0, 0), 1.6: Z}},
        'bras': {'rot': {0: Z, 0.45: (150, -24, 0), 0.7: (62, -24, 0), 1.2: (62, -24, 0), 1.6: Z}},
        'avbras': {'rot': {0: Z, 0.45: (20, 0, 0), 0.7: (-30, 0, 0), 1.2: (-30, 0, 0), 1.6: Z}},
        'cuisse': {'rot': {0: Z, 0.7: (34, 0, 0), 1.2: (34, 0, 0), 1.6: Z}, 'rot_r': {0: Z, 0.7: (-10, 0, 0), 1.2: (-10, 0, 0), 1.6: Z}},
        'tibia': {'rot': {0: Z, 0.7: (-34, 0, 0), 1.2: (-34, 0, 0), 1.6: Z}},
        'arme': {'rot': {0: Z, 0.45: (40, 0, 0), 0.7: (-58, 0, 0), 1.2: (-58, 0, 0), 1.6: Z}},
    })
    # pluie de cadeaux : il plonge la main dans la hotte et jette une brassee vers le ciel
    A['pluie'] = a(1.6, False, {
        'torse': {'rot': {0: Z, 0.5: (4, -24, 0), 0.9: (-10, 24, 0), 1.6: Z}},
        'tete': {'rot': {0: Z, 0.9: (16, 0, 0), 1.6: Z}},
        'machoire': {'rot': {0: Z, 0.8: (-20, 0, 0), 1.2: (-20, 0, 0), 1.6: Z}},
        'bras': {'rot': {0: Z, 0.5: (170, 0, -20), 0.9: (110, 0, 40), 1.2: (110, 0, 40), 1.6: Z}, 'rot_r': {0: Z, 1.6: Z}},
        'avbras': {'rot': {0: Z, 0.5: (70, 0, 0), 0.9: (-30, 0, 0), 1.6: Z}, 'rot_r': {0: Z, 1.6: Z}},
        'hotte': {'rot': {0: Z, 0.5: (-10, 0, 0), 0.9: (8, 0, 0), 1.6: Z}},
    })
    return A


def mere():
    A = _cape(_base())
    A['idle'] = a(6.0, True, {
        'bassin': {'pos': {0: Z, 3.0: (0, -0.12, 0), 6.0: Z}},
        'torse': {'rot': {0: (1, 0, 0), 3.0: (2, 0, 1), 6.0: (1, 0, 0)}},
        'tete': {'rot': {0: Z, 1.6: (2, 16, 0), 2.6: (2, 16, 0), 3.8: (0, -14, 0), 4.8: (0, -14, 0), 6.0: Z}},
        'bras': {'rot': {0: (2, 0, 0), 6.0: (2, 0, 0)}, 'rot_r': {0: (14, 0, 6), 3.0: (15, 0, 7), 6.0: (14, 0, 6)}},
        'arme': {'rot': {0: (28, 0, 0), 3.0: (30, 0, 0), 6.0: (28, 0, 0)}},
        'cheveux': {'rot': {0: Z, 3.0: (3, 0, 2), 6.0: Z}},
        'cape': {'rot': {0: (2, 0, 0), 3.0: (4, 0, 0), 6.0: (2, 0, 0)}},
    })
    # tempete : le sceptre se dresse, l'etoile s'embrase, puis s'abaisse vers la cible (a 0,7 s)
    A['sort'] = a(1.5, False, {
        'torse': {'rot': {0: Z, 0.5: (12, 0, 0), 0.75: (-14, 0, 0), 1.5: Z}},
        'tete': {'rot': {0: Z, 0.5: (12, 0, 0), 0.75: (4, 0, 0), 1.5: Z}},
        'bras': {'rot': {0: Z, 0.5: (70, 0, 50), 0.75: (60, 0, 20), 1.1: (60, 0, 20), 1.5: Z}, 'rot_r': {0: Z, 0.5: (130, 0, 14), 0.75: (66, 0, 0), 1.1: (66, 0, 0), 1.5: Z}},
        'avbras': {'rot': {0: Z, 1.5: Z}, 'rot_r': {0: Z, 0.5: (10, 0, 0), 0.75: (-34, 0, 0), 1.1: (-34, 0, 0), 1.5: Z}},
        'arme': {'rot': {0: Z, 0.5: (-78, 0, 0), 0.75: (12, 0, 0), 1.1: (12, 0, 0), 1.5: Z}},
        'cape': {'rot': {0: Z, 0.75: (18, 0, 0), 1.5: Z}},
    })
    return A


def fouettard():
    A = _base()
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: Z, 2.0: (0, -0.4, 0), 4.0: Z}},
        'torse': {'rot': {0: Z, 2.0: (-5, 0, 0), 4.0: Z}},
        'tete': {'rot': {0: (0, 0, 0), 1.0: (0, 16, 8), 1.1: (0, 16, -4), 2.0: (4, 0, 0), 3.0: (0, -18, -8), 4.0: Z}},
        'machoire': {'rot': {0: Z, 1.0: (-12, 0, 0), 1.2: Z, 4.0: Z}},
        'bras': {'rot': {0: Z, 2.0: (6, 0, 4), 4.0: Z}},
        **{f: {'rot': {0: (0, 0, -4), 1.0 + i * 0.12: (0, 0, 5), 2.6 + i * 0.12: (0, 0, -6), 4.0: (0, 0, -4)}} for i, f in enumerate(FOUET)},
    })
    for n in ('walk', 'run'):
        T = A[n]['animation_length']
        A[n]['bones'].update(a(T, True, {f: {'rot': {0: (6, 0, -8), T / 2: (-8, 0, 8), T: (6, 0, -8)}} for f in FOUET})['bones'])
    # coup de fouet : arme derriere l'epaule, puis la chaine se tend droit devant (claque a 0,55 s)
    derriere = (18, 24, 24, 0, -14, -20)
    tendu = (24, 34, 30, -10, -30, -34)
    A['fouet'] = a(1.1, False, {
        'bassin': {'rot': {0: Z, 0.35: (0, -20, 0), 0.55: (0, 24, 0), 1.1: Z}},
        'torse': {'rot': {0: Z, 0.35: (14, -26, 0), 0.55: (-16, 20, 0), 1.1: Z}},
        'tete': {'rot': {0: Z, 0.35: (0, 30, 0), 0.55: (10, -30, 0), 1.1: Z}},
        'machoire': {'rot': {0: Z, 0.35: (-22, 0, 0), 0.7: (-22, 0, 0), 1.1: Z}},
        'bras': {'rot': {0: Z, 1.1: Z}, 'rot_r': {0: Z, 0.35: (160, 0, 20), 0.55: (72, 0, 0), 0.8: (66, 0, 0), 1.1: Z}},
        'avbras': {'rot': {0: Z, 1.1: Z}, 'rot_r': {0: Z, 0.35: (30, 0, 0), 0.55: (-34, 0, 0), 0.8: (-34, 0, 0), 1.1: Z}},
        'arme': {'rot': {0: Z, 0.35: (10, 0, 0), 0.55: (-40, 0, 0), 0.8: (-40, 0, 0), 1.1: Z}},
        **{f: {'rot': {0: Z, 0.35: (derriere[i], 0, 0), 0.55: (tendu[i], 0, 0), 0.8: (tendu[i], 0, 0), 1.1: Z}} for i, f in enumerate(FOUET)},
    })
    A['attack'] = A['fouet']
    return A


def lutin():
    A = _base(oreilles=True)
    T = 2.4
    # jamais tranquille : il sautille, penche la tete, les oreilles et le bonnet suivent
    A['idle'] = a(T, True, {
        'bassin': {'pos': {0: Z, 0.6: (0, -0.5, 0), 1.2: Z, 1.8: (0, -0.5, 0), T: Z}},
        'torse': {'rot': {0: (-4, 0, 0), 1.2: (-7, 0, 3), T: (-4, 0, 0)}},
        'tete': {'rot': {0: Z, 0.5: (0, 20, 12), 1.0: (0, 20, 12), 1.3: (0, -16, -10), 2.0: (0, -16, -10), T: Z}},
        'oreille': {'rot': {0: Z, 0.4: (0, 0, 14), 0.6: Z, 1.6: (0, 0, -10), T: Z}},
        'machoire': {'rot': {0: Z, 1.2: (-10, 0, 0), 1.35: Z, 1.5: (-10, 0, 0), T: Z}},
        'bonnet': {'rot': {0: Z, 1.2: (0, 0, 4), T: Z}},
    })
    # lance le paquet par-dessus la tete (il part a 0,5 s)
    A['lance'] = a(0.9, False, {
        'torse': {'rot': {0: Z, 0.35: (18, -14, 0), 0.5: (-20, 12, 0), 0.9: Z}},
        'bras': {'rot': {0: Z, 0.35: (60, 0, 20), 0.9: Z}, 'rot_r': {0: Z, 0.35: (170, 0, 0), 0.5: (80, 0, 0), 0.9: Z}},
        'avbras': {'rot': {0: Z, 0.9: Z}, 'rot_r': {0: Z, 0.35: (50, 0, 0), 0.5: (-30, 0, 0), 0.9: Z}},
        'machoire': {'rot': {0: Z, 0.35: (-25, 0, 0), 0.9: Z}},
    })
    return A


PATTES = {'patte_av_l': 1, 'patte_av_r': -1, 'patte_ar_l': -1, 'patte_ar_r': 1}


def cadeau():
    A = {}
    # endormi : un simple paquet, pattes repliees dessous, couvercle ferme
    pli = {'patte_av_l': (0, 0, -118), 'patte_av_r': (0, 0, 118), 'patte_ar_l': (0, 0, -118), 'patte_ar_r': (0, 0, 118)}
    ferme = {'corps': {'pos': {0: (0, -4, 0)}}, 'couvercle': {'rot': {0: (-16, 0, 0)}, 'pos': {0: (0, -0.2, 0)}}}
    A['dodo'] = a(4.0, True, {**ferme, 'couvercle': {'rot': {0: (-16, 0, 0), 3.0: (-16, 0, 0), 3.2: (-11, 0, 0), 3.5: (-16, 0, 0), 4.0: (-16, 0, 0)}},
                              **{p: {'rot': {0: r}} for p, r in pli.items()}})
    A['idle'] = a(1.6, True, {
        'corps': {'pos': {0: Z, 0.8: (0, -0.7, 0), 1.6: Z}, 'rot': {0: (0, 0, -3), 0.8: (0, 0, 3), 1.6: (0, 0, -3)}},
        'couvercle': {'rot': {0: Z, 0.4: (14, 0, 0), 0.6: (-12, 0, 0), 0.8: Z, 1.6: Z}},
    })
    marche = {p: {'rot': {0: (24 * k, 0, 0), 0.1: (0, 0, 16 * (1 if p.endswith('_l') else -1) * (k > 0)), 0.2: (-24 * k, 0, 0),
                          0.3: (0, 0, 16 * (1 if p.endswith('_l') else -1) * (k < 0)), 0.4: (24 * k, 0, 0)}} for p, k in PATTES.items()}
    A['walk'] = a(0.4, True, {
        'corps': {'pos': {0: Z, 0.1: (0, 0.9, 0), 0.2: Z, 0.3: (0, 0.9, 0), 0.4: Z}, 'rot': {0: (0, 0, 6), 0.2: (0, 0, -6), 0.4: (0, 0, 6)}},
        'couvercle': {'rot': {0: Z, 0.1: (20, 0, 0), 0.2: (-10, 0, 0), 0.3: (20, 0, 0), 0.4: Z}}, **marche})
    # la meche arrive au bout : il tremble et s'ouvre en grand
    tremble = {round(i * 0.06, 2): (0, 0, 9 if i % 2 else -9) for i in range(26)}
    A['amorce'] = a(1.5, 'hold', {
        'corps': {'rot': tremble, 'pos': {0: Z, 1.5: (0, 1.6, 0)}},
        'couvercle': {'rot': {0: Z, 0.3: (30, 0, 0), 1.5: (72, 0, 0)}},
    })
    return A


def traineau():
    A = {}

    def rennes(f):
        b = {}
        for p, d in (('ra_', 0.0), ('rb_', 0.5)):
            b.update(f(p, d))
        return b

    def galop(T, amp, corps):
        def f(p, d):
            b = {}
            for n, ph in (('av', 0.0), ('ar', 0.55)):
                for c, dc in (('l', 0.0), ('r', 0.12)):
                    kh, kb = {}, {}
                    for i in range(9):
                        import math
                        w = 2 * math.pi * (i / 8.0 + ph + dc + d * 0.3)
                        kh[round(T * i / 8, 3)] = (math.sin(w) * amp, 0, 0)
                        kb[round(T * i / 8, 3)] = (-max(0, math.cos(w)) * amp * 1.3, 0, 0)
                    b['%s%s_h_%s' % (p, n, c)] = {'rot': kh}
                    b['%s%s_b_%s' % (p, n, c)] = {'rot': kb}
            b[p + 'corps'] = {'pos': {0: Z, T / 2: (0, corps, 0), T: Z}, 'rot': {0: (corps * 1.5, 0, 0), T / 2: (-corps * 1.5, 0, 0), T: (corps * 1.5, 0, 0)}}
            b[p + 'cou'] = {'rot': {0: (4, 0, 0), T / 2: (-6, 0, 0), T: (4, 0, 0)}}
            return b
        return f

    def repos(p, d):
        s = 1 if d else -1
        return {p + 'cou': {'rot': {0: Z, 1.5 + d: (-6, s * 8, 0), 4.0: Z}}, p + 'tete': {'rot': {0: Z, 1.0 + d: (0, 0, s * 6), 2.4: (-10, 0, 0), 4.0: Z}}}
    A['idle'] = a(4.0, True, rennes(repos))
    A['walk'] = a(0.8, True, {**rennes(galop(0.8, 26, 0.5)), 'caisse': {'rot': {0: (0, 0, -0.6), 0.4: (0, 0, 0.6), 0.8: (0, 0, -0.6)}}})
    A['run'] = a(0.5, True, {**rennes(galop(0.5, 44, 1.2)), 'caisse': {'pos': {0: Z, 0.25: (0, 0.5, 0), 0.5: Z}}})
    A['vol'] = a(0.9, True, {**rennes(galop(0.9, 46, 1.6)), 'caisse': {'pos': {0: Z, 0.45: (0, 1.0, 0), 0.9: Z}, 'rot': {0: (1.5, 0, 0), 0.45: (-1.5, 0, 0), 0.9: (1.5, 0, 0)}}})
    return A


TOUT = {'pere': pere, 'mere': mere, 'fouettard': fouettard, 'lutin': lutin, 'cadeau': cadeau, 'traineau': traineau}


def de(modele):
    return TOUT['lutin' if modele in ('garde', 'artificier', 'archer') else modele]()
