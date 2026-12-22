"""Animations des geants et des trolls (conventions : boss_squelettes/anims.py ; rx > 0 leve un membre vers l'avant).

L'arme est tenue main droite.  On donne son inclinaison voulue (0 = droite, -90 = pointee devant, +60 = armee dans le dos) :
la rotation de l'os 'arme' s'en deduit, quelle que soit la pose du bras (fonction coup).
Moments ou le coup touche : voir geants/Colosse.java (3 ticks plus tard).
"""
import math
import chemins_geants  # noqa: F401
import geo
from anims import anim, pose
from anim_epique import onde

COTES = ('cuisse', 'tibia', 'pied', 'bras', 'avbras', 'main', 'oreille', 'aile')


def miroir(v):
    return (v[0], -v[1], -v[2])


def a(L, boucle, os_, e):
    os_ = {k: dict(v) for k, v in os_.items()}
    for v in os_.values():                                            # les positions suivent l'agrandissement du modele
        for c in ('pos', 'pos_r'):
            if c in v:
                k = v[c] if isinstance(v[c], dict) else {0: v[c]}
                v[c] = {t: tuple(x * e for x in p) for t, p in k.items()}
    return anim(L, boucle, os_, COTES)


def coup(L, cles, reste=None):
    """cles : {t: dict(torse, bras, avbras, arme=(inclinaison, y, z), ...)} ; tout os absent d'une cle y vaut zero."""
    noms = set(k for c in cles.values() for k in c) | {'torse', 'bras_r', 'avbras_r', 'arme'}
    o = {}
    for n in noms:
        piste = {}
        for t, c in cles.items():
            v = c.get(n, (0, 0, 0))
            if n == 'arme':
                pris = sum(c.get(q, (0, 0, 0))[0] for q in ('root', 'bassin', 'torse', 'bras_r', 'avbras_r'))
                v = (v[0] - pris, v[1], v[2])
            piste[t] = v
        pos = n.startswith('+')
        o.setdefault(n.lstrip('+'), {})['pos' if pos else 'rot'] = piste
    for k, v in (reste or {}).items():
        o.setdefault(k, {}).update(v)
    return o


def pas(L, amp, bal, penche, lourd):
    """Marche pesante : le bassin tombe a chaque pas, l'arme reste a peu pres droite."""
    return {
        'bassin': {'rot': onde(L, (0, 0, 0), (0, 5, 2.6 * lourd)), 'pos': onde(L, (0, -0.4, 0), (0, 0.9 * lourd, 0), 0.1, cycles=2, n=12)},
        'torse': {'rot': onde(L, (penche, 0, 0), (0, -8, -3 * lourd))},
        'cou': {'rot': onde(L, (-penche * 0.8, 0, 0), (0, 4, 1.5))}, 'cou2': {'rot': onde(L, (-penche * 0.8, 0, 0), (2, 5, -2), 0.2)},
        'tete': {'rot': onde(L, (0, 0, 0), (1.8, 0, 0), 0.15, cycles=2, n=12)},
        'cuisse': {'rot': onde(L, (4, 0, 0), (amp, 0, 0)), 'rot_r': onde(L, (4, 0, 0), (-amp, 0, 0))},
        'tibia': {'rot': onde(L, (-amp * 0.7, 0, 0), (amp * 0.7, 0, 0), 0.4), 'rot_r': onde(L, (-amp * 0.7, 0, 0), (amp * 0.7, 0, 0), 0.9)},
        'pied': {'rot': onde(L, (amp * 0.2, 0, 0), (-amp * 0.5, 0, 0), 0.05), 'rot_r': onde(L, (amp * 0.2, 0, 0), (-amp * 0.5, 0, 0), 0.55)},
        'bras': {'rot': onde(L, (2, 0, 2), (-bal, 0, 2), 0.04), 'rot_r': onde(L, (4, 0, -2), (bal * 0.35, 0, 2), 0.04)},
        'avbras': {'rot': onde(L, (6, 0, 0), (-bal * 0.4, 0, 0), 0.12), 'rot_r': onde(L, (4, 0, 0), (bal * 0.2, 0, 0), 0.12)},
        'arme': {'rot': onde(L, (-6 - penche, 0, 0), (-bal * 0.5, 0, 0), 0.06)},
    }


