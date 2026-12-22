"""Animations du griffon, du loup-garou (et du bucheron), du minotaure et de la mimique (conventions : anims.py).
« appui » rejoue chaque animation sur le modele et leve ou baisse le corps pour que les pattes touchent toujours le sol."""
import math
import formes_fab  # noqa: F401
import dense2
import geo
from anim_epique import a as _a, onde, SOL, VOL

Z = (0, 0, 0)


def cl(*kv):
    """Cles : cl(0, (rx, ry, rz), 0.5, (...), ...)."""
    return {kv[i]: kv[i + 1] for i in range(0, len(kv), 2)}


def miroir(n, v):
    """Os hors de la liste des cotes (pattes de la mimique) : (rot gauche) -> les deux cotes."""
    def inv(r):
        return {t: (x[0], -x[1], -x[2]) for t, x in r.items()} if isinstance(r, dict) else (r[0], -r[1], -r[2])
    base, fin = (n[:-1], n[-1]) if n[-1].isdigit() else (n, '')
    return {base + '_l' + fin: {'rot': v}, base + '_r' + fin: {'rot': inv(v)}}


# ------------------------------------------------------------------ rejouer une animation (planches et appuis)
def valeur(cles, t):
    if not cles:
        return None
    ks = sorted((float(k), v['vector'], v.get('easing')) for k, v in cles.items())
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, p, _), (t1, q, ea) in zip(ks, ks[1:]):
        if t0 <= t <= t1:
            f = (t - t0) / ((t1 - t0) or 1)
            if ea:
                f = 0.5 - 0.5 * math.cos(math.pi * f)
            return [p[i] + (q[i] - p[i]) * f for i in range(3)]
    return ks[-1][1]


def pose_a(d, t, e=1.0):
    """Pose (convention du modele) et os caches de l'animation d a l'instant t."""
    pose, caches = {}, []
    for n, b in d['bones'].items():
        r, p, s = valeur(b.get('rotation'), t) or Z, valeur(b.get('position'), t) or Z, valeur(b.get('scale'), t)
        pose[n] = (-r[0], -r[1], r[2], -p[0] / e, p[1] / e, p[2] / e)
        if s and max(s) < 0.1:
            caches.append(n)
    return pose, caches


def prete(m):
    """Donne ses faces au modele (elles manquent tant que la texture n'est pas rangee)."""
    dense2.pack(m, D=2)
    return m


def bas(m, pose, prefixes):
    """Point le plus bas des os donnes (et le plus bas de tous si prefixes est vide)."""
    garde = {id(c) for b in m.bones if b.name.startswith(prefixes) for c in b.cubes}
    return min(p[1] for v, uv, c in geo.world_quads(m, pose) if id(c) in garde for p in v)


def appui(m, d, prefixes, e=1.0, n=12, os_='corps', vol=0.0):
    """Recale la hauteur du corps : le plus bas des pieds touche le sol (vol : fraction de rebond gardee)."""
    L = d['animation_length']
    cles = {}
    for i in range(n + 1):
        t = L * i / n
        pose, _ = pose_a(d, t, e)
        p = pose.get(os_, (0,) * 6)
        dy = -bas(m, pose, prefixes) * (1 - vol)
        cles['%.3f' % t] = {'vector': [round(-p[3] * e, 2), round((p[4] + dy) * e, 2), round(p[5] * e, 2)]}
    d['bones'].setdefault(os_, {})['position'] = cles
    return d


def complet(m, A, noms):
    """Les animations de mouvement citent tous les os : aucun reste de pose quand on change de modele (selle)."""
    for n in noms:
        for b in m.bones:
            if b.name in ('root', 'harnais', 'bride', 'plastron'):
                continue
            o = A[n]['bones'].setdefault(b.name, {})
            for c in ('rotation', 'position'):
                o.setdefault(c, {'0.00': {'vector': [0, 0, 0]}})
    return A



