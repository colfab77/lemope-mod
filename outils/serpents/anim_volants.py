"""Animations des creatures toujours en vol : dragon long d'Orient (nage dans l'air) et phenix (bat des ailes).

Memes noms que les dragons a pattes : fly, hover, glide, death, et les actions attack, breath, buffet, roar, flap.
Ils ne se posent jamais ; idle, walk, run et sit reprennent un vol, pour le cas ou le jeu les demanderait."""
import math
import chemins_serpents  # noqa: F401
from anims import anim
from anim_quadrupedes import onde, melange

ESPECES = ('longdragon', 'phenix')
SIDED = tuple('%s%d' % (p, i) for p in ('patte', 'arrierebras', 'aile') for i in (1, 2, 3))


def noms(m, prefixe):
    return sorted((b.name for b in m.bones if b.name.startswith(prefixe) and b.name[len(prefixe):].isdigit()), key=lambda n: int(n[len(prefixe):]))


def tete_cles(C, cles, gueule):
    """cles = {t: (degres sur tout le cou, tangage tete, machoire, lacet)}"""
    n = len(C)
    out = {c: {'rot': {t: (v[0] / n, v[3] / n, 0) for t, v in cles.items()}} for c in C}
    out['tete'] = {'rot': {t: (v[1], v[3] * 0.4, 0) for t, v in cles.items()}}
    out['tete_machoire'] = {'rot': {t: (gueule if v[2] is None else v[2], 0, 0) for t, v in cles.items()}}
    return out


def animations(m, espece):
    return long(m) if espece == 'longdragon' else phenix(m)


