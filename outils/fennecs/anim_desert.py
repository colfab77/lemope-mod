"""Animations des nouvelles betes du desert (format GeckoLib, conventions de anims.py)."""
import commun  # noqa
from anims import anim

SIDED = ('elytre', 'mandibule', 'antenne', 'patte1', 'patte2', 'patte3', 'patte4', 'pattebas1', 'pattebas2', 'pattebas3', 'pattebas4',
         'cuisse', 'tibia', 'pied', 'bras', 'avbras', 'oreille', 'collerette', 'moustache', 'roue', 'patin')


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def trepied(T, n=3, amp_y=16, amp_z=14, genou=10):
    """Marche en trepied (insectes) : pattes 1 et 3 a gauche avec 2 a droite, puis l'inverse."""
    out = {}
    for i in range(1, n + 1):
        pa = (i % 2 == 1)
        av, ar, haut = (0, amp_y, 0), (0, -amp_y, 0), (0, 0, amp_z)
        A_ = {0: av, T / 4: haut, T / 2: ar, T: av}
        B_ = {0: ar, T / 2: av, 3 * T / 4: haut, T: ar}
        out['patte%d' % i] = {'rot': A_ if pa else B_, 'rot_r': B_ if pa else A_}
        out['pattebas%d' % i] = {'rot': {0: (0, 0, -genou if pa else 0), T / 2: (0, 0, 0 if pa else -genou), T: (0, 0, -genou if pa else 0)},
                                 'rot_r': {0: (0, 0, 0 if pa else -genou), T / 2: (0, 0, -genou if pa else 0), T: (0, 0, 0 if pa else -genou)}}
    return out


# ====================================================================== scarabee de bat
def scarabee():
    A = {}
    A['idle'] = a(3.2, True, {
        'corps': {'pos': {0: (0, 0, 0), 1.6: (0, -0.25, 0), 3.2: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.0: (-4, 6, 0), 1.8: (-4, 6, 0), 2.4: (2, -4, 0), 3.2: (0, 0, 0)}},
        'antenne': {'rot': {0: (0, 0, 0), 0.4: (-14, 10, 0), 0.6: (0, 0, 0), 2.0: (0, 0, 0), 2.2: (-10, -6, 0), 2.4: (0, 0, 0), 3.2: (0, 0, 0)}},
        'mandibule': {'rot': {0: (0, 0, 0), 1.2: (0, 0, 0), 1.35: (0, 14, 0), 1.5: (0, 0, 0), 3.2: (0, 0, 0)}},
    })
    w = trepied(1.0)
    w.update({'corps': {'rot': {0: (0, 2, 0), 0.5: (0, -2, 0), 1.0: (0, 2, 0)}, 'pos': {0: (0, 0, 0), 0.25: (0, 0.3, 0), 0.5: (0, 0, 0), 0.75: (0, 0.3, 0), 1.0: (0, 0, 0)}},
              'tete': {'rot': {0: (0, -3, 0), 0.5: (0, 3, 0), 1.0: (0, -3, 0)}},
              'antenne': {'rot': {0: (-6, 0, 0), 0.5: (6, 0, 0), 1.0: (-6, 0, 0)}}})
    A['walk'] = a(1.0, True, w)
    r = trepied(0.5, amp_y=22, amp_z=18, genou=14)
    r.update({'corps': {'rot': {0: (2, 3, 0), 0.25: (2, -3, 0), 0.5: (2, 3, 0)}, 'pos': {0: (0, 0, 0), 0.125: (0, 0.6, 0), 0.25: (0, 0, 0), 0.375: (0, 0.6, 0), 0.5: (0, 0, 0)}},
              'tete': {'rot': {0: (8, 0, 0)}}, 'antenne': {'rot': {0: (30, 0, -10)}}})
    A['run'] = a(0.5, True, r)
    # coup de corne : il baisse la tete puis l'arrache vers le haut
    A['attack'] = a(0.7, False, {
        'tete': {'rot': {0: (0, 0, 0), 0.2: (18, 0, 0), 0.38: (-30, 0, 0), 0.7: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.2: (4, 0, 0), 0.38: (-6, 0, 0), 0.7: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.2: (0, -0.8, -1), 0.38: (0, 0.6, -2), 0.7: (0, 0, 0)}},
        'mandibule': {'rot': {0: (0, 0, 0), 0.2: (0, 24, 0), 0.38: (0, -6, 0), 0.7: (0, 0, 0)}},
    })
    # cri : il entrouvre les elytres et vrombit
    A['cri'] = a(1.4, False, {
        'elytre': {'rot': {0: (0, 0, 0), 0.25: (-14, 0, -26), 0.3: (-14, 0, -22), 0.35: (-14, 0, -26), 0.4: (-14, 0, -22), 0.45: (-14, 0, -26), 0.5: (-14, 0, -22),
                           0.55: (-14, 0, -26), 1.0: (-14, 0, -26), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-16, 0, 0), 1.0: (-16, 0, 0), 1.4: (0, 0, 0)}},
        'antenne': {'rot': {0: (0, 0, 0), 0.3: (-30, 0, 16), 1.0: (-30, 0, 16), 1.4: (0, 0, 0)}},
    })
    # mort : il bascule sur le cote, pattes repliees
    dm = {'corps': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 70), 1.0: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 1.0: (0, -4, 0)}}}
    for i in (1, 2, 3):
        dm['patte%d' % i] = {'rot': {0: (0, 0, 0), 1.0: (0, 0, 40)}}
        dm['pattebas%d' % i] = {'rot': {0: (0, 0, 0), 1.0: (0, 0, -60)}}
    A['death'] = a(1.0, 'hold', dm)
    return A


