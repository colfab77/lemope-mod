"""Animations du kraken et des sirenes (format GeckoLib, conventions : boss_squelettes/anims.py).
Les temps d'impact des attaques du kraken sont repris dans ocean/KrakenEntity.java."""
import kraken
from anim_epique import onde
from anims import anim

BRAS = ['bras%d_%d' % (i, k) for i in kraken.BRAS for k in range(1, 6)]
CHASSE = ['chasse%d' % k for k in range(1, 6)]
COTES = BRAS + CHASSE + ['massue', 'voile1', 'voile2', 'voile3', 'aileron', 'aileron2', 'oeil', 'bras', 'avbras', 'main', 'hanche', 'oreille', 'meche1', 'meche2', 'palme2']


def a(L, boucle, os_, e):
    os_ = {k: dict(v) for k, v in os_.items()}
    for v in os_.values():
        for c in ('pos', 'pos_r'):
            if c in v:
                k = v[c] if isinstance(v[c], dict) else {0: v[c]}
                v[c] = {t: tuple(x * e for x in p) for t, p in k.items()}
    return anim(L, boucle, os_, COTES)


# ====================================================================== kraken
def cible(i, elevations):
    """Rotation de chaque os d'un bras pour obtenir ces elevations (degres)."""
    prof, avant, r = kraken.PROFILS[i], 0, []
    for k in range(5):
        d = elevations[k] - prof[2 * k]
        r.append(d - avant)
        avant = d
    return r


NAGE = {1: (-66, -80, -92, -84, -66), 2: (-60, -76, -90, -96, -84), 3: (-60, -78, -94, -88, -70), 4: (-62, -80, -92, -100, -90)}


def houle(L, amp, cycles=1, facteur=1.0):
    """Tous les bras ondulent, chacun a son heure ; l'onde court de la base a la pointe."""
    o = {}
    for i in kraken.BRAS:
        for k in range(1, 6):
            for cle, d in (('rot', 0.0), ('rot_r', 0.37)):
                o.setdefault('bras%d_%d' % (i, k), {})[cle] = onde(L, (0, 0, 0), (amp * (0.35 + 0.28 * k), amp * 0.4 * (1 if i % 2 else -1), 0), i * 0.23 + k * 0.13 + d, n=8 * cycles, cycles=cycles)
    for k in range(1, 6):
        for cle, d in (('rot', 0.0), ('rot_r', 0.42)):
            o.setdefault('chasse%d' % k, {})[cle] = onde(L, (0, 0, 0), (amp * 0.8 * facteur, amp * 0.7 * facteur, 0), k * 0.12 + d, n=8 * cycles, cycles=cycles)
    o['aileron'] = {'rot': onde(L, (0, 0, 0), (0, amp * 1.2, 0), n=8 * cycles, cycles=cycles)}
    o['aileron2'] = {'rot': onde(L, (0, 0, 0), (0, amp * 2.0, 0), 0.16, n=8 * cycles, cycles=cycles)}
    o['manteau1'] = {'rot': onde(L, (0, 0, 0), (amp * 0.25, 0, 0))}
    o['manteau2'] = {'rot': onde(L, (0, 0, 0), (amp * 0.35, 0, 0), 0.1)}
    o['manteau3'] = {'rot': onde(L, (0, 0, 0), (amp * 0.5, 0, 0), 0.2)}
    o['ancre'] = {'rot': onde(L, (0, 0, 0), (amp * 0.6, 0, amp * 0.3), 0.2)}
    o['bec_h'] = {'rot': onde(L, (3, 0, 0), (3, 0, 0))}
    o['bec_b'] = {'rot': onde(L, (-5, 0, 0), (5, 0, 0))}
    return o


def tous_bras(L, etapes):
    """etapes : [(temps, {paire: elevations} ou None pour le repos)]."""
    o = {}
    for i in kraken.BRAS:
        r = [(t, cible(i, c[i]) if c and i in c else [0] * 5) for t, c in etapes]
        for k in range(5):
            o['bras%d_%d' % (i, k + 1)] = {'rot': {t: (v[k], 0, 0) for t, v in r}}
    return o