# ------------------------------------------------------------------ griffon
def griffon(m, e):
    A = {}
    PIEDS = ('main', 'pied')
    A['idle'] = _a(6.0, True, {
        'corps': {'rot': onde(6, Z, (0.8, 0, 0), cycles=2, n=12)},
        'cou': {'rot': cl(0, Z, 1.2, (-3, 12, 0), 2.4, (-3, 12, 0), 3.2, (3, -14, 0), 4.8, (3, -14, 0), 6, Z)},
        'tete': {'rot': cl(0, Z, 1.2, (2, 12, 4), 1.9, (2, 14, -10), 2.4, (2, 12, 0), 3.2, (-3, -12, 0), 4.0, (-3, -14, 12), 4.8, (-3, -12, 0), 6, Z)},
        'machoire': {'rot': cl(0, Z, 4.1, Z, 4.25, (-12, 0, 0), 4.45, Z, 6, Z)},
        'pliee': {'rot': cl(0, Z, 2.6, Z, 2.85, (0, 0, 9), 3.2, (0, 0, 1), 3.4, (0, 0, 6), 3.8, Z, 6, Z)},
        'main_l': {'rot': cl(0, Z, 5.0, Z, 5.2, (14, 0, 0), 5.4, Z, 6, Z)},
        'queue1': {'rot': onde(6, Z, (4, 6, 0), cycles=2, n=12)}, 'queue2': {'rot': onde(6, Z, (5, 9, 0), 0.12, cycles=2, n=12)}, 'queue3': {'rot': onde(6, Z, (6, 12, 0), 0.24, cycles=2, n=12)},
    }, SOL, e)

    def marche(L, av, ar, plie, dos, galop=False):
        # au pas : allure en diagonale ; au galop : les avants puis les arrieres, presque ensemble
        d = {True: (0.0, 0.12, 0.5, 0.62), False: (0.0, 0.5, 0.5, 0.0)}[galop]
        n = 12
        o = {
            'corps': {'rot': onde(L, Z, (dos, 0, 0 if galop else 2.2), 0.1, n=n)},
            'cou': {'rot': onde(L, (-6 if galop else 0, 0, 0), (-dos * 1.4 - 2, 0, 0), 0.2, n=n, cycles=1 if galop else 2)},
            'tete': {'rot': onde(L, (4 if galop else 0, 0, 0), (dos + 2, 0, 0), 0.25, n=n, cycles=1 if galop else 2)},
            'pliee': {'rot': onde(L, (0, 0, 1), (0, 0, 2.4), n=n, cycles=2)},
            'queue1': {'rot': onde(L, (-24 if galop else 0, 0, 0), (6, 5, 0), n=n)}, 'queue2': {'rot': onde(L, (-14 if galop else 0, 0, 0), (6, 8, 0), 0.15, n=n)},
            'queue3': {'rot': onde(L, Z, (8, 10, 0), 0.3, n=n)},
        }
        for s, da, dr in (('_l', d[0], d[2]), ('_r', d[1], d[3])):
            o['epaule' + s] = {'rot': onde(L, (2, 0, 0), (av, 0, 0), da, n=n)}
            o['avpatte' + s] = {'rot': onde(L, (-plie * 0.7, 0, 0), (plie * 0.8, 0, 0), da + 0.42, n=n)}
            o['main' + s] = {'rot': onde(L, (plie * 0.5, 0, 0), (-av * 0.8, 0, 0), da + 0.1, n=n)}
            o['cuisse' + s] = {'rot': onde(L, (2, 0, 0), (ar, 0, 0), dr, n=n)}
            o['tibia' + s] = {'rot': onde(L, (-plie * 0.35, 0, 0), (plie * 0.5, 0, 0), dr + 0.42, n=n)}
            o['pied' + s] = {'rot': onde(L, (plie * 0.25, 0, 0), (-ar * 0.8, 0, 0), dr + 0.08, n=n)}
        return o
    A['walk'] = appui(m, _a(1.2, True, marche(1.2, 22, 18, 26, 0.8), SOL, e), PIEDS, e)
    A['run'] = appui(m, _a(0.6, True, marche(0.6, 40, 36, 42, 6, True), SOL, e), PIEDS, e, vol=0.35)
    A['sit'] = appui(m, _a(6.0, True, {
        'corps': {'rot': onde(6, Z, (0.7, 0, 0), cycles=2, n=12)},
        'epaule': {'rot': (-46, 0, 6)}, 'avpatte': {'rot': (132, 0, 0)}, 'main': {'rot': (-86, 0, 0)},
        'cuisse': {'rot': (66, 0, 14)}, 'tibia': {'rot': (-80, 0, 0)}, 'pied': {'rot': (90, 0, 0)},
        'cou': {'rot': cl(0, Z, 2, (4, 16, 0), 3.4, (4, 16, 0), 4.4, (0, -10, 0), 6, Z)}, 'tete': {'rot': cl(0, Z, 2, (0, 10, 0), 3.4, (0, 10, 8), 4.4, (0, -10, 0), 6, Z)},
        'queue1': {'rot': onde(6, (2, 24, 0), (0, 5, 0), cycles=2, n=12)}, 'queue2': {'rot': onde(6, (6, 26, 0), (0, 6, 0), 0.1, cycles=2, n=12)}, 'queue3': {'rot': onde(6, (22, 26, 0), (4, 8, 0), 0.2, cycles=2, n=12)},
    }, SOL, e), ('main', 'pied', 'corps', 'cuisse', 'avpatte'), e)
    vol = {'epaule': {'rot': (-42, 0, 0)}, 'avpatte': {'rot': (66, 0, 0)}, 'main': {'rot': (-52, 0, 0)}, 'cuisse': {'rot': (-46, 0, 0)}, 'tibia': {'rot': (-10, 0, 0)}, 'pied': {'rot': (-34, 0, 0)}}

    def aile(L, moy, amp, n=12):
        return {'aile': {'rot': onde(L, (0, 0, moy), (5, 0, amp), n=n)}, 'aile2': {'rot': onde(L, (0, 0, -4), (0, 0, amp * 0.62), 0.13, n=n)}, 'aile3': {'rot': onde(L, (0, 0, -8), (0, 0, amp * 0.7), 0.24, n=n)}}

    def queue(L, amp):
        return {'queue1': {'rot': onde(L, (8, 0, 0), (amp, 0, 0), 0.2)}, 'queue2': {'rot': onde(L, (6, 0, 0), (amp * 1.3, 0, 0), 0.35)}, 'queue3': {'rot': onde(L, Z, (amp * 1.5, 0, 0), 0.5)}}
    A['fly'] = _a(1.3, True, dict(vol, corps={'rot': onde(1.3, (4, 0, 0), (2, 0, 0), 0.1), 'pos': onde(1.3, (0, 0, 0), (0, -2.2, 0), 0.05)}, cou={'rot': onde(1.3, (-14, 0, 0), (-3, 0, 0), 0.1)},
                                 tete={'rot': onde(1.3, (8, 0, 0), (2, 0, 0), 0.1)}, **dict(aile(1.3, 12, 32), **queue(1.3, 5))), VOL, e)
    A['hover'] = _a(1.0, True, dict(vol, corps={'rot': onde(1.0, (26, 0, 0), (3, 0, 0), 0.1), 'pos': onde(1.0, (0, 0, 0), (0, -2.8, 0), 0.05)}, cou={'rot': (-18, 0, 0)}, tete={'rot': (-10, 0, 0)},
                                   epaule={'rot': onde(1.0, (6, 0, 0), (6, 0, 0))}, avpatte={'rot': (-34, 0, 0)}, main={'rot': (20, 0, 0)}, cuisse={'rot': onde(1.0, (-26, 0, 0), (5, 0, 0), 0.3)},
                                   **dict(aile(1.0, 14, 38), **queue(1.0, 6))), VOL, e)
    A['glide'] = _a(4.0, True, dict(vol, corps={'rot': onde(4, (-4, 0, 0), (1, 0, 3))}, cou={'rot': (-8, 0, 0)}, tete={'rot': onde(4, (10, 0, 0), (2, 6, 0))},
                                   aile={'rot': onde(4, (0, 0, 14), (0, 0, 2.5))}, aile2={'rot': onde(4, (0, 0, -6), (0, 0, 2), 0.2)}, aile3={'rot': onde(4, (0, 0, -10), (0, 0, 4), 0.3, cycles=2, n=16)}, **queue(4, 4)), VOL, e)
    A['attack'] = _a(1.1, False, {                                   # coup de bec
        'corps': {'rot': cl(0, Z, 0.25, (6, 0, 0), 0.45, (-7, 0, 0), 1.1, Z)},
        'cou': {'rot': cl(0, Z, 0.25, (22, 0, 0), 0.45, (-44, 0, 0), 0.6, (-40, 0, 0), 1.1, Z)},
        'tete': {'rot': cl(0, Z, 0.25, (-14, 0, 0), 0.45, (22, 0, 0), 0.6, (10, 0, 10), 1.1, Z)},
        'machoire': {'rot': cl(0, Z, 0.25, (-30, 0, 0), 0.42, (-26, 0, 0), 0.5, Z, 1.1, Z)},
    }, None, e)
    cab = lambda v: cl(0, Z, 0.45, v, 1.6, v, 2.1, Z)
    A['cri'] = appui(m, _a(2.1, False, {                             # il se cabre, ailes ouvertes, et pousse son cri
        'corps': {'rot': cab((36, 0, 0))}, 'cou': {'rot': cab((-22, 0, 0))}, 'tete': {'rot': cl(0, Z, 0.45, (-18, 0, 0), 0.8, (-14, 0, 7), 1.2, (-14, 0, -7), 1.6, (-18, 0, 0), 2.1, Z)},
        'machoire': {'rot': cl(0, Z, 0.4, Z, 0.55, (-28, 0, 0), 1.5, (-26, 0, 0), 1.7, Z, 2.1, Z)},
        'aile': {'rot': cl(0, (0, 0, 60), 0.45, (0, 0, 44), 0.8, (0, 0, 30), 1.2, (0, 0, 46), 1.6, (0, 0, 40), 2.1, (0, 0, 62))}, 'aile2': {'rot': cl(0, (0, 0, -70), 0.45, (0, 0, 8), 1.6, (0, 0, 4), 2.1, (0, 0, -70))},
        'aile3': {'rot': cl(0, (0, 0, -70), 0.45, Z, 1.6, Z, 2.1, (0, 0, -70))},
        'epaule_l': {'rot': cl(0, Z, 0.45, (44, 0, 0), 0.9, (30, 0, 0), 1.3, (50, 0, 0), 2.1, Z)}, 'epaule_r': {'rot': cl(0, Z, 0.45, (20, 0, 0), 0.9, (44, 0, 0), 1.3, (22, 0, 0), 2.1, Z)},
        'avpatte': {'rot': cab((-32, 0, 0))}, 'cuisse': {'rot': cab((-30, 0, 0))}, 'tibia': {'rot': cab((-8, 0, 0))}, 'queue1': {'rot': cab((-30, 0, 0))},
    }, VOL, e), ('pied',), e, n=14)
    A['serres'] = _a(0.9, False, {                                   # en vol : il pique, les quatre serres en avant
        'corps': {'rot': cl(0, Z, 0.25, (30, 0, 0), 0.6, (26, 0, 0), 0.9, Z)}, 'cou': {'rot': cl(0, Z, 0.25, (-34, 0, 0), 0.6, (-30, 0, 0), 0.9, Z)},
        'machoire': {'rot': cl(0, Z, 0.2, (-28, 0, 0), 0.65, (-24, 0, 0), 0.9, Z)},
        'epaule': {'rot': cl(0, (-42, 0, 0), 0.25, (46, 0, 8), 0.5, (62, 0, 4), 0.65, (30, 0, 0), 0.9, (-42, 0, 0))}, 'avpatte': {'rot': cl(0, (66, 0, 0), 0.25, (-10, 0, 0), 0.5, (10, 0, 0), 0.65, (-30, 0, 0), 0.9, (66, 0, 0))},
        'main': {'rot': cl(0, (-52, 0, 0), 0.25, (40, 0, 0), 0.5, (10, 0, 0), 0.9, (-52, 0, 0))}, 'cuisse': {'rot': cl(0, (-46, 0, 0), 0.3, (30, 0, 0), 0.6, (36, 0, 0), 0.9, (-46, 0, 0))},
    }, None, e)
    A['battement'] = _a(1.0, False, dict(aile(1.0, 14, 40)), VOL, e)  # grand coup d'ailes
    A['death'] = appui(m, _a(1.6, 'hold', {
        'corps': {'rot': cl(0, Z, 0.5, (-8, 0, 10), 1.1, (4, 0, 84), 1.6, (4, 0, 82)), 'pos': cl(0, Z, 0.5, (0, -6, 0), 1.1, (0, -17, 0), 1.6, (0, -17, 0))},
        'cou': {'rot': cl(0, Z, 0.5, (14, 0, 0), 1.1, (-26, 0, 0), 1.6, (-30, 0, -14))}, 'tete': {'rot': cl(0, Z, 1.6, (-8, 0, 0))}, 'machoire': {'rot': cl(0, Z, 0.4, (-26, 0, 0), 1.6, (-10, 0, 0))},
        'epaule': {'rot': cl(0, Z, 1.1, (30, 0, -8), 1.6, (30, 0, -8))}, 'avpatte': {'rot': cl(0, Z, 1.1, (-34, 0, 0), 1.6, (-34, 0, 0))}, 'cuisse': {'rot': cl(0, Z, 1.1, (26, 0, -6), 1.6, (26, 0, -6))},
        'queue1': {'rot': cl(0, Z, 1.6, (10, 0, 0))},
    }, SOL, e), ('corps', 'cou', 'epaule', 'avpatte', 'cuisse', 'tibia'), e, n=14)
    return complet(m, A, ('idle', 'walk', 'run', 'sit', 'hover', 'glide', 'fly', 'death'))