# ====================================================================== gerboise de course
def gerboise():
    A = {}
    A['idle'] = a(3.0, True, {
        'corps': {'pos': {0: (0, 0, 0), 1.5: (0, -0.3, 0), 3.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.6: (-6, 10, 0), 1.2: (-6, 10, 0), 1.6: (0, 0, 0), 2.2: (4, -8, 4), 2.6: (4, -8, 4), 3.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.8: (0, 0, 0), 0.9: (-14, 0, 8), 1.1: (0, 0, 0), 3.0: (0, 0, 0)},
                    'rot_r': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.1: (-12, 0, 6), 2.3: (0, 0, 0), 3.0: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 2.4: (0, 0, 0), 2.5: (-20, 0, 0), 2.7: (0, 0, 0), 3.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 4, 0), 1.5: (2, -4, 0), 3.0: (0, 4, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 1.5: (-8, 6, 0), 3.0: (0, 0, 0)}},
    })
    # marche : petits bonds alternes
    T = 0.7
    A['walk'] = a(T, True, {
        'corps': {'pos': {0: (0, 0, 0), 0.17: (0, 1.0, 0), 0.35: (0, 0, 0), 0.52: (0, 1.0, 0), T: (0, 0, 0)},
                  'rot': {0: (2, 0, 0), 0.17: (-4, 0, 0), 0.35: (2, 0, 0), 0.52: (-4, 0, 0), T: (2, 0, 0)}},
        'cuisse': {'rot': {0: (14, 0, 0), 0.35: (-18, 0, 0), T: (14, 0, 0)}, 'rot_r': {0: (-18, 0, 0), 0.35: (14, 0, 0), T: (-18, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.5: (-20, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.15: (-20, 0, 0), 0.35: (0, 0, 0), T: (0, 0, 0)}},
        'pied': {'rot': {0: (-10, 0, 0), 0.35: (14, 0, 0), T: (-10, 0, 0)}, 'rot_r': {0: (14, 0, 0), 0.35: (-10, 0, 0), T: (14, 0, 0)}},
        'bras': {'rot': {0: (10, 0, 0)}},
        'queue1': {'rot': {0: (-4, 0, 0), 0.17: (4, 0, 0), 0.35: (-4, 0, 0), 0.52: (4, 0, 0), T: (-4, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.17: (4, 0, 0), 0.35: (0, 0, 0), 0.52: (4, 0, 0), T: (0, 0, 0)}},
    })
    # course : grands ricochets, les deux pattes ensemble, la queue en balancier
    T = 0.5
    A['run'] = a(T, True, {
        'corps': {'pos': {0: (0, -1.5, 0), 0.12: (0, 1.5, 0), 0.25: (0, 4.5, 0), 0.38: (0, 2.0, 0), T: (0, -1.5, 0)},
                  'rot': {0: (6, 0, 0), 0.12: (-10, 0, 0), 0.25: (-4, 0, 0), 0.4: (8, 0, 0), T: (6, 0, 0)}},
        'cuisse': {'rot': {0: (34, 0, 0), 0.12: (-40, 0, 0), 0.25: (-30, 0, 0), 0.4: (30, 0, 0), T: (34, 0, 0)}},
        'tibia': {'rot': {0: (-30, 0, 0), 0.12: (10, 0, 0), 0.25: (-10, 0, 0), 0.4: (-40, 0, 0), T: (-30, 0, 0)}},
        'pied': {'rot': {0: (10, 0, 0), 0.12: (40, 0, 0), 0.25: (20, 0, 0), 0.4: (-10, 0, 0), T: (10, 0, 0)}},
        'bras': {'rot': {0: (40, 0, 0)}},
        'oreille': {'rot': {0: (34, 0, -6)}},
        'tete': {'rot': {0: (-6, 0, 0), 0.25: (6, 0, 0), T: (-6, 0, 0)}},
        'queue1': {'rot': {0: (6, 0, 0), 0.12: (-8, 0, 0), 0.3: (10, 0, 0), T: (6, 0, 0)}},
        'queue2': {'rot': {0: (6, 0, 0), 0.2: (-10, 0, 0), 0.4: (8, 0, 0), T: (6, 0, 0)}},
        'queue3': {'rot': {0: (-6, 0, 0), 0.25: (12, 0, 0), T: (-6, 0, 0)}},
    })
    # sprint (coureur a pleine vitesse) : la meme foulee, plus rapide et plus allongee
    T = 0.36
    A['sprint'] = a(T, True, {
        'corps': {'pos': {0: (0, -1.5, 0), 0.09: (0, 2.0, 0), 0.18: (0, 5.0, 0), 0.27: (0, 2.0, 0), T: (0, -1.5, 0)},
                  'rot': {0: (8, 0, 0), 0.09: (-12, 0, 0), 0.18: (-4, 0, 0), 0.28: (10, 0, 0), T: (8, 0, 0)}},
        'cuisse': {'rot': {0: (40, 0, 0), 0.09: (-50, 0, 0), 0.18: (-40, 0, 0), 0.28: (36, 0, 0), T: (40, 0, 0)}},
        'tibia': {'rot': {0: (-34, 0, 0), 0.09: (16, 0, 0), 0.18: (-6, 0, 0), 0.28: (-44, 0, 0), T: (-34, 0, 0)}},
        'pied': {'rot': {0: (10, 0, 0), 0.09: (46, 0, 0), 0.18: (24, 0, 0), 0.28: (-10, 0, 0), T: (10, 0, 0)}},
        'bras': {'rot': {0: (50, 0, 0)}},
        'oreille': {'rot': {0: (44, 0, -8)}},
        'queue1': {'rot': {0: (8, 0, 0), 0.09: (-10, 0, 0), 0.22: (12, 0, 0), T: (8, 0, 0)}},
        'queue3': {'rot': {0: (-8, 0, 0), 0.18: (14, 0, 0), T: (-8, 0, 0)}},
    })
    # saut : en l'air, pattes tendues vers l'arriere puis ramenees
    A['saut'] = a(0.8, True, {
        'corps': {'rot': {0: (-12, 0, 0), 0.4: (4, 0, 0), 0.8: (-12, 0, 0)}},
        'cuisse': {'rot': {0: (-44, 0, 0), 0.4: (20, 0, 0), 0.8: (-44, 0, 0)}},
        'tibia': {'rot': {0: (20, 0, 0), 0.4: (-30, 0, 0), 0.8: (20, 0, 0)}},
        'pied': {'rot': {0: (40, 0, 0), 0.4: (0, 0, 0), 0.8: (40, 0, 0)}},
        'bras': {'rot': {0: (50, 0, 0)}},
        'oreille': {'rot': {0: (40, 0, -10)}},
        'queue1': {'rot': {0: (14, 0, 0)}},
    })
    # ruade : elle pivote et frappe des deux pattes arriere
    A['attack'] = a(0.6, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.2: (20, 0, 0), 0.35: (26, 0, 0), 0.6: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, 2, 0), 0.6: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.2: (30, 0, 0), 0.35: (-70, 0, 0), 0.6: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.2: (-40, 0, 0), 0.35: (30, 0, 0), 0.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-14, 0, 0), 0.6: (0, 0, 0)}},
    })
    # cri : elle se dresse sur ses pattes arriere, oreilles droites
    A['cri'] = a(1.4, False, {
        'corps': {'rot': {0: (0, 0, 0), 0.3: (-34, 0, 0), 1.0: (-34, 0, 0), 1.4: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, 3, 0), 1.0: (0, 3, 0), 1.4: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.3: (24, 0, 0), 1.0: (24, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (26, 0, 0), 1.0: (26, 0, 0), 1.4: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.3: (-16, 0, 6), 1.0: (-16, 0, 6), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (40, 0, 10), 1.0: (40, 0, 10), 1.4: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.3: (20, 0, 0), 1.0: (20, 0, 0), 1.4: (0, 0, 0)}},
    })
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 80), 1.0: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 1.0: (0, -6, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 1.0: (30, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.0: (40, 0, 0)}},
    })
    return A


