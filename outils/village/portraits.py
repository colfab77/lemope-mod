"""Les portraits des habitants pour le menu du royaume (village/client/RoyaumeScreen.java) : une case par valeur de village/Apparence.java, dans le meme ordre.

    python3 outils/village/portraits.py        (depuis la racine du depot)

Chaque tete est tiree du modele et de la texture du jeu (geo/aubain_*.geo.json) : relancer apres un nouveau visage."""
import json
import os
import re
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, 'outils/dragon_royal')
import geo  # noqa: E402
from rendu import render, view_matrix  # noqa: E402

A = 'src/main/resources/assets/lemopemodv2'
CASE, COLONNES = 48, 8


def ordre():
    s = open('src/main/java/net/mcreator/lemopemod/village/Apparence.java', encoding='utf-8').read()
    return [x.lower() for x in re.findall(r'\b([A-Z][A-Z_0-9]+)\("', s.split('public enum Corps')[0])]


def charger(nom):
    """-> le modele, et pour chaque os la liste de ses parents"""
    g = json.load(open('%s/geo/aubain_%s.geo.json' % (A, nom)))['minecraft:geometry'][0]
    m = geo.Model('t')
    for b in g['bones']:
        p = b.get('pivot', [0, 0, 0])
        m.bone(b['name'], b.get('parent'), [-p[0], p[1], p[2]])
        if b.get('rotation'):
            r = b['rotation']
            m.by_name[b['name']].rotation = [-r[0], -r[1], r[2]]
        for c in b.get('cubes', []):
            o, s = c['origin'], c['size']
            k = dict(pivot=None, rotation=None)
            if c.get('rotation'):
                q, r = c.get('pivot', [0, 0, 0]), c['rotation']
                k = dict(pivot=[-q[0], q[1], q[2]], rotation=[-r[0], -r[1], r[2]])
            i = float(c.get('inflate', 0))
            n = m.cube(b['name'], [-o[0] - s[0] - i, o[1] - i, o[2] - i], [x + 2 * i for x in s], 'x', **k)
            n.uv = {f: (tuple(c['uv'][j]['uv']), tuple(c['uv'][j]['uv_size'])) for f, j in geo.FILE_FACE.items() if j in c['uv']}
    return m


def tete(nom):
    m = charger(nom)
    os_ = {id(c): b for b in m.bones for c in b.cubes}

    def dans(b, n):
        while b:
            if b.name == n:
                return True
            b = m.by_name[b.parent] if b.parent else None
        return False
    img, gl = (np.array(Image.open('%s/textures/entities/aubains/%s%s.png' % (A, nom, s)).convert('RGBA')) for s in ('', '_glow'))
    gl[..., :3] = (gl[..., :3] * .5).astype(gl.dtype)
    T = geo.world_quads(m)
    q = [(v, uv, 0) for v, uv, c in T if not dans(os_[id(c)], 'arme')]
    # cadre : le gros de la tete (le quart le plus loin est fait de cornes et d'oreilles), un peu d'epaules
    p = np.array([x for v, _, c in T if os_[id(c)].name == 'tete' for x in v]) @ view_matrix(24, -6).T
    cx, cz = np.median(p[:, 0]), 0
    bas, haut = np.percentile(p[:, 1], 6), np.percentile(p[:, 1], 88)
    d = max(haut - bas, 4) * (.9 if nom[:3] in ('fen', 'por', 'rat', 'lie') else .68)
    cy = (bas + haut) / 2
    return render(q, [img], (CASE * 4, CASE * 4), 24, -6, glow_textures=[gl], bg=(38, 50, 80), fit=((cx - d, cy - d, cz - .1), (cx + d, cy + d, cz + .1)), ss=1)[0].convert('RGB').resize((CASE, CASE), Image.LANCZOS)


def medaillon():
    """L'enseigne au-dessus de la pancarte (village/client/PancarteRendu.java) : un rond de bois clair cercle d'or. L'objet du metier est dessine devant par le jeu."""
    n = 32
    o = Image.new('RGBA', (n, n))
    h = np.random.RandomState(5).randint(-7, 8, (n, n))
    for y in range(n):
        for x in range(n):
            r = np.hypot(x - 15.5, y - 15.5)
            if r > 15.8:
                continue
            jour = (31 - x - y) / 31
            if r > 14.6:
                c = (52, 32, 10)
            elif r > 11.8:
                c = tuple(v + jour * 42 + h[y, x] for v in ((196, 146, 52) if r < 13.8 else (150, 104, 34)))
            elif r > 10.8:
                c = (40, 26, 14)
            else:
                k = h[y, x] + (-10 if x % 6 == 2 else 0) + jour * 10
                c = (222 + k, 202 + k, 162 + k)
            o.putpixel((x, y), tuple(int(max(0, min(255, v))) for v in c) + (255,))
    o.save(A + '/textures/entities/enseigne.png')


def main():
    medaillon()
    noms = ordre()
    o = Image.new('RGB', (COLONNES * CASE, -(-len(noms) // COLONNES) * CASE))
    for i, n in enumerate(noms):
        o.paste(tete(n), (i % COLONNES * CASE, i // COLONNES * CASE))
    o.save(A + '/textures/screens/village/portraits.png', optimize=True)
    print(len(noms), 'portraits', o.size)


if __name__ == '__main__':
    main()
