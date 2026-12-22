"""Animations du cocatrix : un coq de combat (deux pattes, tete qui avance par a-coups) dont la queue est un serpent qui vit sa vie."""
import math
import chemins_serpents  # noqa: F401
from anims import anim
from anim_quadrupedes import Corps, Pattes, onde, melange
from anim_volants import noms, tete_cles

SIDED = tuple('%s%d' % (p, i) for p in ('patte', 'aile') for i in (1, 2, 3))
PLI = ((-6, -64, 30), (0, -20, -30), (0, -52, 6))


def animations(m):
    PT = Pattes(m, ('patte',))
    Q, C = noms(m, 'queue'), noms(m, 'cou')
    nq, nc, f = len(Q), len(C), 6
    A = {}

    def corps_t(d, lacet=None):
        return {'corps': {'pos': {t: (0, c.y, c.z) for t, c in d.items()}, 'rot': {t: (c.a, lacet[t] if lacet else 0, 0) for t, c in d.items()}}}

    def serpent(T, k=1.0, base=0.0):
        """La queue ondule lentement et la tete de serpent regarde autour d'elle, langue dehors."""
        out = {q: {'rot': onde(T, lambda p, i=i: (base / nq + 1.4 * k * math.sin(p - i * 0.6), 4.2 * k * math.sin(p - i * 0.55), 0))} for i, q in enumerate(Q)}
        out['serpent'] = {'rot': onde(T, lambda p: (6 * math.sin(p + 1), 16 * math.sin(p + 2.2), 0))}
        if 'tetequeue_machoire' in m.by_name:
            out['tetequeue_machoire'] = {'rot': onde(T, lambda p: (12 + 5 * math.sin(2 * p), 0, 0))}
        return out

    def cou(T, lat, haut, base=0.0, tete=0.0, n=8):
        out = {c: {'rot': onde(T, lambda p, i=i: (base / nc + haut * math.sin(p + i * 0.4), lat * math.sin(p + i * 0.4), 0), n)} for i, c in enumerate(C)}
        out['tete'] = {'rot': onde(T, lambda p: (-base - haut * nc * math.sin(p + 0.7), -lat * 1.5 * math.sin(p + 0.7) + tete * math.sin(p), 0), n)}
        out['tete_machoire'] = {'rot': {0: (f, 0, 0), T: (f, 0, 0)}}
        return out

    def ailes(T, base, amp):
        return {'aile%d' % (i + 1): {'rot': onde(T, lambda p, i=i: (base[i][0], base[i][1], base[i][2] + amp[i] * math.cos(p - i * 0.7)))} for i in range(3)}

    T = 3.6
    ts = [round(T * i / 8, 3) for i in range(9)]
    co = {t: Corps(1.2 * math.sin(2 * math.pi * t / T), -0.8 - 0.6 * math.cos(2 * math.pi * t / T)) for t in ts}
    A['idle'] = anim(T, True, melange(corps_t(co), PT.pistes(ts, co), serpent(T), cou(T, 1.0, 0.8, tete=9), ailes(T, PLI, (1.5, 1, 1))), SIDED)

    def allure(T, foulee, leve, appui, tangage, rebond, base_cou, bat):
        n = 12
        ts = [round(T * i / n, 3) for i in range(n + 1)]
        w = 2 * math.pi / T
        co = {t: Corps(tangage + 2 * math.sin(2 * w * t), -rebond + rebond * math.cos(2 * w * t)) for t in ts}

        def pied(nom, cote, t):
            p = (t / T + (0 if cote > 0 else 0.5)) % 1.0
            if p < appui:
                return 0.0, foulee * (p / appui - 0.5), 0.0
            q = (p - appui) / (1 - appui)
            # la patte se replie haut, serres fermees, comme un coq
            return leve * math.sin(math.pi * q), foulee * (0.5 - q * q * (3 - 2 * q)), -58 * math.sin(math.pi * q)
        b = melange(corps_t(co, {t: 4 * math.sin(w * t) for t in ts}), PT.pistes(ts, co, pied), serpent(T, 0.8), ailes(T, PLI, (bat, bat * 0.6, 2)))
        # la tete avance par a-coups : deux fois par foulee
        for c in C:
            b[c] = {'rot': onde(T, lambda p: (base_cou / nc + 3.2 * math.sin(2 * p), 0, 0), 12)}
        b['tete'] = {'rot': onde(T, lambda p: (-base_cou - tangage - 3.2 * nc * math.sin(2 * p) * 0.85, -4 * math.sin(p), 0), 12)}
        b['tete_machoire'] = {'rot': {0: (f, 0, 0), T: (f, 0, 0)}}
        return anim(T, True, b, SIDED)
    A['walk'] = allure(0.9, 13, 6, 0.6, 0, 0.8, 0, 1.5)
    A['run'] = allure(0.46, 22, 9, 0.42, -14, 1.6, -22, 9)

    # accroupi comme une poule sur son nid, le serpent monte la garde
    T = 4.4
    ts = [round(T * i / 8, 3) for i in range(9)]
    co = {t: Corps(0, -17 + 0.5 * math.sin(2 * math.pi * t / T)) for t in ts}
    A['sit'] = anim(T, True, melange(corps_t(co), PT.pistes(ts, co), serpent(T, 0.8, 12), cou(T, 0.8, 0.8, -16, tete=5), ailes(T, PLI, (1, 1, 1))), SIDED)

    def vol(T, base, amp, tangage, monte):
        b = melange(serpent(T, 1.0, -30), cou(T, 0.5, 1.0, -26), ailes(T, base, amp))
        b['corps'] = {'pos': onde(T, lambda p: (0, -monte * math.cos(p - 0.6), 0)), 'rot': onde(T, lambda p: (tangage + 2 * math.sin(p), 0, 0))}
        for i, v in enumerate((-34, 40, -36)):
            b['patte%d' % (i + 1)] = {'rot': onde(T, lambda p, v=v, i=i: (v + 5 * math.sin(p - i), 0, 0)), 'rot_r': onde(T, lambda p, v=v, i=i: (v + 5 * math.sin(p + 1 - i), 0, 0))}
        return anim(T, True, b, SIDED)
    DEP = ((0, 0, -20), (0, 6, 12), (0, 6, 10))
    A['fly'] = vol(0.6, DEP, (42, 20, 16), 4, 3)
    A['hover'] = vol(0.6, DEP, (42, 20, 16), 20, 3)
    A['glide'] = vol(1.2, ((0, 4, -10), (0, 8, 10), (0, 6, 10)), (5, 3, 3), 6, 1)

    # coup de bec
    b = tete_cles(C, {0: (0, 0, None, 0), 0.22: (26, -10, -14, 0), 0.38: (-46, 12, -26, 0), 0.46: (-50, 18, f, 0), 0.62: (-10, 0, f, 0), 0.76: (-44, 14, -20, 6), 0.84: (-46, 16, f, 6), 1.1: (0, 0, None, 0)}, f)
    A['attack'] = anim(1.1, False, b, SIDED)

    # regard petrifiant : il se dresse, cou tendu, ailes ouvertes, et fixe sans bouger ; le serpent passe par-dessus son epaule
    cles = {0: (0, 0, 0), 0.6: (8, 1, 0), 0.8: (-6, -3, -3), 2.7: (-6, -3, -3), 3.0: (0, 0, 0)}
    co = {t: Corps(*v) for t, v in cles.items()}
    b = melange(corps_t(co), PT.pistes(sorted(co), co), tete_cles(C, {0: (0, 0, None, 0), 0.6: (18, -8, f, 0), 0.8: (-22, 24, -16, 0), 1.75: (-24, 26, -20, 0), 2.7: (-22, 24, -16, 0), 3.0: (0, 0, None, 0)}, f))
    for i in range(3):
        o = ((0, 6, 26), (0, 4, 10), (0, 4, 12))[i]
        b['aile%d' % (i + 1)] = {'rot': {0: PLI[i], 0.6: PLI[i], 0.85: o, 1.75: tuple(v + (4 if j == 2 else 0) for j, v in enumerate(o)), 2.7: o, 3.0: PLI[i]}}
    A['breath'] = anim(3.0, False, b, SIDED)

    # la queue mord : le corps se baisse, le serpent se detend au-dessus de lui (impact a 0,7 s)
    cles = {0: (0, 0, 0), 0.4: (6, -1, 0), 0.7: (-20, -5, -4), 0.9: (-18, -4, -4), 1.5: (0, 0, 0)}
    co = {t: Corps(*v) for t, v in cles.items()}
    b = melange(corps_t(co), PT.pistes(sorted(co), co), tete_cles(C, {0: (0, 0, None, 0), 0.7: (-30, 34, -14, 0), 0.95: (-26, 30, -10, 0), 1.5: (0, 0, None, 0)}, f))
    repos = [m.by_name[q].rotation[0] for q in Q]
    cible = [-60, -34, -14, -6, -4, -4, -4, 6, 10, 10]
    for i, q in enumerate(Q):
        d = max(-60, min(60, cible[i] - repos[i]))
        b[q] = {'rot': {0: (0, 0, 0), 0.4: (-d * 0.25, 0, 0), 0.7: (d, 0, 0), 0.9: (d * 0.9, 0, 0), 1.5: (0, 0, 0)}}
    b['serpent'] = {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 0.7: (-10, 0, 0), 1.5: (0, 0, 0)}}
    A['buffet'] = anim(1.5, False, b, SIDED)

    # chant du coq
    cles = {0: (0, 0, 0), 0.4: (-6, -2, 0), 0.8: (24, 1, 2), 1.7: (24, 1, 2), 2.2: (0, 0, 0)}
    co = {t: Corps(*v) for t, v in cles.items()}
    b = melange(corps_t(co), PT.pistes(sorted(co), co), tete_cles(C, {0: (0, 0, None, 0), 0.4: (-14, 8, f, 0), 0.8: (22, 10, -30, 0), 1.2: (24, 12, -24, 0), 1.7: (22, 10, -30, 0), 2.2: (0, 0, None, 0)}, f))
    for i in range(3):
        o = ((0, 0, 20), (0, 6, 14), (0, 6, 12))[i]
        o2 = (o[0], o[1], o[2] - (30, 14, 12)[i])
        b['aile%d' % (i + 1)] = {'rot': {0: PLI[i], 0.35: o, 0.5: o2, 0.65: o, 0.8: o2, 0.95: o, 1.7: o, 2.2: PLI[i]}}
    A['roar'] = anim(2.2, False, b, SIDED)
    A['flap'] = anim(1.0, False, tete_cles(C, {0: (-26, 26, None, 0), 0.4: (-46, 30, -20, 0), 1.0: (-26, 26, None, 0)}, f), SIDED)

    # mort : il bascule en avant, ailes etalees, et le serpent s'affaisse le dernier
    T = 1.8
    cles = {0: (0, 0, 0), 0.35: (12, 1, 2), 0.9: (-10, -16, -4), 1.2: (-4, -21, -4), T: (-4, -21, -4)}
    co = {t: Corps(*v) for t, v in cles.items()}
    L = PT.allonge('patte', co[T], 0.86, 1)
    b = melange(corps_t(co), PT.pistes(sorted(co), co, lambda n, s, t: (0, L * max(0, min(1, (t - 0.35) / 0.8)), 0)))
    for i, c in enumerate(C):
        v = (-m.by_name[c].rotation[0] + (-4 if i == 0 else 3 if i == nc - 1 else 0), 5, 0)
        b[c] = {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 1.25: v, T: v}}
    v = (-m.by_name['tete'].rotation[0], 8, 10)
    b['tete'] = {'rot': {0: (0, 0, 0), 0.4: (8, 0, 0), 1.3: v, T: v}}
    b['tete_machoire'] = {'rot': {0: (f, 0, 0), 0.5: (-28, 0, 0), 1.3: (0, 0, 0), T: (0, 0, 0)}}
    for i, q in enumerate(Q):
        v = (-repos[i] + (-3 if i == 0 else 0), 9, 0)
        b[q] = {'rot': {0: (0, 0, 0), 0.6: (4, 0, 0), 1.1: (-3, 0, 0), 1.6: v, T: v}}
    fin, haut = ((0, -10, -10), (0, -8, 6), (0, -14, 8)), ((0, 0, 40), (0, 0, 14), (0, 0, 14))
    for i in range(3):
        b['aile%d' % (i + 1)] = {'rot': {0: PLI[i], 0.45: haut[i], 1.3: fin[i], T: fin[i]}}
    A['death'] = anim(T, 'hold', b, SIDED)
    return A