# ====================================================================== ver des sables
OUVERT = {'machoire_haut': (40, 0, 0), 'machoire_bas': (-40, 0, 0), 'machoire_g': (0, 40, 0), 'machoire_d': (0, -40, 0)}


def _gueule(keys):
    """keys : {t: ouverture 0..1} -> pistes des quatre machoires."""
    out = {}
    for b, v in OUVERT.items():
        out[b] = {'rot': {t: tuple(x * o for x in v) for t, o in keys.items()}}
    return out


def _onde(T, amp, phase_par_anneau=0.06, axe=1, n=None, base=None):
    import ver as v
    n = n or v.N
    out = {}
    for k in range(1, n + 1):
        ph = k * phase_par_anneau * T
        keys = {}
        for i in range(5):
            t = round(T * i / 4, 3)
            s = [0, 1, 0, -1, 0][(i + int(round(ph / (T / 4)))) % 4] if i < 4 else [0, 1, 0, -1][int(round(ph / (T / 4))) % 4]
            vv = [0, 0, 0]
            vv[axe] = amp * s * (0.4 + k / n)
            keys[t] = tuple(vv)
        out['anneau%d' % k] = {'rot': keys}
    if base is not None:
        out['anneau1']['pos'] = {0: (0, base, 0)}
    return out


