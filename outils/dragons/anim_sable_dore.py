"""Animations du Dragon de Sable dore : squelette du Dragon des Dunes (anim_sable), mais ses quatre ailes en X,
basses sur les flancs, lui servent de pattes au sol (comme le Glaucus)."""
import anim_sable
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


def build():
    old = anim_sable.PLI
    anim_sable.PLI = PLI
    try:
        A = anim_sable.build()
    finally:
        anim_sable.PLI = old
    A['walk'] = marche(1.6, 18)
    A['run'] = marche(0.9, 24)
    # couche : ailes a plat sur le sol, corps pose entre elles
    for n, sg in (('ailA1_l', 1), ('ailB1_l', 1), ('ailA1_r', -1), ('ailB1_r', -1)):
        for k in A['sit']['bones'][n]['rotation'].values():
            k['vector'] = [k['vector'][0], k['vector'][1], k['vector'][2] + 30 * sg]
    for k in A['sit']['bones']['corps']['position'].values():
        k['vector'] = [k['vector'][0], DESCENTE_COUCHE, k['vector'][2]]
    return A
