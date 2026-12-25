"""Le cocotier : textures (tronc, palmes, noix), modele des noix et les 4 arbres (structures palmier1 a palmier4).
Chaque arbre tient dans 11 x 11 ; le pied du tronc est toujours en (5, 0, 5) : agriculture/Cocotier.java le pose et le tourne autour de ce point.
Usage : python3 outils/cocotier/fabriquer.py [apercu.png], depuis la racine."""
import gzip
import json
import os
import random
import struct
import sys

from PIL import Image

RES = 'src/main/resources/'
A = RES + 'assets/lemopemodv2/'
T = A + 'textures/blocks/'
C = 5
MOD = 'lemopemodv2:'


# ------------------------------------------------------------------ textures
def h(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5))


def palme(sens):
    """Une palme vue de dessus : nervure claire au milieu, folioles en chevron, trous sur les bords."""
    v = [h(c) for c in ('#1d4a18', '#2c6a20', '#3d8a2a', '#55a636', '#7cc24a')]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5) - 0.5                      # 0 au centre, 7 au bord
            k = (y + sens * d * 0.8) % 4                # rang de foliole
            if d >= 5 and int(k) == 3:
                continue                                # trou entre deux folioles
            n = 3 if k < 1 else 2 if k < 2 else 1 if k < 3 else 0
            if d >= 6 and n:
                n -= 1
            if (x * 7 + y * 5) % 13 == 0 and n < 4:
                n += 1
            im.putpixel((x, y), v[n] + (255,))
        im.putpixel((7, y), h('#b9b45a') + (255,))
        im.putpixel((8, y), h('#8f8c40') + (255,))
    return im


def tronc():
    """Ecorce de palmier : anneaux (cicatrices de palmes) un peu obliques, fibres verticales."""
    r = random.Random(4)
    b = [h(c) for c in ('#5a4632', '#75603f', '#8d7650', '#a48c62', '#b9a277')]
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        dec = (0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1, 0)[x]
        for y in range(16):
            k = (y + dec) % 4
            n = {0: 0, 1: 4, 2: 3, 3: 2}[k]
            if k in (2, 3) and r.random() < 0.3:
                n -= 1
            if x in (0, 15) and n:
                n -= 1
            im.putpixel((x, y), b[n] + (255,))
    return im


def coupe():
    """Bout du tronc : ecorce autour, bois clair pique de fibres (un palmier n'a pas d'anneaux)."""
    r = random.Random(9)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            bord = min(x, y, 15 - x, 15 - y)
            c = '#5a4632' if bord == 0 else '#8d7650' if bord == 1 else '#cdb588'
            if bord > 1 and r.random() < 0.22:
                c = '#a98d5e'
            elif bord > 1 and r.random() < 0.12:
                c = '#e0cda4'
            im.putpixel((x, y), h(c) + (255,))
    return im


def coque():
    r = random.Random(2)
    b = [h(c) for c in ('#3e2614', '#573519', '#6e4522', '#875a30')]
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            n = 2 if y % 8 < 3 else 1
            if r.random() < 0.25:
                n += r.choice((-1, 1))
            im.putpixel((x, y), b[max(0, min(3, n))] + (255,))
    for x, y in ((3, 3), (5, 3), (4, 5)):
        im.putpixel((x, y), h('#20120a') + (255,))
    return im


def cube(x0, y0, z0, x1, y1, z1, t='#c'):
    uv = {'north': [0, 0, x1 - x0, y1 - y0], 'up': [0, 0, x1 - x0, z1 - z0], 'east': [0, 0, z1 - z0, y1 - y0]}
    uv['south'], uv['down'], uv['west'] = uv['north'], uv['up'], uv['east']
    return {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {f: {'uv': u, 'texture': t} for f, u in uv.items()}}


def ecrire(f, d):
    json.dump(d, open(f, 'w'), indent=2)


def ressources():
    palme(1).save(T + 'feuille_cocotier_front.png')
    palme(-1).save(T + 'feuille_cocotier_front_corectif.png')
    tronc().save(T + 'bois_cocotier_front.png')
    coupe().save(T + 'cocotier_log_top.png')
    coque().save(T + 'noix_de_coco_bloc.png')
    # trois noix qui pendent sous les palmes
    ecrire(A + 'models/block/noixdecocobloc.json', {
        'textures': {'c': MOD + 'blocks/noix_de_coco_bloc', 't': MOD + 'blocks/bois_cocotier_front', 'particle': MOD + 'blocks/noix_de_coco_bloc'},
        'elements': [cube(2, 5, 3, 8, 11, 9), cube(8, 3, 7, 14, 9, 13), cube(4, 8, 9, 9, 13, 14), cube(7, 9, 7, 9, 16, 9, '#t')]})


# ------------------------------------------------------------------ arbres
DIRS = {'north': (0, -1), 'east': (1, 0), 'south': (0, 1), 'west': (-1, 0)}