def chasse(etapes):
    """etapes : [(temps, 5 rotations X)]"""
    return {'chasse%d' % (k + 1): {'rot': {t: (v[k], 0, 0) for t, v in etapes}} for k in range(5)}


def kraken_anims(e):
    A = {}
    A['idle'] = a(6.0, True, dict(houle(6.0, 7), corps={'pos': onde(6, (0, 0, 0), (0, 1.0, 0))}), e)
    # nage : le manteau devant, les bras se referment d'un coup puis se rouvrent
    L, o = 2.4, {}
    for i in kraken.BRAS:
        r = cible(i, NAGE[i])
        for k in range(5):
            o['bras%d_%d' % (i, k + 1)] = {'rot': onde(L, (r[k] + (7 if k == 0 else 0), 0, 0), (13 if k == 0 else -7, 0, 0), 0.10 * k)}
    for k, x in enumerate((-60, -40, -30, -10, 6)):
        o['chasse%d' % (k + 1)] = {'rot': onde(L, (x, 0, 0), (6, 4, 0), 0.12 * k)}
    o['corps'] = {'rot': (-62, 0, 0), 'pos': onde(L, (0, 26, 0), (0, 0, 5), 0.2)}
    o['tete'] = {'rot': onde(L, (16, 0, 0), (2, 0, 0))}
    o['aileron'] = {'rot': onde(L, (0, 0, 0), (0, 16, 0))}
    o['aileron2'] = {'rot': onde(L, (0, 0, 0), (0, 22, 0), 0.16)}
    A['nage'] = a(L, True, o, e)
    # fouet : les deux massues montent, s'abattent devant (impact a 0,9 s)
    o = chasse([(0, (0,) * 5), (0.6, (26, 14, 10, 10, 10)), (0.9, (-14, -34, -44, -30, -10)), (1.15, (-14, -34, -44, -30, -10)), (1.7, (0,) * 5)])
    o['corps'] = {'rot': {0: (0, 0, 0), 0.6: (10, 0, 0), 0.9: (-14, 0, 0), 1.15: (-12, 0, 0), 1.7: (0, 0, 0)}}
    o['bec_b'] = {'rot': {0: (0, 0, 0), 0.6: (-34, 0, 0), 1.15: (-34, 0, 0), 1.7: (0, 0, 0)}}
    A['fouet'] = a(1.7, False, o, e)
    # etreinte : les bras de devant s'ouvrent puis se referment sur la gueule (prise a 0,7 s, 3 s en tout)
    ouvre = {1: (-10, 20, 40, 60, 70), 2: (-10, 14, 30, 50, 60)}
    ferme = {1: (4, 62, 112, 160, 215), 2: (0, 50, 100, 150, 200)}
    o = tous_bras(3.0, [(0, None), (0.5, ouvre), (0.8, ferme), (2.5, ferme), (3.0, None)])
    o['bec_h'] = {'rot': {0: (0, 0, 0), 0.8: (20, 0, 0), 1.1: (0, 0, 0), 1.5: (20, 0, 0), 1.8: (0, 0, 0), 2.2: (20, 0, 0), 3.0: (0, 0, 0)}}
    o['bec_b'] = {'rot': {0: (0, 0, 0), 0.8: (-36, 0, 0), 1.1: (0, 0, 0), 1.5: (-36, 0, 0), 1.8: (0, 0, 0), 2.2: (-36, 0, 0), 3.0: (0, 0, 0)}}
    A['etreinte'] = a(3.0, False, o, e)
    # encre : il se ramasse, puis tout s'ouvre (nuage a 0,8 s)
    serre = {1: (-62, -50, -20, 10, 40), 2: (-66, -56, -20, 10, 40), 3: (-66, -56, -20, 10, 40), 4: (-66, -56, -20, 10, 40)}
    large = {1: (-4, 4, 8, 20, 40), 2: (-6, 2, 6, 14, 30), 3: (-8, 0, 4, 10, 20), 4: (-8, 0, 4, 10, 20)}
    o = tous_bras(1.8, [(0, None), (0.6, serre), (0.85, large), (1.2, large), (1.8, None)])
    o['corps'] = {'pos': {0: (0, 0, 0), 0.6: (0, -5, 0), 0.85: (0, 9, 0), 1.8: (0, 0, 0)}}
    A['encre'] = a(1.8, False, o, e)
    # tourbillon : il tourne sur lui-meme, bras etendus (5 s)
    o = tous_bras(5.0, [(0, None), (0.8, large), (4.4, large), (5.0, None)])
    o['corps'] = {'rot': {0: (0, 0, 0), 0.8: (0, -60, 0), 1.7: (0, -360, 0), 2.6: (0, -720, 0), 3.5: (0, -1080, 0), 4.4: (0, -1400, 0), 5.0: (0, -1440, 0)}}
    A['tourbillon'] = a(5.0, False, o, e)
    mou = {1: (-20, -40, -30, -20, -10), 2: (-24, -40, -30, -20, -10), 3: (-24, -36, -26, -16, -10), 4: (-24, -36, -26, -16, -10)}
    o = tous_bras(3.0, [(0, None), (0.6, large), (2.4, mou), (3.0, mou)])
    o.update(chasse([(0, (0,) * 5), (0.6, (20, 10, 10, 10, 10)), (2.4, (-30, -40, -40, -30, -20)), (3.0, (-30, -40, -40, -30, -20))]))
    o['corps'] = {'rot': {0: (0, 0, 0), 0.6: (14, 0, 0), 2.4: (6, 0, 34), 3.0: (6, 0, 36)}, 'pos': {0: (0, 0, 0), 2.4: (0, -8, 0), 3.0: (0, -9, 0)}}
    A['death'] = a(3.0, 'hold', o, e)
    return A


