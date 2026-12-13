"""Texture de la pousse de palmier (bloc en croix + icone d'inventaire), 32x32.

Une noix de coco a moitie enterree d'ou sort un petit tronc annele et cinq palmes arquees.
Usage : python3 outils/poteries/pousse_palmier.py [--apercu]
"""
import math
import os
import sys

import numpy as np
from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
SORTIE = os.path.join(ICI, '..', '..', 'src/main/resources/assets/lemopemodv2/textures/blocks/palmierplant.png')
N = 32

VERT_SOMBRE = (34, 84, 30)
VERT = (66, 140, 44)
VERT_CLAIR = (122, 190, 64)
VERT_POINTE = (168, 214, 88)
NERVURE = (196, 184, 96)
TRONC = (128, 92, 56)
TRONC_SOMBRE = (86, 58, 34)
TRONC_CLAIR = (170, 130, 80)
COCO = (104, 66, 38)
COCO_SOMBRE = (66, 40, 24)
COCO_FIBRE = (150, 108, 64)
TERRE = (92, 64, 42)


def bezier(p0, p1, p2, t):
    return ((1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * p1[0] + t * t * p2[0],
            (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * p1[1] + t * t * p2[1])


def fabriquer():
    img = np.zeros((N, N, 4), np.uint8)
    prof = np.full((N, N), -1.0)  # ordre de dessin (plus grand = devant)

    def pose(x, y, c, z):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < N and 0 <= y < N and z >= prof[y, x]:
            img[y, x] = (*c, 255)
            prof[y, x] = z

    # tronc annele, legerement courbe
    haut = (16.5, 15.0)
    for y in range(15, 29):
        t = (y - 15) / 14.0
        cx = 16.0 + 1.2 * math.sin(t * 2.4)
        anneau = (y % 3 == 0)
        for dx in (-1, 0, 1):
            c = TRONC_SOMBRE if dx == -1 else (TRONC_CLAIR if dx == 1 else TRONC)
            if anneau:
                c = tuple(int(v * 0.72) for v in c)
            pose(cx + dx, y, c, 1)
    # noix de coco a la base, a moitie dans la terre
    for y in range(26, 32):
        for x in range(10, 23):
            d = ((x - 16) / 4.4) ** 2 + ((y - 29.6) / 3.0) ** 2
            if d < 1 and y < 31:
                c = COCO if d < 0.55 else COCO_SOMBRE
                if (x + y * 2) % 5 == 0 and d < 0.8:
                    c = COCO_FIBRE
                pose(x, y, c, 2)
    for x in range(8, 25):
        if abs(x - 16) < 8 - (x % 3 == 0):
            pose(x, 31, TERRE, 3)
    # germe : deux petites feuilles qui sortent de la coco
    pose(16, 26, VERT, 1.5)
    pose(16, 25, VERT, 1.5)

    # palmes : (bout, point de controle, profondeur)
    palmes = [
        ((1.0, 17.0), (5.0, 5.0), 3.0),
        ((31.0, 16.0), (27.0, 4.5), 3.1),
        ((7.0, 3.5), (11.0, 3.0), 2.5),
        ((26.0, 2.5), (21.0, 2.0), 2.6),
        ((5.5, 24.0), (7.0, 12.0), 3.4),
        ((27.0, 23.0), (25.5, 11.0), 3.5),
    ]
    for bout, ctrl, z in palmes:
        L = 40
        pts = [bezier(haut, ctrl, bout, i / L) for i in range(L + 1)]
        for i, (x, y) in enumerate(pts):
            t = i / L
            # direction et normale de la palme
            x2, y2 = pts[min(i + 1, L)]
            x1, y1 = pts[max(i - 1, 0)]
            dx, dy = x2 - x1, y2 - y1
            n = math.hypot(dx, dy) or 1
            nx, ny = -dy / n, dx / n
            # folioles : de chaque cote, pendantes, plus longues au milieu
            larg = 3.2 * math.sin(math.pi * min(1, t * 1.1)) + 0.3
            if t > 0.12 and i % 4 == 0:
                for side in (-1, 1):
                    for k in range(1, int(larg * 2) + 1):
                        s = k / 2.0
                        # folioles pendantes, orientees vers le bout de la palme
                        fx = x + side * nx * s * 0.8 + dx / n * s * 0.55
                        fy = y + side * ny * s * 0.8 + dy / n * s * 0.55 + 0.6 * s
                        c = VERT if s < larg * 0.5 else VERT_CLAIR
                        if t > 0.85:
                            c = VERT_POINTE
                        if side < 0:
                            c = tuple(int(v * 0.82) for v in c)
                        pose(fx, fy, c, z - 0.01 * s)
            pose(x, y, VERT_SOMBRE if t < 0.9 else VERT, z + 0.05)
    # contour sombre pour la lisibilite
    a = img[..., 3] > 0
    bord = np.zeros_like(a)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        bord |= np.roll(np.roll(a, dy, 0), dx, 1)
    bord &= ~a
    bord[0, :] = bord[-1, :] = bord[:, 0] = bord[:, -1] = False
    # contour seulement sous les feuilles (ombre portee douce), pas partout
    sous = np.roll(a, 1, 0) & ~a
    img[sous & bord] = (*VERT_SOMBRE, 255)
    return Image.fromarray(img)


if __name__ == '__main__':
    im = fabriquer()
    if '--apercu' in sys.argv:
        im.save('/tmp/pousse_palmier.png')
    else:
        im.save(SORTIE)
    print('ok')
