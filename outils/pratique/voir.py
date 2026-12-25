"""Planche des objets pratiques : icones, lits et casque porte. Usage : python3 outils/pratique/voir.py sortie.png"""
import math
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path[:0] = [ICI, os.path.join(ICI, '..', 'aliments')]
import fabriquer as F  # noqa: E402
import importlib.util  # noqa: E402

s = importlib.util.spec_from_file_location('rendu_blocs', os.path.join(ICI, '..', 'aliments', 'rendu.py'))
R = importlib.util.module_from_spec(s)
s.loader.exec_module(R)


def tete(yaw, taille=420, pitch=14):
    """Le casque sur une tete, avec un tampon de profondeur."""
    quads, im = F.casque()
    tex = np.asarray(im)
    faces = [(q[1:4], [q[4 + 5 * i:9 + 5 * i] for i in range(4)], tex) for q in quads]
    mannequin = np.zeros((8, 8, 4), np.uint8)
    mannequin[:] = (198, 150, 120, 255)
    mannequin[4, 1:3], mannequin[4, 5:7] = (60, 60, 120, 255), (60, 60, 120, 255)
    for a, b, face in (((-4, -8, -4), (4, 0, 4), mannequin), ((-4, 0, -2), (4, 7, 2), mannequin[:1] // 2 + 60)):
        lim = {'x0': a[0], 'x1': b[0], 'y0': a[1], 'y1': b[1], 'z0': a[2], 'z1': b[2]}
        for nom, (n, coins) in F.FACES.items():
            c = [[lim[k[i:i + 2]] for i in (0, 2, 4)] for k in coins.split()]
            faces.append((n, [p + list(uv) for p, uv in zip(c, ((0, 0), (1, 0), (1, 1), (0, 1)))], face if nom == 'avant' else face[:1, :1]))
    col, zb = np.zeros((taille, taille, 3), np.uint8) + np.array((52, 58, 70), np.uint8), np.full((taille, taille), 1e9)
    ya, pa, e = math.radians(yaw), math.radians(pitch), taille / 24

    def proj(p):
        x, y, z = p[0], p[1] + 4, p[2]
        x, z = x * math.cos(ya) - z * math.sin(ya), x * math.sin(ya) + z * math.cos(ya)
        y, z = y * math.cos(pa) - z * math.sin(pa) * -1, z * math.cos(pa) - y * math.sin(pa)
        return np.array((taille / 2 - x * e, taille / 2 + y * e, z))
    for n, c, t in faces:
        P = [proj(p) for p in c]
        e1, e2 = P[1] - P[0], P[3] - P[0]
        det = e1[0] * e2[1] - e1[1] * e2[0]
        if abs(det) < 1e-6:
            continue
        xs, ys = [p[0] for p in P], [p[1] for p in P]
        x0, x1, y0, y1 = max(0, int(min(xs))), min(taille - 1, int(max(xs)) + 1), max(0, int(min(ys))), min(taille - 1, int(max(ys)) + 1)
        if x1 <= x0 or y1 <= y0:
            continue
        Y, X = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
        dx, dy = X - P[0][0], Y - P[0][1]
        a, b = (dx * e2[1] - dy * e2[0]) / det, (dy * e1[0] - dx * e1[1]) / det
        z = P[0][2] + a * e1[2] + b * e2[2]
        ok = (a >= 0) & (a <= 1) & (b >= 0) & (b <= 1) & (z < zb[y0:y1 + 1, x0:x1 + 1])
        u, v = c[0][3] + a * (c[1][3] - c[0][3]), c[0][4] + b * (c[3][4] - c[0][4])
        h, w = t.shape[:2]
        px = t[np.clip((v * h).astype(int), 0, h - 1), np.clip((u * w).astype(int), 0, w - 1), :3]
        ombre = 0.62 + 0.38 * max(0, -n[1]) + 0.2 * abs(n[2])
        zb[y0:y1 + 1, x0:x1 + 1][ok] = z[ok]
        col[y0:y1 + 1, x0:x1 + 1][ok] = np.clip(px[ok] * min(1, ombre), 0, 255).astype(np.uint8)
    return Image.fromarray(col)


if __name__ == '__main__':
    out = Image.new('RGB', (1260, 1000), (52, 58, 70))
    for i, n in enumerate(('cle_arcanum', 'corde_remontee', 'poseur_torches', 'poseur_torches_actif', 'casque_laine_verdoyante')):
        im = Image.open(F.A + '/textures/items/%s.png' % n).convert('RGBA').resize((176, 176), Image.NEAREST)
        out.paste(im, (30 + i * 240, 20), im)
    for i, n in enumerate(F.LITS):
        for k, yaw in enumerate((-35, 145)):
            r = R.rendre(F.A, 'item/' + n, 420, yaw)
            out.paste(r.resize((315, 315)), (i * 630 + k * 315, 215), r.resize((315, 315)))
    for i, y in enumerate((25, -70, 180)):
        out.paste(tete(y), (i * 420, 560))
    out.save(sys.argv[1])