def accessoires(L, k, cycles=1, vent=0.0):
    """Tout ce qui pend suit avec un temps de retard : cape, nattes, trophees, chaine, queue, lanterne, voile."""
    o = {
        'cape': {'rot': onde(L, (-3 - vent, 0, 0), (2.5 * k, 0, 1.5 * k), 0.2, cycles=cycles, n=8 * cycles)},
        'natte': {'rot': onde(L, (0, 0, 0), (2 * k, 0, 2.5 * k), 0.25, cycles=cycles, n=8 * cycles)},
        'chaine': {'rot': onde(L, (0, 0, 0), (7 * k, 0, 5 * k), 0.3, cycles=cycles, n=8 * cycles)},
        'chaudron': {'rot': onde(L, (0, 0, 0), (5 * k, 0, 4 * k), 0.3, cycles=cycles, n=8 * cycles)},
        'lanterne': {'rot': onde(L, (0, 0, 0), (6 * k, 0, 7 * k), 0.25, cycles=cycles, n=8 * cycles)},
        'voile': {'rot': onde(L, (3 + vent * 0.6, 0, 0), (5 * k, 0, 1.5), 0.1, cycles=2 * cycles, n=16 * cycles)},
        'queue': {'rot': onde(L, (0, 0, 0), (4 * k, 12 * k, 0), 0.2, cycles=cycles, n=8 * cycles)},
        'queue2': {'rot': onde(L, (0, 0, 0), (6 * k, 16 * k, 0), 0.35, cycles=cycles, n=8 * cycles)},
        'hotte': {'rot': onde(L, (0, 0, 0), (1.5 * k, 0, 1.5 * k), 0.2, cycles=cycles, n=8 * cycles)},
        'oreille': {'rot': onde(L, (0, 0, 0), (0, 5 * k, 5 * k), 0.15, cycles=2 * cycles, n=16 * cycles)},
    }
    for i in range(3):
        o['trophee%d' % i] = {'rot': onde(L, (0, 0, 0), (4 * k, 0, 3 * k), 0.2 + 0.1 * i, cycles=cycles, n=8 * cycles)}
    return o


def frappe(L, T):
    """L'arme passe par-dessus la tete et s'abat devant (touche a T)."""
    return coup(L, {
        0: {}, T * 0.55: {'torse': (12, 16, 0), 'cou': (-6, -12, 0), 'bras_r': (128, 0, 14), 'avbras_r': (24, 0, 0), 'arme': (42, 0, 0), 'bras_l': (-14, 0, 12), '+bassin': (0, 0, 2),
                          'machoire': (-6, 0, 0), 'machoire2': (-6, 0, 0), 'cuisse_l': (8, 0, 0), 'cape': (6, 0, 0)},
        T * 0.8: {'torse': (14, 18, 0), 'cou': (-7, -13, 0), 'bras_r': (138, 0, 14), 'avbras_r': (26, 0, 0), 'arme': (56, 0, 0), 'bras_l': (-16, 0, 14), '+bassin': (0, 0, 2.4),
                  'machoire': (-10, 0, 0), 'machoire2': (-12, 0, 0), 'cuisse_l': (10, 0, 0), 'cape': (8, 0, 0)},
        T: {'torse': (-24, -12, 0), 'cou': (18, 8, 0), 'bras_r': (62, 0, 8), 'avbras_r': (-28, 0, 0), 'arme': (-108, 0, 0), 'bras_l': (-24, 0, 20), '+bassin': (0, -2, -3),
            'machoire': (-26, 0, 0), 'machoire2': (-26, 0, 0), 'cuisse_l': (30, 0, 0), 'tibia_l': (-30, 0, 0), 'cuisse_r': (-6, 0, 0), 'tibia_r': (-10, 0, 0), 'cape': (-22, 0, 0)},
        T + 0.22: {'torse': (-26, -13, 0), 'cou': (19, 8, 0), 'bras_r': (60, 0, 8), 'avbras_r': (-28, 0, 0), 'arme': (-104, 0, 0), 'bras_l': (-24, 0, 20), '+bassin': (0, -2, -3),
                   'machoire': (-18, 0, 0), 'machoire2': (-18, 0, 0), 'cuisse_l': (30, 0, 0), 'tibia_l': (-30, 0, 0), 'cuisse_r': (-6, 0, 0), 'tibia_r': (-10, 0, 0), 'cape': (-10, 0, 0)},
        L: {}})


