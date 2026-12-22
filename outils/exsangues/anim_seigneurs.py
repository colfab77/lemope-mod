"""Animations des seigneurs vampires : la base est celle de la cour d'Arkhangrad (marche, course, mort, reverence), avec des capes, des
robes et des chauves-souris qui vivent, et des sorts aux noms et durees de LemopeBossMMO (voir anim_exsangues.py)."""
import copy
import math
import os
import sys
import formes_sang  # noqa: F401  (chemins)
from anim_exsangues import SIDED, rot, pos, fixe, onde
from anims import anim

sys.path.append(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'vampires'))
import anim_vampire  # noqa: E402

ROBE = ('comte', 'marquise')            # une robe longue : de petits pas, les jambes restent dessous


def a(T, boucle, os_):
    return anim(T, boucle, os_, SIDED)


def coup(T, os_):
    return a(T, False, {n: {c: {**{0: (0, 0, 0), T: (0, 0, 0)}, **cles} for c, cles in ch.items()} for n, ch in os_.items()})


def etire(an, T):
    """Le meme geste, ramene a une autre duree."""
    k = T / an['animation_length']
    an = copy.deepcopy(an)
    an['animation_length'] = T
    for ch in an['bones'].values():
        for c in ch:
            ch[c] = {'%.2f' % (float(t) * k): v for t, v in ch[c].items()}
    return an


def ajoute(an, os_, T, boucle=True):
    an['bones'].update(a(T, boucle, os_)['bones'])


def etoffes(T, recul, amp):
    """Cape, basques et robe : elles trainent vers l'arriere quand il avance."""
    return {'cape': {'rot': onde(T, amp, 0, (-recul, 0, 0))}, 'queue_frac': {'rot': onde(T, amp * 1.4, 0, (-recul * 1.2, 0, 0), phase=0.2)},
            'basques': {'rot': onde(T, amp * 0.6, 2, (-recul * 0.2, 0, 0))}, 'jupe': {'rot': onde(T, amp * 0.7, 2, (-recul * 0.25, 0, 0))},
            'voile': {'rot': onde(T, amp, 0, (-recul * 0.6, 0, 0), phase=0.1)}}


def nuee(T, tours):
    """Trois chauves-souris tournent autour du Maitre (chacune garde sa hauteur et son rayon)."""
    d = {}
    for i, (x, z) in enumerate(((-10, 3), (9.6, 5), (12.5, 0)), 1):
        r, g = math.hypot(x, z), math.atan2(z, x)
        p, t = {}, {}
        for k in range(17):
            f = k / 16.0
            b = g + 2 * math.pi * f * tours
            p[round(T * f, 3)] = (round(r * math.cos(b) - x, 2), round(1.6 * math.sin(4 * math.pi * f + i), 2), round(r * math.sin(b) - z, 2))
            t[round(T * f, 3)] = (0, 0, 16 if k % 2 else -16)
        d['nuee%d' % i] = {'pos': p, 'rot': t}
    return d


def jambes(an, k):
    for n, ch in an['bones'].items():
        if n[:-2] in ('cuisse', 'tibia', 'pied'):
            for v in ch.get('rotation', {}).values():
                v['vector'] = [round(x * k, 2) for x in v['vector']]


