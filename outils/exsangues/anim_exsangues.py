"""Animations des Exsangues (format GeckoLib, conventions de boss_squelettes/anims.py).

Les attaques portent les noms et les durees de LemopeBossMMO (voir outils/bestiaire/anim_bestiaire.py) : le coup part au moment
annonce par LemopeBossExsangues. Les positions sont en pixels du modele ; le Premier-Ne, double a l'export, passe par agrandi().
"""
import math
import formes_sang  # noqa: F401  (chemins)
from anims import anim
from anim_bestiaire import onde, _marche_bipede

SIDED = ('oreille', 'mand', 'bras', 'avbras', 'main', 'cuisse', 'tibia', 'pied', 'aile', 'avant', 'doigt1', 'doigt2', 'doigt3', 'doigt4', 'doigt5',
         'cape', 'cocon', 'visage', 'long', 'avlong', 'ailep', 'avantp', 'doigtp1', 'doigtp2', 'doigtp3', 'doigtp4')


def a(T, boucle, os_):
    return anim(T, boucle, os_, SIDED)


def coup(T, os_):
    """Geste qui part du repos et y revient."""
    return a(T, False, {n: {c: {**{0: (0, 0, 0), T: (0, 0, 0)}, **cles} for c, cles in ch.items()} for n, ch in os_.items()})


def rot(*cles, **plus):
    """rot(0.3, (x, y, z), 0.5, (x, y, z)) -> {'rot': {0.3: ..., 0.5: ...}} ; r= : cote droit, p= : position."""
    d = {'rot': dict(zip(cles[::2], cles[1::2]))}
    if 'r' in plus:
        d['rot_r'] = dict(zip(plus['r'][::2], plus['r'][1::2]))
    if 'p' in plus:
        d['pos'] = dict(zip(plus['p'][::2], plus['p'][1::2]))
    return d


def pos(*cles):
    return {'pos': dict(zip(cles[::2], cles[1::2]))}


def fixe(v):
    return {'rot': {0: v}}


def agrandi(anims, k):
    for an in anims.values():
        for ch in an['bones'].values():
            for v in ch.get('position', {}).values():
                v['vector'] = [round(x * k, 2) for x in v['vector']]
    return anims


# ------------------------------------------------------------------ le Rampant
def _quadrupede(T, av, ar, leve, saut):
    """Trot : bras gauche et jambe droite ensemble. L'avant-bras et le tibia plient quand la patte revient en l'air."""
    h, q = T / 2, T / 4
    return {
        'bras': rot(0, (av, 0, 0), h, (-av, 0, 0), h + q, (0, 0, 6), T, (av, 0, 0), r=(0, (-av, 0, 0), q, (0, 0, 6), h, (av, 0, 0), T, (-av, 0, 0))),
        'avbras': rot(0, (0, 0, 0), h, (0, 0, 0), h + q, (leve, 0, 0), T, (0, 0, 0), r=(0, (0, 0, 0), q, (leve, 0, 0), h, (0, 0, 0), T, (0, 0, 0))),
        'main': rot(0, (0, 0, 0), h, (0, 0, 0), h + q, (-leve, 0, 0), T, (0, 0, 0), r=(0, (0, 0, 0), q, (-leve, 0, 0), h, (0, 0, 0), T, (0, 0, 0))),
        'cuisse': rot(0, (-ar, 0, 0), q, (0, 0, 0), h, (ar, 0, 0), T, (-ar, 0, 0), r=(0, (ar, 0, 0), h, (-ar, 0, 0), h + q, (0, 0, 0), T, (ar, 0, 0))),
        'tibia': rot(0, (0, 0, 0), q, (-leve, 0, 0), h, (0, 0, 0), T, (0, 0, 0), r=(0, (0, 0, 0), h, (0, 0, 0), h + q, (-leve, 0, 0), T, (0, 0, 0))),
        'pied': rot(0, (ar * 0.6, 0, 0), h, (-ar * 0.6, 0, 0), T, (ar * 0.6, 0, 0), r=(0, (-ar * 0.6, 0, 0), h, (ar * 0.6, 0, 0), T, (-ar * 0.6, 0, 0))),
        'bassin': {'pos': {0: (0, 0, 0), q: (0, saut, 0), h: (0, 0, 0), h + q: (0, saut, 0), T: (0, 0, 0)}, 'rot': onde(T, 4, 1)},
        'torse': {'rot': onde(T, -7, 1)}, 'cou': {'rot': onde(T, 5, 1)}, 'outre': {'rot': onde(T, 6, 2, phase=0.2)},
        'queue': {'rot': onde(T, 16, 1, phase=0.3)}, 'chaine': {'rot': onde(T, 14, 0, phase=0.1)}}


