"""Animations des cactus et des plantes carnivores (conventions de outils/fennecs/anims.py).
Etats joues en boucle : idle, walk (cactus), ferme (piege referme), digere (repue).  Gestes : attack*, soin.  death."""
import math
from anims import anim

COTES = ('bras', 'avant_bras', 'jambe')
REPOS = (0, 0, 0)


def a(L, boucle, os_, e=1.0):
    os_ = {k: dict(v) for k, v in os_.items()}
    for v in os_.values():
        for c in ('pos', 'pos_r'):
            if c in v:
                k = v[c] if isinstance(v[c], dict) else {0: v[c]}
                v[c] = {t: tuple(x * e for x in p) for t, p in k.items()}
    return anim(L, boucle, os_, COTES)


def onde(L, moy, amp, dephase=0.0, n=8, cycles=1):
    return {round(L * i / n, 3): tuple(m + x * math.sin(2 * math.pi * (cycles * i / n - dephase)) for m, x in zip(moy, amp)) for i in range(n + 1)}


def cle(*tv):
    """cle(0, (..), 0.3, (..)) : suite de temps et de valeurs."""
    return dict(zip(tv[::2], tv[1::2]))


# ------------------------------------------------------------------ cactus
def colosse(e):
    return {
        'idle': a(6, True, {'corps': {'rot': onde(6, REPOS, (0.8, 0, 1.0))}, 'bras': {'rot': onde(6, REPOS, (0, 0, 2.5), 0.15)},
                            'avant_bras': {'rot': onde(6, REPOS, (2, 0, 2), 0.3)}}, e),
        'walk': a(2.4, True, {
            'corps': {'rot': onde(2.4, REPOS, (0, 5, 6)), 'pos': onde(2.4, (0, 0.5, 0), (0, 0.6, 0), cycles=2, n=12)},
            'jambe': {'rot': onde(2.4, REPOS, (20, 0, 0)), 'rot_r': onde(2.4, REPOS, (-20, 0, 0))},
            'bras': {'rot': onde(2.4, (0, 0, 2), (-7, 0, 3)), 'rot_r': onde(2.4, (0, 0, 2), (7, 0, 3))}}, e),
        # il leve le bras gauche et l'abat (impact a 0,55 s)
        'attack': a(1.3, False, {
            'corps': {'rot': cle(0, REPOS, 0.35, (6, 14, 0), 0.55, (-12, -16, 0), 0.8, (-12, -16, 0), 1.3, REPOS)},
            'bras': {'rot': cle(0, REPOS, 0.35, (26, 0, 8), 0.55, (-72, 0, 0), 0.8, (-68, 0, 0), 1.3, REPOS), 'rot_r': cle(0, REPOS, 0.4, (-8, 0, 12), 1.3, REPOS)},
            'avant_bras': {'rot': cle(0, REPOS, 0.35, (18, 0, 0), 0.55, (-38, 0, 0), 0.8, (-34, 0, 0), 1.3, REPOS), 'rot_r': (0, 0, 0)}}, e),
        'death': a(1.8, 'hold', {'corps': {'rot': cle(0, REPOS, 0.4, (4, 0, 4), 1.4, (0, 0, 84), 1.8, (0, 0, 82)), 'pos': cle(0, REPOS, 1.4, (0, -3, 0), 1.8, (0, -3, 0))},
                                 'bras': {'rot': cle(0, REPOS, 1.4, (0, 0, 14), 1.8, (0, 0, 10))}}, e)}


def _marche(L, amp, corps, extra=None):
    d = {'corps': {'rot': onde(L, REPOS, corps), 'pos': onde(L, (0, 0.4, 0), (0, 0.5, 0), cycles=2, n=12)},
         'jambe': {'rot': onde(L, REPOS, (amp, 0, 0)), 'rot_r': onde(L, REPOS, (-amp, 0, 0))},
         'bras': {'rot': onde(L, REPOS, (-8, 0, 3)), 'rot_r': onde(L, REPOS, (8, 0, 3))}}
    d.update(extra or {})
    return a(L, True, d)