def arbre(tronc_, grandes, petites, noix):
    """tronc_ : decalage (x, z) de chaque buche ; grandes : longueur des 4 palmes ; petites : longueur des 4 palmes en diagonale."""
    b = {}
    for y, (x, z) in enumerate(tronc_):
        b[(C + x, y, C + z)] = ('cocotier_log', {'axis': 'y'})
        if y and tronc_[y - 1] != (x, z):  # le tronc penche : une buche en plus pour que rien ne se detache
            b[(C + tronc_[y - 1][0], y, C + tronc_[y - 1][1])] = ('cocotier_log', {'axis': 'y'})
    hx, hz = C + tronc_[-1][0], C + tronc_[-1][1]
    top = len(tronc_)

    def feuille(x, y, z, d):
        if 0 <= x < 11 and 0 <= z < 11:
            b.setdefault((x, y, z), ('cocotier_leaves', {'facing': d, 'posee': 'false'}))
    feuille(hx, top, hz, 'north')
    chute = [0, 0, -1, -2, -3]
    for (d, (dx, dz)), n in zip(DIRS.items(), grandes):
        for i in range(1, n + 1):
            feuille(hx + dx * i, top + chute[i - 1], hz + dz * i, d)
    for (dx, dz, d), n in zip(((1, -1, 'north'), (1, 1, 'east'), (-1, 1, 'south'), (-1, -1, 'west')), petites):
        for i in range(1, n + 1):
            feuille(hx + dx * i, top + (0, -1, -2)[i - 1], hz + dz * i, d)
    for dx, dz in noix:
        b.setdefault((hx + dx, top - 1, hz + dz), ('noixdecocobloc', {}))
    return b


ARBRES = {
    'palmier1': arbre([(0, 0)] * 3 + [(1, 0)] * 3 + [(1, 0)], (4, 4, 4, 5), (2, 2, 3, 2), ((1, 0), (0, 1), (-1, 0))),
    'palmier2': arbre([(0, 0)] * 5, (4, 3, 4, 3), (2, 1, 2, 2), ((0, -1), (1, 0))),
    'palmier3': arbre([(0, 0)] * 3 + [(0, 1)] * 3 + [(0, 1)] * 2, (5, 4, 4, 4), (3, 2, 2, 2), ((1, 0), (0, -1), (-1, 0), (0, 1))),
    'palmier4': arbre([(0, 0)] * 2 + [(-1, 0)] * 2 + [(-1, 0)] * 2, (3, 4, 4, 3), (2, 2, 1, 2), ((0, 1), (-1, 0))),
}


def nbt(t, v):
    if t == 3:
        return struct.pack('>i', v)
    if t == 8:
        e = v.encode()
        return struct.pack('>H', len(e)) + e
    if t == 9:
        k, l = v
        return struct.pack('>bi', k if l else 0, len(l)) + b''.join(nbt(k, x) for x in l)
    return b''.join(struct.pack('>b', k) + nbt(8, n) + nbt(k, x) for n, (k, x) in v.items()) + b'\0'


def structure(nom, blocs):
    pal, lst = [], []
    for p, e in sorted(blocs.items(), key=lambda q: (q[0][1], q[0])):
        if e not in pal:
            pal.append(e)
        lst.append({'pos': (9, (3, list(p))), 'state': (3, pal.index(e))})
    haut = max(p[1] for p in blocs) + 1
    p = [dict([('Name', (8, MOD + n))] + ([('Properties', (10, {k: (8, v) for k, v in pr.items()}))] if pr else [])) for n, pr in pal]
    d = {'size': (9, (3, [11, haut, 11])), 'entities': (9, (10, [])), 'blocks': (9, (10, lst)), 'palette': (9, (10, p)), 'DataVersion': (3, 2586)}
    with open(RES + 'data/lemopemodv2/structures/%s.nbt' % nom, 'wb') as f:
        f.write(gzip.compress(b'\x0a\0\0' + nbt(10, d), mtime=0))


# ------------------------------------------------------------------ apercu
def apercu(f):
    """Vue isometrique simple, avec les vraies textures."""
    E = 2
    tx = {'cocotier_log': (tronc(), coupe()), 'cocotier_leaves': (palme(1), palme(-1)), 'noixdecocobloc': (coque(), coque())}

    def face(im, coefs, lum):
        im = im.point(lambda v: v)
        px = im.load()
        out = Image.new('RGBA', im.size)
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[x, y]
                out.putpixel((x, y), (int(r * lum), int(g * lum), int(b * lum), a))
        return out.transform((32, 40), Image.AFFINE, coefs, Image.NEAREST)
    blocs = {}
    for n, (cote, dessus) in tx.items():
        t = Image.new('RGBA', (32, 40))
        for q in (face(cote, (1, 0, 0, -.5, 1, -8), .8), face(cote, (1, 0, -16, .5, 1, -24), .62), face(dessus, (.5, 1, -8, -.5, 1, 8), 1)):
            t.alpha_composite(q)
        blocs[n] = t
    W = Image.new('RGBA', (400 * 4, 420), (150, 195, 225, 255))
    for i, (n, b) in enumerate(ARBRES.items()):
        for (x, y, z), (e, _) in sorted(b.items(), key=lambda q: (q[0][0] + q[0][2], q[0][1])):
            W.alpha_composite(blocs[e], (i * 400 + 184 + (x - z) * 16, 190 + (x + z) * 8 - y * 16))
    W.resize((1600 * E // 2, 420), 0).convert('RGB').save(f)


if __name__ == '__main__':
    ressources()
    for n, b in ARBRES.items():
        structure(n, b)
    if len(sys.argv) > 1:
        apercu(sys.argv[1])
    print('cocotier : ok', {n: len(b) for n, b in ARBRES.items()})