# hauteurs de l'anneau de base (pixels) : enfoui tout entier, dehors (un peu plus de la moitie hors du sable)
VER_ENFOUI = -200
VER_DEHORS = -62
# bond : cercle de rayon R (pixels) dont le centre est un peu sous le sable ; il jaillit derriere et replonge devant
BOND_R = 60.0
BOND_YC = -0.18
BOND_T = 3.5


def _bond():
    """Le bond : le corps glisse le long d'un meme cercle (chaque anneau suit le precedent) : on voit
    un arc immense sortir du sable derriere, passer au-dessus et replonger devant, la queue en dernier."""
    import math
    import ver as v
    R, yc = BOND_R, BOND_YC * BOND_R
    L = v.N * v.H + 26.0
    alpha = v.H / R                                         # courbure par anneau (radians)
    f0 = -L / R - 0.25                                      # tout sous le sable, la tete juste sous la surface
    f1 = math.pi + 0.35                                     # la queue vient de replonger devant
    T = BOND_T
    n = 35
    pos, rot, dune = {}, {}, {}
    for i in range(n + 1):
        t = round(T * i / n, 3)
        f = f0 + (f1 - f0) * i / n
        pos[t] = (0, round(yc + R * math.sin(f), 2), round(R * math.cos(f), 2))
        rot[t] = (round(math.degrees(f + alpha / 2), 2), 0, 0)
    a_deg = math.degrees(alpha)
    B = {'anneau1': {'pos': pos, 'rot': rot}}
    for k in range(2, v.N + 1):
        B['anneau%d' % k] = {'rot': {0: (round(a_deg - v.PLI, 2), 0, 0)}}
    B['tete'] = {'rot': {0: (round(1.3 * a_deg - v.PLI_TETE, 2), 0, 0)}}
    # la dune : au point de sortie (derriere), puis au point de plongee (devant) quand la queue a quitte le sable
    xs = R * math.cos(math.asin(-BOND_YC))
    tq = T * (0.0 - f0) / (f1 - f0)
    tq = round(tq, 2)
    B['dune'] = {'pos': {0: (0, 0, round(xs, 1)), tq: (0, 1.5, round(xs, 1)), round(tq + 0.05, 2): (0, 0, round(-xs, 1)), T: (0, 0, round(-xs, 1))}}
    # gueule ouverte pendant tout le vol
    B.update(_gueule({0: 0.3, 0.6: 1.0, T * 0.55: 1.0, T * 0.62: 0.4, T: 0.4}))
    # instants utiles au code Java (fraction du bond) : sortie de la tete, plongee de la tete
    th = (math.asin(-BOND_YC) - L / R - f0) / (f1 - f0)
    tp = (math.pi - math.asin(-BOND_YC) - L / R - f0) / (f1 - f0)
    print('bond : sortie tete %.2f, plongee tete %.2f, queue partie %.2f, portee %.2f px' % (th, tp, tq / T, xs))
    return B


