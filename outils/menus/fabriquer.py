#!/usr/bin/env python3
"""Fabrique la planche des menus : cadres ornes, plaques de titre, motifs, parchemin, sceau, halo et icones.
Usage, depuis la racine : python3 outils/menus/fabriquer.py
Sortie : assets/lemopemodv2/textures/screens/menus.png (512x512, soit 256x256 unites d'interface, 2 pixels par unite).
Les positions sont relues par ui/client/Decor.java : garder les deux d'accord."""
import math
import os
import random

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter

SORTIE = "src/main/resources/assets/lemopemodv2/textures/screens/menus.png"
SORTIE2 = "src/main/resources/assets/lemopemodv2/textures/screens/menus2.png"
D = 2          # pixels par unite d'interface
S = 8          # pixels de dessin par unite (reduit ensuite : bords lisses)
planche = Image.new("RGBA", (256 * D, 256 * D), (0, 0, 0, 0))
planche2 = planche.copy()   # les cadres des autres univers : 4 par rangee de 120 (cadre 64, plaque 24, motif 32)


def toile(w, h):
    return Image.new("RGBA", (int(w * S), int(h * S)), (0, 0, 0, 0))


def poser(im, x, y, w, h, sur=None):
    (sur or planche).paste(im.resize((int(w * D), int(h * D)), Image.BOX), (int(x * D), int(y * D)))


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


# ------------------------------------------------------------------ les quatre univers
#              clair     metal     sombre    gemme
UNIVERS = [
    ("guilde", 0xFFE9A0, 0xD2A03A, 0x6E4A14, 0x3E7BE0),
    ("dragon", 0xF2C27A, 0xA8642C, 0x44200E, 0xFF5A22),
    ("papillon", 0xF6F0FF, 0xA99BD6, 0x4B3F7E, 0x3FE0CF),
    ("compagnon", 0xFFD0A2, 0xC27848, 0x5A2C18, 0x46D8A8),
    # planche 2
    ("necromancie", 0xF4DC86, 0xA88A1E, 0x3E2E08, 0xC4142A),
    ("tortues", 0xBFF0D2, 0x3F8F74, 0x14382E, 0xF07050),
    ("alchimie", 0xFFD29A, 0xB9783A, 0x4E2A12, 0xFFB030),
    ("desert", 0xFFEDB4, 0xCB9A4C, 0x634420, 0xF0762A),
    ("vide", 0xDCC8FF, 0x7658DC, 0x2A1C66, 0xF050FF),
    ("forge", 0xE8B07E, 0x8E5A34, 0x35200F, 0xFFA030),
    ("herbier", 0xDDF0A0, 0x74A03E, 0x2E481A, 0xFFBA30),
]
LOSANGES = ("guilde", "dragon", "vide", "forge", "desert")   # les autres ont une gemme ronde
C = 28    # taille d'un coin
O = 6     # debord a l'exterieur du cadre