def guerrier(e):
    return {
        'idle': a(3.2, True, {'corps': {'rot': onde(3.2, REPOS, (1.2, 2, 0)), 'pos': onde(3.2, REPOS, (0, 0.2, 0))}, 'bras': {'rot': onde(3.2, REPOS, (3, 0, 3), 0.2)}}),
        'walk': _marche(0.8, 34, (0, 0, 7)),
        'attack': a(0.8, False, {                                        # estoc (impact a 0,25 s)
            'corps': {'rot': cle(0, REPOS, 0.12, (4, -18, 0), 0.26, (-8, 24, 0), 0.5, (-6, 18, 0), 0.8, REPOS)},
            'bras': {'rot': (0, 0, 0), 'rot_r': cle(0, REPOS, 0.12, (-10, 0, 0), 0.26, (-6, 0, 0), 0.8, REPOS),
                     'pos': REPOS, 'pos_r': cle(0, REPOS, 0.12, (0, 1, 4), 0.26, (0, 2, -7), 0.5, (0, 2, -5), 0.8, REPOS)},
            'lance': {'rot': cle(0, REPOS, 0.12, (-70, 0, 0), 0.5, (-78, 0, 0), 0.8, REPOS)}}),
        'death': a(1.0, 'hold', {'corps': {'rot': cle(0, REPOS, 0.6, (88, 0, 0), 1.0, (84, 0, 0)), 'pos': cle(0, REPOS, 0.6, (0, 3, 0), 1.0, (0, 3, 0))},
                                 'jambe': {'rot': cle(0, REPOS, 0.6, (50, 0, 0), 1.0, (50, 0, 0))}, 'lance': {'rot': cle(0, REPOS, 1.0, (0, 0, 40))}})}


def heritier(e):
    """Les enfants du chef, a tout age : ils se dandinent, sautillent quand on les arrose ('joie'), et chargent l'arme (ou la tete) en avant."""
    def doux(L, k=1.0):
        return {'tete': {'rot': onde(L, REPOS, (1.5 * k, 0, 2.5 * k), 0.15)}, 'cape': {'rot': onde(L, (3 * k, 0, 0), (3 * k, 0, 1), 0.25)},
                'oreille_l': {'rot': onde(L, REPOS, (3, 0, 5 * k), 0.1)}, 'oreille_r': {'rot': onde(L, REPOS, (3, 0, -5 * k), 0.2)}}
    armes = ('lance', 'sceptre', 'ombrelle')
    estoc = {'rot': cle(0, REPOS, 0.12, (-70, 0, 0), 0.5, (-78, 0, 0), 0.8, REPOS)}
    saut = cle(0, REPOS, 0.15, (0, -0.4, 0), 0.35, (0, 5, 0), 0.55, REPOS, 0.7, (0, -0.4, 0), 0.9, (0, 4, 0), 1.1, REPOS, 1.2, REPOS)
    return {
        'idle': a(3.6, True, dict(doux(3.6), corps={'rot': onde(3.6, REPOS, (1, 2, 1.5)), 'pos': onde(3.6, REPOS, (0, 0.2, 0))}, bras={'rot': onde(3.6, REPOS, (4, 0, 3), 0.2)})),
        'walk': _marche(0.8, 34, (0, 0, 9), doux(0.8, 1.8)),
        'attack': a(0.8, False, dict({n: estoc for n in armes},          # impact a 0,25 s
            corps={'rot': cle(0, REPOS, 0.12, (8, -14, 0), 0.26, (-14, 18, 0), 0.5, (-10, 14, 0), 0.8, REPOS), 'pos': cle(0, REPOS, 0.12, (0, 0, 1.5), 0.26, (0, 0.5, -3), 0.8, REPOS)},
            bras={'rot': (0, 0, 0), 'rot_r': cle(0, REPOS, 0.12, (-10, 0, 0), 0.26, (-6, 0, 0), 0.8, REPOS),
                  'pos': REPOS, 'pos_r': cle(0, REPOS, 0.12, (0, 1, 3), 0.26, (0, 2, -5), 0.5, (0, 2, -4), 0.8, REPOS)})),
        'joie': a(1.2, False, {
            'root': {'pos': saut, 'rot': cle(0, REPOS, 0.35, (0, 0, 8), 0.55, REPOS, 0.9, (0, 0, -8), 1.2, REPOS)},
            'bras': {'rot': cle(0, REPOS, 0.3, (20, 0, 50), 0.9, (20, 0, 50), 1.2, REPOS), 'rot_r': cle(0, REPOS, 0.3, (10, 0, -14), 0.9, (10, 0, -14), 1.2, REPOS)},
            'tete': {'rot': cle(0, REPOS, 0.35, (6, 0, 0), 0.9, (6, 0, 0), 1.2, REPOS)}}),
        'death': a(1.0, 'hold', {'corps': {'rot': cle(0, REPOS, 0.6, (-86, 0, 0), 1.0, (-82, 0, 0)), 'pos': cle(0, REPOS, 0.6, (0, 2, 0), 1.0, (0, 2, 0))},
                                 'jambe': {'rot': cle(0, REPOS, 0.6, (50, 0, 0), 1.0, (50, 0, 0))}})}