# ====================================================================== sirenes
def flotte(L, amp=1.0):
    o = {'corps': {'pos': onde(L, (0, 0, 0), (0, 1.3 * amp, 0)), 'rot': onde(L, (0, 0, 0), (1.5 * amp, 0, 1.2 * amp), 0.2)}}
    for k in range(1, 6):
        o['queue%d' % k] = {'rot': onde(L, (0, 0, 0), ((3 + k) * amp, (1.5 + k * 0.6) * amp, 0), 0.11 * k)}
    o['palme1'] = {'rot': onde(L, (0, 0, 0), (12 * amp, 0, 0), 0.62)}
    o['palme2'] = {'rot': onde(L, (0, 0, 0), (9 * amp, 0, 8 * amp), 0.74)}
    o['hanche'] = {'rot': onde(L, (0, 0, 2), (3 * amp, 0, 5 * amp), 0.2)}
    o['cheveux1'] = {'rot': onde(L, (0, 0, 0), (4 * amp, 0, 2 * amp), 0.1)}
    o['cheveux2'] = {'rot': onde(L, (0, 0, 0), (6 * amp, 0, 4 * amp), 0.24)}
    o['cheveux3'] = {'rot': onde(L, (0, 0, 0), (8 * amp, 0, 6 * amp), 0.38)}
    o['meche1'] = {'rot': onde(L, (0, 0, 2), (3 * amp, 0, 3 * amp), 0.15)}
    o['meche2'] = {'rot': onde(L, (0, 0, 0), (5 * amp, 0, 4 * amp), 0.3)}
    o['oreille'] = {'rot': onde(L, (0, 0, 0), (0, 9 * amp, 0), 0.3)}
    return o