# ------------------------------------------------------------------ marche debout (loup-garou, minotaure, bucheron)
def pas(L, amp, balance, penche, roulis=2.4, plie=0.8):
    n = 12
    return {
        'corps': {'rot': onde(L, Z, (0, 5, roulis))}, 'torse': {'rot': onde(L, (penche, 0, 0), (0, -9, -roulis))},
        'cou': {'rot': onde(L, (-penche * 0.7, 0, 0), (0, 4, 1))}, 'tete': {'rot': onde(L, Z, (2, 0, 0), 0.15, cycles=2, n=n)},
        'cuisse': {'rot': onde(L, (4, 0, 0), (amp, 0, 0)), 'rot_r': onde(L, (4, 0, 0), (-amp, 0, 0))},
        'tibia': {'rot': onde(L, (-amp * plie * 0.8, 0, 0), (amp * plie * 0.8, 0, 0), 0.4), 'rot_r': onde(L, (-amp * plie * 0.8, 0, 0), (amp * plie * 0.8, 0, 0), 0.9)},
        'pied': {'rot': onde(L, (amp * 0.3, 0, 0), (-amp * 0.6, 0, 0), 0.05), 'rot_r': onde(L, (amp * 0.3, 0, 0), (-amp * 0.6, 0, 0), 0.55)},
        'bras': {'rot': onde(L, (4, 0, 3), (-balance, 0, 2), 0.04), 'rot_r': onde(L, (4, 0, -3), (balance, 0, 2), 0.04)},
        'avbras': {'rot': onde(L, (12, 0, 0), (-balance * 0.4, 0, 0), 0.12), 'rot_r': onde(L, (12, 0, 0), (balance * 0.4, 0, 0), 0.12)},
    }


def queue2(L, amp, moy=0.0, cycles=1):
    return {'queue1': {'rot': onde(L, (moy, 0, 0), (2, amp, 0), 0.1, cycles=cycles, n=8 * cycles)}, 'queue2': {'rot': onde(L, (moy * 0.4, 0, 0), (3, amp * 1.3, 0), 0.25, cycles=cycles, n=8 * cycles)}}