def rampant():
    A = {}
    renifle = {0: (0, 0, 0), 0.8: (0, 0, 0), 1.2: (10, 24, 0), 1.35: (6, 24, 0), 1.5: (10, 24, 0), 1.65: (6, 24, 0), 2.2: (10, 24, 0), 2.7: (4, -22, 8), 2.85: (0, -22, 8),
               3.0: (4, -22, 8), 3.5: (4, -22, 8), 4.0: (0, 0, 0)}
    A['idle'] = a(4.0, True, {      # aveugle : il tourne la tete, hume, dresse les oreilles l'une apres l'autre
        'torse': {'rot': onde(4.0, 2, 0)}, 'outre': {'rot': onde(2.0, 3, 0), 'pos': onde(4.0, 0.5, 1)}, 'cou': {'rot': renifle},
        'oreille': rot(0, (0, 0, 0), 1.0, (0, -26, 0), 1.6, (0, 10, 0), 2.6, (0, 0, 0), 4.0, (0, 0, 0), r=(0, (0, 0, 0), 2.4, (0, 0, 0), 2.7, (0, -26, 0), 3.4, (0, 10, 0), 4.0, (0, 0, 0))),
        'mand': rot(0, (0, 0, 0), 1.2, (0, 0, 0), 1.35, (-3, 7, 0), 1.5, (0, 0, 0), 3.0, (0, 0, 0), 3.2, (-4, 10, 0), 3.4, (0, 0, 0), 4.0, (0, 0, 0)),
        'queue': {'rot': onde(4.0, 12, 1)}, 'chaine': {'rot': onde(4.0, 4, 0)}, 'main': rot(0, (0, 0, 0), 2.0, (0, 0, 0), 2.2, (8, 0, 0), 2.4, (0, 0, 0), 4.0, (0, 0, 0), r=(0, (0, 0, 0)))})
    A['walk'] = a(1.1, True, _quadrupede(1.1, 18, 20, 26, 0.8))
    c = _quadrupede(0.5, 34, 32, 44, 2.6)
    c['oreille'] = fixe((-24, 0, 0))
    c['mand'] = rot(0, (-6, 12, 0), 0.25, (-10, 20, 0), 0.5, (-6, 12, 0))
    c['tete'] = fixe((8, 0, 0))
    A['run'] = a(0.5, True, c)
    # morsure : la machoire s'ouvre en deux, la langue jaillit, et tout se referme (0.45 s)
    A['attack'] = coup(0.8, {
        'torse': rot(0.25, (10, 0, 0), 0.45, (-8, 0, 0), p=(0.25, (0, 1, 3), 0.45, (0, -1, -5))), 'cou': rot(0.25, (18, 0, 0), 0.45, (-6, 0, 0)),
        'tete': rot(0.25, (18, 0, 0), 0.45, (-4, 0, 0)), 'mand': rot(0.2, (-24, 42, 0), 0.38, (-24, 42, 0), 0.46, (4, -6, 0)), 'langue': pos(0.25, (0, 0, -3), 0.38, (0, 0, -7), 0.5, (0, 0, 0)),
        'bras': rot(0.25, (0, 0, 0), 0.45, (16, 0, 0)), 'oreille': rot(0.25, (-20, 0, 0))})
    A['bite'] = coup(1.2, {         # il se plaque et boit : l'outre gonfle par a-coups
        'torse': rot(0.3, (8, 0, 0), 0.5, (-12, 0, 0), 1.0, (-12, 0, 0), p=(0.3, (0, 1, 3), 0.5, (0, -3, -5), 1.0, (0, -3, -5))),
        'cou': rot(0.3, (16, 0, 0), 0.5, (-8, 10, 0), 0.7, (-8, -10, 0), 0.9, (-8, 10, 0)), 'mand': rot(0.25, (-26, 46, 0), 0.45, (-26, 46, 0), 0.55, (-4, 10, 0), 1.0, (-4, 10, 0)),
        'langue': pos(0.3, (0, 0, -4), 0.5, (0, 0, -8), 1.0, (0, 0, -6)), 'outre': {'rot': {0.5: (0, 0, 0), 0.65: (0, 0, 9), 0.8: (0, 0, -9), 0.95: (0, 0, 7)}, 'pos': {0.6: (0, -1.2, 0), 1.0: (0, -1.2, 0)}}})
    A['roar'] = coup(1.8, {         # il se dresse sur les bras et hurle vers le ciel
        'torse': rot(0.4, (14, 0, 0), 1.45, (14, 0, 0)), 'cou': rot(0.4, (24, 0, 0), 0.7, (24, 10, 0), 1.0, (24, -10, 0), 1.45, (24, 0, 0)), 'mand': rot(0.45, (-26, 48, 0), 1.45, (-26, 48, 0)),
        'langue': pos(0.5, (0, 0, -6), 1.45, (0, 0, -6)), 'oreille': rot(0.4, (0, -30, 12), 1.45, (0, -30, 12)), 'bras': rot(0.4, (-8, 0, 6), 1.45, (-8, 0, 6)), 'avbras': rot(0.4, (-4, 0, 0), 1.45, (-4, 0, 0))})
    A['leap'] = coup(2.0, {         # tapi (0.5 s), en l'air jusqu'a 1.25 s, retombe toutes griffes dehors
        'bassin': rot(0.5, (-4, 0, 0), 0.7, (18, 0, 0), 1.05, (4, 0, 0), 1.25, (-10, 0, 0), p=(0.5, (0, -7, 4), 0.7, (0, 4, 0), 1.25, (0, -5, 0), 1.6, (0, -3, 0))),
        'bras': rot(0.5, (6, 0, 22), 0.75, (12, 0, 0), 1.1, (14, 0, 6), 1.25, (0, 0, 20)), 'avbras': rot(0.5, (14, 0, 0), 0.75, (52, 0, 0), 1.1, (58, 0, 0), 1.25, (4, 0, 0)), 'main': rot(0.75, (-26, 0, 0), 1.1, (-30, 0, 0), 1.25, (0, 0, 0)),
        'cuisse': rot(0.5, (14, 0, 12), 0.75, (-44, 0, 0), 1.05, (-34, 0, 0), 1.25, (16, 0, 0)), 'tibia': rot(0.5, (-20, 0, 0), 0.75, (-22, 0, 0), 1.25, (-14, 0, 0)), 'pied': rot(0.75, (-34, 0, 0), 1.25, (0, 0, 0)),
        'mand': rot(0.7, (-10, 20, 0), 1.1, (-26, 46, 0), 1.25, (0, 0, 0)), 'oreille': rot(0.75, (-34, 0, 0), 1.1, (-34, 0, 0))})
    A['death'] = a(2.2, 'hold', {   # les pattes lachent, l'outre se vide, il roule sur le flanc
        'bassin': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 10), 1.3: (0, 0, 84), 2.2: (0, 0, 88)}, 'pos': {0: (0, 0, 0), 0.6: (0, -5, 0), 1.3: (0, -7, 0), 2.2: (0, -8, 0)}},
        'bras': rot(0, (0, 0, 0), 0.6, (0, 0, 24), 1.4, (30, 0, -8), 2.2, (36, 0, -14)), 'avbras': rot(0, (0, 0, 0), 0.6, (10, 0, 0), 1.4, (40, 0, 0), 2.2, (54, 0, 0)), 'main': rot(0, (0, 0, 0), 2.2, (50, 0, 0)),
        'cuisse': rot(0, (0, 0, 0), 0.6, (0, 0, 20), 1.4, (26, 0, 0), 2.2, (34, 0, -8)), 'tibia': rot(0, (0, 0, 0), 1.4, (-30, 0, 0), 2.2, (-40, 0, 0)),
        'cou': rot(0, (0, 0, 0), 0.5, (26, 0, 0), 1.4, (-10, 14, 0), 2.2, (-14, 18, 0)), 'mand': rot(0, (0, 0, 0), 0.5, (-26, 46, 0), 2.2, (-14, 30, 0)), 'langue': pos(0, (0, 0, 0), 2.2, (0, 0, -7)),
        'oreille': rot(0, (0, 0, 0), 2.2, (-30, 0, 0)), 'queue': rot(0, (0, 0, 0), 0.6, (0, 30, 0), 1.4, (0, -10, 0))})
    return A


