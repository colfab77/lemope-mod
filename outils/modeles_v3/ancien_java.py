"""Lit un ancien modele Java (Blockbench « Modded entity », ModelRenderer) pour les apercus de comparaison."""
import os
import re
import commun
from geo import Model, Cube, FILE_FACE

FICHIERS = {'reine': 'TortuereineRenderer.java', 'robe': 'ReinetortueavecdressRenderer.java'}


def charger(path, nom='ancien'):
    src = open(path).read()
    m = Model(nom)
    rel, parent, rot, cubes = {}, {}, {}, {}
    for n, x, y, z in re.findall(r'(\w+)\.setRotationPoint\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F\)', src):
        rel[n] = (float(x), float(y), float(z))
    for p, c in re.findall(r'(\w+)\.addChild\((\w+)\)', src):
        parent[c] = p
    for n, x, y, z in re.findall(r'setRotationAngle\((\w+), ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F\)', src):
        rot[n] = tuple(float(a) * 57.2958 for a in (x, y, z))
    for n, u, v, args in re.findall(r'(\w+)\.setTextureOffset\((\d+), (\d+)\)\.addBox\(([^)]*)\)', src):
        a = [float(t.strip().rstrip('F')) for t in args.split(',')[:6]]
        cubes.setdefault(n, []).append((int(u), int(v), a))
    absol = {}

    def piv(n):
        if n in absol:
            return absol[n]
        x, y, z = rel[n]
        if n in parent:
            px, py, pz = piv(parent[n])
            absol[n] = (px + x, py - y, pz + z)
        else:
            absol[n] = (x, 24 - y, z)
        return absol[n]
    ordre = sorted(rel, key=lambda n: (n in parent))
    for n in ordre:
        p = piv(n)
        rx, ry, rz = rot.get(n, (0, 0, 0))
        m.bone(n, parent.get(n), list(p), [-rx, ry, -rz])
        for u, v, (x, y, z, w, h, d) in cubes.get(n, []):
            c = Cube([p[0] + x, p[1] - (y + h), p[2] + z], [w, h, d], 'old')
            fichier = {'north': ((u + d, v + d), (w, h)), 'east': ((u, v + d), (d, h)),
                       'south': ((u + 2 * d + w, v + d), (w, h)), 'west': ((u + d + w, v + d), (d, h)),
                       'up': ((u + d, v), (w, d)), 'down': ((u + d + w, v), (w, d))}
            for gf, ff in FILE_FACE.items():
                c.uv[gf] = fichier[ff]
            m.by_name[n].cubes.append(c)
    return m


def ecrire_geo(variante):
    """Pour les apercus : on garde l'ancien modele Java sous forme de Model (voir apercus.comparaison)."""
    path = os.path.join(commun.RACINE, 'src/main/java/net/mcreator/lemopemod/entity/renderer', FICHIERS[variante])
    return charger(path)
