"""Animations des Chevaliers corrompus.

Bras droit = arme. L'os 'arme' est vertical au repos : son inclinaison dans l'espace est la somme
bras + avant-bras + arme (negatif = la pointe part vers l'avant).
"""
import chemins_chevaliers  # noqa: F401
import numpy as np
import geo
import chevalier
from anims import anim, interp, pose

SOUPLES = ('cape', 'tabard', 'arme', 'ecu')
COTES = {'bras', 'avbras', 'main', 'cuisse', 'tibia', 'pied'}


def a(duree, boucle, os_):
    return anim(duree, boucle, os_, COTES)


def bras_arme(cles):
    """cles = {t: (bras, avbras rx, inclinaison voulue de l'arme)} -> pistes du bras droit et de l'arme."""
    return ({t: b for t, (b, f, n) in cles.items()}, {t: (f, 0, 0) for t, (b, f, n) in cles.items()},
            {t: (n - b[0] - f, 0, 0) for t, (b, f, n) in cles.items()})


def _coins(m):
    """{os: coins de ses cubes}, rotations propres des cubes comprises."""
    out = {}
    for b in m.bones:
        P = []
        for c in b.cubes:
            q = np.array(list(geo.corners(c).values()) if isinstance(geo.corners(c), dict) else geo.corners(c), float)
            if c.rotation:
                pv = np.array(c.pivot, float)
                q = (q - pv) @ np.array(geo.rot_matrix(*c.rotation), float).T + pv
            P.append(q)
        if P:
            out[b.name] = np.concatenate(P)
    return out


def _bas(m, A, t, arme=False):
    """Point le plus bas (hauteur) du corps, ou de l'arme, a l'instant t."""
    if not hasattr(m, 'coins'):
        m.coins = _coins(m)
    T = geo.bone_transforms(m, pose(A, t))
    y = []
    for nom, P in m.coins.items():
        if nom == 'arme' if arme else not nom.startswith(SOUPLES):
            o, f = np.array(T[nom]([0, 0, 0])), T[nom]
            ligne = np.array([f(e)[1] - o[1] for e in ([1, 0, 0], [0, 1, 0], [0, 0, 1])])
            y.append((P @ ligne).min() + o[1])
    return float(min(y))


def au_sol(m, A, pas=0.1):
    """Garde les pieds (ou les genoux, ou le corps couche) sur le sol, et empeche l'arme de le traverser."""
    B, L = A['bones'], A['animation_length']
    ts = sorted({round(t, 2) for t in np.linspace(0, L, max(2, int(round(L / pas)) + 1))} |
                {round(float(k), 2) for o in ('bassin', 'cuisse_l', 'arme') for c in B.get(o, {}).values() for k in c})
    zero = _bas(m, {'bones': {}}, 0)
    bas = B.setdefault('bassin', {})
    pos = bas.get('position', {'0.00': {'vector': [0, 0, 0]}})
    neuf = {}
    for t in ts:
        neuf['%.2f' % t] = {'vector': list(interp(pos, t)), 'easing': 'linear'}
    bas['position'] = neuf
    for t in ts:
        v = neuf['%.2f' % t]['vector']
        for _ in range(3):
            v[1] = round(v[1] - (_bas(m, A, t) - zero), 2)
    if 'arme' in B and 'rotation' in B['arme']:
        rot = {'%.2f' % t: {'vector': list(interp(B['arme']['rotation'], t)), 'easing': 'linear'} for t in ts}
        B['arme']['rotation'] = rot
        for t in ts:
            v = rot['%.2f' % t]['vector']
            r0 = v[0]
            for e in [0] + [s * k for k in range(2, 181, 2) for s in (1, -1)]:
                v[0] = round(r0 + e, 2)
                if _bas(m, A, t, True) >= zero - 0.3:
                    break
    return A