# ------------------------------------------------------------------ le Veilleur pendu
PENDU = {'root': ((0, 0, 180), (0, 80, 0)), 'cou': (-8, 0, 0), 'tete': (-26, 0, 0), 'cuisse': (-34, 0, 0), 'tibia': (58, 0, 0), 'pied': (-60, 0, 0)}
_VOL = {'root': (-52, 0, 0), 'cou': (30, 0, 0), 'tete': (18, 0, 0), 'cuisse': (-30, 0, 0), 'pied': (-50, 0, 0)}


def _battement(T, amp, base=6):
    """Battement d'ailes : l'avant-bras et les doigts suivent l'epaule avec un temps de retard."""
    d = {'aile': {'rot': onde(T, amp, 2, (0, 0, base))}, 'avant': {'rot': onde(T, amp * 0.7, 2, phase=-0.14)}}
    for i in range(1, 5):
        d['doigt%d' % i] = {'rot': onde(T, amp * 0.3, 2, phase=-0.24)}
    return d


def _trois(v):
    return {'rot': {0: v[0]}, 'pos': {0: v[1]}} if isinstance(v[0], tuple) else {'rot': {0: v}}


def veilleur():
    A = {}
    A['idle'] = a(5.0, True, {      # drape dans ses ailes, seule la tete pivote, tres loin
        'torse': {'rot': onde(5.0, 1.5, 0)}, 'cou': rot(0, (0, 0, 0), 1.0, (0, 0, 0), 1.3, (0, 34, 0), 2.4, (0, 34, 0), 2.8, (0, -34, 0), 4.0, (0, -34, 0), 4.4, (0, 0, 0), 5.0, (0, 0, 0)),
        'tete': rot(0, (0, 0, 0), 1.0, (0, 0, 0), 1.3, (0, 24, 10), 2.4, (0, 24, 14), 2.8, (0, -24, -10), 4.0, (0, -24, -14), 4.4, (0, 0, 0), 5.0, (0, 0, 0)),
        'oreille': rot(0, (0, 0, 0), 0.7, (0, -14, 6), 0.85, (0, 0, 0), 5.0, (0, 0, 0), r=(0, (0, 0, 0), 2.5, (0, 0, 0), 2.6, (0, -14, 6), 2.8, (0, 0, 0), 5.0, (0, 0, 0))),
        'cape': {'rot': onde(5.0, 1.6, 2)}})
    m = _marche_bipede(1.4, 20, 26, 0, 2, 0.8, -4)
    m = {k: v for k, v in m.items() if k not in ('bras', 'avbras')}
    m['cape'] = {'rot': onde(0.7, 2.5, 2, (3, 0, 2))}
    m['cape'] = rot(0, (4, 0, 1), 0.35, (8, 0, 4), 0.7, (4, 0, 1), 1.05, (8, 0, 4), 1.4, (4, 0, 1))
    A['walk'] = a(1.4, True, m)
    m = _marche_bipede(0.8, 32, 44, 0, 3, 1.4, -20)
    m = {k: v for k, v in m.items() if k not in ('bras', 'avbras')}
    m['cou'], m['machoire'] = fixe((14, 0, 0)), fixe((-14, 0, 0))
    m['cape'] = rot(0, (-14, 0, 6), 0.2, (-20, 0, 12), 0.4, (-14, 0, 6), 0.6, (-20, 0, 12), 0.8, (-14, 0, 6))
    A['run'] = a(0.8, True, m)
    v = {k: _trois(x) for k, x in _VOL.items()}
    v['root'] = {'rot': onde(0.9, 4, 0, _VOL['root']), 'pos': onde(0.9, -4, 1, (0, 4, 0))}
    v.update(_battement(0.9, 34))
    A['vol'] = a(0.9, True, v)
    p = {k: _trois(x) for k, x in _VOL.items()}     # pique : ailes en arriere, serres en avant
    p['root'] = fixe((-66, 0, 0))
    p['cuisse'], p['tibia'], p['pied'] = fixe((62, 0, 6)), fixe((-20, 0, 0)), fixe((-20, 0, 0))
    p['machoire'], p['aile'] = fixe((-26, 0, 0)), fixe((0, 46, 24))
    p['avant'] = rot(0, (0, 20, 0), 0.15, (0, 20, 4), 0.3, (0, 20, 0))
    A['pique'] = a(0.3, True, p)
    d = {k: _trois(x) for k, x in PENDU.items()}
    d['cocon'] = rot(0, (0, 0, 0), 2.0, (0, 0, 2.5), 4.0, (0, 0, 0))
    d['tete'] = rot(0, (-26, 0, 0), 2.0, (-26, 0, 3), 4.0, (-26, 0, 0))
    d['oreille'] = rot(0, (0, 0, 0), 2.6, (0, 0, 0), 2.7, (0, -14, 6), 2.9, (0, 0, 0), 4.0, (0, 0, 0))
    A['sleep'] = a(4.0, True, d)
    e = {k: {'rot': {0: x[0] if isinstance(x[0], tuple) else x, 0.4: x[0] if isinstance(x[0], tuple) else x, 1.0: _VOL.get(k, (0, 0, 0)), 1.2: _VOL.get(k, (0, 0, 0))}} for k, x in PENDU.items()}
    e['root'] = {'rot': {0: (0, 0, 180), 0.35: (0, 0, 180), 0.8: (-30, 0, 20), 1.2: (-52, 0, 0)}, 'pos': {0: (0, 80, 0), 0.35: (0, 80, 0), 0.8: (0, 24, 0), 1.2: (0, 4, 0)}}
    e['machoire'] = rot(0, (0, 0, 0), 0.3, (-26, 0, 0), 1.0, (-22, 0, 0), 1.2, (0, 0, 0))
    A['reveil'] = a(1.2, False, e)
    A['attack'] = coup(0.8, {       # coup de crocs, la cape s'ecarte
        'torse': rot(0.3, (12, 0, 0), 0.48, (-24, 0, 0)), 'cou': rot(0.3, (12, 0, 0), 0.48, (-14, 0, 0)), 'tete': rot(0.3, (8, 0, 0), 0.48, (22, 0, 0)),
        'machoire': rot(0.3, (-34, 0, 0), 0.44, (-34, 0, 0), 0.52, (4, 0, 0)), 'cape': rot(0.3, (0, 0, 16), 0.5, (0, 0, 8)), 'aile': rot(0.3, (0, -10, 10), 0.5, (0, 14, -14))})
    A['sweep'] = coup(1.6, {        # les ailes s'ouvrent et claquent devant lui (1.1 s)
        'torse': rot(0.7, (12, 0, 0), 0.95, (14, 0, 0), 1.12, (-20, 0, 0)), 'aile': rot(0.7, (0, -26, 14), 0.95, (0, -30, 16), 1.12, (0, 62, -14), 1.3, (0, 56, -10)), 'avant': rot(0.7, (0, -8, 0), 1.12, (0, 30, 0), 1.3, (0, 26, 0)),
        'machoire': rot(0.7, (-24, 0, 0), 1.12, (-10, 0, 0)), 'cuisse': rot(0.95, (0, 0, 0), 1.12, (16, 0, 0), r=(0.95, (0, 0, 0), 1.12, (-14, 0, 0)))})
    A['roar'] = coup(1.8, {         # le cri aveugle : ailes grandes ouvertes, tete projetee en avant
        'torse': rot(0.4, (14, 0, 0), 0.65, (-14, 0, 0), 1.45, (-14, 0, 0)), 'cou': rot(0.4, (10, 0, 0), 0.65, (-6, 0, 0), 1.45, (-6, 0, 0)),
        'tete': rot(0.65, (20, 0, 0), 0.8, (20, 0, 6), 0.95, (20, 0, -6), 1.1, (20, 0, 6), 1.25, (20, 0, -6), 1.45, (20, 0, 0)), 'machoire': rot(0.4, (-10, 0, 0), 0.65, (-38, 0, 0), 1.45, (-38, 0, 0)),
        'oreille': rot(0.4, (0, 0, -10), 0.65, (0, -10, 14), 1.45, (0, -10, 14)), 'aile': rot(0.4, (0, 20, -20), 0.65, (0, -8, 12), 1.05, (0, -8, 16), 1.45, (0, -8, 12))})
    A['death'] = a(2.4, 'hold', {   # il se referme dans sa cape, plie les genoux et bascule en avant
        'cape': rot(0, (0, 0, 0), 0.4, (0, 0, 14), 1.0, (0, 0, 2), 2.4, (0, 0, 5)), 'torse': rot(0, (0, 0, 0), 0.4, (16, 0, 0), 1.0, (-10, 0, 0)), 'cou': rot(0, (0, 0, 0), 0.4, (20, 0, 0), 1.6, (-10, 0, 0)),
        'machoire': rot(0, (0, 0, 0), 0.4, (-34, 0, 0), 2.4, (-20, 0, 0)), 'cuisse': rot(0, (0, 0, 0), 1.0, (46, 0, 6), 1.8, (4, 0, 8)), 'tibia': rot(0, (0, 0, 0), 1.0, (-70, 0, 0), 1.8, (-4, 0, 0)),
        'bassin': {'pos': {0: (0, 0, 0), 1.0: (0, -9, 0), 1.8: (0, -21, 0)}, 'rot': {0: (0, 0, 0), 1.0: (0, 0, 0), 1.8: (-80, 0, 0), 2.4: (-84, 0, 0)}}})
    return A


