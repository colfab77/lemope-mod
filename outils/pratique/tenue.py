"""La tenue de berger en laine verdoyante. Appele par fabriquer.py ; apercu : python3 outils/pratique/tenue.py sortie.png"""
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


NIVEAUX = 5
PIVOTS = {'armorBody': (0, 0, 0), 'armorBelt': (0, 0, 0), 'armorRightArm': (-5, 2, 0), 'armorLeftArm': (5, 2, 0), 'armorRightLeg': (-1.9, 12, 0),
          'armorLeftLeg': (1.9, 12, 0), 'armorRightBoot': (-1.9, 12, 0), 'armorLeftBoot': (1.9, 12, 0)}


def morceaux(n):
    """Les cubes par partie du corps, pour une toison de n couches (0 a 5) : la laine gonfle et les fleurs sortent."""
    e = 1.2 * n / NIVEAUX
    # chemise, gilet de mousse et sangle en travers
    corps = [((-4.3, -0.1, -2.3), (4.3, 12.1, 2.3), grain(CREME[1:], 't')),
             ((-4.5, 0, -2.6), (-1.2, 10, 2.6), grain(MOUSSE, 'g')), ((1.2, 0, -2.6), (4.5, 10, 2.6), grain(MOUSSE, 'g')),
             ((-4.5, 0, 2.1), (4.5, 10, 2.7), grain(MOUSSE, 'g')),
             ((-6, 5.4, -3.0), (6, 6.8, -2.55), grain(CUIR[1:], 's'), (0, 0, 40), (0, 6, 0)),
             ((2.6, 10.4, -4.3), (4.9, 13.6, -2.7), grain(CUIR[1:], 'b')), ((2.4, 10.2, -4.5), (5.1, 11.5, -2.6), grain(CUIR[:2], 'b'))]
    # pelerine de laine, fermee par une corne ; elle descend plus bas derriere
    corps += [((-5.2 - e, -0.7 - e / 2, -3.2 - e), (5.2 + e, 3.4, 3.4 + e), laine), ((-4.2, 3.2, -3.05 - e), (1.6, 5.4 + e, -2.45), laine),
              ((-4.6, 3.2, 2.55), (4.6, 9, 3.45 + e), laine), ((-3.6, 8.8, 2.65), (3.0, 12.6 + e, 3.35 + e), laine), ((-2.2, 12.4, 2.75), (1.0, 15 + e, 3.25 + e), laine),
              ((0.6, 1.2, -4.2 - e), (3.6, 2.4, -3.1 - e), F.corne, (0, 0, 18), (2, 2, 0)), ((0.2, 0.8, -4.0 - e), (1.2, 2.8, -3.1 - e), F.uni(CUIVRE[1]))]
    # clochette de cuivre
    corps += [((-1.4, 3.4, -4.4 - e), (0.6, 5.2, -2.9 - e), F.uni(CUIVRE[1])), ((-1.8, 4.8, -4.7 - e), (1.0, 5.6, -2.8 - e), F.uni(CUIVRE[2])),
              ((-0.8, 5.5, -4.0 - e), (0.0, 6.2, -3.4 - e), F.uni(CUIR[0]))]
    ceinture = [((-4.7, 10.2, -2.85), (4.7, 11.9, 2.85), grain(CUIR[:3], 'c')), ((-1.2, 9.9, -3.35), (1.2, 12.2, -2.75), F.uni(CUIVRE[1])),
                ((-0.6, 10.5, -3.55), (0.6, 11.6, -3.25), F.uni(CUIR[0]))]
    m = {'armorBody': corps, 'armorBelt': ceinture}
    for s, cote in ((-1, 'Right'), (1, 'Left')):
        def c(x0, y0, z0, x1, y1, z1, p):
            a, b = sorted((s * x0, s * x1))
            return (a, y0, z0), (b, y1, z1), p
        m['armor%sArm' % cote] = [c(3.7, -0.3, -2.3, 8.3, 10.4, 2.3, grain(CREME[1:], 't')),
                                  c(4.0, -1.0 - e / 2, -2.8 - e / 2, 8.8 + e, 3.0 + e, 2.8 + e / 2, laine),
                                  c(3.65, 6.2, -2.55, 8.55, 8.6, 2.55, grain(CUIR[1:], 'm')),
                                  c(3.5, 8.4 - e / 2, -2.8 - e / 2, 8.8 + e / 2, 10.5, 2.8 + e / 2, laine)]
        m['armor%sLeg' % cote] = [c(-0.05, 11.9, -2.3, 4.3, 17.6, 2.3, grain(MOUSSE, 'j')), c(-0.04, 17.2, -2.45, 4.4, 20.6, 2.45, bandes)]
        m['armor%sBoot' % cote] = [c(-0.03, 20.4, -2.6, 4.6, 24.1, 2.6, grain(SABOT, 'q')), c(0.4, 22, -3.8, 1.95, 24.1, -2.5, grain(SABOT, 'q')),
                                   c(2.4, 22, -3.8, 4.0, 24.1, -2.5, grain(SABOT, 'q')),
                                   c(-0.02, 19.2 - e / 2, -2.95 - e / 2, 4.85 + e / 2, 21.0, 2.95 + e / 2, laine)]
    # les fleurs qui poussent en route : (partie, position), deux de plus par couche
    fleurs = [('armorBody', -3.4, -0.6, -3.7 - e), ('armorLeftArm', 6.6, -1.6 - e / 2, 0.6), ('armorBody', -2.6, 5, 3.6 + e), ('armorRightArm', -7, -1.6 - e / 2, -1),
              ('armorBody', 4.2, 0.4, -3.7 - e), ('armorBody', 2.2, 2.4, 3.7 + e), ('armorRightArm', -8.9 - e, 1.2, 0), ('armorBody', -0.6, 9.4, 3.5 + e),
              ('armorLeftArm', 8.9 + e, 0.6, -1), ('armorBody', 3.4, 7.2, 3.6 + e)]
    for i, (os_, x, y, z) in enumerate(fleurs[:2 * n]):
        m[os_] += [((x - 0.9, y - 0.9, z - 0.9), (x + 0.9, y + 0.9, z + 0.9), F.uni(F.FLEURS[i % 3])),
                   ((x - 0.4, y - 0.4, z - 1.05), (x + 0.4, y + 0.4, z + 1.05), F.uni((250, 210, 80) if i % 3 != 1 else (240, 150, 60)))]
    return {k: [c if len(c) == 5 else c + (None, None) for c in v] for k, v in m.items()}


