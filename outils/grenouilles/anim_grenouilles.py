"""Animations des hommes-grenouilles et de la libellule (conventions : outils/boss_squelettes/anims.py).

Les six rangs ont des jambes de longueurs differentes : chacun a son fichier.  Les jambes sont calculees : on donne le
bassin et la place des pieds, la cuisse, le genou et la cheville suivent (les pieds ne glissent pas et ne s'enfoncent pas).
"""
import itertools
import math
import chemins_grenouilles  # noqa: F401
from anims import anim, pose
import geo
from geo import rot_matrix, matmul
import homme_grenouille as HG

SIDED = ('bras', 'avbras', 'main', 'cuisse', 'tibia', 'pied', 'orteils', 'paupiere', 'aile_cape1', 'aile_cape2',
         'aile_av', 'aile_ar', 'patte1', 'patte2', 'patte3', 'griffe1', 'griffe2', 'griffe3', 'mandibule', 'antenne')
Z = (0, 0, 0)


def lire(cles, t):
    """Valeur d'une piste au temps t, avec le meme adoucissement que le jeu (easeInOutSine)."""
    if isinstance(cles, tuple):
        return cles
    ks = sorted(cles.items())
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, a), (t1, b) in zip(ks, ks[1:]):
        if t <= t1:
            f = (1 - math.cos(math.pi * (t - t0) / (t1 - t0))) / 2
            return tuple(x + (y - x) * f for x, y in zip(a, b))
    return ks[-1][1]


def tourne(v, a):
    """Tourne (y, z) de a degres autour de l'axe des x (un membre qui pend part vers l'avant)."""
    c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
    return v[0] * c - v[1] * s, v[0] * s + v[1] * c


def angle(a, b):
    return math.degrees(math.atan2(b[1] - a[1], b[0] - a[0]))


def ecart(a):
    return (a + 180) % 360 - 180


class Corps:
    """Les articulations d'un rang, et la resolution des jambes."""

    def __init__(self, rang):
        self.rang = rang
        m = self.modele = HG.build(rang)
        self.os = {b.name for b in m.bones}
        self.e = HG.RANGS[rang]['ech']
        self.bassin, self.han, self.gen, self.che, self.ori = (tuple(m.by_name[n].pivot[1:]) for n in ('bassin', 'cuisse_l', 'tibia_l', 'pied_l', 'orteils_l'))

    def plus_bas(self, A, t):
        """Point le plus bas du corps (sans les bras ni les jambes) dans une pose."""
        T = geo.bone_transforms(self.modele, pose(A, t))
        bas = 99
        for n in ('bassin', 'torse', 'tete', 'coquille'):
            for c in self.modele.by_name[n].cubes if n in self.os else ():
                M = geo.rot_matrix(*(c.rotation or (0, 0, 0)))          # un cube peut etre tourne autour de son propre pivot
                piv = c.pivot or (0, 0, 0)
                for f in itertools.product((0, 1), repeat=3):
                    v = geo.matvec(M, [c.origin[i] + c.size[i] * f[i] - piv[i] for i in range(3)])
                    bas = min(bas, T[n]([v[i] + piv[i] for i in range(3)])[1])
        return bas

    def jambe(self, bp, B, pied):
        """bp : deplacement du bassin (y, z) ; B : son angle ; pied : (dy, dz, angle du pied, angle des orteils)."""
        dy, dz, ap, ao = pied
        d = tourne((self.han[0] - self.bassin[0], self.han[1] - self.bassin[1]), B)
        h = (self.bassin[0] + bp[0] + d[0], self.bassin[1] + bp[1] + d[1])
        o = (self.ori[0] + dy, self.ori[1] + dz)
        v = tourne((self.che[0] - self.ori[0], self.che[1] - self.ori[1]), ap)
        c = (o[0] + v[0], o[1] + v[1])
        L1, L2 = math.dist(self.han, self.gen), math.dist(self.gen, self.che)
        D = min(max(math.dist(h, c), abs(L1 - L2) + 0.2), (L1 + L2) * 0.995)
        k = math.degrees(math.acos((L1 * L1 + D * D - L2 * L2) / (2 * L1 * D)))
        f = angle(h, c) + k                                           # le genou passe devant
        g = (h[0] + L1 * math.cos(math.radians(f)), h[1] + L1 * math.sin(math.radians(f)))
        cu = ecart(f - angle(self.han, self.gen))
        ti = ecart(angle(g, c) - angle(self.gen, self.che))
        return ecart(cu - B), ecart(ti - cu), ecart(ap - ti), ao - ap

    def anime(self, T, boucle, pistes, pieds=None, ecarte=None, pas=0.05):
        """pistes : comme anim() (pos en pixels de base, mis a l'echelle ici).  pieds : {'l': cles, 'r': cles} (dy, dz, pied, orteils)."""
        p = {}
        for n, c in pistes.items():
            c = dict(c)
            for q in ('pos', 'pos_r'):
                if q in c:
                    k = c[q] if isinstance(c[q], dict) else {0: c[q]}
                    c[q] = {t: tuple(x * self.e for x in v) for t, v in k.items()}
            p[n] = c
        b = p.get('bassin', {})
        n = max(2, int(round(T / pas)))
        temps = [round(T * i / n, 3) for i in range(n + 1)]
        jambes = {q: ({}, {}) for q in ('cuisse', 'tibia', 'pied', 'orteils')}
        for i, s in enumerate(('l', 'r')):
            cles = (pieds or {}).get(s, (0, 0, 0, 0))
            for t in temps:
                y, z = lire(b.get('pos', Z), t)[1:]
                dy, dz, ap, ao = lire(cles, t)
                an = self.jambe((y, z), lire(b.get('rot', Z), t)[0], (dy * self.e, dz * self.e, ap, ao))
                ry, rz = lire(ecarte, t) if ecarte else (0, 0)
                for q, x in zip(('cuisse', 'tibia', 'pied', 'orteils'), an):
                    jambes[q][i][t] = (x, ry, rz) if q == 'cuisse' else (x, 0, 0)
        for q, (g, d) in jambes.items():
            p[q] = {'rot': g, 'rot_r': d}
        A = anim(T, boucle, p, SIDED)
        for q in jambes:
            for s in ('_l', '_r'):
                for k in A['bones'][q + s]['rotation'].values():
                    k['easing'] = 'linear'
        if len(A['bones'].get('arme', {}).get('rotation', {})) > 8:
            for k in A['bones']['arme']['rotation'].values():
                k['easing'] = 'linear'
        A['bones'] = {k: v for k, v in A['bones'].items() if k in self.os}
        return A


def br(b, f, y=0, z=0):
    """Bras a l'angle b, avant-bras a l'angle f (dans le repere du torse)."""
    return (b, y, z), (f - b, 0, 0)


def bras(cles):
    """{t: (b, f, y, z)} -> pistes du bras et de l'avant-bras."""
    B, F = {}, {}
    for t, v in cles.items():
        B[t], F[t] = br(*v)
    return B, F


def deux(g, d):
    """Pistes bras/avant-bras pour la gauche et la droite."""
    (a, b), (c, e) = bras(g), bras(d)
    return {'bras': {'rot': a, 'rot_r': c}, 'avbras': {'rot': b, 'rot_r': e}}


def clin(*instants):
    """Les paupieres glissent devant les yeux."""
    g, d = {0: Z}, {0: Z}
    for t in instants:
        for dt, k in ((-0.08, 0), (0, 1), (0.06, 1), (0.16, 0)):
            g[round(t + dt, 2)] = (0.5 * k, 0, -1.7 * k)
            d[round(t + dt, 2)] = (-0.5 * k, 0, -1.7 * k)
    return {'pos': g, 'pos_r': d}