# ------------------------------------------------------------------ la Pleureuse
def _linceul(T, amp, base=0):
    """Les bandes du linceul flottent, chacune a son rythme (le sens suit leur place autour du corps)."""
    d = {}
    for r in range(2):
        for k in range(8):
            if (r, k) == (1, 3):        # le devant reste ouvert (voir pleureuse.py)
                continue
            g = math.radians(k * 45 + 24 + r * 22)
            cles = {}
            for i in range(9):
                v = base + amp * math.sin(2 * math.pi * (i / 8.0 + k * 0.23 + r * 0.4))
                cles[round(T * i / 8.0, 3)] = (round(-v * math.cos(g), 2), 0, round(v * math.sin(g), 2))
            d['pan%d%d' % (r, k)] = {'rot': cles}
    return d


def pleureuse():
    A = {}
    ouvre = (0, -66, 0)
    A['idle'] = a(4.0, True, dict(_linceul(4.0, 5), **{     # elle flotte, prie, et berce la tete ; le sang goutte
        'root': {'pos': onde(4.0, 1.8, 1)}, 'torse': {'rot': onde(4.0, 2, 0)}, 'cou': fixe((-6, 0, 0)), 'tete': {'rot': onde(4.0, 6, 2, (-6, 0, 2))},
        'long': {'rot': onde(4.0, 3, 2, phase=0.2)}, 'avlong': {'rot': onde(4.0, 5, 0, phase=0.4)}, 'main': rot(0, (0, 0, 0), 1.0, (12, 0, 0), 2.0, (0, 0, 0), 3.0, (-8, 0, 0), 4.0, (0, 0, 0), r=(0, (0, 0, 0), 1.6, (-8, 0, 0), 2.8, (12, 0, 0), 4.0, (0, 0, 0))),
        'echine': {'rot': onde(4.0, 5, 0, phase=0.1)}, 'echine2': {'rot': onde(4.0, 8, 0, phase=-0.1)}, 'voile': {'rot': onde(4.0, 2, 0)}}))
    A['walk'] = a(2.0, True, dict(_linceul(2.0, 6, 10), **{
        'root': {'rot': {0: (-10, 0, 0)}, 'pos': onde(2.0, 1.4, 1)}, 'tete': {'rot': onde(2.0, 4, 2, (6, 0, 0))}, 'long': {'rot': onde(2.0, 5, 0, (-14, 0, 0))}, 'avlong': {'rot': onde(2.0, 6, 0, (-10, 0, 0), phase=0.2)},
        'echine': {'rot': onde(2.0, 5, 0, (-14, 0, 0))}, 'echine2': {'rot': onde(2.0, 8, 0, (-14, 0, 0), phase=-0.15)}, 'voile': {'rot': {0: (-4, 0, 0)}}}))
    A['run'] = a(1.0, True, dict(_linceul(1.0, 7, 20), **{  # elle fond sur sa proie, griffes tendues, masque entrouvert
        'root': {'rot': {0: (-24, 0, 0)}, 'pos': onde(1.0, 1.6, 1)}, 'tete': {'rot': {0: (18, 0, 0)}}, 'long': {'rot': onde(1.0, 5, 0, (14, 0, 14))}, 'avlong': {'rot': onde(1.0, 6, 0, (52, 0, 4), phase=0.2)},
        'main': fixe((10, 0, 0)), 'visage': rot(0, (0, -14, 0), 0.5, (0, -24, 0), 1.0, (0, -14, 0)), 'echine': {'rot': onde(1.0, 6, 0, (-24, 0, 0))}, 'echine2': {'rot': onde(1.0, 9, 0, (-22, 0, 0), phase=-0.15)},
        'voile': {'rot': {0: (-8, 0, 0)}}}))
    A['attack'] = coup(0.8, {
        'torse': rot(0.3, (6, -20, 0), 0.5, (-12, 18, 0)), 'visage': rot(0.3, (0, -40, 0), 0.5, (0, -40, 0)),
        'long': rot(0.3, (0, 0, 0), 0.5, (-10, 0, 0), r=(0.3, (34, 0, 36), 0.5, (20, 0, -6))), 'avlong': rot(0.3, (10, 0, 0), r=(0.3, (86, 0, 0), 0.5, (34, 0, -10))), 'main': rot(0.3, (0, 0, 0), r=(0.3, (-26, 0, 0), 0.5, (24, 0, 0)))})
    A['sweep'] = coup(1.6, {        # les deux grandes mains se levent puis se croisent (1.1 s)
        'root': rot(0.7, (8, 0, 0), 0.95, (8, 0, 0), 1.12, (-18, 0, 0)), 'torse': rot(0.7, (8, 0, 0), 1.12, (-10, 0, 0)), 'visage': rot(0.6, (0, -56, 0), 1.3, (0, -56, 0)),
        'long': rot(0.7, (20, 0, 44), 0.95, (22, 0, 50), 1.12, (24, 0, -18), 1.3, (20, 0, -16)), 'avlong': rot(0.7, (70, 0, 16), 0.95, (76, 0, 18), 1.12, (30, 0, -14)), 'main': rot(0.7, (-24, 0, 0), 1.12, (26, 0, 0))})
    rite = {'visage': rot(0.35, ouvre, 1.3, ouvre), 'langue': pos(0.4, (0, 0, -6), 1.3, (0, 0, -6)), 'torse': rot(0.4, (10, 0, 0), 1.3, (10, 0, 0)), 'tete': rot(0.4, (10, 0, 0), 1.3, (10, 0, 0)),
            'root': pos(0.5, (0, 6, 0), 1.3, (0, 6, 0)), 'long': rot(0.45, (0, 0, 28), 1.3, (0, 0, 30)), 'avlong': rot(0.45, (60, 0, 24), 0.8, (66, 0, 28), 1.3, (60, 0, 24)), 'main': rot(0.45, (30, 0, 0), 1.3, (30, 0, 0)),
            'bras': rot(0.45, (26, 0, 0), 1.3, (26, 0, 0)), 'aureole': rot(0.5, (0, 0, 30), 1.3, (0, 0, 60))}
    A['cast'] = coup(1.6, rite)
    A['summon'] = coup(1.6, rite)
    c = {k: {ch: dict(v) for ch, v in x.items()} for k, x in rite.items()}
    A['rite'] = a(2.0, True, dict(_linceul(2.0, 8, 12), **{ # le rituel dure : elle reste offerte, bras au ciel (on peut l'interrompre)
        'visage': fixe(ouvre), 'langue': {'pos': {0: (0, 0, -6), 0.5: (0, 0, -8), 1.0: (0, 0, -6), 2.0: (0, 0, -6)}}, 'torse': fixe((10, 0, 0)), 'tete': {'rot': onde(2.0, 5, 2, (10, 0, 0))}, 'root': {'pos': onde(2.0, 1.5, 1, (0, 6, 0))},
        'long': {'rot': onde(2.0, 3, 2, (0, 0, 30))}, 'avlong': {'rot': onde(2.0, 5, 0, (62, 0, 26))}, 'main': fixe((30, 0, 0)), 'bras': fixe((26, 0, 0)), 'aureole': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 10), 2.0: (0, 0, 0)}}}))
    A['roar'] = coup(1.8, {         # le sanglot : le masque se fend et elle hurle
        'visage': rot(0.3, (0, -10, 0), 0.55, ouvre, 1.45, ouvre), 'langue': pos(0.55, (0, 0, -8), 1.45, (0, 0, -8)), 'root': rot(0.4, (8, 0, 0), 0.6, (-16, 0, 0), 1.45, (-16, 0, 0)),
        'tete': rot(0.6, (18, 0, 0), 0.8, (18, 0, 7), 1.0, (18, 0, -7), 1.2, (18, 0, 7), 1.45, (18, 0, 0)), 'long': rot(0.4, (0, 0, -8), 0.6, (-16, 0, 26), 1.45, (-16, 0, 26)), 'avlong': rot(0.6, (24, 0, 16), 1.45, (24, 0, 16)), 'main': rot(0.6, (-20, 0, 0), 1.45, (-20, 0, 0))})
    A['death'] = a(2.6, 'hold', dict(_linceul(2.6, 6), **{
        'visage': rot(0, (0, 0, 0), 0.4, ouvre, 1.4, (0, -30, 0), 2.6, (0, -8, 0)), 'root': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.6: (-20, 0, 0), 2.6: (-76, 0, 0)}, 'pos': {0: (0, 0, 0), 0.5: (0, 5, 0), 1.6: (0, -6, 0), 2.6: (0, 4, 0)}},
        'tete': rot(0, (0, 0, 0), 0.5, (26, 0, 0), 1.6, (-24, 0, 14)), 'long': rot(0, (0, 0, 0), 0.5, (0, 0, 34), 1.6, (-30, 0, -10), 2.6, (20, 0, 10)), 'avlong': rot(0, (0, 0, 0), 0.5, (50, 0, 20), 1.6, (0, 0, 0)),
        'echine': rot(0, (0, 0, 0), 1.6, (-10, 0, 0)), 'echine2': rot(0, (0, 0, 0), 1.6, (-20, 0, 0))}))
    return A


