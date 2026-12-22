"""Animations des cinq grands serpents, calculees a partir du modele (nombre d'anneaux, pose de repos).

idle (repos, langue qui sort), walk (reptation), alert (dresse, menace), bite (morsure), special (pouvoir), death ;
le serpent a plumes a en plus fly. Les collerettes et les ailes ont leurs propres pistes."""
import math
import chemins_serpents  # noqa: F401
from anims import anim

SIDED = ('aile1', 'aile2', 'aile3', 'coll3', 'coll4', 'coll5', 'coll6')
# fermeture de la collerette a plumes (0 = grande ouverte)
PLI = -62


def onde(T, f, n=8):
    return {round(T * i / n, 3): f(2 * math.pi * i / n) for i in range(n + 1)}


def cles(d, base=(0, 0, 0)):
    return {t: tuple(base[i] + v[i] for i in range(3)) for t, v in d.items()}


def animations(m, gueule, vole=False):
    noms = [b.name for b in m.bones]
    Q = sorted((n for n in noms if n.startswith('queue')), key=lambda n: int(n[5:]))
    C = sorted((n for n in noms if n.startswith('cou') and n[3:].isdigit()), key=lambda n: int(n[3:]))
    nq, nc = len(Q), len(C)
    coll = [n for n in ('coll3', 'coll4', 'coll5', 'coll6') if n + '_l' in noms]
    bout = [n for n in ('sonnette', 'traine', 'panache', 'masse') if n in noms]
    ferme = gueule * 0.86   # la gueule est ouverte dans le modele
    A = {}

    def corps(T, amp_q, amp_c, vague=0.62, tangage=0.0):
        """La vague part de la tete et court vers le bout de la queue."""
        b = {}
        for i, n in enumerate(Q):
            k = 0.45 + 0.55 * i / nq
            b[n] = {'rot': onde(T, lambda p, i=i, k=k: (tangage * math.sin(p - i * vague) * k, amp_q * k * math.sin(p - i * vague), 0))}
        for i, n in enumerate(C):
            b[n] = {'rot': onde(T, lambda p, i=i: (amp_c * 0.35 * math.sin(p + i * 0.5), amp_c * math.sin(p + i * 0.55), 0))}
        return b

    def tete(T, mach, langue=0, hoche=1.2):
        b = {'tete': {'rot': onde(T, lambda p: (hoche * math.sin(p + 1), -hoche * 1.2 * math.sin(p + 0.6), 0))},
             'tete_machoire': {'rot': onde(T, lambda p: (mach + 1.2 * math.sin(p), 0, 0))}}
        if 'tete_langue' in noms:
            if langue:
                # la langue rentree, puis deux petites sorties rapides
                t0 = T * 0.55
                b['tete_langue'] = {'pos': {0: (0, 0, 15), t0: (0, 0, 15), t0 + 0.12: (0, 0, 2), t0 + 0.24: (0, 0, 9), t0 + 0.36: (0, 0, 0), t0 + 0.55: (0, 0, 15), T: (0, 0, 15)},
                                    'rot': {0: (0, 0, 0), t0 + 0.12: (8, 0, 0), t0 + 0.24: (-8, 0, 0), t0 + 0.36: (10, 0, 0), t0 + 0.55: (0, 0, 0)}}
            else:
                b['tete_langue'] = {'pos': (0, 0, 15)}
        return b

    def collerette(T, pli, souffle=3):
        return {n: {'rot': onde(T, lambda p, i=i: (0, PLI * pli + souffle * math.sin(p + i * 0.5), 0))} for i, n in enumerate(coll)}

    def ailes(T, base, amp):
        b = {}
        for i, n in enumerate(('aile1', 'aile2', 'aile3')):
            r = i * 0.7
            b[n] = {'rot': onde(T, lambda p, i=i, r=r: (base[i][0] + (6 * math.sin(p - r) if i == 0 else 0), base[i][1], base[i][2] + amp[i] * math.cos(p - r)))}
        return b

    def sonnette(T, vite, amp):
        if 'sonnette' not in noms:
            return {}
        n = max(2, int(round(T * vite)) * 2)
        return {'sonnette': {'rot': {round(T * i / n, 3): (0, amp * (1 if i % 2 else -1) if 0 < i < n else 0, 0) for i in range(n + 1)}}}

    def fusion(*ds):
        out = {}
        for d in ds:
            out.update(d)
        return out

    # ------------------------------------------------------------- boucles
    T = 4.0
    A['idle'] = anim(T, True, fusion(corps(T, 2.2, 1.6), tete(T, ferme, 1), collerette(T, 0.35)), SIDED)
    T = 1.6
    A['walk'] = anim(T, True, fusion(corps(T, 10, 3.2, 0.72), tete(T, ferme, 0, 2.0), collerette(T, 0.75, 4)), SIDED)
    T = 2.0
    b = fusion(corps(T, 2.5, 2.4), tete(T, ferme * 0.45, 1, 1.6), collerette(T, 0.0, 4), sonnette(T, 9, 11))
    # dresse : le cou se redresse un peu, la tete reste a l'horizontale
    for i, n in enumerate(C[1:3]):
        b[n]['rot'] = cles(b[n]['rot'], (8, 0, 0))
    b['tete']['rot'] = cles(b['tete']['rot'], (-14, 0, 0))
    A['alert'] = anim(T, True, b, SIDED)

    if vole:
        T = 1.8
        b = fusion(corps(T, 5, 1.6, 0.6, 5), tete(T, ferme, 0, 1.6), ailes(T, ((0, 0, -22), (0, 0, 2), (0, 0, 2)), (30, 16, 14)))
        b['corps'] = {'pos': onde(T, lambda p: (0, -3.5 * math.cos(p - 0.5), 0))}
        A['fly'] = anim(T, True, b, SIDED)
        # sur place : battements plus lents et plus hauts
        T = 2.4
        b = fusion(corps(T, 4, 2, 0.5, 4), tete(T, ferme, 1, 1.4), ailes(T, ((0, 0, -12), (0, 0, 0), (0, 0, 0)), (24, 14, 12)))
        b['corps'] = {'pos': onde(T, lambda p: (0, -4 * math.cos(p - 0.5), 0))}
        A['idle'] = anim(T, True, b, SIDED)
        A['walk'] = A['fly']
        A['alert'] = A['idle']

    # ------------------------------------------------------------- morsure : recul, detente, retour (0,9 s ; touche a 0,4 s)
    T = 0.9
    b = {}
    bas, haut = C[1:max(3, nc - 2)], C[max(3, nc - 2):]
    f = 58.0 / len(bas)
    for i, n in enumerate(bas):
        b[n] = {'rot': {0: (0, 0, 0), 0.24: (f * 0.5, 0, 0), 0.4: (-f, 0, 0), 0.55: (-f * 0.9, 0, 0), T: (0, 0, 0)}}
    for n in haut:
        b[n] = {'rot': {0: (0, 0, 0), 0.24: (-7, 0, 0), 0.4: (9, 0, 0), 0.55: (8, 0, 0), T: (0, 0, 0)}}
    b['tete'] = {'rot': {0: (0, 0, 0), 0.24: (4, 0, 0), 0.4: (36, 0, 0), 0.55: (26, 0, 0), T: (0, 0, 0)}}
    b['tete_machoire'] = {'rot': {0: (ferme, 0, 0), 0.24: (-24, 0, 0), 0.38: (-28, 0, 0), 0.46: (ferme, 0, 0), T: (ferme, 0, 0)}}
    b.update({n: {'rot': {0: (0, PLI * 0.3, 0), 0.24: (0, 0, 0), 0.4: (0, PLI * 0.6, 0), T: (0, PLI * 0.3, 0)}} for n in coll})
    A['bite'] = anim(T, False, b, SIDED)

    # ------------------------------------------------------------- pouvoir : il se dresse, gueule grande ouverte (2 s ; actif de 0,6 a 1,7 s)
    T = 2.0
    b = {}
    for i, n in enumerate(C[1:-1]):
        b[n] = {'rot': {0: (0, 0, 0), 0.4: (9, 0, 0), 0.7: (-2, 3, 0), 1.0: (-2, -3, 0), 1.3: (-2, 3, 0), 1.65: (-2, 0, 0), T: (0, 0, 0)}}
    k = len(C[1:-1])
    b['tete'] = {'rot': {0: (0, 0, 0), 0.4: (-9 * k + 26, 0, 0), 0.7: (2 * k + 4, 0, 0), 1.65: (2 * k + 4, 0, 0), T: (0, 0, 0)}}
    b['tete_machoire'] = {'rot': {0: (ferme, 0, 0), 0.4: (ferme * 0.6, 0, 0), 0.62: (-30, 0, 0), 1.65: (-28, 0, 0), T: (ferme, 0, 0)}}
    b.update({n: {'rot': {0: (0, PLI * 0.35, 0), 0.4: (0, PLI * 0.9, 0), 0.62: (0, 6, 0), 1.1: (0, 1, 0), 1.65: (0, 6, 0), T: (0, PLI * 0.35, 0)}} for n in coll})
    b.update(sonnette(T, 10, 13))
    if vole:
        b.update({'aile1': {'rot': {0: (0, 0, 0), 0.45: (-8, 0, 30), 0.7: (10, 10, -46), 1.05: (0, 0, 24), 1.35: (10, 10, -46), T: (0, 0, 0)}},
                  'aile2': {'rot': {0: (0, 0, 0), 0.5: (0, 0, 12), 0.75: (0, 0, -14), 1.1: (0, 0, 10), 1.4: (0, 0, -14), T: (0, 0, 0)}}})
    A['special'] = anim(T, False, b, SIDED)

    # ------------------------------------------------------------- mort : le cou s'affaisse, le corps s'etale
    T = 1.6
    b = {}
    for n in C + ['tete']:
        r = m.by_name[n].rotation
        lat = 7 if n in C[1:] else 0
        b[n] = {'rot': {0: (0, 0, 0), 0.35: (6, 0, 0), 1.1: (-r[0], -r[1] + lat, -r[2]), 1.25: (-r[0] * 0.95, -r[1] + lat, -r[2]), T: (-r[0], -r[1] + lat, -r[2])}}
    b['tete_machoire'] = {'rot': {0: (ferme, 0, 0), 0.4: (-20, 0, 0), T: (ferme * 0.6, 0, 0)}}
    for n in bout:
        b[n] = {'rot': {0: (0, 0, 0), 0.5: (0, 14, 0), T: (0, 0, 0)}}
    b.update({n: {'rot': {0: (0, PLI * 0.3, 0), 0.4: (0, 0, 0), T: (0, PLI, 0)}} for n in coll})
    if vole:
        b.update({'aile1': {'rot': {0: (0, 0, 0), 1.1: (0, 0, -40), T: (0, 0, -40)}}, 'aile2': {'rot': {0: (0, 0, 0), 1.1: (0, 0, 8), T: (0, 0, 8)}}})
    A['death'] = anim(T, 'hold', b, SIDED)
    return A