def arme(C, T, p, voulu):
    """L'arme garde l'orientation donnee dans le monde (0 = debout, -90 = pointe vers l'avant) quoi que fasse le bras."""
    n = max(2, int(round(T / 0.05)))
    r, av = {}, None
    for i in range(n + 1):
        t = round(T * i / n, 3)
        M = rot_matrix(0, 0, 0)
        for o in ('bassin', 'torse', 'bras', 'avbras'):
            c = p.get(o, {})
            v = lire(c.get('rot_r', c.get('rot', Z)), t)
            M = matmul(M, rot_matrix(*v) if o in ('bassin', 'torse') else rot_matrix(v[0], -v[1], -v[2]))
        R = matmul([list(x) for x in zip(*M)], rot_matrix(*lire(voulu, t)))
        e = [math.degrees(math.atan2(R[2][1], R[2][2])), math.degrees(math.asin(max(-1, min(1, -R[2][0])))), math.degrees(math.atan2(R[1][0], R[0][0]))]
        if av:                                                        # deux ecritures du meme angle : la plus proche de la precedente
            f = [e[0] + 180, 180 - e[1], e[2] + 180]
            e, f = ([x + 360 * round((y - x) / 360) for x, y in zip(k, av)] for k in (e, f))
            if sum(abs(x - y) for x, y in zip(f, av)) < sum(abs(x - y) for x, y in zip(e, av)):
                e = f
        r[t] = av = tuple(e)
    p['arme'] = {'rot': r}
    return p


