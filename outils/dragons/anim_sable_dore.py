"""Animations du Dragon de Sable dore : squelette du Dragon des Dunes (anim_sable), mais ses quatre ailes en X,
basses sur les flancs, lui servent de pattes au sol (comme le Glaucus)."""
import math
import anim_sable
from anims import anim
from sable_dore import RAYONS
from anim_sable import a, add, ondule

# au sol : les ailes s'inclinent vers le bas et prennent appui sur le sol
# (ailes geantes : celles de devant se rabattent un peu vers l'arriere, le bout de l'eventail se releve)
PLI = {'ailA1': (0, -30, -31), 'ailA2': (0, 0, 15), 'ailB1': (0, 10, -31), 'ailB2': (0, 0, 15)}

DESCENTE_COUCHE = -38


def marche(T, amp):
    h = T / 2
    def pas(base, d):
        return {0: add(base, (0, d, 0)), h / 2: add(base, (0, 0, 10)), h: add(base, (0, -d, 0)), T: add(base, (0, d, 0))}
    def pas_r(base, d):
        return {0: add(base, (0, -d, 0)), h: add(base, (0, d, 0)), h * 1.5: add(base, (0, 0, 10)), T: add(base, (0, -d, 0))}
    return a(T, True, {
        # en diagonale, comme un lezard : avant gauche avec arriere droite
        'ailA1': {'rot': pas(PLI['ailA1'], amp), 'rot_r': pas_r(PLI['ailA1'], amp)},
        'ailB1': {'rot': pas_r(PLI['ailB1'], amp), 'rot_r': pas(PLI['ailB1'], amp)},
        'ailA2': {'rot': PLI['ailA2']}, 'ailB2': {'rot': PLI['ailB2']},
        'corps': {'rot': {0: (0, -4, 0), h: (0, 4, 0), T: (0, -4, 0)},
                  'pos': {0: (0, 0, 0), h / 2: (0, 1.2, 0), h: (0, 0, 0), h * 1.5: (0, 1.2, 0), T: (0, 0, 0)}},
        'cou1': {'rot': {0: (0, 4, 0), h: (0, -4, 0), T: (0, 4, 0)}},
        **ondule(amp * 0.5, T),
    })


RAYS = tuple('ail%sr%d' % (p, j) for p in 'AB' for j in range(len(RAYONS)))
REPLI = 0.55   # au sol l'eventail se replie a moitie


def rayons(T, loop, amp, plie, per=None):
    """Pistes des rayons : repli de l'eventail (plie, 0..1) et ondulation qui court du bord d'attaque vers l'arriere."""
    per = per or T
    pistes = {}
    for p in 'AB':
        for j, deg in enumerate(RAYONS):
            yaw = deg * plie
            if amp:
                keys = {round(T * i / 8, 3): (0, yaw, amp * math.sin(2 * math.pi * (i / 8) * (T / per) - j * 0.55)) for i in range(9)}
            else:
                keys = (0, yaw, 0)
            pistes['ail%sr%d' % (p, j)] = {'rot': keys}
    return anim(T, loop, pistes, RAYS)['bones']


def build():
    old = anim_sable.PLI
    anim_sable.PLI = PLI
    try:
        A = anim_sable.build()
    finally:
        anim_sable.PLI = old
    A['walk'] = marche(1.6, 18)
    # rayons des ailes : replies au sol, deployes et ondulants en vol
    ray = {'idle': rayons(4.0, True, 2, REPLI), 'fly': rayons(1.4, True, 9, 0), 'glide': rayons(3.0, True, 4, 0),
           'hover': rayons(1.0, True, 11, 0), 'sit': rayons(4.0, True, 0, REPLI + 0.2), 'death': rayons(3.0, 'hold', 0, REPLI)}
    A['run'] = marche(0.9, 24)
    ray['walk'] = rayons(1.6, True, 3, REPLI)
    ray['run'] = rayons(0.9, True, 4, REPLI)
    for nom, pistes in ray.items():
        A[nom]['bones'].update(pistes)
    # couche : ailes a plat sur le sol, corps pose entre elles
    for n, sg in (('ailA1_l', 1), ('ailB1_l', 1), ('ailA1_r', -1), ('ailB1_r', -1)):
        for k in A['sit']['bones'][n]['rotation'].values():
            k['vector'] = [k['vector'][0], k['vector'][1], k['vector'][2] + 30 * sg]
    for k in A['sit']['bones']['corps']['position'].values():
        k['vector'] = [k['vector'][0], DESCENTE_COUCHE, k['vector'][2]]
    return A