def balaye(L, T):
    """Grand demi-cercle a hauteur d'homme, de sa droite vers sa gauche (touche a T)."""
    def c(ry, tete, bras, z, w, m=0, j=0):
        return {'torse': (-6, ry, 0), 'cou': (4, tete, 0), 'cou2': (4, tete, 0), 'bras_r': (bras, 0, z), 'avbras_r': (-20, 0, 0), 'arme': (w, 0, 0), 'bras_l': (-10, 0, 24), 'machoire': (m, 0, 0), 'machoire2': (m, 0, 0),
                'cuisse_l': (j, 0, 0), 'tibia_l': (-j, 0, 0), 'cuisse_r': (-j * 0.7, 0, 0), 'cape': (-12, 0, ry * 0.2), 'bassin': (0, ry * 0.25, 0)}
    return coup(L, {0: {}, T * 0.6: c(52, -44, 34, -34, -58, -4, 4), T * 0.82: c(56, -46, 36, -36, -62, -8, 6), T: c(0, -4, 44, -10, -84, -24, 14), T + 0.12: c(-46, 34, 44, 10, -86, -20, 14),
                    T + 0.28: c(-50, 34, 40, 10, -78, -8, 10), L: {}})


def estoc(L, T):
    """Coup de lance droit devant, bouclier leve."""
    def c(ry, bras, av, w, z, j, bl):
        return {'torse': (-10, ry, 0), 'cou': (8, -ry * 0.9, 0), 'bras_r': (bras, 0, 2), 'avbras_r': (av, 0, 0), 'arme': (w, 0, -8), 'bras_l': (bl, 0, 0), 'avbras_l': (-4, 0, 0), '+bassin': (0, -1.5, z),
                'cuisse_l': (j, 0, 0), 'tibia_l': (-j, 0, 0), 'cuisse_r': (-j * 0.8, 0, 0), 'tibia_r': (-j * 0.4, 0, 0), 'cape': (-10 - j * 0.5, 0, 0), 'voile': (j * 0.8, 0, 0)}
    return coup(L, {0: {}, T * 0.6: c(34, -46, 26, -84, 3, 6, 26), T * 0.82: c(38, -50, 28, -86, 4, 8, 28), T: c(-26, 42, -34, -88, -6, 36, 12), T + 0.18: c(-26, 42, -34, -88, -6, 36, 12), L: {}})


