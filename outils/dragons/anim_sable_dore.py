"""Animations du Dragon de Sable dore : meme squelette que le Dragon des Dunes (anim_sable)."""
import anim_sable


def build():
    A = anim_sable.build()
    # sa queue s'enroule au bout : couche, il descend plus bas pour toucher le sol
    for k in A['sit']['bones']['corps']['position'].values():
        k['vector'] = [k['vector'][0], k['vector'][1] - 22, k['vector'][2]]
    return A