# ====================================================================== hommes-grenouilles
def hommes(rang):
    C = Corps(rang)
    lourd = rang in ('rempart', 'chamane')
    A = {}
    # ---- repos : la gorge bat, un clin d'oeil, un coup d'oeil sec d'un cote puis de l'autre
    g = {0: Z, 0.35: (-10, 0, 0), 0.7: Z, 1.05: (-10, 0, 0), 1.4: Z, 1.75: (-10, 0, 0), 2.1: Z, 3.0: Z, 3.35: (-14, 0, 0), 3.7: Z, 4.4: Z}
    gp = {t: (0, v[0] * 0.05 * (1.6 if lourd else 1), v[0] * 0.05) for t, v in g.items()}
    T = 4.4
    p = {'bassin': {'pos': {0: Z, 2.2: (0, -0.55, 0), T: Z}, 'rot': {0: Z, 2.2: (-2, 0, 0), T: Z}},
         'torse': {'rot': {0: Z, 2.2: (3, 0, 0), T: Z}},
         'tete': {'rot': {0: Z, 1.2: Z, 1.3: (-3, 20, 4), 2.3: (-3, 20, 4), 2.42: (2, -18, -5), 3.4: (2, -18, -5), 3.55: Z, T: Z}},
         'gorge': {'rot': g, 'pos': gp}, 'paupiere': clin(1.3, 2.42, 3.9),
         'traine': {'rot': {0: Z, 1.1: (3, 4, 0), 3.3: (5, -4, 0), T: Z}}, 'corolle': {'rot': {0: Z, 2.2: (5, 0, 0), T: Z}},
         'coeur': {'pos': {0: Z, 0.3: (0, 0, -0.35), 0.6: Z, 1.6: Z, 1.9: (0, 0, -0.35), 2.2: Z, 3.2: Z, 3.5: (0, 0, -0.35), 3.8: Z, T: Z}},
         'foulard': {'rot': {0: Z, 1.1: (0, 10, 6), 3.3: (6, -8, -6), T: Z}}, 'foulard2': {'rot': {0: Z, 1.5: (8, -10, 0), 3.0: (0, 9, 6), T: Z}},
         'aile_cape1': {'rot': {0: Z, 0.1: (0, 4, 3), 0.2: Z, 0.3: (0, 4, 3), 0.4: Z, 2.6: Z, 2.7: (0, 5, 4), 2.8: Z, 2.9: (0, 5, 4), 3.0: Z, T: Z}},
         'coquille': {'rot': {0: Z, 2.2: (-1.5, 0, 0), T: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 2.2: (4, 3, 0, 2), T: (0, 0, 0, 0)}, {0: (0, 0, 0, 0), 2.2: (-3, -2, 0, 0), T: (0, 0, 0, 0)}))
    if rang == 'sauteur':                                             # il gobe une mouche
        p['machoire'] = {'rot': {0: Z, 3.44: Z, 3.5: (-24, 0, 0), 3.66: (-24, 0, 0), 3.74: Z, T: Z}}
        p['langue'] = {'pos': {0: Z, 3.5: Z, 3.56: (0, 0.6, -5.2), 3.6: (0, 0.6, -5.2), 3.68: Z, T: Z}}
    A['idle'] = C.anime(T, True, arme(C, T, p, {0: Z}), pas=0.2)

    # ---- marche : un pied apres l'autre, il se dandine
    def marche(T, pas, leve, bond, penche, roule, balance):
        def pied(dec):
            c = {}
            for i in range(9):                                        # 5/8 au sol, 3/8 en l'air
                u = (i / 8 + dec) % 1
                if u <= 0.625:
                    c[i] = (0, -pas / 2 + pas * u / 0.625, 0, 0) if u < 0.5 else (0.6, -pas / 2 + pas * u / 0.625, -26, 0)
                else:
                    f = (u - 0.625) / 0.375
                    c[i] = (leve * math.sin(math.pi * min(1, f + 0.12)), pas / 2 - pas * f, -34 * (1 - f) + 12 * f * (f < 0.99), -10 * (1 - f))
            return {round(T * i / 8, 3): v for i, v in c.items()}
        h, q = T / 2, T / 4
        p = {'bassin': {'pos': {0: (0, -bond, 0), q: (0, bond * 0.4, 0), h: (0, -bond, 0), h + q: (0, bond * 0.4, 0), T: (0, -bond, 0)},
                        'rot': {0: (-penche * 0.3, 7, 0), q: (-penche * 0.3, 0, roule), h: (-penche * 0.3, -7, 0), h + q: (-penche * 0.3, 0, -roule), T: (-penche * 0.3, 7, 0)}},
             'torse': {'rot': {0: (-penche * 0.7, -11, 0), q: (-penche * 0.7, 0, -roule * 0.7), h: (-penche * 0.7, 11, 0), h + q: (-penche * 0.7, 0, roule * 0.7), T: (-penche * 0.7, -11, 0)}},
             'tete': {'rot': {0: (penche * 0.8, 4, 0), q: (penche * 0.8 - 3, 0, -roule * 0.4), h: (penche * 0.8, -4, 0), h + q: (penche * 0.8 - 3, 0, roule * 0.4), T: (penche * 0.8, 4, 0)}},
             'gorge': {'rot': {0: Z, h: (-8, 0, 0), T: Z}}, 'traine': {'rot': {0: (8, 6, 0), h: (8, -6, 0), T: (8, 6, 0)}},
             'corolle': {'rot': {0: (2, 0, 1), q: (-1, 0, 0), h: (2, 0, -1), h + q: (-1, 0, 0), T: (2, 0, 1)}},
             'foulard': {'rot': {0: (4, 9, 0), h: (10, -9, 0), T: (4, 9, 0)}}, 'foulard2': {'rot': {0: (10, -9, 0), h: (3, 9, 0), T: (10, -9, 0)}},
             'aile_cape1': {'rot': {0: Z, q: (3, 4, 3), h: Z, h + q: (3, 4, 3), T: Z}}, 'coquille': {'rot': {0: (2, 0, 0), q: (-2, 0, 0), h: (2, 0, 0), h + q: (-2, 0, 0), T: (2, 0, 0)}}}
        p.update(deux({0: (-balance, -balance * 0.4, 0, 3), h: (balance, balance * 1.2, 0, 3), T: (-balance, -balance * 0.4, 0, 3)},
                      {0: (balance * 0.6 + 6, balance + 10, 0, 2), h: (-balance * 0.6 + 6, 10, 0, 2), T: (balance * 0.6 + 6, balance + 10, 0, 2)}))
        arme(C, T, p, {0: (-10, 0, 0), h: (4, 0, 0), T: (-10, 0, 0)})
        return C.anime(T, True, p, {'l': pied(0), 'r': pied(0.5)}, pas=T / 16)
    A['walk'] = marche(*{'sauteur': (0.9, 8, 3, 0.4, 6, 4, 10), 'lame': (0.85, 9, 2.6, 0.5, 14, 3, 12), 'chevalier': (1.0, 9, 3, 0.4, 3, 4, 9),
                         'rempart': (1.3, 7, 2.4, 0.5, 5, 7, 7), 'chamane': (1.15, 7, 2.4, 0.4, 7, 7, 7), 'reine': (1.15, 10, 2.6, 0.35, 0, 2.5, 6)}[rang])

    # ---- course : les legers bondissent a pieds joints, les lourds chargent, la reine court la tete haute
    def bonds(T, haut, long_, penche):
        """0 : tasse au sol ; 0,2 T : detente ; 0,55 T : sommet, jambes trainantes ; 0,85 T : pieds en avant ; T : reception."""
        t = [round(T * u, 3) for u in (0, 0.2, 0.42, 0.62, 0.84, 1)]
        by = [-2.6, 1.6, haut, haut * 0.92, 0.6, -2.6]
        bz = [0.8, -2.2, -1.6, 0, 1.2, 0.8]
        r = [-10, -26, -30, -14, 2, -10]
        pi = [(0, -1.5, 0, 0), (0.6, long_, -46, 0), (haut * 0.45, long_ * 1.8, -80, -46), (haut * 1.05, 1.0, -50, -24), (0.8, -4.2, 14, 8), (0, -1.5, 0, 0)]
        s = dict(zip(t, pi))
        p = {'bassin': {'pos': {a: (0, y, z) for a, y, z in zip(t, by, bz)}, 'rot': {a: (x, 0, 0) for a, x in zip(t, r)}},
             'torse': {'rot': {a: (x - penche, 0, 0) for a, x in zip(t, (-4, 4, 0, -4, -8, -4))}},
             'tete': {'rot': {a: (x + penche, 0, 0) for a, x in zip(t, (12, 20, 26, 16, 6, 12))}},
             'gorge': {'rot': {0: (-10, 0, 0), t[2]: (3, 0, 0), T: (-10, 0, 0)}},
             'foulard': {'rot': {0: (24, 4, 0), t[2]: (-10, -4, 0), t[4]: (30, 0, 0), T: (24, 4, 0)}}, 'foulard2': {'rot': {0: (18, -5, 0), t[2]: (-14, 5, 0), t[4]: (26, 0, 0), T: (18, -5, 0)}},
             'aile_cape1': {'rot': {0: Z, t[1]: (0, 26, 12), t[2]: (0, 44, 26), t[3]: (0, 40, 14), t[4]: (0, 14, 6), T: Z}},
             'aile_cape2': {'rot': {0: Z, t[1]: (0, 20, 8), t[2]: (0, 34, 20), t[3]: (0, 30, 8), t[4]: (0, 10, 4), T: Z}}}
        p.update(deux({0: (18, 40, 0, 6), t[1]: (-34, -20, 0, 12), t[2]: (-44, -30, 0, 20), t[4]: (30, 50, 0, 10), T: (18, 40, 0, 6)},
                      {0: (14, 30, 0, 4), t[1]: (-22, -4, 0, 8), t[2]: (-26, -8, 0, 12), t[4]: (22, 34, 0, 6), T: (14, 30, 0, 4)}))
        if rang != 'lame':
            arme(C, T, p, {0: (-58, 0, 0), t[2]: (-74, 0, 0), T: (-58, 0, 0)})
        return C.anime(T, True, p, {'l': s, 'r': {a: (v[0], v[1] + 0.8, v[2], v[3]) for a, v in s.items()}}, pas=T / 16)
    if rang in ('sauteur', 'lame', 'chevalier'):
        A['run'] = bonds(*{'sauteur': (0.66, 8.5, 9, 8), 'lame': (0.58, 6.5, 9, 16), 'chevalier': (0.7, 7, 9, 6)}[rang])
    else:
        A['run'] = marche(*{'rempart': (0.78, 10, 4, 1.1, 20, 6, 16), 'chamane': (0.7, 9, 3.6, 0.9, 16, 7, 14), 'reine': (0.66, 14, 4.4, 0.8, 9, 3, 14)}[rang])

    # ---- grand saut (en l'air) : jambes tendues derriere, bras plaques
    p = {'bassin': {'rot': {0: (-34, 0, 0), 0.4: (-30, 0, 0), 0.8: (-34, 0, 0)}}, 'torse': {'rot': {0: (4, 0, 0)}}, 'tete': {'rot': {0: (26, 0, 0), 0.4: (23, 0, 0), 0.8: (26, 0, 0)}},
         'gorge': {'rot': {0: (4, 0, 0)}}, 'foulard': {'rot': {0: (-20, 8, 0), 0.4: (-12, -8, 0), 0.8: (-20, 8, 0)}}, 'foulard2': {'rot': {0: (-12, -8, 0), 0.4: (-22, 8, 0), 0.8: (-12, -8, 0)}},
         'aile_cape1': {'rot': {0: (0, 50, 26), 0.1: (0, 50, 6), 0.2: (0, 50, 26), 0.3: (0, 50, 6), 0.4: (0, 50, 26), 0.5: (0, 50, 6), 0.6: (0, 50, 26), 0.7: (0, 50, 6), 0.8: (0, 50, 26)}},
         'aile_cape2': {'rot': {0: (0, 38, 4), 0.1: (0, 38, 20), 0.2: (0, 38, 4), 0.3: (0, 38, 20), 0.4: (0, 38, 4), 0.5: (0, 38, 20), 0.6: (0, 38, 4), 0.7: (0, 38, 20), 0.8: (0, 38, 4)}},
         'traine': {'rot': {0: (24, 0, 0)}}}
    p.update(deux({0: (-40, -20, 0, 26), 0.4: (-46, -26, 0, 22), 0.8: (-40, -20, 0, 26)}, {0: (-20, 0, 0, 12), 0.4: (-24, -4, 0, 14), 0.8: (-20, 0, 0, 12)}))
    if rang != 'lame':
        arme(C, 0.8, p, {0: (-70, 0, 0)})
    v = (-1.5, 19, -76, -50)
    A['saut'] = C.anime(0.8, True, p, {'l': {0: v, 0.4: (-0.5, 18, -80, -56), 0.8: v}, 'r': {0: (1.5, 16.5, -80, -54), 0.4: (0.5, 17.5, -76, -50), 0.8: (1.5, 16.5, -80, -54)}}, pas=0.1)

    # ---- nage : a plat ventre, la brasse des grenouilles (les deux jambes poussent, puis glissent)
    T = 1.0
    c = {0: (-66, 0, 0), 0.5: (-62, 0, 0), T: (-66, 0, 0)}
    p = {'bassin': {'rot': c, 'pos': {0: (0, 1, -1), 0.35: (0, 1.4, -2.4), T: (0, 1, -1)}}, 'torse': {'rot': {0: (-4, 0, 0), 0.4: (2, 0, 0), T: (-4, 0, 0)}},
         'tete': {'rot': {0: (50, 0, 0), 0.4: (44, 0, 0), T: (50, 0, 0)}}, 'foulard': {'rot': {0: (-30, 8, 0), 0.5: (-24, -8, 0), T: (-30, 8, 0)}},
         'foulard2': {'rot': {0: (-24, -8, 0), 0.5: (-30, 8, 0), T: (-24, -8, 0)}}, 'traine': {'rot': {0: (20, 0, 0), 0.5: (26, 0, 0), T: (20, 0, 0)}}}
    p.update(deux({0: (110, 130, 0, 6), 0.3: (40, 60, 0, 50), 0.5: (0, 10, 0, 16), T: (110, 130, 0, 6)}, {0: (40, 60, 0, 10), 0.35: (10, 26, 0, 24), T: (40, 60, 0, 10)}))
    if rang != 'lame':
        arme(C, T, p, {0: (-84, 0, 0)})
    h = C.bassin[0] / C.e
    tend, plie = (h - 3.2, 23, -88, -70), (h - 5.2, 5.0, -30, -10)
    A['nage'] = C.anime(T, True, p, {s: {0: plie, 0.12: plie, 0.34: tend, 0.72: tend, T: plie} for s in 'lr'},
                        ecarte={0: (-20, 34), 0.22: (-20, 30), 0.4: (0, 4), 0.72: (0, 4), T: (-20, 34)})

    # ---- en selle : cuisses ouvertes sur les flancs
    a2 = anim(2.0, True, {
        'bassin': {'pos': {0: Z, 1.0: (0, -0.3, 0), 2.0: Z}}, 'torse': {'rot': {0: (-7, 0, 0), 1.0: (-9, 0, 0), 2.0: (-7, 0, 0)}},
        'tete': {'rot': {0: (6, 0, 0), 0.7: (6, 12, 0), 1.4: (6, -10, 0), 2.0: (6, 0, 0)}}, 'gorge': {'rot': {0: Z, 0.4: (-10, 0, 0), 0.8: Z, 1.2: (-10, 0, 0), 1.6: Z, 2.0: Z}},
        'cuisse': {'rot': {0: (0, -34, 14)}}, 'bras': {'rot': {0: (26, 0, 4)}, 'rot_r': {0: (4, 0, 6), 1.0: (8, 0, 6), 2.0: (4, 0, 6)}},
        'arme': {'rot': {0: Z if rang == 'lame' else (-30, 0, 0)}}, 'foulard': {'rot': {0: (-8, 8, 0), 1.0: (4, -8, 0), 2.0: (-8, 8, 0)}},
        'foulard2': {'rot': {0: (4, -8, 0), 1.0: (-8, 8, 0), 2.0: (4, -8, 0)}},
        'aile_cape1': {'rot': {0: (0, 0, 6)}}, 'corolle': {'rot': {0: Z, 1.0: (5, 0, 0), 2.0: Z}}, 'traine': {'rot': {0: (34, 0, 0)}}}, SIDED)
    a2['bones'] = {k: v for k, v in a2['bones'].items() if k in C.os}
    A['monte'] = a2

    # ---- cri : le sac vocal enfle, puis la gueule s'ouvre vers le ciel
    p = {'bassin': {'pos': {0: Z, 0.45: (0, -2.4, 0.6), 0.65: (0, 0.8, 0), 1.2: (0, 0.6, 0), 1.6: Z}, 'rot': {0: Z, 0.45: (-8, 0, 0), 0.65: (4, 0, 0), 1.2: (4, 0, 0), 1.6: Z}},
         'torse': {'rot': {0: Z, 0.45: (-6, 0, 0), 0.65: (12, 0, 0), 1.2: (12, 0, 0), 1.6: Z}},
         'tete': {'rot': {0: Z, 0.45: (4, 0, 0), 0.65: (22, 0, 0), 0.75: (20, 4, 0), 0.85: (22, -4, 0), 0.95: (20, 4, 0), 1.05: (22, -4, 0), 1.2: (22, 0, 0), 1.6: Z}},
         'machoire': {'rot': {0: Z, 0.48: Z, 0.62: (-34, 0, 0), 1.2: (-34, 0, 0), 1.45: Z}}, 'langue': {'rot': {0: Z, 0.62: (14, 0, 0), 1.2: (14, 0, 0), 1.45: Z}},
         'gorge': {'pos': {0: Z, 0.45: (0, -2.4, -2.6), 0.6: Z, 1.6: Z}, 'rot': {0: Z, 0.45: (-22, 0, 0), 0.6: Z, 1.6: Z}}, 'paupiere': clin(0.45),
         'corolle': {'rot': {0: Z, 0.45: (-14, 0, 0), 0.65: (16, 0, 0), 1.2: (12, 0, 0), 1.6: Z}}, 'aile_cape1': {'rot': {0: Z, 0.45: Z, 0.65: (0, 50, 30), 1.2: (0, 46, 24), 1.6: Z}},
         'aile_cape2': {'rot': {0: Z, 0.45: Z, 0.65: (0, 40, 14), 1.2: (0, 38, 10), 1.6: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 0.45: (-14, -6, 0, 8), 0.65: (10, 40, 0, 48), 1.2: (10, 40, 0, 44), 1.6: (0, 0, 0, 0)},
                  {0: (0, 0, 0, 0), 0.45: (-10, 0, 0, 4), 0.65: (60, 110, 0, 22), 1.2: (60, 110, 0, 22), 1.6: (0, 0, 0, 0)}))
    A['cri'] = C.anime(1.6, False, arme(C, 1.6, p, {0: Z, 0.65: (8, 0, 8), 1.2: (8, 0, 8), 1.6: Z}))

    # ---- mort : il bascule sur le dos, pattes en l'air, une derniere detente
    k = C.bassin[0] / C.e
    p = {'bassin': {'pos': {0: Z, 0.35: (0, -2.0, 1.5), 0.9: (0, -k + (6.6 if rang == 'rempart' else 4.0), 2), 1.3: (0, -k + (6.6 if rang == 'rempart' else 4.0), 2)},
                    'rot': {0: Z, 0.35: (14, 0, 0), 0.9: (84, 0, 4), 1.0: (80, 0, 4), 1.1: (84, 0, 4), 1.3: (84, 0, 4)}},
         'torse': {'rot': {0: Z, 0.35: (10, 0, 0), 0.9: (2, 0, 0)}}, 'tete': {'rot': {0: Z, 0.35: (-20, 0, 0), 0.9: (6, 14, 8), 1.3: (6, 14, 8)}},
         'machoire': {'rot': {0: Z, 0.3: (-28, 0, 0), 1.3: (-20, 0, 0)}}, 'langue': {'pos': {0: Z, 0.9: Z, 1.1: (1, -0.6, -4)}, 'rot': {0: Z, 1.1: (-16, 20, 0)}},
         'corolle': {'rot': {0: Z, 0.9: (-66, 0, 0), 1.3: (-70, 0, 0)}}, 'traine': {'rot': {0: Z, 0.9: (44, 0, 0)}}, 'foulard': {'rot': {0: Z, 0.9: (-60, 20, 0)}},
         'foulard2': {'rot': {0: Z, 0.9: (-60, -20, 0)}}, 'aile_cape1': {'rot': {0: Z, 0.9: (48, 0, 0)}}, 'aile_cape2': {'rot': {0: Z, 0.9: (48, 0, 0)}},
         'paupiere': {'pos': {0: Z, 0.9: Z, 1.1: (0.5, 0, -1.7)}, 'pos_r': {0: Z, 0.9: Z, 1.1: (-0.5, 0, -1.7)}}}
    p.update(deux({0: (0, 0, 0, 0), 0.35: (60, 80, 0, 30), 0.9: (70, 60, 0, 60), 1.3: (76, 66, 0, 64)}, {0: (0, 0, 0, 0), 0.35: (40, 60, 0, 30), 0.9: (30, 40, 0, 70), 1.3: (30, 40, 0, 74)}))
    pattes = {'l': {0: (0, 0, 0, 0), 0.35: (0, 0, 0, 0), 0.9: (7, -6, 40, 20), 1.05: (9, -10, 60, 40), 1.3: (7, -7, 50, 30)},
              'r': {0: (0, 0, 0, 0), 0.35: (0, 0, 0, 0), 0.9: (5, -5, 40, 20), 1.0: (9, -9, 60, 40), 1.3: (6, -6, 50, 30)}}
    pos = p['bassin']['pos']
    for _ in range(2):                                                # couche pile sur son dos (ou sur sa coquille)
        A['death'] = C.anime(1.3, 'hold', p, pattes)
        bas = C.plus_bas(A['death'], 1.3)
        pos[0.9] = pos[1.3] = (0, pos[1.3][1] - bas / C.e, 2)
    pattes = {s: {t: (v[0] + pos[1.3][1] + k - 4 if t > 0.5 else v[0],) + v[1:] for t, v in c.items()} for s, c in pattes.items()}
    A['death'] = C.anime(1.3, 'hold', p, pattes)
    GESTES[rang](C, A)
    # le haut du corps seul : le meme geste en marchant ou en selle, sans arreter les jambes
    bas = ('root', 'bassin', 'cuisse', 'tibia', 'pied', 'orteils')
    for n in [n for n in A if n in ('attack', 'attack2', 'tir', 'sort', 'bloque', 'cri')]:
        A[n + '_haut'] = dict(A[n], bones={k: v for k, v in A[n]['bones'].items() if k.split('_')[0] not in bas})
    return A


