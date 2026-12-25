"""Les images de la decouverte des lieux : blasons des biomes, ornements, et l'eclipse de la premiere entree dans Arcanum Mortem.

    python3 outils/lieux/fabriquer.py      (depuis la racine)

Un nouveau biome : son blason ici (a la fin de BLASONS), puis sa ligne a la fin de decouverte/Lieu.java (meme ordre).
Les sons sont dans outils/lieux/sons.py. Police du titre : Cinzel (licence OFL).
"""
import math
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ICI = os.path.dirname(os.path.abspath(__file__))
SORTIE = 'src/main/resources/assets/lemopemodv2/textures/screens/lieux/'
E = 8  # un pixel final = 8 pixels de dessin
N = 32


class Dessin:
    """Un dessin en 32 x 32, fait en grand : chaque trait a un ton de 0 (sombre) a 1 (clair)."""

    def __init__(self):
        self.couches = []

    def _couche(self, ton, f):
        im = Image.new('L', (N * E, N * E))
        f(ImageDraw.Draw(im))
        self.couches.append((ton, im))
        return self

    def poly(self, pts, ton=.6):
        return self._couche(ton, lambda d: d.polygon([(x * E, y * E) for x, y in pts], fill=255))

    def rond(self, x, y, rx, ry=None, ton=.6):
        ry = ry or rx
        return self._couche(ton, lambda d: d.ellipse([(x - rx) * E, (y - ry) * E, (x + rx) * E, (y + ry) * E], fill=255))

    def trait(self, pts, l, ton=.6):
        """Une courbe dont l'epaisseur peut changer : l = (debut, fin)."""
        a, b = l if isinstance(l, tuple) else (l, l)

        def f(d):
            for i in range(len(pts) - 1):
                (x0, y0), (x1, y1) = pts[i], pts[i + 1]
                for k in range(24):
                    t = k / 24
                    r = (a + (b - a) * (i + t) / (len(pts) - 1)) / 2
                    x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
                    d.ellipse([(x - r) * E, (y - r) * E, (x + r) * E, (y + r) * E], fill=255)
        return self._couche(ton, f)

    def petale(self, x, y, angle, long, larg, ton=.6, pointe=1.0):
        a = math.radians(angle)
        g, dr = [], []
        for k in range(17):
            t = k / 16
            w = larg / 2 * math.sin(math.pi * t ** pointe)
            px, py = x + math.sin(a) * long * t, y - math.cos(a) * long * t
            g.append((px + math.cos(a) * w, py + math.sin(a) * w))
            dr.append((px - math.cos(a) * w, py - math.sin(a) * w))
        return self.poly(g + dr[::-1], ton)

    def creux(self, f):
        """Efface ce que f dessine."""
        im = Image.new('L', (N * E, N * E))
        f(ImageDraw.Draw(im))
        self.couches = [(t, Image.composite(Image.new('L', im.size), c, im)) for t, c in self.couches]
        return self

    def rendre(self, rampe):
        """rampe : quatre couleurs, du sombre au clair."""
        ton = np.zeros((N, N))
        plein = np.zeros((N, N), bool)
        for t, c in self.couches:
            m = np.asarray(c.resize((N, N), Image.BOX)) > 118
            bord = m & ~np.roll(m, 1, 0)      # arete eclairee en haut
            bas = m & ~np.roll(m, -1, 0)      # et ombre en bas
            v = np.full((N, N), float(t))
            v += np.linspace(.12, -.14, N)[:, None]
            v[bord] += .22
            v[bas] -= .2
            ton[m] = v[m]
            plein |= m
        cols = np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in rampe])
        idx = np.clip((ton * len(rampe)).astype(int), 0, len(rampe) - 1)
        out = np.zeros((N, N, 4), np.uint8)
        out[plein, :3] = cols[idx][plein]
        out[plein, 3] = 255
        # contour sombre
        autour = np.zeros_like(plein)
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            autour |= np.roll(np.roll(plein, dx, 1), dy, 0)
        autour &= ~plein
        out[autour] = (*(cols[0] * .35).astype(int), 235)
        return Image.fromarray(out)


