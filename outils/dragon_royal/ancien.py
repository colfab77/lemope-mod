"""Lit l'ancien modele Java (ModelRenderer de Blockbench) pour l'afficher dans les apercus."""
import re
import numpy as np
from geo import rot_matrix, matvec


def charger(path):
    src = open(path).read()
    nodes = {}
    num = r'(-?[\d.]+)F?'
    for name in re.findall(r'(\w+) = new ModelRenderer\(this\);', src):
        nodes[name] = {'rp': [0, 0, 0], 'rot': [0, 0, 0], 'boxes': [], 'parent': None}
    for name, a, b, c in re.findall(r'(\w+)\.setRotationPoint\(%s, %s, %s\);' % (num, num, num), src):
        nodes[name]['rp'] = [float(a), float(b), float(c)]
    for parent, child in re.findall(r'(\w+)\.addChild\((\w+)\);', src):
        nodes[child]['parent'] = parent
    for name, a, b, c in re.findall(r'setRotationAngle\((\w+), %s, %s, %s\);' % (num, num, num), src):
        if name in nodes:
            nodes[name]['rot'] = [float(a), float(b), float(c)]
    for name, u, v, rest in re.findall(r'(\w+)\.setTextureOffset\((\d+), (\d+)\)\.addBox\(([^)]*)\);', src):
        vals = [float(x.strip().rstrip('F')) for x in rest.split(',')[:7]]
        nodes[name]['boxes'].append((int(u), int(v), vals))
    roots = re.findall(r'(\w+)\.render\(matrixStack', src)
    return nodes, roots


def quads(path, tid=0):
    import math
    nodes, roots = charger(path)
    out = []

    def mat(name):
        n = nodes[name]
        rx, ry, rz = (math.degrees(a) for a in n['rot'])
        M = rot_matrix(rx, ry, rz)
        rp = n['rp']
        par = mat(n['parent']) if n['parent'] else None

        def f(v):
            w = matvec(M, v)
            w = [w[0] + rp[0], w[1] + rp[1], w[2] + rp[2]]
            return par(w) if par else w
        return f

    for name, n in nodes.items():
        f = mat(name)
        for u, v, (x, y, z, w, h, d, g) in n['boxes']:
            x0, y0, z0 = x - g, y - g, z - g
            x1, y1, z1 = x + w + g, y + h + g, z + d + g
            V = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
            f4, f5, f6, f7, f8, f9 = u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
            f10, f11, f12 = v, v + d, v + d + h
            qs = [([5, 4, 0, 1], f5, f10, f6, f11), ([2, 3, 7, 6], f6, f11, f7, f10), ([0, 4, 7, 3], f4, f11, f5, f12),
                  ([1, 0, 3, 2], f5, f11, f6, f12), ([5, 1, 2, 6], f6, f11, f8, f12), ([4, 5, 6, 7], f8, f11, f9, f12)]
            for idx, u1, v1, u2, v2 in qs:
                pts = []
                for i in idx:
                    p = f(list(V[i]))
                    pts.append([-p[0], 24 - p[1], p[2]])
                uvs = [(u2, v1), (u1, v1), (u1, v2), (u2, v2)]
                out.append((pts, uvs, tid))
    return out
