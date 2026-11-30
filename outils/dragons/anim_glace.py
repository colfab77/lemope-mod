"""Animations du Dragon de Glace : celles du Dragon de Feu (meme squelette), avec un segment de queue en plus."""
import anim_feu


def build():
    anim_feu.QUEUE = ('queue1', 'queue2', 'queue3', 'queue4', 'queue5', 'queue6')
    try:
        return anim_feu.build()
    finally:
        anim_feu.QUEUE = ('queue1', 'queue2', 'queue3', 'queue4', 'queue5')