def seisme(L, T):
    """L'arme levee a deux mains retombe droite sur le sol : onde de choc (touche a T)."""
    return coup(L, {
        0: {}, T * 0.55: {'torse': (18, 0, 0), 'cou': (6, 0, 0), 'cou2': (6, 0, 0), 'tete': (6, 0, 0), 'bras_r': (128, 0, 18), 'avbras_r': (30, 0, 0), 'arme': (16, 0, 0), 'bras_l': (128, 0, -18), 'avbras_l': (30, 0, 0),
                          'machoire': (-20, 0, 0), 'machoire2': (-20, 0, 0), '+bassin': (0, 0.6, 1), 'cape': (8, 0, 0)},
        T * 0.84: {'torse': (22, 0, 0), 'cou': (8, 0, 0), 'cou2': (8, 0, 0), 'tete': (8, 0, 0), 'bras_r': (138, 0, 18), 'avbras_r': (30, 0, 0), 'arme': (26, 0, 0), 'bras_l': (138, 0, -18), 'avbras_l': (30, 0, 0),
                   'machoire': (-30, 0, 0), 'machoire2': (-30, 0, 0), '+bassin': (0, 1.0, 1.4), 'cape': (10, 0, 0)},
        T: {'torse': (-34, 0, 0), 'cou': (26, 0, 0), 'cou2': (26, 0, 0), 'bras_r': (54, 0, 14), 'avbras_r': (-30, 0, 0), 'arme': (-126, 0, 0), 'bras_l': (54, 0, -14), 'avbras_l': (-24, 0, 0),
            'machoire': (-30, 0, 0), 'machoire2': (-30, 0, 0), '+bassin': (0, -5, -1), 'cuisse_l': (34, 0, 6), 'tibia_l': (-52, 0, 0), 'pied_l': (18, 0, 0), 'cuisse_r': (34, 0, -6), 'tibia_r': (-52, 0, 0), 'pied_r': (18, 0, 0),
            'cape': (-30, 0, 0)},
        T + 0.35: {'torse': (-34, 0, 0), 'cou': (24, 0, 0), 'cou2': (24, 0, 0), 'bras_r': (52, 0, 14), 'avbras_r': (-30, 0, 0), 'arme': (-124, 0, 0), 'bras_l': (52, 0, -14), 'avbras_l': (-24, 0, 0),
                   'machoire': (-12, 0, 0), 'machoire2': (-12, 0, 0), '+bassin': (0, -5, -1), 'cuisse_l': (34, 0, 6), 'tibia_l': (-52, 0, 0), 'pied_l': (18, 0, 0), 'cuisse_r': (34, 0, -6), 'tibia_r': (-52, 0, 0), 'pied_r': (18, 0, 0),
                   'cape': (-8, 0, 0)},
        L: {}})


def gifle(L, T):
    """Revers de la main gauche."""
    def c(ry, b, z, av, m):
        return {'torse': (-4, ry, 0), 'cou': (2, -ry * 0.8, 0), 'cou2': (2, -ry * 0.8, 0), 'bras_l': (b, 0, z), 'avbras_l': (av, 0, 0), 'machoire': (m, 0, 0), 'machoire2': (m, 0, 0), 'bras_r': (-6, 0, 0), 'arme': (0, 0, 0),
                'chaine': (-b * 0.5, 0, 0)}
    return coup(L, {0: {}, T * 0.6: c(-34, 66, 48, 26, -6), T * 0.82: c(-38, 70, 52, 28, -10), T: c(26, 66, -14, 4, -22), T + 0.16: c(34, 56, -24, 10, -14), L: {}})


def cri(L, ecart=46):
    c = lambda q: {'torse': (12, 0, 0), 'cou': (12, 0, 0), 'cou2': (12, 0, 0), 'tete': (12, 0, q), 'tete2': (12, 0, -q), 'machoire': (-32, 0, 0), 'machoire2': (-32, 0, 0), 'bras_l': (26, 0, 56), 'avbras_l': (24, 0, 0),
                   'bras_r': (12, 0, -ecart), 'avbras_r': (4, 0, 0), 'arme': (4, 0, ecart + 12), 'cape': (-14, 0, 0), 'natte': (-14, 0, 0)}
    return coup(L, {0: {}, 0.3: {'torse': (-12, 0, 0), 'cou': (-6, 0, 0), 'cou2': (-6, 0, 0), 'arme': (-6, 0, 0)}, 0.6: c(0), 0.75: c(4), 0.9: c(-4), 1.05: c(4), 1.2: c(-4), 1.35: c(0), L: {}})