# ------------------------------------------------------------------ loup-garou
def garou(m, e=1.0):
    A = {}
    P = ('pied', 'main')
    A['idle'] = _a(6.0, True, dict({                                # il respire fort, hume l'air, les doigts se crispent
        'torse': {'rot': onde(6, Z, (2.4, 0, 0), cycles=4, n=24)}, 'bras': {'rot': onde(6, (2, 0, 2), (2.5, 0, 2), 0.08, cycles=4, n=24)}, 'avbras': {'rot': onde(6, (5, 0, 0), (3, 0, 0), 0.2, cycles=4, n=24)},
        'main': {'rot': onde(6, (4, 0, 0), (9, 0, 0), 0.3, cycles=2, n=12)},
        'cou': {'rot': cl(0, Z, 1.4, (0, 18, 0), 2.6, (0, 18, 0), 3.4, (10, -10, 0), 5.0, (10, -14, 0), 6, Z)},
        'tete': {'rot': cl(0, Z, 1.4, (0, 12, 0), 2.6, (0, 12, 0), 3.4, (10, -6, 0), 3.7, (15, -6, 0), 4.0, (10, -6, 0), 4.3, (15, -6, 0), 5.0, (8, -8, 0), 6, Z)},
        'machoire': {'rot': onde(6, (-6, 0, 0), (-4, 0, 0), 0.1, cycles=4, n=24)},
        'oreille': {'rot': cl(0, Z, 1.6, Z, 1.7, (0, 0, 14), 1.85, Z, 2.0, (0, 0, 12), 2.2, Z, 6, Z)},
    }, **queue2(6, 9, 0, 2)), None, e)
    A['walk'] = appui(m, _a(1.1, True, dict(pas(1.1, 28, 20, -4), machoire={'rot': (-8, 0, 0)}, main={'rot': onde(1.1, (4, 0, 0), (-8, 0, 0), 0.2)}, **queue2(1.1, 10, 10)), None, e), P, e)
    L, n = 0.6, 12
    A['course'] = appui(m, _a(L, True, {                             # au galop, a quatre pattes
        'corps': {'rot': onde(L, (-48, 0, 0), (7, 0, 0), 0.05, n=n)}, 'torse': {'rot': onde(L, (-10, 0, 0), (-9, 0, 0), 0.0, n=n)}, 'cou': {'rot': onde(L, (28, 0, 0), (4, 0, 0), 0.1, n=n)}, 'tete': {'rot': onde(L, (26, 0, 0), (-3, 0, 0), n=n)},
        'machoire': {'rot': onde(L, (-20, 0, 0), (-4, 0, 0), n=n)}, 'oreille': {'rot': (-24, 0, 0)},
        'bras_l': {'rot': onde(L, (70, 0, 6), (40, 0, 0), 0.0, n=n)}, 'bras_r': {'rot': onde(L, (70, 0, -6), (40, 0, 0), 0.12, n=n)},
        'avbras_l': {'rot': onde(L, (2, 0, 0), (24, 0, 0), 0.62, n=n)}, 'avbras_r': {'rot': onde(L, (2, 0, 0), (24, 0, 0), 0.74, n=n)}, 'main_l': {'rot': onde(L, (8, 0, 0), (26, 0, 0), 0.1, n=n)}, 'main_r': {'rot': onde(L, (8, 0, 0), (26, 0, 0), 0.22, n=n)},
        'cuisse_l': {'rot': onde(L, (44, 0, 0), (34, 0, 0), 0.5, n=n)}, 'cuisse_r': {'rot': onde(L, (44, 0, 0), (34, 0, 0), 0.62, n=n)}, 'tibia_l': {'rot': onde(L, (-12, 0, 0), (16, 0, 0), 0.0, n=n)}, 'tibia_r': {'rot': onde(L, (-12, 0, 0), (16, 0, 0), 0.12, n=n)},
        'pied_l': {'rot': onde(L, (6, 0, 0), (-14, 0, 0), 0.5, n=n)}, 'pied_r': {'rot': onde(L, (6, 0, 0), (-14, 0, 0), 0.62, n=n)},
        'queue1': {'rot': onde(L, (46, 0, 0), (10, 0, 0), 0.2, n=n)}, 'queue2': {'rot': onde(L, (10, 0, 0), (12, 0, 0), 0.35, n=n)},
    }, None, e), P, e, vol=0.25)

    def griffe(s):
        k = 1 if s == 'l' else -1
        o = 'r' if s == 'l' else 'l'
        return {
            'corps': {'pos': cl(0, Z, 0.22, (0, 0, 2), 0.4, (0, 0, -5), 0.85, Z)}, 'torse': {'rot': cl(0, Z, 0.22, (6, -26 * k, 0), 0.4, (-20, 26 * k, 0), 0.52, (-20, 28 * k, 0), 0.85, Z)},
            'cou': {'rot': cl(0, Z, 0.22, (-2, 18 * k, 0), 0.4, (12, -16 * k, 0), 0.85, Z)}, 'machoire': {'rot': cl(0, Z, 0.2, (-34, 0, 0), 0.5, (-28, 0, 0), 0.85, Z)},
            'bras_' + s: {'rot': cl(0, Z, 0.22, (128, 0, 30 * k), 0.4, (54, 0, -10 * k), 0.52, (26, 0, -24 * k), 0.85, Z)}, 'avbras_' + s: {'rot': cl(0, Z, 0.22, (40, 0, 0), 0.4, (10, 0, 0), 0.85, Z)},
            'main_' + s: {'rot': cl(0, Z, 0.22, (-24, 0, 0), 0.4, (24, 0, 0), 0.85, Z)}, 'bras_' + o: {'rot': cl(0, Z, 0.4, (-30, 0, -20 * k), 0.85, Z)},
            'cuisse_' + s: {'rot': cl(0, Z, 0.22, (-10, 0, 0), 0.4, (20, 0, 0), 0.85, Z)}, 'cuisse_' + o: {'rot': cl(0, Z, 0.4, (-16, 0, 0), 0.85, Z)},
        }
    A['griffe_l'], A['griffe_r'] = _a(0.85, False, griffe('l'), None, e), _a(0.85, False, griffe('r'), None, e)

    def hurlement(t0, t1, fin):
        k = lambda v: cl(0, Z, t0, v, t1, v, fin, Z)
        return {
            'torse': {'rot': k((24, 0, 0))}, 'cou': {'rot': k((24, 0, 0))}, 'tete': {'rot': cl(0, Z, t0, (34, 0, 0), (t0 + t1) / 2, (38, 0, 4), t1, (34, 0, -3), fin, Z)},
            'machoire': {'rot': cl(0, Z, t0 - 0.1, (-6, 0, 0), t0 + 0.1, (-34, 0, 0), t1, (-30, 0, 0), fin, Z)},
            'bras': {'rot': k((-14, 0, 30))}, 'avbras': {'rot': k((26, 0, 0))}, 'main': {'rot': k((18, 0, 0))}, 'oreille': {'rot': k((-20, 0, 0))},
        }
    A['hurle'] = _a(2.6, False, hurlement(0.5, 2.1, 2.6), None, e)
    tr = hurlement(0.5, 2.1, 2.6)                                    # transformation : recroqueville, secoue, puis il se deploie et hurle
    C = {'corps': (-14, 0, 0), 'torse': (-52, 0, 0), 'cou': (-4, 0, 0), 'tete': (4, 0, 0), 'machoire': (-4, 0, 0), 'bras': (72, 0, -8), 'avbras': (74, 0, 0), 'main': (30, 0, 0), 'oreille': (-20, 0, 0), 'cuisse': (52, 0, 6), 'tibia': (-58, 0, 0), 'pied': (22, 0, 0)}
    o = {}
    for b, v in C.items():
        cles = {0: v}
        for i in range(1, 8):                                         # tremblements
            cles[round(0.15 * i, 2)] = (v[0] + (3 if i % 2 else -3), v[1] + (4 if i % 2 else -4) * (b in ('torse', 'tete')), v[2])
        h = tr.get(b, {}).get('rot')
        cles[1.5] = h.get(0.5, (-34, 0, 0)) if h else Z
        cles[3.0] = cles[1.5]
        cles[3.5] = Z
        o[b] = {'rot': cles}
    o['machoire']['rot'].update({1.4: (-8, 0, 0), 1.6: (-34, 0, 0), 2.9: (-30, 0, 0)})
    A['transforme'] = appui(m, _a(3.5, False, o, None, e), ('pied',), e, n=20)
    A['death'] = appui(m, _a(1.2, 'hold', {
        'root': {'rot': cl(0, Z, 0.4, (-8, 0, 0), 0.9, (-62, 0, 0), 1.2, (-62, 0, 0)), 'pos': cl(0, Z, 0.4, (0, -3, 0), 0.9, (0, 10, 14), 1.2, (0, 10, 14))},
        'cuisse': {'rot': cl(0, Z, 0.4, (30, 0, 0), 0.9, (-6, 0, 8), 1.2, (-6, 0, 8))}, 'tibia': {'rot': cl(0, Z, 0.4, (-48, 0, 0), 0.9, (-8, 0, 0), 1.2, (-8, 0, 0))}, 'pied': {'rot': cl(0, Z, 0.9, (-50, 0, 0), 1.2, (-50, 0, 0))},
        'cou': {'rot': cl(0, Z, 0.4, (10, 0, 0), 0.9, (50, 0, 0), 1.2, (50, 0, 0))}, 'tete': {'rot': cl(0, Z, 0.9, (26, 0, 14), 1.2, (26, 0, 14))}, 'machoire': {'rot': cl(0, Z, 0.4, (-28, 0, 0), 1.2, (-12, 0, 0))},
        'bras': {'rot': cl(0, Z, 0.4, (24, 0, 20), 0.9, (160, 0, 26), 1.2, (160, 0, 26))},
    }, None, e), ('corps', 'torse', 'cuisse', 'tibia', 'avbras'), e, n=14, os_='root')
    return A