# ------------------------------------------------------------------ le Premier-Ne
def ancetre():
    A = {}
    plie = {'ailep': {'rot': onde(5.0, 1.5, 2)}}
    A['idle'] = a(5.0, True, dict(plie, **{     # il respire lourdement ; le pieu bouge avec le coeur ; les chaines tintent
        'torse': {'rot': onde(5.0, 2, 0), 'pos': onde(5.0, 0.4, 1)}, 'cou': rot(0, (0, 0, 0), 1.2, (0, 12, 0), 2.4, (0, 12, 0), 3.2, (0, -12, 0), 4.3, (0, -12, 0), 5.0, (0, 0, 0)), 'machoire': rot(0, (0, 0, 0), 2.4, (0, 0, 0), 2.8, (-8, 0, 0), 3.4, (0, 0, 0), 5.0, (0, 0, 0)),
        'pieu': {'pos': {round(0.25 * i, 2): (0, 0, -0.7 if i % 4 == 1 else 0) for i in range(21)}}, 'aile': {'rot': onde(5.0, 4, 2)}, 'avant': {'rot': onde(5.0, 3, 2, phase=-0.15)},
        'oreille': rot(0, (0, 0, 0), 1.0, (0, 0, 0), 1.1, (0, -10, 6), 1.4, (0, 0, 0), 5.0, (0, 0, 0)), 'chaine_l': {'rot': onde(5.0, 5, 0)}, 'chaine_r': {'rot': onde(5.0, 5, 0, phase=0.4)}}))

    def marche(T, amp, pli, bras, dandine, lourd, torse):
        m = _marche_bipede(T, amp, pli, bras, dandine, lourd, torse)
        m['main'] = rot(0, (bras * 0.6, 0, 0), T / 2, (-bras * 0.6, 0, 0), T, (bras * 0.6, 0, 0), r=(0, (-bras * 0.6, 0, 0), T / 2, (bras * 0.6, 0, 0), T, (-bras * 0.6, 0, 0)))
        m['cercueil'] = {'rot': onde(T, 2, 2)}
        for c in ('chaine_l', 'chaine_r'):
            m[c] = {'rot': onde(T, 16, 0, phase=0.2 if c[-1] == 'l' else 0.7)}
        m['aile'], m['avant'] = {'rot': onde(T, 4, 2)}, {'rot': onde(T, 4, 2, phase=-0.2)}
        m['ailep'] = {'rot': onde(T, 2.5, 2)}
        return m
    A['walk'] = a(1.9, True, marche(1.9, 18, 26, 20, 3, 0.8, 0))
    r = marche(1.0, 28, 40, 34, 4, 1.6, -8)
    r['machoire'], r['cou'] = fixe((-14, 0, 0)), fixe((8, 0, 0))
    A['run'] = a(1.0, True, r)
    griffe = lambda t0, t1, t2: {'torse': rot(t0, (8, 26, 0), t1, (8, 30, 0), t2, (-14, -30, 0)), 'tete': rot(t0, (0, -18, 0), t2, (4, 20, 0)), 'machoire': rot(t0, (-20, 0, 0), t2, (-26, 0, 0)),  # noqa: E731
                                 'bras': rot(t0, (0, 0, 0), r=(t0, (24, 0, 70), t1, (28, 0, 78), t2, (30, 0, -26))), 'avbras': rot(t0, (0, 0, 0), r=(t0, (50, 0, 10), t2, (14, 0, -10))), 'main': rot(t0, (0, 0, 0), r=(t0, (-30, 0, 0), t2, (26, 0, 0)))}
    A['attack'] = coup(0.9, griffe(0.32, 0.36, 0.55))
    A['sweep'] = coup(1.6, griffe(0.7, 0.95, 1.12))
    A['slam'] = coup(1.8, {         # les deux poings au ciel, puis au sol (1.15 s)
        'torse': rot(0.7, (24, 0, 0), 1.0, (26, 0, 0), 1.15, (-26, 0, 0), 1.45, (-26, 0, 0)), 'bassin': pos(0.7, (0, 1, 2), 1.15, (0, -4, -2), 1.45, (0, -4, -2)), 'cou': rot(1.15, (16, 0, 0), 1.45, (16, 0, 0)), 'machoire': rot(0.7, (-28, 0, 0), 1.45, (-18, 0, 0)),
        'bras': rot(0.7, (110, 0, 20), 1.0, (116, 0, 20), 1.15, (36, 0, 0), 1.45, (36, 0, 0)), 'avbras': rot(0.7, (50, 0, 0), 1.0, (54, 0, 0), 1.15, (0, 0, 0)), 'cuisse': rot(1.0, (0, 0, 0), 1.15, (18, 0, 0), 1.45, (18, 0, 0)), 'tibia': rot(1.0, (0, 0, 0), 1.15, (-34, 0, 0), 1.45, (-34, 0, 0))})
    A['roar'] = coup(1.8, {
        'torse': rot(0.4, (-10, 0, 0), 0.7, (18, 0, 0), 1.45, (18, 0, 0)), 'cou': rot(0.4, (-6, 0, 0), 0.7, (6, 0, 0), 1.45, (6, 0, 0)), 'tete': rot(0.7, (8, 0, 0), 0.85, (8, 0, 5), 1.0, (8, 0, -5), 1.15, (8, 0, 5), 1.45, (8, 0, 0)),
        'machoire': rot(0.4, (-6, 0, 0), 0.7, (-34, 0, 0), 1.45, (-34, 0, 0)), 'bras': rot(0.4, (10, 0, -8), 0.7, (-26, 0, 36), 1.45, (-26, 0, 36)), 'avbras': rot(0.7, (18, 0, 22), 1.45, (18, 0, 22)), 'main': rot(0.7, (30, 0, 0), 1.45, (30, 0, 0)),
        'aile': rot(0.4, (0, 30, -30), 0.7, (0, -6, 14), 1.45, (0, -6, 14)), 'avant': rot(0.4, (0, 20, 0), 0.7, (0, 0, 0)), 'ailep': rot(0.7, (0, 0, 12), 1.45, (0, 0, 12))})
    A['reveil'] = {k: v for k, v in A['roar'].items()}
    A['cast'] = coup(1.6, {         # il plonge la main dans sa poitrine et arrache des lames de sang
        'torse': rot(0.45, (-10, 14, 0), 0.8, (14, -20, 0), 1.2, (14, -20, 0)), 'tete': rot(0.45, (-12, 0, 0), 0.8, (10, 14, 0), 1.2, (10, 14, 0)), 'machoire': rot(0.8, (-30, 0, 0), 1.2, (-30, 0, 0)),
        'bras': rot(0.45, (0, 0, 0), r=(0.45, (30, 0, -10), 0.8, (64, 0, 50), 1.2, (64, 0, 50))), 'avbras': rot(0.45, (0, 0, 0), r=(0.45, (74, 0, -30), 0.8, (40, 0, 0), 1.2, (40, 0, 0))), 'pieu': pos(0.45, (0, 0, -2), 0.8, (0, 0, 0))})
    A['summon'] = coup(1.6, {       # il se redresse et le cercueil s'ebranle : les siens repondent
        'torse': rot(0.4, (-24, 0, 0), 1.2, (-24, 0, 0)), 'cercueil': rot(0.4, (6, 0, 5), 0.55, (6, 0, -6), 0.7, (8, 0, 7), 0.85, (8, 0, -7), 1.0, (6, 0, 5), 1.2, (4, 0, 0)), 'cou': rot(0.4, (20, 0, 0), 1.2, (20, 0, 0)),
        'bras': rot(0.4, (10, 0, 8), 1.2, (10, 0, 8)), 'machoire': rot(0.4, (-18, 0, 0), 1.2, (-18, 0, 0))})
    A['leap'] = coup(2.0, {         # il se ramasse, s'eleve d'un battement d'ailes et s'ecrase a 1.25 s
        'bassin': rot(0.5, (-10, 0, 0), 0.75, (6, 0, 0), 1.1, (-20, 0, 0), 1.25, (0, 0, 0), p=(0.5, (0, -7, 0), 0.75, (0, 3, 0), 1.25, (0, -6, 0), 1.6, (0, -3, 0))),
        'cuisse': rot(0.5, (40, 0, 4), 0.75, (-26, 0, 0), 1.1, (30, 0, 6), 1.25, (30, 0, 0)), 'tibia': rot(0.5, (-60, 0, 0), 0.75, (-24, 0, 0), 1.25, (-52, 0, 0)), 'bras': rot(0.5, (-10, 0, 20), 0.75, (40, 0, 40), 1.1, (70, 0, 30), 1.25, (20, 0, 0)),
        'avbras': rot(0.75, (30, 0, 0), 1.1, (50, 0, 0), 1.25, (0, 0, 0)), 'machoire': rot(0.75, (-30, 0, 0), 1.25, (-10, 0, 0)), 'aile': rot(0.5, (0, 0, 34), 0.75, (0, 0, -44), 1.0, (0, 0, 30), 1.25, (0, 0, 10)), 'avant': rot(0.5, (0, 0, 20), 0.75, (0, 0, -26), 1.0, (0, 0, 14)),
        'ailep': rot(0.75, (0, 0, 20), 1.1, (0, 0, 24))})
    A['charge'] = coup(1.8, {       # epaule en avant : la ruee part a 1 s
        'torse': rot(0.5, (14, 0, 0), 0.9, (16, 0, 0), 1.05, (-22, 0, 0), 1.55, (-22, 0, 0)), 'cou': rot(1.05, (16, 0, 0), 1.55, (16, 0, 0)), 'machoire': rot(0.5, (-20, 0, 0), 1.55, (-30, 0, 0)), 'bras': rot(0.5, (-14, 0, 10), 1.05, (50, 0, 14), 1.55, (50, 0, 14)),
        'avbras': rot(0.5, (20, 0, 0), 1.05, (30, 0, 0), 1.55, (30, 0, 0)), 'cuisse': rot(1.0, (10, 0, 0), 1.15, (36, 0, 0), 1.3, (-36, 0, 0), 1.45, (36, 0, 0), 1.6, (-20, 0, 0), r=(1.0, (-10, 0, 0), 1.15, (-36, 0, 0), 1.3, (36, 0, 0), 1.45, (-36, 0, 0), 1.6, (20, 0, 0))),
        'tibia': rot(1.0, (-10, 0, 0), 1.6, (-24, 0, 0)), 'aile': rot(0.9, (0, 0, 14), 1.1, (0, 40, 6), 1.55, (0, 40, 6))})
    A['breath'] = coup(2.5, {       # flot de sang de 0.8 a 2.1 s
        'torse': rot(0.6, (20, 0, 0), 0.8, (-10, 12, 0), 2.1, (-10, -12, 0)), 'cou': rot(0.6, (12, 0, 0), 0.8, (4, 6, 0), 2.1, (4, -6, 0)), 'machoire': rot(0.6, (-10, 0, 0), 0.8, (-38, 0, 0), 2.1, (-38, 0, 0)), 'bras': rot(0.6, (-14, 0, 16), 0.8, (10, 0, 8), 2.1, (10, 0, 8))})
    A['phase'] = a(3.0, False, {    # mi-vie : il s'arrache le pieu du coeur (1.4 s), et ses ailes se dechirent un passage
        'torse': rot(0, (0, 0, 0), 0.5, (-22, 0, 0), 1.2, (-26, 0, 0), 1.5, (22, 0, 0), 2.6, (20, 0, 0), 3.0, (0, 0, 0)), 'cou': rot(0, (0, 0, 0), 0.5, (-14, 0, 0), 1.5, (6, 0, 0), 2.6, (6, 0, 0), 3.0, (0, 0, 0)),
        'machoire': rot(0, (0, 0, 0), 1.2, (-8, 0, 0), 1.5, (-36, 0, 0), 2.6, (-36, 0, 0), 3.0, (0, 0, 0)), 'pieu': pos(0, (0, 0, 0), 0.7, (0, 0, 0), 1.2, (0, 0, -4), 1.45, (0, 0, -14), 3.0, (0, 0, -14)),
        'bras': rot(0, (0, 0, 0), 0.5, (36, 0, -20), 1.2, (36, 0, -20), 1.5, (0, 0, 40), 2.6, (-20, 0, 36), 3.0, (0, 0, 0)), 'avbras': rot(0, (0, 0, 0), 0.5, (60, 0, -20), 1.2, (60, 0, -20), 1.5, (30, 0, 16), 2.6, (20, 0, 20), 3.0, (0, 0, 0)),
        'aile': rot(0, (0, 60, -40), 1.4, (0, 60, -40), 1.7, (0, -8, 18), 2.6, (0, -6, 14), 3.0, (0, 0, 0)), 'avant': rot(0, (0, 40, 0), 1.4, (0, 40, 0), 1.7, (0, 0, 0))})
    A['death'] = a(2.9, 'hold', {   # a genoux, une main au coeur, puis il s'effondre de tout son poids
        'bassin': {'rot': {0: (0, 0, 0), 1.6: (0, 0, 0), 2.2: (-46, 0, 0), 2.9: (-48, 0, 0)}, 'pos': {0: (0, 0, 0), 0.8: (0, -9, 0), 1.6: (0, -9, 0), 2.2: (0, -17, 0), 2.9: (0, -17, 0)}},
        'cuisse': rot(0, (0, 0, 0), 0.8, (20, 0, 0), 1.6, (20, 0, 0), 2.2, (-20, 0, 14)), 'tibia': rot(0, (0, 0, 0), 0.8, (-70, 0, 0), 2.2, (-10, 0, 0)), 'torse': rot(0, (0, 0, 0), 0.4, (18, 0, 0), 0.9, (-12, 0, 0), 2.2, (0, 0, 0)),
        'cou': rot(0, (0, 0, 0), 0.4, (14, 0, 0), 1.6, (-10, 0, 0), 2.2, (24, 10, 0)), 'machoire': rot(0, (0, 0, 0), 0.4, (-36, 0, 0), 2.9, (-20, 0, 0)), 'bras': rot(0, (0, 0, 0), 0.8, (10, 0, 10), 2.2, (60, 0, 40), r=(0, (0, 0, 0), 0.8, (36, 0, -20), 1.6, (36, 0, -20), 2.2, (30, 0, 30))),
        'avbras': rot(0, (0, 0, 0), r=(0, (0, 0, 0), 0.8, (60, 0, -20), 1.6, (60, 0, -20), 2.2, (20, 0, 0))), 'aile': rot(0, (0, 0, 0), 0.8, (0, 0, -30), 2.2, (0, 20, -20)), 'avant': rot(0, (0, 0, 0), 2.2, (0, 10, -14))})
    return agrandi(A, 2.0)


TOUTES = {'rampant': rampant, 'veilleur': veilleur, 'pleureuse': pleureuse, 'premier_ne': ancetre}