def chamane(e):
    ram = {'ramure%d' % k: {'rot': onde(4, REPOS, (3, 0, 2), k * 0.12)} for k in range(5)}
    return {
        'idle': a(4, True, dict(ram, corps={'rot': onde(4, REPOS, (1, 0, 1))}, tete={'rot': onde(4, REPOS, (2, 5, 0), 0.2)}, bras={'rot': onde(4, REPOS, (4, 0, 2), 0.1)})),
        'walk': _marche(1.0, 26, (0, 0, 5), {'tete': {'rot': onde(1.0, REPOS, (0, 0, -4))}}),
        # les epines jaillissent quand le baton touche le sol (impact a 0,7 s)
        'attack': a(1.2, False, {
            'corps': {'rot': cle(0, REPOS, 0.45, (6, 0, 0), 0.7, (-10, 0, 0), 0.95, (-8, 0, 0), 1.2, REPOS)},
            'bras': {'rot': cle(0, REPOS, 0.45, (60, 0, 20), 0.7, (10, 0, 0), 1.2, REPOS), 'rot_r': cle(0, REPOS, 0.45, (18, 0, 0), 0.7, (0, 0, 0), 1.2, REPOS),
                     'pos': REPOS, 'pos_r': cle(0, REPOS, 0.45, (0, 7, 0), 0.7, (0, -0.5, 0), 0.95, (0, -0.5, 0), 1.2, REPOS)},
            'tete': {'rot': cle(0, REPOS, 0.45, (12, 0, 0), 0.7, (-10, 0, 0), 1.2, REPOS)}}),
        'soin': a(1.4, False, dict({'ramure%d' % k: {'rot': cle(0, REPOS, 0.6, (-14, 0, 0), 1.4, REPOS)} for k in range(5)},
            bras={'rot': cle(0, REPOS, 0.4, (70, 0, 26), 1.0, (70, 0, 30), 1.4, REPOS), 'rot_r': cle(0, REPOS, 0.4, (20, 0, -8), 1.0, (20, 0, -8), 1.4, REPOS)},
            tete={'rot': cle(0, REPOS, 0.4, (14, 0, 0), 1.0, (14, 0, 0), 1.4, REPOS)})),
        'death': a(1.2, 'hold', {'corps': {'rot': cle(0, REPOS, 0.8, (-84, 0, 0), 1.2, (-82, 0, 0)), 'pos': cle(0, REPOS, 0.8, (0, 1, 0), 1.2, (0, 1, 0))},
                                 'tete': {'rot': cle(0, REPOS, 1.0, (14, 0, 0))}})}