def sirenes_anims(e, garde):
    A = {}
    o = flotte(4.0)
    o['torse'] = {'rot': onde(4, (0, 0, 0), (1.2, 2.5, 0))}
    o['tete'] = {'rot': onde(4, (0, 0, 0), (1.5, 4, 1.5), 0.2)}
    o['bras'] = {'rot': onde(4, (0, 0, 2), (4, 0, 3), 0.1)}
    o['avbras'] = {'rot': onde(4, (0, 0, 0), (4, 0, 0), 0.25)}
    A['idle'] = a(4.0, True, o, e)
    L = 1.2
    o = {'corps': {'rot': onde(L, (-66, 0, 0), (5, 0, 0)), 'pos': onde(L, (0, 0, 0), (0, 1.2, 0), 0.2)}, 'cou': {'rot': (18, 0, 0)},
         'tete': {'rot': onde(L, (34, 0, 0), (-4, 0, 0))}, 'palme1': {'rot': onde(L, (34, 0, 0), (26, 0, 0), 0.6)}, 'palme2': {'rot': onde(L, (0, 0, 0), (14, 0, 0), 0.72)},
         'cheveux1': {'rot': onde(L, (-30, 0, 0), (5, 0, 0), 0.1)}, 'cheveux2': {'rot': onde(L, (-6, 0, 0), (8, 0, 0), 0.25)}, 'cheveux3': {'rot': onde(L, (0, 0, 0), (10, 0, 0), 0.4)},
         'meche1': {'rot': onde(L, (-62, 0, 14), (4, 0, 0), 0.1)}, 'meche2': {'rot': onde(L, (0, 0, 0), (8, 0, 0), 0.3)}, 'hanche': {'rot': onde(L, (0, 0, -6), (6, 0, 0), 0.2)},
         'bras': {'rot': onde(L, (-34, 0, 6), (5, 0, 0)), 'rot_r': onde(L, (-34, 0, -6), (5, 0, 0))}, 'avbras': {'rot': (-20, 0, 0)}, 'oreille': {'rot': (0, -24, 0)}}
    for k, x in enumerate((10, 18, 24, 27, 18)):
        o['queue%d' % (k + 1)] = {'rot': onde(L, (x, 0, 0), (7 + 2.5 * k, 0, 0), 0.12 * (k + 1))}
    if garde:                                                        # la lance pointe vers l'avant
        o['arme'] = {'rot': (22, 0, 0)}
    A['swim'] = a(L, True, o, e)
    A['walk'] = A['swim']
    # coup : la gardienne pique avec son trident ; la chanteuse repousse de la main
    o = {'torse': {'rot': {0: (0, 0, 0), 0.25: (0, -26, 0), 0.42: (-10, 24, 0), 0.8: (0, 0, 0)}},
         'bras': {'rot': {0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.25: (-46, 0, 0), 0.42: (62, 0, 0), 0.8: (0, 0, 0)}}}
    if garde:
        o['arme'] = {'rot': {0: (0, 0, 0), 0.25: (-74, 0, 0), 0.42: (-138, 0, 0), 0.6: (-120, 0, 0), 0.8: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.25: (0, 0, 8), 0.42: (0, 0, -12), 0.8: (0, 0, 0)}}
    A['attack'] = a(0.8, False, o, e)
    # chant : tete levee, bras ouverts, tout le corps ondule (2 s)
    o = {'tete': {'rot': {0: (0, 0, 0), 0.4: (16, 0, 0), 0.9: (16, 10, 6), 1.4: (16, -10, -6), 2.0: (0, 0, 0)}},
         'torse': {'rot': {0: (0, 0, 0), 0.4: (8, 0, 0), 1.5: (8, 0, 0), 2.0: (0, 0, 0)}},
         'bras': {'rot': {0: (0, 0, 0), 0.4: (10, 0, 10), 1.5: (10, 0, 10), 2.0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.4: (56, 0, -34), 0.9: (66, 0, -20), 1.4: (56, 0, -34), 2.0: (0, 0, 0)}},
         'avbras': {'rot': {0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.4: (18, 0, 0), 1.5: (18, 0, 0), 2.0: (0, 0, 0)}}}
    A['chant'] = a(2.0, False, o, e)
    A['death'] = a(1.6, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 1.2: (52, 0, 20), 1.6: (56, 0, 22)}, 'pos': {0: (0, 0, 0), 1.6: (0, -8, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.6: (18, 0, 10)}}, 'bras': {'rot': {0: (0, 0, 0), 1.6: (40, 0, 40)}},
        'queue2': {'rot': {0: (0, 0, 0), 1.6: (-18, 0, 0)}}, 'queue4': {'rot': {0: (0, 0, 0), 1.6: (-20, 0, 0)}}}, e)
    return A
