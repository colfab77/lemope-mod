"""Animations du peuple d'Egypte (format GeckoLib, conventions de boss_squelettes/anims.py).
Les os a deux cotes (COTES) s'ecrivent pour la gauche, en miroir ; « bras_l » / « bras_r » s'ecrivent a part quand les
deux bras ne font pas la meme chose.  Les durees et les instants des coups sont ceux de egypte/*.java (20 ticks = 1 s)."""
import math
import chemins_egypte  # noqa: F401
from anims import anim

COTES = ('bras', 'avbras', 'cuisse', 'tibia', 'epaule', 'avpatte', 'ailes', 'doigt', 'pince1', 'pince2', 'pince3',
         'patte1', 'patte2', 'patte3', 'griffe1', 'griffe2', 'griffe3')
O = (0, 0, 0)


def a(L, boucle, os_, e=1.0, lineaires=()):
    os_ = {k: dict(v) for k, v in os_.items()}
    for v in os_.values():
        for c in ('pos', 'pos_r'):
            if c in v:
                k = v[c] if isinstance(v[c], dict) else {0: v[c]}
                v[c] = {t: tuple(x * e for x in p) for t, p in k.items()}
    d = anim(L, boucle, os_, COTES)
    for n in lineaires:
        for cle in d['bones'][n]['rotation'].values():
            cle['easing'] = 'linear'
    return d


def onde(L, moy, amp, dephase=0.0, n=8, cycles=1):
    return {round(L * i / n, 3): tuple(m + x * math.sin(2 * math.pi * (cycles * i / n - dephase)) for m, x in zip(moy, amp)) for i in range(n + 1)}


def cles(*l):
    """cles((t, (x, y, z)), ...)"""
    return {'rot': dict(l)}


# ------------------------------------------------------------------ hommes-serpents
def ondule(L, amp, cycles=1):
    """La queue serpente au sol, la sonnette vibre."""
    o = {'queue1': {'rot': onde(L, O, (0, 0, amp * 0.25))}, 'queue2': {'rot': onde(L, O, (0, 0, -amp * 0.25))}}
    for i in range(3, 11):
        o['queue%d' % i] = {'rot': onde(L, O, (0, amp * (0.5 + i * 0.05), 0), i * 0.13, cycles=cycles)}
    o['sonnette'] = {'rot': onde(L, O, (0, 6, 6), n=16, cycles=4)}
    return o


SERPENT_MORT = {
    'corps': {'pos': {0: O, 0.7: (0, -14, 0), 1.6: (0, -14, 0)}},
    'queue1': cles((0, O), (0.7, (-88, 0, 0)), (1.6, (-88, 0, 0))), 'queue3': cles((0, O), (0.7, (88, 0, 0)), (1.6, (88, 0, 0))),
    'buste': cles((0, O), (0.35, (14, 0, 0)), (0.9, (-84, 0, 6)), (1.6, (-82, 0, 6))),
    'tete': cles((0, O), (0.9, (50, 0, 0)), (1.6, (62, 24, 0))), 'machoire': cles((0, O), (0.3, (-34, 0, 0)), (1.6, (-14, 0, 0))),
    'pagne': cles((0, O), (0.7, (-70, 0, 0)), (1.6, (-70, 0, 0))),
    'sonnette': cles((0, O), (0.8, (0, 0, -40)), (1.6, (0, 0, -60))),
}


def serpent(bras_repos, bras_marche, mort):
    A = {}
    A['idle'] = a(4.0, True, dict(ondule(4.0, 5), **dict({
        'buste': {'rot': onde(4, O, (1.6, 3, 1.2))}, 'tete': {'rot': onde(4, O, (-2, 5, 0), 0.2)},
        'coiffe': {'rot': onde(4, O, (2, 0, 0), 0.1)}, 'pagne': {'rot': onde(4, O, (3, 0, 1), 0.3)},
        'langue': cles((0, O), (1.0, O), (1.1, (14, 0, 0)), (1.2, (-10, 0, 0)), (1.3, (14, 0, 0)), (1.4, O), (4, O))}, **bras_repos)))
    A['walk'] = a(1.2, True, dict(ondule(1.2, 13), **dict({
        'corps': {'rot': onde(1.2, (-4, 0, 0), (0, 5, 0)), 'pos': onde(1.2, O, (0.8, 0, 0))},
        'buste': {'rot': onde(1.2, (-5, 0, 0), (1.5, -7, 3), 0.1)}, 'tete': {'rot': onde(1.2, (8, 0, 0), (0, 3, 0), 0.2)},
        'pagne': {'rot': onde(1.2, (8, 0, 0), (5, 0, 5), 0.2)}, 'coiffe': {'rot': onde(1.2, O, (3, 0, 0), cycles=2, n=12)}}, **bras_marche)))
    A['alert'] = a(1.6, True, dict(ondule(1.6, 4), **{                      # dresse, gueule ouverte, sonnette qui vibre
        'buste': {'rot': onde(1.6, (7, 0, 0), (1.5, 4, 0))}, 'tete': {'rot': onde(1.6, (-10, 0, 0), (2, 0, 0))},
        'machoire': {'rot': onde(1.6, (-22, 0, 0), (4, 0, 0))}, 'coiffe': {'rot': (-8, 0, 0)},
        'sonnette': {'rot': onde(1.6, O, (0, 14, 14), n=32, cycles=8)}, 'bras_r': {'rot': (26, 0, -8)}, 'bras_l': {'rot': (12, 12, 0)}}))
    A['death'] = a(1.6, 'hold', dict(SERPENT_MORT, **mort))
    return A


