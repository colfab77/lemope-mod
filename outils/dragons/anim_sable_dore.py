"""Animations du Dragon de Sable dore : corps et queue du Dragon des Dunes (anim_sable), mais quatre longs bras-ailes
segmentes, termines par des mains palmees en eventail. Il ne se pose jamais : au repos il se tient en l'air,
les bras leves vers le haut et l'exterieur (la paire avant haute, l'arriere plus basse)."""
import math
import anim_sable
from anims import anim
from sable_dore import DOIGTS

PAIRES = 'AB'
SIDED = tuple('ail%s%d' % (p, i) for p in PAIRES for i in (1, 2, 3)) + \
    tuple('ail%sr%d' % (p, j) for p in PAIRES for j in range(len(DOIGTS)))

# (cote gauche) pour bras, avant-bras, main : (roulis : la main se tourne, + vers le bas ; lacet + vers l'avant ; levee + vers le haut)
# bras leves en V, mains ouvertes vers l'avant ; la paire arriere plus basse, mains pendantes
LEVE = {'A': ((0, 10, 24), (70, -4, 14), (0, 0, 0)), 'B': ((0, -8, 4), (35, 4, 14), (0, 0, 0))}
# bras etendus a plat pour planer
PLAT = {'A': ((0, 0, 8), (0, 0, -2), (0, 0, 0)), 'B': ((0, 0, 2), (0, 0, 0), (0, 0, 0))}


def a(length, loop, bones):
    return anim(length, loop, bones, SIDED)


def add(p, d):
    return tuple(p[i] + d[i] for i in range(3))


def cycle(T, n, f):
    """Images cles regulieres : f(phase 0..1) -> vecteur."""
    return {round(T * i / n, 3): f(i / n) for i in range(n + 1)}


def bras(T, base, amp, decale=0.0, retard=0.12, pli=0.0, n=8):
    """Battement d'une paire : le bras mene, l'avant-bras puis la main suivent en retard (mouvement de fouet).
    amp : amplitude de levee (degres) de chaque segment ; pli : les doigts se replient a la remontee."""
    pistes = {}
    for p in PAIRES:
        d = decale if p == 'B' else 0.0
        for i in range(3):
            roulis, lacet, levee = base[p][i]
            ai = amp[p][i]
            def f(ph, i=i, roulis=roulis, lacet=lacet, levee=levee, ai=ai, d=d):
                x = math.cos(2 * math.pi * (ph - d - i * retard))
                return (roulis, lacet + 4 * x * (i == 0), levee + ai * x)
            pistes['ail%s%d' % (p, i + 1)] = {'rot': cycle(T, n, f)}
        for j, deg in enumerate(DOIGTS):
            def g(ph, j=j, deg=deg, d=d):
                x = math.cos(2 * math.pi * (ph - d - 0.3))
                if j == len(DOIGTS) - 1:
                    return (0, 0, 0)   # le dernier doigt tient la grande toile de fuite : il suit l'avant-bras
                ferme = pli * max(0.0, -x)
                onde = (amp[p][1] * 0.3 + 2) * math.sin(2 * math.pi * (ph - d) - j * 0.6)
                return (0, deg * ferme, onde)
            pistes['ail%sr%d' % (p, j)] = {'rot': cycle(T, n, g)}
    return pistes


def immobile(base, ouvert=1.0):
    pistes = {}
    for p in PAIRES:
        for i in range(3):
            roulis, lacet, levee = base[p][i]
            pistes['ail%s%d' % (p, i + 1)] = {'rot': (roulis, lacet, levee)}
        for j, deg in enumerate(DOIGTS):
            ferme = 0 if j == len(DOIGTS) - 1 else 1 - ouvert
            pistes['ail%sr%d' % (p, j)] = {'rot': (0, deg * ferme, 0)}
    return pistes


AMP_VOL = {'A': (30, 22, 0), 'B': (20, 16, 0)}
AMP_SUR_PLACE = {'A': (18, 14, 0), 'B': (12, 10, 0)}
AMP_PLANE = {'A': (3, 2, 0), 'B': (2, 2, 0)}


def remplace_ailes(anim_d, pistes, T, loop):
    """Retire les anciennes pistes d'ailes et pose les nouvelles."""
    bones = {k: v for k, v in anim_d['bones'].items() if not k.startswith('ail')}
    bones.update(a(T, loop, pistes)['bones'])
    anim_d['bones'] = bones
    return anim_d


def build():
    A = anim_sable.build()
    # sur place (et au repos, et assis : il ne se pose jamais) : bras leves, battement lent et ample
    sur_place = bras(1.6, LEVE, AMP_SUR_PLACE, decale=0.3, pli=0.35)
    A['hover'] = remplace_ailes(A['hover'], sur_place, 1.6, True)
    for k in ('idle', 'sit'):
        A[k] = remplace_ailes(A['hover'].copy(), sur_place, 1.6, True)
        A[k]['bones'] = dict(A['hover']['bones'])
        A[k]['animation_length'] = A['hover']['animation_length']
    # vol : grands battements, la paire arriere en decale
    vol = bras(1.4, PLAT, AMP_VOL, decale=0.25, pli=0.5)
    for k in ('fly', 'walk', 'run'):
        src = A['fly'] if k != 'fly' else A[k]
        A[k] = remplace_ailes(dict(src), vol, 1.4, True)
        A[k]['bones'] = dict(A[k]['bones'])
        A[k]['animation_length'] = A['fly']['animation_length']
    # plane : bras a plat, mains grandes ouvertes, la toile ondule a peine
    A['glide'] = remplace_ailes(A['glide'], bras(3.0, PLAT, AMP_PLANE, decale=0.5), 3.0, True)
    # mort : les bras retombent
    mort = immobile({'A': ((0, 0, -40), (0, 0, -20), (0, 0, 0)), 'B': ((0, 0, -45), (0, 0, -15), (0, 0, 0))}, 0.4)
    A['death'] = remplace_ailes(A['death'], mort, 3.0, 'hold')
    return A