def _avant(B):
    """Mes pistes du ver sont ecrites \"x positif = vers l'avant\" ; le format interne veut l'inverse."""
    for nom, ch in B.items():
        if nom.startswith('anneau') or nom == 'tete':
            if 'rot' in ch:
                ch['rot'] = {t: (-x, y, z) for t, (x, y, z) in ch['rot'].items()}
    return B


def ver():
    import ver as v
    N = v.N
    E, D = VER_ENFOUI, VER_DEHORS
    A = {}
    A['enfoui'] = a(2.0, True, {
        'anneau1': {'pos': {0: (0, E, 0)}},
        'dune': {'pos': {0: (0, 0, 0), 0.5: (0, 0.5, 0), 1.0: (0, 0, 0), 1.5: (0, 0.35, 0), 2.0: (0, 0, 0)}},
    })
    # surgir : il creve la dune, monte trop haut d'un coup, retombe, se secoue, gueule beante
    s = {'anneau1': {'pos': {0: (0, E, 0), 0.5: (0, E * 0.45, 0), 0.9: (0, D + 30, 0), 1.2: (0, D + 18, 0), 1.6: (0, D, 0)},
                     'rot': {0: (0, 0, 0), 0.9: (-10, 0, 0), 1.3: (4, 0, 0), 1.6: (0, 0, 0)}},
         'dune': {'pos': {0: (0, 0, 0), 0.3: (0, 3, 0), 0.7: (0, 0, 0)}},
         'tete': {'rot': {0: (0, 0, 0), 0.9: (-34, 0, 0), 1.1: (-30, 10, 0), 1.3: (-30, -10, 0), 1.6: (0, 0, 0)}}}
    for k in range(2, N + 1):
        s['anneau%d' % k] = {'rot': {0: (0, 0, 0), 0.9: (-2, 0, 0), 1.25: (1.5, 0, 0), 1.6: (0, 0, 0)}}
    s.update(_gueule({0: 0, 0.7: 0, 1.0: 1.2, 1.3: 1.2, 1.6: 0.3}))
    A['surgir'] = a(1.6, 'hold', _avant(s))
    # plonger : il se courbe vers l'avant, tete la premiere, et s'enfonce
    pl = {'anneau1': {'pos': {0: (0, D, 0), 0.25: (0, D + 6, 0), 1.2: (0, E, 0)}, 'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 1.2: (40, 0, 0)}},
          'tete': {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 1.2: (40, 0, 0)}}}
    for k in range(2, N + 1):
        pl['anneau%d' % k] = {'rot': {0: (0, 0, 0), 0.4: (4, 0, 0), 1.2: (5, 0, 0)}}
    A['plonger'] = a(1.2, 'hold', _avant(pl))
    idle = _onde(5.0, 2.0, axe=2, base=D)
    idle.update(_gueule({0: 0.05, 2.5: 0.25, 5.0: 0.05}))
    idle['tete'] = {'rot': {0: (0, 0, 0), 1.5: (-8, 12, 0), 3.0: (-4, -10, 0), 5.0: (0, 0, 0)}}
    A['idle'] = a(5.0, True, _avant(idle))
    w = _onde(1.8, 4, axe=2, base=D)
    w.update(_gueule({0: 0.1, 0.9: 0.35, 1.8: 0.1}))
    A['walk'] = a(1.8, True, w)
    r = _onde(1.0, 6, axe=2, base=D)
    r.update(_gueule({0: 0.5, 0.5: 0.9, 1.0: 0.5}))
    A['run'] = a(1.0, True, r)
    # morsure : il se rejette en arriere, puis tout le corps s'abat vers l'avant, gueule grande ouverte, et claque
    at = {'anneau%d' % k: {'rot': {0: (0, 0, 0), 0.35: (-2.2, 0, 0), 0.6: (4.5 if k > 7 else 1.0, 0, 0), 1.1: (0, 0, 0)}} for k in range(2, N + 1)}
    at['anneau1'] = {'pos': {0: (0, D, 0), 0.35: (0, D + 6, 0), 0.6: (0, D + 10, 0), 1.1: (0, D, 0)}}
    at['tete'] = {'rot': {0: (0, 0, 0), 0.35: (-24, 0, 0), 0.6: (18, 0, 0), 1.1: (0, 0, 0)}}
    at.update(_gueule({0: 0.1, 0.3: 1.3, 0.56: 1.3, 0.64: 0.0, 1.1: 0.1}))
    A['attack'] = a(1.1, False, _avant(at))
    # rugissement : la tete vers le ciel, le corps tendu qui vibre, les quatre machoires grandes ouvertes
    cri = {'anneau%d' % k: {'rot': {0: (0, 0, 0), 0.5: (-2.6, 0, 0), 2.0: (-2.6, 0, 0), 2.6: (0, 0, 0)}} for k in range(2, N + 1)}
    for k in range(6, N + 1, 2):
        cri['anneau%d' % k]['rot'].update({0.9: (-2.6, 0, 1.5), 1.1: (-2.6, 0, -1.5), 1.3: (-2.6, 0, 1.5), 1.5: (-2.6, 0, -1.5)})
    cri['anneau1'] = {'pos': {0: (0, D, 0), 0.5: (0, D + 8, 0), 2.0: (0, D + 8, 0), 2.6: (0, D, 0)}}
    cri['tete'] = {'rot': {0: (0, 0, 0), 0.5: (-46, 0, 0), 0.6: (-44, 4, 0), 0.7: (-46, -4, 0), 0.8: (-44, 4, 0), 0.9: (-46, -4, 0), 2.0: (-46, 0, 0), 2.6: (0, 0, 0)}}
    cri.update(_gueule({0: 0.1, 0.5: 1.4, 2.0: 1.4, 2.6: 0.1}))
    A['cri'] = a(2.6, False, _avant(cri))
    # mort : la colonne s'effondre de tout son long sur le sable, puis s'enfonce a moitie
    de = {'anneau%d' % k: {'rot': {0: (0, 0, 0), 0.8: (-1, 0, 0), 1.6: (-0.5, 0, 2 if k % 2 else -2), 3.0: (-0.5, 0, 2 if k % 2 else -2)}} for k in range(2, N + 1)}
    de['anneau1'] = {'pos': {0: (0, D, 0), 0.8: (0, D + 14, 0), 1.6: (0, -2, 30), 3.0: (0, -6, 30)},
                     'rot': {0: (0, 0, 0), 0.8: (-10, 0, 0), 1.6: (80, 0, 0), 1.8: (76, 0, 0), 3.0: (80, 0, 0)}}
    de['tete'] = {'rot': {0: (0, 0, 0), 0.8: (-40, 0, 0), 1.6: (10, 0, 20), 3.0: (10, 0, 20)}}
    de.update(_gueule({0: 0.5, 0.8: 1.4, 1.6: 1.0, 3.0: 0.7}))
    A['death'] = a(3.0, 'hold', _avant(de))
    A['bond'] = a(BOND_T, 'hold', _avant(_bond()))
    _lineaire(A, 'bond', ['anneau1'])
    for k in A['bond']['bones']['anneau1']['position'].values():
        k['easing'] = 'linear'
    return A