def commun(qui):
    B = anim_vampire.build()
    A = {n: copy.deepcopy(B[s]) for n, s in (('idle', 'idle_ombrelle'), ('walk', 'walk'), ('run', 'run'), ('salut', 'salut'), ('death', 'death'), ('attack', 'attack'))}
    if qui == 'marquise':
        A['idle'] = copy.deepcopy(B['idle'])
    if qui == 'vicomte':
        A['attack'] = B['attack_sabre']
    if qui == 'duc':
        A['attack'] = etire(B['attack_naginata'], 0.8)
    for n, recul, amp in (('idle', 0, 2), ('walk', 9, 4), ('run', 26, 6)):
        T = A[n]['animation_length']
        ajoute(A[n], etoffes(T, recul, amp), T)
        ajoute(A[n], nuee(T, 1 if n == 'idle' else 0), T)
    if qui in ROBE:
        for n in ('walk', 'run', 'salut'):
            jambes(A[n], 0.4)
    if qui == 'comte':                  # Nosferatu glisse, raide, les mains en avant
        A['run']['bones'].pop('torse', None)
        ajoute(A['run'], {'bras': fixe((62, 0, -4)), 'avbras': fixe((-10, 0, 0)), 'main': rot(0, (14, 0, 0), 0.28, (-10, 0, 0), 0.56, (14, 0, 0)), 'torse': fixe((-6, 0, 0))}, 0.56)
    ajoute(A['death'], {'cape': rot(0, (0, 0, 0), 0.6, (-20, 0, 0), 1.2, (0, 0, 0))}, 1.4, 'hold')
    # tous : la magie du sang
    gonfle = lambda t0, t1: {'cape': rot(t0, (-24, 0, 0), t1, (-20, 0, 0)), 'jupe': rot(t0, (0, 0, 3), t1, (0, 0, -3)), 'basques': rot(t0, (-4, 0, 0), t1, (-4, 0, 0)), 'voile': rot(t0, (-26, 0, 0), t1, (-22, 0, 0))}  # noqa: E731
    A['cast'] = coup(1.6, dict(gonfle(0.5, 1.2), **{
        'torse': rot(0.5, (12, 0, 0), 0.85, (12, 0, 0), 1.1, (-10, 0, 0)), 'tete': rot(0.5, (16, 0, 0), 0.85, (16, 0, 0), 1.1, (-6, 0, 0)), 'machoire': rot(0.5, (-14, 0, 0), 1.1, (-10, 0, 0)),
        'bras': rot(0.5, (120, 0, 34), 0.85, (126, 0, 38), 1.1, (54, 0, 6)), 'avbras': rot(0.5, (-10, 0, 0), 0.85, (-14, 0, 0), 1.1, (-20, 0, 0)), 'main': rot(0.85, (20, 0, 0), 1.1, (-20, 0, 0))}))
    A['summon'] = coup(1.6, dict(gonfle(0.5, 1.2), **{
        'torse': rot(0.5, (8, 0, 0), 1.2, (8, 0, 0)), 'tete': rot(0.5, (18, 0, 0), 1.2, (18, 0, 0)), 'machoire': rot(0.5, (-18, 0, 0), 1.2, (-18, 0, 0)), 'bras': rot(0.5, (30, 0, 86), 1.2, (36, 0, 96)), 'avbras': rot(0.5, (-20, 0, 0), 1.2, (-24, 0, 0))}))
    A['roar'] = coup(1.8, dict(gonfle(0.6, 1.45), **{     # il se penche et montre les crocs
        'torse': rot(0.4, (10, 0, 0), 0.65, (-16, 0, 0), 1.45, (-16, 0, 0)), 'cou': rot(0.65, (-8, 0, 0), 1.45, (-8, 0, 0)), 'tete': rot(0.65, (16, 0, 0), 0.9, (16, 0, 5), 1.15, (16, 0, -5), 1.45, (16, 0, 0)),
        'machoire': rot(0.4, (0, 0, 0), 0.65, (-30, 0, 0), 1.45, (-30, 0, 0)), 'bras': rot(0.4, (10, 0, -4), 0.65, (-16, 0, 34), 1.45, (-16, 0, 34)), 'avbras': rot(0.65, (24, 0, 0), 1.45, (24, 0, 0))}))
    A['sweep'] = coup(1.6, dict(gonfle(0.7, 1.12), **{    # grand revers du bras droit (1.1 s)
        'torse': rot(0.7, (6, -38, 0), 0.95, (6, -42, 0), 1.12, (-8, 40, 0), 1.3, (-8, 36, 0)), 'tete': rot(0.7, (0, 26, 0), 1.12, (0, -28, 0)), 'machoire': rot(0.7, (-16, 0, 0), 1.12, (-8, 0, 0)),
        'bras': rot(0.7, (0, 0, 8), 1.12, (-20, 0, 14), r=(0.7, (70, 0, 66), 0.95, (74, 0, 72), 1.12, (76, 0, -20), 1.3, (70, 0, -16))), 'avbras': rot(0.7, (0, 0, 0), r=(0.7, (10, 0, 0), 1.12, (-24, 0, 0))),
        'cuisse': rot(0.95, (0, 0, 0), 1.12, (-10, 0, 0), r=(0.95, (0, 0, 0), 1.12, (14, 0, 0)))}))
    return A