# ====================================================================== gestes de chaque rang
def estoc(C, T, arriere, avant, fente, haut=0):
    """Coup de pointe : le bras recule, le corps se fend, la pointe part."""
    a, b, c = T * 0.34, T * 0.5, T * 0.64
    p = {'bassin': {'pos': {0: Z, a: (0, -1.2, 1.8), b: (0, -2.2, -fente), c: (0, -2.2, -fente), T: Z}, 'rot': {0: Z, a: (4, 14, 0), b: (-8, -12, 0), c: (-8, -12, 0), T: Z}},
         'torse': {'rot': {0: Z, a: (4, 26, 0), b: (-12, -28, 0), c: (-12, -28, 0), T: Z}}, 'tete': {'rot': {0: Z, a: (-4, -32, 0), b: (14, 34, 0), c: (14, 34, 0), T: Z}},
         'machoire': {'rot': {0: Z, a: Z, b: (-20, 0, 0), c: (-20, 0, 0), T: Z}}, 'aile_cape1': {'rot': {0: Z, b: (0, 26, 12), T: Z}}}
    p.update(deux({0: (0, 0, 0, 0), a: (26, 44, 0, 8), b: (-26, -6, 0, 18), c: (-26, -6, 0, 18), T: (0, 0, 0, 0)},
                  {0: (0, 0, 0, 0), a: (-44, 30, 0, 8), b: (72 + haut, 26 + haut, 0, -4), c: (72 + haut, 26 + haut, 0, -4), T: (0, 0, 0, 0)}))
    arme(C, T, p, {0: Z, a: (-86 + haut, -8, 0), b: (-88 + haut, 12, 0), c: (-88 + haut, 12, 0), T: Z})
    return C.anime(T, False, p, {'l': {0: (0, 0, 0, 0), a: (1.4, -1, 8, 0), b: (0, -fente * 1.3, 0, 0), c: (0, -fente * 1.3, 0, 0), T: (0, 0, 0, 0)},
                                 'r': {0: (0, 0, 0, 0), a: (0, 0, 0, 0), b: (0.5, 0, -24, 0), c: (0.5, 0, -24, 0), T: (0, 0, 0, 0)}})


