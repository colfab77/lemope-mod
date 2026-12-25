"""Dessin de la tenue de voyage en laine verdoyante (proposition, rien en jeu). Usage : python3 outils/pratique/tenue.py sortie.png"""
import math
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import fabriquer as F

CREME, CUIR = F.CREME, F.CORNE
MOUSSE = [(34, 58, 34), (44, 74, 42), (54, 88, 50)]
CUIVRE = [(124, 58, 34), (204, 120, 72), (252, 206, 158)]
SABOT = [(40, 32, 30), (54, 44, 40), (70, 58, 52)]
PEAU = [(190, 142, 112), (200, 152, 122)]


def grain(tons, cle):
    return lambda x, y, z: tons[int(F.hasard(math.floor(x), math.floor(y), math.floor(z), cle) * len(tons))]


def bandes(x, y, z):
    return CREME[0] if int(math.floor(y + x * 0.35)) % 3 == 0 else CREME[1 + int(F.hasard(math.floor(x), math.floor(y), math.floor(z)) * 2)]


def visage(x, y, z):
    if z < -3.5 and int(math.floor(y)) == -4 and 1 <= abs(x) < 3:
        return (250, 250, 250) if abs(x) >= 2 else (70, 100, 60)
    return grain(PEAU, 'p')(x, y, z)


def laine(x, y, z):
    """La laine du casque, sans son ombre vers le bas."""
    return F.laine(x, min(y, -6) if y < 0 else -6 + (y % 3) * 0.6, z + y)


def cubes(pleine):
    """pleine : la toison a pousse (5 couches), sinon elle est courte."""
    l = [((-4, -8, -4), (4, 0, 4), visage), ((-4, 0, -2), (4, 12, 2), grain(CREME[1:], 't'))]
    l += [(a, b, p, r, pv) for a, b, p, r, pv in F.cubes_casque()]
    e = 1.1 if pleine else 0
    # gilet de mousse, ceinture et boucle, sangle en travers
    l += [((-4.4, 0, -2.5), (-1.2, 10, 2.5), grain(MOUSSE, 'g')), ((1.2, 0, -2.5), (4.4, 10, 2.5), grain(MOUSSE, 'g')),
          ((-4.4, 0, 2.0), (4.4, 10, 2.6), grain(MOUSSE, 'g')), ((-4.7, 9.2, -2.8), (4.7, 10.9, 2.8), grain(CUIR[:3], 'c')),
          ((-1.2, 8.9, -3.3), (1.2, 11.2, -2.7), F.uni(CUIVRE[1])), ((-0.6, 9.5, -3.5), (0.6, 10.6, -3.2), F.uni(CUIR[0])),
          ((-6, 5.4, -2.95), (6, 6.8, -2.5), grain(CUIR[1:], 's'), (0, 0, 40), (0, 6, 0)),
          ((2.6, 10.2, -4.2), (4.9, 13.4, -2.6), grain(CUIR[1:], 'b')), ((2.4, 10, -4.4), (5.1, 11.3, -2.5), grain(CUIR[:2], 'b'))]
    # pelerine de laine sur les epaules, fermee par une corne ; elle descend plus bas a droite
    l += [((-5.2 - e, -0.7 - e / 2, -3.2 - e), (5.2 + e, 3.4, 3.4 + e), laine), ((-4.2, 3.2, -3.0 - e), (1.6, 5.4 + e, -2.4), laine),
          ((-4.6, 3.2, 2.5), (4.6, 9, 3.4 + e), laine), ((-3.6, 8.8, 2.6), (3.0, 12.6 + e, 3.3 + e), laine), ((-2.2, 12.4, 2.7), (1.0, 15 + e, 3.2 + e), laine),
          ((0.6, 1.2, -4.2 - e), (3.6, 2.4, -3.1 - e), F.corne, (0, 0, 18), (2, 2, 0)), ((0.2, 0.8, -4.0 - e), (1.2, 2.8, -3.1 - e), F.uni(CUIVRE[1]))]
    # clochette de cuivre
    l += [((-1.4, 3.4, -4.4 - e), (0.6, 5.2, -2.9 - e), F.uni(CUIVRE[1])), ((-1.8, 4.8, -4.7 - e), (1.0, 5.6, -2.8 - e), F.uni(CUIVRE[2])),
          ((-0.8, 5.5, -4.0 - e), (0.0, 6.2, -3.4 - e), F.uni(CUIR[0]))]
    for s in (-1, 1):
        def b(x0, y0, z0, x1, y1, z1, p):
            a, c = sorted((s * x0, s * x1))
            l.append(((a, y0, z0), (c, y1, z1), p))
        b(4.05, 0, -2, 8, 10.4, 2, grain(CREME[1:], 't'))
        b(4.05, 10.4, -2, 8, 12, 2, grain(PEAU, 'p'))
        b(4.0, -1.0 - e / 2, -2.8 - e / 2, 8.8 + e, 3.0 + e, 2.8 + e / 2, laine)
        b(3.95, 6.2, -2.35, 8.35, 8.6, 2.35, grain(CUIR[1:], 'm'))
        b(3.9, 8.4 - e / 2, -2.7 - e / 2, 8.7 + e / 2, 10.3, 2.7 + e / 2, laine)
        b(0.02, 12, -2, 4, 17.6, 2, grain(MOUSSE, 'j'))
        b(-0.02 + 0.05, 17.2, -2.2, 4.2, 20.6, 2.2, bandes)
        b(0.05, 20.4, -2.4, 4.4, 24, 2.4, grain(SABOT, 'q'))
        b(0.4, 22, -3.6, 1.95, 24, -2.3, grain(SABOT, 'q'))
        b(2.4, 22, -3.6, 4.0, 24, -2.3, grain(SABOT, 'q'))
        b(0.0, 19.2 - e / 2, -2.8 - e / 2, 4.7 + e / 2, 21.0, 2.8 + e / 2, laine)
    if pleine:  # touffes et fleurs qui ont pousse en route
        for i, (x, y, z) in enumerate(((-7, -2.4, -1), (6.6, -2.2, 0.6), (-3.4, -0.6, -4.9), (4.2, 0.4, -4.9), (-2.6, 5, 4.8), (2.2, 2.4, 4.9), (-0.6, 9.4, 4.7), (-9.9, 1.2, 0), (9.9, 0.6, -1))):
            c = F.FLEURS[i % 3]
            l += [((x - 0.9, y - 0.9, z - 0.9), (x + 0.9, y + 0.9, z + 0.9), F.uni(c)),
                  ((x - 0.4, y - 0.4, z - 1.05), (x + 0.4, y + 0.4, z + 1.05), F.uni((250, 210, 80) if i % 3 != 1 else (240, 150, 60)))]
    return [c if len(c) == 5 else c + (None, None) for c in l]