def coin(nom, f):
    """L'ornement du coin haut gauche (les autres sont des miroirs). Le bord du cadre est a O,O."""
    if nom == "guilde":
        f.poly([(2, 9), (9, 2), (15, 4.5), (13, 9), (9, 13), (4.5, 15)])
        for s in (0, 1):
            p = courbe((12, 5.5), (18, 2), (23, 4), (22, 8)) + spirale(20.3, 8.3, 1.8, .5, 0, .8, 30)
            f.pointe([(b, a) for a, b in p] if s else p, 2.0, .8)
            f.poly([(24, 7.5), (27.5, 6.2), (24, 5)] if not s else [(7.5, 24), (6.2, 27.5), (5, 24)])
    elif nom == "dragon":
        f.poly([(1.6, 1.6), (10, 4), (16, 5), (12, 10), (10, 12), (5, 16), (4, 10)])
        for d, l in ((14, 4.8), (19, 4.2), (23.5, 3.4)):
            for s in (0, 1):
                g = [(d - 2, 9), (d + 3.4, 6.4 - l), (d + 2.4, 9)]
                f.poly([(b, a) for a, b in g] if s else g)
        for s in (0, 1):
            p = courbe((11, 11), (17, 11), (20, 14), (18, 19))
            f.pointe([(b, a) for a, b in p] if s else p, 2.4, .3)
    elif nom == "papillon":
        for s in (0, 1):
            p = courbe((7, 7), (14, 2.4), (21, 2.2), (24, 6)) + spirale(22, 6.4, 2, .4, 0, 1, 36)
            f.pointe([(b, a) for a, b in p] if s else p, 1.7, .6)
            for a, b, ang, l, e in ((13, 4.6, -.75, 3.6, 1.3), (17.6, 3.6, -.3, 4, 1.1), (12, 9.5, .5, 8, 1.8)):
                if s:
                    a, b, ang = b, a, math.pi / 2 - ang
                feuille(f, a, b, ang, l, e)
        f.rond(8, 8, 4.4)
    elif nom == "necromancie":   # cotes et griffes
        f.rond(8.5, 8.5, 5.4)
        for s in (0, 1):
            for k, (d, l) in enumerate(((11, 4.6), (15.5, 4), (20, 3.2), (24, 2.4))):
                p = courbe((d, 9), (d + 1, 7 - l * .5), (d + 1.5, 6 - l), (d - 1.6, 6.2 - l), 30)
                f.pointe([(b, a) for a, b in p] if s else p, 2.1, .4)
            p = courbe((11, 11), (15, 12), (17, 15), (16, 20))
            f.pointe([(b, a) for a, b in p] if s else p, 2.2, .3)
    elif nom == "tortues":       # ecaille et vagues
        f.poly([(8.5 + 7 * math.cos(k * math.pi / 3 + math.pi / 12), 8.5 + 7 * math.sin(k * math.pi / 3 + math.pi / 12)) for k in range(6)])
        for s in (0, 1):
            for d, r0 in ((18, 2.6), (24, 1.9)):
                p = spirale(d, 6.8, r0, .4, math.pi, 1.1, 60)
                p = courbe((d - 4.6, 9), (d - 4, 6), (d - 3, 5), p[0], 16) + p
                f.pointe([(b, a) for a, b in p] if s else p, 1.7, .7)
    elif nom == "alchimie":      # tuyaux a brides et goutte
        f.rond(8.5, 8.5, 6.4)
        for s in (0, 1):
            for x0, y0, x1, y1 in ((14, 4.6, 16.2, 10.4), (16.2, 5.6, 21, 9.4), (21, 4.6, 23.2, 10.4)):
                f.rect(*((y0, x0, y1, x1) if s else (x0, y0, x1, y1)))
            f.rond(*((8, 13.4) if s else (13.4, 8)), 2.4)
    elif nom == "desert":        # soleil et gradins
        f.poly([(8.5 + (7.6 if k % 2 == 0 else 5) * math.cos(k * math.pi / 12), 8.5 + (7.6 if k % 2 == 0 else 5) * math.sin(k * math.pi / 12)) for k in range(24)])
        for s in (0, 1):
            for x0, y0, x1, y1 in ((15, 4, 18, 11), (18, 5, 21, 10), (21, 5.6, 24, 9.4)):
                f.rect(*((y0, x0, y1, x1) if s else (x0, y0, x1, y1)))
    elif nom == "vide":          # eclats de cristal
        for a, l, e in ((math.pi / 4, 15, 2.2), (0, 15, 2.4), (math.pi / 2, 15, 2.4), (-.3, 9, 1.8), (math.pi / 2 + .3, 9, 1.8), (.38, 12, 1.6), (math.pi / 2 - .38, 12, 1.6)):
            ca, sa = math.cos(a), math.sin(a)
            f.poly([(8 + p * ca - q * sa, 8 + p * sa + q * ca) for p, q in ((0, -e * .7), (l * .55, -e), (l, 0), (l * .55, e), (0, e * .7))])
        f.poly([(1.6, 8), (8, 1.6), (12, 8), (8, 12)])
        for s in (0, 1):
            g = [(22, 7.5), (24.5, 5), (27, 7.5), (24.5, 10)]
            f.poly([(b, a) for a, b in g] if s else g)
    elif nom == "forge":         # noeud nain, tout en angles
        f.poly([(3, 1.6), (13.4, 1.6), (15.4, 3.6), (15.4, 13.4), (13.4, 15.4), (3.6, 15.4), (1.6, 13.4), (1.6, 3)])
        for s in (0, 1):
            f.trait([(b, a) for a, b in ((15, 4), (22, 4), (22, 11), (18, 11), (18, 7.5), (27, 7.5))] if s
                    else [(15, 4), (22, 4), (22, 11), (18, 11), (18, 7.5), (27, 7.5)], 1.5)
        f.rect(3.4, 3.4, 13.6, 4.2, 0).rect(3.4, 12.8, 13.6, 13.6, 0)
    elif nom == "herbier":       # feuilles
        for a, b, ang, l, e in ((8, 7, -.12, 13, 2.7), (17, 7.6, -.45, 7, 1.7), (18, 7.6, .4, 7, 1.7), (9, 9, math.pi / 4, 10, 2.4)):
            feuille(f, a, b, ang, l, e)
            if ang != math.pi / 4:
                feuille(f, b, a, math.pi / 2 - ang, l, -e)
        f.rond(8, 8, 4.8)
    else:
        engrenage(f, 8.5, 8.5, 7.4, 10, 0)
        engrenage(f, 19.5, 6.6, 3.7, 8, 1.1)
        engrenage(f, 6.6, 19.5, 3.7, 8, 1.1)


