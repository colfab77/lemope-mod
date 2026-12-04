"""Animations du clan porcin.

- troupes() : celles des fennecs et des rats (memes noms d'os), avec un repos lourd (souffle, groin qui renifle),
  une marche pesante qui se dandine, un cri de guerre et un lancer de harpon ;
- quadrupede() : sanglier de guerre et mastodonte (marche en diagonale, galop, coup de defenses, cri, mort) ;
- traineau() : les deux sangliers galopent, le traineau tangue.
"""
import outils_porcins  # noqa: F401
from anims import anim
import anim_fennec

SIDED = ['cuisse', 'tibia', 'pied', 'bras', 'avbras', 'main', 'oreille', 'epaule', 'avpatte', 'patte']


def a(length, loop, bones, sided=None):
    return anim(length, loop, bones, sided or SIDED)


def troupes():
    A = anim_fennec.build()
    A['idle'] = a(4.0, True, {
        'bassin': {'pos': {0: (0, 0, 0), 2.0: (0, -0.3, 0), 4.0: (0, 0, 0)}},
        'torse': {'rot': {0: (2, 0, 0), 2.0: (-2, 0, 0), 4.0: (2, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.4: (-6, 0, 0), 0.55: (-2, 0, 0), 0.7: (-6, 0, 0), 0.85: (0, 0, 0), 2.4: (2, -14, 0), 3.2: (2, -14, 0), 4.0: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 2.0: (0, 0, 0), 2.15: (-10, 0, 0), 2.4: (0, 0, 0), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.4: (0, 0, 0), 1.5: (-14, 0, 10), 1.7: (0, 0, 0), 4.0: (0, 0, 0)}},
        'bras': {'rot': {0: (2, 0, 4), 2.0: (0, 0, 6), 4.0: (2, 0, 4)}},
        'avbras': {'rot': {0: (-10, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 1.0: (0, 20, 0), 2.0: (0, -20, 0), 3.0: (0, 20, 0), 4.0: (0, 0, 0)}},
    })
    T, h, q = 1.1, 0.55, 0.275
    A['walk'] = a(T, True, {
        'bassin': {'pos': {0: (0, -0.5, 0), q: (0, 0.2, 0), h: (0, -0.5, 0), h + q: (0, 0.2, 0), T: (0, -0.5, 0)},
                   'rot': {0: (0, 5, 4), h: (0, -5, -4), T: (0, 5, 4)}},
        'torse': {'rot': {0: (2, -4, -3), h: (2, 4, 3), T: (2, -4, -3)}},
        'tete': {'rot': {0: (4, 3, 0), h: (4, -3, 0), T: (4, 3, 0)}},
        'cuisse': {'rot': {0: (22, 0, 0), h: (-18, 0, 0), T: (22, 0, 0)}, 'rot_r': {0: (-18, 0, 0), h: (22, 0, 0), T: (-18, 0, 0)}},
        'tibia': {'rot': {0: (-4, 0, 0), 0.7: (-30, 0, 0), 0.9: (-10, 0, 0), T: (-4, 0, 0)},
                  'rot_r': {0: (-4, 0, 0), 0.15: (-30, 0, 0), 0.4: (-10, 0, 0), h: (-4, 0, 0), T: (-4, 0, 0)}},
        'pied': {'rot': {0: (-12, 0, 0), h: (16, 0, 0), T: (-12, 0, 0)}, 'rot_r': {0: (16, 0, 0), h: (-12, 0, 0), T: (16, 0, 0)}},
        'bras': {'rot': {0: (-12, 0, 6), h: (12, 0, 6), T: (-12, 0, 6)}, 'rot_r': {0: (6, 0, 6), h: (-6, 0, 6), T: (6, 0, 6)}},
        'avbras': {'rot': {0: (-12, 0, 0)}},
    })
    # cri de guerre : il se redresse, leve les bras, gueule ouverte vers le ciel
    A['cri'] = a(1.4, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.3: (-14, 0, 0), 1.1: (-14, 0, 0), 1.4: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.3: (-30, 0, 0), 1.1: (-30, 0, 0), 1.4: (0, 0, 0)}},
        'machoire': {'rot': {0: (0, 0, 0), 0.3: (-35, 0, 0), 1.1: (-35, 0, 0), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 0.3: (150, 0, 30), 1.1: (150, 0, 30), 1.4: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 0.3: (20, 0, -20), 1.1: (20, 0, -20), 1.4: (0, 0, 0)}},
    })
    # lancer de harpon : armer derriere (0,35 s), lancer a 0,5 s (le projectile part a ce moment-la, voir PorcinEntity.Lanceur)
    A['tir'] = a(1.4, False, {
        'torse': {'rot': {0: (0, 0, 0), 0.35: (-10, 30, 0), 0.5: (18, -20, 0), 0.75: (10, -10, 0), 1.4: (0, 0, 0)}},
        'bras': {'rot': {0: (0, 0, 0), 1.4: (0, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 0.35: (150, 20, -10), 0.5: (80, 0, 0), 0.75: (40, 0, 0), 1.4: (0, 0, 0)}},
        'arme': {'rot': {0: (0, 0, 0), 0.35: (-20, 0, 0), 0.5: (70, 0, 0), 0.55: (70, 0, 0), 1.4: (0, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 0.5: (20, 0, 0), 1.4: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.5: (-20, 0, 0), 1.4: (0, 0, 0)}},
    })
    # l'arme suit le coup : le poignet casse vers l'avant a l'impact (la lame frappe, pas le poing)
    for nom, t1, t2 in (('attack_marteau', 0.4, 0.6), ('attack', None, None)):
        an = A[nom]
        L = an['animation_length']
        if t1 is None:
            t1, t2 = L * 0.35, L * 0.55
        for os_ in ('arme', 'arme_g'):
            an['bones'][os_] = {'rotation': {
                '0.00': {'vector': [0, 0, 0], 'easing': 'easeInOutSine'},
                '%.2f' % t1: {'vector': [35, 0, 0], 'easing': 'easeInOutSine'},
                '%.2f' % t2: {'vector': [-45, 0, 0], 'easing': 'easeInOutSine'},
                '%.2f' % L: {'vector': [0, 0, 0], 'easing': 'easeInOutSine'}}}
    return A


# ====================================================================== quadrupedes (sanglier, mastodonte)
def _pas(T, amp, lev, pre='', sol=0.0):
    """Marche en diagonale : avant gauche + arriere droite ensemble."""
    A_ = {0: (amp, 0, 0), T / 2: (-amp, 0, 0), T: (amp, 0, 0)}
    B_ = {0: (-amp, 0, 0), T / 2: (amp, 0, 0), T: (-amp, 0, 0)}
    PA = {0: (0, 0, 0), T / 4: (-lev, 0, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}           # le bas de la patte se plie en avancant
    PB = {0: (0, 0, 0), T / 2: (0, 0, 0), 3 * T / 4: (-lev, 0, 0), T: (0, 0, 0)}
    return {
        pre + 'epaule': {'rot': B_, 'rot_r': A_}, pre + 'cuisse': {'rot': A_, 'rot_r': B_},
        pre + 'avpatte': {'rot': {k: (-v[0], 0, 0) for k, v in PB.items()}, 'rot_r': {k: (-v[0], 0, 0) for k, v in PA.items()}},
        pre + 'tibia': {'rot': PA, 'rot_r': PB},
    }


def quadrupede(lourd=False, trompe=False):
    A = {}
    pre = ''
    sided = SIDED
    idle = {
        'corps': {'pos': {0: (0, 0, 0), 2.0: (0, -0.4 if lourd else -0.25, 0), 4.0: (0, 0, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 0.5: (6, 0, 0), 0.7: (0, 0, 0), 0.9: (6, 0, 0), 1.1: (0, 0, 0), 2.6: (0, 12, 0), 3.4: (0, 12, 0), 4.0: (0, 0, 0)}},
        'oreille': {'rot': {0: (0, 0, 0), 1.8: (0, 0, 0), 1.9: (0, -20, 10), 2.1: (0, 0, 0), 4.0: (0, 0, 0)}},
        'queue1': {'rot': {0: (0, 0, 0), 1.0: (0, 24, 0), 2.0: (0, -24, 0), 3.0: (0, 18, 0), 4.0: (0, 0, 0)}},
    }
    if trompe:
        idle.update({'trompe2': {'rot': {0: (0, 0, 0), 2.0: (-10, 6, 0), 4.0: (0, 0, 0)}},
                     'trompe3': {'rot': {0: (0, 0, 0), 2.0: (-16, 8, 0), 4.0: (0, 0, 0)}},
                     'trompe4': {'rot': {0: (0, 0, 0), 2.0: (-24, 10, 0), 4.0: (0, 0, 0)}}})
    A['idle'] = a(4.0, True, idle, sided)
    T = 1.6 if lourd else 1.1
    w = _pas(T, 16 if lourd else 22, 18 if lourd else 26)
    w['corps'] = {'rot': {0: (0, 0, -2), T / 2: (0, 0, 2), T: (0, 0, -2)}, 'pos': {0: (0, 0, 0), T / 4: (0, 0.6, 0), T / 2: (0, 0, 0), 3 * T / 4: (0, 0.6, 0), T: (0, 0, 0)}}
    w['tete'] = {'rot': {0: (-2, 0, 0), T / 4: (2, 0, 0), T / 2: (-2, 0, 0), 3 * T / 4: (2, 0, 0), T: (-2, 0, 0)}}
    if trompe:
        w['trompe3'] = {'rot': {0: (6, 0, 0), T / 2: (-6, 0, 0), T: (6, 0, 0)}}
        w['trompe4'] = {'rot': {0: (10, 0, 0), T / 2: (-10, 0, 0), T: (10, 0, 0)}}
    A['walk'] = a(T, True, w, sided)
    # course : galop (les pattes avant ensemble, puis les arriere), le corps bascule
    T = 1.0 if lourd else 0.6
    g = 26 if lourd else 36
    av = {0: (g, 0, 0), T / 2: (-g, 0, 0), T: (g, 0, 0)}
    ar = {0: (-g, 0, 0), T / 2: (g, 0, 0), T: (-g, 0, 0)}
    dec = lambda d, f: {k: (v[0] * f, 0, 0) for k, v in d.items()}  # noqa: E731
    r = {
        'epaule': {'rot': av, 'rot_r': dec(av, 0.8)}, 'cuisse': {'rot': ar, 'rot_r': dec(ar, 0.8)},
        'avpatte': {'rot': {0: (0, 0, 0), T / 4: (30, 0, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}},
        'tibia': {'rot': {0: (0, 0, 0), 3 * T / 4: (-30, 0, 0), T: (0, 0, 0)}},
        'corps': {'rot': {0: (-4, 0, 0), T / 2: (4, 0, 0), T: (-4, 0, 0)}, 'pos': {0: (0, 0, 0), T / 4: (0, 2.0, 0), T / 2: (0, 0, 0), 3 * T / 4: (0, 1.0, 0), T: (0, 0, 0)}},
        'tete': {'rot': {0: (6, 0, 0), T / 2: (-4, 0, 0), T: (6, 0, 0)}},
        'oreille': {'rot': {0: (30, 0, -10)}},
        'queue1': {'rot': {0: (-30, 0, 0)}},
    }
    A['run'] = a(T, True, r, sided)
    # coup de defenses : tete baissee, puis relevee d'un coup sec vers le haut et le cote
    att = {
        'tete': {'rot': {0: (0, 0, 0), 0.3: (22, 0, 0), 0.5: (-30, -14, 10), 0.8: (0, 0, 0)}},
        'corps': {'pos': {0: (0, 0, 0), 0.3: (0, -1, 2), 0.5: (0, 0.5, -4), 0.8: (0, 0, 0)}},
        'epaule': {'rot': {0: (0, 0, 0), 0.3: (-12, 0, 0), 0.5: (14, 0, 0), 0.8: (0, 0, 0)}},
    }
    if not trompe:
        att['machoire'] = {'rot': {0: (0, 0, 0), 0.4: (-18, 0, 0), 0.7: (0, 0, 0)}}
    A['attack'] = a(0.8, False, att, sided)
    # cri : il se cabre a demi et barrit (mastodonte) ou grogne en grattant le sol (sanglier)
    if trompe:
        cri = {
            'corps': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.3: (-14, 0, 0), 1.8: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 0.5: (0, 3, 0), 1.3: (0, 3, 0), 1.8: (0, 0, 0)}},
            'epaule': {'rot': {0: (0, 0, 0), 0.5: (30, 0, 0), 1.3: (30, 0, 0), 1.8: (0, 0, 0)}},
            'avpatte': {'rot': {0: (0, 0, 0), 0.5: (-40, 0, 0), 1.3: (-40, 0, 0), 1.8: (0, 0, 0)}},
            'cuisse': {'rot': {0: (0, 0, 0), 0.5: (14, 0, 0), 1.3: (14, 0, 0), 1.8: (0, 0, 0)}},
            'tete': {'rot': {0: (0, 0, 0), 0.5: (-14, 0, 0), 1.3: (-14, 0, 0), 1.8: (0, 0, 0)}},
            'trompe1': {'rot': {0: (0, 0, 0), 0.5: (-50, 0, 0), 1.3: (-50, 0, 0), 1.8: (0, 0, 0)}},
            'trompe2': {'rot': {0: (0, 0, 0), 0.5: (-40, 0, 0), 1.3: (-40, 0, 0), 1.8: (0, 0, 0)}},
            'trompe3': {'rot': {0: (0, 0, 0), 0.5: (-30, 0, 0), 1.3: (-30, 0, 0), 1.8: (0, 0, 0)}},
            'trompe4': {'rot': {0: (0, 0, 0), 0.5: (-30, 0, 0), 1.3: (-30, 0, 0), 1.8: (0, 0, 0)}},
            'oreille': {'rot': {0: (0, 0, 0), 0.5: (0, -40, 0), 1.3: (0, -40, 0), 1.8: (0, 0, 0)}},
        }
        A['cri'] = a(1.8, False, cri, sided)
    else:
        cri = {
            'tete': {'rot': {0: (0, 0, 0), 0.3: (16, 0, 0), 0.5: (10, 0, 0), 0.7: (16, 0, 0), 0.9: (10, 0, 0), 1.2: (0, 0, 0)}},
            'machoire': {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 0.9: (-20, 0, 0), 1.2: (0, 0, 0)}},
            'epaule': {'rot': {0: (0, 0, 0), 0.3: (20, 0, 0), 0.5: (-14, 0, 0), 0.7: (20, 0, 0), 0.9: (-14, 0, 0), 1.2: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
            'oreille': {'rot': {0: (0, 0, 0), 0.3: (30, 0, -20), 0.9: (30, 0, -20), 1.2: (0, 0, 0)}},
            'queue1': {'rot': {0: (0, 0, 0), 0.2: (-50, 0, 0), 1.0: (-50, 0, 0), 1.2: (0, 0, 0)}},
        }
        A['cri'] = a(1.2, False, cri, sided)
    A['death'] = a(1.4, 'hold', {
        'corps': {'rot': {0: (0, 0, 0), 0.8: (0, 0, 70), 1.4: (0, 0, 86)}, 'pos': {0: (0, 0, 0), 1.4: (0, -12 if lourd else -6, 0)}},
        'tete': {'rot': {0: (0, 0, 0), 1.4: (14, 0, 10)}},
        'epaule': {'rot': {0: (0, 0, 0), 1.4: (20, 0, 0)}},
        'cuisse': {'rot': {0: (0, 0, 0), 1.4: (-16, 0, 0)}},
    }, sided)
    return A


# ====================================================================== traineau
def traineau(prefixes):
    sided = SIDED + [p + n for p in prefixes for n in ('epaule', 'avpatte', 'cuisse', 'tibia', 'oreille')]
    A = {}

    def attelage(T, g, lev, galop=False):
        out = {}
        for i, p in enumerate(prefixes):
            if galop:
                d = 0.08 * i
                av = {0: (g, 0, 0), T / 2: (-g, 0, 0), T: (g, 0, 0)}
                ar = {0: (-g, 0, 0), T / 2: (g, 0, 0), T: (-g, 0, 0)}
                out[p + 'epaule'] = {'rot': av, 'rot_r': {k: (v[0] * 0.8, 0, 0) for k, v in av.items()}}
                out[p + 'cuisse'] = {'rot': ar, 'rot_r': {k: (v[0] * 0.8, 0, 0) for k, v in ar.items()}}
                out[p + 'avpatte'] = {'rot': {0: (0, 0, 0), T / 4: (30, 0, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}}
                out[p + 'tibia'] = {'rot': {0: (0, 0, 0), 3 * T / 4: (-30, 0, 0), T: (0, 0, 0)}}
                out[p + 'corps'] = {'pos': {0: (0, 0, 0), T / 4 + d: (0, 1.6, 0), T / 2: (0, 0, 0), T: (0, 0, 0)}, 'rot': {0: (-3, 0, 0), T / 2: (3, 0, 0), T: (-3, 0, 0)}}
                out[p + 'oreille'] = {'rot': {0: (30, 0, -10)}}
            else:
                out.update(_pas(T, g, lev, pre=p))
                out[p + 'corps'] = {'pos': {0: (0, 0, 0), T / 4: (0, 0.5, 0), T / 2: (0, 0, 0), 3 * T / 4: (0, 0.5, 0), T: (0, 0, 0)}}
            out[p + 'tete'] = {'rot': {0: (-3, 0, 0), T / 2: (3, 0, 0), T: (-3, 0, 0)}}
        return out

    idle = {}
    for i, p in enumerate(prefixes):
        idle[p + 'tete'] = {'rot': {0: (0, 0, 0), 1.0 + i: (8, 6 - 12 * i, 0), 2.0 + i: (0, 0, 0), 4.0: (0, 0, 0)}}
        idle[p + 'corps'] = {'pos': {0: (0, 0, 0), 2.0: (0, -0.3, 0), 4.0: (0, 0, 0)}}
        idle[p + 'queue1'] = {'rot': {0: (0, 0, 0), 1.0: (0, 20, 0), 2.0: (0, -20, 0), 4.0: (0, 0, 0)}}
    idle['banniere'] = {'rot': {0: (0, 0, 0), 2.0: (0, 0, 2), 4.0: (0, 0, 0)}}
    A['idle'] = a(4.0, True, idle, sided)
    w = attelage(1.1, 22, 26)
    w['chassis'] = {'rot': {0: (0, 0, -1), 0.55: (0, 0, 1), 1.1: (0, 0, -1)}}
    w['banniere'] = {'rot': {0: (0, 0, -3), 0.55: (0, 0, 3), 1.1: (0, 0, -3)}}
    A['walk'] = a(1.1, True, w, sided)
    r = attelage(0.6, 36, 30, galop=True)
    r['chassis'] = {'rot': {0: (0, 0, -2), 0.3: (0, 0, 2), 0.6: (0, 0, -2)}, 'pos': {0: (0, 0, 0), 0.15: (0, 0.6, 0), 0.3: (0, 0, 0), 0.45: (0, 0.6, 0), 0.6: (0, 0, 0)}}
    r['banniere'] = {'rot': {0: (6, 0, -4), 0.3: (10, 0, 4), 0.6: (6, 0, -4)}}
    A['run'] = a(0.6, True, r, sided)
    att = {}
    for p in prefixes:
        att[p + 'tete'] = {'rot': {0: (0, 0, 0), 0.3: (22, 0, 0), 0.5: (-30, 0, 0), 0.8: (0, 0, 0)}}
    A['attack'] = a(0.8, False, att, sided)
    cri = {}
    for p in prefixes:
        cri[p + 'tete'] = {'rot': {0: (0, 0, 0), 0.3: (-20, 0, 0), 1.0: (-20, 0, 0), 1.2: (0, 0, 0)}}
        cri[p + 'machoire'] = {'rot': {0: (0, 0, 0), 0.3: (-24, 0, 0), 1.0: (-24, 0, 0), 1.2: (0, 0, 0)}}
    A['cri'] = a(1.2, False, cri, sided)
    A['death'] = a(1.0, 'hold', {'chassis': {'rot': {0: (0, 0, 0), 1.0: (0, 0, 24)}}}, sided)
    return A
