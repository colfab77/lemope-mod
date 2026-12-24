"""Minerai (16x16) et cristal (32x32) de givrelithe, assortis aux armes.

    python3 outils/givrelithe_armes/minerai.py                ecrit les deux textures dans le mod
    python3 outils/givrelithe_armes/minerai.py SORTIE.png     planche a montrer (avant = textures en place)

Choix du proprietaire (24 decembre) : le prisme seul ; la grappe n'est pas utilisee.
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, '..', 'givrelithe_oricron'))
import minerai as oricron  # noqa: E402  (pierre commune des minerais du mod)

ASSETS = oricron.ASSETS
# du contour sombre a l'eclat
T = [(14, 28, 62), (26, 58, 116), (42, 98, 168), (72, 146, 212), (122, 194, 238), (182, 228, 250), (240, 252, 255)]
VEINE = (150, 240, 255)


def prisme(img, base, angle, longueur, demi, pointe, veine=True, graine=0):
    """Prisme a six pans vu de cote : trois longues facettes, une pointe taillee, une base cassee."""
    a = math.radians(angle)
    ax, ay = math.sin(a), -math.cos(a)                 # l'axe ; le travers est (-ay, ax)
    H, W = img.shape[:2]
    corps = longueur - pointe
    masque, ton = np.zeros((H, W), bool), np.zeros((H, W), int)
    rng = np.random.RandomState(graine)
    for j in range(H):
        for i in range(W):
            dx, dy = i + 0.5 - base[0], j + 0.5 - base[1]
            u, v = dx * ax + dy * ay, (dx * -ay + dy * ax) / demi
            cassure = 1.2 * abs(((v + 1.3) * 1.7) % 1 - 0.5) * 2
            if u < cassure or u > longueur or abs(v) > 1:
                continue
            if u <= corps:
                t = 4 if v < -0.42 else (3 if v < 0.45 else 2)
                if u > corps - 1.2:
                    t += 1                                # arete claire sous la pointe
                elif u < 3.5:
                    t -= 1
            else:
                k = 1 - (u - corps) / pointe
                if abs(v) > k:
                    continue
                t = 6 if v < -0.3 * k else (5 if v < 0.42 * k else 3)
            masque[j, i], ton[j, i] = True, t
            if u <= corps and -0.42 <= v < 0.45 and rng.rand() < 0.12:
                ton[j, i] += 1
    # veine en zigzag de l'epee, au coeur de la facette du milieu
    lum = np.zeros_like(masque)
    if veine:
        for k in range(int(corps * 4)):
            u = 2.5 + k / 4
            if u > corps - 1.5:
                break
            v = 0.02 + 0.26 * (abs((u / 5.0) % 2 - 1) * 2 - 1)
            x, y = base[0] + ax * u - ay * v * demi, base[1] + ay * u + ax * v * demi
            if 0 <= int(y) < H and 0 <= int(x) < W:
                lum[int(y), int(x)] = True
    # contour
    b = np.pad(masque, 1)
    bord = masque & ~(b[:-2, 1:-1] & b[2:, 1:-1] & b[1:-1, :-2] & b[1:-1, 2:])
    for j, i in zip(*np.nonzero(masque)):
        c = T[1 if ton[j, i] > 3 else 0] if bord[j, i] else T[max(1, min(6, ton[j, i]))]
        if lum[j, i] and not bord[j, i]:
            c = VEINE
        img[j, i] = (*c, 255)


def cristal_seul():
    img = np.zeros((32, 32, 4), np.uint8)
    prisme(img, (4.6, 27.6), 45, 33, 4.7, 9.5)
    return Image.fromarray(img)


def cristal_grappe():
    img = np.zeros((32, 32, 4), np.uint8)
    prisme(img, (13, 27), -34, 17, 3.0, 5, False, 1)
    prisme(img, (20, 27), 38, 16, 2.9, 5, False, 2)
    prisme(img, (16, 30), 3, 29, 4.6, 8, True, 3)
    prisme(img, (11, 30), -14, 12, 2.5, 4, False, 4)
    prisme(img, (21.5, 30), 17, 11, 2.5, 4, False, 5)
    return Image.fromarray(img)


# deux touffes de prismes pointus dans une fente sombre ; 1 = plus sombre, 6 = eclat, V = lueur
FILON = [
    '..........6.....',
    '.........541....',
    '..6......5V1..6.',
    '.541.....431.541',
    '.4V31.6.0431053.',
    '..4V31540321431.',
    '...43154V13V31..',
    '....01043V3310..',
    '.......0110.....',
    '.6..........6...',
    '.54..6.....541..',
    '.1430541..04V1..',
    '..13V431.05431..',
    '...13V31054310..',
    '....011..010....',
    '................']


def bloc():
    """Prismes pris dans la pierre, avec un peu de givre autour."""
    img = np.array(oricron.pierre()).astype(int)
    plein = np.array([[c != '.' for c in l] for l in FILON])
    p = np.pad(plein, 1)
    autour = (p[:-2, 1:-1] | p[2:, 1:-1] | p[1:-1, :-2] | p[1:-1, 2:]) & ~plein
    img[autour, :3] = (img[autour, :3] * 0.72 + np.array((30, 44, 70)) * 0.28).astype(int)
    for y, l in enumerate(FILON):
        for x, c in enumerate(l):
            if c != '.':
                img[y, x, :3] = VEINE if c == 'V' else T[int(c)]
    return Image.fromarray(img.astype(np.uint8), 'RGBA')


def cube(tuile, n):
    """Bloc en vue isometrique, facon inventaire."""
    k = n / 16
    im = np.array(tuile.convert('RGB')).astype(float)
    L, H = int(n * 1.8), int(n * 2.05)
    o = np.zeros((H, L, 4), np.uint8)
    cx, c30, s30 = L / 2, math.cos(math.pi / 6), 0.5
    for j in range(H):
        for i in range(L):
            x, y = (i + .5 - cx) / k, (j + .5) / k
            for (f, lum) in (('haut', 1.0), ('g', .8), ('d', .62)):
                if f == 'haut':
                    a, b = x / c30, (y) / s30
                    u, v = (a + b) / 2, (b - a) / 2
                elif f == 'g':
                    u = x / c30 + 16
                    v = y - 8 - (u * s30)
                else:
                    u = x / c30
                    v = y - 16 + u * s30
                if 0 <= u < 16 and 0 <= v < 16:
                    o[j, i] = (*(im[int(v), int(u)] * lum), 255)
                    break
    return Image.fromarray(o, 'RGBA')


def planche(sortie):
    sys.path.insert(0, os.path.join(ICI, '..', 'armes_armures'))
    import apercus as A
    vieux_b = Image.open(os.path.join(ASSETS, 'textures/blocks/minerais_givrelithe.png')).convert('RGBA')
    vieux_i = Image.open(os.path.join(ASSETS, 'textures/items/givrelitheitem.png')).convert('RGBA')
    out = Image.new('RGB', (1700, 1010), (58, 62, 74))
    d = ImageDraw.Draw(out)
    titre, texte = (240, 206, 130), (210, 208, 220)

    def poser(im, x, y, n):
        im = im.resize((n, n), Image.NEAREST)
        out.paste(im, (x, y), im)
    d.text((20, 14), 'Minerai et cristal de givrelithe', fill=titre, font=A.police(32))
    noms = (('Cristal A : un seul prisme', cristal_seul()), ('Cristal B : une grappe', cristal_grappe()))
    for k, (t, im) in enumerate(noms):
        d.text((20 + k * 400, 74), t, fill=titre, font=A.police(24))
        poser(im, 30 + k * 400, 116, 320)
    d.text((20, 470), 'Avant', fill=texte, font=A.police(20))
    poser(vieux_i, 30, 500, 160)
    d.text((420, 470), "Dans l'inventaire", fill=texte, font=A.police(20))
    for k, im in enumerate([n[1] for n in noms] + [vieux_i]):
        x = 420 + k * 84
        d.rectangle((x, 510, x + 71, 581), fill=(139, 139, 139), outline=(55, 55, 55), width=4)
        poser(im, x + 4, 514, 64)
    d.text((880, 74), 'Minerai', fill=titre, font=A.police(24))
    b = bloc()
    poser(b, 890, 116, 320)
    c = cube(b, 180)
    out.paste(c, (1300, 100), c)
    d.text((880, 470), 'Avant', fill=texte, font=A.police(20))
    poser(vieux_b, 890, 500, 160)
    c = cube(vieux_b, 90)
    out.paste(c, (1090, 495), c)
    # un mur de grotte
    d.text((20, 700), 'Dans la roche', fill=titre, font=A.police(24))
    roche = oricron.pierre()
    for y in range(3):
        for x in range(20):
            poser(b if (x, y) in ((3, 0), (4, 0), (4, 1), (11, 1), (12, 1), (12, 2), (17, 0)) else roche, 20 + x * 80, 740 + y * 80, 80)
    out.save(sortie)


if __name__ == '__main__':
    if len(sys.argv) > 1:
        planche(sys.argv[1])
    else:
        bloc().save(os.path.join(ASSETS, 'textures/blocks/minerais_givrelithe.png'))
        cristal_seul().save(os.path.join(ASSETS, 'textures/items/givrelitheitem.png'))