# ---------------------------------------------------------------- dragon long
def long(m):
    Q, C = noms(m, 'queue'), noms(m, 'cou')
    nq, nc, f = len(Q), len(C), 20 * 0.86
    A = {}

    def nage(T, haut, lat, k=0.72, monte=5.0, cabre=0.0):
        """Une vague part de la tete et file jusqu'au bout de la queue ; elle grandit derriere le cavalier."""
        b = {'corps': {'pos': onde(T, lambda p: (0, monte * math.sin(p + 0.6), 0), 12), 'rot': onde(T, lambda p: (cabre + 0.35 * haut * math.cos(p), 0.5 * lat * math.sin(p), 1.5 * math.sin(p)), 12)}}
        for i, q in enumerate(Q):
            a = min(1.0, 0.25 + i / 5)
            b[q] = {'rot': onde(T, lambda p, i=i, a=a: (haut * a * math.sin(p - i * k), lat * a * math.sin(p - i * k * 0.8 + 1), 0), 12)}
        for i, c in enumerate(C):
            b[c] = {'rot': onde(T, lambda p, i=i: (-cabre / nc + haut * 0.4 * math.sin(p + (i + 1) * k), lat * 0.5 * math.sin(p + (i + 1) * k * 0.8), 0), 12)}
        # la tete garde le cap
        b['tete'] = {'rot': onde(T, lambda p: (-haut * 0.9 * math.sin(p + 3.2), -lat * 0.9 * math.sin(p + 2.6), 0), 12)}
        b['tete_machoire'] = {'rot': onde(T, lambda p: (f + 1.5 * math.sin(p), 0, 0), 12)}
        b['panache'] = {'rot': onde(T, lambda p: (8 * math.sin(p - nq * k), 9 * math.sin(p - nq * k * 0.8), 0), 12)}
        for pre, d in (('patte', 0.0), ('arrierebras', 1.4)):
            for i, (r, a) in enumerate(((0, 9), (0, 7), (0, 10))):
                b['%s%d' % (pre, i + 1)] = {'rot': onde(T, lambda p, r=r, a=a, i=i: (r + a * math.sin(p + d - i * 0.8), 0, 0), 12),
                                            'rot_r': onde(T, lambda p, r=r, a=a, i=i: (r + a * math.sin(p + d + 1.6 - i * 0.8), 0, 0), 12)}
        return anim(T, True, b, SIDED)
    A['fly'] = nage(2.0, 5.5, 6.5)
    A['hover'] = nage(4.0, 3.6, 4.5, monte=3.5, cabre=4)
    A['glide'] = nage(2.6, 3.0, 4.0, monte=2.0, cabre=-4)
    for n in ('idle', 'sit'):
        A[n] = A['hover']
    for n in ('walk', 'run'):
        A[n] = A['fly']

    def fouet(cles, T, axe=1):
        """Un coup de rein qui se propage le long du corps : cles = {t: degres par anneau}."""
        out = {}
        for i, q in enumerate(Q):
            d = i * 0.012
            out[q] = {'rot': {min(T, round(t + d, 3)) if 0 < t < T else t: tuple(v * min(1.0, 0.3 + i / 6) if j == axe else 0 for j in range(3)) for t, v in cles.items()}}
        return out
    A['attack'] = anim(1.1, False, tete_cles(C, {0: (0, 0, None, 0), 0.26: (30, -8, -18, 0), 0.42: (-34, 12, -34, 0), 0.5: (-38, 18, 14, 0),
                                                0.68: (-26, 14, 14, 16), 0.82: (-18, 8, 14, -12), 1.1: (0, 0, None, 0)}, f), SIDED)
    # foudre : la tete se dresse, le corps se love, puis il jette l'orage
    b = melange(tete_cles(C, {0: (0, 0, None, 0), 0.6: (46, -20, 10, 0), 0.85: (-16, 10, -34, 0), 1.3: (-16, 12, -38, 10), 1.9: (-16, 12, -38, -10), 2.7: (-14, 10, -30, 0), 3.0: (0, 0, None, 0)}, f),
                fouet({0: 0, 0.6: 7, 1.2: -5, 2.0: 5, 3.0: 0}, 3.0))
    A['breath'] = anim(3.0, False, b, SIDED)
    # coup de fouet de tout le corps
    b = melange(tete_cles(C, {0: (0, 0, None, 0), 0.4: (10, 0, 0, -30), 0.7: (-6, 0, -26, 34), 1.5: (0, 0, None, 0)}, f), fouet({0: 0, 0.4: 9, 0.68: -15, 0.9: -9, 1.5: 0}, 1.5))
    b['corps'] = {'rot': {0: (0, 0, 0), 0.4: (0, 14, -8), 0.7: (0, -26, 10), 1.5: (0, 0, 0)}}
    A['buffet'] = anim(1.5, False, b, SIDED)
    b = tete_cles(C, {0: (0, 0, None, 0), 0.4: (-14, 6, None, 0), 0.8: (48, -6, -38, 0), 1.05: (48, -6, -32, 6), 1.3: (48, -6, -39, -6), 1.7: (44, -6, -30, 0), 2.2: (0, 0, None, 0)}, f)
    A['roar'] = anim(2.2, False, b, SIDED)
    A['flap'] = anim(1.0, False, melange(tete_cles(C, {0: (0, 0, None, 0), 0.4: (22, -6, -30, 0), 1.0: (0, 0, None, 0)}, f), fouet({0: 0, 0.35: 7, 0.65: -8, 1.0: 0}, 1.0, 0)), SIDED)

    # mort : il se deroule et descend jusqu'au sol, pose a plat
    T = 1.8
    y0 = m.by_name['corps'].pivot[1]
    b = {'corps': {'pos': {0: (0, 0, 0), 0.4: (0, 5, 0), 1.4: (0, 20 - y0, 0), T: (0, 20 - y0, 0)}, 'rot': {0: (0, 0, 0), 1.4: (0, 0, 8), T: (0, 0, 8)}}}
    for L, k in ((Q, 6), (C, 4)):
        for i, q in enumerate(L):
            r = m.by_name[q].rotation
            fin = (-r[0], 5 * math.sin(i * 0.8) * (1 if k == 6 else -1), 0)
            b[q] = {'rot': {0: (0, 0, 0), 0.4: (3, 4 * math.sin(i), 0), 1.4: fin, T: fin}}
    rt = m.by_name['tete'].rotation[0]
    b['tete'] = {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 1.45: (-rt - 4, 8, 6), T: (-rt - 4, 8, 6)}}
    b['tete_machoire'] = {'rot': {0: (f, 0, 0), 0.5: (-30, 0, 0), 1.45: (4, 0, 0), T: (4, 0, 0)}}
    for pre in ('patte', 'arrierebras'):
        b[pre + '1'] = {'rot': {0: (0, 0, 0), 1.4: (38, 0, 26), T: (38, 0, 26)}}
        b[pre + '2'] = {'rot': {0: (0, 0, 0), 1.4: (34, 0, 0), T: (34, 0, 0)}}
    A['death'] = anim(T, 'hold', b, SIDED)
    return A


