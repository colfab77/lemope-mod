"""Lit un ancien modele GeckoLib (.geo.json, UV « boite ») pour l'afficher dans les apercus."""
import json
from geo import Model, Cube, FILE_FACE


def charger(path, nom='ancien'):
    g = json.load(open(path))['minecraft:geometry'][0]
    m = Model(nom)
    for b in g['bones']:
        p = b.get('pivot', [0, 0, 0])
        r = b.get('rotation', [0, 0, 0])
        m.bone(b['name'], b.get('parent'), [-p[0], p[1], p[2]], [-r[0], -r[1], r[2]])
        for c in b.get('cubes', []):
            o, s = c['origin'], c['size']
            kw = {}
            if 'rotation' in c:
                cp = c.get('pivot', [0, 0, 0])
                kw['pivot'] = [-cp[0], cp[1], cp[2]]
                kw['rotation'] = [-c['rotation'][0], -c['rotation'][1], c['rotation'][2]]
            cube = Cube([-(o[0] + s[0]), o[1], o[2]], s, 'old', **kw)
            uv = c.get('uv', [0, 0])
            w, h, d = s
            if isinstance(uv, list):
                u, v = uv
                fichier = {'north': ((u + d, v + d), (w, h)), 'east': ((u, v + d), (d, h)),
                           'south': ((u + 2 * d + w, v + d), (w, h)), 'west': ((u + d + w, v + d), (d, h)),
                           'up': ((u + d, v), (w, d)), 'down': ((u + d + w, v), (w, d))}
                if c.get('mirror', b.get('mirror', False)):
                    # UV miroir : est et ouest echanges, chaque face retournee
                    fichier['east'], fichier['west'] = fichier['west'], fichier['east']
                    fichier = {k: ((a[0] + s_[0], a[1]), (-s_[0], s_[1])) for k, (a, s_) in fichier.items()}
            else:
                fichier = {f: (tuple(x['uv']), tuple(x['uv_size'])) for f, x in uv.items()}
            for gf, ff in FILE_FACE.items():
                if ff in fichier:
                    cube.uv[gf] = fichier[ff]
            m.by_name[b['name']].cubes.append(cube)
    return m