def esquive(C):
    """Parade commune : il se tasse derriere son bras gauche."""
    p = {'bassin': {'pos': {0: Z, 0.12: (0, -2.6, 1), 0.5: (0, -2.6, 1), 0.7: Z}, 'rot': {0: Z, 0.12: (-4, -14, 0), 0.5: (-4, -14, 0), 0.7: Z}},
         'torse': {'rot': {0: Z, 0.12: (-8, -18, 0), 0.5: (-8, -18, 0), 0.7: Z}}, 'tete': {'rot': {0: Z, 0.12: (4, 28, 0), 0.5: (4, 28, 0), 0.7: Z}}, 'paupiere': clin(0.14)}
    p.update(deux({0: (0, 0, 0, 0), 0.12: (52, 76, 0, -26), 0.18: (46, 70, 0, -26), 0.5: (50, 74, 0, -26), 0.7: (0, 0, 0, 0)}, {0: (0, 0, 0, 0), 0.12: (-20, 10, 0, 6), 0.5: (-20, 10, 0, 6), 0.7: (0, 0, 0, 0)}))
    return C.anime(0.7, False, arme(C, 0.7, p, {0: Z, 0.12: (-20, 0, 0), 0.5: (-20, 0, 0), 0.7: Z}))


def g_sauteur(C, A):
    A['attack'] = estoc(C, 0.6, 0, 0, 3.0)
    A['bloque'] = esquive(C)
    # le harpon part ; la main tire sur la corde et il revient
    T = 1.3
    p = {'bassin': {'pos': {0: Z, 0.4: (0, -1.8, 2.2), 0.52: (0, -0.8, -2.4), 0.7: (0, -1.2, -1.6), 0.95: (0, -2.6, 1.6), T: Z}, 'rot': {0: Z, 0.4: (8, 16, 0), 0.52: (-10, -14, 0), 0.7: (-8, -8, 0), 0.95: (8, 0, 0), T: Z}},
         'torse': {'rot': {0: Z, 0.4: (12, 30, 0), 0.52: (-20, -30, 0), 0.7: (-14, -18, 0), 0.95: (10, 14, 0), T: Z}}, 'tete': {'rot': {0: Z, 0.4: (-14, -38, 0), 0.52: (20, 38, 0), 0.7: (14, 22, 0), 0.95: (-8, -12, 0), T: Z}},
         'machoire': {'rot': {0: Z, 0.45: Z, 0.52: (-26, 0, 0), 0.8: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 0.4: (74, 60, 0, 10), 0.52: (-10, 10, 0, 14), 0.75: (60, 60, 0, -14), 0.95: (-6, 40, 0, 6), T: (0, 0, 0, 0)},
                  {0: (0, 0, 0, 0), 0.4: (120, 200, 0, 22), 0.52: (74, 34, 0, -4), 0.75: (66, 40, 0, -10), 0.95: (-20, 50, 0, 6), T: (0, 0, 0, 0)}))
    arme(C, T, p, {0: Z, 0.4: (-84, 0, 0), 0.52: (-92, 0, 0), 0.9: (-80, 0, 0), T: Z})
    A['tir'] = C.anime(T, False, p, {'l': {0: (0, 0, 0, 0), 0.4: (2.4, -2, 10, 0), 0.52: (0, -4, 0, 0), 0.7: (0, -4, 0, 0), T: (0, 0, 0, 0)},
                                     'r': {0: (0, 0, 0, 0), 0.4: (0, 0, 0, 0), 0.52: (0.5, 0, -26, 0), 0.7: (0.5, 0, -26, 0), 0.95: (0, 0, 0, 0)}})
    A['tir']['bones']['arme']['scale'] = {'%.2f' % t: {'vector': [x] * 3, 'easing': 'linear'} for t, x in ((0, 1), (0.52, 1), (0.53, 0), (0.98, 0), (1.06, 1))}