def maitre():
    A = commun('maitre')
    A['roar'] = coup(1.8, {             # le regard : la main se leve, la tete se fige, tout se referme sur toi
        'torse': rot(0.5, (4, 0, 0), 1.45, (-8, 0, 0)), 'tete': rot(0.5, (-6, 0, 0), 1.45, (-10, 0, 0)), 'bras': rot(0.5, (0, 0, 6), 1.45, (0, 0, 6), r=(0.5, (90, 0, -6), 1.2, (96, 0, -6), 1.45, (80, 0, -20))),
        'avbras': rot(0.5, (0, 0, 0), r=(0.5, (-20, 0, 0), 1.45, (-10, 0, 0))), 'main': rot(0.5, (0, 0, 0), r=(0.5, (-34, 0, 0), 1.2, (-34, 0, 0), 1.45, (20, 0, 0))), 'cape': rot(0.6, (-14, 0, 0), 1.45, (-22, 0, 0))})
    A['breath'] = coup(2.5, {           # il ouvre sa cape : la nuee jaillit de 0.8 a 2.1 s
        'torse': rot(0.6, (-8, 0, 0), 0.8, (12, 0, 0), 2.1, (12, 0, 0)), 'tete': rot(0.8, (-6, 0, 0), 2.1, (-6, 0, 0)), 'bras': rot(0.6, (40, 0, -30), 0.8, (20, 0, 80), 2.1, (24, 0, 86)), 'avbras': rot(0.6, (30, 0, -20), 0.8, (-20, 0, 0), 2.1, (-20, 0, 0)),
        'cape': rot(0.6, (0, 0, 0), 0.8, (-34, 0, 0), 1.4, (-28, 0, 0), 2.1, (-34, 0, 0)), 'machoire': rot(0.8, (-26, 0, 0), 2.1, (-26, 0, 0))})
    for n in ('cast', 'summon', 'roar', 'breath'):      # la nuee s'emballe
        ajoute(A[n], nuee(A[n]['animation_length'], 2), A[n]['animation_length'], False)
    return A


def duc():
    A = commun('duc')
    A['slam'] = coup(1.8, {             # il plante sa lance : les pals jaillissent (1.15 s)
        'torse': rot(0.7, (14, 0, 0), 1.0, (16, 0, 0), 1.15, (-16, 0, 0), 1.45, (-16, 0, 0)), 'tete': rot(0.7, (10, 0, 0), 1.15, (10, 0, 0), 1.45, (10, 0, 0)), 'machoire': rot(1.15, (-22, 0, 0), 1.45, (-22, 0, 0)),
        'bras': rot(0.7, (120, 0, 0), 1.0, (124, 0, 0), 1.15, (40, 0, 0), 1.45, (40, 0, 0)), 'avbras': rot(0.7, (10, 0, 0), 1.15, (-24, 0, 0), 1.45, (-24, 0, 0)), 'cape': rot(1.0, (0, 0, 0), 1.2, (-30, 0, 0), 1.45, (-14, 0, 0)), 'arme': rot(0.7, (-118, 0, 0), 1.0, (-122, 0, 0), 1.15, (0, 0, 0)),
        'cuisse': rot(1.0, (0, 0, 0), 1.15, (24, 0, 0), 1.45, (24, 0, 0), r=(1.0, (0, 0, 0), 1.15, (-14, 0, 0), 1.45, (-14, 0, 0))), 'tibia': rot(1.0, (0, 0, 0), 1.15, (-26, 0, 0), 1.45, (-26, 0, 0))})
    A['charge'] = _fente(-132)
    return A


def _fente(bas):
    """Garde (jusqu'a 1 s), puis il file arme tendue (bas : l'angle qui couche l'arme vers l'avant)."""
    return coup(1.8, {
        'torse': rot(0.5, (6, -26, 0), 0.95, (6, -30, 0), 1.05, (-26, 14, 0), 1.55, (-26, 14, 0)), 'tete': rot(0.5, (0, 24, 0), 1.05, (20, -12, 0), 1.55, (20, -12, 0)),
        'bras': rot(0.5, (20, 0, 10), 1.05, (-50, 0, 12), 1.55, (-50, 0, 12), r=(0.5, (-20, 0, 10), 0.95, (-24, 0, 10), 1.05, (84, 0, 0), 1.55, (84, 0, 0))), 'avbras': rot(0.5, (0, 0, 0), r=(0.5, (50, 0, 0), 1.05, (-28, 0, 0), 1.55, (-28, 0, 0))),
        'arme': rot(0.5, (0, 0, 0), 1.05, (bas, 0, 0), 1.55, (bas, 0, 0)), 'cape': rot(0.95, (0, 0, 0), 1.1, (-46, 0, 0), 1.55, (-46, 0, 0)), 'queue_frac': rot(0.95, (0, 0, 0), 1.1, (-46, 0, 0), 1.55, (-46, 0, 0)),
        'cuisse': rot(1.0, (0, 0, 0), 1.15, (44, 0, 0), 1.3, (-36, 0, 0), 1.45, (44, 0, 0), 1.6, (-10, 0, 0), r=(1.0, (0, 0, 0), 1.15, (-36, 0, 0), 1.3, (44, 0, 0), 1.45, (-36, 0, 0), 1.6, (10, 0, 0))), 'tibia': rot(1.0, (0, 0, 0), 1.15, (-24, 0, 0), 1.6, (-20, 0, 0))})