def mort(sens):
    """Genoux, puis chute : en avant (sens -1) ou sur le dos (sens 1)."""
    h = {'cuisse_l': (40, 0, 4), 'tibia_l': (-78, 0, 0), 'cuisse_r': (40, 0, -4), 'tibia_r': (-78, 0, 0), 'pied_l': (30, 0, 0), 'pied_r': (30, 0, 0)}
    f = {'cuisse_l': (4, 0, 8), 'cuisse_r': (4, 0, -8), 'tibia_l': (-8, 0, 0), 'tibia_r': (-14, 0, 0), 'pied_l': (-30, 0, 0), 'pied_r': (-30, 0, 0)}
    x = -14 if sens > 0 else 26
    b = {'bras_l': (x, 0, 60), 'bras_r': (x, 0, -60), 'avbras_l': (-10, 0, 0), 'avbras_r': (-20, 0, 0)}
    tomb = dict(f, **dict(b, **{'root': (sens * 86, 0, 0), '+root': (0, 9, -sens * 30), 'cou': (-sens * 10, 0, 0), 'tete': (0, 24, 0), 'tete2': (0, -20, 0), 'machoire': (-14, 0, 0), 'machoire2': (-18, 0, 0),
                                'arme': (sens * 86 - 4, 0, -36), 'cape': (sens * 3, 0, 0)}))
    return coup(2.2, {0: {}, 0.5: dict(h, **{'+root': (0, -11, 0), 'torse': (-14, 0, 0), 'cou': (-14, 0, 0), 'cou2': (-14, 0, 0), 'machoire': (-22, 0, 0), 'machoire2': (-22, 0, 0), 'arme': (0, 0, -6)}),
                      0.9: dict(h, **{'+root': (0, -12, 0), 'torse': (-10, 0, 0), 'cou': (-20, 0, 0), 'cou2': (-20, 0, 0), 'machoire': (-10, 0, 0), 'machoire2': (-10, 0, 0), 'arme': (-8, 0, -14)}),
                      1.5: tomb, 2.2: tomb})