def garde(e):
    A = serpent({'bras_r': {'rot': onde(4, O, (2, 0, 1.5), 0.1)}, 'bras_l': {'rot': onde(4, O, (2, 2, 0), 0.3)}},
                {'bras_r': {'rot': onde(1.2, O, (9, 0, 3))}, 'bras_l': {'rot': onde(1.2, (4, 6, 0), (-4, 0, 0))}},
                {'bras_r': cles((0, O), (0.8, (0, 0, -34)), (1.6, (0, 0, -40))), 'bras_l': cles((0, O), (0.8, (0, 0, 30)), (1.6, (0, 0, 34))), 'avbras_r': cles((0, O), (0.8, (0, 86, 0)), (1.6, (0, 90, 0))), 'avbras_l': cles((0, O), (0.8, (0, -86, 0)), (1.6, (0, -90, 0))),
                 'bouclier': cles((0, O), (0.8, (0, 108, 0)), (1.6, (0, 112, 0)))})
    # coup de khepesh : 0,8 s, touche a 0,4 s
    A['coup'] = a(0.8, False, {
        'bras_r': cles((0, O), (0.24, (82, 0, -18)), (0.4, (20, 14, 6)), (0.52, (-6, 18, 10)), (0.8, O)),
        'avbras_r': cles((0, O), (0.24, (48, 0, 0)), (0.4, (-4, 0, 0)), (0.8, O)),
        'arme': cles((0, O), (0.24, (-24, 0, 0)), (0.4, (-62, 0, 0)), (0.52, (-70, 0, 0)), (0.8, O)),
        'buste': cles((0, O), (0.24, (6, -22, 0)), (0.42, (-16, 20, 0)), (0.8, O)), 'tete': cles((0, O), (0.24, (0, 16, 0)), (0.42, (10, -14, 0)), (0.8, O)),
        'bras_l': cles((0, O), (0.24, (4, 14, 0)), (0.42, (-14, 0, 14)), (0.8, O))})
    # morsure : 1 s, touche a 0,5 s
    A['morsure'] = a(1.0, False, {
        'buste': cles((0, O), (0.32, (20, 0, 0)), (0.5, (-38, 0, 0)), (0.64, (-34, 0, 0)), (1.0, O)),
        'tete': cles((0, O), (0.32, (-6, 0, 0)), (0.5, (26, 0, 0)), (1.0, O)), 'machoire': cles((0, O), (0.28, (-46, 0, 0)), (0.46, (-46, 0, 0)), (0.54, O), (1.0, O)),
        'coiffe': cles((0, O), (0.3, (-12, 0, 0)), (1.0, O)), 'bras_l': cles((0, O), (0.4, (-16, 0, 30)), (1.0, O)), 'bras_r': cles((0, O), (0.4, (-20, 0, -30)), (1.0, O))})
    return A