for i, (nom, cl, mo, so, ge) in enumerate(UNIVERS):
    cl, mo, so = hexa(cl), hexa(mo), hexa(so)
    sur, cx0, cy0 = (planche, i, 0) if i < 4 else (planche2, (i - 4) % 4, (i - 4) // 4 * 120)
    im = toile(64, 64)
    # bande de metal
    f = Forme(64, 64).rect(O, O, 64 - O, 64 - O).rect(O + 3, O + 3, 61 - O, 61 - O, 0)
    im.alpha_composite(metal(f.m, cl, mo, so, biseau=.8, contour=.9))
    # filet interieur
    f = Forme(64, 64).rect(O + 5, O + 5, 59 - O, 59 - O).rect(O + 5.5, O + 5.5, 58.5 - O, 58.5 - O, 0)
    fil = Image.new("RGBA", im.size, mo[:3] + (150,))
    fil.putalpha(f.m.point(lambda v: v * 150 // 255))
    im.alpha_composite(fil)
    # coins
    f = Forme(64, 64)
    coin(nom, f)
    m = f.m
    m = ImageChops.lighter(m, m.transpose(Image.FLIP_LEFT_RIGHT))
    m = ImageChops.lighter(m, m.transpose(Image.FLIP_TOP_BOTTOM))
    im.alpha_composite(metal(m, cl, mo, so, biseau=.9, contour=.9))
    for a in (0, 1):
        for b in (0, 1):
            g = {"guilde": 8.2, "dragon": 8, "papillon": 8, "vide": 8, "herbier": 8}.get(nom, 8.5)
            gemme(im, 64 - g if a else g, 64 - g if b else g, 2.9 if i < 3 else 3.1, ge, nom in LOSANGES)
    poser(im, cx0 * 64, cy0, 64, 64, sur)

    # ---- plaque de titre 64x24 : bouts de 24, milieu de 16
    im = toile(64, 24)
    if nom == "guilde":
        c = [(1.2, 12), (6, 4), (58, 4), (62.8, 12), (58, 20), (6, 20)]
    elif nom in ("dragon", "necromancie", "vide"):
        c = [(1.4, 2), (9, 5), (55, 5), (62.6, 2), (59, 12), (62.6, 22), (55, 19), (9, 19), (1.4, 22), (5, 12)]
    elif nom in ("papillon", "herbier", "tortues"):
        c = [(1, 12)] + courbe((1, 12), (4, 2), (8, 6), (13, 4), 20) + [(51, 4)] + courbe((51, 4), (56, 6), (60, 2), (63, 12), 20) \
            + courbe((63, 12), (60, 22), (56, 18), (51, 20), 20) + [(13, 20)] + courbe((13, 20), (8, 18), (4, 22), (1, 12), 20)
    else:
        c = [(3, 6), (6, 4), (58, 4), (61, 6), (61, 18), (58, 20), (6, 20), (3, 18)]
    im.alpha_composite(metal(Forme(64, 24).poly(c).m, cl, mo, so, biseau=1))
    # coeur sombre de la plaque
    fonds = {"guilde": 0x14203C, "dragon": 0x2A0D0B, "papillon": 0x1A1638, "compagnon": 0x10211E, "necromancie": 0x1C0608, "tortues": 0x10302A,
             "alchimie": 0x23160C, "desert": 0x2C1A0C, "vide": 0x140C30, "forge": 0x1A1413, "herbier": 0x1C2410}[nom]
    f = Forme(64, 24).poly([(8, 12), (11, 6), (53, 6), (56, 12), (53, 18), (11, 18)])
    im.alpha_composite(metal(f.m, melange(hexa(fonds), (0, 0, 0), .5), hexa(fonds), melange(hexa(fonds), (255, 255, 255), .18), biseau=.7, contour=.5))
    gemme(im, 5.6 if nom not in ("papillon", "herbier", "tortues") else 7, 12, 2.2, ge, nom in LOSANGES)
    gemme(im, 58.4 if nom not in ("papillon", "herbier", "tortues") else 57, 12, 2.2, ge, nom in LOSANGES)
    poser(im, cx0 * 64, cy0 + 64, 64, 24, sur)

    # ---- motif de fond 32x32 qui se repete (blanc, tres transparent)
    m = Image.new("L", (32 * S * 3, 32 * S * 3), 0)
    d = ImageDraw.Draw(m)

    def rep(fn):
        for ox in (0, 1, 2):
            for oy in (0, 1, 2):
                fn(ox * 32, oy * 32)

    def arc(cx, cy, r, a0, a1, e=.7):
        d.arc([(cx - r) * S, (cy - r) * S, (cx + r) * S, (cy + r) * S], a0, a1, fill=255, width=int(e * S))

    if nom == "guilde":       # losanges et points (tenture de guilde)
        rep(lambda x, y: (d.line([((x + 16) * S, y * S), ((x + 32) * S, (y + 16) * S), ((x + 16) * S, (y + 32) * S), (x * S, (y + 16) * S),
                                  ((x + 16) * S, y * S)], fill=255, width=int(.6 * S)),
                          d.polygon([((x + 16) * S, (y + 12.5) * S), ((x + 19.5) * S, (y + 16) * S), ((x + 16) * S, (y + 19.5) * S), ((x + 12.5) * S, (y + 16) * S)], fill=200)))
    elif nom == "dragon":     # ecailles
        rep(lambda x, y: [arc(x + 8 * k + (4 if l % 2 else 0), y + 8 * l, 4.6, 0, 180, .8) for k in range(5) for l in range(4)])
    elif nom == "papillon":   # nervures d'aile
        rep(lambda x, y: (arc(x + 16, y + 16, 13, 0, 360, .5), arc(x, y, 13, 0, 360, .5), arc(x + 32, y, 13, 0, 360, .5), arc(x, y + 32, 13, 0, 360, .5),
                          arc(x + 32, y + 32, 13, 0, 360, .5), arc(x + 16, y + 16, 3, 0, 360, .6), arc(x, y, 3, 0, 360, .6)))
    elif nom == "tortues":    # carapace
        def hexagone(x, y):
            for hx, hy in ((8, 8), (24, 24), (24, -8), (-8, 24), (8, 40), (40, 8)):
                p = [((x + hx + a) * S, (y + hy + b) * S) for a, b in ((-6, -8), (6, -8), (10, 0), (6, 8), (-6, 8), (-10, 0), (-6, -8))]
                d.line(p, fill=255, width=int(.6 * S))
        rep(hexagone)
    elif nom == "desert":     # chevrons
        rep(lambda x, y: [d.line([((x + k * 8) * S, (y + l * 8 + (0 if k % 2 else 4)) * S), ((x + k * 8 + 8) * S, (y + l * 8 + (4 if k % 2 else 0)) * S)], fill=255,
                                 width=int(.6 * S)) for k in range(4) for l in range(4)])
    elif nom == "vide":       # etoiles
        rep(lambda x, y: [(d.line([((x + a - r) * S, (y + b) * S), ((x + a + r) * S, (y + b) * S)], fill=255, width=int(.5 * S)),
                           d.line([((x + a) * S, (y + b - r) * S), ((x + a) * S, (y + b + r) * S)], fill=255, width=int(.5 * S)))
                          for a, b, r in ((6, 7, 3), (22, 4, 1.2), (15, 17, 1.6), (27, 21, 3), (7, 26, 1.2))])
    elif nom == "forge":      # meandres
        rep(lambda x, y: [d.line([((x + a + u) * S, (y + b + v) * S) for u, v in ((1, 15), (1, 2), (14, 2), (14, 12), (5, 12), (5, 6), (10, 6), (10, 9))], fill=255,
                                 width=int(.6 * S)) for a in (0, 16) for b in (0, 16)])
    elif nom == "herbier":    # alveoles
        rep(lambda x, y: [d.line([((x + hx + a) * S, (y + hy + b) * S) for a, b in ((0, -5.3), (5.3, -2.7), (5.3, 2.7), (0, 5.3), (-5.3, 2.7), (-5.3, -2.7), (0, -5.3))],
                                 fill=255, width=int(.6 * S)) for hx in (5.3, 16, 26.7) for hy in (5.3, 21.3)] and
            [d.line([((x + hx) * S, (y + hy) * S), ((x + hx) * S, (y + hy + 5.4) * S)], fill=255, width=int(.6 * S)) for hx in (5.3, 16, 26.7) for hy in (10.6, 26.6)])
    elif nom == "necromancie":  # croix d'os
        rep(lambda x, y: [(d.line([((x + a - 4) * S, (y + b - 4) * S), ((x + a + 4) * S, (y + b + 4) * S)], fill=255, width=int(.7 * S)),
                           d.line([((x + a + 4) * S, (y + b - 4) * S), ((x + a - 4) * S, (y + b + 4) * S)], fill=255, width=int(.7 * S)),
                           [d.ellipse([(x + a + u - 1) * S, (y + b + v - 1) * S, (x + a + u + 1) * S, (y + b + v + 1) * S], fill=255) for u in (-4, 4) for v in (-4, 4)])
                          for a, b in ((8, 8), (24, 24))])
    else:                     # plaques rivetees
        rep(lambda x, y: (d.rectangle([x * S, y * S, (x + 32) * S, (y + 32) * S], outline=255, width=int(.5 * S)),
                          [d.ellipse([(x + a - 1) * S, (y + b - 1) * S, (x + a + 1) * S, (y + b + 1) * S], fill=255) for a in (4, 28) for b in (4, 28)],
                          arc(x + 16, y + 16, 7, 0, 360, .5)))
    m = m.crop((32 * S, 32 * S, 64 * S, 64 * S))
    im = Image.new("RGBA", m.size, (255, 255, 255, 0))
    im.putalpha(m)
    poser(im, i * 32 if i < 4 else cx0 * 64, 88 + cy0, 32, 32, sur)

# ------------------------------------------------------------------ bois du tableau 64x32
rnd = random.Random(7)
bois = np.zeros((64, 128, 3), dtype=np.float32)
for p in range(4):
    t = rnd.uniform(-7, 7)
    ph = rnd.uniform(0, 9)
    for y in range(16):
        for x in range(128):
            v = 3.2 * math.sin((y + 2.0 * math.sin(2 * math.pi * x / 128 + ph)) * 1.4 + ph) + rnd.uniform(-2.2, 2.2)
            b = -20 if y == 15 else (9 if y == 0 else 0)
            bois[p * 16 + y, x] = np.array([92, 60, 36]) + t + v + b
planche.paste(Image.fromarray(np.clip(bois, 0, 255).astype(np.uint8), "RGB").convert("RGBA"), (128 * D, 88 * D))

# ------------------------------------------------------------------ parchemin 64x64 (coins de 12)
npr = np.random.default_rng(3)


def parchemin():
    n = 64 * D
    pts = []

    def dent(a):
        return a + rnd.choice((0, 0, .5, .5, 1))
    for k in range(0, 63, 3):
        pts.append((k, dent(0.4)))
    for k in range(0, 63, 3):
        pts.append((63.6 - dent(0), k))
    for k in range(63, 0, -3):
        pts.append((k, 63.6 - dent(0)))
    for k in range(63, 0, -3):
        pts.append((dent(0.4), k))
    m = Forme(64, 64).poly(pts).m.resize((n, n), Image.BOX)
    bruit = Image.fromarray(npr.integers(0, 255, (16, 16), dtype=np.uint8)).resize((n, n), Image.BICUBIC)
    a = np.asarray(bruit, dtype=np.float32) / 255 - .5
    yy, xx = np.mgrid[0:n, 0:n] / (n - 1)
    bord = np.minimum(np.minimum(xx, 1 - xx), np.minimum(yy, 1 - yy))
    ombre = np.clip(1 - bord / .12, 0, 1) ** 1.5
    grain = npr.uniform(-3, 3, (n, n))
    rgb = np.array([226, 204, 160], dtype=np.float32) + (a * 16 + grain)[..., None] - ombre[..., None] * np.array([52, 62, 70])
    im = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    im.putalpha(m)
    return im


planche.paste(parchemin(), (0, 168 * D))

# ------------------------------------------------------------------ halo et cercle de runes 64x64 (blanc, a teinter)
n = 64 * D
yy, xx = np.mgrid[0:n, 0:n]
r = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
al = np.clip(1 - r, 0, 1) ** 1.6 * 255
halo = np.zeros((n, n, 4), dtype=np.uint8)
halo[..., :3] = 255
halo[..., 3] = al.astype(np.uint8)
planche.paste(Image.fromarray(halo, "RGBA"), (64 * D, 168 * D))
f = Forme(64, 64)
for rr, e in ((31, .9), (26, .5), (15, .6)):
    f.rond(32, 32, rr)
    f.rond(32, 32, rr - e, 0)
for q in (0, 1):
    p = [(32 + 26 * math.cos(2 * math.pi * k / 3 + (q * math.pi / 3) - math.pi / 2), 32 + 26 * math.sin(2 * math.pi * k / 3 + (q * math.pi / 3) - math.pi / 2)) for k in range(3)]
    f.trait(p + [p[0]], .5)
for k in range(24):
    a = 2 * math.pi * k / 24
    x, y = 32 + 28.4 * math.cos(a), 32 + 28.4 * math.sin(a)
    if k % 2:
        f.trait([(x - .9, y - .9), (x + .9, y + .9)], .5)
        f.trait([(x + .9, y - .9), (x, y)], .5)
    else:
        f.trait([(x, y - 1.1), (x, y + 1.1)], .5)
im = Image.new("RGBA", f.m.size, (255, 255, 255, 0))
im.putalpha(f.m)
poser(im, 128, 168, 64, 64)

# ------------------------------------------------------------------ sceau de cire 24x24 (gris, a teinter) et clou 8x8
f = Forme(24, 24)
pts = []
for k in range(120):
    a = 2 * math.pi * k / 120
    rr = 9.6 + .55 * math.sin(5 * a + 1) + .45 * math.sin(9 * a)
    pts.append((12 + rr * math.cos(a), 12 + rr * math.sin(a)))
f.poly(pts)
im = metal(f.m, (255, 255, 255, 255), (205, 205, 205, 255), (110, 110, 110, 255), bord=(30, 26, 26, 255), biseau=1.2, contour=.8)
f = Forme(24, 24).rond(12, 12, 7.2)
im.alpha_composite(metal(f.m, (120, 120, 120, 255), (178, 178, 178, 255), (235, 235, 235, 255), biseau=.7, contour=0))
poser(im, 192, 168, 24, 24)
im = toile(8, 8)
im.alpha_composite(metal(Forme(8, 8).rond(4, 4, 2.6).m, (255, 236, 170, 255), (190, 150, 70, 255), (80, 50, 16, 255), biseau=.7, contour=.6))
poser(im, 216, 168, 8, 8)

# ------------------------------------------------------------------ icones 16x16 (blanches, a teinter)
ICONES = {}


def icone(fn):
    ICONES[fn.__name__] = fn
    return fn


@icone
def botte(f):
    f.poly([(5, 1.5), (10, 1.5), (10, 8), (14, 10.4), (14.4, 13), (4.6, 13), (4.4, 9)])
    f.rect(4.4, 3.6, 10.6, 4.4, 0).rect(4.4, 13.5, 14.6, 15)


@icone
def aile(f):
    for k, (l, a) in enumerate(((13.5, -.62), (12.4, -.3), (10.6, 0), (8.2, .32), (5.6, .65))):
        feuille(f, 1.6, 9.6 + k * .55, a, l, 1.7)


@icone
def rester(f):      # croissant de lune et etoiles : il dort, couche
    f.rond(7, 8.6, 6)
    f.rond(9.8, 6.6, 5.2, 0)
    for x, y, r in ((11.6, 4.2, 2.2), (13.4, 9.4, 1.5)):
        f.poly([(x, y - r), (x + r * .3, y - r * .3), (x + r, y), (x + r * .3, y + r * .3), (x, y + r), (x - r * .3, y + r * .3), (x - r, y), (x - r * .3, y - r * .3)])


@icone
def boussole(f):
    f.rond(8, 8, 7).rond(8, 8, 5.6, 0)
    f.poly([(11.8, 4.2), (9.2, 9.2), (4.2, 11.8), (6.8, 6.8)])
    f.rond(8, 8, .9, 0)


@icone
def colombe(f):     # passif : epee rangee, rameau
    f.pointe(courbe((3, 14), (5, 9), (8, 6), (13, 2.4)), 1.1, .7)
    for x, y, a, l in ((5, 10, -2.2, 4.6), (7.2, 7.4, -2.1, 4.6), (9.6, 5, -2, 4), (5.6, 9.4, .1, 4.8), (8, 6.6, .15, 4.8), (10.4, 4.4, .2, 4)):
        feuille(f, x, y, a, l, 1.3)


@icone
def bouclier(f):
    f.poly([(8, .8), (14, 3), (13.6, 9), (11.4, 12.6), (8, 15.2), (4.6, 12.6), (2.4, 9), (2, 3)])
    f.poly([(8, 2.6), (8, 13), (5.6, 11.2), (4, 8.4), (3.6, 4.2)], 0)
    f.rect(7.9, 7, 13, 8, 0)


def _epee(f, x0, y0, x1, y1, e=1.9):
    dx, dy = x1 - x0, y1 - y0
    n = math.hypot(dx, dy)
    ux, uy = dx / n, dy / n
    px, py = -uy, ux
    g = 3.8
    f.poly([(x0 + ux * g + px * e / 2, y0 + uy * g + py * e / 2), (x1 - ux * 2 + px * e / 2, y1 - uy * 2 + py * e / 2), (x1, y1),
            (x1 - ux * 2 - px * e / 2, y1 - uy * 2 - py * e / 2), (x0 + ux * g - px * e / 2, y0 + uy * g - py * e / 2)])
    f.trait([(x0 + ux * g + px * 2.3, y0 + uy * g + py * 2.3), (x0 + ux * g - px * 2.3, y0 + uy * g - py * 2.3)], 1.1)
    f.trait([(x0 + ux * .9, y0 + uy * .9), (x0 + ux * g, y0 + uy * g)], 1.1)


@icone
def epees(f):
    _epee(f, 1.6, 14.4, 14.4, 1.6)
    _epee(f, 14.4, 14.4, 1.6, 1.6)


@icone
def crane(f):
    f.ovale(2, 1, 14, 11.6).rect(4.6, 9, 11.4, 14.6)
    f.ovale(4, 5, 7.2, 8.8, 0).ovale(8.8, 5, 12, 8.8, 0).poly([(8, 8.8), (9, 10.8), (7, 10.8)], 0)
    for x in (6.2, 8, 9.8):
        f.rect(x - .25, 12, x + .25, 14.6, 0)


@icone
def cor(f):         # viens ici : cor d'appel
    f.pointe(courbe((2.4, 5), (3, 13), (9, 14), (12.4, 6)), 1.4, 5)
    f.ovale(9.6, 2.6, 15.4, 6.6).ovale(10.8, 3.6, 14.2, 5.6, 0)
    f.trait([(5, 9.6), (7.2, 7.6)], .7, 0)


@icone
def sac(f):
    f.poly([(5.6, 4), (10.4, 4), (13.6, 9), (13, 14), (11, 15), (5, 15), (3, 14), (2.4, 9)])
    f.poly([(5, 1), (7, 2), (8, 1), (9, 2), (11, 1), (10.2, 3.2), (5.8, 3.2)])
    f.rond(8, 10, 2, 0).rond(8, 10, 1)


@icone
def tenue(f):
    f.poly([(5.6, 1.4), (8, 3), (10.4, 1.4), (14.8, 4.4), (13, 7.6), (11.4, 6.8), (12.6, 14.8), (3.4, 14.8), (4.6, 6.8), (3, 7.6), (1.2, 4.4)])
    f.rect(4.4, 9, 11.6, 9.7, 0)


@icone
def plastron(f):
    f.poly([(2, 1.6), (5.6, 1.6), (6.6, 4), (9.4, 4), (10.4, 1.6), (14, 1.6), (15, 6), (12.4, 7), (12.4, 13), (8, 15), (3.6, 13), (3.6, 7), (1, 6)])
    f.rect(7.75, 5.6, 8.25, 14.2, 0).rect(4.6, 9.8, 11.4, 10.3, 0)


@icone
def croix(f):
    f.trait([(3.4, 3.4), (12.6, 12.6)], 2.4).trait([(12.6, 3.4), (3.4, 12.6)], 2.4)


@icone
def coche(f):
    f.trait([(2.8, 8.6), (6.4, 12.4), (13.4, 3.8)], 2.4)


@icone
def cadenas(f):
    f.rond(8, 6, 4.4).rond(8, 6, 2.6, 0).rect(3, 7, 13, 15)
    f.rond(8, 10.2, 1.3, 0).rect(7.4, 10.4, 8.6, 13, 0)


@icone
def sablier(f):
    f.rect(3, 1, 13, 2.8).rect(3, 13.2, 13, 15)
    f.poly([(4, 3.4), (12, 3.4), (8.6, 8), (12, 12.6), (4, 12.6), (7.4, 8)])
    f.poly([(5.6, 4.2), (10.4, 4.2), (9.4, 5.6), (6.6, 5.6)], 0)


@icone
def gauche(f):
    f.trait([(10.4, 2.6), (5, 8), (10.4, 13.4)], 2.2)


@icone
def droite(f):
    f.trait([(5.6, 2.6), (11, 8), (5.6, 13.4)], 2.2)


@icone
def coeur(f):
    f.rond(5, 5.6, 3.6).rond(11, 5.6, 3.6).poly([(1.8, 7.2), (14.2, 7.2), (8, 14.8)]).rect(4, 5, 12, 8)
    f.trait([(3.6, 5.6), (4.8, 4)], .8, 0)


@icone
def poing(f):       # force
    f.poly([(3, 6), (5, 3), (12, 2.6), (14, 5), (13.6, 9.6), (11, 12), (11, 15), (4.6, 15), (4.6, 11.4), (2.6, 9.4)])
    for x in (6, 8.2, 10.4):
        f.rect(x, 3, x + .55, 7, 0)
    f.rect(4, 7.6, 11, 8.2, 0)


@icone
def eclair(f):
    f.poly([(9.6, .8), (3, 9), (7.2, 9), (5.6, 15.2), (13, 6.4), (8.6, 6.4)])


@icone
def etoile(f):
    f.poly([(8 + (7.2 if k % 2 == 0 else 3) * math.cos(-math.pi / 2 + k * math.pi / 5), 8.4 + (7.2 if k % 2 == 0 else 3) * math.sin(-math.pi / 2 + k * math.pi / 5)) for k in range(10)])


@icone
def hache(f):
    f.trait([(4, 14.4), (11, 3)], 1.5)
    f.poly([(7.6, 2.4), (10.4, 1), (14.8, 5), (14.6, 9.6), (11, 9), (8.2, 6.6)])


@icone
def pioche(f):
    f.trait([(3, 14), (10.6, 4.6)], 1.5)
    f.pointe(courbe((8, 4), (3, 1.4), (4.4, 1.4), (2.4, 2.4))[::-1][:1] + courbe((3, 3), (8, .6), (14.6, 5), (13.8, 12)), 1.2, 1.2)
    f.pointe(courbe((7, 2.4), (10, 3), (12.6, 5.4), (13.4, 8)), 1.8, 1.8)


@icone
def ble(f):
    f.trait([(8, 15), (8, 4)], .9)
    for k in range(4):
        feuille(f, 8, 12 - k * 2.8, -.75, 4.6, 1.2)
        feuille(f, 8, 12 - k * 2.8, math.pi + .75, 4.6, 1.2)
    feuille(f, 8, 4.4, -math.pi / 2, 4, 1.1)


@icone
def coffre(f):
    f.poly([(1.6, 7), (1.6, 4.6), (3.6, 2.6), (12.4, 2.6), (14.4, 4.6), (14.4, 7)]).rect(1.6, 7.7, 14.4, 14)
    f.rect(6.6, 6, 9.4, 10, 0).rect(7.3, 6.6, 8.7, 9.2)


@icone
def fanion(f):
    f.trait([(4, 1.4), (4, 14.8)], 1.3).poly([(5, 2), (14, 3.4), (11, 6), (14, 8.8), (5, 9.4)])


@icone
def main(f):
    f.rect(4.6, 7, 12, 12.4).poly([(4.6, 12), (12, 12), (10.6, 15), (6, 15)])
    for x, y in ((4.6, 3), (6.55, 1.4), (8.5, 1.6), (10.45, 3)):
        f.rect(x, y + .8, x + 1.5, 8).rond(x + .75, y + .8, .75)
    f.trait([(2.4, 8), (5, 11)], 1.6)


@icone
def soleil(f):
    f.rond(8, 8, 3.4)
    for k in range(8):
        a = k * math.pi / 4
        f.trait([(8 + 5 * math.cos(a), 8 + 5 * math.sin(a)), (8 + 6.8 * math.cos(a), 8 + 6.8 * math.sin(a))], 1.2)


@icone
def cube(f):
    f.poly([(8, 1), (14.4, 4.4), (14.4, 11.4), (8, 15), (1.6, 11.4), (1.6, 4.4)])
    f.trait([(2, 4.8), (8, 8), (14, 4.8)], .7, 0).trait([(8, 8), (8, 14.8)], .7, 0)


@icone
def cible(f):
    for r_, v in ((7, 255), (5.4, 0), (3.6, 255), (2, 0), (1, 255)):
        f.rond(8, 8, r_, v)


@icone
def rouage(f):
    engrenage(f, 8, 8, 7.4, 8, 2.6)


@icone
def oeil(f):
    pts = courbe((.8, 8), (4, 2.6), (12, 2.6), (15.2, 8)) + courbe((15.2, 8), (12, 13.4), (4, 13.4), (.8, 8))
    f.poly(pts).rond(8, 8, 3.7, 0).rond(8, 8, 2.3)


@icone
def papillon(f):
    for s in (1, -1):
        for x, y, rx, ry in ((4.1, 5, 3.6, 3.6), (3.2, 11, 2.6, 2.8)):
            f.ovale(8 + s * x - rx, y - ry, 8 + s * x + rx, y + ry)
        f.rond(8 + s * 4.4, 5, 1.2, 0)
        f.pointe(courbe((8, 3.4), (8 + s, 1.6), (8 + s * 2, 1), (8 + s * 3, .8)), .5, .5)
    f.ovale(7.2, 3, 8.8, 14)


@icone
def dragon(f):
    f.poly([(1.4, 9.4), (4.6, 6.4), (6, 2), (8, 5), (11.4, 1), (11, 5.4), (14.8, 5.4), (12.4, 8.4), (13.6, 15), (8, 15), (8.4, 11.6), (5.6, 12), (2, 11.8)])
    f.poly([(6, 7.2), (8.4, 6.8), (7.4, 8.4)], 0)


@icone
def plume(f):
    feuille(f, 3, 13.6, -.85, 14.6, 2.9)
    f.trait([(1.8, 15), (9.6, 6)], .6, 0)
    f.trait([(1.6, 15), (4.4, 12)], .9)


@icone
def plus(f):
    f.rect(6.6, 2.4, 9.4, 13.6).rect(2.4, 6.6, 13.6, 9.4)


noms = list(ICONES)
for k, nom in enumerate(noms):
    f = Forme(16, 16)
    ICONES[nom](f)
    g = np.linspace(255, 196, f.m.height).astype(np.uint8)
    rgb = np.repeat(np.repeat(g[:, None], f.m.width, 1)[..., None], 3, 2)
    im = Image.fromarray(rgb, "RGB").convert("RGBA")
    im.putalpha(f.m)
    poser(im, (k % 16) * 16, 120 + (k // 16) * 16, 16, 16)
assert len(noms) <= 48

os.makedirs(os.path.dirname(SORTIE), exist_ok=True)
planche.save(SORTIE)
planche2.save(SORTIE2)
print("planche :", SORTIE)
print("icones, dans l'ordre (Decor.Icone) :", ", ".join(n.upper() for n in noms))
