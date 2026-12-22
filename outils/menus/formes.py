"""Les outils de dessin communs aux menus et aux livres : formes lisses en unites d'interface, metal en relief, gemmes, feuilles."""
import math

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

S = 8          # pixels de dessin par unite (reduit ensuite : bords lisses)


def toile(w, h):
    return Image.new("RGBA", (int(w * S), int(h * S)), (0, 0, 0, 0))


def hexa(c, a=255):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, a)


def melange(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


def metal(masque, clair, moyen, sombre, bord=(10, 6, 4, 255), biseau=0.9, contour=0.9):
    """Donne du volume a une forme : lumiere en haut a gauche, ombre en bas a droite, contour sombre."""
    n = masque.size
    flou = np.asarray(masque.filter(ImageFilter.GaussianBlur(biseau * S)), dtype=np.float32) / 255
    gy, gx = np.gradient(flou)
    lum = np.clip((gx + gy) * S * biseau * 2.2, -1, 1)
    c, m, s = (np.array(k[:3], dtype=np.float32) for k in (clair, moyen, sombre))
    pos, neg = np.clip(lum, 0, 1)[..., None], np.clip(-lum, 0, 1)[..., None]
    rgb = m + (c - m) * pos + (s - m) * neg
    img = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    img.putalpha(masque)
    out = Image.new("RGBA", n, (0, 0, 0, 0))
    if contour:
        k = int(contour * S) | 1
        gros = masque.filter(ImageFilter.MaxFilter(k * 2 + 1 if k * 2 + 1 < 31 else 31))
        fond = Image.new("RGBA", n, bord)
        fond.putalpha(gros)
        out.alpha_composite(fond)
    out.alpha_composite(img)
    return out


class Forme:
    """Un masque dessine en unites d'interface."""

    def __init__(self, w, h):
        self.m = Image.new("L", (int(w * S), int(h * S)), 0)
        self.d = ImageDraw.Draw(self.m)

    def poly(self, pts, v=255):
        self.d.polygon([(a * S, b * S) for a, b in pts], fill=v)
        return self

    def rond(self, x, y, r, v=255):
        self.d.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], fill=v)
        return self

    def ovale(self, x0, y0, x1, y1, v=255):
        self.d.ellipse([x0 * S, y0 * S, x1 * S, y1 * S], fill=v)
        return self

    def rect(self, x0, y0, x1, y1, v=255):
        self.d.rectangle([x0 * S, y0 * S, x1 * S - 1, y1 * S - 1], fill=v)
        return self

    def trait(self, pts, e, v=255):
        p = [(a * S, b * S) for a, b in pts]
        self.d.line(p, fill=v, width=int(e * S), joint="curve")
        for a, b in (p[0], p[-1]):
            r = e * S / 2
            self.d.ellipse([a - r, b - r, a + r, b + r], fill=v)
        return self

    def pointe(self, pts, e0, e1, v=255):
        """Trait qui s'affine de e0 a e1 (volutes, griffes)."""
        n = len(pts)
        for i, (a, b) in enumerate(pts):
            r = (e0 + (e1 - e0) * i / max(1, n - 1)) / 2
            self.rond(a, b, r, v)
        return self


def courbe(p0, p1, p2, p3, n=60):
    r = []
    for i in range(n + 1):
        t = i / n
        u = 1 - t
        r.append(tuple(u ** 3 * p0[k] + 3 * u * u * t * p1[k] + 3 * u * t * t * p2[k] + t ** 3 * p3[k] for k in (0, 1)))
    return r


def spirale(cx, cy, r0, r1, a0, tours, n=90):
    return [(cx + (r0 + (r1 - r0) * i / n) * math.cos(a0 + tours * 2 * math.pi * i / n),
             cy + (r0 + (r1 - r0) * i / n) * math.sin(a0 + tours * 2 * math.pi * i / n)) for i in range(n + 1)]


def gemme(im, x, y, r, c, losange=True):
    f = Forme(im.width / S, im.height / S)
    if losange:
        f.poly([(x, y - r), (x + r, y), (x, y + r), (x - r, y)])
    else:
        f.rond(x, y, r)
    base = hexa(c)
    im.alpha_composite(metal(f.m, melange(base, (255, 255, 255), .55), base, melange(base, (0, 0, 0), .6), biseau=.8, contour=.8))
    e = Forme(im.width / S, im.height / S).rond(x - r * .28, y - r * .3, r * .2)
    blanc = Image.new("RGBA", im.size, (255, 255, 255, 230))
    blanc.putalpha(e.m)
    im.alpha_composite(blanc)


def feuille(f, x, y, a, l, e):
    """Une feuille (ou une plume) qui part de x,y dans la direction a."""
    ca, sa = math.cos(a), math.sin(a)
    pts = []
    for i in range(21):
        t = i / 20
        pts.append((t * l, e * math.sin(math.pi * t ** .8)))
    for i in range(20, -1, -1):
        t = i / 20
        pts.append((t * l, -e * .55 * math.sin(math.pi * t ** .8)))
    f.poly([(x + p * ca - q * sa, y + p * sa + q * ca) for p, q in pts])


def engrenage(f, cx, cy, r, dents, trou):
    pts = []
    for i in range(dents * 4):
        a = 2 * math.pi * (i - .5) / (dents * 4)
        rr = r if i % 4 < 2 else r * .78
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    f.poly(pts)
    f.rond(cx, cy, trou, 0)