# ---------------------------------------------------------------- phenix
def phenix(m):
    C = noms(m, 'cou')
    nc, f = len(C), 7
    rubans = [noms(m, 'traine%d_' % k) for k in range(5)]
    A = {}

    def cou(T, lat, haut, base=0.0):
        out = {}
        for i, c in enumerate(C):
            out[c] = {'rot': onde(T, lambda p, i=i: (base / nc + haut * math.sin(p + i * 0.5), lat * math.sin(p * 1 + i * 0.5), 0))}
        out['tete'] = {'rot': onde(T, lambda p: (-base - haut * 2.4 * math.sin(p + 0.8), -lat * 2 * math.sin(p + 0.8), 0))}
        out['tete_machoire'] = {'rot': onde(T, lambda p: (f, 0, 0))}
        return out

    def traine(T, haut, lat, base=0.0):
        """Les rubans ondulent en retard sur le corps, chacun avec son decalage."""
        out = {}
        for k, L in enumerate(rubans):
            for i, q in enumerate(L):
                out[q] = {'rot': onde(T, lambda p, i=i, k=k: (base * (1 - 0.4 * i) + haut * (0.6 + 0.4 * i) * math.sin(p - i * 0.9 - k * 0.35), lat * (0.6 + 0.4 * i) * math.sin(p - i * 0.9 + k * 0.7), 0))}
        return out

    def pattes(T, a, b_, c):
        return {'patte%d' % (i + 1): {'rot': onde(T, lambda p, v=v, i=i: (v + 3 * math.sin(p - i * 0.7), 0, 0))} for i, v in enumerate((a, b_, c))}
    BAT = ((0, 4, -18), (0, 6, 12), (0, 6, 12))
    AMP = (38, 17, 15)

    def ailes(T, base, amp, k=1.0):
        out = {}
        for i in range(3):
            # l'aile vrille : le bord d'attaque plonge en descendant
            out['aile%d' % (i + 1)] = {'rot': onde(T, lambda p, i=i: (base[i][0] + (8 * k * math.sin(p) if i == 0 else 0), base[i][1] - (5 * k * math.sin(p - 0.6) if i else 0), base[i][2] + amp[i] * k * math.cos(p - i * 0.75)))}
        return out

    def vol(T, base, k, tangage, monte, cb, pat, tr):
        b = melange(cou(T, 0.8, 1.4, cb), traine(T, tr, 4), pattes(T, *pat), ailes(T, base, AMP, k))
        b['corps'] = {'pos': onde(T, lambda p: (0, -monte * math.cos(p - 0.6), 0)), 'rot': onde(T, lambda p: (tangage + 1.5 * math.sin(p), 0, 0))}
        return anim(T, True, b, SIDED)
    A['fly'] = vol(1.2, BAT, 1.0, -4, 5, -34, (-62, 30, -20), 7)
    A['hover'] = vol(1.5, BAT, 0.95, 20, 6, -16, (0, 0, 0), 6)
    A['glide'] = vol(3.2, ((0, 4, -8), (0, 6, 10), (0, 6, 10)), 0.09, -8, 1.5, -34, (-62, 30, -20), 4)
    for n in ('idle', 'sit'):
        A[n] = A['hover']
    for n in ('walk', 'run'):
        A[n] = A['fly']

    def serres(cles):
        return {'patte%d' % (i + 1): {'rot': {t: (v[i], 0, 0) for t, v in cles.items()}} for i in range(3)}
    A['attack'] = anim(1.1, False, melange(tete_cles(C, {0: (0, 0, None, 0), 0.26: (24, -8, 4, 0), 0.42: (-30, 14, -26, 0), 0.5: (-34, 18, 4, 0), 0.75: (-20, 10, 4, 8), 1.1: (0, 0, None, 0)}, f),
                                           serres({0: (0, 0, 0), 0.3: (20, -30, 10), 0.5: (52, 20, 20), 0.75: (40, 0, 0), 1.1: (0, 0, 0)})), SIDED)

    def coup(t0, t1, t2, T, bas=-50):
        """Un grand battement : ailes au zenith a t0, abattues a t1, relachees a t2."""
        r = [BAT[i] for i in range(3)]
        return {'aile1': {'rot': {0: r[0], t0: (0, 10, 44), t1: (12, -10, bas), t2: (6, -6, bas * 0.7), T: r[0]}},
                'aile2': {'rot': {0: r[1], t0: (0, 6, 20), t1 + 0.04: (0, 0, -14), t2: (0, 0, -8), T: r[1]}},
                'aile3': {'rot': {0: r[2], t0 + 0.05: (0, 6, 18), t1 + 0.08: (0, 0, -18), t2: (0, 0, -8), T: r[2]}}}

    def rubans_cles(cles):
        out = {}
        for k, L in enumerate(rubans):
            cote = 0 if k == 0 else 1 if k % 2 else -1
            for i, q in enumerate(L):
                out[q] = {'rot': {t: (v[0] * (1 - 0.25 * i), v[1] * cote * (1 - 0.3 * i), 0) for t, v in cles.items()}}
        return out
    # brasier : il se cabre, ailes ouvertes, roue de plumes derriere lui, et souffle
    b = melange(tete_cles(C, {0: (0, 0, None, 0), 0.6: (26, -10, 4, 0), 0.8: (-40, 20, -30, 0), 1.3: (-40, 20, -34, 10), 1.9: (-40, 20, -34, -10), 2.7: (-36, 18, -26, 0), 3.0: (0, 0, None, 0)}, f),
                rubans_cles({0: (0, 0), 0.6: (-26, 14), 1.4: (-34, 18), 2.6: (-26, 14), 3.0: (0, 0)}))
    A['breath'] = anim(3.0, False, b, SIDED)
    b = melange(tete_cles(C, {0: (0, 0, None, 0), 0.45: (18, -6, -10, 0), 0.7: (-20, 8, -30, 0), 1.0: (-14, 6, -20, 0), 1.5: (0, 0, None, 0)}, f), coup(0.45, 0.7, 0.95, 1.5),
                serres({0: (0, 0, 0), 0.45: (10, -20, 0), 0.7: (56, 24, 20), 1.0: (46, 10, 10), 1.5: (0, 0, 0)}))
    b['corps'] = {'rot': {0: (20, 0, 0), 0.45: (38, 0, 0), 0.7: (10, 0, 0), 1.0: (14, 0, 0), 1.5: (20, 0, 0)}, 'pos': {0: (0, 0, 0), 0.45: (0, 6, 4), 0.7: (0, -4, -6), 1.5: (0, 0, 0)}}
    A['buffet'] = anim(1.5, False, b, SIDED)
    b = melange(tete_cles(C, {0: (0, 0, None, 0), 0.4: (-12, 6, None, 0), 0.8: (28, 4, -34, 0), 1.05: (28, 4, -28, 5), 1.3: (28, 4, -35, -5), 1.7: (24, 2, -28, 0), 2.2: (0, 0, None, 0)}, f),
                rubans_cles({0: (0, 0), 0.8: (-44, 22), 1.7: (-44, 22), 2.2: (0, 0)}))
    A['roar'] = anim(2.2, False, b, SIDED)
    A['flap'] = anim(1.0, False, melange(coup(0.3, 0.55, 0.7, 1.0, -56), tete_cles(C, {0: (-34, 34, None, 0), 0.4: (-10, 14, -26, 0), 1.0: (-34, 34, None, 0)}, f)), SIDED)

    # mort : il tombe, ailes etalees, et la traine se repand
    T = 1.8
    bas = 13 - m.by_name['corps'].pivot[1]
    b = {'corps': {'pos': {0: (0, 0, 0), 0.4: (0, 7, 0), 1.2: (0, bas, 0), T: (0, bas, 0)}, 'rot': {0: (0, 0, 0), 0.4: (24, 0, 0), 1.2: (0, 0, 4), T: (0, 0, 4)}}}
    fin = {'aile1': (0, -8, -4), 'aile2': (0, -6, 6), 'aile3': (0, -10, 12), 'patte1': (-70, 0, 0), 'patte2': (30, 0, 0), 'patte3': (-20, 0, 0)}
    haut = {'aile1': (0, 6, 44), 'aile2': (0, 0, 16), 'aile3': (0, 0, 14), 'patte1': (30, 0, 0), 'patte2': (0, 0, 0), 'patte3': (0, 0, 0)}
    for n in fin:
        b[n] = {'rot': {0: (0, 0, 0), 0.45: haut[n], 1.3: fin[n], T: fin[n]}}
    for k, L in enumerate(rubans):
        for i, q in enumerate(L):
            r = m.by_name[q].rotation[0]
            v = (-r + (4 if i == 0 else 0), 0, 0)
            b[q] = {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.4: v, T: v}}
    for i, c in enumerate(C):
        v = (-m.by_name[c].rotation[0] + (-6 if i == 0 else 4 if i == nc - 1 else 0), 6, 0)
        b[c] = {'rot': {0: (0, 0, 0), 0.4: (8, 0, 0), 1.3: v, T: v}}
    v = (-m.by_name['tete'].rotation[0], 8, 6)
    b['tete'] = {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 1.35: v, T: v}}
    b['tete_machoire'] = {'rot': {0: (f, 0, 0), 0.5: (-28, 0, 0), 1.35: (2, 0, 0), T: (2, 0, 0)}}
    A['death'] = anim(T, 'hold', b, SIDED)
    return A