def g_lame(C, A):
    # deux serpes : la droite fauche, la gauche suit
    def pas(T, vrille):
        p = {'bassin': {'pos': {0: Z, 0.12: (0, -2.4, 1), 0.26: (0, -1.4, -3), 0.42: (0, -1.8, -4), T: Z}, 'rot': {0: Z, 0.12: (-6, 20, 0), 0.26: (-10, -22, 0), 0.42: (-10, 22, 0), T: Z}},
             'torse': {'rot': {0: Z, 0.12: (-4, 34, 0), 0.26: (-20, -36, 0), 0.42: (-18, 34, 0), T: Z}}, 'tete': {'rot': {0: Z, 0.12: (8, -46, 0), 0.26: (24, 48, 0), 0.42: (22, -46, 0), T: Z}},
             'machoire': {'rot': {0: Z, 0.2: (-20, 0, 0), 0.45: (-20, 0, 0), T: Z}}, 'foulard': {'rot': {0: Z, 0.26: (-10, 34, 0), 0.42: (-10, -34, 0), T: Z}}, 'foulard2': {'rot': {0: Z, 0.3: (-16, 40, 0), 0.46: (-10, -40, 0), T: Z}}}
        p.update(deux({0: (0, 0, 0, 0), 0.12: (20, 40, 0, 30), 0.26: (90, 120, 0, 46), 0.42: (62, 40, 0, -34), 0.5: (40, 30, 0, -30), T: (0, 0, 0, 0)},
                      {0: (0, 0, 0, 0), 0.12: (94, 124, 0, 46), 0.26: (62, 40, 0, -34), 0.42: (10, 30, 0, -10), T: (0, 0, 0, 0)}))
        p['arme'] = {'rot': {0: Z, 0.12: (20, 0, 0), 0.26: (-46, 0, 0), 0.42: (-30, 0, 0), T: Z}}
        p['arme_g'] = {'rot': {0: Z, 0.26: (20, 0, 0), 0.42: (-46, 0, 0), T: Z}}
        if vrille:                                                    # tour complet sur lui-meme
            p['root'] = {'rot': {0: Z, 0.1: (0, 20, 0), 0.5: (0, -360, 0), T: (0, -360, 0)}}
            for q in ('bassin', 'torse', 'tete'):
                p[q]['rot'] = {t: (v[0], v[1] * 0.25, 0) for t, v in p[q]['rot'].items()}
            p.update(deux({0: (0, 0, 0, 0), 0.14: (50, 70, 0, 70), 0.5: (50, 70, 0, 74), T: (0, 0, 0, 0)}, {0: (0, 0, 0, 0), 0.14: (50, 70, 0, 70), 0.5: (50, 70, 0, 74), T: (0, 0, 0, 0)}))
            p['arme'] = p['arme_g'] = {'rot': {0: Z, 0.14: (-60, 0, 0), 0.5: (-60, 0, 0), T: Z}}
        f = {0: (0, 0, 0, 0), 0.12: (0, 0, 0, 0), 0.24: (0, -4, 0, 0), 0.5: (0, -4, 0, 0), T: (0, 0, 0, 0)}
        return C.anime(T, False, p, None if vrille else {'l': f, 'r': {0: (0, 0, 0, 0), 0.26: (0.6, 0.5, -28, 0), 0.5: (0.6, 0.5, -28, 0), T: (0, 0, 0, 0)}})
    A['attack'] = pas(0.7, False)
    A['attack2'] = pas(0.7, True)
    p = {'bassin': {'pos': {0: Z, 0.12: (0, -2.6, 1.4), 0.4: (0, -2.6, 1.4), 0.6: Z}}, 'torse': {'rot': {0: Z, 0.12: (-10, 0, 0), 0.4: (-10, 0, 0), 0.6: Z}}, 'tete': {'rot': {0: Z, 0.12: (10, 0, 0), 0.4: (10, 0, 0), 0.6: Z}}}
    k = {0: (0, 0, 0, 0), 0.12: (66, 96, 0, -30), 0.4: (66, 96, 0, -30), 0.6: (0, 0, 0, 0)}
    p.update(deux(k, k))
    A['bloque'] = C.anime(0.6, False, p)


def g_chevalier(C, A):
    A['attack'] = estoc(C, 0.7, 0, 0, 4.4)
    A['bloque'] = esquive(C)
    # en selle : la lance pique vers le bas
    p = {'torse': {'rot': {0: (-7, 0, 0), 0.24: (4, 26, 0), 0.38: (-30, -26, 0), 0.48: (-30, -26, 0), 0.7: (-7, 0, 0)}}, 'tete': {'rot': {0: (6, 0, 0), 0.24: (0, -26, 0), 0.38: (26, 26, 0), 0.7: (6, 0, 0)}}}
    p.update(deux({0: (26, 26, 0, 4)}, {0: (4, 4, 0, 6), 0.24: (-30, 40, 0, 12), 0.38: (76, 30, 0, 4), 0.48: (76, 30, 0, 4), 0.7: (4, 4, 0, 6)}))
    arme(C, 0.7, p, {0: (-30, 0, 0), 0.24: (-96, 0, 0), 0.38: (-112, 6, 0), 0.48: (-112, 6, 0), 0.7: (-30, 0, 0)})
    s = anim(0.7, False, p, SIDED)
    s['bones'] = {k: v for k, v in s['bones'].items() if k in C.os}
    A['attack_selle'] = s


def g_rempart(C, A):
    # l'ancre monte tres haut puis fend le sol
    T = 1.1
    p = {'bassin': {'pos': {0: Z, 0.42: (0, 1.0, 1.6), 0.56: (0, -3.4, -2.6), 0.8: (0, -3.4, -2.6), T: Z}, 'rot': {0: Z, 0.42: (8, 8, 0), 0.56: (-14, -8, 0), 0.8: (-14, -8, 0), T: Z}},
         'torse': {'rot': {0: Z, 0.42: (14, 18, 0), 0.56: (-28, -16, 0), 0.8: (-26, -16, 0), T: Z}}, 'tete': {'rot': {0: Z, 0.42: (-12, -22, 0), 0.56: (30, 20, 0), 0.8: (28, 20, 0), T: Z}},
         'machoire': {'rot': {0: Z, 0.42: (-10, 0, 0), 0.56: (-32, 0, 0), 0.85: Z}}, 'gorge': {'rot': {0: Z, 0.42: (-16, 0, 0), 0.56: (4, 0, 0), T: Z}}, 'coquille': {'rot': {0: Z, 0.56: (-4, 0, 0), 0.64: (5, 0, 0), 0.8: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 0.42: (30, 50, 0, 20), 0.56: (-20, 0, 0, 24), 0.8: (-20, 0, 0, 24), T: (0, 0, 0, 0)},
                  {0: (0, 0, 0, 0), 0.42: (140, 210, 0, 16), 0.56: (70, 50, 0, -8), 0.8: (66, 46, 0, -8), T: (0, 0, 0, 0)}))
    arme(C, T, p, {0: Z, 0.42: (40, 0, 0), 0.56: (-104, 0, 0), 0.8: (-104, 0, 0), T: Z})
    A['attack'] = C.anime(T, False, p, {'l': {0: (0, 0, 0, 0), 0.36: (2.0, -1, 8, 0), 0.54: (0, -3.4, 0, 0), 0.85: (0, -3.4, 0, 0), T: (0, 0, 0, 0)}, 'r': (0, 0, 0, 0)})
    # coup de bouclier
    T = 0.8
    p = {'bassin': {'pos': {0: Z, 0.24: (0, -2, 1.6), 0.38: (0, -1.6, -3.4), 0.5: (0, -1.6, -3.4), T: Z}, 'rot': {0: Z, 0.24: (0, -16, 0), 0.38: (-10, 14, 0), 0.5: (-10, 14, 0), T: Z}},
         'torse': {'rot': {0: Z, 0.24: (2, -26, 0), 0.38: (-14, 26, 0), 0.5: (-14, 26, 0), T: Z}}, 'tete': {'rot': {0: Z, 0.24: (0, 36, 0), 0.38: (16, -34, 0), 0.5: (16, -34, 0), T: Z}}, 'machoire': {'rot': {0: Z, 0.38: (-24, 0, 0), T: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 0.24: (10, 60, 0, 0), 0.38: (74, 50, 0, -10), 0.5: (74, 50, 0, -10), T: (0, 0, 0, 0)}, {0: (0, 0, 0, 0), 0.24: (10, 20, 0, 8), 0.38: (-26, 0, 0, 14), T: (0, 0, 0, 0)}))
    A['attack2'] = C.anime(T, False, arme(C, T, p, {0: Z, 0.38: (-10, 0, 0), T: Z}), {'l': {0: (0, 0, 0, 0), 0.38: (0, -4.4, 0, 0), 0.5: (0, -4.4, 0, 0), T: (0, 0, 0, 0)}, 'r': (0, 0, 0, 0)})
    A['bloque'] = esquive(C)