# ------------------------------------------------------------------ carnivores
def dionee(e):
    def cous(L, amp, pliure=0.0):
        d = {}
        for k in range(3):
            for i in range(3):
                d['cou%d_%d' % (k, i)] = {'rot': onde(L, (-pliure, 0, 0), (amp, amp * 0.6, amp), k * 0.31 + i * 0.12)}
        return d
    idle = cous(5, 3)
    for k in range(3):
        idle['tete%d' % k] = {'rot': onde(5, REPOS, (4, 9, 3), k * 0.4)}
        idle['machoire_h%d' % k] = {'rot': onde(5, REPOS, (6, 0, 0), k * 0.3)}
        idle['machoire_b%d' % k] = {'rot': onde(5, REPOS, (-5, 0, 0), k * 0.3)}
    dig = cous(4, 1.5, 9)
    for k in range(3):                                                   # gueules closes, elles machent
        dig['machoire_h%d' % k] = {'rot': onde(4, (-23, 0, 0), (4, 0, 0), k * 0.2, n=16, cycles=3)}
        dig['machoire_b%d' % k] = {'rot': onde(4, (20, 0, 0), (-3, 0, 0), k * 0.2, n=16, cycles=3)}
    A = {'idle': a(5, True, idle, e), 'digere': a(4, True, dig, e)}
    for k in range(3):                                                   # impact a 0,4 s
        p = (1.0, 1.25, 1.25)[k]
        A['attack%d' % k] = a(0.9, False, {
            'cou%d_0' % k: {'rot': cle(0, REPOS, 0.24, (12 * p, 0, 0), 0.4, (-24 * p, 0, 0), 0.6, (-20 * p, 0, 0), 0.9, REPOS)},
            'cou%d_1' % k: {'rot': cle(0, REPOS, 0.24, (14, 0, 0), 0.4, (-34 * p, 0, 0), 0.6, (-28 * p, 0, 0), 0.9, REPOS)},
            'cou%d_2' % k: {'rot': cle(0, REPOS, 0.24, (8, 0, 0), 0.4, (-14, 0, 0), 0.9, REPOS)},
            'tete%d' % k: {'rot': cle(0, REPOS, 0.24, (6, 0, 0), 0.4, (44 * p, 0, 0), 0.6, (36 * p, 0, 0), 0.9, REPOS)},
            'machoire_h%d' % k: {'rot': cle(0, REPOS, 0.26, (28, 0, 0), 0.4, (-25, 0, 0), 0.62, (-25, 0, 0), 0.9, REPOS)},
            'machoire_b%d' % k: {'rot': cle(0, REPOS, 0.26, (-26, 0, 0), 0.4, (21, 0, 0), 0.62, (21, 0, 0), 0.9, REPOS)}}, e)
    mort = {}
    for k in range(3):
        for i in range(3):
            mort['cou%d_%d' % (k, i)] = {'rot': cle(0, REPOS, 0.3, (6, 0, 0), 1.3, (-38 + i * 4, 0, (8, -14, 14)[k]), 1.6, (-36 + i * 4, 0, (8, -14, 14)[k]))}
        mort['machoire_b%d' % k] = {'rot': cle(0, REPOS, 1.3, (-22, 0, 0))}
    A['death'] = a(1.6, 'hold', mort, e)
    return A