def pretresse(e):
    A = serpent({'bras_r': {'rot': onde(4, O, (1.5, 0, 1), 0.1)}, 'bras_l': {'rot': onde(4, O, (4, 3, 0), 0.3)}, 'braise': {'rot': onde(4, O, (0, 40, 0)), 'pos': onde(4, O, (0, 0.6, 0), cycles=2, n=16)}},
                {'bras_r': {'rot': onde(1.2, (4, 0, 0), (5, 0, 0))}, 'arme': {'rot': onde(1.2, (-4, 0, 0), (-5, 0, 0))}, 'bras_l': {'rot': onde(1.2, O, (-4, 0, 0))}},
                {'bras_r': cles((0, O), (0.8, (0, 0, -34)), (1.6, (0, 0, -40))), 'bras_l': cles((0, O), (0.8, (0, 0, 30)), (1.6, (0, 0, 34))), 'avbras_r': cles((0, O), (0.8, (0, 86, 0)), (1.6, (0, 90, 0))), 'avbras_l': cles((0, O), (0.8, (0, -86, 0)), (1.6, (0, -90, 0))),
                 'braise': {'pos': {0: O, 1.0: (0, -10, 0), 1.6: (0, -30, 0)}}})
    for n, s in ((0.0, 1.0), (0.6, 0.01)):
        A['death']['bones']['braise'].setdefault('scale', {})['%.2f' % n] = {'vector': [s, s, s]}
    # boule du soleil : 1,5 s, part a 0,75 s
    A['sort'] = a(1.5, False, {
        'bras_l': cles((0, O), (0.55, (58, 0, 20)), (0.75, (30, 0, -6)), (1.0, (24, 0, -6)), (1.5, O)),
        'avbras_l': cles((0, O), (0.55, (52, 0, 0)), (0.75, (-16, 0, 0)), (1.0, (-10, 0, 0)), (1.5, O)),
        'braise': {'pos': {0: O, 0.55: (0, 1, 0), 0.74: O, 1.5: O}},
        'buste': cles((0, O), (0.55, (12, 18, 0)), (0.75, (-12, -14, 0)), (1.5, O)), 'tete': cles((0, O), (0.55, (0, -12, 0)), (0.75, (8, 10, 0)), (1.5, O)),
        'machoire': cles((0, O), (0.55, (-30, 0, 0)), (1.0, (-16, 0, 0)), (1.5, O))})
    A['sort']['bones']['braise']['scale'] = {'%.2f' % t: {'vector': [s, s, s]} for t, s in ((0, 1), (0.55, 1.7), (0.74, 1.9), (0.8, 0.05), (1.1, 0.05), (1.5, 1))}
    # benediction : 2 s, soigne a 1 s
    A['soin'] = a(2.0, False, {
        'bras_r': cles((0, O), (0.7, (40, 0, -14)), (1.0, (34, 0, -10)), (1.5, (34, 0, -10)), (2.0, O)), 'arme': cles((0, O), (0.7, (-40, 0, 14)), (1.5, (-34, 0, 10)), (2.0, O)),
        'bras_l': cles((0, O), (0.7, (64, 0, 34)), (1.5, (60, 0, 34)), (2.0, O)), 'avbras_l': cles((0, O), (0.7, (24, 0, 0)), (1.5, (24, 0, 0)), (2.0, O)),
        'buste': cles((0, O), (0.7, (10, 0, 0)), (1.5, (9, 0, 0)), (2.0, O)), 'tete': cles((0, O), (0.7, (16, 0, 0)), (1.5, (14, 0, 0)), (2.0, O)),
        'machoire': cles((0, O), (0.7, (-26, 0, 0)), (1.5, (-26, 0, 0)), (2.0, O)), 'corps': {'pos': {0: O, 0.8: (0, 0, 0), 2.0: O}}})
    return A


# ------------------------------------------------------------------ momies
def pas(L, amp, genou, os_):
    c = {round(L * i / 8, 3): i / 8 for i in range(9)}

    def g(d):
        return {t: (-genou * max(0.0, math.sin(2 * math.pi * (u + 0.25 + d))), 0, 0) for t, u in c.items()}
    return dict({'cuisse': {'rot': onde(L, O, (amp, 0, 0)), 'rot_r': onde(L, O, (-amp, 0, 0))}, 'tibia': {'rot': g(0), 'rot_r': g(0.5)}}, **os_)


def soldat(e):
    A = {}
    A['idle'] = a(3.6, True, {
        'buste': {'rot': onde(3.6, (-4, 0, 0), (2, 3, 1.5))}, 'tete': {'rot': cles((0, O), (0.9, (-6, 0, 10)), (1.0, (-2, 0, -4)), (1.2, (-6, 0, 8)), (2.6, (-4, 12, 4)), (3.6, O))['rot']},
        'machoire': {'rot': onde(3.6, (-6, 0, 0), (6, 0, 0), cycles=2, n=16)}, 'bras_r': {'rot': onde(3.6, (-6, 0, 0), (3, 0, 2))}, 'bras_l': {'rot': onde(3.6, O, (3, 0, 0), 0.3)},
        'pagne': {'rot': onde(3.6, O, (3, 0, 1))}, 'bandes': {'rot': onde(3.6, O, (6, 8, 0), 0.2)}}, e)
    A['walk'] = a(1.1, True, pas(1.1, 28, 34, {
        'corps': {'rot': onde(1.1, (-3, 0, 0), (0, 0, 5)), 'pos': onde(1.1, (0, -0.3, 0), (0, 0.4, 0), cycles=2, n=12)},
        'buste': {'rot': onde(1.1, (-10, 0, 0), (2, -7, 0))}, 'tete': {'rot': onde(1.1, (10, 0, 4), (0, 0, 5), 0.2)},
        'bras_r': {'rot': onde(1.1, (6, 0, 0), (16, 0, 0))}, 'bras_l': {'rot': onde(1.1, O, (-8, 0, 0))},
        'pagne': {'rot': onde(1.1, (12, 0, 0), (8, 0, 3), cycles=2, n=12)}, 'bandes': {'rot': onde(1.1, (8, 0, 0), (8, 10, 0), 0.2)},
        'machoire': {'rot': onde(1.1, (-10, 0, 0), (6, 0, 0))}}), e)
    A['coup'] = a(0.8, False, {
        'bras_r': cles((0, O), (0.24, (100, 0, -14)), (0.4, (24, 14, 6)), (0.52, (-8, 18, 8)), (0.8, O)),
        'avbras_r': cles((0, O), (0.24, (40, 0, 0)), (0.4, (-6, 0, 0)), (0.8, O)), 'arme': cles((0, O), (0.24, (-20, 0, 0)), (0.4, (-62, 0, 0)), (0.8, O)),
        'buste': cles((0, O), (0.24, (10, -20, 0)), (0.42, (-22, 20, 0)), (0.8, O)), 'tete': cles((0, O), (0.24, (4, 14, 0)), (0.42, (14, -12, 0)), (0.8, O)),
        'machoire': cles((0, O), (0.24, (-34, 0, 0)), (0.6, (-20, 0, 0)), (0.8, O))}, e)
    # il sort du sable : 1,5 s
    A['lever'] = a(1.5, False, {
        'root': {'pos': {0: (0, -40, 0), 0.3: (0, -34, 0), 1.2: (0, 0.5, 0), 1.5: O}}, 'buste': cles((0, (-30, 0, 0)), (0.7, (-24, 14, 0)), (1.2, (-10, -8, 0)), (1.5, O)),
        'bras': {'rot': {0: (150, 0, 10), 0.6: (140, 0, 20), 1.1: (30, 0, 10), 1.5: O}}, 'tete': cles((0, (30, 0, 0)), (0.8, (20, 0, 14)), (1.5, O))}, e)
    A['death'] = mort_debout(e, 0.4, 42)
    return A


