"""Pierre tombale : textures, modele et etat de bloc.
Usage : python3 outils/tombe/fabriquer.py  (depuis la racine du depot)"""
import json
import os
import random

from PIL import Image

A = 'src/main/resources/assets/lemopemodv2/'
PIERRE = [(98, 100, 108), (118, 120, 127), (134, 136, 142), (148, 150, 155), (164, 166, 170)]
MOUSSE = [(70, 92, 52), (88, 114, 62), (106, 132, 74)]
TERRE = [(74, 52, 36), (92, 66, 46), (108, 79, 55), (122, 92, 66)]


def texture(nom, teintes, poids, graine, mousse=0.0, bas=False):
    r = random.Random(graine)
    im = Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            c = r.choices(teintes, poids)[0]
            # la mousse monte du sol, plus rare vers le haut
            if r.random() < mousse * ((y / 15) ** 7 if bas else 1):
                c = r.choice(MOUSSE)
            im.putpixel((x, y), c)
    d = A + 'textures/blocks/tombe/'
    os.makedirs(d, exist_ok=True)
    im.save(d + nom + '.png')


def boite(de, a, tex):
    # chaque face prend la partie de la texture qui est en face d'elle
    return {'from': de, 'to': a, 'faces': {f: {'texture': tex} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}


def ecrire(chemin, d):
    with open(A + chemin, 'w') as f:
        json.dump(d, f, indent=2)
        f.write('\n')


texture('stele', PIERRE, (2, 5, 4, 1, 0), 3, 0.9, True)
texture('socle', PIERRE, (2, 5, 4, 1, 0), 5, 0.18)
texture('terre', TERRE, (2, 4, 4, 1), 7, 0.10)
ecrire('models/block/tombe.json', {
    'parent': 'block/block',
    'textures': {'particle': 'lemopemodv2:blocks/tombe/stele', 'stele': 'lemopemodv2:blocks/tombe/stele',
                 'socle': 'lemopemodv2:blocks/tombe/socle', 'terre': 'lemopemodv2:blocks/tombe/terre'},
    'elements': [
        boite([1, 0, 1], [15, 2, 15], '#socle'),
        boite([3, 2, 2], [13, 3, 9], '#terre'),
        boite([1.5, 2, 9.5], [14.5, 3.5, 13.5], '#socle'),
        boite([2, 3.5, 10], [14, 13, 13], '#stele'),
        boite([3, 13, 10], [13, 14, 13], '#stele'),
        boite([5, 14, 10], [11, 15, 13], '#stele'),
    ]})
ecrire('blockstates/tombe.json', {'variants': {
    'facing=' + f: dict({'model': 'lemopemodv2:block/tombe'}, **({'y': r} if r else {}))
    for f, r in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