def cubes(n):
    """La tenue complete sur un mannequin, pour l'apercu."""
    l = [((-4, -8, -4), (4, 0, 4), visage, None, None), ((-4, 0, -2), (4, 12, 2), grain(PEAU, 'p'), None, None)]
    l += [((a, 0, -2), (a + 4, 12, 2), grain(PEAU, 'p'), None, None) for a in (-8, 4)]
    l += F.cubes_casque()
    for v in morceaux(n).values():
        l += v
    return l


def fabriquer():
    """Les six etats de la toison, au format « pieces » (un par nombre de couches)."""
    for n in range(NIVEAUX + 1):
        F.pieces('tenue_laine_%d' % n, morceaux(n), PIVOTS)


def rendre(n_couches, yaw, L=520, H=860, pitch=10):
    col = np.zeros((H, L, 3), np.uint8) + np.array((44, 50, 60), np.uint8)
    zb = np.full((H, L), 1e9)
    ya, pa, e = math.radians(yaw), math.radians(pitch), L / 24

    def proj(p):
        x, y, z = p[0], p[1] - 7, p[2]
        x, z = x * math.cos(ya) - z * math.sin(ya), x * math.sin(ya) + z * math.cos(ya)
        y, z = y * math.cos(pa) + z * math.sin(pa), z * math.cos(pa) - y * math.sin(pa)
        return np.array((L / 2 - x * e, H / 2 + y * e, z))
    for a, b, peint, r, pv in cubes(n_couches):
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
    vues = [('Toison courte', 0, 28), ('Toison pleine (5 couches)', 5, 28), ('Toison pleine, de dos', 5, 205)]
    out = Image.new('RGB', (520 * 3, 930), (44, 50, 60))
    d = ImageDraw.Draw(out)
    f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 26)
    for i, (t, p, y) in enumerate(vues):
        out.paste(rendre(p, y), (i * 520, 60))
        d.text((i * 520 + 260, 34), t, fill=(236, 236, 228), font=f, anchor='mm')
    out.save(sys.argv[1])