def mort_debout(e, haut, arme):
    """Il part en arriere d'un bloc et s'ecrase, bras ecartes."""
    return a(1.4, 'hold', {
        'root': {'rot': {0: O, 0.25: (-8, 0, 0), 0.8: (86, 0, 0), 0.92: (80, 0, 0), 1.05: (87, 0, 0), 1.4: (87, 0, 0)}, 'pos': {0: O, 0.8: (0, haut, 6), 1.4: (0, haut, 6)}},
        'bras_r': cles((0, O), (0.8, (60, 0, -60)), (1.05, (-10, 0, -70)), (1.4, (-14, 0, -70))), 'bras_l': cles((0, O), (0.8, (50, 0, 40)), (1.05, (-6, 0, 50)), (1.4, (-6, 0, 50))),
        'tete': cles((0, O), (0.3, (-20, 0, 0)), (0.8, (-24, 0, 0)), (1.05, (10, 26, 0)), (1.4, (10, 30, 0))),
        'cuisse': {'rot': {0: O, 0.6: (26, 0, 0), 1.05: (4, 0, 8), 1.4: (4, 0, 8)}, 'rot_r': {0: O, 0.6: (40, 0, 0), 1.05: (10, 0, 10), 1.4: (10, 0, 10)}},
        'arme': cles((0, O), (0.8, (arme * 0.6, 0, 0)), (1.05, (arme, 0, 0)), (1.4, (arme, 0, 0))),
        'pagne': cles((0, O), (0.7, (40, 0, 0)), (1.05, O), (1.4, O))}, e)


def gardien(e):
    A = {}
    A['idle'] = a(5.0, True, {
        'buste': {'rot': onde(5, O, (1.6, 2, 0)), 'pos': onde(5, O, (0, 0.3, 0))}, 'tete': {'rot': onde(5, O, (-1, 8, 0), 0.2)},
        'bras_r': {'rot': onde(5, O, (2, 0, 1.5))}, 'bras_l': {'rot': onde(5, O, (1.4, 0, 0), 0.3)}, 'pagne': {'rot': onde(5, O, (2, 0, 1), 0.3)}}, e)
    A['walk'] = a(1.7, True, pas(1.7, 22, 26, {
        'corps': {'rot': onde(1.7, (-2, 0, 0), (0, 3, 5)), 'pos': onde(1.7, (0, -0.4, 0), (0, 0.6, 0), cycles=2, n=12)},
        'buste': {'rot': onde(1.7, (-5, 0, 0), (1.5, -6, -2))}, 'tete': {'rot': onde(1.7, (4, 0, 0), (0, 4, -3), 0.1)},
        'bras_r': {'rot': onde(1.7, O, (14, 0, 0))}, 'bras_l': {'rot': onde(1.7, (4, 0, 0), (-4, 0, 0))}, 'pagne': {'rot': onde(1.7, (10, 0, 0), (7, 0, 2), cycles=2, n=12)}}), e)
    # grand coup : 1,2 s, touche a 0,65 s
    A['coup'] = a(1.2, False, {
        'bras_r': cles((0, O), (0.42, (96, 0, -16)), (0.65, (18, 14, 4)), (0.8, (4, 16, 6)), (1.2, O)), 'avbras_r': cles((0, O), (0.42, (44, 0, 0)), (0.65, (-4, 0, 0)), (1.2, O)),
        'arme': cles((0, O), (0.42, (-24, 0, 0)), (0.65, (-66, 0, 0)), (0.8, (-70, 0, 0)), (1.2, O)),
        'buste': cles((0, O), (0.42, (12, -24, 0)), (0.66, (-20, 22, 0)), (0.8, (-20, 24, 0)), (1.2, O)), 'tete': cles((0, O), (0.42, (0, 18, 0)), (0.66, (12, -16, 0)), (1.2, O))}, e)
    # le sarcophage ecrase le sol : 1,8 s, choc a 1 s
    A['choc'] = a(1.8, False, {
        'bras_l': cles((0, O), (0.7, (62, 0, 8)), (0.82, (64, 0, 8)), (1.0, (6, -10, 0)), (1.35, (6, -10, 0)), (1.8, O)),
        'avbras_l': cles((0, O), (0.7, (30, 0, 0)), (1.0, (-26, 0, 0)), (1.35, (-26, 0, 0)), (1.8, O)), 'bouclier': cles((0, O), (0.7, (-60, 0, 0)), (1.0, (20, 0, 0)), (1.35, (20, 0, 0)), (1.8, O)),
        'buste': cles((0, O), (0.7, (18, 16, 0)), (1.0, (-26, -12, 0)), (1.35, (-24, -12, 0)), (1.8, O)), 'tete': cles((0, O), (0.7, (-6, 0, 0)), (1.0, (18, 0, 0)), (1.8, O)),
        'cuisse': {'rot': {0: O, 1.0: (10, 0, 4), 1.8: O}, 'rot_r': {0: O, 1.0: (-14, 0, 4), 1.8: O}}, 'corps': {'pos': {0: O, 0.7: (0, 0.6, 0), 1.0: (0, -1.4, 0), 1.35: (0, -1.4, 0), 1.8: O}}}, e)
    A['death'] = mort_debout(e, 1.8, 42)
    return A


