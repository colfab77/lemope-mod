"""Lame des Sacrifiés : ce que devient la dague des tortues, avant la Reine des Os.

La petite lame d'acier est encore visible au milieu ; l'os a poussé tout autour.
Usage (depuis la racine) : python3 outils/tortues/lame.py [apercu.png]
"""
import json
import os
import random
import sys

from PIL import Image

ASSETS = 'src/main/resources/assets/lemopemodv2'
C = 7.5  # milieu de l'arme en x et en z

# matière -> couleurs, du sombre au clair ; chaque matière occupe un carré de 16 x 16 pixels
MATIERES = {
    'os': ['a8987a', 'c4b594', 'd8cbab', 'e9dfc4'],
    'os_vieux': ['6f6048', '877658', '9d8c6b', 'b3a27f'],
    'acier': ['3c4347', '51595e', '677178', '86919a'],
    'cuir': ['2c1b14', '3d271c', '4f3426', '614232'],
    'jade': ['0e5a44', '16805e', '27a57a', '6fdcae'],
    'sang': ['6d0712', '9c0f1c', 'cf1f2b', 'ff5a4a'],
}
CASE = {m: (i % 4, i // 4) for i, m in enumerate(MATIERES)}


def texture():
    img = Image.new('RGBA', (64, 64))
    for m, couleurs in MATIERES.items():
        al = random.Random(m)
        cols = [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for c in couleurs]
        cx, cy = CASE[m]
        for y in range(16):
            for x in range(16):
                n = al.random()
                k = 0 if n < 0.14 else 1 if n < 0.42 else 2 if n < 0.86 else 3
                if m == 'cuir' and (x + y) % 4 == 0:
                    k = 0
                if m.startswith('os') and x in (0, 15):
                    k = min(k, 1)
                img.putpixel((cx * 16 + x, cy * 16 + y), cols[k])
    return img


ELEMENTS = []


def boite(matiere, x, y, z, rot=None, decal=(0, 0)):
    """x et z : demi-largeurs autour du milieu, ou couple (de, à) ; y : (de, à)."""
    x = x if isinstance(x, tuple) else (C - x, C + x)
    z = z if isinstance(z, tuple) else (C - z, C + z)
    a, b = [x[0], y[0], z[0]], [x[1], y[1], z[1]]
    dx, dy, dz = (b[i] - a[i] for i in range(3))
    u0, v0 = (4 * c for c in CASE[matiere])
    faces = {}
    for f, (l, h) in {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}.items():
        # 2 pixels de texture par unité, sans sortir du carré de la matière
        l, h = min(4, max(0.25, l / 2)), min(4, max(0.25, h / 2))
        du, dv = min(decal[0], 4 - l), min(decal[1], 4 - h)
        faces[f] = {'uv': [round(v, 3) for v in (u0 + du, v0 + dv, u0 + du + l, v0 + dv + h)], 'texture': '#0'}
    e = {'from': [round(v, 3) for v in a], 'to': [round(v, 3) for v in b], 'faces': faces}
    if rot:
        e['rotation'] = {'angle': rot[0], 'axis': 'x', 'origin': [C, rot[1], rot[2]]}
    ELEMENTS.append(e)


def construire():
    # poignée de cuir, cerclée d'os, et son pommeau de jade
    boite('cuir', 0.5, (-2.5, 3.2), 0.5)
    for y in (-1.6, 0.2, 2.0):
        boite('os_vieux', 0.62, (y, y + 0.5), 0.62)
    boite('os', 0.75, (-3.3, -2.5), 0.75)
    boite('jade', 0.55, (-4.3, -3.3), 0.55)
    # garde : deux côtes qui remontent
    boite('os_vieux', 0.8, (3.2, 4.4), 1.9)
    boite('jade', 0.95, (3.4, 4.2), 0.42)
    for s in (-1, 1):
        z = C + s * 1.7
        boite('os', 0.5, (3.4, 4.3), (min(z, z + s * 2), max(z, z + s * 2)), (-22.5 * s, 3.8, z))
        z2 = C + s * 3.5
        boite('os', 0.4, (4.3, 7.0), (z2 - 0.4, z2 + 0.4), (22.5 * s, 4.3, z2), (1, 1))
        boite('os', 0.25, (6.8, 8.0), (z2 + s * 1.0 - 0.25, z2 + s * 1.0 + 0.25), None, (2, 0))
    # lame : l'ancien acier au milieu, l'os autour
    boite('os', 0.3, (4.4, 14.5), 1.35, None, (0.5, 0))
    boite('os', 0.27, (14.5, 17.2), 0.95, None, (1, 1))
    boite('os', 0.24, (17.2, 19.0), 0.5, None, (2, 1))
    boite('acier', 0.42, (4.4, 12.2), 0.75)
    boite('acier', 0.4, (12.2, 13.2), 0.4)
    boite('sang', 0.48, (5.2, 11.6), 0.18)
    # vertèbres en travers de la lame
    for i, y in enumerate((6.0, 8.0, 10.0)):
        boite('os_vieux', 0.6, (y, y + 0.55), 0.95 - 0.12 * i)
    # dents sur les deux tranchants
    for i, y in enumerate((5.6, 7.7, 9.8, 11.9)):
        for s in (-1, 1):
            z = C + s * 1.3
            boite('os', 0.2, (y, y + 1.5), (z - 0.35, z + 0.35), (22.5 * s, y, z), (i * 0.5, 1))


def main():
    construire()
    grand = {'rotation': [0, 0, 0], 'translation': [0.75, 5.5, 1], 'scale': [1.1, 1.1, 1.1]}
    premiere = {'rotation': [-12, 2, 0], 'translation': [0.75, 4, 1]}
    modele = {
        'texture_size': [64, 64],
        'textures': {'0': 'lemopemodv2:blocks/lame_des_sacrifies', 'particle': 'lemopemodv2:blocks/lame_des_sacrifies'},
        'elements': ELEMENTS,
        'display': {
            'thirdperson_righthand': grand, 'thirdperson_lefthand': grand,
            'firstperson_righthand': premiere, 'firstperson_lefthand': premiere,
            'ground': {'rotation': [-90, 0, 0], 'translation': [0.75, -1, 1], 'scale': [0.8, 0.8, 0.8]},
            'gui': {'rotation': [90, 49, -90], 'translation': [0.4, 0, 0], 'scale': [0.8, 0.8, 0.8]},
            'fixed': {'rotation': [0, 90, 0], 'translation': [0.5, 0, 0], 'scale': [0.8, 0.8, 0.8]},
        },
    }
    texture().save(os.path.join(ASSETS, 'textures/blocks/lame_des_sacrifies.png'))
    with open(os.path.join(ASSETS, 'models/item/lame_des_sacrifies.json'), 'w') as f:
        json.dump(modele, f, indent=1)
    if len(sys.argv) > 1:
        sys.path.insert(0, 'outils/armes_armures')
        import apercus as A
        cartes = []
        for nom, titre, sous in (('daguetortue', 'Dague des Tortues', 'avant 100 sacrifices'),
                                 ('lame_des_sacrifies', 'Lame des Sacrifiés', 'nouvelle, après 100 sacrifices'),
                                 ('epeesqueletiquelegendaire', 'La Reine des Os', 'une fois la reine des squelettes battue')):
            quads, imgs = A.modele_json('item/' + nom)
            cartes.append(A.carte_arme(titre, sous, quads, imgs))
        A.grille(cartes, 3, 'La dague des tortues, en trois temps').save(sys.argv[1])
    print('ok')


if __name__ == '__main__':
    main()