def magie(C, T, monte, lache):
    """Le baton se leve, tremble, puis s'abaisse vers la cible."""
    p = {'bassin': {'pos': {0: Z, monte: (0, 0.8, 0.8), lache - 0.1: (0, 0.8, 0.8), lache: (0, -2.2, -1.4), T: Z}, 'rot': {0: Z, monte: (6, 0, 0), lache - 0.1: (6, 0, 0), lache: (-8, 0, 0), T: Z}},
         'torse': {'rot': {0: Z, monte: (12, 10, 0), lache - 0.1: (12, 10, 0), lache: (-18, -14, 0), T: Z}}, 'tete': {'rot': {0: Z, monte: (10, -8, 0), lache - 0.1: (10, -8, 0), lache: (18, 12, 0), T: Z}},
         'gorge': {'rot': {0: Z, monte: (-22, 0, 0), lache - 0.1: (-24, 0, 0), lache: (4, 0, 0), T: Z}, 'pos': {0: Z, monte: (0, -1.8, -2.0), lache - 0.1: (0, -2.2, -2.4), lache: Z, T: Z}},
         'machoire': {'rot': {0: Z, lache - 0.12: Z, lache: (-30, 0, 0), lache + 0.25: (-26, 0, 0), T: Z}}, 'paupiere': {'pos': {0: Z, monte: (0.5, 0, -1.7), lache - 0.1: (0.5, 0, -1.7), lache: Z}, 'pos_r': {0: Z, monte: (-0.5, 0, -1.7), lache - 0.1: (-0.5, 0, -1.7), lache: Z}},
         'corolle': {'rot': {0: Z, monte: (-12, 0, 0), lache: (18, 0, 0), T: Z}}, 'traine': {'rot': {0: Z, monte: (-6, 0, 0), lache: (14, 0, 0), T: Z}}}
    p.update(deux({0: (0, 0, 0, 0), monte: (60, 100, 0, 34), lache - 0.1: (64, 104, 0, 34), lache: (60, 44, 0, 4), T: (0, 0, 0, 0)},
                  {0: (0, 0, 0, 0), monte: (124, 150, 0, 18), lache - 0.1: (128, 154, 0, 18), lache: (70, 40, 0, -6), T: (0, 0, 0, 0)}))
    n = max(1, int((lache - 0.1 - monte) / 0.1))
    v = {0: Z, monte: Z, lache: (-52, 0, 0), lache + 0.25: (-50, 0, 0), T: Z}
    for i in range(1, n):
        v[round(monte + (lache - 0.1 - monte) * i / n, 3)] = (3 if i % 2 else -3, 0, 3 if i % 2 else -3)
    return C.anime(T, False, arme(C, T, p, v))


def g_chamane(C, A):
    A['sort'] = magie(C, 1.4, 0.35, 0.8)
    A['attack'] = magie(C, 0.8, 0.25, 0.42)
    A['bloque'] = esquive(C)


def g_reine(C, A):
    A['attack'] = estoc(C, 0.8, 0, 0, 5.0)
    # moulinet du trident
    T = 0.9
    p = {'bassin': {'pos': {0: Z, 0.3: (0, -1.4, 1), 0.5: (0, -2, -2.4), T: Z}, 'rot': {0: Z, 0.3: (0, 24, 0), 0.5: (-6, -26, 0), T: Z}}, 'torse': {'rot': {0: Z, 0.3: (4, 44, 0), 0.5: (-10, -46, 0), 0.62: (-8, -48, 0), T: Z}},
         'tete': {'rot': {0: Z, 0.3: (0, -60, 0), 0.5: (12, 60, 0), 0.62: (10, 60, 0), T: Z}}, 'corolle': {'rot': {0: Z, 0.3: (6, 0, 0), 0.5: (-8, 0, 0), T: Z}}, 'traine': {'rot': {0: Z, 0.3: (6, -20, 0), 0.55: (10, 30, 0), T: Z}}}
    p.update(deux({0: (0, 0, 0, 0), 0.3: (40, 60, 0, -10), 0.5: (-20, 10, 0, 40), T: (0, 0, 0, 0)}, {0: (0, 0, 0, 0), 0.3: (56, 60, 0, 60), 0.5: (62, 50, 0, -30), 0.62: (60, 48, 0, -34), T: (0, 0, 0, 0)}))
    A['attack2'] = C.anime(T, False, arme(C, T, p, {0: Z, 0.3: (-84, 0, 0), 0.5: (-88, 0, 0), 0.62: (-86, 0, 0), T: Z}))
    A['sort'] = magie(C, 1.6, 0.4, 1.0)
    A['bloque'] = esquive(C)


GESTES = dict(sauteur=g_sauteur, lame=g_lame, chevalier=g_chevalier, rempart=g_rempart, chamane=g_chamane, reine=g_reine)