def rendre(pleine, yaw, L=520, H=860, pitch=10):
    col = np.zeros((H, L, 3), np.uint8) + np.array((44, 50, 60), np.uint8)
    zb = np.full((H, L), 1e9)
    ya, pa, e = math.radians(yaw), math.radians(pitch), L / 24

    def proj(p):
        x, y, z = p[0], p[1] - 7, p[2]
        x, z = x * math.cos(ya) - z * math.sin(ya), x * math.sin(ya) + z * math.cos(ya)
        y, z = y * math.cos(pa) + z * math.sin(pa), z * math.cos(pa) - y * math.sin(pa)
        return np.array((L / 2 - x * e, H / 2 + y * e, z))
    for a, b, peint, r, pv in cubes(pleine):
        lim = {'x0': a[0], 'x1': b[0], 'y0': a[1], 'y1': b[1], 'z0': a[2], 'z1': b[2]}
        for n, coins in F.FACES.values():
            c = [tuple(lim[k[i:i + 2]] for i in (0, 2, 4)) for k in coins.split()]
            w, h = max(1, int(round(math.dist(c[0], c[1])))), max(1, int(round(math.dist(c[0], c[3]))))
            nn, P = F.tourne(n, r, (0, 0, 0)), [proj(F.tourne(p, r, pv)) for p in c]
            e1, e2 = P[1] - P[0], P[3] - P[0]
            det = e1[0] * e2[1] - e1[1] * e2[0]
            if abs(det) < 1e-6:
                continue
            t = np.array([[peint(*[c[0][i] + (c[1][i] - c[0][i]) * (u + .5) / w + (c[3][i] - c[0][i]) * (v + .5) / h - n[i] * .3 for i in range(3)])
                           for u in range(w)] for v in range(h)], np.float32)
            xs, ys = [p[0] for p in P], [p[1] for p in P]
            x0, x1, y0, y1 = max(0, int(min(xs))), min(L - 1, int(max(xs)) + 1), max(0, int(min(ys))), min(H - 1, int(max(ys)) + 1)
            if x1 <= x0 or y1 <= y0:
                continue
            Y, X = np.mgrid[y0:y1 + 1, x0:x1 + 1] + .5
            dx, dy = X - P[0][0], Y - P[0][1]
            u, v = (dx * e2[1] - dy * e2[0]) / det, (dy * e1[0] - dx * e1[1]) / det
            z = P[0][2] + u * e1[2] + v * e2[2]
            zone = zb[y0:y1 + 1, x0:x1 + 1]
            ok = (u >= 0) & (u <= 1) & (v >= 0) & (v <= 1) & (z < zone)
            px = t[np.clip((v * h).astype(int), 0, h - 1), np.clip((u * w).astype(int), 0, w - 1)]
            ombre = min(1.08, 0.62 + 0.42 * max(0, -nn[1]) + 0.32 * abs(nn[2]) + 0.05 * nn[0])
            zone[ok] = z[ok]
            col[y0:y1 + 1, x0:x1 + 1][ok] = np.clip(px[ok] * ombre, 0, 255).astype(np.uint8)
    return Image.fromarray(col)


if __name__ == '__main__':
    vues = [('Toison courte', False, 28), ('Toison pleine', True, 28), ('Toison pleine, de dos', True, 205)]
    out = Image.new('RGB', (520 * 3, 930), (44, 50, 60))
    d = ImageDraw.Draw(out)
    f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 26)
    for i, (t, p, y) in enumerate(vues):
        out.paste(rendre(p, y), (i * 520, 60))
        d.text((i * 520 + 260, 34), t, fill=(236, 236, 228), font=f, anchor='mm')
    out.save(sys.argv[1])