def bucheron(m, e=1.0):
    A = {}
    A['idle'] = _a(6.0, True, {                                     # il se frotte le poignet et regarde le ciel
        'torse': {'rot': onde(6, Z, (1.2, 0, 0), cycles=2, n=12)}, 'bras_l': {'rot': cl(0, Z, 0.8, (52, 0, -22), 2.6, (52, 0, -22), 3.2, Z, 6, Z)}, 'avbras_l': {'rot': cl(0, Z, 0.8, (52, 0, -20), 1.2, (58, 0, -20), 1.6, (50, 0, -20), 2.0, (58, 0, -20), 2.6, (52, 0, -20), 3.2, Z, 6, Z)},
        'bras_r': {'rot': cl(0, Z, 0.8, (44, 0, 14), 2.6, (44, 0, 14), 3.2, Z, 6, Z)}, 'avbras_r': {'rot': cl(0, Z, 0.8, (46, 0, 26), 2.6, (46, 0, 26), 3.2, Z, 6, Z)},
        'tete': {'rot': cl(0, Z, 0.8, (-18, 0, 0), 2.6, (-18, 0, 0), 3.6, (24, 10, 0), 5.0, (24, 14, 0), 6, Z)},
    }, None, e)
    w = pas(0.9, 30, 26, -3, 1.2)
    w.pop('pied')
    A['walk'] = appui(m, _a(0.9, True, w, None, e), ('tibia',), e)
    A['peur'] = appui(m, _a(0.5, True, {                            # la transformation commence : plie en deux, il tremble
        'torse': {'rot': cl(0, (-44, 0, 0), 0.12, (-40, 5, 0), 0.25, (-46, 0, 2), 0.38, (-41, -5, 0), 0.5, (-44, 0, 0))}, 'tete': {'rot': cl(0, (-14, 0, 0), 0.25, (-20, 0, 6), 0.5, (-14, 0, 0))},
        'bras': {'rot': cl(0, (92, 0, -14), 0.25, (86, 0, -10), 0.5, (92, 0, -14))}, 'avbras': {'rot': (72, 0, 0)}, 'cuisse': {'rot': (34, 0, 6)}, 'tibia': {'rot': (-52, 0, 0)},
    }, None, e), ('tibia',), e, n=4)
    A['death'] = appui(m, _a(1.0, 'hold', {
        'root': {'rot': cl(0, Z, 0.3, (-6, 0, 0), 0.8, (-88, 0, 0), 1.0, (-88, 0, 0)), 'pos': cl(0, Z, 0.8, (0, 3, 6), 1.0, (0, 3, 6))}, 'bras': {'rot': cl(0, Z, 0.8, (150, 0, 24), 1.0, (150, 0, 24))}, 'tete': {'rot': cl(0, Z, 0.8, (18, 0, 0), 1.0, (18, 0, 0))},
    }, None, e), ('corps', 'torse', 'cuisse', 'tibia'), e, n=14, os_='root')
    return A