def marche(T, amp, lourd, course=False):
    q = T / 4
    d = 14 if course else 5 if lourd else 3
    return a(T, True, {
        'bassin': {'pos': {0: (0, 0, 0), q: (0, 0.9, 0), 2 * q: (0, 0, 0), 3 * q: (0, 0.9, 0), T: (0, 0, 0)},
                   'rot': {0: (0, 5, 0), 2 * q: (0, -5, 0), T: (0, 5, 0)}},
        'torse': {'rot': {0: (-d, -9, 2), 2 * q: (-d, 9, -2), T: (-d, -9, 2)}},
        'tete': {'rot': {0: (d * 0.7, 4, 0), 2 * q: (d * 0.7, -4, 0), T: (d * 0.7, 4, 0)}},
        'cuisse': {'rot': {0: (amp, 0, 0), 2 * q: (-amp, 0, 0), T: (amp, 0, 0)},
                   'rot_r': {0: (-amp, 0, 0), 2 * q: (amp, 0, 0), T: (-amp, 0, 0)}},
        'tibia': {'rot': {0: (-4, 0, 0), 2 * q: (-10, 0, 0), 3 * q: (-amp * 1.5, 0, 0), T: (-4, 0, 0)},
                  'rot_r': {0: (-10, 0, 0), q: (-amp * 1.5, 0, 0), 2 * q: (-4, 0, 0), T: (-10, 0, 0)}},
        'bras': {'rot': {0: (-amp * 0.7, 0, 3), 2 * q: (amp * 0.7, 0, 3), T: (-amp * 0.7, 0, 3)},
                 'rot_r': {0: (6, 0, 4), 2 * q: (-6, 0, 4), T: (6, 0, 4)}},
        'arme': {'rot': {0: (-16 if course else -6, 0, 0), 2 * q: (-4 if course else 6, 0, 0), T: (-16 if course else -6, 0, 0)}},
        'tabard_av': {'rot': {0: (12, 0, 2), q: (20, 0, 0), 2 * q: (12, 0, -2), 3 * q: (20, 0, 0), T: (12, 0, 2)}},
        'tabard_ar': {'rot': {0: (-12 - d, 0, 0), q: (-20 - d, 0, 0), 2 * q: (-12 - d, 0, 0), 3 * q: (-20 - d, 0, 0), T: (-12 - d, 0, 0)}},
        'cape': {'rot': {0: (-10 - d, 0, 2), q: (-17 - d, 0, 0), 2 * q: (-10 - d, 0, -2), 3 * q: (-17 - d, 0, 0), T: (-10 - d, 0, 2)}},
    })


def repos(lourd):
    return a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.25, 0), 4.0: (0, 0, 0)}},
        'torse': {'rot': {0: (-2, 0, 0), 2.0: (-5 if lourd else -3, 0, 0), 4.0: (-2, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.2: (0, 12, 3), 1.9: (0, 12, 3), 2.8: (3, -10, -2), 3.4: (3, -10, -2), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 2.0: (3, 0, 4), 4.0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 2.0: (1, 0, 2), 4.0: (0, 0, 0)}},
        'tabard_av': {'rot': {0: (0, 0, 0), 2.0: (4, 0, 1), 4.0: (0, 0, 0)}},
        'cape': {'rot': {0: (0, 0, -1), 2.0: (-5, 0, 1), 4.0: (0, 0, -1)}},
    })


