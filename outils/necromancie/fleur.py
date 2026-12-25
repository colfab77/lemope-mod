"""Fleur de la mort : un crane au coeur de petales violet nuit, sur une tige d'epines, racines qui rampent.
La meme idee que l'ancienne (une croix de petales sombres autour d'un crane), mais en volume.

Usage (depuis la racine) : python3 outils/necromancie/fleur.py [apercu.png]
"""
import json
import os
import random
import sys

from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2/')
N = 64
img = Image.new('RGBA', (N, N), (0, 0, 0, 0))
px = img.load()
rng = random.Random(7)


def ton(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


VIOLET, BORD, VEINE = (58, 24, 84), (24, 10, 36), (150, 66, 214)
OS, CREUX, LUEUR = (226, 220, 206), (30, 18, 38), (196, 96, 255)


def petale(x0, y0, w, h):
    """Petale vu de face, la pointe en haut, bord dechiquete, nervure claire."""
    for y in range(h):
        t = 1 - y / (h - 1)                         # 1 a la pointe
        demi = w / 2 * min(1, (1 - t) * 3.2 + 0.12) * (1 - 0.45 * max(0, 0.35 - t))
        demi -= rng.choice((0, 0, 0.6)) if t > 0.1 else 0
        for x in range(w):
            d = abs(x + 0.5 - w / 2)
            if d > demi:
                continue
            c = ton(VIOLET, 0.72 + 0.55 * t + rng.uniform(-0.08, 0.08))
            if d > demi - 1.1:
                c = ton(BORD, 1.1 + rng.uniform(-0.15, 0.25))
            if d < 0.6 and t < 0.86:
                c = ton(VEINE, 0.5 + 0.5 * t)
            elif abs(d - ((y * 1.0) % 5) * 0.9) < 0.45 and 0.15 < t < 0.8 and d < demi - 1.2:
                c = ton(VEINE, 0.42 + 0.2 * t)
            px[x0 + x, y0 + y] = c


def plein(x0, y0, w, h, c, bruit=0.12, haut=1.12, bas=0.8):
    for y in range(h):
        for x in range(w):
            px[x0 + x, y0 + y] = ton(c, haut + (bas - haut) * y / max(1, h - 1) + rng.uniform(-bruit, bruit))


def dessin(x0, y0, lignes, table):
    for y, l in enumerate(lignes):
        for x, k in enumerate(l):
            if k in table:
                px[x0 + x, y0 + y] = table[k] + (255,)


petale(0, 0, 14, 20)       # grand
petale(16, 0, 10, 16)      # petit
# crane 10 x 10 : face, cote, dessus
T = {'o': OS, 'c': (188, 178, 166), 'n': CREUX, 'l': LUEUR, 'b': (150, 138, 132)}
dessin(28, 0, ['.cooooooc.', 'cooooooooc', 'oooooooooo', 'onnnoonnno', 'onlnoonlno', 'onnnoonnno', 'coooonoooc', '.coonnnoc.', '.cocococo.', '.bnbnbnbn.'],
       dict(T, **{'.': (170, 160, 150)}))
plein(40, 0, 10, 10, (204, 196, 182))
plein(52, 0, 10, 10, OS, 0.05, 1.05, 1.0)
for x, y in ((55, 3), (56, 4), (56, 5), (57, 6)):
    px[x, y] = (128, 114, 112, 255)
# machoire, tige, sepales
dessin(28, 12, ['bnbnbnbn', 'oooooooo', '.cooooc.'], dict(T, **{'.': (150, 138, 132)}))
plein(40, 12, 4, 24, (44, 40, 48), 0.18, 1.25, 0.8)
for y in range(13, 36, 4):
    px[40 + y % 4, y] = ton(VEINE, 0.8)
plein(46, 12, 10, 6, (40, 22, 54), 0.15)
# feuille d'epines et racines (decoupees)
dessin(0, 24, ['............eb', '.........eevb.', '......eevvvb..', '...eevvvvbb...', '.evvvvvvb.b...', 'evvvbbbb......', '.bbb..b.......'],
       {'e': (92, 48, 122), 'v': (50, 30, 62), 'b': (24, 14, 32)})
for a in range(4):          # quatre racines tordues depuis le centre
    x, y, dx, dy = 11.5, 51.5, (1, -1, 0, 0)[a], (0, 0, 1, -1)[a]
    for k in range(11):
        c = ton((52, 40, 58), 1.25 - k * 0.06)
        px[int(x) % 24, 40 + (int(y) - 40) % 24] = c
        if k < 6:
            px[int(x + (dy != 0)), int(y + (dx != 0))] = ton(c, 0.75)
        x += dx + (dy != 0) * rng.choice((-1, 0, 0, 1))
        y += dy + (dx != 0) * rng.choice((-1, 0, 0, 1))
        x, y = max(0, min(23, x)), max(40, min(63, y))

img.paste(img.crop((0, 0, 14, 20)).transpose(Image.ROTATE_270), (28, 44))     # le grand petale couche, la pointe a droite

E = []


def uv(x, y, w, h):
    k = 16 / N
    return [x * k, y * k, (x + w) * k, (y + h) * k]


def boite(f, t, faces, rot=None, ombre=True):
    e = {'from': f, 'to': t, 'faces': {k: {'uv': uv(*v), 'texture': '#0'} for k, v in faces.items()}}
    if rot:
        e['rotation'] = {'axis': rot[0], 'angle': rot[1], 'origin': rot[2]}
    if not ombre:
        e['shade'] = False
    E.append(e)


def plan(f, t, r, rot, faces=('north', 'south')):
    boite(f, t, {k: r for k in faces}, rot)


G, P = (0, 0, 14, 20), (16, 0, 10, 16)
Gr = (14, 20, -14, -20)     # retourne : la pointe en bas
tige = {k: (40, 12, 4, 20) for k in ('north', 'south', 'east', 'west')}
# racines et tige en deux morceaux
boite([1, 0.05, 1], [15, 0.05, 15], {'up': (0, 40, 24, 24), 'down': (0, 40, 24, 24)})
boite([7.4, 0, 7.0], [8.6, 4.4, 8.2], tige, ('x', -22.5, [8, 0, 7.6]))
boite([7.5, 3.6, 5.5], [8.5, 9.6, 6.5], tige, ('x', 22.5, [8, 4, 6]))
boite([7.0, 0, 6.6], [9.0, 0.9, 8.6], {k: (46, 12, 10, 6) for k in ('north', 'south', 'east', 'west', 'up')}, ('y', 22.5, [8, 0, 7.6]))
# deux feuilles d'epines
plan([8.4, 1.6, 6.4], [13.9, 5.1, 6.4], (0, 24, 14, 7), ('y', 22.5, [8.4, 2, 6.4]))
plan([2.1, 3.0, 6.0], [7.6, 6.5, 6.0], (14, 24, -14, 7), ('y', 22.5, [7.6, 3, 6.0]))
# petales : quatre petits en diagonale derriere, quatre grands en croix devant
c = [8, 11, 8]
for a, (f, t, r) in ((45, ([6.0, 11.6, 7.5], [10.0, 18.0, 7.5], P)), (-45, ([6.0, 11.6, 7.5], [10.0, 18.0, 7.5], P)),
                     (45, ([6.0, 4.0, 7.5], [10.0, 10.4, 7.5], (26, 16, -10, -16))), (-45, ([6.0, 4.0, 7.5], [10.0, 10.4, 7.5], (26, 16, -10, -16)))):
    plan(f, t, r, ('z', a, c))
plan([5.2, 12.0, 7.8], [10.8, 20.0, 7.8], G, ('x', -22.5, [8, 12.0, 7.8]))
plan([5.2, 2.6, 8.0], [10.8, 10.2, 8.0], Gr, ('x', 22.5, [8, 10.2, 8.0]))
for s in (-1, 1):
    x0, x1 = (0.4, 7.0) if s < 0 else (9.0, 15.6)
    e = {'from': [x0, 8.2, 7.9], 'to': [x1, 13.8, 7.9], 'faces': {}, 'rotation': {'axis': 'y', 'angle': 22.5 * s, 'origin': [8 + s, 11, 7.9]}}
    vers_droite, vers_gauche = uv(28, 44, 20, 14), uv(48, 44, -20, 14)
    e['faces']['south'] = {'uv': vers_droite if s > 0 else vers_gauche, 'texture': '#0'}
    e['faces']['north'] = {'uv': vers_gauche if s > 0 else vers_droite, 'texture': '#0'}
    E.append(e)
# calice et crane
boite([6.6, 9.4, 6.9], [9.4, 12.6, 8.0], {k: (46, 12, 10, 6) for k in ('north', 'east', 'west', 'up', 'down')})
boite([6.0, 9.2, 7.9], [10.0, 13.2, 11.3], {'south': (28, 0, 10, 10), 'east': (40, 0, 10, 10), 'west': (40, 0, 10, 10), 'up': (52, 0, 10, 10),
                                          'down': (40, 5, 10, 5), 'north': (40, 0, 10, 10)}, ('x', 0, c))
boite([6.6, 8.2, 8.4], [9.4, 9.3, 11.0], {'south': (28, 12, 8, 3), 'east': (28, 13, 6, 2), 'west': (28, 13, 6, 2), 'down': (28, 13, 8, 1), 'up': (30, 3, 1, 1)},
      ('x', 22.5, [8, 9.2, 8.6]))


def main():
    img.save(A + 'textures/blocks/fleur_de_la_mort_3d.png')
    m = {'ambientocclusion': False, 'textures': {'0': 'lemopemodv2:blocks/fleur_de_la_mort_3d', 'particle': 'lemopemodv2:blocks/fleur_de_la_mort_3d'},
         'elements': E,
         'display': {'gui': {'rotation': [18, 24, 0], 'translation': [0, -2.6, 0], 'scale': [0.84] * 3},
                     'ground': {'translation': [0, 2, 0], 'scale': [0.45] * 3}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -2, 0], 'scale': [0.85] * 3},
                     'head': {'translation': [0, 12, 0]},
                     'thirdperson_righthand': {'rotation': [60, 0, 0], 'translation': [0, 3, 1], 'scale': [0.5] * 3},
                     'firstperson_righthand': {'rotation': [0, 20, 0], 'translation': [0, 3, 0], 'scale': [0.55] * 3},
                     'firstperson_lefthand': {'rotation': [0, 20, 0], 'translation': [0, 3, 0], 'scale': [0.55] * 3}}}
    with open(A + 'models/block/fleursdelamort.json', 'w', encoding='utf-8') as f:
        json.dump(m, f, indent=1)
    with open(A + 'models/item/fleursdelamort.json', 'w', encoding='utf-8') as f:
        json.dump({'parent': 'lemopemodv2:block/fleursdelamort'}, f, indent=1)
    with open(A + 'blockstates/fleursdelamort.json', 'w', encoding='utf-8') as f:     # tournee au hasard
        json.dump({'variants': {'': [dict({'model': 'lemopemodv2:block/fleursdelamort'}, **({'y': y} if y else {})) for y in (0, 90, 180, 270)]}}, f, indent=1)
    if len(sys.argv) > 1:
        sys.path.insert(0, os.path.join(ICI, '..', 'aliments'))
        import rendu
        out = Image.new('RGB', (1800, 640), (58, 60, 72))
        for i, (yaw, pitch) in enumerate(((0, 5), (-35, 25), (150, 15))):
            r = rendu.rendre(A, 'block/fleursdelamort', 600, yaw, pitch)
            out.paste(r, (i * 600, 20), r if r.mode == 'RGBA' else None)
        out.save(sys.argv[1])


if __name__ == '__main__':
    main()