# ------------------------------------------------------------------ minotaure
def minotaure(m, e=1.0):
    A = {}
    P = ('pied',)
    R = {'bras_r': (16, 0, -6), 'avbras_r': (8, 0, 0), 'bras_l': (-4, 0, 6)}   # il tient sa hache bras un peu leve

    def porte(L, o):
        for b, v in R.items():
            o.setdefault(b, {'rot': v})
        return o
    A['idle'] = _a(6.0, True, dict({
        'torse': {'rot': onde(6, Z, (1.6, 0, 0), cycles=2, n=16)}, 'bras_r': {'rot': onde(6, (16, 0, -6), (2, 0, 1), 0.1, cycles=2, n=16)}, 'avbras_r': {'rot': onde(6, (8, 0, 0), (2, 0, 0), 0.2, cycles=2, n=16)},
        'bras_l': {'rot': onde(6, (-4, 0, 6), (2, 0, 2), 0.1, cycles=2, n=16)}, 'avbras_l': {'rot': onde(6, (4, 0, 0), (3, 0, 0), 0.2, cycles=2, n=16)},
        'cou': {'rot': cl(0, Z, 1.5, (0, 16, 0), 2.8, (0, 16, 0), 3.6, (-6, -12, 0), 5.0, (-6, -12, 0), 6, Z)}, 'tete': {'rot': cl(0, Z, 1.5, (0, 10, 2), 2.8, (0, 10, 2), 3.6, (-6, -8, 0), 3.8, (4, -8, 0), 4.0, (-6, -8, 0), 5.0, (0, -8, 0), 6, Z)},
        'machoire': {'rot': cl(0, Z, 3.7, Z, 3.85, (-10, 0, 0), 4.1, Z, 6, Z)}, 'oreille': {'rot': cl(0, Z, 2.0, Z, 2.1, (0, 0, -18), 2.25, Z, 2.4, (0, 0, -14), 2.6, Z, 6, Z)},
    }, **queue2(6, 14, 0, 2)), None, e)
    w = pas(1.4, 24, 14, -4, 3)
    w['bras_r'], w['avbras_r'] = {'rot': onde(1.4, (18, 0, -6), (7, 0, 1), 0.04)}, {'rot': onde(1.4, (12, 0, 0), (4, 0, 0), 0.1)}
    w['bras_l'], w['avbras_l'] = {'rot': onde(1.4, (0, 0, 8), (-14, 0, 1), 0.04)}, {'rot': onde(1.4, (12, 0, 0), (-6, 0, 0), 0.1)}
    for k in ('bras', 'avbras'):
        w.pop(k)
    A['walk'] = appui(m, _a(1.4, True, dict(w, **queue2(1.4, 12, 6)), None, e), P, e)
    L = 0.64
    c = pas(L, 46, 0, -12, 2, 1.0)
    for k in ('bras', 'avbras'):
        c.pop(k)
    c.update({'corps': {'rot': onde(L, (-32, 0, 0), (2, 0, 2), cycles=2, n=12)}, 'cou': {'rot': onde(L, (-12, 0, 0), (3, 0, 0), cycles=2, n=12)}, 'tete': {'rot': (-10, 0, 0)}, 'machoire': {'rot': (-8, 0, 0)}, 'oreille': {'rot': (0, 0, -20)},
              'bras_r': {'rot': onde(L, (6, 0, -30), (8, 0, 0))}, 'avbras_r': {'rot': (54, 0, 0)}, 'main_r': {'rot': (22, 0, 0)}, 'bras_l': {'rot': onde(L, (-10, 0, 26), (-10, 0, 0))}, 'avbras_l': {'rot': (40, 0, 0)}, 'queue1': {'rot': onde(L, (60, 0, 0), (8, 10, 0))}, 'queue2': {'rot': onde(L, (10, 0, 0), (10, 14, 0), 0.2)}})
    for s in ('rot', 'rot_r'):                                         # le buste penche : les cuisses compensent
        c['cuisse'][s] = {t: (v[0] + 30, 0, 0) for t, v in c['cuisse'][s].items()}
    A['charge'] = appui(m, _a(L, True, c, None, e), P, e, vol=0.2)
    A['gratte'] = appui(m, _a(0.6, True, porte(0.6, {                 # il baisse les cornes et gratte le sol : la charge arrive
        'corps': {'rot': (-24, 0, 0)}, 'torse': {'rot': onde(0.6, (-12, 0, 0), (2, 0, 0))}, 'cou': {'rot': (-10, 0, 0)}, 'tete': {'rot': onde(0.6, (-8, 0, 0), (3, 6, 0))}, 'machoire': {'rot': onde(0.6, (-6, 0, 0), (-5, 0, 0))},
        'cuisse_l': {'rot': (40, 0, 0)}, 'tibia_l': {'rot': (-24, 0, 0)}, 'pied_l': {'rot': (8, 0, 0)}, 'cuisse_r': {'rot': cl(0, (44, 0, 0), 0.2, (54, 0, 0), 0.42, (0, 0, 0), 0.6, (44, 0, 0))}, 'tibia_r': {'rot': cl(0, (-60, 0, 0), 0.2, (-30, 0, 0), 0.42, (-14, 0, 0), 0.6, (-60, 0, 0))},
        'bras_r': {'rot': (6, 0, -28)}, 'avbras_r': {'rot': (50, 0, 0)}, 'main_r': {'rot': (16, 0, 0)}, 'bras_l': {'rot': (-10, 0, 24)}, 'avbras_l': {'rot': (40, 0, 0)}, 'oreille': {'rot': (0, 0, -20)}, 'queue1': {'rot': onde(0.6, (40, 0, 0), (0, 20, 0))},
    }), None, e), ('pied_l',), e, n=6)
    A['assomme'] = appui(m, _a(1.6, True, {                           # il a percute un mur : un genou plie, la tete qui tourne
        'corps': {'rot': onde(1.6, (-8, 0, 0), (0, 0, 4))}, 'torse': {'rot': onde(1.6, (-22, 0, 0), (3, 0, 5), 0.1)}, 'cou': {'rot': onde(1.6, (-14, 0, 0), (7, 0, 9), 0.2)}, 'tete': {'rot': onde(1.6, (-8, 0, 0), (0, 14, 10), 0.3)}, 'machoire': {'rot': (-16, 0, 0)},
        'cuisse_l': {'rot': (38, 0, 6)}, 'tibia_l': {'rot': (-34, 0, 0)}, 'pied_l': {'rot': (6, 0, 0)}, 'cuisse_r': {'rot': (12, 0, -6)}, 'tibia_r': {'rot': (-30, 0, 0)}, 'pied_r': {'rot': (24, 0, 0)},
        'bras_l': {'rot': (112, 0, -16)}, 'avbras_l': {'rot': (62, 0, 0)}, 'bras_r': {'rot': onde(1.6, (30, 0, -10), (4, 0, 0))}, 'main_r': {'rot': (10, 0, 0)}, 'oreille': {'rot': (0, 0, -26)},
    }, None, e), P, e)
    A['abat'] = _a(1.3, False, {                                     # la hache s'eleve puis s'abat (touche a 0,6 s)
        'corps': {'pos': cl(0, Z, 0.42, (0, 0, 2), 0.6, (0, -1.5, -5), 0.9, (0, -1.5, -5), 1.3, Z)},
        'torse': {'rot': cl(0, Z, 0.42, (14, 16, 0), 0.6, (-34, -10, 0), 0.9, (-32, -10, 0), 1.3, Z)}, 'cou': {'rot': cl(0, Z, 0.42, (-10, -8, 0), 0.6, (20, 6, 0), 0.9, (18, 6, 0), 1.3, Z)}, 'machoire': {'rot': cl(0, Z, 0.42, (-26, 0, 0), 0.7, (-20, 0, 0), 1.3, Z)},
        'bras_r': {'rot': cl(0, R['bras_r'], 0.42, (156, 0, -8), 0.6, (62, 0, 10), 0.9, (54, 0, 10), 1.3, R['bras_r'])}, 'avbras_r': {'rot': cl(0, R['avbras_r'], 0.42, (34, 0, 0), 0.6, (4, 0, 0), 0.9, (4, 0, 0), 1.3, R['avbras_r'])},
        'main_r': {'rot': cl(0, Z, 0.42, (-16, 0, 0), 0.6, (-34, 0, 0), 0.9, (-34, 0, 0), 1.3, Z)},
        'bras_l': {'rot': cl(0, R['bras_l'], 0.42, (30, 0, 34), 0.6, (-24, 0, 26), 1.3, R['bras_l'])}, 'avbras_l': {'rot': cl(0, (4, 0, 0), 0.42, (44, 0, 0), 0.6, (20, 0, 0), 1.3, (4, 0, 0))},
        'cuisse_l': {'rot': cl(0, Z, 0.42, (10, 0, 0), 0.6, (24, 0, 0), 0.9, (24, 0, 0), 1.3, Z)}, 'tibia_l': {'rot': cl(0, Z, 0.6, (-20, 0, 0), 0.9, (-20, 0, 0), 1.3, Z)}, 'cuisse_r': {'rot': cl(0, Z, 0.6, (-16, 0, 0), 0.9, (-16, 0, 0), 1.3, Z)},
    }, None, e)
    A['balaie'] = _a(1.15, False, {                                  # grand revers horizontal (touche a 0,5 s)
        'corps': {'rot': cl(0, Z, 0.35, (0, 14, 0), 0.55, (0, -16, 0), 0.75, (0, -18, 0), 1.15, Z)}, 'torse': {'rot': cl(0, Z, 0.35, (-4, 40, 0), 0.55, (-14, -36, 0), 0.75, (-12, -44, 0), 1.15, Z)}, 'cou': {'rot': cl(0, Z, 0.35, (4, -34, 0), 0.55, (8, 34, 0), 0.75, (8, 38, 0), 1.15, Z)},
        'machoire': {'rot': cl(0, Z, 0.35, (-24, 0, 0), 0.7, (-18, 0, 0), 1.15, Z)},
        'bras_r': {'rot': cl(0, R['bras_r'], 0.35, (30, 0, -78), 0.55, (72, 0, -30), 0.75, (78, 0, 14), 1.15, R['bras_r'])}, 'avbras_r': {'rot': cl(0, R['avbras_r'], 0.35, (30, 0, 0), 0.55, (6, 0, 0), 1.15, R['avbras_r'])}, 'main_r': {'rot': cl(0, Z, 0.35, (-10, 0, 0), 0.55, (-30, 0, 0), 1.15, Z)},
        'bras_l': {'rot': cl(0, R['bras_l'], 0.35, (40, 0, 10), 0.55, (-30, 0, 40), 1.15, R['bras_l'])}, 'cuisse_r': {'rot': cl(0, Z, 0.55, (14, 0, 0), 1.15, Z)}, 'cuisse_l': {'rot': cl(0, Z, 0.55, (-10, 0, 0), 1.15, Z)},
    }, None, e)
    k = lambda v, z=Z: cl(0, z, 0.35, v, 1.3, v, 1.7, z)
    A['cri'] = _a(1.7, False, {
        'torse': {'rot': k((14, 0, 0))}, 'cou': {'rot': k((12, 0, 0))}, 'tete': {'rot': cl(0, Z, 0.35, (18, 0, 0), 0.6, (18, 0, 6), 0.85, (18, 0, -6), 1.1, (18, 0, 6), 1.3, (18, 0, 0), 1.7, Z)}, 'machoire': {'rot': cl(0, Z, 0.35, (-30, 0, 0), 1.3, (-28, 0, 0), 1.7, Z)},
        'bras_r': {'rot': k((60, 0, -56), R['bras_r'])}, 'avbras_r': {'rot': k((36, 0, 0), R['avbras_r'])}, 'bras_l': {'rot': k((40, 0, 58), R['bras_l'])}, 'avbras_l': {'rot': k((50, 0, 0), (4, 0, 0))},
    }, None, e)
    A['death'] = appui(m, _a(1.4, 'hold', {
        'root': {'rot': cl(0, Z, 0.5, (-8, 0, 0), 1.05, (-66, 0, 0), 1.4, (-66, 0, 0)), 'pos': cl(0, Z, 0.5, (0, -5, 0), 1.05, (0, 13, 14), 1.4, (0, 13, 14))},
        'cuisse': {'rot': cl(0, Z, 0.5, (38, 0, 0), 1.05, (-4, 0, 8), 1.4, (-4, 0, 8))}, 'tibia': {'rot': cl(0, Z, 0.5, (-62, 0, 0), 1.05, (-8, 0, 0), 1.4, (-8, 0, 0))}, 'pied': {'rot': cl(0, Z, 1.05, (-46, 0, 0), 1.4, (-46, 0, 0))},
        'cou': {'rot': cl(0, Z, 0.5, (8, 0, 0), 1.05, (40, 0, 0), 1.4, (40, 0, 0))}, 'tete': {'rot': cl(0, Z, 1.05, (30, 0, 16), 1.4, (30, 0, 16))}, 'machoire': {'rot': cl(0, Z, 0.4, (-28, 0, 0), 1.4, (-10, 0, 0))},
        'bras_l': {'rot': cl(0, R['bras_l'], 1.05, (150, 0, 30), 1.4, (150, 0, 30))}, 'bras_r': {'rot': cl(0, R['bras_r'], 0.5, (30, 0, -30), 1.05, (80, 0, -60), 1.4, (80, 0, -60))}, 'main_r': {'rot': cl(0, Z, 1.05, (0, 0, 40), 1.4, (0, 0, 40))},
    }, None, e), ('corps', 'torse', 'cuisse', 'tibia', 'avbras_l'), e, n=14, os_='root')
    return A