# ====================================================================== lezard a collerette
def _quadru(T, amp=22, lev=14, coude=10):
    """Marche en diagonale : avant gauche + arriere droite, puis l'inverse ; le corps ondule en S."""
    A_ = {0: (0, amp, 0), T / 4: (0, 0, lev), T / 2: (0, -amp, 0), T: (0, amp, 0)}
    B_ = {0: (0, -amp, 0), T / 2: (0, amp, 0), 3 * T / 4: (0, 0, lev), T: (0, -amp, 0)}
    return {
        'patte1': {'rot': A_, 'rot_r': B_}, 'patte2': {'rot': B_, 'rot_r': A_},
        'pattebas1': {'rot': {0: (0, 0, 0), T / 4: (0, 0, -coude), T / 2: (0, 0, 0), T: (0, 0, 0)},
                      'rot_r': {0: (0, 0, 0), 3 * T / 4: (0, 0, -coude), T: (0, 0, 0)}},
        'pattebas2': {'rot': {0: (0, 0, 0), 3 * T / 4: (0, 0, -coude), T: (0, 0, 0)},
                      'rot_r': {0: (0, 0, 0), T / 4: (0, 0, -coude), T / 2: (0, 0, 0), T: (0, 0, 0)}},
        'corps': {'rot': {0: (0, -6, 0), T / 2: (0, 6, 0), T: (0, -6, 0)}},
        'cou': {'rot': {0: (0, 5, 0), T / 2: (0, -5, 0), T: (0, 5, 0)}},
        'queue1': {'rot': {0: (0, 8, 0), T / 2: (0, -8, 0), T: (0, 8, 0)}},
        'queue2': {'rot': {0: (0, 10, 0), T / 2: (0, -10, 0), T: (0, 10, 0)}},
        'queue3': {'rot': {0: (0, 12, 0), T / 2: (0, -12, 0), T: (0, 12, 0)}},
        'queue4': {'rot': {0: (0, 14, 0), T / 2: (0, -14, 0), T: (0, 14, 0)}},
    }