# ====================================================================== libellule
def libellule(K):
    A = {}

    def ailes(T, n, haut, bas, avant=0):
        """n battements ; les deux paires battent en opposition."""
        f, r = {}, {}
        for i in range(2 * n + 1):
            t = round(T * i / (2 * n), 3)
            f[t] = (0, avant, haut if i % 2 == 0 else -bas)
            r[t] = (0, -avant * 0.4, -bas * 0.8 if i % 2 == 0 else haut * 0.8)
        return {'aile_av': {'rot': f}, 'aile_ar': {'rot': r}}

    def queue(T, base, amp):
        c = {}
        for i in range(1, 6):
            d = (i - 1) * 0.12
            c['abdo%d' % i] = {'rot': {round(T * u, 3): (base * (1 if i < 3 else 0.6) + amp * math.sin(2 * math.pi * (u - d)), 0.8 * amp * math.sin(2 * math.pi * (u - d) + 1), 0) for u in (0, 0.25, 0.5, 0.75, 1)}}
        return c

    def tete(T, tangage, amp=10):
        return {'tete': {'rot': {0: (tangage, 0, 0), T * 0.3: (tangage, amp, 6), T * 0.5: (tangage, amp, 6), T * 0.62: (tangage - 3, -amp, -7), T * 0.85: (tangage - 3, -amp, -7), T: (tangage, 0, 0)}},
                'antenne': {'rot': {0: Z, T * 0.25: (8, 6, 4), T * 0.5: (-6, 0, -4), T * 0.75: (6, -6, 4), T: Z}},
                'mandibule': {'rot': {0: Z, T * 0.4: Z, T * 0.45: (0, -14, 0), T * 0.5: Z, T * 0.55: (0, -14, 0), T * 0.6: Z, T: Z}}}

    repli = {}                                                        # en vol, les pattes se serrent en panier sous le corps
    for i, x in ((1, 8), (2, 0), (3, -10)):
        repli['patte%d' % i] = {'rot': {0: (-14 + x, 0, 8)}}
        repli['griffe%d' % i] = {'rot': {0: (-62, 0, -24)}}
    # posee : ailes ouvertes qui fremissent de temps en temps
    p = {'corps': {'pos': {0: Z, 1.6: (0, -0.5, 0), 3.2: Z}}}
    p.update(tete(3.2, 0, 14))
    p.update(queue(3.2, 0, 3))
    f = {0: (0, 0, -4), 1.8: (0, 0, -6), 1.86: (0, 0, 5), 1.92: (0, 0, -7), 1.98: (0, 0, 5), 2.04: (0, 0, -7), 2.1: (0, 0, 5), 2.16: (0, 0, -5), 3.2: (0, 0, -4)}
    p['aile_av'] = {'rot': f}
    p['aile_ar'] = {'rot': {t: (0, 0, v[2] * 0.7) for t, v in f.items()}}
    A['idle'] = anim(3.2, True, p, SIDED)

    def marche(T, amp):
        """Trepied : trois pattes portent pendant que les trois autres avancent."""
        p = {'corps': {'pos': {0: Z, T / 4: (0, 0.5, 0), T / 2: Z, 3 * T / 4: (0, 0.5, 0), T: Z}, 'rot': {0: (0, 0, 2), T / 2: (0, 0, -2), T: (0, 0, 2)}}}
        p.update(tete(T * 1.0, 0, 3))
        p.update(queue(T, 0, 3))
        p['aile_av'], p['aile_ar'] = {'rot': {0: (0, 0, -5)}}, {'rot': {0: (0, 0, -4)}}
        for i in (1, 2, 3):
            a = {0: (0, amp, 0), T / 2: (0, -amp, 0), 3 * T / 4: (0, 0, 14), T: (0, amp, 0)}
            b = {0: (0, -amp, 0), T / 4: (0, 0, 14), T / 2: (0, amp, 0), T: (0, -amp, 0)}
            g, d = (a, b) if i % 2 else (b, a)
            p['patte%d' % i] = {'rot': g, 'rot_r': d}
        return anim(T, True, p, SIDED)
    A['walk'] = marche(0.8, 12)
    A['run'] = marche(0.45, 17)

    def vol(T, n, tangage, base, monte, haut=22, bas=16, avant=0):
        p = {'corps': {'pos': {0: (0, -monte, 0), T / 2: (0, monte, 0), T: (0, -monte, 0)}, 'rot': {0: (tangage, 0, -1.5), T / 2: (tangage + 1.5, 0, 1.5), T: (tangage, 0, -1.5)}}}
        p.update(tete(T, -tangage * 0.7))
        p.update(queue(T, base, 3))
        p.update(ailes(T, n, haut, bas, avant))
        p.update(repli)
        return anim(T, True, p, SIDED)
    A['vol'] = vol(1.6, 13, 0, 2, 0.9)                                # sur place et croisiere
    A['saut'] = A['vol']
    A['sprint'] = vol(1.2, 12, -12, 3, 0.4, 26, 14, 10)               # pointe de vitesse : nez vers le bas, ailes vers l'arriere

    def battre(T, p):
        """Un geste : ses os seulement, les ailes continuent."""
        return anim(T, False, p, SIDED)
    A['attack'] = battre(0.6, {
        'tete': {'rot': {0: Z, 0.18: (16, 0, 0), 0.32: (-18, 0, 0), 0.6: Z}, 'pos': {0: Z, 0.18: (0, 0, 1), 0.32: (0, 0, -2.4), 0.6: Z}},
        'mandibule': {'rot': {0: Z, 0.18: (0, -40, 0), 0.32: (0, 14, 0), 0.4: (0, -8, 0), 0.48: (0, 12, 0), 0.6: Z}}, 'antenne': {'rot': {0: Z, 0.18: (30, 0, 0), 0.6: Z}}})
    # en vol : les pattes avant s'ouvrent, elle saisit et mord, l'abdomen se recourbe par-dessous
    A['pique'] = battre(0.8, {
        'corps': {'rot': {0: Z, 0.2: (14, 0, 0), 0.4: (-16, 0, 0), 0.8: Z}}, 'tete': {'rot': {0: Z, 0.2: (8, 0, 0), 0.4: (-10, 0, 0), 0.8: Z}}, 'mandibule': {'rot': {0: Z, 0.2: (0, -40, 0), 0.4: (0, 14, 0), 0.8: Z}},
        'patte1': {'rot': {0: repli['patte1']['rot'][0], 0.2: (40, 0, 20), 0.4: (10, 0, -10), 0.8: repli['patte1']['rot'][0]}}, 'griffe1': {'rot': {0: (-62, 0, -24), 0.2: (30, 0, 0), 0.4: (-50, 0, -20), 0.8: (-62, 0, -24)}},
        'patte2': {'rot': {0: repli['patte2']['rot'][0], 0.2: (24, 0, 20), 0.4: (0, 0, -6), 0.8: repli['patte2']['rot'][0]}}, 'griffe2': {'rot': {0: (-62, 0, -24), 0.2: (10, 0, 0), 0.4: (-50, 0, -20), 0.8: (-62, 0, -24)}},
        'abdo1': {'rot': {0: Z, 0.4: (16, 0, 0), 0.8: Z}}, 'abdo2': {'rot': {0: Z, 0.4: (18, 0, 0), 0.8: Z}}, 'abdo3': {'rot': {0: Z, 0.4: (18, 0, 0), 0.8: Z}}, 'abdo4': {'rot': {0: Z, 0.4: (16, 0, 0), 0.8: Z}}})
    A['cri'] = battre(1.0, {
        'tete': {'rot': {0: Z, 0.2: (14, 0, 0), 0.35: (14, 8, 10), 0.5: (14, -8, -10), 0.65: (14, 8, 10), 1.0: Z}},
        'mandibule': {'rot': {0: Z, 0.2: (0, -36, 0), 0.3: (0, 6, 0), 0.4: (0, -36, 0), 0.5: (0, 6, 0), 0.6: (0, -36, 0), 0.75: (0, 6, 0), 1.0: Z}},
        'antenne': {'rot': {0: Z, 0.2: (24, 0, 10), 0.8: (24, 0, 10), 1.0: Z}},
        'abdo2': {'rot': {0: Z, 0.4: (-12, 0, 0), 1.0: Z}}, 'abdo3': {'rot': {0: Z, 0.4: (-14, 0, 0), 1.0: Z}}, 'abdo4': {'rot': {0: Z, 0.4: (-14, 0, 0), 1.0: Z}}})
    p = {'corps': {'pos': {0: Z, 0.5: (0, -4, 0), 0.9: (0, -13, 0), 1.3: (0, -13, 0)}, 'rot': {0: Z, 0.5: (-8, 0, 16), 0.9: (4, 0, 10), 1.3: (4, 0, 10)}}, 'tete': {'rot': {0: Z, 0.9: (-16, 20, 14)}},
         'aile_av': {'rot': {0: (0, 0, 24), 0.15: (0, 0, -20), 0.3: (0, 0, 24), 0.5: (0, 0, -10), 0.9: (0, 10, -10)}, 'rot_r': {0: (0, 0, 24), 0.15: (0, 0, -20), 0.3: (0, 0, 24), 0.5: (0, 0, 10), 0.9: (0, -20, 22)}},
         'aile_ar': {'rot': {0: Z, 0.2: (0, 0, 20), 0.4: (0, 0, -14), 0.9: (0, -14, -4)}, 'rot_r': {0: Z, 0.2: (0, 0, 20), 0.4: (0, 0, 14), 0.9: (0, 16, 14)}}}
    for i in (1, 2, 3):
        p['patte%d' % i] = {'rot': {0: Z, 0.9: (0, 0, 44)}}
        p['griffe%d' % i] = {'rot': {0: Z, 0.9: (0, 0, -70)}}
        p['abdo%d' % (i + 1)] = {'rot': {0: Z, 0.5: (-8, 0, 0), 0.9: (8, 10, 0)}}
    A['death'] = anim(1.3, 'hold', p, SIDED)
    for an in A.values():                                             # le modele est agrandi : les deplacements aussi
        if an.get('_k'):
            continue
        an['_k'] = 1
        for b in an['bones'].values():
            for k in b.get('position', {}).values():
                k['vector'] = [round(x * K, 2) for x in k['vector']]
    for an in A.values():
        an.pop('_k', None)
    return A