# ------------------------------------------------------------------ mimique
PATTES = ('patte_av_l', 'patte_av_r', 'patte_ar_l', 'patte_ar_r', 'bras_l', 'bras_r', 'langue1')


def mimique(m, haut, e=1.0):
    A = {}
    FERME = {n: 0.001 for n in PATTES + ('yeux', 'restes')}
    OUVERT = {n: 1.0 for n in PATTES + ('yeux', 'restes')}
    A['dort'] = _a(1.0, True, {'corps': {'pos': (0, -haut, 0), 'rot': Z}, 'couvercle': {'rot': Z}}, FERME, e)
    guette = dict(FERME, yeux=1.0)
    A['guette'] = _a(5.0, True, {                                   # le couvercle se souleve a peine : deux yeux suivent le joueur
        'corps': {'pos': (0, -haut, 0), 'rot': Z}, 'couvercle': {'rot': cl(0, Z, 1.0, Z, 1.3, (12, 0, 0), 3.4, (14, 0, 0), 3.5, Z, 3.7, (8, 0, 0), 4.4, (8, 0, 0), 4.5, Z, 5, Z)},
    }, guette, e)

    def langue(L, moy, amp, n=8, cycles=1):
        return {'langue%d' % i: {'rot': onde(L, (moy * f, 0, 0), (amp, amp * 0.9, 0), 0.12 * i, n=n, cycles=cycles)} for i, f in ((1, 0.2), (2, 0.6), (3, 1), (4, 1), (5, 0.6))}
    idle = {'corps': {'rot': onde(3, Z, (2, 0, 1.5)), 'pos': onde(3, Z, (0, 0.5, 0), cycles=2, n=12)}, 'couvercle': {'rot': onde(3, (48, 0, 0), (6, 0, 0), cycles=2, n=12)}, 'yeux': {'rot': onde(3, Z, (0, 8, 4))}}
    idle.update(langue(3, 2, 7))
    idle.update(miroir('bras', onde(3, (4, 0, 0), (6, 6, 4), 0.1, cycles=2, n=12)))
    idle.update(miroir('bras2', onde(3, Z, (8, 0, 6), 0.3, cycles=2, n=12)))
    A['idle'] = _a(3.0, True, idle, OUVERT, e)
    L = 0.5
    w = {'corps': {'rot': onde(L, (-4, 0, 0), (4, 0, 3)), 'pos': onde(L, (0, 0.6, 0), (0, 0.9, 0), cycles=2, n=12)}, 'couvercle': {'rot': onde(L, (40, 0, 0), (14, 0, 0), cycles=2, n=12)}}
    w.update(langue(L, 6, 9))
    for p, dg, dd in (('patte_av', 0.0, 0.5), ('patte_ar', 0.5, 0.0)):   # trot d'araignee : pattes opposees ensemble
        for s, k, d in (('_l', 1, dg), ('_r', -1, dd)):
            n = 12
            av = onde(L, Z, (0, 24 * k, 0), d, n=n)
            leve = {t: max(0.0, math.cos(2 * math.pi * (t / L - d))) for t in av}
            w[p + s] = {'rot': {t: (0, v[1], 22 * k * leve[t]) for t, v in av.items()}}
            w[p + s + '2'] = {'rot': {t: (0, 0, -10 * k * leve[t]) for t in av}}
    w.update(miroir('bras', onde(L, (14, 10, 0), (10, 6, 6), cycles=1)))
    A['walk'] = _a(L, True, w, OUVERT, e)
    # reveil : le coffre bondit, s'ouvre en grand, et ses pattes jaillissent
    r = {'corps': {'pos': cl(0, (0, -haut, 0), 0.15, (0, -haut, 0), 0.4, (0, 5, 0), 0.7, (0, -1, 0), 0.9, Z), 'rot': cl(0, Z, 0.07, (0, 0, 4), 0.15, (0, 0, -4), 0.4, (10, 0, 0), 0.9, Z)},
         'couvercle': {'rot': cl(0, Z, 0.15, Z, 0.4, (86, 0, 0), 0.65, (60, 0, 0), 0.9, (48, 0, 0))}}
    r.update({'langue%d' % i: {'rot': cl(0, (14, 0, 0), 0.25, (14, 0, 0), 0.5, (24, 0, 0), 0.9, Z)} for i in (2, 3, 4)})
    A['reveil'] = _a(0.9, False, r, None, e)
    for n in PATTES + ('yeux', 'restes'):
        A['reveil']['bones'].setdefault(n, {})['scale'] = {'0.00': {'vector': [0.001] * 3}, '0.15': {'vector': [0.001] * 3}, '0.40': {'vector': [1.0] * 3}, '0.90': {'vector': [1.0] * 3}}
    b = {'corps': {'pos': cl(0, Z, 0.2, (0, -2.5, 4), 0.38, (0, 4, -7), 0.55, (0, 1, -5), 0.8, Z), 'rot': cl(0, Z, 0.2, (14, 0, 0), 0.38, (-18, 0, 0), 0.55, (-10, 0, 0), 0.8, Z)},
         'couvercle': {'rot': cl(0, (48, 0, 0), 0.2, (92, 0, 0), 0.34, (84, 0, 0), 0.42, (6, 0, 0), 0.55, (14, 0, 0), 0.8, (48, 0, 0))}}   # clac
    b.update({'langue%d' % i: {'rot': cl(0, Z, 0.2, (16, 0, 0), 0.42, (10, 0, 0), 0.8, Z)} for i in (1, 2, 3, 4)})
    b.update(miroir('bras', cl(0, Z, 0.2, (-20, 20, 14), 0.38, (30, -20, 0), 0.8, Z)))
    A['mord'] = _a(0.8, False, b, None, e)
    A['mord']['bones']['langue1']['scale'] = {'%.2f' % t: {'vector': [v] * 3} for t, v in ((0, 1), (0.28, 1), (0.38, 0.05), (0.56, 0.05), (0.8, 1))}   # rentree
    f = {'corps': {'rot': cl(0, Z, 0.25, (12, 0, 0), 0.4, (-6, 0, 0), 0.6, (6, 0, 0), 0.9, Z)}, 'couvercle': {'rot': cl(0, (48, 0, 0), 0.25, (70, 0, 0), 0.6, (76, 0, 0), 0.9, (48, 0, 0))}}
    for i, (v, w_) in enumerate(((30, 6), (20, 6), (-14, -20), (-26, -34), (-30, -30)), 1):   # la langue se tend droit devant, puis ramene
        f['langue%d' % i] = {'rot': cl(0, Z, 0.25, (v * 0.8 + 14, 0, 0), 0.4, (-w_ if i < 3 else 34 if i < 5 else 12, 0, 0), 0.55, (-w_ if i < 3 else 34 if i < 5 else 12, 0, 0), 0.9, Z)}
        f['langue%d' % i]['pos'] = cl(0, Z, 0.25, (0, 0, 1), 0.4, (0, 0, -1.6), 0.55, (0, 0, -1.6), 0.9, Z)
    A['langue'] = _a(0.9, False, f, None, e)
    d = {'corps': {'rot': cl(0, Z, 0.3, (14, 0, 0), 0.7, (0, 0, 6), 1.1, (0, 0, 6)), 'pos': cl(0, Z, 0.3, (0, 3, 0), 0.7, (0, -haut + 0.6, 0), 1.1, (0, -haut + 0.6, 0))},
         'couvercle': {'rot': cl(0, (48, 0, 0), 0.3, (100, 0, 0), 0.7, (112, 0, 0), 0.9, (104, 0, 0), 1.1, (110, 0, 0))}}
    for p in ('patte_av', 'patte_ar'):
        d.update(miroir(p, cl(0, Z, 0.3, (0, 0, 14), 0.7, (0, 0, 40), 1.1, (0, 0, 40))))
        d.update(miroir(p + '2', cl(0, Z, 0.7, (0, 0, 24), 1.1, (0, 0, 24))))
    d.update({'langue%d' % i: {'rot': cl(0, Z, 0.7, (v, 0, 0), 1.1, (v, 0, 0))} for i, v in ((1, -4), (2, -14), (3, 44), (4, 16), (5, -4))})
    A['death'] = _a(1.1, 'hold', d, OUVERT, e)
    return A