COLLERETTE = (0, 62, 0)


def lezard():
    A = {}
    A['idle'] = a(4.0, True, {
        'cou': {'rot': {0: (0, 0, 0), 0.4: (-6, 0, 0), 0.6: (0, 0, 0), 0.8: (-6, 0, 0), 1.0: (0, 0, 0), 2.6: (0, 14, 0), 3.4: (0, 14, 0), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.1: (-8, 0, 0), 2.3: (0, 0, 0), 4.0: (0, 0, 0)}},
        'collerette': {'rot': {0: (0, 0, 0), 3.0: (0, 0, 0), 3.15: (0, 14, 0), 3.4: (0, 0, 0), 4.0: (0, 0, 0)}},
        'queue3': {'rot': {0: (0, 0, 0), 2.0: (0, 8, 0), 4.0: (0, 0, 0)}},
        'queue4': {'rot': {0: (0, 0, 0), 2.0: (0, 14, 0), 4.0: (0, 0, 0)}},
    })
    A['walk'] = a(1.1, True, _quadru(1.1))
    r = _quadru(0.5, amp=30, lev=20, coude=14)
    r['corps']['pos'] = {0: (0, 0, 0), 0.125: (0, 1.4, 0), 0.25: (0, 0, 0), 0.375: (0, 1.4, 0), 0.5: (0, 0, 0)}
    r['queue1']['rot'] = {0: (-10, 8, 0), 0.25: (-10, -8, 0), 0.5: (-10, 8, 0)}
    A['run'] = a(0.5, True, r)
    # morsure : collerette ouverte d'un coup, il se jette en avant gueule ouverte
    A['attack'] = a(0.7, False, {
        'collerette': {'rot': {0: (0, 0, 0), 0.12: COLLERETTE, 0.55: COLLERETTE, 0.7: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.15: (-34, 0, 0), 0.35: (-34, 0, 0), 0.42: (0, 0, 0), 0.7: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.15: (-10, 0, 0), 0.38: (12, 0, 0), 0.7: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.38: (0, 0, -3), 0.7: (0, 0, 0)}},
    })
    # menace : il se dresse, collerette grande ouverte, gueule beante, et siffle
    A['cri'] = a(1.6, False, {
        'collerette': {'rot': {0: (0, 0, 0), 0.25: COLLERETTE, 1.3: COLLERETTE, 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.25: (-38, 0, 0), 1.3: (-38, 0, 0), 1.6: (0, 0, 0)}},
        'corps': {'rot': {0: (0, 0, 0), 0.3: (-16, 0, 0), 1.3: (-16, 0, 0), 1.6: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.3: (0, 2.4, 0), 1.3: (0, 2.4, 0), 1.6: (0, 0, 0)}},
        'patte1': {'rot': {0: (0, 0, 0), 0.3: (24, 0, 0), 1.3: (24, 0, 0), 1.6: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.3: (10, 0, 0), 1.3: (10, 0, 0), 1.6: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 0.3: (-14, 0, 0), 1.3: (-14, 0, 0), 1.6: (0, 0, 0)}},
    })
    A['death'] = a(1.0, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 80), 1.0: (0, 0, 90)}, 'pos': {0: (0, 0, 0), 1.0: (0, -3, 0)}},
        'collerette': {'rot': {0: (0, 0, 0), 1.0: (0, 30, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 1.0: (-20, 0, 0)}},
    })
    return A