def au_sol(m, A):
    """Cale la chute pour que le corps repose par terre, ni enfonce ni flottant."""
    for t, v in A['bones']['root']['position'].items():
        if float(t) > 0:
            P = pose(A, float(t))
            corps = [c for b in m.bones if b.name.rstrip('_lr') in ('torse', 'bassin', 'tete', 'tibia', 'cuisse', 'pied') for c in b.cubes]
            garde = {id(c) for c in corps}
            y = sorted(min(q[1] for q in v3) for v3, _, c in geo.world_quads(m, P) if id(c) in garde)
            if y:                                                     # vide tant que les textures ne sont pas rangees
                v['vector'][1] = round(v['vector'][1] - y[len(y) // 50], 2)


def toutes(nom, e, m):
    troll = nom in ('mousse', 'deux', 'marais')
    lourd = {'jarl': 1.2, 'guerriere': 0.8, 'berserker': 1.1, 'mousse': 1.3, 'deux': 1.6, 'marais': 0.8}[nom]
    L = {'jarl': 1.7, 'guerriere': 1.45, 'berserker': 1.45, 'mousse': 1.6, 'deux': 2.0, 'marais': 1.1}[nom]
    os_presents = {b.name for b in m.bones}
    A = {}
    respire = {
        'torse': {'rot': onde(8, (0, 0, 0), (1.3, 0, 0), cycles=2, n=16)},
        'bras': {'rot': onde(8, (0, 0, 0), (1.5, 0, 1.5), 0.1, cycles=2, n=16)}, 'arme': {'rot': onde(8, (0, 0, 0), (-2.6, 0, 0), 0.05, cycles=2, n=16)},
        'cou': {'rot': {0: (0, 0, 0), 2.0: (2, 14, 0), 3.4: (2, 14, 0), 4.4: (-2, -12, 0), 6.2: (-2, -12, 0), 8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 2.0: (0, 8, 3), 3.4: (-3, 10, 3), 4.4: (2, -8, -3), 6.2: (3, -10, -3), 8: (0, 0, 0)}},
        'machoire': {'rot': onde(8, (-1.5, 0, 0), (1.5, 0, 0), cycles=2, n=16)},
    }
    if nom == 'deux':                                                 # les deux tetes se chamaillent : l'une crie sur l'autre, qui tire la langue
        respire['cou'] = {'rot': {0: (0, 0, 0), 1.6: (0, -30, 4), 1.9: (4, -34, 6), 2.2: (0, -30, 4), 2.5: (4, -34, 6), 3.2: (0, -28, 4), 4.2: (0, 14, 0), 6.4: (0, 14, 0), 8: (0, 0, 0)}}
        respire['machoire'] = {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 1.9: (-26, 0, 0), 2.2: (-4, 0, 0), 2.5: (-26, 0, 0), 2.9: (0, 0, 0), 8: (0, 0, 0)}}
        respire['tete'] = {'rot': onde(8, (0, 0, 0), (2, 0, 2), cycles=2, n=16)}
        respire['cou2'] = {'rot': {0: (0, 0, 0), 1.9: (4, 0, -8), 3.4: (4, 6, -8), 4.0: (0, 34, 4), 5.6: (0, 34, 4), 6.6: (-4, -10, 0), 8: (0, 0, 0)}}
        respire['tete2'] = {'rot': {0: (0, 0, 0), 2.0: (10, 0, -6), 3.4: (10, 0, -6), 4.2: (0, 0, 8), 5.6: (0, 0, -6), 8: (0, 0, 0)}}
        respire['machoire2'] = {'rot': {0: (0, 0, 0), 3.9: (0, 0, 0), 4.3: (-22, 0, 0), 5.4: (-22, 0, 0), 5.8: (0, 0, 0), 8: (0, 0, 0)}}
    A['idle'] = a(8.0, True, dict(respire, **accessoires(8, 0.6, 2)), e)
    p = -4 if troll else -3
    A['walk'] = a(L, True, dict(pas(L, 22, 16, p, lourd), **accessoires(L, 1.0, 1, 6)), e)
    A['sprint'] = a(L * 0.78, True, dict(pas(L * 0.78, 32, 30, p - 9, lourd), **accessoires(L * 0.78, 1.4, 1, 18)), e)
    A['frappe'] = a(1.3, False, frappe(1.3, 0.6), e)
    A['balaye'] = a(1.3, False, balaye(1.3, 0.6), e)
    A['seisme'] = a(1.8, False, seisme(1.8, 0.9), e)
    A['gifle'] = a(0.95, False, gifle(0.95, 0.45), e)
    A['cri'] = a(1.6, False, cri(1.6, 10 if nom == 'marais' else 46), e)
    A['death'] = a(2.2, 'hold', mort(-1 if troll else 1), e)
    if nom == 'guerriere':
        A['estoc'] = a(1.1, False, estoc(1.1, 0.5), e)
        A['garde'] = a(2.0, True, dict(pas(2.0, 0, 0, -6, 0.5), **dict(accessoires(2.0, 0.8, 1, 4), bras={'rot': (28, 0, -10), 'rot_r': (-8, 0, 0)}, avbras={'rot': (-10, 0, 0), 'rot_r': (6, 0, 0)}, arme={'rot': (-22, 0, 0)})), e)
    if troll:                                                         # la statue : une grimace figee, tournee vers le ciel
        fige = coup(1.0, {0: {'torse': (6, 0, 0), 'cou': (10, 12, 0), 'cou2': (8, -14, 0), 'machoire': (-20, 0, 0), 'machoire2': (-20, 0, 0), 'bras_l': (40, 0, 46), 'avbras_l': (24, 0, 0), 'arme': (-4, 0, 0),
                              'cuisse_l': (6, 0, 0), 'queue': (10, 10, 0)}})
        A['pierre'] = a(1.0, True, fige, e)
    if nom == 'marais':                                               # la main tendue, il fait tinter sa lanterne
        A['peage'] = a(2.4, True, dict({
            'torse': {'rot': (-8, 0, 0)}, 'cou': {'rot': onde(2.4, (6, 0, 0), (0, 4, 0))}, 'tete': {'rot': onde(2.4, (0, 0, 8), (2, 0, 3), 0.2)}, 'machoire': {'rot': onde(2.4, (-8, 0, 0), (7, 0, 0), cycles=3, n=24)},
            'bras': {'rot': onde(2.4, (52, 0, 40), (3, 0, 0), cycles=2, n=16), 'rot_r': (0, 0, 0)}, 'avbras': {'rot': (-6, 0, 0), 'rot_r': (0, 0, 0)}, 'main': {'rot': onde(2.4, (20, 0, -20), (8, 0, 0), 0.2, cycles=2, n=16), 'rot_r': (0, 0, 0)},
            'arme': {'rot': (8, 0, 0)}}, **accessoires(2.4, 1.4, 1)), e)
    for d in A.values():                                              # seulement les os que ce modele possede
        d['bones'] = {k: v for k, v in d['bones'].items() if k in os_presents}
    au_sol(m, A['death'])
    return A
