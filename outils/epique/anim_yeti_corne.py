"""Animations du yeti cyclope (conventions : anims.py).  L'oeil cligne en etirant la paupiere (echelle en y)."""
from anim_epique import a, onde


def miroir(s, v):
    return v if s == 'l' else (v[0], -v[1], -v[2])


def doigts(o, plie, ecart=0, cotes=None):
    """Doigts plies de facon fixe (plie en degres par phalange) ; cotes : une seule main ('l' ou 'r')."""
    for k in range(1, 5):
        for p in 'abc':
            r = ((2.5 - k) * ecart if p == 'a' else 0, 0, -plie * (0.5 if p == 'a' else 1))
            if cotes:
                o['doigt%d%s_%s' % (k, p, cotes)] = {'rot': miroir(cotes, r)}
            else:
                o['doigt%d%s' % (k, p)] = {'rot': r}


def pianote(o, L, moy, amp, n=16, cycles=1):
    """Les doigts se referment l'un apres l'autre."""
    for k in range(1, 5):
        for p, m in (('a', 0.5), ('b', 1.0), ('c', 1.0)):
            o['doigt%d%s' % (k, p)] = {'rot': onde(L, (0, 0, -moy * m), (0, 0, -amp * m), 0.09 * k, n=n, cycles=cycles)}


def cligne(d, temps):
    s = {0.0: 1.0}
    for t in temps:
        s.update({t: 1.0, t + 0.08: 3.9, t + 0.16: 3.9, t + 0.26: 1.0})
    s[d['animation_length']] = 1.0
    d['bones'].setdefault('paupiere', {})['scale'] = {'%.2f' % t: {'vector': [1, v, 1]} for t, v in sorted(s.items())}
    return d


def pas(L, amp, balance, penche):
    o = {
        'bassin': {'rot': onde(L, (0, 0, 0), (0, 5, 2.4)), 'pos': onde(L, (0, 0.2, 0), (0, 0.7, 0), 0.1, cycles=2, n=12)},
        'torse': {'rot': onde(L, (penche, 0, 0), (0, -8, -3))},
        'cou': {'rot': onde(L, (-penche * 0.7, 0, 0), (0, 4, 1.5))},
        'tete': {'rot': onde(L, (0, 0, 0), (1.8, 0, 0), 0.15, cycles=2, n=12)},
        'cuisse': {'rot': onde(L, (4, 0, 0), (amp, 0, 0)), 'rot_r': onde(L, (4, 0, 0), (-amp, 0, 0))},
        'tibia': {'rot': onde(L, (-amp * 0.7, 0, 0), (amp * 0.7, 0, 0), 0.4), 'rot_r': onde(L, (-amp * 0.7, 0, 0), (amp * 0.7, 0, 0), 0.9)},
        'pied': {'rot': onde(L, (amp * 0.2, 0, 0), (-amp * 0.5, 0, 0), 0.05), 'rot_r': onde(L, (amp * 0.2, 0, 0), (-amp * 0.5, 0, 0), 0.55)},
        'bras': {'rot': onde(L, (4, 0, 2), (-balance, 0, 2), 0.04), 'rot_r': onde(L, (4, 0, -2), (balance, 0, 2), 0.04)},
        'avbras': {'rot': onde(L, (10, 0, 0), (-balance * 0.4, 0, 0), 0.12), 'rot_r': onde(L, (10, 0, 0), (balance * 0.4, 0, 0), 0.12)},
        'main': {'rot': onde(L, (0, 0, 0), (-10, 0, 0), 0.22), 'rot_r': onde(L, (0, 0, 0), (10, 0, 0), 0.22)},
        'oreille': {'rot': onde(L, (0, 0, -4), (0, 0, 7), 0.2, cycles=2, n=12)},
    }
    doigts(o, 10)
    return o