def arc(x, y, r, a0, a1, n=20, ry=None):
    return [(x + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)), y + (ry or r) * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def spirale(x, y, r0, r1, a0, a1, n=30):
    return [(x + (r0 + (r1 - r0) * i / n) * math.cos(math.radians(a0 + (a1 - a0) * i / n)),
             y + (r0 + (r1 - r0) * i / n) * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def vague(y, a=1.2, x0=5, x1=27, p=11):
    return [(x0 + (x1 - x0) * i / 30, y + a * math.sin((x1 - x0) * i / 30 / p * 2 * math.pi)) for i in range(31)]


def lotus(d):
    for a, l, t in ((-78, 12, .3), (78, 12, .3), (-52, 14, .45), (52, 14, .45), (-26, 16, .6), (26, 16, .6), (0, 17, .85)):
        d.petale(16, 24, a, l, 7, t)
    d.trait([(9, 26.5), (23, 26.5)], 1.6, .4)


def crane(d):
    d.poly([(8, 9), (8, 3), (12, 6.5), (16, 2), (20, 6.5), (24, 3), (24, 9)], .95)
    d.rond(16, 16, 8.4, 7.2, .7).poly([(11, 20), (21, 20), (20, 27), (12, 27)], .6)
    d.creux(lambda g: [g.ellipse([(x - 2.4) * E, 14 * E, (x + 2.4) * E, 19 * E], fill=255) for x in (12.3, 19.7)])
    d.creux(lambda g: g.polygon([(16 * E, 19 * E), (14.8 * E, 22 * E), (17.2 * E, 22 * E)], fill=255))
    d.creux(lambda g: [g.rectangle([x * E, 24 * E, (x + .9) * E, 28 * E], fill=255) for x in (13.6, 15.6, 17.6)])


def flocon(d):
    for k in range(6):
        a = math.radians(60 * k)
        c, s = math.sin(a), -math.cos(a)
        d.trait([(16, 16), (16 + 12.5 * c, 16 + 12.5 * s)], 1.7, .75)
        for r, l in ((6, 3.6), (9.6, 2.8)):
            for e in (-1, 1):
                b = a + e * math.radians(52)
                d.trait([(16 + r * c, 16 + r * s), (16 + r * c + l * math.sin(b), 16 + r * s - l * math.cos(b))], 1.3, .55)
    d.rond(16, 16, 2.2, ton=1)


def cristaux(d):
    def lame(x, b, h, l, inc, t):
        o = inc
        d.poly([(x - l, b), (x - l + o * .7, b - h * .72), (x + o, b - h), (x + o * .8, b)], t + .2)
        d.poly([(x + o * .2, b), (x + o, b - h), (x + l + o * .7, b - h * .66), (x + l, b)], t - .12)
    lame(9, 27, 15, 3, -4, .45)
    lame(23, 27, 17, 3, 4, .45)
    lame(16, 28, 25, 4.4, 0, .7)


def mont(d):
    d.poly([(2, 27), (10, 13), (16, 27)], .35).poly([(17, 27), (24, 11), (30, 27)], .35)
    d.poly([(6, 28), (16.5, 4), (27, 28)], .5)
    d.poly([(16.5, 4), (21, 14.3), (18.6, 13), (16.8, 17), (14.6, 13), (12, 14.6)], 1)


def bourrasque(d):
    d.trait([(3, 12), (17, 12)] + arc(19, 8.4, 3.8, 100, -150), (1.2, 2.2), .85)
    d.trait([(5, 17), (22, 17)] + arc(24, 13.6, 3.6, 95, -130), (1.2, 2.2), .65)
    d.trait([(3, 21.5), (15, 21.5)] + arc(16.5, 24.8, 3.4, -90, 140), (1.2, 2.2), .5)


def banquise(d):
    d.poly([(16, 3), (22, 9), (20, 18), (16, 20), (12, 18), (10, 9)], .6)
    d.poly([(16, 3), (22, 9), (16, 11)], .95).poly([(16, 11), (22, 9), (20, 18), (16, 20)], .4)
    d.trait(vague(23.5), 1.8, .8).trait(vague(27.5, x0=8, x1=24), 1.5, .5)


def cerisier(d):
    for k in range(5):
        a = 72 * k
        for e in (-1, 1):
            d.petale(16, 16.5, a + e * 9, 12.5, 7.4, .72 if e < 0 else .58, .8)
    for k in range(5):
        a = math.radians(72 * k + 36)
        d.trait([(16, 16.5), (16 + 4.2 * math.sin(a), 16.5 - 4.2 * math.cos(a))], .9, .2)
    d.rond(16, 16.5, 2, ton=1)


def bambou(d):
    for x, h, t, l in ((8, 7, .35, 3), (24.5, 11, .35, 3), (15.5, 2, .55, 4.4)):
        y = h
        while y < 28:
            b = min(29, y + 7)
            d.poly([(x - l / 2, y), (x + l / 2, y), (x + l / 2, b - 1.1), (x - l / 2, b - 1.1)], t)
            d.poly([(x - l / 2 + .4, b - 1.1), (x + l / 2 - .4, b - 1.1), (x + l / 2 - .4, b), (x - l / 2 + .4, b)], .05)
            y = b
    for x, y, a, l in ((18, 10, 48, 10), (18, 10, 96, 9), (13, 17, -58, 8), (13, 17, -108, 7)):
        d.petale(x, y, a, l, 3.6, .9)


def torii(d):
    d.rond(16, 14, 8, ton=.25)
    d.poly([(2, 5), (8, 7), (24, 7), (30, 5), (28.5, 10), (3.5, 10)], .8)
    d.poly([(5.5, 14), (26.5, 14), (26.5, 16.6), (5.5, 16.6)], .6)
    d.poly([(8, 10), (11, 10), (10, 28.5), (6.6, 28.5)], .65).poly([(21, 10), (24, 10), (25.4, 28.5), (22, 28.5)], .65)
    d.poly([(14.8, 10), (17.2, 10), (17.2, 14), (14.8, 14)], .7)


def dunes(d):
    for k in range(9):
        a = math.radians(-180 + 22.5 * k)
        d.trait([(16 + 8 * math.cos(a), 15 + 8 * math.sin(a)), (16 + 11 * math.cos(a), 15 + 11 * math.sin(a))], 1.4, .8)
    d.rond(16, 15, 6, ton=1)
    d.poly([(2, 24), (9, 17), (14, 20), (22, 16), (30, 23), (30, 28), (2, 28)], .5)
    d.poly([(9, 17), (14, 20), (18, 28), (12, 28)], .25).poly([(22, 16), (30, 23), (30, 28), (25, 28)], .25)


def arbre_mort(d):
    d.trait([(15.5, 28), (15, 20), (16.5, 13), (16, 6)], (4.4, 1.2), .6)
    for p, l in (([(15.4, 19), (10, 14.5), (8.5, 8)], (2.6, .9)), ([(16.4, 15), (22, 11.5), (24, 5.5)], (2.4, .9)), ([(10.4, 15), (5, 13)], (1.6, .8)),
                 ([(21.6, 12), (27, 12)], (1.5, .8)), ([(16.2, 9), (13, 5)], (1.4, .8))):
        d.trait(p, l, .7)
    d.trait([(6, 28), (12, 27.4), (20, 27.4), (26, 28)], 1.8, .4)
    d.trait([(9, 29.5), (12, 27)], 1, .2)


def flamme(d):
    d.poly([(16, 2.5), (19, 8), (23.5, 12), (25.5, 19), (23, 25.5), (16, 29), (9, 25.5), (6.5, 19), (8.5, 13.5), (11, 16), (12.5, 9)], .5)
    d.poly([(16.5, 11), (20, 16), (21.5, 21), (19.5, 26), (16, 28), (12, 26), (10.8, 21.5), (13.4, 20)], .8)
    d.poly([(16.2, 18.5), (18.6, 23), (16.2, 27.4), (13.6, 23.6)], 1)


def lune_noire(d):
    d.rond(16, 11.5, 9, ton=.8)
    d.creux(lambda g: g.ellipse([11.5 * E, 1.5 * E, 27.5 * E, 17 * E], fill=255))
    d.trait(vague(23, x0=4, x1=28), 1.7, .6).trait(vague(26.6, x0=8, x1=24), 1.5, .4)
    d.rond(20, 9.5, 1.1, ton=1)


def volcan(d):
    d.poly([(3, 28), (11.5, 12), (20.5, 12), (29, 28)], .35)
    d.poly([(11.5, 12), (20.5, 12), (19.4, 15), (20.6, 20), (18, 18), (17, 24.5), (14.6, 17.5), (12.8, 19.5)], .9)
    for p in ([(16, 11), (16, 3)], [(14, 11), (10.5, 5.5)], [(18, 11), (21.5, 5.5)]):
        d.trait(p, (2, 1), .8)
    d.rond(8.4, 8.8, .9, ton=1).rond(23.8, 9, .9, ton=1)


def sirene(d):
    d.trait([(12, 28), (15, 23), (16, 17), (16, 12)], (6.4, 2), .6)
    d.petale(16, 13, -48, 13, 7.4, .85, .8).petale(16, 13, 48, 13, 7.4, .7, .8)
    d.trait(vague(24.5, x0=3, x1=29), 1.7, .95).trait(vague(28, x0=6, x1=26), 1.4, .45)


def kraken(d):
    for e in (-1, 1):
        for x0, x1, y1, r in ((2, 4.5, 27, 2.6), (4, 9.5, 21.5, 2.8), (5, 10.5, 12.5, 2.4)):
            base = [(16 + e * x0, 15), (16 + e * (x0 + x1) / 2, y1 - 1)]
            sp = [(16 + e * (px - 16), py) for px, py in spirale(16 + x1, y1 - r, r, .8, 100, -190, 14)]
            d.trait(base + sp, (2.8, 1), .45 if y1 != 21.5 else .6)
    d.rond(16, 10.5, 6, 7.6, .75)
    d.creux(lambda g: [g.ellipse([(x - 1.5) * E, 11 * E, (x + 1.5) * E, 14.4 * E], fill=255) for x in (13, 19)])


def champignon(d):
    d.poly([(13.4, 15), (18.6, 15), (20, 28), (12, 28)], .8)
    d.poly(arc(16, 16, 12.5, 180, 360, ry=12.6) + [(24, 18.4), (8, 18.4)], .5)
    for x, y, r in ((11, 10.5, 2), (18.6, 7.4, 2.3), (22.6, 13, 1.6), (15, 14, 1.3)):
        d.rond(x, y, r, ton=1)


def feuille(d):
    d.petale(8, 27, 38, 27, 15, .5, .8)
    d.petale(8.6, 26.3, 32, 24, 5, .7, .8)
    d.trait([(6, 29.5), (12, 21), (22.5, 7.5)], (1.9, .8), .98)
    for t in (.25, .45, .65):
        x, y = 9 + 14 * t, 26 - 19 * t
        d.trait([(x, y), (x - 1.6, y - 5.4)], .9, .95).trait([(x, y), (x + 5.4, y - 1)], .9, .25)


# dans l'ordre de decouverte/Lieu.java
BLASONS = [
    (lotus, ('1f6b3c', '3fb56a', 'f08ab4', 'ffe3ee')), (crane, ('4a1016', '9c8f84', 'd8cdb8', 'fff6dc')),
    (flocon, ('2b5f8c', '6fb4de', 'b8e4fa', 'ffffff')), (cristaux, ('1d3f86', '4d8fe0', '9ad4ff', 'f2fbff')),
    (mont, ('26384f', '56718f', 'a7bfd6', 'ffffff')), (bourrasque, ('2f5670', '6d9db8', 'b4d8e8', 'ffffff')),
    (banquise, ('135a70', '2fa3b4', '86e0e2', 'effffd')), (cerisier, ('8c2b58', 'e06f9f', 'ffb3cf', 'fff2c4')),
    (bambou, ('1e5a2c', '4f9a3c', '9fd05a', 'ecffb0')), (torii, ('7a1420', 'c8302c', 'f0603c', 'ffd98a')),
    (dunes, ('8a5418', 'd3923a', 'f4c86a', 'fff3c0')), (arbre_mort, ('5a2c18', 'a0562c', 'd8945a', 'ffd9a8')),
    (flamme, ('6a3a2a', 'e07a3a', 'ffd9b0', 'ffffff')), (lune_noire, ('2a2450', '5e55a0', 'a79ce0', 'efeaff')),
    (volcan, ('32201f', '7a3426', 'f0641e', 'ffd24a')), (sirene, ('0e5a78', '1fa7b0', '6fe8d0', 'fff0d0')),
    (kraken, ('14184a', '3a3f9a', '7a6fe0', 'd8c8ff')), (champignon, ('4a1f6a', '9a3fc0', 'c8e06a', 'f6ffd0')),
    (feuille, ('1c4a1e', '3f8f34', '8fd04a', 'f4ffb8')),
]


def planche():
    """lieux.png, 256 x 256 : les blasons (8 par ligne), puis en gris l'anneau, l'ornement et le petit ornement."""
    im = Image.new('RGBA', (256, 256))
    for i, (f, rampe) in enumerate(BLASONS):
        d = Dessin()
        f(d)
        im.paste(d.rendre(rampe), (i % 8 * 32, i // 8 * 32))
    # l'anneau du medaillon, 44 x 44, en (0, 128) : fond sombre, double cercle et quatre pointes
    yy, xx = np.mgrid[0:44, 0:44] - 21.5
    r = np.hypot(xx, yy)
    a = np.zeros((44, 44, 4), np.uint8)
    a[r < 19] = (12, 10, 18, 190)
    a[(r >= 17.2) & (r < 19.4)] = (225, 225, 225, 255)
    a[(r >= 18.6) & (r < 19.4)] = (130, 130, 130, 255)
    a[(r >= 19.4) & (r < 20.3)] = (20, 16, 24, 230)
    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        lo = np.abs(xx * dy + yy * dx) + np.abs((xx * dx + yy * dy) - 19)
        a[lo < 3.6] = (20, 16, 24, 230)
        a[lo < 2.6] = (255, 255, 255, 255)
    im.paste(Image.fromarray(a), (0, 128))
    # l'ornement de droite, 100 x 11, en (48, 128) : part d'une pointe, s'affine, avec une volute
    o = Image.new('L', (100 * E, 11 * E))
    g = ImageDraw.Draw(o)

    def fil(pts, l0, l1):
        for i, (x, y) in enumerate(pts):
            q = (l0 + (l1 - l0) * i / len(pts)) / 2 * E
            g.ellipse([x * E - q, y * E - q, x * E + q, y * E + q], fill=255)
    fil([(8 + 90 * i / 900, 5.5) for i in range(901)], 1.5, .9)
    g.polygon([(1 * E, 5.5 * E), (5 * E, 1.8 * E), (9 * E, 5.5 * E), (5 * E, 9.2 * E)], fill=255)
    for s in (-1, 1):
        fil([(x, 5.5 + s * (y - 5.5)) for x, y in [(12 + 22 * t / 200, 5.5 - 3.6 * math.sin(math.pi * t / 200)) for t in range(201)]], 1, 1)
        fil([(x, 5.5 + s * (y - 5.5)) for x, y in spirale(37, 3.4, 2.2, .4, 180, 520, 200)], 1, 1)
    g.polygon([(60 * E, 5.5 * E), (62.5 * E, 3 * E), (65 * E, 5.5 * E), (62.5 * E, 8 * E)], fill=255)
    m = np.asarray(o.resize((100, 11), Image.BOX)) > 105
    v = np.zeros((11, 100, 4), np.uint8)
    ombre = np.roll(m, 1, 0) & ~m
    v[ombre] = (20, 16, 24, 200)
    v[m] = (235, 235, 235, 255)
    im.paste(Image.fromarray(v), (48, 128))
    im.save(SORTIE + 'lieux.png')
    # le voile sombre derriere le texte
    yy, xx = np.mgrid[0:64, 0:256]
    q = np.hypot((xx - 127.5) / 128, (yy - 31.5) / 32)
    al = np.clip(1 - q, 0, 1)
    al = al * al * (3 - 2 * al)
    v = np.zeros((64, 256, 4), np.uint8)
    v[..., :3] = (8, 6, 14)
    v[..., 3] = (al * 200).astype(np.uint8)
    Image.fromarray(v).save(SORTIE + 'voile.png')


def lisse(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def bruit(n, k, graine):
    """Bruit doux qui se referme en faisant le tour (n angles, k bosses)."""
    r = np.random.default_rng(graine)
    s = np.zeros(n)
    t = np.arange(n) / n * 2 * np.pi
    for h in range(1, k):
        s += np.sin(h * t + r.uniform(0, 7)) * r.normal() / h ** .6
    return s / np.abs(s).max()


def eclipse():
    n = 256
    # la couronne : le disque a un rayon de 64 sur une image de 256
    yy, xx = np.mgrid[0:n, 0:n] - (n - 1) / 2
    r, a = np.hypot(xx, yy), (np.arctan2(yy, xx) / (2 * np.pi)) % 1
    ia = (a * 2048).astype(int) % 2048
    rayons = bruit(2048, 60, 3)[ia] * .5 + bruit(2048, 160, 5)[ia] * .5
    d = r - 64
    longueur = 20 + 26 * np.clip(rayons + .35, 0, 1.4)
    feu = np.where(d >= 0, np.exp(-np.maximum(d, 0) / longueur * 2.6), np.exp(-(d / 1.6) ** 2)) * (1 - lisse(100, 127, r))
    trait = np.exp(-(d / 1.7) ** 2)
    c = np.zeros((n, n, 3))
    c += feu[..., None] * np.array([30, 190, 180])
    c += (feu ** 3)[..., None] * np.array([90, 60, 70])
    c += trait[..., None] * np.array([200, 235, 225])
    al = np.clip(feu * 1.05 + trait, 0, 1)
    q = np.round(al * 24) / 24
    im = np.dstack([np.clip(c / np.maximum(al, .02)[..., None], 0, 255), q * 255]).astype(np.uint8)
    Image.fromarray(im).save(SORTIE + 'couronne.png')
    # le trou : noir partout sauf dans le disque (meme rayon)
    im = np.zeros((n, n, 4), np.uint8)
    im[..., 3] = (lisse(62, 66, r) * 255).astype(np.uint8)
    Image.fromarray(im).save(SORTIE + 'trou.png')
    # le cercle de runes, qui tourne autour
    k = 4
    g = Image.new('L', (n * k, n * k))
    dr = ImageDraw.Draw(g)
    m = n * k / 2
    for ray, l in ((101, 1), (122, 1.4)):
        dr.ellipse([m - ray * k, m - ray * k, m + ray * k, m + ray * k], outline=255, width=int(l * k))
    hasard = np.random.default_rng(134)
    for i in range(28):
        an = 2 * math.pi * i / 28
        ux, uy = math.sin(an), -math.cos(an)

        def pt(x, y):  # y vers l'exterieur
            return (m + (ux * (111.5 + y) - uy * x) * k, m + (uy * (111.5 + y) + ux * x) * k)
        if i % 7 == 0:
            dr.polygon([pt(0, 7.5), pt(4.5, 0), pt(0, -7.5), pt(-4.5, 0)], outline=255, width=int(1.5 * k))
            continue
        x = hasard.choice([-2.6, 0, 2.6])
        traits = [((x, -6), (x, 6))]
        for _ in range(int(hasard.integers(2, 4))):
            y = hasard.choice([-5, -1, 3])
            e = hasard.choice([-1, 1])
            traits.append(((x, y), (x + e * 4.2 if x == 0 else -x * .9, y + hasard.choice([-3, 3]))))
        for p, q in traits:
            dr.line([pt(*p), pt(*q)], fill=255, width=int(1.5 * k))
    a = np.asarray(g.resize((n, n), Image.BOX))
    im = np.zeros((n, n, 4), np.uint8)
    im[..., :3] = 255
    im[..., 3] = np.round(a / 255 * 5) / 5 * 255
    Image.fromarray(im).save(SORTIE + 'runes.png')
    # le titre, 512 x 64
    k = 3
    police = ImageFont.truetype(os.path.join(ICI, 'Cinzel-Bold.ttf'), 41 * k)
    g = Image.new('L', (512 * k, 64 * k))
    dr = ImageDraw.Draw(g)
    texte, espace = 'ARCANUM MORTEM', 4 * k
    larg = sum(dr.textlength(c, font=police) + espace for c in texte) - espace
    x = (512 * k - larg) / 2
    for c in texte:
        dr.text((x, 50 * k), c, font=police, fill=255, anchor='ls')
        x += dr.textlength(c, font=police) + espace
    print('titre : %d px sur 512' % (larg / k))
    m = np.asarray(g.resize((512, 64), Image.BOX)) / 255
    plein = np.round(m * 4) / 4
    halo = np.asarray(Image.fromarray((m * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(4))) / 255
    y = np.linspace(0, 1, 64)[:, None]
    haut, milieu, bas = np.array([255, 250, 226]), np.array([233, 190, 92]), np.array([128, 74, 34])
    t = np.clip((y - .22) / .56, 0, 1)[..., None]
    or_ = np.where(t < .5, haut + (milieu - haut) * t * 2, milieu + (bas - milieu) * (t * 2 - 1)) * np.ones((64, 512, 1))
    arete = np.clip(m - np.roll(m, 1, 0), 0, 1)[..., None]
    or_ = or_ + (255 - or_) * arete * .8
    ah = np.clip(halo * .8, 0, .7)
    al = plein + ah * (1 - plein)
    c = (or_ * plein[..., None] + np.array([20, 120, 112]) * (ah * (1 - plein))[..., None]) / np.maximum(al, .01)[..., None]
    Image.fromarray(np.dstack([np.clip(c, 0, 255), al * 255]).astype(np.uint8)).save(SORTIE + 'titre.png')


if __name__ == '__main__':
    os.makedirs(SORTIE, exist_ok=True)
    planche()
    eclipse()