# ====================================================================== char a voile
def _lineaire(A, nom, bones):
    for b in bones:
        for k in A[nom]['bones'].get(b, {}).get('rotation', {}).values():
            k['easing'] = 'linear'


def char():
    A = {}
    flot = {'voile': {'rot': {0: (0, 2, 0), 1.0: (0, -2, 0), 2.0: (0, 2, 0)}}}
    A['idle'] = a(2.0, True, flot)

    def roule(T, tours=1):
        out = {}
        for r in ('roue_l', 'roue_r', 'roue_avant'):
            out[r] = {'rot': {round(T * i / 4, 3): (-90 * i * tours, 0, 0) for i in range(5)}}
        return out
    w = roule(1.2)
    w.update({'voile': {'rot': {0: (0, -8, 0), 0.6: (0, -10, 0), 1.2: (0, -8, 0)}}})
    A['walk'] = a(1.2, True, w)
    r = roule(0.5)
    r.update({'voile': {'rot': {0: (0, -14, 0), 0.25: (0, -16, 0), 0.5: (0, -14, 0)}},
              'chassis': {'rot': {0: (0, 0, 2), 0.25: (0, 0, 3), 0.5: (0, 0, 2)}, 'pos': {0: (0, 0, 0), 0.12: (0, 0.3, 0), 0.25: (0, 0, 0), 0.38: (0, 0.3, 0), 0.5: (0, 0, 0)}}})
    A['run'] = a(0.5, True, r)
    A['attack'] = a(0.3, False, {'chassis': {'rot': {0: (0, 0, 0), 0.15: (-3, 0, 0), 0.3: (0, 0, 0)}}})
    A['cri'] = a(0.6, False, {'voile': {'rot': {0: (0, 0, 0), 0.2: (0, 14, 0), 0.4: (0, -14, 0), 0.6: (0, 0, 0)}}})
    A['death'] = a(1.0, 'hold', {'chassis': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 70)}}, 'mat': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 20)}}})
    for nom in ('walk', 'run'):
        _lineaire(A, nom, ('roue_l', 'roue_r', 'roue_avant'))
    return A