def griffe(s):
    """Grand coup de la main s : elle s'arme derriere la tete, puis balaie (touche a 0,45 s)."""
    v = 'r' if s == 'l' else 'l'
    q = lambda *r: miroir(s, r)
    o = {
        'torse': {'rot': {0: (0, 0, 0), 0.26: q(6, -22, 0), 0.45: q(-20, 22, 0), 0.6: q(-20, 24, 0), 0.95: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.26: q(-2, 16, 0), 0.45: q(12, -14, 0), 0.95: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.26: (-24, 0, 0), 0.6: (-20, 0, 0), 0.95: (0, 0, 0)}},
        'bras_' + s: {'rot': {0: (0, 0, 0), 0.26: q(134, 0, 40), 0.45: q(62, 0, -8), 0.6: q(34, 0, -22), 0.95: (0, 0, 0)}},
        'avbras_' + s: {'rot': {0: (0, 0, 0), 0.26: q(44, 0, 0), 0.45: q(12, 0, 0), 0.6: q(24, 0, 0), 0.95: (0, 0, 0)}},
        'main_' + s: {'rot': {0: (0, 0, 0), 0.26: q(-26, 0, 0), 0.45: q(22, 0, 0), 0.95: (0, 0, 0)}},
        'bras_' + v: {'rot': {0: (0, 0, 0), 0.26: miroir(v, (-14, 0, 12)), 0.45: miroir(v, (-34, 0, 18)), 0.95: (0, 0, 0)}},
        'cuisse_' + s: {'rot': {0: (0, 0, 0), 0.26: (-10, 0, 0), 0.45: (18, 0, 0), 0.95: (0, 0, 0)}},
        'tibia_' + s: {'rot': {0: (0, 0, 0), 0.26: (-6, 0, 0), 0.45: (-16, 0, 0), 0.95: (0, 0, 0)}},
        'bassin': {'pos': {0: (0, 0, 0), 0.26: (0, 0, 2), 0.45: (0, 0, -5), 0.95: (0, 0, 0)}},
    }
    doigts(o, 14, 9, s)
    return o


