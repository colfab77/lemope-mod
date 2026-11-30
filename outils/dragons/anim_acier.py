"""Animations du Dragon d'Acier : celles du Dragon de Feu (meme squelette), avec une queue de deux segments."""
import anim_feu

QUEUE = ('queue1', 'queue2')


def build():
    anim_feu.QUEUE = QUEUE
    try:
        A = anim_feu.build()
    finally:
        anim_feu.QUEUE = ('queue1', 'queue2', 'queue3', 'queue4', 'queue5')
    # on retire les pistes des segments de queue qu'il n'a pas
    for an in A.values():
        for b in [b for b in an['bones'] if b.startswith('queue') and b not in QUEUE]:
            del an['bones'][b]
    return A
