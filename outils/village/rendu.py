"""Dessine un batiment avec les vrais modeles et textures des blocs (ceux de Minecraft sont telecharges dans ~/.cache, jamais dans le depot)."""
import json
import math
import os
import urllib.request

import numpy as np
from PIL import Image

DEPOT = 'src/main/resources/assets/'
CACHE = os.path.expanduser('~/.cache/lemope_vanilla/')
SOURCE = 'https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/1.16.5/assets/'
NORMALES = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
CIEL = (196, 216, 236)
memo = {}


def fichier(ns, chemin):
    p = DEPOT + ns + '/' + chemin
    if os.path.exists(p):
        return p
    p = CACHE + ns + '/' + chemin
    if os.path.exists(p):
        return p
    if ns != 'minecraft':
        return None
    os.makedirs(os.path.dirname(p), exist_ok=True)
    try:
        with urllib.request.urlopen(SOURCE + ns + '/' + chemin, timeout=30) as r:
            o = r.read()
    except urllib.error.HTTPError:
        return None
    with open(p, 'wb') as f:
        f.write(o)
    return p


def ns_de(r):
    return r.split(':', 1) if ':' in r else ('minecraft', r)


def modele(ref):
    if ref in memo:
        return memo[ref]
    ns, ch = ns_de(ref)
    f = fichier(ns, 'models/' + ch + '.json') if not ch.startswith('builtin') else None
    m = json.load(open(f, encoding='utf8')) if f else {}
    r = {'textures': {}, 'elements': None}
    if 'parent' in m:
        a = modele(m['parent'])
        r = {'textures': dict(a['textures']), 'elements': a['elements']}
    r['textures'].update(m.get('textures', {}))
    if 'elements' in m:
        r['elements'] = m['elements']
    memo[ref] = r
    return r


def texture(ref):
    k = ('t', ref)
    if k not in memo:
        ns, ch = ns_de(ref)
        f = fichier(ns, 'textures/' + ch + '.png')
        im = Image.open(f).convert('RGBA') if f else Image.new('RGBA', (16, 16), (200, 60, 200, 255))
        if im.height > im.width:
            im = im.crop((0, 0, im.width, im.width))
        memo[k] = np.asarray(im)
    return memo[k]


def correspond(quand, etat):
    if 'OR' in quand:
        return any(correspond(q, etat) for q in quand['OR'])
    return all(etat.get(k, 'false') in str(v).lower().split('|') for k, v in quand.items())


def variantes(bloc, etat):
    ns, n = ns_de(bloc)
    f = fichier(ns, 'blockstates/' + n + '.json')
    if not f:
        return []
    bs = json.load(open(f, encoding='utf8'))
    un = lambda v: v[0] if isinstance(v, list) else v
    if 'multipart' in bs:
        return [un(p['apply']) for p in bs['multipart'] if 'when' not in p or correspond(p['when'], etat)]
    for k, v in bs['variants'].items():
        if all(etat.get(a.split('=')[0], a.split('=')[1]) == a.split('=')[1] for a in k.split(',') if '=' in a):
            return [un(v)]
    return []