def hierophante(e):
    base = {'coeur': {'rot': onde(4, O, (0, 14, 0), cycles=2, n=16)}, 'couronne': {'rot': onde(4, O, (0.8, 0, 0))}}
    A = {}
    # les vases font un tour complet par boucle, a vitesse constante
    A['idle'] = a(8.0, True, dict(base, **{
        'root': {'pos': onde(8, (0, 3, 0), (0, 1.4, 0), cycles=2, n=16)}, 'vases': {'rot': {0: O, 4: (0, 180, 0), 8: (0, 360, 0)}, 'pos': onde(8, O, (0, 1, 0), 0.3)},
        'coeur': {'rot': onde(8, O, (0, 14, 0), cycles=4, n=32)}, 'couronne': {'rot': onde(8, O, (0.8, 0, 0))},
        'buste': {'rot': onde(8, O, (1.6, 3, 0))}, 'tete': {'rot': onde(8, O, (2, 6, 2), 0.2)}, 'machoire': {'rot': onde(8, (-5, 0, 0), (5, 0, 0), cycles=2, n=16)},
        'ailes': {'rot': onde(8, O, (0, 5, 4), 0.2, cycles=2, n=16)}, 'robe': {'rot': onde(8, O, (4, 0, 3), 0.1, cycles=2, n=16)},
        'bras_l': {'rot': onde(8, O, (4, 0, 3))}, 'bras_r': {'rot': onde(8, O, (2, 0, 1), 0.2)}, 'sort': {'rot': {0: O, 8: (0, 360, 0)}}}), e, ('vases', 'sort'))
    A['walk'] = a(8.0, True, dict(base, **{
        'root': {'pos': onde(8, (0, 3.6, 0), (0, 1.0, 0), cycles=4, n=32)}, 'vases': {'rot': {0: O, 4: (0, 180, 0), 8: (0, 360, 0)}},
        'corps': {'rot': onde(8, (-11, 0, 0), (1, 0, 2), cycles=4, n=32)}, 'robe': {'rot': onde(8, (-16, 0, 0), (6, 0, 3), 0.1, cycles=4, n=32)}, 'tete': {'rot': (11, 0, 0)},
        'ailes': {'rot': onde(8, (0, -8, 0), (0, 6, 5), 0.2, cycles=4, n=32)}, 'bras_l': {'rot': onde(8, (6, 0, 0), (4, 0, 3), cycles=4, n=32)}, 'bras_r': {'rot': (8, 0, 0)},
        'arme': {'rot': (6, 0, 0)}, 'sort': {'rot': {0: O, 8: (0, 360, 0)}}, 'coeur': {'rot': onde(8, O, (0, 14, 0), cycles=4, n=32)}}), e, ('vases', 'sort'))
    # trois traits d'ame : 1,7 s, partent a 0,7 / 1,0 / 1,3 s
    A['sort'] = a(1.7, False, {
        'bras_l': cles((0, O), (0.5, (40, 0, 16)), (0.7, (16, 0, -6)), (0.85, (34, 0, 8)), (1.0, (16, 0, -6)), (1.15, (34, 0, 8)), (1.3, (14, 0, -8)), (1.7, O)),
        'avbras_l': cles((0, O), (0.5, (34, 0, 0)), (0.7, (-26, 0, 0)), (0.85, (14, 0, 0)), (1.0, (-26, 0, 0)), (1.15, (14, 0, 0)), (1.3, (-28, 0, 0)), (1.7, O)),
        'buste': cles((0, O), (0.5, (8, 14, 0)), (0.7, (-8, -10, 0)), (1.3, (-10, -12, 0)), (1.7, O)), 'machoire': cles((0, O), (0.5, (-28, 0, 0)), (1.3, (-24, 0, 0)), (1.7, O)),
        'tete': cles((0, O), (0.7, (6, 6, 0)), (1.7, O))}, e)
    # appel des morts : 3 s, ils se levent a 1,7 s
    A['invocation'] = a(3.0, False, {
        'bras_l': cles((0, O), (0.9, (66, 0, 30)), (1.5, (72, 0, 34)), (1.7, (20, 0, 20)), (2.3, (22, 0, 20)), (3.0, O)), 'avbras_l': cles((0, O), (0.9, (30, 0, 0)), (1.7, (-20, 0, 0)), (3.0, O)),
        'bras_r': cles((0, O), (0.9, (58, 0, -18)), (1.5, (62, 0, -18)), (1.7, (8, 0, -8)), (2.3, (8, 0, -8)), (3.0, O)), 'arme': cles((0, O), (0.9, (-54, 0, 16)), (1.5, (-58, 0, 16)), (1.7, (-8, 0, 8)), (3.0, O)),
        'ailes': {'rot': {0: O, 0.9: (0, 16, 16), 1.5: (0, 20, 20), 1.75: (0, -10, -8), 3.0: O}}, 'corps': {'pos': {0: O, 1.5: (0, 7, 0), 1.7: (0, -1, 0), 2.3: (0, -1, 0), 3.0: O}},
        'buste': cles((0, O), (1.5, (14, 0, 0)), (1.7, (-16, 0, 0)), (2.3, (-14, 0, 0)), (3.0, O)), 'tete': cles((0, O), (1.5, (18, 0, 0)), (1.7, (8, 0, 0)), (3.0, O)),
        'machoire': cles((0, O), (0.6, (-34, 0, 0)), (2.3, (-34, 0, 0)), (3.0, O))}, e)
    # souffle des ames autour de lui : 1,8 s, a 1 s
    A['nova'] = a(1.8, False, {
        'bras_l': cles((0, O), (0.8, (30, 0, -20)), (1.0, (24, 0, 62)), (1.4, (24, 0, 60)), (1.8, O)), 'bras_r': cles((0, O), (0.8, (20, 0, 10)), (1.0, (14, 0, -50)), (1.4, (14, 0, -48)), (1.8, O)),
        'arme': cles((0, O), (1.0, (0, 0, 40)), (1.4, (0, 0, 38)), (1.8, O)), 'ailes': {'rot': {0: O, 0.8: (0, -24, -14), 1.0: (0, 22, 14), 1.4: (0, 20, 12), 1.8: O}},
        'buste': cles((0, O), (0.8, (-20, 0, 0)), (1.0, (16, 0, 0)), (1.4, (14, 0, 0)), (1.8, O)), 'machoire': cles((0, O), (0.8, O), (1.0, (-40, 0, 0)), (1.4, (-36, 0, 0)), (1.8, O))}, e)
    # il s'effondre dans sa robe, la couronne tombe en dernier
    A['death'] = a(3.0, 'hold', {
        'root': {'pos': {0: (0, 3, 0), 0.8: (0, 7, 0), 1.8: (0, -3, 0), 3.0: (0, -5, 0)}}, 'corps': {'pos': {0: O, 1.0: O, 2.2: (0, -14, 0), 3.0: (0, -15, 0)}},
        'buste': cles((0, O), (0.8, (24, 0, 0)), (1.6, (-10, 0, 0)), (2.3, (-72, 0, 10)), (3.0, (-76, 0, 12))), 'tete': cles((0, O), (0.8, (30, 0, 0)), (2.3, (20, 20, 0)), (3.0, (36, 30, 0))),
        'machoire': cles((0, O), (0.6, (-44, 0, 0)), (3.0, (-30, 0, 0))), 'bras': {'rot': {0: O, 0.8: (40, 0, 50), 2.2: (50, 0, 40), 3.0: (50, 0, 44)}},
        'ailes': {'rot': {0: O, 0.8: (0, 20, 18), 2.2: (0, -30, -50), 3.0: (0, -34, -58)}}, 'vases': {'rot': {0: O, 1.0: (0, 120, 0), 3.0: (0, 140, 0)}, 'pos': {0: O, 1.0: (0, 4, 0), 1.6: (0, -9, 0), 3.0: (0, -9, 0)}}}, e)
    A['death']['bones']['robe'] = {'scale': {'0.00': {'vector': [1, 1, 1]}, '1.00': {'vector': [1, 1, 1]}, '2.20': {'vector': [1.25, 0.18, 1.25]}, '3.00': {'vector': [1.3, 0.12, 1.3]}}}
    return A


