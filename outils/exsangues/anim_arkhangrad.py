"""Animations de la nouvelle cour d'Arkhangrad (arkhangrad.py) : celles de l'ancienne cour (memes noms d'os, memes noms d'animation,
donc le meme code Java), avec les capes, basques et robes qui vivent comme chez les seigneurs."""
import copy
import formes_sang  # noqa: F401  (chemins)
from anim_seigneurs import anim_vampire, ajoute, etoffes, nuee, jambes
from arkhangrad import FEMMES

NOMS = ('idle', 'idle_ombrelle', 'walk', 'run', 'attack', 'death', 'sort', 'salut')


def build(qui, connus):
    B = anim_vampire.build()
    A = {n: copy.deepcopy(B[n]) for n in NOMS}
    for n, recul, amp in (('idle', 0, 2), ('idle_ombrelle', 0, 2), ('walk', 9, 4), ('run', 26, 6)):
        T = A[n]['animation_length']
        ajoute(A[n], etoffes(T, recul, amp), T)
        if qui == 'ravena':
            ajoute(A[n], nuee(T, 1 if n.startswith('idle') else 0), T)
    if qui in FEMMES:
        for n in ('walk', 'run', 'salut'):
            jambes(A[n], 0.4)
    ajoute(A['sort'], {'cape': {'rot': {0: (0, 0, 0), 0.5: (-24, 0, 0), 1.2: (-18, 0, 0), 1.5: (0, 0, 0)}}}, 1.5, False)
    for an in A.values():
        an['bones'] = {n: ch for n, ch in an['bones'].items() if n in connus}
    return A
