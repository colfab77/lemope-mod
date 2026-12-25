"""L'insectarium : modele vitre, insectes animes derriere la vitre, craft.
Usage : python3 outils/agriculture/insectarium.py"""
import os
import sys

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
from PIL import Image  # noqa: E402
from pixel import Toile, ramp, ellipse  # noqa: E402
import fabriquer as F  # noqa: E402
from fabriquer2 import af  # noqa: E402

A = F.A
T = 'lemopemodv2:blocks/cultures/'
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def bois():
    """Planches claires a lattes, avec un cadre plus sombre."""
    t = Toile()
    B = ramp('#b07a42', ecart=0.16)
    for y in range(16):
        for x in range(16):
            n = 0 if y % 4 == 3 else 3 if y % 4 == 0 else 2
            if (x * 7 + y // 4 * 5) % 11 == 0 and n == 2:
                n = 1
            t.put(x, y, B[n])
    return t.image()


def vitre():
    t = Toile()
    V = ramp('#cfeef4', ecart=0.08)
    for (x, y) in ((3, 5), (4, 4), (5, 3), (3, 7), (4, 6), (5, 5), (6, 4), (11, 11), (12, 10)):
        t.put(x, y, V[4])
    return t.image()


def plantes():
    """Un petit buisson fleuri et une branche."""
    t = Toile()
    V, B = ramp('#4f9a34'), ramp('#7a5230')
    t.ligne([(3, 15), (5, 9), (9, 5)], B[2])
    t.ligne([(5, 10), (2, 7)], B[1])
    for (x, y, r) in ((9, 5, 2), (2, 7, 1.5), (12, 13, 2.5), (6, 14, 2)):
        t.forme(ellipse(x, y, r, r * 0.8), V)
    for x in range(1, 15):
        t.put(x, 15, V[1 + x % 3])
    for (x, y, c) in ((12, 12, '#ff6a8a'), (6, 13, '#ffd34a'), (9, 4, '#f4f4ff')):
        t.put(x, y, ramp(c)[3])
    return t.image()


def bande(dessins):
    im = Image.new('RGBA', (16, 16 * len(dessins)))
    for i, d in enumerate(dessins):
        im.paste(d.image(), (0, 16 * i))
    return im


def papillons():
    res = []
    for k in range(4):
        t = Toile()
        for (x, y, c, dec) in ((5, 4, '#ff8ac8', 0), (11, 7, '#5ad0ff', 1), (6, 11, '#ffb43a', 2)):
            e = (2, 1, 0, 1)[(k + dec) % 4]  # ouverture des ailes
            y += (0, -1, 0, 1)[(k + dec) % 4]
            C = ramp(c)
            for dx in range(1, e + 1):
                for s in (-1, 1):
                    t.put(x + s * dx, y - 1, C[4 if dx == 1 else 3])
                    t.put(x + s * dx, y, C[2])
                t.put(x - 1, y + 1, C[1])
                t.put(x + 1, y + 1, C[1])
            for dy in (-1, 0, 1):
                t.put(x, y + dy, ramp('#3a2a2a')[2])
        res.append(t)
    return bande(res)


def vers():
    res = []
    for k in range(2):
        t = Toile()
        S = ramp('#f4f0e2', ecart=0.1)
        for (x, y) in ((4, 5), (11, 4)):  # cocons suspendus
            t.ligne([(x, y - 3), (x, y - 2)], S[1])
            t.forme(ellipse(x, y, 1.4, 2), S)
        x0 = 6 + k  # le ver avance en faisant le dos rond
        for i, dy in enumerate((0, -k, -k, 0)):
            t.put(x0 + i, 11 + dy, S[3 if i % 2 else 2])
        t.put(x0 + 4 - k, 11, ramp('#6a5a4a')[1])
        res.append(t)
    return bande(res)


def lucioles():
    res = []
    L = ramp('#c8ff50', ecart=0.25)
    points = ((3, 4), (8, 3), (12, 6), (5, 9), (10, 11), (13, 12))
    for k in range(4):
        t = Toile()
        for i, (x, y) in enumerate(points):
            f = (i + k) % 4
            y += (k + i) % 2
            if f == 3:
                continue
            t.put(x, y, L[4 if f == 0 else 3])
            if f == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    t.put(x + dx, y + dy, L[2])
        res.append(t)
    return bande(res)


def el(a, b, tex, faces=FACES, uv=None, cull=False):
    f = {}
    for n in faces:
        f[n] = {'texture': '#' + tex}
        if uv:
            f[n]['uv'] = uv
        if cull:
            f[n]['cullface'] = n
    return {'from': list(a), 'to': list(b), 'faces': f}


def croix(tex, y0=2):
    """Deux plans en croix a l'interieur, visibles des deux cotes."""
    r = []
    for a, b, faces in (((1.5, y0, 8), (14.5, 14, 8), ('north', 'south')), ((8, y0, 1.5), (8, 14, 14.5), ('east', 'west'))):
        e = el(a, b, tex, faces, [0, 0, 16, 16])
        e['rotation'] = {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}
        e['shade'] = False
        r.append(e)
    return r


def modeles():
    w = F.ecrire_json
    cadre = [el((0, 0, 0), (16, 2, 16), 'bois'), el((0, 14, 0), (16, 16, 16), 'bois')]
    for x in (0, 15):
        for z in (0, 15):
            cadre.append(el((x, 2, z), (x + 1, 14, z + 1), 'bois', ('north', 'south', 'east', 'west')))
    for (a, b, f) in (((1, 2, 0.5), (15, 14, 0.5), ('north', 'south')), ((1, 2, 15.5), (15, 14, 15.5), ('north', 'south')),
                      ((0.5, 2, 1), (0.5, 14, 15), ('east', 'west')), ((15.5, 2, 1), (15.5, 14, 15), ('east', 'west'))):
        cadre.append(el(a, b, 'vitre', f, [0, 0, 16, 16]))
    # petite poignee devant
    cadre.append(el((7, 14.5, -0.5), (9, 15.5, 0), 'poignee', ('north', 'east', 'west', 'up', 'down'), [0, 0, 2, 1]))
    w(os.path.join(A, 'models/block/insectarium.json'), {'parent': 'block/block', 'ambientocclusion': False, 'textures': {
        'particle': T + 'insectarium_bois', 'bois': T + 'insectarium_bois', 'vitre': T + 'insectarium_vitre', 'plantes': T + 'insectarium_plantes',
        'poignee': 'minecraft:block/gold_block'}, 'elements': cadre + croix('plantes')})
    parts = []
    for f, r in {'north': 0, 'east': 90, 'south': 180, 'west': 270}.items():
        d = {'model': 'lemopemodv2:block/insectarium'}
        if r:
            d['y'] = r
        parts.append({'when': {'facing': f}, 'apply': d})
    for i, n in enumerate(('papillons', 'vers', 'lucioles')):
        w(os.path.join(A, 'models/block/insectarium_%s.json' % n), {'ambientocclusion': False, 'textures': {
            'particle': T + 'insectarium_' + n, 'i': T + 'insectarium_' + n},
            'elements': [el((1.5, 2, 4.5), (14.5, 14, 4.5), 'i', ('north', 'south'), [0, 0, 16, 16]),
                         el((4.5, 2, 1.5), (4.5, 14, 14.5), 'i', ('east', 'west'), [0, 0, 16, 16]),
                         el((1.5, 2, 11.5), (14.5, 14, 11.5), 'i', ('north', 'south'), [16, 0, 0, 16]),
                         el((11.5, 2, 1.5), (11.5, 14, 14.5), 'i', ('east', 'west'), [16, 0, 0, 16])]})
        parts.append({'when': {'habitant': str(i + 1)}, 'apply': {'model': 'lemopemodv2:block/insectarium_' + n}})
    w(os.path.join(A, 'blockstates/insectarium.json'), {'multipart': parts})
    w(os.path.join(A, 'models/item/insectarium.json'), {'parent': 'lemopemodv2:block/insectarium'})


def main():
    for nom, im, temps in (('bois', bois(), 0), ('vitre', vitre(), 0), ('plantes', plantes(), 0), ('papillons', papillons(), 4), ('vers', vers(), 14),
                           ('lucioles', lucioles(), 12)):
        p = os.path.join(F.TEX_B, 'insectarium_%s.png' % nom)
        im.save(p)
        if temps:
            F.ecrire_json(p + '.mcmeta', {'animation': {'frametime': temps}})
    modeles()
    af('insectarium', ['GGG', 'GFG', 'PPP'], {'G': 'minecraft:glass', 'F': '#minecraft:small_flowers', 'P': '#minecraft:planks'}, 'insectarium')
    print('insectarium ecrit')


if __name__ == '__main__':
    main()