def vicomte():
    A = commun('vicomte')
    A['charge'] = _fente(40)
    A['roar'] = coup(1.8, {             # coup de chapeau : il salue, et disparait (0.8 s)
        'chapeau': rot(0.45, (0, 0, 0), 0.7, (24, 0, -30), 1.2, (24, 0, -30), p=(0.45, (0, 0, 0), 0.7, (5, 5, -3), 1.2, (5, 5, -3))), 'torse': rot(0.5, (0, 0, 0), 0.8, (-20, 0, 0), 1.2, (-20, 0, 0)), 'tete': rot(0.8, (-8, 0, 0), 1.2, (-8, 0, 0)),
        'bras': rot(0.4, (130, 0, 10), 0.7, (120, 0, 60), 1.2, (110, 0, 66), r=(0.4, (0, 0, 4), 1.2, (-20, 0, 16))), 'avbras': rot(0.4, (50, 0, 0), 0.7, (0, 0, 0), 1.2, (0, 0, 0), r=(0.4, (0, 0, 0)))})
    return A


def marquise():
    A = commun('marquise')
    A['breath'] = coup(2.5, {           # le baiser : elle tend la main, et le sang vient a elle
        'torse': rot(0.6, (6, 0, 0), 2.1, (6, 0, 0)), 'tete': rot(0.6, (14, 0, 0), 1.2, (14, 0, 8), 2.1, (14, 0, 0)), 'machoire': rot(0.6, (-16, 0, 0), 2.1, (-16, 0, 0)), 'bras': rot(0.6, (0, 0, 10), 2.1, (0, 0, 10), r=(0.6, (80, 0, 4), 2.1, (86, 0, 4))),
        'avbras': rot(0.6, (0, 0, 0), r=(0.6, (-24, 0, 0), 2.1, (-24, 0, 0))), 'main': rot(0.6, (0, 0, 0), r=(0.6, (30, 0, 0), 1.0, (0, 0, 0), 1.4, (30, 0, 0), 1.8, (0, 0, 0), 2.1, (30, 0, 0))), 'voile': rot(0.6, (-20, 0, 0), 2.1, (-24, 0, 0))})
    A['spin'] = coup(2.4, {             # la valse funebre : trois tours, bras ouverts
        'root': rot(0.3, (0, 0, 0), 2.1, (0, 1080, 0), 2.4, (0, 1080, 0)), 'bras': rot(0.3, (20, 0, 60), 2.1, (20, 0, 70)), 'avbras': rot(0.3, (-10, 0, 0), 2.1, (-10, 0, 0)), 'tete': rot(0.4, (10, 0, 14), 2.0, (10, 0, -14)), 'voile': rot(0.5, (-40, 0, 0), 2.0, (-40, 0, 0)),
        'jupe': rot(0.5, (0, 0, 5), 1.0, (5, 0, 0), 1.5, (0, 0, -5), 2.0, (-5, 0, 0))})
    fin = A['spin']['bones']['root']['rotation']
    for t in list(fin):
        if float(t) > 2.1:              # 1080 degres = la position de depart : on n'y revient pas en tournant a l'envers
            fin[t]['vector'] = [0, -1080, 0]
    return A


def comte():
    A = commun('comte')
    A['cast'] = coup(1.6, {             # il s'enfonce dans son ombre (0.8 s) et en ressort ailleurs, dresse de tout son long
        'bassin': {'pos': {0.35: (0, 0, 0), 0.8: (0, -42, 0), 1.0: (0, -42, 0), 1.35: (0, 0, 0)}}, 'bras': rot(0.35, (150, 0, 6), 1.0, (150, 0, 6), 1.35, (80, 0, 30)), 'main': rot(0.35, (20, 0, 0), 1.35, (30, 0, 0)), 'tete': rot(0.35, (14, 0, 0), 1.35, (-10, 0, 0)), 'machoire': rot(1.35, (-30, 0, 0))})
    return A


TOUTES = {'maitre': maitre, 'duc': duc, 'comte': comte, 'vicomte': vicomte, 'marquise': marquise}


def build(qui, connus):
    """Les animations de l'un d'eux, sans les os qu'il n'a pas (GeckoLib plante sur un os absent du modele)."""
    A = TOUTES[qui]()
    for an in A.values():
        an['bones'] = {n: ch for n, ch in an['bones'].items() if n in connus}
    return A