def nepenthes(e):
    def vr(L, amp, moy=REPOS):
        d = {}
        for k in range(4):
            d['vrille%d' % k] = {'rot': onde(L, moy, (amp, 0, amp), k * 0.25)}
            d['lanterne%d' % k] = {'rot': onde(L, REPOS, (7, 0, 7), k * 0.25 + 0.15)}
        return d
    ferme = dict(vr(1.6, 5), corps={'rot': onde(1.6, REPOS, (2.5, 0, 3.5), n=12, cycles=2)}, couvercle={'rot': onde(1.6, (-27, 0, 0), (3, 0, 0), n=12, cycles=2)},
                 restes={'pos': onde(1.6, REPOS, (0, 0.6, 0))})
    return {
        'idle': a(5, True, dict(vr(5, 3), corps={'rot': onde(5, REPOS, (1, 0, 1.2))}, couvercle={'rot': onde(5, REPOS, (4, 0, 0), 0.2)}, restes={'pos': onde(5, REPOS, (0, 0.5, 0)), 'rot': onde(5, REPOS, (0, 8, 0))}), e),
        'ferme': a(1.6, True, ferme, e),
        'digere': a(4, True, dict(vr(4, 2), corps={'rot': onde(4, REPOS, (1, 0, 2))}, couvercle={'rot': onde(4, (-25, 0, 0), (2, 0, 0))}), e),
        # les vrilles fouettent (0,6 s), puis tirent la proie
        'attack': a(1.8, False, {
            'corps': {'rot': cle(0, REPOS, 0.4, (8, 0, 0), 0.65, (-12, 0, 0), 1.3, (-6, 0, 0), 1.8, REPOS)},
            'couvercle': {'rot': cle(0, REPOS, 0.4, (30, 0, 0), 1.4, (34, 0, 0), 1.8, REPOS)},
            'vrille0': {'rot': cle(0, REPOS, 0.4, (18, 0, -12), 0.65, (-46, 24, -10), 1.0, (-40, 24, -10), 1.4, (6, 0, 14), 1.8, REPOS)},
            'vrille3': {'rot': cle(0, REPOS, 0.4, (18, 0, 12), 0.65, (-46, -24, 10), 1.0, (-40, -24, 10), 1.4, (6, 0, -14), 1.8, REPOS)}}, e),
        'death': a(1.6, 'hold', dict({'vrille%d' % k: {'rot': cle(0, REPOS, 1.4, ((-1) ** (k // 2) * 10, 0, 16 if k > 1 else -16))} for k in range(4)},
                                     corps={'rot': cle(0, REPOS, 0.4, (4, 0, -4), 1.3, (-6, 0, 76), 1.6, (-6, 0, 74)), 'pos': cle(0, REPOS, 1.3, (0, 4, 0), 1.6, (0, 4, 0))},
                                     couvercle={'rot': cle(0, REPOS, 1.3, (24, 0, 0))}), e)}


def rossolis(e):
    def fr(L, moy, amp, cyc=1):
        d = {}
        for k in range(7):
            for i, s in enumerate(('', '_2', '_3')):
                d['fronde%d%s' % (k, s)] = {'rot': onde(L, (moy[i], 0, 0), (amp, amp * 0.5 if not i else 0, 0), k / 7 + i * 0.1, n=12, cycles=cyc)}
        return d
    return {
        'idle': a(6, True, dict(fr(6, (0, 0, 0), 4), tige={'rot': onde(6, REPOS, (3, 0, 3))}, fleur={'rot': onde(6, REPOS, (5, 8, 0), 0.2)}), e),
        'ferme': a(2, True, dict(fr(2, (20, 38, 62), 3, 2), tige={'rot': (4, 0, 0)}, fleur={'rot': onde(2, (-22, 0, 0), (4, 6, 0))}), e),
        'digere': a(5, True, dict(fr(5, (9, 20, 40), 2), fleur={'rot': onde(5, (-10, 0, 0), (3, 0, 0))}), e),
        'death': a(1.6, 'hold', dict({'fronde%d%s' % (k, s): {'rot': cle(0, REPOS, 1.2, (v, 0, 0), 1.6, (v * 0.95, 0, 0))} for k in range(7) for s, v in (('', -20), ('_2', -40), ('_3', -44))},
                                     tige={'rot': cle(0, REPOS, 1.2, (-40, 0, 0), 1.6, (-38, 0, 0))}, fleur={'rot': cle(0, REPOS, 1.2, (-34, 0, 0))}), e)}


def rafflesia(e):
    def pe(f):
        return {'petale%d' % k: {'rot': f(k)} for k in range(5)}

    def leurre(L, amp, moy=(0, 0, 0)):
        d = {'leurre%d' % i: {'rot': onde(L, moy, (amp * 0.5, 0, amp), i * 0.08)} for i in range(5)}
        d['grappe'] = {'rot': onde(L, REPOS, (8, 14, 8), 0.4)}
        return d
    return {
        'idle': a(5, True, dict(leurre(5, 2.5), **pe(lambda k: onde(5, (1.5, 0, 0), (2, 0, 0), k * 0.2))), e),
        'ferme': a(1.6, True, dict(leurre(1.6, 1, (4, 0, 0)), **pe(lambda k: onde(1.6, (69, 0, 0), (4, 0, 0), k * 0.2, n=12, cycles=2))), e),
        'digere': a(5, True, dict(leurre(5, 1.5), **pe(lambda k: onde(5, (30, 0, 0), (3, 0, 0), k * 0.2))), e),
        'death': a(1.6, 'hold', dict({'leurre%d' % i: {'rot': cle(0, REPOS, 1.2, (-16, 0, 10), 1.6, (-15, 0, 10))} for i in range(4)},
                                     **pe(lambda k: cle(0, REPOS, 0.4, (22, 0, 0), 1.2, (-7, 0, 0), 1.6, (-7, 0, 0)))), e)}
