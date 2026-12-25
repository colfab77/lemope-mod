"""Baton du necromancien, redessine en gardant l'original : colonne vertebrale en S, eperons dans le dos,
crane, deux cornes rouge sang en croissant autour d'une orbe, et la lame d'os au talon.

Usage (depuis la racine) :
    python3 outils/necromancie/baton.py                 ecrit le baton dans le mod
    python3 outils/necromancie/baton.py --planche X.png planche avant / apres
L'ancien reste visible en jeu : /give @p lemopemodv2:batonnecromancien_1{CustomModelData:1}
"""
import json
import math
import os
import sys

import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path = [p for p in sys.path if os.path.abspath(p or '.') != ICI]
sys.path.insert(0, os.path.join(ICI, '..', 'chevaliers'))
import fabriquer as C  # noqa: E402  (celui des chevaliers : ecrit les pieces et les poses)
for _n in ('armes', 'matieres'):
    sys.modules.pop(_n, None)
sys.path.insert(0, os.path.join(ICI, '..', 'givrelithe_armes'))
import armes  # noqa: E402
import dense2  # noqa: E402
import texture  # noqa: E402
from texture import noise2  # noqa: E402

_avant = texture.paint_face
COULEURS = {'n_os': (206, 194, 172), 'n_vieux': (150, 136, 118), 'n_eperon': (96, 88, 84), 'n_corne': (92, 12, 16),
            'n_orbe': (206, 18, 22), 'n_oeil': (150, 10, 16), 'n_noir': (34, 26, 32), 'n_cuir': (70, 24, 30)}
for _n, _c in COULEURS.items():
    texture.PAL[_n] = _c
    dense2.FIN[_n] = 4