def yeti(e):
    A = {}
    idle = {
        'torse': {'rot': onde(8, (0, 0, 0), (1.4, 0, 0), cycles=2, n=16), 'pos': onde(8, (0, 0, 0), (0, 0.25, 0), cycles=2, n=16)},
        'cou': {'rot': {0: (0, 0, 0), 2.0: (2, 16, 0), 3.4: (2, 16, 0), 4.4: (-3, -14, 0), 6.2: (-3, -14, 0), 8: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 2.0: (0, 10, 3), 3.4: (-4, 12, 3), 4.4: (2, -10, -3), 6.2: (4, -12, -3), 8: (0, 0, 0)}},
        'machoire': {'rot': onde(8, (-3, 0, 0), (-3, 0, 0), cycles=2, n=16)},
        'bras': {'rot': onde(8, (0, 0, 0), (2, 0, 1.5), 0.1, cycles=2, n=16)}, 'avbras': {'rot': onde(8, (2, 0, 0), (2, 0, 0), 0.2, cycles=2, n=16)},
        'oreille': {'rot': {0: (0, 0, 0), 2.6: (0, 0, 0), 2.7: (0, 0, 16), 2.85: (0, 0, 0), 3.0: (0, 0, 12), 3.2: (0, 0, 0), 8: (0, 0, 0)}},
    }
    pianote(idle, 8, 8, 7, cycles=2)
    A['idle'] = cligne(a(8.0, True, idle, None, e), (1.6, 3.9, 4.3, 6.8))
    guet = {                                                          # il observe : buste bas, tete penchee, sans cligner, les doigts pianotent
        'torse': {'rot': onde(5, (-12, 0, 0), (1, 0, 0))}, 'cou': {'rot': onde(5, (10, 0, 0), (1, 0, 0), 0.2)},
        'tete': {'rot': {0: (2, 0, 0), 1.2: (2, 0, 13), 2.6: (2, 0, 13), 3.4: (2, 0, -11), 4.5: (2, 0, -11), 5: (2, 0, 0)}},
        'bras': {'rot': onde(5, (18, 0, 6), (2, 0, 1))}, 'avbras': {'rot': onde(5, (16, 0, 0), (2, 0, 0), 0.2)},
        'main': {'rot': onde(5, (-8, 0, 0), (4, 0, 0), 0.3)}, 'oreille': {'rot': (0, 0, 14)},
    }
    pianote(guet, 5, 14, 14, n=20, cycles=3)
    A['guet'] = cligne(a(5.0, True, guet, None, e), (3.0,))
    A['walk'] = cligne(a(1.5, True, pas(1.5, 24, 18, -5), None, e), (0.7,))
    A['sprint'] = a(0.84, True, pas(0.84, 36, 34, -16), None, e)
    A['swim'] = a(1.6, True, dict(pas(1.6, 20, 30, -10), bras={'rot': onde(1.6, (50, 0, 16), (28, 0, 8)), 'rot_r': onde(1.6, (50, 0, -16), (-28, 0, 8))}), None, e)
    A['griffe_l'], A['griffe_r'] = a(0.95, False, griffe('l'), None, e), a(0.95, False, griffe('r'), None, e)
    cri = {                                                           # il se redresse, bras ouverts, et hurle
        'torse': {'rot': {0: (0, 0, 0), 0.3: (-10, 0, 0), 0.55: (12, 0, 0), 1.3: (12, 0, 0), 1.6: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.3: (-8, 0, 0), 0.55: (10, 0, 0), 1.3: (10, 0, 0), 1.6: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.55: (12, 0, 0), 0.7: (12, 0, 4), 0.85: (12, 0, -4), 1.0: (12, 0, 4), 1.15: (12, 0, -4), 1.3: (12, 0, 0), 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-6, 0, 0), 0.55: (-38, 0, 0), 1.3: (-38, 0, 0), 1.6: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (20, 0, -6), 0.55: (24, 0, 62), 1.3: (24, 0, 66), 1.6: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.55: (30, 0, 26), 1.3: (30, 0, 26), 1.6: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.55: (0, 0, 24), 1.3: (0, 0, 24), 1.6: (0, 0, 0)}},
    }
    doigts(cri, -4, 10)
    A['cri'] = a(1.6, False, cri, None, e)
    saisie = {                                                        # les deux mains se referment (0,5 s), levent la proie, puis la jettent (1,2 s)
        'torse': {'rot': {0: (0, 0, 0), 0.25: (6, 0, 0), 0.5: (-22, 0, 0), 0.8: (6, 0, 0), 1.05: (10, 0, 0), 1.2: (-16, 0, 0), 1.6: (0, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 0.8: (-4, 0, 0), 1.05: (-6, 0, 0), 1.2: (10, 0, 0), 1.6: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.5: (-10, 0, 0), 0.8: (-30, 0, 0), 1.2: (-34, 0, 0), 1.6: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.25: (50, 0, 30), 0.5: (62, 0, -10), 0.8: (78, 0, -12), 1.05: (92, 0, -12), 1.2: (66, 0, 14), 1.6: (0, 0, 0)}},
        'avbras': {'rot': {0: (0, 0, 0), 0.25: (10, 0, 0), 0.5: (12, 0, -10), 0.8: (22, 0, -12), 1.05: (30, 0, -12), 1.2: (4, 0, 0), 1.6: (0, 0, 0)}},
    }
    for k in range(1, 5):
        for p, m in (('a', 0.5), ('b', 1), ('c', 1)):
            r = (2.5 - k) * 8 if p == 'a' else 0
            saisie['doigt%d%s' % (k, p)] = {'rot': {0: (0, 0, 0), 0.3: (r, 0, 6 * m), 0.5: (0, 0, -38 * m), 1.05: (0, 0, -38 * m), 1.2: (r, 0, 6 * m), 1.6: (0, 0, 0)}}
    A['saisie'] = a(1.6, False, saisie, None, e)
    A['death'] = a(1.0, 'hold', {                                     # il ploie les genoux puis s'abat face contre terre
        'root': {'rot': {0: (0, 0, 0), 0.35: (-10, 0, 0), 0.8: (-86, 0, 0), 1.0: (-86, 0, 0)}, 'pos': {0: (0, 0, 0), 0.35: (0, -2, 0), 0.8: (0, 10, 12), 1.0: (0, 10, 12)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.35: (26, 0, 0), 0.8: (-4, 0, 6), 1.0: (-4, 0, 6)}}, 'tibia': {'rot': {0: (0, 0, 0), 0.35: (-46, 0, 0), 0.8: (-6, 0, 0), 1.0: (-6, 0, 0)}},
        'pied': {'rot': {0: (0, 0, 0), 0.8: (-60, 0, 0), 1.0: (-60, 0, 0)}},
        'cou': {'rot': {0: (0, 0, 0), 0.35: (8, 0, 0), 0.8: (44, 0, 0), 1.0: (44, 0, 0)}}, 'tete': {'rot': {0: (0, 0, 0), 0.35: (0, 0, 0), 0.8: (30, 0, 10), 1.0: (30, 0, 10)}}, 'machoire': {'rot': {0: (0, 0, 0), 0.35: (-24, 0, 0), 1.0: (-8, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.35: (20, 0, 20), 0.8: (168, 0, 24), 1.0: (168, 0, 24)}},
    }, None, e)
    A['death']['bones']['paupiere'] = {'scale': {'0.00': {'vector': [1, 1, 1]}, '0.60': {'vector': [1, 1, 1]}, '1.00': {'vector': [1, 3.9, 1]}}}
    return A
