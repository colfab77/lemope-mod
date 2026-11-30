"""Animations du Simoun : squelette du Dragon de Feu, mais au sol il marche comme un oiseau, sur ses deux pattes,
corps redresse, ailes de plumes repliees sur le dos. En vol, memes battements que la Wyverne."""
import anim_wyverne
from anim_feu import a, add, queue

# corps redresse (le poitrail se leve), pattes remises a la verticale, queue tenue a l'horizontale
REDRESSE = -22
DESCENTE = -6.5
QUEUE_BASE = -6
# ailes de plumes rabattues le long du dos et des flancs, comme un oiseau
PLI = {'aile1': (0, -78, 8), 'aile2': (0, -10, 0), 'aile3': (0, -8, 0),
       'doigt0': (0, -30, 0), 'doigt1': (0, -22, 0), 'doigt2': (0, -12, 0), 'doigt3': (0, -4, 0)}


def debout(extra, corps_pos=(0, 0, 0), corps_rot=(0, 0, 0)):
    d = {k: {'rot': v} for k, v in PLI.items()}
    d['corps'] = {'rot': add((REDRESSE, 0, 0), corps_rot), 'pos': add((0, DESCENTE, 0), corps_pos)}
    d['cou1'] = {'rot': (-REDRESSE * 0.6, 0, 0)}
    d['tete'] = {'rot': (-REDRESSE * 0.3, 0, 0)}
    d['queue1'] = {'rot': (QUEUE_BASE, 0, 0)}
    d.update(extra)
    return d


def keys(T, vals):
    """vals : liste de valeurs reparties sur la periode (la premiere est repetee a la fin)."""
    n = len(vals)
    k = {round(T * i / n, 3): v for i, v in enumerate(vals)}
    k[T] = vals[0]
    return k


def marche(T, amp, rebond):
    h = T / 2
    cuisse_g = keys(T, [(-REDRESSE - amp, 0, 0), (-REDRESSE + amp, 0, 0)])
    cuisse_d = keys(T, [(-REDRESSE + amp, 0, 0), (-REDRESSE - amp, 0, 0)])
    tibia_g = keys(T, [(0, 0, 0), (0, 0, 0), (amp * 1.4, 0, 0), (0, 0, 0)])
    tibia_d = keys(T, [(amp * 1.4, 0, 0), (0, 0, 0), (0, 0, 0), (0, 0, 0)])
    pied_g = keys(T, [(amp * 0.5, 0, 0), (-amp * 0.6, 0, 0)])
    pied_d = keys(T, [(-amp * 0.6, 0, 0), (amp * 0.5, 0, 0)])
    pas = {
        'cuisse': {'rot': cuisse_g, 'rot_r': cuisse_d},
        'tibia': {'rot': tibia_g, 'rot_r': tibia_d},
        'pied': {'rot': pied_g, 'rot_r': pied_d},
        # la tete avance et recule a chaque pas, comme un oiseau
        'cou1': {'rot': keys(T, [(-REDRESSE * 0.6 + 6, 0, 0), (-REDRESSE * 0.6 - 4, 0, 0), (-REDRESSE * 0.6 + 6, 0, 0), (-REDRESSE * 0.6 - 4, 0, 0)])},
        'tete': {'rot': keys(T, [(-REDRESSE * 0.3 - 6, 0, 0), (-REDRESSE * 0.3 + 4, 0, 0), (-REDRESSE * 0.3 - 6, 0, 0), (-REDRESSE * 0.3 + 4, 0, 0)])},
        **queue(4, T, base=(QUEUE_BASE, 0, 0)),
    }
    d = debout(pas)
    d['corps']['pos'] = keys(T, [(0, DESCENTE, 0), (0, DESCENTE + rebond, 0), (0, DESCENTE, 0), (0, DESCENTE + rebond, 0)])
    d['corps']['rot'] = keys(T, [(REDRESSE, -4, -3), (REDRESSE, 4, 3)])
    # queue1 a deja sa base dans queue()
    return a(T, True, d)


def build():
    A = anim_wyverne.build()
    A['idle'] = a(4.0, True, debout({
        'cou2': {'rot': keys(4.0, [(0, 0, 0), (0, 8, 0), (-3, 0, 0), (0, -8, 0)])},
        'machoire': {'rot': keys(4.0, [(0, 0, 0), (-6, 0, 0), (0, 0, 0), (0, 0, 0)])},
        'aile1': {'rot': keys(4.0, [PLI['aile1'], add(PLI['aile1'], (0, 0, 3))])},
        **queue(3, 4.0, base=(QUEUE_BASE, 0, 0)),
    }))
    A['walk'] = marche(1.4, 22, 1.5)
    A['run'] = marche(0.8, 34, 2.5)
    A['sit'] = a(4.0, True, debout({
        'cuisse': {'rot': (-REDRESSE - 50, 0, 0)}, 'tibia': {'rot': (90, 0, 0)}, 'pied': {'rot': (-40, 0, 0)},
        **queue(2, 4.0, base=(QUEUE_BASE + 6, 0, 0)),
    }, corps_pos=(0, 3, 0), corps_rot=(14, 0, 0)))
    return A