def paint_face(img, glow, c, f, u, v, w, h):
    if c.mat not in COULEURS:
        return _avant(img, glow, c, f, u, v, w, h)
    mat, base = c.mat, np.array(COULEURS[c.mat], float)
    yy, xx = np.mgrid[0:h, 0:w]
    gy, gx = yy / max(1, h - 1), xx / max(1, w - 1)
    cote = f not in ('up', 'down')
    n1, n2 = noise2(w, h, c.seed * 13 + 1, 5), noise2(w, h, c.seed * 7 + 3, 2)
    col = np.repeat(base[None, None], h, 0).repeat(w, 1)
    ombre = {'up': 1.12, 'down': 0.66}.get(f, 1.0) + (n1 - 0.5) * 0.18
    ombre = np.ones((h, w)) * ombre
    e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    lum = np.zeros((h, w), bool)
    if mat in ('n_os', 'n_vieux'):
        # os poli : clair au milieu, brun dans les creux, pores et fines fissures
        if cote:
            ombre += 0.10 - 0.20 * gy
        bord = (e == 0) & (min(w, h) >= 4)
        col[bord] = col[bord] * 0.72 + np.array((92, 62, 44)) * 0.28
        pores = (n2 > 0.86) & ~bord
        col[pores] = col[pores] * 0.62
        if min(w, h) >= 8:
            x = (w * 0.3 + noise2(1, h, c.seed + 9, 3)[:, 0] * w * 0.4).astype(int)
            fente = (np.abs(xx - x[:, None]) < 0.6) & (gy > 0.15) & (gy < 0.7)
            col[fente] = (84, 58, 44)
    elif mat == 'n_eperon':
        ombre += 0.22 - 0.4 * gy + ((xx + yy) % 5 == 0) * 0.08
    elif mat == 'n_corne':
        # anneaux de croissance, arete rouge vif vers la pointe
        k, n = getattr(c, 'etage', (0, 1))
        t = (k + (1 - gy if cote else 0.5)) / n
        col = np.array((46, 6, 12.)) + (np.array((176, 22, 22.)) - np.array((46, 6, 12.))) * np.clip(t, 0, 1)[..., None] ** 1.2
        if cote:
            ombre += np.where(yy % 6 == 0, -0.28, np.where(yy % 6 == 1, 0.14, 0)) * (1 - t * 0.6)
            if f in ('east', 'west'):
                ombre += np.where((xx == 0) | (xx == w - 1), 0.22, 0)
    elif mat == 'n_orbe':
        # sang en fusion : taches lisses, coeur clair
        t = np.clip(noise2(w, h, c.seed * 3 + 5, 6) * 1.25 - 0.1 - 0.25 * gy * cote, 0, 1)[..., None]
        col = np.array((150, 6, 16.)) + (np.array((255, 104, 62.)) - np.array((150, 6, 16.))) * np.floor(t * 5) / 5
        ombre[:] = 1
        lum[:] = True
    elif mat == 'n_oeil':
        col[e >= max(1, min(w, h) // 4)] = (255, 70, 48)
        ombre[:] = 1
        lum[:] = True
    elif mat == 'n_cuir':
        tour = (yy + (xx if f in ('north', 'east') else w - 1 - xx)) % 5
        ombre += np.where(tour == 0, -0.45, np.where(tour == 1, 0.25, 0))
    col = np.clip(col * ombre[..., None], 0, 255)
    img[v:v + h, u:u + w, :3] = col
    img[v:v + h, u:u + w, 3] = 255
    if lum.any():
        glow[v:v + h, u:u + w, :3] = col
        glow[v:v + h, u:u + w, 3] = 255


texture.paint_face = paint_face


def axe(y):
    """La colonne : un S dans le plan de l'arme. Rend (z, penche en degres)."""
    z = lambda v: 2.3 * math.sin((v + 1.5) / 9.5) + 0.0045 * v * v * (1 if v < 0 else -0.35)
    return z(y), math.degrees(math.atan2(z(y + 0.1) - z(y - 0.1), 0.2))


def pointe(a, base, angle, longueur, larg, mat, n=4, courbe=0.0, plat=0.7, fin=0.2):
    """Corne ou eperon : n troncons qui s'affinent et tournent. angle : 0 vers le haut, positif vers +Z."""
    y, z = base
    L = longueur / n
    for k in range(n):
        s = larg * (1 - (1 - fin) * k / max(1, n - 1))
        r = math.radians(angle)
        a.cube(-s * plat / 2, y, z - s / 2, s * plat, L * 1.12, s, mat, rot=(angle, 0, 0), piv=(0, y, z), etage=(k, n))
        y, z = y + math.cos(r) * L, z + math.sin(r) * L
        angle += courbe / n


def baton():
    a = armes.Forge('baton')
    # vertebres
    y, k = -13.0, 0
    while y < 17.0:
        z, p = axe(y)
        prise = -2.6 < y < 2.6
        t = 1.0 + 0.012 * (y + 13)
        rot, piv = (p, 0, 0), (0, y, z)
        a.cube(-0.42 * t, y - 0.1, z - 0.42 * t, 0.84 * t, 1.5, 0.84 * t, 'n_vieux', rot=rot, piv=piv)
        if prise:
            a.cube(-0.62, y, z - 0.62, 1.24, 1.42, 1.24, 'n_cuir', rot=rot, piv=piv)
        else:
            a.cube(-0.72 * t, y + 0.12, z - 0.68 * t, 1.44 * t, 0.86, 1.36 * t, 'n_os', rot=rot, piv=piv)
            a.cube(-0.58 * t, y + 0.02, z - 0.84 * t, 1.16 * t, 0.5, 1.68 * t, 'n_os', rot=rot, piv=piv)
            # apophyses : une aile de chaque cote, un eperon dans le dos
            for s in (-1, 1):
                a.cube(s * 1.02 * t - 0.42, y + 0.36, z - 0.24, 0.84, 0.42, 0.48, 'n_vieux', rot=(p, 0, -s * 20), piv=(s * 0.7, y + 0.5, z))
            grand = 1.9 + 0.7 * math.sin((y + 13) / 30 * math.pi) if (y > 7 or y < -4.5) else 0.9
            pointe(a, (y + 0.75, z + 0.55), 100 + p, grand * 1.15, 0.62, 'n_eperon', n=3, courbe=52, plat=0.62)
        y += 1.5
        k += 1
    for y in (-3.1, 2.85):
        z, p = axe(y)
        a.cube(-0.85, y, z - 0.85, 1.7, 0.55, 1.7, 'n_noir', rot=(p, 0, 0), piv=(0, y, z))
    # talon : lame d'os recourbee
    z, p = axe(-13)
    a.cube(-0.7, -13.7, z - 0.75, 1.4, 1.0, 1.5, 'n_noir')
    pointe(a, (-13.4, z), 196, 4.4, 1.5, 'n_eperon', n=5, courbe=-46, plat=0.36, fin=0.16)
    # crane de dragon, gueule ouverte vers le haut : deux machoires d'ou sortent les cornes
    z, _ = axe(17)
    y = 16.8
    a.cube(-1.05, y - 0.2, z - 1.25, 2.1, 1.3, 2.5, 'n_vieux')
    a.cube(-1.35, y + 0.8, z - 1.7, 2.7, 1.7, 3.4, 'n_os')
    for s, inc, L in ((-1, 40, 3.9), (1, 34, 4.4)):
        r = (s * inc, 0, 0)
        pv = (0, y + 1.3, z + s * 0.7)
        a.cube(-1.15, y + 1.1, z + s * 0.7 - 1.0, 2.3, L, 2.0, 'n_os', rot=r, piv=pv)
        a.cube(-0.88, y + 1.1 + L, z + s * 0.7 - 0.8, 1.76, 0.75, 1.6, 'n_vieux', rot=r, piv=pv)
        for c in (-1, 1):
            # arcade et oeil qui luit
            a.cube(c * 1.2 - 0.22, y + 3.0, z + s * 0.7 - 0.55, 0.44, 0.95, 1.1, 'n_noir', rot=r, piv=pv)
            a.cube(c * 1.32 - 0.2, y + 3.2, z + s * 0.7 - 0.3, 0.4, 0.55, 0.6, 'n_oeil', rot=r, piv=pv)
            a.cube(c * 1.1 - 0.35, y + 4.0, z + s * 0.7 - 0.8, 0.7, 0.4, 1.6, 'n_vieux', rot=r, piv=pv)
            # crocs vers l'orbe
            for i, d in enumerate((2.2, 3.1, 4.0)):
                a.cube(c * 0.72 - 0.17, y + d, z + s * 0.7 - s * 1.0 - 0.42, 0.34, 0.34, 0.84, 'n_os', rot=r, piv=pv)
        # epines derriere le crane
        q = math.radians(s * inc)
        for d, l in ((1.4, 2.3), (3.0, 2.8)):
            pointe(a, (y + 1.3 + math.cos(q) * d - abs(math.sin(q)) * 0.9, z + s * 0.7 + math.sin(q) * d + s * math.cos(q) * 0.9), s * 98, l, 0.8,
                   'n_eperon', n=4, courbe=s * 60, plat=0.7)
        # corne en croissant
        pointe(a, (y + 1.3 + math.cos(q) * (L + 0.4), z + s * 0.7 + math.sin(q) * (L + 0.4)), s * 58, 9.6 if s < 0 else 10.4, 2.1, 'n_corne', n=9,
               courbe=-s * 104, plat=0.62, fin=0.12)
        pointe(a, (y + 1.3 + math.cos(q) * (L + 1.6), z + s * 0.7 + math.sin(q) * (L + 2.0) + s * 0.6), s * 100, 2.2, 0.8, 'n_corne', n=3, courbe=s * -40)
    # orbe de sang
    o = (y + 7.9, z)
    for d in ((3.4, 1.6, 1.6), (1.6, 3.4, 1.6), (1.6, 1.6, 3.4), (3.0, 2.7, 1.5), (3.0, 1.5, 2.7), (2.7, 3.0, 1.5), (1.5, 3.0, 2.7), (2.7, 1.5, 3.0),
              (1.5, 2.7, 3.0), (2.5, 2.5, 2.5)):
        a.cube(-d[0] / 2, o[0] - d[1] / 2, o[1] - d[2] / 2, d[0], d[1], d[2], 'n_orbe')
    for i, (dy, dz, s) in enumerate(((2.3, 0.8, 0.5), (-2.2, -0.5, 0.42), (2.7, -0.9, 0.34))):
        a.cube(-s / 2 + (0.5 - 0.5 * i), o[0] + dy, o[1] + dz, s, s, s, 'n_orbe', rot=(45, 0, 45))
    return a.m


NOM = 'batonnecromancien_1'
ANCIEN = {'parent': 'lemopemodv2:custom/baton_de_necromancien_restilage',
          'textures': {'0': 'lemopemodv2:blocks/texture_baton_necromancien_restilage',
                       'particle': 'lemopemodv2:items/texture_baton_necromancien_restilage'}}


def ecrire():
    m = baton()
    C.piece(NOM, m, C.en_main)
    C.modele_objet(NOM, m, (0, 0.8, 0.42))
    chemin = os.path.join(C.A, 'models/item/%s.json' % NOM)
    with open(chemin, encoding='utf-8') as f:
        d = json.load(f)
    # dans l'inventaire : plus epais que nature, sinon on ne voit qu'un trait
    g = d['display']['gui']
    e, k = g['scale'][1], 1.6
    g['scale'] = [round(e * k, 3), e, round(e * k, 3)]
    d['overrides'] = [{'predicate': {'custom_model_data': 1}, 'model': 'lemopemodv2:custom/%s_ancien' % NOM}]
    C.ecrire('models/item/%s.json' % NOM, d, indent=1)
    C.ecrire('models/custom/%s_ancien.json' % NOM, ANCIEN, indent=1)
    print(sum(len(b.cubes) for b in m.bones), 'cubes')


def planche(sortie):
    from PIL import Image, ImageDraw
    import planche as P
    q, im = P.A.modele_json('custom/%s_ancien' % NOM if os.path.exists(os.path.join(C.A, 'models/custom/%s_ancien.json' % NOM)) else 'item/' + NOM)
    q = [([(v[0], -v[2], v[1]) for v in vs], uv, t) for vs, uv, t in q]
    out = Image.new('RGB', (1900, 1000), P.FOND)
    d = ImageDraw.Draw(out)
    out.paste(P.render(q, im, (380, 900), 0, 0, bg=P.FOND)[0], (0, 90))
    m = baton()
    img, gl = P.voir.peint(m, 4)
    n = P.voir.quads(m)
    for i, yaw in enumerate((90, 50, 0)):
        out.paste(P.render(n, [img], (330, 900), yaw, -3, glow_textures=[gl], bg=P.FOND)[0], (400 + i * 300, 90))
    haut = [(vs, uv, t) for vs, uv, t in n if min(v[1] for v in vs) > 13]
    out.paste(P.render(haut, [img], (600, 900), 62, -8, glow_textures=[gl], bg=P.FOND)[0], (1300, 90))
    for x, t in ((20, 'Avant'), (420, 'Après'), (1320, 'La tête')):
        d.text((x, 24), t, fill=P.TITRE, font=P.A.police(34))
    out.save(sortie)


if __name__ == '__main__':
    if '--planche' in sys.argv:
        planche(sys.argv[sys.argv.index('--planche') + 1])
    else:
        ecrire()