def rot(axe, deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    return np.array({'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axe])


def boite(de, a, tex, uv=None):
    return {'from': de, 'to': a, 'faces': {f: {'texture': tex} for f in NORMALES}}


def speciaux(n, etat):
    """Les blocs que le jeu dessine a part : coffres et lits. Formes simples, couleurs justes."""
    tour = {'south': 0, 'west': 90, 'north': 180, 'east': 270}.get(etat.get('facing', 'south'), 0)
    if n.endswith('chest'):
        t = 'minecraft:block/oak_planks' if n == 'chest' else 'minecraft:block/barrel_top'
        return [([boite([1, 0, 1], [15, 14, 15], t), boite([0.9, 9, 0.9], [15.1, 10, 15.1], 'minecraft:block/dark_oak_planks'),
                  boite([7, 7, 15], [9, 11, 16], 'minecraft:block/iron_block')], tour)]
    if n.endswith('_bed'):
        c = 'minecraft:block/' + n[:-4] + '_wool'
        l = [boite([0, 3, 0], [16, 9, 16], c), boite([0, 3, 0], [16, 5, 16], 'minecraft:block/oak_planks')]
        if etat.get('part') == 'head':
            l.append(boite([1, 9, 8], [15, 10.5, 15], 'minecraft:block/white_wool'))
        return [(l, tour)]
    if n == 'water':
        return [([boite([0, 0, 0], [16, 14, 16], 'minecraft:block/light_blue_concrete')], 0)]
    return None


def faces(bloc, etat):
    """[(coins 3D (4x3), uv (4x2), texture, normale, face pleine ?)] dans le repere du bloc."""
    cle = ('f', bloc, tuple(sorted(etat.items())))
    if cle in memo:
        return memo[cle]
    sortie = []
    sp = speciaux(bloc.split(':')[1], etat)
    if sp:
        lots = [(els, {}, 0, -t, False) for els, t in sp]
    else:
        lots = []
        for v in variantes(bloc, etat):
            m = modele(v['model'])
            if m['elements']:
                lots.append((m['elements'], m['textures'], v.get('x', 0), v.get('y', 0), v.get('uvlock', False)))
    for els, tex, rx, ry, lock in lots:
        R = rot('y', -ry) @ rot('x', -rx)
        for e in els:
            x0, y0, z0 = e['from']
            x1, y1, z1 = e['to']
            for f, d in e['faces'].items():
                n = NORMALES[f]
                c = {'up': [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)],
                     'down': [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)],
                     'north': [(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)],
                     'south': [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
                     'west': [(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)],
                     'east': [(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)]}[f]
                uv = d.get('uv') or {'up': (x0, z0, x1, z1), 'down': (x0, 16 - z1, x1, 16 - z0), 'north': (16 - x1, 16 - y1, 16 - x0, 16 - y0),
                                     'south': (x0, 16 - y1, x1, 16 - y0), 'west': (z0, 16 - y1, z1, 16 - y0),
                                     'east': (16 - z1, 16 - y1, 16 - z0, 16 - y0)}[f]
                U = [(uv[0], uv[1]), (uv[2], uv[1]), (uv[2], uv[3]), (uv[0], uv[3])]
                k = d.get('rotation', 0) // 90
                U = U[-k:] + U[:-k] if k else U
                P = np.array(c, float) / 16
                N = np.array(n, float)
                r = e.get('rotation')
                if r:
                    o = np.array(r['origin']) / 16
                    M = rot(r['axis'], r['angle'])
                    P, N = (P - o) @ M.T + o, M @ N
                    if r.get('rescale'):
                        ech = np.full(3, 1 / math.cos(math.radians(r['angle'])))
                        ech['xyz'.index(r['axis'])] = 1
                        P = (P - o) * ech + o
                P, N = (P - .5) @ R.T + .5, R @ N
                t = d['texture']
                while t.startswith('#'):
                    t = tex.get(t[1:], 'minecraft:block/missing')
                sortie.append((P, np.array(U, float) / 16, t, N, 'tintindex' in d))
    memo[cle] = sortie
    return sortie


def dessine(plan, az=35, el=28, ech=14, herbe=2, coupe=None, taille=None):
    """az : l'angle autour du batiment (0 = plein nord, la facade). coupe : cache tout ce qui est plus haut (vue de l'interieur)."""
    b = {p: v for p, v in plan.b.items() if coupe is None or p[1] <= coupe}
    if herbe:
        eau = getattr(plan, 'eau', lambda x, z: False)
        for x in range(-herbe, plan.taille[0] + herbe):
            for z in range(-herbe, plan.taille[2] + herbe):
                if eau(x, z):
                    for y in range(plan.sol):
                        b.setdefault((x, y, z), ('minecraft:water', ()))
                else:
                    b.setdefault((x, plan.sol, z), ('minecraft:grass_block', (('snowy', 'false'),)))
                if plan.nom_en((x, 0, z)) == 'air' and (x, 0, z) in plan.b:
                    b[(x, -1, z)] = ('minecraft:black_concrete', ())  # le fond d'un puits
    ss = 2
    a, e = math.radians(180 - az), math.radians(el)
    droite = np.array([math.cos(a), 0, -math.sin(a)])
    vers = np.array([math.sin(a) * math.cos(e), math.sin(e), math.cos(a) * math.cos(e)])  # vers la camera
    haut = np.cross(vers, droite)
    pts = np.array(list(b.keys()), float)
    coins = np.concatenate([pts, pts + 1, pts + [1, 0, 0], pts + [0, 0, 1]])
    s = ech * ss
    X, Y = coins @ droite * s, -(coins @ haut) * s
    ox, oy = X.min() - 8, Y.min() - 8
    W, H = int(X.max() - ox + 8), int(Y.max() - oy + 8)
    img = np.empty((H, W, 3), np.uint8)
    img[:] = CIEL
    zb = np.full((H, W), -1e9, np.float32)
    opaque = {p for p in b if plan.plein(p) or p not in plan.b and b[p][0].endswith(('grass_block', 'water'))}
    lum = np.array([.35, .85, -.55 if az < 90 or az > 270 else .55])
    lum = lum / np.linalg.norm(lum)
    for p, (bloc, etat) in b.items():
        for P, UV, t, N, teinte in faces(bloc, dict(etat)):
            if N @ vers <= 1e-3:
                continue
            v = np.rint(N).astype(int)
            if abs(np.abs(N).max() - 1) < 1e-3:
                q = (p[0] + v[0], p[1] + v[1], p[2] + v[2])
                bord = (P @ N).max()
                if q in opaque and bord > (.99 if N.sum() > 0 else -.01):
                    continue
            Q = P + p
            x, y, z = Q @ droite * s - ox, -(Q @ haut) * s - oy, Q @ vers
            M = np.array([[x[1] - x[0], x[3] - x[0]], [y[1] - y[0], y[3] - y[0]]])
            det = M[0, 0] * M[1, 1] - M[0, 1] * M[1, 0]
            if abs(det) < 1e-6:
                continue
            i0, i1, j0, j1 = max(0, int(x.min())), min(W, int(x.max()) + 2), max(0, int(y.min())), min(H, int(y.max()) + 2)
            gx, gy = np.meshgrid(np.arange(i0, i1) + .5 - x[0], np.arange(j0, j1) + .5 - y[0])
            u, w = (gx * M[1, 1] - gy * M[0, 1]) / det, (gy * M[0, 0] - gx * M[1, 0]) / det
            ok = (u >= -1e-6) & (u <= 1 + 1e-6) & (w >= -1e-6) & (w <= 1 + 1e-6)
            prof = z[0] + u * (z[1] - z[0]) + w * (z[3] - z[0])
            zone = zb[j0:j1, i0:i1]
            ok &= prof > zone + 1e-4
            if not ok.any():
                continue
            T = texture(t)
            n = T.shape[0]
            tu = UV[0, 0] + u * (UV[1, 0] - UV[0, 0]) + w * (UV[3, 0] - UV[0, 0])
            tv = UV[0, 1] + u * (UV[1, 1] - UV[0, 1]) + w * (UV[3, 1] - UV[0, 1])
            px = T[np.clip((tv * n).astype(int), 0, n - 1), np.clip((tu * n).astype(int), 0, n - 1)]
            ok &= px[..., 3] > 100
            f = .58 + .5 * max(0, N @ lum)
            coul = px[..., :3] * f
            if teinte:
                coul = coul * (np.array([184, 148, 95] if 'tiroir' in bloc else [124, 189, 80]) / 255)
            img[j0:j1, i0:i1][ok] = np.clip(coul[ok], 0, 255).astype(np.uint8)
            zone[ok] = prof[ok]
    # ombre douce dans les creux, d'apres la profondeur
    fond = zb < -1e8
    ombre = np.zeros((H, W), np.float32)
    for r in (5, 10):
        for dx, dy in ((r, 0), (-r, 0), (0, r), (0, -r)):
            d = np.roll(zb, (dy, dx), (0, 1)) - zb
            ombre += np.clip(d - .12 * r / 5, 0, .8) * (d < 3)
    k = np.where(fond, 1, 1 - np.clip(ombre * .07, 0, .32))
    img = (img * k[..., None]).astype(np.uint8)
    im = Image.fromarray(img).resize((W // ss, H // ss), Image.LANCZOS)
    return im