# ------------------------------------------------------------------ sphinx-scorpion
def queue(*l):
    """Cinq anneaux et le dard : [(t, angle des anneaux, angle du dard)] -> pistes (angle > 0 : vers l'arriere)."""
    o = {'dard': {'rot': {t: (d, 0, 0) for t, _, d in l}}}
    for i in range(5):
        o['queue%d' % (i + 1)] = {'rot': {t: (r[i] if isinstance(r, tuple) else r, 0, 0) for t, r, _ in l}}
    return o


def sphinx(e):
    A = {}
    rep = {'dard': {'rot': onde(5, O, (5, 0, 0), 0.4)}}
    for i in range(5):
        rep['queue%d' % (i + 1)] = {'rot': onde(5, O, (1.4, 3, 0), 0.08 * i)}
    A['idle'] = a(5.0, True, dict(rep, **{
        'corps': {'pos': onde(5, O, (0, 0.5, 0))}, 'cou': {'rot': onde(5, O, (1, 2, 0))}, 'tete': {'rot': onde(5, O, (1.5, 5, 0), 0.2)},
        'pince1': {'rot': onde(5, O, (2, 3, 0))}, 'pince3': {'rot': onde(5, O, (3, 4, 0), 0.2)}, 'doigt': {'rot': cles((0, O), (2.0, O), (2.3, (0, -14, 0)), (2.6, O), (2.9, (0, -14, 0)), (3.2, O), (5, O))['rot']}}), e)

    def marche(L, amp):
        o = {'corps': {'pos': onde(L, (0, 0.3, 0), (0, 0.6, 0), cycles=2, n=12), 'rot': onde(L, O, (0, 0, 1.6))}, 'tete': {'rot': onde(L, O, (1.6, 0, 0), cycles=2, n=12)},
             'pince1': {'rot': onde(L, O, (3, 4, 0)), 'rot_r': onde(L, O, (-3, -4, 0))}, 'dard': {'rot': onde(L, O, (5, 0, 0), cycles=2, n=12)},
             'epaule': {'rot': onde(L, O, (amp, 0, 0)), 'rot_r': onde(L, O, (-amp, 0, 0))},
             'avpatte': {'rot': onde(L, (-6, 0, 0), (-amp * 0.7, 0, 0), 0.12), 'rot_r': onde(L, (-6, 0, 0), (amp * 0.7, 0, 0), 0.12)}}
        for i in range(5):
            o['queue%d' % (i + 1)] = {'rot': onde(L, O, (1.5, 3, 0), 0.1 * i)}
        for i, d in enumerate((0.0, 0.5, 0.0)):                                 # les pattes avancent par trois, en se levant
            o['patte%d' % (i + 1)] = {'rot': onde(L, (0, 0, 3), (0, amp * 0.7, 7), d), 'rot_r': onde(L, (0, 0, 3), (0, -amp * 0.7, -7), d)}
        return a(L, True, o, e)
    A['walk'] = marche(1.6, 17)
    A['run'] = marche(1.0, 23)
    # deux coups de pince : 1,5 s, a 0,6 s (gauche) et 0,9 s (droite)
    A['pinces'] = a(1.5, False, {
        'pince1_l': cles((0, O), (0.4, (6, -44, 8)), (0.6, (-8, 40, 0)), (0.9, (0, -10, 0)), (1.5, O)), 'pince2_l': cles((0, O), (0.4, (0, -14, 0)), (0.6, (0, 8, 0)), (1.5, O)),
        'doigt_l': cles((0, O), (0.4, (0, 26, 0)), (0.58, (0, 26, 0)), (0.64, (0, -18, 0)), (1.0, O), (1.5, O)),
        'pince1_r': cles((0, O), (0.4, (4, 14, 0)), (0.7, (6, 44, -8)), (0.9, (-8, -40, 0)), (1.2, (0, 6, 0)), (1.5, O)), 'pince2_r': cles((0, O), (0.7, (0, 14, 0)), (0.9, (0, -8, 0)), (1.5, O)),
        'doigt_r': cles((0, O), (0.7, (0, -26, 0)), (0.88, (0, -26, 0)), (0.94, (0, 18, 0)), (1.5, O)),
        'cou': cles((0, O), (0.4, (4, -8, 0)), (0.6, (-6, 10, 0)), (0.9, (-6, -10, 0)), (1.5, O)), 'corps': {'pos': {0: O, 0.6: (0, -1.4, -4), 0.9: (0, -1.4, -5), 1.5: O}}}, e)
    # dard : 1,6 s, frappe a 0,8 s devant lui
    A['dard'] = a(1.6, False, dict(queue((0, 0, 0), (0.55, (14, 10, 8, 6, 4), 24), (0.8, (-70, -10, 0, 15, 30), 60), (0.95, (-70, -10, 0, 15, 30), 60), (1.6, 0, 0)), **{
        'corps': {'pos': {0: O, 0.55: (0, 1, 3), 0.8: (0, -4, -4), 0.95: (0, -4, -4), 1.6: O}, 'rot': {0: O, 0.55: (4, 0, 0), 0.8: (-7, 0, 0), 0.95: (-7, 0, 0), 1.6: O}},
        'pince1': {'rot': {0: O, 0.6: (0, -34, 0), 1.0: (0, -34, 0), 1.6: O}}, 'tete': cles((0, O), (0.6, (-4, 0, 0)), (0.8, (-22, 0, 0)), (0.95, (-22, 0, 0)), (1.6, O))}), e)
    # il se cabre et retombe : 2,2 s, onde de sable a 1,1 s
    A['sable'] = a(2.2, False, {
        'corps': {'rot': {0: O, 0.8: (17, 0, 0), 0.95: (18, 0, 0), 1.1: (-4, 0, 0), 1.4: (-3, 0, 0), 2.2: O}, 'pos': {0: O, 0.8: (0, 7, 6), 0.95: (0, 7, 6), 1.1: (0, -3, -2), 1.4: (0, -3, -2), 2.2: O}},
        'epaule': {'rot': {0: O, 0.8: (52, 0, 0), 0.95: (54, 0, 0), 1.1: (4, 0, 6), 1.4: (4, 0, 6), 2.2: O}}, 'avpatte': {'rot': {0: O, 0.8: (-50, 0, 0), 0.95: (-46, 0, 0), 1.1: O, 2.2: O}},
        'pince1': {'rot': {0: O, 0.8: (24, -30, 10), 1.1: (-8, -20, 0), 1.4: (-8, -20, 0), 2.2: O}}, 'tete': cles((0, O), (0.8, (-8, 0, 0)), (1.1, (10, 0, 0)), (2.2, O)),
        'machoire': cles((0, O), (0.6, (-26, 0, 0)), (1.4, (-26, 0, 0)), (2.2, O))}, e)
    # le masque s'ouvre, rayon d'ame : 3,5 s, de 1,2 a 2,8 s
    A['rayon'] = a(3.5, False, dict(queue((0, 0, 0), (1.1, 5, -10), (2.8, 5, -10), (3.5, 0, 0)), **{
        'machoire': cles((0, O), (0.9, (-14, 0, 0)), (1.2, (-40, 0, 0)), (2.8, (-40, 0, 0)), (3.1, O), (3.5, O)), 'tete': cles((0, O), (0.9, (12, 0, 0)), (1.2, (-6, 0, 0)), (2.8, (-6, 0, 0)), (3.5, O)),
        'corps': {'pos': {0: O, 0.9: (0, 1, 3), 1.2: (0, -2, 0), 2.8: (0, -2, 0), 3.5: O}}, 'pince1': {'rot': {0: O, 1.0: (6, -40, 0), 2.8: (6, -40, 0), 3.5: O}},
        'doigt': {'rot': {0: O, 1.0: (0, 24, 0), 2.8: (0, 24, 0), 3.5: O}}}), e)
    # eveil et colere : 2,6 s
    A['cri'] = a(2.6, False, dict(queue((0, 0, 0), (0.8, 7, 20), (2.0, 7, 20), (2.6, 0, 0)), **{
        'corps': {'rot': {0: O, 0.8: (8, 0, 0), 2.0: (8, 0, 0), 2.6: O}, 'pos': {0: O, 0.8: (0, 3, 2), 2.0: (0, 3, 2), 2.6: O}}, 'epaule': {'rot': {0: O, 0.8: (-6, 0, 0), 2.0: (-6, 0, 0), 2.6: O}},
        'machoire': cles((0, O), (0.7, (-42, 0, 0)), (2.0, (-42, 0, 0)), (2.6, O)), 'tete': cles((0, O), (0.7, (12, 0, 0)), (1.1, (12, 16, 0)), (1.6, (12, -16, 0)), (2.0, (12, 0, 0)), (2.6, O)),
        'pince1': {'rot': {0: O, 0.8: (22, -44, 14), 2.0: (22, -44, 14), 2.6: O}}, 'doigt': {'rot': {0: O, 0.8: (0, 28, 0), 1.2: (0, -10, 0), 1.6: (0, 28, 0), 2.0: (0, -10, 0), 2.6: O}}}), e)
    # la statue s'affaisse, la queue tombe en dernier
    m = queue((0, 0, 0), (0.9, 8, 0), (2.0, (26, 16, 10, 8, 6), 10), (2.8, (52, 22, 12, 4, 0), -20), (3.6, (54, 22, 12, 4, 0), -20))
    m.update({
        'corps': {'pos': {0: O, 0.6: (0, 2, 0), 1.6: (0, -14, 0), 3.6: (0, -14.5, 0)}, 'rot': {0: O, 1.6: (0, 0, 4), 3.6: (0, 0, 5)}},
        'epaule': {'rot': {0: O, 1.6: (68, 0, 10), 3.6: (70, 0, 12)}}, 'avpatte': {'rot': {0: O, 1.6: (18, 0, 0), 3.6: (18, 0, 0)}},
        'tete': cles((0, O), (0.6, (14, 0, 0)), (2.2, (-24, 8, 10)), (3.6, (-26, 8, 12))), 'machoire': cles((0, O), (0.6, (-40, 0, 0)), (3.6, (-10, 0, 0))),
        'pince1': {'rot': {0: O, 0.6: (16, -30, 0), 1.8: (-12, -24, 0), 3.6: (-14, -24, 0)}}})
    for i in (1, 2, 3):
        m['patte%d' % i] = {'rot': {0: O, 1.6: (0, 0, 26), 3.6: (0, 0, 28)}}
        m['griffe%d' % i] = {'rot': {0: O, 1.6: (0, 0, 14), 3.6: (0, 0, 14)}}
    A['death'] = a(3.6, 'hold', m, e)
    return A