def mort():
    """Il tombe a genoux, vacille, puis s'effondre face contre terre, l'arme a cote de lui."""
    b, f, r = bras_arme({0: ((0, 0, 0), 0, 0), 0.6: ((24, 0, 8), 0, -4), 1.2: ((34, 0, 12), 6, -10), 1.8: ((130, 0, 30), 0, 0), 2.2: ((176, 0, 24), -4, -34)})
    return a(2.2, 'hold', {
        'bassin': {'pos': {0: (0, 0, 0), 2.2: (0, 0, -5)}, 'rot': {0: (0, 0, 0), 1.3: (-4, 0, 0), 1.8: (-76, 0, 2), 2.2: (-86, 0, 4)}},
        'torse': {'rot': {0: (0, 0, 0), 0.6: (-12, 0, 0), 1.3: (-20, 0, 4), 1.8: (-4, 0, 0), 2.2: (2, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (18, 0, 0), 1.0: (-26, 0, 6), 1.8: (10, 20, 0), 2.2: (6, 34, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.6: (10, 0, 2), 1.3: (8, 0, 2), 1.8: (0, 0, 6), 2.2: (0, 0, 6)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.6: (-94, 0, 0), 1.3: (-94, 0, 0), 1.8: (-22, 0, 0), 2.2: (-6, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), 0.6: (-66, 0, 0), 1.3: (-66, 0, 0), 2.2: (-60, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.6: (10, 0, 20), 1.8: (40, 0, 50), 2.2: (-14, 0, 34)}, 'rot_r': b},
        'avbras': {'rot': {0: (0, 0, 0), 2.2: (-14, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r}, 'main': {'rot': {0: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 1.3: (0, 0, 0), 2.2: (0, 80, 0)}},
        'ecu': {'rot': {0: (0, 0, 0), 1.3: (0, 0, 0), 2.2: (30, -45, 60)}, 'pos': {0: (0, 0, 0), 1.3: (0, 0, 0), 2.2: (1.06, -2.9, -3.95)}},
        'cape': {'rot': {0: (0, 0, 0), 2.2: (4, 0, 0)}}, 'tabard_av': {'rot': {0: (0, 0, 0), 0.6: (40, 0, 0), 2.2: (0, 0, 0)}},
        'tabard_ar': {'rot': {0: (0, 0, 0), 0.6: (-20, 0, 0), 2.2: (4, 0, 0)}},
    })


def coup_epee():
    b, f, r = bras_arme({0: ((0, 0, 0), 0, 0), 0.28: ((120, 20, 28), -14, 52), 0.45: ((46, -26, -8), -24, -112), 0.6: ((38, -30, -8), -24, -118), 0.9: ((0, 0, 0), 0, 0)})
    return a(0.9, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.28: (8, -30, 0), 0.45: (-16, 34, 0), 0.6: (-16, 36, 0), 0.9: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.28: (-4, 24, 0), 0.45: (8, -26, 0), 0.9: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.28: (30, 0, 0), 0.45: (-16, 0, 12), 0.9: (0, 0, 0)}, 'rot_r': b},
        'avbras': {'rot': {0: (0, 0, 0), 0.28: (26, 0, 0), 0.9: (0, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r},
        'cuisse': {'rot': {0: (0, 0, 0), 0.45: (28, 0, 0), 0.6: (28, 0, 0), 0.9: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.45: (-22, 0, 0), 0.9: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.45: (-26, 0, 0), 0.9: (0, 0, 0)}},
        'cape': {'rot': {0: (0, 0, 0), 0.45: (-10, 0, 0), 0.9: (0, 0, 0)}},
    })


def fauche():
    b, f, r = bras_arme({0: ((0, 0, 0), 0, 0), 0.35: ((40, 34, 30), -10, -78), 0.6: ((52, -34, 0), -24, -92), 0.75: ((52, -44, 0), -24, -92), 1.1: ((0, 0, 0), 0, 0)})
    return a(1.1, False, {
        'bassin': {'rot': {0: (0, 0, 0), 0.35: (0, -22, 0), 0.6: (0, 26, 0), 0.75: (0, 30, 0), 1.1: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.6: (0, -1.4, 0), 1.1: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.35: (-4, -36, 0), 0.6: (-12, 40, 0), 0.75: (-12, 48, 0), 1.1: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.35: (0, 46, 0), 0.6: (6, -46, 0), 1.1: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.35: (40, -50, -10), 0.6: (20, 0, 20), 1.1: (0, 0, 0)}, 'rot_r': b},
        'avbras': {'rot': {0: (0, 0, 0), 0.35: (20, 0, 0), 1.1: (0, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r},
        'cuisse': {'rot': {0: (0, 0, 0), 0.6: (18, 0, 8), 1.1: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.6: (-18, 0, 8), 1.1: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.6: (-22, 0, 0), 1.1: (0, 0, 0)}},
        'tabard_ar': {'rot': {0: (0, 0, 0), 0.6: (-30, 0, 12), 1.1: (0, 0, 0)}},
    })


def ecrase(T=1.3):
    """Coup vertical a deux mains : l'arme monte derriere la tete puis s'abat au sol."""
    k = T / 1.3
    b, f, r = bras_arme({0: ((0, 0, 0), 0, 0), 0.5 * k: ((150, -16, -4), -10, 74), 0.6 * k: ((154, -16, -4), -10, 80),
                         0.8 * k: ((36, -26, -6), -28, -118), 1.0 * k: ((36, -26, -6), -28, -118), T: ((0, 0, 0), 0, 0)})
    g = {t: ((v[0][0] - 4, -v[0][1] + (26 if 0 < t < T else 0), v[0][2] - (12 if 0 < t < T else 0))) for t, v in
         {0: ((0, 0, 0),), 0.5 * k: ((146, -10, -4),), 0.8 * k: ((40, -20, -6),), 1.0 * k: ((40, -20, -6),), T: ((4, 0, 0),)}.items()}
    g[0] = (0, 0, 0)
    return a(T, False, {
        'bassin': {'pos': {0: (0, 0, 0), 0.5 * k: (0, 0.8, 0), 0.8 * k: (0, -2.6, -1.5), 1.0 * k: (0, -2.6, -1.5), T: (0, 0, 0)}},
        'torse': {'rot': {0: (0, 0, 0), 0.5 * k: (20, 0, 0), 0.6 * k: (22, 0, 0), 0.8 * k: (-34, 0, 0), 1.0 * k: (-34, 0, 0), T: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5 * k: (-10, 0, 0), 0.8 * k: (22, 0, 0), 1.0 * k: (22, 0, 0), T: (0, 0, 0)}},
        'bras': {'rot': g, 'rot_r': b},
        'avbras': {'rot': {0: (0, 0, 0), 0.8 * k: (-20, 0, 0), T: (0, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r},
        'cuisse': {'rot': {0: (0, 0, 0), 0.8 * k: (34, 0, 0), 1.0 * k: (34, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.8 * k: (-10, 0, 0), T: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.8 * k: (-46, 0, 0), 1.0 * k: (-46, 0, 0), T: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.8 * k: (-26, 0, 0), T: (0, 0, 0)}},
        'cape': {'rot': {0: (0, 0, 0), 0.5 * k: (-4, 0, 0), 0.8 * k: (-8, 0, 0), T: (0, 0, 0)}},
        'tabard_av': {'rot': {0: (0, 0, 0), 0.8 * k: (26, 0, 0), T: (0, 0, 0)}},
    })


def charge():
    """Charge du boss : penche en avant, Parjure pointee, la serre ouverte sur le cote."""
    A = marche(0.6, 44, True, course=True)
    b, f, r = bras_arme({0: ((34, -10, 10), -16, -96), 0.3: ((40, -10, 10), -16, -92), 0.6: ((34, -10, 10), -16, -96)})
    B = a(0.6, True, {'bras': {'rot': {0: (-10, 0, 46), 0.3: (0, 0, 52), 0.6: (-10, 0, 46)}, 'rot_r': b},
                      'avbras': {'rot': {0: (24, 0, 0), 0.6: (24, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r},
                      'torse': {'rot': {0: (-24, 0, 0), 0.3: (-28, 0, 0), 0.6: (-24, 0, 0)}},
                      'tete': {'rot': {0: (22, 0, 0), 0.6: (22, 0, 0)}},
                      'cape': {'rot': {0: (-20, 0, 3), 0.15: (-30, 0, 0), 0.3: (-20, 0, -3), 0.45: (-30, 0, 0), 0.6: (-20, 0, 3)}}})
    A['bones'].update(B['bones'])
    return A


def griffe():
    """Coup de serre du bras corrompu."""
    return a(0.9, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.3: (6, 40, 0), 0.5: (-16, -38, 0), 0.9: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (0, -34, 0), 0.5: (8, 30, 0), 0.9: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (70, -40, 60), 0.5: (70, 40, -10), 0.9: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.5: (-20, 0, 14), 0.9: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.3: (30, 0, 0), 0.5: (-30, 0, 0), 0.9: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
        'main': {'rot': {0: (0, 0, 0), 0.3: (-40, 0, 0), 0.5: (20, 0, 0), 0.9: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
        'cape': {'rot': {0: (0, 0, 0), 0.5: (-26, 0, 0), 0.9: (0, 0, 0)}},
    })


def rage():
    """Deuxieme phase : il plante Parjure et hurle, la corruption deborde."""
    b, f, r = bras_arme({0: ((0, 0, 0), 0, 0), 0.4: ((10, 0, 26), 30, -44), 1.4: ((10, 0, 30), 30, -46), 1.8: ((0, 0, 0), 0, 0)})
    return a(1.8, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.4: (22, 0, 0), 0.8: (26, 4, 0), 1.1: (26, -4, 0), 1.4: (24, 0, 0), 1.8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 0.8: (28, 8, 0), 1.1: (28, -8, 0), 1.4: (24, 0, 0), 1.8: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.4: (20, 0, 66), 1.4: (24, 0, 72), 1.8: (0, 0, 0)}, 'rot_r': b},
        'avbras': {'rot': {0: (0, 0, 0), 0.4: (40, 0, 0), 1.4: (46, 0, 0), 1.8: (0, 0, 0)}, 'rot_r': f}, 'arme': {'rot': r},
        'cuisse': {'rot': {0: (0, 0, 0), 0.4: (10, 0, 10), 1.4: (10, 0, 10), 1.8: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 0.4: (-16, 0, 0), 1.4: (-16, 0, 0), 1.8: (0, 0, 0)}},
        'cape': {'rot': {0: (0, 0, 0), 0.4: (-20, 0, 4), 0.8: (-34, 0, -4), 1.1: (-24, 0, 4), 1.4: (-32, 0, 0), 1.8: (0, 0, 0)}},
    })


def build(qui, m=None):
    lourd = qui in ('marteau', 'boss')
    A = {'idle': repos(lourd), 'walk': marche(1.3 if lourd else 1.0, 24 if lourd else 28, lourd),
         'sprint': marche(0.7 if lourd else 0.6, 40, lourd, course=True), 'death': mort(),
         'attack': {'fauchard': fauche, 'marteau': ecrase, 'epee': coup_epee, 'boss': coup_epee}[qui]()}
    if qui == 'boss':
        A.update(charge=charge(), slam=ecrase(1.6), griffe=griffe(), rage=rage())
    m = m or chevalier.build(qui)
    if 'ecu' not in m.by_name:
        A['death']['bones'].pop('ecu', None)
    for an in A.values():
        if 'cape' not in m.by_name:
            an['bones'].pop('cape', None)
        au_sol(m, an)
    return A
